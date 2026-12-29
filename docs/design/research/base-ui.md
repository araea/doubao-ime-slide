# Base UI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Base UI（npm 包 `@base-ui/react`；旧名 `@base-ui-components/react`、`@base_ui/react`） |
| 维护方 | MUI（Material UI 团队）联合 Radix、Floating UI 核心成员；MIT；官网称 7 人全职团队 |
| 官方地址 | https://base-ui.com · https://github.com/mui/base-ui · https://www.npmjs.com/package/@base-ui/react |
| 研究日期 | 2026-12-28 |
| 研究版本 | `@base-ui/react@1.10.0`（2026-12-18 发布，npm `latest`） |
| 证据等级 | **A** 官方源：base-ui.com 文档原文（含 `*.md` 页面与 `llms.txt`）、npm registry、包 tarball 实测；**B** 二手：InfoQ、GitHub 页面快照；**C** 本档案推断。正文以 `[A]` `[B]` `[C]` 标注 |

## 1. 身份与定位

- 一句话：「Unstyled UI components for building accessible user interfaces」，出自 Radix、Floating UI、Material UI 作者之手；官网自述定位是「不施加视觉意见（without imposing visual opinions）」的 React 行为层组件库 [A]。
- 团队（官网首页署名）[A]：Colm Tuite（Director of Design Engineering）、Marija Najdova（Director of Engineering）、Flavien Delangle、James Nelson、Jenna Smith、Michał Dudak（Engineer）、Aarón García（Design Engineer），Vlad Moroz（Contributor）。FAQ 原话：7 名开发者/设计师/管理者全职投入。
- 版本时间线 [A，npm registry 实测]：

| 日期 | 事件 |
| :--- | :--- |
| 2024-04-15 | `@base_ui/react` 1.0.0-alpha.0（alpha.0–alpha.3） |
| 2024-12-17 | 更名 `@base-ui-components/react`，从 alpha.4 续起；2025-05-29 beta.0；2025-12-04 rc.0 |
| 2025-12-11 | `@base-ui/react` **1.0.0** 发布（同日 rc.1/rc.2；1.0.0 唯一 breaking 是包名重命名） |
| 2026-01-15 → 2026-12-18 | 1.1.0 → 1.10.0：12 个稳定版，仅 1 个 patch（1.4.1），间隔 4–8 周 |
| 2026 年内 | Drawer 1.2 preview → 1.3 稳定；OTP Field 1.4 preview → 1.6 稳定；1.10 新增 Listbox、Password Field、Select 过滤（均 preview） |

- 规模：v1.0 时 35 个组件 [B，InfoQ]；2026-12 文档共 **39 个组件 + 4 个 utility** [A，`llms.txt`]；GitHub 约 11.8k stars、710 forks、5,351 commits [B，2026-12-28 页面快照]。
- 仅支持 React（FAQ：「not designed to be used without React」），React 17+ [A]；支持 Baseline Widely Available 浏览器（特性至少跨主流浏览器 30 个月）[A]。**对 Android/Java 无可直接复用代码，可迁移的是契约、命名与状态模型。**
- 与邻近体系对比：

| 维度 | Base UI | Radix Primitives | React Aria |
| :--- | :--- | :--- | :--- |
| API 形态 | 复合组件 parts（Dot notation）＋ `data-*` 属性＋ `render` prop | 同型；官网 FAQ 称「刻意贴近 Radix UI 以便迁移」[A] | hooks / 组件，ARIA 与国际化原语更细（背景知识 [C]） |
| 差异化能力 | Combobox/Autocomplete、输入拖动（input scrubbing）、嵌套 dialog、hover 触发菜单、detached triggers | 基础原语齐全 | 日期/数字/拖放/多语言覆盖最广（[C]） |
| 维护叙事 | 7 人全职、MUI 背书，称将成 MUI 后续产品技术基础 [A/B] | InfoQ 称其被收购后存在不确定性 [B] | 维护者称其 API 与 Base UI 差异大、context provider 多，难混用 [B] |
| 定位引擎 | 直接依赖 `@floating-ui/react-dom`、`@floating-ui/utils` [A，npm] | Floating UI 生态 | 自有 overlay |

## 2. 设计哲学与核心理念

1. **Headless / unstyled**：不打包 CSS、不规定样式方案（「don't bundle CSS, and don't prescribe a styling solution」），兼容 Tailwind、CSS Modules、纯 CSS、CSS-in-JS [A]。
2. **Accessibility 第一优先级**：遵循 WAI-ARIA Authoring Practices，声明符合 WCAG 2.2 中与组件行为相关的全部 Success Criteria，并称多数地方超出 [A]。
3. **Composable**：anatomy 的每个 part 独立导出、可增删、可任意包裹；`render` prop 可把任一 part 换成自己的组件或标签 [A]。
4. **Controlled / uncontrolled 对称**：`defaultX` / `X` / `onXChange` 三件套；变更事件带第二参 `eventDetails`（`reason`、`event`、`cancel()`、`allowPropagation()`、`isCanceled`、`preventUnmountOnClose()`），可取消、可判定原因 [A]。
5. **State as data（状态即属性）**：状态不通过主题对象或内部类名暴露，而是 `data-*` 属性、`className(state)`/`style(state)` 函数与 CSS 变量 [A]。
6. **长期主义**：官网称「built to last… future-proof foundation」，FAQ 明确不提供企业 SLA、但有设计伙伴专属渠道 [A]。目标顺序：accessibility、performance、developer experience [A]。

## 3. 度量体系（无样式库如何交还度量）

无内置 spacing/type scale/尺寸 token [A，全文档无此类 API]。它交还度量的方式是 **零默认尺寸 + 运行时几何量用 CSS 变量输出 + demo 作为惯例参考** [C]。官网 demo（Tailwind 与 CSS Modules 两套等价数值）的惯例：

| 组件（demo） | 控件尺寸 | 内边距 / 间距 | 其他 |
| :--- | :--- | :--- | :--- |
| Button / Trigger（Dialog、Menu、Select） | 高 32px（`h-8`） | `px-3` 12px、`gap-2` 8px | 文字 14px/16px，过渡 150ms |
| Switch | 36×20px，1px 边，2px 内衬 | Thumb 14px，选中位移 16px | 过渡 150ms |
| Dialog.Popup | 宽 384px，`max-w: calc(100% - 3rem)` | `p-4` 16px、`gap-4` 16px | 标题 16px bold；遮罩黑 20%（暗色 50%）；过渡 100ms、scale 0.98 |
| Popover | `sideOffset` 8px，`max-w` 500px | `p-3` 12px、`gap-1` 4px | Arrow 12×6px；Close 28×28px（`top/right` 8px）；100ms |
| Menu.Item | — | `py-2` 8px、`pl-4` 16px、`pr-8` 32px | 14px/16px |
| Select.Trigger / Item | Trigger `min-w` 144px | Trigger `pl-2`/`pr-1`；Item `py-1.5`、`pl-2.5`、`pr-4` | Item 网格 `1rem 1fr`、`gap-2` |
| Tabs | Tab 高 33px（`2rem+1px`） | `px-2` 8px，List `gap-1` 4px，Panel `p-4` | Panel `min-h` 128px；Indicator 过渡 `translate,width` 150ms |
| Slider | Control `w-56` 224px、`py-3` 12px | Track 4px 高，Thumb 16px | 触控热区靠 Control 的 py 扩展 |
| Number Field | Group 高 32px，Input `w-[7ch]` | `px-2` 8px | `tabular-nums`；`any-pointer-coarse:text-base`（粗指针放大到 16px） |
| Radio | 框 16px，内点 8px | `gap-2` 8px | 标签 14px |
| Toast | 视口宽 `100vw-2rem`；`sm` 360px | 边距 16px（`sm` 32px）；堆叠 `--gap/--peek` 0.75rem | 每层 scale 递减 0.1；内容过渡 250ms |
| 焦点环（全局 demo） | — | — | `outline: 2px`，offset `2px` 或 `-1px`（内描） |

**CSS 变量契约**（API 引用中以 `<Component><Part>CssVariables` TS 命名空间导出，CSS-in-JS 可直接 import 常量）[A]：

| 来源 part | 变量 | 用途 |
| :--- | :--- | :--- |
| Popover / Select / Tooltip / Toast、Drawer 的 Positioner | `--available-width/height`、`--anchor-width/height`、`--transform-origin`、`--positioner-width/height` | 弹出层最大高度、最小宽度对齐锚点、缩放原点 |
| Popup / Viewport（Popover、Dialog） | `--popup-width/height`、`--nested-dialogs` | 内容高度过渡、嵌套层数 |
| Tabs.Indicator | `--active-tab-left/right/top/bottom/width/height` | 指示条绝对定位与滑动 |
| Accordion.Panel / Collapsible.Panel | `--accordion-panel-height/width`、`--collapsible-panel-height/width` | 折叠高度动画 |
| Toast.Root / Viewport | `--toast-index`、`--toast-offset-y`、`--toast-height`、`--toast-swipe-movement-x/y`、`--toast-frontmost-height` | 堆叠、展开偏移、滑出 |
| Drawer.Popup / Backdrop / Viewport | `--drawer-height`、`--drawer-frontmost-height`、`--drawer-swipe-movement-x/y`、`--drawer-snap-point-offset`、`--drawer-swipe-strength`、`--drawer-swipe-progress`、`--drawer-keyboard-inset` | 手势进度、snap 点、软键盘避让 |

要点：变量名稳定、语义是「运行时测得的几何事实」，不是设计 token [A/C]。

## 4. 色彩与表面

- **零默认色**：不附带任何色板、圆角、阴影；demo 用纯单色（`oklch(14.5% 0 0)` 与 white）加 `@media (prefers-color-scheme: dark)` 反相，辅以硬阴影 `0.25rem 0.25rem 0`、12% 黑（亮色有、暗色无）——这是 demo 自己的参考审美，不是库规范 [A]。
- **表面由 slot（anatomy）决定**：`Portal`（挂到 body）→ `Backdrop`（遮罩）→ `Viewport`（定位/内容切换/滚动）→ `Positioner`（锚点坐标与碰撞）→ `Popup`（可见表面）→ `Arrow` / `Title` / `Description` / `Close`；每层独立接受 `className`/`style`，职责边界清晰 [A]。`Drawer` 另有 `IndentBackground`/`Indent`（背景缩进）、`SwipeArea`（边缘滑入热区）[A]。
- **状态驱动的样式模型**：样式钩子四件套 = CSS 类、data 属性、CSS 变量、`style` 对象；`className`/`style` 都可传 `(state) => …` 函数 [A]。demo 里 Tailwind v4 直接写 `data-checked:bg-…`、`data-highlighted:…`、`data-starting-style:scale-95`、`data-ending-style:opacity-0`、`data-pressed:`、`data-popup-open:`、`focus-visible:` [A]。
- **状态集合**：控件级 `data-checked/unchecked/indeterminate`、`data-pressed`、`data-popup-open`、`data-active`、`data-selected/highlighted`、`data-open/closed`、`data-starting-style/ending-style`、`data-instant`、`data-side/align`、`data-disabled/readonly`、`data-dragging`、`data-swiping`、`data-expanded/behind/limited`、`data-placeholder`、`data-nested/nested-dialog-open` [A]。
- **Field 状态透传**：包在 `Field.Root` 内时，Switch 的 Root 与 Thumb 同时获得 `data-valid/invalid/dirty/touched/filled/focused` 等共 11 个 data 属性；Radio、Slider、NumberField、Checkbox 同构 [A]。
- **对比度是使用方责任**；文档建议参考 APCA [A]。

## 5. 排版体系

- **零默认排版**：demo 仅设 `font-family: inherit`、正文字号 14px、Title 16px bold、Description 14px 次级灰（`neutral-600`/暗色 `neutral-400`）；数字输入 `tabular-nums` [A，demo]。
- **语义化标签约定**（默认渲染元素，可 `render` 替换）[A]：

| Part | 默认元素 | Part | 默认元素 |
| :--- | :--- | :--- | :--- |
| Dialog/Popover/Toast `.Title` | `<h2>` | `.Description` | `<p>` |
| Accordion.Header | `<h3>`（可 `render={<h2/>}` 适配标题层级） | Trigger / Close / Action / Tab / Decrement | `<button>` |
| Switch.Root、RadioGroup | `<span>` + 旁置隐藏 `<input>` | Slider.Thumb | `<div>` + 内嵌 `<input type="range">` |
| Popup / Backdrop / Viewport / Positioner / List / Item / Panel | `<div>` | Tabs.Indicator、Select.Value、Switch.Thumb | `<span>` |

- 库提供「标签语义 + 可访问名关联（Field.Label / aria-labelledby）」，不提供字号级数、行高比例或中英混排规则 [C]。标题层级是结构问题（h2/h3），通过 `render` 解决而非样式覆盖 [A]。

## 6. 组件语法

- **组件清单（39）**：表单与输入 `Button, Input, Field, Fieldset, Form, Checkbox, Checkbox Group, Radio Group, Switch, Number Field, OTP Field, Password Field, Slider, Select, Combobox, Autocomplete, Listbox, Meter, Progress, Toggle, Toggle Group, Toolbar`；浮层 `Dialog, Alert Dialog, Drawer, Popover, Tooltip, Preview Card, Menu, Menubar, Context Menu, Navigation Menu`；披露与布局 `Accordion, Collapsible, Tabs, Scroll Area, Separator, Avatar`；反馈 `Toast` [A，`llms.txt`]。
- **Utility（4）**：`CSPProvider`（给内联 style/script 加 nonce，可禁用内联 style）、`DirectionProvider`（RTL）、`mergeProps`、`useRender` [A]。
- **导入方式**：单包 `@base-ui/react`，子路径 `@base-ui/react/<component>`，`exports` 逐组件映射，`sideEffects: false` [A，package.json]。
- **Anatomy 与状态机**（Popover 为例 [A]）：`Root`（状态源 `open/onOpenChange`，`modal` 默认 false）→ `Trigger`（`data-popup-open`、`data-pressed`、`data-disabled`）→ `Portal`（`keepMounted` 决定关闭后是否留在 DOM）→ `Backdrop`（`data-open/closed`、`starting/ending-style`）→ `Positioner`（Floating UI：`--available-height`、`--anchor-width`、`data-side/align`）→ `Popup`（可见表面：`data-instant`、`--popup-width`）→ `Arrow` / `Title` / `Description` / `Close`。同一「Root→Trigger→Portal→Positioner→Popup」模式贯穿 Dialog、Select、Menu、Tooltip、Drawer（Toast 用 `Viewport` 承载堆叠，仅锚定 toast 用 `Positioner`）[A]。
- **Select 状态机**：value（`onValueChange`）与 highlight（`onItemHighlighted`、`highlightItemOnHover` 默认 true）分离；Item 带 `data-selected`/`data-highlighted`/`data-disabled`；`alignItemWithTrigger` 默认 true（弹出层覆盖触发器、所选行文字与触发器文字对齐；**触摸打开时禁用**、垂直空间不足回退，此时 `data-side="none"`，`side/align` 被忽略）；`modal` 默认 true，触摸设备上弹层未近满宽时仍允许页面滚动（贴合原生 iOS）；支持 `multiple`、`items`、`ItemIndicator` [A]。
- **Switch**：Root 默认渲染 `<span>` 并旁置隐藏 `<input>` 以支持 `<label>` 包裹；兄弟 label 场景改用 `nativeButton render={<button/>}`；`onCheckedChange(checked, eventDetails)` [A]。
- **Number Field**：`ScrubArea` + `ScrubAreaCursor`（指针横向拖动改值，`data-scrubbing`）；`step` 默认 1、`smallStep` 0.1（Alt）、`largeStep` 10（Shift）、`snapOnStep`、`allowWheelScrub`、`format`/`locale` [A]。
- **Slider**：`step` 1、`largeStep` 10（PageUp/Down、Shift+方向）、`minStepsBetweenValues`、`thumbCollisionBehavior: 'swap' | 'none'`、`thumbAlignment`；Root 及所有 part 带 `data-dragging` [A]。
- **Toast**：命令式 `createToastManager()` / `useToastManager()` → `add / update / close / promise`；`add` 选项 `id`（同 id 原地更新并重置计时）、`title`、`description`、`type`、`timeout`（默认 **5000ms**，0 为不自动关）、`priority: 'low' | 'high'`、`actionProps`；Provider `limit` 默认 **3**（超出时最旧的被标记 `data-limited`）；`promise({ loading, success, error })` 做 loading→结果原地切换 [A]。
- **Drawer**：定位为「Dialog 的超集」——手势关闭（`swipeDirection`）、snap points、indent 背景；`onOpenChange` 的 reason 增加 `swipe`、`close-watcher`；子元素加 `data-base-ui-swipe-ignore`（或 `x`/`y`）可豁免滑动关闭；v1.6 新增 `VirtualKeyboardProvider` 处理软键盘焦点与滚动，v1.9 专门修了 **120Hz 输入**下的滑动释放速度 [A]。
- **Tabs**：Root 管 `value/defaultValue/onValueChange`；Tab 带 `data-active`；List、Tab、Panel、Indicator 带 `data-activation-direction`（`left|right|up|down`）与 `data-orientation`；Panel `keepMounted` 默认 false；`Tabs.List` 的 `activateOnFocus` 默认 false、`loopFocus` 默认 true [A]。
- **`render` prop 合并规则**：`className` 拼接（render 元素在前）；`style` 合并（render 元素的值赢）；事件都执行（render 元素先，`event.preventDefaultBaseUIHandler()` 可终止后续）；ref 全部保留；`id`/`title` 等 render 元素赢；`disabled` 等组件 props 各自读取、互不覆盖；支持函数形式 `(props, state) => element`；`useRender` 让自定义组件复刻同一契约 [A]。
- **Detached triggers**：`Dialog.createHandle()` 生成 handle 传给 Root 与任意外部 Trigger，`handle.openWithPayload(payload)` 命令式打开；同一 popup 可挂多个触发点 [A]。

## 7. 动效规律

库不提供时长、缓动、spring token；只暴露「阶段」与「几何量」[A]。

| 目的 | 机制 | 使用方式 |
| :--- | :--- | :--- |
| 进出场过渡（官方推荐） | `data-starting-style`（从态）+ `data-ending-style`（到态）+ CSS `transition` | 文档原话：transition 可在中途平滑取消（若打开未完就关闭，会平滑倒回而非跳变） |
| 关键帧动画 | `data-open` / `data-closed` + `@keyframes` | 用于不回退的循环/一次性动画 |
| JS 动画库（Motion 等） | `open` 立即变 false，但 popup 留在 closing phase 直到动画结束再卸载（或 `keepMounted` 隐藏）并触发 `onOpenChangeComplete(false)` | CSS animation 总能被检测；Motion 动画须含 `opacity`；否则用 `eventDetails.preventUnmountOnClose()` + `actionsRef.current.unmount()` 手动收尾 |
| 跳过动画 | `data-instant`（`click` 或 `dismiss`） | 如 Select 对齐触发器弹出时不等动画 |
| 布局/尺寸过渡 | `--accordion-panel-height`、`--collapsible-panel-height`、`--popup-width/height`、`--transform-origin` | 高度/宽度/缩放原点由库测量，CSS 直接消费 |
| Swipe 跟手 | `--toast-swipe-movement-x/y`、`--drawer-swipe-progress`、`data-swiping`、`data-swipe-direction` | 手势过程实时写变量，松手后 `data-ending-style` 做飞出 |

- Demo 时长惯例：Dialog 100ms（scale 0.98 + opacity）、Popover 100ms、Menu Popup 150ms、Switch 150ms、Tabs Indicator 150ms `ease-in-out`、Toast 内容 250ms——集中在 **100–250ms** [A，demo]。
- 未内置 `prefers-reduced-motion` 处理，文档也未提；需使用方在自己的 CSS 里降级 [C，推断：官方文档无此 API]。对「减少动态效果」体系而言，这是明确的使用方责任。

## 8. 信息密度与信息架构

- 无布局组件（无 Stack/Box/Grid/Container），只有语义原语 `Fieldset/Field/Form/Toolbar/Separator` [A]；页面 IA、分组、密度完全由使用方决定 [C]。
- 「设置表单」的官方路径：`Field.Root`（Label / Control / Description / Error / Validity，自动关联并透传状态）+ `Switch / Radio Group / Select / Slider / Number Field`；`Form` 整合校验错误 [A]。→ 信息架构 = 行为原语 + 你的布局；库只保证「字段语义正确」[C]。
- Demo 密度偏桌面 Web：控件 32px、图标按钮 28px、正文 14px、行内边距 6–8px、过渡 100–150ms [A]；相对移动端 48dp 触控目标明显更紧，只有 NumberField 的 `any-pointer-coarse:text-base` 一处粗指针适配 [A] → 直接照搬会触控偏小 [C]。
- 反馈层层级被内置成默认 IA：Toast 的 `limit=3`、`id` 原地更新、`priority`、`promise` 三态；Drawer 的 snap points 与手势关闭；Tabs 的 `data-activation-direction` —— 即「次要内容折叠 / 滑出 / 原地更新而非堆叠」是库级默认选项 [A/C]。

## 9. 可访问性

- **键盘**：方向键、字母数字键、Home/End、Enter、Esc 原生支持（APG patterns）[A]；Tabs `activateOnFocus=false` 时方向键只移焦点、Enter/Space 激活；`loopFocus` 默认 true。
- **焦点管理**：自动处理打开后聚焦、关闭后归还 trigger；`initialFocus` / `finalFocus` 可为 boolean、ref 或函数（函数参数是交互类型 `mouse | touch | pen | keyboard`）；Dialog `modal` 三档 `true | 'trap-focus' | false`——`'trap-focus'` 只锁焦点、不锁页面滚动、不禁止外部指针；`modal` 为 true 或 `'trap-focus'` 时文档要求 Popup 内放 `<Dialog.Close>`，方便触屏读屏器退出 [A]。
- **状态与事件语义**：Dialog 关闭 reason 枚举 `trigger-press / outside-press / escape-key / close-press / focus-out / imperative-action / none`；Esc 默认阻止传播以免父浮层同时关闭，可 `eventDetails.allowPropagation()` 放行 [A]。
- **表单与读屏**：隐藏原生 `<input>` 参与表单提交（Switch、RadioGroup 默认值 `"on"`，v1.0 rc 起未选中不再提交 `"off"`，除非设 `uncheckedValue`）；Field 自动关联 label/description/error；Toast 支持 F6 跳入 viewport，`priority: low → polite`、`high → urgent`，toast 内交互元素自动禁止滑动关闭 [A]。
- **使用方责任**（文档明示）：焦点可见样式（参考 WCAG 2.2 focus appearance）、颜色对比度、可访问名（`<label>`/`aria-label`/Field）、modal 时提供 Close [A]。
- **与 React Aria 对比**：同以 APG 为基线；Base UI 把国际化格式化做进组件 props（`locale`、`format`，基于 `Intl`），React Aria 以 hooks 形态给出更细的 ARIA 原语；InfoQ 引述 Base UI 维护者称 React Aria API 差异大、provider 多，不适合混用 [B]。合规目标一致，差别在 API 形态而非合规程度 [C]。

## 10. 反模式（headless 使用中的常见错误）

| 反模式 | 后果 | 正确做法 |
| :--- | :--- | :--- |
| 不写 `:focus-visible` 样式 | 键盘用户看不见焦点，违反 WCAG 2.4.7 / 2.4.11 | 自己写 `outline`（demo 统一 2px）与 offset |
| 用 CSS animation 做可打断的进/出场 | 打开中途关闭会跳变 | `data-starting-style`/`data-ending-style` + `transition` |
| 退场动画不含 opacity 又未手动收尾 | 库检测不到动画结束，closing phase 卡住或提前卸载 | `preventUnmountOnClose()` + `actionsRef.current.unmount()` |
| 受控时忽略关闭请求（既不更新 state 也不 `cancel()`） | 请求悬挂，之后的关闭仍被报告（文档明确） | 调 `eventDetails.cancel()` |
| 在 `render` 元素上写 `disabled` 期望覆盖 part | 不生效（组件 props 各自读取） | 写在 part 本身上；注意 `id`/`title` 反而是 render 元素赢 |
| 忘了在应用根节点建堆叠上下文 | Portal 弹层 z-index 失控（quick-start 要求 `.root { isolation: isolate }`） | 建堆叠上下文；iOS 26 Safari 还需 `body{position:relative}` 与 absolute backdrop |
| 表单控件无可访问名 | 读屏不可用（Usage guidelines 硬要求） | `<label>` 包裹或 `Field.Label` |
| modal Dialog 不放 Close | 触屏读屏器无法退出 | Popup 内放 `<Dialog.Close>` |
| 依赖内部类名/DOM 结构或 CSS 覆盖状态 | 小版本升级即碎（1.x 月度节奏） | 只用公开的 `data-*` 与 CSS 变量（均有 TS 命名空间导出） |
| 不知 `alignItemWithTrigger` 默认值又传 `side`/`align` | 被忽略 | 显式设 `false` |
| 设 `highlightItemOnHover={false}` 后又指望 `:hover` 生效 | 高亮职责不清 | 明确「键盘高亮走 `data-highlighted`、指针走 `:hover`」再关闭 |

## 11. 工程代价

| 指标（`@base-ui/react@1.10.0`） | 数值 | 来源 |
| :--- | :--- | :--- |
| tarball / 解包 | 2.05 MB（2,051,509 B）/ 11.1 MB（11,113,056 B，npm 元数据） | 实测 [A] |
| 文件形态 | 每模块 4 份：`.js`(CJS) / `.mjs`(ESM) / `.d.ts` / `.d.mts`；共 912 个 `.mjs`、913 个 `.ts` | 实测 [A] |
| 单组件 ESM 源（未压缩） | switch 11.9 KB、dialog 33.3 KB、tabs 40.2 KB、popover 42.8 KB、toast 67.8 KB、number-field 75.7 KB、select 141.5 KB | 实测 [A] |
| 共享代码 | `utils` 350 KB + `internals` 182 KB（.mjs 原始字节，按需引用） | 实测 [A] |
| 运行时依赖 | `@floating-ui/react-dom`、`@floating-ui/utils`、`use-sync-external-store`、`@base-ui/utils`、`@babel/runtime` | npm [A] |
| peer | `react`/`react-dom` `^17 \|\| ^18 \|\| ^19`；`date-fns`、`@date-fns/tz`、`@types/react` 可选 | package.json [A] |
| tree-shaking | `sideEffects: false` + 逐组件 `exports` 子路径；官方称「只打进用到的组件」 | [A]，实际收益取决于 bundler [C] |

- **CSS 方案自由度**：官方同时维护 Tailwind v4、CSS Modules、CSS-in-JS 三套 demo；CSS-in-JS 通过导出 `MenuPositionerCssVariables`、`MenuItemDataAttributes` 等常量避免手写字符串 [A]。不输出主题文件、不绑定 token 命名 [C]。
- **环境成本**：Next.js App Router 需 `'use client'`（rc.0 修过缺失指令）；v1.1 新增 `CSPProvider` 支持 nonce；Baseline ≥30 个月，老 WebView 需自行评估 [A/C]。
- **演进稳定性**：alpha/beta 期改动密集（beta.0 把 `OpenChangeReason` 的 `hover/click/focus` 改为 `trigger-hover/trigger-press/trigger-focus`，Checkbox Group 提交语义 breaking）[A]；1.0.0 唯一 breaking 是包名；1.x 仍有个别 breaking（1.3 Drawer 去掉 preview 标记、1.5 `sanitizeValue` → `normalizeValue`）[A]；修复以 minor 发布、几乎不打 patch [A] → 升 minor 需读 release notes；新组件先 preview（Drawer 1.2→1.3、OTP Field 1.4→1.6、Listbox/Password Field/Select 过滤在 1.10 仍是 preview），可等转正再采用 [C]。

## 12. 审美取向

- 官方立场是「无审美主张」：不打包 CSS、不施加视觉意见、demo 采用中性的单色参考件 [A]。这本身是一种审美姿态——**把「品味」从库转移到使用方** [C]。
- Demo 的视觉签名：纯黑白 `oklch` 单色 + 1px 硬描边 + 直角（或 4–6px 微圆角）+ 亮色 4px 偏移硬阴影 + 2px 焦点环 + 100–150ms 过渡——偏瑞士式/印刷式中性，刻意不抢品牌 [A/C]。
- 它代表的趋势 [C]：
  1. **令牌下沉**：设计令牌不再是组件库的 API，退回到使用方 CSS 层；库的 API 只剩「状态语义 + 几何量」（`data-*` + CSS 变量）。
  2. **分层生态**：Base UI 自居 behavior layer，shadcn/ui（官网明确「uses Base UI as its unstyled foundation」）以及 Kumo（Cloudflare）、coss ui（cal.com）、Fragments、ReUI 等占据 style layer [A]。
  3. **审美重心从「长什么样」转向「状态怎么变」**：starting/ending-style、可打断 transition、`data-instant`、手势进度变量被提升为一等公民。
  4. 「无样式」不等于价值中立：demo 的克制单色风格被 shadcn 生态大量继承，实际成为 2025–2026 的「默认长相」之一 [C]。

## 13. 对「下滑快捷键」设置页的可借鉴清单

1. **状态即数据：把 `data-*` 表改写成自绘 View 的状态枚举与优先级表**
   - 借什么：Base UI 的状态词表（open/closed、checked/unchecked、pressed、highlighted、selected、active、disabled、dragging、expanded、starting-style/ending-style）与「状态由 Root 产生、向下透传到每个 part」的模型 [A]。
   - 怎么落：给 `ToggleRow`、`SegmentedRow`、`DiagnosticsCard`、`HelpSheet`、`SnackbarView` 各定一个 `@IntDef` 风格的状态常量（如 `ToggleRow`: `CHECKED|DISABLED|PRESSED|FOCUSED`），`onDraw` 只按状态查 token；把「状态 → 颜色/描边/位移」写成表放进 `docs/design.md`，与现有 `Palette` 令牌一一对应；`Field` 的 `data-invalid/dirty` 思路可用于诊断卡「异常/待刷新」态。
   - 风险：Java 没有 CSS 选择器，组合态（pressed+disabled+checked）会指数膨胀，必须规定正交状态上限与优先级，否则 `onDraw` 分支难测、易回归（现 `PaletteTest` 只锁颜色不锁状态组合）。

2. **两相动效模型：`starting-style / ending-style` + 可打断 + `onOpenChangeComplete`**
   - 借什么：进出场只描述「从态/到态」两个端点、transition 可中途取消并反向；关闭时逻辑 `open` 立即为 false，视觉留在 closing 阶段直到动画结束再清理并回调 [A]。
   - 怎么落：`HelpSheet`（现 340ms 进 / 240ms 退）、`SnackbarView`、`DiagnosticsCard` 展开（现 260ms）改为单一 `progress ∈ [0,1]` 驱动：`open=true` 逻辑立即翻转，`ValueAnimator` 从当前 progress 反向衔接；`areAnimatorsEnabled()==false` 时 progress 直接置 0 或 1；「动画结束后再释放 View / 再弹下一条 Snackbar」用 `onAnimationEnd` 对位 `onOpenChangeComplete(false)`。`HelpSheet` 下拉关闭期间松手回弹，正是「中途取消」场景。
   - 风险：现有「进 340 / 退 240」是两套时长，统一成单 progress 会改变手感，需要重新调曲线（现用 `PathInterpolator(0.2,0,0,1)` 与 `(0.16,1,0.3,1)`）；自绘 View 需自己处理 Animator 取消与重复 `start()` 的竞态，测试面变大。

3. **几何量输出：把「量测结果」当一等输出（CSS 变量契约的 Java 版）**
   - 借什么：`--available-height`、`--anchor-width`、`--active-tab-left/width`、`--accordion-panel-height`、`--drawer-swipe-progress`、`data-activation-direction`——库测几何、外观层消费，不改结构 [A]。
   - 怎么落：`HelpSheet` 输出 `sheetH`（≤86% 屏高）、`dragProgress`、`y`，绘制与命中都读同一组字段；`SegmentedRow` 用 `segLeft/segWidth`（选中段真实矩形）+ 方向感知（从右往左选与从左往右选用不同缓动/起始偏移，对位 `data-activation-direction`）驱动滑块，滑块不参与重排；`KeyboardCardView` 把 26 键矩形缓存为字段供演示动画与命中复用；`onSizeChanged` 时才重算，`onDraw` 零测量、零分配。
   - 风险：CSS 变量由浏览器免费级联，Java 得自己管失效（字体缩放、宽屏 >560dp 居中、折叠换行都会改 `segLeft/segWidth`）；漏掉一处 `onSizeChanged` 重算就会出现「滑块停在旧位置」的 bug。

4. **Anatomy / slot 与 render 替换：自绘「固定 part」化**
   - 借什么：把复合控件拆成命名 part（`Scrim / Sheet / Handle / Body / Footer`、`Root / Trigger / Popup / Title / Description / Close`），每个 part 职责单一、可单独换绘制；`render` 的「默认元素可被替换」思想 [A]。
   - 怎么落：`HelpSheet` 按 part 写独立 `drawScrim/drawSheet/drawHandle/drawBody`，便于单独降级（遮罩不用模糊、只用 `#73000000`；圆角顶 20dp；正文 `StaticLayout` 缓存）；`PillButton` 的主/次差异用策略（枚举 + switch）表达而不是继承；`CardLayout` 提供 `drawContent(Canvas, Rect)` 插槽供各卡片复用圆角/描边/投影。
   - 风险：与「单遍、少 View、`onDraw` 零分配」红线冲突——不能在 `onDraw` 里创建 Part 列表或回调对象；part 必须是 View 的 `private final` 字段或纯方法，切换时靠态字段而非多态对象。

5. **Toast 语义：限流、原地更新、promise 三态、优先级**
   - 借什么：`limit=3`、`timeout` 默认 5000ms（0 不自动关）、同 `id` 更新并重置计时、`promise({loading,success,error})` 原地切换、`priority: low|high` 映射 polite/urgent [A]。
   - 怎么落：`SnackbarView` 改为最多 3 条队列，同 id 复用同一 View 并重置计时；「检查更新」用 promise 模式：先弹「正在检查…」→ 原地变「已是最新」或「发现新版本 vX」；纯确认类保持 3.2s，带操作/结果的用 5s；`low/high` 对应 `announceForAccessibility` 与 `TYPE_ANNOUNCEMENT`（紧急错误用后者）。
   - 风险：411dp 宽、偏好卡在下方时 3 条堆叠会遮住「外观」行；自绘 Canvas 无系统 Snackbar 的无障碍通道，需自己发 `AccessibilityEvent` 并保证读屏焦点不被抢走；原地更新引入计时器与状态机，要防 Activity 销毁后的回调泄漏（现版已有离屏停动画的约束可复用）。

6. **Modal 分档 + 关闭原因枚举 + 焦点归还**
   - 借什么：Dialog 的 `modal: true | 'trap-focus' | false`、`initialFocus`/`finalFocus`、reason 枚举（`escape-key / outside-press / close-press / swipe / trigger-press`）、「modal 必须提供 Close」规则 [A]。
   - 怎么落：`HelpSheet` 用 `'trap-focus'` 等价档：背景不可点、焦点锁在面板内，但返回键、遮罩点击、下拉、关闭按钮都走统一 `close(Reason)`，记录 `escape | scrim | drag | close-button | link`；打开时焦点落到面板标题（`initialFocus`），关闭后回到顶栏 40dp 帮助按钮（`finalFocus`）；对照 WCAG 2.2 AA：焦点指示 2px 且与背景 ≥3:1，触摸目标 ≥24dp（现 40dp 已满足），键盘焦点环在 `Palette` 里补一个 `focusRing` 令牌。
   - 风险：自绘 View 要自己实现 `ExploreByTouchHelper` 虚拟节点、焦点陷阱与返回键拦截，modal 越严格，Canvas 命中区与无障碍节点不同步的缺陷越容易被读屏用户暴露；`'trap-focus'` 下若面板内容过长，「Close」按钮必须常驻可见。

7. **行为层 / 外观层分离，以及「中性参考件」的自查价值**
   - 借什么：Base UI 把 behavior 与 style 彻底分层的工程观；以及对「无默认审美」的示范——单色、1px 描边、2px 焦点环、100–150ms 过渡 [A]。
   - 怎么落：新设计系统把「状态机 + 命中判定」抽成纯 Java 类（无 `android.*` 绘制依赖，可 JVM 单测，延续现有「纯判定热路径 ~3.2ns/手势」的做法），View 只负责把状态映射成 `Palette`/`Ui` 的 token；换皮只改 token 层与排版表；同时拿 Base UI demo 的中性度做自查：2.0 的赭石目前用于开关、选中键、主按钮、演示动画，检查是否每处都是「状态信号」而非装饰，减少一屏内的强调色面积。
   - 风险：现有 `ui/` 下 15 个类各司其职、各卡片自己量高自己绘制，抽接口会加一层间接调用，且必须保证 `onDraw` 里不因接口调用产生装箱/对象分配；过度抽象会推高类数与 APK 体积（现 105KB），建议只抽 2 个真正跨卡片复用的状态机（分段 + 帮助面板）。

## 14. 未核对与边界

- 未取：npm 周下载量（api.npmjs.org 限流）；React Aria 文档原文逐条核对；GitHub 星数/commit 为 2026-12-28 页面快照 [B]。
- InfoQ 转述的两点（「Radix 被收购后的不确定性」「Base UI 将成为 MUI 产品技术基础」）未在 base-ui.com 原文核对 [B]；demo 尺寸是示例选择而非库规范 [A，解读为 C]。

---

主要来源：base-ui.com（`/react/overview/about`、`/accessibility`、`/quick-start`、`/releases/*`、`/handbook/styling|animation|composition|customization`、`/react/components/*`、`/llms.txt`、首页 FAQ）；`registry.npmjs.org/@base-ui/react` 与 `@base-ui-components/react`；tarball `react-1.10.0.tgz`；github.com/mui/base-ui；InfoQ《MUI Releases Base UI 1 with 35 Accessible Components》(2026-02)。
