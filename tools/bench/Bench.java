package app.xuan.doubaoslide;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Locale;

/**
 * v2 模型 vs v3 核心的同一进程对比基准。
 *
 * <p>可跑在 HotSpot（tools/bench/run.sh）与设备 ART（tools/bench/art.sh，app_process）上：
 * 两边的被测代码完全相同，只有运行时不同。每个场景先预热再测多轮，报告每轮 ns/op 的中位数、
 * 最小值，以及（ART 上）每次操作净分配的字节数（{@code android.os.Debug.getRuntimeStat}）。
 *
 * <p>场景都发生在 1216×890 的键盘视图（本机实测尺寸）与标准灵敏度下：
 * <ul>
 *   <li>{@code down_unmapped}：在未映射键 E 上按下（约 80% 的按键都是这一类）；</li>
 *   <li>{@code keystroke_unmapped}：未映射键完整一次按键 = DOWN + 3 MOVE + UP；</li>
 *   <li>{@code down_mapped}：在映射键 C 上按下（候选键：旧版要读棋盘，新版才读）；</li>
 *   <li>{@code captured_move}：扣住期间的一条 MOVE（含记账）；</li>
 *   <li>{@code gesture_fire}：C 按下 → 10 次下滑 MOVE → 抬手触发 FIRE 的完整手势。</li>
 * </ul>
 */
public final class Bench {

    static final int W = 1216;
    static final int H = 890;
    static volatile long sink;

    // 坐标随迭代轻微抖动，避免分支预测被训练成常量；全部落在同一个键内。
    static final int[] JX = new int[64];
    static final int[] JY = new int[64];
    static {
        for (int i = 0; i < 64; i++) {
            JX[i] = (i & 3) - 1;
            JY[i] = (i & 7) - 3;
        }
    }

    static final int EX = 304, EY = 240;   // E 键中心（第 1 行第 3 键）
    static final int CX = 470, CY = 600;   // C 键中心（第 3 行第 3 键）

    public static void main(String[] args) throws Exception {
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 9;
        int iters = args.length > 1 ? Integer.parseInt(args[1]) : 1_000_000;
        System.out.println("runtime: " + System.getProperty("java.vm.name") + " "
                + System.getProperty("java.vm.version") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("view: " + W + "x" + H + "  rounds=" + rounds + " iters=" + iters);

        final OldPathModel old = new OldPathModel();
        final TouchCore core = new TouchCore();
        core.setSensitivity(Config.SENS_STANDARD);
        final KbdReader reader = new KbdReader();   // 模拟 MethodHandle / lambda 读取棋盘

        // 校验两条路径的结论一致，再进入计时
        verifyEquivalent(old, core, reader);

        // ---------------- 1. down_unmapped
        Result r1o = measure("old down_unmapped", rounds, iters, i -> {
            int k = i & 63;
            return old.down(EX + JX[k], EY + JY[k], W, H) ? 1 : 0;
        });
        Result r1n = measure("new down_unmapped", rounds, iters, i -> {
            int k = i & 63;
            int x = EX + JX[k], y = EY + JY[k];
            int act = core.probe(W, H, x, y);
            if (act == 0) return 0;
            if (!reader.letterBoard()) return 0;
            return core.begin(act, x, y);
        });

        // ---------------- 2. keystroke_unmapped (DOWN + 3 MOVE + UP)
        Result r2o = measure("old keystroke_unmapped", rounds, iters, i -> {
            int k = i & 63;
            int x = EX + JX[k], y = EY + JY[k];
            int base = old.down(x, y, W, H) ? 1 : 0;
            base += old.event(2, x + 1, y + 1) ? 1 : 0;
            base += old.event(2, x + 2, y + 2) ? 1 : 0;
            base += old.event(2, x + 1, y + 3) ? 1 : 0;
            return base + old.up(x, y + 3);
        });
        Result r2n = measure("new keystroke_unmapped", rounds, iters, i -> {
            int k = i & 63;
            int x = EX + JX[k], y = EY + JY[k];
            int v = core.probe(W, H, x, y);
            if (v != 0) return -1;
            // 未捕获：后续 MOVE / UP 在钩子里只看一眼 tracking() 就放行，这里同样只读这个布尔
            int acc = core.tracking() ? 1 : 0;
            acc += core.tracking() ? 1 : 0;
            acc += core.tracking() ? 1 : 0;
            return acc + (core.tracking() ? 1 : 0);
        });

        // ---------------- 3. down_mapped (C)
        Result r3o = measure("old down_mapped", rounds, iters, i -> {
            int k = i & 63;
            return old.down(CX + JX[k], CY + JY[k], W, H) ? 1 : 0;
        });
        Result r3n = measure("new down_mapped", rounds, iters, i -> {
            int k = i & 63;
            int x = CX + JX[k], y = CY + JY[k];
            int act = core.probe(W, H, x, y);
            if (act == 0) return 0;
            if (!reader.letterBoard()) return 0;
            return core.begin(act, x, y);
        });

        // ---------------- 4. captured_move
        Result r4o = measure("old captured_move", rounds, iters, i -> {
            if (!old.down(CX, CY, W, H)) return -2;
            int k = i & 63;
            boolean cap = old.event(2, CX + JX[k], CY + 8 + (k & 7));
            old.up(CX, CY);
            return cap ? 1 : 0;
        });
        Result r4n = measure("new captured_move", rounds, iters, i -> {
            int act = core.probe(W, H, CX, CY);
            if (act == 0 || !reader.letterBoard()) return -2;
            core.begin(act, CX, CY);
            int k = i & 63;
            int v = core.onEvent(2, CX + JX[k], CY + 8 + (k & 7));
            if (v == TouchCore.CAPTURE) core.record(2, CX + JX[k], CY + 8 + (k & 7), 0L, 0L, 0);
            core.onUp(CX, CY);
            return v;
        });

        // ---------------- 5. gesture_fire (DOWN C + 10 MOVE 下滑 + UP)
        Result r5o = measure("old gesture_fire", rounds, iters, i -> {
            int k = i & 63;
            if (!old.down(CX + JX[k], CY, W, H)) return -3;
            for (int m = 1; m <= 10; m++) {
                old.event(2, CX, CY + m * 9);
            }
            return old.up(CX, CY + 90);
        });
        Result r5n = measure("new gesture_fire", rounds, iters, i -> {
            int k = i & 63;
            int act = core.probe(W, H, CX + JX[k], CY);
            if (act == 0 || !reader.letterBoard()) return -3;
            core.begin(act, CX + JX[k], CY);
            for (int m = 1; m <= 10; m++) {
                int y = CY + m * 9;
                int v = core.onEvent(2, CX, y);
                if (v == TouchCore.CAPTURE) core.record(2, CX, y, 0L, 0L, 0);
            }
            return core.onUp(CX, CY + 90);
        });

        System.out.println();
        System.out.println("scenario                    old(ns)      new(ns)     speedup   old(B) new(B)");
        table("down_unmapped", r1o, r1n);
        table("keystroke_unmapped", r2o, r2n);
        table("down_mapped", r3o, r3n);
        table("captured_move(incl. setup)", r4o, r4n);
        table("gesture_fire", r5o, r5n);
    }

    interface Op {
        int run(int i);
    }

    static final class Result {
        double medianNs;
        double minNs;
        double allocB;
    }

    static Result measure(String name, int rounds, int iters, Op op) {
        // 预热
        long warm = Math.max(200_000, iters / 2);
        long acc = 0;
        for (int i = 0; i < warm; i++) acc += op.run(i);
        sink = acc;

        long[] times = new long[rounds];
        long a0 = allocatedBytes();
        long totalNs = 0;
        for (int r = 0; r < rounds; r++) {
            long t0 = System.nanoTime();
            long s = 0;
            for (int i = 0; i < iters; i++) s += op.run(i);
            long dt = System.nanoTime() - t0;
            sink = s;
            times[r] = dt;
            totalNs += dt;
        }
        long a1 = allocatedBytes();
        Arrays.sort(times);
        Result res = new Result();
        res.medianNs = times[rounds / 2] / (double) iters;
        res.minNs = times[0] / (double) iters;
        res.allocB = (a0 >= 0 && a1 >= 0) ? (a1 - a0) / (double) (rounds * iters) : -1;
        return res;
    }

    static void table(String name, Result o, Result n) {
        double speedup = o.medianNs / Math.max(n.medianNs, 1e-6);
        System.out.println(String.format(Locale.ROOT, "%-27s %9.1f  %9.1f  %8.1fx  %6s %6s",
                name, o.medianNs, n.medianNs, speedup, fmt(o.allocB), fmt(n.allocB)));
    }

    static String fmt(double v) {
        if (v < 0) return "n/a";
        if (v == 0) return "0";
        return String.format(Locale.ROOT, "%.1f", v);
    }

    /** ART 上的分配统计；HotSpot 上没有这个类，返回 -1。 */
    static long allocatedBytes() {
        try {
            Class<?> dbg = Class.forName("android.os.Debug");
            Method m = dbg.getMethod("getRuntimeStat", String.class);
            Object v = m.invoke(null, "art.gc.bytes-allocated");
            return v == null ? -1 : Long.parseLong(v.toString());
        } catch (Throwable t) {
            return -1;
        }
    }

    /** 对应 v3 里 BoardGuard 的 MethodHandle 读取器（非反射、无装箱的直觉成本）。 */
    static final class KbdReader {
        boolean letterBoard() {
            return true;
        }
    }

    /** 同一坐标两条路径结论必须一致。 */
    static void verifyEquivalent(OldPathModel old, TouchCore core, KbdReader reader) {
        int[][] pts = {{EX, EY}, {CX, CY}, {90, 427}, {CX, CY + 90}, {10, 10}, {600, 700}};
        for (int[] p : pts) {
            int act = core.probe(W, H, p[0], p[1]);
            boolean newCap = act != 0 && reader.letterBoard();
            boolean oldCap = old.down(p[0], p[1], W, H);
            if (newCap != oldCap) {
                throw new AssertionError("路径不一致 @" + p[0] + "," + p[1] + " old=" + oldCap + " new=" + newCap);
            }
            if (oldCap) {
                old.up(p[0], p[1]);
                core.onUp(p[0], p[1]);
                core.reset();
            }
        }
    }
}
