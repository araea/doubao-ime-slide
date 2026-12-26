package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** 胶囊按钮：主按钮（赭石）与次按钮（浅底），40dp 高，带按压态。 */
public class PillButton extends View implements Themed {

    private final Context context;
    private Palette palette;
    private final String text;
    private final boolean primary;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label;
    private float press;
    private boolean pressed;

    public PillButton(Context context, Palette palette, String text, boolean primary) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.text = text;
        this.primary = primary;
        label = Ui.textPaint(context, 12.5f, primary ? palette.primaryFg : palette.fg,
                Ui.tf(Ui.W_MEDIUM), 0f);
        setClickable(true);
        setFocusable(true);
        setContentDescription(text);
        setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                0, Ui.dpi(context, 40), 1f));
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        label.setColor(primary ? p.primaryFg : p.fg);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        fill.setColor(primary ? palette.primary : palette.muted);
        Ui.roundRect(canvas, 0, 0, w, h, Ui.dp(context, 10), fill);
        if (press > 0f) {
            fill.setColor(palette.press);
            fill.setAlpha(Math.round((palette.dark ? 30 : 14) * press));
            Ui.roundRect(canvas, 0, 0, w, h, Ui.dp(context, 10), fill);
        }
        Paint.FontMetrics fm = label.getFontMetrics();
        float tw = label.measureText(text);
        canvas.drawText(text, (w - tw) / 2f, h / 2f - (fm.ascent + fm.descent) / 2f, label);
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean now = isPressed();
        if (now != pressed) {
            pressed = now;
            final float target = now ? 1f : 0f;
            if (!Ui.animationsEnabled()) {
                press = target;
                invalidate();
            } else {
                ValueAnimator va = ValueAnimator.ofFloat(press, target);
                va.setDuration(140);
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
        }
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
    }
}
