package app.xuan.doubaoslide.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** 弹簧的收敛、阻尼行为与可预期性（纯 JVM）。 */
public class SpringTest {

    private static float runUntilSettled(Spring s, float dt) {
        int steps = 0;
        while (s.step(dt) && steps < 2000) {
            steps++;
        }
        return steps * dt;
    }

    @Test
    public void criticallyDampedSettlesWithoutOvershoot() {
        Spring s = new Spring(0f);
        s.config(Tokens.EFFECTS_DAMPING, Tokens.EFFECTS_STIFFNESS);
        s.to(1f, true);
        float max = 0f;
        int steps = 0;
        while (s.step(1f / 120f) && steps < 2000) {
            max = Math.max(max, s.value());
            steps++;
        }
        max = Math.max(max, s.value());
        assertEquals("临界阻尼不越过目标", 1f, max, 1e-4f);
        assertEquals(1f, s.value(), 1e-6f);
        assertTrue("应在 1 秒内落位，实际 " + steps / 120f, steps / 120f < 1.0f);
    }

    @Test
    public void spatialSpringOvershootsSlightlyThenSettles() {
        Spring s = new Spring(0f);
        s.config(Tokens.SPATIAL_DAMPING, Tokens.SPATIAL_STIFFNESS);
        s.to(1f, true);
        float max = 0f;
        int steps = 0;
        while (s.step(1f / 120f) && steps < 2000) {
            max = Math.max(max, s.value());
            steps++;
        }
        max = Math.max(max, s.value());
        assertTrue("欠阻尼应当有轻微回弹，实际最大 " + max, max > 1.001f);
        assertTrue("回弹不能夸张，实际最大 " + max, max < 1.12f);
        assertEquals(1f, s.value(), 1e-6f);
        assertTrue("应在 1 秒内落位，实际 " + steps / 120f, steps / 120f < 1.0f);
    }

    @Test
    public void snapAndDisabledAnimationLandImmediately() {
        Spring s = new Spring(0f);
        s.to(1f, false);
        assertEquals(1f, s.value(), 0f);
        assertFalse(s.active());
        s.to(0.25f, true);
        assertTrue(s.active());
        s.snap(0.5f);
        assertEquals(0.5f, s.value(), 0f);
        assertFalse(s.active());
    }

    @Test
    public void bigFrameGapsStayStable() {
        Spring s = new Spring(0f);
        s.config(Tokens.EFFECTS_DAMPING, Tokens.EFFECTS_STIFFNESS);
        s.to(1f, true);
        // 50ms 一帧（20fps 的卡顿）也不能发散
        runUntilSettled(s, 0.05f);
        assertEquals(1f, s.value(), 1e-6f);
    }

    @Test
    public void progressFollowsTarget() {
        Spring s = new Spring(0f);
        s.snap(0f);
        s.to(1f, true);
        for (int i = 0; i < 60; i++) {
            s.step(1f / 120f);
        }
        float p = s.progress();
        assertTrue("进度应在 0–1 之间，实际 " + p, p >= 0f && p <= 1.01f);
    }
}
