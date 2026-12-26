package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;

/**
 * 卡片容器：圆角 + 1px 描边 + 极轻的投影，子视图竖向排列。
 * 对应 shadcn/ui 的 Card：中性表面、细边框、克制的层级。
 */
public class CardLayout extends LinearLayout implements Themed {

    protected final Context context;
    protected Palette palette;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float radius;
    private final int padH;
    private final int padTop;
    private final int padBottom;
    private boolean dividers = true;

    public CardLayout(Context context, Palette palette) {
        this(context, palette, 20f, 0f, 0f);
    }

    public CardLayout(Context context, Palette palette, float radiusDp,
                      float padTopDp, float padBottomDp) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.radius = Ui.dp(context, radiusDp);
        this.padH = Ui.dpi(context, 16);
        this.padTop = Ui.dpi(context, padTopDp);
        this.padBottom = Ui.dpi(context, padBottomDp);
        stroke.setStyle(Paint.Style.STROKE);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
        setPadding(0, padTop, 0, padBottom);
        applyPalette();
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), CardLayout.this.radius);
            }
        });
    }

    /** 是否在子视图之间画内缩分隔线（只有一行时可以关掉）。 */
    public void setDividers(boolean enabled) {
        this.dividers = enabled;
    }

    public int contentPadH() {
        return padH;
    }

    @Override
    public void setPalette(Palette p) {
        this.palette = p;
        applyPalette();
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof Themed) {
                ((Themed) child).setPalette(p);
            }
        }
        invalidate();
    }

    private void applyPalette() {
        fill.setColor(palette.card);
        stroke.setColor(palette.border);
        stroke.setStrokeWidth(Math.max(1f, Ui.dp(context, 0.75f)));
        setElevation(palette.shadow ? Ui.dp(context, 1.5f) : 0f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float sw = stroke.getStrokeWidth();
        float inset = sw / 2f;
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, fill);
        Ui.roundRect(canvas, inset, inset, w - inset, h - inset, radius, stroke);
    }

    /** 在子视图顶部画一条内缩发丝线（第一行不画）。 */
    protected void drawDivider(Canvas canvas, Paint hairline, View child) {
        if (!dividers || indexOfChild(child) == 0) {
            return;
        }
        hairline.setColor(palette.border);
        Ui.hairline(canvas, padH, getWidth() - padH, 0, hairline);
    }
}
