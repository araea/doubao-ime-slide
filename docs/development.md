# 开发、测试、基准与发布

## 1. 构建

需要 JDK 17+、Android SDK Platform 35 与 Build-Tools 35.0.0。

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:testDebugUnitTest :app:assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk（约 99 KB）
```

Termux 本机构建（Android 设备上，使用系统 `aapt2`）：

```bash
export ANDROID_HOME=$HOME/dev/android/sdk
echo "sdk.dir=$ANDROID_HOME" > local.properties
GRADLE_OPTS="-Dorg.gradle.native=false" \
  ./gradlew :app:assembleRelease --no-daemon \
  -Pandroid.aapt2FromMavenOverride=$(command -v aapt2)
```

说明：

- AGP 8.5.2 对 `compileSdk 35` 会给出未测试提示，但可正常构建；`android.experimental.disableCompileSdkChecks=true`
  用于让 `libxposed:102.0.0` 的 AAR 元数据通过（它声明要 37，源码实际只用到 ≤34 API）。
- `lintVitalRelease` 已随 release 构建执行；`isMinifyEnabled = false`，保持反射与类名可读。
- 签名沿用本机 debug 证书（`signingConfig = debug`）。换机器构建会得到不同签名，覆盖安装前必须先卸载。

## 2. 测试

```bash
./gradlew :app:testDebugUnitTest
```

当前 88 项纯 JVM 测试：

| 测试 | 数量 | 锁住的东西 |
| :--- | :---: | :--- |
| `TouchCoreTest` | 39 | v2 判定表逐条迁移：五段判定、多指、死区、长按归还、横拖选字、边界阈值、补发缓冲 |
| `TouchPlanTest` | 6 | 查表几何与 `Geometry.letterAt` 在多尺寸多档位下**逐像素等价** |
| `GeometryTest` | 12 | 实测坐标命中、三档灵敏度比例、比例不变性 |
| `HookSignatureTest` | 10 | `nativeTouch` 5/6/7 参签名识别 |
| `DiagStoreTest` | 7 | 文件重建快照、增量 ingest、非主进程只计数、垃圾行拒绝、4 KB 滚动窗口、null 监听 |
| `DiagnosticsTest` | 3 | 相对时间分档、失败分类（broken 三类）、时间格式 |
| `PaletteTest` | 6 | 亮暗色板各 11 组对比度契约、4dp 网格、圆角桶序、动效令牌序 |
| `SpringTest` | 5 | 临界阻尼无过冲、空间弹簧回弹 ≤12%、snap/禁用、50ms 大帧不发散、进度范围 |

**单元测试不覆盖** libxposed 钩子、`InputConnection`、广播；这些靠真机验收（[acceptance.md](acceptance.md)）。
界面（`SettingsSurface`）由离屏渲染工具验证：同一份代码在 `app_process` 里测量/布局/绘制进 Bitmap，
不启动 Activity、不占前台。

### 离屏渲染与无障碍节点树

```bash
sh tools/render/run.sh "$TMPDIR/v3render"
# 输出：home-light/dark、diagnostics-light/dark、bottom-light、help-light/help-bottom-light、
#       unlinked-light、snackbar-light、unmapped-key-light、large-font-light
#       + a11y-home.txt / a11y-diagnostics.txt / a11y-help.txt（真实 AccessibilityNodeProvider 输出）
#       + frame[...] 每帧耗时与分配（ART 软件 Canvas）
```

工具（`tools/render/RenderBench.java`）在 `app_process` 里依次初始化：`Looper.prepareMainLooper()` →
`ApplicationSharedMemory.sInstance` → 系统 Context（`ActivityThread` + `ContextImpl.createSystemContext`）→
`Typeface.loadPreinstalledSystemFontMap()` → `ValueAnimator.setDurationScale(0)`（以静态终态渲染）。
日志末尾的 `alloc probe` 给出该环境每次 Canvas draw-call 的 32 B 底噪，用于把平台开销与模块自身分配分开。

### 基准

```bash
sh tools/bench/run.sh 9 2000000        # HotSpot：v2 模型 vs v3 TouchCore
sh tools/bench/art.sh 9 500000         # 设备 ART（app_process）：同上的真机数字
sh tools/bench/diag-art.sh 9 20000     # 设备 ART：legacy Diagnostics.read vs DiagStore.snapshot
```

- `tools/bench/legacy/` 是 v2 判定类的冻结副本（commit `d5daf94`），`OldPathModel` 用它们与
  `FakePrefs`/真实 `Method.invoke` 复现 v2 路径；`Bench` 在同一进程里对照 v2 模型与 v3 真实代码。
- 结果与解读见 [design/performance.md](design/performance.md)；原始输出在 `docs/design/benchmarks/`。
- 三方向对比图：`python3 tools/design/render_directions.py docs/images/v3-directions.png`。

## 3. 真机调试

```bash
# 装机并重启输入法（两个坑：force-stop 后必须 ime set；重装不重载代码）
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell su -c 'am force-stop com.bytedance.android.doubaoime'
adb shell su -c 'ime set com.bytedance.android.doubaoime/.ImeService'
adb shell su -c 'ls -t /data/adb/lspd/log/modules_*.log | head -1'
```

设备自带 Termux 且有 root 时可直接 `su -c 'pm install -r /data/local/tmp/app.apk'`（不占前台）。
**注意**：`am start` 会抢占前台，自动化测试优先使用离屏渲染与 `app_process`；必须看真机界面时再手动启动。
`tools/adb-root.sh '命令'` 会等设备回来再执行。详细日志在「设置 → 详细日志」打开，下一次按键生效；日志行含义见
[usage.md](usage.md)。豆包升级后先跑 `tools/recon-anchors.sh <豆包 apk>` 核对 `nativeTouch` 签名与类名。

## 4. 发布

版本号在 `app/build.gradle.kts`（`versionName` / `versionCode` 同步递增）。

```bash
./gradlew :app:assembleRelease
mkdir -p dist && cp app/build/outputs/apk/release/app-release.apk dist/DoubaoSlide-3.0.0.apk
gh release create v3.0.0 dist/DoubaoSlide-3.0.0.apk \
  --title "v3.0.0 — 墨衡：26 体系综合设计系统与单画布设置页" \
  --notes-file docs/release-notes-3.0.0.md --target main
sh deploy/publish-aliyun.sh dist/DoubaoSlide-3.0.0.apk
```

发布前核对：

- `versionName` / `versionCode` 与 `CHANGELOG.md`、`docs/acceptance.md` 一致；
- 单元测试全绿；`sh tools/check-docs.sh` 通过；
- `Config.DEFAULT_DEBUG = false`；
- APK 已由 `apksigner verify` 通过，且 GitHub Release 资产摘要与本地一致（发布脚本会断言）。

### 阿里云镜像（`ssh bot`）

`ssh bot` 是阿里云 ECS（Debian 13）的发布通道，不部署守护进程；云端只承载**只读静态分发 + Caddy 边缘缓存 +
云端特化**：

| 路径 | 内容 | 缓存 |
| :--- | :--- | :--- |
| `/doubao-ime-slide/` | 静态下载页（`site/` 注入版本号后上传，含预压缩 `.br`/`.gz`） | `no-cache`，CSP 禁止脚本 |
| `/doubao-ime-slide/latest.json` | 更新清单（package / versionName / versionCode / size / sha256 / apk / url） | `no-cache` |
| `/doubao-ime-slide/DoubaoSlide-<x.y.z>.apk` | 已签名 APK | `public, max-age=31536000, immutable`，`application/vnd.android.package-archive` |
| `/doubao-ime-slide/assets/*` | 截图、图标、二维码 | `public, max-age=604800, immutable`（文件名带内容哈希） |

- Caddy 路由源文件：[`deploy/50-doubao-ime-slide.caddy`](../deploy/50-doubao-ime-slide.caddy)，安装到 `/etc/caddy/routes/`，
  校验失败自动回滚并重载。
- 上传流程：Caddy 路由 → APK（流式写临时文件 + SHA-256 校验 + 原子改名）→ 静态页（同时生成 `.br`/`.gz`
  变体）与资源（内容哈希文件名）→ `latest.json`（`flock` + 版本号单调递增，最后写）→ HTTPS 回读逐字节比对与缓存头断言。
- **云端特化**（针对 ECS 环境）：版本化 APK 永久缓存 + `Content-Disposition: attachment`；清单与页面禁缓存；
  页面/CSS/JSON 传输 `zstd`/`br`/`gzip` 预压缩变体（`precompressed` 文件服务器，省去在线压缩 CPU）；
  HTTP/2 + HTTP/3（QUIC）开启；HSTS 仅作用于静态资源域；CSP `script-src 'none'`；`X-Robots-Tag: noindex, nofollow`；
  `/healthz` 仅返回 `ok`（本地 probe，不写日志）；页面资源全部本地化，不依赖外部字体或 CDN。
- 本项目的镜像未加入 hub 服务目录，保持为独立静态站；路由与主站互不影响。

## 5. 工程红线

- 只用 libxposed API 102：`api` 必须 `compileOnly`，`service` 才 `implementation`；模块元数据放 `app/src/main/resources/META-INF/xposed/`。
- **绝不调用 `KeyboardJni` 的静态入口**（没有实例时会打挂输入法进程）；只能拿实例调实例方法，每次判定重读棋盘类型。
- 输入法是最不能崩的组件：异常一律捕获并交回触摸事件；不写空 `catch`，至少一行日志（`Log.once` / `Log.e` / `android.util.Log`）。
- 远程配置在注入侧只读；反向只能 `DiagReceiver` 显式广播 + 令牌校验。
- 日志不放密码、令牌、输入内容；更新检查只在用户点按时联网，超时 4.5 秒。
- `Method.invoke` 前判空、校验目标与参数；不做大文件全量读（诊断文件只读末尾 4096 字节）。
- `SettingsSurface.onDraw` 不分配对象、不调用 `Paint.getFontMetrics()`、不拼字符串；新字符串在 `relayout()`/`setModel()` 生成。
- 新增颜色先进 `Palette` 并通过 `PaletteTest`；新增尺寸/时长进 `Tokens`。

## 6. 路线图

### 3.0.0 已完成

- 26 个设计体系研究档案 + 跨体系综合 + 16 条设计纲领（`docs/design/`）。
- 「墨衡」设计系统：宣纸/墨夜双主题；三声部排版；刻度语言；仅信号动效；对比度契约（含非文本对比度）。
- 设置页重写为单画布 `SettingsSurface`：应用层 View 25 → 1；虚拟无障碍节点；弹簧帧循环；可互动手势演示与标定尺；可撤销提示条。
- 热路径重写：`TouchCore` + `TouchPlan` 整数查表、懒棋盘守卫（MethodHandle）、配置监听器化、动作 id 化；ART 10×、分配 16 B → 0。
- 诊断链路重构：`DiagStore` 内存快照 + 写穿；刷新零 IO / 零 IPC；快照读取 53,967×。
- 工具：离屏渲染（`tools/render`）、ART 基准（`tools/bench/art.sh`、`diag-art.sh`）、三方向渲染器（`tools/design`）。
- 发布：GitHub Release v3.0.0、阿里云镜像（预压缩 + HTTP/3 + healthz 云端特化）、本机安装。

### 待办

| 优先级 | 事项 | 现状 / 前置 | 验收方向 |
| :--- | :--- | :--- | :--- |
| P1 | Z 手势的替代通道 | `undo` 通道在部分应用静默无效；引擎没有通用撤销 | 在两个编辑器里实测文本回退；找不到通道时显式降级 |
| P1 | 触感跟随豆包自己的按键震动开关 | 模块已有独立开关；豆包 `enable_key_vibrate` 默认关 | 2×2 矩阵实测；或明确只保留模块开关并在帮助里说明 |
| P1 | TalkBack 真人朗读走查 | 虚拟节点树已由真实 Provider 输出验证；未戴耳机听读序 | 按节点 1→14 朗读顺序与文案通顺；Switch/RadioGroup 播报状态 |
| P2 | 横屏 / 悬浮键盘几何 | 按比例换算，未实测 | 记录 `getCurrentKbdType()` 与视图尺寸并按比例实测 |
| P2 | 大字号 1.5× / 2.0× 截图回归 | 1.3× 已验证 | 渲染更多档位并人工审查 |
| P3 | 自定义键位映射界面 | `TouchCore.actionOfChar` 硬编码五键 | 迁移配置、冲突检测、默认映射恢复 |
