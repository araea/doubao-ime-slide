package app.xuan.doubaoslide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/** {@link DiagStore}：文件重建、增量 ingest、滚动窗口与容错。 */
public class DiagStoreTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private static final String MAIN = Diagnostics.IME_PKG;

    private static void write(File dir, String name, String text) throws Exception {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(new File(dir, name), false),
                StandardCharsets.UTF_8)) {
            w.write(text);
        }
    }

    @Test
    public void emptyStoreHasEmptySnapshot() {
        DiagStore store = new DiagStore();
        DiagStore.Snapshot s = store.snapshot();
        assertFalse(s.found);
        assertNull(s.fireAction);
        assertEquals(0, s.processCount);
    }

    @Test
    public void loadRebuildsFromFiles() throws Exception {
        File dir = tmp.newFolder();
        write(dir, "heartbeat.log",
                "1000 " + MAIN + ":upgrade pid=1 hooked=true svc=true\n"
                        + "2000 " + MAIN + " pid=4242 hooked=true svc=false\n"
                        + "3000 " + MAIN + ":push pid=3 hooked=true svc=true\n");
        write(dir, "fire.log", "1500 copy result=ok\n2500 selectAll result=editor\n");
        DiagStore store = new DiagStore();
        store.bind(dir);
        store.load();
        DiagStore.Snapshot s = store.snapshot();
        assertTrue(s.found);
        assertEquals(2000L, s.heartbeatAt);
        assertEquals("pid=4242", s.pid);
        assertTrue(s.hookedKnown && s.hooked);
        assertTrue(s.svcKnown && !s.svc);
        assertEquals(3, s.processCount);
        assertEquals("selectAll", s.fireAction);
        assertEquals("editor", s.fireResult);
        assertEquals(2500L, s.fireAt);
    }

    @Test
    public void ingestUpdatesMemoryAndPersists() throws Exception {
        File dir = tmp.newFolder();
        DiagStore store = new DiagStore();
        store.bind(dir);
        store.load();
        final int[] notified = {0};
        store.setListener(new Runnable() {
            @Override
            public void run() {
                notified[0]++;
            }
        });
        assertTrue(store.ingest(Config.DIAG_HEARTBEAT, "5000 " + MAIN + " pid=77 hooked=false svc=true"));
        DiagStore.Snapshot s = store.snapshot();
        assertTrue(s.found);
        assertEquals("pid=77", s.pid);
        assertTrue(s.hookedKnown && !s.hooked);
        assertEquals(1, notified[0]);
        // 落盘：再 new 一个 store 从文件重建，应看到同一行
        DiagStore reloaded = new DiagStore();
        reloaded.bind(dir);
        reloaded.load();
        assertEquals("pid=77", reloaded.snapshot().pid);

        assertTrue(store.ingest(Config.DIAG_FIRE, "6000 paste result=nochannel"));
        assertEquals("paste", store.snapshot().fireAction);
        assertEquals("nochannel", store.snapshot().fireResult);
        assertEquals(2, notified[0]);
    }

    @Test
    public void nonMainProcessOnlyCounts() throws Exception {
        File dir = tmp.newFolder();
        DiagStore store = new DiagStore();
        store.bind(dir);
        store.load();
        assertTrue(store.ingest(Config.DIAG_HEARTBEAT, "1 " + MAIN + " pid=10 hooked=true svc=true"));
        assertTrue(store.ingest(Config.DIAG_HEARTBEAT, "2 " + MAIN + ":upgrade pid=11 hooked=true svc=true"));
        DiagStore.Snapshot s = store.snapshot();
        assertEquals(2, s.processCount);
        assertEquals("pid=10", s.pid);
    }

    @Test
    public void junkLinesAreRejected() {
        DiagStore store = new DiagStore();
        assertFalse(store.ingest(Config.DIAG_HEARTBEAT, "garbage"));
        assertFalse(store.ingest(Config.DIAG_FIRE, "no-space-here"));
        assertFalse(store.ingest(Config.DIAG_FIRE, "100 copy notresult"));
        assertFalse(store.ingest("other", "100 copy result=ok"));
        assertFalse(store.ingest(Config.DIAG_HEARTBEAT, null));
        assertFalse(store.snapshot().found);
    }

    @Test
    public void rollingWindowNeverGrowsPastLimit() throws Exception {
        File dir = tmp.newFolder();
        DiagStore store = new DiagStore();
        store.bind(dir);
        store.load();
        for (int i = 0; i < 200; i++) {
            store.ingest(Config.DIAG_FIRE, "1000 " + (i % 2 == 0 ? "copy" : "cut")
                    + " result=ok " + "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");
        }
        long len = new File(dir, "fire.log").length();
        assertTrue("滚动窗口应封顶在 LOG_WINDOW 附近，实际 " + len, len <= Config.LOG_WINDOW + 96);
        assertEquals("cut", store.snapshot().fireAction);
    }

    @Test
    public void listenerNullSafe() throws Exception {
        File dir = tmp.newFolder();
        DiagStore store = new DiagStore();
        store.bind(dir);
        store.setListener(null);
        assertTrue(store.ingest(Config.DIAG_FIRE, "7 undo result=ok"));
    }
}
