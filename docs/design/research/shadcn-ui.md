# shadcn/ui 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | shadcn/ui（CLI 包 `shadcn`，2026-12 最新 release `shadcn@4.24.1`） |
| 维护方 | shadcn（@shadcn）；MIT；作者主导 + 社区，非公司实体 |
| 官方地址 | 文档 https://ui.shadcn.com · 仓库 https://github.com/shadcn-ui/ui · 注册表 https://ui.shadcn.com/r |
| 研究日期 | 2026-12-28（联网核对；GitHub 数据为当日快照） |
| 证据等级 | A：官方文档、changelog MDX、仓库源码逐项核对；B：对比度为本地 OKLCH→sRGB 计算 |
| 标记约定 | `[核]` 官方原文或源码；`[算]` 本地计算；`[推]` 推断或向自绘设置页的迁移判断 |

**一句话**：它不是组件库，而是「可复制、可改写的组件源码 + 注册表 schema + 分发 CLI」的代码分发系统；审美上是中性灰阶上的一层薄描边与单一主色，默认克制、紧凑、可组合。`[核]`

## 0. 速览（给跨体系综合用）

- 默认底座已从 Radix 转向 Base UI（2026-07-02）：Base UI 默认、Radix 仍完整支持、React Aria 为第三底座；8 种风格 × 3 底座 × 7 个 base color。`[核]`
- 默认风格 `nova` 比经典 `new-york` 更紧凑：按钮默认 `h-8`（32px）而非 `h-9`，卡片内边距 16px、圆角 10px、无投影只留 `ring-1 ring-foreground/10`。`[核]`
- 令牌是成对的「表面 + 前景」+ 独立 `border/input/ring` + `chart-1..5` + `sidebar-*`；`accent` 是 hover/选中表面，不是品牌强调色。`[核]`
- 不是「开箱 AA」：自算 neutral 主题 `muted-foreground` 在 `muted` 上 4.34:1、亮色 `ring` 对白底 2.59:1。`[算]`
- 动效短而少：进出场 150ms、accordion/collapsible 200ms、dialog 100ms；reduced-motion 靠开发者显式加 `motion-safe:`。`[核]`

## 1. 身份与定位

- 官方定义：「shadcn/ui is a set of beautifully-designed, accessible components and a code distribution platform.」以及「This is not a component library. It is how you build your component library.」`[核]`
- 分发模式：`npx shadcn@latest add button` 把 `.tsx` 源码写入项目 `components/ui/`，代码归你；升级靠重新 add / diff，不走 npm 版本号。`[核]`
- 依赖分三层：headless 原语（Base UI / Radix / React Aria）、样式工具（CVA、`cn`、Tailwind v4）、构建期 CSS（`tw-animate-css`、`shadcn/tailwind.css`，可 `shadcn eject` 内联）。`[核]`
- 规模与活跃度（2026-12-28）：GitHub 131,870 stars、11,216 forks、411 watchers、2,751 commits；最新 release `shadcn@4.24.1`（2026-12-04）；组件索引 66 个（另 21 个 AI Elements）。`[核]`
- 2025–2026 动态（按时间）：
  - 2025-02 Tailwind v4 + React 19 预览：HSL→OKLCH、移除 forwardRef、每个原语加 `data-slot`、弃 default 风格改 new-york、toast 让位 sonner。`[核]`
  - 2025-04 MCP；06 统一 `radix-ui` 包；07 universal registry items（可分发到任意项目）；08 CLI 3.0 + MCP Server；10 新增 Spinner/Kbd/Button Group/Input Group/Field/Item/Empty。`[核]`
  - 2025-12 `npx shadcn create`：可选 Radix 或 Base UI，5 种新风格 Vega/Nova/Maia/Lyra/Mira。`[核]`
  - 2026-01 Base UI 全量文档；03 CLI v4（`--preset` 预设码、skills）+ Luma；04 Sera + `shadcn apply`；05 Rhea + `shadcn eject`；06 聊天组件 + GitHub Registries。`[核]`
  - 2026-07-02 Base UI 成为默认（`init -b radix` 可退回；迁移靠 agent skill 逐组件）；07-17 React Aria 成为第三底座；07 新 Toast（Base UI）+ `shadcn/typeset`。`[核]`
  - 2026-08 私有 GitHub registry + Questionnaire；09 组件改从 `cn` 包导入；10 Trace、Code Block 与 AI Elements。`[核]`
- 当前 8 风格：vega（经典 new-york）、nova（默认，紧凑减距）、maia（柔和圆润）、lyra（直角、配等宽）、mira（高密度）、luma（大圆角软投影）、rhea（紧凑版 Luma）、sera（衬线标题/下划线控件的编辑风）。`[核]`

## 2. 设计哲学与核心理念

| 原则（原文） | 含义 | 对设计系统的启示 |
| :--- | :--- | :--- |
| Open Code | 交给你真实组件代码，可直接改 Button 而非覆写样式；headless 内核仍随依赖升级。`[核]` | 设计系统应区分「内核（不可改）」与「表层（项目自持）」。 |
| Composition | 所有组件共享可组合接口；不存在的组件也拉进来改成同构。`[核]` | 接口可预测比功能多更重要。 |
| Distribution | 扁平 schema + CLI 跨框架分发；可让 AI 按 schema 生成新组件。`[核]` | 令牌与组件应有机器可读清单。 |
| Beautiful Defaults | 默认样式精心选择，单独好看、彼此一致、易改。`[核]` | 默认值就是规范；好默认减少局部决策。 |
| AI-Ready | 开放代码让 LLM 能读、理解、改进组件。`[核]` | 一致的命名与状态属性即文档。 |

补充理解：官方自嘲「默认太好，所有应用长得一样」，于是 2025-12 起用风格/预设把「差异」产品化（字体、间距、结构、图标乃至原语库都随配置改写）。`[核][推]`

## 3. 度量体系

- 基础：Tailwind v4 `--spacing: 0.25rem`（4px 网格，1 unit = 4px）；字号用 rem；`--radius: 0.625rem`（10px）。`[核]`
- Tailwind 刻度 → px（16px 根）：`1`=4、`2`=8、`2.5`=10、`3`=12、`4`=16、`5`=20、`6`=24；`h-6`=24、`h-7`=28、`h-8`=32、`h-9`=36、`h-10`=40；`size-8`=32；`max-w-sm`=384。`[核]`
- 半径刻度（由 `--radius` 推导，经 `@theme inline` 覆盖 Tailwind 默认）：sm=0.6×（6px）、md=0.8×（8px）、lg=1×（10px）、xl=1.4×（14px）、2xl=1.8×（18px）、3xl=2.2×（22px）、4xl=2.6×（26px）。`[核]`
- 控件高度（默认 `base-nova`，2026-12）：Button default `h-8 px-2.5 rounded-lg text-sm gap-1.5`；xs `h-6 text-xs`；sm `h-7 text-[0.8rem]`；lg `h-9`；icon `size-8`；icon-xs/sm/lg = 6/7/9。Input `h-8 px-2.5 text-base md:text-sm`。TabsList `h-8 p-[3px]`。Kbd/Badge `h-5 text-xs`。`[核]`
- 对照经典 `new-york-v4`（仍是注册表可选风格）：Button default `h-9 px-4 py-2`、sm `h-8 px-3`、lg `h-10 px-6`、xs `h-6 px-2`、icon `size-9`——正是「h-8/h-9/h-10」的出处；默认风格改为 nova 后整体下调一档。`[核]`
- 开关（nova）：default 32×18.4px、sm 24×14px，滑块 16/12px；根节点用 `after:-inset-x-3 after:-inset-y-2` 把点击区向四周扩 12/8px。`[核]`
- 卡片：`rounded-xl`（14px）、内边距 `--card-spacing: 1rem`（16px，sm 卡 12px）、`ring-1 ring-foreground/10`、纵向 gap 16px；标题 `text-base leading-snug font-medium`；描述 `text-sm text-muted-foreground`；Footer `bg-muted/50 border-t p-4`。`[核]`
- 其他容器：Dialog `p-4 gap-4 rounded-xl max-w-[calc(100%-2rem)] sm:max-w-sm`；Sheet 头/脚 `p-4`、底部 `border-t`、`h-auto`；Empty `p-6 gap-4 border-dashed rounded-xl`。`[核]`
- 表单间距：FieldSet `gap-4`、FieldGroup `gap-5`（20px）、Field `gap-2`（8px）、FieldContent `gap-0.5`（2px）、Legend `mb-1.5`、FieldGroup 内子组 `gap-4`。`[核]`
- 导航：Sidebar 宽 16rem（256px）、移动 18rem（288px）、收起 3rem（48px）；菜单按钮默认 `h-8`、sm `h-7`、lg `h-12`；组标签 `h-8 px-2 text-xs`；展开过渡 `duration-200 ease-linear`。`[核]`
- 按压反馈：Button `active:not-aria-[haspopup]:translate-y-px`（按下下沉 1px），无缩放。`[核]`

## 4. 色彩与表面

- 命名规则：成对 `<surface>` / `<surface>-foreground`，前景省略背景后缀（如 `primary` ↔ `primary-foreground`）；`card/popover` 是抬升表面，`muted/secondary/accent` 是弱表面，`border/input/ring` 分离。`[核]`
- 核心令牌角色：`background/foreground` 页面；`card` 卡片；`popover` 浮层；`primary` 高强调动作/品牌/选中；`secondary` 次强调填充；`muted` 弱表面 + `muted-foreground` 次文；`accent` 仅悬停/聚焦/激活表面；`destructive` 危险与错误；`border` 描边分隔；`input` 表单边框；`ring` 焦点环；`chart-1..5`；`sidebar` 及其 7 个衍生；`radius`。`[核]`
- 默认 neutral 主题（`:root` / `.dark`，OKLCH 原文节选）：

| 令牌 | 亮色 | 暗色 |
| :--- | :--- | :--- |
| `background` | `oklch(1 0 0)` | `oklch(0.145 0 0)` |
| `foreground` | `oklch(0.145 0 0)` | `oklch(0.985 0 0)` |
| `card` / `popover` | `oklch(1 0 0)` | `oklch(0.205 0 0)` |
| `primary` / `primary-foreground` | `0.205` / `0.985` 灰 | `0.922` / `0.205` 灰（反转成近白） |
| `secondary` / `muted` / `accent` | `oklch(0.97 0 0)` | `oklch(0.269 0 0)` |
| `muted-foreground` | `oklch(0.556 0 0)` | `oklch(0.708 0 0)` |
| `destructive` | `oklch(0.577 0.245 27.325)` | `oklch(0.704 0.191 22.216)` |
| `border` / `input` | `oklch(0.922 0 0)` | `oklch(1 0 0 / 10%)` / `oklch(1 0 0 / 15%)` |
| `ring` | `oklch(0.708 0 0)` | `oklch(0.556 0 0)` |
| `chart-1..5` | `0.646/0.222/41.116`、`0.6/0.118/184.704`、`0.398/0.07/227.392`、`0.828/0.189/84.429`、`0.769/0.188/70.08` | 换成 264/162/70/304/16 色相的一组（如 chart-1 `0.488 0.243 264.376`） |
| `sidebar` | `oklch(0.985 0 0)` | `oklch(0.205 0 0)` |
| `radius` | `0.625rem` | 同左 |

- 暗色策略：`@custom-variant dark (&:is(.dark *));`，在 `.dark` 下用同名令牌覆盖；`primary` 在暗色不是品牌色而是 `0.922` 近白——强调色在暗色要靠 `chart-*` / 主题色或自定义令牌。组件内还残留 `dark:bg-input/30`、`dark:hover:bg-input/50` 等局部覆盖，说明「只换令牌」不足以复刻暗色。`[核]`
- 自定义令牌：在 `:root` 与 `.dark` 各定义一份（官方示例 `--warning: oklch(0.84 0.16 84)`），再在 `@theme inline` 写 `--color-warning: var(--warning)` 暴露成 `bg-warning`。`[核]`
- base color 7 选（`tailwind.baseColor`）：Neutral、Stone、Zinc、Mauve、Olive、Mist、Taupe；差异只在极低色度（C ≤ 0.034）的色相偏移，例：Stone 色相 49–56°（暖）、Zinc 286°、Mauve 322°、Olive 107°、Mist 214°、Taupe 43°；`themes.ts` 另有 17 个彩色主题（amber→yellow）供 accent/chart 选用。`[核]`
- 主题生成：可视化配主题改用 `shadcn/create`（可调 style、baseColor、theme/accent、chartColor、font、fontHeading、radius、iconLibrary、menuAccent），产出短语预设码（`init --preset <code>`、`apply --preset <code>`、`preset decode`）。`[核]`
- 表面与层级：nova 卡片无投影，仅 `ring-1 ring-foreground/10`；浮层用 `shadow-lg`/`shadow-md` + ring；Dialog/Sheet 遮罩 `bg-black/10` + `backdrop-blur-xs`（经典 new-york-v4 为 `bg-black/50`，nova 明显更轻）。`[核]`
- 透明衍生惯例：`hover:bg-primary/80`、`bg-muted/50`、`ring-ring/50`、`dark:bg-input/30`——状态靠同令牌加透明度，不引入新色。`[核]`

## 5. 排版体系

- 字体策略：注册表组件不打包字体；模板用 `next/font` 注入 CSS 变量（站点/示例中见 `--font-geist`、`--font-geist-mono`、`--font-lora`），`shadcn create` 可选 body 与 heading 字体并生成 `registry:font` 项（provider 仅 google；字段 family/provider/import/variable/weight/subsets）。`[核]`
- `cn-font-heading` 用于 CardTitle 等标题位，配合 `--font-heading` 变量；heading 与 body 可分离。`[核]`
- 字号刻度（Tailwind 默认）：xs 12/16、sm 14/20、base 16/24、lg 18/28、xl 20/28、2xl 24/32、4xl 36/40。`[核]`
- 组件里的字重惯例：标题多为 `font-medium`（500）而非 600/700——CardTitle `text-base leading-snug font-medium`、DialogTitle `text-base leading-none font-medium`、ItemTitle/FieldLabel `text-sm font-medium`、EmptyTitle `text-sm font-medium tracking-tight`；Button `text-sm font-medium`；Description 一律 `text-sm text-muted-foreground`（Empty 用 `text-sm/relaxed`）。`[核]`
- 全部小元素（Badge、Kbd、侧栏组标签）统一 `text-xs font-medium`（12px），靠背景块而非字重拉开层级。`[核]`
- `tracking`：核心组件只在 EmptyTitle 等处用 `tracking-tight`；Sera 风格以「衬线标题 + 全大写 + 加宽字距 + 下划线控件」作为风格签名；旧 typography 示例里 h1 用 `text-4xl font-extrabold tracking-tight`。`[核]`
- `tabular-nums`：核心组件未全局启用；官方数据密集块（表格、统计）惯用 Tailwind `tabular-nums`。`[推]`
- 2026-07 起引入 `shadcn/typeset`：一个 `.typeset` 类 + 变量 `--typeset-size(1em)` / `--typeset-leading(1.75)` / `--typeset-flow(1.25em)` 管富文本（docs/chat/reading/compact/large 预设），标题字号由比例推导、间距只用 `margin-block-start`。`[核]`
- 无中文/混排专门规则（字重、字距、行高均按拉丁文调）；CJK 需自行补标点、行高与字距规则。`[推]`

## 6. 组件语法

- 目录：66 个组件（2026-12-28）。分族：`[核]`
  - 动作（4）：Button、Button Group、Toggle、Toggle Group
  - 输入与表单（15）：Input、Textarea、Input Group、Input OTP、Field、Label、Checkbox、Radio Group、Switch、Slider、Select、Native Select、Combobox、Calendar、Date Picker
  - 表面与容器（8）：Card、Item、Separator、Resizable、Scroll Area、Aspect Ratio、Collapsible、Accordion
  - 浮层（11）：Dialog、Alert Dialog、Sheet、Drawer、Popover、Hover Card、Tooltip、Dropdown Menu、Context Menu、Menubar、Navigation Menu
  - 导航与结构（6）：Sidebar、Tabs、Breadcrumb、Pagination、Command、Direction
  - 反馈与状态（8）：Alert、Toast、Spinner、Skeleton、Progress、Empty、Badge、Kbd
  - 数据（5）：Table、Data Table、Chart、Carousel、Avatar
  - 生成式/AI（9）：Message、Message Scroller、Bubble、Marker、Attachment、Questionnaire、Trace、Code Block、Typography（另有 21 个 AI Elements）
- `data-slot`：每个组件根节点输出 `data-slot="card-header"` 等；组件内选择器直接依赖它（`has-data-[slot=card-footer]:pb-0`、`group-data-[slot=...]`），并作为样式钩子。`[核]`
- `data-state` 状态模型：Radix 写 `data-state="open|closed|checked|unchecked|active|on|off"`；Base UI 写离散布尔 `data-open`、`data-checked`、`data-unchecked`、`data-selected`、`data-active`、`data-disabled`、`data-horizontal/vertical`。`shadcn/tailwind.css` 用 `@custom-variant data-open { &:where([data-state="open"]), &:where([data-open]:not([data-open="false"])) }` 把两套状态选择器统一成 `data-open:` 等写法，因此同一份类名可跨底座。`[核]`
- CVA：`cva(base, { variants: { variant, size }, defaultVariants })`；Button 6 variant（default/outline/secondary/ghost/destructive/link）× 8 size；Badge 6 variant；Item 3 variant（default/outline/muted）× 3 size（default/sm/xs）；TabsList `default|line`；Card `default|sm`；Switch `sm|default`；Alert `default|destructive`。`[核]`
- 组合约定：经典 Radix 用 `asChild` + `Slot.Root` 把样式转发给子元素；Base UI 改用 `render` 属性（元素或函数），Badge 用 `useRender` + `mergeProps`。链接不用 `<Button render={<a/>}/>`（Base UI 强制 `role=button`），而是 `<a className={buttonVariants()}>`。带图标用 `data-icon="inline-start|inline-end"` 控制内边距。根节点泄漏 `data-variant`、`data-size` 便于外部选择。`[核]`
- 2025-10 表单三件套：`[核]`
  - Field：FieldSet > FieldLegend（`variant: legend|label`）+ FieldGroup；Field（`orientation: vertical|horizontal|responsive`，默认 vertical，用容器查询 `@container/field-group` 切换）> FieldLabel、控件、FieldDescription、FieldError；`data-invalid` 整块切错误态、控件上另写 `aria-invalid`；`role="group"`；FieldError 可吃 `errors` 数组或 Standard Schema issues。
  - InputGroup：`InputGroup`（`h-8 rounded-lg border`，聚焦/错误态由内部控件 `has-[...]` 反向驱动整组描边与 3px 环）+ `InputGroupAddon`（align inline-start/end/block-start/end）+ `InputGroupButton` + `InputGroupInput/Textarea` + `InputGroupText`。
  - Item：ItemGroup > Item > ItemHeader/ItemMedia(variant default|icon|image)/ItemContent(ItemTitle/ItemDescription)/ItemActions/ItemFooter/ItemSeparator；用于展示型列表；表单一律用 Field（官方明确区分）。
- 其他新增：Empty（Header/Media，icon 为 32px muted 方底/Title/Description/Content）、Spinner、Kbd + KbdGroup、ButtonGroup；2026 的 Questionnaire（多步问答）、Toast。`[核]`

## 7. 动效规律

- 引擎：无动效库，靠 Tailwind v4 transition + `tw-animate-css`（tailwindcss-animate 的 v4 替代，1.5.0）+ 各原语的数据属性。`[核]`
- 默认时长：`animate-in` / `animate-out` 150ms ease；`animate-accordion-down/up` 与 `collapsible-down/up` 200ms `ease-out`（高度从 0 到 `--accordion-panel-height`，兼容 Radix/Base UI 变量）；`animate-caret-blink` 1.25s 无限。`[核]`
- Tailwind v4 过渡默认：`--default-transition-duration: 150ms`、`--default-transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1)`、`--ease-out: cubic-bezier(0, 0, 0.2, 1)`。`[核]`
- 组件实参（nova）：Dialog 遮罩与内容 `duration-100`，`fade-in-0 / zoom-in-95 → zoom-out-95`；Popover/Tooltip/HoverCard `duration-100` + 按 side 的 `slide-in-from-*-2`（8px）；Sheet `transition duration-200 ease-in-out`；Sidebar 宽度 `duration-200 ease-linear`；Switch 拇指 `transition-transform`（无显式时长 → 150ms 默认）；Button `transition-all` + 按下 `translate-y-px`。`[核]`
- 进入与退出同时长（100–200ms），没有 spring、没有编排库、没有 stagger；只动 opacity、scale、translate、height 四类属性。`[核]`
- 减少动态效果：核心无自动降级；`tw-animate-css` README 要求开发者写 `motion-safe:animate-in` 或 `motion-reduce:animate-none!`（不带 `!` 会被 `data-[state=open]:animate-in` 的特异性压过）。是否全局加 `@media (prefers-reduced-motion: reduce)` 由项目自定。`[核]`

## 8. 信息密度与信息架构

- 默认密度：nova 为「紧凑默认」——正文 14px（`text-sm`）、控件 32px、卡片内边距 16px、组间距 20px；更密选 Mira，更松选 Maia/Luma，Rhea 是紧凑版 Luma。密度是风格级选择（要重装组件），不是运行时 token；局部靠 `size="sm|xs"`（Button/Card/Item/Switch）与 `data-size`。`[核]`
- 设置页范式：Card 分组 + FieldGroup/FieldSet（Legend 作组标题、FieldSeparator 分隔、Field 行内 label 与控件两端对齐或上下排）+ Item 展示行；没有专门的「设置行」组件，由 Field 的 horizontal + Switch 组合。`[推]`
- 导航四模式：Sidebar（Provider + 20 余个部件，`collapsible: offcanvas|icon|none`，`variant: sidebar|floating|inset`，`cmd/ctrl+B` 切换，cookie 记 7 天 = 604800 秒）、Tabs（默认 muted 胶囊轨道 `h-8 p-[3px]`，active 白底 + `shadow-sm`；`line` 变体为 2px 下划线）、Breadcrumb、Command（⌘K 命令面板）。`[核]`
- 空状态：Empty 用 icon 媒体（32px、`bg-muted rounded-lg`）+ 标题 + 一句描述 + 最多一个主行动；可选 `border` 虚线外框、背景渐变。`[核]`
- 反馈：Toast（2026-07，Base UI）支持 success/info/warning/error/loading 类型、`actionProps` 动作按钮、`toast.promise` 自动切换、堆叠与滑动关闭，nova 下 `rounded-2xl`；旧 Sonner 注册项仍在，但 2025-02 起官方转向 sonner、2026-07 又被新 Toast 取代；另有 Spinner、Skeleton、Progress、Alert（含 AlertAction）。`[核]`
- 响应式：Tailwind 断点（sm 640px 起）；移动端只给 Sheet/Drawer 与移动侧栏（18rem）；没有针对 360–430dp 单列手机的信息密度规范。`[推]`

## 9. 可访问性

- 行为来自底座：focus trap、Esc 关闭、滚动锁、roving focus、`aria-expanded/controls/checked`、`role="dialog" aria-modal`、`aria-disabled` 等由 Base UI / Radix / React Aria 提供；shadcn 层只加样式与少量属性（`data-slot`、`data-invalid`、Field 的 `role="group"`）。`[核]`
- 焦点样式：`outline-none focus-visible:border-ring focus-visible:ring-ring/50 focus-visible:ring-3`（3px 环、50% 透明度，边框换 ring 色）；ring 用独立中性令牌而非 primary；侧栏项用 `focus-visible:ring-2`。`[核]`
- 错误态：控件 `aria-invalid:border-destructive aria-invalid:ring-destructive/20 dark:aria-invalid:ring-destructive/40 aria-invalid:ring-3`；Field 容器 `data-invalid` 变文字为 destructive；Switch 在组标签内聚焦时抑制重复环（`group-has-[:focus-visible]/field-label:ring-0`）。`[核]`
- 禁用：`disabled:pointer-events-none disabled:opacity-50`、`aria-disabled` 同理；Label 随 `group-data-[disabled=true]` 降透明度。`[核]`
- 对比度（neutral 主题，OKLCH→sRGB 自算）：`[算]`

| 组合 | 亮色 | 暗色 | 判定（WCAG 2.2 AA） |
| :--- | :--- | :--- | :--- |
| foreground / background | 19.79:1 | 18.96:1 | 通过 |
| muted-foreground / background | 4.73:1 | 7.63:1 | 勉强通过 |
| muted-foreground / muted | 4.34:1 | 5.83:1 | 亮色不达 4.5:1 |
| primary / primary-foreground | 17.16:1 | 14.22:1 | 通过 |
| destructive / background | 4.76:1 | 6.84:1 | 通过（正文级） |
| border / background | 1.26:1 | 1.25:1 | 不达 3:1（非文本对比） |
| ring / background | 2.59:1 | 4.18:1 | 亮色焦点环不达 3:1 |

- 结论：官方不附对比度测试，「AA 组件」只对交互语义成立；默认亮色下 muted 表面次文与 ring 需要项目自己调。`[推]`
- 触控目标：nova 默认 32px 按钮、24×14px 小开关；最接近补偿的是 Switch 用伪元素外扩热区；没有 44/48px 触控规范；`--pointer` 初始化选项只恢复 `cursor: pointer`（Tailwind v4 把按钮设为 default）。`[核]`
- 其他：RTL（2026-01，`inline-start/end` 逻辑样式，`DirectionProvider`）、图标默认 `aria-hidden`、`data-icon` 仅作间距。`[核]`

## 10. 反模式

- 破坏令牌语义：把 `accent` 当品牌强调色（它实际是 hover/焦点/激活表面）；把 `primary` 当装饰色；只改 `--primary` 不核对 `--primary-foreground`；暗色下期待 `primary` 保持品牌色相。`[核]`
- 直接写死颜色：开启 `cssVariables` 后仍写 `bg-zinc-950 text-white`；经典 Button destructive 里的 `text-white` 就是官方自带的硬编码残留；`--no-css-variables` 是安装期一次性选择，事后切换要删组件重装。`[核]`
- 滥改样式：用 `className` 层层覆盖 base 类（`h-8` 被 `h-12` 顶掉、ring/padding 失配），绕过 CVA variant 与 `data-slot` 钩子；应改源码或加 variant。`[推]`
- 只复制 `.tsx` 不带 CSS 依赖：丢了 `shadcn/tailwind.css` 的 `data-open:`/`no-scrollbar` 变体、`tw-animate-css` 的 keyframes、style CSS 的 `cn-*` 类 → 状态样式静默失效。`[核]`
- 底座写法混用：在 Base UI 上写 `asChild`，链接套 `render` 导致 `role=button`；迁移须逐组件对照。`[核]`
- 用 `size="sm"` 全局缩水去「加密度」：所有控件同步缩到 28px 以下，触控与对比度同时恶化；应换风格或只缩展示型元素。`[推]`
- 忽略 reduced-motion：直接写 `data-[state=open]:animate-in` 而不加 `motion-safe:`；无 `!` 的 `motion-reduce:animate-none` 会被特异性覆盖。`[核]`
- 把「组件多」当设计系统：66 个组件不含设置行等业务模板；IA 仍需自己搭。`[推]`

## 11. 工程代价

- 不是零依赖：运行时依赖 `@base-ui/react`（或 `radix-ui`/`react-aria-components`）、`class-variance-authority`、`cn`、`lucide-react`（默认图标库）；构建期依赖 Tailwind v4、`tw-animate-css`、`shadcn/tailwind.css`（`shadcn eject` 可内联去依赖）；CLI 为 devDependency。`[核]`
- 「拥有源码」的代价：每个组件 30–200 行自持代码，无上游 semver；更新靠 `shadcn add` 覆盖或 `diff` 手工合并；改过的组件不会自动收到修复（只有 headless 内核随 npm 更新）。`[核]`
- Tailwind 深度耦合：依赖 v4 的 `@theme inline`、`@custom-variant`、`has-data-*`/`in-data-*` 变体、CSS `color-mix`、容器查询；`components.json` 的 `tailwind.config` 对 v4 留空；样式是 class 字符串，跨出 Web 生态（Android 自绘、Compose、原生）零直接可移植性。`[核]`
- 组合面变大：3 底座 × 8 风格 × 7 base color（× 主题色/字体/圆角/图标）都通过 preset 码与 registry 分发；团队需固定 preset 否则各项目漂移；切换风格要重装组件。`[核]`
- 分发能力成熟：registry schema（`registry:ui|block|lib|hook|theme|style|component|file|page|font|base|item`）、命名空间 `@ns/item`、GitHub registry、私有仓库、MCP（`shadcn mcp init --client claude`）、动态搜索——适合组织级分发，但都围绕 Web/React。`[核]`
- 对本项目（Android 自绘 Canvas/Java 17）：可借的是令牌命名与配对规则、4px 网格与控件刻度、状态→样式的映射约定、组件解剖命名（Field/Item/Empty）；不可借的是 Radix/Base UI 行为层、Tailwind/CVA 运行时与 next/font 字体管线。迁移为人工重写，成本低（约十余个视图类的常量表），收益在一致性与可验证性。`[推]`

## 12. 审美取向

- 一句话：**中性灰阶、薄描边、单主色、紧凑 32px 控件与 10px 圆角——克制到近乎没有风格，让内容与状态成为唯一焦点。**
- 三个关键词：**克制（restrained）· 中性（neutral）· 可组合（composable）**。
- 一眼认出的形式特征：`ring-1 ring-foreground/10` 无投影卡片（nova）；全站 10px 基准圆角（0.625rem × 0.6–2.6）；32px 控件 + 14px 正文 + 4px 网格；`bg-muted` 胶囊轨道 + 白底 `shadow-sm` 的 Tabs/分段；3px 半透明 focus ring；Lucide 16px 线性图标；黑白灰主视觉 + 仅在 `chart-*` 出现的彩色；hover/按下靠同色透明度与 1px 下沉，不靠阴影与缩放。

## 13. 对下滑快捷键设置页的可借鉴清单

1. **令牌语义对齐与配对**
   - 借什么：shadcn 的「surface / surface-foreground」成对命名 + 独立 `border/input/ring` + `accent`=悬停表面（非品牌色）。`[核]`
   - 怎么落到自绘设置页：`Palette.java` 保留现有 `bg/card/fg/muted/mutedFg/border/primary/primaryFg`，把 `accentSoft/accentLine` 视作 `accent/accentBorder`，新增 `input`（=border 或略深）、`ring`（≥3:1 的赭石/墨色）、`secondary`、`popover`（帮助面板底）；`PaletteTest` 增加「每个 `*Fg` 对各自 surface ≥4.5:1」的配对断言；组件只读令牌、不写死色值（沿用 design.md 原则 2）。
   - 风险：改名波及 16 个 `ui/*.java`，需一次机械替换并全量跑单测；暗色不要照搬 shadcn「primary 反转成近白」，赭石 `#E3A95E` 在暗色仍有品牌识别，只把 `ring` 换成可辨认的亮赭。
2. **4px 网格 + 8 步控件刻度 + 热区外扩**
   - 借什么：Tailwind `--spacing: 0.25rem` 的 4px 网格、h-6/7/8/9（24/28/32/36px）刻度、Switch 用伪元素外扩热区的做法。`[核]`
   - 怎么落到自绘设置页：在 `Ui.java` 固化 dp 刻度（4/8/12/16/20/24/28/32/36/40/48），把现有 40dp 按钮、30dp 分段、42×25dp 开关归整为 40/36/32 档；行高 56–62dp 统一到 56dp（7×8）并随字体缩放；行与开关的触摸热区横向外扩 4–6dp（自绘 hit rect 或 `TouchDelegate` 等价物），保持视觉 36–40dp 而有效目标 ≥48dp。
   - 风险：shadcn 的 nova 默认 32px 按钮低于 Android 48dp 触控底线，不能照抄；缩小视觉高度后要真机测拇指命中率，并在 `docs/acceptance.md` 记一条触控目标验证。
3. **焦点环与错误态用「描边 + 3px 环」双通道**
   - 借什么：`focus-visible: border=ring + ring-ring/50 ring-3`、`aria-invalid: border=destructive + ring-destructive/20 ring-3`。`[核]`
   - 怎么落到自绘设置页：在 `Ui.java` 加 `drawFocusRing(canvas, rect, dp=3)`，仅对键盘/无障碍焦点（`onFocusChanged` 的 `isFocused` 且非触摸模式）绘制；错误态（如配置读失败）整行描边换 `danger`、外环用 20% `danger`；所有卡片在 `onDraw` 里按 `focused > pressed > error > default` 的优先级决定描边。
   - 风险：自算显示 shadcn 亮色 `ring` 对白底仅 2.59:1，不达 3:1；我们的 `ring` 必须用 ≥3:1 的色（亮色用 `primary` 赭石 `#975100`，暗色用 `#E3A95E`），并把 `PaletteTest` 扩一条 ring 对 `bg`/`card` 的 3:1 断言。
4. **用对比度矩阵补齐 shadcn 没做的事**
   - 借什么：shadcn 的令牌矩阵思维；其默认值本身不保证 AA（`mutedFg` on `muted` 4.34:1、`border` 1.26:1、亮色 `ring` 2.59:1）。`[算]`
   - 怎么落到自绘设置页：把 `PaletteTest` 现有 9 组契约升级为「前景 × 表面」矩阵：`fg/mutedFg/primary/danger` × `bg/card/muted/accentSoft` + 分段轨道上文字 + 提示条反色；正文 ≥4.5:1 为硬门槛、大字号与图标 ≥3:1、非文本边界 ≥3:1；亮暗各跑，失败信息直接给建议色。重点补测 `mutedFg` on `muted`（分段未选中项）与 `primary` on `accentSoft`（映射键选中态）。
   - 风险：赭石在浅赭底上接近 4.5:1 临界（`#975100` on `#FAE2C4` 自算 4.79:1），调亮 `accentSoft` 比调暗 `primary` 更安全；扩矩阵后可能冒出 2–3 处不达标，需要预留一轮调色与截图回归。
5. **把「状态」做成显式枚举，视觉/动效/无障碍同源**
   - 借什么：shadcn 的 `data-state` / `data-open` 模型与 `data-slot` 钩子——样式只由状态属性驱动，不靠零散布尔。`[核]`
   - 怎么落到自绘设置页：为 `ToggleRow`、`SegmentedRow`、`DiagnosticsCard`、`PillButton` 定义 `int state` 位集（`CHECKED/OFF | OPEN | INVALID | DISABLED | FOCUSED | PRESSED`），`onDraw` 与动画目标都只读这一份状态；`stateDescription`/`contentDescription` 从同一状态生成；`DiagnosticsCard` 展开/收起改用 200ms `ease-out`（替代 260ms）并支持 reduced-motion 直达终态。
   - 风险：状态重构触及无障碍输出，改完必须真机 `uiautomator dump` 对照 TalkBack 朗读；自绘没有 `data-*`，要靠常量命名与注释补齐可读性。
6. **排版层级减重：标题 500、次级靠色阶与字号**
   - 借什么：shadcn 组件标题统一 `font-medium`（500）+ `leading-snug`，说明文 `text-sm text-muted-foreground`，分组标签 `text-xs font-medium`（12px），小元素靠 muted 底块而非加粗。`[核]`
   - 怎么落到自绘设置页：把卡片标题/行标题从 600 降到 500（`sans-serif-medium`），状态大标题保留 600 但字距收紧到 -0.015em；说明文字用 `mutedFg`、字号 12.5sp；分组标签保留中文适配的 `+0.09em` 字距但字号取 12sp（对齐 `text-xs`）；等宽诊断数字保持 `monospace` + `tnum`（shadcn 数据块同样用 `tabular-nums`）。`[推]`
   - 风险：Android 系统字族在部分 ROM 只有 400/700 两档，500 会回退或伪粗体；需在 `Ui.java` 做字重回退并在真机截图核对中英混排行高。
7. **动效压缩到 100–200ms，只动 opacity/translate/height**
   - 借什么：shadcn 进出场 150ms、Dialog 100ms、Sheet 200ms、Accordion 200ms `ease-out`，只动少数属性，把 reduced-motion 交给显式开关。`[核]`
   - 怎么落到自绘设置页：把现有 240–340ms 节奏收紧：按压 140ms、开关 180ms、分段滑块 180ms、诊断展开 200ms、帮助面板 220ms 进入/160ms 退出、提示条 180ms；统一 `PathInterpolator(0, 0, 0.2, 1)`（ease-out），`(0.16, 1, 0.3, 1)` 仅用于入场；键位下滑演示保留 520ms（教学内容而非过渡）；`areAnimatorsEnabled()` 为 false 或系统动画缩放为 0 时全部落终态（覆盖 design.md 原则 5）。
   - 风险：缩短后 60Hz 更利落但 120Hz 上的「高级感」可能变弱，需 60/120Hz 各测一次 `gfxinfo` p99 与肉眼对比；呼吸环保留但只改 alpha，避免持续重绘扩大脏区。
8. **空态与反馈的写作法：图标 + 一句事实 + 一个下一步**
   - 借什么：Empty 的 anatomy（32px 图标块 + 标题 + 描述 + 单一行动）与 Toast 的类型化（success/info/warning/error/loading + 可选 action）。`[核]`
   - 怎么落到自绘设置页：`DiagnosticsCard` 在无数据/查询失败时显示 Empty 式占位（图标 + 「暂时读不到诊断」 + 「重新查询」按钮），替代空白明细；`SnackbarView` 增加 `type` 枚举决定前置图标与强调色（success 绿点 / warning 黄 / error 红 / info 中性），文案沿用 design.md 的「状态 + 下一步」；提示条保持 3.2s 自动退场与可选「撤销/查看」动作。
   - 风险：411dp 宽度下一行放不下「图标 + 标题 + 描述 + 按钮」，空态需允许纵排并计入卡片自量高；新增图标要进 `VectorDrawable` 缓存，避免 `onDraw` 分配。
