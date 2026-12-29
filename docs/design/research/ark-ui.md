# Ark UI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Ark UI（`@ark-ui/react` · `solid` · `vue` · `svelte`）；行为内核 Zag.js（`@zag-js/*`） |
| 维护方 | Chakra UI 团队 / Chakra Systems Inc.（Segun Adebayo：Chakra UI 与 Zag.js 作者；Christian Schröter、Esther Agbaje 等核心成员）；MIT |
| 官方地址 | https://ark-ui.com · https://github.com/chakra-ui/ark · https://zagjs.com · https://github.com/chakra-ui/zag |
| 研究日期 | 2026-12-28 |
| 版本快照 | 稳定 `@ark-ui/react@5.40.3`（2026-12-10；Chakra UI 3.38.0 依赖同版本）；`6.0.0-next.1`（2026-12-27）；发布版精确固定 `@zag-js/*@1.49.2`，zag 最新 1.50.0（2026-12-28） |
| 体量快照 | GitHub 5,523★ / 234 fork / 106 贡献者 / 10 open issues（2022-10-26 创建）；Zag 5,335★；npm 近 30 天 `@ark-ui/react` 下载 6,376,416 次；51 组件 + 15 utilities |
| 证据等级 | **A（一手）**：ark-ui.com 的 `llms.txt` / `llms-react.txt` 文档原文、chakra-ui/ark 与 chakra-ui/zag 源码、npm registry、GitHub API、bundlephobia 实测。凡推断均标「推断」，二手资料标「B」 |

> 阅读约定：未标注者为 2026-12-28 联网核对的一手事实；「推断」为研究者判断；「B」为二手资料（搜索摘要/第三方文档），未直读原页。

## 1. 身份与定位

- **是什么**：headless（无样式）组件库与设计系统底座。README 口号 "Build scalable design systems with unstyled, accessible UI components"；About 页自称 "The headless component library for a wide range of JavaScript frameworks"。
- **双仓库分层**：Ark UI（四框架适配 + 文档）→ Zag.js（`@zag-js/*` 有限状态机，独立仓库）。Zag README："Accessible component logic for React, Vue, Solid, and Svelte … You control the markup and styling; Zag handles the behavior"；adapter 有 React / Vue / Solid / Svelte / Preact / Vanilla 六个。
- **四框架同构**：`packages/{react,solid,vue,svelte}`（发布物另有 `@ark-ui/mcp`、`@ark-ui/codemod`）；同 API、同 parts、同行为，"perfect parity"。
- **不是成品设计系统**：只是"行为层"；上色与排版由 Chakra UI v3（依赖 `@ark-ui/react` 5.40.3）、Park UI、Panda CSS `defineSlotRecipe` 承担。
- **活跃度**：1.0.0（2023-11-09）→ 2.0.0（2024-01-30）→ 3.0.0（2024-05-24）→ 4.0.0（2024-09-25）→ 5.0.0（2025-03-06，官方称 10,000 组件压测 1.5–4× 提速）→ 5.40.3（2026-12-10）；6.0.0-next.1 于研究前一日发布；研究日当日仓库仍有提交；5.x 共 75 个版本（含 patch，2025-03-06 → 2026-12-10）。文档站每页提供 llms.txt 纯文本、MCP Server、四框架合并文档。

## 2. 设计哲学与核心理念

1. **Headless / 零样式主张**：*Zero styling opinions*。只内建"功能样式"（popover 定位、滚动锁、焦点陷阱），*leaving presentation styles up to you*；无色彩、字体、间距、圆角、阴影、主题。
2. **状态机驱动**：每个组件一个 Zag machine——`createMachine({ props, context(bindable), watch, states, implementations: { guards, actions, effects } })`；`connect(service, normalizeProps)` 把状态纯函数式映射成各 part 的 props；卖点是 *Predictable, testable behavior*。
3. **一份逻辑、多框架同构**：machine 与框架无关，adapter 只做绑定与响应式封装。
4. **Anatomy-first（parts 化）**：`createAnatomy(name).parts('root', …)` 定义命名槽位，每个槽位产出 `data-scope` + `data-part` 选择器契约；DOM 结构与样式归使用者。
5. **可访问性内建**：组件对齐 WAI-ARIA Authoring Practices 设计模式；文档每页固定 Anatomy / Examples / Guides / API Reference（含 Data Attributes）/ Accessibility + Keyboard Support。
6. **组合优于配置**：`asChild`、`ark` factory、`ids` 跨组件拼装、Context → Hook → RootProvider 三层状态访问、受控/非受控同构。

## 3. 度量体系（无样式 → anatomy parts 与布局语义）

- **没有度量 token**：无 spacing / radius / type scale / elevation / breakpoint / z-index scale。官方明言 *"Ark UI does not prescribe a global z-index scale"*。替代"度量"的是 **anatomy 的角色划分** 与**少量运行时 CSS 变量**。
- **运行时变量**（Zag 注入）：覆盖层 `--layer-index`（零起，开放可关闭层的序号）、`--z-index`、`--nested-layer-count`、`data-nested` / `data-has-nested`；Toast root `--x --y --scale --height --opacity --gap --z-index`；Accordion content `--height / --width`；Scroll Area `--scroll-area-overflow-{x,y}-{start,end}`；Slider 根暴露 thumbSize 变量。
- **anatomy 源码契约**（`@zag-js/anatomy/create-anatomy.ts`）：`build()` 为每个 part 产出 `attrs: { data-scope, data-part }` 与 `selector: '&[data-scope="x"][data-part="y"], & [data-scope="x"][data-part="y"]'`（自动转 kebab-case）；API 有 `keys() / extendWith() / omit() / rename()`；anatomy 须从 `@ark-ui/<framework>/anatomy` 入口导入。
- **parts 划分的布局语义**（按角色/层级切，不按视觉盒子）：

| 通式 | parts 链 | 布局语义 |
| :--- | :--- | :--- |
| 覆盖层（Dialog / Drawer / Popover / Menu / Select / Combobox / Tooltip / Tour） | Root → Trigger → Backdrop → Positioner → Content → Title / Description / CloseTrigger；Drawer 另加 Grabber → GrabberIndicator；Tour 加 Spotlight、ProgressText、Actions → ActionTrigger | Positioner 管定位（Zag 算坐标与 z-index）、Content 管呈现与滚动、Backdrop 独立成 part 可单独设 z-index；Grabber 把拖拽手柄当独立交互件 |
| 列表选择（Menu / Select / Combobox） | Root → Label → Control（Input / Trigger / ClearTrigger）→ Positioner → Content → ItemGroup → ItemGroupLabel → Item → ItemText / ItemIndicator；另有 HiddenSelect / HiddenInput | 高亮（highlighted）与选中（selected）是两套状态；视觉项与原生表单节点分离 |
| 布尔 / 单选（Switch / Checkbox / RadioGroup / SegmentGroup） | Root → Control（Indicator）或 Item（ItemControl, ItemText）→ Label → HiddenInput | 指示器与语义输入分离；HiddenInput 承接表单与 ARIA |
| 特例 | Slider：Root → Label, ValueText, Control(Track → Range, Thumb → HiddenInput), MarkerGroup → Marker；Tabs：Root → List(Trigger, Indicator) + Content；Accordion / Collapsible：Root → Item → ItemTrigger(ItemIndicator) + ItemContent；Field：Root → Label + Input/Textarea/Select + HelperText + ErrorText | 同一套词汇跨组件复用：Root / Trigger / Content / Positioner / Label / Description / Item / Indicator / ValueText |

## 4. 色彩与表面

- **无默认色**：不存在 palette、theme、color mode、semantic token；颜色 100% 归样式层（Chakra v3 / Park UI / Panda）。Ark 不校验对比度。
- **选择器契约**：`data-scope`（组件名）+ `data-part`（槽位名）+ 状态属性。官方示例 `[data-scope='accordion'][data-part='item'][data-state='open']`；也可传 `class/className`，但状态仍靠 `data-*`（Tailwind：`data-[state=open]:bg-gray-100`）。
- **状态属性词表**（文档实测）：`data-state`——`open|closed`（对话框、菜单、内容等）、`checked|unchecked`（Switch、Select item 等）、Tabs 不用 state 而用 `data-selected` 布尔；存在型布尔——`data-disabled`、`data-invalid`、`data-readonly`、`data-required`、`data-focus`、`data-focus-visible`、`data-hover`、`data-active`、`data-highlighted`、`data-placeholder-shown`、`data-empty`、`data-dragging`；枚举——`data-orientation`、`data-side` / `data-placement`、`data-type`（Toast：info / success / warning / error）、`data-value`、`data-view`；层级——`data-nested`、`data-has-nested`。
- **表面 / 层叠公式**：统一 base（示例 1000）+ `--layer-index`。Dialog/Drawer：content `calc(1000 + var(--layer-index,0))`、positioner `var(--z-index,1000)`、backdrop `calc(var(--z-index,1000) - 1)`；Zag 把 content 的计算 z-index 同步到 positioner/backdrop 的 `--z-index`。popper 类（Popover/Menu/Select/Combobox/DatePicker）只设 content。嵌套层示例 `[data-has-nested='dialog'] { scale: .98 }`；需 Portal 逃逸 `transform / filter / opacity / contain / isolation / perspective` 造成的 stacking context。
- **推断**：Ark 对"表面"的全部主张就是"层级可计算 + 状态可寻址"，颜色/材质/明暗一律留白——纸墨仪的 OKLCH 令牌与 Ark 零冲突。

## 5. 排版体系

- 无字体族、字阶、行高、字距、字重、混排规则，无 `<Text>` 之类排版原语；文本由使用者渲染在 part 内。
- 只提供**语义槽位**：`Field.Root → Field.Label + Input/Textarea/Select + Field.HelperText + Field.ErrorText`，Field context 提供 `invalid / disabled / required / readOnly`；交互组件自带 `Label / ValueText / Title / Description / ProgressText / ItemText / ItemGroupLabel` 等。
- **推断**：这些槽位经 `ids` 组合与 `aria-labelledby / aria-describedby` 绑定，是"文字角色"规范而非"文字样式"规范；中英混排、动态字号、数字对齐 Ark 完全不管（Web 文字流，不涉及 dp/sp）。

## 6. 组件语法

**清单（51 组件 + 15 utilities）**

- 覆盖层 8：Dialog、Drawer、Floating Panel、Popover、Tooltip、Hover Card、Toast、Tour
- 选择与输入 28：Select、Combobox、Listbox、Menu、Navigation Menu、Checkbox、Radio Group、Segment Group、Switch、Toggle、Toggle Group、Slider、Angle Slider、Rating Group、Number Input、Pin Input、Password Input、Tags Input、Editable、Field、Fieldset、Color Picker、Date Picker、Date Input、File Upload、Signature Pad、Image Cropper、QR Code
- 导航 / 结构 / 展示 15：Accordion、Collapsible、Tabs、Steps、Tree View、Splitter、Scroll Area、Carousel、Marquee、Pagination、Table of Contents、Timer、Progress（Linear / Circular）、Avatar、Clipboard
- Utilities 15（文档单列）：Client Only、Download Trigger、Environment、Focus Trap、Format Byte / Number / Time / Relative Time、Frame、Highlight、Hotkeys、JSON Tree View、Locale、Presence、Swap；另有示例中常用的 `Portal` 导出

**十件重点组件速查**

| 组件 | anatomy（缩略） | 关键状态 / 属性 | 默认值与备注 |
| :--- | :--- | :--- | :--- |
| Accordion | Root → Item → ItemTrigger(ItemIndicator) + ItemContent | item `data-state=open/closed` | 展开高度用 `--height / --width` 关键帧（文档示例 250ms / 200ms） |
| Combobox | Root → Label + Control(Input, Trigger, ClearTrigger) → Positioner → Content → ItemGroup → Item(ItemText, ItemIndicator) | `data-state=open/closed`、`data-highlighted`、`data-placeholder-shown` | loopFocus=true、openOnClick=false、openOnKeyPress=true；APG Combobox |
| Dialog | Root → Trigger + Backdrop + Positioner → Content(Title, Description, CloseTrigger) | `data-state=open/closed` | modal=true、role="dialog"、closeOnEscape=true；machine 仅 open/closed 两态，open 态 effects：trackDismissableElement / trapFocus / preventScroll / hideContentBelow |
| Menu | Root → Trigger(Indicator) → Positioner → Content(Arrow, Item, ItemGroup(ItemGroupLabel), Separator) | `data-highlighted`、`data-state=open/closed` | typeahead、loopFocus、closeOnSelect；initialFocusEl / finalFocusEl 可改焦点去向 |
| Select | Root → Label + Control(Trigger(ValueText), ClearTrigger, Indicator) → Positioner → Content → ItemGroup → Item(ItemText, ItemIndicator) + HiddenSelect | content `data-state=open/closed`；item `data-state=checked/unchecked` | 用 HiddenSelect 桥接原生表单 |
| Slider | Root → Label, ValueText, Control(Track → Range, Thumb → HiddenInput), MarkerGroup → Marker | 无 `data-state`（语义在 aria-valuenow 等） | max=100、step=1；APG Slider 键盘表 |
| Switch | Root → Control(Thumb) + Label + HiddenInput | `data-state=checked/unchecked`；data-focus-visible / data-readonly / data-invalid / data-required | APG Switch；Space+Enter 切换 |
| Tabs | Root → List(Trigger, Indicator) + Content | Trigger：data-selected、data-disabled、data-value、data-orientation；machine 两态 idle / focused | activationMode="automatic"、loopFocus=true；APG Tabs |
| Toast | createToaster(store) → Toaster → Root(Title, Description, ActionTrigger, CloseTrigger) | `data-state=open/closed`、`data-type=info/success/warning/error`、`data-placement` | placement="bottom"、max=24、pauseOnPageIdle=true、hotkey=["altKey","KeyT"]；duration 可设 ms 或 Infinity |
| Tour | Root → Backdrop, Spotlight, Positioner → Content(Arrow, Title, Description, ProgressText, CloseTrigger, Actions → ActionTrigger) | `data-state=open/closed`、`data-placement`、步骤 `data-type` | steps 数据驱动，支持 async / waitFor |

**用法语法**

- Compound components：`<Dialog.Root><Dialog.Trigger/><Dialog.Backdrop/>…`——行为全在 machine，结构全在使用者。
- **`asChild`**：所有渲染 DOM 的组件都接受，把行为/props 合并到唯一子元素（React boolean 单子元素；Solid `(itemProps) => JSX`；Vue `as-child`；Svelte `{#snippet asChild(itemProps)}`）；`ark` factory（`@ark-ui/react/factory`，`ark.span asChild` 合并 props）。限制：只允许单个子元素；Checkbox.Root、RadioGroup.Item 等对子元素有要求。
- **状态访问三层**：`Component.Context`（render prop）→ `use*Context` hook → `use*Component`（如 `useDialog`）+ `RootProvider`；受控/非受控同构（`open/defaultOpen/onOpenChange`、`value/defaultValue/onValueChange`）。
- **自定义 machine**（Custom Machines 指南）：`@zag-js/core` + `@zag-js/anatomy` 写 machine → `connect(service, normalizeProps)` 产出 `get*Props()` → 用 `ark` + `createContext` + `mergeProps` 包装；与内置组件同构，`@zag-js/*` 版本须与 Ark 对齐（防双份 core）。
- **跨组件组合**：`ids` prop 共享 id（`Tooltip.Root ids={{trigger:id}}` + `Avatar.Root ids={{root:id}}`）。

## 7. 动效规律

- **状态驱动 CSS 动画**：`[data-state='open']` 播进场关键帧、`[data-state='closed']` 播退场关键帧；Ark "postpones the unmounting while your animation runs"（退场跑完才卸载）。
- **Presence**（`@ark-ui/react/presence`）：props `present`、`lazyMount`、`unmountOnExit`、`skipAnimationOnMount`、`immediate`、`hideMode`（默认 `display-none` = HTML hidden、effects 保活；`activity` = React 19 `<Activity>`，需 19+）、`onEnterComplete` / `onExitComplete`。
- **presence machine 细节**（源码）：态 `mounted / unmountSuspended / unmounted`；`connect().skip = !initial`；退场挂起时检查 exit 的 CSS：animation-name 为 `none`、与进场同名、`display:none`、`animation-duration: 0s` 或无 running animation → 直接卸载不等待；否则监听 animationstart / animationcancel / animationend 并设 `animationFillMode: forwards`。
- **时长 / 曲线无常量**，全归 CSS：文档示例 tooltip fadeIn 300ms ease-out / fadeOut 300ms ease-in；accordion 250ms / 200ms ease-in-out；toast transition 400ms `cubic-bezier(0.21, 1.02, 0.73, 1)`（closed 200–400ms `cubic-bezier(0.06, 0.71, 0.55, 1)`）。无 spring、无 layout 动画原语。
- **减少动态效果**：当前 Ark 文档（含 Animation 指南）没有 `prefers-reduced-motion` 或相关 prop（本次全文检索无）；Ark 仓库仅 storybook 的 marquee 一处，Zag 仅 marquee / tour / carousel 样式与 scroll.ts 局部处理。⇒ 交由使用者 CSS 自理。B 级社区做法（Moduix 文档）：`@media (prefers-reduced-motion: reduce) { animation-duration: 1ms }`——不要写 `animation: none`；结合 presence 源码（name=none / 0s 即短路卸载）可推出 `none` 会让退场挂起失效（推断）。

## 8. 信息密度与信息架构（无预设）

- 无页面模板、无布局原语（没有 Box / Stack / Grid / Container）、无断点 / 密度 / 间距预设；唯一偏布局的件是 Splitter、Scroll Area、Marquee、Frame、Carousel。
- 提供的只是"基础设施原语"：Portal（逃逸层叠上下文）、Presence（挂载 / 退场）、Focus Trap、Environment、Locale（Intl 格式化）、Client Only、Hotkeys、List / Tree Collection（数据集合模型）。
- 信息架构完全留给使用者；文档自身用"anatomy 槽位 + 五段式（Anatomy → Examples → Guides → API Reference → Accessibility / Keyboard）"表达契约。
- **推断**：对设置类 UI，Ark 能贡献的是"行 = Root、标题 = Label、说明 = Description、状态 = Indicator / Control"的槽位 IA，而非密度参数。

## 9. 可访问性

- **宣称**（README）：*Accessibility First — WCAG compliant components tested with real assistive technologies out of the box*；Zag README：keyboard navigation、focus management、ARIA behavior follow WAI-ARIA APG，*Playwright tests checking behavior across frameworks*（具体 AT 清单本次未核对）。
- **逐组件契约**：文档页有 "Complies with the [X] WAI-ARIA design pattern" + Keyboard Support 表。已核对：Dialog（dialog-modal）、Combobox、Menu、Select、Slider、Switch、Tabs、Checkbox、Radio Group、Segment Group（Radio 模式）、Tooltip、Tree View、Accordion。
- **机制**（源码 / 文档）：
  - 焦点：Dialog `open` 态 effects = `trackDismissableElement / trapFocus / preventScroll / hideContentBelow`；entry `setReturnFocusEl, setInitialFocus`，close 时 `setFinalFocus`；Menu / Tooltip 等有 `initialFocusEl` / `finalFocusEl`（返回 false 留在原地）；Tabs `loopFocus=true`。
  - 键盘表示例：Slider ←→↑↓ 步进、PageUp/PageDown 与 Shift+Arrow 走 `largeStep`、Home/End 到 min/max；Switch Space+Enter；Tabs Tab → 活动 trigger、方向键切换、Home/End、manual 模式 Enter/Space；Segment Group 按 Radio（方向键即选中）。
  - 原生桥：HiddenInput / HiddenSelect / ItemHiddenInput；`ids` 组合保证 aria-controls / labelledby / describedby 同源。
  - 模态背景：`hideContentBelow`（隐藏兄弟节点）+ `preventScroll`（滚动锁）；嵌套层用 `--layer-index` 与 `data-has-nested`。
- **不管的**：对比度校验、reduced motion、触摸目标尺寸（2.5.8）、焦点不被遮挡（2.4.11）、文案 i18n（Locale 只管 Intl 格式）——WCAG 2.2 AA 的这些项须由设计系统自补（推断，基于文档未覆盖）。

## 10. 反模式

- `asChild` 传多个子元素；或换元素类型后破坏子元素要求（Checkbox.Root、RadioGroup.Item）。
- 把 `--layer-index` 直接当 z-index（值是 0/1/2，会沉到页头之下）；不同覆盖层类型各用不同 base（嵌套时层序打架）。
- 覆盖层内联在 `transform / filter / opacity / contain / isolation / perspective` 容器里而不 Portal。
- 退场动画写 `animation: none` / `0s` / 与进场同名 / `display:none` → Presence 不挂起、直接卸载，退场失效。
- 从主入口全量 import（主入口 min 1.08MB / gzip 300KB）而非按组件子路径 `@ark-ui/react/<component>`；anatomy 从主包而非 `@ark-ui/<framework>/anatomy` 导入。
- 自写 machine 时 `@zag-js/*` 版本与 Ark 不一致（指南要求对齐，防双份 core）。
- 依赖 `hideMode: 'activity'` 做跨框架复用（仅 React 19+）。
- 把 Ark 当视觉设计系统用：没有 Chakra / Park UI / Panda 样式层就只剩裸语义 DOM（推断）。

## 11. 工程代价

- **包体**（bundlephobia，min / gzip）：`@ark-ui/react@5.40.3` 主入口 1,080,986 B / 299,768 B（≈1.08MB / 300KB）；npm 包 unpacked 3.31MB、3,874 文件、69 个运行时依赖（68 个 `@zag-js/*` + `@internationalized/date`）；按组件子路径导入可只带所需 machine。单 machine 体量：`@zag-js/core` 6.0 / 2.6KB；`tabs` 17.7 / 6.6KB；`dialog` 47.3 / 15.1KB；`combobox` 92.4 / 29.1KB；`@zag-js/vanilla` 20.1 / 7.3KB。
- **版本锁定与节奏**：发布版把 `@zag-js/*` 精确固定（5.40.3 → 1.49.2，无 `^`）；zag 1.50.0 于 2026-12-28 发布；Ark 21 个月发了 75 个 5.x 版本、此前 16 个月走完 1.0→5.0、6.0.0-next 已在途；无 LTS——跟进成本中高，但对"抄范式"无影响。
- **可移植性**（重点）：
  - machine 是纯 TS、无框架依赖；六件套：`props`（外部输入，含 bindable 受控）、`context`、`states`、`on`（事件 → target / guard / action）、`guards`、`actions / effects`（副作用：DOM、焦点、滚动）。
  - `connect(service, normalizeProps)` 是纯映射：`(state, context) → 每个 part 的属性对象（data-*、aria-*、事件处理器）+ API 方法`。⇒ 可把"machine 规格 + connect 表"当作语言无关的设计产物，在 Java 里用 enum / 密封接口 + 事件表重写（推断，但与现有"纯判定热路径零分配"结构同构）。
  - 不可移植部分：DOM 设施——getBoundingClientRect 定位、focus trap、inert / aria-hidden、animationend、ResizeObserver、Pointer Events；Android 要换成 View 树 / `AccessibilityNodeInfo` / `Choreographer` / `ValueAnimator`。Zag 的 `vanilla` adapter 仍是 DOM 绑定，不是跨出浏览器的运行时（推断）。
- **工程配套**：Bun + Biome + Vitest + Storybook；四框架示例一致性追踪（`COMPONENT_EXAMPLES_DIFF.md`）；仓库含 `CLAUDE.md`、`.claude/docs/` 与 MCP Server。

## 12. 审美取向

- **无审美主张**：零色彩、零字体、零圆角、零阴影、零图标、零品牌语言——连"好看的默认焦点环"都没有。
- **其工程美学 = anatomy + 状态机**：
  - 命名克制：51 个组件共用一小套 part 词汇（Root / Trigger / Content / Positioner / Backdrop / Label / Description / Item / Indicator / ValueText / HiddenInput…），语义角色稳定、跨组件可预测。
  - 状态显式：所有视觉差异都能落到某个 `data-*` 存在型或枚举属性——"外观是状态的纯函数"（推断式总结）。
  - 层叠可计算：`--layer-index` / `--z-index` / `--nested-layer-count` / `data-has-nested` 把 z-index 变成结构数据。
  - 离场是一等公民：Presence 让 exit 与 enter 同样可编排、可跳过、可回调。
  - 文档即契约：每页固定 Anatomy → Examples → Guides → API Reference → Accessibility / Keyboard；四框架示例逐一对齐。
- **综合提示**（推断）：Ark 输出"骨架语法 + 状态词汇表"，不是皮肤；纸墨仪的色彩 / 排版 / 密度可原样保留，只需接入"槽位命名 + 状态属性 + 状态机分层 + Presence 退场"。

## 对下滑快捷键设置页的可借鉴清单

### 1. anatomy 槽位表 → 自绘 `Part` / `State` 枚举
- **借什么**：每个控件拆成固定命名 part（root / trigger / control / thumb / label / description / indicator / item…），状态只经 `data-state` 与存在型布尔表达。
- **怎么落到自绘设置页**：Java 定义 `Part` 枚举 + `State` 位掩码；`drawPart(canvas, part, state, rect)` 只读状态；同一张 (part, state) 表同时喂绘制与 `AccessibilityNodeInfo`。例：`ToggleRow` = root / control / thumb / label / description；`SegmentedRow` = root / indicator / item / itemText；`DiagnosticsCard` = root / trigger / content / indicator；`HelpSheet` = root / backdrop / panel / grabber / title / description；`SnackbarView` = root / title / action / close。
- **风险**：part 过细会让 `onDraw` 分支与对象变多，违背零分配；用 int 位掩码 + 预计算 rect 数组压住，每种控件 part 数控制在 ≤ 8。

### 2. Presence 的「挂起退场 + 直接落终态」规则
- **借什么**：present=false 先进入 exiting，退场动画结束才卸载 / 隐藏；检测到动画为 none / 0s 或跳过开关为真则不挂起；`skipAnimationOnMount` 首帧不播入场。
- **怎么落到自绘设置页**：把诊断展开（现 260ms）、帮助面板（现 340/240ms）、Snackbar（现 240/180ms）统一为 `mounted → entering → shown → exiting → unmounted`；`ValueAnimator.areAnimatorsEnabled()==false`、时长 0 或"减少动态效果"时直接落终态（与现有降级规则一致，补齐对称的退场规则）；首屏不播入场。
- **风险**：exiting 期间可点会重复触发；需屏蔽输入、移出无障碍焦点，并加超时兜底（动画取消 / 掉帧时不至于卡在 exiting）。

### 3. 统一覆盖层栈：共享 base + layer index
- **借什么**：不按组件类型各设 z-index；所有可关闭覆盖层共享一个 base，零起 `--layer-index` 偏移，backdrop = z − 1，嵌套层显式标记。
- **怎么落到自绘设置页**：所有浮层共用一个 `ZOrder` 常量表（内容 0、HelpSheet 面板 1000+0、SnackbarView 1000+1、拖拽浮层 1000+2）；现状 `HelpSheet`（FrameLayout）由 `root.addView(helpSheet, indexOfChild(snackbar))` 插在 `SnackbarView` 之前，把这条子 View 顺序与 `translationZ` 收敛到同一张表。
- **风险**：Android 上 View 层序 ≠ Canvas 内绘制顺序；若 `HelpSheet` 改为同 Canvas 绘制，绘制顺序与 `onTouchEvent` 命中顺序必须同源，否则"看得见点不到"。

### 4. 整行单一交互节点（asChild 的「行为附着于唯一子元素」）
- **借什么**：行为、aria、事件挂在唯一一个节点上，不额外套层；单一子元素避免嵌套交互。
- **怎么落到自绘设置页**：每一行只暴露 1 个可聚焦节点（行 root 即 trigger），开关 / 分段的 `checked`、`stateDescription` 都挂在行节点上；内部子区（开关滑块、分段 pill）只做命中分区，不各自 `AccessibilityNodeInfo`，除非需要独立操作。
- **风险**：Canvas 无 DOM 结构，若行与内控件都声明可点击会双焦点 / 双触发；需在 `onTouchEvent` 定命中优先级（内控件优先，回落整行），并让 `performClick` 与无障碍 `ACTION_CLICK` 汇到同一入口。

### 5. APG 键盘表与模式表 → Android 无障碍动作镜像
- **借什么**：每个组件声明自己遵循的 APG 模式（Switch = 开关、Slider = 滑块、Segment = Radio、Dialog = modal dialog、Tabs = Tabs），并列出按键 → 行为表。
- **怎么落到自绘设置页**：用一张 `(Part → 模式 + 动作表)` 常量映射：Switch ↔ Space/Enter → `ACTION_CLICK`；Slider ↔ 方向键 / Home / End / PageUp / PageDown（步进 + largeStep）→ `ACTION_SET_PROGRESS` / `ACTION_SCROLL_*`；Segment ↔ 方向键即选中（Radio 模式）；Dialog / HelpSheet ↔ 返回键 = Esc、关闭后焦点回到帮助按钮（对应 `setFinalFocus`）；Tabs 可选：诊断头 / 手势键位图作为两个 tab。
- **风险**：Android 用 `AccessibilityNodeInfo.AccessibilityAction` 与 `stateDescription`，不能照抄 ARIA 字面；PageUp / PageDown、Shift+Arrow 在纯触屏上价值低，别为它增加代码路径。

### 6. Field 槽位（label + helperText + errorText + 上下文）→ 行的「标题 / 说明 / 状态」三元组
- **借什么**：Field = Root{Label, Control, HelperText, ErrorText} + `invalid / disabled / required / readOnly` 上下文；ErrorText 只在 invalid 时出现；角色固定而不是每行自创。
- **怎么落到自绘设置页**：所有行统一为「标题 + 说明 + 可选状态 / 错误文本」三段，由一份 `RowModel` 描述；`invalid / disabled` 是状态位，驱动描边色与无障碍（error / stateDescription），而非各行自行判断；正好是现有 `StaticLayout` 文本块的输入模型。
- **风险**：411dp 下三段 + 开关 / 分段横排易挤，需保留现有"窄屏 / 大字号自动折两行"规则，并给说明文本设行数上限。

### 7. Toast 契约（type / duration / 页面不可见暂停 / 运行时变量）→ Snackbar 的纯函数与生命周期
- **借什么**：Toast root 由运行时注入 `--x --y --scale --height --opacity --gap --z-index`；`data-type=info|success|warning|error`；`max=24` 排队；`pauseOnPageIdle` 页面不可见时暂停计时；动作 / 关闭是独立 part。
- **怎么落到自绘设置页**：Snackbar 的位移 / 透明度 / 高度写成 `p(t) = elapsed / duration` 的纯函数（现 `3200ms` 自动退场 + 240 / 180ms 位移）；补 `onWindowVisibilityChanged` 暂停计时（页面不可见不计入 3.2s）；type 枚举并入现有 success / warning / danger 三个令牌，不新增色。
- **风险**：Toast 的堆叠 / `--gap` / overlap 对单条 Snackbar 是过度设计；多个提示连续触发时若不排队，会互相覆盖或闪跳。

### 8. 状态机可移植性（machine 六件套 + connect 纯映射）→ Java 交互状态机
- **借什么**：machine（props / context / states / 事件表 / guards / actions + effects）与 view 适配层（connect：state → part 属性）分离；machine 不依赖框架。
- **怎么落到自绘设置页**：把帮助面板拖拽（closed / opening / open / closing / dragging / settling）、分段滑块、开关写成纯 Java 状态机：enum state + `send(Event)`、无对象分配、可列表驱动的转发表；单测只测状态 × 事件表（并入现有 58 项）；connect 层产出 Part / State / 无障碍属性 / 动画目标值。
- **风险**：Zag 的复杂度来自 Web 细节（focus trap、inert、dismissable、typeahead、表单桥）；照搬全量会过度设计——只取"显式状态 + 显式事件 + 退场挂起"三件，`effects` 在 Java 里映射为 `postDelayed` / `ValueAnimator` / `invalidate` 即可。
