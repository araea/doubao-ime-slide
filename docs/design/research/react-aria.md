# React Aria 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | React Aria（hooks）+ React Aria Components（RAC，无样式组件）+ React Stately（状态）+ Internationalized；同仓的 React Spectrum v3 与 Spectrum 2 是其设计系统消费方 |
| 维护方 | Adobe Inc.（Apache-2.0）；仓库 `adobe/react-spectrum`，16,181 star / 1,718 fork / 414 contributors |
| 官方地址 | https://react-aria.adobe.com/ （旧址 react-spectrum.adobe.com/react-aria 301 至此）；https://github.com/adobe/react-spectrum |
| 研究日期 | 2026-12-28 |
| 证据等级 | A：官方文档原文（WebFetch/WebSearch）+ 官方仓库源码逐行核对 + npm 包体实测。标注：【源】官方源码/文档原文；【实测】本次 npm/GitHub/包体测量；【推】研究者推断 |

> 一句话：React Aria 不是设计系统，而是「无障碍设计系统的底座」——把 WAI-ARIA 1.2 语义、跨输入模态交互与国际化做成无样式原语，审美与配色完全交给消费方。

## 1. 身份与定位

- **是什么**：Adobe 开源的「无样式、重行为」React 原语库。官网原话："Craft world-class accessible components with custom styles."、"Over 50 components with built-in behavior, adaptive interactions, top-tier accessibility, and internationalization out of the box"、"style-free out of the box"【源】。
- **四层分工**：React Stately（状态 hooks，无 DOM）→ React Aria（ARIA 语义 + 指针/键盘/读屏交互 hooks）→ React Aria Components（组合式组件，同一套 hooks 之上的语义 DOM）→ React Spectrum v3 / Spectrum 2（Spectrum 设计系统的实现；S2 用 RAC + 新 token + style macro）。
- **版本（npm，2026-12-02 同日发布）**：`react-aria` 3.54.0、`react-aria-components` 1.23.0、`react-stately` 3.52.0、`@react-spectrum/s2` 1.9.0、`@adobe/react-spectrum` 3.47.8【实测】。旧 `@react-aria/*` 子包已壳化：`@react-aria/interactions` 3.28.1 的 `src/index.ts` 只 re-export `react-aria/usePress` 等【源】。
- **里程碑**：react-aria 3.0.0（2020-10-01）→ RAC 1.0.0（2023-12-20）→ Spectrum 2 1.0.0（2025-12-16）【实测】。
- **活跃度**：月度发版（RAC 1.22.1 于 2026-10-09 → 1.23.0 于 2026-12-02）；仓库最近 push 2026-12-28；open issues 705；npm 累计版本 react-aria 1,365 / RAC 933（含 nightly）【实测】。
- **生态位**：与 Radix / Base UI 同属 headless，但纵深在交互质量（press / hover / focus 语义）、5 组读屏测试矩阵与 30+ 语言 i18n【推】。

## 2. 设计哲学与核心理念

1. **Accessibility by default**：按 WAI-ARIA 1.2 与 ARIA Authoring Practices 实现角色/属性、键盘与指针事件、焦点管理、读屏播报，并跨设备/浏览器/读屏实测【源】。
2. **Style-free / headless**：默认零样式，只暴露 parts、slots、render props 与状态 data 属性；样式后端（CSS、Tailwind、CSS-in-JS、乃至自绘 Canvas）由消费方决定【源】。
3. **Press 不是 Click**：把 mouse、touch、keyboard（Enter/Space）、读屏 virtual click 归一为 `pressstart / pressup / pressend / press`；hover 排除触摸；focus 与 focus-visible 分离【源】。
4. **两层同一实现**：RAC 组件建立在 hooks 上；复杂模式（Select、ComboBox、Table）用 Context 串联多个 parts，也可只用 hooks 自组 DOM【源】。
5. **质量三支柱**：Accessibility、Internationalization、Interactions（quality.mdx 原话）；库负责语义与行为，视觉设计（标签、对比度、命中尺寸、焦点环、动态偏好）明确划给使用方【源】。
6. **国际化内建**：翻译 30+ 语言、13 种日历系统、5 种数制、RTL 与方向键镜像【源】。

## 3. 度量体系

React Aria 不规定任何尺寸，只规定**交互的时间/状态度量**；尺寸与视觉度量在 Spectrum 2 侧。

| 交互度量（源码核对） | 值 | 行为 |
| :--- | :--- | :--- |
| `useLongPress` 阈值 | **500 ms**（`DEFAULT_THRESHOLD`，可传 `threshold`） | 触发时向目标派发 `pointercancel` 取消其它 usePress、一次性拦截 click、强制 focus、touch 下拦截 contextmenu |
| 长按后全局监听清理 | pointerup 后 100 ms | 避免误拦后续 contextmenu / click |
| pointerup 后合成 click 兜底 | 80 ms | iOS/Android 长按后不触发 click；注释要求 ≥32 ms（Safari 延迟） |
| 触摸后忽略模拟 mouse | 500 ms | `useHover` 防 sticky hover |
| iOS 文本选择恢复 | 300 ms | 按下时 `user-select:none`，抬起后再延迟恢复 |
| `usePress` 自身 | 无阈值 | 无 300ms 点击延迟、无长按、无拖动 slop；只按「是否仍在目标内 / 是否滚动 / 是否 pointercancel」判定取消与恢复 |

| Spectrum 2 度量（`@react-spectrum/s2` 源码） | 值 |
| :--- | :--- |
| 控件尺寸档 XS / S / M（默认）/ L / XL | 20 / 24 / **32** / 40 / 48 px |
| 触摸主设备 `@media not ((hover:hover) and (pointer:fine))` | `--s2-scale: 1.25`、基准字号 14→17；尺寸档等效 25 / 30 / **40** / 50 / 60 px |
| 表格行高 medium（compact / regular / spacious） | 32 / 40 / 48 px（large 档 40 / 50 / 60） |
| 焦点环（`focusRing()` 宏） | outline 2 px solid、outline-offset 2 px、色 `focus-indicator-color` |
| 圆角档 sm / default / lg / xl | 4 / 8 / 10 / 16 px |

【推】411dp 手机映射：S2 触摸 M=40px 正合项目「最小 40dp」；主操作 48dp ≈ S2 触摸 L（50px）；60px 可作大按钮上限。S2 的 1.25× 全局缩放可抄成「触摸密度系数」。

## 4. 色彩与表面

- **零默认配色**：RAC 不注入颜色/字体，只注入一条行为样式 `[data-react-aria-pressable]{touch-action: pan-x pan-y pinch-zoom}`【源】；对比度与焦点外观归使用方（quality.mdx 直链 WCAG 2.2 non-text contrast / focus appearance）。
- **状态即接口**：`data-pressed`（类 `:active`，但指针拖离目标即移除）、`data-hovered`（触摸设备不生效，防 sticky hover）、`data-focus-visible`（鼠标点击与程序化焦点不触发），另有 `data-focused / data-selected / data-disabled / data-invalid / data-entering / data-exiting` 等 40+ 状态【源】。
- **焦点可见性判定（`useFocusVisible` 全局单例）**：模态三态 `keyboard / pointer / virtual`；`isFocusVisible() = currentModality !== 'pointer'`。无修饰键的 keydown/keyup→keyboard；pointerdown/move/up→pointer；无可信前导事件的 focus（读屏、iOS 表单步进）→virtual；`el.focus()` 程序调用不改模态【源】。
- **文本输入特例**：只有 Tab / Esc 进入才显示焦点环；`within: true` 让容器在子孙聚焦时亮环；无法判定输入方式（如从别的标签页切回）时宁显不藏（FocusRing 文档原话 "we show the focus ring"）【源】。
- **forced-colors**：RAC 不处理；Spectrum 2 宏条件 `@media (forced-colors: active)`：焦点环色 `Highlight`、描边 `ButtonBorder`、hover `Highlight`、fill `ButtonText / ButtonFace`、禁用 `GrayText`，并 `forcedColorAdjust: none`【源】。
- **表面层级**：RAC 无；S2 语义表面 `base / layer-1 / layer-2 / pasteboard / elevated`（全部 `light-dark()`）；Popover 暴露 `--trigger-width` CSS 变量【源】。
- 【推】可借的是机制而非颜色：模态驱动焦点环；双层环（底色内环 + 强调色外环）比单 outline 稳；Android 高对比度模式下应把描边/焦点环换成系统前景色并加粗。

## 5. 排版体系

- **React Aria 无排版**；只有语义文本组件：`Label`（自动与控件关联，缺标签必须 `aria-label` / `aria-labelledby`）、`Heading`、`Text`、`Header`（Section 标题）、`FieldError`（错误文本进 `aria-describedby` 与校验播报）、`Keyboard`（按键名语义）。
- **S2 字阶**：15 级索引 `font-size-25…1500`（以 100 为 0，-3…+14 步）；UI 五档 `ui-xs / ui-sm / ui / ui-lg / ui-xl` = `font-size-50 / 75 / 100 / 200 / 300`；触摸设备基准 14→17px【源】。
- **S2 行高**：10–32px 字号区间从 1.3 线性插值到 1.15、取整到 2px；>32px 恒 1.15；body 恒 1.5【源】。
- **CJK 专门规则**：`:lang(ja, ko, zh, zh-Hant, zh-Hans, zh-CN, zh-SG)` 切更大行高 token（`line-height-200`、`body-cjk-line-height`、`heading-cjk-line-height`、`detail-cjk-line-height`）【源】。
- 【推】项目的 13.5sp 正文 +4.5dp 行距只覆盖了拉丁习惯；中英混排应像 S2 一样按字种切行高（CJK 约 1.5×），并以 `StaticLayout` 实测为准。

## 6. 组件语法

**Hooks（`react-aria` 3.54.0，按子路径导入）**
- 交互原语：`usePress`、`useLongPress`、`useHover`、`useMove`、`useFocus`、`useFocusWithin`、`useFocusVisible`、`useFocusRing`、`useFocusable`、`useKeyboard`、`useInteractOutside`、`useScrollWheel`、`useContextMenu`；配套 `Pressable`、`PressResponder`、`mergeProps`。
- 控件行为：`useButton`、`useSwitch`、`useToggleButton`、`useToggleButtonGroup`、`useCheckbox(Group)`、`useRadioGroup`、`useSlider`、`useTextField`、`useSearchField`、`useNumberField`、`useSelect`、`useComboBox`、`useAutocomplete`、`useListBox`、`useGridList`、`useMenu`、`useTable`、`useTree`、`useTabList`、`useToolbar`、`useTooltipTrigger`、`useDialog`、`useModalOverlay`、`usePopover`、`useOverlayTrigger`、`useToast`、`useTagGroup`、`useTokenField`、`useDisclosure`、`useLink`、`useField`、`useLabel`、`useSeparator`。
- 焦点/浮层底层：`FocusScope`、`FocusRing`、`useFocusManager`、`usePreventScroll`、`DismissButton`、`Overlay`、`useOverlay`、`useOverlayPosition`。
- 集合/虚拟化：`Collection`、`CollectionBuilder`、`useListData`、`useAsyncList`、`useTreeData`、`ListKeyboardDelegate`、`Virtualizer`、`ListLayout`、`GridLayout`、`WaterfallLayout`、`TableLayout`、`useVirtualizerState`。
- i18n/工具：`I18nProvider`、`useLocale`、`useCollator`、`useFilter`、`useDateFormatter`、`useNumberFormatter`、`useListFormatter`、`useLocalizedStringFormatter`、`useId`、`useObjectRef`、`VisuallyHidden`、`SSRProvider`。

**组件（`react-aria-components` 1.23.0）**
- 按钮与切换：`Button`、`ToggleButton`、`ToggleButtonGroup`、`Switch`、`Link`、`Pressable`、`Focusable`。
- 表单：`Form`、`TextField`、`TextArea`、`Input`、`SearchField`、`NumberField`、`Slider`、`Checkbox`、`CheckboxGroup`、`RadioGroup`、`Select`、`ComboBox`、`Autocomplete`、`Label`、`FieldError`、`Group`、`Keyboard`、`Text`、`Heading`、`Separator`。
- 集合与导航：`ListBox`、`GridList`、`Table`、`Tree`、`TagGroup`、`Menu`、`Toolbar`、`Tabs`、`Breadcrumbs`、`Disclosure`、`DisclosureGroup`、`NavigationTree`、`Meter`、`ProgressBar`、`ProgressList`、`Collection`、`CollectionBuilder`、`Virtualizer`。
- 浮层与反馈：`Dialog`、`Modal`、`Popover`、`Tooltip`、`Toast`、`Sheet`、`DropZone`、`PreviewTrigger`、`SharedElementTransition`、`Wizard`、`FileTrigger`。
- 日期与颜色：`Calendar`、`RangeCalendar`、`DateField`、`TimeField`、`DatePicker`、`DateRangePicker`、`ColorPicker`、`ColorArea`、`ColorSlider`、`ColorWheel`、`ColorField`、`ColorSwatch`、`ColorSwatchPicker`、`ColorThumb`。
- 顶层：`I18nProvider`、`SSRProvider`、`VisuallyHidden`、`SelectionIndicator`、`useDragAndDrop`、`useListData`、`useAsyncList`、`useTreeData`。

**状态与交互模型**
- 受控/非受控成对：`value/defaultValue/onChange`、`isSelected/defaultSelected`、`isOpen/defaultOpen/onOpenChange`、`selectedKey/defaultSelectedKey`；render props 直接给 `isPressed / isHovered / isFocusVisible / isSelected / isDisabled`（S2 的 `pressScale` 就靠 `isPressed`）【源】。
- `PressEvent`：`type`、`pointerType`（mouse / pen / touch / keyboard / virtual）、相对目标的 `x / y`、修饰键、`continuePropagation()`【源】。
- 组合：每个 RAC 组件渲染单个 DOM 元素；复杂组件拆 parts（`Select` = Button + SelectValue + Popover + ListBox + 隐藏的 `HiddenSelect`）【源】。
- Collection API：静态 children（`Item` / `Section` + `Header`）或动态 `items` + 渲染函数（`id` 为键）；`CollectionBuilder` 自定义集合；`Collection` 接口统一 `size / getItem / getKeys / getChildren / getFirstKey / getLastKey / getKeyAfter`；`useAsyncList` 管异步加载/排序/筛选；`Virtualizer` 只渲染可见项，键盘交给 `ListKeyboardDelegate`【源】。

## 7. 动效规律

- **React Aria 自身零动画**：只暴露状态与生命周期；过渡曲线、时长全由消费方决定。
- **Press 反馈边界**：`isPressed` 在按下瞬间为真（无延迟）；指针滑出目标→`pressend`（不触发 `onPress`）；滑回→再次 `pressstart`；`shouldCancelOnPointerExit` 默认 false（离开不永久取消）；滚动、`pointercancel`、`dragstart` 会取消按下【源】。
- **S2 的 press 动效**（`pressScale`）：按下时 `perspective(max(h, w/3, 24)px) translate3d(0, 0, -2px)` + `will-change: transform`——是 2px 景深「按进去」，不是缩小；释放由过渡回弹【源】。
- **Enter / Exit**：`data-entering` 是入场首帧（CSS 过渡下只挂一帧，过渡写在默认态）；`data-exiting` 是退场终态（过渡写在 exiting 态，库等动画结束再卸载）；Overlay 也可用 `isExiting` 配合 Motion variants；keyframe 动画不可中断，快速连开合会跳帧（文档明示）【源】。
- **文档示例时长**（非强制）：Popover 入场 300 ms、退场 150 ms、`scale(0.8)`；出场约为入场一半【源】。
- **减少动态效果**：库无内置处理；quality.mdx 要求作者 "respect motion preferences"（链 WCAG 2.1 animation-from-interactions），由消费方用 `prefers-reduced-motion` 降级【源】。
- 库内时间常量只有 500 / 100 / 80 / 300 / 500 ms 五个浏览器兼容补偿值（见 §3），**没有任何美学时长**。

## 8. 信息密度与信息架构

- **无预设**：RAC 不提供布局/间距/密度；只提供结构原语 `Collection / Section / Header`、`Tabs`、`Disclosure(Group)`、`Toolbar`、`Landmark`、`Breadcrumbs`、`Wizard`、`GridList / Table`。
- **唯一的密度主张在 Spectrum 2**：全局 `--s2-scale`（触摸 1.25×）+ 表格 `density: compact / regular / spacious`（medium 行高 32 / 40 / 48px）【源】。
- 【推】RAC 的「信息架构」= 语义分组 + 渐进披露：每个 Section 有 Header、每组表单有 Label/FieldError、长内容用 DisclosureGroup。映射到项目即「状态卡 → 键位图 → 偏好 → 诊断（折叠）→ 更多」已同构；不必改结构，只需补语义。

## 9. 可访问性（核心）

- **基线**：WAI-ARIA 1.2 + ARIA APG；quality.mdx 点名 WCAG 2.2 的 non-text contrast、target-size-enhanced（2.5.5，44px）、focus appearance、animation-from-interactions【源】。
- **官方读屏测试矩阵（5 组）**：VoiceOver macOS（Safari、Chrome）；JAWS Windows（Firefox、Chrome）；NVDA Windows（Firefox、Chrome）；VoiceOver iOS；TalkBack Android（Chrome）【源】。【推】Android 原生 View 只有 TalkBack 可参照，需自行补测 `AccessibilityNodeInfo` 的 role/state。
- **自动化**：官方承认 axe 类工具存在已知误报（仓库 wiki "Known-accessibility-false-positives"）；自测推荐 React Testing Library + `@react-aria/test-utils` 按 role 查询并模拟交互【源】。

| 组件族 | 键盘契约（源码 / APG 核对） |
| :--- | :--- |
| Button / ToggleButton | Enter 在 keydown 触发，Space 在 keyup 触发；`role=link` 或无 role 的 `<a>` 仅 Enter；忽略按住重复 keydown；按下后焦点留在目标上 |
| Switch / Checkbox / Radio | role=switch / checkbox / radio + aria-checked；Space 切换（usePress 同时接受 Enter）；Radio 组内方向键移动并选中 |
| Select / ComboBox | Enter / Space / ↓（或 ↑）打开；↑↓ 移动并自动滚动；Home / End；typeahead；Esc 关闭并还原焦点 |
| Menu | ↑↓ 移动、→ 展开子菜单、← 返回、Esc 关闭、首字母 typeahead |
| Tabs | 水平 ←→ / 垂直 ↑↓、Home / End；`keyboardActivation` 区分 automatic 与 manual |
| Slider | ←→ 单步、PageUp / PageDown 大步、Home / End 到端点；方向键 delta 由 useMove 提供 |
| Dialog / Modal | FocusScope `contain` 圈禁 Tab 循环、Esc 关闭、关闭后还原焦点；`aria-modal` + 背景 aria-hidden（旧浏览器用 aria-modal-polyfill） |
| Calendar | 方向键按日、PageUp / PageDown 按月（加 Shift 按年）、Home / End 到周首尾、Enter / Space 选择 |
| 集合（ListBox / GridList / Table / Tree） | 方向键按布局（`layout="grid"` 影响二维导航）、typeahead、Space / Enter 选择、修饰键多选、Ctrl/Cmd+A 全选 |

- **焦点管理**：`FocusScope`（`contain` / `restoreFocus` / `autoFocus`，可传 ref 或函数指定还原目标）；`useFocusManager` 编程式 `focusNext / focusPrevious / focusFirst / focusLast`；`useFocus` 只看直接目标，`useFocusWithin` 覆盖子树【源】。
- **焦点可视化**：见 §4；`data-focus-visible` 只在键盘与 virtual（读屏）模态出现，鼠标/触摸点击不出现；FocusRing 在无法判断时显示【源】。
- **命名与播报**：`<Label>` 自动关联；`FieldError` 与校验消息走 `aria-describedby` / live region；`useLongPress.accessibilityDescription` 把「长按可打开菜单」写进读屏描述；装饰图标 `aria-hidden`。
- **触摸目标**：库不强制；quality.mdx 以 WCAG 2.5.5（44px）为准；S2 用 1.25× 缩放把 M 档 32px 提到触摸 40px【源】。
- **国际化**：文档列 36 个 locale、包内 `i18n/` 实测 34 个 locale 文件（缺 en-GB、fr-CA）；`I18nProvider` 设 locale 并要求根元素 `lang/dir`；`useLocale()` 给 `locale/direction`；RTL 下键盘方向与逻辑属性自动镜像；`useCollator / useFilter` 按 locale 排序筛选；13 日历、5 数制【源】【实测】。
- **触屏与 AT 细节**：读屏触发的 click（virtual）按键盘路径走 pressstart→pressup→pressend；触屏探索的 pointer 事件不把模态切成 pointer；useLongPress 官方明示「无键盘等价入口，需自行提供」；触摸长按的 contextmenu 与文本选择由库压住【源】。

## 10. 反模式

| 反模式 | 后果 | React Aria 的对照做法 |
| :--- | :--- | :--- |
| 只绑 `onClick` | 带入 double-tap-zoom 点击延迟、触摸模拟 mouse、iOS 长按不触发 click、拖出仍触发 | `usePress` 统一 press 语义并兜底合成 click（80ms） |
| 用 `:active` / `:hover` 画状态 | 按住拖出不取消；触摸后 hover 粘住 | `data-pressed` 离开即移除；`data-hovered` 排除 touch |
| 用 `:focus` 当焦点环 | 鼠标/触摸点击也亮环；程序化 focus 误亮 | `data-focus-visible` 仅键盘/virtual 模态 |
| 长按当唯一入口 | 键盘与读屏用户无法触发；与 TalkBack 长按探索冲突 | 官方明示需另给键盘入口，并写 `accessibilityDescription` |
| 用 `disabled` 属性 / pointer-events:none | 控件从 Tab 序与读屏树消失，无法得知原因 | `aria-disabled` + 拦截事件，保持可聚焦 |
| 图标按钮无 label、placeholder 当 label | 读屏只念「按钮」 | 必须 `aria-label`；`<Label>` 自动关联 |
| 未隐藏装饰元素 | 读屏播报噪音 | `aria-hidden` / `VisuallyHidden` |
| 弹层不锁焦点、不还焦点、无 Esc | 键盘用户迷失在背景 | FocusScope contain + restoreFocus，Esc 关闭 |
| 退出动画用 keyframe、动画结束才改状态 | 快速开合跳帧、状态卡死 | `data-entering/exiting` 两态 + 可中断过渡；状态先于动画 |
| 无视 reduced motion / 对比度 | 违反 WCAG 2.2 | quality.mdx 列为使用方责任；S2 在 forced-colors 下切系统色 |
| 依赖未文档化类名 / DOM 结构 | 升级即碎 | 只用文档化 parts、slots、data 属性与 state |

## 11. 工程代价

| 项 | 实测 / 事实 |
| :--- | :--- |
| 全量包体（npm 解包实测） | `react-aria` dist 15.3MB（private 13.4MB，含 cjs/esm/maps）；`react-aria-components` dist 6.8MB（private 5.3MB）；均 `sideEffects: false`、子路径导出，可 tree-shake |
| 单模块（未压缩 ESM，不含被引依赖 / gzip） | usePress 42.6KB / 9.1KB；useLongPress 4.9KB / 1.8KB；useHover 9.0KB / 2.6KB；useMove 11.6KB / 2.5KB；useFocusVisible 18.3KB / 4.7KB；useFocusRing 2.4KB / 0.76KB；FocusScope 43.8KB / 9.1KB；RAC Button 6.1KB / 2.1KB；Switch 10.5KB / 2.3KB；Select 13.8KB / 3.5KB；Dialog 8.0KB / 2.5KB；ListBox 25.3KB / 5.5KB；Virtualizer 7.1KB / 1.9KB |
| 依赖 | react-aria 直接依赖 9 个（@internationalized/date、number、string、@react-types/shared、@swc/helpers、aria-hidden、clsx、react-stately、use-sync-external-store）；peer react/react-dom 16.8–19；RAC 另依赖 client-only 等 |
| 运行时副作用 | 全局 document/window 监听；monkey-patch `HTMLElement.prototype.focus` 以识别程序化焦点；向 `<head>` 注入一条 `<style>`；模态/hover 计数为模块级单例；SSR 需 `useIsSSR` / `SSRProvider` |
| 浏览器怪癖补丁 | iOS Safari click 延迟、iOS/Android 长按无 click、Safari 滚动不触发 pointercancel、WebKit 长按选字、Firefox iframe focus、macOS 按住 Meta 丢 keyup、iOS 触摸后模拟 mouse |
| 非 React / Java 可移植性 | hooks 与 React 调度、DOM 属性耦合，**不可直接用**；可移植的是状态命名（data-*）、press/hover/focus 状态机规格、键盘契约表、读屏测试矩阵；`@internationalized/*` 框架无关，Java 侧用 ICU/CLDR 替代 |
| 版本风险 | 月度发布 + 单包重构（`@react-aria/*` → `react-aria/*` 子路径）；网上大量旧教程仍用旧导入；需固定 minor 并只照 2025 后文档 |

【推】若按 1:1 搬进 Java：单是 press 状态机 + 焦点可见模态就要 500–800 行（按规格重写，不是复制代码）；但纯 Java 重写更符合项目「零 AndroidX、零分配热路径」红线。

## 12. 审美取向

- **无视觉主张**：官方定位即 style-free，不提供颜色、字体、圆角、阴影。Spectrum 2 的美学（Adobe Clean、蓝色主色）属于 Adobe 设计系统，不属于 React Aria。
- **交互反馈的工程美学**（真正值得学的部分）：
  - **状态诚实**：pressed 只在指针仍压住时为真，滑出即取消、滑回可恢复；hover 不粘在触摸屏；焦点环只属于键盘与读屏用户。
  - **零延迟起步、释放才生效**：按下瞬间给反馈，松开在目标内才激活——给「反悔」留门。
  - **克制**：S2 的 press 只有 2px 景深位移；焦点环 2px + 2px offset 实线；不靠阴影光晕。
  - **偏好优先**：forced-colors、reduced motion、焦点外观被视为一等公民。
  - **可中断**：过渡优先于 keyframe；退场可打断、状态先于动画。
- 【推】这与纸墨仪「可预期」原则同向：借的不是外观，而是「反馈的物理感」——压下、取消、恢复、落定四拍清晰。

## 对下滑快捷键设置页的可借鉴清单

**1. press 语义状态机（不是 setPressed）**
- 借什么：按下即 pressed、滑出目标取消高亮、滑回恢复、滚动/取消信号（ACTION_CANCEL、多指、纵向滚动）不触发、抬起仍在目标内才触发。
- 怎么落：自绘 View 的 `onTouchEvent` 维护 `pressedId`，UP 时以当前坐标做命中检测（`RectF.contains`）决定是否派发；滑出只改状态位并 `invalidate`，不动 View 树。
- 风险：与父容器滚动拦截、长按手势冲突；需固定 touchSlop 判定并保持热路径零分配，别在 `onTouchEvent` 里 `new RectF`。

**2. 长按 500ms 与「非唯一入口」原则**
- 借什么：`useLongPress` 默认 500ms；触发后取消其它 press、阻断 click/contextmenu、补焦点；`accessibilityDescription` 告知读屏；文档明示不得作为唯一入口。
- 怎么落：若给「复制诊断」或重置加长按，时长取 `ViewConfiguration.getLongPressTimeout()` 与 500ms 的较大值；`contentDescription` 写「长按可…」；`AccessibilityManager.isTouchExplorationEnabled()` 为真时禁用自定义长按。
- 风险：TalkBack 触摸探索本身有双击/长按手势；模块自身的下滑手势也以长按为界，两处时长要一致，避免「差 50ms 没触发」。

**3. 焦点环的模态模型（focus-visible，而非 focus）**
- 借什么：三模态 keyboard / pointer / virtual；仅键盘、D-pad/外接键鼠、读屏聚焦显示焦点环；触摸与程序化 focus 不显示；文本输入只有 Tab/Esc 进入才显示。
- 怎么落：设置页维护 `modality` 枚举，`onKeyDown/onGenericMotionEvent` 切 keyboard，`onTouchEvent` DOWN 切 pointer，`requestFocus` 不改模态；焦点环 = 2dp 实线 + 2dp 外扩（或底/强调双环），对比 ≥3:1；`isAccessibilityFocused()` 视为可见焦点。
- 风险：Android `isInTouchMode()` 与 TalkBack 焦点语义不同步；双环在 411dp 密集行上可能溢出卡片，需预留 padding。

**4. 触摸目标与 1.25× 触摸系数**
- 借什么：S2 触摸主设备全局 1.25×（M 档 32→40px）；WCAG 2.5.5 的 44px；行高 regular 40 / spacious 48。
- 怎么落：视觉尺寸与命中矩形分离：绘制可 32–40dp，hit rect 一律 ≥48dp（现有行高 56–62dp 已够）；顶栏帮助按钮 40dp 的 hit rect 扩到 48dp；开关、分段整行可点。
- 风险：整页按 1.25× 放大会在 411dp 屏挤掉一屏信息（状态卡 + 键位图 + 4 行偏好），只放大命中区、不放大视觉。

**5. 统一状态位 + 单一绘制入口**
- 借什么：`data-pressed / data-hovered / data-focus-visible / data-selected / data-disabled / data-invalid / data-expanded` 状态集合；状态只由交互层写、绘制层只读。
- 怎么落：每张自绘卡片持一个 `int state` 位掩码 + `setState(mask, on)` 位运算切换、变更才 `invalidate`；对应 pressed（叠加 5–8%）、focusVisible（环）、expanded（诊断/帮助）、invalid（警示着色）；状态迁移写成小表并补 JVM 单测（沿用 PaletteTest 风格）。
- 风险：状态组合未定义（focusVisible+pressed、expanded+disabled）；位掩码可读性差，需常量命名与注释。

**6. Enter/Exit 两态 + 可中断 + reduced motion**
- 借什么：`data-entering` / `data-exiting` 两态、退场短于入场（示例 300→150ms）、keyframe 不可中断而过渡可中断、reduced motion 由作者降级。
- 怎么落：诊断卡（260ms）与帮助面板（340/240ms）用 `expanding / expanded / collapsing / collapsed` 四态，动画反向从当前进度起跑；`ValueAnimator.areAnimatorsEnabled()==false` 时状态先行、直接落终态；提示条 3.2s 停留是逻辑定时，不依赖动画回调。
- 风险：现有代码已处理减少动态效果；新增的是「中途反向不跳变」与「状态不依赖动画结束回调」，否则快速连点会卡在中间态。

**7. 浮层的焦点契约（帮助面板）**
- 借什么：FocusScope 的 `contain` + `restoreFocus` + `autoFocus`；`aria-modal`；Esc 关闭；关闭后焦点回到触发按钮。
- 怎么落：帮助面板打开时把背景内容设 `importantForAccessibility=NO_HIDE_DESCENDANTS`，面板内自建 `AccessibilityNodeInfo` 顺序并支持 `ACTION_CLICK`；打开时聚焦标题/关闭按钮；返回键关闭后 `requestFocus` 回帮助按钮（仅键盘模态下显示焦点环）。
- 风险：自绘 View 的虚拟节点树要手写并保持与绘制坐标一致；背景隐藏后忘记恢复会让整页对 TalkBack 失声；拖拽手柄不能是唯一关闭入口（现已有返回键，需补关闭按钮）。

**8. 中文行高与 locale 切换**
- 借什么：S2 对 CJK 单独切更大行高 token；body 恒 1.5 倍；触摸基准字号放大。
- 怎么落：`Ui.java` 的 `StaticLayout` 段落按 `Locale.getDefault().getLanguage()` 在 zh/ja/ko 时用 1.5 行距、其余 1.35–1.4，优先用于帮助面板正文与诊断长句；相对时间继续用 ICU（`DateUtils.getRelativeTimeSpanString`）。
- 风险：系统 CJK fallback 字体度量与 S2 token 不同，数字须以 StaticLayout 实测并写进单测；`onDraw` 不得新建 Locale/Formatter，缓存于构造 / 配置变更。

---

核对来源：https://react-aria.adobe.com/ （首页、quality、usePress、useLongPress、useMove、useFocusRing、FocusRing、FocusScope、styling、collections、Virtualizer）；https://github.com/adobe/react-spectrum （`packages/react-aria/src/interactions/*`、`packages/@react-spectrum/s2/{style,src}/*`）；npm registry `react-aria@3.54.0`、`react-aria-components@1.23.0`、`@react-spectrum/s2@1.9.0`、`react-stately@3.52.0`、`@react-aria/interactions@3.28.1`。
