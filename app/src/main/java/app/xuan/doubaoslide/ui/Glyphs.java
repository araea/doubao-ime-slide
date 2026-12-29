package app.xuan.doubaoslide.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 线性图标（24×24 视图框、圆头描边）。路径数据沿用 Lucide，但在类加载时一次性解析成
 * {@link Path}，绘制时只做 translate/scale + {@code drawPath}——不用 VectorDrawable，不用
 * 资源，onDraw 零分配。
 */
final class Glyphs {

    static final int COPY = 0;
    static final int PASTE = 1;
    static final int CUT = 2;
    static final int SELECT_ALL = 3;
    static final int UNDO = 4;
    static final int CHEVRON_DOWN = 5;
    static final int CLOSE = 6;
    static final int REFRESH = 7;
    static final int EXTERNAL = 8;
    static final int CHECK = 9;
    static final int HELP = 10;
    static final int ARROW_DOWN = 11;
    static final int GITHUB = 12;
    static final int DOC = 13;

    /** 下标对应 {@code TouchCore} 的动作 id 1–5（复制 / 粘贴 / 剪切 / 全选 / 撤销）。 */
    static final int[] ACTION_GLYPH = {COPY, PASTE, CUT, SELECT_ALL, UNDO};

    private static final String[] DATA = {
            // COPY
            "M10 8h9a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2h-9a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2z "
                    + "M16 8V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h3",
            // PASTE
            "M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2 "
                    + "M9 3h6v4H9z",
            // CUT（v2 手绘剪刀，比 Lucide 的圆更小）
            "M6 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0-6 0 M6 18m-3 0a3 3 0 1 0 6 0a3 3 0 1 0-6 0 "
                    + "M8.12 8.12 12 12 M20 4 8.12 15.88 M14.8 14.8 20 20",
            // SELECT_ALL
            "M5 3a2 2 0 0 0-2 2 M19 3a2 2 0 0 1 2 2 M21 19a2 2 0 0 1-2 2 M5 21a2 2 0 0 1-2-2 "
                    + "M9 3h1 M9 21h1 M14 3h1 M14 21h1 M3 9v1 M21 9v1 M3 14v1 M21 14v1 "
                    + "M8.5 12l2.5 2.5 4.5-5",
            // UNDO
            "M3 12a9 9 0 1 0 3-6.7L3 8 M3 3v5h5",
            // CHEVRON_DOWN
            "m6 9 6 6 6-6",
            // CLOSE
            "M18 6 6 18 M6 6l12 12",
            // REFRESH
            "M3 12a9 9 0 0 1 15-6.7L21 8 M21 3v5h-5 M21 12a9 9 0 0 1-15 6.7L3 16 M3 21v-5h5",
            // EXTERNAL
            "M15 3h6v6 M10 14 21 3 M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6",
            // CHECK
            "m5 12 4.5 4.5L19 7",
            // HELP
            "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M9.1 9a3 3 0 0 1 5.8 1c0 2-3 3-3 3 M12 17h.01",
            // ARROW_DOWN
            "M12 4v11 M7 10.5l5 5 5-5 M5 20h14",
            // GITHUB
            "M9 19c-4.3 1.4-4.3-2.5-6-3m12 5v-3.5c0-1 .1-1.4-.5-2 2.8-.3 5.5-1.4 5.5-6"
                    + "a4.6 4.6 0 0 0-1.3-3.2 4.2 4.2 0 0 0-.1-3.2s-1.1-.3-3.5 1.3a12.3 12.3 0 0 0-6.2 0"
                    + "C6.5 2.8 5.4 3.1 5.4 3.1a4.2 4.2 0 0 0-.1 3.2A4.6 4.6 0 0 0 4 9.5"
                    + "c0 4.6 2.7 5.7 5.5 6-.6.6-.6 1.2-.5 2V21",
            // DOC
            "M15 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V7z M14 2v4a2 2 0 0 0 2 2h4 "
                    + "M16 13H8 M16 17H8 M10 9H8",
    };

    private static final Path[] PATHS = new Path[DATA.length];

    private Glyphs() {
    }

    private static Path path(int id) {
        Path p = PATHS[id];
        if (p == null) {
            p = parse(DATA[id]);
            PATHS[id] = p;
        }
        return p;
    }

    /**
     * 画一个图标：以 (cx,cy) 为中心、边长 sizePx，描边宽度按 24 视图框的 1.9 等比缩放。
     * 传入的 Paint 必须已设置颜色、Style.STROKE、ROUND cap/join（用 {@link #strokePaint}）。
     */
    static void draw(Canvas c, int id, float cx, float cy, float sizePx, Paint p) {
        draw(c, id, cx, cy, sizePx, p, 0f, 0f);
    }

    /** 同上，可绕中心旋转 rotateDeg，并可把圆心平移 (dx,dy)（给按压/滑动动画用，避免重画时再 save/translate）。 */
    static void draw(Canvas c, int id, float cx, float cy, float sizePx, Paint p, float rotateDeg, float dx) {
        Path path = path(id);
        float s = sizePx / 24f;
        c.save();
        c.translate(cx + dx, cy);
        if (rotateDeg != 0f) {
            c.rotate(rotateDeg);
        }
        c.scale(s, s);
        c.translate(-12f, -12f);
        c.drawPath(path, p);
        c.restore();
    }

    /** 取描边画笔（24 视图框单位下的 1.9px 线宽）。 */
    static Paint strokePaint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(color);
        return p;
    }

    // ------------------------------------------------------------------ SVG path 子集解析

    private static final Pattern TOKEN = Pattern.compile("[MmLlHhVvCcSsQqTtAaZz]|-?(?:\\d+\\.?\\d*|\\.\\d+)");

    /** 解析 M/L/H/V/C/S/Q/T/A/Z 子集（图标路径只用到这些）。 */
    static Path parse(String d) {
        Path p = new Path();
        Matcher m = TOKEN.matcher(d);
        List<String> toks = new ArrayList<String>();
        while (m.find()) {
            toks.add(m.group());
        }
        int i = 0;
        char cmd = 0;
        float cx = 0, cy = 0, sx = 0, sy = 0;
        float lastCtrlX = 0, lastCtrlY = 0;
        char prevCmd = 0;
        while (i < toks.size()) {
            String t = toks.get(i);
            if (Character.isLetter(t.charAt(0))) {
                cmd = t.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') {
                    p.close();
                    cx = sx;
                    cy = sy;
                    prevCmd = cmd;
                    continue;
                }
            }
            boolean rel = Character.isLowerCase(cmd);
            switch (Character.toUpperCase(cmd)) {
                case 'M': {
                    float x = num(toks, i), y = num(toks, i + 1);
                    i += 2;
                    if (rel) { x += cx; y += cy; }
                    p.moveTo(x, y);
                    cx = sx = x;
                    cy = sy = y;
                    cmd = rel ? 'l' : 'L';      // 后续坐标对按 L 处理
                    prevCmd = 'M';
                    break;
                }
                case 'L': {
                    float x = num(toks, i), y = num(toks, i + 1);
                    i += 2;
                    if (rel) { x += cx; y += cy; }
                    p.lineTo(x, y);
                    cx = x;
                    cy = y;
                    prevCmd = 'L';
                    break;
                }
                case 'H': {
                    float x = num(toks, i++);
                    if (rel) x += cx;
                    p.lineTo(x, cy);
                    cx = x;
                    prevCmd = 'H';
                    break;
                }
                case 'V': {
                    float y = num(toks, i++);
                    if (rel) y += cy;
                    p.lineTo(cx, y);
                    cy = y;
                    prevCmd = 'V';
                    break;
                }
                case 'C': {
                    float x1 = num(toks, i), y1 = num(toks, i + 1), x2 = num(toks, i + 2),
                            y2 = num(toks, i + 3), x = num(toks, i + 4), y = num(toks, i + 5);
                    i += 6;
                    if (rel) { x1 += cx; y1 += cy; x2 += cx; y2 += cy; x += cx; y += cy; }
                    p.cubicTo(x1, y1, x2, y2, x, y);
                    lastCtrlX = x2;
                    lastCtrlY = y2;
                    cx = x;
                    cy = y;
                    prevCmd = 'C';
                    break;
                }
                case 'S': {
                    float x2 = num(toks, i), y2 = num(toks, i + 1), x = num(toks, i + 2), y = num(toks, i + 3);
                    i += 4;
                    if (rel) { x2 += cx; y2 += cy; x += cx; y += cy; }
                    float x1 = cx, y1 = cy;
                    if (prevCmd == 'C' || prevCmd == 'S') {
                        x1 = 2 * cx - lastCtrlX;
                        y1 = 2 * cy - lastCtrlY;
                    }
                    p.cubicTo(x1, y1, x2, y2, x, y);
                    lastCtrlX = x2;
                    lastCtrlY = y2;
                    cx = x;
                    cy = y;
                    prevCmd = 'S';
                    break;
                }
                case 'Q':
                case 'T': {
                    float qx, qy, x, y;
                    if (Character.toUpperCase(cmd) == 'Q') {
                        qx = num(toks, i);
                        qy = num(toks, i + 1);
                        x = num(toks, i + 2);
                        y = num(toks, i + 3);
                        i += 4;
                        if (rel) { qx += cx; qy += cy; x += cx; y += cy; }
                    } else {
                        x = num(toks, i);
                        y = num(toks, i + 1);
                        i += 2;
                        if (rel) { x += cx; y += cy; }
                        qx = cx;
                        qy = cy;
                        if (prevCmd == 'Q' || prevCmd == 'T') {
                            qx = 2 * cx - lastCtrlX;
                            qy = 2 * cy - lastCtrlY;
                        }
                    }
                    p.quadTo(qx, qy, x, y);
                    lastCtrlX = qx;
                    lastCtrlY = qy;
                    cx = x;
                    cy = y;
                    prevCmd = 'Q';
                    break;
                }
                case 'A': {
                    float rx = num(toks, i), ry = num(toks, i + 1), rot = num(toks, i + 2);
                    int large = (int) num(toks, i + 3);
                    int sweep = (int) num(toks, i + 4);
                    float x = num(toks, i + 5), y = num(toks, i + 6);
                    i += 7;
                    if (rel) { x += cx; y += cy; }
                    arcTo(p, cx, cy, rx, ry, rot, large, sweep, x, y);
                    cx = x;
                    cy = y;
                    prevCmd = 'A';
                    break;
                }
                default:
                    // 不认识的命令：跳过这个 token，避免死循环
                    i++;
                    break;
            }
        }
        return p;
    }

    private static float num(List<String> toks, int i) {
        return Float.parseFloat(toks.get(i));
    }

    /** SVG 端点参数化弧 → 中心参数化 → Path.arcTo（图标里 rot 恒为 0）。 */
    private static void arcTo(Path p, float x1, float y1, float rx, float ry, float rotDeg,
                              int largeArc, int sweep, float x2, float y2) {
        if (rx == 0f || ry == 0f || (x1 == x2 && y1 == y2)) {
            p.lineTo(x2, y2);
            return;
        }
        rx = Math.abs(rx);
        ry = Math.abs(ry);
        double phi = Math.toRadians(rotDeg);
        double cosP = Math.cos(phi), sinP = Math.sin(phi);
        double dx2 = (x1 - x2) / 2.0, dy2 = (y1 - y2) / 2.0;
        double x1p = cosP * dx2 + sinP * dy2;
        double y1p = -sinP * dx2 + cosP * dy2;
        double lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry);
        if (lambda > 1.0) {
            double s = Math.sqrt(lambda);
            rx *= (float) s;
            ry *= (float) s;
        }
        double sign = (largeArc != sweep) ? 1.0 : -1.0;
        double num = (double) rx * rx * ry * ry - (double) rx * rx * y1p * y1p - (double) ry * ry * x1p * x1p;
        double den = (double) rx * rx * y1p * y1p + (double) ry * ry * x1p * x1p;
        double co = den == 0 ? 0 : sign * Math.sqrt(Math.max(0.0, num / den));
        double cxp = co * (rx * y1p / ry);
        double cyp = co * (-ry * x1p / rx);
        double cx = cosP * cxp - sinP * cyp + (x1 + x2) / 2.0;
        double cy = sinP * cxp + cosP * cyp + (y1 + y2) / 2.0;
        double theta1 = Math.atan2((y1p - cyp) / ry, (x1p - cxp) / rx);
        double theta2 = Math.atan2((-y1p - cyp) / ry, (-x1p - cxp) / rx);
        double dTheta = theta2 - theta1;
        if (sweep == 0 && dTheta > 0) dTheta -= 2 * Math.PI;
        if (sweep == 1 && dTheta < 0) dTheta += 2 * Math.PI;
        RectF oval = new RectF((float) (cx - rx), (float) (cy - ry), (float) (cx + rx), (float) (cy + ry));
        p.arcTo(oval, (float) Math.toDegrees(theta1), (float) Math.toDegrees(dTheta), false);
    }
}
