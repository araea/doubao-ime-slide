package app.xuan.doubaoslide;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import app.xuan.doubaoslide.legacy.Config;
import app.xuan.doubaoslide.legacy.Geometry;
import app.xuan.doubaoslide.legacy.GestureGate;

/**
 * v2（commit d5daf94）热路径的忠实模型：用冻结的 legacy {@link Geometry} {@link GestureGate}
 * 复现 {@code SlideHook.dispatch} 在每个事件上做的工作。
 *
 * <p>模型与被测的新 {@link TouchCore} 一样不包含 libxposed 框架自身的 Chain 装箱成本——
 * 那一层两边相同，不属于模块。模型里的三样东西按 Android 真实实现的方式模拟：
 * <ul>
 *   <li>{@link FakePrefs}：{@code SharedPreferencesImpl} 的 synchronized + HashMap + 装箱读；</li>
 *   <li>{@link #getCurrentKbdType}：对应用实例做真实的 {@code Method.invoke}（{@code BoardGuard.kbdType}）；</li>
 *   <li>{@code SHORTCUTS}：{@code Collections.unmodifiableMap(HashMap<Character,String>)}。</li>
 * </ul>
 * JNI 调用 {@code getCurrentKbdType} 本身的成本两边相同（新路径只在候选键上调用），模型用普通
 * Java 方法代替，等于把这部分从比较里剔除——对旧路径是保守（低估）的。
 */
final class OldPathModel {

    /** 模拟 SharedPreferencesImpl：synchronized 锁 + HashMap + Boolean 装箱。 */
    static final class FakePrefs {
        private final Object lock = new Object();
        private final HashMap<String, Object> map = new HashMap<String, Object>();
        private boolean loaded = true;

        FakePrefs() {
            map.put("debug", Boolean.FALSE);
            map.put("vibrate", Boolean.TRUE);
            map.put("sensitivity", "standard");
            map.put("diag_token", "00000000-0000-0000-0000-000000000000");
            map.put("diag_ping", Long.valueOf(1700000000000L));
        }

        boolean getBoolean(String key, boolean def) {
            synchronized (lock) {
                if (!loaded) throw new IllegalStateException("not loaded");
                Object v = map.get(key);
                return v instanceof Boolean ? ((Boolean) v).booleanValue() : def;
            }
        }

        String getString(String key, String def) {
            synchronized (lock) {
                if (!loaded) throw new IllegalStateException("not loaded");
                Object v = map.get(key);
                return v instanceof String ? (String) v : def;
            }
        }
    }

    /** 对应 KeyboardJni 实例；JNI 调用本身不计入比较。 */
    static final class Jni {
        public int getCurrentKbdType() {
            return 0;
        }
    }

    static final boolean DEBUG = false;

    private static final Map<Character, String> SHORTCUTS;
    static {
        Map<Character, String> m = new HashMap<Character, String>();
        m.put('c', "copy");
        m.put('v', "paste");
        m.put('x', "cut");
        m.put('a', "selectAll");
        m.put('z', "undo");
        SHORTCUTS = Collections.unmodifiableMap(m);
    }

    private final FakePrefs prefs = new FakePrefs();
    private final GestureGate gate = new GestureGate();
    private final Jni jni = new Jni();
    private final Method getCurrentKbdType;
    private boolean handedBack;
    private int moves;

    OldPathModel() {
        try {
            getCurrentKbdType = Jni.class.getDeclaredMethod("getCurrentKbdType");
            getCurrentKbdType.setAccessible(true);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    /** SlideHook.dispatch 的 DOWN 分支（含 Log.refresh + BoardGuard.kbdType + 几何 + HashMap）。 */
    boolean down(int x, int y, int w, int h) {
        // Log.refresh()：每根手指按下时读 3 个远程配置项
        boolean debug = prefs.getBoolean("debug", false);
        boolean vibrate = prefs.getBoolean("vibrate", true);
        int sens = Config.sensitivityOf(prefs.getString("sensitivity", "standard"));
        if (debug && vibrate) {
            return false;                       // 只在 DEBUG 开启时可能走到，不参与基准
        }
        gate.reset();                           // v2 onDown 开头无条件 reset
        // BoardGuard.kbdType()：反射调用实例方法
        int kbd;
        try {
            Object v = getCurrentKbdType.invoke(jni);
            kbd = v instanceof Integer ? ((Integer) v).intValue() : -1;
        } catch (Throwable t) {
            kbd = -1;
        }
        boolean letterBoard = kbd == 0 || kbd == 2;
        char letter = letterBoard ? Geometry.letterAt(x, y, w, h) : 0;
        if (!letterBoard) {
            return false;
        }
        String action = SHORTCUTS.get(Character.valueOf(letter));
        int firePx = Math.max(1, Math.round(h * Geometry.fireFrac(sens)));
        int gatePx = Math.max(1, Math.round(h * Geometry.gateFrac(sens)));
        if (gate.onDown(x, y, h, action, firePx, gatePx) != GestureGate.Verdict.CAPTURE) {
            return false;
        }
        handedBack = false;
        moves = 0;
        return true;
    }

    /** 非 UP 的其它事件：dispatch 的通用分支。 */
    boolean event(int action, int x, int y) {
        boolean ownedBefore = gate.engineOwned();
        GestureGate.Verdict v = gate.onEvent(action, x, y);
        if (v == GestureGate.Verdict.PASS) {
            return false;
        }
        if (action != GestureGate.ACTION_LEAVE && moves < 512) {
            moves++;
        }
        return true;
    }

    int up(int x, int y) {
        handedBack = gate.handedBack();
        if (!gate.deferred()) {
            return -1;
        }
        GestureGate.Verdict v = gate.onUp(x, y);
        switch (v) {
            case FIRE: {
                gate.reset();
                return TouchCore.FIRE;
            }
            case DEAD: {
                gate.reset();
                return TouchCore.DEAD;
            }
            case REPLAY: {
                gate.reset();
                return TouchCore.REPLAY;
            }
            default:
                return TouchCore.PASS;
        }
    }

    int sensitivity() {
        return -1;
    }
}
