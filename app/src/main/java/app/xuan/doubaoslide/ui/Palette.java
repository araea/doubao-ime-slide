package app.xuan.doubaoslide.ui;

import android.content.res.Configuration;

/**
 * 设计令牌（色彩）。
 *
 * <p>沿用 shadcn/ui 的语义色命名（background / foreground / card / muted / primary / border …），
 * 值由 OKLCH 换算到 sRGB，配色从 shadcn 的 neutral 基色向暖偏移：亮色是纸，暗色是墨，
 * 唯一强调色是赭石。所有组件只认这里的令牌，不写死颜色。
 */
public final class Palette {

    public final boolean dark;

    /** 页面底色。 */
    public final int bg;
    /** 卡片 / 浮层表面。 */
    public final int card;
    /** 正文。 */
    public final int fg;
    /** 低强调表面（键帽、分段控件底、次级按钮）。 */
    public final int muted;
    /** 次级文字，亮/暗两套都保证在 bg 与 card 上 ≥ 5:1。 */
    public final int mutedFg;
    /** 描边与分隔线。 */
    public final int border;
    /** 品牌强调色（赭石）。 */
    public final int primary;
    /** 强调色上的文字与图标。 */
    public final int primaryFg;
    /** 强调色的浅底（映射键、选中底色）。 */
    public final int accentSoft;
    /** 强调色的描边。 */
    public final int accentLine;
    /** 运行正常。 */
    public final int success;
    /** 需要留意。 */
    public final int warning;
    /** 失败 / 危险。 */
    public final int danger;
    /** 开关关闭时的轨道。 */
    public final int toggleOff;
    /** 按压高亮（fg 的极低透明度）。 */
    public final int press;
    /** 浮层遮罩。 */
    public final int scrim;
    /** 卡片阴影强度（0 表示暗色下不画阴影）。 */
    public final boolean shadow;

    private Palette(boolean dark, int bg, int card, int fg, int muted, int mutedFg, int border,
                    int primary, int primaryFg, int accentSoft, int accentLine, int success,
                    int warning, int danger, int toggleOff) {
        this.dark = dark;
        this.bg = bg;
        this.card = card;
        this.fg = fg;
        this.muted = muted;
        this.mutedFg = mutedFg;
        this.border = border;
        this.primary = primary;
        this.primaryFg = primaryFg;
        this.accentSoft = accentSoft;
        this.accentLine = accentLine;
        this.success = success;
        this.warning = warning;
        this.danger = danger;
        this.toggleOff = toggleOff;
        this.press = argb(dark ? 0x14 : 0x0D, dark ? 0xFFFFFF : fg);
        this.scrim = 0x73000000;
        this.shadow = !dark;
    }

    private static Palette LIGHT;
    private static Palette DARK;

    public static Palette light() {
        if (LIGHT == null) {
            LIGHT = new Palette(false,
                    0xFFF6F3EC, // bg        oklch(0.965 0.010 85)
                    0xFFFEFDFB, // card      oklch(0.995 0.003 85)
                    0xFF231D17, // fg        oklch(0.235 0.014 62)
                    0xFFF0ECE5, // muted     oklch(0.945 0.011 82)
                    0xFF6C6156, // mutedFg   oklch(0.500 0.022 70)
                    0xFFE1DCD2, // border    oklch(0.895 0.014 80)
                    0xFF975100, // primary   oklch(0.500 0.128 62)
                    0xFFFDFCF9, // primaryFg oklch(0.990 0.004 85)
                    0xFFFAE2C4, // accentSoft oklch(0.925 0.048 75)
                    0xFFEDC291, // accentLine oklch(0.840 0.080 70)
                    0xFF3D865A, // success
                    0xFFB06D00, // warning
                    0xFFCF2222, // danger
                    0xFFD4CFC5  // toggleOff
            );
        }
        return LIGHT;
    }

    public static Palette dark() {
        if (DARK == null) {
            DARK = new Palette(true,
                    0xFF090C11, // bg        oklch(0.155 0.012 258)
                    0xFF13171E, // card      oklch(0.205 0.014 258)
                    0xFFF3F0E9, // fg        oklch(0.955 0.010 85)
                    0xFF1E232B, // muted     oklch(0.255 0.016 258)
                    0xFF979FAA, // mutedFg   oklch(0.700 0.018 255)
                    0xFF282E37, // border    oklch(0.300 0.018 258)
                    0xFFE3A95E, // primary   oklch(0.775 0.115 72)
                    0xFF201307, // primaryFg oklch(0.200 0.030 62)
                    0xFF37230E, // accentSoft oklch(0.275 0.045 65)
                    0xFF674420, // accentLine oklch(0.420 0.070 65)
                    0xFF65C98C, // success
                    0xFFEFAC44, // warning
                    0xFFF75D59, // danger
                    0xFF2D333C  // toggleOff
            );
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
        boolean night = (config.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return night ? dark() : light();
    }

    /** 给颜色叠一层透明度（0–255）。 */
    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | ((a & 0xFF) << 24);
    }

    public static int argb(int alpha, int rgb) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    /** 把 sRGB 颜色转成 OKLCH 的明度，仅用于文档/测试断言对比度时不必依赖 Android。 */
    public static double luminance(int color) {
        return 0.2126 * lin(((color >> 16) & 0xFF) / 255.0)
                + 0.7152 * lin(((color >> 8) & 0xFF) / 255.0)
                + 0.0722 * lin((color & 0xFF) / 255.0);
    }

    private static double lin(double v) {
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    public static double contrast(int a, int b) {
        double la = luminance(a);
        double lb = luminance(b);
        double hi = Math.max(la, lb);
        double lo = Math.min(la, lb);
        return (hi + 0.05) / (lo + 0.05);
    }
}
