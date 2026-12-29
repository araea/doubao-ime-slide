package app.xuan.doubaoslide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * {@link TouchPlan} 与 {@link Geometry#letterAt} 的逐像素等价测试：
 * 查表版是热路径，必须与 v2 的浮点几何在每一个像素上给出同一个答案。
 */
public class TouchPlanTest {

    private static int idOf(char c) {
        return TouchCore.actionOfChar(c);
    }

    private static void compareAll(int w, int h, int sens) {
        TouchPlan plan = TouchPlan.compile(w, h, sens);
        int mismatch = 0;
        String first = null;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int table = plan.actionAt(x, y) & 0xFF;
                int ref = idOf(Geometry.letterAt(x, y, w, h));
                if (table != ref) {
                    mismatch++;
                    if (first == null) {
                        first = "@" + x + "," + y + " table=" + table + " ref=" + ref;
                    }
                }
            }
        }
        assertEquals(w + "x" + h + " sens=" + sens + " 不一致 " + mismatch + " 处，首个 " + first, 0, mismatch);
    }

    @Test
    public void matchesFloatingGeometryAt1080x909() {
        compareAll(1080, 909, Config.SENS_STANDARD);
    }

    @Test
    public void matchesFloatingGeometryAt1216x890() {
        compareAll(1216, 890, Config.SENS_STANDARD);
    }

    @Test
    public void matchesFloatingGeometryAtOtherSizes() {
        compareAll(1440, 1000, Config.SENS_STANDARD);
        compareAll(800, 600, Config.SENS_QUICK);
        compareAll(900, 700, Config.SENS_STEADY);
        compareAll(1080, 909, Config.SENS_QUICK);
        compareAll(1080, 909, Config.SENS_STEADY);
    }

    @Test
    public void outOfBoundsAndTinyViewsAreEmpty() {
        TouchPlan plan = TouchPlan.compile(1080, 909, Config.SENS_STANDARD);
        assertEquals(0, plan.actionAt(-1, 400));
        assertEquals(0, plan.actionAt(1080, 400));
        assertEquals(0, plan.actionAt(400, -1));
        assertEquals(0, plan.actionAt(400, 909));
        // 极小视图仍与浮点几何逐像素一致（行高非正时才整张表为空）
        TouchPlan tiny = TouchPlan.compile(100, 5, Config.SENS_STANDARD);
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 100; x++) {
                assertEquals("tiny @" + x + "," + y, idOf(Geometry.letterAt(x, y, 100, 5)), tiny.actionAt(x, y) & 0xFF);
            }
        }
        TouchPlan none = TouchPlan.compile(0, 0, Config.SENS_STANDARD);
        assertEquals(0, none.actionAt(0, 0));
    }

    @Test
    public void thresholdsMatchGeometryFractions() {
        for (int sens : new int[]{Config.SENS_STEADY, Config.SENS_STANDARD, Config.SENS_QUICK}) {
            int h = 909;
            TouchPlan plan = TouchPlan.compile(1080, h, sens);
            assertEquals(Math.max(1, Math.round(h * Geometry.fireFrac(sens))), plan.firePx);
            assertEquals(Math.max(1, Math.round(h * Geometry.gateFrac(sens))), plan.gatePx);
            assertEquals(Math.max(1, Math.round(h * Geometry.PICK_FRAC)), plan.pickPx);
        }
    }

    @Test
    public void planIsRebuiltWhenViewSizeOrSensitivityChanges() {
        TouchCore core = new TouchCore();
        assertEquals(TouchCore.COPY, core.probe(1080, 909, 431, 629));
        assertEquals(TouchCore.COPY, core.probe(1216, 890, 486, 616));
        core.setSensitivity(Config.SENS_QUICK);
        assertEquals(TouchCore.COPY, core.probe(1216, 890, 486, 616));
        assertEquals(47, new TouchPlanProbe(core).firePx(1216, 890));
        core.setSensitivity(Config.SENS_STANDARD);
        assertEquals(59, new TouchPlanProbe(core).firePx(1216, 890));
        assertEquals(TouchCore.COPY, core.probe(1216, 890, 486, 616));
    }

    /** 通过公开的 begin() 读回当前计划阈值。 */
    private static final class TouchPlanProbe {
        private final TouchCore core;

        TouchPlanProbe(TouchCore core) {
            this.core = core;
        }

        int firePx(int w, int h) {
            int act = core.probe(w, h, 486, 616);
            core.begin(act, 486, 616);
            int v = core.firePx();
            core.reset();
            return v;
        }
    }
}
