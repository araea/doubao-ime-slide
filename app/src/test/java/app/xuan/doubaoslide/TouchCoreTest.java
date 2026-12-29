package app.xuan.doubaoslide;

import static app.xuan.doubaoslide.TouchCore.ACTION_LEAVE;
import static app.xuan.doubaoslide.TouchCore.ACTION_POINTER_DOWN;
import static app.xuan.doubaoslide.TouchCore.CAPTURE;
import static app.xuan.doubaoslide.TouchCore.COPY;
import static app.xuan.doubaoslide.TouchCore.DEAD;
import static app.xuan.doubaoslide.TouchCore.FIRE;
import static app.xuan.doubaoslide.TouchCore.OWNED;
import static app.xuan.doubaoslide.TouchCore.PASS;
import static app.xuan.doubaoslide.TouchCore.REPLAY;
import static app.xuan.doubaoslide.TouchCore.SELECT_ALL;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * {@link TouchCore} + {@link TouchPlan} 的判定测试：逐条从 v2 的 GestureGateTest 迁移而来，
 * 结论不变（用户能不能打出错误动作），接口变成「几何查表得到动作 id + int 判定结论」。
 *
 * <p>视图尺寸取实测值 1080×909：标准档 FIRE=60px、GATE=12px；C 在 (431,629)，A 在 (104,408)。
 */
public class TouchCoreTest {

    private static final int W = 1080;
    private static final int H = 909;
    private static final int CX = 431, CY = 629;      // C 键（实测 DOWN 431,629 字母=c）
    private static final int AX = 104, AY = 408;      // A 键（实测 DOWN 104,408 字母=a）

    private static TouchCore down(int x, int y) {
        return down(x, y, W, H, Config.SENS_STANDARD);
    }

    private static TouchCore down(int x, int y, int w, int h, int sens) {
        TouchCore core = new TouchCore();
        core.setSensitivity(sens);
        int act = core.probe(w, h, x, y);
        if (act != 0) {
            core.begin(act, x, y);
        }
        return core;
    }

    // ---------- DOWN / 几何 ----------

    @Test
    public void unmappedKeyPassesThrough() {
        TouchCore core = new TouchCore();
        assertEquals("Q 键没有绑定动作", 0, core.probe(W, H, 54, 250));
        assertFalse(core.tracking());
        assertEquals('q', Geometry.letterAt(54, 250, W, H));
    }

    @Test
    public void mappedKeyIsCaptured() {
        TouchCore core = down(CX, CY);
        assertEquals(COPY, core.actionId());
        assertEquals('c', core.letter());
        assertTrue(core.tracking());
        assertEquals(COPY, TouchCore.actionOfChar('c'));
        assertEquals(CAPTURE, TouchCore.nameOf(COPY).equals("copy") ? CAPTURE : -1);
    }

    @Test
    public void allFiveMappedKeysResolve() {
        TouchCore core = new TouchCore();
        assertEquals(SELECT_ALL, core.probe(W, H, AX, AY));
        assertEquals('a', Geometry.letterAt(AX, AY, W, H));
        // 在 1080×909 上扫描出 z/x/v 的中心
        int[] z = findCenter('z', W, H);
        int[] x = findCenter('x', W, H);
        int[] v = findCenter('v', W, H);
        assertEquals(TouchCore.UNDO, core.probe(W, H, z[0], z[1]));
        assertEquals(TouchCore.CUT, core.probe(W, H, x[0], x[1]));
        assertEquals(TouchCore.PASTE, core.probe(W, H, v[0], v[1]));
    }

    private static int[] findCenter(char target, int w, int h) {
        int minX = Integer.MAX_VALUE, maxX = -1, minY = Integer.MAX_VALUE, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (Geometry.letterAt(x, y, w, h) == target) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        return new int[]{(minX + maxX) / 2, (minY + maxY) / 2};
    }

    @Test
    public void outOfBoundsNeverHits() {
        TouchCore core = new TouchCore();
        assertEquals(0, core.probe(W, H, -1, CY));
        assertEquals(0, core.probe(W, H, W, CY));
        assertEquals(0, core.probe(W, H, CX, -1));
        assertEquals(0, core.probe(W, H, CX, H));
        assertEquals(0, core.probe(0, 0, 0, 0));
        assertEquals(0, core.probe(W, 4, CX, 2));      // 视图还没量过尺寸：行高非正，不命中
    }

    // ---------- 三种收尾 ----------

    @Test
    public void tapReplays() {
        TouchCore core = down(CX, CY);
        assertEquals(REPLAY, core.onUp(CX, CY));
    }

    @Test
    public void downSlideFires() {
        TouchCore core = down(CX, CY);
        assertEquals(CAPTURE, core.onEvent(2, CX, CY + 100));
        assertEquals(FIRE, core.onUp(CX, CY + 200));
        assertEquals(COPY, core.actionId());
    }

    @Test
    public void shortDownSlideIsDead() {
        TouchCore core = down(CX, CY);
        assertEquals(DEAD, core.onUp(CX, CY + 30));
    }

    @Test
    public void upSlideReplays() {
        TouchCore core = down(CX, CY);
        assertEquals(CAPTURE, core.onEvent(2, CX, CY - 100));
        assertEquals(REPLAY, core.onUp(CX, CY - 160));
    }

    // ---------- 阈值边界 ----------

    @Test
    public void thresholdsComeFromViewHeight() {
        TouchCore core = down(CX, CY);
        assertEquals(60, core.firePx());
        assertEquals(12, core.gatePx());
        TouchCore tall = down(CX * 2, CY * 2, W * 2, H * 2, Config.SENS_STANDARD);
        assertEquals(120, tall.firePx());
        assertEquals(24, tall.gatePx());
    }

    @Test
    public void sensitivityLevelsScaleThresholds() {
        TouchCore steady = down(CX, CY, W, H, Config.SENS_STEADY);
        assertEquals(72, steady.firePx());
        assertEquals(16, steady.gatePx());
        TouchCore quick = down(CX, CY, W, H, Config.SENS_QUICK);
        assertEquals(48, quick.firePx());
        assertEquals(8, quick.gatePx());
        assertEquals("quick 47px 不该触发", DEAD, quick.onUp(CX, CY + 47));
        TouchCore quickFire = down(CX, CY, W, H, Config.SENS_QUICK);
        assertEquals(FIRE, quickFire.onUp(CX, CY + 50));
    }

    @Test
    public void exactlyGateDistanceStillReplays() {
        TouchCore core = down(CX, CY);
        assertEquals(REPLAY, core.onUp(CX, CY + 12));
    }

    @Test
    public void exactlyFireDistanceIsStillDead() {
        TouchCore core = down(CX, CY);
        assertEquals(DEAD, core.onUp(CX, CY + 60));
    }

    @Test
    public void slidingDownThenBackUpFires() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 20);
        core.onEvent(2, CX, CY + 5);
        assertEquals(DEAD, core.onUp(CX, CY + 5));
    }

    @Test
    public void returningAboveTheOriginByMoreThanGateReplays() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 40);
        assertEquals(REPLAY, core.onUp(CX, CY - 13));
    }

    @Test
    public void returningJustAboveTheOriginStaysDead() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 40);
        assertEquals(DEAD, core.onUp(CX, CY - 12));
    }

    // ---------- 多指：v1.0.0 的回归用例 ----------

    @Test
    public void multiPointerNeverFires() {
        TouchCore core = down(AX, AY);
        assertEquals(SELECT_ALL, core.actionId());
        assertEquals(CAPTURE, core.onEvent(ACTION_POINTER_DOWN, CX, CY));
        assertEquals("多指手势位移归属不可信，绝不能触发快捷键", REPLAY, core.onUp(CX, CY));
        assertTrue(core.multiPointer());
    }

    @Test
    public void multiPointerBlocksDeadZoneToo() {
        TouchCore core = down(AX, AY);
        core.onEvent(ACTION_POINTER_DOWN, AX, AY + 30);
        assertEquals(REPLAY, core.onUp(AX, AY + 30));
    }

    // ---------- LEAVE 语义 ----------

    @Test
    public void leaveWithoutHandbackSwallowsButKeepsState() {
        TouchCore core = down(CX, CY);
        assertEquals("引擎没见过 DOWN，这条 LEAVE 要吞掉", CAPTURE, core.onLeave());
        assertTrue("LEAVE 不能把判定状态清掉", core.tracking());
        assertEquals(REPLAY, core.onUp(CX, CY));
    }

    @Test
    public void leaveAfterSlidingPastFireKeepsState() {
        TouchCore core = down(CX, CY);
        assertEquals(CAPTURE, core.onEvent(2, CX, CY + 100));
        assertEquals(CAPTURE, core.onLeave());
        assertEquals("LEAVE 之后抬手仍要触发快捷键", FIRE, core.onUp(CX, CY + 120));
    }

    // ---------- 长按归还 ----------

    @Test
    public void longPressHandsBackToEngine() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertTrue("归还之后仍然扣着事件，还欠一个 UP", core.tracking());
        assertTrue(core.handedBack());
    }

    @Test
    public void handbackHappensOnlyOnce() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertFalse("队列里可能还排着一个旧任务：不能再归还一次", core.onHandBack());
    }

    @Test
    public void noHandbackOnceSliding() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 100);
        assertFalse(core.onHandBack());
        assertFalse(core.handedBack());
    }

    @Test
    public void noHandbackForMultiPointer() {
        TouchCore core = down(CX, CY);
        core.onEvent(ACTION_POINTER_DOWN, CX, CY);
        assertFalse(core.onHandBack());
        assertFalse(core.handedBack());
    }

    @Test
    public void upAfterHandbackStillFires() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertEquals(CAPTURE, core.onEvent(2, CX, CY + 70));
        assertEquals(FIRE, core.onUp(CX, CY + 120));
        assertTrue("抬手时调用方要据此补发 CANCEL", core.handedBack());
    }

    @Test
    public void deadZoneAfterHandback() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertEquals(DEAD, core.onUp(CX, CY + 35));
    }

    @Test
    public void leaveAfterHandbackPassesThroughButKeepsState() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertEquals("归还后这条 LEAVE 要交给引擎", PASS, core.onLeave());
        assertTrue("LEAVE 不能把归还后的判定状态清掉", core.tracking());
        assertEquals(FIRE, core.onUp(CX, CY + 120));
    }

    @Test
    public void tapBeforeHandbackReplays() {
        TouchCore core = down(CX, CY);
        assertEquals(REPLAY, core.onUp(CX, CY));
        assertFalse(core.handedBack());
    }

    // ---------- 长按浮层里左右选字 ----------

    @Test
    public void sidewaysAfterHandbackHandsGestureToEngine() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertEquals(OWNED, core.onEvent(2, CX + 40, CY + 3));
        assertFalse("交给引擎之后不能再扣事件", core.tracking());
        assertTrue(core.engineOwned());
        assertEquals("抬手也不能触发快捷键", PASS, core.onUp(CX + 40, CY + 3));
    }

    @Test
    public void smallJitterAfterHandbackStaysCaptured() {
        TouchCore core = down(CX, CY);
        core.onHandBack();
        assertEquals(CAPTURE, core.onEvent(2, CX + 10, CY));
        assertFalse(core.engineOwned());
        assertTrue(core.tracking());
    }

    @Test
    public void downwardDoesNotCountAsPicking() {
        TouchCore core = down(CX, CY);
        core.onHandBack();
        assertEquals(CAPTURE, core.onEvent(2, CX + 40, CY + 80));
        assertFalse(core.engineOwned());
        assertEquals(FIRE, core.onUp(CX + 40, CY + 90));
    }

    @Test
    public void sidewaysBeforeHandbackDoesNotOwn() {
        TouchCore core = down(CX, CY);
        assertEquals(CAPTURE, core.onEvent(2, CX + 60, CY));
        assertFalse(core.engineOwned());
        assertTrue(core.tracking());
    }

    @Test
    public void sidewaysAtUpAfterHandbackIsOwned() {
        TouchCore core = down(CX, CY);
        assertTrue(core.onHandBack());
        assertEquals(OWNED, core.onUp(CX + 40, CY));
        assertTrue(core.engineOwned());
        assertFalse(core.tracking());
    }

    @Test
    public void resetClearsHandback() {
        TouchCore core = down(CX, CY);
        core.onHandBack();
        core.reset();
        assertFalse(core.handedBack());
        assertFalse(core.tracking());
    }

    @Test
    public void eventsWithoutDownPassThrough() {
        TouchCore core = new TouchCore();
        assertEquals(PASS, core.onEvent(2, CX, CY));
        assertEquals(PASS, core.onUp(CX, CY));
        assertEquals(PASS, core.onLeave());
        assertFalse(core.onHandBack());
    }

    @Test
    public void upClearsTrackingSoTheNextEventPasses() {
        TouchCore core = down(CX, CY);
        core.onUp(CX, CY);
        assertFalse(core.tracking());
        assertEquals(PASS, core.onEvent(2, CX, CY + 10));
    }

    @Test
    public void secondGestureStartsFromZero() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 200);
        core.onUp(CX, CY + 200);
        core.reset();

        int act = core.probe(W, H, CX, CY);
        core.begin(act, CX, CY);
        assertEquals("上一次的位移不能带到下一次", 0, core.maxDy());
        assertEquals(REPLAY, core.onUp(CX, CY));
    }

    // ---------- 补发缓冲 ----------

    @Test
    public void captureEventsAreRecordedInOrder() {
        TouchCore core = down(CX, CY);
        core.onEvent(ACTION_POINTER_DOWN, CX, CY);
        core.record(ACTION_POINTER_DOWN, CX, CY, 10L, 7L, 3);
        core.onEvent(2, CX + 3, CY + 10);
        core.record(2, CX + 3, CY + 10, 11L, 7L, 3);
        assertEquals(CAPTURE, core.onLeave());     // LEAVE 不进缓冲
        assertEquals(2, core.moveCount());
        assertEquals(CX + 3, core.moveX(1));
        assertEquals(CY + 10, core.moveY(1));
        assertEquals(2, core.moveAction(1));
        assertEquals(11L, core.moveTime(1));
        assertEquals(7L, core.moveTrace(1));
        assertEquals(3, core.moveDeferredKey(1));
    }

    @Test
    public void replayBufferIsBounded() {
        TouchCore core = down(CX, CY);
        for (int i = 0; i < TouchCore.MAX_MOVES + 20; i++) {
            core.onEvent(2, CX, CY + 1);
            core.record(2, CX, CY + 1, i, 0L, 0);
        }
        assertEquals(TouchCore.MAX_MOVES, core.moveCount());
        assertTrue(core.overflowed());
    }

    @Test
    public void beginResetsBufferAndFlags() {
        TouchCore core = down(CX, CY);
        core.onEvent(2, CX, CY + 5);
        core.record(2, CX, CY + 5, 1L, 0L, 0);
        assertTrue(core.onHandBack());
        // 下一次 DOWN 的新手势
        core.reset();
        int act = core.probe(W, H, AX, AY);
        core.begin(act, AX, AY);
        assertEquals(0, core.moveCount());
        assertFalse(core.handedBack());
        assertFalse(core.overflowed());
        assertEquals(SELECT_ALL, core.actionId());
    }
}
