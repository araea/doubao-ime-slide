package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

import app.xuan.doubaoslide.R;

/**
 * 诊断卡：默认折起，只露出一句结论；点开是逐项运行事实与两个操作（重新查询 / 复制诊断）。
 */
public class DiagnosticsCard extends CardLayout {

    public interface Actions {
        void onRefresh();
        void onCopy();
    }

    private final Context context;
    private final DiagHeader header;
    private final LinearLayout details;
    private final DiagBody body;
    private final PillButton refreshBtn;
    private final PillButton copyBtn;
    private boolean expanded;
    private boolean animating;
    private ValueAnimator anim;

    public DiagnosticsCard(Context context, Palette palette, Actions actions) {
        super(context, palette);
        this.context = context;
        setDividers(false);
        header = new DiagHeader(context, palette);
        addView(header, new LayoutParams(LayoutParams.MATCH_PARENT, Ui.dpi(context, 54)));

        details = new LinearLayout(context);
        details.setOrientation(VERTICAL);
        details.setVisibility(GONE);
        details.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0));

        body = new DiagBody(context, palette);
        details.addView(body, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        LinearLayout buttons = new LinearLayout(context);
        buttons.setOrientation(HORIZONTAL);
        int padH = Ui.dpi(context, 16);
        buttons.setPadding(padH, 0, padH, Ui.dpi(context, 14));
        refreshBtn = new PillButton(context, palette, "重新查询", false);
        copyBtn = new PillButton(context, palette, "复制诊断", true);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, Ui.dpi(context, 40), 1f);
        lp1.rightMargin = Ui.dpi(context, 8);
        buttons.addView(refreshBtn, lp1);
        buttons.addView(copyBtn, new LinearLayout.LayoutParams(0, Ui.dpi(context, 40), 1f));
        details.addView(buttons, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        addView(details);

        header.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                setExpanded(!expanded, true);
            }
        });
        refreshBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actions != null) actions.onRefresh();
            }
        });
        copyBtn.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actions != null) actions.onCopy();
            }
        });
    }

    public void setContent(String summary, int toneColor, String[] labels, String[] values) {
        header.setSummary(summary, toneColor);
        body.setRows(labels, values);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expand, boolean animate) {
        if (expanded == expand || animating) return;
        expanded = expand;
        header.setExpanded(expand, animate);
        if (!animate || !Ui.animationsEnabled()) {
            details.setVisibility(expand ? VISIBLE : GONE);
            details.getLayoutParams().height = expand ? LayoutParams.WRAP_CONTENT : 0;
            details.requestLayout();
            requestLayout();
            return;
        }
        details.setVisibility(VISIBLE);
        final int width = Math.max(1, getWidth());
        details.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int target = details.getMeasuredHeight();
        final int from = expand ? 0 : target;
        final int to = expand ? target : 0;
        animating = true;
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofInt(from, to);
        anim.setDuration(260);
        anim.setInterpolator(Ui.EASE_OUT);
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                int v = (Integer) a.getAnimatedValue();
                details.getLayoutParams().height = v;
                details.requestLayout();
                // 高度变化时父布局需要重新测量
                requestLayout();
            }
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                animating = false;
                if (expanded) {
                    details.getLayoutParams().height = LayoutParams.WRAP_CONTENT;
                } else {
                    details.setVisibility(GONE);
                    details.getLayoutParams().height = 0;
                }
                details.requestLayout();
                requestLayout();
            }
        });
        anim.start();
    }

    @Override
    public void setPalette(Palette p) {
        super.setPalette(p);
        header.setPalette(p);
        body.setPalette(p);
        refreshBtn.setPalette(p);
        copyBtn.setPalette(p);
    }

    /** 诊断卡头部：状态点 + 一句结论 + 展开/收起。 */
    static final class DiagHeader extends View implements Themed {
        private final Context context;
        private Palette palette;
        private String summary = "尚无记录";
        private int toneColor;
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint titlePaint;
        private final Paint hintPaint;
        private final Drawable chevron;
        private float expandProgress;
        private float target;

        DiagHeader(Context context, Palette palette) {
            super(context);
            this.context = context;
            this.palette = palette;
            titlePaint = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_SEMI), 0f);
            hintPaint = Ui.textPaint(context, 12f, palette.mutedFg, Ui.tf(Ui.W_MEDIUM), 0f);
            chevron = Ui.icon(context, R.drawable.ic_chevron_down, palette.mutedFg);
            toneColor = palette.mutedFg;
            setClickable(true);
            setFocusable(true);
        }

        void setSummary(String s, int tone) {
            summary = s;
            toneColor = tone;
            invalidate();
            setContentDescription("诊断：" + s + (expandProgress > 0 ? "，已展开" : "，点击展开详情"));
        }

        void setExpanded(boolean expanded, boolean animate) {
            target = expanded ? 1f : 0f;
            if (!animate || !Ui.animationsEnabled()) {
                expandProgress = target;
                invalidate();
                return;
            }
            ValueAnimator va = ValueAnimator.ofFloat(expandProgress, target);
            va.setDuration(260);
            va.setInterpolator(Ui.EASE_OUT);
            va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator a) {
                    expandProgress = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            va.start();
        }

        @Override
        public void setPalette(Palette p) {
            palette = p;
            titlePaint.setColor(p.fg);
            hintPaint.setColor(p.mutedFg);
            if (chevron != null) chevron.setTint(p.mutedFg);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float padH = Ui.dp(context, 16);
            float cx = padH + Ui.dp(context, 4);
            float cy = h / 2f;
            dot.setColor(toneColor);
            canvas.drawCircle(cx, cy, Ui.dp(context, 4), dot);
            int iconSize = Ui.dpi(context, 16);
            float chevronCx = w - padH - iconSize / 2f;
            String hint = expandProgress > 0.5f ? "收起" : "详情";
            Paint.FontMetrics hfm = hintPaint.getFontMetrics();
            float hw = hintPaint.measureText(hint);
            float hintX = chevronCx - iconSize / 2f - Ui.dp(context, 5) - hw;
            canvas.drawText(hint, hintX, cy - (hfm.ascent + hfm.descent) / 2f, hintPaint);

            Paint.FontMetrics fm = titlePaint.getFontMetrics();
            float titleX = cx + Ui.dp(context, 12);
            float titleAvail = hintX - Ui.dp(context, 8) - titleX;
            String title = Ui.ellipsize(summary, titlePaint, Math.max(0, titleAvail));
            canvas.drawText(title, titleX, cy - (fm.ascent + fm.descent) / 2f, titlePaint);

            if (chevron != null) {
                canvas.save();
                canvas.rotate(180f * expandProgress, chevronCx, cy);
                Ui.drawIconCenter(canvas, chevron, chevronCx, cy, iconSize);
                canvas.restore();
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Button");
            info.setClickable(true);
            info.setContentDescription("诊断：" + summary + (expandProgress > 0 ? "，已展开" : "，点击展开详情"));
        }
    }

    /** 诊断明细：左标签右等宽值，一行一项。 */
    static final class DiagBody extends View implements Themed {
        private final Context context;
        private Palette palette;
        private String[] labels = new String[0];
        private String[] values = new String[0];
        private final Paint labelPaint;
        private final Paint valuePaint;

        DiagBody(Context context, Palette palette) {
            super(context);
            this.context = context;
            this.palette = palette;
            labelPaint = Ui.textPaint(context, 12.5f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0f);
            valuePaint = Ui.textPaint(context, 11.5f, palette.fg, Ui.mono(), 0f);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        }

        void setRows(String[] l, String[] v) {
            labels = l == null ? new String[0] : l;
            values = v == null ? new String[0] : v;
            setContentDescription("诊断详情");
            requestLayout();
            invalidate();
        }

        @Override
        public void setPalette(Palette p) {
            palette = p;
            labelPaint.setColor(p.mutedFg);
            valuePaint.setColor(p.fg);
            invalidate();
        }

        private int rowH() {
            return Ui.dpi(context, 25);
        }

        private float labelColumnWidth() {
            float max = 0;
            for (int i = 0; i < labels.length; i++) {
                max = Math.max(max, labelPaint.measureText(labels[i]));
            }
            return Math.max(Ui.dp(context, 72), max + Ui.dp(context, 9));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            int h = Ui.dpi(context, 8) + labels.length * rowH() + Ui.dpi(context, 4);
            setMeasuredDimension(w, h);
            StringBuilder sb = new StringBuilder("诊断详情");
            for (int i = 0; i < labels.length; i++) {
                sb.append("。").append(labels[i]).append(" ").append(i < values.length ? values[i] : "");
            }
            setContentDescription(sb.toString());
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float padH = Ui.dp(context, 16);
            float x = padH + labelColumnWidth();
            float avail = getWidth() - x - padH;
            Paint.FontMetrics lfm = labelPaint.getFontMetrics();
            Paint.FontMetrics vfm = valuePaint.getFontMetrics();
            float top = Ui.dp(context, 8);
            for (int i = 0; i < labels.length; i++) {
                float cy = top + i * rowH() + rowH() / 2f;
                canvas.drawText(labels[i], padH, cy - (lfm.ascent + lfm.descent) / 2f, labelPaint);
                String v = i < values.length ? values[i] : "";
                v = Ui.ellipsize(v, valuePaint, avail);
                canvas.drawText(v, x, cy - (vfm.ascent + vfm.descent) / 2f, valuePaint);
            }
        }
    }
}
