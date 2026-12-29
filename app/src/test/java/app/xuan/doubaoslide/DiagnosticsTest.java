package app.xuan.doubaoslide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link Diagnostics} 的展示规则（纯格式化，无 IO）。 */
public class DiagnosticsTest {

    @Test
    public void ageTextBuckets() {
        long now = 1_000_000_000_000L;
        assertEquals("不到一分钟前", Diagnostics.ageText(now, now));
        assertEquals("不到一分钟前", Diagnostics.ageText(now, now - 59_000));
        assertEquals("1 分钟前", Diagnostics.ageText(now, now - 60_000));
        assertEquals("59 分钟前", Diagnostics.ageText(now, now - 59 * 60_000));
        assertEquals("1 小时前", Diagnostics.ageText(now, now - 3600_000));
        assertEquals("1 天前", Diagnostics.ageText(now, now - 86400_000));
        assertEquals("时钟回拨不出现负数", "不到一分钟前", Diagnostics.ageText(now, now + 10_000));
    }

    @Test
    public void fireSummaryAndBrokenClassification() {
        assertEquals("copy → ok", Diagnostics.fireSummary("copy", "ok"));
        assertEquals("", Diagnostics.fireSummary(null, "ok"));
        assertEquals("", Diagnostics.fireSummary("copy", null));
        assertTrue(Diagnostics.isBrokenFire("nochannel"));
        assertTrue(Diagnostics.isBrokenFire("noresid"));
        assertTrue(Diagnostics.isBrokenFire("exception"));
        assertFalse(Diagnostics.isBrokenFire("editor"));
        assertFalse(Diagnostics.isBrokenFire("ok"));
        assertFalse(Diagnostics.isBrokenFire(null));
    }

    @Test
    public void timesFormatAndEmptyForUnknown() {
        assertEquals("", Diagnostics.heartbeatTime(0));
        assertEquals("", Diagnostics.fireTime(-1));
        assertTrue(Diagnostics.heartbeatTime(1_767_000_000_000L).matches("\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d"));
        assertTrue(Diagnostics.fireTime(1_767_000_000_000L).matches("\\d\\d-\\d\\d \\d\\d:\\d\\d"));
    }
}
