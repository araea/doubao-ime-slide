package app.xuan.doubaoslide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import app.xuan.doubaoslide.legacy.Diagnostics;

/**
 * 诊断快照读取：v2 的 {@code Diagnostics.read(dir)}（每次刷新都读两个文件 + 新建
 * SimpleDateFormat + split + HashSet）vs v3 的真实 {@link DiagStore#snapshot()}（一次 volatile 读）。
 *
 * <p>两边都是真代码，同一进程同一份文件。真机上用 app_process 跑
 * （sh tools/bench/diag-art.sh）；目录参数由脚本传入。
 */
public final class DiagBench {

    static volatile Object sink;

    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : ".");
        int rounds = args.length > 1 ? Integer.parseInt(args[1]) : 7;
        int iters = args.length > 2 ? Integer.parseInt(args[2]) : 20000;
        prepare(dir);
        System.out.println("runtime: " + System.getProperty("java.vm.name") + " "
                + System.getProperty("java.vm.version"));
        System.out.println("files: heartbeat=" + new File(dir, "heartbeat.log").length()
                + "B fire=" + new File(dir, "fire.log").length() + "B");

        DiagStore store = DiagStore.get();
        store.bind(dir);
        store.load();
        DiagStore.Snapshot loaded = store.snapshot();
        if (!loaded.found || !"selectAll".equals(loaded.fireAction) || !"ok".equals(loaded.fireResult)) {
            throw new AssertionError("DiagStore 没从文件重建出快照 found=" + loaded.found
                    + " fire=" + loaded.fireAction + " result=" + loaded.fireResult);
        }

        // 旧路径：真实 v2 代码
        for (int i = 0; i < 2000; i++) sink = Diagnostics.read(dir);
        long[] oldNs = new long[rounds];
        long a0 = allocatedBytes();
        for (int r = 0; r < rounds; r++) {
            long t0 = System.nanoTime();
            Object last = null;
            for (int i = 0; i < iters; i++) last = Diagnostics.read(dir);
            oldNs[r] = System.nanoTime() - t0;
            sink = last;
        }
        long a1 = allocatedBytes();

        // 新路径：真实 DiagStore.snapshot()
        for (int i = 0; i < 100000; i++) sink = store.snapshot();
        long[] newNs = new long[rounds];
        long b0 = allocatedBytes();
        for (int r = 0; r < rounds; r++) {
            long t0 = System.nanoTime();
            Object last = null;
            for (int i = 0; i < iters * 20; i++) last = store.snapshot();
            newNs[r] = System.nanoTime() - t0;
            sink = last;
        }
        long b1 = allocatedBytes();

        Arrays.sort(oldNs);
        Arrays.sort(newNs);
        double oldMed = oldNs[rounds / 2] / (double) iters;
        double newMed = newNs[rounds / 2] / (double) (iters * 20);
        System.out.printf("legacy Diagnostics.read : median %.0f ns/op  (%.1f us)  alloc %.0f B/op%n",
                oldMed, oldMed / 1000.0, (a1 - a0) / (double) (rounds * iters));
        System.out.printf("v3 DiagStore.snapshot() : median %.2f ns/op  alloc %.2f B/op%n",
                newMed, (b1 - b0) / (double) (rounds * iters * 20));
        System.out.printf("speedup: %.0fx%n", oldMed / Math.max(newMed, 1e-9));
    }

    static void prepare(File dir) throws Exception {
        dir.mkdirs();
        StringBuilder hb = new StringBuilder();
        long t = 1767000000000L;
        String[] procs = {
                "com.bytedance.android.doubaoime",
                "com.bytedance.android.doubaoime:upgrade",
                "com.bytedance.android.doubaoime:push",
                "com.bytedance.android.doubaoime:sandboxed_process0"
        };
        for (int i = 0; i < 40; i++) {
            hb.append(t + i * 1000L).append(' ').append(procs[i % 4])
                    .append(" pid=").append(12345 + (i % 4)).append(" hooked=true svc=true\n");
        }
        StringBuilder fire = new StringBuilder();
        for (int i = 0; i < 80; i++) {
            fire.append(t + i * 250L).append(' ').append(i % 2 == 0 ? "copy" : "selectAll")
                    .append(" result=ok\n");
        }
        write(dir, "heartbeat.log", hb.toString());
        write(dir, "fire.log", fire.toString());
    }

    static void write(File dir, String name, String text) throws Exception {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(new File(dir, name), false),
                StandardCharsets.UTF_8)) {
            w.write(text);
        }
    }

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
}
