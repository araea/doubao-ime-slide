package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** 底部提示条：反色胶囊、可选操作、自动退场。 */
public class SnackbarView extends View implements Themed {

    private final Context context;
    private Palette palette;
    private String message = "";
    private String action;
    private Runnable onAction;
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint msgPaint;
    private final Paint actionPaint;
    private float actionLeft, actionRight;
    private int messageMaxW;
    private final int padH;
    private final Runnable dismiss = new Runnable() {
        @Override
        public void run() {
            hide();
        }
    };

    public SnackbarView(Context context, Palette palette) {
        super(context);
        this.context = context;
        this.palette = palette;
        padH = Ui.dpi(context, 16);
        msgPaint = Ui.textPaint(context, 13f, 0xFFFFFFFF, Ui.tf(Ui.W_MEDIUM), 0f);
        actionPaint = Ui.textPaint(context, 13f, 0xFFFFFFFF, Ui.tf(Ui.W_SEMI), 0f);
        setAlpha(0f);
        setVisibility(GONE);
        setClickable(true);
        setFocusable(true);
        setElevation(Ui.dp(context, 6));
        applyColors();
    }

    private void applyColors() {
        // 反色：亮色用墨底纸字，暗色用纸底墨字
        int bg = palette.dark ? palette.fg : palette.fg;
        bgPaint.setColor(bg);
        msgPaint.setColor(palette.dark ? 0xFF14171E : 0xFFF6F3EC);
        actionPaint.setColor(palette.dark ? 0xFF8F4C00 : 0xFFF0B878);
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        applyColors();
        invalidate();
    }

    public void show(String msg, String actionText, Runnable actionRun) {
        message = msg == null ? "" : msg;
        action = actionText;
        onAction = actionRun;
        setContentDescription(message + (action != null ? "，" + action : ""));
        removeCallbacks(dismiss);
        setVisibility(VISIBLE);
        requestLayout();
        animate().cancel();
        if (Ui.animationsEnabled()) {
            setTranslationY(Ui.dp(context, 18));
            setAlpha(0f);
            animate().translationY(0f).alpha(1f).setDuration(240)
                    .setInterpolator(Ui.EASE_OUT).start();
        } else {
            setTranslationY(0f);
            setAlpha(1f);
        }
        postDelayed(dismiss, 3200);
        announceForAccessibility(message);
    }

    public void hide() {
        removeCallbacks(dismiss);
        if (getVisibility() != VISIBLE) return;
        animate().cancel();
        if (Ui.animationsEnabled()) {
            animate().translationY(Ui.dp(context, 14)).alpha(0f).setDuration(180)
                    .setInterpolator(Ui.EASE)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            setVisibility(GONE);
                        }
                    }).start();
        } else {
            setAlpha(0f);
            setVisibility(GONE);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int maxW = MeasureSpec.getSize(widthMeasureSpec);
        if (maxW <= 0) maxW = context.getResources().getDisplayMetrics().widthPixels - Ui.dpi(context, 32);
        int actionW = 0;
        if (action != null) actionW = Math.round(actionPaint.measureText(action)) + Ui.dpi(context, 14);
        float msgW = msgPaint.measureText(message);
        int desired = Math.round(msgW + padH * 2 + actionW);
        int w = Math.min(maxW, Math.max(Ui.dpi(context, 120), desired));
        messageMaxW = w - padH * 2 - actionW;
        setMeasuredDimension(w, Ui.dpi(context, 48));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float r = Ui.dp(context, 14);
        Ui.roundRect(canvas, 0, 0, w, h, r, bgPaint);

        float x = padH;
        float cy = h / 2f;
        String msg = message;
        if (action != null) {
            float avail = w - padH * 2 - (actionPaint.measureText(action) + Ui.dp(context, 14));
            msg = Ui.ellipsize(message, msgPaint, avail);
            float aw = actionPaint.measureText(action) + Ui.dp(context, 14);
            actionRight = w - padH;
            actionLeft = actionRight - aw;
            Paint.FontMetrics afm = actionPaint.getFontMetrics();
            canvas.drawText(action, actionLeft + Ui.dp(context, 7),
                    cy - (afm.ascent + afm.descent) / 2f, actionPaint);
        }
        Paint.FontMetrics fm = msgPaint.getFontMetrics();
        canvas.drawText(msg, x, cy - (fm.ascent + fm.descent) / 2f, msgPaint);
    }

    @Override
    public boolean performClick() {
        if (onAction != null) {
            Runnable r = onAction;
            onAction = null;
            hide();
            r.run();
        } else {
            hide();
        }
        return super.performClick();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Button");
        info.setClickable(true);
        info.setContentDescription(message + (action != null ? "，" + action : ""));
    }
}
