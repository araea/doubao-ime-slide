# Chakra UI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Chakra UI（v3 系列，当前 3.38.0；npm 包 `@chakra-ui/react`） |
| 维护方 | Segun Adebayo（创始人，handle `sage`）与 Chakra 团队／Chakra Systems；MIT；官网页脚「Maintained by Sage and contributors」「Project by Chakra Systems © 2026」 |
| 官方地址 | https://chakra-ui.com ・ https://github.com/chakra-ui/chakra-ui ・ https://www.npmjs.com/package/@chakra-ui/react ・ 文档纯文本 https://chakra-ui.com/llms-styling.txt 、/llms-theming.txt 、/llms-components.txt |
| 研究日期 | 2026-12-28 |
| 证据等级 | A（官方文档、GitHub main 分支 `packages/react/src/theme` 源码、npm registry 元数据逐项核对；Chakra v4 路线来自维护者个人博客，标 B） |

> 读法：默认内容为**事实**（已核对原文或源码）；以「推断」开头的是研究者判断。spacing／尺寸未注单位者均为 px（按 1rem = 16px 折算），时间均为 ms。

## 1. 身份与定位

- 定位：面向 SaaS／产品应用的 React 组件系统。官网 hero「Chakra UI is a component system for building products with speed」；文档自述「an accessible component system for building products with speed」「Works with Next.js RSC」。
- 体量（2026-12-28 抓取）：GitHub 40.8k stars、3.7k forks、11,676 commits，main 最近提交 2026-12-27（持续活跃）；官网标 9.7M downloads/月、7.2K Discord；2025-12-02 的 40k stars 博客时为 4M 下载/月。
- 版本：v2.0.0 2022-05-12；v3.0.0 2024-10-22；v3.38.0 2026-11-03 发布（npm 元数据更新 2026-12-26）；v2 仍有补丁（2.10.10，2026-06-04）。文档安装页在线版本号显示 3.38.0。
- 团队：核心贡献者含 Christian Schröter、Esther Adebayo、Alex Stahmer（Panda CSS）、Ivica Batinić、Abraham Anuoluwapo、Eelco 等（v3 发布博客致谢）；2026 年 Tolulope Adebesin 参与 Panda v2／Chakra 发布维护（个人博客，B 级）。
- v2→v3 架构变化（事实）：
  - 交互逻辑改用无头库 **Ark UI**（基于 Zag.js 状态机，`@ark-ui/react@5.40.0` 为直接依赖），v3 新增 25+ 组件。
  - 样式 API 借鉴 **Panda CSS**：`defineConfig` + `createSystem` + `defineTokens/defineSemanticTokens/defineRecipe/defineSlotRecipe`；主题不再允许运行时函数；级联层 `@layer reset, base, tokens, recipes`（与 Panda 一致，官方称可与 Panda 混用）。
  - **常见误传纠偏**：v3 并非零运行时。安装命令是 `npm i @chakra-ui/react @emotion/react`；官方 FAQ 原文「Does Chakra v3 use Panda internally? No. … we've decided to keep emotion (and runtime css-in-js)」；依赖里只有 `@pandacss/is-valid-prop`，没有 `@pandacss/dev`。准确说法是「Ark UI + Panda 风格 token/recipe 引擎 + Emotion 运行时」。
  - 其它：移除 `framer-motion` 改用 CSS 动画与 keyframes；移除内置图标（推荐 lucide-react）、内置 color mode（改 next-themes）、大部分 hooks；`colorScheme` → `colorPalette`；`extendTheme` → `createSystem(defaultConfig, config)`；Modal → Dialog 复合组件；提供 codemod `npx @chakra-ui/codemod upgrade`；Node ≥ 20。
  - 零运行时路径：官方「Zero-Runtime Alternative」= `@chakra-ui/panda-preset` + `@pandacss/dev`（Panda 当前 2.8.0）+ 自行用 Ark UI 包组件，不是默认形态。
  - 路线（B 级）：2025-12 官方博客把「Removing Emotion」列为 2026 重点；维护者个人博客（2026-11-24）称 Panda v2（Rust 重写，2026-09-29 发布）→ Zag v2 → Ark v6 → Chakra v4，尚未发布。

## 2. 设计哲学与核心理念

1. **Accessible by default**：交互底座 Ark UI 自称「45+ accessible components」「WAI-ARIA patterns baked in. Keyboard navigation and screen reader support out of the box」；Chakra 层补 focusVisibleRing、HiddenInput、label 关联。
2. **Open / compound by default**：v3「moved away from closed components to open, compound components by default」，Dialog.Root/Trigger/Content… 直接暴露；`asChild`（灵感来自 Radix Slot）把行为合到子元素；snippets CLI 把闭包封装生成到用户项目 `components/ui/*`。
3. **Token → Semantic token → Recipe 三层可换肤**：组件只读语义槽（`bg.subtle`、`fg.muted`、`colorPalette.solid`）；`colorPalette` 是 CSS 变量占位符，可在任意 DOM 深度一键换色。
4. **Recipes over runtime functions**：样式变体化（`variants` / `compoundVariants` / `defaultVariants`），类型由 `chakra typegen` 生成。
5. **Platform-first motion & 借力生态**：用 CSS keyframes + `data-state` 替代动画库；不再自造图标、主题切换、hooks 的轮子。
6. **布局原语可组合**：Box / Stack / HStack / Flex / Grid / SimpleGrid / Container / Wrap / Group / Bleed / Float / AbsoluteCenter / Center；样式直接写在 JSX props。

## 3. 度量体系

| 类别 | 取值（已核对默认主题源码） |
| :--- | :--- |
| spacing | 1 = 0.25rem = **4px 基准**。35 档：0.5, 1, 1.5, 2, 2.5, 3, 3.5, 4, 4.5, 5, 6, 7, 8, 9, 10, 11, 12, 14, 16, 20, 24, 28, 32, 36, 40, 44, 48, 52, 56, 60, 64, 72, 80, 96（2–384px；无 13、15；4.5=18px 为 v3 新增档） |
| sizes | spacing 全部 + 大尺寸 3xs 14rem(224) / 2xs 16rem(256) / xs 20rem(320) / sm 24rem(384) / md 28rem(448) / lg 32rem(512) / xl 36rem(576) / 2xl 42rem(672) / 3xl 48rem(768) / 4xl 56rem / 5xl 64rem / 6xl 72rem / 7xl 80rem / 8xl 90rem(1440)；命名 full、prose 60ch、dvh/svh/lvh、min/max/fit；分数 1/2…11/12 |
| radii | none 0, 2xs 1, xs 2, sm 4, md 6, lg 8, xl 12, 2xl 16, 3xl 24, 4xl 32, full 9999；语义 l1=xs(2) / l2=sm(4) / l3=md(6)。Button 用 l2=4px，Card 用 l3=6px → 整体**小圆角** |
| breakpoints | base 0, sm 480px(30rem), md 768px(48rem), lg 1024px(64rem), xl 1280px(80rem), 2xl 1536px(96rem)；移动优先 min-width；支持对象/数组语法、`mdToXl`、`lgOnly`、`smDown`、`hideFrom`/`hideBelow`；响应式值刻意转 rem 以跟随用户字号/缩放；支持 `@container` at-rule 与自定义 condition（container query） |
| 容器 | Container 默认 `maxW: 8xl` = 90rem = **1440px**，mx auto，px = base 16 / md 24 / lg 32；`fluid` 取消上限 |
| 控件高度 | Button（recipe）：2xs 24 / xs 32 / sm 36 / md **40** / lg 44 / xl 48 / 2xl 64，默认 md；Switch：xs 24×12 / sm 32×16 / md **40×20** / lg 48×24，默认 md；SegmentGroup item：xs 24 / sm 32 / md **40** / lg 44；Dialog maxW：xs 384 / sm 448 / md **512** / lg 672 / xl 896（另有 cover、full） |
| z-index | hide -1, base 0, docked 10, dropdown 1000, sticky 1100, banner 1200, overlay 1300, modal 1400, popover 1500, skipNav 1600, toast 1700, tooltip 1800, max 2147483647 |

## 4. 色彩与表面

- **原始色**：10 个色板（gray, red, orange, yellow, green, teal, blue, cyan, purple, pink）× 11 阶（50–950）；`black #09090B`、`white #FFFFFF`、`whiteAlpha`/`blackAlpha` 50–950（0.04–0.95）、transparent、current。gray 为 zinc 调：50 `#fafafa`、100 `#f4f4f5`、200 `#e4e4e7`、300 `#d4d4d8`、400 `#a1a1aa`、500 `#71717a`、600 `#52525b`、700 `#3f3f46`、800 `#27272a`、900 `#18181b`、950 `#111111`。
- **全局语义 token**（每个都有 `_light`/`_dark` 两值，来自 gray 阶梯）：
  - `bg`（白/黑）、`bg.subtle`（gray.50/950）、`bg.muted`（gray.100/900）、`bg.emphasized`（gray.200/800）、`bg.panel`（白/950）、`bg.inverted`（黑/白）、`bg.error|warning|success|info`（亮 50 / 暗 950）
  - `fg`（黑/gray.50）、`fg.muted`（gray.600/gray.400）、`fg.subtle`（gray.400/gray.500）、`fg.inverted`（gray.50/黑）、`fg.error|warning|success|info`
  - `border`（gray.200/800）、`border.muted`（gray.100/900）、`border.subtle`（gray.50/950）、`border.emphasized`（gray.300/700）、`border.inverted`（gray.800/200）、`border.error|warning|success|info`
- **colorPalette 色族语义槽**：每个色板提供 `solid, contrast, fg, subtle, muted, emphasized, focusRing`（发布博客称 7 个；当前源码另有 `border`，共 8 个）。以 red 为例：亮色 solid=red.600、contrast=white、fg=red.700、subtle=red.100、muted=red.200、emphasized=red.300、focusRing=red.500；暗色 subtle=red.900、fg=red.300、solid 仍 red.600。`html { colorPalette: gray }` 为默认。
- **默认外观是单色**：`gray.solid` 亮色 = gray.900、暗色 = white，`gray.contrast` 亮 white / 暗 black；因此 Button 默认（variant solid、colorPalette gray）是亮色近黑按钮、暗色白按钮，彩色只在显式 `colorPalette` 时出现（推断：这是 v3 视觉最像 shadcn/ui 的一点）。
- **组件变体词汇**（Button recipe 实测）：`solid / subtle / surface / outline / ghost / plain`，默认 solid；solid 用 `colorPalette.solid` + `colorPalette.contrast`，hover `solid/90`；subtle 用 `colorPalette.subtle` + `fg`。层样式同名体系：`fill.solid / fill.subtle / fill.muted / fill.surface / outline.solid / outline.subtle / indicator.bottom|top|start`。Card 变体为 `elevated / outline / subtle`（默认 outline，bg.panel）。
- **暗色机制**：`_dark` 条件 = 祖先 `.dark` class（由 next-themes 切换，`npx @chakra-ui/cli snippet add color-mode` 生成 `ColorModeProvider`/`useColorMode`）；semantic token 写成 `{ _light: X, _dark: Y }`，编译为 `.dark` 下重算的 CSS 变量，组件不重渲染；也可手写 `_dark={{ bg: "black" }}`；可局部强制 `className="dark"`/`light`；`_osDark`/`_osLight` 走 `prefers-color-scheme`；另有 `_highContrast`/`_lessContrast`、`_motionReduce`/`_motionSafe`、`_rtl`/`_ltr`、`_portrait`/`_landscape`。透明度修饰符 `colorPalette.solid/90`、token 引用 `{colors.gray.900/10}`。
- **表面与阴影**：semantic shadows `xs`–`2xl` 亮暗成对——亮色 `0 x y gray.900/10 + 0 0 1px gray.900/30`（浅投影 + 1px 环），暗色 `0 x y black/64 + inset 0 0 1px gray.300/20~30`（**暗色不用投影、用内描边高光**）；另有 `inner` / `inset`。亮色 border 1px，Card 默认 outline。

## 5. 排版体系

- **font family**：heading 与 body 都是 `Inter, -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif` + emoji 回退；mono = `SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace`。globalCss：`* { font-feature-settings: "cv11" }`（Inter 单层 a）、`html { line-height: 1.5 }`。
- **fontSize token**（rem → px）：2xs 10, xs 12, sm 14, md 16, lg 18, xl 20, 2xl 24, 3xl 30, 4xl 36, 5xl 48, 6xl 60, 7xl 72, 8xl 96, 9xl 128。**fontWeights**：thin 100 … normal 400, medium 500, semibold 600, bold 700, extrabold 800, black 900。
- **lineHeights token**（倍率）：shorter 1.25, short 1.375, moderate 1.5, tall 1.625, taller 2。**letterSpacings**：tighter -0.05em, tight -0.025em, wide 0.025em, wider 0.05em, widest 0.1em（无 normal token）。
- **textStyle（字号 px / 行高 px）**：2xs 10/12；xs 12/16；sm 14/20；md 16/24；lg 18/28；xl 20/30；2xl 24/32；3xl 30/38；4xl 36/44；5xl 48/60；6xl 60/72；7xl 72/92；另 `label` = sm + medium(500)、`none`。行高是绝对 rem（如 sm=1.25rem）而非倍率；**只有 4xl–7xl 带 `letter-spacing: -0.025em`**。
- 使用规律：Heading recipe 的 `size` 直接映射同名 textStyle；Card 标题随卡片尺寸 sm/md/lg → md/lg/xl + `font-weight: semibold`；Card description 用 sm + `fg.muted`；body 默认 16px；Button sm/md 用 textStyle sm（14px），lg 起 16px。
- 推断：Inter 不含 CJK，中文一律回退系统字体；20/24px 行高对 14/16px 中文略紧，中英混排应放大到 1.5 倍左右。

## 6. 组件语法

- **分层**：Ark UI 无头组件（状态机、WAI-ARIA、键盘/焦点/定位）→ Chakra 样式层（slot recipe + 语义 token + style props + `asChild`）→ 项目内 snippets（`npx @chakra-ui/cli snippet add`，例如 `components/ui/checkbox.tsx`，归用户所有、可改）。
- **规模**（源码导出计数）：文档组件索引约 120 条（含 For/Show/Client Only/Visually Hidden/Portal/Presence 等工具）；带样式的 recipe 共 **76** 个 = 19 个单槽 recipe（button, badge, heading, input, textarea, kbd, code, container, link, mark, spinner, skeleton, checkmark, radiomark, separator, icon, input-addon, color-swatch, skip-nav-link）+ 57 个 slot recipe（accordion, alert, avatar, card, carousel, checkbox, color-picker, combobox, command, date-picker, dialog, drawer, field, fieldset, file-upload, hover-card, list, menu, native-select, number-input, pin-input, popover, progress, radio-group/card, scroll-area, segment-group, select, slider, splitter, stat, status, steps, switch, table, tabs, tag, tags-input, timeline, toast, tooltip, tour, tree-view, navigation-menu, marquee, floating-panel 等）。
- **Recipe 形状**：`defineRecipe({ className, base, variants: { size, variant }, compoundVariants, defaultVariants })`；slot recipe 用 `defineSlotRecipe({ slots: anatomy.keys(), base: { root, label, … }, variants: { size: { md: { root: {…}, item: {…} } } } })`；`splitVariantProps` 拆 props；system 暴露 `css`、`cva`、`sva`、`isValidProperty`。
- **复合组件 anatomy**（Ark 底座）：
  - Dialog：`Root / Trigger / Backdrop / Positioner / Content / Header / Title / Body / Footer / CloseTrigger / ActionTrigger`；`motionPreset` = scale（默认）／slide-in-top|bottom|left|right／none；默认 size md、placement top。
  - Popover：`Root / Trigger / Positioner / Content / CloseTrigger / Arrow(+ArrowTip) / Body / Title`。
  - Switch：`Root / HiddenInput / Control / Thumb / Label`（Control 默认自动包 Thumb）；variants solid / raised，sizes xs–lg，默认 solid+md；raised 轨道高为一半、带 inset 阴影。
  - SegmentGroup（分段）：`Root / Indicator / Items / Item / ItemText / ItemHiddenInput`，默认 md。
  - Slider：`Root / Label / ValueText / Control / Track / Range / Thumb / HiddenInput / MarkerGroup / Marker / DraggingIndicator`。
  - Card：`Root / Header / Body / Footer / Title / Description`；padding sm 16 / md **24** / lg 28（`--card-padding`）。
  - Field：`Root / Label / RequiredIndicator / HelperText / ErrorText`（另有 Fieldset/Legend）。
- **组合与样式写法**：`as` 换底层元素；`asChild` 把行为合到子元素（需 forwardRef + 透传 props）；`chakra('button', {...})` 工厂；style props（`px="4" py="2" bg="bg.subtle"`）、条件 props（`_hover`、`_checked`、`_disabled`、`_open`/`_closed`、data-* 状态）、responsive 对象/数组、`css` prop、`layerStyle`、`textStyle`、`focusRing="outside"`、`animationStyle={{ _open: …, _closed: … }}`、`unstyled` 剥掉 recipe 样式。

## 7. 动效规律

- **机制**：无动画库；CSS `@keyframes` + animation token；进出场由 `data-state=open|closed` 驱动 `_open`/`_closed`，Ark 的 Presence 管卸载时机；`animationStyle` 预设可组合（如 `animationName: "fade-in, scale-in"`，文档示例入场 300ms / 出场 120ms）。
- **Duration token**（7 档，200ms 居中）：fastest 50 / faster 100 / fast 150 / moderate **200** / slow 300 / slower 400 / slowest 500。Button：`transition-property: common; transition-duration: moderate(200ms)`；Switch：thumb `transition-property: translate; duration: fast(150ms)`，indicator `inset-inline-start 0.12s ease`。
- **Easing token**（4 条，标准 CSS 曲线 + 一条减速曲线）：`ease-in` `cubic-bezier(0.42, 0, 1, 1)`、`ease-out` `cubic-bezier(0, 0, 0.58, 1)`、`ease-in-out` `cubic-bezier(0.42, 0, 0.58, 1)`、`ease-in-smooth` `cubic-bezier(0.32, 0.72, 0, 1)`。无 spring token。
- **33 个内置 keyframes**：spin, pulse, ping, bounce, bg-position, position, circular-progress, expand-height, collapse-height, expand-width, collapse-width, fade-in, fade-out, slide-from/to-{left,right,top,bottom}(-full) 共 16 个, scale-in, scale-out, marqueeX, marqueeY。
- **预设 animation style**：slide-fade-in / slide-fade-out（按 `data-placement` 选方向）、scale-fade-in / scale-fade-out（`transform-origin: var(--transform-origin)`）。
- **减少动态效果：默认不自动生效**。官方 Animation 文档原文：「The built-in component animations play regardless of the user's `prefers-reduced-motion` setting」；需在 globalCss 给 `[data-state="open"], [data-state="closed"]` 设 `_motionReduce: { animationDuration: "1ms !important" }`，并提醒不要波及 Spinner/Skeleton 等循环动画（属必要动效）。`_motionReduce`/`_motionSafe` 只作样式条件。

## 8. 信息密度与信息架构

- **密度取向：Web 桌面 SaaS（中等偏紧）**。4px 基准、Stack 默认 gap 8px；Card 默认 outline + 内边距 md 24px（sm 16 / lg 28）；Container 1440px；页面左右留白 16/24/32。
- **控件默认 40px 高**（Button md、SegmentGroup md、Switch md 轨道 40×20）；文字 14–16px；标题与正文差距克制（Card 标题 18px、正文 16px、描述 14px）。
- **层级靠表面令牌**（bg → bg.subtle → bg.muted → bg.emphasized → bg.panel）与 1px border／浅阴影，不靠大投影或大圆角。
- v3 **没有官方 settings 模板**（推断：文档只有 recipe 表与 Field/Fieldset/Card/Stack 积木）；可组合出的典型结构 = Container > Stack > [Heading + Text(fg.muted)] + Card(outline) > [Field.Label + Switch／SegmentGroup + Field.HelperText] + Fieldset 分组。
- 推断：桌面默认值直接搬到 411dp 手机会偏「松 + 小」——24px 卡片内边距吃掉宽度，40px 控件与 32px 小号不达触摸目标；需要「整体升一档尺寸、压低留白」的移动端重映射。

## 9. 可访问性

- **底座**：Ark UI「45+ accessible components」「WAI-ARIA patterns baked in. Keyboard navigation and screen reader support out of the box」，基于 Zag.js 状态机（可预测的键盘/焦点行为）；交互部件带 `HiddenInput`（Switch.HiddenInput、SegmentGroup.ItemHiddenInput、Slider.HiddenInput）承载原生表单/读屏语义。
- **焦点环两级**：`focusRing` 映射 `:focus, [data-focus]`；`focusVisibleRing` 只映射 `:focus-visible, [data-focus-visible]`（仅键盘焦点显示）；取值 inside / outside / mixed；Button 默认 `focusVisibleRing: outside`。颜色默认取 `colorPalette.focusRing`（每色板一个，gray 两模式都是 gray.400），可按组件 `focusRingColor/Width/Style`、globalCss、palette 三级覆盖。
- **状态条件**：`_expanded`（aria-expanded）、`_checked`、`_disabled`、`_invalid`、`data-state`、`data-placement`、`data-orientation`、`_open`/`_closed`；Dialog/Drawer 文档明确不推荐 non-modal（可访问性问题）。
- **不足（事实 + 计算/推断）**：Chakra 不做自动对比度校验；`fg.subtle`（亮色 gray.400 on 白，按 WCAG 公式算 2.56:1；on gray.50 为 2.46:1）与 `border.subtle` 远低于 AA／1.4.11，只能做装饰；`_highContrast` 存在但默认不接；无最小触摸目标约束（xs 24 / sm 32 / md 40px）；reduce-motion 需自己接（见 §7）。
- 推断：v3 的 a11y 质量取决于 Ark 底座，Chakra 文档很少单独讲屏幕阅读器验收清单；直接拿它的语义槽原样出 AA 页面不够。

## 10. 反模式

- **把 style props 当高频动态样式用**：官方 Styling Performance 指南承认 style props 每次渲染计算、有 CSS-in-JS 与 GC 成本，推荐 data-* 状态 + recipe。
- **闭包组件 + 无限 props**：v3 发布博客点名 v2 的 closed components「component with many props that can be confusing to learn」，改为 compound。
- **在主题里写运行时函数**（v2 旧习）：被 recipe 变体取代。
- **组件里写原始色**（`red.500`）或绕开 `colorPalette` 硬编码颜色 → 暗色失配、换肤失效；应使用 `red.solid` / `colorPalette.*` 语义槽。
- **用低对比语义槽表达信息**（`fg.subtle` 做正文、`border.subtle` 做唯一输入边框）。
- **默认动画不接 prefers-reduced-motion**（官方默认行为，文档自己要求补规则）。
- **桌面尺寸直出**（xs/sm 24–32px 触摸目标、24px 卡片内边距上手机）。
- **直接依赖库内闭包组件**：snippets 模式本就鼓励把组合代码放进项目，依赖内部实现会让升级更痛（推断）。
- 推断：Emotion 运行时在长列表/高频刷新场景有成本，官方路线图也以「去掉 Emotion」为目标。

## 11. 工程代价

- **包体（npm，2026-12-28）**：`@chakra-ui/react@3.38.0` unpacked 2.83 MB；7 个直接依赖：`@ark-ui/react@5.40.0`（unpacked 3.35 MB）、4 个 `@emotion/*`、`csstype`、`@pandacss/is-valid-prop`；peer 要求 `react ≥18`、`react-dom ≥18`、`@emotion/react ≥11`（unpacked 0.82 MB）；暗色还要 `next-themes`（snippet 引入）。生态侧 `@pandacss/dev@2.8.0`（零运行时替代方案）。
- **构建复杂度**：`theme.ts` 用 `defineConfig` + `createSystem(defaultConfig, config)`，`<ChakraProvider value={system}>`；CLI 两件事——`snippet add`（代码生成进仓库）与 `typegen`（生成 token/variant 类型，常挂 postinstall/CI）；支持 React Server Components（有专门文档页）；Node ≥ 20。
- **运行时**：Emotion 运行时注入 + CSS 变量 + 级联层；官方称「外部化样式引擎 + 级联层」加快 reconciliation，但零运行时并不成立（v4 才计划换 Panda）。
- **可移植性**：真正跨平台的是**概念资产**——token 命名与 4px 标度、每色族 7–8 个语义槽、`{ _light, _dark }` 成对语义 token、`variant × size × compoundVariants` 配方表、时长/缓动/keyframes 清单、`data-state` 驱动的状态命名；不可直接搬的是 Ark/Zag 交互逻辑、React 组件模型与 `colorPalette` CSS 变量机制。
- 维护节奏：2026 年 1 月–11 月发布 8 个 minor（3.31→3.38），迭代快；v3→v4 预期再有一次样式引擎迁移（B 级）。

## 12. 审美取向

- **一句话气质**：理性、克制、可一键换色的 SaaS 组件系统——默认是黑白灰单色的「近 shadcn」外观，发丝描边、小圆角、40px 紧凑控件、Inter 排版。
- **三个关键词**：`中性单色默认`、`colorPalette 换肤`、`发丝描边 + 配方化`。
- **一眼认出的形式特征**：
  1. 亮色白底 + 近黑主按钮（gray.900），暗色近黑底 + 白主按钮；彩色只在显式 `colorPalette` 处出现。
  2. 1px 边框 + 极浅双层阴影；暗色阴影改为 `inset 0 0 1px` 高光描边。
  3. 小圆角：Button 4px（l2）、Card 6px（l3）；圆角 token 常用档最高才 8–12px。
  4. Inter + `cv11` 单层 a；仅 4xl 以上收紧字距 −0.025em。
  5. Dialog/Drawer 默认 `scale-in + fade-in` / `scale-out + fade-out`（无弹簧），出场比入场快（文档示例 300ms → 120ms）。
  6. 复合写法本身是「形式签名」：`Dialog.Root / Backdrop / Positioner / Content / Header / Title / Body / Footer`，`Switch.Root / HiddenInput / Control / Thumb / Label`。

## 13. 对下滑快捷键设置页的可借鉴清单

1. **每色族固定 8 个语义槽（借 colorPalette 模型）**
   - 借什么：Chakra 把每个色族压成 8 个用途槽（solid / contrast / fg / subtle / muted / emphasized / focusRing / border），组件从不直接引用 50–950 原始阶。
   - 怎么落到自绘设置页：`Palette.java` 在现有 `bg/card/fg/muted/border/primary` 之外，把 accent、success、warning、danger 各扩成同构槽位（如 `accent.solid/contrast/soft/line/focusRing`）；`onDraw` 只读槽名，主题切换等价于换一张「槽 → 颜色」表，与 Chakra 的 `.dark` 重算 CSS 变量同构。
   - 风险：`PaletteTest` 目前锁 9 组对比度，槽位扩到 4 族 × 8 槽后组合爆炸；必须为「文字槽 × 允许底色」建矩阵，否则会出现 Chakra 式 `fg.subtle`（2.56:1）低对比槽混入正文。
2. **variant × size 配方表 + 4dp 离散标度**
   - 借什么：Button 24/32/36/40/44/48/64、Switch 24×12→48×24、SegmentGroup 24/32/40/44、间距 4px 基准的「只取离散档」纪律，以及 recipe 的 `base + variants + defaultVariants` 结构。
   - 怎么落到自绘设置页：`Ui.java` 内建 `Size.sm/md/lg` → dp 表（行高、圆角、内边距、字号、图标），卡片 padding 取 sm 16 / md 20 / lg 24dp 三档；`onDraw` 查表不现算；把当前 14.5sp、20dp 圆角等半档值收拢到 4dp／0.5sp 网格。
   - 风险：Chakra 默认是鼠标密度（24/32/40px），411dp 触屏必须整体升一档（交互控件 ≥ 48dp 等效区域、视觉高度 ≥ 44dp），不能照抄默认 md=40px；全量对齐网格会改动大量现有像素断言与截图，需一次性换基线。
3. **暗色表面：内描边高光替代投影**
   - 借什么：Chakra semantic shadows 亮暗分治——亮色 `0 x y gray.900/10 + 0 0 1px gray.900/30`，暗色 `0 x y black/64 + inset 0 0 1px gray.300/20~30`。
   - 怎么落到自绘设置页：亮色卡片保留「1px 描边 + 极浅投影」；暗色去掉 1.5dp 投影，改 `border.emphasized` 1px 描边 + 顶部 1px 内高光（Paint 不启用 `setShadowLayer`，零额外测距）；槽位放 Palette，不在 View 里写 `if (dark)`。
   - 风险：现有暗色 `border #282E37` 在卡片 `#13171E` 上仅约 1.31:1（在底 `#090C11` 上 1.43:1），低于 WCAG 1.4.11 非文本 3:1 的参考线；借内高光时应顺手把暗色边框提到 ≥ 3:1，或明确它只是装饰。
4. **复合组件 anatomy + data-state 驱动动画**
   - 借什么：Dialog 的 Root/Backdrop/Positioner/Content/Header/Title/Body/Footer/CloseTrigger/ActionTrigger 命名、Switch 的 Root/Control/Thumb/Label/HiddenInput 拆分、`data-state=open|closed` 选进出场动画，以及「出场快于入场」的节奏（文档示例 300ms → 120ms）。
   - 怎么落到自绘设置页：`HelpSheet` 与 `DiagnosticsCard` 用同名字段/常量（backdrop / content / header / body / footer / handle），状态机 `closed → opening → open → closing` 驱动时长表（入 300ms／出 150ms 可作现有 340/240ms 的候选）；Switch 的轨道与滑块各自持有状态，避免 View 层互相查。
   - 风险：Canvas 没有 DOM，anatomy 只是命名与职责约定，不会自动带来语义；若为每个部件建真实子 View，首屏 View 数会从 25 回升，需继续走「单 View 内虚拟部件」。
5. **两级焦点环 + 独立 focusRing 令牌 + HiddenInput 语义层**
   - 借什么：`focusRing`（:focus）与 `focusVisibleRing`（:focus-visible）分离、ring 取自 `colorPalette.focusRing`（gray 两模式均 gray.400）、取值 inside/outside/mixed；语义由 HiddenInput 承载，绘制与可访问性解耦。
   - 怎么落到自绘设置页：`Palette` 新增 `focusRing` 槽（亮暗各一，需对 bg 与 card 都达 3:1）；`ToggleRow/SegmentedRow/PillButton` 在 `onFocusChanged` 或方向键遍历时自绘 2dp outside ring（offset 2dp），触摸按压不显示；a11y 继续用虚拟 `AccessibilityNodeInfo`（Switch/RadioGroup + stateDescription）充当「HiddenInput」，不增 View。
   - 风险：触屏手机几乎不产生键盘焦点，ring 只在接外接键盘／TV／ChromeOS 时可见，需要给自绘页加可聚焦顺序（`focusable` + 方向键处理）才有意义，否则是永不触发的代码；虚拟节点需回归测试 `uiautomator` 下仍为 25 个 View。
6. **动效令牌二态化（时长 7 档 + 缓动 4 条，reduce-motion 不能靠默认）**
   - 借什么：duration 50–500ms 七档（常用 fast 150 / moderate 200 / slow 300）、easing 四条（含 `ease-in-smooth` `cubic-bezier(0.32, 0.72, 0, 1)`）、关键帧清单（fade-in/out、scale-in/out、slide-from-*、expand-height/collapse-height）；以及 Chakra 文档自曝的坑：内置动画默认无视 prefers-reduced-motion，要显式补规则。
   - 怎么落到自绘设置页：把现有 140–520ms 的散落数值归到 `Motion.fast/moderate/slow` 三档 + `ease-in-smooth`（替换 `(0.2, 0, 0, 1)` 或并列）；`areAnimatorsEnabled()==false` 时不走「1ms 动画」而是直接落终态；只保留必要动效（状态点呼吸环停为静态实心点，键位演示改为静态高亮）。
   - 风险：Chakra 的 `ease-out (0, 0, 0.58, 1)` 起步慢，不适合按键反馈，别照搬；120Hz 下 150ms 动画只有 18 帧，短动画的起始帧必须直接可见，不能从 0 alpha 起。
7. **借「可移植资产」，明确不照搬其默认值**
   - 借什么：token 命名体系、4px 标度、每色族 7–8 语义槽、`{ _light, _dark }` 成对语义 token、recipe 形状、时长／缓动表。
   - 怎么落到自绘设置页：在 `Palette.java`／`Ui.java` 的注释里写一张命名映射（`bg → bg`、`card → bg.panel`、`muted → bg.muted`、`mutedFg → fg.muted`、`accentSoft → colorPalette.subtle`、`accentLine → colorPalette.border`、`primary → colorPalette.solid`、`primaryFg → colorPalette.contrast`），为后续跨体系综合保留对照；同时写死三条「不照搬」：桌面控件尺寸、`fg.subtle` 级低对比、Emotion 运行时。
   - 风险：映射表若被当成硬约束，会为了「像 Chakra」牺牲纸墨仪的暖纸／赭石气质（Chakra 的 gray 是冷 zinc、默认单色）；只借槽位结构，不借其色值与圆角（纸墨仪 20/10dp vs Chakra 4/6px 是两种审美，由新体系自行裁决）。

## 参考来源（2026-12-28 核对）

- 官方文档：chakra-ui.com/docs（`llms-styling.txt`、`llms-theming.txt`、`llms-components.txt`、`llms-v3-migration.txt`）；首页 chakra-ui.com
- 官方源码（main 分支）：`packages/react/src/theme/tokens/*`、`semantic-tokens/colors.ts`、`text-styles.ts`、`breakpoints.ts`、`global-css.ts`、`recipes/{button,switch,card,dialog,container,segment-group,heading}.ts`、`recipes.export.ts`、`slot-recipes.export.ts`
- 官方博客：Announcing v3（2024-10-22，`apps/www/content/blog/00-announcing-v3.mdx`）、Celebrating 40,000 GitHub Stars（2025-12-02）
- 元数据：npm registry（`@chakra-ui/react` 版本／时间／unpackedSize／依赖）、github.com/chakra-ui/chakra-ui（40.8k stars，commits atom 2026-12-27）
- 外部：ark-ui.com 首页；panda-css.com/docs/get-started/chakra-ui；lope.adebesin.com（维护者个人博客，2026-11-24、2026-08-30，B 级）
