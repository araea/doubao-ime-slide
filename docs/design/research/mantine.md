# Mantine 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Mantine（`@mantine/*`：core / hooks / form / dates / charts / notifications 等） |
| 维护方 | Vitaly Rtishchev（rtivital）与 500+ contributors；MIT License |
| 官方地址 | https://mantine.dev · https://github.com/mantinedev/mantine · v8 文档 https://v8.mantine.dev |
| 研究日期 | 2026-12-28 |
| 版本坐标 | 主体为 **v8**（取值 8.3.18，2026-03-17 发布的最后一个 8.x）；当日 npm `latest` 已是 **9.9.2**（2026-12-24），`next=10.0.0-alpha.1` |
| 证据等级 | A：关键数值与原文均对照 v8 官方文档与 8.3.18 源码；文中「推断」「据色值计算」处单独标注 |

> 结论先行：Mantine 是「CSS-first + 主题→CSS 变量 + 变体×尺寸×颜色三轴 + 状态全走 data-*」的 React 组件库。最值得抄的是它的**令牌语法与变体代数**，不是它的默认尺寸与默认色板。v8 → v9 有三处改结论的默认值变化（`defaultRadius` 4→8px、light 变体改不透明色、新增 `theme.fontWeights`），下文以 v8 为准并随文标注。

## 1. 身份与定位

- **是什么**：React 组件库。官方一句话 “A fully featured React components library”“Build fully functional accessible web applications faster than ever”；About 页自述 “focused on providing great user and developer experience”。
- **时间线**：2021-01 立项，1.0 于 2021-05-03；7.0.0 2023-05-10（去除 Emotion，转 CSS modules + CSS 变量）；8.0.0 2025-05-05；9.0.0 2026-03-31。节奏：patch 1–2 周、minor 1–2 月、major 1–2 年（About 原文），已发布 200+ 个版本。
- **活跃度（2026-12-28）**：GitHub 32,154 stars / 2,514 forks / 118 open issues，当日仍有 push；>500 contributors；官方口径 120+ components、70+ hooks、5M+ monthly downloads。
- **生态位置**：React 阵营的全量组件库，与 MUI / Ant Design 同层，但**不绑定视觉流派**（无 Material 式强制规范，靠 theme + 变体驱动）。家族：`@mantine/core`、`hooks`、`form`、`dates`、`charts`、`notifications`、`spotlight`、`modals`、`tiptap`、`dropzone`、`carousel`、`code-highlight`、`colors-generator`（v9 增 `schedule`）。配套 Mantine UI（ui.mantine.dev，“120+ prebuilt components with Mantine”，免费）。
- **版本含义**：v8 peer 为 React ^18 ‖ ^19；v9 要求 React 19.2+。

## 2. 设计哲学与核心理念

1. **无障碍是默认值**：“Mantine components follow WAI-ARIA accessibility guidelines. All components have proper roles, aria-* attributes and semantics, provide full keyboard support, manage focus correctly and support screen readers.”（FAQ）交互组件用 axe（jest-axe）自动测，键盘与焦点有单测，另做 VoiceOver 手测。
2. **CSS 优先，零运行时 CSS-in-JS**：7.0 原文 “Mantine no longer depends on Emotion for styles generation”；“99% of Mantine components styles are generated with CSS modules – components are optimized out of the box”。
3. **主题对象是唯一事实源，CSS 变量是交付物**：`theme` 一次性生成 `--mantine-*`；`cssVariablesResolver` 分 `variables / light / dark` 三组做按 scheme 覆写；`deduplicateCssVariables` 默认 true。
4. **正交轴：variant × size × color × radius**：“Having 10 shades per color allows maintaining consistent colors with proper contrast and brightness levels across all variants and color schemes.”（ten-shades 帮助页）
5. **可逃逸而不分叉**：Styles API（`className / classNames / styles / vars / mod / unstyled / attributes`）+ `theme.components.Button = Button.extend({...})`；状态即属性：“one class with shared styles and any number of `data-*` attributes as modifiers”。
6. **语义正确的多态**：`component` prop / `renderRoot`，组件默认渲染语义元素（Button → `<button>`）；Box 是所有组件的基座，自带 style props。

## 3. 度量体系（v8.3.18 `DEFAULT_THEME` 原值）

| 刻度 | xs | sm | md | lg | xl | 备注 |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| spacing | 10 | 12 | 16 | 20 | 32 px | 5 档；10–16 密集，16→32 大跳 |
| radius | 2 | 4 | 8 | 16 | 32 px | `defaultRadius: 'sm'`（= 4px；v9 改为 md = 8px） |
| fontSize | 12 | 14 | 16 | 18 | 20 px | Text 刻度；正文默认 md 16 |
| lineHeight | 1.4 | 1.45 | 1.55 | 1.6 | 1.65 | 组件默认 1.55 |
| breakpoints | 36em = 576 | 48em = 768 | 62em = 992 | 75em = 1200 | 88em = 1408 | em，随浏览器字号缩放；mobile-first `min-width` |

- **阴影 xs–xl**：3 层叠加、低透明度；基础层恒为 `0 1px 3px rgba(0,0,0,.05)` + `0 1px 2px rgba(0,0,0,.1)`，sm→xl 再叠 `10px 15px -5px` 到 `36px 28px -7px` 的大扩散层（alpha 0.04–0.05）。
- **size 轴**：Button 高 xs 30 / sm 36 / md 42 / lg 50 / xl 60 px，`compact-*` 为 22/26/30/34/40；padding-x 14/18/22/26/32（compact 7/8/10/12/14）；默认 `size="sm"`（高 36、字号 14、字重 600、line-height 1）。ActionIcon：18/22/28/34/44。SegmentedControl 高度自 v8.0 起对齐 Input。
- **容器**：Container 540/720/960/1140/1320 px，默认 `md`；block 策略 `max-width` + `padding-inline: spacing.md`（16px）。
- **z-index**：app 100 · modal 200 · popover 300 · overlay 400 · max 9999（写在 `styles.css`，不随主题）。
- **单位**：px/16 转 rem 再乘 `--mantine-scale`（默认 1）；响应式对象 `{ base, xs, sm, md, lg, xl }` 生成 `min-width` 媒体查询。
- **推断**：这是桌面 Web 刻度，5 档为主、两端拉开；411dp 手机上真正可用的是 sm / md / lg 三档。

## 4. 色彩与表面

**色板结构**：`theme.colors` 14 个内置色（dark, gray, red, pink, grape, violet, indigo, blue, cyan, teal, green, lime, yellow, orange）+ white / black；每色 **10 阶 0–9**（0 最浅、9 最深，原文 “colors with a larger index are darker”）。13 个彩色板与 Open Color 逐项一致（gray `#f8f9fa→#212529`、blue `#e7f5ff→#1864ab`、red `#fff5f5→#c92a2a` 等）；`dark` 为自有：`#C9C9C9, #b8b8b8, #828282, #696969, #424242, #3b3b3b, #2e2e2e, #242424, #1f1f1f, #141414`。**没有 secondary 概念**：主色 = `primaryColor: 'blue'` + `primaryShade: { light: 6, dark: 8 }`，其余色按需取。

| 语义变量（`--mantine-color-*`） | 亮色 | 暗色 |
| :--- | :--- | :--- |
| body（页面底） | white `#fff` | dark-7 `#242424` |
| text（正文） | black `#000` | dark-0 `#C9C9C9` |
| dimmed（次文） | gray-6 `#868e96` | dark-2 `#828282` |
| default / default-hover | white / gray-0 | dark-6 `#2e2e2e` / dark-5 `#3b3b3b` |
| default-border | gray-4 `#ced4da` | dark-4 `#424242` |
| placeholder | gray-5 `#adb5bd` | dark-3 `#696969` |
| disabled / disabled-color | gray-2 / gray-5 | dark-6 / dark-3 |
| error | red-6 `#fa5252` | red-8 `#e03131` |
| anchor | primary-6 | primary-4 |
| bright | black | white |

**10 阶如何被消费**（源码 `get-css-color-variables.ts`，每色自动派生）：`--mantine-color-{name}-{0..9}`；`-filled` = primaryShade 阶，`-filled-hover` = 下一阶（shade 9 回 8）；亮色 `-light` = shade6 α0.10、`-light-hover` α0.12、`-light-color` = shade6、`-outline` = shade6、`-outline-hover` α0.05；暗色 `-light` = shade(8−2) α0.15、`-light-hover` α0.20、`-light-color` = shade3、`-outline` = shade4、`-text` = shade4。

**变体取色规则**（`defaultVariantColorsResolver`）：`filled` 实底 + 文字白（除非 autoContrast）；`light` 10–15% 同色底 + 同色文字、透明边框；`outline` 透明底 + 同色 1px 边 + 5% 悬停底；`subtle` 透明底、悬停 12% 底、同色文字；`transparent` 全程透明底；`white` 白底 + 同色文字；`default` 读 default 表面变量 + 1px 描边；`gradient` 默认 `{ from: 'blue', to: 'cyan', deg: 45 }`。

**Automatic contrast**：`autoContrast` 主题默认 **false**（可按组件开启）；`luminanceThreshold` 默认 **0.3**；filled 文字 = 底色亮度 > 阈值 ? black : white。亮度先做 sRGB gamma 校正，再 `0.2126R + 0.7152G + 0.0722B`；若字符串为 `oklch(...)` 直接取 L% / 100（`luminance.ts`）。色值格式接受 HEX / RGB / HSL / **OKLCH**（colors 文档列出）。

**暗色策略**：不是反转，而是同一套变量按 `data-mantine-color-scheme` 切两份值；暗色 body 用 dark-7 `#242424`（非纯黑），表面控件 dark-6，边框 dark-4，次文 dark-2；主色自动从 shade 6 升到 shade 8。`defaultColorScheme: 'light'` 为默认；`'auto'` 走 `prefers-color-scheme`；localStorage key `mantine-color-scheme`；CSS 同步 `color-scheme: var(--mantine-color-scheme)`。

**配色生成器**：`@mantine/colors-generator` 用 chroma-js 在 HSL 上按明度表 `[0.96, 0.907, 0.805, 0.697, 0.605, 0.547, 0.518, 0.445, 0.395, 0.34]` 与饱和度表 `[0.32, 0.16, 0.08, 0.04, 0, 0, 0.04, 0.08, 0.16, 0.32]` 生成 10 阶；官方提示 “works best with darker colors… may produce poor contrast for lighter colors”。

**表面**：Paper 默认无边框、无阴影，圆角 `--mantine-radius-default`（4px），底色 body；`withBorder` 时边框 gray-3（亮）/ dark-4（暗）。Card = Paper + `padding: 'md'`（16px），亮底 white / 暗底 dark-6；Card.Section 用负 margin 出血。

## 5. 排版体系

- **字族**：系统字体栈 `-apple-system, BlinkMacSystemFont, Segoe UI, Roboto, Helvetica, Arial, sans-serif, Apple Color Emoji, Segoe UI Emoji`；等宽 `ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, Liberation Mono, Courier New, monospace`；标题同正文族。官方理由：系统字体避免 layout shift 与 invisible text。平滑：`antialiased` / `grayscale`。
- **没有「12 级字号」**：v8 是 5 档 Text 刻度 + 6 档标题刻度，共 11 个名字、**8 个不同 px 值**（h4/h5/h6 分别与 lg/md/sm 重叠：18 / 16 / 14）。

| 档位 | px | line-height | weight | 用途 |
| :--- | ---: | ---: | ---: | :--- |
| h1 / h2 / h3 | 34 / 26 / 22 | 1.3 / 1.35 / 1.4 | 700 | 页面大标题（桌面尺寸） |
| h4 (=lg) / h5 (=md) / h6 (=sm) | 18 / 16 / 14 | 1.45 / 1.5 / 1.5 | 700 | 区块标题 |
| Text xl / lg | 20 / 18 | 1.65 / 1.6 | 400 | 引导语、大号正文 |
| Text md（默认） | 16 | 1.55 | 400 | 正文；`--mantine-line-height` 别名 |
| Text sm / xs | 14 / 12 | 1.45 / 1.4 | 400 | 辅助说明、微标签 |

- **字重**：v8 主题**无** `fontWeights` 刻度（v9 新增 regular / medium / bold，medium = 600）；标题统一 700（`--mantine-heading-font-weight`），Button、Badge 等硬编码 600。
- **字距**：无 `letterSpacing` 令牌；标题 `text-wrap: wrap`。
- **响应式**：v8 标题字号不随断点缩放（固定 rem）；需要时手写 `fz={{ base, md }}`。

## 6. 组件语法

**规模**：120+ components、70+ hooks。形态分类（代表）：

| 类 | 代表组件 |
| :--- | :--- |
| 布局 / 表面 | Box, Container, Grid, SimpleGrid, Stack, Group, Flex, Center, Space, AspectRatio, Paper, Card, Divider, Fieldset, AppShell, Portal, Affix, VisuallyHidden |
| 操作 | Button（+ Group / GroupSection）, ActionIcon, UnstyledButton, CloseButton, CopyButton, FileButton, ThemeIcon, Pill |
| 输入 | Input, TextInput, Textarea, NumberInput, PasswordInput, Autocomplete, Select, MultiSelect, Combobox, TagsInput, Checkbox, Radio, Switch, SegmentedControl, Chip, Slider, RangeSlider, PinInput, Rating, ColorInput, ColorPicker, FileInput |
| 展示 / 反馈 | Text, Title, Code, Kbd, Blockquote, List, Mark, Highlight, Table, Badge, Avatar, Indicator, Timeline, Progress, RingProgress, Skeleton, Loader, Alert, Tooltip, Overlay |
| 浮层 / 导航 | Modal, Drawer, Popover, HoverCard, Menu, Dialog, LoadingOverlay, Tabs, Breadcrumbs, Pagination, Stepper, Accordion, Burger, Anchor, Tree, TableOfContents |
| 日期 / 扩展包 | `@mantine/dates`（Calendar, DatePicker, DateTimePicker, DateInput, TimeInput 等）、`@mantine/form`、`notifications`、`spotlight`、`modals`、`charts`、`tiptap`、`dropzone`、`carousel`、`code-highlight` |

**状态模型**：base class + `data-*` 修饰符：`data-variant`、`data-size`、`data-disabled`、`data-loading`、`data-active`、`data-checked`、`data-expanded`、`data-opened`、`data-position="left|right"`、`data-block`、`data-with-left-section`；`mod` prop 追加自定义 data；`activeClassName: 'mantine-active'` 给 `:active` 加 `translateY(1px)`。受控 / 非受控双模式；输入类共享 Input 基座（label / description / error / leftSection / rightSection）。

**变体**：`ButtonVariant = 'filled' | 'light' | 'outline' | 'transparent' | 'white' | 'subtle' | 'default' | 'gradient'`，resolver 另认 `none`；ActionIcon、Badge、Alert、Avatar 共用 `variantColorResolver`；Input 系默认 `filled`。**尺寸**：`size: xs..xl`（+ `compact-*`），以静态 CSS 变量表实现（`--button-height-*`、`--ai-size-*`），覆写变量或 `data-size` 即可加新档。**颜色**：`color` = 色名（取 primaryShade）/ `blue.5` / 任意 CSS 色。

**组合**：命名空间复合组件——`AppShell.Header/Navbar/Aside/Footer/Main/Section`、`Tabs.List/Tab/Panel`、`Menu.Target/Dropdown/Item`、`Card.Section`、`Popover.Target/Dropdown`、`Button.Group`。

**Polymorphic**：`<Button component="a">` 或 `renderRoot={(props) => <Link {...props} />}`；`renderRoot` 必须展开 `props`，否则 “no styles and the component might not be accessible”。Box 是全部组件的基座，自带 style props（`m/mt/p/px/c/bg/bd/bdrs/fz/fw/lh/w/h/pos/opacity` 等）。

**Styles API**：每个组件声明 selector（如 Button：root / inner / label / section / loader 与 10 个 `--button-*` 变量）；用户侧 7 个口子：`className`、`classNames`、`style`、`styles`、`vars`、`unstyled`、`mod` / `attributes`；主题级 `Button.extend({ defaultProps, classNames, styles, vars })`。

## 7. 动效规律

- **Transition**（`components/Transition`）：默认 `transition='fade'`、`duration=250`、`exitDuration=duration`、`timingFunction='ease'`；props：`mounted / keepMounted / enterDelay / exitDelay / onEnter / onEntered / onExit / onExited`。未挂载即卸载（`keepMounted` 则 `display:none`）。浮层组件（Modal、Drawer、Popover、Menu 等）用 `transitionProps` 把 `duration / timingFunction / transition / enterDelay / exitDelay` 透传给内部 Transition。
- **21 种内置过渡**：`fade`、`fade-up/down/left/right`、`scale`、`scale-x/y`、`skew-up/down`、`rotate-left/right`、`slide-down/up/left/right`、`pop`、`pop-{top,bottom}-{left,right}`；也可自定义 `{ in, out, common?, transitionProperty }`。
- **组件缺省**：`getTransitionProps` 兜底 `{ duration: 100, transition: 'fade' }`；Button loading 过渡 150ms（.inner 150ms / opacity 100ms）；按压 = `translateY(1px)`（全局 `.mantine-active`），无缩放。
- **Collapse**：`transitionDuration=200`、`transitionTimingFunction='ease'`、`animateOpacity=true`；height + opacity 同时过渡；不给时长时按高度算 `round((4 + 15·(h/36)^0.25 + (h/36)/5)·10)` ms（按公式：36px → 192ms，360px → 327ms）；收起时加 `aria-hidden` + `inert`，动画结束才 `display:none`。
- **没有时长 / 曲线令牌**：250 / 200 / 150 / 100ms 与 `ease` 是散落在组件里的局部常量，主题对象无 `--mantine-duration-*` 或 easing 变量（推断：Mantine 把动效当组件细节而非设计令牌）。
- **减少动态效果是 opt-in**：`respectReducedMotion` 默认 **false**。开启后：根节点加 `data-respect-reduced-motion="true"`，`global.css` 在 `prefers-reduced-motion: reduce` 下把 `[data-reduce-motion]` 的 `transition / animation` 置 none；Transition（`use-transition.ts`）与 Collapse 调 `useReducedMotion()`（`(prefers-reduced-motion: reduce)`）把 duration 直接置 0 → 不挂动画、直接渲染终态。`env="test"` 时 Transition 亦禁用。

## 8. 信息密度与信息架构

- **默认密度：舒适偏松（桌面基准）**。正文 16px / 1.55；Button 默认 sm 高 36px；ActionIcon md 仅 28px（xl 44px 才接近 44px 触摸目标）；Card 内边距 md 16px；spacing xs 已是 10px。推断：直接照搬到 411dp 手机会偏大，且触摸目标不达标。
- **层次手段**：5 档 spacing + 5 档 radius + Paper / Card 表面（默认无阴影无边框，需显式 `withBorder` / `shadow`）+ 4 档文字色（text / dimmed / placeholder / disabled）；阴影 5 档主要留给浮层。
- **AppShell**（布局壳）：固定 `Header / Navbar / Aside / Footer` + 静态偏移的 `Main`；`layout: 'default' | 'alt'`（alt 时侧栏通高）；CSS 变量 `--app-shell-{header-height, navbar-width, …}`；`navbar / aside` 在 `breakpoint` 以下变 100% 宽、由 `collapsed.mobile` 控制；`withBorder` 默认 true；所有 section 默认 `z-index: 100`；根上的 `padding` 同时用于 Main 偏移。文档示例值（非默认）：header 60、navbar 300、breakpoint `'sm'`、padding `'md'`。
- **导航模式**：AppShell + Burger 的「桌面侧栏 / 移动端抽屉」；另有 Tabs、Stepper、Breadcrumbs、Spotlight（命令面板）。组件库不规定页面 IA，只提供区域与间距语法。

## 9. 可访问性

- **官方承诺**：WAI-ARIA；交互组件 axe（jest-axe）自动测；键盘与焦点管理有单测（示例 `Tabs.test.tsx`）；官方 FAQ（2024-07）称仓库 10,000+ 单测，并做 VoiceOver 手测。
- **Focus ring**：`focusRing: 'auto'`（默认）→ `.mantine-focus-auto:focus-visible { outline: 2px solid var(--mantine-primary-color-filled); outline-offset: 2px }`；可选 `always`（`:focus`）与 `never`（`outline: none`）。焦点环颜色 = 主色 filled，不是独立令牌。
- **语义角色（源码核对）**：Switch = `<input type="checkbox" role="switch">`；SegmentedControl = `role="radiogroup"` + 每项 `<input type="radio">`；Input.Wrapper 用 `<label htmlFor>`，Input 本体写 `aria-invalid`（有 error 时）与 `aria-describedby`（来自 Wrapper context）；Modal / Drawer 依赖 Portal + FocusTrap + `react-remove-scroll`。
- **减少动态效果**：见 §7，默认关，需使用方开 `respectReducedMotion`。
- **据官方色值计算的 WCAG 对比度（亮色）**：正文 `#000` / `#fff` 21.0 ✓；dimmed `#868e96` on `#fff` **3.32 ✗**（AA 正文需 4.5）；placeholder `#adb5bd` **2.07 ✗**；anchor / filled `blue-6 #228be6` on `#fff` 或白字 on `blue-6` **3.56 ✗**；light 变体 `blue-6` on 10% 蓝底 ≈ **3.17 ✗**；边框 `#ced4da` on `#fff` 1.49。暗色：正文 `#C9C9C9` on `#242424` 9.37 ✓；dimmed 4.04（略低于 4.5）；filled dark shade 8 `#1971c2` + 白字 5.02 ✓；anchor `blue-4` 6.27 ✓。
- **结论（推断）**：Mantine 只承诺「语义与键盘无障碍」，**默认色板不承诺 WCAG AA**；`autoContrast` 默认关，v9 才把 light 变体改成不透明色。引用 Mantine 的对比度数值等于引入 AA 缺口。

## 10. 反模式（官方明确 / 社区公认）

- **官方明确反对或警告**（FAQ / 指南原文要点）：
  1. 自定义 color scheme：“Mantine does not support custom color schemes… most of the components will have broken styles”。
  2. 颜色少于 10 阶：变体与暗色将缺色 / 对比失衡（除非单色 + `colorsTuple` 且放弃 light 变体与 hover 色）。
  3. 把 `style` / `styles` / style props 当主要样式手段（“not recommended to use them as the primary means of styling”）；响应式 style props 在大列表里每项注入 `<style>`，“not recommended”。
  4. `AppShell.Main` 里再放 `<main>`（一页只允许一个 main）。
  5. `renderRoot` 不展开 `props`：丢样式、可能丢无障碍。
  6. 同时引 `styles.css` 与 `styles.layer.css`；导入顺序错（core 先于其他 `@mantine/*`，用户样式最后）。
  7. 把浅色交给 `colors-generator`（“may produce poor contrast for lighter colors”）。
  8. `primaryColor` 写成 CSS 值（主题合并报错），必须是 `theme.colors` 的 key。
  9. 用 Tailwind 等第三方样式覆盖 Mantine 导致按钮透明（FAQ 收录的常见冲突）。
- **社区公认的坑（推断，未逐条联网核对）**：默认蓝 filled + 白字仅 3.56:1；深定制要读 Styles API 与组件 CSS 变量；major 升级有 breaking（v9：Collapse `in` → `expanded`、defaultRadius 4 → 8px、Text / Anchor 去掉 `color`）；全量引入体积大（见 §11）。

## 11. 工程代价

| 维度 | 事实 | 对自绘 Canvas 设置页的含义 |
| :--- | :--- | :--- |
| 样式运行时 | v7 起无 Emotion；CSS modules + PostCSS preset 编译为静态 CSS；`MantineProvider` 启动时注入一份 `--mantine-*` 变量表（`deduplicateCssVariables` 默认 true，与默认主题相同的变量不输出） | 最值得抄的是「一份主题 → 一张变量表」，不是具体技术 |
| 包体积 | `@mantine/core@8.3.18`：bundlephobia 全量 minified **426.8 kB / gzip 127.6 kB**；npm unpacked 11.47 MB、3,150 文件；运行时依赖 6 个：clsx、type-fest、@floating-ui/react、react-number-format、react-remove-scroll、react-textarea-autosize；peer React ^18 ‖ ^19 | 组件行为依赖 DOM / React（Portal、FocusTrap、floating-ui、滚动锁），**不可移植**；可移植的是令牌与变体代数 |
| tree-shaking | `sideEffects: ["*.css"]`，ESM 入口 `./esm/index.mjs`；样式可按组件导入 `@mantine/core/styles/Button.css`；JS 可摇（按组件实际体积未测，推断显著小于全量） | 2.0 的 105 KB APK 与之不在一个量级；只取「常量表 + 纯函数」几乎零成本 |
| 响应式 / 单位 | rem + `--mantine-scale` + 5 断点 + `em`；响应式 style props 运行时注入 style 标签 | 411dp 单宽度用不上断点；以 dp 常量替代 rem 间接层 |
| Java Canvas 映射难度 | 易：5 档 spacing / radius / fontSize、10 阶色板、variant 取色公式、focus ring 2px / offset 2px、按压 1px、data-state 状态机。中：theme → Tokens 表、light 变体 α 公式、autoContrast 亮度阈值、Collapse 高度动画。难 / 不适用：CSS modules / PostCSS、React 多态、Portal / FocusTrap 生态 | 以「Tokens 类 + resolver 纯函数 + 状态位掩码」落地（见末节） |

## 12. 审美取向

- **一句话气质**：明亮中性的蓝灰底上放一个饱和的「工程蓝」，圆角克制（4px 默认），几乎没有阴影和装饰——像整理得极好的开发者工具面板，不像消费级 App。
- **关键词**：中性（neutral）· 轻触（light-touch）· 系统化（systematic）。
- **一眼认出**：
  - 默认按钮 = `#228be6`（blue-6）实底 + 白字 + 36px 高 + 4px 圆角 + 600 字重；
  - 「同色系淡底 + 同色文字」的 light / subtle 变体（淡蓝 Alert / Badge / Button 一家）；
  - 深色是深灰 `#242424` 而非纯黑，正文是 `#C9C9C9` 而非纯白；
  - 系统字体、700 粗标题（h1 34px）、16px 基准间距；
  - 10 阶 Open Color 语义色板（红 / 黄 / 绿 / 青 / 葡萄成对出现）。

## 对下滑快捷键设置页的可借鉴清单

> 前提：2.0「纸墨仪」暖纸 / 墨 / 赭石 + OKLCH 语义令牌 + 自绘单遍 Canvas（Java 17，无 AndroidX）。只借语法与不变量，不换色相。

1. **借「variant × size × color」三轴，不借默认值**
   - 借什么：Mantine 把控件外观收敛为少量命名变体（filled / light / outline / subtle / transparent / default）+ 5 档 size + 只从色板取色的 color；组件不写自由色。
   - 怎么落到自绘设置页：`Palette.java` 为 primary / success / warning / danger / neutral 各建 0–9 阶（用 OKLCH 生成，保持赭石色相）；新增 `enum Variant { FILLED, SOFT, OUTLINE, GHOST }` 与 `enum Size { XS, SM, MD, LG }`；`PillButton`、`ActionRow`、`SegmentedRow` 只凭 (variant, size, colorToken) 取色；映射键的 accentSoft、分段选中、提示条统一由 `Palette.soft(color, 10)` 预混实色得到。
   - 风险：Mantine 的 light 变体是 α0.10 叠底，亮色下蓝字仅 3.17:1（§9）；预混后必须过 `PaletteTest` ≥ 4.5:1，否则把 soft 底提到 14–16% 或改用同色阶 shade 7；10 阶全量引入会让 `PaletteTest` 契约翻倍，可按需 10 阶但只锁定用到的 4–5 个索引。
2. **借 data-* 状态模型：一个底座 + 状态位掩码**
   - 借什么：「one class + any number of `data-*` attributes as modifiers」：data-active / data-disabled / data-loading / data-expanded / data-checked；按压态全局 `translateY(1px)`。
   - 怎么落到自绘设置页：每个自绘 View 维护 `int state`（`static final int PRESSED / DISABLED / FOCUSED / CHECKED / EXPANDED`），`onDraw` 经同一个 `resolve(tokens, variant, size, state)` 取色；按压 = 内容下移 1dp + 底色降一阶；`contentDescription` / `stateDescription` 从同一 state 派生，视觉与 TalkBack 状态同源。
   - 风险：Canvas 无伪类，需在 `onTouchEvent` / `onFocusChanged` / `setEnabled` 里自行维护位掩码并在状态变化时 `invalidate()`；别在 `onDraw` 里新建枚举数组或 `StateSet`。
3. **借自动对比公式，换更严的阈值**
   - 借什么：`autoContrast` + `luminanceThreshold`（默认 0.3）：底色亮度 > 阈值取黑字，否则白字；亮度 = gamma 校正后 `0.2126R + 0.7152G + 0.0722B`（sRGB），OKLCH 输入直接取 L。
   - 怎么落到自绘设置页：用该公式替换手写的 `primaryFg` 选择；`Palette.java` 增加 `onColor(int bg)`；对 primary / success / warning / danger 的 filled 与 soft 底各断言一次 ≥ 4.5:1，正文 ≥ 7:1（沿用 2.0 契约）。
   - 风险：0.3 阈值只判「黑或白哪个更亮」，不保证 4.5:1——Mantine 自己的 blue-6 + 白字只有 3.56:1；赭石在亮色用 shade 7–8 才稳过 AA，暗色相反要用浅阶（2.0 的 `#975100` / `#E3A95E` 正是这个思路）。
4. **借 5 档刻度收拢 2.0 的散值（间距 / 圆角 / 字号）**
   - 借什么：spacing 10 / 12 / 16 / 20 / 32、radius 2 / 4 / 8 / 16 / 32（defaultRadius sm = 4）、fontSize 12 / 14 / 16 / 18 / 20 + 标题 34 / 26 / 22 / 18 / 16 / 14；并确认「不需要 12 级字号」。
   - 怎么落到自绘设置页：新增 `Metrics.java`：页边 16（spacing md）、卡内边距 16、行间 12（sm）、分组间 32（xl）、卡圆角 16（radius lg）、按钮 / 分段 / 键帽圆角 8（radius md）；字号把 19 / 17 / 14.5 / 13.5 / 12.5 / 11.5 映射到 20 / 16 / 14 / 12 四档名义值（sp 仍按字体度量取整）。
   - 风险：Mantine 的尺寸面向桌面（Button sm 36、ActionIcon md 28），照搬会低于 2.0 的 40dp 触摸下限；只借刻度关系，行高 56–62dp、按钮 40dp、主操作 ≥ 48dp 保持不变。
5. **借「主题 → 变量表」的单向数据流**
   - 借什么：Mantine 组件只读 `--mantine-*`，亮 / 暗各一份值（`cssVariablesResolver` 分 variables / light / dark）；切主题只是换表，组件零改色；语义变量覆盖 body / text / dimmed / default / default-hover / default-border / placeholder / disabled / error / anchor / bright。
   - 怎么落到自绘设置页：`Palette.java` 产出不可变 `Tokens`（亮 / 暗各一实例），补齐 2.0 目前缺的 `dimmed / default / defaultHover / defaultBorder / placeholder / disabled / disabledFg / anchor / bright`；`onDraw` 只读 `tokens.*`，全仓禁止 `0xFF…` 字面量；切换主题 = 换 `Tokens` 引用 + 重建 StaticLayout 缓存 + `invalidate()`。
   - 风险：字段增多会把 `PaletteTest` 契约从 18 组扩到约 30 组，需同步维护；Mantine 的 rem / `--mantine-scale` 间接层和断点对 411dp 单宽度 Canvas 无意义，不要引入。
6. **借动效默认值与「减少动态效果 = 直接落终态」**
   - 借什么：Transition 默认 250ms、Collapse 200ms、微交互 150ms、统一 ease、按压 1px 位移；无集中时长令牌；`respectReducedMotion` 开启后 duration 置 0、不挂动画。
   - 怎么落到自绘设置页：把时长收成 3 档——150ms（按压 / 开关 / 分段滑块）、200–260ms（诊断展开、折叠）、250–340ms（帮助面板、提示条）；所有动画走 `Ui.animate(...)` 唯一入口，内部先查 `ValueAnimator.areAnimatorsEnabled()`，false 时直接落终态；减少动态效果时停呼吸环、去掉 1dp 按压位移。
   - 风险：Mantine 默认**不**尊重 prefers-reduced-motion（`respectReducedMotion: false`），照抄其默认值会破坏 2.0 的无障碍承诺；ease 不如 2.0 的 `(0.2, 0, 0, 1)` 利落，建议保留 2.0 曲线、只借时长分档。
7. **借 variantColorResolver 的集中式取色，不借 Styles API 的复杂度**
   - 借什么：`variantColorResolver(color, variant, scheme) → { background, hover, color, border, hoverColor }` 一处算清；Styles API 用 `classNames / styles / vars` 给少数例外留逃生口。
   - 怎么落到自绘设置页：`Ui.java` 写纯函数 `resolve(int colorToken, Variant v, boolean dark, Style out)`，把 5 个 ARGB 写进复用的 `Style` 对象（字段复用，onDraw 零分配）；`PillButton` / `ActionRow` / `DiagnosticsCard` 共用；例外（诊断卡警示着色、键位图选中赭石）通过显式 `overrideBg / overrideBorder` 参数传入，不开子类。
   - 风险：返回对象若在 `onDraw` 新建会破坏 2.0「onDraw 不分配对象」；过度抽象会把纸墨仪的暖色细节（墨色键帽、赭石浅底 accentSoft / accentLine）抹平成通用变体——保留这两个手动令牌，不进 resolver。

## 来源（均于 2026-12-28 访问）

- v8 文档：`v8.mantine.dev/theming/{colors,typography,theme-object,color-schemes}/`、`styles/{css-variables,style-props,styles-api,styles-performance,variants-sizes,mantine-styles}/`、`core/{transition,app-shell,box}/`、`help.mantine.dev` FAQ（are-mantine-components-accessible、ten-shades-per-color、light-dark-is-not-enough）。
- 源码（GitHub tag `8.3.18`）：`packages/@mantine/core/src/core/MantineProvider/{default-theme.ts,default-colors.ts,MantineCssVariables/*,color-functions/*}`、`components/{Button/Button.module.css,Transition/*,Collapse/*,Paper/*,Card/*,Container/*,Input/*,Switch/Switch.tsx,SegmentedControl/SegmentedControl.tsx}`、`MantineProvider/global.css`；`packages/@mantine/colors-generator/src/generate-colors.ts`。
- 元数据：npm registry（`@mantine/core` dist-tags 与时间）、GitHub API（仓库存档与 release）、bundlephobia（8.3.18 体积）、`mantine.dev/changelog/9-0-0`（v9 变更）。
