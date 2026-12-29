package app.xuan.doubaoslide;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Resources;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 快捷键动作层。
 *
 * <p>全部走 Android 标准 {@link InputConnection} 通道（{@code performContextMenuAction}），
 * 不碰豆包自己的编辑逻辑：输入法升级后这条通道一般不变。
 *
 * <p><b>v3</b>：动作以 {@code int}（{@link TouchCore#COPY} 等）传递，不再比较字符串；
 * 系统资源 id 每个动作只解析一次并缓存进定长数组（v2 每次执行都要 synchronized 查
 * {@code HashMap<String,Integer>}）。资源 id 运行时解析：{@code android.R.id} 的字段是
 * static final int，编译期被内联，运行时类表里没有这些字段，所以以系统资源解析为准，
 * 解析不到再退回编译期常量。
 */
final class Actions {

    private static final int MAX_SERVICES = 4;

    /**
     * 豆包会同时留不止一个 ImeService，只有被绑定的那个有输入连接（实测），所以都留着挨个问。
     */
    private static final List<Object> SERVICES = new ArrayList<Object>(MAX_SERVICES);

    /** 已解析的资源 id，下标即动作 id；0 表示尚未解析。 */
    private static final int[] RES_IDS = new int[TouchCore.ACTION_NAMES.length];

    private Actions() {
    }

    // ---------------------------------------------------------------- 服务实例

    static void captureService(Object service) {
        if (service == null) {
            return;
        }
        synchronized (SERVICES) {
            for (Object existing : SERVICES) {
                if (existing == service) {
                    return;
                }
            }
            SERVICES.add(service);
            while (SERVICES.size() > MAX_SERVICES) {
                evictOne();
            }
        }
    }

    /**
     * 淘汰一个实例：优先淘汰拿不到输入连接的那个——被绑定的那个要是恰好最旧，按 FIFO 直接
     * {@code remove(0)} 会把它踢掉，之后所有快捷键都失效。探测会调进 IME 对象里，整段兜住异常。
     */
    private static void evictOne() {
        for (Object candidate : new ArrayList<Object>(SERVICES)) {
            if (!hasConnection(candidate)) {
                SERVICES.remove(candidate);
                return;
            }
        }
        SERVICES.remove(0);
    }

    /** 已解析的 {@code getCurrentInputConnection}，按 ImeService 实现类缓存。 */
    private static final Map<Class<?>, Method> GET_IC = new ConcurrentHashMap<Class<?>, Method>();

    /**
     * 反射调 {@code getCurrentInputConnection()}。方法声明在哪一层类上不确定（随豆包实现类
     * 变化），所以先按名字找、再沿父类链找；找到的 Method 按运行时类缓存。
     */
    private static Object getCurrentInputConnection(Object service) throws Exception {
        Method m = GET_IC.get(service.getClass());
        if (m == null) {
            m = findMethod(service.getClass(), "getCurrentInputConnection");
            if (m == null) {
                throw new NoSuchMethodException(service.getClass().getName()
                        + ".getCurrentInputConnection");
            }
            GET_IC.put(service.getClass(), m);
        }
        return m.invoke(service);
    }

    private static Method findMethod(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                try {
                    m.setAccessible(true);
                } catch (Throwable t) {
                    // 设不成也继续：多数情况下它本来就是 public，按现有访问级别调。
                    Log.once("accessible-" + name, name + " 无法设为可访问，按现有访问级别调用：" + t);
                }
                return m;
            } catch (NoSuchMethodException e) {
                // 这一层没有，继续往父类找（找不到由调用方统一报）。
            }
        }
        return null;
    }

    private static boolean hasConnection(Object service) {
        try {
            return getCurrentInputConnection(service) instanceof InputConnection;
        } catch (Throwable t) {
            Log.once("ic-probe-" + service.getClass().getName(),
                    "hasConnection 探测失败，按无连接处理：" + t);
            return false;
        }
    }

    /** 倒序找第一个拿得到 InputConnection 的实例；零分配。 */
    private static InputConnection connection() {
        synchronized (SERVICES) {
            for (int i = SERVICES.size() - 1; i >= 0; i--) {
                Object service = SERVICES.get(i);
                try {
                    Object candidate = getCurrentInputConnection(service);
                    if (candidate instanceof InputConnection) {
                        return (InputConnection) candidate;
                    }
                } catch (Throwable t) {
                    // 某个实例拿不到连接是常态（未被绑定），继续问下一个。
                    Log.once("ic-" + service.getClass().getName(),
                            "getCurrentInputConnection 失败：" + t);
                }
            }
        }
        return null;
    }

    static Context contextOf() {
        synchronized (SERVICES) {
            for (int i = SERVICES.size() - 1; i >= 0; i--) {
                if (SERVICES.get(i) instanceof Context) {
                    return (Context) SERVICES.get(i);
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- 动作

    /**
     * 最近一次快捷键执行的结果分类，设置页靠它判断「模块还可用吗」。
     *
     * <p>五类里前三类是模块侧坏了，值得报警：{@code nochannel}（拿不到输入连接）、
     * {@code noresid}（动作名查不到资源 id）、{@code exception}（调用抛异常）。
     * {@code editor}（编辑器自己拒绝）与 {@code noaction}（异常残局）不报警。
     */
    static volatile String LAST_RESULT = "";

    /** @return 动作是否执行成功；失败时已经尝试过兜底通道。 */
    static boolean perform(int actionId) {
        if (actionId == TouchCore.NONE) {
            Log.w("没有动作名，本次快捷键不执行");
            LAST_RESULT = "noaction";
            return false;
        }
        InputConnection ic = connection();
        if (ic == null) {
            Log.w("没有输入连接，" + TouchCore.nameOf(actionId) + " 未执行");
            LAST_RESULT = "nochannel";
            return false;
        }
        boolean ok;
        if (actionId == TouchCore.COPY) {
            ok = copy(ic);
        } else if (actionId == TouchCore.PASTE) {
            ok = paste(ic);
        } else {
            ok = contextMenuAction(ic, actionId);
        }
        if (ok) {
            LAST_RESULT = "ok";             // 兜底通道成功也算成功
        }
        return ok;
    }

    private static boolean contextMenuAction(InputConnection ic, int actionId) {
        int id = resId(actionId);
        String name = TouchCore.nameOf(actionId);
        if (id <= 0) {
            Log.once("resid-" + name, "找不到资源 id：" + name + "，该动作不可用");
            LAST_RESULT = "noresid";
            return false;
        }
        try {
            boolean ok = ic.performContextMenuAction(id);
            if (Log.DEBUG) Log.i("performContextMenuAction(" + name + ", " + id + ") = " + ok);
            if (!ok) {
                LAST_RESULT = "editor";     // 编辑器自己拒绝，日常正常，不报警
            }
            return ok;
        } catch (Throwable t) {
            Log.e("performContextMenuAction(" + name + ") 失败", t);
            LAST_RESULT = "exception";
            return false;
        }
    }

    private static boolean copy(InputConnection ic) {
        if (contextMenuAction(ic, TouchCore.COPY)) {
            return true;
        }
        // 兜底：拿选中文本自己写系统剪贴板。
        try {
            CharSequence selected = ic.getSelectedText(0);
            if (selected == null || selected.length() == 0) {
                if (Log.DEBUG) Log.i("没有选中内容，复制未执行");
                return false;
            }
            Context ctx = contextOf();
            ClipboardManager cm = ctx == null
                    ? null
                    : (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) {
                return false;
            }
            cm.setPrimaryClip(ClipData.newPlainText("doubao-slide", selected));
            if (Log.DEBUG) Log.i("复制走兜底通道（" + selected.length() + " 字符）");
            return true;
        } catch (Throwable t) {
            Log.e("复制兜底失败", t);
            return false;
        }
    }

    private static boolean paste(InputConnection ic) {
        if (contextMenuAction(ic, TouchCore.PASTE)) {
            return true;
        }
        try {
            Context ctx = contextOf();
            ClipboardManager cm = ctx == null
                    ? null
                    : (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || cm.getPrimaryClip() == null || cm.getPrimaryClip().getItemCount() == 0) {
                if (Log.DEBUG) Log.i("剪贴板为空，粘贴未执行");
                return false;
            }
            CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
            if (text == null || text.length() == 0) {
                return false;
            }
            ic.commitText(text, 1);
            if (Log.DEBUG) Log.i("粘贴走兜底通道（" + text.length() + " 字符）");
            return true;
        } catch (Throwable t) {
            Log.e("粘贴兜底失败", t);
            return false;
        }
    }

    /**
     * 最后一道保险：补发轻点时引擎调用失败，直接把字母提交进输入框。
     * 只在补发 DOWN 就没送出去时调用——那时引擎什么都没收到，提交一个字母不会重复。
     */
    static void commitLetter(char letter) {
        if (letter == 0) {
            Log.w("没有字母可提交，跳过");
            return;
        }
        InputConnection ic = connection();
        if (ic == null) {
            Log.w("补发失败且没有输入连接，字母 '" + letter + "' 丢失");
            return;
        }
        try {
            ic.commitText(String.valueOf(letter), 1);
            Log.w("补发失败，直接提交字母 '" + letter + "'");
        } catch (Throwable t) {
            Log.e("提交字母 '" + letter + "' 失败", t);
        }
    }

    static void haptic(View view) {
        if (view == null || !Log.VIBRATE) {
            return;
        }
        try {
            view.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING);
        } catch (Throwable t) {
            Log.once("haptic", "触感反馈不可用：" + t);
        }
    }

    // ---------------------------------------------------------------- 资源 id

    private static int resId(int actionId) {
        int cached = RES_IDS[actionId];
        if (cached != 0) {
            return cached;
        }
        String name = TouchCore.nameOf(actionId);
        int resolved = 0;
        try {
            resolved = Resources.getSystem().getIdentifier(name, "id", "android");
        } catch (Throwable t) {
            Log.e("解析资源 id 失败：" + name, t);
        }
        if (resolved <= 0) {
            resolved = fallbackId(actionId);
            Log.w("运行时解析不到 " + name + "，使用编译期常量 " + resolved);
        }
        RES_IDS[actionId] = resolved;
        return resolved;
    }

    private static int fallbackId(int actionId) {
        switch (actionId) {
            case TouchCore.SELECT_ALL: return android.R.id.selectAll;
            case TouchCore.CUT: return android.R.id.cut;
            case TouchCore.COPY: return android.R.id.copy;
            case TouchCore.PASTE: return android.R.id.paste;
            case TouchCore.UNDO: return android.R.id.undo;
            default: return -1;
        }
    }
}
