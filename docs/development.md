# 开发、发布与路线图

## 1. 构建

需要 JDK 17+、Android SDK Platform 35 与 Build-Tools 35.0.0。

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:testDebugUnitTest :app:assembleRelease
# 产物：app/build/outputs/apk/release/app-release.apk
```

Termux 本机构建（Android 设备上，使用系统 ARM `aapt2`）：

```bash
export ANDROID_HOME=$HOME/dev/android/sdk
echo "sdk.dir=$ANDROID_HOME" > local.properties
GRADLE_OPTS="-Dorg.gradle.native=false" \
  ./gradlew :app:assembleRelease --no-daemon \
  -Pandroid.aapt2FromMavenOverride=$(command -v aapt2)
```

说明：

- AGP 8.5.2 对 `compileSdk 35` 会给出未测试提示，但可正常构建；`android.experimental.disableCompileSdkChecks=true` 用于让 `libxposed:102.0.0` 的 AAR 元数据通过（它声明要 37，源码实际只用到 ≤34 API）。
- `lintVitalRelease` 已随 release 构建执行；`isMinifyEnabled = false`，保持反射与类名可读。
- 签名沿用本机 debug 证书（`app/build.gradle.kts` 的 `signingConfig = debug`）。换机器构建会得到不同签名，覆盖安装前必须先卸载。

## 2. 测试

```bash
./gradlew :app:testDebugUnitTest
```

当前 58 项纯 JVM 测试（`PaletteTest` 位于 `ui/` 子包）：

| 测试 | 数量 | 锁住的东西 |
| :--- | :---: | :--- |
| `GestureGateTest` | 33 | 五段判定、多指、死区、长按归还、横拖选字、自定义阈值 |
| `GeometryTest` | 12 | 实测坐标命中、三档灵敏度比例、比例不变性 |
| `HookSignatureTest` | 10 | `nativeTouch` 5/6/7 参签名识别 |
| `PaletteTest` | 3 | 亮暗色板对比度契约（WCAG AA） |

**单元测试不覆盖** libxposed 钩子、`InputConnection`、广播与自绘 UI；改手势行为或设置页后必须在真机验证，并在 [acceptance.md](acceptance.md) 追加记录。验收判据看**输入框文本**，不看 `ok=true`（`performContextMenuAction` 无条件返回 true）。

## 3. 真机调试

```bash
# 装机并重启输入法（两个坑：force-stop 后必须 ime set；重装不重载代码）
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell su -c 'am force-stop com.bytedance.android.doubaoime'
adb shell su -c 'ime set com.bytedance.android.doubaoime/.ImeService'
adb shell su -c 'ls -t /data/adb/lspd/log/modules_*.log | head -1'
```

`tools/adb-root.sh '命令'` 会等设备回来再执行（USB 可能掉线）。
详细日志在「设置 → 详细日志」打开，下一次按键生效；日志行含义与排障流程见 [usage.md](usage.md)。豆包升级后先跑 `tools/recon-anchors.sh <豆包 apk>` 核对 `nativeTouch` 签名、`KeyboardView` / `KeyboardJni` / `ImeService` 类名与棋盘枚举。

## 4. 发布

版本号在 `app/build.gradle.kts`（`versionName` / `versionCode` 同步递增）。

```bash
./gradlew :app:assembleRelease
mkdir -p dist && cp app/build/outputs/apk/release/app-release.apk dist/DoubaoSlide-2.0.0.apk
gh release create v2.0.0 dist/DoubaoSlide-2.0.0.apk \
  --title "v2.0.0 — 纸墨仪：设计系统与设置页重构" \
  --notes-file docs/release-notes-2.0.0.md --target main
sh deploy/publish-aliyun.sh dist/DoubaoSlide-2.0.0.apk
```

发布前核对：

- `versionName` / `versionCode` 与 `CHANGELOG.md`、`docs/acceptance.md` 一致；
- 单元测试全绿；
- `Config.DEFAULT_DEBUG = false`（默认不打逐键日志）；
- APK 已由 `apksigner verify` 通过，且 GitHub Release 资产摘要与本地一致（发布脚本会断言）。

### 阿里云镜像（`ssh bot`）

`ssh bot` 是阿里云 ECS（Debian 13）的发布通道，不部署守护进程；云端只承载**只读静态分发 + Caddy 边缘缓存**：

| 路径 | 内容 | 缓存 |
| :--- | :--- | :--- |
| `/doubao-ime-slide/` | 静态下载页（`site/` 注入版本号后上传） | `no-cache`，CSP 禁止脚本 |
| `/doubao-ime-slide/latest.json` | 更新清单（package / versionName / versionCode / size / sha256 / apk / url） | `no-cache` |
| `/doubao-ime-slide/DoubaoSlide-<x.y.z>.apk` | 已签名 APK | `public, max-age=31536000, immutable`，`Content-Type: application/vnd.android.package-archive` |
| `/doubao-ime-slide/assets/*` | 截图、图标、二维码 | 一天 |

- Caddy 路由源文件：[`deploy/50-doubao-ime-slide.caddy`](../deploy/50-doubao-ime-slide.caddy)，安装到 `/etc/caddy/routes/`，校验失败自动回滚并重载。
- 上传流程：Caddy 路由 → APK（流式写临时文件 + SHA-256 校验 + 原子改名）→ 静态页与资源 → `latest.json`（`flock` + 版本号单调递增，最后写）→ HTTPS 回读逐字节比对与缓存头断言。
- 云端特化：版本化 APK 永久缓存、清单禁缓存、CSP `script-src 'none'`、`X-Robots-Tag: noindex, nofollow`；页面资源全部本地化，不依赖外部字体或 CDN。
- 本项目的镜像未加入 hub 服务目录，保持为独立静态站；路由与主站互不影响。

## 5. 工程红线

- 只用 libxposed API 102：`api` 必须 `compileOnly`，`service` 才 `implementation`；模块元数据放 `app/src/main/resources/META-INF/xposed/`。
- **绝不调用 `KeyboardJni` 的静态入口**（没有实例时会打挂输入法进程）；只能拿实例调实例方法，每次按下重读棋盘类型。
- 输入法是最不能崩的组件：异常一律捕获并交回触摸事件；不写空 `catch`，至少一行日志（`Log.once` / `Log.e` / `android.util.Log`）。
- 远程配置在注入侧只读；反向只能 `DiagReceiver` 显式广播 + 令牌校验。
- 日志不放密码、令牌、输入内容；更新检查只在用户点按时联网，超时 4.5 秒。
- `Method.invoke` 前判空、校验目标与参数；不做大文件全量读（诊断文件只读末尾 4096 字节）。
- 卡片 `onDraw` 不分配对象；新增颜色先进 `Palette` 并通过 `PaletteTest`。

## 6. 路线图

### 2.0.0 已完成

- 设计系统与设置页重构（shadcn 令牌、自绘视图、三方向对比、亮暗主题、动效与无障碍）。
- 新增设置：震动反馈、三档灵敏度、外观（自动 / 浅色 / 深色）；详细日志默认关闭。
- 设置页异步诊断、状态卡、手势键位图、可展开诊断卡、复制诊断、帮助面板、检查更新。
- 热路径优化：零分配连接查找、复用长按归还任务、按需读参数；默认无逐键日志。
- 文档重构、静态下载页、阿里云镜像与 GitHub Release 发布流程、自适应图标重绘。

### 待办

| 优先级 | 事项 | 现状 / 前置 | 验收方向 |
| :--- | :--- | :--- | :--- |
| P1 | Z 手势的替代通道 | `undo` 通道在部分应用静默无效；引擎没有通用撤销 | 在两个编辑器里实测文本回退；找不到通道时显式降级 |
| P1 | 触感跟随豆包自己的按键震动开关 | 模块已有独立开关；豆包 `enable_key_vibrate` 默认关 | 2×2 矩阵实测；或明确只保留模块开关并在帮助里说明 |
| P1 | 死区可感知化 | 12px 死区零输出，容易被当成故障 | 0–72px 横扫脚本跑完；死区时有可区分反馈且不误触发 |
| P2 | 多段粘贴（剪贴板历史第 N 条） | 豆包 `enable_clipboard_history` 默认关 | 开关开且历史 ≥2 条时连粘两条，dump 文本含两段 |
| P2 | 常用语快速上屏 | 上限 500 条，顺序由引擎给 | 列表非空时取第 N 条与 JSON 的 phrase 一致 |
| P2 | 清空输入框 + 模块侧回填 | 依赖 `getExtractedText`，部分编辑器返回 null | 笔记与地址栏各一次；null 时降级不动作 + 日志 |
| P3 | 棋盘 11–14 语义、横屏 / 悬浮几何 | 未测 | 记录 `getCurrentKbdType()` 与视图尺寸；按比例换算并实测 |
| P3 | 自定义键位映射界面 | 目前 `SlideHook.SHORTCUTS` 硬编码 | 迁移配置、按键冲突检测、默认映射一键恢复 |
