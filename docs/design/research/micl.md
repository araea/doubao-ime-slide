# MICL 研究档案

> 研究对象：**MICL — Material-Inspired Component Library**（真实公开体系，非推定对象）。
> 约定：未标「推断」的陈述均可在文末一手来源（官方 README、npm 10.0.0 包内源码/README/编译 CSS）核对；标「推断」的是研究者判断，供综合阶段取舍。

| 元信息 | 内容 |
| :--- | :--- |
| 名称 | MICL = Material-Inspired Component Library；标语 “Material Design 3 Expressive for the plain web” |
| 推定对象 | 否。联网查证为真实对象：WebSearch 中英文查询均唯一指向 `henkpb/micl` |
| 维护方 | GitHub `henkpb`；npm 发布者与 package.json author 为 “MICL Hermana”；LICENSE 为 “Copyright (c) 2025 Hermana”。个人/小团队项目 |
| 官方地址 | https://github.com/henkpb/micl ；文档站 https://henkpb.github.io/micl ；npm `material-inspired-component-library` |
| 首发 / 最新 | npm 首版 2025-08-09；最新 10.0.0（2026-09-26，共 41 个版本）；仓库 566 commits，最后提交 2026-09-27 |
| 活跃度 | 35 stars / 2 forks / 1 open issue；2025-08 至 2026-09 持续发版（多数月份有版本，major 间隔 1–2 个月且多含破坏性改名）；2026-09-27 后截至研究日无公开提交 |
| 许可 | MIT |
| 体量 | 31 组件、4 个 foundation、11 套主题 × 6 种对比度方案；全量 `micl.css` 368 KB（未压缩）、运行时 `micl.js` 45.4 KB min / 14.1 KB gzip；编译 CSS 内 885 个不同的 `--md-comp-*` 令牌名 |
| 研究日期 | 2026-12-28 |
| 证据等级 | A（一手：官方 README + npm 10.0.0 tarball 内 SCSS/CSS/文档原文，联网抓取）。未做浏览器渲染实测；对比度为按 WCAG 2.x 公式复算 |

**查证说明**：查询 “MICL design system” 与「MICL 设计系统 UI」，命中 `github.com/henkpb/micl`、npm 包与 socket/snyk 镜像页；学术文献中另有无关的 “MICL” 缩写。排除的相近名：MUI（React，M2 血统）、material-web（Google 已停止开发，MICL 的对照对象）、Beer CSS（HTML+class 的 M3 实现）、MIUI/HyperOS 与 Ant Design Mobile（手机 OS/移动端库，不叫 MICL）。其母规范为 Google 的 Material Design 3 Expressive（2025-05-13 发布，含弹簧动效与 35 形状库），MICL 自称「首个上 Web 的 M3 Expressive 实现」。

## 1. 身份与定位

- 是什么：用「原生 HTML 元素 + 现代 CSS」实现 Material Design 3 与 M3 Expressive 的开源组件库；不是独立设计语言，视觉规范全部来自 M3（README 明言 “Not a Bootstrap look-alike”）。
- 为什么存在：Google 停掉 `material-web` 后 Web 失去 M3 参考实现，M3 Expressive 尚未上 Web（README，2026-09）。
- 差异点：无 custom elements、无框架、零运行时依赖、多数组件零 JS；JS 只做增量行为（listbox 键盘、bottom sheet snap 等）；`micl.initialize()` / `micl.cleanup()` + MutationObserver 自动初始化。
- 边界：Chromium 完整体验，Firefox 优雅降级，legacy 浏览器明确为非目标。
- 推断：它更像「规范参考实现 + 令牌库」，而非产品级组件库；对我们最有价值的是令牌数值、状态/动效规则与文档写法，代码本身不可迁移。

## 2. 设计哲学与核心理念

1. **Native HTML first**：进度条是 `<progress>`，对话框是 `<dialog>`，菜单是 popover，导航栏是 `<nav>`；组件 = 自己的标记 + 一个 class。
2. **Almost no JavaScript**：全部交互行为在约 14 KB(min+gzip) 单文件内，可按组件切片；「表单能提交、`<dialog>` 能困住焦点、`<progress>` 自动播报状态」。
3. **Modern CSS 展示场**：注册 `@property`、container style queries、typed `attr()`、`clip-path: shape()`、anchor positioning、Popover API、Invoker Commands。
4. **忠实 M3 Expressive**：动效物理（spatial 超调 / effects 不超调）、形状库与形状渐变（CSS 过渡 `d` 属性）、emphasized 字阶。
5. **令牌按需装载（à la carte）**：`--md-comp-*` 组件令牌 + 每组件独立 CSS/JS；Sass mixin `@include token(...)` 只发射用到的令牌；`dist/base` 只含 7 个间距 + 图标尺寸。
6. **无障碍与国际化默认开启**：原生语义、RTL 自动镜像（`:dir()`）、`prefers-reduced-motion` 全量归零、`forced-colors` 映射。
7. 推断：核心气质是「平台优先、渐进增强、零 hydration」，与纸墨仪「自绘、单遍、少 View / 无 AndroidX」同构——都选择用平台原生能力而非框架抽象。

## 3. 度量体系

| 类别 | 令牌与数值（事实） |
| :--- | :--- |
| 间距 | `--md-sys-padding-*`：xxs 4 / xs 8 / s 12 / m 16 / l 20 / xl 24 / xxl 28 px；icon 24px；state-layer 视觉盒 40px；最小目标 48px |
| 圆角 | none 0 / extra-small 4 / small 8 / medium 12 / large 16 / large-increased 20 / extra-large 28 / extra-large-increased 32 / extra-extra-large 48 / full 50%；另有 top/start/end 方位变体 |
| 断点 | compact ≤599 / medium 600–839 / expanded 840–1199 / large 1200–1599 / extra-large ≥1600（px） |
| 布局 | window margin 16（compact）/ 24（≥medium）；pane spacer 24、堆叠 8；固定 pane 宽 360（expanded）/ 412（large）；card margin 8；dialog 距屏 48；bottomsheet 顶留 72 |
| 高程 0–5 | 双层阴影（主影 0.30 + 环境影 0.15，色取 `shadow` 角色）：L1 `0 1px 2px 0 / 0 1px 3px 1px`；L2 `0 1px 2px / 0 2px 6px 2px`；L3 `0 1px 3px / 0 4px 8px 3px`；L4 `0 2px 3px / 0 6px 10px 4px`；L5 `0 4px 4px / 0 8px 12px 6px` |
| Switch | 轨道 52×32、描边 2；滑块 16（关）/ 24（开）/ 28（按下）px；滑块带勾/横图标（可清空） |
| 选择控件 | Checkbox 18×18 r2、描边 2、勾粗 2；Radio 20px 环宽 2；Slider 五档 xs–xl：轨道高 16/24/40/56/96、滑块高 44/44/52/68/108、轨道圆角 s/s/m/l/xl |
| Button | 五档 xs–xl：高 32/40/56/96/136，默认胶囊（radius = 高/2）；`--square` 变体圆角 m→l→xl，按压降一级（m→s、l→m…） |
| 列表/导航 | List item 单/双/三行最小高 56/72/88，左右 16、上下 10，leading/trailing 图标 20，间距 12，segmented gap 2；Navigation bar 高 64（tall 80），active indicator 56×32，图标 24，icon–label 4 |
| 浮层 | Dialog 宽 280–560、padding 24、圆角 28；Bottom sheet padding 24、圆角 28（仅顶）、drag handle 32×4、拖到 <48px 自动关、初始高 = 内容高且 ≤ 屏高 50%；Snackbar 宽 320–600、底距 8、padding-inline 16、高 48 / 68（两行）、圆角 4；Card padding 16、gap 8、outline 1 |

- 密度：只有 M3 默认密度 0，没有 compact/comfortable 密度令牌（推断：Web 端未实现 M3 density 概念）。
- 411dp 手机对应 compact 档：margin 16、无 rail、navigation bar 64、dialog 四边留 48、snackbar 底距 8。

## 4. 色彩与表面

- **模型**：M3 color roles，静态 RGB 三元组 `rgb(r g b)`（空格语法），不是 OKLCH；主题文件不含 HCT 源数据（推断：由 Material 主题工具预生成）。
- **主题**：11 套（airblue, barnred, citrine, gray, greenery, hermana, illuminating, magenta, mocha, olivegreen, peri）× 6 方案（`light` / `light-medium-contrast` / `light-high-contrast` / `dark` / `dark-medium-contrast` / `dark-high-contrast`）= 66 个方案 class，可挂在 `body` 或任意子树。
- **命名**：`--md-sys-color-*` 角色 + `--md-comp-<component>-*` 组件令牌；9.0.0 起全部 CSS 自定义属性由 `--md-sys-*` 改名 `--md-comp-*`（破坏性）。组件只读角色，不写死色值。
- **角色（约 49 个）**：primary / on-primary / primary-container / on-primary-container，secondary、tertiary、error 各四件套；surface、on-surface、surface-variant、on-surface-variant、outline、outline-variant、shadow、scrim；inverse-surface / inverse-on-surface / inverse-primary；primary/secondary/tertiary 各 fixed、fixed-dim、on-fixed、on-fixed-variant；surface-dim、surface-bright、surface-container-lowest / low / [默认] / high / highest。
- **表面层级**：用 5 档 surface-container 表达高程，阴影只作辅助；暗色表面带主色色相（olivegreen dark `surface` = `rgb(19 20 13)`），不是中性灰。
- **olivegreen 样例**（light / dark）：primary `rgb(90 99 30)` / `rgb(194 205 124)`；on-primary `255 255 255` / `45 52 0`；primary-container `223 233 149` / `67 75 6`；surface `252 250 237` / `19 20 13`；on-surface `27 28 20` / `228 227 214`；on-surface-variant `71 72 59` / `200 199 183`；outline `120 120 106` / `145 146 131`；outline-variant `200 199 183` / `71 72 59`；inverse-surface `48 49 40` / `228 227 214`；error `186 26 26` / `255 180 171`。
- **对比度复算**（WCAG 2.x；light / dark）：on-surface/surface 16.4 / 14.3；on-surface-variant/surface 8.9 / 10.9；primary/surface 6.2 / 10.9；on-primary/primary 6.5 / 7.7；outline/surface 4.3 / 5.9；outline-variant/surface 1.6 / 2.0。→ 正文与强调色达 AA+；`outline` 只用于非文本描边（4.3 不够正文 4.5:1），`outline-variant` 只作装饰分隔（<3:1）；medium/high-contrast 方案负责补强（如 light-hc primary `rgb(41 47 0)`）。
- **状态层与遮罩**（全局状态令牌）：hover 8% / focus 10% / pressed 10% / dragged 16% / disabled 38% / backdrop 32%（scrim）；ripple 以 0.6 倍率、750ms 扩散；颜色取 `on-surface` 或组件 state-layer-color，不另造色。
- **反色用法**：Snackbar 用 inverse-surface / inverse-on-surface，动作文字 inverse-primary；Slider 值指示器同构；Slider 轨道为 primary + secondary-container。
- **forced-colors**：整套映射到 Canvas / CanvasText / Highlight / HighlightText / ButtonText / GrayText，不改结构。
- 推断：无 dynamic color（壁纸取色）；11 套主题是固定预生成；对我们的意义是现成的「亮/暗/中/高对比」四档范式，而非其色相。

## 5. 排版体系

- **字族**：`--md-ref-typeface-plain` 与 `-brand` 均为 `Google Sans, system-ui, sans-serif`；字重 400/500/700；不打包字体（走 Google Fonts）；`--md-ref-typeface-plain-narrow: 1` 在支持 CSS `if()` 的浏览器里把 16 个小字阶 tracking 归零（窄字面用）。
- **31 个 typescale** = 16 基础 + 15 emphasized（emphasized 加粗一档：brand 系列 500，title-medium/small 与 label 全 700，body 500；tracking 另算）。
- **代表字阶**（size/line-height，rem，1rem=16px；tracking 为 px）：display-large 3.5625/4（57/64，−0.2px）；headline-large 2/2.5（32/40）；headline-small 1.5/2（24/32）；title-large 1.375/1.75（22/28）；title-medium 1/1.5、500、+0.2；title-small 0.875/1.25、500、+0.1；body-large 1/1.5、+0.5；body-medium 0.875/1.25、+0.2；body-smallmedium 0.8125/1.125、+0.4；body-small 0.75/1、+0.4；label-large 0.875/1.25、500、+0.1；label-medium 0.75/1、500、+0.5；label-small 0.6875/1、500、+0.5。
- **规律**：tracking 用 rem 记（随字号缩放）；小字正字距、大字号零或负字距；emphasized 不放大字号，只加粗/改 tracking。
- 推断：Google Sans 无 CJK 字形，中英混排回落 system-ui（中文走系统字体）；其小字正字距对中文和「中英之间」意味着额外字距，中文为主的界面应另立中文字号/行高（M3 未给）。

## 6. 组件语法

- **31 组件**：Accordion, Alert, App Bar, Badge, Bottom sheet, Button, Button group, Card, Checkbox, Chip, Date picker, Date range picker, Dialog, Divider, Icon button, List, Menu, Navigation bar, Navigation rail, Progress indicator, Radio button, Select, Shapes, Side sheet, Slider, Snackbar, Split button, Stepper, Switch, Text field, Time picker。
- **4 个 foundation**：Layout（rail + panes、safe-area、断点）；Field（表单栅格 row-gap 24，可选 48px 图标列）；Form（原生 Constraint Validation API + 复选计数规则，自身无 CSS）；Scrollbar（8px 圆角拇指、2px 透明槽、outline 色）。
- **状态模型**：resting / hover / focus / pressed / dragged / disabled / selected / selected-(hover…disabled)；`:focus-visible` 才出 3px `secondary` 焦点环（外偏 2px / 内偏 −3px）；按下态 layer 10%；ripple 自 pointerdown 起播（8.0.0+）。
- **变体**：Button 5 风格（text / filled / tonal / elevated / outlined）× 5 尺寸 + toggle（`aria-pressed`，无 JS 的 label 形式）+ split button + button group（standard 间距 18/12/8，connected 间距 2px 且内角变小）；Card 3 种（elevated / filled / outlined，可点用 `<a>`、可展开用 `<details>`）；List 单/双/三行、segmented、selectable（自动升格 listbox）；Chip assist / filter / suggestion；Dialog basic / fullscreen / docked（anchor 定位，滚动时 header 抬升）；Bottom sheet co-existing（popover=manual）/ modal / resizable（`data-miclsnapheights`，键盘循环各档，Pointer 就近吸附）；Snackbar 单行 48 / 双行 68，`data-micldelay` 计时在指针悬停或内部按钮获键盘焦点时暂停。
- **形态语言（Expressive）**：按下/选中时形状变圆——list item resting r4 → hover r12 → focus/pressed/selected r16；button 按压圆角降一级；35 个 shape（circle, square, pill, diamond, clover-4/8, cookie-4/6/7/9/12, burst, boom, flower, heart…，viewBox 100×100）经 CSS `d` 属性做 morph（默认 expressive default spatial）。
- 推断：这是「令牌驱动的变体矩阵」——同一组件用 `--md-comp-*` 覆写即可派生出尺寸/形状/颜色变体，无需新 class；适合借鉴为自绘控件的参数表思路。

## 7. 动效规律

| 方案令牌 | 时长 | cubic-bezier |
| :--- | :--- | :--- |
| expressive fast spatial | 350ms | (0.42, 1.67, 0.21, 0.90) |
| expressive fast effects | 150ms | (0.31, 0.94, 0.34, 1.00) |
| expressive default spatial | 500ms | (0.38, 1.21, 0.22, 1.00) |
| expressive default effects | 200ms | (0.34, 0.80, 0.34, 1.00) |
| expressive slow spatial | 650ms | (0.39, 1.29, 0.35, 0.98) |
| expressive slow effects | 300ms | (0.34, 0.88, 0.34, 1.00) |
| standard fast / default / slow spatial | 350 / 500 / 750ms | (0.27, 1.06, 0.18, 1.00) |
| standard fast / default / slow effects | 150 / 200 / 300ms | 同 expressive effects |

- **两类曲线**：spatial 的 y1>1（超调弹簧的贝塞尔近似，管位移/尺寸/形状/旋转）；effects 无超调（管颜色/透明度/状态层）。旧曲线保留为 Sass 变量：emphasized (0.2, 0, 0, 1)、emphasized-decelerate (0.05, 0.7, 0.1, 1)、standard-decelerate (0, 0, 0, 1) 等。
- **16 个经典时长**：short1–4 = 50/100/150/200；medium1–4 = 250/300/350/400；long1–4 = 450/500/550/600；extra-long1–4 = 700/800/900/1000 ms。
- **组件默认映射**：Switch 滑块移动/缩放与变色 expressive-slow-effects 300ms；Card 展开/折叠 expressive-default-spatial 500ms；Dialog 开 slow-spatial 650ms、关 fast-spatial 350ms；Bottom sheet 开/改高 slow-spatial 650ms、关 default-spatial 500ms；Snackbar 进 default-spatial 500ms、退 fast-spatial 350ms；Button 形状/高程/状态层 fast-spatial 350ms；List 状态变化 default-effects 200ms；Slider 值指示器显/隐 300 / 500ms 不对称；Ripple 750ms。
- **编排**：退出快于进入（约为进入的 0.54–0.7×）；波纹在 pointerdown 起播；波浪进度条只动 transform（合成器动画，无逐帧重绘）。
- **减少动态效果**：`prefers-reduced-motion: reduce` 把 16 个经典时长、12 个方案时长、ripple 时长全部置 0ms，组件代码无需各自判断；10.0.0 才补齐所有组件（说明逐组件补丁易漏）。dist JS 内无 `prefers-reduced-motion` 查询。
- 推断：Web 用 cubic-bezier 近似 Compose 的弹簧物理（stiffness/damping/velocity）；与纸墨仪现有 (0.2, 0, 0, 1) / (0.16, 1, 0.3, 1) 同族，但 M3 的 spatial 允许超调、且把「效果类」单独拆出。

## 8. 信息密度与信息架构

- **密度**：无密度令牌（默认密度）；触控目标 48px 统一由 `--md-sys-state-target-size` 提供，小控件用不可见 `::before` 扩到 48（button xs/s 高 32/40、checkbox 18、radio 20、switch 32 都靠它）。
- **布局骨架**：window = rail region + panes；导航条在 600 / 840 可自适应切为 rail；pane 固定宽 360（expanded）/ 412（large）；compact 单栏。
- **容器选型（IA 规则）**：短时状态/带动作反馈 → Snackbar（≤2 行、宽 320–600、底距 8）；补充任务 → Bottom sheet（初始=内容高且 ≤50% 屏高，可拖到 屏高−72）；打断性决策 → modal Dialog（`--fullscreen` 变体在 ≤599 时全屏）；非关键轻量 → popover 轻 dismiss dialog；导航层 → bar / rail / side sheet。
- 推断：M3 的行高压缩 density（-1/-2）未被 MICL 实现；411dp 高密度设置页应以 list item 56dp 为舒适基线（纸墨仪现行 56–62dp 正好对齐）。

## 9. 可访问性

- **语义**：原生元素优先（`<dialog>` 自带焦点陷阱与背景 inert、`<progress>` 自动播报、`role="switch"` 加在原生 checkbox 上、同名 radio 单一 tab 停靠 + 方向键）；listbox 自动升级（role=listbox/option、aria-multiselectable、aria-selected 与 checkbox 同步）；disabled card 用 `inert`（7.0.0 取代修饰类）；错误用 `aria-invalid="true"` 取代 error class（10.0.0）；Select 的 `aria-description` 放在 `<option>`。
- **焦点与键盘**：焦点环 3px `secondary`；Menu、Time picker 支持 Home/End；Bottom sheet 的 drag handle 用键盘循环 snap 高度；Dialog 默认 `closedby="closerequest"` 保留 Esc，`autofocus` 给最不破坏性的动作。
- **触控**：48×48 最小目标，由全局令牌 + 伪元素扩展，不放大视觉尺寸。
- **对比**：6 种对比度方案；标准方案正文 14–16:1、次文 8.9–10.9:1、primary 6.2–10.9:1（olivegreen 复算）；medium/high-contrast 进一步拉开 outline 与容器色。
- **动效**：reduced-motion 全量零时长（见 §7）。
- **其他**：RTL 自动镜像；forced-colors 映射；Snackbar `role="status"` + `aria-atomic="true"`，计时在悬停/键盘焦点时暂停；Dialog 用 `aria-labelledby` / `aria-describedby`；波浪进度条尊重 `aria-valuemin`，`aria-valuemax` 默认 100（0–1 范围需显式 `aria-valuemax="1"`）。
- **缺口（事实）**：README 与组件文档未声明 WCAG 等级；无 200% 缩放/大字号密度指导；无 reduced-transparency 支持。
- 推断：可照搬的是「每个组件 README = 用法 + 变体 + 完整 token 表 + Accessibility 小节 + Compatibility 小节」的契约式写法。

## 10. 反模式

- 可点卡片（`<a>`）内再嵌按钮/链接；`tabindex="0"` 却无 role 与 Enter/Space 处理（README 点名的「能聚焦但不能操作」）。
- 用 popover 轻 dismiss dialog 承载关键决策；`closedby="none"` 拿掉 Esc 逃生；不给 `autofocus` 让焦点落在破坏性按钮。
- 切换按钮两态改文案（应保持 label 不变，用 `aria-pressed` 表达）；icon-only 按钮缺 `aria-label`；装饰图标未 `aria-hidden`。
- 用 `disabled` 表达校验错误（应用 `aria-invalid`）；只靠颜色传达错误；drag handle 无键盘等价；Snackbar 带动作还自动快速退场。
- 把字面时长写进组件覆盖（会绕过 reduced-motion 的 0ms）；把组件令牌设在错误层级（Slider 尺寸令牌须设在容器/祖先而非 `input`）。
- 把 MICL 当 Bootstrap 式可换肤基座（README 明示）；9.0.0 后仍沿用 `--md-sys-*` 的组件令牌旧名。
- 推断（自绘界面易犯）：用重阴影代替 surface 层级；纯黑阴影/纯白表面；只靠 hover 才出现的操作（手机无 hover）；把 50% 屏高的 Bottom sheet 当作唯一浮层尺寸。

## 11. 工程代价

- **现代 CSS 依赖**：`@property`、container style queries、typed `attr()`、`clip-path: shape()`、anchor positioning、Popover API、Invoker Commands、`interpolate-size`、`@starting-style`、`transition-behavior: allow-discrete`、scroll-driven animations、relative color syntax、`:has()`、`:dir()`、`color-mix()`。Chromium 完整体验；Firefox 降级（accordion 无动画、波浪 100% 方头、dialog 直接出现）；legacy 不支持。
- **体量**：全量 CSS 368 KB / 885 个组件令牌 / 48 个 dist CSS + 16 个 JS（datepicker 19 KB、timepicker 9.6 KB 最大）；按需加载要手工列依赖（如 datepicker 需连带 dialog、textfield、button、iconbutton、divider）。
- **变更成本**：版本史 1.1.0（2025-08）→ 10.0.0（2026-09）约 13 个月、41 个 npm 版本、9 个 major（2.0.0–10.0.0）；8.0.0、9.0.0 两次大范围令牌改名，10.0.0 再改 progress 令牌与 aria 语义——跟随升级必须改 CSS。
- **维护**：小团队/个人（566 commits、35 stars、1 open issue）；2026-09-27 后无提交（截至研究日约 3 个月静默；推断：节奏可能放缓，不宜当唯一上游）。
- **对我们**：可复用代码为 0（Web 技术栈与 Android Canvas/Java 17 无交集）；可复用的是令牌结构、数值、状态/动效规则和 README 的「token 表 + a11y 清单」写法。

## 12. 审美取向

- **一句话气质**：「圆润、有色面层级、会呼吸的几何」——在 Google 的 M3 Expressive 规范内，把 Material 的理性做成有弹性、有温度却不失秩序的日常工具感；MICL 自己不额外添加风格。
- **关键词**：Expressive / tonal surface / shape-morph。
- **形式特征**：大圆角（16–28，胶囊 50%）与按压/选中时的圆角变化；5 档表面色容器 + inverse 浮层代替重阴影；8/10/10% 状态层叠色代替边框；emphasized 字重（500/700）；35 形状库与 `d` morph；spatial 轻微超调、effects 严格无超调；进度条带波浪与粗线变体。
- 推断：与纸墨仪同为「语义令牌 + 亮暗 + 单一强调色」，但纸墨仪静态、克制、纸墨质感；MICL/M3E 更高对比、更多表面层级与形变。移动端适配靠 M3 规范（compact 断点、48dp、bottom sheet）而非 MICL 自身创新。

## 对下滑快捷键设置页的可借鉴清单

| # | 借什么 | 怎么落到自绘设置页（Java / Canvas） | 风险 |
| :--- | :--- | :--- | :--- |
| 1 | **三档对比度方案**（standard / medium / high，各带亮暗），HC 单独拉高 outline、primary、容器色 | `Palette.java` 在现有亮/暗外各加一档「高对比」覆写；外观分段增「跟随系统高对比」（`AccessibilityManager.isHighTextContrastEnabled()`）；`PaletteTest` 补契约：HC 下 `mutedFg` ≥ 7:1、`primary/onPrimary` ≥ 7:1、`border` ≥ 3:1 | 暖纸底在 HC 下必然变白或变深赭，丢掉「纸」的气质；令牌组从 18 组翻倍，图标 tint 与状态色要同步改；只加「高对比」一档即可，别做三档 |
| 2 | **surface-container 层级代替阴影**：5 档容器色 + inverse-surface，阴影仅辅助 | 卡片与页面改两档容器色（亮 `#F6F3EC` 页 / `#FEFDFB` 卡；诊断展开区、帮助面板再加一档）；1.5dp 投影保留为辅助；提示条继续用反色（已是 inverse-surface 思路） | 亮色暖纸与米白卡对比仅约 1.05:1，去掉描边就分不出层，必须保留 1px border；暗色 `#090C11→#13171E→#1E232B` 已近似 M3 结构可直接映射 |
| 3 | **按压 = 状态层 + 微形变**：pressed 10% 前景色叠层 + 按压时圆角变化（list item r4→r16，button 降一级圆角） | `onDraw` 用 `Paint` alpha 叠 10% `fg`（暗）/ 5% 墨（亮，沿用现约定）；按压时 `drawRoundRect` 半径做 350ms (0.27, 1.06, 0.18, 1.0) 级联：键帽 8→6dp、主按钮 10→8dp、选项胶囊 15→12dp；松手回弹 | 半径存字段、`drawRoundRect` 零分配；按压叠层需按令牌明暗切换并预混色；圆角幅度要小，否则像玩具；呼吸环等既有动画不能被打断 |
| 4 | **spatial / effects 双曲线 + 出入不对称**：位移/尺寸/形状可超调，颜色/透明度不超调；退出 ≈ 进入的 0.6–0.7× | `Ui.java` 增两条 `PathInterpolator`：spatial (0.38, 1.21, 0.22, 1.0) 500ms 用于开关滑块、分段滑块、键位图演示；effects (0.34, 0.80, 0.34, 1.0) 200ms 用于按压缩放外的颜色变化。帮助面板改 650ms 进 / 350ms 出，诊断展开 500ms、合上 300ms，提示条 200/150ms；保留 (0.2, 0, 0, 1) 作 legacy | 滑块用超调曲线会冲过 0/1，必须 clamp 或只让滑块位置超调；`ValueAnimator.areAnimatorsEnabled()` 的终态直落路径要保留；改 6 处时长牵动验收记录与单测 |
| 5 | **48dp 命中区 + 隐藏扩展**：视觉尺寸可小于 48，命中区统一 48，用不可见区域补齐 | 抽 `HIT_MIN = 48dp` 常量；顶栏帮助按钮 40dp 视觉 + 48dp 命中；分段折叠后每个选项、诊断卡两个按钮均 ≥ 48dp 等效区域；命中矩形与 TalkBack 焦点框共用同一 rect | 同行相邻目标的扩展区不能重叠（偏好卡 4 行 56–62dp 够）；触摸热路径保持零分配（rect 用 `float` 字段复用）；扩展后 `contentDescription` bounds 要同步 |
| 6 | **M3 形变语言收着用**：选中/展开才做一次形状升级（圆角变大或变小），其余保持静止 | 键位图选中键：赭石填充 + 圆角 6→10dp；诊断卡展开时头部圆角 20→24dp；不引入 M3 的 35 形状库与异形裁剪（与纸墨仪气质不合） | 圆角动画每帧重画，只用 `drawRoundRect` 不建 `Path`；同屏最多一处形变，避免「到处在动」 |
| 7 | **Snackbar 计时治理**：有动作时不自动快速退场；悬停/焦点在提示条上时暂停计时；`role=status` 式礼貌播报 | `SnackbarView`：无动作维持 3.2s 自动退场；有动作（如「查看」）改为 6s 或常驻 + 关闭按钮；TalkBack 触摸探索或焦点落在提示条上时暂停 `Handler` 计时，`onDetachedFromWindow` 清理；`announceForAccessibility` 走 `TYPE_WINDOW_STATE_CHANGED` 之外的 `LIVE_REGION_POLITE` | 状态机多一分支要补单测；常驻提示条不能挡住帮助面板/诊断按钮；暂停依赖无障碍焦点回调，API 差异要兜底 |
| 8 | **减少动态效果走「令牌归零」而非逐控件分支** | `Ui.java` 把散落的时长统一成 `dur(name)`：动画器关闭或 `Settings.Global.ANIMATOR_DURATION_SCALE == 0` 时返回 0；开关滑块、分段、诊断展开、面板、提示条、键位演示全部只读令牌；呼吸环直接不启动；新增动画禁止写字面时长 | 0ms 动画仍会走首帧→终帧两次 `invalidate`，可能闪旧帧，应直接 `setState` 终态；动画器开关变化（`areAnimatorsEnabled` 是静态）需在 `onResume` 重读；呼吸环启停继续绑定窗口可见性 |

## 来源

- 官方仓库与 README：https://github.com/henkpb/micl ；文档站 https://henkpb.github.io/micl
- npm 包与元数据：https://www.npmjs.com/package/material-inspired-component-library （10.0.0 tarball 内 `styles/*.scss`、`components/*/README.md`、`themes/olivegreen/*.css`、`dist/micl.css`）
- 仓库活动：https://github.com/henkpb/micl/commits/main.atom ；https://github.com/henkpb/micl/tags.atom
- 母规范：Material 3 Expressive（Google，2025-05-13）https://m3.material.io/blog/building-with-m3-expressive ；https://m3.material.io/styles/motion/overview/how-it-works

> 未联网核对项：无（全部事实经联网抓取）；未执行项：浏览器实际渲染与 axe/Lighthouse 审计、Firefox 降级行为实测、主题全部 11 套的逐色对比度复算（仅复算 olivegreen）。
