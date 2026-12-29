package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.widget.OverScroller;

import java.util.ArrayList;
import java.util.List;

/**
 * 「墨衡」设置页：整页只有一个 View，全部内容画在一块 Canvas 上。
 *
 * <p><b>为什么是单画布。</b>v2 是 25 个自绘 View 的组合：每个 View 都要构造、测量、布局、
 * 自己持有 Paint/Drawable，onDraw 里还各自分配字符串与数组。v3 把整页收进一个
 * {@link SettingsSurface}：一次 measure/layout、一遍 onDraw、共享一套文本画笔、按下时
 * 零分配；动效统一由一个帧循环推进 {@link Spring} 弹簧，天然可打断；虚拟无障碍节点由
 * {@link AccessibilityNodeProvider} 提供给 TalkBack（节点数与应用语义不变）。
 *
 * <p><b>签名元素</b>（「刻度即语言」）：
 * <ul>
 *   <li>手势卡里 26 键键位图下方是一条「刻度尺」：死区带 + 触发线标记，切换灵敏度时触发线
 *       弹簧滑动，演示/手指下滑时圆点越过触发线会亮起并轻震；</li>
 *   <li>每个分组标题带一枚 2dp 赭石刻度；</li>
 *   <li>状态卡正常时状态点带 2.4s 呼吸环；其余一律静止，只为「正在发生的信号」动。</li>
 * </ul>
 */
public class SettingsSurface extends View {

    // ------------------------------------------------------------------ 对外契约

    public interface Listener {
        void onStatusClick();
        void onVibrateToggle(boolean checked);
        void onSensitivitySelect(int index);
        void onDebugToggle(boolean checked);
        void onAppearanceSelect(int index);
        void onDiagRefresh();
        void onDiagCopy();
        void onDiagExpanded(boolean expanded);
        void onUpdateClick();
        void onRepoClick();
        void onHelpLink(int which);
    }

    /** 页面要显示的全部数据（Activity 组装好后 {@link #setModel} 推下来）。 */
    public static final class Model {
        /** 0 中性 / 1 正常 / 2 留意 / 3 异常。 */
        public int tone;
        public String title = "";
        public String subtitle = "";
        public String age = "";
        public final String[] statValues = {"—", "—", "—"};
        public boolean vibrate = true;
        public int sensitivity = 1;
        public boolean debug = false;
        public int appearance = 0;
        public String diagSummary = "尚无记录";
        public int diagTone = 0;
        public String[] diagLabels = {"模块", "豆包输入法", "键盘进程", "心跳", "进程", "最近快捷键", "设置通道", "配置"};
        public String[] diagValues = {"", "", "", "", "", "", "", ""};
        public String updateValue = "点击检查";
        public String footerLeft = "";
    }

    // ------------------------------------------------------------------ 常量

    private static final int TONE_NEUTRAL = 0, TONE_OK = 1, TONE_WARN = 2, TONE_DANGER = 3;

    private static final int ACT_NONE = 0, ACT_COPY = 1, ACT_PASTE = 2, ACT_CUT = 3,
            ACT_SELECT_ALL = 4, ACT_UNDO = 5;
    private static final String[] ACT_NAMES = {null, "复制", "粘贴", "剪切", "全选", "撤销"};
    private static final String[] ACT_LETTERS = {null, "C", "V", "X", "A", "Z"};
    private static final int[] ACT_GLYPH = {0, Glyphs.COPY, Glyphs.PASTE, Glyphs.CUT,
            Glyphs.SELECT_ALL, Glyphs.UNDO};

    private static final String[] ROW0 = {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"};
    private static final String[] ROW1 = {"a", "s", "d", "f", "g", "h", "j", "k", "l"};
    private static final String[] ROW2 = {"z", "x", "c", "v", "b", "n", "m"};
    private static final char[] KEY_MAPPED = {'c', 'v', 'x', 'a', 'z'};
    private static final String[] LETTER_UPPER = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J",
            "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"};

    private static final String[] SENS_LABELS = {"稳", "标准", "灵敏"};
    private static final String[] SENS_HINTS = {"触发线 72px · 死区 16px", "触发线 60px · 死区 12px", "触发线 48px · 死区 8px"};
    private static final String[] APPEAR_LABELS = {"自动", "浅色", "深色"};
    private static final String[] STAT_LABELS = {"钩子", "动作通道", "最近快捷键"};
    private static final String[] MORE_TITLES = {"使用说明与常见问题", "检查更新", "GitHub 仓库"};

    private static final String HINT_MAPPED = "向下滑 · 松开触发";
    private static final String HINT_UNMAPPED = "轻点照常打字";
    private static final String FOOT_MAPPED = "轻点打字 · 上滑输符号 · 长按浮层";
    private static final String FOOT_UNMAPPED = "只有 C V X A Z 绑定了动作";

    // 无障碍虚拟节点 id
    static final int ID_HELP_BTN = 1;
    static final int ID_STATUS = 2;
    static final int ID_GAUGE = 3;
    static final int ID_VIBRATE = 4;
    static final int ID_SENS = 5;
    static final int ID_DEBUG = 6;
    static final int ID_APPEARANCE = 7;
    static final int ID_DIAG_HEADER = 8;
    static final int ID_DIAG_BODY = 9;
    static final int ID_DIAG_REFRESH = 10;
    static final int ID_DIAG_COPY = 11;
    static final int ID_MORE_HELP = 12;
    static final int ID_MORE_UPDATE = 13;
    static final int ID_MORE_REPO = 14;
    static final int ID_HELP_CLOSE = 20;
    static final int ID_HELP_LINK_REPO = 21;
    static final int ID_HELP_LINK_DOCS = 22;
    static final int ID_HELP_LINK_ACC = 23;
    static final int ID_SNACK = 24;

    private static final int HELP_LINK_NAMES_LEN = 3;

    // 帮助面板文本
    private static final String HELP_TITLE = "帮助";
    private static final String[] HELP_SECTIONS = {"怎么用", "没反应？", "小提示"};
    private static final String[] HELP_BODIES = {
            "轻点字母：照常输入。\n按住字母向下滑：触发快捷键 —— C 复制、V 粘贴、X 剪切、A 全选、Z 撤销。\n上滑：照旧输入符号；横滑、双指输入也不受影响。\n长按约 0.3 秒：弹出豆包自带浮层（大写 / 字符 / 小写），此时继续向下滑仍可触发快捷键。\n只在 26 键字母面（拼音 / 英文）生效；数字、符号、表情面完全原生。",
            "1. 在 LSPosed 里启用本模块，作用域只勾选「豆包输入法」，然后重启输入法或手机。\n2. 回到本页看顶部状态；展开「诊断」能看到钩子、动作通道与最近一次快捷键结果。\n3. 顶部显示「钩子未挂载」：豆包输入法升级改了触摸接口，等模块更新。\n4. 顶部显示「动作通道未就绪」：重启输入法；仍不行就重启手机。\n5. 需要进一步排查时，点「诊断 → 复制诊断」把报告发给开发者。",
            "· 12–60px 的滑动是死区：不打字也不触发，避免手抖把点按误判成下滑。\n· 两根手指同时落键时不触发快捷键，只按原生方式输入。\n· 撤销取决于目标应用是否响应输入法的撤销通道；部分编辑器（如小米笔记）不会回滚。\n· 设置改完下一次按键即生效，无需重启输入法；重装 APK 后需要重启输入法。\n· 升级豆包输入法后如果手势失效，先看本页顶部状态，再决定是否更新模块。"
    };
    private static final String[] HELP_LINKS = {"GitHub ↗", "完整文档 ↗", "验收记录 ↗"};

    // ------------------------------------------------------------------ 度量/密度

    private final float density;
    private final float scaledDensity;
    private final int touchSlop;
    private final int minFlingVel;
    private final int maxFlingVel;

    // ------------------------------------------------------------------ 画笔与文字

    private static final class Txt {
        final TextPaint p;
        final float asc;
        final float desc;
        final float lineH;

        Txt(String family, int weight, float sizePx, float letterSpacing) {
            p = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            p.setTypeface(typeface(family, weight));
            p.setTextSize(sizePx);
            if (letterSpacing != 0f) {
                p.setLetterSpacing(letterSpacing);
            }
            p.setFontFeatureSettings("tnum");
            asc = p.ascent();
            desc = p.descent();
            lineH = desc - asc;
        }

        void color(int c) {
            p.setColor(c);
        }

        float base(float centerY) {
            return centerY - (asc + desc) / 2f;
        }

        float w(String s) {
            return p.measureText(s);
        }
    }

    private static Typeface typeface(String family, int weight) {
        Typeface base = Typeface.create(family, Typeface.NORMAL);
        if (weight <= 400) {
            return base;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return Typeface.create(base, weight, false);
        }
        if (weight >= 700) {
            return Typeface.create(family, Typeface.BOLD);
        }
        if ("sans-serif".equals(family)) {
            return Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }
        return Typeface.create(family, Typeface.BOLD);
    }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hair = new Paint();
    private final Path path = new Path();

    private Txt tDisplay, tBrand, tSection, tCardTitle, tRowTitle, tBody, tCaption, tMeta, tMicro,
            tBtn, tBtnOn, tKey, tKeyMapped, tKeySel, tLead, tAction, tMuted, tStat, tStatMono,
            tStatLabel, tHelpTitle, tHelpSection, tHelpBody, tHelpLink, tSnack, tSnackAction,
            tChip;

    private final StaticLayout[] helpLayouts = new StaticLayout[HELP_BODIES.length];
    private int helpLayoutW = -1;
    private StaticLayout subtitleLayout;
    private int subtitleLayoutW = -1;
    private String subtitleLayoutText = "";

    // ------------------------------------------------------------------ 调色板与图案

    private Palette pal = Palette.light();
    private LinearGradient topFade;
    private int topFadeH;

    // ------------------------------------------------------------------ 尺寸与布局

    private int viewW, viewH;
    private int insetL, insetT, insetR, insetB;
    private int padH;                // 页面左右留白（px）
    private int contentLeft;         // 内容左边界（屏幕 px）
    private int cw;                  // 内容宽（px）
    private int contentTop;          // 内容区顶（屏幕 px，= insetT）
    private int contentH;            // 内容总高（px）
    private int maxScroll;

    private int yHeader, yStatus, statusH, ySecGesture, yGauge, gaugeH, ySecPrefs, yPrefs;
    private int prefsH, ySecDiag, yDiag, diagHeadH, diagBodyH, ySecMore, yMore, moreH, yFooter, footerH;
    private int secH;
    private int appBarH;
    private int sheetPad;            // 卡片内边距 px（20dp）
    private int rowPad;              // 行内左右 px

    // 键位图
    private final String[] keyLabel = new String[26];
    private final int[] keyAction = new int[26];
    private final float[] keyL = new float[26];
    private final float[] keyT = new float[26];
    private final float[] keyW = new float[26];
    private final int[] keyRow = new int[26];
    private float keyHpx;
    private float gaugeKeysTop;      // 相对 gauge 卡片顶（px）
    private int gaugeKeyPadH;
    private float rulerY;            // 相对 gauge 卡片顶
    private float rulerX0, rulerX1, rulerTx0, rulerTx1;
    private float captionY;          // 相对 gauge 顶
    private float hintY;             // 相对 gauge 顶
    private float rulerMaxPx = 90f;
    private String rulerDzLabel = "死区 12px";
    private String rulerFireLabel = "触发 60px";

    // 偏好行
    private final int[] prefTop = new int[4];
    private final int[] prefHgt = new int[4];
    private final float[] sensSegL = new float[3];
    private final float[] sensSegW = new float[3];
    private final float[] appSegL = new float[3];
    private final float[] appSegW = new float[3];
    private float sensBarL, sensBarT, sensBarW;
    private float appBarL, appBarT, appBarW;
    private float segHpx;
    private boolean sensStacked, appStacked;

    // 诊断
    private final float[] diagRowBase = new float[8];
    private float diagLabelColW;
    private float diagBtnTop, diagBtnH, diagBtnW;
    private String[] diagShownValues = {"", "", "", "", "", "", "", ""};
    private String[] diagShownLabels = {"", "", "", "", "", "", "", ""};

    // 更多
    private final int[] moreTop = new int[3];
    private float moreRowH;
    private String moreShownUpdate = "";

    // 头部
    private float helpBtnCx, helpBtnCy, helpBtnR;
    private String brandVersion = "";

    // 状态卡内部
    private float sTitleCenterY, sSubTop, sLineY, sStatsTop, sStatsH;
    private final String[] statShown = {"—", "—", "—"};

    // ------------------------------------------------------------------ 折叠/加载缓存

    private String shownTitle = "", shownSubtitle = "", shownAge = "", shownDiagSummary = "",
            shownFooter = "";
    private int shownTone, shownDiagTone;

    // ------------------------------------------------------------------ 数据

    private final Model model = new Model();
    private Listener listener;

    // ------------------------------------------------------------------ 交互状态

    private float scrollY;
    private final OverScroller scroller;
    private boolean flinging;

    private char selectedKey = 'c';
    private boolean autoDemoDone;
    private float demoProgress = -1f;
    private long demoStartAt;
    private char demoKey = 'c';
    private boolean demoCrossed;
    private boolean draggingKey;
    private char dragKey;
    private float dragDy;
    private boolean dragCrossed;

    private float touchDownX, touchDownY;
    private int pressId = -1;
    private int pressArg = -1;
    private float pressProgress;
    private Spring pressSpring;
    private int touchMode;
    private long lastTouchTime;
    private float downY0;

    private boolean diagExpanded;
    private Spring vibrateS, debugS, sensPosS, sensWidthS, appPosS, appWidthS, expandS;
    private Spring helpS, snackS, fireS, helpDragS;
    private Spring sensPillL, sensPillW, appPillL, appPillW;

    private float fireFracShown;     // 0..1 ruler 上的触发线位置（0 = 0px，1 = rulerMaxPx）
    private int sensShown;

    // Snackbar
    private String snackMsg = "";
    private String snackAction;
    private Runnable snackRun;
    private long snackHideAt;
    private boolean snackVisible;
    private final Runnable snackDismiss = new Runnable() {
        @Override
        public void run() {
            hideSnackbar();
        }
    };
    private float snackL, snackT, snackW, snackH;

    // 帮助面板
    private boolean helpOpen;
    private float helpH;
    private float helpPanelTop;
    private float helpScroll;
    private float helpScrollMax;
    private float helpBodyTop;
    private final float[] helpLinkL = new float[3];
    private final float[] helpLinkR = new float[3];
    private float helpLinkY;
    private float helpCloseCx, helpCloseCy;
    private int helpTouch = 0;       // 0 无 / 1 拖动 / 2 滚动 / 3 点按关闭 / 4 链接
    private float helpDownY, helpDragStart, helpVelY, helpFlingV;
    private int helpLinkIdx = -1;
    private int helpScrimAlpha;

    // 帧循环
    private boolean attached;
    private boolean framePosted;
    private long lastFrameNanos;
    private final Runnable frame = new Runnable() {
        @Override
        public void run() {
            framePosted = false;
            if (!attached) {
                return;
            }
            long now = System.nanoTime();
            float dt = lastFrameNanos == 0 ? 0.016f : Math.min(0.05f, (now - lastFrameNanos) / 1e9f);
            lastFrameNanos = now;
            boolean active = stepAnimations(dt, now);
            invalidate();
            if (active) {
                postFrame();
            } else {
                lastFrameNanos = 0;
            }
        }
    };

    // 无障碍
    private AccessibilityNodeProvider provider;
    private int a11yFocusedId = Integer.MIN_VALUE;
    private int a11yHoverId = Integer.MIN_VALUE;

    // ------------------------------------------------------------------ 构造

    public SettingsSurface(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        scaledDensity = context.getResources().getDisplayMetrics().scaledDensity;
        ViewConfiguration vc = ViewConfiguration.get(context);
        touchSlop = vc.getScaledTouchSlop();
        minFlingVel = vc.getScaledMinimumFlingVelocity();
        maxFlingVel = vc.getScaledMaximumFlingVelocity();
        scroller = new OverScroller(context);

        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setFocusable(true);
        setClickable(true);
        hair.setStyle(Paint.Style.FILL);
        stroke.setStyle(Paint.Style.STROKE);
        glyphStroke.setStyle(Paint.Style.STROKE);
        glyphStroke.setStrokeWidth(1.9f);
        glyphStroke.setStrokeCap(Paint.Cap.ROUND);
        glyphStroke.setStrokeJoin(Paint.Join.ROUND);

        pressSpring = new Spring(0f);
        pressSpring.config(Tokens.SNAP_DAMPING, Tokens.SNAP_STIFFNESS);
        vibrateS = new Spring(1f);
        vibrateS.config(Tokens.EFFECTS_DAMPING, Tokens.EFFECTS_STIFFNESS);
        debugS = new Spring(0f);
        debugS.config(Tokens.EFFECTS_DAMPING, Tokens.EFFECTS_STIFFNESS);
        sensPosS = new Spring(0f);
        sensPosS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        appPosS = new Spring(0f);
        appPosS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        sensPillL = new Spring(0f);
        sensPillW = new Spring(0f);
        appPillL = new Spring(0f);
        appPillW = new Spring(0f);
        expandS = new Spring(0f);
        expandS.config(Tokens.GENTLE_DAMPING, Tokens.GENTLE_STIFFNESS);
        helpS = new Spring(0f);
        helpS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        snackS = new Spring(0f);
        snackS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        fireS = new Spring(0.6667f);
        fireS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        helpDragS = new Spring(0f);
        helpDragS.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);

        initPaints();
        applyPaletteColors();
    }

    private float dp(float v) {
        return v * density;
    }

    private float sp(float v) {
        return v * scaledDensity;
    }

    private void initPaints() {
        tDisplay = new Txt("serif", 600, sp(Tokens.T_DISPLAY), Tokens.LS_TIGHT);
        tBrand = new Txt("serif", 600, sp(Tokens.T_BRAND), Tokens.LS_TIGHT);
        tSection = new Txt("sans-serif", 600, sp(Tokens.T_SECTION), Tokens.LS_SECTION);
        tCardTitle = new Txt("sans-serif", 600, sp(Tokens.T_CARD_TITLE), 0f);
        tRowTitle = new Txt("sans-serif", 500, sp(Tokens.T_ROW_TITLE), 0f);
        tBody = new Txt("sans-serif", 400, sp(Tokens.T_BODY), 0f);
        tCaption = new Txt("sans-serif", 400, sp(Tokens.T_CAPTION), 0f);
        tMeta = new Txt("monospace", 400, sp(Tokens.T_META), 0f);
        tMicro = new Txt("sans-serif", 500, sp(Tokens.T_MICRO), Tokens.LS_MICRO);
        tBtn = new Txt("sans-serif", 600, sp(Tokens.T_BUTTON), 0f);
        tBtnOn = new Txt("sans-serif", 600, sp(Tokens.T_BUTTON), 0f);
        tKey = new Txt("sans-serif", 400, sp(14f), 0f);
        tKeyMapped = new Txt("sans-serif", 600, sp(13.5f), 0f);
        tKeySel = new Txt("sans-serif", 600, sp(13.5f), 0f);
        tLead = new Txt("serif", 600, sp(Tokens.T_CAPTION_LEAD), 0f);
        tAction = new Txt("sans-serif", 600, sp(15f), 0f);
        tMuted = new Txt("sans-serif", 500, sp(15f), 0f);
        tStat = new Txt("sans-serif", 600, sp(12.5f), 0f);
        tStatMono = new Txt("monospace", 600, sp(11.5f), 0f);
        tStatLabel = new Txt("sans-serif", 500, sp(Tokens.T_MICRO), Tokens.LS_MICRO);
        tHelpTitle = new Txt("serif", 600, sp(22f), Tokens.LS_TIGHT);
        tHelpSection = new Txt("sans-serif", 600, sp(Tokens.T_SECTION), Tokens.LS_SECTION);
        tHelpBody = new Txt("sans-serif", 400, sp(13.5f), 0f);
        tHelpLink = new Txt("sans-serif", 600, sp(13f), 0f);
        tSnack = new Txt("sans-serif", 500, sp(13f), 0f);
        tSnackAction = new Txt("sans-serif", 600, sp(13f), 0f);
        tChip = new Txt("monospace", 400, sp(Tokens.T_MICRO), 0f);
    }

    // ------------------------------------------------------------------ 调色板

    public void setPalette(Palette p) {
        if (p == null || p == pal) {
            return;
        }
        pal = p;
        applyPaletteColors();
        rebuildStaticLayouts();
        topFade = null;
        relayout();
        invalidate();
    }

    public Palette palette() {
        return pal;
    }

    private void applyPaletteColors() {
        tDisplay.color(pal.fg);
        tBrand.color(pal.fg);
        tSection.color(pal.fg3);
        tCardTitle.color(pal.fg);
        tRowTitle.color(pal.fg);
        tBody.color(pal.fg);
        tCaption.color(pal.fg3);
        tMeta.color(pal.fg);
        tMicro.color(pal.fg3);
        tBtn.color(pal.fg);
        tBtnOn.color(pal.primaryFg);
        tKey.color(pal.fg2);
        tKeyMapped.color(pal.primary);
        tKeySel.color(pal.primaryFg);
        tLead.color(pal.fg);
        tAction.color(pal.primary);
        tMuted.color(pal.fg3);
        tStat.color(pal.fg);
        tStatMono.color(pal.primary);
        tStatLabel.color(pal.fg3);
        tHelpTitle.color(pal.fg);
        tHelpSection.color(pal.fg3);
        tHelpBody.color(pal.fg);
        tHelpLink.color(pal.primary);
        tSnack.color(pal.inverseFg);
        tSnackAction.color(pal.inverseAction);
        tChip.color(pal.fg3);
    }

    private void rebuildStaticLayouts() {
        subtitleLayout = null;
        subtitleLayoutW = -1;
        helpLayoutW = -1;
        for (int i = 0; i < helpLayouts.length; i++) {
            helpLayouts[i] = null;
        }
    }

    // ------------------------------------------------------------------ 数据入口

    public void setListener(Listener l) {
        listener = l;
    }

    public void setModel(Model m) {
        if (m == null) {
            return;
        }
        boolean sensChanged = m.sensitivity != model.sensitivity;
        boolean vibrateChanged = m.vibrate != model.vibrate;
        boolean debugChanged = m.debug != model.debug;
        boolean appChanged = m.appearance != model.appearance;
        boolean textChanged = !m.title.equals(model.title) || !m.subtitle.equals(model.subtitle)
                || !m.age.equals(model.age) || m.tone != model.tone
                || !m.statValues[0].equals(model.statValues[0])
                || !m.statValues[1].equals(model.statValues[1])
                || !m.statValues[2].equals(model.statValues[2])
                || !m.diagSummary.equals(model.diagSummary) || m.diagTone != model.diagTone
                || !m.updateValue.equals(model.updateValue)
                || !m.footerLeft.equals(model.footerLeft)
                || !m.diagValues[0].equals(model.diagValues[0])
                || !m.diagValues[1].equals(model.diagValues[1])
                || !m.diagValues[2].equals(model.diagValues[2])
                || !m.diagValues[3].equals(model.diagValues[3])
                || !m.diagValues[4].equals(model.diagValues[4])
                || !m.diagValues[5].equals(model.diagValues[5])
                || !m.diagValues[6].equals(model.diagValues[6])
                || !m.diagValues[7].equals(model.diagValues[7]);

        model.tone = m.tone;
        model.title = m.title;
        model.subtitle = m.subtitle;
        model.age = m.age;
        System.arraycopy(m.statValues, 0, model.statValues, 0, 3);
        model.vibrate = m.vibrate;
        model.sensitivity = m.sensitivity;
        model.debug = m.debug;
        model.appearance = m.appearance;
        model.diagSummary = m.diagSummary;
        model.diagTone = m.diagTone;
        System.arraycopy(m.diagLabels, 0, model.diagLabels, 0, 8);
        System.arraycopy(m.diagValues, 0, model.diagValues, 0, 8);
        model.updateValue = m.updateValue;
        model.footerLeft = m.footerLeft;

        boolean animate = Ui2.animationsEnabled();
        if (vibrateChanged) {
            vibrateS.to(model.vibrate ? 1f : 0f, animate);
        }
        if (debugChanged) {
            debugS.to(model.debug ? 1f : 0f, animate);
        }
        if (sensChanged) {
            sensPosS.to(model.sensitivity, animate);
        }
        if (appChanged) {
            appPosS.to(model.appearance, animate);
        }
        if (!laidOut) {
            firstSnap = true;
        }
        relayout();
        syncPillTargets(animate);
        startFrameIfNeeded();
        invalidate();
    }

    private boolean laidOut;
    private boolean firstSnap = true;

    private void snapPills() {
        int si = clamp(model.sensitivity, 0, 2);
        sensPillL.snap(sensSegL[si]);
        sensPillW.snap(sensSegW[si]);
        sensPosS.snap(si);
        fireS.snap(nominalFirePx(si) / rulerMaxPx);
        int ai = clamp(model.appearance, 0, 2);
        appPillL.snap(appSegL[ai]);
        appPillW.snap(appSegW[ai]);
        appPosS.snap(ai);
        vibrateS.snap(model.vibrate ? 1f : 0f);
        debugS.snap(model.debug ? 1f : 0f);
    }

    private void syncPillTargets(boolean animate) {
        if (sensSegW[0] > 0f) {
            int i = clamp(model.sensitivity, 0, 2);
            sensPillL.to(sensSegL[i], animate);
            sensPillW.to(sensSegW[i], animate);
        }
        if (appSegW[0] > 0f) {
            int i = clamp(model.appearance, 0, 2);
            appPillL.to(appSegL[i], animate);
            appPillW.to(appSegW[i], animate);
        }
        int i = clamp(model.sensitivity, 0, 2);
        float fr = nominalFirePx(i) / rulerMaxPx;
        if (Math.abs(fireS.target() - fr) > 0.0005f) {
            fireS.to(fr, animate);
            sensShown = i;
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    /** 三档灵敏度的名义触发线像素（以 909px 视图高为基准：稳 72 / 标准 60 / 灵敏 48）。 */
    private static float nominalFirePx(int sens) {
        return sens == 0 ? 72f : (sens == 2 ? 48f : 60f);
    }

    private static float nominalGatePx(int sens) {
        return sens == 0 ? 16f : (sens == 2 ? 8f : 12f);
    }

    // ------------------------------------------------------------------ 窗口 insets / 尺寸

    public void setInsets(int left, int top, int right, int bottom) {
        if (left == insetL && top == insetT && right == insetR && bottom == insetB) {
            return;
        }
        insetL = left;
        insetT = top;
        insetR = right;
        insetB = bottom;
        relayout();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewW = w;
        viewH = h;
        topFade = null;
        relayout();
    }

    // ------------------------------------------------------------------ 布局

    private void relayout() {
        if (viewW <= 0 || viewH <= 0) {
            return;
        }
        padH = Math.round(dp(Tokens.PAGE_GUTTER));
        int avail = viewW - insetL - insetR;
        float maxContent = dp(Tokens.MAX_CONTENT);
        cw = Math.min(avail - 2 * padH, Math.round(maxContent));
        if (cw < 100) {
            cw = Math.max(100, avail - 2 * padH);
        }
        contentLeft = insetL + (avail - cw) / 2;
        contentTop = insetT;
        appBarH = Math.round(dp(Tokens.APP_BAR_H));
        secH = Math.round(dp(Tokens.SECTION_H));
        sheetPad = Math.round(dp(Tokens.SHEET_PAD));
        rowPad = sheetPad;

        // ---- 头部 ----
        yHeader = Math.round(dp(8f));
        float hb = dp(Tokens.ICON_BTN);
        helpBtnCx = cw - hb / 2f;
        helpBtnCy = yHeader + appBarH / 2f;
        helpBtnR = hb / 2f;

        // ---- 状态卡 ----
        yStatus = yHeader + appBarH + Math.round(dp(4f));
        float band = Math.max(Math.round(dp(34f)), tDisplay.lineH);
        sTitleCenterY = Math.round(dp(18f)) + band / 2f;
        sSubTop = Math.round(dp(18f)) + band + Math.round(dp(4f));
        int subW = cw - 2 * sheetPad;
        if (subtitleLayout == null || subtitleLayoutW != subW || !model.subtitle.equals(subtitleLayoutText)) {
            subtitleLayout = Ui2.layout(model.subtitle, tBody, pal.fg2, subW,
                    Math.round(dp(2.5f)), Layout.Alignment.ALIGN_NORMAL);
            subtitleLayoutW = subW;
            subtitleLayoutText = model.subtitle;
        }
        float subH = subtitleLayout.getHeight();
        sLineY = sSubTop + subH + Math.round(dp(14f));
        sStatsTop = sLineY + 1 + Math.round(dp(12f));
        sStatsH = Math.round(dp(38f));
        statusH = Math.round(sStatsTop + sStatsH + dp(14f));

        // ---- 手势卡 ----
        ySecGesture = yStatus + statusH + Math.round(dp(14f));
        yGauge = ySecGesture + secH;
        gaugeKeyPadH = Math.round(dp(12f));
        gaugeKeysTop = dp(16f);
        float gap = dp(4f);
        keyHpx = dp(Tokens.KEY_H);
        float inner = cw - 2f * gaugeKeyPadH;
        float kw = (inner - 9f * gap) / 10f;
        float rowGap = dp(5f);
        int idx = 0;
        // 第 1 行
        for (int i = 0; i < 10; i++) {
            keyLabel[idx] = ROW0[i];
            keyAction[idx] = ACT_NONE;
            keyRow[idx] = 0;
            keyL[idx] = gaugeKeyPadH + i * (kw + gap);
            keyW[idx] = kw;
            keyT[idx] = gaugeKeysTop;
            idx++;
        }
        // 第 2 行：a(1.5) + 7 + l(1.5)
        float x = gaugeKeyPadH;
        for (int i = 0; i < 9; i++) {
            float w = (i == 0 || i == 8) ? kw * 1.5f : kw;
            keyLabel[idx] = ROW1[i];
            keyAction[idx] = i == 0 ? ACT_SELECT_ALL : ACT_NONE;
            keyRow[idx] = 1;
            keyL[idx] = x;
            keyW[idx] = w;
            keyT[idx] = gaugeKeysTop + (keyHpx + rowGap);
            x += w + gap;
            idx++;
        }
        // 第 3 行：z x c v b n m 居中
        float total2 = 7f * kw + 6f * gap;
        x = gaugeKeyPadH + (inner - total2) / 2f;
        int[] r2act = {ACT_UNDO, ACT_CUT, ACT_COPY, ACT_PASTE, ACT_NONE, ACT_NONE, ACT_NONE};
        for (int i = 0; i < 7; i++) {
            keyLabel[idx] = ROW2[i];
            keyAction[idx] = r2act[i];
            keyRow[idx] = 2;
            keyL[idx] = x;
            keyW[idx] = kw;
            keyT[idx] = gaugeKeysTop + 2f * (keyHpx + rowGap);
            x += kw + gap;
            idx++;
        }
        float keysBottom = gaugeKeysTop + 3f * keyHpx + 2f * rowGap;
        rulerY = keysBottom + Math.round(dp(18f));
        rulerX0 = gaugeKeyPadH;
        rulerX1 = cw - gaugeKeyPadH;
        rulerTx0 = rulerX0 + dp(10f);
        rulerTx1 = rulerX1 - dp(82f);
        captionY = rulerY + Math.round(dp(38f));
        hintY = captionY + Math.round(dp(28f));
        gaugeH = Math.round(hintY + dp(20f) + dp(14f));

        // ---- 偏好卡 ----
        ySecPrefs = yGauge + gaugeH + Math.round(dp(14f));
        yPrefs = ySecPrefs + secH;
        segHpx = dp(Tokens.SEGMENT_H);
        prefsH = layoutPrefs();

        // ---- 诊断卡 ----
        ySecDiag = yPrefs + prefsH + Math.round(dp(14f));
        yDiag = ySecDiag + secH;
        diagHeadH = Math.round(dp(56f));
        diagLabelColW = Math.round(dp(84f));
        for (int i = 0; i < 8; i++) {
            diagLabelColW = Math.max(diagLabelColW, tCaption.w(model.diagLabels[i]) + dp(12f));
            diagShownLabels[i] = model.diagLabels[i];
        }
        float dRowH = dp(25f);
        float dRowsTop = dp(6f);
        for (int i = 0; i < 8; i++) {
            diagRowBase[i] = dRowsTop + i * dRowH + dRowH / 2f;
        }
        diagBtnTop = dRowsTop + 8 * dRowH + dp(10f);
        diagBtnH = dp(Tokens.BUTTON_H);
        diagBtnW = (cw - 2 * sheetPad - dp(10f)) / 2f;
        diagBodyH = Math.round(diagBtnTop + diagBtnH + dp(16f));
        int valueAvail = cw - 2 * sheetPad - Math.round(diagLabelColW) - Math.round(dp(8f));
        for (int i = 0; i < 8; i++) {
            diagShownValues[i] = ellipsize(model.diagValues[i], tMeta.p, Math.max(10, valueAvail));
        }

        // ---- 更多 ----
        int diagTotal = diagHeadH + (diagExpanded ? diagBodyH : 0);
        ySecMore = yDiag + diagTotal + Math.round(dp(14f));
        yMore = ySecMore + secH;
        moreRowH = dp(52f);
        for (int i = 0; i < 3; i++) {
            moreTop[i] = Math.round(yMore + i * moreRowH);
        }
        moreH = Math.round(3 * moreRowH);
        moreShownUpdate = ellipsize(model.updateValue, tCaption.p, Math.max(dp(60f), cw * 0.42f));

        // ---- 页脚 ----
        yFooter = yMore + moreH + Math.round(dp(18f));
        footerH = Math.round(dp(28f));
        contentH = yFooter + footerH + insetB + Math.round(dp(40f));
        // 视口高 = viewH - contentTop；内容从 contentTop 开始画
        maxScroll = Math.max(0, contentH - (viewH - contentTop));
        if (scrollY > maxScroll) {
            scrollY = maxScroll;
        }
        laidOut = true;

        // ---- 文本快照（onDraw 不再做字符串加工） ----
        shownTitle = model.title;
        shownSubtitle = model.subtitle;
        shownAge = model.age;
        shownTone = model.tone;
        shownDiagSummary = model.diagSummary;
        shownDiagTone = model.diagTone;
        shownFooter = model.footerLeft;
        brandVersion = versionTag(model.footerLeft);
        int statAvail0 = Math.round((cw - 2 * sheetPad) / 3f) - Math.round(dp(12f));
        for (int i = 0; i < 3; i++) {
            statShown[i] = ellipsize(model.statValues[i], (i == 2 ? tStatMono.p : tStat.p),
                    Math.max(10, statAvail0));
        }
        sensShown = model.sensitivity;
        rulerDzLabel = "死区 " + Math.round(nominalGatePx(sensShown)) + "px";
        rulerFireLabel = "触发 " + Math.round(nominalFirePx(sensShown)) + "px";

        // ---- 分段控件几何 ----
        layoutSegments();
        if (firstSnap) {
            snapPills();
            firstSnap = false;
        } else {
            syncPillTargets(false);
        }
        if (helpOpen) {
            layoutHelp();
        }
    }

    /** 从页脚里抽版本号（「… · v3.0.0」→「v3.0.0」）；抽不到返回空串。 */
    private static String versionTag(String footer) {
        if (footer == null) {
            return "";
        }
        int i = footer.lastIndexOf(" v");
        if (i < 0) {
            return "";
        }
        String v = footer.substring(i + 1);
        return v.length() <= 12 ? v : "";
    }

    private int layoutPrefs() {
        float segPad = dp(14f);
        float barPad = dp(2f);
        for (int k = 0; k < 2; k++) {
            String[] labels = k == 0 ? SENS_LABELS : APPEAR_LABELS;
            float[] widths = new float[3];
            float total = 2 * barPad;
            for (int i = 0; i < 3; i++) {
                widths[i] = tBtn.w(labels[i]) + 2 * segPad;
                total += widths[i];
            }
            String title = k == 0 ? "下滑灵敏度" : "外观";
            float titleW = tRowTitle.w(title);
            boolean stacked = sheetPad * 2 + titleW + dp(16f) + total > cw;
            if (k == 0) {
                sensStacked = stacked;
            } else {
                appStacked = stacked;
            }
            float barL;
            float barT;
            float rowH;
            if (stacked) {
                rowH = Math.round(dp(12f) + tRowTitle.lineH + dp(8f) + segHpx + dp(12f));
                barL = sheetPad;
                barT = dp(12f) + tRowTitle.lineH + dp(8f);
            } else {
                rowH = Math.round(dp(Tokens.ROW_H));
                barL = cw - sheetPad - total;
                barT = (rowH - segHpx) / 2f;
            }
            float[] segL = k == 0 ? sensSegL : appSegL;
            float[] segW = k == 0 ? sensSegW : appSegW;
            float cx = barL + barPad;
            for (int i = 0; i < 3; i++) {
                segL[i] = cx;
                segW[i] = widths[i];
                cx += widths[i];
            }
            if (k == 0) {
                sensBarL = barL;
                sensBarT = barT;
                sensBarW = total;
            } else {
                appBarL = barL;
                appBarT = barT;
                appBarW = total;
            }
        }
        int y = 0;
        for (int i = 0; i < 4; i++) {
            prefTop[i] = y;
            int h;
            if (i == 1) {
                h = sensStacked ? Math.round(dp(12f) + tRowTitle.lineH + dp(8f) + segHpx + dp(12f))
                        : Math.round(dp(Tokens.ROW_H));
            } else if (i == 3) {
                h = appStacked ? Math.round(dp(12f) + tRowTitle.lineH + dp(8f) + segHpx + dp(12f))
                        : Math.round(dp(Tokens.ROW_H));
            } else {
                h = Math.round(dp(Tokens.ROW_H));
            }
            prefHgt[i] = h;
            y += h;
        }
        return y;
    }

    private void layoutSegments() {
        // 行内纵向位置：把 bar 相对行顶的偏移换算到内容坐标
        // segBarT 是相对行顶的；绘制时用 prefTop[i] + barT
        if (sensSegW[0] <= 0f) {
            for (int i = 0; i < 3; i++) {
                sensSegL[i] = sensBarL + 2;
                sensSegW[i] = 60f;
                appSegL[i] = sensBarL + 2;
                appSegW[i] = 60f;
            }
        }
    }

    // ------------------------------------------------------------------ 文本工具

    private static String ellipsize(String text, Paint p, float maxWidth) {
        if (text == null) {
            return "";
        }
        if (p.measureText(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "…";
        float ew = p.measureText(ellipsis);
        int lo = 0, hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (p.measureText(text, 0, mid) + ew <= maxWidth) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        return text.substring(0, Math.max(0, lo)) + ellipsis;
    }

    // ------------------------------------------------------------------ 动画推进

    private boolean stepAnimations(float dt, long nowNanos) {
        boolean active = false;
        active |= pressSpring.step(dt);
        active |= vibrateS.step(dt);
        active |= debugS.step(dt);
        active |= sensPosS.step(dt);
        active |= appPosS.step(dt);
        active |= sensPillL.step(dt);
        active |= sensPillW.step(dt);
        active |= appPillL.step(dt);
        active |= appPillW.step(dt);
        active |= expandS.step(dt);
        active |= helpS.step(dt);
        active |= snackS.step(dt);
        active |= fireS.step(dt);
        pressProgress = pressSpring.value();

        // 帮助面板拖动回弹
        if (helpDragS.active()) {
            active |= helpDragS.step(dt);
            if (!helpDragS.active()) {
                helpDragOffset = 0f;
            } else {
                helpDragOffset = helpDragS.value();
            }
        }
        // 帮助面板滚动惯性：速度方向 = 手指方向（上滑为正，helpScroll 增大），指数摩擦
        if (helpFlingV != 0f) {
            helpScroll = clampF(helpScroll + helpFlingV * dt, 0f, helpScrollMax);
            helpFlingV *= (float) Math.exp(-3.2f * dt);
            if (Math.abs(helpFlingV) < 16f || helpScroll <= 0f || helpScroll >= helpScrollMax) {
                helpFlingV = 0f;
            } else {
                layoutHelp();
                active = true;
            }
        }

        // 演示动画
        if (demoProgress >= 0f || demoStartAt > 0) {
            long nowMs = SystemClock.uptimeMillis();
            if (demoStartAt > 0) {
                if (nowMs < demoStartAt + Tokens.T_DEMO_DELAY) {
                    active = true;
                } else {
                    demoStartAt = 0;
                    demoProgress = 0f;
                    demoCrossed = false;
                    active = true;
                }
            } else {
                float prev = demoProgress;
                demoProgress = Math.min(1f, demoProgress + dt * 1000f / Tokens.T_DEMO);
                float eased = easeOut(demoProgress);
                float dyPx = eased * nominalFirePx(sensShown) * 1.15f;
                if (!demoCrossed && dyPx >= nominalFirePx(sensShown)) {
                    demoCrossed = true;
                    haptic(HapticFeedbackConstants.CLOCK_TICK);
                }
                if (demoProgress >= 1f) {
                    demoProgress = -1f;
                } else {
                    active = true;
                }
            }
        }
        // 呼吸环：正常状态且动画可用
        if (attached && shownTone == TONE_OK && Ui2.animationsEnabled()) {
            active = true;
        }
        // 交互式拖动没有弹簧
        return active;
    }

    private float helpDragOffset;
    private long lastFrameTime;

    private void postFrame() {
        if (!framePosted && attached) {
            framePosted = true;
            postOnAnimation(frame);
        }
    }

    private void startFrameIfNeeded() {
        if (!attached) {
            return;
        }
        if (anyAnimating()) {
            postFrame();
        }
    }

    private boolean anyAnimating() {
        return pressSpring.active() || vibrateS.active() || debugS.active() || sensPosS.active()
                || appPosS.active() || sensPillL.active() || sensPillW.active() || appPillL.active()
                || appPillW.active() || expandS.active() || helpS.active() || snackS.active()
                || fireS.active() || helpDragS.active() || helpFlingV != 0f
                || demoProgress >= 0f || demoStartAt > 0;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        lastFrameNanos = 0;
        if (anyAnimating() || (shownTone == TONE_OK && Ui2.animationsEnabled())) {
            postFrame();
        }
        if (!autoDemoDone) {
            autoDemoDone = true;
            if (Ui2.animationsEnabled()) {
                demoKey = selectedKey;
                demoStartAt = SystemClock.uptimeMillis() + 300;
                demoProgress = -1f;
                postFrame();
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        removeCallbacks(frame);
        framePosted = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE && attached) {
            lastFrameNanos = 0;
            postFrame();
        }
    }

    private static float easeOut(float t) {
        float u = 1f - t;
        return 1f - u * u * u;
    }

    private static float clampF(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    // ------------------------------------------------------------------ 绘制

    @Override
    protected void onDraw(Canvas canvas) {
        int w = viewW, h = viewH;
        if (w <= 0 || h <= 0) {
            return;
        }
        fill.setColor(pal.bg);
        canvas.drawRect(0, 0, w, h, fill);

        float e = expandS.value();
        float shift = (e - (diagExpanded ? 1f : 0f)) * diagBodyH;

        canvas.save();
        canvas.translate(contentLeft, contentTop - scrollY);
        int top = (int) scrollY;
        int bottom = top + (h - contentTop);

        if (yHeader + appBarH >= top && yHeader <= bottom) {
            drawHeader(canvas);
        }
        if (yStatus + statusH >= top && yStatus <= bottom) {
            drawStatus(canvas);
        }
        if (ySecGesture + secH >= top && ySecGesture <= bottom) {
            drawSection(canvas, ySecGesture, "手势", "按住字母向下滑 · 松开触发");
        }
        if (yGauge + gaugeH >= top && yGauge <= bottom) {
            drawGauge(canvas);
        }
        if (ySecPrefs + secH >= top && ySecPrefs <= bottom) {
            drawSection(canvas, ySecPrefs, "偏好", null);
        }
        if (yPrefs + prefsH >= top && yPrefs <= bottom) {
            drawPrefs(canvas);
        }
        if (ySecDiag + secH >= top && ySecDiag <= bottom) {
            drawSection(canvas, ySecDiag, "诊断", null);
        }
        if (yDiag + diagHeadH + 4 >= top && yDiag <= bottom) {
            drawDiag(canvas, e);
        }
        int below = ySecMore;
        if (below + (contentH - below) + shift >= top && below + shift <= bottom) {
            canvas.save();
            canvas.translate(0, shift);
            if (ySecMore + secH >= top && ySecMore + shift <= bottom) {
                drawSection(canvas, ySecMore, "更多", null);
            }
            if (yMore + moreH + shift >= top && yMore + shift <= bottom) {
                drawMore(canvas);
            }
            if (yFooter + footerH + shift >= top && yFooter + shift <= bottom) {
                drawFooter(canvas);
            }
            canvas.restore();
        }
        canvas.restore();

        // 顶部渐隐（内容滚到状态栏下时淡出）
        drawTopFade(canvas);

        // 帮助面板（模态）
        if (helpS.value() > 0.001f || helpOpen) {
            drawHelp(canvas);
        }
        // 提示条
        if (snackS.value() > 0.001f || snackVisible) {
            drawSnackbar(canvas);
        }
        // 无障碍焦点环
        if (a11yFocusedId != Integer.MIN_VALUE) {
            drawFocusRing(canvas);
        }
    }

    private void drawTopFade(Canvas canvas) {
        int hgt = insetT + Math.round(dp(18f));
        if (hgt <= 0) {
            return;
        }
        if (topFade == null || topFadeH != hgt) {
            topFadeH = hgt;
            topFade = new LinearGradient(0, 0, 0, hgt,
                    new int[]{pal.bg, pal.bg, Palette.alpha(pal.bg, 0)},
                    new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP);
            fill.setShader(topFade);
        }
        fill.setShader(topFade);
        canvas.drawRect(0, 0, viewW, hgt, fill);
        fill.setShader(null);
    }

    private void drawHeader(Canvas canvas) {
        float cy = yHeader + appBarH / 2f;
        // 品牌印：墨色圆角方 + 向下箭头 + 赭石点
        float sx = 0f, sy = cy - dp(16f), ss = dp(32f);
        fill.setColor(pal.fg);
        canvas.drawRoundRect(sx, sy, sx + ss, sy + ss, dp(9.5f), dp(9.5f), fill);
        glyphStroke.setColor(pal.bg);
        Glyphs.draw(canvas, Glyphs.ARROW_DOWN, sx + ss / 2f, sy + ss / 2f - dp(0.5f), ss * 0.62f, glyphStroke);
        fill.setColor(pal.primary);
        canvas.drawCircle(sx + ss - dp(5.6f), sy + ss - dp(5.6f), dp(2.6f), fill);

        float tx = ss + dp(10f);
        canvas.drawText("下滑快捷键", tx, tBrand.base(cy), tBrand.p);
        if (brandVersion.length() > 0) {
            float vx = tx + tBrand.w("下滑快捷键") + dp(8f);
            // 版本小胶囊
            float vw = tChip.w(brandVersion) + dp(12f);
            float vh = dp(18f);
            stroke.setColor(pal.line);
            stroke.setStrokeWidth(Math.max(1f, dp(1f)));
            canvas.drawRoundRect(vx, cy - vh / 2f, vx + vw, cy + vh / 2f, dp(9f), dp(9f), stroke);
            canvas.drawText(brandVersion, vx + dp(6f), tChip.base(cy), tChip.p);
        }
        // 帮助按钮（圆形描边 + ?）
        boolean pressed = pressId == ID_HELP_BTN && pressProgress > 0f;
        fill.setColor(pal.sheet);
        canvas.drawCircle(helpBtnCx, helpBtnCy, helpBtnR - dp(4f), fill);
        stroke.setColor(pal.line);
        canvas.drawCircle(helpBtnCx, helpBtnCy, helpBtnR - dp(4f) - 0.5f, stroke);
        if (pressed) {
            fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)));
            canvas.drawCircle(helpBtnCx, helpBtnCy, helpBtnR - dp(4f), fill);
        }
        glyphStroke.setColor(pal.fg2);
        Glyphs.draw(canvas, Glyphs.HELP, helpBtnCx, helpBtnCy, dp(Tokens.ICON), glyphStroke);
    }

    private void drawSection(Canvas canvas, int y, String label, String hint) {
        float cy = y + secH / 2f + dp(3f);
        fill.setColor(pal.primary);
        canvas.drawRoundRect(dp(4f), cy - dp(5.5f), dp(4f) + dp(2f), cy + dp(5.5f), dp(1f), dp(1f), fill);
        canvas.drawText(label, dp(12f), tSection.base(cy), tSection.p);
        if (hint != null) {
            canvas.drawText(hint, cw - dp(4f) - tCaption.w(hint), tCaption.base(cy + dp(0.5f)), tCaption.p);
        }
    }

    // ---- 状态卡 ----

    private void drawSheet(Canvas canvas, float top, float height, int tone) {
        float r = dp(Tokens.R_SHEET);
        int toneColor = toneColor(tone);
        boolean issue = tone == TONE_WARN || tone == TONE_DANGER;
        fill.setColor(issue ? Palette.blend(pal.sheet, toneColor, pal.dark ? 18 : 11) : pal.sheet);
        canvas.drawRoundRect(0, top, cw, top + height, r, r, fill);
        stroke.setColor(issue ? Palette.blend(pal.line, toneColor, 90) : pal.line);
        stroke.setStrokeWidth(Math.max(1f, dp(1f)));
        float inset = stroke.getStrokeWidth() / 2f;
        canvas.drawRoundRect(inset, top + inset, cw - inset, top + height - inset, r, r, stroke);
    }

    private int toneColor(int tone) {
        switch (tone) {
            case TONE_OK: return pal.success;
            case TONE_WARN: return pal.warning;
            case TONE_DANGER: return pal.danger;
            default: return pal.fg3;
        }
    }

    private void drawStatus(Canvas canvas) {
        drawSheet(canvas, yStatus, statusH, shownTone);
        float cy = yStatus + sTitleCenterY;
        float dotCx = sheetPad + dp(5f);
        int tc = toneColor(shownTone);
        // 呼吸环
        if (shownTone == TONE_OK && Ui2.animationsEnabled()) {
            long t = SystemClock.uptimeMillis() % Tokens.T_PULSE;
            float phase = t / (float) Tokens.T_PULSE;
            if (phase < 0.62f) {
                float p = phase / 0.62f;
                fill.setColor(Palette.alpha(tc, Math.round(96f * (1f - p))));
                canvas.drawCircle(dotCx, cy, dp(5f) + dp(9f) * p, fill);
            }
        }
        fill.setColor(tc);
        canvas.drawCircle(dotCx, cy, dp(4.5f), fill);

        float tx = sheetPad + dp(18f);
        int titleColor = shownTone == TONE_WARN ? pal.warning
                : shownTone == TONE_DANGER ? pal.danger
                : shownTone == TONE_NEUTRAL ? pal.fg2 : pal.fg;
        tDisplay.color(titleColor);
        canvas.drawText(shownTitle, tx, tDisplay.base(cy), tDisplay.p);
        tDisplay.color(pal.fg);
        if (shownAge.length() > 0) {
            float aw = tAgeW(shownAge);
            float ageX = cw - sheetPad - aw;
            if (tx + tDisplay.w(shownTitle) + dp(8f) < ageX) {
                canvas.drawText(shownAge, ageX, tChip.base(cy + dp(1f)), tChip.p);
            }
        }
        // 副标题（StaticLayout）
        canvas.save();
        canvas.translate(sheetPad, yStatus + sSubTop);
        subtitleLayout.draw(canvas);
        canvas.restore();
        // 发丝线
        float lineY = yStatus + sLineY;
        hair.setColor(pal.line);
        canvas.drawRect(sheetPad, lineY, cw - sheetPad, lineY + Math.max(1f, dp(1f)), hair);
        // 三项指标
        float statsTop = yStatus + sStatsTop;
        float colW = (cw - 2f * sheetPad) / 3f;
        for (int i = 0; i < 3; i++) {
            float x = sheetPad + colW * i + (i == 0 ? 0f : dp(8f));
            if (i > 0) {
                canvas.drawRect(sheetPad + colW * i, statsTop + dp(2f),
                        sheetPad + colW * i + Math.max(1f, dp(1f)), statsTop + dp(32f), hair);
            }
            canvas.drawText(STAT_LABELS[i], x, statsTop + dp(9f), tStatLabel.p);
            Txt vp = i == 2 ? tStatMono : tStat;
            canvas.drawText(statShown[i], x, statsTop + dp(28f), vp.p);
        }
        if (pressId == ID_STATUS && pressProgress > 0f) {
            fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)));
            float r = dp(Tokens.R_SHEET);
            canvas.drawRoundRect(0, yStatus, cw, yStatus + statusH, r, r, fill);
        }
    }

    private float tAgeW(String s) {
        return tChip.w(s);
    }

    // ---- 手势卡 + 刻度尺 ----

    private void drawGauge(Canvas canvas) {
        drawSheet(canvas, yGauge, gaugeH, TONE_NEUTRAL);
        float gy = yGauge;

        // 键位
        for (int i = 0; i < 26; i++) {
            drawKey(canvas, i, gy);
        }

        // 刻度尺
        float ry = gy + rulerY;
        float tx0 = rulerTx0, tx1 = rulerTx1;
        float fFrac = clampF(fireS.value(), 0f, 1f);
        int sens = model.sensitivity;
        float gatePx = nominalGatePx(sens);
        float firePx = nominalFirePx(sens);
        float gateX = tx0 + clampF(gatePx / rulerMaxPx, 0f, 1f) * (tx1 - tx0);
        float fireAt = tx0 + clampF(firePx / rulerMaxPx, 0f, 1f) * (tx1 - tx0);
        float markerX = tx0 + fFrac * (tx1 - tx0);

        // 轨道底线
        hair.setColor(pal.line);
        canvas.drawRect(rulerX0, ry, rulerX1, ry + Math.max(1f, dp(1f)), hair);
        // 死区带（0 → gate）与触发带（gate → fire）
        float bandH = dp(2.5f);
        fill.setColor(Palette.alpha(pal.fg3, 120));
        canvas.drawRoundRect(tx0, ry - bandH / 2f, Math.max(tx0 + dp(2f), gateX), ry + bandH / 2f,
                bandH / 2f, bandH / 2f, fill);
        fill.setColor(pal.accentLine);
        canvas.drawRoundRect(gateX, ry - bandH / 2f, fireAt, ry + bandH / 2f, bandH / 2f, bandH / 2f, fill);
        // 刻度（画在色带之上；主刻度高出 6dp，次刻度 3.5dp）
        int ticks = 12;
        for (int i = 0; i <= ticks; i++) {
            float x = tx0 + (tx1 - tx0) * i / ticks;
            boolean major = i % 3 == 0;
            float th = major ? dp(6f) : dp(3.5f);
            hair.setColor(Palette.alpha(pal.fg3, major ? 235 : 150));
            canvas.drawRect(x - dp(0.6f), ry - th, x + dp(0.6f), ry + dp(2.5f), hair);
        }
        // 触发线标记（弹簧滑动）
        float flash = 0f;
        if (demoProgress >= 0f && demoKey == selectedKey) {
            float dyPx = easeOut(demoProgress) * nominalFirePx(sensShown) * 1.15f;
            if (dyPx >= firePx) {
                flash = 1f - (dyPx - firePx) / Math.max(1f, firePx * 0.15f);
                flash = clampF(flash, 0f, 1f);
            }
        }
        if (draggingKey && dragKey == selectedKey && dragCrossed) {
            flash = Math.max(flash, 0.7f);
        }
        fill.setColor(pal.primary);
        canvas.drawRoundRect(markerX - dp(1.25f), ry - dp(11f) - flash * dp(2f),
                markerX + dp(1.25f), ry + dp(7f), dp(1.25f), dp(1.25f), fill);
        canvas.drawCircle(markerX, ry - dp(13f) - flash * dp(2f), dp(2.5f) + flash * dp(1.5f), fill);

        // 刻度标签
        float labelBase = ry + dp(18f);
        canvas.drawText("0", tx0, labelBase, tMicro.p);
        // 死区标签：放在死区带下方偏右（字符串在 relayout 里按档位预生成）
        String dz = rulerDzLabel;
        float dzX = Math.min(gateX + dp(8f), tx1 - tMicro.w(dz) - dp(70f));
        canvas.drawText(dz, Math.max(tx0 + dp(10f), dzX), labelBase, tMicro.p);
        tMicro.color(pal.primary);
        canvas.drawText(rulerFireLabel, rulerX1 - tMicro.w(rulerFireLabel), labelBase, tMicro.p);
        tMicro.color(pal.fg3);

        // 说明行
        float cy = gy + captionY;
        int selIdx = indexOfKey(selectedKey);
        int act = selIdx >= 0 ? keyAction[selIdx] : ACT_NONE;
        String letter = letterUpper(selectedKey);
        canvas.drawText(letter, gaugeKeyPadH + dp(2f), tLead.base(cy), tLead.p);
        float lw = tLead.w(letter);
        float ax = gaugeKeyPadH + dp(2f) + lw + dp(10f);
        if (act != ACT_NONE) {
            canvas.drawText(ACT_NAMES[act], ax, tAction.base(cy), tAction.p);
        } else {
            canvas.drawText("未映射", ax, tMuted.base(cy), tMuted.p);
        }
        String hint = act != ACT_NONE ? HINT_MAPPED : HINT_UNMAPPED;
        canvas.drawText(hint, cw - gaugeKeyPadH - dp(2f) - tCaption.w(hint), tCaption.base(cy + dp(0.5f)), tCaption.p);
        String foot = act != ACT_NONE ? FOOT_MAPPED : FOOT_UNMAPPED;
        canvas.drawText(foot, gaugeKeyPadH + dp(2f), gy + hintY - tCaption.asc, tCaption.p);

        // 演示/拖动圆点
        int dkIdx = indexOfKey(demoKey);
        if (demoProgress >= 0f && demoKey == selectedKey && selIdx >= 0) {
            drawFinger(canvas, selIdx, gy, easeOut(demoProgress) * nominalFirePx(sensShown) * 1.15f);
        }
        if (draggingKey) {
            int di = indexOfKey(dragKey);
            if (di >= 0) {
                drawFinger(canvas, di, gy, Math.max(0f, dragDy));
            }
        }
    }

    private void drawFinger(Canvas canvas, int keyIdx, float gy, float dyPx) {
        float kh = keyHpx;
        float top = gy + keyT[keyIdx];
        float cx = keyL[keyIdx] + keyW[keyIdx] / 2f;
        float fire = nominalFirePx(model.sensitivity);
        float frac = clampF(dyPx / (fire * 1.15f), 0f, 1f);
        float cy = top + dp(9f) + frac * (kh - dp(18f));
        boolean lit = dyPx >= fire;
        fill.setColor(lit ? pal.primary : pal.primaryFg);
        canvas.drawCircle(cx, cy, dp(2.6f), fill);
    }

    private static String letterUpper(char c) {
        int i = c - 'a';
        return i >= 0 && i < 26 ? LETTER_UPPER[i] : "?";
    }

    private int indexOfKey(char c) {
        for (int i = 0; i < 26; i++) {
            if (keyLabel[i].charAt(0) == c) {
                return i;
            }
        }
        return -1;
    }

    private void drawKey(Canvas canvas, int i, float gy) {
        float l = keyL[i], t = gy + keyT[i], w = keyW[i], h = keyHpx;
        float r = dp(Tokens.R_KEY);
        int act = keyAction[i];
        boolean selected = keyLabel[i].charAt(0) == selectedKey;
        boolean pressed = pressId == ID_GAUGE && pressArg == i && pressProgress > 0f;
        float rad = r;
        if (pressed) {
            rad = r - pressProgress * dp(1.5f);   // 按压微形变（M3 Expressive press shape）
        }
        if (act != ACT_NONE) {
            fill.setColor(selected ? pal.primary : pal.accentSoft);
            canvas.drawRoundRect(l, t, l + w, t + h, rad, rad, fill);
            stroke.setColor(selected ? pal.primary : pal.accentLine);
            stroke.setStrokeWidth(Math.max(1f, dp(1f)));
            if (!selected) {
                canvas.drawRoundRect(l + dp(0.5f), t + dp(0.5f), l + w - dp(0.5f), t + h - dp(0.5f), rad, rad, stroke);
            }
            float cx = l + w / 2f;
            Txt kp = selected ? tKeySel : tKeyMapped;
            canvas.drawText(keyLabel[i], cx - kp.w(keyLabel[i]) / 2f, t + h * 0.38f - (kp.asc + kp.desc) / 2f, kp.p);
            glyphStroke.setColor(selected ? pal.primaryFg : pal.primary);
            Glyphs.draw(canvas, ACT_GLYPH[act], cx, t + h * 0.71f, dp(12.5f), glyphStroke);
        } else {
            fill.setColor(pal.field);
            canvas.drawRoundRect(l, t, l + w, t + h, rad, rad, fill);
            if (selected) {
                stroke.setColor(Palette.alpha(pal.fg, 90));
                stroke.setStrokeWidth(Math.max(1f, dp(1f)));
                canvas.drawRoundRect(l + dp(0.5f), t + dp(0.5f), l + w - dp(0.5f), t + h - dp(0.5f), rad, rad, stroke);
            }
            float cx = l + w / 2f;
            canvas.drawText(keyLabel[i], cx - tKey.w(keyLabel[i]) / 2f, t + h / 2f - (tKey.asc + tKey.desc) / 2f, tKey.p);
        }
        if (pressed) {
            fill.setColor(Palette.alpha(pal.pressInk, Math.round((pal.dark ? 30 : 18) * pressProgress)));
            canvas.drawRoundRect(l, t, l + w, t + h, rad, rad, fill);
        }
    }

    // ---- 偏好卡 ----

    private void drawPrefs(Canvas canvas) {
        drawSheet(canvas, yPrefs, prefsH, TONE_NEUTRAL);
        // 行 0：震动反馈
        drawToggleRow(canvas, yPrefs + prefTop[0], "震动反馈", "触发快捷键时轻震一下", vibrateS.value(),
                ID_VIBRATE, 0);
        drawDivider(canvas, yPrefs + prefTop[1]);
        // 行 1：灵敏度
        drawSegmentRow(canvas, yPrefs + prefTop[1], "下滑灵敏度", SENS_LABELS, sensSegL, sensSegW,
                sensBarL, sensBarT, sensBarW, sensPillL.value(), sensPillW.value(), sensPosS.value(),
                model.sensitivity, ID_SENS);
        drawDivider(canvas, yPrefs + prefTop[2]);
        // 行 2：详细日志
        drawToggleRow(canvas, yPrefs + prefTop[2], "详细日志", "逐次写入 LSPosed 日志，即时生效", debugS.value(),
                ID_DEBUG, 0);
        drawDivider(canvas, yPrefs + prefTop[3]);
        // 行 3：外观
        drawSegmentRow(canvas, yPrefs + prefTop[3], "外观", APPEAR_LABELS, appSegL, appSegW,
                appBarL, appBarT, appBarW, appPillL.value(), appPillW.value(), appPosS.value(),
                model.appearance, ID_APPEARANCE);
    }

    private void drawDivider(Canvas canvas, float y) {
        hair.setColor(pal.line);
        canvas.drawRect(sheetPad, y, cw - sheetPad, y + Math.max(1f, dp(1f)), hair);
    }

    private void drawToggleRow(Canvas canvas, float rowTop, String title, String desc, float thumb,
                               int id, int arg) {
        float rowH = prefHgt[0];
        float titleBase = rowTop + dp(12f) - tRowTitle.asc;
        canvas.drawText(title, sheetPad, titleBase, tRowTitle.p);
        canvas.drawText(desc, sheetPad, titleBase + tRowTitle.lineH + dp(4f) - tCaption.asc, tCaption.p);

        // 开关
        float sw = dp(Tokens.SWITCH_W), sh = dp(Tokens.SWITCH_H);
        float left = cw - sheetPad - sw;
        float top = rowTop + (rowH - sh) / 2f;
        float radius = sh / 2f;
        int off = pal.controlLine, on = pal.primary;
        fill.setColor(lerpColor(off, on, thumb));
        canvas.drawRoundRect(left, top, left + sw, top + sh, radius, radius, fill);
        float td = dp(Tokens.SWITCH_THUMB);
        float travel = sw - td - dp(4f);
        float tcx = left + dp(2f) + td / 2f + travel * thumb;
        float tcy = top + sh / 2f;
        fill.setColor(lerpColor(pal.dark ? 0xFFFFFFFF : 0xFFFFFFFF, pal.primaryFg, thumb));
        canvas.drawCircle(tcx, tcy, td / 2f, fill);

        if (pressId == id && pressProgress > 0f) {
            fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)));
            float r = dp(14f);
            canvas.drawRoundRect(dp(4f), rowTop + dp(4f), cw - dp(4f), rowTop + rowH - dp(4f), r, r, fill);
        }
    }

    private void drawSegmentRow(Canvas canvas, float rowTop, String title, String[] labels,
                                float[] segL, float[] segW, float barL, float barT, float barW,
                                float pillL, float pillW, float pos, int selected, int id) {
        boolean useTop = (id == ID_SENS ? sensStacked : appStacked);
        if (useTop) {
            canvas.drawText(title, sheetPad, rowTop + dp(12f) - tRowTitle.asc, tRowTitle.p);
        } else {
            canvas.drawText(title, sheetPad, tRowTitle.base(rowTop + prefHgt[0] / 2f), tRowTitle.p);
        }
        float top = rowTop + barT;
        // 轨道
        fill.setColor(pal.field);
        canvas.drawRoundRect(barL, top, barL + barW, top + segHpx, dp(12f), dp(12f), fill);
        stroke.setColor(pal.line);
        stroke.setStrokeWidth(Math.max(1f, dp(1f)));
        canvas.drawRoundRect(barL + dp(0.5f), top + dp(0.5f), barL + barW - dp(0.5f), top + segHpx - dp(0.5f),
                dp(12f), dp(12f), stroke);
        // 选中滑块（弹簧位置/宽度；位置由 pillLeft 弹簧直接驱动）
        float pl = pillL, pw = pillW;
        if (pw > 1f) {
            float pt = top + dp(2f);
            float pb = top + segHpx - dp(2f);
            fill.setColor(pal.sheet);
            canvas.drawRoundRect(pl, pt, pl + pw, pb, dp(10f), dp(10f), fill);
            stroke.setColor(pal.line);
            canvas.drawRoundRect(pl + dp(0.5f), pt + dp(0.5f), pl + pw - dp(0.5f), pb - dp(0.5f), dp(10f), dp(10f), stroke);
        }
        // 标签
        float cy = top + segHpx / 2f;
        for (int i = 0; i < 3; i++) {
            float cx = segL[i] + segW[i] / 2f;
            boolean sel = i == selected;
            Txt tp = sel ? tBtn : tCaption;
            int col = sel ? pal.fg : pal.fg3;
            tp.color(col);
            canvas.drawText(labels[i], cx - tp.w(labels[i]) / 2f, tp.base(cy), tp.p);
        }
        tBtn.color(pal.fg);
        tCaption.color(pal.fg3);
        if (pressId == id && pressProgress > 0f) {
            // 按压微亮：在分段条上叠一层极淡墨
            fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * 0.6f * pressProgress)));
            canvas.drawRoundRect(barL, top, barL + barW, top + segHpx, dp(12f), dp(12f), fill);
        }
    }

    // ---- 诊断卡 ----

    private void drawDiag(Canvas canvas, float e) {
        float total = diagHeadH + e * diagBodyH;
        drawSheet(canvas, yDiag, Math.max(diagHeadH, total), TONE_NEUTRAL);

        // 头部
        float cy = yDiag + diagHeadH / 2f;
        fill.setColor(toneColor(shownDiagTone));
        canvas.drawCircle(sheetPad + dp(4f), cy, dp(4.5f), fill);
        float tx = sheetPad + dp(18f);
        float iconSize = dp(Tokens.ICON);
        float chevCx = cw - sheetPad - iconSize / 2f;
        String hint = e > 0.5f ? "收起" : "详情";
        float hw = tCaption.w(hint);
        float hintX = chevCx - iconSize / 2f - dp(5f) - hw;
        canvas.drawText(hint, hintX, tCaption.base(cy + dp(0.5f)), tCaption.p);
        float avail = hintX - dp(8f) - tx;
        String title = ellipsize(shownDiagSummary, tCardTitle.p, Math.max(0f, avail));
        canvas.drawText(title, tx, tCardTitle.base(cy), tCardTitle.p);
        glyphStroke.setColor(pal.fg3);
        Glyphs.draw(canvas, Glyphs.CHEVRON_DOWN, chevCx, cy, iconSize, glyphStroke, 180f * e, 0f);
        if (pressId == ID_DIAG_HEADER && pressProgress > 0f) {
            fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)));
            canvas.drawRoundRect(0, yDiag, cw, yDiag + diagHeadH, dp(Tokens.R_SHEET), dp(Tokens.R_SHEET), fill);
        }

        // 明细（按 e 裁剪展开）
        if (e > 0.001f) {
            float top = yDiag + diagHeadH;
            float vis = e * diagBodyH;
            canvas.save();
            canvas.clipRect(0f, top, cw, top + vis);
            // 分隔线
            hair.setColor(pal.line);
            canvas.drawRect(sheetPad, top, cw - sheetPad, top + Math.max(1f, dp(1f)), hair);
            float vx = sheetPad + diagLabelColW;
            for (int i = 0; i < 8; i++) {
                float ry = top + diagRowBase[i];
                canvas.drawText(diagShownLabels[i], sheetPad, tCaption.base(ry), tCaption.p);
                canvas.drawText(diagShownValues[i], vx, tMeta.base(ry), tMeta.p);
            }
            // 按钮
            float bt = top + diagBtnTop;
            float bl = sheetPad;
            drawButton(canvas, bl, bt, diagBtnW, diagBtnH, "重新查询", false, ID_DIAG_REFRESH);
            drawButton(canvas, bl + diagBtnW + dp(10f), bt, diagBtnW, diagBtnH, "复制诊断", true, ID_DIAG_COPY);
            canvas.restore();
        }
    }

    private void drawButton(Canvas canvas, float l, float t, float w, float h, String label,
                            boolean primary, int id) {
        float r = dp(Tokens.R_CONTROL);
        if (primary) {
            fill.setColor(pal.primary);
            canvas.drawRoundRect(l, t, l + w, t + h, r, r, fill);
            canvas.drawText(label, l + (w - tBtnOn.w(label)) / 2f, tBtnOn.base(t + h / 2f), tBtnOn.p);
        } else {
            fill.setColor(pal.field);
            canvas.drawRoundRect(l, t, l + w, t + h, r, r, fill);
            stroke.setColor(pal.line);
            stroke.setStrokeWidth(Math.max(1f, dp(1f)));
            canvas.drawRoundRect(l + dp(0.5f), t + dp(0.5f), l + w - dp(0.5f), t + h - dp(0.5f), r, r, stroke);
            canvas.drawText(label, l + (w - tBtn.w(label)) / 2f, tBtn.base(t + h / 2f), tBtn.p);
        }
        if (pressId == id && pressProgress > 0f) {
            fill.setColor(Palette.alpha(primary ? 0xFFFFFFFF : pal.pressInk,
                    Math.round((primary ? 40 : pal.pressAlpha) * pressProgress)));
            canvas.drawRoundRect(l, t, l + w, t + h, r, r, fill);
        }
    }

    // ---- 更多 / 页脚 ----

    private void drawMore(Canvas canvas) {
        drawSheet(canvas, yMore, moreH, TONE_NEUTRAL);
        for (int i = 0; i < 3; i++) {
            float cy = moreTop[i] + moreRowH / 2f;
            if (i > 0) {
                drawDivider(canvas, moreTop[i]);
            }
            canvas.drawText(MORE_TITLES[i], sheetPad, tRowTitle.base(cy), tRowTitle.p);
            float iconSize = dp(Tokens.ICON);
            float iconCx = cw - sheetPad - iconSize / 2f;
            int glyph = i == 0 ? Glyphs.CHEVRON_DOWN : (i == 1 ? Glyphs.REFRESH : Glyphs.EXTERNAL);
            float rot = i == 0 ? -90f : 0f;
            glyphStroke.setColor(pal.fg3);
            Glyphs.draw(canvas, glyph, iconCx, cy, iconSize, glyphStroke, rot, 0f);
            String value = i == 1 ? moreShownUpdate : null;
            if (value != null && value.length() > 0) {
                float vw = tCaption.w(value);
                canvas.drawText(value, iconCx - iconSize / 2f - dp(8f) - vw, tCaption.base(cy + dp(0.5f)), tCaption.p);
            }
            int id = i == 0 ? ID_MORE_HELP : (i == 1 ? ID_MORE_UPDATE : ID_MORE_REPO);
            if (pressId == id && pressProgress > 0f) {
                fill.setColor(Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)));
                canvas.drawRoundRect(dp(4f), moreTop[i] + dp(3f), cw - dp(4f), moreTop[i] + moreRowH - dp(3f),
                        dp(12f), dp(12f), fill);
            }
        }
    }

    private void drawFooter(Canvas canvas) {
        String f = shownFooter;
        if (f == null || f.length() == 0) {
            return;
        }
        float w = tChip.w(f);
        canvas.drawText(f, (cw - w) / 2f, tChip.base(yFooter + footerH / 2f), tChip.p);
    }

    // ---- 帮助面板 ----

    private void layoutHelp() {
        float maxH = viewH * 0.86f;
        int bodyW = cw - 2 * Math.round(dp(24f));
        if (helpLayoutW != bodyW) {
            helpLayoutW = bodyW;
            for (int i = 0; i < HELP_BODIES.length; i++) {
                helpLayouts[i] = Ui2.layout(HELP_BODIES[i], tHelpBody, pal.fg, bodyW,
                        Math.round(dp(5f)), Layout.Alignment.ALIGN_NORMAL);
            }
        }
        float h = dp(20f) + dp(48f) + dp(4f);
        for (int i = 0; i < 3; i++) {
            h += dp(26f) + helpLayouts[i].getHeight() + dp(6f);
        }
        h += dp(18f) + dp(36f) + dp(24f);
        helpH = Math.min(maxH, Math.max(dp(260f), h));
        helpPanelTop = viewH - helpH;
        float y = helpPanelTop + dp(20f) + dp(48f) + dp(4f);
        helpBodyTop = y;
        float contentH = 0;
        for (int i = 0; i < 3; i++) {
            contentH += dp(26f) + helpLayouts[i].getHeight() + dp(6f);
        }
        float linksY = contentH + dp(14f);
        contentH = linksY + dp(36f) + dp(20f);
        helpScrollMax = Math.max(0f, contentH - (helpH - (dp(20f) + dp(48f) + dp(4f))));
        helpLinkY = helpPanelTop + dp(20f) + dp(48f) + dp(4f) + linksY - helpScroll;
        float x = dp(24f);
        for (int i = 0; i < 3; i++) {
            float w = tHelpLink.w(HELP_LINKS[i]);
            helpLinkL[i] = x;
            helpLinkR[i] = x + w;
            x += w + dp(20f);
        }
        helpCloseCx = cw - dp(24f) - dp(22f);
        helpCloseCy = helpPanelTop + dp(20f) + dp(24f);
    }

    private void drawHelp(Canvas canvas) {
        float p = clampF(helpS.value(), 0f, 1.05f);
        int alpha = Math.round(255 * 0.5f * Math.min(1f, p));
        fill.setColor(Palette.alpha(pal.scrim & 0x00FFFFFF, alpha));
        canvas.drawRect(0, 0, viewW, viewH, fill);

        float offset = (1f - p) * (helpH + dp(40f)) + helpDragOffset;
        float top = helpPanelTop + offset;
        canvas.save();
        canvas.translate(contentLeft, top);
        // 面板：顶部两角圆角，底部两角直（面板贴屏幕底）
        float r = dp(28f);
        fill.setColor(pal.sheet);
        canvas.drawRoundRect(0, 0, cw, helpH, r, r, fill);
        canvas.drawRect(0, helpH - r, cw, helpH, fill);
        // 顶部描边：只画上沿与两侧（下沿在屏幕外）
        stroke.setColor(pal.line);
        stroke.setStrokeWidth(Math.max(1f, dp(1f)));
        canvas.save();
        canvas.clipRect(0f, 0f, cw, helpH);
        canvas.drawRoundRect(0.5f, 0.5f, cw - 0.5f, helpH + r, r, r, stroke);
        canvas.restore();

        // 手柄
        fill.setColor(Palette.alpha(pal.fg3, 120));
        canvas.drawRoundRect((cw - dp(38f)) / 2f, dp(8f), (cw + dp(38f)) / 2f, dp(12f), dp(2f), dp(2f), fill);

        // 标题与关闭
        canvas.drawText(HELP_TITLE, dp(24f), tHelpTitle.base(dp(20f) + dp(24f)), tHelpTitle.p);
        float cx = cw - dp(24f) - dp(22f);
        float cy = dp(20f) + dp(24f);
        boolean cp = pressId == ID_HELP_CLOSE && pressProgress > 0f;
        fill.setColor(cp ? Palette.alpha(pal.pressInk, Math.round(pal.pressAlpha * pressProgress)) : pal.field);
        canvas.drawCircle(cx, cy, dp(18f), fill);
        glyphStroke.setColor(pal.fg2);
        Glyphs.draw(canvas, Glyphs.CLOSE, cx, cy, dp(18f), glyphStroke);

        // 滚动区裁剪：从 header 下到面板底
        float bodyTop = dp(20f) + dp(48f) + dp(4f);
        float bodyBottom = helpH - dp(8f);
        canvas.save();
        canvas.clipRect(0f, bodyTop, cw, bodyBottom);
        float y = bodyTop - helpScroll;
        for (int i = 0; i < 3; i++) {
            if (y > bodyBottom || y + dp(26f) + helpLayouts[i].getHeight() < bodyTop) {
                y += dp(26f) + helpLayouts[i].getHeight() + dp(6f);
                continue;
            }
            canvas.drawText(HELP_SECTIONS[i], dp(24f), y + dp(26f) - dp(8f), tHelpSection.p);
            canvas.save();
            canvas.translate(dp(24f), y + dp(26f));
            helpLayouts[i].draw(canvas);
            canvas.restore();
            y += dp(26f) + helpLayouts[i].getHeight() + dp(6f);
        }
        // 链接
        float ly = y + dp(14f);
        if (ly + dp(36f) > bodyTop && ly < bodyBottom) {
            for (int i = 0; i < 3; i++) {
                float lx = dp(24f);
                for (int k = 0; k < i; k++) {
                    lx += tHelpLink.w(HELP_LINKS[k]) + dp(20f);
                }
                canvas.drawText(HELP_LINKS[i], lx, tHelpLink.base(ly + dp(18f)), tHelpLink.p);
            }
        }
        canvas.restore();
        canvas.restore();
    }

    // ---- 提示条 ----

    private void drawSnackbar(Canvas canvas) {
        float p = clampF(snackS.value(), 0f, 1f);
        if (snackW <= 0f) {
            layoutSnackbar(viewW - 2 * padH);
        }
        float left = (viewW - snackW) / 2f;
        float bottom = viewH - insetB - dp(16f);
        float top = bottom - snackH + (1f - p) * dp(24f);
        fill.setColor(Palette.alpha(pal.inverseBg, Math.round(255 * p)));
        canvas.drawRoundRect(left, top, left + snackW, top + snackH, dp(16f), dp(16f), fill);
        int alpha = Math.round(255 * p);
        tSnack.p.setAlpha(alpha);
        tSnackAction.p.setAlpha(alpha);
        float cy = top + snackH / 2f;
        float avail = snackW - 2 * dp(16f) - (snackAction != null ? tSnackAction.w(snackAction) + dp(10f) : 0f);
        String msg = ellipsize(snackMsg, tSnack.p, Math.max(10f, avail));
        canvas.drawText(msg, left + dp(16f), tSnack.base(cy), tSnack.p);
        if (snackAction != null) {
            canvas.drawText(snackAction, left + snackW - dp(16f) - tSnackAction.w(snackAction),
                    tSnackAction.base(cy), tSnackAction.p);
        }
        tSnack.p.setAlpha(255);
        tSnackAction.p.setAlpha(255);
    }

    private void layoutSnackbar(int maxW) {
        float actionW = snackAction != null ? tSnackAction.w(snackAction) + dp(10f) : 0f;
        float msgW = tSnack.w(snackMsg);
        float desired = msgW + 2 * dp(16f) + actionW;
        snackW = Math.min(maxW, Math.max(dp(120f), desired));
        snackH = dp(48f);
        snackL = (viewW - snackW) / 2f;
    }

    public void showSnackbar(String msg, String action, Runnable run) {
        snackMsg = msg == null ? "" : msg;
        snackAction = action;
        snackRun = run;
        removeCallbacks(snackDismiss);
        int maxW = Math.max(100, viewW - 2 * Math.round(dp(Tokens.PAGE_GUTTER)));
        layoutSnackbar(maxW);
        snackVisible = true;
        snackS.snap(0f);
        snackS.to(1f, Ui2.animationsEnabled());
        postDelayed(snackDismiss, action != null ? Tokens.T_SNACK_HOLD_ACTION : Tokens.T_SNACK_HOLD);
        announceForAccessibility(snackMsg + (action != null ? "，" + action : ""));
        startFrameIfNeeded();
        invalidate();
    }

    private void hideSnackbar() {
        removeCallbacks(snackDismiss);
        if (!snackVisible) {
            return;
        }
        snackVisible = false;
        snackS.to(0f, Ui2.animationsEnabled());
        if (!Ui2.animationsEnabled()) {
            snackS.snap(0f);
        }
        startFrameIfNeeded();
        invalidate();
    }

    // ---- 帮助面板控制 ----

    public void openHelp() {
        if (helpOpen) {
            return;
        }
        helpOpen = true;
        helpScroll = 0f;
        helpDragOffset = 0f;
        layoutHelp();
        helpS.snap(0f);
        helpS.to(1f, Ui2.animationsEnabled());
        if (!Ui2.animationsEnabled()) {
            helpS.snap(1f);
        }
        announceForAccessibility(HELP_TITLE);
        startFrameIfNeeded();
        invalidate();
    }

    private void closeHelp() {
        if (!helpOpen) {
            return;
        }
        helpOpen = false;
        helpS.to(0f, Ui2.animationsEnabled());
        if (!Ui2.animationsEnabled()) {
            helpS.snap(0f);
        }
        startFrameIfNeeded();
        invalidate();
    }

    public boolean isHelpOpen() {
        return helpOpen;
    }

    /** 返回键：帮助面板打开时收起并消费事件。 */
    public boolean closeOverlay() {
        if (helpOpen) {
            closeHelp();
            return true;
        }
        return false;
    }

    // ---- 无障碍焦点环 ----

    private void drawFocusRing(Canvas canvas) {
        int[] b = nodeBounds(a11yFocusedId);
        if (b == null) {
            return;
        }
        stroke.setColor(pal.primary);
        stroke.setStrokeWidth(dp(2f));
        float r = dp(10f);
        canvas.drawRoundRect(b[0] - dp(3f), b[1] - dp(3f), b[2] + dp(3f), b[3] + dp(3f), r, r, stroke);
    }

    // ------------------------------------------------------------------ 触摸

    private static final int MODE_NONE = 0, MODE_SCROLL = 1, MODE_TAP = 2, MODE_KEY_DRAG = 3,
            MODE_HELP = 4, MODE_HELP_DRAG = 5, MODE_HELP_SCROLL = 6;

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        float x = e.getX(), y = e.getY();
        if (helpOpen) {
            return handleHelpTouch(e, action, x, y);
        }
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                touchDownX = x;
                touchDownY = y;
                downY0 = y;
                lastTouchTime = e.getEventTime();
                flinging = false;
                scroller.forceFinished(true);
                pressId = -1;
                pressArg = -1;
                touchMode = MODE_NONE;
                if (snackVisible && snackS.value() > 0.5f && hitSnack(x, y)) {
                    touchMode = MODE_TAP;
                    pressId = ID_SNACK;
                    pressSpring.snap(1f);
                    return true;
                }
                int id = hitTest(x, y);
                if (id == 0) {
                    touchMode = MODE_SCROLL;
                } else if (id == ID_GAUGE) {
                    int k = hitKey(x, y);
                    if (k >= 0) {
                        pressId = ID_GAUGE;
                        pressArg = k;
                        pressSpring.snap(1f);
                        touchMode = MODE_TAP;
                        invalidate();
                    } else {
                        touchMode = MODE_SCROLL;
                    }
                } else {
                    pressId = id;
                    pressArg = hitArg;
                    pressSpring.snap(1f);
                    touchMode = MODE_TAP;
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (touchMode == MODE_TAP) {
                    float dy = y - touchDownY;
                    float dx = x - touchDownX;
                    if (pressId == ID_GAUGE) {
                        if (dy > touchSlop) {
                            // 按住键位向下拖 = 在设置页里试手势
                            touchMode = MODE_KEY_DRAG;
                            draggingKey = true;
                            dragKey = keyLabel[pressArg].charAt(0);
                            dragDy = 0f;
                            dragCrossed = false;
                            cancelPress();
                            pressSpring.snap(0f);
                            invalidate();
                            return true;
                        }
                        if (dy < -touchSlop || Math.abs(dx) > touchSlop * 2) {
                            cancelPress();
                            touchMode = MODE_NONE;
                            invalidate();
                        }
                        return true;
                    }
                    // 任意可点控件上纵向拖动：把焦点交给滚动（与系统 ScrollView 的拦截时机一致）
                    if (Math.abs(dy) > touchSlop && Math.abs(dy) > Math.abs(dx)) {
                        cancelPress();
                        touchMode = MODE_SCROLL;
                        scrollY = clampF(scrollY - (y - touchDownY), 0f, maxScroll);
                        downY0 = y;
                        lastTouchTime = e.getEventTime();
                        flingVy = 0f;
                        invalidate();
                        return true;
                    }
                    boolean segment = pressId == ID_SENS || pressId == ID_APPEARANCE;
                    if (!segment && (Math.abs(dx) > touchSlop * 2 || Math.abs(dy) > touchSlop * 2)) {
                        cancelPress();              // 滑出目标：取消按压
                        touchMode = MODE_NONE;
                        invalidate();
                    }
                    return true;
                }
                if (touchMode == MODE_KEY_DRAG) {
                    dragDy = y - touchDownY;
                    float fire = nominalFirePx(sensShown);
                    if (!dragCrossed && dragDy >= fire) {
                        dragCrossed = true;
                        haptic(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    invalidate();
                    return true;
                }
                if (touchMode == MODE_TAP) {
                    if (Math.abs(y - touchDownY) > touchSlop * 2 || Math.abs(x - touchDownX) > touchSlop * 2) {
                        // 手指滑出目标：取消按压
                        if (pressId != ID_SENS && pressId != ID_APPEARANCE) {
                            pressId = -1;
                            pressArg = -1;
                            pressSpring.to(0f, Ui2.animationsEnabled());
                            touchMode = MODE_NONE;
                            invalidate();
                        }
                    }
                    return true;
                }
                if (touchMode == MODE_SCROLL) {
                    long dt = Math.max(1, e.getEventTime() - lastTouchTime);
                    flingVy = (downY0 - y) / (dt / 1000f);
                    scrollY = clampF(scrollY - (y - downY0), 0f, maxScroll);
                    downY0 = y;
                    lastTouchTime = e.getEventTime();
                    invalidate();
                    return true;
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                float vy = flingVy;
                if (touchMode == MODE_TAP) {
                    int tapId = pressId;
                    if (tapId == ID_SENS || tapId == ID_APPEARANCE) {
                        // 分段控件：按松手位置判定（先取 id，再清 pressId）
                        int seg = hitSegment(tapId, x, y);
                        pressId = -1;
                        pressArg = -1;
                        pressSpring.to(0f, Ui2.animationsEnabled());
                        if (seg >= 0) {
                            tapSegment(tapId == ID_SENS ? 0 : 1, seg);
                        }
                        invalidate();
                    } else if (tapId == ID_GAUGE) {
                        int k = pressArg;
                        pressId = -1;
                        pressArg = -1;
                        pressSpring.to(0f, Ui2.animationsEnabled());
                        if (k >= 0 && hitKey(x, y) == k) {
                            selectKeyByTap(k);
                        }
                        invalidate();
                    } else if (pressId != -1) {
                        int id = pressId;
                        pressId = -1;
                        pressArg = -1;
                        pressSpring.to(0f, Ui2.animationsEnabled());
                        tap(id);
                        invalidate();
                    }
                } else if (touchMode == MODE_KEY_DRAG) {
                    int k = indexOfKey(dragKey);
                    draggingKey = false;
                    if (k >= 0 && dragCrossed) {
                        // 在设置页里「真的滑过了触发线」：选中的键亮起并轻震，caption 保持
                        selectedKey = dragKey;
                        haptic(HapticFeedbackConstants.CLOCK_TICK);
                    } else if (k >= 0 && Math.abs(dragDy) <= touchSlop) {
                        selectKeyByTap(k);
                    }
                    dragDy = 0f;
                    dragCrossed = false;
                    invalidate();
                } else if (touchMode == MODE_SCROLL) {
                    // 补上松手前的最后一点位移
                    scrollY = clampF(scrollY - (y - downY0), 0f, maxScroll);
                    if (Math.abs(vy) > minFlingVel) {
                        // flingVy = (上一个 y − 当前 y) / dt：手指上移时为正，scrollY 应继续增大 —— 同号传入
                        scroller.fling(0, Math.round(scrollY), 0,
                                Math.round(clampF(vy, -maxFlingVel, maxFlingVel)),
                                0, 0, 0, maxScroll);
                        flinging = true;
                        postInvalidateOnAnimation();
                    }
                    invalidate();
                }
                touchMode = MODE_NONE;
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                pressId = -1;
                pressArg = -1;
                pressSpring.to(0f, Ui2.animationsEnabled());
                draggingKey = false;
                dragDy = 0f;
                touchMode = MODE_NONE;
                invalidate();
                return true;
            }
            default:
                return super.onTouchEvent(e);
        }
    }

    private int hitArg = -1;
    private float flingVy;

    /** 取消当前按压态（进入滚动 / 滑出目标 / 转成手势拖动时共用）。 */
    private void cancelPress() {
        pressId = -1;
        pressArg = -1;
        pressSpring.to(0f, Ui2.animationsEnabled());
    }

    private boolean hitSnack(float x, float y) {
        float bottom = viewH - insetB - dp(16f);
        float top = bottom - snackH;
        return x >= snackL && x <= snackL + snackW && y >= top - dp(4f) && y <= bottom + dp(4f);
    }

    /** 屏幕坐标 → 虚拟节点 id（0 = 空白/可滚动区）。同时填 {@link #hitArg}。 */
    private int hitTest(float sx, float sy) {
        hitArg = -1;
        float x = sx - contentLeft;
        float y = sy - contentTop + scrollY;
        // 头部帮助按钮
        if (sy < insetT + yHeader + appBarH) {
            if (x >= cw - dp(Tokens.ICON_BTN) - dp(4f) && y >= yHeader && y <= yHeader + appBarH) {
                return ID_HELP_BTN;
            }
            return 0;
        }
        if (y >= yStatus && y < yStatus + statusH) {
            return ID_STATUS;
        }
        if (y >= yGauge && y < yGauge + gaugeH) {
            return ID_GAUGE;
        }
        if (y >= yPrefs && y < yPrefs + prefsH) {
            float ry = y - yPrefs;
            int row = -1;
            for (int i = 0; i < 4; i++) {
                if (ry >= prefTop[i] && ry < prefTop[i] + prefHgt[i]) {
                    row = i;
                    break;
                }
            }
            if (row < 0) {
                return 0;
            }
            if (row == 0) {
                return ID_VIBRATE;
            }
            if (row == 1) {
                if (hitSegment(ID_SENS, sx, sy) >= 0) {
                    return ID_SENS;
                }
                return ID_SENS;
            }
            if (row == 2) {
                return ID_DEBUG;
            }
            if (row == 3) {
                return ID_APPEARANCE;
            }
        }
        // 诊断卡（及其下方位移）
        float e = expandS.value();
        float shift = (e - (diagExpanded ? 1f : 0f)) * diagBodyH;
        float dy = y - shift;
        if (dy >= yDiag && dy < yDiag + diagHeadH) {
            return ID_DIAG_HEADER;
        }
        if (diagExpanded && dy >= yDiag + diagHeadH && dy < yDiag + diagHeadH + diagBodyH) {
            float rel = dy - (yDiag + diagHeadH) - diagBtnTop;
            if (rel >= 0 && rel <= diagBtnH) {
                float lx = x - sheetPad;
                if (lx >= 0 && lx <= diagBtnW) {
                    return ID_DIAG_REFRESH;
                }
                if (lx >= diagBtnW + dp(10f) && lx <= 2 * diagBtnW + dp(10f)) {
                    return ID_DIAG_COPY;
                }
            }
            return ID_DIAG_BODY;
        }
        if (dy >= yMore && dy < yMore + moreH) {
            int row = (int) ((dy - yMore) / moreRowH);
            if (row == 0) return ID_MORE_HELP;
            if (row == 1) return ID_MORE_UPDATE;
            if (row == 2) return ID_MORE_REPO;
        }
        return 0;
    }

    private int hitKey(float sx, float sy) {
        float x = sx - contentLeft;
        float y = sy - contentTop + scrollY - yGauge;
        for (int i = 0; i < 26; i++) {
            if (x >= keyL[i] && x <= keyL[i] + keyW[i] && y >= keyT[i] && y <= keyT[i] + keyHpx) {
                return i;
            }
        }
        return -1;
    }

    /** 分段控件的命中：返回 0–2，否则 -1。 */
    private int hitSegment(int id, float sx, float sy) {
        float x = sx - contentLeft;
        float y = sy - contentTop + scrollY;
        int row = id == ID_SENS ? 1 : 3;
        float top = yPrefs + prefTop[row] + (id == ID_SENS ? sensBarT : appBarT);
        if (y < top - dp(6f) || y > top + segHpx + dp(6f)) {
            return -1;
        }
        float[] segL = id == ID_SENS ? sensSegL : appSegL;
        float[] segW = id == ID_SENS ? sensSegW : appSegW;
        for (int i = 0; i < 3; i++) {
            if (x >= segL[i] && x < segL[i] + segW[i]) {
                return i;
            }
        }
        return -1;
    }

    private void tap(int id) {
        switch (id) {
            case ID_HELP_BTN:
            case ID_MORE_HELP:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                openHelp();
                break;
            case ID_STATUS:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onStatusClick();
                break;
            case ID_VIBRATE: {
                boolean next = !model.vibrate;
                model.vibrate = next;
                vibrateS.to(next ? 1f : 0f, Ui2.animationsEnabled());
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onVibrateToggle(next);
                startFrameIfNeeded();
                break;
            }
            case ID_DEBUG: {
                boolean next = !model.debug;
                model.debug = next;
                debugS.to(next ? 1f : 0f, Ui2.animationsEnabled());
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onDebugToggle(next);
                startFrameIfNeeded();
                break;
            }
            case ID_DIAG_HEADER: {
                setDiagExpanded(!diagExpanded, true);
                break;
            }
            case ID_DIAG_REFRESH:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onDiagRefresh();
                break;
            case ID_DIAG_COPY:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onDiagCopy();
                break;
            case ID_MORE_UPDATE:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onUpdateClick();
                updateRowPressed();
                break;
            case ID_MORE_REPO:
                haptic(HapticFeedbackConstants.CLOCK_TICK);
                if (listener != null) listener.onRepoClick();
                break;
            case ID_SNACK: {
                Runnable r = snackRun;
                snackRun = null;
                hideSnackbar();
                if (r != null) {
                    r.run();
                }
                break;
            }
            default:
                break;
        }
    }

    private void updateRowPressed() {
        // 保留：外部状态回来前无额外动作
    }

    private void tapSegment(int which, int index) {
        haptic(HapticFeedbackConstants.CLOCK_TICK);
        if (which == 0) {
            if (index == model.sensitivity) {
                return;
            }
            int prev = model.sensitivity;
            model.sensitivity = index;
            int i = clamp(index, 0, 2);
            sensPillL.to(sensSegL[i], Ui2.animationsEnabled());
            sensPillW.to(sensSegW[i], Ui2.animationsEnabled());
            sensPosS.to(i, Ui2.animationsEnabled());
            fireS.to(nominalFirePx(i) / rulerMaxPx, Ui2.animationsEnabled());
            sensShown = i;
            if (listener != null) listener.onSensitivitySelect(index);
            startFrameIfNeeded();
        } else {
            if (index == model.appearance) {
                return;
            }
            model.appearance = index;
            int i = clamp(index, 0, 2);
            appPillL.to(appSegL[i], Ui2.animationsEnabled());
            appPillW.to(appSegW[i], Ui2.animationsEnabled());
            appPosS.to(i, Ui2.animationsEnabled());
            if (listener != null) listener.onAppearanceSelect(index);
            startFrameIfNeeded();
        }
    }

    private void selectKeyByTap(int idx) {
        char c = keyLabel[idx].charAt(0);
        selectedKey = c;
        haptic(HapticFeedbackConstants.CLOCK_TICK);
        if (keyAction[idx] != ACT_NONE && Ui2.animationsEnabled()) {
            demoKey = c;
            demoStartAt = SystemClock.uptimeMillis() + 60;
            demoProgress = -1f;
            demoCrossed = false;
            startFrameIfNeeded();
        }
        invalidate();
    }

    public void setDiagExpanded(boolean expanded, boolean animate) {
        if (diagExpanded == expanded) {
            return;
        }
        diagExpanded = expanded;
        expandS.to(expanded ? 1f : 0f, animate && Ui2.animationsEnabled());
        if (!animate || !Ui2.animationsEnabled()) {
            expandS.snap(expanded ? 1f : 0f);
        }
        relayout();
        if (listener != null) listener.onDiagExpanded(expanded);
        startFrameIfNeeded();
        invalidate();
    }

    public boolean isDiagExpanded() {
        return diagExpanded;
    }

    // ---- 帮助面板触摸 ----

    private boolean handleHelpTouch(MotionEvent e, int action, float x, float y) {
        float cx = x - contentLeft;
        float p = clampF(helpS.value(), 0f, 1.05f);
        float offset = (1f - p) * (helpH + dp(40f)) + helpDragOffset;
        float top = helpPanelTop + offset;
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                touchDownX = x;
                touchDownY = y;
                pressId = -1;
                if (y < top) {
                    helpTouch = 3;       // 点遮罩关闭
                    return true;
                }
                // 关闭按钮
                if (Math.abs(cx - helpCloseCx) < dp(28f) && Math.abs(y - top - dp(44f)) < dp(28f)) {
                    pressId = ID_HELP_CLOSE;
                    pressSpring.snap(1f);
                    helpTouch = 0;
                    invalidate();
                    return true;
                }
                // 链接
                float ly = helpLinkY + dp(18f);
                if (Math.abs(y - ly) < dp(22f)) {
                    helpTouch = 4;
                    helpLinkIdx = -1;
                    for (int i = 0; i < 3; i++) {
                        if (cx >= helpLinkL[i] - dp(6f) && cx <= helpLinkR[i] + dp(6f)) {
                            helpLinkIdx = i;
                            break;
                        }
                    }
                    return true;
                }
                if (y < top + dp(72f)) {
                    helpTouch = 1;       // 拖动手柄/标题区
                    helpDownY = y;
                    helpDragStart = helpDragOffset;
                    helpDragS.snap(0f);
                    return true;
                }
                helpTouch = 2;           // 滚动正文
                helpDownY = y;
                helpFlingV = 0f;
                lastTouchTime = e.getEventTime();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (helpTouch == 1) {
                    float dy = Math.max(0f, y - helpDownY);
                    helpDragOffset = helpDragStart + dy;
                    invalidate();
                } else if (helpTouch == 2) {
                    long dt = Math.max(1, e.getEventTime() - lastTouchTime);
                    helpVelY = (helpDownY - y) / (dt / 1000f);
                    helpScroll = clampF(helpScroll - (y - helpDownY), 0f, helpScrollMax);
                    lastTouchTime = e.getEventTime();
                    helpDownY = y;
                    layoutHelp();
                    invalidate();
                } else if (helpTouch == 4) {
                    int idx = -1;
                    float ly = helpLinkY + dp(18f);
                    if (Math.abs(y - ly) < dp(26f)) {
                        for (int i = 0; i < 3; i++) {
                            if (cx >= helpLinkL[i] - dp(6f) && cx <= helpLinkR[i] + dp(6f)) {
                                idx = i;
                                break;
                            }
                        }
                    }
                    helpLinkIdx = idx;
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (helpTouch == 3) {
                    closeHelp();
                } else if (helpTouch == 1) {
                    if (helpDragOffset > dp(72f)) {
                        closeHelp();
                    } else {
                        float from = helpDragOffset;
                        helpDragS.snap(from);
                        helpDragS.to(0f, Ui2.animationsEnabled());
                        if (!Ui2.animationsEnabled()) {
                            helpDragOffset = 0f;
                            helpDragS.snap(0f);
                        }
                        startFrameIfNeeded();
                    }
                } else if (helpTouch == 2) {
                    if (Math.abs(helpVelY) > dp(600f)) {
                        helpFlingV = helpVelY * 0.9f;
                        startFrameIfNeeded();
                    } else {
                        helpFlingV = 0f;
                    }
                } else if (helpTouch == 4 && helpLinkIdx >= 0) {
                    haptic(HapticFeedbackConstants.CLOCK_TICK);
                    if (listener != null) listener.onHelpLink(helpLinkIdx);
                    helpLinkIdx = -1;
                }
                if (pressId == ID_HELP_CLOSE) {
                    pressId = -1;
                    pressSpring.to(0f, Ui2.animationsEnabled());
                    if (helpTouch == 0) {
                        closeHelp();
                    }
                }
                helpTouch = 0;
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                helpTouch = 0;
                pressId = -1;
                pressSpring.to(0f, Ui2.animationsEnabled());
                invalidate();
                return true;
            }
            default:
                return true;
        }
    }

    // ------------------------------------------------------------------ 滚动惯性

    @Override
    public void computeScroll() {
        if (!flinging) {
            return;
        }
        if (scroller.computeScrollOffset()) {
            scrollY = clampF(scroller.getCurrY(), 0f, maxScroll);
            if (scroller.isFinished()) {
                flinging = false;
            } else {
                postInvalidateOnAnimation();
            }
            invalidate();
        } else {
            flinging = false;
        }
    }

    @Override
    public boolean canScrollVertically(int direction) {
        if (direction > 0) {
            return scrollY < maxScroll - 0.5f;
        }
        return scrollY > 0.5f;
    }

    // ------------------------------------------------------------------ 颜色插值

    private static int lerpColor(int a, int b, float t) {
        if (t <= 0f) return a;
        if (t >= 1f) return b;
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * t);
        int g = Math.round(ag + (bg - ag) * t);
        int bl = Math.round(ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    // ------------------------------------------------------------------ 触感

    private void haptic(int constant) {
        try {
            performHapticFeedback(constant);
        } catch (Throwable t) {
            // 部分设备无马达：交互不受影响
        }
    }

    // ------------------------------------------------------------------ 无障碍：虚拟节点

    private static final class Ui2 {
        static boolean animationsEnabled() {
            try {
                return android.animation.ValueAnimator.areAnimatorsEnabled();
            } catch (Throwable t) {
                return true;
            }
        }

        static StaticLayout layout(CharSequence text, Txt txt, int color, int width, int lineExtraPx,
                                   Layout.Alignment align) {
            TextPaint tp = new TextPaint(txt.p);
            tp.setColor(color);
            StaticLayout.Builder b = StaticLayout.Builder.obtain(text, 0, text.length(), tp, Math.max(1, width))
                    .setAlignment(align)
                    .setIncludePad(false)
                    .setLineSpacing(lineExtraPx, 1f)
                    .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
                    .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
            return b.build();
        }
    }

    @Override
    public AccessibilityNodeProvider getAccessibilityNodeProvider() {
        if (provider == null) {
            provider = new Provider();
        }
        return provider;
    }

    /** 虚拟节点 id 列表（阅读顺序）；帮助面板打开时只给帮助面板的节点。 */
    int[] visibleNodeIds() {
        if (helpOpen) {
            return new int[]{ID_HELP_CLOSE, ID_HELP_LINK_REPO, ID_HELP_LINK_DOCS, ID_HELP_LINK_ACC};
        }
        if (diagExpanded) {
            return new int[]{ID_HELP_BTN, ID_STATUS, ID_GAUGE, ID_VIBRATE, ID_SENS, ID_DEBUG,
                    ID_APPEARANCE, ID_DIAG_HEADER, ID_DIAG_BODY, ID_DIAG_REFRESH, ID_DIAG_COPY,
                    ID_MORE_HELP, ID_MORE_UPDATE, ID_MORE_REPO};
        }
        return new int[]{ID_HELP_BTN, ID_STATUS, ID_GAUGE, ID_VIBRATE, ID_SENS, ID_DEBUG,
                ID_APPEARANCE, ID_DIAG_HEADER, ID_MORE_HELP, ID_MORE_UPDATE, ID_MORE_REPO};
    }

    /** 节点在视图坐标里的矩形 [l,t,r,b]（屏幕 px）。 */
    int[] nodeBounds(int id) {
        if (id == Integer.MIN_VALUE) {
            return null;
        }
        int l = 0, t = 0, r = viewW, b = viewH;
        if (id >= 20 && id <= 23) {
            // 帮助面板节点（ID_HELP_CLOSE / 三个外链）
            float p = clampF(helpS.value(), 0f, 1f);
            float top = helpPanelTop + (1f - p) * (helpH + dp(40f)) + helpDragOffset;
            if (id == ID_HELP_CLOSE) {
                return new int[]{contentLeft + Math.round(helpCloseCx - dp(24f)), Math.round(top + dp(20f)),
                        contentLeft + Math.round(helpCloseCx + dp(24f)), Math.round(top + dp(68f))};
            }
            int i = id == ID_HELP_LINK_REPO ? 0 : (id == ID_HELP_LINK_DOCS ? 1 : 2);
            float cx = contentLeft;
            float start = dp(24f);
            for (int k = 0; k < i; k++) {
                start += tHelpLink.w(HELP_LINKS[k]) + dp(20f);
            }
            return new int[]{Math.round(cx + start - dp(8f)), Math.round(helpLinkY + dp(2f)),
                    Math.round(cx + start + tHelpLink.w(HELP_LINKS[i]) + dp(8f)), Math.round(helpLinkY + dp(34f))};
        }
        int yoff = Math.round(contentTop - scrollY);
        float e = expandS.value();
        float shift = Math.round((e - (diagExpanded ? 1f : 0f)) * diagBodyH);
        switch (id) {
            case ID_HELP_BTN:
                return new int[]{contentLeft + Math.round(helpBtnCx - helpBtnR), yoff + Math.round(yHeader),
                        contentLeft + Math.round(helpBtnCx + helpBtnR), yoff + Math.round(yHeader + appBarH)};
            case ID_STATUS:
                return new int[]{contentLeft, yoff + yStatus, contentLeft + cw, yoff + yStatus + statusH};
            case ID_GAUGE:
                return new int[]{contentLeft, yoff + yGauge, contentLeft + cw, yoff + yGauge + gaugeH};
            case ID_VIBRATE:
                return new int[]{contentLeft, yoff + yPrefs, contentLeft + cw, yoff + yPrefs + prefHgt[0]};
            case ID_SENS:
                return new int[]{contentLeft, yoff + yPrefs + prefTop[1], contentLeft + cw,
                        yoff + yPrefs + prefTop[1] + prefHgt[1]};
            case ID_DEBUG:
                return new int[]{contentLeft, yoff + yPrefs + prefTop[2], contentLeft + cw,
                        yoff + yPrefs + prefTop[2] + prefHgt[2]};
            case ID_APPEARANCE:
                return new int[]{contentLeft, yoff + yPrefs + prefTop[3], contentLeft + cw,
                        yoff + yPrefs + prefTop[3] + prefHgt[3]};
            case ID_DIAG_HEADER:
                return new int[]{contentLeft, yoff + yDiag, contentLeft + cw, yoff + yDiag + diagHeadH};
            case ID_DIAG_BODY:
                return new int[]{contentLeft, yoff + yDiag + diagHeadH, contentLeft + cw,
                        yoff + yDiag + diagHeadH + diagBodyH};
            case ID_DIAG_REFRESH:
                return new int[]{contentLeft + sheetPad, yoff + yDiag + diagHeadH + Math.round(diagBtnTop),
                        contentLeft + sheetPad + Math.round(diagBtnW),
                        yoff + yDiag + diagHeadH + Math.round(diagBtnTop + diagBtnH)};
            case ID_DIAG_COPY:
                return new int[]{contentLeft + sheetPad + Math.round(diagBtnW + dp(10f)),
                        yoff + yDiag + diagHeadH + Math.round(diagBtnTop),
                        contentLeft + sheetPad + Math.round(2 * diagBtnW + dp(10f)),
                        yoff + yDiag + diagHeadH + Math.round(diagBtnTop + diagBtnH)};
            case ID_MORE_HELP:
            case ID_MORE_UPDATE:
            case ID_MORE_REPO: {
                int i = id == ID_MORE_HELP ? 0 : (id == ID_MORE_UPDATE ? 1 : 2);
                int top = yoff + yMore + Math.round(i * moreRowH + shift);
                return new int[]{contentLeft, top, contentLeft + cw, top + Math.round(moreRowH)};
            }
            case ID_SNACK:
                return new int[]{Math.round(snackL), Math.round(viewH - insetB - dp(16f) - snackH),
                        Math.round(snackL + snackW), Math.round(viewH - insetB - dp(16f))};
            default:
                return new int[]{l, t, r, b};
        }
    }

    CharSequence nodeText(int id) {
        switch (id) {
            case ID_HELP_BTN: return "打开使用帮助";
            case ID_STATUS: return statusA11y();
            case ID_GAUGE:
                return "手势键位：按住 C 下滑复制，V 粘贴，X 剪切，A 全选，Z 撤销。轻点照常打字，上滑输符号，长按弹出原生浮层。当前选中 " + selectedKey + "，点按切换";
            case ID_VIBRATE: return "震动反馈，触发快捷键时轻震一下";
            case ID_SENS: return "下滑灵敏度：" + SENS_LABELS[clamp(model.sensitivity, 0, 2)] + "，" + SENS_HINTS[clamp(model.sensitivity, 0, 2)];
            case ID_DEBUG: return "详细日志，逐次写入 LSPosed 日志，即时生效";
            case ID_APPEARANCE: return "外观：" + APPEAR_LABELS[clamp(model.appearance, 0, 2)];
            case ID_DIAG_HEADER: return "诊断：" + shownDiagSummary + (diagExpanded ? "，已展开" : "，点击展开详情");
            case ID_DIAG_BODY: {
                StringBuilder sb = new StringBuilder("诊断详情");
                for (int i = 0; i < 8; i++) {
                    sb.append("。").append(model.diagLabels[i]).append(" ").append(model.diagValues[i]);
                }
                return sb.toString();
            }
            case ID_DIAG_REFRESH: return "重新查询";
            case ID_DIAG_COPY: return "复制诊断";
            case ID_MORE_HELP: return "使用说明与常见问题";
            case ID_MORE_UPDATE: return "检查更新，" + model.updateValue;
            case ID_MORE_REPO: return "GitHub 仓库";
            case ID_HELP_CLOSE: return "关闭帮助";
            case ID_HELP_LINK_REPO: return "GitHub，在浏览器打开";
            case ID_HELP_LINK_DOCS: return "完整文档，在浏览器打开";
            case ID_HELP_LINK_ACC: return "验收记录，在浏览器打开";
            case ID_SNACK: return snackMsg + (snackAction != null ? "，" + snackAction : "");
            default: return "";
        }
    }

    private String statusA11y() {
        StringBuilder sb = new StringBuilder();
        sb.append(shownTitle).append("。").append(shownSubtitle);
        for (int i = 0; i < 3; i++) {
            sb.append("。").append(STAT_LABELS[i]).append(" ").append(model.statValues[i]);
        }
        if (shownAge != null && shownAge.length() > 0) sb.append("。").append(shownAge);
        return sb.toString();
    }

    String nodeClass(int id) {
        switch (id) {
            case ID_VIBRATE:
            case ID_DEBUG:
                return "android.widget.Switch";
            case ID_SENS:
            case ID_APPEARANCE:
                return "android.widget.RadioGroup";
            case ID_GAUGE:
                return "android.widget.ImageView";
            default:
                return "android.widget.Button";
        }
    }

    boolean nodeClickable(int id) {
        return id != ID_DIAG_BODY;
    }

    private final class Provider extends AccessibilityNodeProvider {
        @Override
        public AccessibilityNodeInfo createAccessibilityNodeInfo(int virtualViewId) {
            if (virtualViewId == HOST_VIEW_ID) {
                AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain(SettingsSurface.this);
                onInitializeAccessibilityNodeInfo(info);
                info.setClassName("android.view.ViewGroup");
                info.setScrollable(true);
                int[] bounds = new int[2];
                getLocationOnScreen(bounds);
                info.setBoundsInScreen(new android.graphics.Rect(bounds[0], bounds[1],
                        bounds[0] + viewW, bounds[1] + viewH));
                int[] ids = visibleNodeIds();
                for (int id : ids) {
                    info.addChild(SettingsSurface.this, id);
                }
                if (snackVisible) {
                    info.addChild(SettingsSurface.this, ID_SNACK);
                }
                return info;
            }
            AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain();
            info.setSource(SettingsSurface.this, virtualViewId);
            info.setParent(SettingsSurface.this);
            info.setPackageName(getContext().getPackageName());
            info.setClassName(nodeClass(virtualViewId));
            CharSequence text = nodeText(virtualViewId);
            info.setContentDescription(text);
            int[] b = nodeBounds(virtualViewId);
            if (b != null) {
                info.setBoundsInParent(new android.graphics.Rect(b[0], b[1], b[2], b[3]));
                int[] loc = new int[2];
                getLocationOnScreen(loc);
                info.setBoundsInScreen(new android.graphics.Rect(b[0] + loc[0], b[1] + loc[1],
                        b[2] + loc[0], b[3] + loc[1]));
                boolean visible = b[3] > insetT && b[1] < viewH && b[2] > 0 && b[0] < viewW;
                info.setVisibleToUser(visible);
            }
            info.setEnabled(true);
            info.setFocusable(true);
            boolean clickable = nodeClickable(virtualViewId);
            info.setClickable(clickable);
            if (clickable) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            }
            if (virtualViewId == ID_VIBRATE) {
                info.setCheckable(true);
                info.setChecked(model.vibrate);
                if (Build.VERSION.SDK_INT >= 30) {
                    info.setStateDescription(model.vibrate ? "已开启" : "已关闭");
                }
            } else if (virtualViewId == ID_DEBUG) {
                info.setCheckable(true);
                info.setChecked(model.debug);
                if (Build.VERSION.SDK_INT >= 30) {
                    info.setStateDescription(model.debug ? "已开启" : "已关闭");
                }
            } else if (virtualViewId == ID_SENS || virtualViewId == ID_APPEARANCE) {
                info.setCheckable(true);
                if (Build.VERSION.SDK_INT >= 30) {
                    info.setStateDescription(virtualViewId == ID_SENS
                            ? SENS_LABELS[clamp(model.sensitivity, 0, 2)]
                            : APPEAR_LABELS[clamp(model.appearance, 0, 2)]);
                }
            }
            info.setAccessibilityFocused(a11yFocusedId == virtualViewId);
            info.setSelected(a11yFocusedId == virtualViewId || a11yHoverId == virtualViewId);
            return info;
        }

        @Override
        public boolean performAction(int virtualViewId, int action, Bundle arguments) {
            if (virtualViewId == HOST_VIEW_ID) {
                return performAccessibilityAction(action, arguments);
            }
            switch (action) {
                case AccessibilityNodeInfo.ACTION_CLICK:
                    performVirtualClick(virtualViewId);
                    return true;
                case AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS: {
                    if (a11yFocusedId != virtualViewId) {
                        a11yFocusedId = virtualViewId;
                        invalidate();
                        sendAccessibilityEventFor(virtualViewId, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);
                    }
                    return true;
                }
                case AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS: {
                    if (a11yFocusedId == virtualViewId) {
                        a11yFocusedId = Integer.MIN_VALUE;
                        invalidate();
                        sendAccessibilityEventFor(virtualViewId, AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED);
                    }
                    return true;
                }
                case android.R.id.accessibilityActionScrollUp: {
                    scrollY = clampF(scrollY - dp(160f), 0f, maxScroll);
                    invalidate();
                    return true;
                }
                case android.R.id.accessibilityActionScrollDown: {
                    scrollY = clampF(scrollY + dp(160f), 0f, maxScroll);
                    invalidate();
                    return true;
                }
                default:
                    return false;
            }
        }

        @Override
        public List<AccessibilityNodeInfo> findAccessibilityNodeInfosByText(String text, int virtualViewId) {
            List<AccessibilityNodeInfo> out = new ArrayList<AccessibilityNodeInfo>();
            if (text == null || text.length() == 0) {
                return out;
            }
            String needle = text.toLowerCase();
            if (virtualViewId == HOST_VIEW_ID) {
                for (int id : visibleNodeIds()) {
                    if (nodeText(id).toString().toLowerCase().contains(needle)) {
                        out.add(createAccessibilityNodeInfo(id));
                    }
                }
            }
            return out;
        }
    }

    private void performVirtualClick(int id) {
        switch (id) {
            case ID_HELP_BTN:
            case ID_MORE_HELP:
                openHelp();
                return;
            case ID_GAUGE: {
                // 无障碍点按：在五个映射键间轮换说明
                int cur = indexOfKey(selectedKey);
                int next = 0;
                for (int step = 1; step <= 26; step++) {
                    int k = (cur + step) % 26;
                    if (keyAction[k] != ACT_NONE) {
                        next = k;
                        break;
                    }
                }
                selectedKey = keyLabel[next].charAt(0);
                invalidate();
                return;
            }
            case ID_VIBRATE: {
                boolean next = !model.vibrate;
                model.vibrate = next;
                vibrateS.to(next ? 1f : 0f, Ui2.animationsEnabled());
                startFrameIfNeeded();
                if (listener != null) listener.onVibrateToggle(next);
                sendAccessibilityEventFor(ID_VIBRATE, AccessibilityEvent.TYPE_VIEW_CLICKED);
                invalidate();
                return;
            }
            case ID_DEBUG: {
                boolean next = !model.debug;
                model.debug = next;
                debugS.to(next ? 1f : 0f, Ui2.animationsEnabled());
                startFrameIfNeeded();
                if (listener != null) listener.onDebugToggle(next);
                sendAccessibilityEventFor(ID_DEBUG, AccessibilityEvent.TYPE_VIEW_CLICKED);
                invalidate();
                return;
            }
            case ID_SENS: {
                int next = (clamp(model.sensitivity, 0, 2) + 1) % 3;
                tapSegment(0, next);
                sendAccessibilityEventFor(ID_SENS, AccessibilityEvent.TYPE_VIEW_CLICKED);
                return;
            }
            case ID_APPEARANCE: {
                int next = (clamp(model.appearance, 0, 2) + 1) % 3;
                tapSegment(1, next);
                sendAccessibilityEventFor(ID_APPEARANCE, AccessibilityEvent.TYPE_VIEW_CLICKED);
                return;
            }
            case ID_STATUS:
                if (listener != null) listener.onStatusClick();
                return;
            case ID_DIAG_HEADER:
                setDiagExpanded(!diagExpanded, true);
                return;
            case ID_DIAG_REFRESH:
                if (listener != null) listener.onDiagRefresh();
                return;
            case ID_DIAG_COPY:
                if (listener != null) listener.onDiagCopy();
                return;
            case ID_MORE_UPDATE:
                if (listener != null) listener.onUpdateClick();
                return;
            case ID_MORE_REPO:
                if (listener != null) listener.onRepoClick();
                return;
            case ID_HELP_CLOSE:
                closeHelp();
                return;
            case ID_HELP_LINK_REPO:
                if (listener != null) listener.onHelpLink(0);
                return;
            case ID_HELP_LINK_DOCS:
                if (listener != null) listener.onHelpLink(1);
                return;
            case ID_HELP_LINK_ACC:
                if (listener != null) listener.onHelpLink(2);
                return;
            case ID_SNACK: {
                Runnable r = snackRun;
                snackRun = null;
                hideSnackbar();
                if (r != null) r.run();
                return;
            }
            default:
                return;
        }
    }

    private void sendAccessibilityEventFor(int virtualId, int type) {
        try {
            AccessibilityManager am = (AccessibilityManager) getContext()
                    .getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (am == null || !am.isEnabled()) {
                return;
            }
            AccessibilityEvent ev = AccessibilityEvent.obtain(type);
            ev.setPackageName(getContext().getPackageName());
            ev.setClassName(nodeClass(virtualId));
            ev.setContentDescription(nodeText(virtualId));
            ev.setSource(SettingsSurface.this, virtualId);
            getParent().requestSendAccessibilityEvent(SettingsSurface.this, ev);
        } catch (Throwable t) {
            // 无障碍服务不可用时忽略
        }
    }

    @Override
    public boolean dispatchHoverEvent(MotionEvent event) {
        AccessibilityManager am = (AccessibilityManager) getContext()
                .getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (am != null && am.isTouchExplorationEnabled()) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_HOVER_ENTER:
                case MotionEvent.ACTION_HOVER_MOVE: {
                    int x = Math.round(event.getX()), y = Math.round(event.getY());
                    int found = Integer.MIN_VALUE;
                    for (int id : visibleNodeIds()) {
                        int[] b = nodeBounds(id);
                        if (b != null && x >= b[0] && x <= b[2] && y >= b[1] && y <= b[3]) {
                            found = id;
                            break;
                        }
                    }
                    if (found != a11yHoverId) {
                        a11yHoverId = found;
                        if (found != Integer.MIN_VALUE) {
                            a11yFocusedId = found;
                            sendAccessibilityEventFor(found, AccessibilityEvent.TYPE_VIEW_HOVER_ENTER);
                        }
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_HOVER_EXIT: {
                    if (a11yHoverId != Integer.MIN_VALUE) {
                        sendAccessibilityEventFor(a11yHoverId, AccessibilityEvent.TYPE_VIEW_HOVER_EXIT);
                        a11yHoverId = Integer.MIN_VALUE;
                        invalidate();
                    }
                    return true;
                }
                default:
                    break;
            }
        }
        return super.dispatchHoverEvent(event);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.view.ViewGroup");
        info.setScrollable(true);
        info.setContentDescription("下滑快捷键设置");
    }
}
