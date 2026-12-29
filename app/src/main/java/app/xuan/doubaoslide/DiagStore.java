package app.xuan.doubaoslide;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/**
 * 诊断状态的内存权威副本 + 写穿到私有目录的两个滚动日志文件。
 *
 * <p><b>v3 的数据流</b>（取代 v2「每次刷新都读文件 + 新建 SimpleDateFormat + 查包版本」）：
 * <pre>
 * DiagReceiver（App 进程） ── ingest(kind, line) ──► 解析 → 发布新 Snapshot（volatile 写）→ 通知监听者
 *                                                       └─ 追加一行到 files/heartbeat.log / fire.log
 * 进程首次启动 / 被回收后 ── load() 从两个文件尾部重建 Snapshot（只在 IO 线程做一次）
 * 设置页每次刷新 ── snapshot() 一次 volatile 读（~3ns，零分配）
 * </pre>
 *
 * <p>写侧与读侧仍共用一个窗口 {@link Config#LOG_WINDOW}：文件超过窗口就从头覆盖写，读侧只读末尾
 * 这么多字节。本类不 import Android，可在 JVM / ART 基准里直接跑（见 tools/bench/diag-art.sh）。
 */
final class DiagStore {

    /** 不可变快照：每次 ingest 生成一份新对象并用 volatile 发布，读者永远看到自洽的一份。 */
    static final class Snapshot {
        boolean found;
        long heartbeatAt;
        String pid = "";
        boolean hooked = true;
        boolean hookedKnown;
        boolean svc = true;
        boolean svcKnown;
        int processCount;
        long fireAt;
        String fireAction;
        String fireResult;
        String error;

        Snapshot copy() {
            Snapshot s = new Snapshot();
            s.found = found;
            s.heartbeatAt = heartbeatAt;
            s.pid = pid;
            s.hooked = hooked;
            s.hookedKnown = hookedKnown;
            s.svc = svc;
            s.svcKnown = svcKnown;
            s.processCount = processCount;
            s.fireAt = fireAt;
            s.fireAction = fireAction;
            s.fireResult = fireResult;
            s.error = error;
            return s;
        }
    }

    /** 进程内单例（App 进程）。 */
    private static final DiagStore INSTANCE = new DiagStore();

    static DiagStore get() {
        return INSTANCE;
    }

    private volatile Snapshot snapshot = new Snapshot();
    private final Set<String> processes = new HashSet<String>();
    private File dir;
    private volatile Runnable listener;
    private boolean loaded;

    /** 写盘失败的去处：默认打到 stderr（纯 JVM 可用），App 进程里由 DiagReceiver 换成 android.util.Log。 */
    interface ErrorSink {
        void onWriteError(String name, Throwable t);
    }

    static volatile ErrorSink errorSink = new ErrorSink() {
        @Override
        public void onWriteError(String name, Throwable t) {
            System.err.println("DoubaoSlideDiag 写诊断文件失败：" + name + " " + t);
        }
    };

    /** 包内可见：单测与基准各自 new 一个独立实例（App 进程用 {@link #get()} 单例）。 */
    DiagStore() {
    }

    /** 首次使用前指定目录（getFilesDir）。重复调用忽略。 */
    synchronized void bind(File filesDir) {
        if (dir == null && filesDir != null) {
            dir = filesDir;
        }
    }

    /** 从两个文件的尾部窗口重建快照；只在 IO 线程调一次。没有文件时保持空快照。 */
    synchronized void load() {
        if (loaded || dir == null) {
            return;
        }
        loaded = true;
        Snapshot s = new Snapshot();
        Set<String> procs = new HashSet<String>();
        try {
            String hb = tail(new File(dir, Config.HEARTBEAT));
            if (hb != null) {
                parseHeartbeats(hb, s, procs, true);
            }
            String fire = tail(new File(dir, Config.FIRE));
            if (fire != null) {
                parseFires(fire, s, true);
            }
        } catch (Throwable t) {
            s.error = "读取失败：" + t;
        }
        processes.clear();
        processes.addAll(procs);
        s.processCount = processes.size();
        snapshot = s;
    }

    /** 刷新入口（设置页每次要显示时调用）：一次 volatile 读，零分配。 */
    Snapshot snapshot() {
        return snapshot;
    }

    void setListener(Runnable r) {
        listener = r;
    }

    /**
     * 收到一条上报（心跳或执行结果）：更新内存快照并写穿到文件。
     *
     * @return 是否被接受（格式不认识的行丢弃）
     */
    synchronized boolean ingest(String kind, String line) {
        if (line == null || line.isEmpty()) {
            return false;
        }
        boolean ok;
        if (Config.DIAG_HEARTBEAT.equals(kind)) {
            ok = ingestHeartbeat(line);
        } else if (Config.DIAG_FIRE.equals(kind)) {
            ok = ingestFire(line);
        } else {
            ok = false;
        }
        if (!ok) {
            return false;
        }
        append(kind, line);
        Runnable r = listener;
        if (r != null) {
            r.run();
        }
        return true;
    }

    private boolean ingestHeartbeat(String line) {
        Snapshot s = snapshot.copy();
        Set<String> procs = new HashSet<String>(processes);
        String err = parseHeartbeatLine(line, s, procs);
        if (err != null) {
            return false;
        }
        processes.clear();
        processes.addAll(procs);
        s.processCount = processes.size();
        snapshot = s;
        return true;
    }

    private boolean ingestFire(String line) {
        Snapshot s = snapshot.copy();
        if (!parseFireLine(line, s)) {
            return false;
        }
        snapshot = s;
        return true;
    }

    // ------------------------------------------------------------------ 解析（行格式见 Config）

    private static void parseHeartbeats(String text, Snapshot s, Set<String> procs, boolean fromDisk) {
        String main = null;
        for (String raw : text.split("\n")) {
            String t = raw.trim();
            if (t.isEmpty()) continue;
            int sp1 = t.indexOf(' ');
            if (sp1 <= 0) continue;
            int sp2 = t.indexOf(' ', sp1 + 1);
            String proc = sp2 > 0 ? t.substring(sp1 + 1, sp2) : t.substring(sp1 + 1);
            procs.add(proc);
            if (Diagnostics.IME_PKG.equals(proc)) {
                main = t;                       // 主进程：键盘在这里
            }
        }
        if (main == null) {
            return;
        }
        s.found = true;
        parseHeartbeatLine(main, s, procs);
    }

    /** @return 错误串；成功 null。 */
    private static String parseHeartbeatLine(String t, Snapshot s, Set<String> procs) {
        int sp1 = t.indexOf(' ');
        if (sp1 <= 0) return "bad-line";
        int sp2 = t.indexOf(' ', sp1 + 1);
        String proc = sp2 > 0 ? t.substring(sp1 + 1, sp2) : t.substring(sp1 + 1);
        procs.add(proc);
        if (!Diagnostics.IME_PKG.equals(proc)) {
            return null;                        // 其它进程只计数
        }
        try {
            s.heartbeatAt = Long.parseLong(t.substring(0, sp1));
        } catch (Throwable e) {
            return "bad-time";
        }
        s.found = true;
        String fields = sp2 > 0 ? t.substring(sp2 + 1) : "";
        s.pid = "";
        s.hookedKnown = false;
        s.hooked = true;
        s.svcKnown = false;
        s.svc = true;
        for (String kv : fields.split(" ")) {
            if (kv.startsWith("pid=")) {
                s.pid = kv;
            } else if (kv.startsWith("hooked=")) {
                s.hookedKnown = true;
                s.hooked = kv.endsWith("true");
            } else if (kv.startsWith("svc=")) {
                s.svcKnown = true;
                s.svc = kv.endsWith("true");
            }
        }
        return null;
    }

    private static void parseFires(String text, Snapshot s, boolean fromDisk) {
        String last = null;
        for (String raw : text.split("\n")) {
            String t = raw.trim();
            if (!t.isEmpty()) last = t;
        }
        if (last != null) {
            parseFireLine(last, s);
        }
    }

    private static boolean parseFireLine(String t, Snapshot s) {
        int sp1 = t.indexOf(' ');
        if (sp1 <= 0) return false;
        int sp2 = t.indexOf(' ', sp1 + 1);
        String action = sp2 > 0 ? t.substring(sp1 + 1, sp2) : t.substring(sp1 + 1);
        String rest = sp2 > 0 ? t.substring(sp2 + 1) : "";
        if (!rest.startsWith("result=")) {
            return false;
        }
        try {
            s.fireAt = Long.parseLong(t.substring(0, sp1));
        } catch (Throwable e) {
            s.fireAt = 0;
        }
        s.fireAction = action;
        s.fireResult = rest.substring("result=".length());
        return true;
    }

    // ------------------------------------------------------------------ 文件

    /** 只读文件末尾一个窗口。文件不存在 / 为空返回 null。 */
    private static String tail(File file) throws Exception {
        if (file == null || !file.exists() || file.length() == 0) {
            return null;
        }
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long len = raf.length();
            long start = Math.max(0, len - Config.LOG_WINDOW);
            byte[] buf = new byte[(int) (len - start)];
            raf.seek(start);
            raf.readFully(buf);
            return new String(buf, StandardCharsets.UTF_8);
        }
    }

    /** 追加一行；超过窗口就从头写（与读侧同一个数）。 */
    private void append(String kind, String line) {
        if (dir == null) {
            return;
        }
        String name = Config.DIAG_HEARTBEAT.equals(kind) ? Config.HEARTBEAT : Config.FIRE;
        try {
            File file = new File(dir, name);
            long len = file.length();
            boolean append = len > 0 && len < Config.LOG_WINDOW;
            try (Writer w = new OutputStreamWriter(
                    new FileOutputStream(file, append), StandardCharsets.UTF_8)) {
                w.write(line + "\n");
            }
        } catch (Throwable t) {
            ErrorSink sink = errorSink;
            if (sink != null) {
                sink.onWriteError(name, t);
            }
        }
    }
}
