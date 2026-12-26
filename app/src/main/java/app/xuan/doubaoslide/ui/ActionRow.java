package app.xuan.doubaoslide.ui;

import app.xuan.doubaoslide.R;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

/** 可点的一行：标题 + 右侧当前值 / 说明 + 尾部图标。用于「更多」与帮助入口。 */
public class ActionRow extends View implements Themed {

    private final Context context;
    private Palette palette;
    private final String title;
    private String value;
    private final int trailingRes;
    private final boolean showChevron;
    private Drawable trailing;
    private final Paint titlePaint, valuePaint, hairlinePaint;
    private float press;
    private boolean pressed;

    public ActionRow(Context context, Palette palette, String title, String value,
                     int trailingRes, boolean showChevron) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.title = title;
        this.value = value;
        this.trailingRes = trailingRes;
        this.showChevron = showChevron;
        titlePaint = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        valuePaint = Ui.textPaint(context, 12f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0f);
        hairlinePaint = Ui.stroke(palette.border, 0);
        if (showChevron) trailing = Ui.icon(context, R.drawable.ic_chevron_right, palette.mutedFg);
        else if (trailingRes != 0) trailing = Ui.icon(context, trailingRes, palette.mutedFg);
        setClickable(true);
        setFocusable(true);
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    public void setValue(String v) {
        value = v;
        invalidate();
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        titlePaint.setColor(p.fg);
        valuePaint.setColor(p.mutedFg);
        hairlinePaint.setColor(p.border);
        if (trailing != null) trailing.setTint(p.mutedFg);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), Ui.dpi(context, 50));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float padH = Ui.dp(context, 16);
        CardLayout parent = getParent() instanceof CardLayout ? (CardLayout) getParent() : null;
        if (parent != null) parent.drawDivider(canvas, hairlinePaint, this);

        if (press > 0f) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Palette.argb(Math.round((palette.dark ? 24 : 14) * press),
                    palette.dark ? 0xFFFFFF : (palette.fg & 0x00FFFFFF)));
            Ui.roundRect(canvas, Ui.dp(context, 8), Ui.dp(context, 4), w - Ui.dp(context, 8), h - Ui.dp(context, 4),
                    Ui.dp(context, 12), p);
        }

        float rightLimit = w - padH;
        int iconSize = Ui.dpi(context, 16);
        if (trailing != null) {
            Ui.drawIconCenter(canvas, trailing, rightLimit - iconSize / 2f, h / 2f, iconSize);
            rightLimit -= iconSize + Ui.dp(context, 8);
        }
        float valueW = 0f;
        if (value != null && value.length() > 0) {
            String v = Ui.ellipsize(value, valuePaint, Math.max(Ui.dp(context, 80), w * 0.42f));
            valueW = valuePaint.measureText(v);
            Paint.FontMetrics vfm = valuePaint.getFontMetrics();
            canvas.drawText(v, rightLimit - valueW, h / 2f - (vfm.ascent + vfm.descent) / 2f, valuePaint);
            rightLimit -= valueW + Ui.dp(context, 8);
        }
        float titleW = rightLimit - padH;
        if (titleW > 0) {
            String t = Ui.ellipsize(title, titlePaint, titleW);
            Paint.FontMetrics tfm = titlePaint.getFontMetrics();
            canvas.drawText(t, padH, h / 2f - (tfm.ascent + tfm.descent) / 2f, titlePaint);
        }
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean now = isPressed();
        if (now != pressed) {
            pressed = now;
            animatePress(now ? 1f : 0f);
        }
    }

    private void animatePress(final float target) {
        if (!Ui.animationsEnabled()) {
            press = target;
            invalidate();
            return;
        }
        ValueAnimator va = ValueAnimator.ofFloat(press, target);
        va.setDuration(160);
        va.setInterpolator(Ui.EASE);
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                press = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        va.start();
    }

    @Override
    public boolean performClick() {
        Ui.tick(this);
        return super.performClick();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Button");
        info.setClickable(true);
        String cd = title + (value != null && value.length() > 0 ? "，" + value : "");
        info.setContentDescription(cd);
    }
}
