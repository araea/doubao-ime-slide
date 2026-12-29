package app.xuan.doubaoslide;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedInterface.Chain;
import io.github.libxposed.api.XposedInterface.ExceptionMode;
import io.github.libxposed.api.XposedInterface.Hooker;
import io.github.libxposed.api.XposedInterface.Invoker;

import static app.xuan.doubaoslide.TouchCore.ACTION_CANCEL;
import static app.xuan.doubaoslide.TouchCore.ACTION_DOWN;
import static app.xuan.doubaoslide.TouchCore.ACTION_LEAVE;
import static app.xuan.doubaoslide.TouchCore.ACTION_POINTER_DOWN;
import static app.xuan.doubaoslide.TouchCore.ACTION_UP;
import static app.xuan.doubaoslide.TouchCore.CAPTURE;
import static app.xuan.doubaoslide.TouchCore.NONE;
import static app.xuan.doubaoslide.TouchCore.OWNED;
import static app.xuan.doubaoslide.TouchCore.PASS;

/**
 * 下滑快捷键的核心：在 {@code KeyboardView.nativeTouch} 上做两段式闸门。
 *
 * <p><b>手势约定</b>：按住一个字母向下滑再松手 → 执行该字母的快捷键；轻点照常打字。
 * 完整判定规则、三条不变量（引擎在归还前看不到 DOWN、补发保持原顺序与坐标、补发走
 * {@code Invoker.Type.ORIGIN}）见 {@link TouchCore} 与 docs/architecture.md。
 *
 * <p><b>v3 的执行路径</b>（每一条都为热路径省开销）：
 * <pre>
 * intercept(chain)
 *   ├─ action = chain.getArg(3)                       ← 整个钩子只读这一个参数
 *   ├─ 非 DOWN 且未处于扣住状态 → chain.proceed()      ← 绝大多数 MOVE / UP / LEAVE 到此为止
 *   ├─ DOWN：
 *   │    ├─ core.probe(w,h,x,y) → 0  → chain.proceed() ← 非映射键：不读棋盘、不读配置、不分配
 *   │    ├─ BoardGuard.kbdType() 不是字母面 → proceed  ← 只有候选键才做 JNI 读取
 *   │    └─ core.begin + 排 300ms 长按归还定时器 → 扣住
 *   ├─ UP → core.onUp → FIRE / DEAD / REPLAY / 交还引擎
 *   └─ MOVE / POINTER_DOWN → core.onEvent + core.record（定长原始数组）
 * </pre>
 *
 * <p>判定与记账全在纯 Java 的 {@link TouchCore}；本类只碰链、View、Invoker、定时器、动作与日志。
 */
final class SlideHook {

    /** 钩子到底挂上没。签名漂移时 {@link #install} 返回 false，这个值经心跳报给设置页。 */
    static volatile boolean HOOKED;

    /** 动作通道的构造钩子装上了没有；心跳里的 {@code svc=} 就是它。 */
    static volatile boolean SERVICE_READY;

    /** 本进程的「创建时心跳」只报一次（第一个 ImeService 构造时）；设置页 ping 的回报不受它限制。 */
    private static volatile boolean heartbeated;

    private static final String KEYBOARD_VIEW = "com.bytedance.android.input.keyboard.KeyboardView";
    private static final String IME_SERVICE = "com.bytedance.android.doubaoime.ImeService";

    /** 补发用的原方法调用器（跳过所有钩子链，见类注释）。 */
    private static volatile Invoker<?, Method> touchInvoker;

    /** 钩子目标是否带第 6 个参数（延迟追踪 id，1.5.6 起）。装配时定一次。 */
    private static volatile boolean traceIdArg;

    /** 钩子目标是否带第 7 个参数（deferred key，1.5.11 起）。装配时定一次。 */
    private static volatile boolean deferredKeyArg;

    /** 判定状态机 + 补发缓冲（触摸事件在 UI 线程串行到达，键盘只有一个 KeyboardView）。 */
    private static final TouchCore CORE = new TouchCore();

    /** 一次捕获手势的引擎侧上下文：目标视图、handle、时间、追踪 id、归还任务。 */
    private static final Gesture GESTURE = new Gesture();

    private SlideHook() {
    }

    /** 灵敏度档位变化（监听器 / 装配时）：交给核心，下一次按下按新阈值算。 */
    static void applySensitivity(int sens) {
        CORE.setSensitivity(sens);
    }

    /**
     * @return 是否连输入连接也接好了。触摸钩子装不上直接 false（模块不启用）；
     *         触摸钩子装上但 ImeService 监听失败时也返回 false。
     */
    static boolean install(XposedInterface xp, ClassLoader classLoader) {
        CORE.setSensitivity(Log.SENSITIVITY);
        // 先挂 ImeService 的构造钩子：它带来动作通道的输入连接，以及能往模块 App 报心跳的 Context。
        boolean serviceReady = hookImeService(xp, classLoader);
        SERVICE_READY = serviceReady;

        Class<?> keyboardView = XposedEntry.findClass(classLoader, KEYBOARD_VIEW);
        if (keyboardView == null) {
            Log.w("找不到 " + KEYBOARD_VIEW + "，模块未挂载");
            return false;
        }

        Method target = findNativeTouch(keyboardView);
        if (target == null) {
            Log.w("找不到 nativeTouch 的 5/6/7 参签名，模块未挂载"
                    + "——豆包输入法可能已升级，钩子目标变了");
            return false;
        }

        try {
            Class<?>[] params = target.getParameterTypes();
            traceIdArg = HookSignature.hasTraceId(params);
            deferredKeyArg = HookSignature.hasDeferredKey(params);
            Invoker<?, Method> invoker = xp.getInvoker(target);
            invoker.setType(Invoker.Type.ORIGIN);
            touchInvoker = invoker;
            xp.hook(target)
                    .setExceptionMode(ExceptionMode.PROTECTIVE)
                    .intercept(TOUCH_HOOKER);
            HOOKED = true;
        } catch (Throwable t) {
            Log.e("挂载 nativeTouch 失败", t);
            return false;
        }

        if (serviceReady) {
            Log.always("手势闸门就绪：C 复制 / V 粘贴 / X 剪切 / A 全选 / Z 撤销");
        } else {
            Log.w("手势钩子已装，动作通道未接上：手势会被判出来，但快捷键不会执行");
        }
        return serviceReady;
    }

    private static Method findNativeTouch(Class<?> keyboardView) {
        for (Method method : keyboardView.getDeclaredMethods()) {
            if (!"nativeTouch".equals(method.getName())) {
                continue;
            }
            if (HookSignature.isNativeTouch(method.getParameterTypes())) {
                return method;
            }
        }
        return null;
    }

    /**
     * 调一次 {@code nativeTouch}，按钩子目标的实际参数个数决定要不要补第 6 / 第 7 个。
     * 补发照抄原事件的追踪 id 与 deferred key；走 {@link Invoker.Type#ORIGIN} 跳过所有钩子。
     */
    private static void invokeTouch(View view, long handle,
                                    int x, int y, int action, long time, long trace,
                                    int deferredKey)
            throws IllegalAccessException, InvocationTargetException {
        Invoker<?, Method> invoker = touchInvoker;
        if (invoker == null) {
            throw new IllegalStateException("nativeTouch 调用器未就绪");
        }
        if (deferredKeyArg) {
            invoker.invoke(view, handle, x, y, action, time, trace, deferredKey);
        } else if (traceIdArg) {
            invoker.invoke(view, handle, x, y, action, time, trace);
        } else {
            invoker.invoke(view, handle, x, y, action, time);
        }
    }

    /** 事件里第 6 个参数（延迟追踪 id）；5 参版本返回 0。 */
    private static long traceIdOf(Chain chain) {
        if (!traceIdArg) {
            return 0L;
        }
        Object value = chain.getArg(5);
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    /** 事件里第 7 个参数（deferred key）；6 参及更早版本返回 0。 */
    private static int deferredKeyOf(Chain chain) {
        if (!deferredKeyArg) {
            return 0;
        }
        Object value = chain.getArg(6);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    /**
     * 记住 ImeService 实例，动作层靠它拿输入连接；顺手报一次心跳。
     * 豆包会同时留不止一个实例，只有被绑定的那个有连接（实测），所以都留下挨个问。
     */
    private static boolean hookImeService(XposedInterface xp, ClassLoader classLoader) {
        Class<?> service = XposedEntry.findClass(classLoader, IME_SERVICE);
        if (service == null) {
            Log.w("找不到 " + IME_SERVICE + "，快捷键将找不到输入连接");
            return false;
        }
        int hooked = 0;
        for (Constructor<?> ctor : service.getDeclaredConstructors()) {
            try {
                xp.hook(ctor)
                        .setExceptionMode(ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            Object result = chain.proceed();
                            Actions.captureService(chain.getThisObject());
                            return result;
                        });
                hooked++;
            } catch (Throwable t) {
                Log.e("监听 ImeService 构造函数失败", t);
            }
        }
        if (hooked == 0) {
            return false;
        }

        // 心跳要等 Context 真正可用再发：构造钩子里的 ImeService 还没 attachBaseContext，
        // 调 getContentResolver() 会 NPE（实测）。onCreate 在 attach 之后由系统调用。
        try {
            Method onCreate = service.getMethod("onCreate");
            xp.hook(onCreate)
                    .setExceptionMode(ExceptionMode.PROTECTIVE)
                    .intercept(chain -> {
                        Object result = chain.proceed();
                        maybeHeartbeat(chain.getThisObject());
                        return result;
                    });
        } catch (NoSuchMethodException e) {
            Log.w("找不到 ImeService.onCreate，心跳改在首次按键时报");
        } catch (Throwable t) {
            Log.e("监听 ImeService.onCreate 失败", t);
        }
        return true;
    }

    /** 本进程只报一次心跳；不是 Context 或已报过就跳过。 */
    private static void maybeHeartbeat(Object instance) {
        if (!(instance instanceof Context)) {
            return;
        }
        Log.rememberContext((Context) instance);
        if (heartbeated) {
            return;
        }
        heartbeated = true;
        Log.heartbeat((Context) instance, XposedEntry.processName(), HOOKED, SERVICE_READY);
    }

    /**
     * 触摸钩子。返回 true = 扣住（不调 {@code chain.proceed()}，原方法返回 void 所以返回 null）；
     * 返回 false = 放行（照常 proceed）。处理异常时清干净状态并把这一下交回引擎。
     */
    private static final Hooker TOUCH_HOOKER = new Hooker() {
        @Override
        public Object intercept(Chain chain) throws Throwable {
            try {
                if (handle(chain)) {
                    return null;
                }
            } catch (Throwable t) {
                // 三件缺一不可：撤任务（否则排队的归还用旧坐标补发幽灵按住）、
                // 重置核心（否则后续事件仍被当成扣着的）、重置手势（否则 UP 时把 null 送进动作层）。
                Log.e("手势处理异常，交回引擎", t);
                cancelHandBack();
                CORE.reset();
                GESTURE.reset();
            }
            return chain.proceed();
        }
    };

    /**
     * @return true = 扣住（不要调用原方法）；false = 放行
     */
    private static boolean handle(Chain chain) throws Throwable {
        int action = ((Number) chain.getArg(3)).intValue();
        boolean debug = Log.DEBUG;
        if (debug) {
            debugEvent(chain, action);
        }
        if (action == ACTION_DOWN) {
            return onDown(chain, debug);
        }
        TouchCore core = CORE;
        if (!core.tracking()) {
            return false;                   // 空闲：DOWN 之外的一切事件放行（只读了一个参数）
        }
        int x = ((Number) chain.getArg(1)).intValue();
        int y = ((Number) chain.getArg(2)).intValue();
        if (action == ACTION_UP) {
            return onUp(chain, x, y);
        }
        if (action == ACTION_LEAVE) {
            return core.onLeave() == CAPTURE;   // LEAVE 永远不改状态、不进补发缓冲
        }
        int verdict = core.onEvent(action, x, y);
        if (verdict == CAPTURE) {
            core.record(action, x, y, ((Number) chain.getArg(4)).longValue(),
                    traceIdOf(chain), deferredKeyOf(chain));
            if (debug) {
                Log.i("扣住 MOVE action=" + action + " " + x + "," + y);
                if (action == ACTION_POINTER_DOWN) {
                    Log.i("多指输入：本次手势不判快捷键");
                }
            }
            return true;
        }
        if (verdict == OWNED && debug) {
            Log.i("长按选字：横向拖动交给引擎 " + x + "," + y + " maxDy=" + core.maxDy());
        }
        return false;
    }

    /** 只在详细日志开启时调用：v2 的逐事件标定行。 */
    private static void debugEvent(Chain chain, int action) {
        long handle = ((Number) chain.getArg(0)).longValue();
        int x = ((Number) chain.getArg(1)).intValue();
        int y = ((Number) chain.getArg(2)).intValue();
        Log.i("事件 action=" + action + " handle=" + handle + " " + x + "," + y
                + " deferred=" + CORE.tracking());
    }

    private static boolean onDown(Chain chain, boolean debug) {
        Object self = chain.getThisObject();
        if (!(self instanceof View)) {
            return false;
        }
        View view = (View) self;
        int x = ((Number) chain.getArg(1)).intValue();
        int y = ((Number) chain.getArg(2)).intValue();
        TouchCore core = CORE;

        // 上一条事件流丢了 UP 的残局：旧归还任务先撤掉，状态清干净
        cancelHandBack();
        if (core.tracking()) {
            core.reset();
            GESTURE.reset();
        }
        Log.tickDown();                     // 每 512 次按下兜底重读一次配置

        int w = view.getWidth();
        int h = view.getHeight();
        int act = core.probe(w, h, x, y);
        if (debug) {
            int kbd = BoardGuard.kbdType();
            boolean lb = BoardGuard.isLetterBoard(kbd);
            char letter = lb ? Geometry.letterAt(x, y, w, h) : 0;
            Log.i("DOWN " + x + "," + y + " view=" + w + "x" + h + " kbd=" + kbd
                    + (lb ? " 字母=" + letter : ""));
        }
        if (act == NONE) {
            return false;                   // 非映射键：零 JNI、零反射、零配置读
        }
        // 候选键才问棋盘：数字 / 符号面的同一位置可能压着映射键
        if (!BoardGuard.isLetterBoard(BoardGuard.kbdType())) {
            return false;
        }
        if (!heartbeated) {
            Context ctx = view.getContext();
            Log.rememberContext(ctx);
            maybeHeartbeat(ctx);
        }
        core.begin(act, x, y);
        GESTURE.begin(view, ((Number) chain.getArg(0)).longValue(), x, y,
                ((Number) chain.getArg(4)).longValue(), act, traceIdOf(chain), deferredKeyOf(chain));
        scheduleHandBack(view);
        if (debug) {
            Log.i("扣住 DOWN " + x + "," + y + " 字母=" + core.letter() + " (" + w + "x" + h + ")");
        }
        return true;                        // 扣住：引擎看不到这次按下
    }

    private static boolean onUp(Chain chain, int x, int y) {
        cancelHandBack();
        int verdict = CORE.onUp(x, y);
        if (verdict == PASS || verdict == OWNED) {
            GESTURE.reset();
            return false;                   // 不是快捷键：UP 放行给引擎
        }
        finish(chain, x, y, ((Number) chain.getArg(4)).longValue(), verdict);
        return true;                        // 无论哪种结局，这一下 UP 都不交给引擎
    }

    /** 抬手之后按判定结论收尾：触发动作、明确作废、整段补发。 */
    private static void finish(Chain chain, int x, int y, long time, int verdict) {
        TouchCore core = CORE;
        Gesture g = GESTURE;
        boolean handed = core.handedBack();
        Object self = chain.getThisObject();
        View view = self instanceof View ? (View) self : null;
        int actionId = core.actionId();

        switch (verdict) {
            case TouchCore.FIRE: {
                if (view != null) {
                    Actions.haptic(view);
                }
                boolean ok = Actions.perform(actionId);
                Log.fire(actionId, Actions.LAST_RESULT);
                if (Log.DEBUG) {
                    Log.i("手势 " + core.letter() + " -> " + TouchCore.nameOf(actionId) + " ok=" + ok
                            + " dy=" + core.maxDy() + " (fire>" + core.firePx() + ")"
                            + (handed ? " 归还后触发" : ""));
                }
                if (handed) {
                    revokeComposition(view, x, y, time, g, deferredKeyOf(chain));
                }
                break;
            }
            case TouchCore.DEAD: {
                if (Log.DEBUG) {
                    Log.i("手势作废：dy=" + core.maxDy() + " 在 " + core.gatePx()
                            + " 与 " + core.firePx() + " 之间");
                }
                if (handed) {
                    revokeComposition(view, x, y, time, g, deferredKeyOf(chain));
                }
                break;
            }
            case TouchCore.REPLAY: {
                replayGesture(view, x, y, time, g, !handed,
                        traceIdOf(chain), deferredKeyOf(chain));
                break;
            }
            default:
                break;
        }

        GESTURE.reset();
        CORE.reset();
    }

    /**
     * 按住到点后把这一次按下补发给引擎，让它的 native 长按计时器启动。
     * 时间基准不拿来比较：定时器负责时序，{@link TouchCore#onHandBack()} 只负责「现在还该不该归还」。
     */
    private static void scheduleHandBack(final View view) {
        final Gesture g = GESTURE;
        Runnable task = g.handBackTask;
        if (task == null) {
            task = new Runnable() {
                @Override
                public void run() {
                    if (!g.deferredGenerationValid()) {
                        return;             // 这一下早就结束了，队列里剩的是旧任务
                    }
                    if (!CORE.onHandBack()) {
                        return;             // 已经在往下滑、或者多指：不归还
                    }
                    handBack(g.view, g.handle, CORE.x0(), CORE.y0(), g.downTime,
                            g.traceId, g.deferredKey);
                }
            };
            g.handBackTask = task;
        }
        g.handBackGeneration = g.generation;
        g.handBack = task;
        if (!view.postDelayed(task, TouchCore.HAND_BACK_MS)) {
            g.handBack = null;
            Log.w("归还任务未能排队（视图可能已 detach），这次长按浮层不会出现");
        }
    }

    /** 抬手时撤掉还没跑到的归还任务。 */
    private static void cancelHandBack() {
        Runnable task = GESTURE.handBack;
        if (task == null) {
            return;
        }
        GESTURE.handBack = null;
        View view = GESTURE.view;
        if (view != null) {
            view.removeCallbacks(task);
        }
    }

    /** 把这一次按下补发给引擎（带原始时间戳；注意 1.5.6 的 JNI 桥会丢弃时间戳改用现场时间）。 */
    private static void handBack(View view, long handle, int x0, int y0,
                                 long downTime, long trace, int deferredKey) {
        if (touchInvoker == null || view == null) {
            return;
        }
        try {
            invokeTouch(view, handle, x0, y0, ACTION_DOWN, downTime, trace, deferredKey);
            if (Log.DEBUG) {
                Log.i("长按归还：" + CORE.letter() + " 引擎开始长按计时");
            }
        } catch (Throwable t) {
            Log.e("长按归还失败，这一下继续按原规则处理", t);
        }
    }

    /** 撤回引擎里的预编辑（只在「引擎只见过 DOWN」时可靠，所以归还后 MOVE 仍扣住不转发）。 */
    private static void revokeComposition(View view, int x, int y, long time,
                                          Gesture g, int deferred) {
        if (touchInvoker == null || view == null) {
            return;
        }
        try {
            invokeTouch(view, g.handle, x, y, ACTION_CANCEL, time, g.traceId, deferred);
            if (Log.DEBUG) {
                Log.i("撤回预编辑：" + CORE.letter() + "（CANCEL）");
            }
        } catch (Throwable t) {
            Log.e("撤回预编辑失败，字母可能留在引擎组合区", t);
        }
    }

    /**
     * 把扣下的整段手势补发给引擎：原坐标、原时间、原顺序。
     * 已经归还过的手势（sendDown=false）引擎手里本来就有 DOWN，只补后半段。
     */
    private static void replayGesture(View view, int x, int y, long time, Gesture g,
                                      boolean sendDown, long upTrace, int upDeferred) {
        TouchCore core = CORE;
        if (touchInvoker == null || view == null) {
            Actions.commitLetter(core.letter());    // 没有补发通道，至少把字母提交出去
            return;
        }

        boolean engineHasDown = !sendDown;
        try {
            if (sendDown) {
                invokeTouch(view, g.handle, core.x0(), core.y0(), ACTION_DOWN, g.downTime,
                        g.traceId, g.deferredKey);
                engineHasDown = true;
            }
            int n = core.moveCount();
            for (int i = 0; i < n; i++) {
                invokeTouch(view, g.handle, core.moveX(i), core.moveY(i),
                        core.moveAction(i), core.moveTime(i),
                        core.moveTrace(i), core.moveDeferredKey(i));
            }
            invokeTouch(view, g.handle, x, y, ACTION_UP, time, upTrace, upDeferred);
            if (Log.DEBUG) {
                Log.i("补发手势：" + core.letter() + " moves=" + n + " dy=" + (y - core.y0())
                        + (sendDown ? "" : " 后半段"));
            }
        } catch (Throwable t) {
            if (engineHasDown) {
                // DOWN 已送出而后续事件没送全：不再补别的事件（任何补偿都可能把字母提交两次）。
                Log.e("补发手势失败，引擎可能残留一次按下", t);
            } else {
                Log.e("补发 DOWN 失败，改为直接提交字母", t);
                Actions.commitLetter(core.letter());
            }
        }
    }

    /** 一次捕获手势的引擎侧上下文。判定状态与补发缓冲都在 {@link TouchCore}。 */
    private static final class Gesture {
        long handle;
        long downTime;
        long traceId;
        int deferredKey;
        View view;
        Runnable handBack;
        /** 复用的归还任务与它所属的手势生成号。 */
        Runnable handBackTask;
        int handBackGeneration;
        /** 每按一次加一；队列里的旧归还任务靠它认出自己已经过期。 */
        int generation;

        boolean deferredGenerationValid() {
            return handBackGeneration == generation;
        }

        void begin(View view, long handle, int x, int y, long time, int actionId,
                   long traceId, int deferredKey) {
            this.view = view;
            this.generation++;
            this.handBack = null;
            this.handle = handle;
            this.downTime = time;
            this.traceId = traceId;
            this.deferredKey = deferredKey;
        }

        /** 清空上下文：generation++ 让排队中的旧归还任务作废，view=null 放掉长期强引用。 */
        void reset() {
            generation++;
            traceId = 0L;
            deferredKey = 0;
            handBack = null;
            view = null;
        }
    }
}
