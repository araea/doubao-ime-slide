package app.xuan.doubaoslide.ui;

import app.xuan.doubaoslide.R;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 顶部栏：品牌标 + 标题 + 帮助按钮。 */
public class HeaderView extends LinearLayout implements Themed {

    private Palette palette;
    private final BrandMark mark;
    private final TextView title;
    private final IconButton help;

    public HeaderView(Context context, Palette palette, View.OnClickListener onHelp) {
        super(context);
        this.palette = palette;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int padH = Ui.dpi(context, 16);
        setPadding(padH, 0, padH, 0);
        setMinimumHeight(Ui.dpi(context, 54));
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        mark = new BrandMark(context, palette);
        addView(mark, new LinearLayout.LayoutParams(Ui.dpi(context, 30), Ui.dpi(context, 30)));

        title = new TextView(context);
        title.setText("下滑快捷键");
        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 17f);
        title.setTypeface(Ui.tf(Ui.W_SEMI));
        title.setLetterSpacing(-0.02f);
        title.setTextColor(palette.fg);
        title.setIncludeFontPadding(false);
        LayoutParams tp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        tp.leftMargin = Ui.dpi(context, 10);
        addView(title, tp);

        View spacer = new View(context);
        addView(spacer, new LayoutParams(0, 1, 1f));

        help = new IconButton(context, palette, R.drawable.ic_help, "打开使用帮助");
        help.setOnClickListener(onHelp);
        addView(help, new LayoutParams(Ui.dpi(context, 38), Ui.dpi(context, 38)));
    }

    @Override
    public void setPalette(Palette p) {
        this.palette = p;
        mark.setPalette(p);
        title.setTextColor(p.fg);
        help.setPalette(p);
        invalidate();
    }

    /** 30dp 品牌标：墨色圆角方块里一根向下箭头，右下角一颗赭石点。 */
    static final class BrandMark extends View implements Themed {
        private Palette palette;
        private final Drawable icon;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

        BrandMark(Context context, Palette palette) {
            super(context);
            this.palette = palette;
            this.icon = Ui.icon(context, R.drawable.ic_logo, palette.bg);
            setContentDescription("下滑快捷键标志");
        }

        @Override
        public void setPalette(Palette p) {
            palette = p;
            if (icon != null) icon.setTint(p.bg);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            float r = Ui.dp(getContext(), 9.5f);
            fill.setColor(palette.fg);
            Ui.roundRect(canvas, 0, 0, w, h, r, fill);
            if (icon != null) {
                int s = Math.round(w * 0.62f);
                Ui.drawIconCenter(canvas, icon, w / 2f, h / 2f - h * 0.02f, s);
            }
            fill.setColor(palette.primary);
            float dr = Math.max(Ui.dp(getContext(), 1.9f), w * 0.07f);
            canvas.drawCircle(w - dr * 1.55f, h - dr * 1.55f, dr, fill);
        }
    }
}
