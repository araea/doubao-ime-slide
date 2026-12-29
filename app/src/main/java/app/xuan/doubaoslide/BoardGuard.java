package app.xuan.doubaoslide;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import io.github.libxposed.api.XposedInterface;

/**
 * 棋盘守卫：只在 26 键字母面上启用下滑手势。
 *
 * <p>为什么需要它：几何模型在数字面同样能"算出"字母——数字面的左侧符号列正好压着
 * a 的位置，纯几何无法区分两块棋盘。引擎自己知道当前是哪块棋盘：
 * {@code KeyboardJni.getCurrentKbdType()} 返回 0 = kPinyin26、2 = kEnglish26、5 = kNumber。
 * 只有两块 26 键字母面被武装，其余棋盘原样交给引擎。
 *
 * <p>两条硬约束，来自实测：
 * <ul>
 *   <li>只调实例方法，绝不调 {@code KeyboardJni} 的静态入口——没有实例时那样调会把
 *       输入法进程打挂（实测一次）。</li>
 *   <li>每次判定都重新读，不缓存：棋盘随时会换，缓存值会在切换后误判。</li>
 * </ul>
 *
 * <p><b>v3 的两处变化</b>：读取器优先用 {@link MethodHandle}（{@code invokeExact}，比
 * {@code Method.invoke} 少了参数数组与访问检查；拿不到句柄再退回反射）；并且只有按下点
 * 落在映射键上时调用方才来读棋盘——非映射键根本不问（{@link TouchCore#probe} 先判几何）。
 *
 * <p>失败模式是安全的：类找不到、实例没拿到、调用抛异常，一律返回 UNKNOWN（不武装），
 * 用户得到的是原样的键盘。
 */
final class BoardGuard {

    private static final String JNI_CLASS = "com.bytedance.android.doubaoime.KeyboardJni";

    /** 26 键字母面的两个取值。 */
    private static final int KBD_PINYIN_26 = 0;
    private static final int KBD_ENGLISH_26 = 2;

    /** 读不到棋盘号时的返回值。不是引擎的合法取值（实测只有 0/2/5 一类非负数）。 */
    static final int UNKNOWN = -1;

    private static volatile Object instance;
    /** fast-reader：绑定到 (Object)→int 的 MethodHandle；不可用时为 null 退到 reflection。 */
    private static volatile MethodHandle handle;
    private static volatile Method fallback;

    private BoardGuard() {
    }

    /** @return 是否装好；false 表示模块会整体保持不启用（键盘原样）。 */
    static boolean install(XposedInterface xp, ClassLoader classLoader) {
        Class<?> cls = XposedEntry.findClass(classLoader, JNI_CLASS);
        if (cls == null) {
            Log.w("找不到 " + JNI_CLASS + "，模块将不启用（输入法版本可能变了）");
            return false;
        }

        Method method;
        try {
            method = cls.getDeclaredMethod("getCurrentKbdType");
        } catch (NoSuchMethodException e) {
            method = null;                  // 方法没了 = 签名漂移，下面统一报
        } catch (Throwable t) {
            Log.e("查找 getCurrentKbdType 失败", t);
            method = null;
        }
        if (method == null) {
            Log.w("找不到 getCurrentKbdType，模块将不启用");
            return false;
        }
        try {
            method.setAccessible(true);
        } catch (Throwable t) {
            Log.w("getCurrentKbdType 无法设为可访问，继续按 public 调用：" + t);
        }
        buildReader(method);

        // 等价于 legacy 的 hookAllConstructors：逐个构造函数挂 chain 钩子。
        int hooked = 0;
        for (Constructor<?> ctor : cls.getDeclaredConstructors()) {
            try {
                xp.hook(ctor)
                        .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                        .intercept(chain -> {
                            // 构造函数里对象还没初始化完，这里只留引用，业务逻辑放到用的时候。
                            Object result = chain.proceed();
                            Object self = chain.getThisObject();
                            if (self != null) {
                                instance = self;
                            }
                            return result;
                        });
                hooked++;
            } catch (Throwable t) {
                Log.e("监听 KeyboardJni 构造函数失败", t);
            }
        }
        if (hooked == 0) {
            Log.w("KeyboardJni 没有可挂的构造函数，模块将不启用");
            return false;
        }

        Log.always("棋盘守卫就绪：只武装 kPinyin26 / kEnglish26");
        return true;
    }

    private static void buildReader(Method method) {
        try {
            MethodHandle mh = MethodHandles.publicLookup().unreflect(method);
            handle = mh.asType(MethodType.methodType(int.class, Object.class));
            fallback = null;
        } catch (Throwable t) {
            // 类或方法不是 public（或运行环境不允许 MethodHandle）：退回反射，不静默。
            handle = null;
            fallback = method;
            if (Log.DEBUG) Log.i("getCurrentKbdType 走反射回退：" + t);
        }
    }

    /**
     * 当前棋盘号；读不到返回 {@link #UNKNOWN}。
     *
     * <p>只在候选键（C V X A Z 的几何命中）上调用。调用方拿到 UNKNOWN 时按非字母面处理。
     */
    static int kbdType() {
        Object target = instance;
        MethodHandle mh = handle;
        Method m = fallback;
        if (target == null || (mh == null && m == null)) {
            // 静默返回会让"装上了但按键没反应"完全无线索：日志里只有注入行，
            // 分不清是没装上、还是装上了没拿到引擎实例。这里补一条只打一次的线索。
            Log.once("board-guard",
                    "还没拿到 KeyboardJni 实例，本次触摸不武装（装了模块但按键没反应时看这条）");
            return UNKNOWN;
        }
        try {
            if (mh != null) {
                return (int) mh.invokeExact(target);
            }
            Object value = m.invoke(target);
            return value instanceof Integer ? ((Integer) value).intValue() : UNKNOWN;
        } catch (Throwable t) {
            Log.once("board-read", "读取 getCurrentKbdType 失败：" + t);
            return UNKNOWN;
        }
    }

    /** 同上，但棋盘号由调用方读过。 */
    static boolean isLetterBoard(int type) {
        return type == KBD_PINYIN_26 || type == KBD_ENGLISH_26;
    }
}
