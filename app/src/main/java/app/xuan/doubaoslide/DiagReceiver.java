package app.xuan.doubaoslide;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * 诊断接收端（跑在模块 App 进程）：接收输入法进程上报的心跳与快捷键执行结果。
 *
 * <p><b>为什么需要它。</b>libxposed 的远程配置在注入进程里只读，框架没有提供
 * 「注入进程 → 模块 App」的写通道。诊断走显式组件广播 + 一次性令牌校验（令牌 =
 * {@link Config#KEY_DIAG_TOKEN}，模块 App 生成、经框架远程配置只转发给作用域内的注入进程）。
 *
 * <p><b>v3 的变化。</b>收到的一行交给 {@link DiagStore#ingest}：先更新内存快照并通知设置页
 * （UI 只做一次 volatile 读），再写穿到私有目录的滚动日志。v2 在每次广播和每次刷新时都要
 * 重读文件、重新解析；v3 只有进程首次启动时读一次文件。
 */
public class DiagReceiver extends BroadcastReceiver {

    private static final String TAG = "DoubaoSlideDiagReceiver";

    static {
        DiagStore.errorSink = new DiagStore.ErrorSink() {
            @Override
            public void onWriteError(String name, Throwable t) {
                android.util.Log.w(TAG, "写诊断文件失败：" + name, t);
            }
        };
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        if (!isTrustedSender(context, intent)) {
            return;
        }
        String kind = intent.getStringExtra(Config.DIAG_EXTRA_KIND);
        String line = intent.getStringExtra(Config.DIAG_EXTRA_LINE);
        if (kind == null || line == null) {
            return;
        }
        DiagStore store = DiagStore.get();
        store.bind(context.getFilesDir());
        if (!store.ingest(kind, line)) {
            android.util.Log.w(TAG, "诊断行格式不认识：" + kind);
        }
    }

    /**
     * 用令牌校验发送方。令牌存在本 App 的私有 SharedPreferences 里（设置页生成），
     * 别的 App 读不到；注入进程那份是框架远程配置转发的副本。
     */
    private boolean isTrustedSender(Context ctx, Intent intent) {
        SharedPreferences local = ctx.getSharedPreferences(Config.PREFS, Context.MODE_PRIVATE);
        String want = local.getString(Config.KEY_DIAG_TOKEN, null);
        String got = intent.getStringExtra(Config.DIAG_EXTRA_TOKEN);
        if (want == null || got == null || !want.equals(got)) {
            android.util.Log.w(TAG, "诊断广播校验失败，丢弃");
            return false;
        }
        return true;
    }
}
