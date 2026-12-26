package app.xuan.doubaoslide.ui;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 设计令牌的对比度契约（WCAG 2.x）。改色值先过这里，别靠肉眼。
 * 正文 ≥ 4.5:1；大字与非文本组件 ≥ 3:1。
 */
public class PaletteTest {

    private static void atLeast(String what, double actual, double min) {
        assertTrue(what + " 对比度 " + actual + " < " + min, actual >= min);
    }

    private static void check(Palette p, String name) {
        atLeast(name + " fg/bg", Palette.contrast(p.fg, p.bg), 7.0);
        atLeast(name + " fg/card", Palette.contrast(p.fg, p.card), 7.0);
        atLeast(name + " mutedFg/bg", Palette.contrast(p.mutedFg, p.bg), 4.5);
        atLeast(name + " mutedFg/card", Palette.contrast(p.mutedFg, p.card), 4.5);
        atLeast(name + " primary/card", Palette.contrast(p.primary, p.card), 4.5);
        atLeast(name + " primary/accentSoft", Palette.contrast(p.primary, p.accentSoft), 4.5);
        atLeast(name + " primaryFg/primary", Palette.contrast(p.primaryFg, p.primary), 4.5);
        atLeast(name + " success/card (dot)", Palette.contrast(p.success, p.card), 3.0);
        atLeast(name + " warning/card (dot)", Palette.contrast(p.warning, p.card), 3.0);
        atLeast(name + " danger/card", Palette.contrast(p.danger, p.card), 4.5);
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
}
