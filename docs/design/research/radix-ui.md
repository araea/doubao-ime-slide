# Radix UI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Radix UI（Radix Primitives、Radix Themes、Radix Colors、Radix Icons） |
| 维护方 | WorkOS（2022-06-01 收购 Modulz）；创始团队 Colm Tuite、Stephen Haney |
| 官方地址 | https://www.radix-ui.com · https://github.com/radix-ui/primitives · https://github.com/radix-ui/themes |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**＝官方文档 / 官方发布物（themes@3.3.0 编译 CSS、npm dist 代码）/ npm registry，本次联网核对；**B**＝媒体与社区二手来源；**C**＝推断 |
| 版本快照（2026-12-28 抓取） | `@radix-ui/react-dialog` 1.3.8（2026-12-27）；统一包 `radix-ui` 1.10.1（2026-12-27）；`@radix-ui/themes` 3.3.0（2026-01-31）；Base UI `@base-ui/react` 1.0.0（2025-12-11）→ 1.10.0（2026-12-18） |

---

## 1. 身份与定位

- **起源（B→A）**：Modulz（都柏林，Colm Tuite & Stephen Haney 创立）打造了 Radix UI、Radix Colors、Radix Icons、Stitches；2022-06-01 WorkOS 在 8000 万美元 B 轮融资同日宣布收购 Modulz，团队与四个开源项目并入 WorkOS，Modulz 产品 2022-07-01 关停。
- **两套产品（A）**：
  - **Radix Primitives**：unstyled / headless 的 React 组件。官方原文：「An open-source UI component library for building high-quality, accessible design systems and web apps.」「Components ship without styles, giving you complete control over the look and feel.」「Components adhere to the WAI-ARIA design patterns where possible.」
  - **Radix Themes**：基于 Primitives 的成品样式库，带令牌、色阶与默认密度。发布史（npm）：1.0.0 2023-08-08，2.0.0 2023-10-02，3.0.0 2024-03-23，3.2.0 2025-01-23，3.2.1 2025-02-27，**3.3.0 2026-01-31**（Kbd 新增 soft variant；Grid 增 alignContent / justifyItems / alignSelf / justifySelf；breakpoints 数组标记废弃）。3.2.1 → 3.3.0 间隔约 11 个月，节奏很慢。
  - **Radix Colors / Radix Icons**：12 级色阶与 15×15 图标，可独立于 Themes 使用。
- **组件规模（A，2026-12-28 抓取文档导航）**：
  - Primitives **30 个**：accordion、alert-dialog、aspect-ratio、avatar、checkbox、collapsible、context-menu、dialog、dropdown-menu、form、hover-card、label、menubar、navigation-menu、one-time-password-field、password-toggle-field、popover、progress、radio-group、scroll-area、select、separator、slider、switch、tabs、toast、toggle、toggle-group、toolbar、tooltip。
  - Themes **56 个**：Theme、Button、IconButton、Card、Inset、Flex、Grid、Box、Container、Section、Text、Heading、Blockquote、Code、Em、Strong、Quote、Link、Kbd、Badge、Callout、DataList、Table、Tabs、TabNav、SegmentedControl、TextField、TextArea、Select、Checkbox、CheckboxCards、CheckboxGroup、Radio、RadioCards、RadioGroup、Switch、Slider、Spinner、Skeleton、Progress、Dialog、AlertDialog、Popover、HoverCard、DropdownMenu、ContextMenu、Tooltip、Toast、ScrollArea、Avatar、AspectRatio、Portal、Reset、Slot、VisuallyHidden、AccessibleIcon、Separator 等。
- **活跃度（A，npm，2026-12-28）**：`@radix-ui/react-dialog` 最新 1.3.8 发布于 **2026-12-27（抓取前一日）**，周下载约 **1.05 亿**（含 shadcn 传递）；统一包 `radix-ui` 1.10.1 同日发布，周下载约 3280 万；`@radix-ui/themes` 周下载约 137 万；Base UI `@base-ui/react` 周下载约 3660 万，**已超过统一包 radix-ui**。
- **维护状态与 Base UI 分流（A，客观记录）**：
  - Radix 未归档、未弃用，Primitives 仍在发版（截至 2026-12-27 的发布记录；GitHub API 本次被限流，未取到 star/commit 数）。
  - **shadcn/ui 官方 changelog《July 2026 - Base UI as the Default》（2026-07-02）**原文：「Starting today, **Base UI is the default component library in shadcn/ui**.」「**Radix is not being deprecated.** We still support it, and every update and new component will ship for both libraries (unless a component only exists in Base UI).」「Radix is a mature, tested library. We still run it in production today and we're not migrating.」同文交代沿革：2023-01 shadcn/ui 基于 Radix 发布 → 2025-12 `npx shadcn create` 双库可选 → 2026-01 完整 Base UI 文档 → 2026-07 默认 Base UI（当时 Base UI 1.6.0、周下载 600 万+）；偏好 Radix 的新项目用 `npx shadcn init -b radix`。更早原文：「the worst thing you can do for your production app is switch component libraries」。
  - **社区讨论（B，二手，未逐一核实）**：2025 年起有「Radix 进入维护模式」的说法——原 Radix 团队主力转向 Base UI（MUI 全职工程师 + Colm Tuite、James Nelson 等 Floating UI/Radix 旧部），Radix 在 Combobox、多选等复杂组件上长期缺位，发版以修复为主。多位评论者转述 Colm Tuite 称 Radix 是「liability」、新项目更推荐 Base UI。
  - **综合判断（C）**：Radix Primitives 处于「维护 + 持续小版本发版、创新重心已迁往 Base UI」的状态；Radix Themes 是低频维护的成熟成品；Web 新项目的生态默认已转向 Base UI，已有 Radix/shadcn 项目无迁移必要。对本项目（Android 自绘）而言，Radix 的价值是**设计方法论与令牌数值**，不是代码。

## 2. 设计哲学与核心理念

1. **Unstyled first**：Primitives 零样式，结构 / 行为 / 可访问性是库的职责，视觉 100% 归使用者；Themes 是「同一批行为 + 一套可覆写的令牌化皮肤」，两层可以只用其一。
2. **Accessibility 为第一公民**：按 WAI-ARIA design patterns 实现；官网首页「Accessibility out of the box」「Screen reader tested — We test Primitives with common assistive technologies, looking out for practical issues that people may experience.」；release notes 长期有屏幕阅读器 / 焦点相关修复。
3. **Composition over configuration**：`asChild` 通过 Slot 把 props、事件处理器和行为交给**子元素**（官方：「cloning the part's child and passing it the props and behavior required to make it functional」），「`asChild` can be used as deeply as you need to」——可把多个 primitive 的行为叠到同一个 DOM 节点上；代价是子组件必须 spread props 且 forwardRef，「it will break」。
4. **状态外露为 data-\***：组件把内部状态写到 DOM 属性（`data-state`、`data-disabled`、`data-side`、`data-align`、`data-highlighted`、`data-orientation`、`data-placeholder`），样式只写属性选择器——JS 行为与 CSS 视觉彻底解耦。
5. **受控 / 非受控对偶 + 内建焦点管理**：每个状态组件都有 `value/defaultValue`（或 `checked/defaultChecked`、`open/onOpenChange`）；关闭后焦点自动归还 Trigger，modal 场景内建焦点陷阱与背景 inert。
6. **分层可拆**：Colors（12 级色阶）→ Primitives（行为）→ Themes（成品）。Themes 颜色模块可单独按序引入；也允许用 `Theme` 嵌套局部换 accent。

## 3. 度量体系（A）

- **Spacing 1–9**（官方 spacing 文档 + `space.css` 核对，均为 `calc(N px * var(--scaling))`）：

  | step | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
  | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
  | px | 4 | 8 | 12 | 16 | 24 | 32 | 40 | 48 | 64 |

  变量 `--space-1..9`；所有 margin / padding / gap prop 接受 `"1".."9"`。间距不是线性等差：1–4 步长 4，5–9 步长 8。
- **Radius 1–6**（`radius.css` 核对，`calc(N px * var(--scaling) * var(--radius-factor))`）：1=3px，2=4px，3=6px，4=8px，5=12px，6=16px。
  - Theme `radius` 档位：`none`（factor 0，`--radius-full: 0`）、`small`（0.75）、`medium`（1，默认）、`large`（1.5）、`full`（factor 1.5 且 `--radius-full: 9999px`）。`--radius-thumb` 在 none/small 为 0.5px，medium 及以上为 9999px（滑块拇指全圆）。
  - 默认 medium 下：radius-3 = 6px、radius-4 = 8px；large 下 6/9/12/18/24px。
- **按钮 size 1–4**（`base-button.css` 核对）：高 = `--space-5/6/7/8` = **24 / 32 / 40 / 48 px**，默认 size 2（32px）；字号取 `--font-size-1..4`（12/14/16/18px），左右 padding 取 space-2/3/4；ghost variant 用负 margin 抵消 self-padding，保持与其它 variant 的行内对齐。
- **Container maxWidth 1–4**（Container 文档）：`--container-1..4` = **448 / 688 / 880 / 1136 px**，默认 size 4，可自定义；`align` left/center/right，`px/py` 等布局 prop。
- **其它标度**：Card size 1–5（默认 1）；SegmentedControl size 1–3（默认 2）；TextField / Switch size 1–3（Switch 高 = space-4 / space-5×5/6 / space-5 ≈ 16/20/24px，width = height×1.75，thumb inset 1px）；Section size 1–4；Tabs size 1–2。
- **全局缩放**：Theme `scaling` ∈ 90% / 95% / 100%（默认）/ 105% / 110%，以 `--scaling` 乘数同时缩放 space、font-size、line-height、radius。它独立于浏览器字号，是一个「整套 UI 等比缩放」旋钮。
- **响应式断点**（编译 CSS 抓取）：xs 520 / sm 768 / md 1024 / lg 1280 / xl 1640 px；另有 `(hover: hover)`、`(pointer: coarse)`、`(color-gamut: p3)` 能力查询。

## 4. 色彩与表面（A）

- **12 级色阶语义**（官方 Understanding the scale 原文 + Themes 分组）：

  | 步 | Radix Colors 语义 | Themes 分组 |
  | :--- | :--- | :--- |
  | 1 | App background | Backgrounds |
  | 2 | Subtle background | Backgrounds |
  | 3 | UI element background | Interactive components |
  | 4 | Hovered UI element background | Interactive components |
  | 5 | Active / Selected UI element background | Interactive components |
  | 6 | Subtle borders and separators | Borders and separators |
  | 7 | UI element border and focus rings | Borders and separators |
  | 8 | Hovered UI element border | Borders and separators |
  | 9 | Solid backgrounds | Solid colors |
  | 10 | Hovered solid backgrounds | Solid colors |
  | 11 | Low-contrast text（仍保证正文级对比） | Accessible text |
  | 12 | High-contrast text | Accessible text |

- **6 个语义色阶族**：`accent`（`accentColor`，默认 indigo，26 色：Gray, Gold, Bronze, Brown, Yellow, Amber, Orange, Tomato, Red, Ruby, Crimson, Pink, Plum, Purple, Violet, Iris, Indigo, Blue, Cyan, Teal, Jade, Green, Grass, Lime, Mint, Sky——「the most dominant color in your theme」，用于主按钮、链接等）、`gray`（`grayColor`，默认 `auto`，Gray, Mauve, Slate, Sage, Olive, Sand，按 accent 自动配对的灰）、以及四个 functional 族 `surface` / `indicator` / `track` / `contrast`。另有 `--focus-1..12`。
- **Alpha 变体**：每个数字步都有对应 alpha 色（`--red-a1..a12`），「designed to appear visually the same when placed over the page background」；组件内部默认用 alpha 色，因此任意嵌套层上自动协调。
- **语义别名**：`--color-background`（页面）、`--color-panel-solid` / `--color-panel-translucent`（面板）、`--color-surface`（表单控件）、`--color-overlay`（对话框遮罩）。多数组件焦点环用 `--focus-8`。
- **Theme 外观 prop**：`appearance: "inherit" | "light" | "dark"`，默认 `inherit`；`hasBackground` 默认 true。系统深浅色推荐用 class 切换（`.dark` / `.dark-theme` / `.light` / `.light-theme`，配合 next-themes `attribute="class"`），而不是 JS 写 `appearance`，以避免首屏闪烁。
- **`panelBackground: "solid" | "translucent"`**，默认 `translucent`（「creates a subtle overlay effect」）；`solid` 用于「present information unobstructed」——即信息密集区用实底面板。
- **覆盖规则**：自定义品牌色只覆写 step 9 与其 alpha（a9），自定义 CSS 必须在 Themes 样式之后加载；多数带 `color` prop 的组件支持 `highContrast`，`color` 可局部覆盖 accent 并向下继承。
- 与「纸墨仪」的关系：我们的 `bg/card/fg/muted/primary/border/...` 是 **shadcn 语义命名**，并非 Radix Themes 命名；Radix 真正可借的是「12 步切分 + alpha 自动协调 + 实底/半透明面板二选」的方法。

## 5. 排版体系（A）

- **9 级字号**（`typography.css` 核对，px × `--scaling`，字号越大行高与字距越收紧）：

  | size | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
  | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
  | font-size | 12 | 14 | 16 | 18 | 20 | 24 | 28 | 35 | 60 |
  | line-height | 16 | 20 | 24 | 26 | 28 | 30 | 36 | 40 | 60 |
  | letter-spacing | +0.0025em | 0 | 0 | −0.0025em | −0.005em | −0.00625em | −0.0075em | −0.01em | −0.025em |

  默认正文 `--default-font-size = --font-size-3`（16px）。官方 Text 文档：「Sizes 2–4 are designed to work well for long-form content.」「Sizes 1–3 are designed to work well for UI labels.」「as text size increases, the relative line height and letter spacing decrease.」
- **weight**：light 300 / regular 400 / medium 500 / bold 700，可重映射 token。
- **关于 leading / tracking 属性**：2026-12-28 抓取的 Text 文档中 **Text 没有 `leading` / `tracking` prop**——行高与字距由 `size` 隐式决定，只能经 CSS 变量改写（`--heading-leading-trim-start/end`、`--heading-letter-spacing` 等）；任务描述中的「leading/tracking 属性」疑为旧版记忆或与其他库混记，此处如实更正（B/C）。
- **Text 的 props（A）**：`as`（span/div/label/p，只改语义不改外观）、`asChild`、`size` 1–9（响应式）、`weight`、`align`（left/center/right）、`trim`（normal/start/end/both，裁掉行框上下留白使文字与图标/边框光学对齐；默认裁切量 `--default-leading-trim-start: 0.42em`、`--default-leading-trim-end: 0.36em`）、`truncate`（溢出省略号）、`wrap`（wrap/nowrap/pretty/balance；`pretty` 标注 experimental）、`color`、`highContrast`、margin props。
- **组件族**：Text、Heading（同样走 1–9 级，但用 heading 行高与字距变量）、Blockquote、Code、Em、Strong、Quote、Link、Kbd（3.3.0 起有 soft variant）。
- **字族**：`--default-font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', 'Open Sans', system-ui, sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji'`；`--code-font-family` = Menlo / Consolas / monospace。不打包字体。
- 与纸墨仪对照（C）：我们 11.5–19sp 的 7 个层级正好落在 Radix 1–5 级（12–20px）区间；6–9 级（24–60px）在 411dp 手机上几乎无用。Radix 的 letter-spacing 是拉丁文调校，负字距不可直接套汉字；我们的「大标题收紧、微标签放开」与 Radix 的收紧趋势同向，但中文要单独取值。

## 6. 组件语法

- **Part 命名法（A）**：`Root / Trigger / Content / Item / ItemIndicator / Viewport / Portal / Overlay / Title / Description / Close / Arrow / Group / Label / Separator`。例：Select = Root、Trigger、Value、Icon、Portal、Content、Viewport、Item、ItemText、ItemIndicator、ScrollUpButton、ScrollDownButton、Group、Label、Separator。
- **asChild（A）**：Slot 克隆唯一子元素并合并 props 与事件处理器，可多层嵌套叠加行为；子组件必须 spread props、forwardRef；无障碍责任在实现者——「it is your responsibility to ensure it remains accessible and functional」。
- **data-\* 属性（A，Select 文档 + Styling 文档核对）**：
  - `data-state`：「When components are stateful, their state will be exposed in a `data-state` attribute.」
    - Accordion / Collapsible / Dialog / Popover / DropdownMenu：`open` | `closed`
    - Checkbox / Switch / Toggle / RadioGroup Item：`checked` | `unchecked`（Switch、Toggle 亦可表达为 on/off）
    - Select Item：`checked` | `unchecked`；Tabs Trigger：`active` | `inactive`；Checkbox 第三态 `indeterminate`
  - `data-disabled`（present）、`data-highlighted`（present，「Present when highlighted」——键盘/指针高亮项）、`data-placeholder`（Select Trigger 无值时）、`data-side`（top/right/bottom/left）、`data-align`（start/center/end）、`data-orientation`（horizontal/vertical）、`data-motion`（NavigationMenu 的 from-start/from-end/to-start/to-end）。
- **典型状态机（A）**：
  - **Accordion / Collapsible**：closed → open（单开或多开）→ closed；Content 的挂载/卸载由 Presence 管，关闭动画播放期间延后卸载。
  - **Dialog**：closed → open（Trigger 点击或 Space/Enter）→ closed（Esc、Overlay 点击、Close、外部交互）；modal 时「Focus is automatically trapped within modal」、内容下层 inert、body 滚动锁定；Esc「Closes the dialog and moves focus to `Dialog.Trigger`」；Title/Description 自动接 `aria-labelledby/describedby`，可 `aria-describedby={undefined}` 去掉描述；二者可包 VisuallyHidden。
  - **Select**：closed → open（Space 打开并聚焦已选项；Enter 打开并聚焦第一项；↑↓ 打开）→ 选定 → 关闭回焦 Trigger；typeahead；`position` 默认 `"item-aligned"`，可选 `"popper"`；碰撞默认 `avoidCollisions: true`、`collisionStrategy: "flip"`、`collisionPadding: 10`、`sticky: "partial"`、`hideWhenDetached: false`；「Focus is fully managed」；原生滚动条隐藏，溢出时用 ScrollUpButton / ScrollDownButton。
  - **Slider**：方向键 ±step、PageUp/PageDown 大跨步、Home/End；`data-orientation`；`--radix-slider-thumb-transform`。
  - **Tabs**：`activationMode` automatic | manual；方向键在 Trigger 间移动（roving tabindex）；Content 按 `data-state=active` 挂载。
- **Themes 的 variant（A：Button / Card / SegmentedControl 文档 + CSS + 语义归纳）**：
  - Button 6 种：`classic`、`solid`（默认）、`soft`、`surface`、`outline`、`ghost`；还有 `loading`（显示 Spinner、保持原尺寸并 disable）、`radius`（none/small/medium/large/full）、`highContrast`、`color`、`asChild`。
  - Card：`surface`（默认）/ `classic` / `ghost`，size 1–5；`Inset` 把内容（如图片）拉齐到卡片边缘（「align content flush with the sides of the card」，`clip="padding-box"`、`side="top"`、`pb="current"`）。
  - SegmentedControl：`surface`（默认）/ `classic`，size 1–3，`defaultValue` + Item `value`，继承 ToggleGroup 行为。
  - 语义本质：「variant = 色阶槽位组合」——solid = step 9 底 + contrast 字（hover step 10）；soft = step 3 底 + step 11 字（hover step 4）；surface = step 2 底 + step 7 边；outline = 透明底 + step 7/8 边；ghost = 透明底，hover 用 step 3（C，按 12 步语义与 shadcn 生态通行做法归纳）。

## 7. 动效规律（A，来自 npm dist 代码提取与 themes 编译 CSS）

- **原则**：Primitives **没有内建动画**。它只做两件事：(1) 把尺寸/位置等几何量暴露为 `--radix-*` 自定义属性；(2) 用 Presence 在退出动画播完后才卸载 DOM。动画本体由使用者的 CSS keyframes + `data-state` 选择器完成（官方 Animation 指南：`[data-state="open"]` 写 fadeIn、`[data-state="closed"]` 写 fadeOut；`forceMount` 交给 JS 动画库）。
- **实测 CSS 变量清单**（2026-12-28 从各包 `dist/index.mjs` 提取）：
  - Collapsible / Accordion：`--radix-collapsible-content-height`、`--radix-collapsible-content-width`、`--radix-accordion-content-height`、`--radix-accordion-content-width`（新版另有 `--radix-collapsible-measured-height/width`）。
  - Popper 系公共：`--radix-popper-anchor-width/height`、`--radix-popper-available-width/height`、`--radix-popper-transform-origin`。
  - 各组件专属：`--radix-popover-content-available-height`、`--radix-popover-content-available-width`、`--radix-popover-content-transform-origin`、`--radix-popover-trigger-width/height`；Select / Tooltip / DropdownMenu / ContextMenu / HoverCard 同构（把 popover 换成 select / tooltip / dropdown-menu / context-menu / hover-card）。
  - NavigationMenu：`--radix-navigation-menu-viewport-width/height`、`--radix-navigation-menu-indicator-translate-x/y`。
  - Toast：`--radix-toast-swipe-move-x/y`、`--radix-toast-swipe-end-x/y`；ScrollArea：`--radix-scroll-area-thumb-width/height`、`--radix-scroll-area-corner-width/height`；Slider：`--radix-slider-thumb-transform`。
- **Themes 的过渡惯例（编译 CSS 实测）**：极度克制，无全局 motion token（没有 `--duration-*` / `--ease-*`）——SegmentedControl 指示器 `transition-duration: 100ms`（只过渡 opacity）；Switch thumb `transform 120ms` / `box-shadow 120ms`；若干控件 `background-color 100ms`、`box-shadow 120ms`；Popper 内容 `animation-timing-function: cubic-bezier(0.16, 1, 0.3, 1)`；进场/退出 keyframes 包在 `@media (prefers-reduced-motion: no-preference)` 内（编译 CSS 仅 3 处）。
- 对照纸墨仪：强调出曲线 `(0.16, 1, 0.3, 1)` 与 Radix 一致；Radix 微交互时长 100–140ms，比我们的 140–520ms 更短；Radix 没有「演示动画 / 叙事动画」这一层，那是我们自有的（如 520ms 下滑演示）。

## 8. 信息密度与信息架构

- **Primitives：零预设**。没有布局组件（除 Toolbar、ScrollArea、Separator、Label），没有任何页面模式；信息架构 100% 由产品决定。
- **Themes：积木 + 一套桌面中等密度的默认值**。
  - 布局原语：Box、Flex、Grid、Container（maxWidth 1–4）、Section（size 1–4 的纵向节奏）、Inset。
  - 内容原语：Text、Heading、Blockquote、Code、Link、Kbd、Badge、Callout（提示/警示条）、DataList（标签-值对定义列表，天然适合诊断数据）、Table、Separator、Skeleton、Spinner、Progress、Avatar、ScrollArea、Tabs、TabNav。
  - 控件：Button、IconButton、TextField、TextArea、Select、Checkbox(Group/Cards)、Radio(Group/Cards)、Switch、Slider、SegmentedControl。
  - 浮层：Dialog、AlertDialog、Popover、HoverCard、DropdownMenu、ContextMenu、Tooltip、Toast。
- **默认密度（A 数值 → C 结论）**：默认正文 16px（size 3）、按钮 32px（size 2）、Card size 1、SegmentedControl size 2。这是桌面鼠标密度：**32px 按钮低于 44–48dp 触控目标**，16px 正文在 411dp 手机上会挤压中英混排行。Themes 默认值不可直接照搬到手机自绘页；可借的是标度与「Section 节奏 + Container 限宽 + Inset 拉齐」这三个结构手法。
- Themes 不提供 page-level 模板（无设置页、无顶栏、无导航组件）；shadcn Blocks 等生态才在 Primitives 上组装模式。这一点与纸墨仪「一屏 = 状态卡 + 键位图 + 偏好 + 诊断」的自定义结构不冲突：Radix 只要求每个构件可独立组合。

## 9. 可访问性

- **官方口径（A）**：按 WAI-ARIA design patterns 实现；官网「Screen reader tested — We test Primitives with common assistive technologies」——**未点名具体读屏软件**；第三方文章称 JAWS / NVDA / VoiceOver，官方文档未找到原文（B）。Releases 页 2026-12-28 抓取时**没有**公开的浏览器/读屏测试矩阵或版本支持政策；release notes 里有大量 AT 修复条目（如 Dialog 关闭态 forceMount 内容对 AT 隐藏、NavigationMenu 不再产生不可见 `aria-hidden` 焦点停靠点、Select 在焦点迁移前不把活动 Trigger 从无障碍树移除、Toast viewport 在 modal popover 打开时对 AT 隐藏等，B/A 混合）。
- **内建机制（A）**：
  - 角色/标签：Dialog → role=dialog + Title/Description 自动接 aria-labelledby/describedby；Select → combobox + ListBox 模式；Checkbox/Switch → 原生隐藏 input 与 label 关联、role=switch + aria-checked；Form 提供 server-side 校验与原生校验消息模式。
  - 焦点管理：modal Dialog 焦点陷阱 + 下层 inert；关闭后焦点归还 Trigger（`onCloseAutoFocus`）；roving tabindex（Tabs、Toolbar、ToggleGroup、Menubar、RadioGroup）；Select「Focus is fully managed」。
  - 键盘：Esc 关闭并回焦；Space/Enter 激活；方向键导航；typeahead（Select、DropdownMenu、Menubar）；Home/End、PageUp/PageDown（Slider）。
  - 碰撞与溢出：Popper（avoidCollisions + flip + shift + sticky + hideWhenDetached）；Select 隐藏原生滚动条并给 ScrollUpButton / ScrollDownButton 作溢出提示与滚动入口。
  - 滚动锁定：modal Dialog 锁 body 滚动并补滚动条宽度防布局跳动（依赖 `react-remove-scroll-bar`）。
  - 辅助原语：VisuallyHidden、AccessibleIcon、Label、Portal、Slot、DirectionProvider（RTL）。
  - 焦点可见：Themes 统一 `outline: 2px solid var(--focus-8)`（编译 CSS 出现 20 处），TextField 另有 `--text-field-focus-color`。
- **边界/不足**：asChild 自定义目标时无障碍责任转给使用者；Themes 默认尺寸对触控不友好；无公开 AT 测试矩阵；Web 的「focus ring / inert / scroll lock」在 Android 自绘 Canvas 里没有直接对应物，只能转译为「焦点框绘制 + 父容器拦截触摸 + 返回键回焦」。

## 10. 反模式

1. 用 `asChild` 包不 spread props / 不 forwardRef 的自定义组件——官方直说「it will break」，行为与 ref 断链。
2. 给 Primitives 写样式却依赖内部类名或层级，而不是 `[data-state=…]` 等属性选择器——状态一变样式即失效。
3. Dialog 不提供 Title/Description 又不显式 `aria-describedby={undefined}`：Radix 会警告，且读屏用户失去上下文。
4. 用 `asChild` 改语义元素后不验证可访问性（官方：责任在实现者）。
5. 期待 Primitives 自带动画/过渡/时长标度：没有；不写 keyframes 就没有任何动效，也不应绕过 Presence 用 JS 动画库（除非 `forceMount`）。
6. 在 Themes 上叠一套平行色板而不覆写 step 9 / a9、或让自定义 CSS 先于 Themes 加载——层叠失败。
7. 把 Themes 默认值当移动端设计规范：32px 按钮、16px 正文、无最小触控尺寸保证（C）。
8. 把 Radix 当成永远的创新前沿：2025–2026 新组件缺位、团队重心转 Base UI、shadcn 默认已切 Base UI（A+B）；新 Web 项目按默认走会选 Base UI。

## 11. 工程代价

- **包体积（A，npm registry）**：`@radix-ui/themes@3.3.0` unpacked ≈ **4.91 MB**（含全部色系 CSS 模块与 `styles.css`，可按需只引单色模块）；统一包 `radix-ui@1.10.1` unpacked ≈ 122 KB（不含依赖）；Primitives 也可按单包安装（30+ 个 `@radix-ui/react-*` 包）。
- **依赖**：Themes → `@radix-ui/colors`、`classnames`、`radix-ui`、`react-remove-scroll-bar`。Primitives 的 selector 用 `:where()` 把特异性压到 0，覆盖样式容易。
- **组合复杂度**：一个浮层组件要写 6–12 个 Part（Select 约 15 个 Part）；自由组合换来样板代码，因此 shadcn 这类「源码分发」模式流行。
- **CSS 自由度**：Primitives 100% 自由；Themes 约定 `.rt-*` 类与 token 名，需引编译后 `styles.css` 或 PostCSS 源；主题定制主要靠 CSS 变量覆写与后加载。
- **维护风险**：Radix 仍在发版但创新暂停；Themes 约 11 个月一个 minor；shadcn 2026-07-02 起新项目默认 Base UI（迁移点是 `asChild` → `render` prop、`onOpenChange(open, details)` 等）；已有 Radix 用户官方建议「不迁移」。对跨体系综合的参考价值：**数值与原则稳定可引，API 细节在分流期，不宜作为「必须对齐的 API 标准」**。
- **与自绘 Java Canvas 的转译关系（C）**：Radix 的 `data-*` ≈ 我们 View 的内部 state 枚举；CSS 变量 ≈ model → Paint 的颜色/尺寸快照；`--scaling` ≈ 用 `sp` + 全局系数；Presence ≈ 我们「动画结束再切终态」。全部是理念转译，不是代码复用。

## 12. 审美取向

- **一句话气质**：中性、克制、像量具一样精密的开发者工具底子——库只守行为与可访问性底线，把视觉决定权交出去。
- **3 个关键词**：Unstyled（无样式内核）、12-step color scale（12 级色阶）、data-state 驱动。
- **一眼认出的形式特征**：Indigo 9 号实底主按钮（hover 10 号）+ 3/5 号浅底交互面 + 11/12 号两级文字 + 2px `--focus-8` 焦点环；中等偏紧的圆角（radius-3 约 6px、卡片 8px 左右）；`panelBackground="translucent"` 的半透明面板；SegmentedControl 里浮起的浅色选中指示器；系统字体栈；几乎没有动效（100–120ms 微过渡 + `cubic-bezier(0.16, 1, 0.3, 1)` 仅用于浮层进场）。

---

## 对下滑快捷键设置页的可借鉴清单

1. **12 步色阶语义切分（含 alpha 自动协调）**
   - 借什么：每个色系按「1–2 背景、3–5 交互面、6–8 边框/焦点、9–10 实底、11–12 文字」切 12 步，并配 alpha 变体让叠层自动协调。
   - 怎么落到自绘设置页：在 `ui/Palette.java` 保留现有 OKLCH 令牌名，为纸/墨/赭/状态色各补「交互面 3 级（静/悬停/按压选中）」「边框 3 级（分隔/描边/焦点）」；按压态与分段选中态改读对应步，不再用「叠 5–8% 墨/白」的临时公式；`PaletteTest` 锁 step 11 ≥ 4.5:1（大字 ≥ 3:1）、step 12 ≥ 7:1，亮暗各一套。
   - 风险：Radix 数值是为 P3 Web 调校的，暖纸底色上 alpha 叠色会偏移对比度，必须逐组实测；令牌数量从 14 增到 ~30，要在 `Palette` 里用「色系 × 步」二维表生成，避免手写常量漂移。

2. **`data-state` 式单一状态字段驱动绘制**
   - 借什么：每个有状态组件只暴露一个 `state`（open/closed、checked/unchecked、active/inactive、highlighted、disabled），样式（绘制）只按状态派生。
   - 怎么落到自绘设置页：给 `ToggleRow`、`SegmentedRow`、`ActionRow`、`DiagnosticsCard`、`PillButton` 各建一个状态枚举 + 纯函数 `visualOf(state)` 返回颜色/位移/描边，`onDraw` 只 `switch(state)`；TalkBack 的 `stateDescription` 也从同一枚举派生，杜绝「绘制说开、无障碍说关」。
   - 风险：Java 无属性反射，枚举到绘制参数的分支要避免在 `onDraw` 中分配（把 `visualOf` 结果缓存或写成返回基本类型的 `switch`）；状态字段与业务 model 只能有一个写入入口（`setModel` 统一推导 state）。

3. **`--focus-8` 焦点环 + `asChild` 式行为委托**
   - 借什么：2px 实线焦点环用 step 8 色；同一个视觉行用「委托」挂不同行为（开关 / 分段 / 箭头 / 动作）而不新增 View。
   - 怎么落到自绘设置页：非触摸模式（`!isInTouchMode()` 或 TalkBack/键盘焦点）时，在可聚焦控件外沿画 2dp 焦点环（卡片内缩 2dp 或外扩 2dp 留白），与 1px 常态描边区分；行控件用 `RowDelegate` 接口（`onDrawTail`、`onTouch`、`onKey`、`describe`）组合 Switch/Segmented/Chevron，保持 25 个 View 上限。
   - 风险：触屏上焦点环会误现，需按 `isInTouchMode()` 且随 `onFocusChanged` 切换；焦点环外扩会与相邻行重叠，行高 56–62dp 下要预留 2dp；委托在 `onDraw`/`onTouch` 热路径必须零分配（接口调用 + 缓存数组）。

4. **100–140ms 微过渡 + 只动 opacity / transform，并受 `prefers-reduced-motion` 式守卫**
   - 借什么：高频微交互（开关、分段指示器、按压）用 100–120ms 的短过渡，只过渡合成友好属性；入场动画挂在「无减少动效偏好」条件内。
   - 怎么落到自绘设置页：把开关 240ms、分段滑块 240ms 收到 ~120–140ms（沿用 `(0.2, 0, 0, 1)`），只做 alpha 与位移插值；520ms 下滑演示保留为一次性叙事动画；所有动画继续受 `ValueAnimator.areAnimatorsEnabled()` 守卫（已有），呼吸环不缩短。
   - 风险：120ms 在 60Hz 只有约 7 帧，曲线要重新调，否则显得「跳」；减少动态效果需在动画启动前判断而不是过程中，避免半程截断；自绘 View 没有硬件合成层，短时长意味着每帧要局部 `invalidate` 控制重绘面积。

5. **`trim` 光学对齐（首行 0.42em / 末行 0.36em 的裁切思路）**
   - 借什么：文字块画完行框后，按字体的 ascent/descent 裁掉首行上留白与末行下留白，让文字视觉顶与图标、开关、边框对齐。
   - 怎么落到自绘设置页：`StaticLayout` 绘制时以外行顶部为「视觉顶」，用 `Paint.getFontMetrics()` 的 `ascent/descent` 计算偏移，对行标题（14.5sp/500）和卡片标题应用；分段标签、按钮标签同法做垂直居中。
   - 风险：Radix 的 0.42em/0.36em 是拉丁字面，汉字字面更满，直接套会裁过头；中英混排应分别取系数（中文约取拉丁的 70–80%，推断）并在 `PaletteTest` 之外补一组像素对齐截图校验。

6. **`Container` 448/688/880/1136 与断点 520/768 的两档宽度策略**
   - 借什么：内容宽度分档（手机 ≈ 448 内，宽屏 688 居中），用明确断点切换而不是单一阈值。
   - 怎么落到自绘设置页：现在「>560dp 居中」改为两档：窄档（<600dp，411dp 屏左右 16dp 边距，单列）、宽档（≥600dp，内容最大 688dp 居中，状态卡与偏好卡可并排两列）；继续复用现有 16dp 边距与 20dp 卡片圆角。
   - 风险：折叠屏展开/平板横屏会进入宽档，双列会改变 TalkBack 焦点顺序，需保证列序与源码顺序一致；宽档最大 688dp 在 411dp 的 1.5 倍字号下仍要能折回单列。

7. **`DataList` + `Callout` 的诊断与状态表达**
   - 借什么：诊断明细用「标签-值」定义列表；状态提示用 Callout 式「只有边缘条 + 状态点着色、正文保持中性」的克制表达。
   - 怎么落到自绘设置页：把诊断卡展开后的 8 行等宽数据按 DataList 两列排（标签列 11.5sp、值列 mono 右对齐或左对齐，沿用现有动态列宽）；状态卡异常时只把状态点、标题前 3dp 竖条与描边换成警示/危险色，底色仍为卡片色（现在「底色按警示色轻微着色」可保留 ≤ 6% 透明度）。
   - 风险：Callout 着色面积增大后对比度要重测（`PaletteTest` 补异常态组合）；DataList 的值列在中英混排下宽度跳动，长值需省略或换行策略，不能挤压标签列。

8. **`panelBackground="solid"` 的实底原则 + `highContrast` 双档**
   - 借什么：信息密集区用实底、装饰层才用半透明；每个色组合提供 highContrast 档给低视力/强光环境。
   - 怎么落到自绘设置页：帮助面板之外的浮层（诊断展开区、快捷键说明气泡）若与底层内容重叠，一律实底 `card` 不透明；`Palette` 增加一组「高对比」变体（次文从 5.4:1 提到 ≥ 7:1、描边加深一档），由系统「高对比度文字」设置或页内开关触发，不改布局。
   - 风险：多一套高对比色板意味着 `PaletteTest` 契约翻倍（亮/暗 × 标准/高对比），维护成本与令牌表生成逻辑要跟上；高对比下 `accentSoft` 底与强调色的区分度会缩小，需要单独验证选中键的辨识度。

---

## 来源（2026-12-28 核对）

- 官方文档：radix-ui.com/themes/docs/theme/{spacing,color,typography,radius,dark-mode}；radix-ui.com/themes/docs/components/{theme,text,button,container,card,segmented-control}；radix-ui.com/primitives/docs/{overview/introduction,overview/releases,guides/animation,guides/composition,guides/styling,components/dialog,components/select}；radix-ui.com/colors/docs/palette-composition/understanding-the-scale。
- 官方源码/发布物：github.com/radix-ui/themes（`packages/radix-ui-themes/src/styles/tokens/{space,radius,typography}.css`、`components/_internal/base-button.css`、releases 页 3.3.0）；`unpkg.com/@radix-ui/themes@3.3.0/styles.css`（编译 CSS）；npm 各 `@radix-ui/*` 包 `dist/index.mjs`（`--radix-*` 变量提取）。
- npm registry：`@radix-ui/themes`、`radix-ui`、`@radix-ui/react-dialog`、`@base-ui/react` 的版本时间、unpackedSize、周下载量（api.npmjs.org）。
- 收购与沿革：workos.com/blog/series-b（2022-06-01 收购 Modulz）；techcrunch.com 2022-06-01 报道。
- Base UI 分流：shadcn-ui/ui changelog《July 2026 - Base UI as the Default》（2026-07-02，raw.githubusercontent.com 原文）；社区讨论（B）见 shadcndeck.com、adroit.io、javascript.plainenglish.io、greatfrontend.com 等 2025–2026 年文章。
