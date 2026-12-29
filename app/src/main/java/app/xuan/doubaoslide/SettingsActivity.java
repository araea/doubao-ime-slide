package app.xuan.doubaoslide;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

import app.xuan.doubaoslide.ui.Palette;
import app.xuan.doubaoslide.ui.SettingsSurface;
import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

/**
 * 设置页（v3「墨衡」）：宿主只做装配与数据搬运，界面全部交给 {@link SettingsSurface} 一块画布。
 *
 * <p><b>刷新链路（v3）</b>：诊断数据由 {@link DiagStore} 常驻内存（volatile 快照）；设置页每次
 * 刷新只做一次 volatile 读 + 组装 {@link SettingsSurface.Model}，<b>零文件 IO、零 PackageManager
 * IPC</b>（IME 版本号在 IO 线程读一次并按包变更广播失效）。写入与 ping 仍走 libxposed service
 * 的远程配置，在 IO 线程完成，主线程只收结果。
 */
public class SettingsActivity extends Activity implements SettingsSurface.Listener {

    private static final String TAG = "DoubaoSlideSettings";
    private static final String UI_PREFS = "ui";
    private static final String KEY_APPEARANCE = "appearance";

    private static final String REPO = "https://github.com/araea/doubao-ime-slide";
    private static final String DOC_USAGE = REPO + "/blob/main/docs/usage.md";
    private static final String DOC_ACCEPTANCE = REPO + "/blob/main/docs/acceptance.md";

    private static final String[] SENS_LABELS = {"稳", "标准", "灵敏"};
    private static final String[] DIAG_LABELS = {"模块", "豆包输入法", "键盘进程", "心跳", "进程", "最近快捷键", "设置通道", "配置"};

    private static final ExecutorService IO = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "doubao-slide-ui-io");
            t.setDaemon(true);
            return t;
        }
    });

    private final Handler main = new Handler(Looper.getMainLooper());

    // ------------------------------------------------------------------ 框架服务（进程级）

    private static volatile XposedService sService;
    private static volatile SharedPreferences sRemotePrefs;
    private static volatile String sApi = "";
    private static volatile boolean sServiceListenerRegistered;
    private static volatile SettingsActivity sCurrent;

    private static void registerServiceListenerOnce() {
        synchronized (SettingsActivity.class) {
            if (sServiceListenerRegistered) return;
            sServiceListenerRegistered = true;
            XposedServiceHelper.registerListener(new XposedServiceHelper.OnServiceListener() {
                @Override
                public void onServiceBind(XposedService service) {
                    sService = service;
                    sRemotePrefs = null;
                    sApi = "";
                    SettingsActivity a = sCurrent;
                    if (a != null) {
                        a.onServiceChangedAsync();
                    }
                }

                @Override
                public void onServiceDied(XposedService service) {
                    if (sService == service) {
                        sService = null;
                        sRemotePrefs = null;
                        sApi = "";
                    }
                    SettingsActivity a = sCurrent;
                    if (a != null) {
                        a.onServiceChangedAsync();
                    }
                }
            });
        }
    }

    private static SharedPreferences remotePrefs() {
        XposedService service = sService;
        if (service == null) return null;
        SharedPreferences p = sRemotePrefs;
        if (p != null) return p;
        synchronized (SettingsActivity.class) {
            if (sRemotePrefs != null) return sRemotePrefs;
            try {
                if ((service.getFrameworkProperties() & XposedService.PROP_CAP_REMOTE) == 0) {
                    return null;
                }
                p = service.getRemotePreferences(Config.PREFS);
                sRemotePrefs = p;
                sApi = String.valueOf(service.getApiVersion());
                return p;
            } catch (Throwable t) {
                android.util.Log.w(TAG, "取远程配置失败：" + t);
                return null;
            }
        }
    }

    // ------------------------------------------------------------------ 状态

    private Palette palette;
    private int appearance;
    private SharedPreferences uiPrefs;
    private FrameLayout root;
    private SettingsSurface surface;

    // 缓存的进程事实（IO 线程写、主线程读）
    private static volatile String sSelfVersion = "";
    private static volatile int sSelfCode = 0;
    private static volatile String sImeVersion;          // null 表示未读；"" 表示未安装
    private static volatile boolean sDiagLoaded;
    private static volatile boolean sPrefsLoaded;
    private volatile boolean prefVibrate = Config.DEFAULT_VIBRATE;
    private volatile boolean prefDebug = Config.DEFAULT_DEBUG;
    private volatile int prefSens = Config.SENS_STANDARD;
    private volatile String updateValue = "点击检查";
    private volatile boolean checkingUpdate;
    private volatile UpdateChecker.Info lastUpdate;
    private volatile int lastTone = 0;

    private final Runnable diagListener = new Runnable() {
        @Override
        public void run() {
            main.post(new Runnable() {
                @Override
                public void run() {
                    if (!isFinishing()) {
                        refreshModel();
                    }
                }
            });
        }
    };

    private final BroadcastReceiver packageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Uri data = intent.getData();
            if (data == null || !Diagnostics.IME_PKG.equals(data.getSchemeSpecificPart())) {
                return;
            }
            sImeVersion = null;
            IO.execute(new Runnable() {
                @Override
                public void run() {
                    loadImeVersion();
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            refreshModel();
                        }
                    });
                }
            });
        }
    };

    // ------------------------------------------------------------------ 生命周期

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerServiceListenerOnce();
        uiPrefs = getSharedPreferences(UI_PREFS, MODE_PRIVATE);
        appearance = uiPrefs.getInt(KEY_APPEARANCE, 0);
        palette = Palette.resolve(appearance, getResources().getConfiguration());
        DiagStore.get().bind(getFilesDir());
        DiagStore.get().setListener(diagListener);
        if (sSelfVersion.length() == 0) {
            readSelfVersionAsync();
        }
        setupWindow();
        root = new FrameLayout(this);
        root.setBackgroundColor(palette.bg);
        surface = new SettingsSurface(this);
        surface.setPalette(palette);
        surface.setListener(this);
        root.addView(surface, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l, t, r, b;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                            | WindowInsets.Type.displayCutout());
                    l = i.left;
                    t = i.top;
                    r = i.right;
                    b = i.bottom;
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                }
                surface.setInsets(l, t, r, b);
                return insets;
            }
        });
        setContentView(root);
        applySystemBars();
        // 首帧用缓存数据立刻画一版，避免「正在读取」空窗
        refreshModel();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sCurrent = this;
        DiagStore.get().setListener(diagListener);
        try {
            IntentFilter f = new IntentFilter();
            f.addAction(Intent.ACTION_PACKAGE_REPLACED);
            f.addAction(Intent.ACTION_PACKAGE_REMOVED);
            f.addAction(Intent.ACTION_PACKAGE_ADDED);
            f.addDataScheme("package");
            registerReceiver(packageReceiver, f);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "注册包变更监听失败：" + t);
        }
        refreshModel();
        IO.execute(new Runnable() {
            @Override
            public void run() {
                if (!sDiagLoaded) {
                    DiagStore.get().load();
                    sDiagLoaded = true;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            refreshModel();
                        }
                    });
                }
                if (sImeVersion == null) {
                    loadImeVersion();
                }
                onServiceChangedOffMain();
            }
        });
    }

    @Override
    protected void onStop() {
        sCurrent = null;
        DiagStore.get().setListener(null);
        try {
            unregisterReceiver(packageReceiver);
        } catch (Throwable ignored) {
            // 未注册（onStart 失败）时忽略
        }
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        if (surface != null && surface.closeOverlay()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (appearance == 0) {
            applyAppearance();
        }
    }

    // ------------------------------------------------------------------ 窗口 / 外观

    private void setupWindow() {
        Window w = getWindow();
        w.setStatusBarColor(Color.TRANSPARENT);
        w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29) {
            w.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            w.setDecorFitsSystemWindows(false);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = w.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            w.setAttributes(lp);
        }
        w.setBackgroundDrawable(new ColorDrawable(palette.bg));
    }

    private void applySystemBars() {
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = w.getInsetsController();
            if (c != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(palette.dark ? 0 : mask, mask);
            }
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!palette.dark) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
            }
            w.getDecorView().setSystemUiVisibility(flags);
        }
    }

    private void applyAppearance() {
        palette = Palette.resolve(appearance, getResources().getConfiguration());
        getWindow().setBackgroundDrawable(new ColorDrawable(palette.bg));
        root.setBackgroundColor(palette.bg);
        surface.setPalette(palette);
        applySystemBars();
    }

    // ------------------------------------------------------------------ 读取（IO 线程）

    private void readSelfVersionAsync() {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                    sSelfVersion = pi.versionName == null ? "?" : pi.versionName;
                    sSelfCode = pi.versionCode;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            refreshModel();
                        }
                    });
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "读取模块版本失败：" + t);
                }
            }
        });
    }

    private void loadImeVersion() {
        try {
            String v = getPackageManager().getPackageInfo(Diagnostics.IME_PKG, 0).versionName;
            sImeVersion = v == null ? "" : v;
        } catch (Throwable t) {
            sImeVersion = "";
        }
    }

    /** 在 IO 线程读远程配置、发 ping，再把结果贴回主线程。 */
    private void onServiceChangedAsync() {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                onServiceChangedOffMain();
            }
        });
    }

    private void onServiceChangedOffMain() {
        final SharedPreferences p = remotePrefs();
        if (p != null) {
            try {
                prefVibrate = p.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE);
                prefDebug = p.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG);
                prefSens = Config.sensitivityOf(
                        p.getString(Config.KEY_SENSITIVITY, Config.SENS_KEYS[Config.SENS_STANDARD]));
                sPrefsLoaded = true;
            } catch (Throwable t) {
                android.util.Log.w(TAG, "读取远程配置失败：" + t);
            }
            requestStatus(p);
        }
        main.post(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing()) {
                    refreshModel();
                }
            }
        });
    }

    private void requestStatus(SharedPreferences p) {
        try {
            String token = ensureDiagToken();
            SharedPreferences.Editor e = p.edit().putLong(Config.KEY_DIAG_PING, System.currentTimeMillis());
            if (!token.equals(p.getString(Config.KEY_DIAG_TOKEN, null))) {
                e.putString(Config.KEY_DIAG_TOKEN, token);
            }
            if (!e.commit()) {
                android.util.Log.w(TAG, "发送状态查询失败（框架服务不可达）");
            }
        } catch (Throwable t) {
            android.util.Log.w(TAG, "发送状态查询异常：" + t);
        }
    }

    private String ensureDiagToken() {
        SharedPreferences local = getSharedPreferences(Config.PREFS, MODE_PRIVATE);
        String token = local.getString(Config.KEY_DIAG_TOKEN, null);
        if (token == null) {
            token = java.util.UUID.randomUUID().toString();
            local.edit().putString(Config.KEY_DIAG_TOKEN, token).apply();
        }
        return token;
    }

    // ------------------------------------------------------------------ 组装模型（主线程、零 IO）

    private void refreshModel() {
        if (surface == null) {
            return;
        }
        DiagStore.Snapshot hb = DiagStore.get().snapshot();
        String imeVersion = sImeVersion;
        String imeLabel = imeVersion == null || imeVersion.length() == 0 ? "豆包输入法 未安装" : "豆包输入法 " + imeVersion;
        boolean settingsReady = sRemotePrefs != null;
        String channel;
        if (sService == null) {
            channel = "未连接 LSPosed 服务";
        } else if (sRemotePrefs == null) {
            channel = "已连接，但框架不支持远程配置";
        } else {
            channel = "已连接 · API " + (sApi.length() > 0 ? sApi : "?");
        }

        boolean hookedBad = hb.found && hb.hookedKnown && !hb.hooked;
        boolean svcBad = hb.found && hb.svcKnown && !hb.svc;
        boolean fireBad = Diagnostics.isBrokenFire(hb.fireResult);
        String fireSummary = Diagnostics.fireSummary(hb.fireAction, hb.fireResult);
        long now = System.currentTimeMillis();

        SettingsSurface.Model m = new SettingsSurface.Model();
        m.age = hb.found && hb.heartbeatAt > 0 ? Diagnostics.ageText(now, hb.heartbeatAt) : "尚无记录";
        m.statValues[0] = !hb.found ? "—" : !hb.hookedKnown ? "未知" : hb.hooked ? "已挂载" : "未挂载";
        m.statValues[1] = !hb.found ? "—" : !hb.svcKnown ? "未知" : hb.svc ? "就绪" : "未就绪";
        m.statValues[2] = fireSummary.length() > 0 ? fireSummary : "—";

        if (hb.error != null) {
            m.tone = 3;
            m.title = "诊断读取失败";
            m.subtitle = hb.error;
        } else if (!hb.found) {
            m.tone = 2;
            m.title = "未接入";
            m.subtitle = "在 LSPosed 中启用本模块并勾选「豆包输入法」，然后重启输入法";
        } else if (hookedBad) {
            m.tone = 3;
            m.title = "钩子未挂载";
            m.subtitle = "豆包输入法的触摸接口已变化，手势不会触发；请更新模块";
        } else if (svcBad) {
            m.tone = 2;
            m.title = "动作通道未就绪";
            m.subtitle = "手势能识别，快捷键不会执行；重启输入法或手机后再试";
        } else if (fireBad) {
            m.tone = 2;
            m.title = "上次执行失败";
            String ft = Diagnostics.fireTime(hb.fireAt);
            m.subtitle = fireSummary + (ft.length() > 0 ? " · " + ft : "")
                    + "；动作通道可能已断开，重启输入法试试";
        } else {
            m.tone = 1;
            m.title = "运行中";
            String apiPart = sApi.length() > 0 ? " · LSPosed API " + sApi : "";
            m.subtitle = imeLabel + apiPart
                    + (settingsReady ? "" : " · 设置通道未连接，打开 LSPosed 后重开本页");
        }
        lastTone = m.tone;

        boolean allGood = m.tone == 1 && settingsReady;
        if (!hb.found) {
            m.diagSummary = "尚未接入";
            m.diagTone = 2;
        } else if (m.tone == 1) {
            m.diagSummary = allGood ? "一切正常" : "运行正常 · 设置通道未连接";
            m.diagTone = allGood ? 1 : 2;
        } else {
            m.diagSummary = "需要关注";
            m.diagTone = m.tone == 3 ? 3 : 2;
        }

        m.diagLabels = DIAG_LABELS;
        String[] v = m.diagValues;
        v[0] = (sSelfVersion.length() > 0 ? sSelfVersion : "?") + " (" + sSelfCode + ")";
        v[1] = imeVersion == null || imeVersion.length() == 0 ? "未安装" : imeVersion;
        if (hb.found) {
            StringBuilder proc = new StringBuilder(hb.pid.length() > 0 ? hb.pid : "pid=—");
            if (hb.hookedKnown) proc.append(" · hooked=").append(hb.hooked);
            if (hb.svcKnown) proc.append(" · svc=").append(hb.svc);
            v[2] = proc.toString();
            String ht = Diagnostics.heartbeatTime(hb.heartbeatAt);
            v[3] = (ht.length() > 0 ? ht + " · " : "") + m.age;
            v[4] = "共 " + hb.processCount + " 个进程写过";
        } else {
            v[2] = "无记录";
            v[3] = "无记录";
            v[4] = "无记录";
        }
        if (hb.fireAction != null) {
            String ft = Diagnostics.fireTime(hb.fireAt);
            v[5] = fireSummary + (ft.length() > 0 ? " · " + ft : "");
        } else {
            v[5] = "还没有执行过";
        }
        v[6] = channel;
        v[7] = "震动 " + (prefVibrate ? "开" : "关")
                + " · 灵敏度 " + SENS_LABELS[prefSens]
                + " · 日志 " + (prefDebug ? "开" : "关")
                + (hb.error != null ? " · 读取异常" : "");

        m.vibrate = prefVibrate;
        m.sensitivity = prefSens;
        m.debug = prefDebug;
        m.appearance = appearance;
        m.updateValue = updateValue;
        m.footerLeft = "为豆包输入法 26 键设计 · MIT · v" + (sSelfVersion.length() > 0 ? sSelfVersion : "?");
        surface.setModel(m);
    }

    // ------------------------------------------------------------------ SettingsSurface.Listener

    @Override
    public void onStatusClick() {
        if (lastTone == 1) {
            manualRefresh();
        } else {
            surface.openHelp();
        }
    }

    @Override
    public void onVibrateToggle(final boolean checked) {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                final boolean ok = writeRemoteBoolean(Config.KEY_VIBRATE, checked);
                if (ok) {
                    prefVibrate = checked;
                }
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshModel();
                        if (!ok) snackWriteFailed();
                    }
                });
            }
        });
    }

    @Override
    public void onSensitivitySelect(final int index) {
        final int prev = prefSens;
        IO.execute(new Runnable() {
            @Override
            public void run() {
                final boolean ok = writeRemoteString(Config.KEY_SENSITIVITY, Config.sensitivityKey(index));
                if (ok) {
                    prefSens = index;
                }
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshModel();
                        if (ok) {
                            surface.showSnackbar("灵敏度：" + SENS_LABELS[index], "撤销", new Runnable() {
                                @Override
                                public void run() {
                                    onSensitivitySelect(prev);
                                }
                            });
                        } else {
                            snackWriteFailed();
                        }
                    }
                });
            }
        });
    }

    @Override
    public void onDebugToggle(final boolean checked) {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                final boolean ok = writeRemoteBoolean(Config.KEY_DEBUG, checked);
                if (ok) {
                    prefDebug = checked;
                }
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        refreshModel();
                        if (ok) {
                            surface.showSnackbar(checked ? "详细日志已开启 · 下一次按键生效" : "详细日志已关闭", null, null);
                        } else {
                            snackWriteFailed();
                        }
                    }
                });
            }
        });
    }

    @Override
    public void onAppearanceSelect(int index) {
        appearance = index;
        uiPrefs.edit().putInt(KEY_APPEARANCE, index).apply();
        applyAppearance();
        refreshModel();
    }

    @Override
    public void onDiagRefresh() {
        manualRefresh();
    }

    @Override
    public void onDiagCopy() {
        copyDiagnostics();
    }

    @Override
    public void onDiagExpanded(boolean expanded) {
        // 展开时顺便刷新一次数据（快照读，零 IO）
        refreshModel();
    }

    @Override
    public void onUpdateClick() {
        UpdateChecker.Info known = lastUpdate;
        if (known != null && known.versionCode > sSelfCode) {
            openUrl(known.url);
            return;
        }
        if (checkingUpdate) {
            return;
        }
        checkingUpdate = true;
        updateValue = "检查中…";
        refreshModel();
        UpdateChecker.check(new UpdateChecker.Callback() {
            @Override
            public void onResult(final UpdateChecker.Info info, final String error) {
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        checkingUpdate = false;
                        if (error != null) {
                            updateValue = "检查失败";
                            refreshModel();
                            surface.showSnackbar("检查更新失败：" + error, null, null);
                            return;
                        }
                        lastUpdate = info;
                        if (info.versionCode > sSelfCode) {
                            updateValue = "有新版 v" + info.versionName;
                            refreshModel();
                            surface.showSnackbar("发现新版本 v" + info.versionName, "下载", new Runnable() {
                                @Override
                                public void run() {
                                    openUrl(info.url);
                                }
                            });
                        } else {
                            updateValue = "已是最新";
                            refreshModel();
                            surface.showSnackbar("已是最新版本 v" + sSelfVersion, null, null);
                        }
                    }
                });
            }
        });
    }

    @Override
    public void onRepoClick() {
        openUrl(REPO);
    }

    @Override
    public void onHelpLink(int which) {
        if (which == 0) {
            openUrl(REPO);
        } else if (which == 1) {
            openUrl(DOC_USAGE);
        } else {
            openUrl(DOC_ACCEPTANCE);
        }
    }

    // ------------------------------------------------------------------ 动作

    private void snackWriteFailed() {
        surface.showSnackbar("写入设置失败，请稍后重试", null, null);
    }

    private boolean writeRemoteBoolean(String key, boolean value) {
        SharedPreferences p = remotePrefs();
        if (p == null) {
            main.post(new Runnable() {
                @Override
                public void run() {
                    surface.showSnackbar("设置通道未连接 · 在 LSPosed 中启用模块后重开本页", null, null);
                }
            });
            return false;
        }
        try {
            return p.edit().putBoolean(key, value).commit();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "写远程配置失败：" + t);
            return false;
        }
    }

    private boolean writeRemoteString(String key, String value) {
        SharedPreferences p = remotePrefs();
        if (p == null) {
            main.post(new Runnable() {
                @Override
                public void run() {
                    surface.showSnackbar("设置通道未连接 · 在 LSPosed 中启用模块后重开本页", null, null);
                }
            });
            return false;
        }
        try {
            return p.edit().putString(key, value).commit();
        } catch (Throwable t) {
            android.util.Log.w(TAG, "写远程配置失败：" + t);
            return false;
        }
    }

    private void manualRefresh() {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                final SharedPreferences p = remotePrefs();
                if (p != null) requestStatus(p);
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing()) return;
                        refreshModel();
                        surface.showSnackbar(p == null ? "设置通道未连接，无法查询输入法进程"
                                : "已向输入法进程查询最新状态", null, null);
                    }
                });
            }
        });
    }

    private void copyDiagnostics() {
        DiagStore.Snapshot hb = DiagStore.get().snapshot();
        String imeVersion = sImeVersion;
        StringBuilder sb = new StringBuilder();
        sb.append("豆包下滑快捷键 诊断报告\n");
        sb.append("模块: ").append(sSelfVersion).append(" (").append(sSelfCode).append(")\n");
        sb.append("设备: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
                .append(" / Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("豆包输入法: ").append(imeVersion == null || imeVersion.length() == 0 ? "未安装" : imeVersion).append("\n");
        sb.append("状态: ").append(statusLabel(lastTone)).append("\n");
        sb.append("设置通道: ").append(sService == null ? "未连接 LSPosed 服务"
                : "已连接 · API " + (sApi.length() > 0 ? sApi : "?")).append("\n");
        if (hb.found) {
            sb.append("键盘进程: ").append(hb.pid).append(" hooked=").append(hb.hooked)
                    .append(" svc=").append(hb.svc).append("\n");
            sb.append("心跳: ").append(Diagnostics.heartbeatTime(hb.heartbeatAt))
                    .append("（").append(Diagnostics.ageText(System.currentTimeMillis(), hb.heartbeatAt))
                    .append("）共 ").append(hb.processCount).append(" 个进程\n");
            sb.append("最近快捷键: ").append(hb.fireAction == null ? "还没有执行过"
                    : Diagnostics.fireSummary(hb.fireAction, hb.fireResult)
                    + " @ " + Diagnostics.fireTime(hb.fireAt)).append("\n");
        } else {
            sb.append("键盘进程: 无记录\n");
        }
        sb.append("配置: 震动=").append(prefVibrate ? "开" : "关")
                .append(" 灵敏度=").append(SENS_LABELS[prefSens])
                .append(" 日志=").append(prefDebug ? "开" : "关").append("\n");
        sb.append("仓库: ").append(REPO);
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                surface.showSnackbar("无法访问剪贴板", null, null);
                return;
            }
            cm.setPrimaryClip(ClipData.newPlainText("doubao-slide-diagnostics", sb.toString()));
            surface.showSnackbar("诊断信息已复制", null, null);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "复制诊断失败：" + t);
            surface.showSnackbar("复制失败：" + t.getClass().getSimpleName(), null, null);
        }
    }

    private static String statusLabel(int tone) {
        switch (tone) {
            case 1: return "运行中";
            case 2: return "需要关注";
            case 3: return "异常";
            default: return "未知";
        }
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            android.util.Log.w(TAG, "打开链接失败：" + t);
            surface.showSnackbar("没有可用的浏览器", null, null);
        }
    }
}
