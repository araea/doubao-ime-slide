package app.xuan.doubaoslide;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * 更新检查：读取阿里云镜像上的 latest.json。
 *
 * <p>只读一个静态 JSON，无上报、无标识；点击「检查更新」时才发起，不随启动联网。
 * 镜像由 Caddy 提供 HTTPS + 缓存，APK 与清单走同源地址。
 */
public final class UpdateChecker {

    /** 阿里云镜像根地址（与发布脚本 deploy/publish-aliyun.sh 保持一致）。 */
    static final String BASE = "https://120.26.241.127/doubao-ime-slide/";
    static final String MANIFEST = BASE + "latest.json";

    public static final class Info {
        public String versionName = "";
        public int versionCode = 0;
        public long size = 0;
        public String sha256 = "";
        public String apk = "";
        public String url = "";
        public String notes = "";
    }

    public interface Callback {
        /** 主线程回调：成功时 error 为 null；失败时 info 为 null。 */
        void onResult(Info info, String error);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UpdateChecker() {
    }

    public static void check(final Callback callback) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                Info info = null;
                String error = null;
                HttpURLConnection conn = null;
                try {
                    conn = (HttpURLConnection) new URL(MANIFEST).openConnection();
                    conn.setConnectTimeout(4500);
                    conn.setReadTimeout(4500);
                    conn.setRequestMethod("GET");
                    conn.setRequestProperty("Accept", "application/json");
                    conn.setRequestProperty("User-Agent", "DoubaoSlide-UpdateCheck");
                    int code = conn.getResponseCode();
                    if (code != 200) {
                        throw new IllegalStateException("HTTP " + code);
                    }
                    String body;
                    try (InputStream in = conn.getInputStream()) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        byte[] buf = new byte[2048];
                        int n;
                        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                        body = new String(out.toByteArray(), StandardCharsets.UTF_8);
                    }
                    JSONObject json = new JSONObject(body);
                    info = new Info();
                    info.versionName = json.optString("versionName", "");
                    info.versionCode = json.optInt("versionCode", 0);
                    info.size = json.optLong("size", 0);
                    info.sha256 = json.optString("sha256", "");
                    info.apk = json.optString("apk", "");
                    String u = json.optString("url", "");
                    info.url = u.length() > 0 ? u : BASE + info.apk;
                    info.notes = json.optString("notes", "");
                    if (info.versionCode <= 0 || info.url.length() == 0) {
                        throw new IllegalStateException("清单缺少版本号或下载地址");
                    }
                } catch (Throwable t) {
                    error = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
                    conn = null;
                } finally {
                    if (conn != null) {
                        try {
                            conn.disconnect();
                        } catch (Throwable ignored) {
                            // 断开连接的失败不影响结果。
                        }
                    }
                }
                final Info fi = info;
                final String fe = error;
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onResult(fi, fe);
                    }
                });
            }
        }, "doubao-slide-update").start();
    }
}
