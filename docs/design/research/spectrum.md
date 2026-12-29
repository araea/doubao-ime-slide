# Adobe Spectrum（Spectrum 2）研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Adobe Spectrum（当代版本 Spectrum 2，简称 S2） |
| 维护方 | Adobe（Spectrum 设计系统团队；开源部分 Apache-2.0） |
| 官方地址 | 文档 https://spectrum.adobe.com · React https://github.com/adobe/react-spectrum · Web Components https://github.com/adobe/spectrum-web-components · Token 数据 https://github.com/adobe/spectrum-design-data · 旧 CSS https://github.com/adobe/spectrum-css（已归档） |
| 研究日期 | 2026-12-28 |
| 证据等级 | A（高）：官方文档原文 + 官方 npm 包解包实测 + GitHub 仓库页；推断标【推断】，仅见搜索摘要未见原文标【摘要】 |

证据说明：实测包为 `@adobe/spectrum-tokens@15.9.1`、`@spectrum-css/tokens@16.0.2`、`@spectrum-css/vars@9.0.8`（解包后 jq/grep 取数）。react-spectrum 部分文档页为 JS 渲染，组件选项名取自官方 SWC/RSP 页面与搜索索引摘要；GitHub REST API 被限流，仓库计数取自仓库页面。

## 1. 身份与定位

- Adobe 设计系统。官方定义：“Spectrum is Adobe’s design system — a shared foundation for creating experiences across every product and platform”。S2 定位原文：“more approachable, expressive, and adaptable for the next generation of Adobe experiences”，同时在 color、typography、layout、icons、states、components 六个基础域更新。
- 演化：2023-12-12 博文公布 Spectrum 2（“the most significant update to our design system yet”，三大改进见 §2）；`@react-spectrum/s2` 2024-08 发 0.3.0，2025-12-16 发 1.0.0，2026-12-02 发 1.9.0（累计 674 个版本，含每日 nightly）。
- 官网 2026-09-30 上线 “Spectrum Hub 1.0”（what's new 页），按平台组织文档；首页（2026-12-28）称 React 与 Web Components 为 beta，iOS、Android 等 “coming”；S2 “began on the web and continues across native mobile and desktop platforms”。
- “三件套”已分化为四层：

| 层 | 包 / 仓库 | 版本（发布日期） | 角色 |
| :--- | :--- | :--- | :--- |
| 行为与无障碍 | `react-aria`（+ `react-aria-components`） | 3.54.0（2026-12-02） | 50+ 无样式组件与 hooks；WAI-ARIA APG 语义、键盘、焦点、i18n |
| 状态逻辑 | `react-stately` | 3.52.0（2026-12-02） | 跨平台状态 hooks |
| S1 组件 | `@adobe/react-spectrum` / `@react-spectrum/provider` | 3.47.8 / 3.11.1 | React Spectrum v3（Spectrum 1 视觉） |
| S2 组件 | `@react-spectrum/s2` | 1.9.0（2026-12-02） | Spectrum 2 组件；约 86 个组件/原语导出 + 4 个数据 hooks |
| 旧 Web CSS | `@spectrum-css/*`（84 个组件目录）、`@spectrum-css/tokens` | tokens 16.0.2（2025-06-11） | 独立版本化 CSS 包；仓库 2026-10-13 归档（read-only），官方指向 SWC |
| Web Components | `adobe/spectrum-web-components`（`1st-gen` + `gen2`） | — | CSS 实现的后继者，正在向 gen2 / S2 迁移 |
| Token 数据 | `@adobe/spectrum-tokens` | 15.9.1（2026-11-22） | JSON（schema 在 opensource.adobe.com/spectrum-design-data）；91 个文件、2724 条 |

- 活跃度（2026-12-28）：react-spectrum 16.2k stars / 1.7k forks；spectrum-css 1.3k stars / 214 forks（归档前 4617 commits）；SWC 1.6k stars。React 侧每月多次发布，token 包持续更新；S1 的 `.spectrum--legacy`、`.spectrum--express` 在 S2 中标为 deprecated。

## 2. 设计哲学与核心理念

1. **四原则**：rational、human、focused、collaborative（illustration 页原文 “the Spectrum 2 principles: rational, human, focused, and collaborative”）。
2. **三个转向**（2023 发布博文原文）：more inclusive and accessible；more approachable and expressive；more “at home” on any platform。视觉上 “lighter, bolder, and rounder”、“strokes were a bit thicker”、“colors were brighter”；S2 以 Adobe Express 主题为起点（“the Express theme became our starting point”）。
3. **Attention hierarchy（S2 核心概念）**：“Another way to think of attention hierarchy is as a way to manage the ratio of signal-to-noise in an experience.”；“High attention elements show a primary area of focus…”、“Low attention elements blend into the background…”；“As a general rule, only one element or group of elements should have high attention on a page.” 博文称 S2 移除了常见控件里多余的 highlight color，只留给 “the most high-action moments”。
4. **Dynamic contrast / brightness / density**：用 adaptive palettes 实时生成可达对比色；支持多种色觉障碍；用户可调 dark mode、density、contrast（“give users a choice about how they want their interface to look”）。
5. **Token 分层与语义链**：primitive/global（`blue-800`、`gray-100`）→ semantic（`accent-background-color-default`、`negative-content-color-default`、`container-padding-medium`）→ component-specific（`tooltip-maximum-width`）；另有 platform tokens。命名顺序 “purpose/structure → property → direction/option/state”（如 `accent-background-color-hover`）；别名链 `blue-900` → `accent-color-900` → `accent-content-color-default`。
6. **暗色不是反相**：亮色 two-tone pairing 用 “100 index for background + 900 index for content”；暗色用 700–1200 按亮度/饱和度选；“tokens guaranteed to meet or exceed WCAG contrast minimums when placed on background layer colors”；“Do not use color functions to modify Spectrum colors”。

> 纠偏：任务背景里的「clear, light, adaptable」未在任何官方页面找到并列原文。官方对应措辞是三处：“more approachable, expressive, and adaptable”（introduction）、“lighter, bolder, and rounder / clearer visual hierarchy”（博文）、图标 “clean, friendly, adaptable, playful and familiar”（博文）。引用时请用官方措辞。

## 3. 度量体系

| 维度 | Spectrum 1（`@spectrum-css/vars@9.0.8` 实测） | Spectrum 2（`@adobe/spectrum-tokens@15.9.1` 实测） |
| :--- | :--- | :--- |
| 基准 | 8px（`size-100`=8px）；`spectrum-global-dimension` 分 medium（桌面）/ large（移动）两档，large = ×1.25 | 无固定基准；`spacing-100`=8px，几何级数向 2/4/8/16 取整；尺寸另有 desktop/mobile 两套（mobile = ×1.25） |
| 尺寸阶 | static-size：50=4 / 75=6 / 100=8 / 150=12 / 200=16 / 250=20 / 300=24 / 400=32 / 500=40 / 600=48 / 700=56 / 800=64 / 900=72 / 1000=80 px | `spacing-*`：25=1 / 50=2 / 75=4 / 85=6 / 100=8 / 200=12 / 300=16 / 350=20 / 400=24 / 500=32 / 600=40 / 700=48 / 750=56 / 800=64 / 900=80 / 1000=96 px；`size-*`：50=2 / 75=4 / 100=8 / 200=12 / 300=16 / 400=24 / 500=32 / 600=40 / 800=64 / 1000=96 / 1200=144 / 1600=352 px |
| 圆角 | alias：small 2 / regular 4 / medium 8 / large 16 px（取 size-25/50/100/200） | small-default 4 / medium-default 8（默认，多数控件与小卡）/ large-default 10（中大型卡片、面板、工具栏）/ extra-large-default 16（对话框）/ full = 高÷2（Button、avatar、FAB、search）；原始阶 0/3/4/5/6/7/8/9/10/16 px，Major Second 1.125 |
| 边框 | — | 100=1px、200=2px（多数语境默认，也是 focus ring 宽度）、400=4px |
| 组件高度 | — | `base-height` desktop→mobile：XS 20→25 / S 24→30 / M 32→40 / L 40→50 / XL 48→60 / 2XL 56→70 / 3XL 64→80 px |
| 组件尺寸 | S / M / L / XL | XS / S / M / L / XL（默认 M；“use sparingly”；个别组件无 XS，如 number field 为 S–XL） |

- 为什么不用固定网格（layout-spacing 原文）：间距要 “grow with the elements around it”；“linear scales lose differentiation at larger values”（4→8 易辨，72→80 几乎不可辨）；“human perception doesn't measure space in fixed increments”；同时 “If you're used to an 8 px grid, these will feel recognizable.”
- Container padding：spacing-100 8px（xs 卡片）/ 200 12px（高密度面板、小卡）/ 300 16px（中卡）/ 400 24px（大卡、对话框）/ 500 32px（桌面对话框）/ 600 40px（takeover）。
- 圆角规则：一般不用尖角（例外如 slider / progress-bar 填充）；嵌套 “outer radius − gap = inner radius”；小控件小圆角；focus ring 同公式。
- 【纠偏】任务背景的「4px 基准」不成立：S1 是 8px 基准，S2 明确反对固定网格；「radius 2/4/8/10/round」是两代混合：2 只在 S1 small，10 是 S2 large，S2 实际档位为 4/8/10/16/full。

## 4. 色彩与表面

- **色阶**：`color-palette.json` 441 条。gray 25/50/75/100–900（+1000）；13 个色相 blue/red/orange/yellow/chartreuse/celery/green/seafoam/cyan/indigo/purple/fuchsia/magenta 及 brown/cinnamon/pink/silver/turquoise，每族 100–1400（v6；v5 为 400–700）；另有 `static-*`、`transparent-*`。每族亮暗两值，token 包内还存在 `wireframe` 色集。gray 实测（tokens 15.9.1，rgb）：

| 阶 | 25 | 50 | 75 | 100 | 200 | 300 | 400 | 500 | 600 | 700 | 800 | 900 | 1000 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 亮 | 255,255,255 | 248,248,248 | 243,243,243 | 233,233,233 | 225,225,225 | 218,218,218 | 198,198,198 | 143,143,143 | 113,113,113 | 80,80,80 | 41,41,41 | 19,19,19 | 0,0,0 |
| 暗 | 17,17,17 | 27,27,27 | 34,34,34 | 44,44,44 | 50,50,50 | 57,57,57 | 68,68,68 | 109,109,109 | 138,138,138 | 175,175,175 | 219,219,219 | 242,242,242 | 255,255,255 |

- **语义别名**（`color-aliases.json` 191 条；不带主题集的别名指向自带亮暗值的色阶）：

| 语义 token | 亮色 | 暗色 |
| :--- | :--- | :--- |
| accent-background-color-default / hover·down·key-focus | blue-900 / blue-1000 | blue-800 / blue-700 |
| accent-content-color-default | accent-color-900 | 同（蓝阶自带两值） |
| negative-content-color-default | negative-color-900（red-900） | 同 |
| negative-background-color-default | red-900 | red-800 |
| positive-background-color-default | green-900 | green-800 |
| notice-background-color-default | orange-600（#FC7D00） | orange-900 |
| informative-background-color-default | blue-900 | blue-800 |
| neutral-content-color-default / neutral-subdued-content-color-default | gray-800 / gray-700 | 同（取暗色端） |
| neutral-subdued-background-color-default / neutral-subtle-background-color-default | gray-700 / gray-100 | gray-500 / gray-300 |
| disabled-content / disabled-background / disabled-border | gray-400 / gray-100 / gray-300 | 同（取暗色端） |
| focus-indicator-color | blue-800（#4B75FF） | 同 |
| background-layer-1-color / background-layer-2-color / background-base-color | gray-50 / gray-25 / gray-25 | gray-50 / gray-75 / gray-25 |
| overlay-color / overlay-opacity | black / 0.4 | black / 0.6 |

- 关键色值（实测）：accent 亮 blue-900 = rgb(59,99,251) #3B63FB、blue-800 = rgb(75,117,255) #4B75FF；暗 blue-800 = rgb(64,105,253)、blue-900 = rgb(86,129,255)。negative 亮 red-900 = rgb(215,50,32)；positive 亮 green-900 = rgb(5,131,78)；notice 族映射 orange（`notice-color-600` → orange-600），亮色下默认背景取 600 档而非 800/900 档，是四个状态色里的唯一例外。
- 禁用态在 S2 用独立令牌（gray-400/100/300），不是整控件降 opacity；opacity 只用于遮罩（0.4/0.6）与透明色族。

| 表面层（background-layers 原文） | 亮色 | 暗色 |
| :--- | :--- | :--- |
| Elevated（带投影，少用） | gray-25 + drop shadow | gray-75 + drop shadow |
| Layer 2（画布 / 浏览语境分组） | gray-25 | gray-75 |
| Layer 1（专业编辑工具的 app frame） | gray-50 | gray-50 |
| Pasteboard（不直接放组件） | gray-100 | gray-25 |
| Base | gray-25 | — |

- 规则：Elevated 用于浮动工具栏、面板、popover、菜单、tooltip，“used sparingly”；编辑语境 Layer 2 是 canvas；Pasteboard 上只放 artboard；有色底或图片上改用 static white/black 组件；颜色由 Leonardo 以 “target contrast ratios” 生成、保证在 layer 背景上满足 WCAG。

## 5. 排版体系

- **字族**：主字体 Adobe Clean Spectrum VF（默认可变字体，基于 Adobe Clean 并更新基线度量）；非拉丁 Web 用 Adobe Clean Han（简/繁/日/韩）；代码 Source Code Pro；Web fallback `Adobe Clean, Source Sans Pro, San Francisco, Roboto, Segoe UI, Trebuchet MS, Lucida Grande`；iOS/Android 回落系统字体。Adobe Clean 字号通常比 SF Pro / Segoe UI / Roboto 小一档。
- **字号阶**：Major Second 1.125、基准 `font-size-100` = 14px、逐级取整：25=10 · 50=11 · 75=12 · 100=14 · 200=16 · 300=18 · 400=20 · 500=22 · 600=25 · 700=28 · 800=32 · 900=36 · 1000=40 · 1100=45 · 1200=51 · 1300=58 · 1400=65 · 1500=73 px（18 档）。

| 样式 | 档位（字号，px） | 默认字重 | 行高 | 备注 |
| :--- | :--- | :--- | :--- | :--- |
| Heading | XS 18 → S 20 → M 22 → L 28 → XL 36 → XXL 45 → XXXL 58 → XXXXL 73 | ExtraBold（Android 为 Bold） | = 字号 token（约 115–130%，偶数 px；CJK 150%） | 字距 None；Black 仅用于 ≥18px 标题 |
| Title | XS 12 → S 14 → M 16 → L 18 → XL 20 → XXL 22 → XXXL 25 | Bold（Android 为 SemiBold） | = 字号 token | 卡片标题、页内小节 |
| Body | XXS 11 → XS 12 → S 14 → M 16 → L 18 → XL 20 → XXL 22 → XXXL 25 | Regular（Android 另有 Emphasized = SemiBold） | 150%（CJK 170%） | Android 字距 0.0075–0.03em、sp、行高取字号 token |
| Detail | 小于 Body（官方未公布数值表） | Medium | 默认档 | “lighter grays”，`detail-color` = gray-600 |
| Component | Web only；button Bold、action button Medium、text field Regular | 同左 | 默认档 | 拿不准 Detail 还是 Component 时用 Component（更 adaptable） |
| Code | 官方未公布数值表 | Regular | 150% | Source Code Pro |
| Monospace numbers | iOS/Android 专用（如 XXS） | Regular | — | 对齐数字：时间戳、计数、可调值 |

- **字重**：S2 只用 Regular / Medium / Bold / ExtraBold（+ Black 限标题）；Semi Light、Light 不用；Medium 用来平衡 1.5px 图标描边（action button、badge、tag）。
- **层级**：大小、字重、颜色共同决定注意力（“Larger-sized, heavier-weight, and darker-colored text draws more attention”）；下划线只给链接、不做强调；Strong = 加重字重，Emphasis = 斜体或 CJK 加重。
- **组合示例**（applying-the-type-system）：Card = Title S + Body XS；Page section = Title M + Heading XXL + Body M/S + Component M；Mobile = Heading L + Title L + Body XS/S + Monospace numbers。

## 6. 组件语法

- **规模**：spectrum-css 有 84 个组件目录（含 typography/well/underlay 等辅助）；`@react-spectrum/s2` 1.9.0 约 86 个组件/原语导出。主要清单：Accordion、ActionBar、ActionButton、ActionButtonGroup、ActionMenu、AlertDialog、Avatar、AvatarGroup、Badge、Breadcrumbs、Button、ButtonGroup、Calendar、Card、Checkbox、CloseButton、ColorArea/Field/Slider/Swatch/Wheel、ComboBox、ContextualHelp、DateField/DatePicker/DateRangePicker、Dialog、Disclosure、Divider、DropZone、Form、IllustratedMessage、InlineAlert、Link、LinkButton、ListView、Menu、Meter、NumberField、Picker、Popover、ProgressBar/ProgressCircle、RadioGroup、RangeCalendar、RangeSlider、SearchField、SegmentedControl、SideNav、Skeleton、Slider、StatusLight、Switch、TableView、Tabs、TagGroup、Text、TextArea、TextField、TimeField、Toast、ToggleButton/ToggleButtonGroup、Tooltip、TreeView。
- **Button**（S2，官方 SWC/RSP 页选项）：`variant` = accent / primary / secondary / negative；`fill-style` = fill / outline；`size` = XS–XL（默认 M）；`static-color`（white/black）；`pending`、`disabled`、`accessible-label`、`truncate`、`justified`。S1 v3 Button 另有 legacy `cta`，S2 统一为 accent。ActionButton 是另一套：quiet、emphasized、isJustified、selectionMode、density。
- **状态模型**（states 页）：default → hover → down → keyboard focus；另有 disabled、selected、dragged、pending。“A change in color is the primary way that a state is communicated”；部分组件 down 用尺寸变化（pressed-in）而非变色；disabled 的 text field 保留可见描边。
- **Keyboard focus** = hover 态 + 2px 蓝色环（`focus-indicator-color`=blue-800、`border-width-200`），与组件留一致 gap，圆角 outer − gap = inner；React Aria 只在键盘操作时显示焦点环（`data-focus-visible`）。
- **Selected**：默认 “primary style… generally through a gray-800 fill”；accent 仅用于范围很窄的目标或单一 CTA；多个等权控件用未强调选中态。
- **S2 重设计方向**：更圆（默认 8px；Button/avatar/FAB/search 全圆角 pill；对话框 16px）；图标改 1.5px 圆头描边线性风格、转角 1.5px 圆角处理；去除常见控件的多余高亮色；靠 layer 与 elevation 建深度而非到处描边投影；动态对比与可调密度；容器内边距随 size × density 变化（如 container-padding-extra-small 8px → medium 16px）。
- **密度**（component-spacing 页）：compact / regular / spacious，做法是每个间距 token ±1 档（regular `spacing-200` → compact `spacing-100` → spacious `spacing-300`）；只对 collections（list、table 行间距）与 containers（card、toolbar 全部内边距）开放，button、text field 等基础控件没有密度档。

## 7. 动效规律

| 缓动 token（`--swc-animation-ease-*`） | cubic-bezier | 建议时长 | 用途（原文） |
| :--- | :--- | :---: | :--- |
| ease-out | `cubic-bezier(0, 0, 0.4, 1)` | 220ms | “Entrances and responsive feedback” |
| ease-in | `cubic-bezier(0.5, 0, 1, 1)` | 190ms | “Exits and dismissals” |
| ease-in-out | `cubic-bezier(0.45, 0, 0.4, 1)` | 300ms | “Movement between states on screen” |

| 时长档（motion-fundamentals） | 范围 | 典型场景 |
| :--- | :--- | :--- |
| Low | 0–160ms | hover、press、toggle、selection 等局部小反馈 |
| Medium | 160–220ms | tooltip、menu、popover、accordion 等近输入处的出现 |
| High | 220–500ms | dialog、panel、全屏或布局变化 |
| Extra | 500ms+ | 仅品牌、插画、启动屏 |

- 规则（原文）：多数 UI 动效 “between 100 and 300 milliseconds”；“Keep UI motion at or under 500ms”；高频交互与退出取短端，大距离、大元素、低频时刻取长端；每屏只保留一个高注意变化，让最长的那段动效有含义；reduced motion 时 “an opacity fade alone is the preferred substitute”；匀速运动（不定进度条、循环 loader）用 linear；原生端用平台 spring，但调到 “settle without visible bounce” 并贴近上述时长。
- 行为：进入用 ease-out、完全退出用 ease-in、原地微交互用短 ease-out；loading 与 reduced motion 各有专门章节。
- **实测补充**：S2 官方 token 包里没有 motion token；SWC 的 `gen2/packages/tools/swc-tokens/custom/animation.json` 是自定义 token，沿用 S1 的时长阶 130 → 160 → 190 → 220ms（`animation-duration-100`=130ms、`-200`=160ms，没有 200ms 档）；React Spectrum S2 在组件内硬编码时长（Popover/Tooltip 为 200ms，进入 ease、退出 ease-in，见 PR #6922，2026-11 开、2026-12 合，原文 “Spectrum 2 has no motion tokens.”）。
- 【纠偏】任务背景的「130/160/200/250ms」里，250ms 未在任何 Spectrum 官方资料出现；130/160/190/220 是 SWC 自定义阶，200ms 是 RSP S2 组件硬编码值。

## 8. 信息密度与信息架构

- 出身桌面专业创作工具（100+ Adobe 应用）；S2 目标是 “bridge the gap between purely professional tools and more consumer-orientated applications”，所以仍是中高密度，但比 S1 更松、更圆、更亮。
- **App frame**：明确分离 navigation zone 与 content zone；区分 browsing context（Layer 2 作 app frame、分组内容）与 editing context（Layer 2 作 canvas，需要额外深度才用 Layer 1）；浮动层用 Elevated；Pasteboard 不直接承载组件。
- **密度三档**：compact（复杂专业工具、数据密集的 table/dashboard）/ regular（默认，creative tools 推荐）/ spacious（Adobe Express 类轻量 Web）；只作用于容器与集合间距，字号不变。
- **平台缩放**：`base-height` 的 mobile 套件 = desktop ×1.25（M 32→40px、L 40→50px、XL 48→60px），保证触控目标；容器内边距 8–40px 六档按容器大小取。
- **注意力分层**：一页一个高注意元素；中注意 = 黑色文字/图标（官方例：黑字 Edit + 铅笔图标），低注意 = 灰色，高注意 = accent 蓝（官方例：Publish + 纸飞机）；contextual help、coach mark、illustrated message 承担就地说明与空状态。
- 【推断】Spectrum 的“中高密度”来自 11–16px 的类型阶、多层表面（Layer 1/2/elevated）、8px 节奏的间距与 6 档容器内边距，而不是压缩可点击区域——S2 反而用 mobile 套件放大命中高度。411dp 手机上可借的是「类型阶 + 表面层级 + 间距档」，密度档（compact）应放弃。

## 9. 可访问性

- **React Aria 驱动**：“Over 50 components”；“Components implement semantics and keyboard behavior according to the W3C ARIA Authoring Practices Guide”；焦点在 overlay 内自动包含、关闭后归还、删除列表项时移动；“Focus rings appear only when using the keyboard”；“Hover interactions only apply when using a mouse – no sticky touch hover states”；方向键、typeahead、多选修饰键、landmark 导航；触屏读屏用户全功能可用；拖出取消按压、长按多选、滚动锁；i18n 30+ 语言、13 种日历、5 种数字系统、RTL；“extensively tested using many popular screen readers and devices”。
- **对比度**：小文本 ≥4.5:1（“Spectrum never deviates from this”），大文本 ≥3:1，活跃 UI 组件与其状态 ≥3:1（WCAG 1.4.11）；disabled、装饰、logotype 豁免；对比度可由用户调节；颜色不得是唯一信息载体（1.4.1）。
- **Focus ring**：2px（border-width-200）蓝色（blue-800）环 + 一致 gap，嵌套圆角 outer − gap = inner。
- **高对比度 / forced colors**：Windows 高对比模式替换全部系统颜色，官方要求所有 Adobe Web 与 Windows 应用支持；各组件页给出系统色映射（边框 = button text color，hover/focus = button border color，disabled = disabled color，官方用自然语言描述系统色）；React Spectrum 在 `@media (forced-colors: active)` 里覆盖 CSS 变量（`--focus-ring-color: Highlight`、`--text-color: LinkText`、`--text-color-disabled: GrayText`）；box-shadow 焦点环在 forced colors 下会消失，须用 outline 或透明 2px outline 占位。
- **S2 额外承诺**：dynamic contrast/brightness、adaptive palettes 实时生成可达对比色、色觉障碍调色板、可调密度与对比度；app frame 原则之一 “Embodies Spectrum 2… WCAG compliance, globalization”。
- 【推断】WCAG 2.2 AA 的 2.5.8（目标 ≥24×24 CSS px）与 2.4.11（焦点不被遮挡）未在 Spectrum 文档中逐条引用，但 mobile `base-height` 最小 25px 与 focus ring 方向与之相符。

## 10. 反模式

官方明确说“不要”的：
- 用 color function 修改 Spectrum 颜色（“Do not use color functions to modify Spectrum colors”）。
- 把文本放在比它索引更低的背景上：“Choosing lower indexed color tokens, or using other colors for backgrounds, could result in insufficient contrast.”
- 在彩色或图片背景上用有色组件——改用 static white/black 组件；把组件直接放在 pasteboard 上。
- 到处用 elevated（“used sparingly”）或到处用 accent/高亮：“when everything is important, nothing is important”；S2 已移除常见控件的多余高亮色。
- 每页出现多个高注意元素或多个高注意变化；每屏最长的动效没有对应的高注意变化。
- UI 动效超过 500ms、把 500ms+ 用于非品牌场景、原生 spring 带回弹。
- 用颜色单独传达含义（色觉障碍不安全）；给文本加下划线做强调（下划线只给链接）。
- 用 Semi Light / Light 字重，或把 Black 用于 <18px 文本；混用 S1 的 `.spectrum--legacy` / `.spectrum--express` 主题（S2 中 deprecated）。
- 【推断】以下在 Spectrum 语境同样成立但官方没有逐字写：绕过 semantic token 直接用 primitive 调色；按组件各自硬编码时长与缓动（RSP S2 自己在 Popover 上也有 TODO）；把密度档（compact）用到基础控件或触控目标上；把 Elevated/投影当默认卡片样式。

## 11. 工程代价

| 项 | 实测 / 事实 | 含义 |
| :--- | :--- | :--- |
| Token 体量 | `@adobe/spectrum-tokens` 15.9.1：91 个 JSON、2724 条（color-palette 441、semantic-color-palette 94、color-aliases 191、layout 431、layout-component 133），解包 3.6MB | JSON 可解析移植，但命名与别名图是 CSS/Web 模型 |
| CSS 变量 | `@spectrum-css/tokens@16.0.2` 的 global-vars.css 650 个 `--spectrum-*`；S1 `@spectrum-css/vars@9.0.8`：spectrum-global.css 1256 个 + spectrum-light.css 210 个（grep 去重，不含各组件 CSS） | 变量规模 S1→S2 约减半，但语义层仍是数百级 |
| 包体积 | `@react-spectrum/s2` 1.9.0 解包 54.4MB；`react-aria` 15.8MB；`@adobe/react-spectrum` 13.3MB；`react-stately` 5.9MB；`@spectrum-css/tokens` 0.9MB；`@spectrum-css/button` 376KB | React 栈完全不可移植到无 AndroidX 的 Java Canvas 设置页；只可借数据与规则 |
| 依赖结构 | React 侧：react-aria / react-stately / react-spectrum(v3) / @react-spectrum/s2 + internationalized；CSS 侧：84 个独立版本包，每个组件 peer-deps tokens/icon | “只用一点”也绕不开整条 token + a11y 依赖链 |
| 维护状态 | spectrum-css 2026-10-13 归档、指向 SWC；SWC 正迁 gen2；S2 组件 1.0.0 在 2025-12；token 15.x 在 2026 年多次发版 | 选型要跟 SWC gen2 / react-aria，而非 spectrum-css |
| Native | 官网列 iOS/Android 为 coming；typography 有 iOS/Android 表（sp、系统字体、SemiBold、em 字距），无官方 Android 组件库 | Android 自绘没有现成参考代码，只能照文档搬规则 |
| 动效 token | S2 无官方 motion token（PR #6922 原文）；RSP S2 组件硬编码，SWC 用自定义 animation.json | 动效是最不可移植的一层 |
| Token 形态 | schema 为 opensource.adobe.com/spectrum-design-data/schemas/token-types/*.json（DTCG 风格）；含 light/dark/wireframe 色集与 desktop/mobile scale set；自带 alias 引用与唯一性测试（checkAliasReferences、checkUniqueTokenNames 等） | 自建 token 管线可借“alias 必须可解析 + 唯一命名 + 测试锁定” |

## 12. 审美取向

- **一句话**：被 S2 软化过的 Adobe 专业工作台——冷灰画布上分层摆放的白色/浅灰面板，克制到几乎只有一种蓝（accent blue-900）、胶囊按钮、8–16px 圆角、1.5px 圆头线性图标，理性、干净、带一点俏皮。
- **三个关键词**：专业理性（rational / focused）· 圆润亲和（rounder, approachable）· 注意力分层（attention hierarchy）。
- **形式特征**：gray-25/50/75 三档底 + 只有 Elevated 带投影；accent = blue-900（亮）/ blue-800（暗），只给单一高注意动作；Button/avatar/search 全圆角 pill，卡片 8–10px、对话框 16px；focus 是 2px 蓝环；图标 1.5px 描边、圆头、1.5px 圆角；Adobe Clean 字族 + Body 150% / CJK 170% 行高；状态色四件套 blue（accent/informative）、red（negative）、green（positive）、orange（notice）。
- **一眼认出**：Adobe 全家桶里的「蓝色 2px 焦点环 + 蓝色胶囊主按钮 + 白色 Layer 2 浮在灰色 Layer 1/画布上 + 大片灰阶里只亮一处蓝」。

## 13. 研究缺口与不确定项

- GitHub REST API 被限流，stars/forks 取自仓库页面（2026-12-28 快照）；`@react-spectrum/s2` 的 Button 选项名取自官方 SWC 页与搜索摘要，RSP 文档页为 JS 渲染，未直接抓到正文。
- Detail、Component、Code、Monospace numbers 的数值字号/行高表官方未公布（typography-system 明说只发布 Heading/Title/Body 的数值表）。
- iOS/Android 的 S2 组件规范未发布；“Spectrum 2 has no motion tokens” 是 SWC PR（2026-12）的说法，官网 motion 页只给了三条缓动 token 与时长分档。
- 未核对：`spectrum-design-data` 仓库全貌、SWC gen2 新包名与版本、Adobe Clean 字体授权条款。

## 对下滑快捷键设置页的可借鉴清单

### 1. 三层令牌 + 「用途-属性-状态」状态族
- **借什么**：primitive → semantic → component 三层；语义 token 按 default / hover / down / key-focus 成族（如 `accent-background-color-hover`），alias 链单向可解析。
- **怎么落**：`Palette.java` 现有 14 个平铺令牌（`bg/card/fg/muted/mutedFg/border/primary/primaryFg/accentSoft/accentLine/success/warning/danger/toggleOff`，另有按压叠色与遮罩常量）保留原名，其下补两层：纸/墨/赭各 7–9 阶 primitive；状态族 `primaryBgHover/Down`、`dangerBgDefault/Hover`、`fgDisabled`、`mutedFgDisabled`、`borderFocus`。构造期把 alias 解析成 `int` 字段或 `int[]`，`onDraw` 只读字段（守住零分配）；`PaletteTest` 对每条 alias 断言解析结果与对比度。
- **风险**：令牌 14 → 60+，亮/暗/高对比三套主题组合膨胀；若在 `onDraw` 里按名查找会分配对象，直接违反仓库红线。

### 2. 注意力预算：一屏只留一个高注意元素
- **借什么**：attention hierarchy——高注意留给唯一主焦点；选中态默认用中性深色 fill（gray-800），accent 只给单一 CTA；中注意用黑/墨，低注意用灰。
- **怎么落**：现在一屏同时有赭石开关轨道、赭石主按钮、浅赭映射键（`accentSoft`）、赭石选中键、赭石状态点，至少 5 处高注意。把「运行中状态卡」定为唯一高注意面：开关 ON 轨道改墨色填充（`fg` 底 + `bg` 滑块），映射键改 `muted` 底 + 赭石图标，选中键用墨色描边/填充，赭石只留主 CTA（如「重新查询」）与状态点；未映射键保持最低对比。
- **风险**：赭石是「纸墨仪」与 Araea 服务台的品牌连接，降级过头会变普通灰阶设置页；建议保留 1 个品牌例外位（状态点或手势演示圆点），并在 `PaletteTest` 注释理由。

### 3. 用 Layer 分层替代「卡片 + 投影」
- **借什么**：S2 用 gray-25/50/75 三档底与 Layer 1/2/elevated 分工；只有 elevated（popover、菜单、tooltip、浮动面板）用投影；遮罩 0.4/0.6。
- **怎么落**：纸墨仪定三档表面：`bg`（暖纸 #F6F3EC / 墨 #090C11）→ `card`（#FEFDFB / #13171E）→ 新增 `raised`（亮色更亮一档、暗色再亮一档）；去掉卡片 1.5dp 投影，卡片只靠 1px 描边 + 色差；投影只给帮助面板与反色提示条；帮助面板遮罩 `#73000000` ≈ 0.45，可定为 0.45（亮）/ 0.55（暗）。
- **风险**：暖纸色域窄，`bg` 与 `card` 明度差只有约 3–4 L，去掉投影后亮色卡片可能「浮不起来」；需把描边可见度提到 ≥1.5:1 并实测户外光下可辨。

### 4. 间距几何级数 + 圆角语义档
- **借什么**：几何级数 `2/4/8/12/16/24/32`（不取 1/6 这类尾巴）；语义圆角 small 4 / medium 8 / large 10 / xlarge 16 / full = 高÷2；容器内边距按容器大小取档；嵌套 `外 − 间距 = 内`。
- **怎么落**：页面边距 16、卡片间距 12、卡内 16、行内左右 16、图标-文字 8、开关/分段内间距 4；圆角收敛为：行内控件与按钮 10（保持现状）、卡片 16（从 20 收）、帮助面板顶角 16、胶囊按钮与提示条 full、键帽 8；嵌套例：卡片 16 − 内边距 8 的控件圆角取 8–10。
- **风险**：20dp 大圆角是纸墨仪现有识别特征，收到 16 后更接近 Adobe 系；字体放大到 200% 时固定档位挤压，需保留现有「分段行折两行」规则并给卡内边距设下限。

### 5. 排版：1.125 比例 + 显式中英行高
- **借什么**：Major Second 1.125 字号阶；Heading/Title 行高约 115–130%、Body 150%、CJK Body 170%；Detail 用次级文字色（gray-600）；Monospace numbers 管对齐数字；Medium 字重配 1.5px 图标。
- **怎么落**：现有 7 档 10.5–19sp 与 S2 阶几乎同构（11/12/14/16/18/22/25）。保留微调但显式化行高：状态标题 19→1.25×、卡片/行标题 14.5→1.3×、正文 13.5→1.65×（中文）、说明 12.5→1.55×、分组标签 11.5 保留 +0.09em；诊断数字、时间、版本走 monospace + `tnum` + 11.5sp；把 `mutedFg` 明确定义为 Detail 色，只用于非关键信息。
- **风险**：行高从 +4.5dp 提到 1.65× 后每行多 1–2dp，411×~800dp 首屏「状态卡 + 26 键图 + 4 行偏好」可能放不下，需重量高度或缩键位图；19sp 标题改 18/20sp 会牵动 `StatusCardView` 与顶栏的视觉重心。

### 6. 状态模型 + 焦点环 + 禁用令牌
- **借什么**：default / pressed(down) / selected / disabled / focus 状态模型；disabled 用独立低对比令牌而非整控件降透明度；键盘焦点 = 2px 环 + gap；down 可「压入」而非只变色。
- **怎么落**：给自绘行/控件加 `int state` 字段，`onDraw` 按状态取预解析色；触屏 down 用现有「亮 5% 墨 / 暗 8% 白」叠色 + 可选 0.98 缩放（≤80ms）；disabled 用新增 `fgDisabled/mutedFgDisabled` 并锁文本 4.5:1、非文本 3:1 边界；给 `ToggleRow/SegmentedRow/PillButton/ActionRow` 设 `setFocusable(true)`，`onFocusChanged` 时画 2dp 外环（offset 2dp），服务外接键盘与开关控制。
- **风险**：Canvas 自绘的焦点环要自己跟随圆角（卡片 16、按钮 10、开关 full 各不同）；View 焦点 ≠ TalkBack 无障碍焦点，还需同步维护 `AccessibilityNodeInfo`；缩放动画在低端 60Hz 上可能掉帧。

### 7. 动效：三条缓动、三档时长、一个高注意动效
- **借什么**：ease-out `(0,0,0.4,1)` 进入 / ease-in `(0.5,0,1,1)` 退出 / ease-in-out `(0.45,0,0.4,1)` 原位移动；低 0–160ms、中 160–220ms、高 220–500ms、>500ms 仅品牌演示；每屏只一个高注意动效；reduced motion 降级为 opacity 或即时；匀速用 linear。
- **怎么落**：现有 5 条曲线收敛为 3 条（`(0.16,1,0.3,1)` 强调出并入 ease-out）；时长重排：按压/开关/分段 140–200ms、诊断展开 260→220ms、提示条 240→200ms、帮助面板进 340→300ms / 出 240→190ms、键位下滑演示保留约 500ms 作为唯一高注意动效；状态点呼吸环 2.2s 循环降级为「状态变化时播一次」或静态环（循环动画不属于 0–500ms 档）；`areAnimatorsEnabled()==false` 时全部落终态，最多留 ≤100ms 的 opacity。
- **风险**：S2 官方无正式 motion token，这些数值来自 fundamentals 与 SWC 自定义 token；240→200ms 会让分段滑块略「快」、可能削弱顺滑感；帮助面板 300ms 进入需在 60Hz 低端机复测掉帧；reduced motion 下「仅 opacity」是否仍算动态理解不一，建议默认即时。

### 8. 可访问性契约矩阵 + 高对比度
- **借什么**：4.5:1 小文本 / 3:1 大文本与 UI 组件状态；颜色不作唯一载体；有色底上用 static white/black（反色提示条即此例）；高对比模式用系统色重映射；对比度可调。
- **怎么落**：`PaletteTest` 从 9 组扩为「状态 × 主题」矩阵（default / hover / down / selected / disabled × 亮 / 暗 的 content-on-bg、border-on-bg、accent-on-bg，约 30 组），并加「反色提示条」「状态点」「赭石选中键文字」三类特例；状态继续用「形状 + 文案」（已有）；检测到系统高对比度（`AccessibilityManager.isHighTextContrastEnabled` / `Settings.Secure.HIGH_TEXT_CONTRAST_ENABLED`，需实机验证 ROM 支持）时把 `mutedFg` 提到 ≥7:1、`border` 提到 3:1、去掉 `accentSoft` 等装饰底。
- **风险**：Android 没有 CSS `forced-colors` 的等价媒体查询，HyperOS、ColorOS、One UI 等对高对比度开关的实现不一致，可能只在部分设备生效；矩阵从 9 组翻到 30+ 组，单测维护成本上升；三套主题各存一套值会让 `Palette.java` 与初始化开销略增。

- **明确不借**：蓝色 accent 与 pill 按钮的 Adobe 皮肤；React / React Aria 运行时与 54MB 包；compact 密度档（手机触控目标不可压）；`wireframe` 色集。
