package app.xuan.doubaoslide.ui;

/**
 * 「墨衡」非色彩令牌：间距、圆角、栅格、字号、时长、弹簧。纯常量，不 import Android。
 *
 * <p>取 4dp 基准（Ant Design / Fluent 2 / Primer / Polaris 的共同底）；步进只有
 * 4 / 8 / 12 / 16 / 20 / 24 / 32 / 40 / 48 九档（Spectrum 的「几何级数」收拢）。
 * 圆角分三桶（daisyUI 的 box / field / selector 思路）：面 24、控件 14、键帽 9、胶囊全圆。
 * 动效时长取 90–340ms 短档（Radix 100–140ms 的微过渡 + Fluent durationNormal 200ms +
 * Material Expressive 弹簧的双轨制：时间驱动的小反馈用时长，位移与形变用弹簧）。
 */
public final class Tokens {

    private Tokens() {
    }

    // ---------------------------------------------------------------- 间距（dp）

    public static final float S1 = 4f;
    public static final float S2 = 8f;
    public static final float S3 = 12f;
    public static final float S4 = 16f;
    public static final float S5 = 20f;
    public static final float S6 = 24f;
    public static final float S8 = 32f;

    /** 页面左右留白（dp）。 */
    public static final float PAGE_GUTTER = 16f;
    /** 宽屏内容最大宽度（dp）；更宽时居中（Radix Container 思路）。 */
    public static final float MAX_CONTENT = 560f;
    /** 卡片内边距（dp）。 */
    public static final float SHEET_PAD = 20f;

    // ---------------------------------------------------------------- 圆角（dp）

    /** 卡片面 / 帮助面板顶角。 */
    public static final float R_SHEET = 24f;
    /** 按钮 / 分段控件 / 输入类控件。 */
    public static final float R_CONTROL = 14f;
    /** 小片（版本标签、分段内滑块）。 */
    public static final float R_CHIP = 10f;
    /** 键帽。 */
    public static final float R_KEY = 9f;
    /** 胶囊。 */
    public static final float R_PILL = 999f;

    // ---------------------------------------------------------------- 尺寸（dp）

    /** 最小触摸目标（Apple HIG 44pt / Material 48dp 之间的折中：行高 ≥ 56dp，控件命中区 ≥ 48dp）。 */
    public static final float TOUCH_MIN = 48f;
    public static final float APP_BAR_H = 56f;
    public static final float SECTION_H = 40f;
    public static final float ROW_H = 64f;
    public static final float SEGMENT_H = 36f;
    public static final float BUTTON_H = 44f;
    public static final float SWITCH_W = 46f;
    public static final float SWITCH_H = 28f;
    public static final float SWITCH_THUMB = 22f;
    public static final float KEY_H = 38f;
    public static final float ICON = 18f;
    public static final float ICON_BTN = 48f;

    // ---------------------------------------------------------------- 字号（sp）

    public static final float T_DISPLAY = 24f;
    public static final float T_BRAND = 19f;
    public static final float T_SECTION = 11.5f;
    public static final float T_CARD_TITLE = 14.5f;
    public static final float T_ROW_TITLE = 14.5f;
    public static final float T_BODY = 13f;
    public static final float T_CAPTION = 12f;
    public static final float T_META = 11f;
    public static final float T_MICRO = 10.5f;
    public static final float T_BUTTON = 13f;
    public static final float T_CAPTION_LEAD = 17f;

    public static final float LS_TIGHT = -0.02f;
    public static final float LS_SECTION = 0.10f;
    public static final float LS_MICRO = 0.04f;

    /** 正文行距额外增量（dp）。 */
    public static final float BODY_LINE_EXTRA = 3.5f;

    // ---------------------------------------------------------------- 动效时长（ms）

    public static final int T_PRESS_IN = 90;
    public static final int T_PRESS_OUT = 180;
    public static final int T_COLOR = 180;
    public static final int T_TOGGLE_COLOR = 180;
    public static final int T_CHEVRON = 260;
    public static final int T_SHEET_OUT = 240;
    public static final int T_SNACK_IN = 200;
    public static final int T_SNACK_OUT = 160;
    public static final int T_DEMO = 560;
    public static final int T_DEMO_DELAY = 420;
    public static final int T_PULSE = 2400;
    public static final int T_SNACK_HOLD = 4000;
    public static final int T_SNACK_HOLD_ACTION = 6000;

    // ---------------------------------------------------------------- 弹簧（阻尼比 / 刚度）

    /** 空间位移（分段滑块、帮助面板、展开）：略有回弹（M3 Expressive spatial）。 */
    public static final float SPATIAL_DAMPING = 0.8f;
    public static final float SPATIAL_STIFFNESS = 380f;
    /** 效果（开关拨杆、按压回弹）：临界阻尼，不回弹（M3 Expressive effects）。 */
    public static final float EFFECTS_DAMPING = 1.0f;
    public static final float EFFECTS_STIFFNESS = 600f;
    /** 快速落位（颜色/进度类 0→1）：略快。 */
    public static final float SNAP_DAMPING = 1.0f;
    public static final float SNAP_STIFFNESS = 900f;
    /** 轻缓（帮助面板进场、诊断展开）。 */
    public static final float GENTLE_DAMPING = 1.0f;
    public static final float GENTLE_STIFFNESS = 300f;
}
