package app.xuan.doubaoslide;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Process;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.libxposed.api.XposedInterface;

/**
 * 模块日志与诊断上报。
 *
 * <p>{@link #DEBUG} / {@link #VIBRATE} / {@link #SENSITIVITY} 是设置页写、注入进程读的运行时开关：
 * 装配时读一次，之后由远程配置的变更监听器就地更新（volatile 写）。热路径只读这几个 volatile，
 * <b>不再每次按下读 SharedPreferences</b>（v2 的 {@code Log.refresh()} 每根手指都要做 3 次同步
 * 表查找）。万一监听器没触发，{@link #tickDown()} 每 512 次按下仍会兜底重读一次（摊薄后每次
 * 按下只有一个自增与位与）。
 *
 * <p>诊断（心跳 / 执行结果）走 {@link DiagReceiver}：注入进程发显式组件广播，带回远程配置里
 * 的令牌，App 侧校验后交给 {@link DiagStore}。设置页打开时会写 {@link Config#KEY_DIAG_PING}，
 * 框架把它转发给注入进程，这里收到就立刻回报一次当前状态。
 */
final class Log {

    static volatile boolean DEBUG = Config.DEFAULT_DEBUG;

    /** 触发快捷键时的震动反馈开关，设置页写、注入侧读。 */
    static volatile boolean VIBRATE = Config.DEFAULT_VIBRATE;

    /** 灵敏度档位（{@link Config#SENS_STEADY} / {@link Config#SENS_STANDARD} / {@link Config#SENS_QUICK}）。 */
    static volatile int SENSITIVITY = Config.SENS_STANDARD;

    private static final String TAG = "[DoubaoSlide] ";
    private static final String TAG_NAME = "DoubaoSlide";

    /** {@link #once} 已经打过的 key。预期内的失败不该每次触摸都刷屏。 */
    private static final Set<String> ONCE = Collections.synchronizedSet(new HashSet<String>());

    /** 框架接口；为 null 表示模块还没绑定（模块 App 进程里不会绑定）。 */
    private static volatile XposedInterface module;

    /** 远程配置（注入侧只读）；为 null 表示还没取过。 */
    private static volatile SharedPreferences remotePrefs;

    /** 取远程配置失败（框架不支持 / 异常）之后不再重试。 */
    private static volatile boolean prefsUnavailable;

    /** 是否已经挂上「设置页查询」监听。 */
    private static volatile boolean listenerRegistered;

    /** 注入进程的 Context；由钩子里拿到后记下来，供广播使用。 */
    private static volatile Context appCtx;

    /** 最近一次快捷键执行行；设置页查询时重报一次，App 没在运行时漏掉的也能补上。 */
    private static volatile String lastFireLine;

    /** 热路径上的按下计数，只在 UI 线程读写；用于 Nth 次兜底重读配置。 */
    private static int downTick;

    /** 诊断上报的单线程写队列：唯一一条，守护线程，进程退出时不拖住。 */
    private static final ExecutorService WRITER = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "doubao-slide-diag");
            t.setDaemon(true);
            return t;
        }
    });

    /** 已排队未写完的条数。用来给写线程一个上限，别让积压无限增长。 */
    private static final AtomicInteger PENDING = new AtomicInteger();

    private static final int MAX_PENDING = 8;

    private Log() {
    }

    /** 绑定框架接口。只能在注入进程（{@code onPackageReady}）里调。 */
    static void bind(XposedInterface xp) {
        module = xp;
    }

    /** 记下一个可用的 Context（ImeService / 键盘视图）。 */
    static void rememberContext(Context c) {
        if (c != null) {
            appCtx = c;
        }
    }

    /**
     * 取远程配置（只取一次）。远程配置在注入侧是框架维护的内存副本，读它不产生 IPC。
     * 读不到就沿用当前值——设置坏了不该让键盘变哑。
     */
    private static void ensurePrefs() {
        if (remotePrefs != null || prefsUnavailable) {
            return;
        }
        XposedInterface xp = module;
        if (xp == null) {
            return;
        }
        synchronized (Log.class) {
            if (remotePrefs != null || prefsUnavailable) {
                return;
            }
            try {
                if ((xp.getFrameworkProperties() & XposedInterface.PROP_CAP_REMOTE) == 0) {
                    prefsUnavailable = true;
                    once("config-read", "框架不支持远程配置，沿用当前值 DEBUG=" + DEBUG);
                    return;
                }
                remotePrefs = xp.getRemotePreferences(Config.PREFS);
            } catch (Throwable t) {
                prefsUnavailable = true;
                once("config-read", "读设置失败，沿用当前值 DEBUG=" + DEBUG + "：" + t);
            }
        }
    }

    /** 读一次设置（装配时、监听器兜底时调用，不在每次按下时调用）。 */
    static void refresh() {
        ensurePrefs();
        SharedPreferences p = remotePrefs;
        if (p == null) {
            return;
        }
        try {
            DEBUG = p.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG);
            VIBRATE = p.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE);
            int sens = Config.sensitivityOf(
                    p.getString(Config.KEY_SENSITIVITY, Config.SENS_KEYS[Config.SENS_STANDARD]));
            SENSITIVITY = sens;
            SlideHook.applySensitivity(sens);
        } catch (Throwable t) {
            prefsUnavailable = true;
            once("config-read", "读设置失败，沿用当前值 DEBUG=" + DEBUG + "：" + t);
        }
    }

    /** 热路径兜底：每 512 次按下重读一次配置（监听器正常时它永远不会改变任何值）。 */
    static void tickDown() {
        if ((++downTick & 0x1FF) != 0) {
            return;
        }
        refresh();
    }

    /**
     * 挂上「设置页查询」监听：设置页写 {@link Config#KEY_DIAG_PING} 时立刻回报当前状态。
     * 装配完成后调一次。
     */
    static void attachPrefs() {
        ensurePrefs();
        final SharedPreferences p = remotePrefs;
        if (p == null || listenerRegistered) {
            return;
        }
        synchronized (Log.class) {
            if (listenerRegistered) {
                return;
            }
            try {
                p.registerOnSharedPreferenceChangeListener(
                        new SharedPreferences.OnSharedPreferenceChangeListener() {
                            @Override
                            public void onSharedPreferenceChanged(SharedPreferences sp, String key) {
                                if (Config.KEY_DIAG_PING.equals(key)) {
                                    reportStatus();
                                } else if (Config.KEY_DEBUG.equals(key)) {
                                    DEBUG = sp.getBoolean(Config.KEY_DEBUG, Config.DEFAULT_DEBUG);
                                } else if (Config.KEY_VIBRATE.equals(key)) {
                                    VIBRATE = sp.getBoolean(Config.KEY_VIBRATE, Config.DEFAULT_VIBRATE);
                                } else if (Config.KEY_SENSITIVITY.equals(key)) {
                                    int sens = Config.sensitivityOf(sp.getString(
                                            Config.KEY_SENSITIVITY,
                                            Config.SENS_KEYS[Config.SENS_STANDARD]));
                                    SENSITIVITY = sens;
                                    SlideHook.applySensitivity(sens);
                                }
                            }
                        });
                listenerRegistered = true;
            } catch (Throwable t) {
                once("config-listen", "挂设置监听失败，设置页打开时不会主动回报：" + t);
            }
        }
    }

    /**
     * 注入进程里可用的 Context：优先记下来的那个，其次 Application，最后才是 ImeService
     * 实例（它构造时还没 attach，不能当 Context 用，所以排最后）。
     */
    private static Context appContext() {
        Context c = appCtx;
        if (c != null) {
            return c;
        }
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app instanceof Context) {
                appCtx = (Context) app;
                return appCtx;
            }
        } catch (Throwable t) {
            once("app-context", "取 Application 上下文失败：" + t);
        }
        c = Actions.contextOf();
        if (c != null) {
            appCtx = c;
        }
        return c;
    }

    /** 设置页打开时（框架转发 ping）立刻回报一次当前状态。 */
    private static void reportStatus() {
        Context ctx = appContext();
        if (ctx == null) {
            once("report-nocontext", "收到设置页查询但拿不到 Context，本次不回报");
            return;
        }
        heartbeat(ctx, XposedEntry.processName(), SlideHook.HOOKED, SlideHook.SERVICE_READY);
        String last = lastFireLine;
        if (last != null) {
            submit(ctx, Config.DIAG_FIRE, last,
                    "fire-log", "写执行结果失败，设置页的「最近快捷键」会不准：");
        }
    }

    /**
     * 记一行心跳，供设置页显示「最近注入」。第三段 {@code hooked=} 是"钩子挂上了吗"，
     * 第四段 {@code svc=} 是"动作通道接上了吗"。
     */
    static void heartbeat(Context ctx, String processName, boolean hooked, boolean svc) {
        if (ctx == null) {
            return;
        }
        String line = System.currentTimeMillis() + " " + processName
                + " pid=" + Process.myPid()
                + " hooked=" + hooked + " svc=" + svc;
        submit(ctx, Config.DIAG_HEARTBEAT, line,
                "heartbeat", "写心跳失败，设置页的「最近注入」会不准：");
    }

    /** 记一行快捷键执行结果，供设置页判断「模块还可用吗」。 */
    static void fire(int actionId, String result) {
        String line = System.currentTimeMillis() + " " + TouchCore.nameOf(actionId) + " result=" + result;
        lastFireLine = line;
        Context ctx = Actions.contextOf();
        if (ctx == null) {
            once("fire-log", "没有上下文，执行结果未上报：" + line);
            return;
        }
        submit(ctx, Config.DIAG_FIRE, line,
                "fire-log", "写执行结果失败，设置页的「最近快捷键」会不准：");
    }

    /**
     * 把一行诊断丢给后台线程发给模块 App。积压到上限说明队列在堵，这时宁可丢一行诊断。
     */
    private static void submit(final Context ctx, final String kind, final String line,
                               final String onceKey, final String onceMsg) {
        if (PENDING.get() >= MAX_PENDING) {
            return;
        }
        PENDING.incrementAndGet();
        try {
            WRITER.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (DEBUG) {
                            Log.i("诊断上报 " + kind + "：" + line);
                        }
                        SharedPreferences p = remotePrefs;
                        String token = p != null
                                ? p.getString(Config.KEY_DIAG_TOKEN, null) : null;
                        if (token == null) {
                            once("diag-token", "还没有诊断令牌（打开一次设置页后生成），本次不上报 "
                                    + kind);
                            return;
                        }
                        Intent intent = new Intent();
                        intent.setClassName(Config.PKG, Config.DIAG_RECEIVER);
                        // 模块 App 刚装完 / 被强制停止时处于 stopped 状态，默认收不到广播。
                        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
                        intent.putExtra(Config.DIAG_EXTRA_KIND, kind);
                        intent.putExtra(Config.DIAG_EXTRA_LINE, line);
                        intent.putExtra(Config.DIAG_EXTRA_TOKEN, token);
                        ctx.sendBroadcast(intent);
                    } catch (Throwable t) {
                        once(onceKey, onceMsg + t);
                    } finally {
                        PENDING.decrementAndGet();
                    }
                }
            });
        } catch (Throwable t) {
            PENDING.decrementAndGet();
            once(onceKey, onceMsg + t);
        }
    }

    static void i(String msg) {
        if (DEBUG) {
            write(android.util.Log.INFO, TAG + msg, null);
        }
    }

    /** 始终输出的生命周期行：用来确认模块真的注入了这个进程。 */
    static void always(String msg) {
        write(android.util.Log.INFO, TAG + msg, null);
    }

    static void w(String msg) {
        write(android.util.Log.WARN, TAG + "W " + msg, null);
    }

    /** 只打一次的警告（给预期内、会反复发生的失败用）。 */
    static void once(String key, String msg) {
        if (ONCE.add(key)) {
            write(android.util.Log.WARN, TAG + "W " + msg, null);
        }
    }

    /** 异常。消息一行，堆栈作为 Throwable 一起交给框架。 */
    static void e(String msg, Throwable t) {
        write(android.util.Log.ERROR, TAG + "E " + msg, t);
    }

    private static void write(int priority, String msg, Throwable t) {
        XposedInterface xp = module;
        if (xp == null) {
            return;
        }
        try {
            if (t != null) {
                xp.log(priority, TAG_NAME, msg, t);
            } else {
                xp.log(priority, TAG_NAME, msg);
            }
        } catch (Throwable logFail) {
            android.util.Log.e(TAG_NAME, msg, logFail);
        }
    }
}
