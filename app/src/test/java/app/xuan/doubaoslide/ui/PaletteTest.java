package app.xuan.doubaoslide.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 「墨衡」色彩令牌的对比度契约（WCAG 2.2）。
 *
 * <p>文字：所有正文 / 次文 / 元信息在 bg、sheet、field 三种表面上 ≥ 4.5:1（正文 ≥ 7:1）；
 * 非文本：控件边界 controlLine 与映射键描边 accentLine 在纸面上 ≥ 3:1；强调底上的文字 ≥ 4.5:1；
 * 反色提示条文字 ≥ 4.5:1。改任何色值先过这里。
 */
public class PaletteTest {

    private static void atLeast(String what, double actual, double min) {
        assertTrue(what + " 对比度 " + String.format("%.2f", actual) + " < " + min, actual >= min);
    }

    private static void check(Palette p, String name) {
        // 正文与两级次文：三种表面都要可读
        atLeast(name + " fg/sheet", Palette.contrast(p.fg, p.sheet), 7.0);
        atLeast(name + " fg/bg", Palette.contrast(p.fg, p.bg), 7.0);
        atLeast(name + " fg/field", Palette.contrast(p.fg, p.field), 7.0);
        atLeast(name + " fg2/sheet", Palette.contrast(p.fg2, p.sheet), 4.5);
        atLeast(name + " fg2/bg", Palette.contrast(p.fg2, p.bg), 4.5);
        atLeast(name + " fg2/field", Palette.contrast(p.fg2, p.field), 4.5);
        atLeast(name + " fg3/sheet", Palette.contrast(p.fg3, p.sheet), 4.5);
        atLeast(name + " fg3/bg", Palette.contrast(p.fg3, p.bg), 4.5);
        atLeast(name + " fg3/field", Palette.contrast(p.fg3, p.field), 4.5);
        // 唯一信号色
        atLeast(name + " primary/sheet", Palette.contrast(p.primary, p.sheet), 4.5);
        atLeast(name + " primary/bg", Palette.contrast(p.primary, p.bg), 4.5);
        atLeast(name + " primary/field", Palette.contrast(p.primary, p.field), 4.5);
        atLeast(name + " primary/accentSoft", Palette.contrast(p.primary, p.accentSoft), 4.5);
        atLeast(name + " primaryFg/primary", Palette.contrast(p.primaryFg, p.primary), 4.5);
        // 非文本：控件边界与映射键描边
        atLeast(name + " controlLine/sheet", Palette.contrast(p.controlLine, p.sheet), 3.0);
        atLeast(name + " controlLine/bg", Palette.contrast(p.controlLine, p.bg), 3.0);
        atLeast(name + " accentLine/sheet", Palette.contrast(p.accentLine, p.sheet), 3.0);
        // 状态色（文字级别）
        atLeast(name + " success/sheet", Palette.contrast(p.success, p.sheet), 3.0);
        atLeast(name + " warning/sheet", Palette.contrast(p.warning, p.sheet), 4.5);
        atLeast(name + " danger/sheet", Palette.contrast(p.danger, p.sheet), 4.5);
        // 反色提示条
        atLeast(name + " inverseFg/inverseBg", Palette.contrast(p.inverseFg, p.inverseBg), 4.5);
        atLeast(name + " inverseAction/inverseBg", Palette.contrast(p.inverseAction, p.inverseBg), 4.5);
    }

    @Test
    public void lightPaletteMeetsContrast() {
        check(Palette.light(), "light");
    }

    @Test
    public void darkPaletteMeetsContrast() {
        check(Palette.dark(), "dark");
    }

    @Test
    public void alphaHelperKeepsRgbAndSetsAlpha() {
        int c = Palette.alpha(0x112233, 0x80);
        assertTrue((c >>> 24) == 0x80);
        assertTrue((c & 0x00FFFFFF) == 0x112233);
    }

    @Test
    public void blendMovesTowardsOverlay() {
        int a = 0xFF000000, b = 0xFFFFFFFF;
        assertEquals(0xFF000000, Palette.blend(a, b, 0));
        assertEquals(0xFFFFFFFF, Palette.blend(a, b, 255));
        int mid = Palette.blend(a, b, 128);
        int r = (mid >> 16) & 0xFF;
        assertTrue(r > 120 && r < 136);
    }

    @Test
    public void tokensStayOnTheFourPointGrid() {
        // 4dp 基准：所有间距 / 尺寸令牌都是 4 的倍数
        float[] grid = {Tokens.S1, Tokens.S2, Tokens.S3, Tokens.S4, Tokens.S5, Tokens.S6, Tokens.S8,
                Tokens.PAGE_GUTTER, Tokens.SHEET_PAD, Tokens.R_SHEET, Tokens.TOUCH_MIN, Tokens.APP_BAR_H,
                Tokens.SECTION_H, Tokens.ROW_H, Tokens.SEGMENT_H, Tokens.BUTTON_H, Tokens.ICON_BTN};
        // 圆角三桶（面 / 控件 / 小片 / 键帽 / 胶囊）彼此有序
        assertTrue(Tokens.R_SHEET > Tokens.R_CONTROL && Tokens.R_CONTROL > Tokens.R_CHIP
                && Tokens.R_CHIP > Tokens.R_KEY && Tokens.R_PILL > Tokens.R_SHEET);
        for (float v : grid) {
            assertEquals("令牌 " + v + " 不在 4dp 网格上", 0f, v % 4f, 1e-6f);
        }
        // 触摸目标下限（Apple HIG 44pt / Material 48dp）
        assertTrue(Tokens.ROW_H >= Tokens.TOUCH_MIN);
        assertTrue(Tokens.ICON_BTN >= Tokens.TOUCH_MIN);
        assertTrue(Tokens.BUTTON_H >= 44f);
        assertTrue(Tokens.SEGMENT_H >= 36f);
    }

    @Test
    public void motionTokensAreOrdered() {
        assertTrue(Tokens.T_PRESS_IN < Tokens.T_PRESS_OUT);
        assertTrue(Tokens.T_SNACK_OUT < Tokens.T_SNACK_IN);
        assertTrue(Tokens.T_SHEET_OUT < 340);
        assertTrue(Tokens.T_DEMO >= 400 && Tokens.T_DEMO <= 700);
        assertTrue("空间弹簧应当欠阻尼（有回弹）", Tokens.SPATIAL_DAMPING < 1f);
        assertTrue("效果弹簧应当临界阻尼（不回弹）", Tokens.EFFECTS_DAMPING == 1f);
    }
}
