# HeroUI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | HeroUI（2025-01-16 前名 NextUI；v3 为 2026-03 起的重写架构） |
| 维护方 | NextUI Inc.（HeroUI 团队，创始人 Junior García，GitHub org `heroui-inc`；YC S24 背景见公开报道，B 级） |
| 官方地址 | https://www.heroui.com · v2 文档 https://v2.heroui.com · https://github.com/heroui-inc/heroui · npm `@heroui/react` `@heroui/styles` |
| 研究日期 | 2026-12-28 |
| 覆盖版本 | v3 线 `@heroui/react` 3.2.9 / `@heroui/styles` 3.2.9（npm 2026-12-08）；v2 线 `@heroui/react` 2.8.9 / `@heroui/theme` 2.4.26（2026-01-29）；`heroui-native` 1.1.2 |
| 证据等级 | **A**：官网文档（design-principles、colors、button、animation）与官方 npm 包源码逐项核对，下文数值均可溯源；**B**：InfoQ 与公开检索（v3 发布时间、公司背景）；**推断**逐条标注。未找到 Linear 是官方灵感来源的表述 |

## 1. 身份与定位

- **是谁**：React 组件库，Apache-2.0，仓库 `heroui-inc/heroui`（原 `nextui-org/nextui`，默认分支已切到 `v3`）。GitHub 31.5k stars / 2.3k forks（2026-12-28 抓取）。
- **更名**：2025-01-16 官方博客宣布 NextUI → HeroUI，理由是避免被当作 Next.js 官方库、面向整个 React 生态（含 React Native）；scope `@nextui-org/*` → `@heroui/*`，更名本身无破坏性变更。
- **v3 重写**：2026-03 发布（InfoQ，B 级），自称 "ground-up rewrite"，一套设计系统覆盖 Web + Native；v3.0.3 补 Typography、v3.1.0 中文文档与 soft token、v3.2.0（2026-06-16）起按月 minor，最新 3.2.9。
- **规模**：v3 75+ Web 组件（21 个新增）+ `heroui-native` 37 个（InfoQ）；包内 `llms.txt` 列 89 条组件文档；官网首页称 "120+ Web & Native components"。v2 聚合包挂 49 个 `@heroui/*` 子包。
- **活跃度**：`@heroui/react` 周下载 1,217,985（npm API，2026-12-21~27）；v2 子包到 2026-03-07 仍有补丁发布。
- **商业模式**：开源组件 + 付费层（HeroUI Pro 模板、3 套 Premium themes、HeroUI Agents、HeroUI Chat），并押注 AI-native（MCP server、Agent Skills、`llms.txt`、`AGENTS.md`）。
- **生态位**：相对 shadcn/ui 的复制粘贴路线，自称 "not a copy-paste library"；v3 技术栈 = React 19 + Tailwind CSS v4 + React Aria Components，**去掉 Provider、去掉 framer-motion**；v2 = Tailwind + React Aria + framer-motion。
- 推断：HeroUI 走「默认即成品」路线，卖点是开箱审美 + 无障碍行为，而不是极致可换皮。

## 2. 设计哲学与核心理念

官方 v3 十条 Design Principles（heroui.com/docs/react/getting-started/design-principles，已联网核对），按对设计系统的杠杆排序：

1. **Semantic Intent Over Visual Style**：变体用语义命名（primary / secondary / tertiary / danger）取代视觉命名（solid / flat / bordered），明确注明借鉴 **Uber Base** 按钮层级。这是 v2→v3 最大的设计语言转向（v2 恰是 7 个视觉 variant）。
2. **Accessibility as Foundation**：基于 React Aria Components，声明 WCAG 2.1 AA；ARIA、键盘、读屏、焦点管理是底座而非附加项。
3. **Composition Over Configuration**：compound components（`Card.Header` / `Card.Content`），可重排、可省略，支持 named export 与点号两种写法。
4. **Progressive Disclosure**："Start simple, add complexity only when needed." 最小 props 可用，按需加层。
5. **Predictable Behavior**：全库统一 `sm` / `md` / `lg`、variant、className、data 属性与 API 形状。
6. **Separation of Styles and Logic**：`@heroui/styles`（CSS 变量 + BEM + 变体函数）与 `@heroui/react`（逻辑/无障碍）分包，样式可脱离 React 使用。
7. 其余四条：Type Safety First、Developer Experience Excellence、Complete Customization（CSS 变量 / BEM 改任意 slot）、Open and Extensible。

跨版本信条（官方原文）：
- v2 tagline："Beautiful, fast and modern React UI library"；简介 "helps you build **beautiful and accessible** user interfaces"。
- v3 色彩页："built around semantic intent, not visual abundance"；"Colors should communicate purpose and state first."
- 动效："Every animation has moved to CSS with no JavaScript runtime."（v3 对比表）；只动 `transform` / `opacity`；扩展 `motion-reduce`。
- 灵感来源：官方只点名 Uber Base；"Apple style" 仅见于缓动注释（`fast start, smooth stop - Apple style`）；**未找到 Linear 来源表述**。推断：整体观感（中性灰 + 单强调色 + 胶囊）接近 Linear/Vercel 一系当代 SaaS，但无官方背书。

## 3. 度量体系

**v2（源码 `default-layout.ts`，`@heroui/theme` 2.4.26）**

| 令牌 | 值 |
| :--- | :--- |
| fontSize tiny / small / medium / large | 0.75rem(12) / 0.875rem(14) / 1rem(16) / 1.125rem(18) |
| lineHeight 同上 | 1rem(16) / 1.25rem(20) / 1.5rem(24) / 1.75rem(28) |
| radius small / medium / large | 8px / 12px / 14px（Button 另有 none / sm / md / lg / full） |
| borderWidth small / medium / large | 1px / 2px / 3px |
| dividerWeight · disabledOpacity | 1px · 0.5 |
| hoverOpacity 亮 / 暗 | 0.8 / 0.9 |
| boxShadow sm/md/lg | 三层：`0 0 5px 2%` + `0 2px 10px 6%` + `0 0 1px 30%`；暗色末层改 `inset 0 0 1px rgba(255,255,255,.15)` |

- v2 Button：`sm` h-8(32) px-3 min-w-16 / `md` h-10(40) px-4 min-w-20 / `lg` h-12(48) px-6 min-w-24；gap 8/8/12；字号 tiny/small/medium；圆角随尺寸 small/medium/large。
- v2 Switch：`sm` 40×24 拇指 16 · `md` 48×28 拇指 20 · `lg` 56×32 拇指 24（选中偏移 16/20/24，按下时拇指横向拉长）。Card 内边距 p-3(12)，默认 radius lg(14px) + shadow md；Avatar sm/md/lg = 32/40/56。

**v3（`@heroui/styles` 3.2.9 `variables.css` / `theme.css`）**

| 令牌 | 值 |
| :--- | :--- |
| `--spacing` | 0.25rem(4px)，沿用 Tailwind spacing（gap-2=8, gap-3=12, p-4=16） |
| `--radius` | 0.5rem(8px) 基准；派生 xs 2 / sm 4 / md 6 / lg 8 / xl 12 / 2xl 16 / 3xl 24 / 4xl 32 px |
| `--field-radius` | `calc(var(--radius) * 1.5)` = 12px（字段/轨道比卡片更圆） |
| `--border-width` · `--field-border-width` | 1px · 0px（表单默认无边框） |
| `--disabled-opacity` · `--ring-offset-width` | 0.5 · 2px |
| Button `sm` / `md` / `lg` | 移动 h-9(36) / h-10(40) / h-11(44)；`md:` 断点起 h-8 / h-9 / h-10（**桌面反而更小**） |
| Button 横向 | px-3 / px-4 / px-6，gap-2，text-sm(14) + font-medium(500)，圆角 `rounded-3xl`（1.5rem，40dp 高时即胶囊） |
| Card | p-4(16) gap-3(12)，`border-radius: min(32px, var(--radius-3xl))` = 24px，带 surface 阴影 |
| Switch | 轨道 md 2.5rem×1.25rem(≈40×20)、sm 2rem×1rem(32×16)、lg 3rem×1.5rem(48×24)；拇指 md 1.375rem×1rem(≈22×16)（按 16px 根字号） |

- 一改全改：官方强调 8 个圆角档全部是 `--radius` 的整数倍，"defaults can change by just changing the `--radius`"。
- 网格：无自有栅格；Tailwind 断点（sm 640 / md 768 / lg 1024），**移动优先且移动尺寸更大**（触摸目标优先）。
- 推断：对 411dp 手机自绘页的启示是控件取移动档（36–44dp），不要照搬桌面压缩档。

## 4. 色彩与表面

**v2：语义角色 + 10 级色阶 + 斜杠透明度**
- 语义色：`background` `foreground` `divider` `focus` `overlay`，层叠内容面 `content1`–`content4`，基色 `default` `primary` `secondary` `success` `warning` `danger`；每个基色带 50–900（10 级）+ `DEFAULT` + `foreground`。
- 默认亮色：background `#FFFFFF`；foreground `#11181C`；divider `rgba(17,17,17,.15)`；focus `#006FEE`；content1–4 = `#FFFFFF` / zinc100 `#f4f4f5` / zinc200 `#e4e4e7` / zinc300 `#d4d4d8`。
- 默认暗色：background `#000000`（纯黑）；foreground `#ECEDEE`；content1–4 = zinc900 `#18181b` → zinc600 `#52525b`；divider `rgba(255,255,255,.15)`。
- 基色：default=zinc，primary=blue `#006FEE`，secondary=purple `#7828C8`，success=green `#17c964`，warning=yellow `#f5a524`，danger=red `#f31260`。暗色用 `swapColorValues()` 翻转色阶（50↔900），DEFAULT 仍落 500/400。
- opacity 变体：Tailwind 斜杠语法（`bg-primary/20`、`bg-default/40`、`text-default-700`）；实底前景由 `readableColor()` 自动取黑/白。

**v3：5 个基色 + OKLCH + color-mix 自动派生**
- 基色收敛为 `accent`（品牌；默认蓝 `oklch(0.6204 0.195 253.83)` ≈ `#0485f7`）、`default`（中性）、`success`、`warning`、`danger`；角色扩展为 background / surface（+secondary/tertiary）/ overlay / field / separator / border / segment / muted / link / focus / backdrop。
- 不再暴露大色盘、不再逐级手写 hex："Most colors in the system are derived automatically from a limited number of base values."
- 派生公式（`variables.css`）：hover = `base 90% + foreground 10%`；soft = `base 15% + transparent`；soft-hover 20%；soft-foreground = `base 70% + foreground 30%`；`--fill`（透明内嵌底色，用于轨道/次级字段）亮 = fg 4.5%、暗 = fg 9%。
- 亮色关键值：`--background oklch(0.9702 0 0)`（≈ `#f5f5f5`，不是纯白）；`--foreground = --eclipse oklch(0.2103 0.0059 285.89)`；`--surface` 白、surface-secondary `oklch(0.9524 0.0013 286.37)`、surface-tertiary `oklch(0.9373 0.0013 286.37)`；`--default oklch(94% 0.001 286.375)`；`--border oklch(90% 0.004 286.32)`；`--backdrop rgba(0,0,0,.5)`。
- 暗色关键值：`--background oklch(12% 0.005 285.823)`（蓝灰近黑，非纯黑）；`--surface oklch(0.2103 0.0059 285.89)`（比背景亮一层）；`--overlay` 同 surface，注释 "lighter for contrast"；`--default oklch(27.4% 0.006 286.033)`；`--border oklch(28% 0.006 286.033)`；`--backdrop rgba(0,0,0,.6)`；`--muted oklch(70.5% 0.015 286.067)`。danger 暗色 `oklch(0.594 0.1967 24.63)` 比亮色 `oklch(0.6532 0.2328 25.74)` **更暗**（靠 soft/hover 提亮）。
- 表面阴影（注释 "a 1px ring draws the edge, a 1px drop adds a little lift"）：亮 = `0 0 0 1px rgba(0,0,0,.04), 0 1px 2px rgba(0,0,0,.04)`；暗 = `0 0 0 1px rgba(255,255,255,.14), 0 1px 2px rgba(0,0,0,.4)`——暗色用 1px 半透明亮环而非投影勾边；overlay-shadow 亮色三层大扩散。
- 暗色策略：纯 CSS 变量，`.dark` / `[data-theme="dark"]` 重声明 + `color-scheme`；无 JS Provider；`data-vibrant-palette="true"` 可把 soft-foreground 提到 92% 基色。
- 推断：v2 是「高饱和糖果色 + 纯黑白」，v3 是「近白/近黑中性灰 + 单一高纯 accent（C≈0.195）」；由 10 级色阶转向「角色 × 状态派生」，方向更接近纸墨仪现有 token 思路。

## 5. 排版体系

- 字族：**不绑定字体、不打包字体**。v2 直接用 Tailwind 默认系统 UI 栈；v3 同样交给使用方（文档示例图标用 Gravity UI icons，code 用 `font-mono`）。
- v2 四档：tiny 12/16 · small 14/20 · medium 16/24 · large 18/28（字号/行高）；Button `font-normal`(400)，标题类组件 `font-semibold`。
- v3 Typography（3.0.3 新增）：`h1` 36/600/1.11 tight · `h2` 30/600/1.17 · `h3` 24/600/1.25 · `h4` 20/600/1.33 · `h5` 18/600/1.39 · `h6` 16/600/1.50 · `body` 16/400/1.75 · `body-sm` 14/400/1.50 · `body-xs` 12/400/1.25 · `code` 14 mono。标题一律 600 + `tracking-tight`；正文 400，行高 1.5–1.75。
- 控件排版：Button `text-sm`(14) + `font-medium`(500)；Card title `text-sm leading-6 font-medium`，description `text-sm leading-5 text-muted`；行内代码 `rounded-md bg-default px-1.5 py-0.5 font-mono text-sm`。
- 推断：16/14/12 三级正文骨架 + 标题 600 收紧字距可借；h1 36px 不会出现在 411dp 设置页，借比例不借绝对字号。

## 6. 组件语法

- **v2 组件清单**（`@heroui/react` 2.8.9，49 个 `@heroui/*` 子包）：accordion、alert、autocomplete、avatar、badge、breadcrumbs、button、calendar、card、checkbox、chip、code、date-input/picker、divider、drawer、dropdown、form、image、input、input-otp、kbd、link、listbox、menu、modal、navbar、number-input、pagination、popover、progress、radio、scroll-shadow、select、skeleton、slider、snippet、spacer、spinner、switch、table、tabs、textarea、toast、tooltip、user。
- **v2 Button 变体**（7 视觉 variant × 6 color × 3 size，默认 solid / default / md）：`solid`、`bordered`、`light`、`flat`、`faded`、`shadow`、`ghost`；另有 `radius` none/sm/md/lg/full、`fullWidth`、`isDisabled`（`data-disabled` + opacity .5 + pointer-events-none）、`isLoading`（`data-loading` + Spinner，`spinnerPlacement`）、`isIconOnly`、`disableRipple`、`disableAnimation`；状态属性 `data-hover` / `data-focus` / `data-focus-visible` / `data-pressed` / `data-loading`。
- **v2 variant 的实质**（源码 `colorVariants`）：solid = 实底 + 反色字；bordered = 2px 边框 + 透明底 + 同色字；flat = `bg-{c}/20` + `text-{c}-600`；faded = `border-default bg-default-100` + 彩色字；light = 透明底 + 彩色字（hover `bg-{c}/20`）；shadow = 实底 + `shadow-lg shadow-{c}/40`；ghost = 2px 边框，hover 变反色实心。推断：这是「色彩浓度」七档，靠颜色叠层而非意图区分。
- **v3 Button 变体**（7 语义 variant，默认 `primary`）：`primary`、`secondary`、`tertiary`、`outline`、`ghost`、`danger`、`danger-soft`；`size` sm/md/lg；`isIconOnly`、`fullWidth`、`isPending`（`data-pending`）。实现是 CSS 自定义属性四件套 `--button-bg / -bg-hover / -bg-pressed / -fg`，变体只换变量。官方层级：**Primary 每上下文 1 个、Secondary 可多个、Tertiary 用于取消/跳过、Danger 用于破坏性操作**。
- **v3 组合语法**：compound components + 点号（`Card.Header` / `Card.Title` / `Card.Description` / `Card.Content` / `Card.Footer`；`Accordion.Item` / `Trigger` / `Panel`），无 Provider；共享零件 `Label` / `Description` / `FieldError`；BEM 类（`.button--primary`、`.card__header`）与 `data-slot` 属性（`data-slot="toast"`、`"sheet-overlay"` 等）作为样式钩子。
- **v3 Card 变体**用「显著度」而非视觉描述：`transparent`（无底无影）/ `default`（bg-surface）/ `secondary`（bg-surface-secondary，无阴影）/ `tertiary`（bg-surface-tertiary，无阴影）。
- **v3 组件面**（`llms.txt` 89 条）：新增/重做 Typography、TextField、Sheet、ColorPicker 系列、ToggleButton(Group)、Surface、EmptyState、Toolbar、TagGroup、Meter、ScrollShadow、Disclosure(Group)；移除了 `Image`（改用原生元素），`Navbar` 暂缺（社区反馈）；v2 的 `useSwitch` / `useInput` 等 hooks 与 `HeroUIProvider` 一并移除。
- 通用状态词法：hovered / pressed / focused / focus-visible / disabled / selected / pending / expanded / entering / exiting，全用 data 属性暴露给 CSS 与测试。

## 7. 动效规律

**v2（framer-motion，`@heroui/framer-utils` 源码）**
- 缓动常量：`ease [0.36,0.66,0.4,1]`、`easeIn [0.4,0,1,1]`、`easeOut [0,0,0.2,1]`、`easeInOut [0.4,0,0.2,1]`；`spring [0.155,1.105,0.295,1.12]`、`softSpring [0.16,1.11,0.3,1.02]`、`springOut [0.57,-0.15,0.62,0.07]`。
- 默认：进入 `0.2s easeOut`，退出 `0.1s easeIn`（**出比入快一倍**）。
- 浮层主配方 `scaleSpringOpacity`（Popover / Dropdown / Tooltip / Select）：初始 `opacity 0, scale(0.8)` → 进入 `spring, bounce 0, duration 0.3` 到 `scale(1), opacity 1` → 退出 `easeOut 0.15s` 到 `scale(0.96), opacity 0`；`transform-origin` 取 trigger 锚点。
- Modal：内容 `scaleInOut`（scale/opacity `0.4s ease`，位移 y 用 `spring bounce 0 duration 0.6`；退出 `0.3s ease` 到 `--scale-exit`），遮罩 `fade`（0.4s 进 / 0.3s 出）。
- Switch：拇指 `transition-all`（Tailwind 默认 150ms），轨道 `transition-background`；按下时拇指横向拉长并前移。Tabs 指示条 `transition-[left,top,width,height] 250ms ease-out`（动的是布局属性）。
- Ripple：`duration = clamp(0.01 × size, 0.2, size > 100 ? 0.75 : 0.5)`，`scale(0)→scale(2)`、`opacity 0.35→0`，颜色 `currentColor`。按下整体 `scale(0.97)`。
- 降级：全组件 `motion-reduce:transition-none`；`disableAnimation`。Tooltip `delay 0 / closeDelay 500ms`。

**v3（纯 CSS，`@heroui/styles` 3.2.9）**
- Button：`transform 250ms var(--ease-smooth)`（= `ease`）、`background-color 100ms ease-out`、`box-shadow 100ms ease-out`；按下 `scale(0.97)`（sm 0.98 / lg 0.96）。
- 浮层：进入 `heroui-overlay-enter-90 150ms ease`（opacity 0 + `scale(0.9)` → 1），退出 `heroui-overlay-exit 100ms ease`（→ `scale(0.95)` + opacity 0）；Modal 内容从 `scale(1.05)` 淡入 `250ms ease-out-quad`、退出 100ms；遮罩 fade-in 150ms / fade-out 100ms。Tooltip `--tooltip-delay 1500ms`、`--tooltip-close-delay 500ms`。
- Switch：拇指 `inset-inline-start 300ms var(--ease-out-fluid)`（`cubic-bezier(0.32, 0.72, 0, 1)`，注释 "fast start, smooth stop - Apple style"），背景 200ms ease-out；轨道背景 250ms。
- Tabs 指示条 150–250ms；Accordion / Disclosure 200–250ms；Skeleton shimmer 2s linear；Spinner 0.75s linear；Toast 150–350ms。
- 性能铁律（`overlay-motion.css` 注释）：keyframes **只动 opacity 与 transform**，不用 `filter/blur`（中端机一次 filter pass 常比 100–250ms 动画还长，导致浮层延迟出现、动画被跳过）；keyframe 内写死字面量（WebKit 下 `var()` 会让动画上不了合成器）；两个端点都显式给出才可插值。
- 降级：`motion-reduce:` 必须写在 `transition` 之后（特异性覆盖）；同时支持 `@media (prefers-reduced-motion: reduce)` 与 `[data-reduce-motion="true"]`；Framer Motion 侧用 `useReducedMotion()`，时长置 0。

## 8. 信息密度与信息架构

- 密度取向：**中等偏松的消费级/SaaS 留白**。Card p-4(16) gap-3(12)；按钮 h-10 px-4；表单行默认 h-10；移动端控件比桌面大 2–4dp。
- 卡片化：Card 是唯一通用容器原语，4 档显著度（transparent/default/secondary/tertiary）+ 复合槽位（Header/Title/Description/Content/Footer），没有 v2 那套 `shadow` × `radius` × `isBlurred` 参数矩阵。
- 层级靠「表面分层」：background（页面）→ surface（卡片）→ surface-secondary/tertiary（嵌入/强调）→ overlay（浮层，暗色下比 surface 更亮），而非加粗边框。
- 导航：v2 有 Navbar / Breadcrumbs / Tabs；v3 的 Navbar 暂缺，Tabs 用 `TabList/Tab/TabPanel` + `aria-label`。导航不是强项。
- 渐进披露是官方原则：Accordion / Disclosure / Dialog / Sheet / Drawer 收复杂度；表单字段固定三件套 Label / Description / FieldError。
- 推断：HeroUI 没有 Ant Design 式高密度后台语法；「卡片 + 分段 + 开关 + 渐进披露」适合设置页，列表/表格密度需自定。

## 9. 可访问性

- 基座：React Aria Components（Adobe）。官方声明 WCAG 2.1 AA；ARIA、键盘导航、读屏、焦点管理、国际化由 React Aria 提供，HeroUI 负责外观。
- 焦点环：v2 `focus-visible:outline-2 outline-focus outline-offset-2`（`focus` 默认 = primary 蓝，可配置）；v3 `focus-ring` = `ring-2 ring-focus` + `--ring-offset-width: 2px`（环外 2px 背景色隔离），字段版 `focus-field-ring` 无 offset；`invalid-field-ring` 非聚焦 1px danger 描边、聚焦 2px danger 环。
- 禁用：opacity `0.5` + `pointer-events: none` + `aria-disabled` / `disabled`；v3 统一走 `status-disabled` 工具类。
- 状态与语义：Button `role="button"`、Space/Enter、`onPress`（覆盖 pointer 按下—拖出取消—抬起）；Switch 用隐藏 `<input>` + `aria-checked`；交互态以 data 属性暴露（`data-pressed` / `data-focus-visible` / `data-selected` / `data-pending` / `aria-expanded`）。
- 触摸：移动端尺寸更大（Button 40 vs 桌面 36）；按下态有 0.97 缩放而非仅变色；Tooltip 不承载关键信息（只 hover，触摸端不可达）。
- 动效：双通道降级（系统媒体查询 + `data-reduce-motion` 应用内开关），JS 动效同样要求读 `useReducedMotion`。
- 对比度（自算，OKLCH→sRGB 换算官方 token，未用官方工具复核）：暗色正文 `#fcfcfc` on `#060607` = 19.8:1；亮色正文 `#18181b` on `#f5f5f5` = 16.3:1；但 v3 默认 `--accent-foreground`(snow) on accent = **3.59:1**，snow on danger 亮 = **3.48:1**、暗 = **4.35:1**（14px 按钮文字低于 AA 4.5:1，只满足大文本/非文本 3:1）；亮色 muted `#71717a` on background `#f5f5f5` = **4.43:1**（on 纯白 surface 4.83:1）。v2 默认白字 on primary `#006FEE` = 4.66:1。推断：「声明 AA」不等于每个默认 token 对都过 4.5:1，使用方需自测。

## 10. 反模式

- **用视觉形容词命名 variant**，或把 v2 的 7 个视觉 variant 心智带进 v3（v3 已改为语义 variant，且两者不能共存）。
- **一个上下文多个 Primary**（官方变体表：Primary "1 per context"）；**用 accent 装饰**（官方："Accent should be used intentionally and sparingly. Overuse reduces its impact and can harm visual hierarchy."）。
- **组件层写死前景色**（官方："Foreground colors should never be hard-coded at the component level."）；**暴露大而全 raw palette** 让人手调（v3 改为有限基色自动派生）。
- **用 JS 运行时 / 滤镜 / 布局属性做动效**：v3 移除 framer-motion、浮层禁用 filter keyframe、文档要求优先 transform/opacity、避免 left 等触发布局的属性。（注：v3 自己的 Tabs 指示条仍过渡 `left/top/width/height`，是源码可见的不一致点。）
- **让关键交互依赖 hover**（Tooltip 在触摸端不可达）；**忽略 motion-reduce 声明顺序**（必须在 transition 之后才覆盖）。
- **照 v2 习惯接 v3**：v3 无 Provider、无 framer-motion、无 `@heroui/theme` 插件写法（`heroui()` + `hero.ts` 删除）、无 `Image`、`Navbar` 暂缺。
- 色彩只负责好看、不承担状态与语义（"Colors should communicate purpose and state first."）。

## 11. 工程代价

- **包体积（npm unpacked）**：`@heroui/react` 3.2.9 为 2.61 MB，直接依赖 3 个（`@heroui/styles`、`tailwind-variants`、`input-otp`）；peer 含 `react-aria-components ^1.23`（1.23.0 约 7.4 MB unpacked）、`tailwindcss >=4`、`react >=19`。`@heroui/styles` 3.2.9 约 1.06 MB。v3.0.3 官方称传递依赖减少约 90%（InfoQ）。
- **v2 体积**：`@heroui/react` 2.8.9 只是 42 KB 聚合壳，挂 49 个 `@heroui/*` 子包；`@heroui/theme` 2.4.26 约 2.37 MB；framer-motion 运行时约 11 MB unpacked（LazyMotion 按需加载 `domAnimation`）。
- **构建耦合**：v3 需要 Tailwind CSS v4（`@import "tailwindcss"; @import "@heroui/styles";`）与 BEM 覆盖；样式在构建期生成，无运行时 CSS-in-JS（v2 起即如此）。
- **可移植性**：v3 样式层框架无关（CSS 变量 + BEM 类 + `buttonVariants()` 可用于 Vue/Svelte/原生 HTML），但无障碍与交互行为绑死 React Aria；`heroui-native` 1.1.2 需要 React Native 0.81+、react-native-reanimated 4、gesture-handler、Uniwind（Tailwind for RN）。
- **迁移**：v2/v3 不能共存于同一项目；官方给全量/增量迁移指南 + migration MCP server。
- 对自绘 Canvas 的启示：**没有一行代码可直接搬**；可搬的是 token 结构、派生公式、动效规格——全是数值，适合固化进 Palette / Ui 常量层。

## 12. 审美取向

- **一句话**：「默认即成品」的当代 SaaS 组件美学——近白/近黑中性灰底、单一高纯 accent 蓝、胶囊按钮、1px 环线轻影。
- **三个关键词**：Soft-neutral（柔和中性）· Pill-rounded（胶囊圆角）· Quiet elevation（安静层叠）。
- **一眼认出**：40dp 高的 `rounded-3xl` 胶囊按钮 + 按压缩放 0.97；白 surface 卡片只有 1px 环 + 1px 轻影（无重描边）；暗色用 14% 白内环勾边、近黑带蓝灰；浮层 150ms 从 scale 0.9 淡入、100ms 缩到 0.95 淡出；Switch 拇指 300ms 苹果式缓出；标题 600 + tracking-tight。

## 13. 对下滑快捷键设置页的可借鉴清单

**1. 语义动作层级（每上下文一个 Primary）**
- 借什么：v3 用 primary / secondary / tertiary / danger-soft 表达意图，且 Primary 每上下文只 1 个。
- 怎么落到自绘设置页：给 `PillButton` 加 `Role { PRIMARY, SECONDARY, TERTIARY, DANGER_SOFT }`；诊断卡「重新查询」= PRIMARY、「复制诊断」= SECONDARY，帮助面板底部外链 = TERTIARY，Snackbar 操作不抢主色。
- 风险：当前没有破坏性操作，`DANGER_SOFT` 可能永不出现；先把 role 映射到既有 primary / muted / accentSoft 三档，别为凑齐变体造按钮。

**2. 派生 token 代替手写 shade（color-mix 公式）**
- 借什么：v3 的 hover = 90/10、soft = 15%、soft-foreground = 70/30、fill = fg 4.5%（亮）/ 9%（暗）、soft-hover 20%。
- 怎么落到自绘设置页：`Palette.java` 用 OKLCH 计算 `accentSoft`、`accentLine`、`primaryPressed`、`rowPressed`，删手写 hex；补充 `PaletteTest` 契约：强调底上文字、muted on bg 两组。
- 风险：OKLCH 混合亮度非线性，须逐对复算；必须在构造/换肤时预计算为 ARGB int，不进 `onDraw`。

**3. 1px 环 + 1px 轻影的 surface，暗色改用 14% 白环**
- 借什么：v3 `--surface-shadow` 亮 `0 0 0 1px rgba(0,0,0,.04) + 0 1px 2px rgba(0,0,0,.04)`；暗 `0 0 0 1px rgba(255,255,255,.14) + 1px 暗投影`。
- 怎么落到自绘设置页：CardLayout 亮色先描 1px 纸边再叠现有 1.5dp 投影；暗色改为 1px 半透明亮环、去掉阴影层，降低暗色滚动 GPU 开销。
- 风险：`setShadowLayer` 走离屏层，120Hz 滚动昂贵——仅用于亮色静态卡片或预渲染 Bitmap；暗色去投影会改变纸墨仪现有观感，需截图对比。

**4. 圆角幂次体系（一个基准派生全部圆角）**
- 借什么：v3 以 8px 为 `--radius` 基准 ×0.25…×4 得 2/4/6/8/12/16/24/32，field 半径 = 1.5×；改一个数全体系联动。
- 怎么落到自绘设置页：`Ui.java` 增 `radius(step)`（基准 8dp）：键帽 0.75×=6dp、按钮/分段 1.25×=10dp、卡片 2.5×=20dp、帮助面板顶 3×=24dp、浮层 2×=16dp；所有 `drawRoundRect` 只读它。
- 风险：20dp 卡片是纸墨仪品牌特征，不能照搬 24dp；分数 dp 要取整防虚边；涉及全部自绘类，需逐屏验收。

**5. 按压 = 0.97 缩放 + 100ms 底色，只动 transform / opacity**
- 借什么：v3 `.button:active { scale(0.97) }`（sm 0.98 / lg 0.96）、底色 100ms 过渡、transform 250ms，只动合成器友好属性。
- 怎么落到自绘设置页：PillButton、键帽、分段块、操作行按下时底形缩放 0.97 + 底色 100ms 过渡，抬起 250ms 回弹；`ValueAnimator.areAnimatorsEnabled()` 为 false 时跳过缩放直接切底色。
- 风险：Canvas 整体 scale 会让文字重采样发虚——只缩底形几何、文字最后画不缩放；键位图缩放会破坏「真实比例」直觉，只给按钮/分段。

**6. 浮层进出比与 300ms 拇指 fluid 曲线**
- 借什么：浮层进 150ms `scale .9→1`、出 100ms `→.95`（出比入快）；Modal 内容 250ms `1.05→1`；Switch 拇指 300ms `cubic-bezier(.32,.72,0,1)`（Apple 风格）；Tabs 指示条 250ms。
- 怎么落到自绘设置页：`Ui` 增 `EASE_OUT_FLUID(0.32,0.72,0,1)` 给开关（240→300ms）与分段滑块；Snackbar 改 进 150ms（0.96→1 + fade）/ 出 100ms；诊断卡展开 260ms / 收起 180ms；帮助面板退出 240→200ms。
- 风险：现有 `(0.2,0,0,1)` 已调过，替换要重测；浮层起点缩放让小字先糊后清——文本层只 fade 不 scale；120Hz 用 Choreographer 帧时间插值，避免固定步长。

**7. 可访问性硬契约：焦点环、禁用 50%、双通道减动效、状态词法**
- 借什么：v3 `focus-ring` = 2px 环 + 2px offset、`status-disabled` opacity .5、data 状态词法、`prefers-reduced-motion` + `data-reduce-motion` 双通道；反例是 v3 默认 accent 底白字自算仅 3.59:1、danger 底 3.48–4.35:1，不可照抄。
- 怎么落到自绘设置页：自绘 View 在 `onFocusChanged` 画 2dp primary 焦点环（offset 2dp）；禁用一律 alpha 50%；外观区加「减少动态效果」开关并与系统设置取或；把 pressed/disabled/selected/checked 映射到 `AccessibilityNodeInfo` 与 `stateDescription`；强调底上文字继续用现有深色 `primaryFg`。
- 风险：手机键盘焦点导航使用率低，但 Switch Access / 外接键盘 / TalkBack 需要；新增一行偏好会多一行；`PaletteTest` 要加「primaryFg on primary 亮暗 ≥ 4.5」。

**8. 槽位化卡片（Header / Title / Description / Content / Footer）**
- 借什么：v3 Card 的 5 个固定槽位 + 4 档显著度（transparent / default / secondary / tertiary），用「显著度」而非「有没有阴影/圆角」表达层级。
- 怎么落到自绘设置页：给 CardLayout 定义 5 个测量/绘制槽位（抽象方法或布局常量）：诊断卡、偏好卡 = default，帮助面板内分组 = transparent 嵌套；状态异常用「警告显著度」（soft 底 + 警告描边）而非改结构。
- 风险：整卡一次 `onDraw` 已很快，槽位抽象过度会变成伪组件框架；只落为布局约定与常量，不新增 View 层级（守住首屏 25 个 View 红线）。

## 14. 证据边界

- 已核对（A）：官网 design-principles / colors / button / animation 页；npm 官方包 `@heroui/theme` 2.4.26、`@heroui/styles` 3.2.9、`@heroui/react` 3.2.9 内置 docs、`@heroui/framer-utils`、`@heroui/switch`、`@heroui/modal`、`@heroui/popover`、`@heroui/tooltip`、`@heroui/ripple`。
- 自算：第 9 节对比度由官方 OKLCH token 换算 sRGB 后按 WCAG 2.x 公式算出，未用官方工具复核。
- 未核实（B）：v3 的 2026-03 发布日期、v3.0.3/3.1.0/3.2.0 内容节点、YC/融资细节来自 InfoQ 与公开检索；「Linear 灵感」无官方出处。
- 未覆盖：v3 全部 89 个组件只抽查 Button / Card / Switch / Modal / Popover / Tooltip / Typography；`heroui-native` 仅读 package.json 与 README。
