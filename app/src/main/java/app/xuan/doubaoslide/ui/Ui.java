package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.PathInterpolator;

/** 绘制与排版的小工具：单位换算、字族、StaticLayout、图标、动效开关。 */
public final class Ui {

    public static final int W_REGULAR = 400;
    public static final int W_MEDIUM = 500;
    public static final int W_SEMI = 600;
    public static final int W_BOLD = 700;

    /** shadcn / iOS 的强调缓出曲线。 */
    static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    static final PathInterpolator EASE_OUT = new PathInterpolator(0.16f, 1f, 0.3f, 1f);

    private static Typeface sRegular, sMedium, sSemi, sBold, sMono, sMonoMedium;

    private Ui() {
    }

    public static float dp(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics());
    }

    public static int dpi(Context c, float v) {
        return Math.round(dp(c, v));
    }

    public static float sp(Context c, float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v,
                c.getResources().getDisplayMetrics());
    }

    public static Typeface tf(int weight) {
        switch (weight) {
            case W_MEDIUM:
                if (sMedium == null) sMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
                return sMedium;
            case W_SEMI:
                if (sSemi == null) {
                    if (Build.VERSION.SDK_INT >= 28) {
                        sSemi = Typeface.create(Typeface.create("sans-serif", Typeface.NORMAL), 600, false);
                    } else {
                        sSemi = Typeface.create("sans-serif-medium", Typeface.NORMAL);
                    }
                }
                return sSemi;
            case W_BOLD:
                if (sBold == null) sBold = Typeface.create("sans-serif", Typeface.BOLD);
                return sBold;
            default:
                if (sRegular == null) sRegular = Typeface.create("sans-serif", Typeface.NORMAL);
                return sRegular;
        }
    }

    public static Typeface mono() {
        if (sMono == null) sMono = Typeface.create("monospace", Typeface.NORMAL);
        return sMono;
    }

    public static Typeface monoMedium() {
        if (sMonoMedium == null) sMonoMedium = Typeface.create("monospace", Typeface.BOLD);
        return sMonoMedium;
    }

    /**
     * 建一个可换行的文本块。调用方按需缓存，不要在 onDraw 里反复建。
     * 行距用「额外 dp」表达，中文正文 3–5dp 最舒服。
     */
    public static StaticLayout layout(Context c, CharSequence text, float sizeSp, int color,
                                      Typeface typeface, float letterSpacingEm,
                                      float lineExtraDp, int width, Layout.Alignment align) {
        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        tp.setTextSize(sp(c, sizeSp));
        tp.setColor(color);
        tp.setTypeface(typeface);
        if (letterSpacingEm != 0f) {
            tp.setLetterSpacing(letterSpacingEm);
        }
        tp.setFontFeatureSettings("tnum");
        StaticLayout.Builder b = StaticLayout.Builder.obtain(text, 0, text.length(), tp,
                Math.max(1, width))
                .setAlignment(align)
                .setIncludePad(false)
                .setLineSpacing(dp(c, lineExtraDp), 1f)
                .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
        return b.build();
    }

    /** 单行文本的画笔。视图自己持有并复用。 */
    public static TextPaint textPaint(Context c, float sizeSp, int color, Typeface tf,
                                      float letterSpacingEm) {
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        p.setTextSize(sp(c, sizeSp));
        p.setColor(color);
        p.setTypeface(tf);
        if (letterSpacingEm != 0f) p.setLetterSpacing(letterSpacingEm);
        p.setFontFeatureSettings("tnum");
        return p;
    }

    public static Paint fill(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        return p;
    }

    public static Paint stroke(int color, float widthPx) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        p.setStrokeWidth(widthPx);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    /** 在纵向中线画一行字（按字体度量垂直居中）。 */
    public static void textMidY(Canvas canvas, String text, float x, float centerY, Paint p) {
        Paint.FontMetrics fm = p.getFontMetrics();
        float baseline = centerY - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(text, x, baseline, p);
    }

    public static float textWidth(String text, Paint p) {
        return text == null ? 0f : p.measureText(text);
    }

    /** 画一条 1px 发丝线（对齐到物理像素，避免半像素发虚）。 */
    public static void hairline(Canvas canvas, float left, float right, float y, Paint p) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(0f);
        float yy = Math.round(y) + 0.5f;
        canvas.drawLine(left, yy, right, yy, p);
    }

    /** 画圆角矩形填充。 */
    public static void roundRect(Canvas canvas, float l, float t, float r, float b, float radius,
                                 Paint p) {
        canvas.drawRoundRect(l, t, r, b, radius, radius, p);
    }

    public static Drawable icon(Context c, int res, int tint) {
        Drawable d = c.getDrawable(res);
        if (d == null) return null;
        d = d.mutate();
        d.setTint(tint);
        return d;
    }

    public static void drawIcon(Canvas canvas, Drawable d, int left, int top, int size) {
        if (d == null) return;
        d.setBounds(left, top, left + size, top + size);
        d.draw(canvas);
    }

    public static void drawIconCenter(Canvas canvas, Drawable d, float cx, float cy, int size) {
        if (d == null) return;
        int half = size / 2;
        d.setBounds(Math.round(cx) - half, Math.round(cy) - half,
                Math.round(cx) - half + size, Math.round(cy) - half + size);
        d.draw(canvas);
    }

    public static boolean animationsEnabled() {
        try {
            return ValueAnimator.areAnimatorsEnabled();
        } catch (Throwable t) {
            return true;
        }
    }

    public static void tick(View v) {
        if (v == null) return;
        try {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        } catch (Throwable ignored) {
            // 部分设备没有触感马达，交互不受影响。
        }
    }

    public static void click(View v) {
        if (v == null) return;
        try {
            v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
        } catch (Throwable ignored) {
            // 同上。
        }
    }

    public static void roundRectPath(Path path, float l, float t, float r, float b, float radius) {
        path.reset();
        path.addRoundRect(new RectF(l, t, r, b), radius, radius, Path.Direction.CW);
    }

    public static String ellipsize(String text, Paint p, float maxWidth) {
        if (text == null) return "";
        if (p.measureText(text) <= maxWidth) return text;
        String ellipsis = "…";
        float ew = p.measureText(ellipsis);
        int lo = 0, hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (p.measureText(text, 0, mid) + ew <= maxWidth) lo = mid;
            else hi = mid - 1;
        }
        return text.substring(0, Math.max(0, lo)) + ellipsis;
    }

    public static int statusBarHeight(Context c) {
        Resources r = c.getResources();
        int id = r.getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? r.getDimensionPixelSize(id) : 0;
    }
}
