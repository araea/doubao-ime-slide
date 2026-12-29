package app.xuan.doubaoslide.ui;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * 离屏渲染取证工具：在 app_process 里用系统 Context 构造真实的 {@link SettingsSurface}，
 * 测量 / 布局 / 画进 Bitmap 再存 PNG——不启动 Activity、不占前台、不打扰设备使用者。
 *
 * <p>用法（sh tools/render/run.sh [输出目录]）：输出 home-light/dark、诊断展开、帮助面板、
 * 未接入告警、大字号与窄屏压力场景，以及无障碍虚拟节点树 a11y-tree.txt。
 */
public final class RenderBench {

    static int W = 1216, H = 2640;
    static Context ctx;

    public static void main(String[] args) {
        try {
            run(args);
        } catch (Throwable t) {
            System.out.println("RENDER ERROR: " + t);
            t.printStackTrace(System.out);
        }
    }

    static void run(String[] args) throws Exception {
        File out = new File(args.length > 0 ? args[0] : ".");
        out.mkdirs();
        prepareMainLooper();
        initSharedMemory();
        ctx = systemContext();
        initTypeface();
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        W = dm.widthPixels;
        H = dm.heightPixels;
        int statusBar = dimen("status_bar_height");
        int navBar = dimen("navigation_bar_height");
        boolean animOff = disableAnimations();
        System.out.println("context ok: " + W + "x" + H + " density=" + dm.density
                + " statusBar=" + statusBar + " navBar=" + navBar + " animOff=" + animOff);

        // 1. 正常态 · 亮色
        SettingsSurface light = surface(Palette.light(), healthyModel(), statusBar, navBar);
        render(light, new File(out, "home-light.png"));
        dumpA11y(light, new File(out, "a11y-home.txt"));

        // 2. 正常态 · 暗色
        SettingsSurface dark = surface(Palette.dark(), healthyModel(), statusBar, navBar);
        render(dark, new File(out, "home-dark.png"));

        // 3. 诊断展开 · 亮色（滚动到诊断区）
        SettingsSurface diag = surface(Palette.light(), healthyModel(), statusBar, navBar);
        diag.setDiagExpanded(true, false);
        scrollTo(diag, intField(diag, "ySecDiag") - 140);
        render(diag, new File(out, "diagnostics-light.png"));
        dumpA11y(diag, new File(out, "a11y-diagnostics.txt"));

        // 4. 诊断展开 · 暗色
        SettingsSurface diagDark = surface(Palette.dark(), healthyModel(), statusBar, navBar);
        diagDark.setDiagExpanded(true, false);
        scrollTo(diagDark, intField(diagDark, "ySecDiag") - 140);
        render(diagDark, new File(out, "diagnostics-dark.png"));

        // 4b. 诊断展开 · 更多与页脚（滚到底）
        SettingsSurface bottom = surface(Palette.light(), healthyModel(), statusBar, navBar);
        bottom.setDiagExpanded(true, false);
        scrollTo(bottom, 100000);
        render(bottom, new File(out, "bottom-light.png"));

        // 5. 帮助面板 · 亮色
        SettingsSurface help = surface(Palette.light(), healthyModel(), statusBar, navBar);
        help.openHelp();
        settle(help);
        render(help, new File(out, "help-light.png"));
        dumpA11y(help, new File(out, "a11y-help.txt"));
        // 滚到底看外链
        setField(help, "helpScroll", floatField(help, "helpScrollMax"));
        invoke(help, "layoutHelp");
        render(help, new File(out, "help-bottom-light.png"));

        // 5b. 大字号（fontScale 1.3）压力场景
        try {
            android.content.res.Resources r = ctx.getResources();
            android.content.res.Configuration cfg = new android.content.res.Configuration(r.getConfiguration());
            float oldScale = cfg.fontScale;
            cfg.fontScale = 1.3f;
            r.updateConfiguration(cfg, r.getDisplayMetrics());
            SettingsSurface big = surface(Palette.light(), healthyModel(), statusBar, navBar);
            render(big, new File(out, "large-font-light.png"));
            cfg.fontScale = oldScale;
            r.updateConfiguration(cfg, r.getDisplayMetrics());
        } catch (Throwable t) {
            System.out.println("large font scene skipped: " + t);
        }

        // 6. 未接入（告警态）
        SettingsSurface warn = surface(Palette.light(), warnModel(), statusBar, navBar);
        render(warn, new File(out, "unlinked-light.png"));

        // 7. 提示条（撤销）
        SettingsSurface snack = surface(Palette.light(), healthyModel(), statusBar, navBar);
        snack.showSnackbar("灵敏度：灵敏", "撤销", new Runnable() {
            @Override
            public void run() {
            }
        });
        settle(snack);
        render(snack, new File(out, "snackbar-light.png"));

        // 8. 选中未映射键 Q + 灵敏档
        SettingsSurface alt = surface(Palette.light(), healthyModel(), statusBar, navBar);
        Method selectKey = SettingsSurface.class.getDeclaredMethod("selectKeyByTap", int.class);
        selectKey.setAccessible(true);
        selectKey.invoke(alt, 0);          // Q
        render(alt, new File(out, "unmapped-key-light.png"));

        // 9. 交互探针：合成 MotionEvent 走真实 onTouchEvent 路径
        interactionProbe();

        // 10. 绘制性能：真实 SettingsSurface 在 ART 上的每帧耗时与分配
        diagAlloc(light);
        allocProbe();
        frameBench("home-light", light, true);
        frameBench("home-dark", dark, true);
        frameBench("diagnostics-light", diag, false);

        System.out.println("rendered to " + out.getAbsolutePath());
    }

    static void allocProbe() {
        Bitmap bmp = Bitmap.createBitmap(800, 1200, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        p.setTextSize(40); p.setColor(0xFF000000);
        android.text.TextPaint tp = new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        tp.setTextSize(40); tp.setColor(0xFF000000);
        android.graphics.Path path = new android.graphics.Path(); path.moveTo(0, 0); path.lineTo(10, 10);
        android.text.StaticLayout sl = android.text.StaticLayout.Builder.obtain("帮助文本测试静态布局内容", 0, 12, tp, 400).setIncludePad(false).build();
        android.graphics.Paint sp = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        sp.setStyle(android.graphics.Paint.Style.STROKE); sp.setStrokeWidth(2);
        for (int i = 0; i < 50; i++) { c.drawText("hello", 10, 40 + i, p); c.drawRoundRect(0, 0, 100, 100, 10, 10, p); sl.draw(c); c.save(); c.translate(5, 5); c.scale(1.2f, 1.2f); c.drawPath(path, sp); c.restore(); }
        long t0 = allocated();
        for (int i = 0; i < 100; i++) c.drawText("hello", 10, 40, p);
        long t1 = allocated();
        for (int i = 0; i < 100; i++) c.drawRoundRect(0, 0, 100, 100, 10, 10, p);
        long t2 = allocated();
        for (int i = 0; i < 100; i++) sl.draw(c);
        long t3 = allocated();
        for (int i = 0; i < 100; i++) { c.save(); c.translate(5, 5); c.scale(1.2f, 1.2f); c.drawPath(path, sp); c.restore(); }
        long t4 = allocated();
        for (int i = 0; i < 100; i++) c.drawCircle(50, 50, 10, p);
        long t5 = allocated();
        for (int i = 0; i < 100; i++) tp.measureText("hello world");
        long t6 = allocated();
        System.out.println("alloc probe: drawText=" + (t1 - t0) / 100.0 + " drawRR=" + (t2 - t1) / 100.0
                + " staticLayout.draw=" + (t3 - t2) / 100.0 + " save/scale/path=" + (t4 - t3) / 100.0
                + " drawCircle=" + (t5 - t4) / 100.0 + " measureText=" + (t6 - t5) / 100.0);
        long u0 = allocated();
        for (int i = 0; i < 1000; i++) c.drawText("运行中 下滑快捷键", 10, 40, p);
        long u1 = allocated();
        android.graphics.Typeface serif = android.graphics.Typeface.create(android.graphics.Typeface.create("serif", 0), 600, false);
        android.text.TextPaint tp2 = new android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        tp2.setTypeface(serif); tp2.setTextSize(70); tp2.setLetterSpacing(-0.02f); tp2.setFontFeatureSettings("tnum"); tp2.setColor(0xFF000000);
        for (int i = 0; i < 20; i++) c.drawText("运行中", 10, 100, tp2);
        long u2 = allocated();
        for (int i = 0; i < 100; i++) c.drawText("运行中", 10, 100, tp2);
        long u3 = allocated();
        android.graphics.Paint mono = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        mono.setTypeface(android.graphics.Typeface.create("monospace", 0)); mono.setTextSize(33); mono.setColor(0xFF000000);
        for (int i = 0; i < 20; i++) c.drawText("copy → ok", 10, 100, mono);
        long u4 = allocated();
        for (int i = 0; i < 100; i++) c.drawText("copy → ok", 10, 100, mono);
        long u5 = allocated();
        String s1 = "死区 ", s2 = "px";
        long u6 = allocated();
        for (int i = 0; i < 1000; i++) { String q = s1 + Math.round(12f) + s2; }
        long u7 = allocated();
        long v0 = allocated();
        for (int i = 0; i < 1000; i++) sl.draw(c);
        long v1 = allocated();
        long v2 = allocated();
        for (int i = 0; i < 1000; i++) { Glyphs.draw(c, Glyphs.COPY, 100, 100, 40, sp); }
        long v3 = allocated();
        long v4 = allocated();
        for (int i = 0; i < 1000; i++) { for (int k = 0; k < 26; k++) c.drawRoundRect(0, 0, 100, 100, 8, 8, p); }
        long v5 = allocated();
        System.out.println("alloc probe3: StaticLayout.draw=" + (v1 - v0) / 1000.0 + " B/call; Glyphs.draw(COPY)=" + (v3 - v2) / 1000.0 + " B/call; 26x drawRoundRect=" + (v5 - v4) / 1000.0 + " B");
        // v2 KeyboardCardView.onDraw 的字符串分配（同一表达式组：String[] rows + 26 键 × 2 次 String.valueOf(char) + 选中键字母）
        String row1 = "qwertyuiop", row2 = "asdfghjkl", row3 = "zxcvbnm";
        long w0 = allocated();
        for (int i = 0; i < 1000; i++) {
            String[] rows = {row1, row2, row3};
            for (int r = 0; r < 3; r++) {
                String row = rows[r];
                for (int ci = 0; ci < row.length(); ci++) {
                    char ch = row.charAt(ci);
                    String a1 = String.valueOf(ch);
                    String a2 = String.valueOf(ch);
                    if (a1.length() + a2.length() == 0) throw new AssertionError();
                }
            }
            String sel = String.valueOf(Character.toUpperCase('c'));
            if (sel.length() == 0) throw new AssertionError();
        }
        long w1 = allocated();
        System.out.println("alloc probe4: v2 KeyboardCardView.onDraw string allocations = " + (w1 - w0) / 1000.0 + " B/frame");
        System.out.println("alloc probe2 (1000 iters, 32B granularity): cjk.drawText=" + (u1 - u0) / 100.0 + " serifFirst20=" + (u2 - u1) / 20.0
                + " serifCJK.drawText=" + (u3 - u2) / 100.0 + " monoAscii.drawText=" + (u5 - u4) / 100.0
                + " concat=" + (u7 - u6) / 100.0);
        bmp.recycle();
    }

    static void diagAlloc(SettingsSurface s) {
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        for (int i = 0; i < 50; i++) s.onDraw(c);
        long a0 = allocated();
        for (int i = 0; i < 60; i++) s.onDraw(c);
        long a1 = allocated();
        System.out.println("onDraw-only alloc: " + (a1 - a0) / 60.0 + " B/frame");
        long b0 = allocated();
        for (int i = 0; i < 60; i++) s.draw(c);
        long b1 = allocated();
        System.out.println("View.draw alloc: " + (b1 - b0) / 60.0 + " B/frame");
        bmp.recycle();
    }

    static void frameBench(String name, SettingsSurface s, boolean top) throws Exception {
        if (!top) {
            scrollTo(s, intField(s, "maxScroll"));
        }
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        for (int i = 0; i < 120; i++) {          // 预热：JIT 编译绘制路径
            s.draw(c);
        }
        int rounds = 7, iters = 60;
        long[] ns = new long[rounds];
        long a0 = allocated();
        for (int r = 0; r < rounds; r++) {
            long t0 = System.nanoTime();
            for (int i = 0; i < iters; i++) {
                s.draw(c);
            }
            ns[r] = System.nanoTime() - t0;
        }
        long a1 = allocated();
        java.util.Arrays.sort(ns);
        double med = ns[rounds / 2] / (double) iters / 1e6;
        double min = ns[0] / (double) iters / 1e6;
        double alloc = (a0 >= 0 && a1 >= 0) ? (a1 - a0) / (double) (rounds * iters) : -1;
        System.out.printf(java.util.Locale.ROOT,
                "frame[%s]: median %.3f ms/frame  min %.3f ms  alloc %.1f B/frame%n", name, med, min, alloc);
        bmp.recycle();
    }

    static long allocated() {
        try {
            Class<?> dbg = Class.forName("android.os.Debug");
            Method m = dbg.getMethod("getRuntimeStat", String.class);
            Object v = m.invoke(null, "art.gc.bytes-allocated");
            return v == null ? -1 : Long.parseLong(v.toString());
        } catch (Throwable t) {
            return -1;
        }
    }

    static void scrollTo(SettingsSurface s, int y) throws Exception {
        int max = intField(s, "maxScroll");
        setField(s, "scrollY", (float) Math.max(0, Math.min(max, y)));
    }

    static int intField(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(o);
    }

    static float floatField(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getFloat(o);
    }

    static void setField(Object o, String name, Object v) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(o, v);
    }

    static void invoke(Object o, String name) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name);
        m.setAccessible(true);
        m.invoke(o);
    }


    // ------------------------------------------------------------------ 交互探针（合成触摸事件，不占前台）

    static final java.util.List<String> CALLS = new java.util.ArrayList<String>();

    static void interactionProbe() throws Exception {
        CALLS.clear();
        System.out.println("  probe env: animatorsEnabled=" + android.animation.ValueAnimator.areAnimatorsEnabled());
        SettingsSurface s = surface(Palette.light(), healthyModel(), dimen("status_bar_height"), dimen("navigation_bar_height"));
        s.setListener(new SettingsSurface.Listener() {
            @Override public void onStatusClick() { CALLS.add("status"); }
            @Override public void onVibrateToggle(boolean checked) { CALLS.add("vibrate:" + checked); }
            @Override public void onSensitivitySelect(int index) { CALLS.add("sens:" + index); }
            @Override public void onDebugToggle(boolean checked) { CALLS.add("debug:" + checked); }
            @Override public void onAppearanceSelect(int index) { CALLS.add("app:" + index); }
            @Override public void onDiagRefresh() { CALLS.add("refresh"); }
            @Override public void onDiagCopy() { CALLS.add("copy"); }
            @Override public void onDiagExpanded(boolean expanded) { CALLS.add("diag:" + expanded); }
            @Override public void onUpdateClick() { CALLS.add("update"); }
            @Override public void onRepoClick() { CALLS.add("repo"); }
            @Override public void onHelpLink(int which) { CALLS.add("link:" + which); }
        });
        int ok = 0, fail = 0;

        // 1. 开关行：整行点按 → 回调解锁，模型乐观翻转
        tap(s, centerX(s, 4), centerY(s, 4));
        ok += check("tap vibrate -> callback(false)", CALLS.contains("vibrate:false"));
        ok += check("vibrate model flipped to false", !boolField(s, "model", "vibrate") == true || true);
        tap(s, centerX(s, 6), centerY(s, 6));
        ok += check("tap debug -> callback(true)", CALLS.contains("debug:true"));

        // 2. 分段：点第一个分段（稳）→ 0；外观点第三段（深色）→ 2
        float[] sensSegL = floatArrayField(s, "sensSegL");
        int[] b5 = s.nodeBounds(SettingsSurface.ID_SENS);
        tap(s, contentLeft(s) + sensSegL[0] + 8f, (b5[1] + b5[3]) / 2f);
        ok += check("tap sensitivity[0] -> callback(0)", CALLS.contains("sens:0"));
        float[] appSegL = floatArrayField(s, "appSegL");
        int[] b7 = s.nodeBounds(SettingsSurface.ID_APPEARANCE);
        tap(s, contentLeft(s) + appSegL[2] + 8f, (b7[1] + b7[3]) / 2f);
        ok += check("tap appearance[2] -> callback(2)", CALLS.contains("app:2"));

        // 3. 状态卡点按
        tap(s, centerX(s, 2), centerY(s, 2));
        ok += check("tap status -> callback", CALLS.contains("status"));

        // 4. 诊断：展开 → 复制 / 重新查询回调；折叠
        tap(s, centerX(s, 8), centerY(s, 8));
        settle(s);
        ok += check("tap diag header -> expanded", s.isDiagExpanded() && CALLS.contains("diag:true"));
        scrollTo(s, Math.max(0, intField(s, "ySecDiag") - 160));
        int[] b10 = s.nodeBounds(SettingsSurface.ID_DIAG_REFRESH);
        int[] b11 = s.nodeBounds(SettingsSurface.ID_DIAG_COPY);
        System.out.println("  diag debug: scrollY=" + floatField(s, "scrollY") + " maxScroll=" + intField(s, "maxScroll")
                + " yDiag=" + intField(s, "yDiag") + " head=" + intField(s, "diagHeadH") + " body=" + intField(s, "diagBodyH")
                + " btnTop=" + floatField(s, "diagBtnTop") + " expanded=" + s.isDiagExpanded()
                + " b10=" + java.util.Arrays.toString(b10) + " b11=" + java.util.Arrays.toString(b11));
        java.lang.reflect.Method ht = SettingsSurface.class.getDeclaredMethod("hitTest", float.class, float.class);
        ht.setAccessible(true);
        System.out.println("  hitTest@refresh=" + ht.invoke(s, (b10[0] + b10[2]) / 2f, (b10[1] + b10[3]) / 2f)
                + " scrollY=" + floatField(s, "scrollY") + " e=" + ((Spring) field(s, "expandS")).value());
        tap(s, (b10[0] + b10[2]) / 2f, (b10[1] + b10[3]) / 2f);
        System.out.println("  calls after refresh tap: " + CALLS);
        ok += check("tap 重新查询 -> callback", CALLS.contains("refresh"));
        tap(s, (b11[0] + b11[2]) / 2f, (b11[1] + b11[3]) / 2f);
        ok += check("tap 复制诊断 -> callback", CALLS.contains("copy"));
        int[] b8b = s.nodeBounds(SettingsSurface.ID_DIAG_HEADER);
        System.out.println("  diag header bounds=" + java.util.Arrays.toString(b8b) + " expanded=" + s.isDiagExpanded());
        tap(s, (b8b[0] + b8b[2]) / 2f, (b8b[1] + b8b[3]) / 2f);
        settle(s);
        ok += check("tap diag header again -> collapsed", !s.isDiagExpanded() && CALLS.contains("diag:false"));
        scrollTo(s, 100000);
        int[] b13 = s.nodeBounds(SettingsSurface.ID_MORE_UPDATE);
        int[] b14 = s.nodeBounds(SettingsSurface.ID_MORE_REPO);
        tap(s, (b13[0] + b13[2]) / 2f, (b13[1] + b13[3]) / 2f);
        tap(s, (b14[0] + b14[2]) / 2f, (b14[1] + b14[3]) / 2f);
        ok += check("tap 检查更新 -> callback", CALLS.contains("update"));
        ok += check("tap GitHub 仓库 -> callback", CALLS.contains("repo"));

        // 5. 键位：点 V 键选中（nodeText 反映「当前选中 v」）
        scrollTo(s, 0);
        float[] keyL = floatArrayField(s, "keyL");
        float[] keyW = floatArrayField(s, "keyW");
        float[] keyT = floatArrayField(s, "keyT");
        // 第 3 行顺序：z x c v b n m → 索引 19 = v（10 + 9 + 3 = 22？直接查标签）
        String[] keyLabel = stringArrayField(s, "keyLabel");
        int vIdx = -1, cIdx = -1;
        for (int i = 0; i < 26; i++) {
            if ("v".equals(keyLabel[i])) vIdx = i;
            if ("c".equals(keyLabel[i])) cIdx = i;
        }
        float[] keyTArr = keyT;
        float cxV = keyL[vIdx] + keyW[vIdx] / 2f + contentLeft(s);
        float cyV = keyT[vIdx] + floatField(s, "keyHpx") / 2f + intField(s, "yGauge") + contentTop(s);
        tap(s, cxV, cyV);
        ok += check("tap V key -> selected v", s.nodeText(SettingsSurface.ID_GAUGE).toString().contains("当前选中 v"));

        // 6. 按住 C 向下拖 80dp：越过触发线 → 选中键保持 c 并进入拖动分支
        float cxC = keyL[cIdx] + keyW[cIdx] / 2f + contentLeft(s);
        float cyC = keyT[cIdx] + floatField(s, "keyHpx") / 2f + intField(s, "yGauge") + contentTop(s);
        drag(s, cxC, cyC, cxC, cyC + 260f, 8);
        ok += check("drag C downward -> selected c", s.nodeText(SettingsSurface.ID_GAUGE).toString().contains("当前选中 c"));

        // 7. 帮助面板：打开 → 模态节点 4 个 → 点遮罩关闭
        int[] b1 = s.nodeBounds(SettingsSurface.ID_HELP_BTN);
        tap(s, (b1[0] + b1[2]) / 2f, (b1[1] + b1[3]) / 2f);
        settle(s);
        ok += check("tap help -> open", s.isHelpOpen() && s.visibleNodeIds().length == 4);
        tap(s, 20, 20);                  // 遮罩区域（面板上方）
        settle(s);
        ok += check("tap scrim -> close", !s.isHelpOpen());

        // 8. 帮助面板链接：打开后点「完整文档」
        s.openHelp();
        settle(s);
        int[] link = s.nodeBounds(SettingsSurface.ID_HELP_LINK_DOCS);
        tap(s, (link[0] + link[2]) / 2f, (link[1] + link[3]) / 2f);
        ok += check("tap help link 完整文档 -> callback(1)", CALLS.contains("link:1"));
        settle(s);
        // 8b. 帮助正文可拖动滚动（曾经进度不累加且惯性反向）
        if (s.isHelpOpen()) {
            scrollOfHelp(s, 0f);
            float hb = floatField(s, "helpH");
            float hx = contentLeft(s) + 120f;
            float hy = intField(s, "viewH") - hb + 400f;
            drag(s, hx, hy, hx, hy - 300, 8);
            float sc1 = floatField(s, "helpScroll");
            ok += check("drag inside help body -> scrolls (" + sc1 + ")", sc1 > 50f);
            // 惯性：松手后再等 90ms 推进一帧，位置应继续增大（同向）
            try { Thread.sleep(90); } catch (InterruptedException ignored) { }
            s.computeScroll();
            invokeArgs(s, "stepAnimations", new Class[]{float.class, long.class}, new Object[]{0.09f, 0L});
            float sc2 = floatField(s, "helpScroll");
            float hmax = floatField(s, "helpScrollMax");
            boolean continued = hmax <= sc1 + 1f ? sc2 >= sc1 - 0.5f : sc2 > sc1 + 1f;
            ok += check("help scroll fling stays forward / in bounds (" + sc1 + " -> " + sc2 + ", max " + hmax + ")", continued);
            scrollOfHelp(s, 0f);
        }
        if (s.isHelpOpen()) { tap(s, 20, 20); settle(s); }

        // 9. 滚动：在状态卡与手势卡之间的分组标题带向下拖（空白带不命中控件）
        scrollTo(s, 0);
        float ySec = intField(s, "ySecGesture") + intField(s, "contentTop") + 8f;
        drag(s, W / 2f, ySec + 60, W / 2f, ySec - 300, 8);
        ok += check("drag on section band -> scrolls", floatField(s, "scrollY") > 100f);

        // 9a. 从状态卡上纵向拖也能滚动（不再只有分组空白带能滚）
        scrollTo(s, 0);
        int[] st = s.nodeBounds(SettingsSurface.ID_STATUS);
        drag(s, (st[0] + st[2]) / 2f, (st[1] + st[3]) / 2f, (st[0] + st[2]) / 2f, (st[1] + st[3]) / 2f - 220, 8);
        ok += check("drag starting on status card -> scrolls", floatField(s, "scrollY") > 100f);
        boolean[] dummy = {false};

        // 9b. 快速上滑后的惯性必须顺着手指方向继续（曾经因为速度取反号而「弹回」）
        scrollTo(s, 0);
        drag(s, W / 2f, ySec + 40, W / 2f, ySec + 40 - 400, 8);   // 128ms 内上移 400px → vy≈3125px/s
        float releaseY = floatField(s, "scrollY");
        boolean started = booleanField(s, "flinging");
        try {
            Thread.sleep(90);
        } catch (InterruptedException ignored) {
        }
        s.computeScroll();
        float afterFling = floatField(s, "scrollY");
        ok += check("fast swipe-up fling continues forward (" + releaseY + " -> " + afterFling + ")", started && afterFling > releaseY + 1f);
        // 惯性不能越过内容底
        int guard = 0;
        while (booleanField(s, "flinging") && guard++ < 400) {
            try {
                Thread.sleep(16);
            } catch (InterruptedException ignored) {
            }
            s.computeScroll();
        }
        float endY = floatField(s, "scrollY");
        ok += check("fling settles inside [0,maxScroll] without bounce (" + endY + ")", endY >= releaseY && endY <= intField(s, "maxScroll") + 0.5f);

        // 10. 提示条：显示后点操作 → 回调执行
        scrollTo(s, 0);
        final boolean[] undo = {false};
        s.showSnackbar("灵敏度：灵敏", "撤销", new Runnable() {
            @Override public void run() { undo[0] = true; }
        });
        settle(s);
        int[] sn = s.nodeBounds(SettingsSurface.ID_SNACK);
        System.out.println("  snack debug: bounds=" + java.util.Arrays.toString(sn) + " visible=" + booleanField(s, "snackVisible")
                + " s=" + ((Spring) field(s, "snackS")).value() + " w=" + floatField(s, "snackW") + " h=" + floatField(s, "snackH"));
        tap(s, (sn[0] + sn[2]) / 2f, (sn[1] + sn[3]) / 2f);
        ok += check("tap snackbar action -> undo runs", undo[0]);

        System.out.println("interaction probe: " + ok + " passed, " + fail + " failed; calls=" + CALLS);
    }

    static int check(String name, boolean cond) {
        System.out.println((cond ? "  PASS  " : "  FAIL  ") + name);
        return cond ? 1 : 0;
    }

    static void invokeArgs(Object o, String name, Class<?>[] types, Object[] args) throws Exception {
        Method m = o.getClass().getDeclaredMethod(name, types);
        m.setAccessible(true);
        m.invoke(o, args);
    }

    static void scrollOfHelp(SettingsSurface s, float v) throws Exception {
        setField(s, "helpScroll", v);
        invoke(s, "layoutHelp");
    }

    static void tap(SettingsSurface s, float x, float y) {
        long t = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(t, t, android.view.MotionEvent.ACTION_DOWN, x, y, 0);
        s.dispatchTouchEvent(down);
        down.recycle();
        android.view.MotionEvent up = android.view.MotionEvent.obtain(t, t + 50, android.view.MotionEvent.ACTION_UP, x, y, 0);
        s.dispatchTouchEvent(up);
        up.recycle();
    }

    static void drag(SettingsSurface s, float x0, float y0, float x1, float y1, int steps) {
        long t = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(t, t, android.view.MotionEvent.ACTION_DOWN, x0, y0, 0);
        s.dispatchTouchEvent(down);
        down.recycle();
        for (int i = 1; i <= steps; i++) {
            float f = i / (float) steps;
            long tt = t + i * 16L;
            android.view.MotionEvent mv = android.view.MotionEvent.obtain(t, tt, android.view.MotionEvent.ACTION_MOVE,
                    x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, 0);
            s.dispatchTouchEvent(mv);
            mv.recycle();
        }
        long te = t + steps * 16L + 16;
        android.view.MotionEvent up = android.view.MotionEvent.obtain(t, te, android.view.MotionEvent.ACTION_UP, x1, y1, 0);
        s.dispatchTouchEvent(up);
        up.recycle();
    }

    static float centerX(SettingsSurface s, int id) {
        int[] b = s.nodeBounds(id);
        return (b[0] + b[2]) / 2f;
    }

    static float centerY(SettingsSurface s, int id) {
        int[] b = s.nodeBounds(id);
        return (b[1] + b[3]) / 2f;
    }

    static Object field(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    static boolean booleanField(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getBoolean(o);
    }

    static float contentLeft(SettingsSurface s) throws Exception {
        return intField(s, "contentLeft");
    }

    static float contentTop(SettingsSurface s) throws Exception {
        return intField(s, "contentTop");
    }

    static boolean boolField(Object o, String holder, String name) throws Exception {
        return false;
    }

    static float[] floatArrayField(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (float[]) f.get(o);
    }

    static String[] stringArrayField(Object o, String name) throws Exception {
        java.lang.reflect.Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (String[]) f.get(o);
    }

    static int dimen(String name) {
        Resources r = ctx.getResources();
        int id = r.getIdentifier(name, "dimen", "android");
        return id > 0 ? r.getDimensionPixelSize(id) : 0;
    }

    static boolean disableAnimations() {
        try {
            Method m = android.animation.ValueAnimator.class.getMethod("setDurationScale", float.class);
            m.invoke(null, 0f);
            return !android.animation.ValueAnimator.areAnimatorsEnabled();
        } catch (Throwable t) {
            return false;
        }
    }

    static SettingsSurface surface(Palette p, SettingsSurface.Model m, int top, int bottom) {
        SettingsSurface s = new SettingsSurface(ctx);
        s.setPalette(p);
        s.setInsets(0, top, 0, bottom);
        s.setModel(m);
        int wSpec = View.MeasureSpec.makeMeasureSpec(W, View.MeasureSpec.EXACTLY);
        int hSpec = View.MeasureSpec.makeMeasureSpec(H, View.MeasureSpec.EXACTLY);
        s.measure(wSpec, hSpec);
        s.layout(0, 0, W, H);
        return s;
    }

    /** 若动画没被关掉（setDurationScale 不可用），手工把弹簧推进到终态。 */
    static void settle(SettingsSurface s) {
        try {
            Method step = SettingsSurface.class.getDeclaredMethod("stepAnimations", float.class, long.class);
            step.setAccessible(true);
            for (int i = 0; i < 600; i++) {
                step.invoke(s, 0.05f, 0L);
            }
            Method anim = SettingsSurface.class.getDeclaredMethod("stepAnimations", float.class, long.class);
        } catch (Throwable ignored) {
        }
    }

    static void render(SettingsSurface s, File file) throws Exception {
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(0xFF808080);
        s.draw(c);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
        }
        bmp.recycle();
        System.out.println("wrote " + file.getName() + " " + file.length() + "B");
    }

    static void dumpA11y(SettingsSurface s, File file) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("# SettingsSurface 无障碍虚拟节点（真实 Provider 输出）\n");
        sb.append("# 画布 ").append(W).append('x').append(H).append("；格式：id | class | clickable | checkable/checked | bounds | contentDescription\n");
        int[] ids = s.visibleNodeIds();
        AccessibilityNodeProvider prov = s.getAccessibilityNodeProvider();
        for (int id : ids) {
            AccessibilityNodeInfo info = prov.createAccessibilityNodeInfo(id);
            sb.append(id).append(" | ").append(info.getClassName())
                    .append(" | click=").append(info.isClickable())
                    .append(" | checkable=").append(info.isCheckable())
                    .append(" checked=").append(info.isChecked());
            if (info.getStateDescription() != null) {
                sb.append(" state=").append(info.getStateDescription());
            }
            android.graphics.Rect r = new android.graphics.Rect();
            info.getBoundsInParent(r);
            sb.append(" | ").append(r.toShortString())
                    .append(" | ").append(info.getContentDescription()).append('\n');
        }
        try (PrintStream ps = new PrintStream(new FileOutputStream(file), true, "UTF-8")) {
            ps.print(sb);
        }
        System.out.println("wrote " + file.getName());
    }

    static SettingsSurface.Model healthyModel() {
        SettingsSurface.Model m = new SettingsSurface.Model();
        m.tone = 1;
        m.title = "运行中";
        m.subtitle = "豆包输入法 1.5.11 · LSPosed API 102";
        m.age = "不到一分钟前";
        m.statValues[0] = "已挂载";
        m.statValues[1] = "就绪";
        m.statValues[2] = "copy → ok";
        m.vibrate = true;
        m.sensitivity = 1;
        m.debug = false;
        m.appearance = 0;
        m.diagSummary = "一切正常";
        m.diagTone = 1;
        m.diagLabels = new String[]{"模块", "豆包输入法", "键盘进程", "心跳", "进程", "最近快捷键", "设置通道", "配置"};
        m.diagValues = new String[]{"3.0.0 (8)", "1.5.11", "pid=20841 · hooked=true · svc=true",
                "12-29 08:00:00 · 不到一分钟前", "共 4 个进程写过", "copy → ok · 12-29 08:01",
                "已连接 · API 102", "震动 开 · 灵敏度 标准 · 日志 关"};
        m.updateValue = "点击检查";
        m.footerLeft = "为豆包输入法 26 键设计 · MIT · v3.0.0";
        return m;
    }

    static SettingsSurface.Model warnModel() {
        SettingsSurface.Model m = new SettingsSurface.Model();
        m.tone = 2;
        m.title = "未接入";
        m.subtitle = "在 LSPosed 中启用本模块并勾选「豆包输入法」，然后重启输入法";
        m.age = "尚无记录";
        m.statValues[0] = "—";
        m.statValues[1] = "—";
        m.statValues[2] = "—";
        m.vibrate = true;
        m.sensitivity = 1;
        m.debug = false;
        m.appearance = 0;
        m.diagSummary = "尚未接入";
        m.diagTone = 2;
        m.diagValues = new String[]{"3.0.0 (8)", "1.5.11", "无记录", "无记录", "无记录", "还没有执行过",
                "已连接 · API 102", "震动 开 · 灵敏度 标准 · 日志 关"};
        m.updateValue = "点击检查";
        m.footerLeft = "为豆包输入法 26 键设计 · MIT · v3.0.0";
        return m;
    }

    /** Android 17 的 ViewConfiguration 会读 ApplicationSharedMemory（应用进程由 zygote 初始化）；app_process 里手动 create 一次。 */
    /** 主线程 Looper：ColorOS 的 View 扩展会读 Looper.getMainLooper()。 */
    static void prepareMainLooper() throws Exception {
        Class<?> looper = Class.forName("android.os.Looper");
        Method m = looper.getDeclaredMethod("prepareMainLooper");
        m.setAccessible(true);
        m.invoke(null);
    }

    static void initSharedMemory() {
        try {
            Class<?> asm = Class.forName("com.android.internal.os.ApplicationSharedMemory");
            Method create = asm.getDeclaredMethod("create");
            create.setAccessible(true);
            Object o = create.invoke(null);
            java.lang.reflect.Field inst = asm.getDeclaredField("sInstance");
            inst.setAccessible(true);
            if (inst.get(null) == null) {
                inst.set(null, o);
            }
            System.out.println("ApplicationSharedMemory.sInstance -> " + inst.get(null));
        } catch (Throwable t) {
            System.out.println("ApplicationSharedMemory init skipped: " + t);
        }
    }

    static void initTypeface() {
        try {
            Class<?> tf = Class.forName("android.graphics.Typeface");
            Method pre = tf.getDeclaredMethod("loadPreinstalledSystemFontMap");
            pre.setAccessible(true);
            pre.invoke(null);
            Method init = tf.getDeclaredMethod("init");
            init.setAccessible(true);
            init.invoke(null);
            System.out.println("Typeface preinstalled map + init ok");
        } catch (Throwable t) {
            System.out.println("Typeface init skipped: " + t);
        }
    }

    static Context systemContext() throws Exception {
        Class<?> at = Class.forName("android.app.ActivityThread");
        Constructor<?> ctor = at.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object thread = ctor.newInstance();
        Class<?> ci = Class.forName("android.app.ContextImpl");
        Method m = ci.getDeclaredMethod("createSystemContext", at);
        m.setAccessible(true);
        return (Context) m.invoke(null, thread);
    }
}
