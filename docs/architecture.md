# 架构

## 1. 技术栈

| 项 | 值 |
| :--- | :--- |
| 语言 | Java 17（不引入 Kotlin / AndroidX / Material / Compose，APK 105 KB 左右） |
| 构建 | Gradle 8.9 + AGP 8.5.2，compileSdk 35 / buildTools 35.0.0 / minSdk 26 / targetSdk 34 |
| 运行时 | LSPosed 2.2.2，libxposed API 102（`minApiVersion=101` / `targetApiVersion=102`） |
| 依赖 | `io.github.libxposed:api:102.0.0` 仅 `compileOnly`；`io.github.libxposed:service:102.0.0` 为 `implementation` |
| 测试 | JUnit 4.13.2，58 项纯 JVM 测试 |
| 版本 | `versionName = 2.0.0`，`versionCode = 7` |
| 签名 | 本机 debug 证书；换签名必须卸载重装 |

## 2. 目录

```
app/src/main/java/app/xuan/doubaoslide/   核心 13 个类
  XposedEntry      入口（extends XposedModule）：按包名注入、跨 ClassLoader 去重、装配、挂查询监听
  BoardGuard       棋盘守卫：读 getCurrentKbdType，只放行 0/2
  SlideHook        钩 nativeTouch、扣事件、整段补发（Invoker.Type.ORIGIN）
  HookSignature    钩子签名契约：认 5 参（≤1.5.3）、6 参（1.5.6 起）与 7 参（1.5.11 起）
  GestureGate      纯判定状态机（PASS / CAPTURE / FIRE / DEAD / REPLAY / HANDBACK）
  Geometry         26 键几何：坐标 → 字母；三档灵敏度的阈值比例
  Actions          动作层：InputConnection + 剪贴板兜底；触感反馈
  Log              日志出口与诊断上报：远程配置读、令牌广播、心跳 / 执行结果
  Config           存储契约：prefs 名、键名、默认值、灵敏度档位、诊断广播 extras/令牌
  Diagnostics      诊断文件读侧：心跳 / 执行结果 → 设置页模型
  SettingsActivity 设置页（跑在模块自己的进程里）
  DiagReceiver     诊断接收端：令牌校验、落盘、通知设置页刷新
  UpdateChecker    读取镜像 latest.json（仅用户点按「检查更新」时）

app/src/main/java/app/xuan/doubaoslide/ui/  设计层 16 个类（见 design.md §10）
app/src/test/java/app/xuan/doubaoslide/     58 项：
  GestureGateTest 33 + GeometryTest 12 + HookSignatureTest 10 + ui/PaletteTest 3
app/src/main/res/                               自绘设置页主题、17 个 Lucide 线性图标、自适应图标
app/src/main/resources/META-INF/xposed/         module.prop、java_init.list、scope.list
docs/                                           使用、设计、架构、开发、验收、逆向与历史
deploy/                                         Caddy 路由与阿里云发布脚本
site/                                           静态下载页源文件（发布时注入版本号）
tools/                                          adb-root.sh、recon-anchors.sh、check-docs.sh、bench/
```

## 3. 分层

| 层 | 类 | 单元测试 |
| :--- | :--- | :--- |
| 注入装配 | `XposedEntry`、`BoardGuard`、`SlideHook` | 否（依赖反射与 libxposed） |
| 纯判定 | `GestureGate`、`Geometry`、`HookSignature` | **是**（55 项） |
| 执行 | `Actions` | 否（依赖 `InputConnection`） |
| 诊断 | `Log`、`DiagReceiver`、`Diagnostics` | 否（文件 / 广播 / 框架） |
| 设置页 | `SettingsActivity`、`UpdateChecker`、`ui/*` | 色彩令牌 3 项；其余真机验收 |

边界：判定层不碰反射、不碰 `View`；执行层不做判断；设置页不参与注入进程逻辑。

## 4. 触摸调用链

```
View.onTouchEvent
  └─ KeyboardView.nativeTouch(...)                 ← 钩子
       └─ SlideHook.dispatch
            ├─ BoardGuard.kbdType()                每次按下重读，不缓存
            ├─ Geometry.letterAt(x,y,w,h)          坐标 → 字母
            ├─ Log.SENSITIVITY / Geometry.fireFrac / gateFrac
            ├─ GestureGate.onDown / onEvent / onUp
            │     ├─ FIRE    → Actions.perform(action) → Log.fire()
            │     ├─ DEAD    → 什么都不做
            │     ├─ REPLAY  → 按原坐标 / 顺序整段补发
            │     └─ HANDBACK→ 把 DOWN 归还引擎（长按浮层）
            └─ 补发：getInvoker(nativeTouch).invoke(Invoker.Type.ORIGIN, …)
```

### 判定表（标准档、视图高 909 时 `FIRE`=60px、`GATE`=12px；三档见 `Geometry`）

| 条件 | 结论 |
| :--- | :--- |
| `maxDy > fireAt` | FIRE：触发快捷键（按设置决定是否震动） |
| 向下 `maxDy > gateAt` 且终点没回到起点上方 | DEAD：作废，不打字也不触发 |
| 其余（轻点 / 上滑 / 横滑） | REPLAY：整段补发（顺序与坐标保留） |
| 见过第二根手指（`action=5`） | REPLAY：跳过快捷键判定 |
| 按住 `HAND_BACK_MS`（300ms）没滑过 FIRE | HANDBACK：归还 DOWN，让长按浮层出现 |
| 归还后横移 > 24px（按 909 比例）且大于纵移 | 整个交给引擎（浮层里选字），不触发快捷键 |
| 引擎发来 `LEAVE(-1)` | 已归还时放行；未归还时吞掉，且不清判定状态 |

三条不变量（详见 [reverse-02-gestures.md](reverse-02-gestures.md) 与 [acceptance.md](acceptance.md)）：

1. 引擎在归还前看不到被映射键的 DOWN；一旦看到就建立预编辑，撤不干净。
2. 补发必须整段保留顺序与坐标，不能压平成 DOWN+UP（否则上滑输符号失效）。
3. 补发走 `Invoker.Type.ORIGIN`，跳过钩子链，不需要重入标记。

## 5. 配置与诊断数据流

```
【配置（App → 注入进程，框架转发）】
SettingsActivity ─写─> XposedService.getRemotePreferences("settings")
      │                   └─ libxposed service → XposedProvider → LSPosed 守护进程
      └─ 键：debug / vibrate / sensitivity / diag_token / diag_ping
                    │
           豆包进程 Log.refresh()（每次 DOWN，经 XposedInterface.getRemotePreferences 只读）
                    │ 读不到 → 回落默认值（debug=false / vibrate=true / sensitivity=standard）
                    └─ 已注册的 OnSharedPreferenceChangeListener 也会即时更新，改完下一次按键生效

【诊断（注入进程 → App，显式广播 + 令牌）】
SlideHook 心跳 / 触发快捷键 ─> Log.heartbeat() / Log.fire()
      └─ 单线程守护 executor（积压 8 条即丢）
           └─ 显式广播 → DiagReceiver（模块 App 进程）
                ├─ 校验 token（本地私有 prefs vs 远程配置转发副本）
                └─ 追加 files/heartbeat.log / fire.log（4096 字节滚动窗口）
                     → 通知 SettingsActivity → IO 线程重读 → 主线程 setModel

【查询（App → 注入进程 → App）】
SettingsActivity.onStart / 重新查询 ─写远程配置 diag_ping（首次顺带写 diag_token）
      → 各注入进程 Log.attachPrefs 的监听器 → Log.reportStatus()
      → 立刻 heartbeat + 重发最近一条 fire → 同上广播路径
```

App 侧把文件读取、`PackageManager` 查询与 ping 写入都放在 IO 线程；主线程只接收快照并刷新自绘视图，避免启动与刷新时卡顿。

## 6. 数据契约

| 名称 | 值 | 说明 |
| :--- | :--- | :--- |
| 远程配置 group | `settings` | `Config.PREFS`；注入侧只读 |
| `debug` | 布尔，默认 `false` | 详细日志，下一次按键生效 |
| `vibrate` | 布尔，默认 `true` | 快捷键震动反馈 |
| `sensitivity` | 字符串，默认 `standard` | `steady` / `standard` / `quick` |
| `diag_token` | UUID | 诊断广播令牌，设置页首次打开生成 |
| `diag_ping` | epochMillis | 设置页写，注入进程监听后当场回报 |
| 远程广播 | 组件 `app.xuan.doubaoslide.DiagReceiver`，extras `kind` / `line` / `token` | 只收显式组件广播 |
| 心跳行 | `<epochMillis> <进程名> pid=<pid> hooked=<bool> svc=<bool>` | 主进程行用于设置页展示 |
| 执行行 | `<epochMillis> <动作> result=<ok\|nochannel\|noresid\|exception\|editor>` | 仅前三种模块侧失败报警 |
| 本地 UI prefs | `ui.xml`：`appearance` = 0/1/2 | 自动 / 浅色 / 深色 |
| 更新清单 | `https://120.26.241.127/doubao-ime-slide/latest.json` | 见 `site/` 与 `deploy/publish-aliyun.sh` |

## 7. 设置页与更新检查

- `SettingsActivity` 启动即绘制首帧（状态卡显示「正在读取」），随后 IO 线程读取快照、查版本、发 ping，主线程收到后更新状态卡、诊断卡与偏好开关。
- 外观切换只重设调色板并重绘，不重建 Activity；系统深浅色变化在「自动」模式下走 `onConfigurationChanged` 重算。
- 帮助面板、诊断卡明细采用延迟创建 / 展开动画；`DiagReceiver` 到达时只触发一次异步刷新。
- `UpdateChecker` 使用 `HttpURLConnection` 读取 `latest.json`，4.5 秒超时，不自动联网；发现 `versionCode` 更大时，操作行变为「有新版 vX.Y.Z」，再次点击打开 APK 下载地址。

## 8. 构建产物

`app/build/outputs/apk/release/app-release.apk` 约 105 KB。`META-INF/xposed/*` 原样进包；不含 libxposed api；`applicationId = app.xuan.doubaoslide` 与目标包名无关。
发布工件为 `dist/DoubaoSlide-<version>.apk`，同步上传 GitHub Releases 与阿里云镜像（见 [development.md](development.md)）。

## 9. 待确认

- 横屏、悬浮键盘、非 1080×909 / 1216×890 视图未实测；几何按比例换算。
- 撤销通道在部分编辑器无效（应用侧行为）。
- 免 root / LSPatch 路径未验证。
