# Fluent 2（Microsoft Fluent Design System）研究档案

| 元信息 | 内容 |
| :--- | :--- |
| 名称 | Fluent 2（Microsoft Fluent Design System 第二代；Windows 11 的落地实现为 WinUI 3 / Fluent Design） |
| 维护方 | Microsoft（Fluent UI 团队；代码仓库 `microsoft/fluentui`，MIT） |
| 官方地址 | https://fluent2.microsoft.design/ · https://github.com/microsoft/fluentui · https://learn.microsoft.com/windows/apps/design/ |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**：官方设计站点 + 官方 npm 包（`@fluentui/tokens`、`react-button`、`react-tabster`、`react-input`、`react-motion`）逐值核对；标 (B) 为官方文档检索摘要；标「推断」为本报告判断 |
| 版本快照 | `@fluentui/react-components` 9.75.3（npm 元数据 2026-12-24）· `react-theme` 9.2.3 · `@fluentui/tokens` 1.0.0-alpha.25 · `@griffel/react` 1.7.8 · `@fluentui/web-components` 3.3.0 · `@fluentui/svg-icons` 1.1.348 · Fluent UI Android 0.3.16（2026-11-19，B）。版本滚动快，数字以 2026-12-28 快照为准 |

> **一句话**：Fluent 2 是「平静 · 分层 · 体系化」的跨平台企业级设计语言：以 4px 网格、16 档品牌 ramp、三层别名令牌、Griffel 原子 CSS 和 24/32/40 控件档为骨架，用 Segoe UI Variable、4px 圆角、1px 描边与双层阴影维持微软辨识度。
> **读法**：未标注的数值/原则均来自官方页面或官方包源码（A/B）；以「推断：」开头的内容是本报告判断，综合时可推翻。

---

## 1. 身份与定位

- **事实**：Microsoft 的跨平台设计系统，覆盖设计站点（Fluent 2）、令牌包和各平台组件库；官方「Start developing」列出 5 条实现线：Fluent UI React v9（TypeScript + Griffel）、Fluent UI Web Components（FAST Element）、Fluent UI Apple（UIKit/AppKit）、Fluent UI Android（Kotlin）、WinUI 3（Windows）。
- **事实**：前身 Fluent 1（2017，Light / Depth / Motion / Material / Scale 五要素）(B)；Fluent 2 于 2021 年发布 (B)。Windows 11 官方称自己是「Fluent 的 best-in-class implementation」，五原则与七项 signature experiences 均挂在 Fluent 名下。
- **活跃度（A）**：npm 最新发布 2026-12-24（react-components 9.75.3），组件包 `@fluentui/react-*` 约 60 个运行时依赖；Web Components 3.3.0（2026-12-21）；图标包 1.1.348；React v9 的 9.0.0 发布于 2022-06-28（npm 时间戳）。
- **Android 现实**：官方 Android 是 Kotlin 库，同时含 XML 视图与 Compose 控件，Fluent 2 令牌化在 0.3.x 持续推进（2026-11-19 发布 0.3.16，B）；官网 Android 页仍写 API 21+/Compose BOM 2023.06.01，落后于 release notes。
- **推断**：它更像「设计语言规范 + 令牌管线 + 多平台组件实现」的三件套，而非单一 UI 库；移动端不是主战场。对 Android 纯 Canvas 工程而言，可直接拿的是令牌和规则，组件代码约等于零复用。

## 2. 设计哲学与核心理念

**Fluent 2 设计原则（4 条，官方原文，A）**：

| 原则 | 用户想要 | 功能面 | 情感面 |
| :--- | :--- | :--- | :--- |
| Natural on every platform | You want to know what to do. | 布局适配不同屏幕与平台；允许约 **80% 复用原生控件与模式**，把精力留给 signature experiences | 直觉、可预期 → 可靠与信任 |
| Built for focus | You want to stay in the flow. | 技术按人的方式沟通、表现；产品不挡路 | 更少视觉噪音 → 平静、自信 |
| One for all, all for one | You want to be included. | 设计早期纳入不同能力与视角的人 | 被包容 → 归属感 |
| Unmistakably Microsoft | You want to recognize what you're looking for. | 聚焦连接产品的 signature experiences：color / sound / illustration / icons | 「一点个性就够了」 |

- **Windows 11 五原则（A）**：Effortless、**Calm**（"softer and decluttered; it fades into the background… warm, ethereal, approachable"）、Personal、Familiar、Complete + Coherent。
- **七项 signature experiences（A）**：Color、Elevation and layering、Iconography、Materials、Shapes and geometry、Typography、Motion。
- **材料观（A）**：Mica 为不透明动态底材，**只采样桌面壁纸一次**，用于长生命周期窗口背景（base 层）；Mica Alt 加强着色，用于带标签页的标题栏；Acrylic 为半透明材质，只建议用于 transient surfaces（菜单、浮出、轻消失面板）与局部支撑面。二者在关闭透明效果、节电模式、低端机、高对比度下都退化为纯色。
- **推断**：「Calm」在 Fluent 2 里由四件事共同兑现：低饱和中性面 + 单一品牌色 + 细描边 + 克制的阴影/材质；不是靠留白口号，而是靠令牌约束（例如阴影只给浮层、品牌色只占少数面积）。

## 3. 度量体系

**间距（A）**：基准 4px（官方称 "4x system"），为图标对齐与 4px 网格显式保留 2/6/10。

| 设计站点 layout 页 | 0 | 2 | 4 | 6 | 8 | 10 | 12 | 16 | 20 | 24 | 28 | 32 | 36 | 40 | 48 | 52 | 56 |
| :--- | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| React v9 令牌 | none 0 | xxs 2 | xs 4 | sNudge 6 | s 8 | mNudge 10 | m 12 | l 16 | xl 20 | xxl 24 | — | xxxl 32 | — | — | — | — | — |

- **网格（A）**：12 列（可二等分、三等分、四等分、六等分）；断点 small 320–479、medium 480–639、large 640–1023、x-large 1024–1365、xx-large 1366–1919、xxx-large 1920+；最小触摸目标 Web/iOS 44×44、Android 48×48。页面为 LTR 左对齐、RTL 右对齐，慎用居中。
- **圆角（A，v9 令牌）**：none 0 · small 2 · medium 4 · large 6 · xLarge 8 · 2XLarge 12 · 3XLarge 16 · 4XLarge 24 · 5XLarge 32 · 6XLarge 40 · circular 10000px。设计站点 Shapes 页规则：矩形默认 **4px**，**小于 32px** 的形状降到 2px，大/特大组件用 8px 与 12px，导航/标签栏 0；圆角不得造成接触元素之间出现空隙，贴屏幕边缘不圆角；四种形：rectangle / circle / pill / beak。
- **控件高度（A，澄清任务提示）**：React v9 的 `size` 为 **small 24 / medium 32 / large 40**（Input 源码直接给 24/32/40；Button 由 padding 3/5/8 + 行高 16/20/22 + 1px 边框推导得 24/32/40）。**36px 不是 v9 Button/Input 的标准档**；Windows 11 原生标准控件高 32px。Button 默认 `size="medium"`、`shape="rounded"`、`appearance="secondary"`。
- **阴影（A）**：`0 0 A, 0 Y B` 双层（ambient + key），档位 2/4/8/16/28/64：shadow2 `0 0 2px, 0 1px 2px`；shadow4 `0 0 2px, 0 2px 4px`；shadow8 `0 0 2px, 0 4px 8px`；shadow16 `0 0 2px, 0 8px 16px`；shadow28 `0 0 8px, 0 14px 28px`；shadow64 `0 0 8px, 0 32px 64px`；另有 shadow2Brand…shadow64Brand（ambient `rgba(0,0,0,.30)`、key `.25`）。中性阴影色：亮 ambient .12 / key .14，暗 ambient .24 / key .28。
- **Windows 11 抬升值（A）**：Layer 1 · Control 2（pressed 降到 1）· Card 8 · Tooltip 16 · Flyout 32 · Window/Dialog 128，全部配 **1px 描边**；「Windows 用描边而非阴影来勾边」。
- **描边（A）**：strokeWidth thin 1 / thick 2 / thicker 3 / thickest 4（Web）；Shapes 页移动端为 1/2/4/6，端点用圆头，避免平头。

## 4. 色彩与表面

- **调色板结构（A）**：三套 —— neutral（黑、白、灰，承担表面/文字/布局与状态）、shared（30 个共享色族，status 子集：red / green / darkOrange / yellow / berry / lightGreen / marigold；其余给头像、日历、徽标，须克制）、brand（按产品定制）。
- **品牌 ramp（A）**：16 档 **10→160**（10 最深、160 最浅），由 `createLightTheme(brandRamp)` / `createDarkTheme(brandRamp)` 注入。`brandWeb`：80 `#0f6cbd`、70 `#115ea3`、100 `#479ef5`、160 `#ebf3fc`；`brandTeams`：80 `#5b5fc7`；`brandOffice`：80 `#d83b01`。任务提示里的「80→10」应理解为 ramp 两端；**80 是主色档**，不是单向渐变。
- **中性 ramp（A）**：`grey` 2→100 偶数步（2 `#050505`、8 `#141414`、14 `#242424`、16 `#292929`、20 `#333333`、38 `#616161`、44 `#707070`、84 `#d6d6d6`、88 `#e0e0e0`、96 `#f5f5f5`、98 `#fafafa`、99 `#fcfcfc`、100 `#ffffff`），另有 `whiteAlpha` / `blackAlpha` 5–90。
- **别名令牌文法（A）**：`color` + 角色（Neutral / Brand / Compound / Subtle / Status / Palette）+ 属性（Background / Foreground / Stroke）+ 档位 + 状态（Hover / Pressed / Selected / Disabled）；例如 `colorNeutralBackground1`、`colorNeutralBackground1Hover`、`colorBrandForeground1`、`colorNeutralStrokeAccessible`、`colorStatusDangerBackground3`。全局 ramp 是 context-agnostic，别名令牌负责「在什么场景用哪一档」。

| 别名令牌（A） | 亮色 | 暗色 |
| :--- | :--- | :--- |
| NeutralForeground1 / 2 / 3 / Disabled | grey 14 / 26 / 38 / 74 | white / grey 84 / 68 / 36 |
| NeutralBackground1（rest / hover / pressed） | white / grey 96 / grey 88 | grey 16 `#292929` / 24 / 12 |
| NeutralBackground2 / 3 | grey 98 / grey 96 | grey 12 / grey 24 |
| NeutralStroke1 / 2 / Accessible | grey 82 / 88 / 38 | grey 40 / 32 / 68 |
| BrandBackground（rest / hover / pressed / selected） | brand 80 / 70 / 40 / 60 | brand 70 / 80 / 40 / 60 |
| BrandBackground2 / BrandForeground1 / BrandStroke1 | brand 160 / 80 / 80 | brand 20 / 100 / 100 |
| SubtleBackground（rest / hover / pressed） | transparent / grey 96 / grey 88 | transparent / grey 22 / grey 18 |
| StrokeFocus1 / StrokeFocus2 | white / black | black / white |
| NeutralShadowAmbient / Key | `rgba(0,0,0,.12)` / `.14` | `rgba(0,0,0,.24)` / `.28` |

- **交互态（A）**：通用规则 rest→hover→selected 逐级变深（rest 最浅、selected 最深）；Windows 例外，控件交互时变亮。聚焦时控件颜色不变，容器描边加粗。按钮过渡 `transition-duration: durationFaster(100ms)`、`curveEasyEase`，作用属性 background / border / color。
- **暗色策略（A）**：不是亮色反相 —— 品牌色在暗色改用更浅档做前景（brand 100 `#479ef5`）、更深一档做底（brand 70）；底色不是纯黑而是 `#292929`；阴影不透明度提高近一倍。
- **对比度实测（本报告按 WCAG 公式计算，A）**：brand 80 `#0f6cbd` on white **5.38**；brand 80 on grey 98 `#fafafa` **5.16**；brand 100 on dark bg1 `#292929` **5.18**；grey 38 on white **6.19**；grey 14 on grey 98 **14.87**；grey 44 on white 4.95（仅够非正文）。
- **高对比度（A）**：`forced-colors: active` 时焦点伪元素改系统色 `Highlight`；提供 `createHighContrastTheme` / `teamsHighContrastTheme`，高对比令牌全部改写为系统色：Canvas `#000000`、CanvasText `#ffffff`、Highlight `#1aebff`、HighlightText `#000000`、Hyperlink `#ffff00`、Disabled `#3ff23f`、ButtonFace `#ffffff`、ButtonText `#000000`。
- **表面与材质（A）**：Windows 11 应用是两层模型 base + content（content 用低透明度 `LayerFillColorDefaultBrush` 或分段卡片）；Mica 只在 base 层用一次，不得把 backdrop 材料直接加到控件上；Acrylic 分 background acrylic 与 in-app acrylic，禁止把强调色文字放在 Acrylic 上，禁止相邻多块 Acrylic 产生接缝，GPU 开销大、节电模式自动关闭。

## 5. 排版体系

- **字族（A）**：主字体 **Segoe UI Variable**（variable 轴 `wght` 100–700、`opsz` 8–36pt 自动光学尺寸）；权重 Light 300 / Semilight 350 / Regular 400 / Semibold 600 / Bold 700；Web 回退 `'Segoe UI', -apple-system, BlinkMacSystemFont, Roboto, sans-serif`，等宽 `Consolas`，数字 `Bahnschrift`。非拉丁文简体中文走 Microsoft YaHei UI。
- **Windows 11 字阶（A）**：Caption 12/16 small · Body 14/20 text · Body Strong 14/20 semibold · Body Large 18/24 · Subtitle 20/28 display semibold · Title 28/36 · Title Large 40/52 · Display 68/92。Bold 与 Italic **不属于** Windows 字阶（强调用 Semibold）；下限 **14px Semibold / 12px Regular**；全 UI 用 sentence case；每行 50–60 字符；溢出优先省略号，容器明确时才裁切。
- **React v9 / Web 字阶（A）**：`caption2` 10/14 · `caption1` 12/16 · `body1` 14/20 · `body1Strong` 14/20 600 · `body1Stronger` 14/20 700 · `body2` 16/22 · `subtitle2` 16/22 600 · `subtitle1` 20/26（设计站点）或 20/28（v9 `lineHeightBase500`，**两处不一致**）· `title3` 24/32 · `title2` 28/36 · `title1` 32/40 · `largeTitle` 40/52 · `display` 68/92；600 为标题主字重。`fontWeightMedium` 500 有令牌，但字阶表未使用。
- **Android 字阶（A，官方 typography 页）**：Fluent 2 不要求 Android 用 Segoe，改用 **Roboto** 并整体放大：Caption 2 12/16 · Body 2 14/20 · Body 1 16/24 · Title 3 18/24 Medium · Title 2 20/24 Medium · Title 1 24/32 Bold · Large Title 34/44 · Display 60/72。这是「同一语言、按平台调档」的样本：正文比 Web 大 2px。
- **对比契约（A）**：正文 ≥ 4.5:1；大字（≥ 18.5px Bold 或 ≥ 24px Regular）≥ 3:1；图标等非文本 ≥ 3:1；禁用态豁免。
- **推断**：Fluent 的行高偏紧（14/20 = 1.43、20/26 = 1.30），对汉字与中英混排偏挤；照搬字号时行高需加 1–3px，或改用 Android 字阶。

## 6. 组件语法

- **组件清单（A，`react-components` 依赖）**：Accordion、Alert、Avatar、Badge、Breadcrumb、Button（Button / CompoundButton / MenuButton / SplitButton / ToggleButton）、Card、Carousel、Checkbox、ColorPicker、Combobox / Dropdown、Dialog、Divider、Drawer、Field、Image、InfoButton、InfoLabel、Input、Label、Link、List、Menu、MessageBar、Nav、Persona、Popover、ProgressBar、Radio、Rating、SearchBox、Select、Skeleton、Slider、SpinButton、Spinner、SwatchPicker、Switch、Table、TabList、Tag / TagPicker、TeachingPopover、Text、Textarea、Toast、Toolbar、Tooltip、Tree；基础设施含 `react-theme`、`react-motion`、`react-tabster`（focus-visible、roving tabindex）、`react-portal`、`react-positioning`、`react-virtualizer`。
- **appearance 词表（A）**：Button 为 `primary | secondary（默认）| outline | subtle | transparent`，另有 `shape: rounded | circular | square` 与 `size: small | medium | large`；ToggleButton 以 rest=off、selected=on 表达两态。用法规则：一个布局只放一个 primary；若有超过两个同等优先级的按钮，全部改用中性底（secondary）；次要操作用 outline / subtle / transparent 以免界面嘈杂。
- **Button 规格（A，源码）**：medium 最小宽 96px、padding 5px 12px、14/20 Semibold、圆角 4px、1px 描边、最小高 32；small 最小宽 64、padding 3px 8px、12/16 Regular、高 24；large 最小宽 96、padding 8px 16px、16/22 Semibold、高 40。默认底色 `NeutralBackground1`、字 `NeutralForeground1`、边 `NeutralStroke1`；primary 用 `BrandBackground` + `NeutralForegroundOnBrand`；subtle 用透明底 + `NeutralForeground2`。
- **Slot + state 模型（A）**：每个组件导出 `useX_unstable(props, ref)`，返回 `{ state, root, ...slots }`；`state` 承载 appearance / size / disabled / checked 等语义字段，渲染层只做 slot 组装。React v9 全部组件遵循此模式，因此「外观词表 × 尺寸 × 状态」是正交组合，而非逐组件手写样式表。
- **样式机制（A）**：Griffel 原子 CSS —— `makeStyles()` 返回 hook、`mergeClasses()` 合并、`shorthands` 简写、`makeResetStyles` / `makeStaticStyles`；令牌编译为 CSS 变量（如 `var(--colorNeutralBackground1)`），主题切换只需在 `FluentProvider` 上换主题类，组件样式零重算。`createFocusOutlineStyle()` 给 `::after` 画焦点环。
- **推断**：Fluent 的组件语法本质是「语义属性驱动 + 令牌化样式」，这两点可以脱离 React/Griffel 移植到 Java 自绘层（把 appearance / size / state 做成枚举与状态位），而 slot 组合与原子 CSS 本身不必移植。

## 7. 动效规律

- **时长（A，`@fluentui/tokens`）**：`durationUltraFast` 50 · `durationFaster` 100 · `durationFast` 150 · `durationNormal` 200 · `durationGentle` 250 · `durationSlow` 300 · `durationSlower` 400 · `durationUltraSlow` 500（ms）。
- **缓动（A，cubic-bezier）**：`curveAccelerateMax` (0.9, 0.1, 1, 0.2) · `curveAccelerateMid` (1, 0, 1, 1) · `curveAccelerateMin` (0.8, 0, 0.78, 1) · `curveDecelerateMax` (0.1, 0.9, 0.2, 1) · `curveDecelerateMid` (0, 0, 0, 1) · `curveDecelerateMin` (0.33, 0, 0.1, 1) · `curveEasyEaseMax` (0.8, 0, 0.2, 1) · `curveEasyEase` (0.33, 0, 0.67, 1) · `curveLinear` (0, 0, 1, 1)。
- **实际使用（A）**：Button 的状态过渡用 `durationFaster` 100ms + `curveEasyEase`（不是 Decelerate）；组件 hover/按压反馈普遍落在 100–150ms。
- **进入/退出配对（B，官方 Storybook 整理）**：进入 = `durationNormal`(200ms) + `curveDecelerateMid`；退出 = `durationFast`(150ms) + `curveAccelerateMid`。
- **Stagger（A，Fluent 2 motion 页）**：多数场景优先用错峰；只有元素非常多、错峰会拖太久时才不用；重播同一内容时偏移量可编程变化（先大间隔后小间隔）；需计入父级动画时间。
- **减少动态效果（A）**：官方要求「按 WCAG 建议提供 no-motion 设置」；动作短而自然；避免闪烁与突变；把动效限制在焦点元素上；动画承载的信息用 ARIA live region 等替代。React v9 预览遵守 `prefers-reduced-motion`，`@fluentui/react-motion` 导出 `motionTokens`、`createMotionComponent`、`createPresenceComponent`、`PresenceGroup` 等。
- **推断**：Fluent 的曲线命名（Accelerate 用于退出、Decelerate 用于进入）比 Material 的 Emphasized/Standard 更直白，适合直接映射到 Android `PathInterpolator`；注意 `curveDecelerateMid` (0,0,0,1) 与现有 `(0.2,0,0,1)` 很接近，而 `curveDecelerateMax` (0.1,0.9,0.2,1) 更「猛起长停」，适合作面板入场。

## 8. 信息密度与信息架构

- **密度（A）**：React v9 **没有** `density` prop 或 compact 模式；默认即舒适密度（控件 32px、正文 14px、间距 8–16px）。唯一官方「密度」实现是 Power Apps 模型驱动应用：Comfortable（默认）/ Cozy / Compact 三档，只改 4 个间距令牌（`spacingVerticalS/M/L`、`spacingHorizontalL`），其他令牌、字阶、控件尺寸、图标、命中区全部不动，且不作为公开 API。固定行高/虚拟列表组件需额外处理。
- **结构模式（A）**：设计站点没有顶层「页面模板」目录；模板放在 Teams UI Templates（Dashboard、Data visualization、Filter、Form、List、Task board）与 Power Apps canvas 屏幕模板（B）。v9 侧用 Nav / Drawer 做导航，Card 做分组，Dialog / Popover / TeachingPopover 做临时层，MessageBar / Toast 做反馈。
- **推断**：Fluent 的默认舒适密度是「桌面 pointer 优先」的：32px 控件 + 14px 正文。手机 411dp 触控场景应取它的 large 档（40px）做按钮、medium（32px）做分段/输入，再把行高抬到 ≥ 48–56dp，而不是照搬 32。

## 9. 可访问性

- **标准与对比（A）**：官方称组件「meet or surpass **WCAG 2.1 AA**」；正文 4.5:1、大字 3:1、非文本/图标 3:1；禁用控件不要求对比；内容在 **400% 缩放**下不得横向滚动，按 **320px** 断点设计，文字放大 **200%** 不裁切。
- **焦点（A）**：`createFocusOutlineStyle` 默认 = **2px 实线外环**，色 `colorStrokeFocus2`（亮黑 / 暗白）、圆角 `borderRadiusMedium`(4px)、默认向外偏移一个线宽；`colorStrokeFocus1`（亮白 / 暗黑）是内圈对比色令牌；Button 自身用 `border-color: colorStrokeFocus2` + **1px 内阴影** + 2px 透明 outline（给 forced-colors 留位）。`forced-colors: active` 时焦点色换系统 `Highlight`。焦点顺序按「z」字形从左到右、从上到下；关闭临时层后焦点不得丢失。
- **键盘（A）**：按 WAI-ARIA authoring practices 设计纯键盘路径；v9 用 `react-tabster` 统一处理 focus-visible 与 roving tabindex。**屏幕阅读器（A）**：设计规格须写明 focus order、屏幕阅读器标注与语义结构，为视觉媒体提供 alt 文本。
- **触摸目标（A）**：Web / iOS 44×44，Android 48×48（layout 页）。**高对比（A）**：见 §4 的系统色映射。**减少动态（A）**：见 §7。
- **推断**：Fluent 2 文档停在 WCAG 2.1 AA，未覆盖 2.2 新增项（2.4.11 Focus Not Obscured、2.5.8 Target Size 24×24、2.5.7 Dragging）；本项目要 AA+ 时需自行补：底部帮助面板不得遮挡焦点、分段/开关拖拽需有单点替代、所有目标 ≥ 24dp（Fluent 的 44/48 已更严）。

## 10. 反模式

- **官方明令（A）**：同一应用叠加多处 Mica/Acrylic；把 backdrop 材料加到控件本身；在大面积背景上用 desktop acrylic；相邻多块 Acrylic；在 Acrylic 上放强调色文字或超链接；用阴影做装饰；一个布局多个 primary；全部大写；用 Bold 作强调（Windows 用 Semibold）；用 Italic；共享色/状态色当装饰；只靠颜色传达信息；元素接触处或屏幕边缘做圆角；正文字号低于 12px Regular / 14px Semibold。
- **推断（工程与移动端）**：
  1. 把 `#0f6cbd` 当唯一品牌色直接铺大面积 —— Fluent 自己规定品牌色只用于按钮、CTA、选中态，其余交给中性灰。
  2. 把 14px/20 行高 + 32px 控件照搬到 411dp 触屏 —— 密度过高、命中区不足。
  3. 自绘时逐组件手写颜色 —— 绕过别名令牌会让暗色/高对比必然漏改（Fluent 用 3 层令牌正是为防止这一点）。
  4. 直接抄双色 focus ring 却忘了高对比替换 —— 在强对比主题下外环可能不可见。
  5. 用单一 `elevation` 阴影给所有卡片 —— Fluent 的低档阴影只有 2–4px 模糊，高档只给底栏与弹窗，混用会「全屏浮起」。

## 11. 工程代价

- **Griffel（A）**：运行时原子 CSS-in-JS，`makeStyles` 在渲染时插入 style 节点、生成哈希类名；同时提供构建期零运行时方案 `@griffel/babel-preset`（1.9.2）与 `@griffel/webpack-loader`（2.2.31）做 AOT 提取；SSR 用 `createDOMRenderer` + `RendererProvider`。`@griffel/react` 解包 67 KB，`@griffel/core` 486 KB。
- **包体积（A，npm 解包体积）**：`@fluentui/react-components` 2.27 MB（仅 17 个入口文件，实际代码在 60 个依赖包）；`react-button` 1.08 MB；`react-input` 0.36 MB；`@fluentui/tokens` 0.88 MB；`react-motion` 0.33 MB；`react-provider` 0.33 MB。peer 依赖 `react`、`@types/react`（≥16.14 <20）。对 105 KB 的纯 Java APK 而言不可引入，只能「读规范、搬数值」。
- **跨平台一致性 vs 平台原生（A）**：官方原则明文允许 80% 复用原生控件；排版页给 Android 单独一套 Roboto 字阶（正文 16 而非 14）；Shapes 页要求移动端遵循 iOS/Android 圆角规范。一致性落在「令牌语义 + 品牌时刻」，不是像素对齐。
- **自绘实现难度（推断）**：
  - 低：令牌常量表、spacing/radius/stroke 数值、cubic-bezier → `PathInterpolator`、focus ring、stagger、state 层。
  - 中：双层阴影（Android `Canvas` 只有单层 `setShadowLayer`，要么画两次、要么退化为单层近似、要么预渲染 9-patch；低端机与 120Hz 下避免逐帧重绘阴影）。
  - 高：Mica / Acrylic（需 RenderEffect 模糊 API 31+，且普通应用无法采样壁纸）；Fluent 的圆形/胶囊/多 slot 嵌套组件在自绘层需要自己写状态机。结论：只借材质哲学（低对比分层 + 细描边），不借真实模糊。

## 12. 审美取向

- **一句话气质**：克制、安静、略带云母质感的企业级桌面秩序 —— 低饱和中性面上一抹微软蓝，细描边与轻阴影分层，字号小而准，一切为内容让路。
- **三个关键词**：**Calm（平静）** · **Layered（分层）** · **Systematic（体系化）**。
- **一眼认出**：Segoe UI Variable 的 Semibold 标题 + 14px 正文；`#0f6cbd` 微软蓝；4px 圆角矩形 + 1px 描边；ambient+key 双层柔影；蓝黑/白黑双色 2px 焦点环；圆角线性与填充成对的 Fluent 图标；Windows 11 的云母底与 Mica/Acrylic 半透明层。

---

## 13. 对下滑快捷键设置页的可借鉴清单

对照现状（`docs/design.md` 2.0「纸墨仪」：16dp 页边距、20dp 圆角卡片、14.5sp 行标题、单层 1.5dp 投影、按压仅叠 5%/8%、单一缓出曲线）。

1. **三层令牌（ramp → alias → component）**
   - 借什么：Fluent 的「全局 ramp + 上下文别名 + 组件只读别名」结构，及 `color<Role><Property><State>` 命名文法（rest / hover / pressed / selected / disabled）。
   - 怎么落到自绘设置页：`Palette.java` 从 ~16 个直出令牌扩为「纸/墨/赭各 6–8 档 ramp」+「37 个别名（fg / mutedFg / surface / surfacePressed / border / borderFocus / primary / primaryPressed / onPrimary / toggleOff…）」；组件只读别名；`PaletteTest` 增加 pressed/selected/disabled 三态对比契约（亮暗各一组）。
   - 风险：令牌翻倍后 `onDraw` 仍须零分配 —— 别名在 `Palette` 构造时解析成 `int` 字段，不查 Map；禁用态对比豁免要在测试里显式写明。

2. **交互五态：亮色 rest→hover→selected 变深，focus 不改色只加粗描边**
   - 借什么：Fluent 的状态差分法（selected 是独立档，pressed 比 selected 更深；focus = 2px 环）。
   - 怎么落到自绘设置页：给所有可点行、`PillButton`、`SegmentedRow`、`ToggleRow` 统一 `stateLayer` 叠加顺序：pressed > selected > rest；分段选中 = `accentSoft` 底 + `accentLine` 描边 + `primaryFg` 字，而不是只填赭石；按压叠色从「亮 5% / 暗 8%」提高到可感知的两级（如 6% / 12%）。
   - 风险：手机无 hover，按下即 pressed；selected 与 pressed 必须肉眼可分，否则分段滑块按下时像被取消选中。

3. **双色 2px 焦点环（Focus2 外环 + Focus1 内环）**
   - 借什么：`colorStrokeFocus1/2` 的亮黑-暗白反相双色焦点环，2px 线宽、4px 圆角、向外偏移。
   - 怎么落到自绘设置页：在 `Ui.java` 写一个 `drawFocusRing(canvas, rectF, radius, focused)`：外 2dp `focusOuter`（亮 `#000` / 暗 `#fff`）+ 内 1dp `focusInner`（亮 `#fff` / 暗 `#000`），offset 2dp；所有自绘 View 在 `onFocusChanged` 后调用，并保留 `contentDescription` / `stateDescription`。
   - 风险：触摸主路径几乎不触发焦点环，测试需用外接键盘或 `uiautomator` 焦点演练；环会与 20dp 卡片圆角/选中描边重叠，需约定层级：focus > selected > pressed，且帮助面板打开时不得遮挡焦点目标。

4. **4px 基准 + 24/32/40 控件三档**
   - 借什么：spacing ramp（4/8/12/16/20/24/32）与 size 三档（small 24 / medium 32 / large 40），替换「魔数」。
   - 怎么落到自绘设置页：分段高 30dp → **32dp**（medium）；按钮 40dp = large；行高 56dp = 16 + 32 + 8 或 16 + 24 + 16 的 ramp 组合；卡片内边距 16dp；图标与文字间距用 8 / 12；`Ui.java` 只暴露 ramp 常量。现有 16dp 页边距与 40dp 按钮保持不变。
   - 风险：30→32dp 分段、开关 42×25 会让已有截图全部变化，需重跑真机 `acceptance`；Fluent 的 Web 行高（20/22/26）偏紧，中文字号 14.5sp 下行高至少 20–22dp，不要硬套 `lineHeightBase300 = 20px`。

5. **动效对偶：进入 Decelerate、退出 Accelerate、状态过渡 EasyEase**
   - 借什么：`durationNormal` 200ms + `curveDecelerateMid`(0,0,0,1) 进入，`durationFast` 150ms + `curveAccelerateMid`(1,0,1,1) 退出；小状态过渡 `durationFaster` 100ms / `durationFast` 150ms + `curveEasyEase`(0.33,0,0.67,1)。
   - 怎么落到自绘设置页：帮助面板进入 200ms `curveDecelerateMax`(0.1,0.9,0.2,1)、退出 150ms `curveAccelerateMid`；诊断展开 200ms DecelerateMid、收起 150ms AccelerateMid；开关与分段滑块 150ms `curveEasyEase`（现 240ms 可保留但曲线换掉）；按压反馈 100ms。`Ui.java` 把 `(0.2,0,0,1)` 一条曲线拆成 4 个 `PathInterpolator` 常量。
   - 风险：`ValueAnimator.areAnimatorsEnabled()`（系统移除动画）与「过渡动画缩放 0」两处都要判；被取消的动画必须在 `onDetachedFromWindow` 取消，否则离屏仍在跑；曲线变化会改变 520ms 键位下滑演示的节奏，需保留现有演示状态机只替换插值器。

6. **elevation = 双层柔影 + 1px 描边，按层分配档位**
   - 借什么：Fluent 的 ambient + key 双阴影（`0 0 2px` + `0 Y B`）与「描边 + 阴影并存」；Card 用 shadow2/4，底栏/浮层 shadow28，弹窗 shadow64；暗色阴影更重。
   - 怎么落到自绘设置页：`CardLayout` 保留 1px 描边，投影由「亮 1.5dp 单层」改为极轻双层近似（亮：ambient 0/0/2dp 6% 黑 + key 0/1dp/2dp 12% 黑；暗：提高到 12% / 24%）；`HelpSheet` 顶缘用 shadow28 档（8dp + 14dp 两段模糊）；`SnackbarView` 改 1px 描边 + shadow8，不叠模糊。
   - 风险：`Paint.setShadowLayer` 只支持一个模糊半径，双层需画两次（成本×2）或离屏预渲染成 `Bitmap`（主题切换才重建，符合现有约束）；低端机上避免给列表每一行加阴影，只在卡片/浮层用。

7. **appearance 词表 + 一屏一个 primary**
   - 借什么：`primary / secondary / outline / subtle / transparent` 五档与「每个布局只有一个 primary；超过两个同等优先级就都用中性底；次要操作用 outline/subtle/transparent」。
   - 怎么落到自绘设置页：`PillButton` 增加 `appearance` 枚举：主操作（如「重新查询」/「复制诊断」二选一）用 primary（赭石底 + `primaryFg`）；次操作 outline（1px `border`）；「更多」里三行与帮助按钮用 subtle / transparent；`ActionRow` 整行 = subtle（透明底，按压时 `muted`）。`PaletteTest` 按 appearance 建对比矩阵：文字 ≥ 4.5、图标 ≥ 3、禁用豁免。
   - 风险：赭石是唯一强调色，一屏出现两个赭石实心块会失去焦点；subtle 行的按压态必须明显（`muted` 底 + 100ms），否则用户不知道点中了。

8. **暗色不是反相 + 高对比令牌集**
   - 借什么：暗色用更浅的品牌档做前景、更深的品牌档做底，底色用 `#292929` 而非纯黑，阴影加重的做法；以及 `forced-colors` 下切系统色令牌、去掉阴影的思路。
   - 怎么落到自绘设置页：暗色赭石前景沿用 `#E3A95E`、底沿用现有深赭；补一个「高对比」分支：监听 `AccessibilityManager.isHighTextContrastEnabled()` 时换成 `bg #000`、`card #000`、`fg #fff`、`border #fff` 2px、去阴影、强调色提升到 ≥ 7:1（赭石需提亮），焦点环改 `Highlight` 青 `#1aebff`。
   - 风险：Android 没有 Windows forced-colors 的全局替换机制，`isHighTextContrastEnabled()` 覆盖有限，需自建开关或仅在检测到时切换；高对比下 2px 描边会让 26 键键位图变挤，需要重排描边策略（只描外框）。

---

## 14. 来源

- https://fluent2.microsoft.design/design-principles/ （4 原则原文）
- https://fluent2.microsoft.design/layout · /typography · /color · /elevation · /shapes · /motion · /accessibility （度量、字阶、色彩、阴影、形状、动效、无障碍）
- https://fluent2.microsoft.design/components/web/react/core/button/usage （appearance 用法、一屏一个 primary）
- https://learn.microsoft.com/en-us/windows/apps/design/design-principles · /signature-experiences/layering · /typography · /geometry · /style/mica · /style/acrylic （Windows 11 原则、抬升、字阶、圆角、Mica、Acrylic）
- `@fluentui/tokens@1.0.0-alpha.25`（`global/durations.js`、`global/curves.js`、`global/borderRadius.js`、`global/spacings.js`、`global/fonts.js`、`global/strokeWidths.js`、`global/colors.js`、`alias/lightColor.js`、`alias/darkColor.js`、`alias/highContrastColor.js`、`utils/shadows.js`、`global/typographyStyles.js`、`global/brandColors.js`、`utils/createLightTheme.js`）
- `@fluentui/react-button@9.11.4`（`useButtonStyles.styles.js`、`useButton.js`）、`@fluentui/react-input@9.8.10`（`useInputStyles.styles.js`）、`@fluentui/react-tabster@9.26.20`（`focus/createFocusOutlineStyle.js`）、`@fluentui/react-motion@9.16.6`（`lib/index.js`）、`@fluentui/react-components@9.75.3`（`package.json` 依赖表）、`@griffel/react@1.7.8` README
- https://storybooks.fluentui.dev/react//llms/motion-tokens.txt ；npm registry 元数据（2026-12-28 查询）
