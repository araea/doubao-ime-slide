# 设计系统 · 「墨衡」v3

设置页与图标的设计规范。键盘本体由豆包 native 绘制，模块不改它的渲染。

> 完整档案在 [`design/`](design/charter.md)：26 份体系研究 → [综合](design/synthesis.md) → [纲领](design/charter.md)
> → [令牌](design/tokens.md) / [排版](design/typography.md) / [动效](design/motion.md) / [组件](design/components.md)
> → [可访问性报告](design/accessibility.md) / [性能报告](design/performance.md) / [方案对比](design/directions.md)
> / [验收映射](design/verification.md)。本文件是给改代码的人看的执行摘要。

## 1. 定位与原则

**一把看得见的手势尺**：把「触发线 / 死区 / 钩子 / 动作通道」这些看不见的判定，画成可读、可拨、可试的刻度。

1. **一屏一结论**：状态卡是唯一高强调元素；异常时整卡着色，副标题第一句就是下一步动作。
2. **刻度即语言**：手势卡里的标定尺（0→90px、死区带、触发带、弹簧触发线）是签名元素；分组标题前的
   2dp 赭石刻度是母题；刻度标注永远是等宽数字（`死区 12px` / `触发 60px`）。
3. **三种声音的排版**：宋体给结论、黑体给界面、等宽给数据。不打包字体（系统字族三声部）。
4. **只有信号才动**：呼吸环、手指演示、触发线滑动、按压/开关/分段滑块、展开与提示条。页面无入场动画。
5. **快是设计的一部分**：整页一块画布、一个 View、一次测量；模块自身绘制零分配；刷新零 IO；热路径 10×。
6. **可预期**：按下即反馈、释放才生效、滑出即取消、可撤销、无二次确认。

## 2. 色彩令牌（`ui/Palette.java`）

亮 = 宣纸、暗 = 墨夜；唯一信号色赭石。文字三级（`fg` / `fg2` / `fg3`）、表面三层（`bg` / `sheet` / `field`）、
两条线（`line` 装饰发丝线 / `controlLine` 控件边界 ≥3:1）。全部色值与对比度矩阵见
[design/tokens.md](design/tokens.md) §2–§4；`PaletteTest` 锁定亮暗各 11 组契约。

## 3. 排版与网格（`ui/Tokens.java`、`SettingsSurface.Txt`）

- 4dp 网格；间距 4/8/12/16/20/24/32；页面左右 16dp、内容最大 560dp 居中；卡片圆角 24 / 内边距 20。
- 字阶：宋体结论 24 / 页标题 19 / 帮助 22；黑体 14.5 行标题 / 13 正文 / 12 说明 / 11.5 分组标签（+0.10em）；
  等宽 10.5–11.5（版本、时间、刻度、诊断值），统一 `tnum`。
- 单行文本在 `relayout()` 里预省略；多行用 `StaticLayout`。详见 [design/typography.md](design/typography.md)。

## 4. 布局与组件

自上而下（内容坐标，px 由 dp × density 得出）：

1. **顶栏**（56dp）：品牌印 32dp（墨底纸箭 + 赭石点；暗色反相）+ 宋体 19sp「下滑快捷键」+ 版本小胶囊 +
   帮助圆钮（视觉 40dp，命中 48dp）。
2. **状态卡**：状态点（运行中带 2.4s 呼吸环）+ 宋体 24sp 结论 + 等宽相对时间 + 副标题 + 发丝线 +
   三列指标（钩子 / 动作通道 / 最近快捷键，等宽、第三列赭石）。正常态点按 = 重新查询；异常点按 = 帮助。
3. **手势卡**：26 键比例键位图（3 行 10/9/7；映射键浅赭底 + 动作图标；选中键赭石底）+ **标定尺**
   + 说明行（`C 复制` / `向下滑 · 松开触发`）+ 原生提示行。点键选中并演示；**按住映射键向下拖**可试手势。
4. **偏好卡**：4 行 × 64dp——震动反馈（开关）、下滑灵敏度（稳 / 标准 / 灵敏分段，可撤销）、
   详细日志（开关）、外观（自动 / 浅色 / 深色分段）。分段行窄屏或大字号自动折两行。
5. **诊断卡**：折叠只露状态点 + 结论 + 「详情」；展开 8 行等宽明细 + 「重新查询」「复制诊断」两个 44dp 按钮。
6. **更多卡**：使用说明与常见问题 / 检查更新（值 + 刷新图标）/ GitHub 仓库。
7. **页脚**：等宽 10.5sp。
8. **帮助面板**（浮层）：底部滑出，顶部圆角 28，手柄，三段正文 + 三个外链；可下拉关闭、返回键关闭。
9. **提示条**（浮层）：反色胶囊；纯确认 4s、带操作 6s（如「灵敏度：灵敏 · 撤销」）。

组件状态矩阵、命中区、文案契约见 [design/components.md](design/components.md)。

## 5. 动效（`ui/Spring.java`、`Tokens`）

- 时间驱动：按压 90/180ms、颜色 180ms、箭头 260ms、提示条 200/160ms、示教 560ms（延迟 420ms）、呼吸环 2400ms。
- 弹簧（阻尼比 / 刚度）：空间 0.8/380（滑块、面板、标记、提示条）、效果 1.0/600（开关拨杆）、
  快落 1.0/900（按压）、轻缓 1.0/300（诊断展开）。单一帧循环推进；可打断；减少动态效果下全部直接落终态。
- 详见 [design/motion.md](design/motion.md)。

## 6. 图标与品牌

- 13 个 Lucide 线性图标内联在 `ui/Glyphs.java`（24 视框、1.9 描边、圆头），类加载时解析成 `Path`，不占资源。
- 应用图标：墨夜底 `#10141A` + 宣纸色圆角印 + 墨色向下箭头 + 赭石信号点（与页内品牌印同一造型）。

## 7. 无障碍

- 对比度契约（`PaletteTest`）；48dp 命中下限；虚拟无障碍节点 11/14/4 个（`AccessibilityNodeProvider`）；
  焦点环、悬停探索、滚动动作、状态播报；不靠颜色单独承载信息；1.3× 大字号不破版。
- 报告：[design/accessibility.md](design/accessibility.md)。

## 8. 性能（摘要，详见 [design/performance.md](design/performance.md)）

| 指标 | v2 | v3 |
| :--- | ---: | ---: |
| 诊断快照读取（ART） | 106.8 µs / 40 KB | **1.98 ns / 0 B（53,967×）** |
| 热路径未映射键按下（ART） | 199.4 ns | **19.6 ns（10.2×）**，分配 16 B → 0 |
| 应用层 View | 25 | **1** |
| 每帧模块自身分配 | 键位卡 2.1 KB/帧 | **0 B** |
| 单页整帧（ART 软件 Canvas） | — | 1.6–2.6 ms |
| APK | 105 KB | **99 KB** |

## 9. 代码索引

```
app/src/main/java/app/xuan/doubaoslide/           核心 15 类
  XposedEntry    入口（按包名注入、跨 ClassLoader 去重、装配、挂查询监听）
  BoardGuard     棋盘守卫：MethodHandle 读 getCurrentKbdType，只在候选键上调用
  SlideHook      钩 nativeTouch：action 一个参数分流 → TouchCore → 补发/动作/定时器
  TouchCore      v3 判定核心：probe 查表 / 状态机 / 定长补发缓冲（纯 Java，零分配）
  TouchPlan      键盘几何编译：rowAt[h] + action[3w] 查表（与 v2 浮点几何逐像素等价）
  HookSignature  nativeTouch 5/6/7 参签名契约
  Geometry       26 键浮点几何（标定来源 + 调试日志 + 编译 TouchPlan 的公式）
  Actions        动作层：int 动作 id、预解析资源 id、InputConnection + 剪贴板兜底、触感
  Log            运行时开关（监听器更新 volatile，热路径不读配置）+ 诊断上报
  Config         存储契约（prefs 名、键、默认值、灵敏度、窗口、诊断 extras/令牌）
  DiagStore      诊断内存权威快照（volatile 发布）+ 4KB 滚动文件写穿/重建
  Diagnostics    诊断展示规则（时间、相对时间、失败分类、摘要）
  DiagReceiver   诊断接收端（令牌校验 → DiagStore.ingest）
  SettingsActivity 设置页宿主：窗口/外观/服务/prefs/ping/版本缓存/Model 组装
  UpdateChecker  读取镜像 latest.json（仅点按时）

app/src/main/java/app/xuan/doubaoslide/ui/       设计层 5 类
  SettingsSurface  单画布设置页（布局、绘制、触摸、弹簧帧循环、虚拟无障碍 Provider）
  Palette          色彩令牌（亮 宣纸 / 暗 墨夜）+ 对比度计算
  Tokens           非颜色令牌（间距/圆角/尺寸/字阶/时长/弹簧）
  Spring           一维弹簧积分器（阻尼比 + 刚度）
  Glyphs           Lucide 路径解析与绘制（13 个图标）

app/src/test/java/                                88 项：
  TouchCoreTest 39 + TouchPlanTest 6 + GeometryTest 12 + HookSignatureTest 10
  + DiagStoreTest 7 + DiagnosticsTest 3 + ui/PaletteTest 6 + ui/SpringTest 5
```
