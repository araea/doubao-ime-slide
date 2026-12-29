package app.xuan.doubaoslide.legacy;

import java.io.File;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 读诊断文件（心跳 / 执行结果），翻译成设置页能直接用的说法。
 *
 * <p>写入方是输入法进程（经 {@link DiagReceiver} 跨进程上报后落在模块 App 的私有目录），
 * 读取方是设置页。格式一旦改动两边都要跟着改——所以格式只在这里和 {@link Log} 里各出现一次。
 */
public final class Diagnostics {

    /** 键盘所在的主进程名。心跳只由构造出 ImeService 的进程写，也就是它。 */
    static final String IME_PKG = "com.bytedance.android.doubaoime";

    private Diagnostics() {
    }

    /** 一次读到的全部诊断状态。 */
    public static final class Snapshot {
        /** 找到键盘主进程那一行。 */
        boolean found;
        /** 「2 分钟前」这类相对时间；没有记录时为「尚无记录」。 */
        String ageText = "尚无记录";
        /** 心跳绝对时刻 MM-dd HH:mm:ss；没有记录时为空。 */
        String heartbeatTime = "";
        /** 主进程行里的 pid 字段（形如 pid=29787）；没有记录时为空。 */
        String pid = "";
        /** 钩子挂上了没有；hookedKnown=false 表示旧心跳没有该字段。 */
        boolean hooked = true;
        boolean hookedKnown;
        /** 动作通道（ImeService 构造钩子）接上了没有。 */
        boolean svc = true;
        boolean svcKnown;
        /** 写过心跳的进程数（主进程 + push/upgrade/sandboxed）。 */
        int processCount;
        /** 最近一次快捷键动作名与结果分类；null 表示还没有。 */
        String fireAction;
        String fireResult;
        /** 最近一次快捷键的绝对时刻 MM-dd HH:mm；没有时为空。 */
        String fireTime = "";
        /** 读文件失败时非空。 */
        String error;
        /** 心跳的 epoch 毫秒（解析失败为 0）。 */
        long heartbeatAt;
        /** 最近一次快捷键的 epoch 毫秒（解析失败为 0）。 */
        long fireAt;

        /** 最近快捷键的一行摘要，如「copy → ok」。 */
        String fireSummary() {
            if (fireAction == null || fireResult == null) return "";
            return fireAction + " → " + fireResult;
        }
    }

    /**
     * 读心跳与执行结果。{@code dir} 是模块 App 的私有目录（{@code getFilesDir()}）。
     *
     * <p>心跳只认键盘所在的**主进程**那一行（{@link #IME_PKG}），其它进程名只报个数。
     */
    public static Snapshot read(File dir) {
        Snapshot s = new Snapshot();
        if (dir == null) {
            s.error = "无法读取应用目录";
            return s;
        }

        File file = new File(dir, "heartbeat.log");
        if (!file.exists() || file.length() == 0) {
            return s;
        }
        try {
            String main = null;
            Set<String> procs = new HashSet<String>();
            for (String line : tail(file).split("\n")) {
                String t = line.trim();
                if (t.isEmpty()) continue;
                String[] parts = t.split(" ", 3);
                if (parts.length < 2) continue;
                procs.add(parts[1]);
                if (IME_PKG.equals(parts[1])) {
                    main = t;                   // 主进程：键盘在这里
                }
            }
            s.processCount = procs.size();
            if (main == null) {
                return s;
            }
            s.found = true;
            String[] parts = main.split(" ", 3);
            try {
                s.heartbeatAt = Long.parseLong(parts[0]);
                s.heartbeatTime = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)
                        .format(new Date(s.heartbeatAt));
                s.ageText = ageTextOf(s.heartbeatAt);
            } catch (Throwable t) {
                android.util.Log.w("DoubaoSlideDiag", "心跳时间戳解析失败：" + t);
            }
            if (parts.length > 2) {
                String fields = parts[2];
                for (String kv : fields.split(" ")) {
                    if (kv.startsWith("pid=")) s.pid = kv;
                }
                s.hookedKnown = fields.contains("hooked=");
                s.hooked = !s.hookedKnown || fields.contains("hooked=true");
                s.svcKnown = fields.contains("svc=");
                s.svc = !s.svcKnown || fields.contains("svc=true");
            }
            readLastFire(dir, s);
        } catch (Throwable t) {
            s.error = "读取失败：" + t;
        }
        return s;
    }

    /**
     * 只读文件末尾一个窗口；窗口与写侧共用 {@link Config#LOG_WINDOW}，不一致会切在半行上。
     */
    private static String tail(File file) throws Exception {
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long len = raf.length();
            long start = Math.max(0, len - 4096);
            byte[] buf = new byte[(int) (len - start)];
            raf.seek(start);
            raf.readFully(buf);
            return new String(buf, "UTF-8");
        }
    }

    /** 读执行结果日志的最后一行：「epochMillis 动作 result=分类」。 */
    private static void readLastFire(File dir, Snapshot s) {
        File file = new File(dir, "fire.log");
        if (!file.exists() || file.length() == 0) return;
        try {
            String last = null;
            for (String line : tail(file).split("\n")) {
                if (!line.trim().isEmpty()) last = line.trim();
            }
            if (last == null) return;
            String[] parts = last.split(" ", 3);
            if (parts.length > 2 && parts[2].startsWith("result=")) {
                s.fireResult = parts[2].substring("result=".length());
            }
            if (parts.length > 1) s.fireAction = parts[1];
            try {
                s.fireAt = Long.parseLong(parts[0]);
                s.fireTime = new SimpleDateFormat("MM-dd HH:mm", Locale.US).format(new Date(s.fireAt));
            } catch (Throwable t) {
                android.util.Log.w("DoubaoSlideDiag", "执行结果的时间戳解析失败：" + t);
            }
        } catch (Throwable t) {
            s.error = "读取失败：" + t;
        }
    }

    private static String ageTextOf(long epochMs) {
        long ageSec = (System.currentTimeMillis() - epochMs) / 1000;
        if (ageSec < 0) ageSec = 0;
        if (ageSec < 60) return "不到一分钟前";
        if (ageSec < 3600) return (ageSec / 60) + " 分钟前";
        if (ageSec < 86400) return (ageSec / 3600) + " 小时前";
        return (ageSec / 86400) + " 天前";
    }
}
