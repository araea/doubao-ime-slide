package app.xuan.doubaoslide.ui;

/**
 * 一维弹簧：临界阻尼 / 欠阻尼 / 过阻尼统一用「阻尼比 + 刚度」表达（M3 Expressive 的
 * 参数化方式）。纯 Java，可在 JVM 单测里验证收敛与耗时。
 *
 * <p>积分用半隐式欧拉 + 1/240s 固定子步（帧间隔再大也不会发散）。{@link #step(float)} 返回
 * 是否仍在运动；静止阈值 |x−target| &lt; 0.001 且 |v| &lt; 0.01 后直接吸附到 target。
 *
 * <p>界面里每个可动量（开关拨杆、分段滑块、展开进度、帮助面板、提示条）都持有一个 Spring，
 * 由同一个帧循环推进——不用 {@code ValueAnimator}，没有动画对象分配，天然可打断。
 */
public final class Spring {

    private static final float SUB_STEP = 1f / 240f;
    private static final float EPS_POS = 0.001f;
    private static final float EPS_VEL = 0.01f;

    private float value;
    private float velocity;
    private float target;
    private float dampingRatio = 1f;
    private float stiffness = 600f;
    private boolean active;

    public Spring(float initial) {
        this.value = initial;
        this.target = initial;
    }

    /** 设置目标；animate=false 或动画被系统禁用时直接落位。 */
    public void to(float newTarget, boolean animate) {
        if (!animate) {
            snap(newTarget);
            return;
        }
        if (newTarget != target) {
            target = newTarget;
            active = true;
        }
    }

    public void snap(float v) {
        value = v;
        target = v;
        velocity = 0f;
        active = false;
    }

    public void config(float damping, float stiffness) {
        this.dampingRatio = damping;
        this.stiffness = stiffness;
    }

    /** 立刻跳到目标但保留速度（用于打断中的重定向）。 */
    public void retarget(float newTarget) {
        target = newTarget;
        active = true;
    }

    public float value() {
        return value;
    }

    public float target() {
        return target;
    }

    public boolean active() {
        return active;
    }

    /** 推进 dt 秒；返回是否仍在运动。 */
    public boolean step(float dt) {
        if (!active) {
            return false;
        }
        float remaining = dt;
        while (remaining > 0f) {
            float h = Math.min(SUB_STEP, remaining);
            remaining -= h;
            float a = -stiffness * (value - target) - 2f * dampingRatio * (float) Math.sqrt(stiffness) * velocity;
            velocity += a * h;
            value += velocity * h;
        }
        if (Math.abs(value - target) < EPS_POS && Math.abs(velocity) < EPS_VEL) {
            value = target;
            velocity = 0f;
            active = false;
        }
        return active;
    }

    /** 0–1 进度（当前值 / 目标值），给绘制用；目标为 0 时返回 0。 */
    public float progress() {
        if (target == 0f) {
            return 0f;
        }
        return value / target;
    }
}
