package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

/** 分组标题：左侧小号大写字距标签，右侧一行灰色提示。 */
public class SectionHeaderView extends View implements Themed {

    private final Context context;
    private Palette palette;
    private final String label;
    private String hint;
    private final Paint labelPaint;
    private final Paint hintPaint;
    private final Paint.FontMetrics fm;

    public SectionHeaderView(Context context, Palette palette, String label, String hint) {
        super(context);
        this.context = context;
        this.palette = palette;
        this.label = label;
        this.hint = hint;
        labelPaint = Ui.textPaint(context, 11.5f, palette.mutedFg, Ui.tf(Ui.W_SEMI), 0.09f);
        hintPaint = Ui.textPaint(context, 11.5f, palette.mutedFg, Ui.tf(Ui.W_REGULAR), 0f);
        fm = labelPaint.getFontMetrics();
        setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setHint(String text) {
        hint = text;
        invalidate();
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        labelPaint.setColor(p.mutedFg);
        hintPaint.setColor(p.mutedFg);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = Ui.dpi(context, 38);
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float centerY = Ui.dp(context, 21);
        canvas.drawText(label, Ui.dp(context, 4), centerY - (fm.ascent + fm.descent) / 2f, labelPaint);
        if (hint != null && hint.length() > 0) {
            float hw = hintPaint.measureText(hint);
            float x = w - Ui.dp(context, 4) - hw;
            float c2 = centerY + Ui.dp(context, 0.5f);
            Paint.FontMetrics hfm = hintPaint.getFontMetrics();
            canvas.drawText(hint, x, c2 - (hfm.ascent + hfm.descent) / 2f, hintPaint);
        }
    }
}
