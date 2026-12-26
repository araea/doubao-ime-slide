package app.xuan.doubaoslide;

/**
 * 纯 JVM 热路径基准确认：一次「按下 → 10 次移动 → 抬起」的坐标换算 + 手势判定。
 * 用 volatile 汇点防止 JIT 把整段循环消掉；坐标随迭代变化，避免分支预测被训练成常量。
 */
public final class HotPathBench {
    static volatile int sink;
    static final int[] XS = new int[64];
    static final int[] YS = new int[64];
    static { for (int i = 0; i < 64; i++) { XS[i] = 100 + (i * 37) % 900; YS[i] = 300 + (i * 53) % 500; } }

    public static void main(String[] args) {
        int rounds = args.length > 0 ? Integer.parseInt(args[0]) : 8;
        int iters = args.length > 1 ? Integer.parseInt(args[1]) : 2_000_000;
        GestureGate gate = new GestureGate();
        long acc = 0;
        long total = 0;
        // warmup
        for (int i = 0; i < 1_000_000; i++) acc += run(gate, i);
        sink = (int) acc;
        for (int r = 0; r < rounds; r++) {
            long t0 = System.nanoTime();
            for (int i = 0; i < iters; i++) acc += run(gate, i);
            long dt = System.nanoTime() - t0;
            total += dt;
            System.out.printf("round %d: %.1f ns/gesture%n", r, dt / (double) iters);
            sink = (int) (acc ^ r);
        }
        System.out.printf("avg: %.1f ns/gesture (%.2f M gestures/s)%n",
                total / (double) (rounds * iters),
                (rounds * (double) iters) / (total / 1e9) / 1e6);
    }

    static int run(GestureGate gate, int i) {
        int x = XS[i & 63], y = YS[i & 63];
        char c = Geometry.letterAt(x, y, 1080, 909);
        String action = c == 'c' ? "copy" : c == 'v' ? "paste" : c == 'x' ? "cut" : c == 'a' ? "selectAll" : c == 'z' ? "undo" : null;
        gate.onDown(x, y, 909, action);
        for (int k = 1; k <= 10; k++) gate.onEvent(2, x + (k & 3), y + k * 8);
        int v = gate.onUp(x, y + 80).ordinal();
        gate.reset();
        return v + (action == null ? 0 : 1);
    }
}
