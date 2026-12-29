package app.xuan.doubaoslide.ui;

import android.content.res.Configuration;

/**
 * 「墨衡」色彩令牌（v3）。三层结构：色值 → 语义别名（就是这些字段）→ 组件只读语义别名。
 *
 * <p><b>墨分五色。</b>亮色是暖宣纸（{@link #bg} 纸底 / {@link #sheet} 纸面 / {@link #field}
 * 内凹），暗色是墨夜；正文用墨（{@link #fg}），次文两级（{@link #fg2} / {@link #fg3}），
 * 层级靠明度与发丝线（{@link #line}）而不靠投影。唯一信号色是赭石 {@link #primary}：
 * 只给选中、开启、触发线越过与主操作。
 *
 * <p><b>对比度契约</b>（{@link PaletteTest} 锁定）：所有正文 / 次文 / 元信息文字在
 * {@code bg / sheet / field} 上都 ≥ 4.5:1；控件边界 {@link #controlLine}（关闭态开关轨道、
 * 未选分段轨道边）在纸面与纸底上 ≥ 3:1（v2 的 toggleOff 只有 1.5:1，是这次按 WCAG 2.2
 * 非文本对比度修订的）；强调色上文字 ≥ 4.5:1。状态色只用于状态点与告警文字，永远与文案
 * 同时出现（不靠颜色单独承载信息）。
 *
 * <p>值由 OKLCH 推敲后换算到 sRGB 并逐一实测对比度（见 docs/design/tokens.md）。
 */
public final class Palette {

    public final boolean dark;

    /** 页面底色（宣纸 / 墨夜）。 */
    public final int bg;
    /** 卡片 / 浮层表面。 */
    public final int sheet;
    /** 内凹表面（键帽、分段轨道、次按钮）。 */
    public final int field;
    /** 发丝线与分隔线（装饰性，不承载语义）。 */
    public final int line;
    /** 控件边界（开关关闭轨道、分段轨道描边）：非文本对比度 ≥ 3:1。 */
    public final int controlLine;
    /** 正文（墨）。 */
    public final int fg;
    /** 次级文字。 */
    public final int fg2;
    /** 三级文字（元信息、标签、提示）。 */
    public final int fg3;
    /** 唯一信号色：赭石。 */
    public final int primary;
    /** 强调底上的文字。 */
    public final int primaryFg;
    /** 强调浅底（映射键、选中浅底）。 */
    public final int accentSoft;
    /** 强调描边（映射键轮廓）。 */
    public final int accentLine;
    /** 运行正常。 */
    public final int success;
    /** 需要留意。 */
    public final int warning;
    /** 异常 / 危险。 */
    public final int danger;
    /** 反色提示条底。 */
    public final int inverseBg;
    /** 反色提示条文字。 */
    public final int inverseFg;
    /** 反色提示条上的操作文字。 */
    public final int inverseAction;
    /** 浮层遮罩。 */
    public final int scrim;
    /** 按压高亮层（墨 / 白，低透明度）。 */
    public final int pressInk;
    /** 按压高亮的最大不透明度（0–255）。 */
    public final int pressAlpha;
    /** 卡片是否画极轻的下沿沉线（亮色有，暗色靠明度）。 */
    public final boolean rim;

    private Palette(boolean dark, int bg, int sheet, int field, int line, int controlLine,
                    int fg, int fg2, int fg3, int primary, int primaryFg, int accentSoft,
                    int accentLine, int success, int warning, int danger,
                    int inverseBg, int inverseFg, int inverseAction, int pressInk, int pressAlpha,
                    boolean rim) {
        this.dark = dark;
        this.bg = bg;
        this.sheet = sheet;
        this.field = field;
        this.line = line;
        this.controlLine = controlLine;
        this.fg = fg;
        this.fg2 = fg2;
        this.fg3 = fg3;
        this.primary = primary;
        this.primaryFg = primaryFg;
        this.accentSoft = accentSoft;
        this.accentLine = accentLine;
        this.success = success;
        this.warning = warning;
        this.danger = danger;
        this.inverseBg = inverseBg;
        this.inverseFg = inverseFg;
        this.inverseAction = inverseAction;
        this.pressInk = pressInk;
        this.pressAlpha = pressAlpha;
        this.rim = rim;
        this.scrim = dark ? 0x8C000000 : 0x73000000;
    }

    private static Palette LIGHT;
    private static Palette DARK;

    /** 亮色 · 宣纸。 */
    public static Palette light() {
        if (LIGHT == null) {
            LIGHT = new Palette(false,
                    0xFFF3EFE6, // bg
                    0xFFFCFBF8, // sheet
                    0xFFEAE5DA, // field
                    0xFFDDD6C9, // line
                    0xFF8A8073, // controlLine  (3.75:1 vs sheet)
                    0xFF211B15, // fg           (16.5:1)
                    0xFF5C5246, // fg2          (7.4:1)
                    0xFF6B6053, // fg3          (5.9:1)
                    0xFF9A5200, // primary      (5.7:1)
                    0xFFFFFDF7, // primaryFg    (5.8:1 on primary)
                    0xFFF8E5CB, // accentSoft
                    0xFFB87E38, // accentLine   (3.3:1 vs sheet)
                    0xFF2F7D52, // success
                    0xFF9A5B00, // warning
                    0xFFC0261F, // danger
                    0xFF231D17, // inverseBg
                    0xFFF7F3EA, // inverseFg
                    0xFFF2B56B, // inverseAction
                    0xFF211B15, // pressInk
                    22,         // pressAlpha
                    true);
        }
        return LIGHT;
    }

    /** 暗色 · 墨夜。 */
    public static Palette dark() {
        if (DARK == null) {
            DARK = new Palette(true,
                    0xFF0B0E13, // bg
                    0xFF141920, // sheet
                    0xFF1C222B, // field
                    0xFF2A323D, // line
                    0xFF5D6877, // controlLine  (3.1:1 vs sheet)
                    0xFFF1EDE4, // fg           (15.1:1)
                    0xFFAEB5BE, // fg2          (8.5:1)
                    0xFF8E97A3, // fg3          (6.0:1)
                    0xFFE8AE63, // primary      (9.0:1)
                    0xFF231505, // primaryFg    (9.0:1 on primary)
                    0xFF35240F, // accentSoft
                    0xFF966A33, // accentLine   (3.7:1 vs sheet)
                    0xFF6FD19A, // success
                    0xFFF0B354, // warning
                    0xFFFF7B72, // danger
                    0xFFF1EDE4, // inverseBg
                    0xFF1A1510, // inverseFg
                    0xFF8A4700, // inverseAction
                    0xFFFFFFFF, // pressInk
                    32,         // pressAlpha
                    false);
        }
        return DARK;
    }

    /** 按「自动 / 浅色 / 深色」解析：0 自动，1 浅色，2 深色。 */
    public static Palette resolve(int appearance, Configuration config) {
        if (appearance == 1) {
            return light();
        }
        if (appearance == 2) {
            return dark();
        }
        boolean night = config != null && (config.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return night ? dark() : light();
    }

    /** 给颜色叠一层透明度（0–255）。 */
    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | ((a & 0xFF) << 24);
    }

    /** 在 base 上叠一层不透明度为 a（0–255）的 overlay。 */
    public static int blend(int base, int overlay, int a) {
        int ia = 255 - a;
        int r = (((base >> 16) & 0xFF) * ia + ((overlay >> 16) & 0xFF) * a) / 255;
        int g = (((base >> 8) & 0xFF) * ia + ((overlay >> 8) & 0xFF) * a) / 255;
        int b = ((base & 0xFF) * ia + (overlay & 0xFF) * a) / 255;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** WCAG 相对亮度（纯函数，单测用）。 */
    public static double luminance(int color) {
        return 0.2126 * lin(((color >> 16) & 0xFF) / 255.0)
                + 0.7152 * lin(((color >> 8) & 0xFF) / 255.0)
                + 0.0722 * lin((color & 0xFF) / 255.0);
    }

    private static double lin(double v) {
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    /** WCAG 对比度（纯函数，单测用）。 */
    public static double contrast(int a, int b) {
        double la = luminance(a);
        double lb = luminance(b);
        double hi = Math.max(la, lb);
        double lo = Math.min(la, lb);
        return (hi + 0.05) / (lo + 0.05);
    }
}
