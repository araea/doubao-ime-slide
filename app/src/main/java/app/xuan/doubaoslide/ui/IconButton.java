package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/** 40dp 圆形描边图标按钮（帮助 / 关闭），带按压态与无障碍语义。 */
public class IconButton extends View implements Themed {

    private Palette palette;
    private final Drawable icon;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float press;
    private boolean pressed;
    private final int cornerRadius;
    private final boolean filled;

    public IconButton(Context context, Palette palette, int iconRes, String description) {
        this(context, palette, iconRes, description, 40f, false);
    }

    public IconButton(Context context, Palette palette, int iconRes, String description,
                      float sizeDp, boolean filled) {
        super(context);
        this.palette = palette;
        this.filled = filled;
        this.icon = Ui.icon(context, iconRes, palette.mutedFg);
        this.cornerRadius = Ui.dpi(context, sizeDp / 2f);
        setContentDescription(description);
        setClickable(true);
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        int s = Ui.dpi(context, sizeDp);
        setLayoutParams(new android.widget.LinearLayout.LayoutParams(s, s));
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
    }

    @Override
    public void setPalette(Palette p) {
        this.palette = p;
        tint();
        invalidate();
    }

    private void tint() {
        if (icon != null) {
            icon.setTint(filled ? palette.primaryFg : palette.mutedFg);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float r = Math.min(w, h) / 2f;
        fill.setColor(filled ? palette.primary : palette.card);
        canvas.drawCircle(w / 2f, h / 2f, r - 0.5f, fill);
        if (!filled) {
            stroke.setColor(palette.border);
            canvas.drawCircle(w / 2f, h / 2f, r - stroke.getStrokeWidth() / 2f, stroke);
        }
        if (press > 0f) {
            fill.setColor(palette.press);
            fill.setAlpha(Math.round(255f * press * (palette.dark ? 0.35f : 1f)));
            canvas.drawCircle(w / 2f, h / 2f, r - 0.5f, fill);
        }
        if (icon != null) {
            int size = Math.round(Math.min(w, h) * 0.46f);
            Ui.drawIconCenter(canvas, icon, w / 2f, h / 2f, size);
        }
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean now = isPressed();
        if (now != pressed) {
            pressed = now;
            animate().cancel();
            if (Ui.animationsEnabled()) {
                animate().alpha(1f);
            }
            pressTarget(now ? 1f : 0f);
        }
    }

    private void pressTarget(final float target) {
        if (!Ui.animationsEnabled()) {
            press = target;
            invalidate();
            return;
        }
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(press, target);
        va.setDuration(180);
        va.setInterpolator(Ui.EASE);
        va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                press = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        va.start();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Button");
        info.setClickable(true);
    }

    @Override
    public boolean performClick() {
        Ui.tick(this);
        return super.performClick();
    }
}
