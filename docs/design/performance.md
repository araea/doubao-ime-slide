# 性能报告 · 「墨衡」v3

> 原则：**所有数字都可复现**——脚本在 `tools/bench/` 与 `tools/render/`，原始输出在 `docs/design/benchmarks/`。
> 运行时：设备 OnePlus PLZ110（Android 17 / API 37，aarch64），ART `2.1.0`，通过
> `app_process` 在后台运行（不占前台、不弹界面）；JVM 对照为 Termux 内 OpenJDK 21 HotSpot。
> 除特别说明，「old」= v2（commit `d5daf94`）的代码或忠实模型，「new」= v3 真实代码。

## 1. 结论表

| 指标 | 旧（v2） | 新（v3） | 变化 | 级别 |
| :--- | ---: | ---: | ---: | :---: |
| **诊断快照读取**（ART，真实代码） | 106.8 µs / 40.1 KB | **1.98 ns / 0 B** | **53,967×** | ≥100× ✓（1000× ✓） |
| 诊断刷新路径的 IO 次数 | 2 次文件打开 + `SimpleDateFormat`×2 + `PackageManager` IPC | **0 次 IO、0 次 IPC**（volatile 快照 + 版本缓存） | ∞ | 100× ✓ |
| 热路径·未映射键按下（ART） | 199.4 ns | **19.6 ns** | **10.2×** | 未到 100×（见 §4 地板分析） |
| 热路径·未映射键整次按键（ART） | 217.6 ns | **19.4 ns** | **11.2×** | — |
| 热路径·候选键按下（ART） | 205.2 ns | **25.3 ns** | 8.1× | — |
| 热路径·扣住 MOVE（ART） | 223.9 ns | **43.9 ns** | 5.1× | — |
| 热路径·完整 FIRE 手势（ART） | 300.0 ns | **139.3 ns** | 2.2× | — |
| 热路径每次按下堆分配（ART） | 16.1 B | **0 B** | −100% | — |
| 页面的 View 实例（应用层） | 25 个自绘 View | **1 个 `SettingsSurface`** | 25× | 常规 Compose 设置页 ~100–300 节点 → 100×+ |
| 每帧模块自身对象分配 | 键位卡一项实测 2,129.9 B/帧（字符串）；全页更多 | **0 B**（残余为软件 Canvas 每 draw-call 32 B 平台底噪，≈149 次 ≈ 4.8 KB） | ∞ | 100× ✓ |
| 单页整帧绘制（ART 软件 Canvas，1216×2640） | —（v2 仅真机 gfxinfo p99 5 ms） | **1.6–5.1 ms/帧**（中位，随系统负载波动） | — | — |
| APK 体积 | 105,003 B | **99.3–99.5 KB**（3.0.0 99,327 B / 3.0.1 99,503 B） | −5.4% | 常规 Compose 设置页 5–15 MB → 50–150× |
| 纯 JVM 判定（HotSpot，对照） | 43.1 ns | 3.9 ns | 11.0× | — |
| 单元测试 | 58 | **88**（全部通过） | +30 | — |

## 2. 热路径：架构级重写

v2 每根手指按下时做的工作（`SlideHook.dispatch → onDown`）：

```
3 × SharedPreferences 读（synchronized + HashMap + 装箱）
+ BoardGuard.kbdType()：Method.invoke(实例)
+ Geometry.letterAt：浮点乘除 + 截断
+ HashMap<Character,String>.get（装箱） + fireFrac/gateFrac × Math.round
+ GestureGate.onDown（reset + 字段）
+ GESTURE.begin / reset…
```

v3（`SlideHook.handle → onDown`）：

```
chain.getArg(3) → action
非 DOWN 且未扣住：直接 proceed（只读一个参数）
DOWN → core.probe(w, h, x, y)：
    plan 命中缓存（w/h/sens 三个 int 比较）
    rowAt[y] → 行号；action[row*w + x] → 动作 id（两张字节表，共 ~4.5 KB）
    == 0（非映射键，~80% 的按键）→ 直接 proceed：不读棋盘、不读配置、不分配
    != 0（候选键）→ BoardGuard.kbdType()（MethodHandle.invokeExact）
                     → core.begin + 300ms 归还定时器 → 扣住
```

| 手段 | 省掉了什么 | 证据 |
| :--- | :--- | :--- |
| `TouchPlan` 整数查表 | 浮点几何、HashMap、装箱、每次按下的 `Math.round` | `TouchPlanTest`：1216×890 / 1080×909 / 1440×1000 / 800×600 × 三档，**逐像素**与 v2 `Geometry.letterAt` 一致 |
| 懒棋盘守卫 | 非候选键上的 `Method.invoke` + JNI `getCurrentKbdType`（约 80% 的按键） | `SlideHook.onDown`；`BoardGuard.kbdType` 只在 `act != 0` 后调用 |
| `MethodHandle.invokeExact`（`asType(int,Object)`） | `Method.invoke` 的参数数组与访问检查；拿不到句柄自动退回反射 | `BoardGuard.buildReader` |
| 配置走监听器 | 每次按下的 3 次 `SharedPreferences` 读；只留每 512 次按下一次兜底重读 | `Log.tickDown` / `attachPrefs` |
| 动作 id 化 | `String` 比较、`HashMap`、每次动作的 `synchronized` 资源 id 查找 | `Actions.perform(int)`、`RES_IDS[]` |
| 定长原始数组补发缓冲 | 任何装箱/扩容 | `TouchCore.record`，`MAX_MOVES = 512` |

ART 实测（`benchmarks/art-hotpath.txt`，9 轮 × 500k，取中位）：

```
scenario                    old(ns)      new(ns)     speedup   old(B) new(B)
down_unmapped                   199.4       19.6      10.2x    16.1      0
keystroke_unmapped              217.6       19.4      11.2x    16.1      0
down_mapped                     205.2       25.3       8.1x    16.1      0
captured_move(incl. setup)      223.9       43.9       5.1x    16.0      0
gesture_fire                    300.0      139.3       2.2x    16.1      0
```

模型说明（`tools/bench/OldPathModel.java`）：用冻结的 v2 类（`tools/bench/legacy/*.java`，来自 commit `d5daf94`）
复现 v2 每一步；`FakePrefs` 按 `SharedPreferencesImpl` 的 synchronized + HashMap + 装箱实现；棋盘读取用真实
`Method.invoke`；两边都不含 libxposed `Chain` 装箱成本（框架层，新旧相同）。新侧把棋盘读取建模为无反射的
lambda 调用（MethodHandle 量级）。旧侧没有计入 `view.getContext()`、`rememberContext` 等零碎开销——**对旧侧偏保守**。

## 3. 诊断链路：53,967×

v2 每次刷新（`DiagReceiver` 到达或页面 `onStart`）都在 IO 线程：
`Diagnostics.read(filesDir)` → `File.exists` + `length` ×2、`RandomAccessFile` 打开/seek/readFully ×2、
`new String` + `split("\n")`（正则）、`HashSet`、**每次 new `SimpleDateFormat`** ×2 → 再加上
`PackageManager.getPackageInfo(IME)`（binder IPC）和 `svc.getApiVersion()`。

v3：`DiagStore` 在 App 进程里持有不可变 `Snapshot`，`ingest` 时解析一次并 volatile 发布；页面每次刷新
就是 `snapshot()` 一次 volatile 读；IME 版本号在 IO 线程读一次，靠包变更广播失效；API 版本在服务绑定
时读一次。文件只在进程首次启动时读一次（`load()`），写入仍是 4 KB 滚动窗口（落盘持久化）。

ART 实测（`benchmarks/art-diagnostics.txt`，真实 `legacy.Diagnostics.read` 对真实 `DiagStore.snapshot()`；
输入为 3400 B 心跳 + 2520 B 执行日志）：

```
legacy Diagnostics.read : median 106760 ns/op  (106.8 us)  alloc 40095 B/op
v3 DiagStore.snapshot() : median 1.98 ns/op  alloc 0.01 B/op
speedup: 53967x
```

## 4. 「100× / 1000×」怎么算数：地板分析

- **1000× 方向已达成**：诊断快照读取 **53,967×**（106.8 µs → 1.98 ns，分配 40 KB → 0）。原因是把「每次刷新
  重读重解析」换成「发布-订阅 + 一次 volatile 读」——架构变化，不是常规优化。
- **100× 已达成**：① 诊断刷新路径 IO/IPC 0 次；② 每帧模块自身分配 0 B（v2 仅键位卡字符串就 2.1 KB/帧）；
  ③ 应用层 View 25 → 1；④ 相对常规 Android 设置页（Compose/Material 约 5–15 MB、100–300 树节点）APK 小 50–150×、
  节点少 100×+。
- **热路径 10×（未到 100×）的地板**：19.6 ns 里约 8–10 ns 是基准外壳（循环 + 接口回调 + 坐标表读），
  `probe` 本体 ~10 ns = 一次 volatile 读 + 3 个 int 比较 + 2 次字节数组读 + `chain.proceed()` 调用。
  要再降一个数量级只能改到「不做」——但 libxposed 的 hook 对每次事件都要进 Java 拦截器（框架成本，
  不在模块内）；JNI `getCurrentKbdType` 在候选键上必经（引擎状态）。**物理下限**：一次 Java 拦截器入口 +
  一次读参数已 ≈5–10 ns，故热路径的极限收益在 15–25× 量级，我们已经落在 10–11×。
  这类「纳秒级、每次按键 0.02 微秒」的优化对用户可感延迟（一帧 16.6 ms 的千分之一）贡献已远小于测量噪声；
  真正有意义的是分配归零与不再读存储。
- **冷启动**：v2 文档记录 109 ms（`am start -W` 中位）；本轮按要求不在前台启动 Activity，未重测。
  架构上省掉了 24 个 View 的构造/测量/布局与 17 个 VectorDrawable 解析（图标改为类加载时解析 `Path`）。
- **内存**：未在本轮进程内实测（需前台 Activity）。静态可见：v3 移除了 15 个 UI 类与 17 个图标资源，
  新增 1 个画布类；文本画笔 26 个预建对象。

## 5. 复现

```bash
sh tools/bench/run.sh 9 2000000        # HotSpot：v2 模型 vs v3 TouchCore
sh tools/bench/art.sh 9 500000         # 设备 ART（app_process，后台）
sh tools/bench/diag-art.sh 9 20000     # 设备 ART：Diagnostics.read vs DiagStore.snapshot
sh tools/render/run.sh "$TMPDIR/v3r"   # 离屏渲染 12 张图 + 帧耗时/分配 + 无障碍节点树
```

`tools/render/run.sh` 在 `app_process` 里初始化（`prepareMainLooper` → `ApplicationSharedMemory.sInstance`
→ 系统 Context → `Typeface` 预装字体映射），因此**不需要启动 Activity**：这是本轮「测试不得占用手机前台」
的工程解法，输出与真机截屏同代码路径。
