package app.xuan.doubaoslide;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.xuan.doubaoslide.ui.ActionRow;
import app.xuan.doubaoslide.ui.CardLayout;
import app.xuan.doubaoslide.ui.DiagnosticsCard;
import app.xuan.doubaoslide.ui.HeaderView;
import app.xuan.doubaoslide.ui.HelpSheet;
import app.xuan.doubaoslide.ui.KeyboardCardView;
import app.xuan.doubaoslide.ui.Palette;
import app.xuan.doubaoslide.ui.SectionHeaderView;
import app.xuan.doubaoslide.ui.SegmentedRow;
import app.xuan.doubaoslide.ui.SnackbarView;
import app.xuan.doubaoslide.ui.StatusCardView;
import app.xuan.doubaoslide.ui.Themed;
import app.xuan.doubaoslide.ui.ToggleRow;
import app.xuan.doubaoslide.ui.Ui;
import io.github.libxposed.service.XposedService;
import io.github.libxposed.service.XposedServiceHelper;

/**
 * 设置页：一张「现在成不成」的状态卡、一张手势键位图、几行偏好、可展开的诊断和帮助入口。
 *
 * <p>跑在模块自己的进程里，经 libxposed service 读写框架远程配置；诊断文件由
 * {@link DiagReceiver} 落进私有目录。整个界面由自绘视图组成：一屏 12 个 View，
 * 颜色全部来自 {@link Palette}（shadcn 语义令牌的暖色变体），不依赖 AndroidX / Material。
 */
public class SettingsActivity extends Activity {

    private static final String TAG = "DoubaoSlideSettings";
    private static final String UI_PREFS = "ui";
    private static final String KEY_APPEARANCE = "appearance";

    private static final String REPO = "https://github.com/araea/doubao-ime-slide";
    private static final String DOC_USAGE = REPO + "/blob/main/docs/usage.md";
    private static final String DOC_ACCEPTANCE = REPO + "/blob/main/docs/acceptance.md";

    private static final String[] SENS_LABELS = {"稳", "标准", "灵敏"};

    /** 单线程 IO：读诊断文件、查包版本、发 ping 都在这里做，主线程只负责首帧。 */
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(new java.util.concurrent.ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "doubao-slide-ui-io");
            t.setDaemon(true);
            return t;
        }
    });

    private final Handler main = new Handler(Looper.getMainLooper());
    private final AtomicInteger refreshSeq = new AtomicInteger();

    // ------------------------------------------------------------------ 框架服务（进程级）

    private static volatile XposedService sService;
    private static volatile SharedPreferences sRemotePrefs;
    private static boolean sServiceListenerRegistered;
    private static final CopyOnWriteArraySet<SettingsActivity> sWatchers =
            new CopyOnWriteArraySet<SettingsActivity>();

    private static void registerServiceListenerOnce() {
        synchronized (SettingsActivity.class) {
            if (sServiceListenerRegistered) return;
            sServiceListenerRegistered = true;
            XposedServiceHelper.registerListener(new XposedServiceHelper.OnServiceListener() {
                @Override
                public void onServiceBind(XposedService service) {
                    synchronized (SettingsActivity.class) {
                        sService = service;
                        sRemotePrefs = null;
                    }
                    notifyServiceChanged();
                }

                @Override
                public void onServiceDied(XposedService service) {
                    synchronized (SettingsActivity.class) {
                        if (sService == service) {
                            sService = null;
                            sRemotePrefs = null;
                        }
                    }
                    notifyServiceChanged();
                }
            });
        }
    }

    private static void notifyServiceChanged() {
        for (final SettingsActivity activity : sWatchers) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    activity.onServiceChanged();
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
                    android.util.Log.w(TAG, "框架不支持远程配置（PROP_CAP_REMOTE 缺失）");
                    return null;
                }
                p = service.getRemotePreferences(Config.PREFS);
                sRemotePrefs = p;
                return p;
            } catch (Throwable t) {
                android.util.Log.w(TAG, "取远程配置失败：" + t);
                return null;
            }
        }
    }

    // ------------------------------------------------------------------ 视图

    private Palette palette;
    private int appearance;
    private SharedPreferences uiPrefs;

    private FrameLayout root;
    private View topFade;
    private ScrollView scroll;
    private LinearLayout content;
    private HeaderView header;
    private StatusCardView statusCard;
    private KeyboardCardView keyboardCard;
    private SectionHeaderView secGesture, secPrefs, secDiag, secMore;
    private CardLayout prefsCard, moreCard;
    private ToggleRow vibrateRow, debugRow;
    private SegmentedRow sensRow, appearanceRow;
    private DiagnosticsCard diagCard;
    private ActionRow helpRow, updateRow, repoRow;
    private TextView footer;
    private HelpSheet helpSheet;
    private SnackbarView snackbar;
    private final List<Themed> themed = new ArrayList<Themed>();

    private boolean binding;

    // 运行时状态
    private String selfVersion = "?";
    private int selfCode = 0;
    private Diagnostics.Snapshot lastHb;
    private boolean lastSettingsReady;
    private ServerInfo lastServer = new ServerInfo();
    private StatusCardView.Tone lastTone = StatusCardView.Tone.NEUTRAL;
    private boolean checkingUpdate;
    private UpdateChecker.Info lastUpdate;

    private static final class ServerInfo {
        String api = "";
        String channel = "未连接 LSPosed 服务";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerServiceListenerOnce();
        uiPrefs = getSharedPreferences(UI_PREFS, MODE_PRIVATE);
        appearance = uiPrefs.getInt(KEY_APPEARANCE, 0);
        palette = Palette.resolve(appearance, getResources().getConfiguration());
        setupWindow();
        setContentView(buildUi());
        applySystemBars();
        readOwnVersionAsync();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sWatchers.add(this);
        DiagReceiver.setListener(new Runnable() {
            @Override
            public void run() {
                refreshDiagnostics();
            }
        });
        refreshDiagnostics();
        IO.execute(new Runnable() {
            @Override
            public void run() {
                onServiceChangedOffMain();
            }
        });
    }

    @Override
    protected void onStop() {
        DiagReceiver.setListener(null);
        sWatchers.remove(this);
        super.onStop();
    }

    @Override
    public void onBackPressed() {
        if (helpSheet != null && helpSheet.onBack()) {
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

    private void readOwnVersionAsync() {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                    final String vn = pi.versionName == null ? "?" : pi.versionName;
                    final int vc = pi.versionCode;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            selfVersion = vn;
                            selfCode = vc;
                            if (footer != null) {
                                footer.setText("为豆包输入法 26 键设计 · MIT · v" + selfVersion);
                            }
                            refreshDiagnostics();
                        }
                    });
                } catch (Throwable t) {
                    android.util.Log.w(TAG, "读取模块版本失败：" + t);
                }
            }
        });
    }

    // ------------------------------------------------------------------ 窗口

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

    // ------------------------------------------------------------------ 界面

    private <T extends View & Themed> T themed(T view) {
        themed.add(view);
        return view;
    }

    private View buildUi() {
        root = new FrameLayout(this);
        root.setBackgroundColor(palette.bg);

        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        root.addView(scroll, slp);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dpi(this, 16), Ui.dpi(this, 8), Ui.dpi(this, 16), Ui.dpi(this, 28));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        header = themed(new HeaderView(this, palette, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                help().show();
            }
        }));
        content.addView(header);

        statusCard = themed(new StatusCardView(this, palette));
        statusCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (lastTone == StatusCardView.Tone.OK) manualRefresh();
                else help().show();
            }
        });
        StatusCardView.Model loading = new StatusCardView.Model();
        loading.title = "正在读取";
        loading.subtitle = "正在读取输入法进程状态…";
        loading.tone = StatusCardView.Tone.NEUTRAL;
        loading.statValues[0] = "—";
        loading.statValues[1] = "—";
        loading.statValues[2] = "—";
        statusCard.setModel(loading);
        addWithTop(statusCard, 6);

        secGesture = themed(new SectionHeaderView(this, palette, "手势", "按住字母向下滑 · 松开触发"));
        content.addView(secGesture);

        keyboardCard = themed(new KeyboardCardView(this, palette));
        content.addView(keyboardCard);

        secPrefs = themed(new SectionHeaderView(this, palette, "偏好", null));
        content.addView(secPrefs);

        prefsCard = themed(new CardLayout(this, palette, 20f, 4f, 4f));
        vibrateRow = themed(new ToggleRow(this, palette, "震动反馈", "触发快捷键时轻震一下"));
        sensRow = themed(new SegmentedRow(this, palette, "下滑灵敏度", SENS_LABELS));
        debugRow = themed(new ToggleRow(this, palette, "详细日志", "逐次写入 LSPosed 日志，即时生效"));
        appearanceRow = themed(new SegmentedRow(this, palette, "外观", new String[]{"自动", "浅色", "深色"}));
        prefsCard.addView(vibrateRow);
        prefsCard.addView(sensRow);
        prefsCard.addView(debugRow);
        prefsCard.addView(appearanceRow);
        content.addView(prefsCard);

        secDiag = themed(new SectionHeaderView(this, palette, "诊断", null));
        content.addView(secDiag);

        diagCard = themed(new DiagnosticsCard(this, palette, new DiagnosticsCard.Actions() {
            @Override
            public void onRefresh() {
                manualRefresh();
            }

            @Override
            public void onCopy() {
                copyDiagnostics();
            }
        }));
        content.addView(diagCard);

        secMore = themed(new SectionHeaderView(this, palette, "更多", null));
        content.addView(secMore);

        moreCard = themed(new CardLayout(this, palette, 20f, 2f, 2f));
        helpRow = themed(new ActionRow(this, palette, "使用说明与常见问题", null, 0, true));
        updateRow = themed(new ActionRow(this, palette, "检查更新", "点击检查", R.drawable.ic_refresh, false));
        repoRow = themed(new ActionRow(this, palette, "GitHub 仓库", null, R.drawable.ic_external, false));
        moreCard.addView(helpRow);
        moreCard.addView(updateRow);
        moreCard.addView(repoRow);
        content.addView(moreCard);

        footer = new TextView(this);
        footer.setText("为豆包输入法 26 键设计 · MIT · v" + selfVersion);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        footer.setTypeface(Ui.tf(Ui.W_REGULAR));
        footer.setTextColor(palette.mutedFg);
        footer.setGravity(Gravity.CENTER);
        footer.setIncludeFontPadding(false);
        int fm = Ui.dpi(this, 18);
        footer.setPadding(0, fm, 0, 0);
        content.addView(footer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // 顶部渐隐：内容滚到状态栏下时柔和淡出，不与状态栏图标打架。
        topFade = new View(this);
        topFade.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        topFade.setClickable(false);
        root.addView(topFade, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dpi(this, 30), Gravity.TOP));

        snackbar = new SnackbarView(this, palette);
        FrameLayout.LayoutParams snackLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        snackLp.leftMargin = Ui.dpi(this, 16);
        snackLp.rightMargin = Ui.dpi(this, 16);
        snackLp.bottomMargin = Ui.dpi(this, 20);
        root.addView(snackbar, snackLp);

        wireRows();

        final int baseSide = Ui.dpi(this, 16);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top, bottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                            | WindowInsets.Type.displayCutout());
                    top = i.top;
                    bottom = i.bottom;
                } else {
                    top = insets.getSystemWindowInsetTop();
                    bottom = insets.getSystemWindowInsetBottom();
                }
                scroll.setPadding(0, top, 0, 0);
                ViewGroup.LayoutParams fadeLp = topFade.getLayoutParams();
                fadeLp.height = top + Ui.dpi(SettingsActivity.this, 20);
                topFade.setLayoutParams(fadeLp);
                topFade.setBackground(fadeDrawable());
                int width = root.getWidth();
                int side = baseSide;
                if (width > 0) {
                    int maxContent = Ui.dpi(SettingsActivity.this, 560);
                    if (width - maxContent > baseSide * 2) {
                        side = (width - maxContent) / 2;
                    }
                }
                content.setPadding(side, Ui.dpi(SettingsActivity.this, 8), side, bottom + Ui.dpi(SettingsActivity.this, 28));
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) snackbar.getLayoutParams();
                lp.bottomMargin = bottom + Ui.dpi(SettingsActivity.this, 16);
                snackbar.setLayoutParams(lp);
                return insets;
            }
        });
        return root;
    }

    private android.graphics.drawable.Drawable fadeDrawable() {
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{palette.bg, Palette.alpha(palette.bg, 235), Palette.alpha(palette.bg, 0)});
        g.setGradientType(android.graphics.drawable.GradientDrawable.LINEAR_GRADIENT);
        // 前 70% 基本不透明，底部 30% 渐隐
        try {
            g.setGradientCenter(0.5f, 0.5f);
        } catch (Throwable ignored) {
            // 旧版本忽略中心点即可，颜色停靠点已经给出淡出效果。
        }
        return g;
    }

    /** 帮助面板按需创建：首帧不解析三分之一的文本与图标。 */
    private HelpSheet help() {
        if (helpSheet == null) {
            helpSheet = new HelpSheet(this, palette, new HelpSheet.Links() {
                @Override
                public void onOpenRepo() {
                    openUrl(REPO);
                }

                @Override
                public void onOpenDocs() {
                    openUrl(DOC_USAGE);
                }

                @Override
                public void onOpenVerification() {
                    openUrl(DOC_ACCEPTANCE);
                }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            int index = snackbar == null ? root.getChildCount() : root.indexOfChild(snackbar);
            root.addView(helpSheet, index, lp);
        }
        return helpSheet;
    }

    private void addWithTop(View v, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dpi(this, topDp);
        content.addView(v, lp);
    }

    private void wireRows() {
        vibrateRow.setOnToggleListener(new ToggleRow.OnToggleListener() {
            @Override
            public void onToggle(boolean checked) {
                if (!writeRemoteBoolean(Config.KEY_VIBRATE, checked)) {
                    vibrateRow.setChecked(!checked);
                    return;
                }
                refreshDiagnostics();
            }
        });
        debugRow.setOnToggleListener(new ToggleRow.OnToggleListener() {
            @Override
            public void onToggle(boolean checked) {
                if (!writeRemoteBoolean(Config.KEY_DEBUG, checked)) {
                    debugRow.setChecked(!checked);
                    return;
                }
                snackbar.show(checked ? "详细日志已开启 · 下一次按键生效" : "详细日志已关闭", null, null);
                refreshDiagnostics();
            }
        });
        sensRow.setOnSelectListener(new SegmentedRow.OnSelectListener() {
            @Override
            public void onSelect(int index) {
                if (!writeRemoteString(Config.KEY_SENSITIVITY, Config.sensitivityKey(index))) {
                    sensRow.setSelected(Config.sensitivityOf(currentPrefsString(
                            Config.KEY_SENSITIVITY, Config.SENS_KEYS[Config.SENS_STANDARD])));
                    return;
                }
                snackbar.show("灵敏度：" + SENS_LABELS[index], null, null);
                refreshDiagnostics();
            }
        });
        appearanceRow.setOnSelectListener(new SegmentedRow.OnSelectListener() {
            @Override
            public void onSelect(int index) {
                appearance = index;
                uiPrefs.edit().putInt(KEY_APPEARANCE, index).apply();
                applyAppearance();
            }
        });
        helpRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                help().show();
            }
        });
        updateRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onUpdateClick();
            }
        });
        repoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openUrl(REPO);
            }
        });
    }

    private void applyAppearance() {
        palette = Palette.resolve(appearance, getResources().getConfiguration());
        Window w = getWindow();
        w.setBackgroundDrawable(new ColorDrawable(palette.bg));
        root.setBackgroundColor(palette.bg);
        for (Themed t : themed) {
            t.setPalette(palette);
        }
        footer.setTextColor(palette.mutedFg);
        if (topFade != null) topFade.setBackground(fadeDrawable());
        if (helpSheet != null) helpSheet.setPalette(palette);
        snackbar.setPalette(palette);
        applySystemBars();
    }

    // ------------------------------------------------------------------ 设置读写

    private void onServiceChanged() {
        IO.execute(new Runnable() {
            @Override
            public void run() {
                onServiceChangedOffMain();
            }
        });
    }

    /** 在 IO 线程读远程配置、发 ping，再把开关状态贴回主线程。 */
    private void onServiceChangedOffMain() {
        final SharedPreferences p = remotePrefs();
        final boolean has = p != null;
        final boolean vibrate = has ? p.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE)
                : Config.DEFAULT_VIBRATE;
        final boolean debug = has ? p.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG)
                : Config.DEFAULT_DEBUG;
        final int sens = Config.sensitivityOf(has
                ? p.getString(Config.KEY_SENSITIVITY, Config.SENS_KEYS[Config.SENS_STANDARD])
                : null);
        if (has) requestStatus(p);
        main.post(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || statusCard == null) return;
                binding = true;
                vibrateRow.setChecked(vibrate);
                debugRow.setChecked(debug);
                sensRow.setSelected(sens);
                appearanceRow.setSelected(appearance);
                binding = false;
                refreshDiagnostics();
            }
        });
    }

    private String currentPrefsString(String key, String def) {
        SharedPreferences p = remotePrefs();
        if (p == null) return def;
        try {
            return p.getString(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    private boolean writeRemoteBoolean(String key, boolean value) {
        SharedPreferences p = remotePrefs();
        if (p == null) {
            snackbar.show("设置通道未连接 · 在 LSPosed 中启用模块后重开本页", null, null);
            return false;
        }
        try {
            if (!p.edit().putBoolean(key, value).commit()) {
                snackbar.show("写入设置失败，请稍后重试", null, null);
                return false;
            }
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "写远程配置失败：" + t);
            snackbar.show("写入设置失败：" + t.getClass().getSimpleName(), null, null);
            return false;
        }
    }

    private boolean writeRemoteString(String key, String value) {
        SharedPreferences p = remotePrefs();
        if (p == null) {
            snackbar.show("设置通道未连接 · 在 LSPosed 中启用模块后重开本页", null, null);
            return false;
        }
        try {
            if (!p.edit().putString(key, value).commit()) {
                snackbar.show("写入设置失败，请稍后重试", null, null);
                return false;
            }
            return true;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "写远程配置失败：" + t);
            snackbar.show("写入设置失败：" + t.getClass().getSimpleName(), null, null);
            return false;
        }
    }

    // ------------------------------------------------------------------ 诊断查询

    private String ensureDiagToken() {
        SharedPreferences local = getSharedPreferences(Config.PREFS, MODE_PRIVATE);
        String token = local.getString(Config.KEY_DIAG_TOKEN, null);
        if (token == null) {
            token = java.util.UUID.randomUUID().toString();
            local.edit().putString(Config.KEY_DIAG_TOKEN, token).apply();
        }
        return token;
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
                        refreshDiagnostics();
                        snackbar.show(p == null ? "设置通道未连接，无法查询输入法进程"
                                : "已向输入法进程查询最新状态", null, null);
                    }
                });
            }
        });
    }

    /** 主线程入口：把文件读取、包查询、远程配置快照丢给 IO 线程，按序号丢弃过期结果。 */
    private void refreshDiagnostics() {
        if (statusCard == null) return;
        final int seq = refreshSeq.incrementAndGet();
        IO.execute(new Runnable() {
            @Override
            public void run() {
                final Diagnostics.Snapshot hb = Diagnostics.read(getFilesDir());
                final String imeVersion = versionOf(Diagnostics.IME_PKG);
                final SharedPreferences p = remotePrefs();
                final boolean settingsReady = p != null;
                final ServerInfo server = new ServerInfo();
                XposedService svc = sService;
                String api = "";
                if (svc == null) {
                    server.channel = "未连接 LSPosed 服务";
                } else if (p == null) {
                    server.channel = "已连接，但框架不支持远程配置";
                } else {
                    try {
                        api = String.valueOf(svc.getApiVersion());
                        server.api = api;
                        server.channel = "已连接 · API " + api;
                    } catch (Throwable t) {
                        server.channel = "已连接（读取版本失败）";
                    }
                }
                final boolean vibrateOn = p == null ? Config.DEFAULT_VIBRATE
                        : p.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE);
                final boolean debugOn = p == null ? Config.DEFAULT_DEBUG
                        : p.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG);
                final int sensIndex = Config.sensitivityOf(p == null ? null
                        : p.getString(Config.KEY_SENSITIVITY, Config.SENS_KEYS[Config.SENS_STANDARD]));
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || statusCard == null) return;
                        if (seq != refreshSeq.get()) return;
                        applyDiagnostics(hb, imeVersion, settingsReady, server, vibrateOn,
                                debugOn, sensIndex);
                    }
                });
            }
        });
    }

    private void applyDiagnostics(final Diagnostics.Snapshot hb, final String imeVersion,
                                  final boolean settingsReady, final ServerInfo server,
                                  final boolean vibrateOn, final boolean debugOn,
                                  final int sensIndex) {
        lastHb = hb;
        lastSettingsReady = settingsReady;
        lastServer = server;
        String imeLabel = imeVersion == null ? "豆包输入法 未安装" : "豆包输入法 " + imeVersion;

        boolean hookedBad = hb.found && hb.hookedKnown && !hb.hooked;
        boolean svcBad = hb.found && hb.svcKnown && !hb.svc;
        boolean fireBad = isBrokenFire(hb.fireResult);

        StatusCardView.Model m = new StatusCardView.Model();
        m.age = hb.found ? hb.ageText : "尚无记录";
        m.statValues[0] = !hb.found ? "—" : !hb.hookedKnown ? "未知" : hb.hooked ? "已挂载" : "未挂载";
        m.statValues[1] = !hb.found ? "—" : !hb.svcKnown ? "未知" : hb.svc ? "就绪" : "未就绪";
        String fireSummary = hb.fireSummary();
        m.statValues[2] = fireSummary.length() > 0 ? fireSummary : "—";

        if (hb.error != null) {
            m.tone = StatusCardView.Tone.DANGER;
            m.title = "诊断读取失败";
            m.subtitle = hb.error;
        } else if (!hb.found) {
            m.tone = StatusCardView.Tone.WARN;
            m.title = "未接入";
            m.subtitle = "在 LSPosed 中启用本模块并勾选「豆包输入法」，然后重启输入法";
        } else if (hookedBad) {
            m.tone = StatusCardView.Tone.DANGER;
            m.title = "钩子未挂载";
            m.subtitle = "豆包输入法的触摸接口已变化，手势不会触发；请更新模块";
        } else if (svcBad) {
            m.tone = StatusCardView.Tone.WARN;
            m.title = "动作通道未就绪";
            m.subtitle = "手势能识别，快捷键不会执行；重启输入法或手机后再试";
        } else if (fireBad) {
            m.tone = StatusCardView.Tone.WARN;
            m.title = "上次执行失败";
            m.subtitle = fireSummary + (hb.fireTime.length() > 0 ? " · " + hb.fireTime : "")
                    + "；动作通道可能已断开，重启输入法试试";
        } else {
            m.tone = StatusCardView.Tone.OK;
            m.title = "运行中";
            m.pulse = true;
            String apiPart = server.api.length() > 0 ? " · LSPosed API " + server.api : "";
            m.subtitle = imeLabel + apiPart
                    + (settingsReady ? "" : " · 设置通道未连接，打开 LSPosed 后重开本页");
        }
        lastTone = m.tone;
        statusCard.setModel(m);

        // 诊断卡
        boolean allGood = m.tone == StatusCardView.Tone.OK && settingsReady;
        String summary;
        int toneColor;
        if (!hb.found) {
            summary = "尚未接入";
            toneColor = palette.warning;
        } else if (m.tone == StatusCardView.Tone.OK) {
            summary = allGood ? "一切正常" : "运行正常 · 设置通道未连接";
            toneColor = allGood ? palette.success : palette.warning;
        } else {
            summary = "需要关注";
            toneColor = m.tone == StatusCardView.Tone.DANGER ? palette.danger : palette.warning;
        }
        boolean sensKnown = settingsReady;

        String[] labels = {"模块", "豆包输入法", "键盘进程", "心跳", "进程", "最近快捷键", "设置通道", "配置"};
        String[] values = new String[labels.length];
        values[0] = selfVersion + " (" + selfCode + ")";
        values[1] = imeVersion == null ? "未安装" : imeVersion;
        if (hb.found) {
            StringBuilder proc = new StringBuilder(hb.pid.length() > 0 ? hb.pid : "pid=—");
            if (hb.hookedKnown) proc.append(" · hooked=").append(hb.hooked);
            if (hb.svcKnown) proc.append(" · svc=").append(hb.svc);
            values[2] = proc.toString();
            values[3] = (hb.heartbeatTime.length() > 0 ? hb.heartbeatTime + " · " : "") + hb.ageText;
            values[4] = "共 " + hb.processCount + " 个进程写过";
        } else {
            values[2] = "无记录";
            values[3] = "无记录";
            values[4] = "无记录";
        }
        values[5] = hb.fireAction != null
                ? hb.fireSummary() + (hb.fireTime.length() > 0 ? " · " + hb.fireTime : "")
                : "还没有执行过";
        values[6] = server.channel;
        values[7] = "震动 " + (vibrateOn ? "开" : "关")
                + " · 灵敏度 " + (sensKnown ? SENS_LABELS[sensIndex] : "—")
                + " · 日志 " + (debugOn ? "开" : "关")
                + (hb.error != null ? " · 读取异常" : "");
        diagCard.setContent(summary, toneColor, labels, values);
    }

    private boolean currentPrefsBool(String key, boolean def) {
        SharedPreferences p = remotePrefs();
        if (p == null) return def;
        try {
            return p.getBoolean(key, def);
        } catch (Throwable t) {
            return def;
        }
    }

    private static boolean isBrokenFire(String result) {
        return "nochannel".equals(result) || "noresid".equals(result)
                || "exception".equals(result);
    }

    private String versionOf(String pkg) {
        try {
            return getPackageManager().getPackageInfo(pkg, 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            android.util.Log.i(TAG, pkg + " 未安装");
            return null;
        } catch (Throwable t) {
            android.util.Log.w(TAG, "读取 " + pkg + " 版本号失败：" + t);
            return null;
        }
    }

    // ------------------------------------------------------------------ 操作

    private void copyDiagnostics() {
        if (lastHb == null) refreshDiagnostics();
        SharedPreferences p = remotePrefs();
        boolean vibrate = p == null ? Config.DEFAULT_VIBRATE
                : p.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE);
        boolean debug = p == null ? Config.DEFAULT_DEBUG
                : p.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG);
        int sens = Config.sensitivityOf(p != null ? p.getString(Config.KEY_SENSITIVITY,
                Config.SENS_KEYS[Config.SENS_STANDARD]) : null);
        StringBuilder sb = new StringBuilder();
        sb.append("豆包下滑快捷键 诊断报告\n");
        sb.append("模块: ").append(selfVersion).append(" (").append(selfCode).append(")\n");
        sb.append("设备: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
                .append(" / Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("豆包输入法: ").append(versionOf(Diagnostics.IME_PKG)).append("\n");
        sb.append("状态: ").append(statusLabel(lastTone)).append("\n");
        sb.append("设置通道: ").append(lastServer.channel).append("\n");
        if (lastHb != null) {
            sb.append("键盘进程: ").append(lastHb.found
                    ? (lastHb.pid + " hooked=" + lastHb.hooked + " svc=" + lastHb.svc)
                    : "无记录").append("\n");
            sb.append("心跳: ").append(lastHb.found
                    ? (lastHb.heartbeatTime + " （" + lastHb.ageText + "）共 " + lastHb.processCount + " 个进程")
                    : "无记录").append("\n");
            sb.append("最近快捷键: ").append(lastHb.fireAction != null
                    ? lastHb.fireSummary() + " @ " + lastHb.fireTime : "还没有执行过").append("\n");
        }
        sb.append("配置: 震动=").append(vibrate ? "开" : "关")
                .append(" 灵敏度=").append(SENS_LABELS[sens])
                .append(" 日志=").append(debug ? "开" : "关").append("\n");
        sb.append("仓库: ").append(REPO);
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                snackbar.show("无法访问剪贴板", null, null);
                return;
            }
            cm.setPrimaryClip(ClipData.newPlainText("doubao-slide-diagnostics", sb.toString()));
            snackbar.show("诊断信息已复制", null, null);
        } catch (Throwable t) {
            android.util.Log.w(TAG, "复制诊断失败：" + t);
            snackbar.show("复制失败：" + t.getClass().getSimpleName(), null, null);
        }
    }

    private static String statusLabel(StatusCardView.Tone tone) {
        switch (tone) {
            case OK:
                return "运行中";
            case WARN:
                return "需要关注";
            case DANGER:
                return "异常";
            default:
                return "未知";
        }
    }

    private void onUpdateClick() {
        if (lastUpdate != null && lastUpdate.versionCode > selfCode) {
            openUrl(lastUpdate.url);
            return;
        }
        if (checkingUpdate) return;
        checkingUpdate = true;
        updateRow.setValue("检查中…");
        UpdateChecker.check(new UpdateChecker.Callback() {
            @Override
            public void onResult(final UpdateChecker.Info info, final String error) {
                checkingUpdate = false;
                if (error != null) {
                    updateRow.setValue("检查失败");
                    snackbar.show("检查更新失败：" + error, null, null);
                    return;
                }
                lastUpdate = info;
                if (info.versionCode > selfCode) {
                    updateRow.setValue("有新版 v" + info.versionName);
                    snackbar.show("发现新版本 v" + info.versionName, "下载", new Runnable() {
                        @Override
                        public void run() {
                            openUrl(info.url);
                        }
                    });
                } else {
                    updateRow.setValue("已是最新");
                    snackbar.show("已是最新版本 v" + selfVersion, null, null);
                }
            }
        });
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            android.util.Log.w(TAG, "打开链接失败：" + t);
            snackbar.show("没有可用的浏览器", null, null);
        }
    }
}
