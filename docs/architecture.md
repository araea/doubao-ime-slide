# 架构

## 1. 技术栈

| 项 | 值 |
| :--- | :--- |
| 语言 | Java 17（不引入 Kotlin / AndroidX / Material / Compose，APK 99 KB） |
| 构建 | Gradle 8.9 + AGP 8.5.2，compileSdk 35 / buildTools 35.0.0 / minSdk 26 / targetSdk 34 |
| 运行时 | LSPosed 2.2.2，libxposed API 102（`minApiVersion=101` / `targetApiVersion=102`） |
| 依赖 | `io.github.libxposed:api:102.0.0` 仅 `compileOnly`；`io.github.libxposed:service:102.0.0` 为 `implementation` |
| 测试 | JUnit 4.13.2，88 项纯 JVM 测试（`testDebugUnitTest`） |
| 版本 | `versionName = 3.0.0`，`versionCode = 8` |
| 签名 | 本机 debug 证书；换签名必须卸载重装 |

## 2. 目录

```
app/src/main/java/app/xuan/doubaoslide/   核心 15 个类
  XposedEntry      入口（extends XposedModule）：按包名注入、跨 ClassLoader 去重、装配、挂查询监听
  BoardGuard       棋盘守卫：MethodHandle 读 getCurrentKbdType（失败退反射）；只在候选键上调用
  SlideHook        钩 nativeTouch：handle(chain) 快路径 → TouchCore → 动作/补发/300ms 归还定时器
  TouchCore        v3 判定核心（纯 Java）：probe / begin / onEvent / record / onLeave / onHandBack / onUp
  TouchPlan        几何编译：rowAt[h] + action[3w] 两张字节表（与 Geometry.letterAt 逐像素等价）
  HookSignature    钩子签名契约：认 5 / 6 / 7 参 nativeTouch
  Geometry         26 键浮点几何（标定来源、调试日志、TouchPlan 的编译公式）
  Actions          动作层：int 动作 id、预解析资源 id、InputConnection + 剪贴板兜底、触感
  Log              日志 + 运行时开关（监听器更新 volatile）+ 诊断上报（后台队列 → 显式广播）
  Config           存储契约：prefs 名、键、默认值、灵敏度档位、诊断 extras/令牌、窗口
  DiagStore        诊断内存权威快照（volatile 发布）+ 4 KB 滚动文件写穿 / 首次启动重建
  Diagnostics      诊断展示规则（时间格式化、相对时间、broken 分类、摘要）
  DiagReceiver     诊断接收端：令牌校验 → DiagStore.ingest
  SettingsActivity 设置页宿主：窗口/外观/服务/prefs/ping/版本缓存/Model 组装（不画任何像素）
  UpdateChecker    读取镜像 latest.json（仅用户点按「检查更新」时）

app/src/main/java/app/xuan/doubaoslide/ui/  设计层 5 个类（见 design.md §9）
  SettingsSurface  单画布设置页（布局、绘制、触摸、弹簧帧循环、虚拟无障碍 Provider）
  Palette / Tokens / Spring / Glyphs

app/src/test/java/app/xuan/doubaoslide/     88 项：
  TouchCoreTest 39 + TouchPlanTest 6 + GeometryTest 12 + HookSignatureTest 10
  + DiagStoreTest 7 + DiagnosticsTest 3 + ui/PaletteTest 6 + ui/SpringTest 5
app/src/main/res/                               主题与启动色、自适应图标（唯一的 drawable 是 ic_launcher_foreground）
app/src/main/resources/META-INF/xposed/         module.prop、java_init.list、scope.list
docs/                                           使用、设计（design/ 研究档案与规范）、架构、开发、验收、逆向、历史
deploy/                                         Caddy 路由与阿里云发布脚本
site/                                           静态下载页源文件（发布时注入版本号）
tools/                                          adb-root.sh、recon-anchors.sh、check-docs.sh、bench/、render/、design/
```

## 3. 分层

| 层 | 类 | 单元测试 |
| :--- | :--- | :--- |
| 注入装配 | `XposedEntry`、`BoardGuard`、`SlideHook` | 否（依赖反射与 libxposed） |
| 纯判定 | `TouchCore`、`TouchPlan`、`Geometry`、`HookSignature` | **是**（67 项） |
| 执行 | `Actions` | 否（依赖 `InputConnection`） |
| 诊断 | `Log`、`DiagStore`、`Diagnostics`、`DiagReceiver` | `DiagStore`/`Diagnostics` 10 项 |
| 设置页 | `SettingsActivity`、`UpdateChecker`、`ui/*` | `Palette` 6 + `Spring` 5 项；界面由离屏渲染工具验证 |

边界：判定层不碰反射、不碰 `View`、不分配；执行层不做判断；设置页不参与注入进程逻辑。

## 4. 触摸调用链（v3）

```
View.onTouchEvent
  └─ KeyboardView.nativeTouch(...)                 ← 钩子（SlideHook.TOUCH_HOOKER）
       └─ SlideHook.handle(chain)
            ├─ action = chain.getArg(3)            ← 入口只读这一个参数
            ├─ 非 DOWN 且 !CORE.tracking() → proceed   （空闲 MOVE/UP/LEAVE 到此为止）
            ├─ DOWN → onDown：
            │    ├─ cancelHandBack()；若仍在追踪 → reset（收掉丢了 UP 的残局）
            │    ├─ Log.tickDown()                  （每 512 次按下兜底重读配置）
            │    ├─ act = CORE.probe(w, h, x, y)    ← TouchPlan 查表；0 = 非映射键 → proceed
            │    │       （零配置读、零反射、零 JNI、零分配）
            │    ├─ BoardGuard.kbdType() 非 0/2 → proceed（只有候选键才读棋盘）
            │    ├─ CORE.begin(act, x, y) + GESTURE.begin(...)
            │    └─ scheduleHandBack(view)          （300ms 复用 Runnable）
            ├─ UP → CORE.onUp(x, y)
            │    ├─ FIRE   → Actions.haptic + Actions.perform(id) → Log.fire → [归还过] CANCEL
            │    ├─ DEAD   → [归还过] CANCEL
            │    ├─ REPLAY → 按原坐标/时间/顺序 ORIGIN 补发（DOWN + moves + UP）
            │    └─ OWNED / PASS → 放行
            └─ MOVE / POINTER_DOWN → CORE.onEvent + CORE.record（6 条定长数组）
```

详细日志开启时（`Log.DEBUG`，默认关）额外打印 v2 兼容的标定行（`事件` / `DOWN … view=… kbd=… 字母=…` /
`扣住 DOWN` / `补发手势` 等）；关闭时热路径只读 volatile 布尔。

### 判定表（标准档、视图高 909 时 `FIRE`=60px、`GATE`=12px；三档见 `Geometry` / `TouchPlan`）

| 条件 | 结论 |
| :--- | :--- |
| `maxDy > firePx` | FIRE：触发快捷键（按设置决定是否震动）；归还过则再发 CANCEL |
| 向下 `maxDy > gatePx` 且终点没回到起点上方 | DEAD：作废，不打字也不触发 |
| 其余（轻点 / 上滑 / 横滑） | REPLAY：整段补发（顺序与坐标保留） |
| 见过第二根手指（`action=5`） | REPLAY：跳过快捷键判定 |
| 按住 `HAND_BACK_MS`（300ms）没滑过触发线 | 归还：把 DOWN 补发给引擎（`onHandBack() == true`） |
| 归还后横移 ≥ `pickPx` 且大于纵移 | OWNED：整个交给引擎（浮层里选字） |
| 引擎发来 `LEAVE(-1)` | 已归还没还时放行；未归还没时吞掉，且不清判定状态 |

三条不变量（详见 [reverse-02-gestures.md](reference/reverse-02-gestures.md) 与 [acceptance.md](acceptance.md)）：

1. 引擎在归还前看不到被映射键的 DOWN；一旦看到就建立预编辑，撤不干净。
2. 补发必须整段保留顺序与坐标，不能压平成 DOWN+UP（否则上滑输符号失效）。
3. 补发走 `Invoker.Type.ORIGIN`，跳过钩子链，不需要重入标记。

## 5. 配置与诊断数据流（v3）

```
【配置（App → 注入进程，框架转发）】
SettingsActivity ─写（IO 线程 commit）─> XposedService.getRemotePreferences("settings")
      └─ 键：debug / vibrate / sensitivity / diag_token / diag_ping
                    │
           豆包进程 Log.attachPrefs() 注册 OnSharedPreferenceChangeListener：
                    ├─ DEBUG / VIBRATE / SENSITIVITY 就地写 volatile（下一次按键生效）
                    └─ diag_ping 变化 → reportStatus()（重报心跳 + 最近一次 fire）
           热路径只读 volatile；每 512 次按下 Log.tickDown() 兜底 refresh() 一次

【诊断（注入进程 → App，显式广播 + 令牌）】
SlideHook 心跳 / 触发快捷键 ─> Log.heartbeat() / Log.fire()
      └─ 单线程守护 executor（积压 8 条即丢）→ 显式广播 → DiagReceiver（App 进程）
            ├─ 校验 token（本地私有 prefs vs 远程配置转发副本）
            └─ DiagStore.ingest(kind, line)
                  ├─ 解析 → 新 Snapshot → volatile 发布 → 监听者（设置页 main.post refreshModel）
                  └─ 追加一行到 files/heartbeat.log / fire.log（> 4096 B 从头写）

【设置页刷新（App 主线程，零 IO / 零 IPC）】
refreshModel()：DiagStore.snapshot()（volatile 读）+ sImeVersion（缓存）+ sApi（绑定时读）
      + prefVibrate / prefDebug / prefSens（volatile 缓存）→ SettingsSurface.setModel(Model)
进程首次 onStart（IO 线程）才做：DiagStore.load()（读两个文件尾部）+ loadImeVersion() + requestStatus（ping）

【查询（App → 注入进程 → App）】
onStart / 重新查询 ─（IO 线程）写远程配置 diag_ping（首次顺带写 diag_token）
      → 注入进程监听器 → reportStatus() → 同上广播路径 → DiagStore → 设置页刷新
```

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

## 7. 设置页架构（v3 单画布）

- **一个 View**：`SettingsActivity` 的 `FrameLayout` 里只有 `SettingsSurface`（`setContentView(root)`）。
- **状态**：Activity 组装 `SettingsSurface.Model` 并 `setModel`（主线程，微秒级）；Surface 内部持有
  滚动、选中键、演示、按压、各弹簧、展开、帮助面板、提示条等交互状态，回调通过 `Listener` 上抛
  （切换开关 / 选档 / 查询 / 复制 / 检查更新 / 外链）。
- **布局**：`relayout()` 在尺寸、insets、调色板、模型、展开状态变化时重算全部几何（y 坐标、键位、分段、
  诊断行、帮助正文 `StaticLayout`、预省略字符串）。`onDraw` 只读这些缓存。
- **绘制**：`onDraw` 按可见区裁掉离屏块；顶部纸色渐隐；帮助面板/提示条/焦点环作为浮层后画。
- **触摸**：`onTouchEvent` 状态机 `MODE_NONE / SCROLL / TAP / KEY_DRAG / HELP*`；按压滑出取消；fling 用
  `OverScroller`。
- **动效**：`Spring` 实例 + 单一 `postOnAnimation` 帧循环；`Ui2.animationsEnabled()` 为 false 时全部 snap。
- **无障碍**：`getAccessibilityNodeProvider()` 返回 `Provider`（`createAccessibilityNodeInfo` / `performAction` /
  `findAccessibilityNodeInfosByText`）；`dispatchHoverEvent` 做悬停探索；虚拟节点 id 与边界由 `nodeBounds`、
  `nodeText`、`nodeClass` 定义。
- **帮助面板**：与内容同画布，`helpOpen` 模态标志切换触摸路由；顶部 72dp 区域可拖动关闭，正文滚动惯性。

## 8. 构建产物

`app/build/outputs/apk/release/app-release.apk` 约 99 KB。`META-INF/xposed/*` 原样进包；不含 libxposed api；
`applicationId = app.xuan.doubaoslide` 与目标包名无关。
发布工件为 `dist/DoubaoSlide-<version>.apk`，同步上传 GitHub Releases 与阿里云镜像（见 [development.md](development.md)）。

## 9. 待确认

- 横屏、悬浮键盘、非 1216×890 / 1080×909 视图未实测；几何按比例换算。
- 撤销通道在部分编辑器无效（应用侧行为）。
- 免 root / LSPatch 路径未验证。
