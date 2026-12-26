package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.text.Layout;
import android.text.StaticLayout;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

/**
 * 状态卡：整页的结论。
 *
 * <p>第一眼回答「现在成不成」：一句状态 + 豆包/LSPosed 版本 + 三项运行事实（钩子、动作通道、
 * 最近快捷键）。正常时安静地绿色；出问题时标题与底色一起转为警示色，副标题直接给下一步。
 */
public class StatusCardView extends View implements Themed {

    public enum Tone { OK, WARN, DANGER, NEUTRAL }

    public static final class Model {
        public String title = "";
        public String subtitle = "";
        public String age = "";
        public String[] statLabels = {"钩子", "动作通道", "最近快捷键"};
        public String[] statValues = {"—", "—", "—"};
        public boolean[] statMono = {false, false, true};
        public Tone tone = Tone.NEUTRAL;
        public boolean pulse;
    }

    private final Context context;
    private Palette palette;
    private Model model = new Model();
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hairline = Ui.stroke(0xFF000000, 0);
    private final Paint titlePaint;
    private final Paint agePaint;
    private final Paint labelPaint;
    private final Paint valuePaint;
    private final Paint valueMonoPaint;
    private StaticLayout subtitle;
    private int subtitleWidth = -1;
    private float titleH;
    private float subtitleH;
    private float press;
    private boolean pressed;
    private final float radius;

    private Runnable pulseTick;
    private boolean attached;

    public StatusCardView(Context context, Palette palette) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.radius = Ui.dp(context, 20);
        titlePaint = Ui.textPaint(context, 19f, palette.fg, Ui.tf(Ui.W_SEMI), -0.015f);
        agePaint = Ui.textPaint(context, 11.5f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0f);
        labelPaint = Ui.textPaint(context, 10.5f, palette.mutedFg, Ui.tf(Ui.W_MEDIUM), 0.04f);
        valuePaint = Ui.textPaint(context, 12.5f, palette.fg, Ui.tf(Ui.W_SEMI), 0f);
        valueMonoPaint = Ui.textPaint(context, 11.5f, palette.fg, Ui.monoMedium(), 0f);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
        setClickable(true);
        setFocusable(true);
        setElevation(Ui.dp(context, 1.5f));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    public void setModel(Model m) {
        this.model = m;
        subtitle = null;
        subtitleWidth = -1;
        int toneColor = toneColor(m.tone);
        titlePaint.setColor(m.tone == Tone.WARN ? palette.warning
                : m.tone == Tone.DANGER ? palette.danger
                : m.tone == Tone.NEUTRAL ? palette.mutedFg : palette.fg);
        dot.setColor(toneColor);
        requestLayout();
        invalidate();
        if (m.pulse && attached) startPulse();
    }

    private int toneColor(Tone tone) {
        switch (tone) {
            case OK:
                return palette.success;
            case WARN:
                return palette.warning;
            case DANGER:
                return palette.danger;
            default:
                return palette.mutedFg;
        }
    }

    private static int blend(int from, int to, float f) {
        int a = Math.round(255 * f);
        int r = (int) (((from >> 16) & 0xFF) * (1 - f) + ((to >> 16) & 0xFF) * f);
        int g = (int) (((from >> 8) & 0xFF) * (1 - f) + ((to >> 8) & 0xFF) * f);
        int b = (int) ((from & 0xFF) * (1 - f) + (to & 0xFF) * f);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        agePaint.setColor(p.mutedFg);
        labelPaint.setColor(p.mutedFg);
        valuePaint.setColor(p.fg);
        valueMonoPaint.setColor(p.fg);
        hairline.setColor(p.border);
        stroke.setColor(p.border);
        subtitle = null;
        subtitleWidth = -1;
        setModel(model);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int inner = w - Ui.dpi(context, 32);
        if (subtitle == null || subtitleWidth != inner) {
            subtitleWidth = inner;
            subtitle = Ui.layout(context, model.subtitle, 12.5f, palette.mutedFg, Ui.tf(Ui.W_REGULAR),
                    0f, 2.5f, inner, Layout.Alignment.ALIGN_NORMAL);
            subtitleH = subtitle.getHeight();
        }
        titleH = lineH(titlePaint);
        int titleBand = Math.max(Math.round(titleH), Ui.dpi(context, 26));
        int h = Math.round(Ui.dp(context, 16) + titleBand + Ui.dp(context, 4) + subtitleH
                + Ui.dp(context, 13) + 1 + Ui.dp(context, 12) + Ui.dp(context, 36) + Ui.dp(context, 15));
        setMeasuredDimension(w, h);
    }

    private static float lineH(Paint p) {
        Paint.FontMetrics fm = p.getFontMetrics();
        return fm.descent - fm.ascent;
    }

    private float titleBand() {
        return Math.max(lineH(titlePaint), Ui.dp(context, 26));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        int toneColor = toneColor(model.tone);
        int issue = model.tone == Tone.WARN || model.tone == Tone.DANGER ? 1 : 0;
        int cardFill = issue == 1
                ? blend(palette.card, toneColor, palette.dark ? 0.07f : 0.045f)
                : palette.card;
        fill.setColor(cardFill);
        stroke.setColor(issue == 1 ? blend(palette.border, toneColor, 0.30f) : palette.border);
        float sw = stroke.getStrokeWidth(), inset = sw / 2f;
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, fill);
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, stroke);

        float padH = Ui.dp(context, 16);
        // 状态点
        float dotCx = padH + Ui.dp(context, 4.5f);
        float titleBand = titleBand();
        float titleCenterY = Ui.dp(context, 16) + titleBand / 2f;

        if (model.pulse && Ui.animationsEnabled()) {
            long t = SystemClock.uptimeMillis() % 2200L;
            float phase = t / 2200f;
            // 用一个 0–1 的呼吸环：前半段扩散淡出，后半段静默
            float p = phase < 0.62f ? phase / 0.62f : -1f;
            if (p >= 0f) {
                dot.setAlpha(Math.round(110 * (1f - p)));
                canvas.drawCircle(dotCx, titleCenterY, Ui.dp(context, 4f) + Ui.dp(context, 5f) * p, dot);
            }
            dot.setAlpha(255);
        }
        canvas.drawCircle(dotCx, titleCenterY, Ui.dp(context, 4f), dot);

        // 标题与时间
        float titleX = padH + Ui.dp(context, 16);
        Paint.FontMetrics tfm = titlePaint.getFontMetrics();
        canvas.drawText(model.title, titleX, titleCenterY - (tfm.ascent + tfm.descent) / 2f, titlePaint);
        if (model.age != null && model.age.length() > 0) {
            Paint.FontMetrics afm = agePaint.getFontMetrics();
            float aw = agePaint.measureText(model.age);
            float ageX = w - padH - aw;
            float titleW = titlePaint.measureText(model.title);
            if (titleX + titleW + Ui.dp(context, 8) < ageX) {
                canvas.drawText(model.age, ageX,
                        titleCenterY - (afm.ascent + afm.descent) / 2f, agePaint);
            }
        }

        // 副标题
        float subTop = Ui.dp(context, 16) + titleBand + Ui.dp(context, 4);
        canvas.save();
        canvas.translate(padH, subTop);
        subtitle.draw(canvas);
        canvas.restore();

        // 发丝线
        float lineY = subTop + subtitleH + Ui.dp(context, 13);
        hairline.setColor(palette.border);
        Ui.hairline(canvas, padH, w - padH, lineY, hairline);

        // 三项指标
        float statsTop = lineY + Ui.dp(context, 12);
        float colW = (w - padH * 2) / 3f;
        for (int i = 0; i < 3; i++) {
            float x = padH + colW * i + (i == 0 ? 0 : Ui.dp(context, 8));
            if (i > 0) {
                hairline.setColor(Palette.alpha(palette.border, 180));
                canvas.drawLine(padH + colW * i, statsTop + Ui.dp(context, 2),
                        padH + colW * i, statsTop + Ui.dp(context, 30), hairline);
            }
            Paint.FontMetrics lfm = labelPaint.getFontMetrics();
            canvas.drawText(model.statLabels[i], x, statsTop - lfm.ascent, labelPaint);
            Paint vp = model.statMono != null && model.statMono[i] ? valueMonoPaint : valuePaint;
            float avail = colW - (i == 0 ? 0 : Ui.dp(context, 10)) - Ui.dp(context, 4);
            String v = Ui.ellipsize(model.statValues[i], vp, avail);
            Paint.FontMetrics vfm = vp.getFontMetrics();
            canvas.drawText(v, x, statsTop + Ui.dp(context, 16) - vfm.ascent, vp);
        }

        if (press > 0f) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(Palette.argb(Math.round((palette.dark ? 24 : 12) * press),
                    palette.dark ? 0xFFFFFF : (palette.fg & 0x00FFFFFF)));
            Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, p);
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
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        if (model.pulse) startPulse();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        stopPulse();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) {
            attached = true;
            if (model.pulse) startPulse();
        } else {
            attached = false;
            stopPulse();
        }
    }

    private void startPulse() {
        if (!Ui.animationsEnabled()) return;
        if (pulseTick == null) {
            pulseTick = new Runnable() {
                @Override
                public void run() {
                    if (!attached) return;
                    invalidate();
                    postOnAnimation(this);
                }
            };
        }
        removeCallbacks(pulseTick);
        postOnAnimation(pulseTick);
    }

    private void stopPulse() {
        if (pulseTick != null) removeCallbacks(pulseTick);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Button");
        info.setClickable(true);
        StringBuilder sb = new StringBuilder();
        sb.append(model.title).append("。").append(model.subtitle);
        for (int i = 0; i < 3; i++) {
            sb.append("。").append(model.statLabels[i]).append(" ").append(model.statValues[i]);
        }
        if (model.age != null && model.age.length() > 0) sb.append("。").append(model.age);
        info.setContentDescription(sb.toString());
    }
}
