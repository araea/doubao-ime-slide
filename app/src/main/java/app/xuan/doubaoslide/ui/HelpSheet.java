package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.xuan.doubaoslide.R;

/**
 * 帮助面板：从底部滑出的半屏说明。主界面只留必要的线索，怎么用、没反应怎么办、有哪些边界，
 * 点「?」一次看全。
 */
public class HelpSheet extends FrameLayout implements Themed {

    public interface Links {
        void onOpenRepo();
        void onOpenDocs();
        void onOpenVerification();
    }

    private final Context context;
    private Palette palette;
    private final View scrim;
    private final LinearLayout panel;
    private final ScrollView scroll;
    private final LinearLayout content;
    private final IconButton close;
    private final View handle;
    private final LinearLayout header;
    private final TextView title;
    private final TextView linkRepo, linkDocs, linkVerify;
    private final TextView sectionUse, sectionFix, sectionTips;
    private final java.util.List<TextView> bodyViews = new java.util.ArrayList<TextView>();
    private final java.util.List<TextView> sectionViews = new java.util.ArrayList<TextView>();
    private final java.util.List<TextView> linkViews = new java.util.ArrayList<TextView>();
    private boolean open;
    private float sheetHeight;
    private float dragStart;
    private boolean dragging;

    public HelpSheet(Context context, Palette palette, Links links) {
        super(context);
        this.context = context;
        this.palette = palette;
        setVisibility(GONE);
        setClickable(true);

        scrim = new View(context);
        scrim.setBackgroundColor(palette.scrim);
        scrim.setAlpha(0f);
        addView(scrim, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        scrim.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });

        panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setElevation(Ui.dp(context, 16));
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        addView(panel, plp);

        // 拖拽手柄
        FrameLayout handleWrap = new FrameLayout(context);
        handle = new View(context);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(Ui.dpi(context, 38), Ui.dpi(context, 4),
                Gravity.CENTER_HORIZONTAL);
        hlp.topMargin = Ui.dpi(context, 10);
        hlp.bottomMargin = Ui.dpi(context, 6);
        handleWrap.addView(handle, hlp);
        panel.addView(handleWrap, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, Ui.dpi(context, 20)));

        header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(Ui.dpi(context, 20), 0, Ui.dpi(context, 14), Ui.dpi(context, 6));

        title = new TextView(context);
        title.setText("帮助");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        title.setTypeface(Ui.tf(Ui.W_SEMI));
        title.setLetterSpacing(-0.015f);
        title.setIncludeFontPadding(false);
        header.addView(title, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        close = new IconButton(context, palette, R.drawable.ic_close, "关闭帮助", 34f, false);
        close.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                hide();
            }
        });
        header.addView(close, new LinearLayout.LayoutParams(Ui.dpi(context, 34), Ui.dpi(context, 34)));
        panel.addView(header, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(Ui.dpi(context, 20), 0, Ui.dpi(context, 20), Ui.dpi(context, 20));
        scroll.addView(content, new ScrollView.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        panel.addView(scroll, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, 0, 1f));

        sectionUse = section("怎么用");
        content.addView(sectionUse);
        addBody("轻点字母：照常输入。\n按住字母向下滑：触发快捷键 —— C 复制、V 粘贴、X 剪切、A 全选、Z 撤销。\n上滑：照旧输入符号；横滑、双指输入也不受影响。\n长按约 0.3 秒：弹出豆包自带浮层（大写 / 字符 / 小写），此时继续向下滑仍可触发快捷键。\n只在 26 键字母面（拼音 / 英文）生效；数字、符号、表情面完全原生。");

        sectionFix = section("没反应？");
        content.addView(sectionFix);
        addBody("1. 在 LSPosed 里启用本模块，作用域只勾选「豆包输入法」，然后重启输入法或手机。\n2. 回到本页看顶部状态；展开「诊断」能看到钩子、动作通道与最近一次快捷键结果。\n3. 顶部显示「钩子未挂载」：豆包输入法升级改了触摸接口，等模块更新。\n4. 顶部显示「动作通道未就绪」：重启输入法；仍不行就重启手机。\n5. 需要进一步排查时，点「诊断 → 复制诊断」把报告发给开发者。");

        sectionTips = section("小提示");
        content.addView(sectionTips);
        addBody("· 12–60px 的滑动是死区：不打字也不触发，避免手抖把点按误判成下滑。\n· 两根手指同时落键时不触发快捷键，只按原生方式输入。\n· 撤销取决于目标应用是否响应输入法的撤销通道；部分编辑器（如小米笔记）不会回滚。\n· 设置改完下一次按键即生效，无需重启输入法；重装 APK 后需要重启输入法。\n· 升级豆包输入法后如果手势失效，先看本页顶部状态，再决定是否更新模块。");

        LinearLayout linksRow = new LinearLayout(context);
        linksRow.setOrientation(LinearLayout.HORIZONTAL);
        linksRow.setPadding(0, Ui.dpi(context, 14), 0, 0);
        linkRepo = link("GitHub ↗");
        linkDocs = link("完整文档 ↗");
        linkVerify = link("验收记录 ↗");
        linkRepo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.tick(v);
                if (links != null) links.onOpenRepo();
            }
        });
        linkDocs.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.tick(v);
                if (links != null) links.onOpenDocs();
            }
        });
        linkVerify.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.tick(v);
                if (links != null) links.onOpenVerification();
            }
        });
        linksRow.addView(linkRepo);
        linksRow.addView(spacer(Ui.dpi(context, 16)));
        linksRow.addView(linkDocs);
        linksRow.addView(spacer(Ui.dpi(context, 16)));
        linksRow.addView(linkVerify);
        content.addView(linksRow);

        // 头部拖动关闭
        OnTouchListener drag = new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dragStart = e.getRawY();
                        dragging = true;
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        if (!dragging) return true;
                        float dy = Math.max(0f, e.getRawY() - dragStart);
                        panel.setTranslationY(dy);
                        scrim.setAlpha(Math.max(0f, 1f - dy / Math.max(1f, sheetHeight)) * 0.85f);
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        dragging = false;
                        float dy = panel.getTranslationY();
                        if (dy > Ui.dp(context, 72)) {
                            hide();
                        } else {
                            if (Ui.animationsEnabled()) {
                                panel.animate().translationY(0).setDuration(220)
                                        .setInterpolator(Ui.EASE_OUT).start();
                                scrim.animate().alpha(0.85f).setDuration(220).start();
                            } else {
                                panel.setTranslationY(0);
                                scrim.setAlpha(0.85f);
                            }
                        }
                        return true;
                    }
                    default:
                        return false;
                }
            }
        };
        handleWrap.setOnTouchListener(drag);
        header.setOnTouchListener(drag);
        // 轻点标题栏空白不关闭；只有拖动才关闭
        header.setClickable(true);

        applyPalette();
    }

    private View spacer(int w) {
        View v = new View(context);
        v.setLayoutParams(new LinearLayout.LayoutParams(w, 1));
        return v;
    }

    private TextView section(String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setLetterSpacing(0.09f);
        tv.setTypeface(Ui.tf(Ui.W_SEMI));
        tv.setIncludeFontPadding(false);
        tv.setPadding(0, Ui.dpi(context, 20), 0, Ui.dpi(context, 6));
        sectionViews.add(tv);
        return tv;
    }

    private void addBody(String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Ui.tf(Ui.W_REGULAR));
        tv.setLineSpacing(Ui.dp(context, 4.5f), 1f);
        tv.setIncludeFontPadding(false);
        tv.setPadding(0, Ui.dpi(context, 2), 0, 0);
        bodyViews.add(tv);
        content.addView(tv, new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    private TextView link(String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTypeface(Ui.tf(Ui.W_MEDIUM));
        tv.setIncludeFontPadding(false);
        tv.setPadding(0, Ui.dpi(context, 8), 0, Ui.dpi(context, 8));
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setContentDescription(text.replace("↗", "，在浏览器打开"));
        linkViews.add(tv);
        return tv;
    }

    private void applyPalette() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(palette.card);
        float r = Ui.dp(context, 24);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        bg.setStroke(Math.max(1, Ui.dpi(context, 0.75f)), palette.border);
        panel.setBackground(bg);

        GradientDrawable hb = new GradientDrawable();
        hb.setColor(Palette.alpha(palette.mutedFg, 130));
        hb.setCornerRadius(Ui.dp(context, 2));
        handle.setBackground(hb);

        title.setTextColor(palette.fg);
        for (TextView tv : sectionViews) tv.setTextColor(palette.mutedFg);
        for (TextView tv : bodyViews) tv.setTextColor(palette.fg);
        for (TextView tv : linkViews) tv.setTextColor(palette.primary);
    }

    @Override
    public void setPalette(Palette p) {
        palette = p;
        applyPalette();
        close.setPalette(p);
        invalidate();
    }

    public boolean isOpen() {
        return open;
    }

    public void show() {
        if (open) return;
        open = true;
        setVisibility(VISIBLE);
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int maxH = Math.round(screenH * 0.86f);
        int contentH = 0;
        int width = getResources().getDisplayMetrics().widthPixels;
        content.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        contentH = content.getMeasuredHeight() + Ui.dpi(context, 20 + 54 + 20);
        int desired = Math.min(maxH, Math.max(contentH, Ui.dpi(context, 320)));
        sheetHeight = desired;
        panel.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, desired, Gravity.BOTTOM));
        panel.requestLayout();
        scroll.scrollTo(0, 0);
        if (Ui.animationsEnabled()) {
            scrim.setAlpha(0f);
            panel.setTranslationY(desired);
            scrim.animate().alpha(0.85f).setDuration(280).start();
            panel.animate().translationY(0f).setDuration(340)
                    .setInterpolator(Ui.EASE_OUT).start();
        } else {
            scrim.setAlpha(0.85f);
            panel.setTranslationY(0f);
        }
        announceForAccessibility("帮助");
    }

    public void hide() {
        if (!open) return;
        open = false;
        animate().cancel();
        if (Ui.animationsEnabled()) {
            panel.animate().translationY(sheetHeight).setDuration(240)
                    .setInterpolator(Ui.EASE)
                    .start();
            scrim.animate().alpha(0f).setDuration(220)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            setVisibility(GONE);
                        }
                    }).start();
        } else {
            setVisibility(GONE);
        }
    }

    /** 返回键：打开时收起面板并消费返回事件。 */
    public boolean onBack() {
        if (!open) return false;
        hide();
        return true;
    }
}
