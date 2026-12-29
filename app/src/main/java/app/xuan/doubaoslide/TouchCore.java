package app.xuan.doubaoslide;

/**
 * v3 热路径核心：手势判定状态机 + 补发缓冲。纯 Java，不 import Android、不碰反射、零分配。
 *
 * <p>与 v2 的 {@code GestureGate + SlideHook.dispatch + SlideHook.Gesture} 判定等价
 * （判定表逐条沿用 {@code acceptance.md} 与单测），区别在成本模型：
 * <ul>
 *   <li><b>坐标 → 动作</b>：{@link TouchPlan} 的整数查表，取代浮点几何 + {@code HashMap}；</li>
 *   <li><b>不做任何「每次按下」的全局状态读写</b>：配置变化走监听器写 volatile，热路径只读；</li>
 *   <li><b>动作是 int</b>（{@link #COPY} 等），不再比较字符串、不再装箱；</li>
 *   <li><b>非候选键零分支</b>：{@link #probe} 返回 0 时调用方直接放行，不读棋盘、不读配置；</li>
 *   <li><b>补发缓冲常驻</b>：定长原始数组，容量 512，不扩容、不分配。</li>
 * </ul>
 *
 * <p>本类只做判定与记账；调用引擎、执行动作、排定时器都在 {@code SlideHook}。
 */
final class TouchCore {

    // ---- 引擎事件动作码（与 nativeTouch 的 action 参数一致） ----
    static final int ACTION_DOWN = 0;
    static final int ACTION_UP = 1;
    static final int ACTION_MOVE = 2;
    static final int ACTION_CANCEL = 3;
    static final int ACTION_POINTER_DOWN = 5;
    static final int ACTION_LEAVE = -1;

    // ---- 快捷键动作 id（表里存的就是它） ----
    static final int NONE = 0;
    static final int COPY = 1;
    static final int PASTE = 2;
    static final int CUT = 3;
    static final int SELECT_ALL = 4;
    static final int UNDO = 5;
    /** 下标即动作 id；0 号没有名字。 */
    static final String[] ACTION_NAMES = {null, "copy", "paste", "cut", "selectAll", "undo"};
    /** 下标即动作 id；捕获的键只会是这五个字母。 */
    static final char[] ACTION_LETTERS = {0, 'c', 'v', 'x', 'a', 'z'};

    // ---- 判定结论 ----
    /** 放行给引擎。 */
    static final int PASS = 0;
    /** 扣住，继续等后续事件。 */
    static final int CAPTURE = 1;
    /** 抬手触发快捷键。 */
    static final int FIRE = 2;
    /** 抬手作废（死区）：不打字也不触发。 */
    static final int DEAD = 3;
    /** 抬手整段补发。 */
    static final int REPLAY = 4;
    /** 归还后开始横拖：这一下从此归引擎，不触发也不补发。 */
    static final int OWNED = 5;

    /** 按住多久没滑过触发线就把这次按下归还引擎（让原生长按浮层出现）。 */
    static final long HAND_BACK_MS = 300L;

    /** 补发缓冲容量。 */
    static final int MAX_MOVES = 512;

    /** 字母 → 动作 id。只在构建 {@link TouchPlan} 时调用（不在热路径）。 */
    static byte actionOfChar(char c) {
        switch (c) {
            case 'c': return COPY;
            case 'v': return PASTE;
            case 'x': return CUT;
            case 'a': return SELECT_ALL;
            case 'z': return UNDO;
            default: return NONE;
        }
    }

    static char letterOf(int actionId) {
        return actionId > 0 && actionId < ACTION_LETTERS.length ? ACTION_LETTERS[actionId] : 0;
    }

    static String nameOf(int actionId) {
        return actionId > 0 && actionId < ACTION_NAMES.length ? ACTION_NAMES[actionId] : null;
    }

    // ------------------------------------------------------------------ 配置

    /** 当前灵敏度档位（{@link Config#SENS_* }）。监听器改它，热路径只读。 */
    private volatile int sens = Config.SENS_STANDARD;

    /** 当前(视图尺寸, 灵敏度)对应的计划；尺寸或灵敏度变化时重建。 */
    private volatile TouchPlan plan;

    void setSensitivity(int sensitivity) {
        if (sensitivity != sens) {
            sens = sensitivity;
        }
    }

    // ------------------------------------------------------------------ 手势状态（UI 线程串行访问）

    private boolean deferred;
    private boolean multi;
    private boolean handedBack;
    private boolean engineOwned;
    private int x0;
    private int y0;
    private int maxDy;
    private int curDx;
    private int actionId;
    private int firePx;
    private int gatePx;
    private int pickPx;
    private int moveCount;
    private boolean overflowed;

    private final int[] moveX = new int[MAX_MOVES];
    private final int[] moveY = new int[MAX_MOVES];
    private final int[] moveAction = new int[MAX_MOVES];
    private final long[] moveTime = new long[MAX_MOVES];
    private final long[] moveTrace = new long[MAX_MOVES];
    private final int[] moveDeferredKey = new int[MAX_MOVES];

    // ------------------------------------------------------------------ 按下

    /**
     * 按下分类（热路径第一步）：返回按下点绑定的动作 id，非映射键返回 0。
     *
     * <p>不读配置、不读棋盘、不分配。视口尺寸或灵敏度变了才重建查表（约 4.5 KB，微秒级）。
     */
    int probe(int w, int h, int x, int y) {
        if (w <= 0 || h <= 0) {
            return NONE;
        }
        TouchPlan p = plan;
        if (p == null || p.w != w || p.h != h || p.sens != sens) {
            p = rebuild(w, h);
        }
        return p.actionAt(x, y);
    }

    private TouchPlan rebuild(int w, int h) {
        TouchPlan p = TouchPlan.compile(w, h, sens);
        plan = p;
        return p;
    }

    /**
     * 按下并确认要扣住（调用方已完成棋盘守卫）。
     *
     * @return 动作 id（> 0）
     */
    int begin(int action, int x, int y) {
        TouchPlan p = plan;
        deferred = true;
        multi = false;
        handedBack = false;
        engineOwned = false;
        maxDy = 0;
        curDx = 0;
        moveCount = 0;
        overflowed = false;
        actionId = action;
        x0 = x;
        y0 = y;
        firePx = p != null ? p.firePx : 1;
        gatePx = p != null ? p.gatePx : 1;
        pickPx = p != null ? p.pickPx : 1;
        return action;
    }

    /** 这一下是不是我们扣住的。 */
    boolean tracking() {
        return deferred;
    }

    // ------------------------------------------------------------------ 中间事件

    /**
     * MOVE / POINTER_DOWN / CANCEL 的判定（调用方已确认 {@link #tracking()} 为真、且不是 LEAVE）。
     *
     * <p>返回 {@link #CAPTURE} 时调用方必须再调 {@link #record}；返回 {@link #OWNED} 或
     * {@link #PASS} 时不记录。
     */
    int onEvent(int action, int x, int y) {
        if (!deferred) {
            return PASS;
        }
        if (action == ACTION_POINTER_DOWN) {
            multi = true;                    // 坐标归属不可信，位移不再累计
        }
        if (!multi) {
            track(x, y);
        }
        if (handedBack && !engineOwned
                && Math.abs(curDx) >= pickPx && Math.abs(curDx) > Math.abs(maxDy)) {
            engineOwned = true;              // 长按浮层里横拖选字：这一下归引擎
            deferred = false;
            return OWNED;
        }
        return CAPTURE;
    }

    /** 记一条要补发的中间事件（仅在 {@link #onEvent} 返回 CAPTURE 后调用）。 */
    void record(int action, int x, int y, long time, long trace, int deferredKey) {
        if (moveCount >= MAX_MOVES) {
            overflowed = true;
            return;
        }
        int i = moveCount++;
        moveX[i] = x;
        moveY[i] = y;
        moveAction[i] = action;
        moveTime[i] = time;
        moveTrace[i] = trace;
        moveDeferredKey[i] = deferredKey;
    }

    /** 离开键盘（action = -1）：已归还是引擎的收尾事件要放行，否则吞掉；永远不改状态。 */
    int onLeave() {
        if (!deferred) {
            return PASS;
        }
        return handedBack ? PASS : CAPTURE;
    }

    // ------------------------------------------------------------------ 长按归还

    /**
     * 长按计时到点：该不该把这次按下归还引擎。
     *
     * <p>真时顺手把 {@link #handedBack()} 置真——调用方据此执行一次 ORIGIN 的 DOWN 补发。
     */
    boolean onHandBack() {
        if (!deferred || handedBack || multi || maxDy > firePx) {
            return false;
        }
        handedBack = true;
        return true;
    }

    // ------------------------------------------------------------------ 抬手

    /** 抬手判定：{@link #FIRE} / {@link #DEAD} / {@link #REPLAY} / {@link #OWNED} / {@link #PASS}。 */
    int onUp(int x, int y) {
        if (!deferred) {
            return PASS;
        }
        if (!multi) {
            track(x, y);
        }
        deferred = false;

        if (multi) {
            return REPLAY;
        }
        if (handedBack && Math.abs(curDx) >= pickPx && Math.abs(curDx) > Math.abs(maxDy)) {
            engineOwned = true;              // 归还后横拖再抬手：是选字，不是快捷键
            return OWNED;
        }
        if (maxDy > firePx) {
            return FIRE;
        }
        if (maxDy > gatePx && y - y0 >= -gatePx) {
            return DEAD;
        }
        return REPLAY;
    }

    // ------------------------------------------------------------------ 收尾与只读状态

    /** 一次手势结束后的复位（下一次 DOWN、异常兜底时调用）。 */
    void reset() {
        deferred = false;
        multi = false;
        handedBack = false;
        engineOwned = false;
        maxDy = 0;
        curDx = 0;
        moveCount = 0;
        actionId = NONE;
    }

    private void track(int x, int y) {
        int dy = y - y0;
        if (dy > maxDy) {
            maxDy = dy;
        }
        curDx = x - x0;
    }

    int actionId() { return actionId; }
    char letter() { return letterOf(actionId); }
    boolean handedBack() { return handedBack; }
    boolean engineOwned() { return engineOwned; }
    boolean multiPointer() { return multi; }
    int maxDy() { return maxDy; }
    int curDx() { return curDx; }
    int firePx() { return firePx; }
    int gatePx() { return gatePx; }
    int pickPx() { return pickPx; }
    int x0() { return x0; }
    int y0() { return y0; }
    int moveCount() { return moveCount; }
    boolean overflowed() { return overflowed; }
    int moveX(int i) { return moveX[i]; }
    int moveY(int i) { return moveY[i]; }
    int moveAction(int i) { return moveAction[i]; }
    long moveTime(int i) { return moveTime[i]; }
    long moveTrace(int i) { return moveTrace[i]; }
    int moveDeferredKey(int i) { return moveDeferredKey[i]; }
}
