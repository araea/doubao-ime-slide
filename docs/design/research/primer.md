# GitHub Primer 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Primer（GitHub Design System）：Primer Product UI · Primer Brand UI · Primer Primitives · Octicons · Primer Accessibility |
| 维护方 | GitHub（开源，MIT；GitHub `primer` 组织；Primer Mobile 等个别资产仅内部） |
| 官方地址 | https://primer.style · https://primer.github.io/design · https://github.com/primer/primitives · https://github.com/primer/react · https://github.com/primer/octicons |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**：官方文档原文 + 官方仓库浅克隆（`primer/primitives`，最新提交 2026-12-23）+ npm 官方制品（`@primer/primitives@11.10.1` 等）逐项核对；对比度为按 WCAG 2.x 公式对官方 token 实算；标「推断」者为研究者判断，标「未核对」者为未获一手原文 |
| 快照版本 | `@primer/primitives` 11.10.1 · `@primer/react` 38.50.0 · `@primer/css` 22.3.5（KTLO）· `@primer/octicons-react` 19.44.0 · `@primer/react-brand` 0.83.0（experimental） |
| 生态体量 | npm 周下载：primitives ≈12.3 万、css ≈7.3 万、react ≈6.1 万；仓库页：primitives ★429 / fork 71，react ★4.0k / fork 789 |

## 1. 身份与定位

「The design system for GitHub.」——面向开发者的生产力平台设计系统，所有公开产物围绕 **token → Web 组件 → 指南** 展开，原生移动端没有公开实现。

| 层 | 产物（核实） | 状态 / 事实 |
| :--- | :--- | :--- |
| Primitives | `@primer/primitives`：`src/tokens` 下 JSON5 → Style Dictionary（`scripts/buildTokens.ts`）→ CSS variables / JSON / Figma 变量 | 11.10.1；14 套主题；三层 `base / functional / component`；令牌带 `org.primer.figma`、`org.primer.llm`、`org.primer.overrides` 扩展 |
| Product UI | `@primer/react`（文档站 62 个组件页）、`@primer/view_components`（Rails）、`@primer/css`（仅工具类，README 标 "KTLO mode"）、Octicons | 公开主战场；Accessibility 独立成栏目 |
| Brand UI | `@primer/react-brand` + `@primer/brand-primitives`：Mona Sans / Hubot Sans、营销组件 | README 自标 "status: experimental"；0.83.x |
| Mobile | 「Primer Mobile (internal only): UI components used to design for GitHub's native mobile platforms.」（Figma libraries 页原文） | 仅内部 Figma 库，无公开代码 |
| 文档站 | primer.style 分 Product / Brand UI / Octicons / Accessibility / Brand Toolkit；旧指南在 primer.github.io/design | 2026-12 仍在更新（Noto Sans Backtick Fix 等 11.10.0 变更） |

## 2. 设计哲学与核心理念

官方 Primer Design 指南四条（primer.github.io/design/guides/introduction 原文要点）：

1. **A cohesive experience**：全球受众背景、能力、设备各异，熟悉且一致的范式降低学习成本；不一致的隐喻制造困惑。
2. **Inclusive and accessible design**：可访问性必须从起点进入，它同时决定设计、行为与实现；事后补做是艰难的改造。
3. **Responsive design**：重排到不同屏幕与缩放级别本身就是可访问性要求；按设备形态与用户偏好做适配。
4. **Design for efficiency**：GitHub 是生产力平台，Primer 鼓励 flow、focus、speed、compactness——减少摩擦但不牺牲可访问性。

**Zen of GitHub**（官方 14 条箴言，摘 6 条）："Anything added dilutes everything else" · "Practicality beats purity" · "Favor focus over features" · "Design for failure" · "Responsive is better than fast" · "Encourage flow"。

其他被核实的硬理念：
- **Accessible by default**：色彩令牌默认满足 WCAG AA（正文 4.5:1、大字/UI 3:1），写入 `DESIGN_TOKENS_GUIDE`；「accessible by default」四字原文未在单一官方页核对到，是官方规范的一致表述。
- **只用语义令牌**：DESIGN_TOKENS_GUIDE 首条 "Never use raw values (hex, px, etc.). Only use semantic tokens."；base 永不被直接使用，component 令牌优先让位于 functional。
- **可破坏但给安全出口**：React 哲学 "Assume that people will break the rules, provide safe ways for them to do so."
- **「content-first」**：未在官方指南核对到该原文条目；最接近的是 Design for efficiency 与 Content 规范（sentence case、祈使动词、错误 = 指令 + 约束）。
- **推断**：整体是「约束先行的开发者工具美学」——先定 token 契约与对比度下限，再谈表现。

## 3. 度量体系

| 维度 | 现行 token 与值（核实，`@primer/primitives@11.10.1`） |
| :--- | :--- |
| 基准 | 4px 网格；`--base-size-2/4/6/8/12/16/20/24/28/32/36/40/44/48/64/80/96/112/128`（含 2px 微调步；20/28/36/44 为现行版本已有） |
| 间距（functional） | `--space-xxs` 2 / `xs` 4 / `sm` 8（默认） / `md` 12 / `lg` 16 / `xl` 24；stack gap/padding：condensed 8 / normal 16 / spacious 24 |
| 旧 `sx` 0–12 刻度 | 0, 4, 8, 16, 24, 32, 40, 48, 64, 80, 96, 112, 128 px（迁移文档逐项映射到 `--base-size-N`） |
| 圆角 | `--borderRadius-small` 3 / `medium` 6（= `default`） / `large` 12 / `full` 9999 px |
| 描边 | thin 1 / thick 2（focus 必须 2px） / thicker 4 px |
| 控件高度 | `--control-{xsmall,small,medium,large,xlarge}-size` = 24 / 28 / 32 / 40 / 48 px |
| 触控最小目标 | `--control-minTarget-fine` 16px、`coarse` **44px**；coarse 指针下 controlStack auto gap 12px（fine 8px） |
| 断点 | xsmall 320 / small 544 / medium 768 / large 1012 / xlarge 1280 / xxlarge 1400 px |
| z-index | base 0–600 + 8 个语义层：behind, default, sticky, dropdown, overlay, modal, popover, skipLink |

**纠偏**：任务简报里的「borderRadius small 6 / medium 12」比现行 token 错一级——6 是 medium/default，12 是 large；「spacing scale 0–12」是旧 `sx` 的序号刻度，现行 primitives 用字面像素名（`--base-size-16`）与 `--space-xxs…xl` 六级。

## 4. 色彩与表面

**Base 色阶（核实）**：`neutral` 0–13 共 14 阶（早期版本叫 `gray`，`removed.json` 仍见 `auto.gray.*`）；彩色 8 个色相 `blue / green / yellow / orange / red / purple / pink / coral`，各 0–9（0 最浅、9 最深）；另有特殊值 `black / white / inset / transparent`。亮色 neutral：0 `#FFFFFF`、1 `#F6F8FA`、2 `#EFF2F5`、3 `#E6EAEF`、4 `#E0E6EB`、5 `#DAE0E7`、6 `#D1D9E0`、7 `#C8D1DA`、8 `#818B98`、9 `#59636E`、10 `#454C54`、11 `#393F46`、12 `#25292E`、13 `#1F2328`；暗色反相：1 `#0D1117`、2 `#151B23`、3 `#212830`、4 `#262C36`、5 `#2A313C`、6 `#2F3742`、7 `#3D444D`、8 `#656C76`、9 `#9198A1`、10 `#B7BDC8`、11 `#D1D7E0`、12 `#F0F6FC`。

**三层语义**：`base`（原始色阶，禁止直接使用）→ `functional`（`fgColor` / `bgColor` / `borderColor` / `control` / `button` / `focus` / `overlay` / `shadow` / `data-vis-*` / `selection` / `display` / `syntax` / `border`）→ `component`（27 个文件：button, card, focus, label, header, menu, overlay, tooltip, timelineBadge…；Figma 分组标 "component (internal)"，官方要求优先用 functional）。

**命名**：`--fgColor-{role}`、`--bgColor-{role}-{emphasis|muted}`、`--borderColor-{role}-{emphasis|muted}`、`--button-{variant}-{property}-{state}`、`--control-{property}-{state}`；role 含 accent, danger, success, attention, open, closed, done, draft, severe, sponsors, upsell, neutral, muted, disabled, onEmphasis, inverse, link, black, white, transparent, translucent。早期版本的 `canvas.*` 命名（CHANGELOG 前段仍见 `canvas.default`、`canvas subtle` 条目）现已统一为 `bgColor-*`。

| 语义 token | 亮色 | 暗色 | 说明 |
| :--- | :--- | :--- | :--- |
| `bgColor-default` | `#ffffff` | `#0d1117` | 页面底 |
| `bgColor-muted` | `#f6f8fa` | `#151b23` | 次级底 / 控件底 |
| `bgColor-inset` | `#f6f8fa`（= muted） | `#010409` | 凹区 |
| `bgColor-emphasis` | `#25292e` | `#3d444d` | 强强调底 |
| `fgColor-default` | `#1f2328` | `#f0f6fc` | 正文（暗色非纯白） |
| `fgColor-muted` | `#59636e` | `#9198a1` | 次文 |
| `fgColor-accent` | `#0969da` | `#4493f8` | 链接 / 选中 / focus |
| `fgColor-danger` / `success` / `attention` | `#d1242f` / `#1a7f37` / `#9a6700` | `#f85149` / `#3fb950` / `#d29922` | 语义前景 |
| `borderColor-default` / `emphasis` | `#d1d9e0` / `#818b98` | `#3d444d` / `#656c76` | 装饰 / 控件边界 |
| `button-primary-bgColor-rest` | `#1f883d`（= success-emphasis） | `#238636`（= success-emphasis） | 主按钮随主题取 success-emphasis |
| `focus-outline-color` | `#0969da` | `#4493f8`（dark-dimmed 特调 `#478be6`） | 2px solid |

**对比度策略（按官方 token 实算，WCAG 2.x 公式）**：正文 15.80（亮）/ 17.39（暗）；次文 5.74 / 6.50；accent 5.19 / 6.11；danger 5.24 / 5.65；success 5.08 / 7.45；attention 4.87 / 7.50；主按钮白字 4.52 / 4.63（亮色压线 AA）；装饰边框 1.43 / 1.92（非文本，不承担识别）；控件强调边框 3.24 / 3.26；High Contrast 正文 20.54、边框 8.70 / 10.88；dark-dimmed 正文 10.28（官方称其有意低对比）。

**中性阶分工（color-usage 原文）**：背景用 0–5；边框/分隔用 6–7；**交互控件边框最低 step 8**（`#818B98` / `#656C76`，对 `bgColor-muted` ≈3.2:1）；文字/图标用 9–10；HC 主题背景 2–7、边框 10、文字 11–13，目标「多数文字与交互元素 ≥7:1」。注意：默认控件边框 `control-borderColor-rest` 实际引用 `borderColor-default`（1.34 / 1.76:1），需要明确边界时用 `control-borderColor-emphasis`。

**主题**：14 套 = light / dark × {default, high-contrast, tritanopia, protanopia-deuteranopia, 及 HC 组合} + dark-dimmed（含 HC）；变体通过 `org.primer.overrides` 在语义令牌上按主题改引用，不需重写全套。暗色策略：中性阶反相使 functional token 跨模式复用；彩色前景整体提亮（accent `#0969da→#4493f8`、danger `#d1242f→#f85149`、success `#1a7f37→#3fb950`）；正文不用纯白而用 `#f0f6fc`；边框由 `#d1d9e0` 提到 `#3d444d`。文档 color-usage 仍写 "nine themes"，落后于仓库实际 14 套。

**表面与阴影**：`shadow-resting-{xsmall,small,medium}`、`shadow-floating-{small…xlarge}`、`shadow-inset`。亮色 `floating-small` = `0 0 0 1px #d1d9e040, 0 6px 12px -3px #25292e0a, 0 6px 18px 0 #25292e1f`；暗色 = `0 0 0 1px #3d444d, 0 6px 12px -3px #01040966, 0 6px 18px 0 #01040966`——浮层靠 1px ring + 阴影，静置表面靠 1px 描边，不堆投影。

## 5. 排版体系

- **字族（核实）**：`--fontStack-sansSerif` = `"Mona Sans VF", -apple-system, BlinkMacSystemFont, "Segoe UI", "Noto Sans Backtick Fix", "Noto Sans", Helvetica, Arial, sans-serif, "Apple Color Emoji", "Segoe UI Emoji"`（`sansSerifDisplay` / `system` 同栈）；`--fontStack-monospace` = `ui-monospace, SFMono-Regular, SF Mono, Menlo, Consolas, Liberation Mono, monospace`。Brand：`Mona Sans`（正文）+ `Hubot Sans`（alt/展示）+ `Mona Sans Mono`。
- **Base**：字号 12 / 14 / 16 / 20 / 32 / 40 px（0.75 / 0.875 / 1 / 1.25 / 2 / 2.5 rem）；行高 1.25 tight / 1.375 snug / 1.5 normal / 1.625 relaxed / 1.75 loose；字重 300 / 400 / 500 / 600（令牌无 700）。

| 复合样式 | 字号 / 行高 / 字重 | 用途 |
| :--- | :--- | :--- |
| Display | 40 / 1.375 / 500 | 品牌过渡大标题（窄屏降到 Title large） |
| Title large / medium / small | 32 / 1.5 / 600 · 20 / 1.625 / 600 · 16 / 1.5 / 600 | 页面 / 区块标题 |
| Subtitle | 20 / 1.625 / 400 | 分区副标题 |
| Body large / medium / small | 16 / 1.5 / 400 · **14 / 1.5 / 400（默认 UI 正文）** · 12 / 1.625 / 400 | 正文；small 行高与 medium 同高 20px |
| Caption | 12 / 1.25 / 400 | 仅限单行，官方注明多行不达可访问性要求 |
| Code block / inline | 13 / 1.5 / 400 mono · 0.9285em mono | 代码与数据 |

- **规则**：rem 支持缩放；行高无单位且对齐 4px 网格；用 shorthand 令牌同步 size/weight/line-height；强调靠字重/语义标题而非颜色；默认左对齐、右不齐；行长约 ≤80 字符；窄屏降一级（title-large → title-medium）；字重引用变量而非硬编码 700。

## 6. 组件语法

**62 个组件**（primer.style/product/components，按用途归组）：
- 操作：Button、IconButton、ButtonGroup、ActionBar、ActionList、ActionMenu
- 输入：TextInput、TextInputWithTokens、Textarea、Select、SelectPanel、Autocomplete、Checkbox、CheckboxGroup、Radio、RadioGroup、ToggleSwitch、SegmentedControl、FormControl
- 容器与反馈：Card、Dialog、ConfirmationDialog、Overlay、AnchoredOverlay、Popover、Tooltip、Banner、InlineMessage、Details、Blankslate、Spinner、ProgressBar、Skeleton{Text,Box,Avatar}
- 导航与布局：NavList、Breadcrumbs、Pagination、UnderlineNav、UnderlinePanels、TreeView、PageHeader、PageLayout、SplitPageLayout、Stack、Truncate
- 数据展示：Timeline、DataTable、Label、StateLabel、CounterLabel、CircleBadge、Avatar、AvatarStack、RelativeTime、KeybindingHint、Token、BranchName

**Button**：现行文档变体 `default`（通用、浅灰底 `#f6f8fa` + 1px 边）、`primary`（最高优先级，「每组至多一个、每页尽量一个」，底色绑定 `bgColor-success-emphasis` 绿色）、`danger`（破坏性操作，通常配确认对话框）、`invisible`（透明，用于 ActionList 等复合组件）、`link`；color token 仍保留 `outline` 与 `inactive` 变体（`--button-outline-*`、`--button-inactive-*`）。尺寸 `small / medium（默认）/ large`（高度 28 / 32 / 40px；control 另有 xsmall 24、xlarge 48）。状态 `rest / hover / active / disabled / selected`，外加 `loading`（只替换图标位为 spinner、保留焦点、`aria-disabled`、内置 live region "Loading"）与 `inactive`（外观似禁用但仍可聚焦可点、可挂 tooltip 解释，对比度合规；与 disabled 同用时 disabled 生效）。官方建议**避免 disabled**（键盘不可达）。组件令牌形如 `--button-{variant}-{bgColor|fgColor|borderColor|shadow}-{state}`。

**Focus 组件令牌**：`--focus-outline-width` 2px solid，颜色取 `borderColor-accent-emphasis`（亮 `#0969da` / 暗 `#4493f8` / dark-dimmed `#478be6` 以保 3:1）；offset 值本次未核对。

**Octicons**：`@primer/octicons-react@19.44.0` 导出 410 个图标（其中 54 个 `-fill` 变体）；网站列出 406 个图标链接。规范：16×16 与 24×24 两套网格（12px 仅在 16px 不可用时特批）；**描边统一 1.5px、圆头圆角**；转角半径 1px（小型填充元素 0.25px）；重叠对象间隙 1px、修饰元素间隙 1.5px；2D 透视；外缘像素对齐。

## 7. 动效规律

| 层 | 令牌 | 值（核实） | 用途 |
| :--- | :--- | :--- | :--- |
| duration | `micro` / `short` / `medium` / `long` | 100 / 200 / 300 / 500 ms（base 0–1000ms 共 12 档） | hover·focus / 状态变化（toggle、展开） / 进入视口（modal、dropdown） / 复杂动画，少用 |
| easing | `hover` / `enter` / `exit` / `move` / `linear` | ease `(0.25,0.1,0.25,1)` · easeOut `(0.3,0.8,0.6,1)` · easeIn `(0.7,0.1,0.75,0.9)` · easeInOut `(0.6,0,0.2,1)` · linear | 悬停 / 进入（默认推荐）/ 退出 / 视口内位移形变 / 连续动画 |
| transition | `hover` / `stateChange` / `enter` / `exit` | 100+hover · 200+move · 300+enter · **200+exit** | 退出比进入短，更利落 |

- **规则（DESIGN_TOKENS_GUIDE，RFC 2119）**：UI 交互动效 MUST ≤300ms，NEVER >500ms；MUST 尊重 `prefers-reduced-motion` 并提供即时替代；NEVER 纯装饰、NEVER 无用户控制的无限循环、NEVER 仅靠动效传达信息；SHOULD 100ms 给 hover/focus、200ms 给状态变化。
- **减少动态效果（Accessibility 指南）**：把 transition/animation 包在 `@media (prefers-reduced-motion: no-preference)` 内；JS 动效查 `matchMedia('(prefers-reduced-motion: reduce)')` 并监听变化；>5s 的动效不得自动开始，或提供可见 Pause/Stop；短促提示动画 ≤5s 须自停并停在静态终态；任何内容不得每秒闪烁超过 3 次、不得闪饱和红；信息性动画必须配文本等价物。
- **Brand 动效**：faster 0.2s / fast 0.3s / default 0.6s / extended 0.7s；easing default `(0.16,1,0.3,1)`（与纸墨仪强调出曲线一致）、glide `(0.33,1,0.68,1)`；scaleIn 0.96→1。

## 8. 信息密度与信息架构

- **密度**：Design for efficiency 要 flow / focus / speed / compactness。手段是五档控件高度（24–48px）+ controlStack 三档密度（8/16/24px）+ 粗指针自动放大（44px 目标、12px 间距）+ 14px 正文 / 12px 辅助 / 13px 等宽代码；数据密集场景用 DataTable、Timeline、ActionList、KeybindingHint。开发者密度 ≠ 挤：靠固定 4px 网格、层级分明的字号与 1px 描边维持秩序。
- **Settings（Scenario pattern「Customize」，原文要点）**：按作用域分区——上下文偏好就近放、全局偏好集中放、别处设置给链接；选项多时渐进披露（如选 Custom 才露出子项）；已知选项集不用自由文本；**保存模型由控件类型决定**：命令式控件（开关、分段、选择即生效）选中即保存；声明式控件（表单里的 radio/checkbox）显式保存；同一表单不混用；强默认值优先；只有含多个声明式控件的表单/对话框才给「恢复默认」；轻量选择用 ToggleSwitch 或 SegmentedControl，多选/排序用 Dialog；选中态本身即确认，视口外变化用 live region 播报；保存失败保留选择并弹 critical Banner；不以刷新页面作唯一确认；尊重系统主题、大字号、下划线链接、减少动态效果。
- **Progressive disclosure**：少用、只在必须截断时用；chevron 可展开/收起并配描述文本；chevron 不用于菜单/分页/方向动作；不鼓励纯文字 toggle；kebab 管菜单而非披露；保持焦点上下文。
- **内容规范**：sentence case（标题、标签、按钮、字段均如此，不加标点、字段无冒号）；动作标签用祈使动词（"New issue" 这类形容词+名词可接受）；错误 = 直接指令 + 约束（"Enter a name"），不甩错误码、不甩锅、不过度道歉；称呼 "you/your"；沿用触发控件同一术语；不用 "easy / quick / just"；不用感叹号、`&`、分号、emoji；相对时间交给 RelativeTime（超过一个月改用绝对日期）。
- **推断**：GitHub 的「高密度」来自可预测的节奏（控件高度、行距、描边恒定）与克制的色彩预算——颜色只给链接、主操作与状态，其余全是中性阶。

## 9. 可访问性

- **基线**：WCAG 2.2 Level AA（A 与 AA 同时适用）；APCA 非规范性，对比度以 WCAG 2.x 为准（color-considerations 原文）。
- **对比度**：正文 4.5:1；大字 3:1；输入框边框对底色 3:1；输入框选中态对底色 3:1；功能性图标对背景 3:1；校验文本 4.5:1、纯图标校验 3:1；按钮边框无要求；disabled 豁免；不得以颜色作为唯一信号（须配文本或图标/形状），图表须带标签或纹理。
- **主题**：默认 Day / Night 必须达标；High Contrast 子主题额外提供、目标 ≥7:1；dark-dimmed 是有意低对比、作为子主题豁免；不自动把用户切进高对比主题；forced colors 模式不粗暴覆盖。
- **焦点**：`:focus-visible` 优先于 `:focus`；绝不移除焦点指示（除非换成等价可见指示）；焦点指示须在亮/暗/高对比下可见；对话框内焦点移入并保持至关闭，关闭后回到触发元素；焦点顺序符合结构与视觉顺序；增删内容后把焦点放到逻辑位置。
- **键盘与屏幕阅读器**：全键盘可达、无陷阱；loading 保持焦点并用内置 live region 播报；只有图标的触发器（如设置齿轮）须有可读名称；视口外生效的变化用 live region；语义 HTML/ARIA 有专章；文本缩放用 rem/reflow；粗指针最小目标 44px（token）。
- **动效**：见第 7 节（5 秒规则、减动效开关、闪烁上限）。
- **推断**：其可访问性不是「检查清单」，而是被编进 token 层（每个语义色有 overrides、focus 有专属组件令牌），所以默认组件即达标。

## 10. 反模式

- 一组里放多个 primary 按钮，或一页堆多个主按钮；主按钮滥用于次级操作。
- 用 disabled 代替解释（键盘不可达）；不知道有 `inactive` 这种「可聚焦的不可用态」。
- 同一表单混用「选中即保存」与「显式保存」；对 radio/checkbox 自动保存；给单个内联控件加「恢复默认」。
- 用刷新页面当保存确认；保存失败丢掉用户选择；视口外变化不播报。
- 用颜色单独表意；用动效单独表意；装饰性动效；无控制的无限循环；>5s 自动播放无暂停；每秒闪 >3 次或闪红。
- 纯文字披露开关；用 chevron 当菜单/分页；把 ellipsis 与 kebab 混用。
- 在组件代码里写裸 hex/px（违反 Core Rule）；直接消费 base 色阶或 component 令牌而不走 functional。
- 用 `text-caption`（12/1.25）排多行正文；只改 font-size 不同步 line-height/weight；字重硬编码 700。
- 居中/两端对齐长文；行长 >80 字符；靠颜色强调；为了视觉效果跳级使用标题标签。
- 错误文案写 "Oops" / 甩错误码 / 写 "Field required" 这类模糊话；功能名不统一（同义词漂移）。

## 11. 工程代价

- **构建链**：JSON5 源 → Style Dictionary 编译；主题 = `source` + `include` 列表（`scripts/themes.config.ts`），产出 `dist/css/functional/themes/{light,dark,dark-dimmed,light-high-contrast,…}.css` 共 14 套 + base/functional 的 size、space、radius、motion、typography CSS；`@primer/primitives/primitives.css` 总入口按需分包。
- **包体（npm 官方数字，unpacked）**：`@primer/primitives` ≈56 MB（含全部主题、syntax、Figma 产物；按主题单文件引入后实际运行时只是若干 KB–数十 KB CSS 变量）；`@primer/react` ≈5.3 MB + 16 个直接依赖（含 `@primer/behaviors`、`@primer/live-region-element`、`@primer/octicons-react`、`@primer/primitives`、`@tanstack/react-virtual` 等）；`@primer/css` ≈6.6 MB（KTLO）；`@primer/octicons-react` ≈1.39 MB（410 图标可 tree-shake）；`@primer/react-brand` ≈8.0 MB + `@primer/brand-primitives` 0.62 MB。
- **React 主题机制**：`ThemeProvider` 包裹根；`colorMode` = `day` / `night` / `auto`（跟随系统）；`dayScheme` / `nightScheme` 默认 `light` / `dark`，另有 `dark_dimmed`；`useColorSchemeVar` 做局部随主题取值；SSR 有 `preventSSRMismatch`；CSS Modules + CSS 变量，旧 `sx` prop 提供到 CSS Modules 的迁移工具与 VSCode 插件；文档仍混用 `theme.colors.canvas.default` 这类旧对象路径。
- **可移植性**：每个语义令牌 = 一条 `light 值 + org.primer.overrides{theme: 值}`，中性阶反相 + 变体只覆盖子集 → 移植到任意平台只需「扁平 name→value 表 × 主题」；颜色同时带 HSL 与 hex，透明色用 8 位 hex。`org.primer.llm` 扩展把用法/规则直接写进 token 元数据，可被代码助手消费。
- **对纸墨仪的代价（推断）**：14 档 neutral + 8×10 彩色 + 10+ 语义 role 全量搬运会撑大 `Palette.java` 与测试；只应取 neutral 子集（约 10 阶）+ 4 个语义色，保持 105 KB APK 量级；不引入任何依赖。

## 12. 审美取向

- **一句话气质**：像一台永远排好版的开发工具台——冷静、克制、信息优先，把颜色省下来只给链接、主操作与状态，用 1px 描边、4px 网格和字重建立秩序。
- **三个关键词**：`冷静克制` · `开发者密度` · `语义一致`。
- **一眼认出的形式特征**：1px 中性灰描边的 6px 圆角卡片；浅灰底 `#f6f8fa` + 1px 边的默认按钮与克制的绿色主按钮（`#1f883d`）；蓝色焦点环 `#0969da`（暗 `#4493f8`）2px；暗色 `#0D1117` 底 / `#151B23` 次级底 / `#3D444D` 边 / `#F0F6FC` 正文；14px 正文 + 12px 辅助 + 600 标题；Mona Sans + 等宽代码；1.5px 线稿 Octicons；静置靠描边、浮层才用阴影。

## 对下滑快捷键设置页的可借鉴清单

**1. 三档控件高度 + 44dp 触控目标**
- 借什么：control size small 28 / medium 32 / large 40px，粗指针 `minTarget` 44px、stack gap 12px。
- 怎么落到自绘设置页：视觉高度保持现状（分段 30dp、按钮 40dp、开关 25dp），把每个自绘控件的命中矩形统一扩到 ≥44dp 高（分段上下各补 7dp，开关整行可点已有），行距 ≥8dp、可点行之间不共享边缘。
- 风险：热区扩张会侵入相邻行造成误触；需在 `onTouchEvent` 里按「行中点分界」裁切，并用 `uiautomator` 核对实际 bounds。

**2. 圆角收敛为 3 / 6 / 12 / full 四档**
- 借什么：borderRadius-small 3（徽标/小标签）、medium 6（按钮、分段、键帽、输入）、large 12（卡片）、full 9999（状态点、胶囊、提示条）。
- 怎么落到自绘设置页：先做 A/B——卡片 20dp→12dp、分段 10dp→6dp、按钮 10dp→6dp、键帽 6dp、微标签 3dp；胶囊提示条与状态点仍 full；改 `CardLayout` 一处常量即可全局试。
- 风险：纸墨仪现在的 20dp 大圆角是「纸的柔和」的一部分，降到 12dp 会更像工具、削弱品牌温度；建议只在「控件层」执行，卡片圆角作为待定项另行拍板。

**3. 中性阶按用途分段 + 控件强调边框**
- 借什么：背景 0–5 / 边框 6–7 / 控件边框最低 8 / 文字 9–10；默认控件边框可低对比（GitHub 自己 1.34–1.76:1），但另设 `control-borderColor-emphasis`（≈3.2:1）。
- 怎么落到自绘设置页：给 `Palette.java` 补一档 `borderControl`（候选：亮 `#8E8578` 对 card 3.58:1、对 bg 3.28:1；暗 `#606874` 对 card 3.19:1，若控件落在 muted `#1E232B` 上仅 2.80:1 需再提亮；最终以 OKLCH 重算入 `PaletteTest`），专用于开关关态轨道、分段轨道、次按钮描边，契约 ≥3:1；卡片装饰描边维持现状。
- 风险：现 `toggleOff` 对卡片只有 1.53:1（亮）/ 1.41:1（暗），提到达 3:1 会让关态开关明显变重、偏「GitHub 化」；折中是只给轨道加 `borderControl` 描边、填充仍用 `toggleOff`，并以 `stateDescription` + 滑块位置兜底语义。

**4. 动效四档时长 + 四曲线 + 退出快于进入**
- 借什么：micro 100 / short 200 / medium 300 / long 500ms；hover/enter/exit/move 四曲线；退出比进入短；UI ≤300ms、绝不 >500ms；循环动效必须有控制或自动停止。
- 怎么落到自绘设置页：按压反馈 100ms；开关/分段 200ms（曲线用 move `(0.6,0,0.2,1)`，或保留现有强调曲线 `(0.16,1,0.3,1)`——与 Primer Brand default 完全一致）；诊断展开 300ms enter、收起 200ms exit；帮助面板进入 300ms enter、退出 200ms exit（现为 340/240）；键位下滑演示 500ms（现 520ms，归入 long）；状态点呼吸环改为「最多 2 次后停」或仅保留静态绿点 + 文字。
- 风险：呼吸环改动可能削弱「运行中」的在场感，需用真机对比；所有时长改动必须保留 `ValueAnimator.areAnimatorsEnabled()` 的即时终态降级。

**5. Settings 的保存模型与「恢复默认」边界**
- 借什么：命令式控件选中即保存、声明式表单才显式保存、不混用；强默认；只给多控件表单重置；视口外变化播报；失败保留选择 + critical 提示。
- 怎么落到自绘设置页：纸墨仪 4 个偏好全是开关/分段 → 保持即时保存 + 触感 + 提示条确认，不引入「保存」按钮；「恢复默认」只放在偏好卡底部/诊断展开区，且仅在≥2 项偏离默认时出现；把诊断卡、帮助面板「没反应？」视为渐进披露，保持现状；设置写入失败时保留界面选择并弹异常提示条。
- 风险：即时保存无撤销，误触分段只能点回；提示条 3.2s 自退不承载撤销，若加「撤销」按钮需延长停留并保证按钮命中区 ≥40dp。

**6. 文案规范（错误 = 指令 + 约束）**
- 借什么：sentence case、祈使动词、标签/按钮不加标点、称呼「你」、沿用控件术语、禁止 "easy/just"、感叹号与 emoji；错误给下一步而非状态码。
- 怎么落到自绘设置页：诊断卡的「需要关注」副标题写成「在 LSPosed 中启用本模块后重新查询」这类指令句；帮助面板各节首句给动作；提示条复用触发控件原词（「外观已切换为深色」）；相对时间 >1 个月改绝对日期；英文产品名保留原大小写（LSPosed、GitHub）。
- 风险：中文无大小写，规则主要作用于英文与标点；过度口语化会稀释纸墨的克制，保留现有「少即是多」的第一原则。

**7. 暗色三层底 + 静置描边、浮层才用阴影**
- 借什么：暗色 bgColor-inset（`#010409`）/ default（`#0D1117`）/ muted（`#151B23`）三层中性底 + 1px `#3D444D` 边；浮层阴影自带 1px ring；静置表面不堆投影。
- 怎么落到自绘设置页：纸墨暗色已有 `bg #090C11 / card #13171E / muted #1E232B`，再补一档 `inset`（比 `bg` 更深）给键位图凹槽与诊断等宽数据块；暗色卡片与帮助面板去掉投影、只留 1px 描边 + 浮层 ring；亮色卡片 1.5dp 投影降到 1dp 或仅靠描边。
- 风险：亮色暖纸的 card 与 bg 仅差 1.09:1、border 对 card 仅 1.34:1，去掉投影会让卡片边界发虚；需真机在低亮度屏幕核对后再动亮色投影。

**8. Token 三层结构与命名对齐（供跨体系综合）**
- 借什么：base（私有原始阶）→ functional（`fgColor/bgColor/borderColor-{role}-{emphasis|muted}`）→ component（内部）；只对 functional 配对写对比度契约。
- 怎么落到自绘设置页：`Palette.java` 内把中性阶、赭石阶、状态色设为 private base，对外只暴露 functional 名（如 `bgColor-default`、`fgColor-muted`、`borderColor-default`、`fgColor-accent`），`PaletteTest` 按「底 × 前景」配对表锁定对比度（4.5/3，正文 7）；不照搬 GitHub 把 `primary` 绑定 `success` 绿的做法——赭石仍是唯一强调色，success/warning/danger 只做状态。
- 风险：改名会牵动 16 个自绘视图的取值点，需一次性机械替换并跑全量单测；shadcn 语义名（background/primary/destructive）与 Primer 名并存时须选定一套主命名，避免双轨。
