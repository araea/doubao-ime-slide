package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

/** 分段选择行：标题在左，分段控件在右；放不下时自动折成上下两行。 */
public class SegmentedRow extends View implements Themed {

    public interface OnSelectListener {
        void onSelect(int index);
    }

    private final Context context;
    private Palette palette;
    private final String title;
    private final String[] options;
    private int selected;
    private int downIndex = -1;
    private OnSelectListener listener;

    private final Paint titlePaint, hairlinePaint;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelSel, labelUnsel, labelPress;

    private float pillLeft, pillWidth;
    private ValueAnimator pillAnim;
    private float pressProgress = 1f;
    private float[] segLeft;
    private float[] segWidth;
    private boolean stacked;
    private float segTop;
    private float barLeft;

    public SegmentedRow(Context context, Palette palette, String title, String[] options) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.title = title;
        this.options = options;
        titlePaint = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        hairlinePaint = Ui.stroke(palette.border, 0);
        labelSel = Ui.textPaint(context, 12f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        labelUnsel = Ui.textPaint(context, 12f, palette.mutedFg, Ui.tf(Ui.W_MEDIUM), 0f);
        labelPress = Ui.textPaint(context, 12f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        pillStroke.setStyle(Paint.Style.STROKE);
        pillStroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
        setClickable(true);
        setFocusable(true);
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    public void setOnSelectListener(OnSelectListener l) {
        listener = l;
    }

    public void setSelected(int index) {
        if (index < 0 || index >= options.length) return;
        selected = index;
        requestLayout();
        invalidate();
    }

    public int getSelected() {
        return selected;
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        titlePaint.setColor(p.fg);
        hairlinePaint.setColor(p.border);
        labelSel.setColor(p.fg);
        labelUnsel.setColor(p.mutedFg);
        invalidate();
    }

    private float segmentPadding() {
        return Ui.dp(context, 10);
    }

    private float measureSegment(int i) {
        return labelSel.measureText(options[i]) + segmentPadding() * 2f;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        float padH = Ui.dp(context, 16);
        float titleW = titlePaint.measureText(title);
        float totalSeg = Ui.dp(context, 4); // 容器内边距 2dp * 2
        for (int i = 0; i < options.length; i++) totalSeg += measureSegment(i);
        float gap = Ui.dp(context, 12);
        stacked = padH * 2 + titleW + gap + totalSeg > w;
        float segH = Ui.dp(context, 30);
        int h;
        if (stacked) {
            segTop = Ui.dp(context, 40);
            h = Math.round(segTop + segH + Ui.dp(context, 12));
            barLeft = padH;
        } else {
            segTop = (Ui.dp(context, 56) - segH) / 2f;
            h = Ui.dpi(context, 56);
            barLeft = w - padH - totalSeg;
        }
        layoutSegments(totalSeg);
        setMeasuredDimension(w, h);
    }

    private void layoutSegments(float totalSeg) {
        segLeft = new float[options.length];
        segWidth = new float[options.length];
        float x = barLeft + Ui.dp(context, 2);
        for (int i = 0; i < options.length; i++) {
            float sw = measureSegment(i);
            segLeft[i] = x;
            segWidth[i] = sw;
            x += sw;
        }
        if (pillAnim == null || !pillAnim.isRunning()) {
            pillLeft = segLeft[selected];
            pillWidth = segWidth[selected];
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float padH = Ui.dp(context, 16);
        CardLayout parent = getParent() instanceof CardLayout ? (CardLayout) getParent() : null;
        if (parent != null) parent.drawDivider(canvas, hairlinePaint, this);

        float titleCenterY = stacked ? Ui.dp(context, 24) : h / 2f;
        Paint.FontMetrics tfm = titlePaint.getFontMetrics();
        canvas.drawText(title, padH, titleCenterY - (tfm.ascent + tfm.descent) / 2f, titlePaint);

        float totalSeg = segLeft[options.length - 1] + segWidth[options.length - 1]
                + Ui.dp(context, 2) - barLeft;
        float segH = Ui.dp(context, 30);
        barPaint.setColor(palette.muted);
        Ui.roundRect(canvas, barLeft, segTop, barLeft + totalSeg, segTop + segH, Ui.dp(context, 10), barPaint);

        // 选中滑块
        float p = pressProgress;
        float left = pillLeft;
        float right = pillLeft + pillWidth;
        pillPaint.setColor(palette.card);
        pillStroke.setColor(palette.border);
        Ui.roundRect(canvas, left, segTop + Ui.dp(context, 2), right, segTop + segH - Ui.dp(context, 2),
                Ui.dp(context, 8), pillPaint);
        Ui.roundRect(canvas, left, segTop + Ui.dp(context, 2), right, segTop + segH - Ui.dp(context, 2),
                Ui.dp(context, 8), pillStroke);

        Paint.FontMetrics lfm = labelSel.getFontMetrics();
        float textY = segTop + segH / 2f - (lfm.ascent + lfm.descent) / 2f;
        for (int i = 0; i < options.length; i++) {
            float cx = segLeft[i] + segWidth[i] / 2f;
            float tw = (i == selected ? labelSel : labelUnsel).measureText(options[i]);
            Paint paint = i == selected ? labelSel : labelUnsel;
            if (i == downIndex) paint = labelPress;
            canvas.drawText(options[i], cx - tw / 2f, textY, paint);
        }
    }

    private int hitSegment(float x, float y) {
        float segH = Ui.dp(context, 30);
        if (y < segTop - Ui.dp(context, 6) || y > segTop + segH + Ui.dp(context, 6)) return -1;
        for (int i = 0; i < options.length; i++) {
            if (x >= segLeft[i] && x < segLeft[i] + segWidth[i]) return i;
        }
        return -1;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                int hit = hitSegment(e.getX(), e.getY());
                downIndex = hit;
                if (hit >= 0) {
                    setPressed(true);
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (downIndex >= 0 && hitSegment(e.getX(), e.getY()) != downIndex) {
                    downIndex = -1;
                    setPressed(false);
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                int hit = hitSegment(e.getX(), e.getY());
                int was = downIndex;
                downIndex = -1;
                setPressed(false);
                invalidate();
                if (hit >= 0 && hit == was && hit != selected) {
                    select(hit, true);
                } else if (hit >= 0 && hit == selected) {
                    Ui.tick(this);
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                downIndex = -1;
                setPressed(false);
                invalidate();
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    private void select(final int index, boolean animate) {
        selected = index;
        Ui.tick(this);
        if (listener != null) listener.onSelect(index);
        if (!animate || !Ui.animationsEnabled()) {
            pillLeft = segLeft[index];
            pillWidth = segWidth[index];
            invalidate();
            return;
        }
        final float fromL = pillLeft, fromW = pillWidth;
        final float toL = segLeft[index], toW = segWidth[index];
        if (pillAnim != null) pillAnim.cancel();
        pillAnim = ValueAnimator.ofFloat(0f, 1f);
        pillAnim.setDuration(240);
        pillAnim.setInterpolator(Ui.EASE_OUT);
        pillAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                float f = (Float) a.getAnimatedValue();
                pillLeft = fromL + (toL - fromL) * f;
                pillWidth = fromW + (toW - fromW) * f;
                invalidate();
            }
        });
        pillAnim.start();
    }

    @Override
    public boolean performClick() {
        int next = (selected + 1) % options.length;
        select(next, true);
        return super.performClick();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.RadioGroup");
        info.setClickable(true);
        info.setContentDescription(title + "：" + options[selected] + "，双击切换");
    }
}
