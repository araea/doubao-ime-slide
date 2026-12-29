package app.xuan.doubaoslide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 诊断数据的展示规则：时间格式化、相对时间、失败分类、摘要。纯 Java，不碰文件与 Android。
 *
 * <p>v2 里「读文件 + 解析 + 格式化」是同一个类、每次刷新全做一遍；v3 把读与解析交给
 * {@link DiagStore}（内存快照），这里只剩「拿着数值怎么说话」。
 */
final class Diagnostics {

    /** 键盘所在的主进程名。心跳只由构造出 ImeService 的进程写，也就是它。 */
    static final String IME_PKG = "com.bytedance.android.doubaoime";

    private Diagnostics() {
    }

    /** 「不到一分钟前 / N 分钟前 / N 小时前 / N 天前」。 */
    static String ageText(long nowMs, long epochMs) {
        long ageSec = (nowMs - epochMs) / 1000;
        if (ageSec < 0) ageSec = 0;
        if (ageSec < 60) return "不到一分钟前";
        if (ageSec < 3600) return (ageSec / 60) + " 分钟前";
        if (ageSec < 86400) return (ageSec / 3600) + " 小时前";
        return (ageSec / 86400) + " 天前";
    }

    /** 心跳绝对时刻 MM-dd HH:mm:ss；epochMs ≤ 0 返回空串。 */
    static String heartbeatTime(long epochMs) {
        return format("MM-dd HH:mm:ss", epochMs);
    }

    /** 快捷键绝对时刻 MM-dd HH:mm；epochMs ≤ 0 返回空串。 */
    static String fireTime(long epochMs) {
        return format("MM-dd HH:mm", epochMs);
    }

    private static String format(String pattern, long epochMs) {
        if (epochMs <= 0) {
            return "";
        }
        return new SimpleDateFormat(pattern, Locale.US).format(new Date(epochMs));
    }

    /** 「copy → ok」；没有执行记录返回空串。 */
    static String fireSummary(String action, String result) {
        if (action == null || result == null) {
            return "";
        }
        return action + " → " + result;
    }

    /** 模块侧坏了的那三类结果才值得报警；editor 是编辑器自己拒绝，日常会发生。 */
    static boolean isBrokenFire(String result) {
        return "nochannel".equals(result) || "noresid".equals(result) || "exception".equals(result);
    }
}
