package app.xuan.doubaoslide.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;

import app.xuan.doubaoslide.R;

/**
 * 手势键位图：一张按真实比例排布的 26 键小键盘。
 *
 * <p>五个映射键用赭石描边 + Lucide 动作图标标出来，选中键会播放一次「手指下滑」的小动画，
 * 下方同步显示「C · 复制」与原生行为提示。点任意键都能切换说明——未映射的键会如实显示
 * 「未映射」，而不是假装所有键都能用。
 */
public class KeyboardCardView extends View implements Themed {

    private static final String ROW1 = "qwertyuiop";
    private static final String ROW2 = "asdfghjkl";
    private static final String ROW3 = "zxcvbnm";
    private static final char[] MAPPED = {'c', 'v', 'x', 'a', 'z'};
    private static final String[] ACTION_NAMES = {"复制", "粘贴", "剪切", "全选", "撤销"};
    private static final int[] ICON_RES = {
            R.drawable.ic_copy, R.drawable.ic_paste, R.drawable.ic_cut,
            R.drawable.ic_select_all, R.drawable.ic_undo
    };

    private final Context context;
    private Palette palette;

    private final Paint cardFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cardStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint keyFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint keyStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letterPaint;
    private final Paint letterDim;
    private final Paint letterSel;
    private final Paint letterOnPrimary;
    private final Paint captionLetter;
    private final Paint captionAction;
    private final Paint captionMuted;
    private final Paint hintPaint;
    private final Paint demoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Drawable[] iconsNormal = new Drawable[5];
    private final Drawable[] iconsSelected = new Drawable[5];

    private char selected = 'c';
    private char pressedKey;
    private boolean gestureMoved;
    private float downX, downY;
    private float touchSlop;

    private float keyW, keyH, keyGap;
    private float keysTop;
    private float cardPadH;
    private final float radius;
    private int measuredW;

    private float demoProgress = -1f;
    private char demoKey = 'c';
    private ValueAnimator demoAnim;
    private float captionIn = 1f;
    private boolean userTouched;
    private boolean attached;
    private boolean autoDemoDone;
    private final Runnable autoDemo = new Runnable() {
        @Override
        public void run() {
            if (!attached || userTouched || autoDemoDone) return;
            autoDemoDone = true;
            if (Ui.animationsEnabled()) playDemo(selected);
        }
    };

    public KeyboardCardView(Context context, Palette palette) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.radius = Ui.dp(context, 20);
        cardPadH = Ui.dp(context, 12);
        touchSlop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        letterPaint = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        letterDim = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_MEDIUM), 0f);
        letterDim.setAlpha(185);
        letterSel = Ui.textPaint(context, 14.5f, palette.fg, Ui.tf(Ui.W_SEMI), 0f);
        letterOnPrimary = Ui.textPaint(context, 14.5f, palette.primaryFg, Ui.tf(Ui.W_SEMI), 0f);
        captionLetter = Ui.textPaint(context, 15f, palette.fg, Ui.tf(Ui.W_SEMI), 0f);
        captionAction = Ui.textPaint(context, 15f, palette.primary, Ui.tf(Ui.W_SEMI), 0f);
        captionMuted = Ui.textPaint(context, 15f, palette.mutedFg, Ui.tf(Ui.W_MEDIUM), 0f);
        hintPaint = Ui.textPaint(context, 11.5f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0.01f);
        cardStroke.setStyle(Paint.Style.STROKE);
        cardStroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
        keyStroke.setStyle(Paint.Style.STROKE);
        setElevation(Ui.dp(context, 1.5f));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        loadIcons();
    }

    private void loadIcons() {
        for (int i = 0; i < 5; i++) {
            iconsNormal[i] = Ui.icon(context, ICON_RES[i], palette.primary);
            iconsSelected[i] = Ui.icon(context, ICON_RES[i], palette.primaryFg);
        }
    }

    private static int mappedIndex(char c) {
        for (int i = 0; i < MAPPED.length; i++) {
            if (MAPPED[i] == c) return i;
        }
        return -1;
    }

    public void setSelected(char c) {
        if (selected == c) return;
        selected = c;
        captionIn = 0f;
        invalidate();
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        letterPaint.setColor(p.primary);
        letterDim.setColor(p.fg);
        letterDim.setAlpha(185);
        letterSel.setColor(p.fg);
        letterOnPrimary.setColor(p.primaryFg);
        captionLetter.setColor(p.fg);
        captionAction.setColor(p.primary);
        captionMuted.setColor(p.mutedFg);
        hintPaint.setColor(p.mutedFg);
        cardStroke.setColor(p.border);
        for (int i = 0; i < 5; i++) {
            if (iconsNormal[i] != null) iconsNormal[i].setTint(p.primary);
            if (iconsSelected[i] != null) iconsSelected[i].setTint(p.primaryFg);
        }
        invalidate();
    }

    private float rowOffset(int row, float inner) {
        float total;
        int n;
        if (row == 0) {
            n = 10;
        } else if (row == 1) {
            n = 9;
        } else {
            n = 7;
        }
        total = n * keyW + (n - 1) * keyGap;
        return (inner - total) / 2f;
    }

    private void ensureMetrics(int w) {
        if (w == measuredW && keyW > 0) return;
        measuredW = w;
        float inner = w - cardPadH * 2f;
        keyGap = Ui.dp(context, 4f);
        keyW = (inner - 9 * keyGap) / 10f;
        keyH = Ui.dp(context, 38f);
        keysTop = Ui.dp(context, 14f);
    }

    private float keysHeight() {
        return 3 * keyH + 2 * Ui.dp(context, 5f);
    }

    private float captionTop() {
        return keysTop + keysHeight() + Ui.dp(context, 13f);
    }

    private float hintTop() {
        return captionTop() + Ui.dp(context, 25f);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        ensureMetrics(w);
        int h = Math.round(hintTop() + Ui.dp(context, 18f) + Ui.dp(context, 14f));
        setMeasuredDimension(w, h);
    }

    private float rowY(int row) {
        return keysTop + row * (keyH + Ui.dp(context, 5f));
    }

    private float keyLeft(int row, int col) {
        float inner = getWidth() - cardPadH * 2f;
        return cardPadH + rowOffset(row, inner) + col * (keyW + keyGap);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        float sw = cardStroke.getStrokeWidth(), inset = sw / 2f;
        cardFill.setColor(palette.card);
        cardStroke.setColor(palette.border);
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, cardFill);
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, cardStroke);

        String[] rows = {ROW1, ROW2, ROW3};
        for (int r = 0; r < 3; r++) {
            String row = rows[r];
            float top = rowY(r);
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                float left = keyLeft(r, c);
                drawKey(canvas, ch, left, top, r, c);
            }
        }

        drawCaption(canvas, w, h);
    }

    private void drawKey(Canvas canvas, char ch, float left, float top, int row, int col) {
        float r = Ui.dp(context, 8f);
        int mi = mappedIndex(ch);
        boolean isSelected = ch == selected;
        boolean isPressed = ch == pressedKey;
        float right = left + keyW, bottom = top + keyH;

        if (mi >= 0) {
            keyFill.setColor(isSelected ? palette.primary : palette.accentSoft);
            keyStroke.setColor(isSelected ? palette.primary : palette.accentLine);
            keyStroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
            Ui.roundRect(canvas, left, top, right, bottom, r, keyFill);
            Ui.roundRect(canvas, left + 0.5f, top + 0.5f, right - 0.5f, bottom - 0.5f, r, keyStroke);
        } else {
            keyFill.setColor(palette.muted);
            Ui.roundRect(canvas, left, top, right, bottom, r, keyFill);
            if (isSelected) {
                keyStroke.setColor(Palette.alpha(palette.fg, 70));
                keyStroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
                Ui.roundRect(canvas, left + 0.5f, top + 0.5f, right - 0.5f, bottom - 0.5f, r, keyStroke);
            }
        }
        if (isPressed) {
            pressPaint.setColor(Palette.alpha(palette.fg, 26));
            Ui.roundRect(canvas, left, top, right, bottom, r, pressPaint);
        }

        Paint lp;
        if (mi >= 0) {
            lp = isSelected ? letterOnPrimary : letterPaint;
        } else {
            lp = isSelected ? letterSel : letterDim;
        }
        Paint.FontMetrics fm = lp.getFontMetrics();
        float cx = left + keyW / 2f;
        float textCenterY = mi >= 0 ? top + keyH * 0.36f : top + keyH * 0.5f;
        float tw = lp.measureText(String.valueOf(ch));
        canvas.drawText(String.valueOf(ch), cx - tw / 2f,
                textCenterY - (fm.ascent + fm.descent) / 2f, lp);

        if (mi >= 0) {
            Drawable icon = isSelected ? iconsSelected[mi] : iconsNormal[mi];
            int size = Ui.dpi(context, 11.5f);
            Ui.drawIconCenter(canvas, icon, cx, top + keyH * 0.72f, size);
        }

        // 下滑演示点
        if (demoProgress >= 0f && demoKey == ch && isSelected) {
            float p = demoProgress;
            float eased = 1f - (1f - p) * (1f - p);
            float dotY = top + Ui.dp(context, 9f) + (keyH - Ui.dp(context, 17f)) * eased;
            demoPaint.setColor(mi >= 0 ? palette.primaryFg : palette.fg);
            demoPaint.setAlpha(Math.round(235 * (p < 0.85f ? 1f : (1f - p) / 0.15f)));
            canvas.drawCircle(cx, dotY, Ui.dp(context, 2.2f), demoPaint);
            demoPaint.setAlpha(255);
        }
    }

    private void drawCaption(Canvas canvas, float w, float h) {
        float padH = Ui.dp(context, 14f);
        float cy = captionTop() + Ui.dp(context, 10f);
        float alpha = 0.35f + 0.65f * captionIn;
        float dy = (1f - captionIn) * Ui.dp(context, 3f);

        int mi = mappedIndex(selected);
        String letter = String.valueOf(Character.toUpperCase(selected));
        Paint.FontMetrics lfm = captionLetter.getFontMetrics();
        captionLetter.setAlpha(Math.round(255 * alpha));
        canvas.drawText(letter, padH, cy + dy - (lfm.ascent + lfm.descent) / 2f, captionLetter);

        float letterW = captionLetter.measureText(letter);
        String action = mi >= 0 ? ACTION_NAMES[mi] : "未映射";
        Paint ap = mi >= 0 ? captionAction : captionMuted;
        if (mi >= 0) captionAction.setAlpha(Math.round(255 * alpha));
        else captionMuted.setAlpha(Math.round(255 * alpha));
        Paint.FontMetrics afm = ap.getFontMetrics();
        canvas.drawText(action, padH + letterW + Ui.dp(context, 8f),
                cy + dy - (afm.ascent + afm.descent) / 2f, ap);

        // 右侧提示
        String right = mi >= 0 ? "向下滑 · 松开触发" : "轻点照常打字";
        hintPaint.setAlpha(Math.round(205 * alpha));
        Paint.FontMetrics rfm = hintPaint.getFontMetrics();
        float rw = hintPaint.measureText(right);
        canvas.drawText(right, w - padH - rw, cy + dy - (rfm.ascent + rfm.descent) / 2f, hintPaint);

        // 底部一行原生行为提示
        String hint = mi >= 0 ? "轻点打字 · 上滑输符号 · 长按浮层" : "只有 C V X A Z 绑定了动作";
        hintPaint.setAlpha(255);
        canvas.drawText(hint, padH, hintTop() - hintPaint.getFontMetrics().ascent, hintPaint);

        captionLetter.setAlpha(255);
        captionAction.setAlpha(255);
        captionMuted.setAlpha(255);
    }

    private char keyAt(float x, float y) {
        if (x < cardPadH || x > getWidth() - cardPadH) return 0;
        int row = -1;
        for (int r = 0; r < 3; r++) {
            float top = rowY(r);
            if (y >= top && y <= top + keyH) {
                row = r;
                break;
            }
        }
        if (row < 0) return 0;
        String s = row == 0 ? ROW1 : row == 1 ? ROW2 : ROW3;
        float off = rowOffset(row, getWidth() - cardPadH * 2f);
        for (int c = 0; c < s.length(); c++) {
            float left = cardPadH + off + c * (keyW + keyGap);
            if (x >= left && x <= left + keyW) return s.charAt(c);
        }
        return 0;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                gestureMoved = false;
                pressedKey = keyAt(downX, downY);
                if (pressedKey != 0) {
                    userTouched = true;
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(e.getX() - downX) > touchSlop || Math.abs(e.getY() - downY) > touchSlop) {
                    gestureMoved = true;
                    if (pressedKey != 0) {
                        pressedKey = 0;
                        invalidate();
                    }
                }
                return pressedKey != 0;
            case MotionEvent.ACTION_UP:
                char upKey = keyAt(e.getX(), e.getY());
                char downKey = pressedKey;
                pressedKey = 0;
                if (upKey != 0 && upKey == downKey && !gestureMoved) {
                    selectByTap(upKey);
                }
                invalidate();
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressedKey = 0;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    private void selectByTap(char c) {
        selected = c;
        captionIn = 0f;
        Ui.tick(this);
        playDemo(c);
        invalidate();
    }

    private void playDemo(final char c) {
        if (!Ui.animationsEnabled()) {
            captionIn = 1f;
            demoProgress = -1f;
            invalidate();
            return;
        }
        demoKey = c;
        if (demoAnim != null) demoAnim.cancel();
        ValueAnimator cap = ValueAnimator.ofFloat(captionIn, 1f);
        cap.setDuration(240);
        cap.setInterpolator(Ui.EASE_OUT);
        cap.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                captionIn = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        cap.start();
        demoAnim = ValueAnimator.ofFloat(0f, 1f);
        demoAnim.setDuration(520);
        demoAnim.setStartDelay(60);
        demoAnim.setInterpolator(new DecelerateInterpolator(1.4f));
        demoAnim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                demoProgress = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        demoAnim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                demoProgress = -1f;
                invalidate();
            }
        });
        demoAnim.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        removeCallbacks(autoDemo);
        postDelayed(autoDemo, 850);
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        removeCallbacks(autoDemo);
        if (demoAnim != null) demoAnim.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.view.View");
        info.setContentDescription("手势键位：按住 C 下滑复制，V 粘贴，X 剪切，A 全选，Z 撤销。"
                + "轻点照常打字，上滑输符号，长按弹出原生浮层");
    }
}
