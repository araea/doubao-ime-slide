# MUI / Material UI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | **MUI**（公司/生态）· **Material UI**（核心库 `@mui/material`）· 同生态：MUI System、MUI X、Base UI、Pigment CSS（暂停）、Joy UI（暂停） |
| 维护方 | MUI（法人 Material UI SAS, trading as MUI），2014 年由 Olivier Tassinari（Co-founder, CEO）与 Matt Brookes（Co-founder, Sales）创立，全远程团队；核心库 MIT |
| 官方地址 | https://mui.com/material-ui/ · https://github.com/mui/material-ui · https://mui.com/x/ · https://base-ui.com/ |
| 研究日期 | 2026-12-28 |
| 版本快照 | `@mui/material` latest **9.6.0**（2026-11-23）；`latest-v7` **7.3.11**（2026-05-07）；`latest-v6` 6.5.0；`latest-v5` 5.18.0；`next` 10.0.0-alpha.0；`@mui/x-*` **9.20.0**（2026-12-18）；`@base-ui/react` 1.10.0；`@pigment-css/react` 0.0.31（alpha，已暂停） |
| 证据等级 | **A**＝官方文档 / GitHub 源码 / npm registry 已联网核对（默认主题数值取自 `v7.3.11` tag 源码并用 `master` 对照）；**B**＝搜索到的官方博客 / issue / 迁移指南；**C**＝推断，正文标「推断」 |

---

## 0. 速览

- 一句话：Google Material Design 2 的 React 实现 + 一整套「主题对象即设计令牌」的 JS 方案；好看靠默认，换皮靠 `createTheme`。
- 当前主版本是 **v9**（2026-04-07，**没有 v8**，为与 MUI X v9 对齐直接跳号）；任务指定的 v6/v7 令牌与组件语法仍是 v9 的骨架，默认数值未变。
- 最值得抄的是 **token 结构**（spacing / breakpoints / shape / zIndex / transitions / palette 派生 / 25 级 elevation）与 **组件变体语法**（variant × color × size、slots/slotProps、theme variants）；最该警惕的是 **默认可访问性并不全绿**（官方自评 13 个组件 5 项 Partial）与 **Emotion 运行时成本**。

---

## 1. 身份与定位（A/B）

- **是什么**：官方定义 "Material UI is an open-source React component library that implements Google's Material Design."、"comprehensive and can be used in production out of the box"、"supports Material Design 2"。MUI 是独立公司，不是 Google；Material Design 3 / Material You 至今未产品化（跟踪 issue #29345 自 2021 年开放，PoC PR #34650 未合入主线；社区靠第三方主题模拟）——B。
- **公司**：使命 "make building better UIs effortless"；产品线分开源（MUI Core：Material UI、MUI System、Base UI）与商业（MUI X Pro/Premium、Templates、Design Kits）；官网自称 "Over 2,500 open-source contributors"、"the largest UI community in the React ecosystem"（A，overview/about）。
- **生态分工**：

| 产品 | 定位 | 状态（2026-12-28） |
| :--- | :--- | :--- |
| Material UI `@mui/material` | 完整组件库（MD2 外观） | latest 9.6.0；v7.3.11 / v6.5.0 / v5.18.0 仍在 tag 上 |
| MUI System `@mui/system` | 独立样式层：`sx`、`styled()`、spacing/breakpoints 等 style functions | 9.6.0，可脱离 Material UI 用 |
| MUI X | 高级组件：Data Grid、Date and Time Pickers、Charts、Tree View、Scheduler（beta.18）、Chat（alpha.24） | 9.20.0；open core：Community MIT，Pro/Premium 商业授权 |
| Base UI `@base-ui/react` | 无样式 headless 原语（前身 MUI Base / `@mui/base`，后者停在 5.0.0-beta.70，2025-03-17） | 1.10.0；Material UI v9 的 NumberField、Menubar 基于它 |
| Pigment CSS | 零运行时 CSS-in-JS | 0.0.31，**alpha 且开发暂停**（官方博客 "2026 and beyond"） |
| Joy UI | MUI 自有设计语言的组件库 | 暂停；v9 已把代码与文档移出主仓库 |

- **版本节奏（A，npm registry）**：v5.0.0 2021-09-16 → v6.0.0 2024-08-27（CSS variables、color schemes、Pigment 可选）→ v7.0.0 2025-03-26（真正 ESM、slot 模式补全、CSS layers）→ v9.0.0 2026-04-07（无 v8）。v9.1.0 起有 `theme.motion.reducedMotion`；9.6.0 为最新。

## 2. 设计哲学与核心理念

1. **Material 原则的 React 化**（A/B）：MD2 三原则——"Material is the metaphor"、"Bold, graphic, intentional"、"Motion provides meaning"——在 MUI 里落成可计算的令牌：elevation 阴影表、6 色语义调色板、4 条运动曲线 + 7 档时长、Roboto 13 级字阶。
2. **Batteries-included**（A）：官方措辞是 "comprehensive … out of the box"；按钮、输入、弹层、反馈、布局、工具 hook 全带默认样式与交互，装上即有完整观感，代价是「默认 MUI 脸」很强。
3. **Theme-first / 可主题化**（A）：单一 theme 对象聚合 `breakpoints / palette / spacing / shape / typography / transitions / shadows / zIndex / components / mixins`；"Follow your own design system, or start with Material Design"。`createTheme(options, ...args)` 深合并，可嵌套 `ThemeProvider`。
4. **三层抽象**（A）：`@mui/system`（style functions / `sx` / `styled`）→ 主题令牌 → 组件。令牌是普通 JS 对象，可以脱离 React 单独导出——这是跨体系综合时最好搬的部分。
5. **正交变体而非新组件**（A）：`variant × color × size` 三个正交轴 + `slots/slotProps` 插槽 + theme `variants`，覆盖大多数外观分支。
6. **可访问性是「基础 + 主题开关」**（A）：组件按 WAI-ARIA 模式实现角色与键盘；但焦点环、对比度等需要主题显式开启或覆盖（见 §9），并非开箱即达 WCAG 2.2 AA。

## 3. 度量体系（A，源码 createSpacing / createBreakpoints / createContainer / shape.js / zIndex.js）

- **spacing**：默认因子 `8`，`theme.spacing(n) = n × 8px`（`spacing(2) → '16px'`）；`spacing()` 接受 0–4 个参数（`spacing(1, 2) → '8px 16px'`，支持 `'auto'`）；可为小数、负数；可改成数字（`spacing: 4`）、函数（Bootstrap 式 `0.25rem`）或数组（仅正整数索引）。源码注释直接引用 MD 布局："Most measurements align to an 8dp grid… Smaller components, such as icons, can align to a 4dp grid."
- **breakpoints**：`xs 0 / sm 600 / md 900 / lg 1200 / xl 1536`（px，min-width 向上）；`up/down/only/between/not` 助手，`step=5`（`down(500)` → `max-width: 499.95px`）。**对 411dp 手机：永远落在 `xs` 区间，sm 及以上断点全部失效**——MUI 的响应式网格对手机单列页面没有价值（推断）。
- **Container**：默认 `maxWidth="lg"`（1200px）；各档上限 `xs 444（max(0,444)）/ sm 600 / md 900 / lg 1200 / xl 1536`；左右 gutter 在 xs 为 `spacing(2)=16px`、sm 起为 `spacing(3)=24px`；`fixed` 时上限改为对应的 min-width。
- **shape**：只有一个令牌 `borderRadius: 4`（Button 等直接引用 `shape.borderRadius`）——全站 4px 圆角是 MUI 的强识别特征。
- **控件高度**：MUI **没有统一 height 令牌**，尺寸由 padding + `typography.button` 行高推导：Button `minWidth 64`，small `padding 4px 10px + 13px/1.75`（≈31px）、medium `6px 16px + 14px/1.75`（≈36.5px）、large `8px 22px + 15px/1.75`（≈42px）；IconButton 同样由 `padding + fontSize` 推导：medium `8px + 24px`（≈40px）、small `5px + 18px`、large `12px + 28px`。text/outlined 变体 padding 逐档微调（如 small contained 4/10、outlined 3/9、text 4/5）。
- **zIndex**：全站 8 个层级——`mobileStepper 1000 / fab 1050 / speedDial 1050 / appBar 1100 / drawer 1200 / modal 1300 / snackbar 1400 / tooltip 1500`；源码注释："work like global values in the browser"。

## 4. 色彩与表面（A，源码 createPalette.js / shadows.js / Paper.js / colors/*.js）

**palette 结构**：`mode`（light/dark）、6 个语义色（primary / secondary / error / warning / info / success，各含 `main / light / dark / contrastText`）、`grey 50–900 (+A100–A700)`、`common`、`text`、`divider`、`background`、`action`、`contrastThreshold`、`tonalOffset`、`getContrastText`、`augmentColor`。

| 语义色 main | light 模式 | dark 模式 | 说明 |
| :--- | :--- | :--- | :--- |
| primary | `#1976d2`（blue[700]） | `#90caf9`（blue[200]） | 主操作、选中、链接 |
| secondary | `#9c27b0`（purple[500]） | `#ce93d8`（purple[200]） | 次要强调 |
| error | `#d32f2f`（red[700]） | `#f44336`（red[500]） | 必须被注意的错误 |
| warning | `#ed6c02`（特调，最接近 orange[800] 且过 3:1） | `#ffa726`（orange[400]） | 风险操作、重要提示 |
| info | `#0288d1`（lightBlue[700]） | `#29b6f6`（lightBlue[400]） | 中性信息 |
| success | `#2e7d32`（green[800]） | `#66bb6a`（green[400]） | 完成 |

- **grey**：50 `#fafafa` / 100 `#f5f5f5` / 200 `#eeeeee` / 300 `#e0e0e0` / 400 `#bdbdbd` / 500 `#9e9e9e` / 600 `#757575` / 700 `#616161` / 800 `#424242` / 900 `#212121`（+A100 `#f5f5f5`、A200 `#eeeeee`、A400 `#bdbdbd`、A700 `#616161`）。
- **文字与动作透明度**：light `text.primary rgba(0,0,0,.87)` / `secondary .6` / `disabled .38`，`divider .12`，`action.hover .04` / `selected .08` / `disabled .26` / `focus .12`；dark `text.primary #fff` / `secondary rgba(255,255,255,.7)` / `disabled .5`，`divider .12`，`action.hover .08` / `selected .16` / `activated .24`。暗色表面 `background.paper = background.default = #121212`（不是纯黑），高层级靠白色 overlay（`getOverlayAlpha(elevation)`）叠亮。
- **对比文本**：`getContrastText(bg)` 在 `rgba(0,0,0,.87)` 与白色间二选一，阈值 `contrastThreshold = 3`（默认 3:1，**不是** 4.5:1）；算出的对比 < 3 时开发环境 console 报错；palette 文档建议无障碍场景用 4.5。
- **tonalOffset**：默认 `0.2`；`light = main 提亮 0.2`、`dark = main 压暗 0.3`（`dark = offset × 1.5`）；**只作用于自定义颜色**，6 个默认色自带显式 light/dark 档。`augmentColor` 负责补齐缺省档位与 `contrastText`。
- **alpha() 与通道令牌**：`alpha(color, 0.7)`（`@mui/material/styles`）；开启 CSS variables 后自动生成 `--mui-palette-primary-mainChannel`（如 `25 118 210`，空格分隔、无 alpha），透明色写成 `rgba(var(--mui-palette-primary-mainChannel) / 0.12)`（文档强调用 `/` 不用逗号）。
- **CSS variables 主题（v6 起首选，v7/v9 延续）**：`createTheme({ cssVariables: true, colorSchemes: { light: true, dark: true } })`；变量扁平挂在 `:root`，前缀 `--mui`；JS 侧用 `theme.vars.palette.primary.main`（= `var(--mui-palette-primary-main)`）；暗色样式用 `theme.applyStyles('dark', {...})`，文档明确 "Do not use `theme.palette.mode` to switch between light and dark styles"（会闪烁）；内置暗色方案用 `prefers-color-scheme` 媒体查询，SSR 无需额外配置但用户不能手动切换（手动切换见高级配置）。
- **v9 新增**：`colorSpace` 选项让派生色输出 `color-mix(in <space>, main, #fff 20%)`；`contrastColor()` 输出相对色语法 `oklch(from <bg> var(--__l) 0 h / var(--__a))`；CSS 变量主题的派生色也改为 `color-mix()`（官方 v9 博客）。
- **elevation**：`theme.shadows` 共 25 项（0–24）；每级 3 层阴影，水平偏移全为 0，透明度 umbra 0.2 / penumbra 0.14 / ambient 0.12（0 级为 `none`；1 级 `0 2px 1px -1px / 0 1px 1px 0 / 0 1px 3px 0`）。Paper 默认 `elevation=1`、`variant='elevation'`（另有 `outlined`、`elevation=0` 的 flat）；Card 继承 Paper，`raised` 时 `elevation=8`，`variant="outlined"` 与 `elevation>0` 互斥。

## 5. 排版体系（A，源码 createTypography.js）

默认 `fontFamily: "Roboto", "Helvetica", "Arial", sans-serif`；`fontSize: 14`（px，基准）、`htmlFontSize: 16`、字重 300/400/500/700；`pxToRem(size) = size / htmlFontSize × (fontSize/14)`；**字距只在默认字体族时自动生成**（`letterSpacing = round(letterSpacing / size) em`，注释警告换字体会破坏 kerning）。

| 变体 | 字号 px（rem） | 字重 | 行高 | 字距 em | 其他 |
| :--- | :--- | :---: | :---: | :---: | :--- |
| h1 | 96（6rem） | 300 | 1.167 | -0.01563 | |
| h2 | 60（3.75rem） | 300 | 1.2 | -0.00833 | |
| h3 | 48（3rem） | 400 | 1.167 | 0 | |
| h4 | 34（2.125rem） | 400 | 1.235 | +0.00735 | |
| h5 | 24（1.5rem） | 400 | 1.334 | 0 | |
| h6 | 20（1.25rem） | 500 | 1.6 | +0.0075 | |
| subtitle1 | 16（1rem） | 400 | 1.75 | +0.00938 | |
| subtitle2 | 14（0.875rem） | 500 | 1.57 | +0.00714 | |
| body1 | 16（1rem） | 400 | 1.5 | +0.00938 | 默认正文 |
| body2 | 14（0.875rem） | 400 | 1.43 | +0.01071 | |
| button | 14（0.875rem） | 500 | 1.75 | +0.02857 | uppercase |
| caption | 12（0.75rem） | 400 | 1.66 | +0.03333 | |
| overline | 12（0.75rem） | 400 | 2.66 | +0.08333 | uppercase |

- 13 个变体 + `inherit`；可用 `responsiveFontSizes(theme)` 做断点字号，流式字号未完成（issue #15251）。
- **CJK 提示**：body1/body2 的字距约 0.15px 轻微放开；button/caption/overline 的 0.4–1px 字距与 uppercase 是为拉丁字母设计的，中文直接套会「散」（推断）。

## 6. 组件语法（A，官方文档目录 + Button.js + how-to-customize / theme-components）

- **分类与清单**：Inputs（Autocomplete、Button、ButtonGroup、Checkbox、Fab、FormControl、IconButton、Input、InputLabel、OutlinedInput、Radio、RadioGroup、Rating、Select、Slider、Switch、TextField、ToggleButton）；Data display（Avatar、Badge、Chip、Divider、List、Table、Tooltip、Typography）；Feedback（Alert、Backdrop、CircularProgress、LinearProgress、Skeleton、Snackbar）；Surfaces（Accordion、App Bar、Card、Paper）；Navigation（Bottom Navigation、Breadcrumbs、Drawer、Link、Menu、Pagination、Speed Dial、Stepper、Tabs）；Layout（Box、Container、Grid、Stack、Image List、Masonry）；Utils（ClickAwayListener、CssBaseline、Modal、NoSsr、Popover、Popper、Portal、TextareaAutosize、Transitions、useMediaQuery 等）。
- **Button 语法**：`variant` = `contained`（带 `shadows[2]`，可 `disableElevation`）/ `outlined` / `text`；`color` = inherit / primary / secondary / success / error / info / warning；`size` = small / medium / large；另有 `loading`、`startIcon/endIcon`、`fullWidth`。Paper 的 `variant` 是 elevation/outlined；TextField 是 outlined/filled/standard——**variant 语义按组件定义，不是全局枚举**。
- **`sx` prop**：CSS 超集 + 主题感知简写（`p/m/mt/mx…` 乘以 `theme.spacing`，`bgcolor`，`typography: 'body2'`，`borderRadius`、`boxShadow`、`zIndex`），支持断点对象/数组/函数；官方定位 "best option for … a single instance"；动态值建议改用 inline CSS variables 以免每次渲染插入 style 标签；v9 对重度 `sx` 做了最高约 30% 的性能优化。
- **`styled()`**：需要复用或按 props 动态出样式时用；返回带 `name/slot` 的组件，主题 `styleOverrides` 可继续覆盖。
- **主题级覆盖**：`components.MuiXxx.defaultProps`、`styleOverrides`（按 slot：root 等）、`variants: [{ props, style }]`（按 props 匹配，后写优先；`ownerState` 回调已弃用）；文档警告 "the theme isn't tree-shakable, prefer creating new components for heavy customizations"。
- **slots / slotProps**：v7 补全的统一插槽语法（`slots={{ transition: Custom }}`、`slotProps={{ transition: { unmountOnExit: true } }}`）；旧 `components/componentsProps`、`TransitionComponent/TransitionProps/PaperProps/PopperComponent` 等在 v9 已移除；v9 还移除了 `GridLegacy`、布局组件上的 system props（改用 `sx`）、Modal/Dialog 的 `disableEscapeKeyDown`。

## 7. 动效规律（A，源码 createTransitions.js / transitions 文档 / v9.1 文档）

| duration | ms | 用途（源码注释） | easing | cubic-bezier |
| :--- | :---: | :--- | :--- | :--- |
| shortest | 150 | 小范围状态变化 | easeInOut | `0.4, 0, 0.2, 1`（最常用） |
| shorter | 200 | | easeOut | `0.0, 0, 0.2, 1`（入场，全速进、缓停） |
| short | 250 | | easeIn | `0.4, 0, 1, 1`（退场，全速离） |
| standard | 300 | "most basic recommended timing" | sharp | `0.4, 0, 0.6, 1`（可能随时返回的元素） |
| complex | 375 | 复杂动画 | | |
| enteringScreen | 225 | 元素进入屏幕 | | |
| leavingScreen | 195 | 元素离开屏幕 | | |

- `theme.transitions.create(props, { duration, easing, delay })`：`props` 默认 `['all']`，`duration` 默认 `standard`，`easing` 默认 `easeInOut`；示例输出 `'background-color 300ms cubic-bezier(0.4, 0, 0.2, 1) 0ms, …'`。
- `getAutoHeightDuration(height)`：`min(round((4 + 15·(h/36)^0.25 + (h/36)/5)·10), 3000)` ms——Collapse 按高度自动算时长（0 高返回 0）。
- **过渡组件**：Collapse（vertical/horizontal、`collapsedSize`）、Fade、Grow、Slide（direction up/down/left/right）、Zoom，基于 `react-transition-group`；`disablePrefersReducedMotion` 可让单个组件保留动效。
- **减少动态效果**：v9.1.0 起 `theme.motion.reducedMotion` = `'never'`（默认，保持原动效）/ `'system'`（跟随 `prefers-reduced-motion: reduce`）/ `'always'`；控制上述 5 个过渡组件以及 Accordion、Menu、Tabs 动画；自定义 CSS 过渡要自己写 `transition: none` 或 `@media (prefers-reduced-motion: reduce)`。**默认值 `never` 意味着不配置就不响应系统设置**——官方默认并不符合「减少动态效果」的期待（推断，基于默认值事实）。
- 与 2.0「纸墨仪」对照：MUI 的 300/225/195ms + `(0.4,0,0.2,1)` 比现有 240–340ms + `(0.2,0,0,1)` 更慢、更「匀」，Material 味来自标准曲线而非弹性曲线（推断）。

## 8. 信息密度与信息架构（A + C）

- **density 页面**：官方只提供「组件级」高密度 props，不给全局 density 令牌——`size: 'small'`（Button、Fab、IconButton、Table）、`margin: 'dense'`（FilledInput、FormControl、FormHelperText、InputBase、InputLabel、OutlinedInput、TextField）、`dense: true`（ListItem）、`variant: 'dense'`（Toolbar）；并警告 "You should not apply this theme to your whole application"（可能损害体验）；MUI X Data Grid 另有 `density = standard / compact / comfortable`（推断/常识，未逐页核对）。
- **布局语法**：Grid 是基于 flexbox 的 12 列（`columns` 默认 12）布局，`container` + `size={{ xs: 12, md: 6 }}`（1–12 / `auto` / `grow`）、`spacing`、`offset`，不支持行跨度、不支持 column 方向（改用 Stack）；Stack 是一维 flex 容器（默认 `column`、`spacing` 经 `theme.spacing`、`divider`、`useFlexGap` 用真 gap，默认实现靠子选择器加 margin，子元素自定义 margin 会失效）。Box 是 `sx` 的载体。
- **Settings 类页面**：Material UI 核心没有专门的 Settings 模板；惯用骨架是 `List` + `ListSubheader`（分组）+ `ListItem` + `ListItemText`（主/副文案）+ 行尾 `Switch/Select/Button`，多分组时用 `Tabs`（含竖向 tab）或单列滚动（推断，官方模板与社区常见做法）。MUI 的「设置行」语义是：行是点击区、副文案解释结果、控件在尾部。
- 411dp 单列页面里 Grid 的 12 列断点系统用不上；真正可借的是「分组 List + 尾部控件 + 副文案」的信息结构（推断）。

## 9. 可访问性（A，官方 Accessibility conformance report，评估版本 v9.6.0）

- **范围与性质**：评估 **WCAG 2.2 Level A + AA**（"Level AAA is out of scope"），**自我评估**（"not audited by an independent third party"，尚未做辅助技术实测），"Draft — partial coverage"，仅 13 个组件、默认 props 与默认主题下单独评估（Select、Autocomplete、Dialog、Menu、Table、Tabs、Slider、Tooltip、Snackbar、Drawer 尚未评估）。
- **结果**：13 个组件无一 "Does Not Support"；共 32 条成功准则：**27 Supports / 5 Partially Supports / 0 Does Not Support**；5 个 Partial 全部来自 5 类问题：

| 准则 | 问题 | 受影响组件 | 官方建议 |
| :--- | :--- | :--- | :--- |
| 1.4.11 Non-text Contrast | 默认键盘焦点指示是 ripple 或背景色变，对比度未验证 | AccordionSummary、Button、Checkbox、Radio、Switch、ToggleButton | `createTheme({ focusVisible: true })` 画不依赖 ripple 的焦点环 |
| 1.4.3 / 1.4.11 | 部分默认调色板颜色达不到对比度下限 | Avatar、Button、CircularProgress、LinearProgress、Switch、TextField、ToggleButton | 覆盖对应 palette 条目 |
| 1.4.1 Use of Color | ToggleButton 选中态几乎只靠色相表达 | ToggleButton（primary/error/info/success） | 给选中态加非颜色线索（如图标） |
| 4.1.3 Status Messages | 动态状态变化不被播报 | Button(loading)、CircularProgress、LinearProgress、TextField(error) | 自行渲染 `aria-live` 区域 |
| 2.2.2 Pause, Stop, Hide | 无限动画无法暂停 | CircularProgress、LinearProgress（indeterminate 等） | 仅在操作进行中显示 |

- **其他已核对要点**：`contrastThreshold` 默认 3，palette 文档建议 WCAG 2.2 用 4.5；v9 为 Stepper、Tabs、MenuList 补 roving tabindex（Tabs/Menu 同时只一个 tab stop）；Backdrop 不再默认加 `aria-hidden`；ButtonBase 的 Enter/Space 点击会冒泡；Base UI 组件遵循 WAI-ARIA 1.2 且键盘可操作，但焦点环与对比度由使用者负责（B）。Dialog / Drawer / Modal 通过 Modal 管理焦点陷阱与 Esc 关闭（Esc 原因改由 `onClose` 的 `reason` 区分）——A/推断。
- 启示（推断）：MUI 的「ripple 当焦点指示」在 Canvas 自绘里更糟——自绘 View 没有系统焦点框，必须自己画 ≥3:1、≥2px 的焦点环并同时给选中态非颜色线索。

## 10. 反模式（A 官方警告为主，社区项标注）

- 用 `theme.palette.mode` 切换暗色样式导致闪烁 → 用 `theme.applyStyles('dark', …)`（官方）。
- 把样式直接写到状态类名（`.Mui-selected` 等）或把不稳定的 slot 类名当 CSS 选择器（官方："Never apply styles directly to state class names"）。
- 把 density 主题套到整个应用（官方警告）；把重定制全堆进 `theme.components`（不参与 tree-shaking，官方建议另建组件）。
- 滥用 `sx` 传动态对象（每次渲染插 style 标签，官方建议改 CSS 变量）；在 `styleOverrides` 里写 `ownerState` 回调（已弃用 → `variants`）。
- 破坏 palette 语义：把 `primary` 当装饰色、随意覆盖 `main` 却依赖默认 `contrastText`（默认阈值仅 3:1，且官方自评承认默认色在若干组件不达 1.4.3/1.4.11）。
- 换自定义字体后仍套用默认字距表（源码只在默认 Roboto 族下生成 `letterSpacing`）；`reducedMotion` 保持默认 `'never'` 却以为已尊重系统设置。
- 社区公认：不改默认蓝/紫就上线导致「一眼 MUI」；`@mui/icons-material` 整包默认导入/桶文件导入拖累打包；v5 时代继续用 `makeStyles`（遗留方案）——B/社区共识。

## 11. 工程代价（A，npm registry 2026-12-28 + 官方博客）

- **运行时样式**：默认仍依赖 **Emotion**（peerDependencies：`@emotion/react ^11.5.0`、`@emotion/styled ^11.3.0`；`peerDependenciesMeta` 中 Emotion 与 `@mui/material-pigment-css` 均标 optional，那只是为 Pigment 留口，默认实现仍是 Emotion）；样式在运行时序列化并插入 `<style>`，SSR 需要提取缓存（`@mui/material-nextjs`）；`@mui/styled-engine` 可替换（官方支持换 styled-components）。v9 博客把 "Remove dependency on Emotion" 列为下一步，**尚未发生**。
- **依赖面**：`@mui/material@9.6.0` 直接依赖 `@mui/system`、`@mui/utils`、`clsx`、`prop-types`、`react-transition-group`、`@popperjs/core`、`react-is`、`csstype`、`@babel/runtime` 等；peer 支持 React 17/18/19。
- **体积（npm 包解压大小，不等于 gzip 后 bundle）**：`@mui/material` 8.3 MB、`@mui/icons-material` 18.4 MB、`@mui/system` 0.7 MB、`@mui/x-data-grid` 7.8 MB、`@mui/x-charts` 7.4 MB、`@emotion/react` 0.8 MB、`@emotion/styled` 0.2 MB、`@base-ui/react` 10.6 MB、`@pigment-css/react` 0.8 MB。v9 因移除弃用 API 比 v7 约减 3% 体积；v7 起包布局提供真正 ESM（`exports` 字段），命名导入可 tree-shake；`theme.components` 不可 tree-shake。
- **Pigment CSS（零运行时）**：仍是 `0.0.x` alpha、官方已暂停；构建期静态提取，**不支持运行时动态样式**（state/props 驱动的值会在构建时报错），`styleOverrides` 的 ownerState 回调不支持，需换 `variants`；pnpm 已知不兼容（B，v6 迁移文档 + 2026 路线博客）。现状不适合作为生产依赖。
- **可移植性**：React 组件、Emotion、MUI X 商业授权都绑定 Web；可搬走的是纯数据——spacing 因子、断点、shape、zIndex、transitions、shadows、typography 表、palette 对象与 `createTheme` 的派生逻辑，以及 CSS variables 输出（`--mui-*`）。
- **与 Android 自绘的关系**：以上运行时代价全部不适用于 Canvas View；借鉴的只是令牌结构与规则（推断）。

## 12. 审美取向

- **一句话气质**：Google Material 2 的「纸片层叠 + 品牌蓝」工程化默认脸——规整、可靠、略保守，像一套任何公司都能直接穿上的企业制服。
- **关键词**：Material 2 默认蓝 `#1976d2` · Elevation 阴影 · 4px 圆角 + 涟漪。
- **一眼认出的形式特征**：4px 统一圆角；contained 按钮 Roboto 500、大写、字距 0.02857em、阴影 `shadows[2]`；正文 16px/1.5 + 黑色 87% 与次级 60% 的透明黑文字；悬停/选中用 4%/8% 叠色；`#121212` 暗色 + 白色 overlay 提层；8dp 网格与 16px 页边距；灰色用 `elevation 0–24` 阴影而非描边表达层级。

---

## 13. 对下滑快捷键设置页的可借鉴清单（落到 Canvas 自绘 / Java）

**B1 · 8dp 单位制 + 4dp 半步**
- 借什么：`spacing(n)=n×8px`，小部件允许 4dp 半步；源码明说 8dp 对齐布局、4dp 对齐图标。
- 怎么落到自绘设置页：在 `Ui.java` 增加 `dp4(n)`，把现有 16/12/8/4 间距、卡片内边距、行高、图标尺寸统一写成 4 的倍数常量；`onDraw` 只做加法/乘法，不新增对象。
- 风险：中文字号 13.5–14.5sp 与行距 +4.5dp 本来就不在 4dp 格上，**间距对齐网格、字距/行高不要硬套**，否则 `StaticLayout` 高度回推会抖。

**B2 · 单一强调色 + 自动派生 + 对比度守卫（但阈值取 4.5）**
- 借什么：`main → light/dark` 的 tonalOffset 派生（0.2 / 暗 0.3）与 `getContrastText` 自动选前景色；但 MUI 默认阈值 3:1 不够，官方自评承认默认色存在 1.4.3 缺口。
- 怎么落到自绘设置页：在 `Palette.java` 里把 `primaryFg`、`accentSoft` 上的文字色、状态点底上的图标色都改为由 `contrastText(bg)` 计算，阈值硬锁 4.5:1（正文 7:1），并让 `PaletteTest` 覆盖 accentSoft/accentLine 组合；暗色派生用 OKLCH 降低明度并 clamp 到 sRGB。
- 风险：OKLCH 派生色可能超出 sRGB 色域或破坏既有 15:1 正文对比，必须 clamp 后重跑 `PaletteTest`；不要为了派生而放弃手调的 `#975100` 赭石主色。

**B3 · zIndex 命名层级表**
- 借什么：8 个具名整数层级（appBar 1100 → snackbar 1400 → tooltip 1500）替代散落魔法数字。
- 怎么落到自绘设置页：在 `Ui.java` 定义 `LAYER_CONTENT=0 / STICKY=10 / SCRIM=100 / SHEET=110 / PILL=120`，让 `HelpSheet`、`SnackbarView`、`PillButton` 共用同一张表；Canvas 里它是绘制顺序常量，同时驱动触摸命中的逆序遍历。
- 风险：现在 `HelpSheet` 与 `SnackbarView` 是两个 View，升级为单 Canvas 时若绘制顺序与命中测试顺序不一致，会出现「看得到点不到」。

**B4 · 运动令牌表 + `motion.reducedMotion` 的教训**
- 借什么：7 档 duration + 4 条 easing 的命名表、`getAutoHeightDuration(h)` 按高度算时长的思路；v9.1 把减少动态效果做成显式主题开关（`never/system/always`），默认 `never`。
- 怎么落到自绘设置页：把 140/240/260/340ms 收敛成 4 档命名时长（press 160 / standard 240 / enter 260 / leave 200）与 2 条曲线，停止在 View 里写裸毫秒；诊断卡展开时长按内容高度代入 `getAutoHeightDuration` 并 clamp 到 180–320ms；减少动态效果保持「系统关闭即全部即时」，统一走 `Ui.animate(...)` 单一入口。
- 风险：照搬 MUI 默认 `never` 会违反系统开关与 WCAG 2.3.3 精神；现有 `areAnimatorsEnabled()` 检查必须继续覆盖新增动画，不能只在新加入口判断。

**B5 · 正交变体语法（variant × color × size）与 slots 思维**
- 借什么：Button 用 `variant × color × size` 三个正交轴覆盖全部外观，`slots/slotProps` 把内部部件参数化，而不是为每种组合派生新组件。
- 怎么落到自绘设置页：把 `ToggleRow / SegmentedRow / ActionRow` 的公共部分（行容器、标题/副文案、尾部槽、点击区、按压反馈）提成一个 `SettingRow` 基类，用 `variant {TOGGLE, SEGMENTED, ACTION}` × `emphasis {DEFAULT, PRIMARY, DANGER}` × `size {COMPACT, REGULAR}` 三个枚举控制外观，尾部控件作为可替换绘制槽。
- 风险：Java 没有 union 类型，枚举维度超过 3 个会组合爆炸；保持 `size` 只影响 padding/控件高度，绝不缩放中文字号（<12sp 不可读）。

**B6 · density 只压间距、不压字号，且不全局套用**
- 借什么：MUI 的高密度靠 `size: small` / `margin: dense` 等组件级开关，文档警告不要全应用套用；`density` 是局部决策。
- 怎么落到自绘设置页：411dp 单列不做全局 compact；只给诊断卡明细（等宽 8 行）与键位图用紧凑档（行高 40–44dp、内边距 12dp），偏好行维持 56–62dp 与 ≥48dp 触摸高度；把「行高随字体缩放推导」写进 `SettingRow`，紧凑档只减 padding。
- 风险：紧凑档行高若低于 48dp 会跌破 WCAG 2.5.8 舒适区与 Material 的 48dp 触摸目标；诊断行若整行可点需要保留等效热区。

**B7 · 按准则逐条的 a11y 台账 + 非颜色选中线索**
- 借什么：MUI conformance report 逐条列 1.4.11 / 1.4.3 / 1.4.1 / 4.1.3 / 2.2.2 的缺口与修法——焦点环不能只靠 ripple、选中态不能只靠色相、动态状态要主动播报、无限动画要能停。
- 怎么落到自绘设置页：在 `docs/design.md` §8 增加一张「准则 → 实现 → 测试」表；键位图选中键在赭石填充之外再加 2dp 内描边 + 角标；分段控件选中段加 2dp 底边或加粗字重；开关与状态点变化调用 `announceForAccessibility`；呼吸环在减少动态效果或离屏时停；所有可点行自绘 2dp、≥3:1 的焦点环（键盘/开关控制场景）。
- 风险：Canvas 没有内建 WAI-ARIA，逐控件做虚拟节点需 `ExploreByTouchHelper` 级工作量；最低限度是每行 `contentDescription` + 状态描述，测试要真机 TalkBack 走查。

**B8 · 令牌对象与「通道三元组 + alpha」存储**
- 借什么：主题是纯 JS 对象、颜色带 `mainChannel`（如 `25 118 210`）供任意 alpha 叠色；MUI 用 `theme.applyStyles('dark')` 而非运行时读 mode 切样式。
- 怎么落到自绘设置页：`Palette.java` 里每个颜色存 `int rgb` + 预计算 `int[]` 按压/选中叠色（亮 5% 墨、暗 8% 白已符合 MUI 的 4%/8% 思路），`alpha(token, a)` 在主题构建期算完缓存，`onDraw` 只取现成 ARGB；亮/暗切换时一次性重建令牌与 `LinearGradient`，不在 `onDraw` 里判断模式。
- 风险：自绘没有 CSS `color-mix()`，派生色只能 Java 端算；每次切主题重建 `StaticLayout`/`Shader` 要沿用 2.0「调色板切换才重建」的缓存失效路径，避免滑动中分配。

---

## 14. 核对来源（均为 2026-12-28 访问）

- 源码（`v7.3.11` tag，`raw.githubusercontent.com/mui/material-ui`）：`packages/mui-material/src/styles/createTypography.js`、`createPalette.js`、`createTransitions.js`、`zIndex.js`、`shadows.js`、`colors/*.js`、`Paper/Paper.js`、`Button/Button.js`、`IconButton/IconButton.js`；`packages/mui-system/src/createTheme/{shape.js,createTheme.js}`、`createTheme/createSpacing.js`（jsDelivr）、`createBreakpoints/createBreakpoints.js`、`Container/createContainer.js`（jsDelivr）。`master` 对照：`createThemeNoVars.js`、`createPalette.js`、`createTypography.js`、`createTransitions.js`、`createMotion.js`、`shadows.js`、`zIndex.js`。
- 官方文档（mui.com）：`/material-ui/getting-started/overview/`、`/material-ui/getting-started/accessibility/`（v9.6.0 conformance report）、`/material-ui/customization/{palette,spacing,breakpoints,typography,transitions,density,how-to-customize,theme-components,css-theme-variables/usage}/`、`/material-ui/react-stack/`、`/material-ui/react-grid/`、`/material-ui/migration/upgrade-to-v9/`、`/material-ui/integrations/pigment-css/`（404，改以博客与升级文档）、`/system/getting-started/the-sx-prop/`、`/x/introduction/`、`/about/`。
- 官方博客（GitHub `docs/pages/blog/`）：`material-ui-v7-is-here.md`（2025-03-26）、`introducing-material-ui-v9.md` 与 `introducing-mui-v9.md`（2026-04-08）、`2026-and-beyond.md`。
- npm registry（`registry.npmjs.org`）：`@mui/material` 版本时间线与 dist-tags、peerDependencies、unpackedSize；`@mui/system`、`@mui/icons-material`、`@mui/x-data-grid`、`@mui/x-charts`、`@mui/x-scheduler`、`@mui/x-chat`、`@emotion/react`、`@emotion/styled`、`@pigment-css/react`、`@mui/material-pigment-css`、`@mui/base`、`@mui/joy`、`@base-ui/react`、`react-transition-group`、`@popperjs/core`。
- 搜索核对（B）：GitHub issue #29345（MD3 未落地）、MUI Base/Base UI 无障碍页（WAI-ARIA 1.2）、迁移到 Pigment CSS 的限制说明。
