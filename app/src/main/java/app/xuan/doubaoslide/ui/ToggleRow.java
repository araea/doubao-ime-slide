package app.xuan.doubaoslide.ui;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

/** 带开关的设置行：标题 + 一行说明 + 自绘开关（弹簧位移、状态色）。 */
public class ToggleRow extends View implements Themed {

    public interface OnToggleListener {
        void onToggle(boolean checked);
    }

    private final Context context;
    private Palette palette;
    private final String title;
    private final String desc;
    private final boolean hasDesc;
    private boolean checked;
    private boolean binding;
    private OnToggleListener listener;

    private final Paint titlePaint, descPaint, hairlinePaint;
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArgbEvaluator argb = new ArgbEvaluator();
    private float thumbPos;
    private float press;
    private boolean pressed;
    private float downX, downY, tapSlop;

    public ToggleRow(Context context, Palette palette, String title, String desc) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.title = title;
        this.desc = desc;
        this.hasDesc = desc != null && desc.length() > 0;
        titlePaint = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        descPaint = Ui.textPaint(context, 12f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0f);
        hairlinePaint = Ui.stroke(palette.border, 0);
        shadowPaint.setColor(0x26000000);
        tapSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    public void setOnToggleListener(OnToggleListener l) {
        listener = l;
    }

    /** 外部回填，不触发回调。 */
    public void setChecked(boolean value) {
        binding = true;
        setCheckedInternal(value, false);
        binding = false;
    }

    public boolean isChecked() {
        return checked;
    }

    private void setCheckedInternal(boolean value, boolean animate) {
        if (checked == value) {
            if (!animate) {
                thumbPos = value ? 1f : 0f;
                invalidate();
            }
            return;
        }
        checked = value;
        final float from = thumbPos;
        final float target = value ? 1f : 0f;
        if (!animate || !Ui.animationsEnabled()) {
            thumbPos = target;
            invalidate();
        } else {
            ValueAnimator va = ValueAnimator.ofFloat(from, target);
            va.setDuration(240);
            va.setInterpolator(Ui.EASE_OUT);
            va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    thumbPos = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            va.start();
        }
        // 无障碍状态变化
        if (getAccessibilityManager() != null) {
            sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
        }
    }

    private android.view.accessibility.AccessibilityManager getAccessibilityManager() {
        return (android.view.accessibility.AccessibilityManager)
                context.getSystemService(Context.ACCESSIBILITY_SERVICE);
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        titlePaint.setColor(p.fg);
        descPaint.setColor(p.mutedFg);
        hairlinePaint.setColor(p.border);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        float titleH = lineH(titlePaint);
        float descH = hasDesc ? lineH(descPaint) : 0;
        int h = Math.round(Ui.dp(context, 23) + titleH + (hasDesc ? Ui.dp(context, 2) + descH : 0));
        h = Math.max(h, Ui.dpi(context, 58));
        setMeasuredDimension(w, h);
    }

    private static float lineH(Paint p) {
        Paint.FontMetrics fm = p.getFontMetrics();
        return fm.descent - fm.ascent;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float padH = Ui.dp(context, 16);
        CardLayout parent = getParent() instanceof CardLayout ? (CardLayout) getParent() : null;
        if (parent != null) parent.drawDivider(canvas, hairlinePaint, this);

        // 整行按压高亮
        if (press > 0f) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Palette.argb(Math.round((palette.dark ? 24 : 14) * press),
                    palette.dark ? 0xFFFFFF : (palette.fg & 0x00FFFFFF)));
            Ui.roundRect(canvas, Ui.dp(context, 8), Ui.dp(context, 4), w - Ui.dp(context, 8),
                    h - Ui.dp(context, 4), Ui.dp(context, 12), p);
        }

        float titleBaseline = Ui.dp(context, 12) - titlePaint.getFontMetrics().ascent;
        float availText = w - padH * 2 - Ui.dp(context, 42 + 14);
        canvas.drawText(Ui.ellipsize(title, titlePaint, availText), padH, titleBaseline, titlePaint);
        if (hasDesc) {
            float descTop = Ui.dp(context, 12) + lineH(titlePaint) + Ui.dp(context, 2);
            canvas.drawText(Ui.ellipsize(desc, descPaint, availText), padH,
                    descTop - descPaint.getFontMetrics().ascent, descPaint);
        }

        drawSwitch(canvas, w, h, padH);
    }

    private void drawSwitch(Canvas canvas, float w, float h, float padH) {
        float tw = Ui.dp(context, 42);
        float th = Ui.dp(context, 25);
        float right = w - padH;
        float left = right - tw;
        float top = (h - th) / 2f;
        float radius = th / 2f;

        int offTrack = palette.toggleOff;
        int onTrack = palette.primary;
        int trackColor = (Integer) argb.evaluate(thumbPos, offTrack, onTrack);
        trackPaint.setColor(trackColor);
        Ui.roundRect(canvas, left, top, right, top + th, radius, trackPaint);

        float d = Ui.dp(context, 21);
        float travel = tw - d - Ui.dp(context, 4);
        float cx = left + Ui.dp(context, 2) + d / 2f + travel * thumbPos;
        float cy = top + th / 2f;
        // 轻微投影：让浅色轨道上的白拨杆也能看出边界
        shadowPaint.setColor(palette.dark ? 0x66000000 : 0x33000000);
        canvas.drawCircle(cx, cy + Ui.dp(context, 0.6f), d / 2f + Ui.dp(context, 0.3f), shadowPaint);
        int offThumb = palette.dark ? 0xFFF3F0E9 : 0xFFFFFFFF;
        int onThumb = palette.dark ? palette.primaryFg : 0xFFFFFFFF;
        thumbPaint.setColor((Integer) argb.evaluate(thumbPos, offThumb, onThumb));
        canvas.drawCircle(cx, cy, d / 2f, thumbPaint);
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
    public boolean onTouchEvent(android.view.MotionEvent e) {
        switch (e.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                break;
            case android.view.MotionEvent.ACTION_MOVE:
                if (Math.abs(e.getX() - downX) > tapSlop || Math.abs(e.getY() - downY) > tapSlop) {
                    // 横向属于滚动，取消按压态，让 ScrollView 接管
                    setPressed(false);
                }
                break;
            default:
                break;
        }
        return super.onTouchEvent(e);
    }

    @Override
    public boolean performClick() {
        if (!binding) {
            boolean next = !checked;
            setCheckedInternal(next, true);
            Ui.tick(this);
            if (listener != null) listener.onToggle(next);
        }
        return super.performClick();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");
        info.setCheckable(true);
        info.setChecked(checked);
        info.setClickable(true);
        String cd = title + (hasDesc ? "，" + desc : "");
        info.setContentDescription(cd);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            info.setStateDescription(checked ? "已开启" : "已关闭");
        }
    }
}
