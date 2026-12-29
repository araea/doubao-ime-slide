# Vercel Geist 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Geist Design System（含 Geist Font、Geist Icons、Vercel Web Interface Guidelines；关联：v0、社区 Geist UI React、Vercel Labs UI SDK） |
| 维护方 | Vercel（设计与设计工程团队；字体与 Basement Studio、Andrés Briganti、Evil Rabbit 等合作） |
| 官方地址 | vercel.com/geist/introduction ・ /colors ・ /typography ・ /materials ・ /grid ・ /button … ・ vercel.com/font ・ vercel.com/design/guidelines ・ vercel.com/design.md ・ github.com/vercel/geist-font ・ github.com/vercel-labs/ui ・ github.com/geist-org/geist-ui |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**：官方 `.md` 文档 + vercel.com 线上 CSS 变量抓取 + npm registry / GitHub 页面核对；**B**：第三方 `getComputedStyle` 实测与审计；〔推断〕为本研究推断；无〔未联网核对〕项 |

> 取证：`WebFetch` 官方页面及其 `.md` 镜像；`curl` 抓取 vercel.com 页面引用的 3 个 CSS chunk，解析 `--ds-*` / `--geist-*` / 文本类；npm registry（`geist`、`@vercel/geistcn`、`@geist-ui/react`）；GitHub 页面。对比度为自算（WCAG 2.x 相对亮度、sRGB hex，未跑 APCA）。数值均为 2026-12-28 抓取时的线上值。事实与推断分段标注。

## 1. 身份与定位
**是什么**：Vercel 的设计系统，官方定义 "Vercel's design system for building consistent web experiences"，覆盖 Colors、Typography、Materials、Grid 与 React 组件，用于 vercel.com、Vercel Dashboard、v0 等产品。基座是 `--ds-*` CSS 变量（颜色/阴影/焦点/动效）、`--geist-*` 度量变量、Tailwind 文本类（`text-heading-*` 等）与 8 个 material 预设。

**时间线（事实）**

| 日期 | 事件 | 来源 |
| :--- | :--- | :--- |
| 2023-10-27 | Geist Sans / Geist Mono 发布，npm `geist@1.0.0` 同日上线；与 Basement Studio 合作 | npm registry；vercel.com/font |
| 2024-03-08 | vercel.com/geist 文档最早 Wayback 存档；无正式发布博文，设计系统公开时间以此为准 | Wayback（二手） |
| 2024 | Vercel 员工（Lee Robinson、Amy Egan）在社区确认：组件库仅内部，推荐 shadcn/ui | GitHub Discussion #6626 / community（二手） |
| 2025-08-22 | 官方博文《AI-powered prototyping with design systems》：Geist 定义 foundations，v0 默认 shadcn/ui | vercel.com/blog |
| 2025-05-28 → 2026-12-10 | 字体持续发版：1.5.0（italics，二手）→ 1.7.0 加入 Geist Pixel（2026-02-06）→ 1.9.0（2026-10-30）→ 1.10.0（2026-12-10）；npm 共 81 个版本 | npm registry（1.7/1.9/1.10 直接核对） |
| 2026 | Geist Serif 加入（4 variants，`ELSH` 轴）；字体四族：Sans / Mono / Pixel / Serif | vercel.com/font；geist-font README |
| 2026-06-01 | 社区库 Geist UI React（geist-org/geist-ui，MIT，4.5k stars）仓库归档；最后 npm 版 2.2.5（2022-04-05），与 Vercel 无隶属 | GitHub / npm |
| 2026-11-12 | Vercel Labs 发布 UI SDK（`vercel-labs/ui`，Apache-2.0，beta 0.1.0-beta.1）：50+ headless behaviors、55 个 unstyled 组件、React/Vue/Svelte/Solid/Web Components 适配、Agent Bridge（`createAgent`：`snapshot` / `act` / `query`）；**不是 Geist 组件库**，不含样式 | GitHub；InfoQ / keyframery（二手） |

**开源性与许可（事实）**
- 字体：SIL OFL 1.1；vercel/geist-font 3.9k stars、314 commits、4 族；npm `geist` 的 license 字段为 `OFL-1.1`，维护者 `vercel-release-bot` / `zeit-bot`。
- 组件：`@vercel/geistcn`、`@vercel/geistcn-assets` 未上公开 npm（本轮请求 registry 返回 404）；文档全部公开且每页有 `.md` 孪生（URL 追加 `.md` 或 `Accept: text/markdown`），另有面向 agent 的 `/design.md`。Vercel 员工原话：设计系统公开，但组件库是 Vercel 内部资产。
- 品牌资产：logo/wordmark 有使用条款（`/geist/brands.md`），不得复用；文档与示例可读可学。
- 活跃度：字体活跃（2026-12 仍发版）；设计系统文档未版本化、无公开 changelog（OpenDesigner 观察，二手）；组件在 Vercel 内部迭代。

**生态（事实 / 二手）**
- Geist UI React（geist-ui/react）：MIT、4.5k stars、CSS-in-JS / styled-jsx、2.2.5、2026-06 归档；只是同名，不是 Vercel Geist 的复刻。
- shadcn.io「Vercel / Ink」抓取、各色 `DESIGN.md` token 包（shadcn.io/design/vercel、OpenDesigner `geist.md`、Kombai、duply、Livery）：第三方转写，数值须回查线上。
- v0：默认 shadcn/ui（Tailwind + Radix + OKLCH token），不是 Geist 组件；v0 自身营销页是单色 GeistSans / GeistMono 风格（ink `#000000`、canvas `#FAFAFA`、surface `#FFFFFF`、hairline `#E4E4E7`，第三方抓取）；Design Mode 走 Tailwind 原生编辑，2026-03 起改为按项目上下文自动推断设计系统（社区帖，二手）。
## 2. 设计哲学与核心理念
1. **Design in monochrome**（/design.md 原文）：界面先做成单色；颜色只给有意义的状态、动作与数据，并必须配非颜色线索（"Never color a favorable value green automatically"）。
2. **Border-first，发丝线优先**：控件边缘是 1px ring（`0 0 0 1px`，亮 `#00000014` / 暗 `#ffffff25`）而不是 border 或投影；/design.md 写明 "No shadow system"，明确拒绝 decorative gradients、glows、blobs、stripes、textures、glass、paper simulation、colored rails、ornamental shadows、fake depth。
3. **固定角色色阶，light/dark 全对称**：每个色相 100–1000 十个槽固定分工；每个 `--ds-*` 在 `.dark` 下整体换值（底 → hover → active → 边 → 次文 → 主文），不存在只做深色或只做浅色的组件。
4. **Developer-first 的语义精度**：Geist Mono 只包标识符（"Set only the identifier in Mono"）；数字对齐用 tabular-nums；快捷键用 `Kbd`；语义 HTML 先于 `aria-*`；文档可被机器读（`.md` 孪生、`/design.md`，UI SDK 的 npm 内置文档同源思路）。
5. **Default to stillness**（/design.md）：动效只在解释状态变化、保持连续或确认操作时出现；禁止 marquee、打字光标、pulse status indicator、parallax、bounce、cinematic transition、sound；必须有 reduced-motion 变体。
6. **开放品牌元件 + 封闭实现**：品牌押在可自由分发的 Geist 字族（OFL）；组件与 token 实现保持内部，外部生态走 shadcn/ui 与 v0。

〔推断〕第 1–4 条可直接迁移到任何平台；第 5、6 条是 Web / 品牌治理选择，与自绘 Android 系统无直接对应。

## 3. 度量体系

| 项 | 值（来源） |
| :--- | :--- |
| 基准单位 | `--geist-space: 4px`；阶梯 `4, 8, 12, 16, 24, 32, 40, 48, 64, 96, 128, 192, 256`（CSS 变量）；/design.md 另列 `4, 8, 12, 16, 20, 24, 32, 40, 48, 64, 96, 120` |
| 关系间距 | `--geist-gap: 24px`、`gap-half: 12px`、`gap-quarter: 8px`；组内 8–16、组间 24–32、section 转场 32–48、章节 64（design.md） |
| 控件高度（线上） | `--geist-space-small/medium/large = 32 / 36 / 40px`；`--geist-form-small-height=32`、`--geist-form-height=36`、`--geist-form-large-height=40`；字号 14 / 14 / 16px，行高 14/20、14/20、16/24（CSS 变量与 text 类） |
| 控件高度（生态转写） | 32 / 40 / 48px 常见于社区 token 包与 `DESIGN.md` 转写；与线上 32/36/40 不一致，引用须带来源与日期；第三方在文档页 `getComputedStyle` 也读到 32/36/40 |
| 圆角 | `--geist-radius: 6px`（控件）、`--geist-marketing-radius: 8px`；material：base/small/tooltip 6px、medium/large/menu/modal 12px、fullscreen 16px；pill 9999px 仅营销 CTA、Badge pill、头像 |
| 页面容器 | `--geist-page-width: 1200px`，`--geist-page-margin: 24px`；营销内容上限 1400px、24px 侧边距与沟槽、header 64px、section 96–120px（桌面）/ 64px（移动）（design.md）；docs body 实测 max-width 1265px；Dashboard 设置列实测 914–1000px（第三方） |
| 栅格 | 12 列 desktop / 6 tablet / 4 mobile（design.md）；`Grid` 断点 sm / md / lg；guide 对比 ≥3:1 且 `aria-hidden`；Grid 嵌套 ≤1 层 |
| 行高与行长 | 正文 ~1.5、标题 1.2–1.3、display 1–1.1；正文 60–68 字符/行（design.md） |
| 焦点环 | `0 0 0 2px var(--ds-background-100), 0 0 0 4px var(--ds-focus-color)`（总外扩 4px） |

## 4. 色彩与表面
**结构（事实）**：10 条色阶 `backgrounds, gray, gray-alpha, blue, red, amber, green, teal, purple, pink`；每色相 100–1000 固定角色；sRGB 走 HSL 三元组（`--ds-*-value`）+ `hsla()`，P3 设备走 OKLCH；每个 token 在 `.dark` 下重定义；`backgrounds` 只有 100/200 两档。

| 槽 | 角色（官方原文） | 组件用法 |
| :--- | :--- | :--- |
| 100 | Default background | 默认底；组件静止底为 background-100 时，100 可作 hover 底 |
| 200 | Hover background | hover 底；小元素（badge）可直接用 200/300 作底 |
| 300 | Active background | 按压底 |
| 400 | Default border | 默认边（secondary 按钮 ring、禁用 ring） |
| 500 | Hover border | hover 边 |
| 600 | Active border | active 边 |
| 700 | High contrast background | 高对比底；禁用文字也用 700 |
| 800 | Hover high contrast background | 高对比 hover |
| 900 | Secondary text and icons | 次文 / 次图标 |
| 1000 | Primary text and icons | 主文 / 主图标 |

**gray 100–1000（CSS 变量抓取，light / dark）**

| 槽 | Light | Dark | 槽 | Light | Dark |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 100 | `#F2F2F2` | `#1A1A1A` | 600 | `#A8A8A8` | `#878787` |
| 200 | `#EBEBEB` | `#1F1F1F` | 700 | `#8F8F8F` | `#8F8F8F` |
| 300 | `#E6E6E6` | `#292929` | 800 | `#7D7D7D` | `#7D7D7D` |
| 400 | `#EBEBEB` | `#2E2E2E` | 900 | `#4D4D4D` | `#A1A1A1` |
| 500 | `#C9C9C9` | `#454545` | 1000 | `#171717` | `#EDEDED` |

- `background-100/200`：light `#FFFFFF` / `#FAFAFA`；dark `#0A0A0A` / `#000000`（暗色 200 比 100 更深）。gray 为纯无彩色（`hsl(0 0% x)`）。
- `gray-alpha`（仅当底色需透出：阴影、overlay；结构边默认用实色 gray）：100 `#0000000d` / `#ffffff0f`，200 `#00000014` / `#ffffff17`，400 `#00000014` / `#ffffff24`，600 `#00000057` / `#ffffff82`。
- 禁用态（light 实测）：底 gray-100、字 gray-700、ring gray-400。

**accent 色相（CSS 变量抓取，5 个关键槽）**

| 色相 | Light 100 / 400 / 700 / 900 / 1000 | Dark 100 / 400 / 700 / 900 / 1000 |
| :--- | :--- | :--- |
| blue | `#F0F7FF` `#CCE6FF` `#0072F5` `#0068D6` `#00254C` | `#0F1C2E` `#0D3868` `#0072F5` `#52A8FF` `#EBF6FF` |
| red | `#FFF0F0` `#FDD8D8` `#E5484D` `#CB2A2F` `#391417` | `#2A1314` `#671E21` `#E5484D` `#FF6166` `#FEECEE` |
| amber | `#FFF6E5` `#FFDD8F` `#FFB224` `#A35200` `#4E2009` | `#291800` `#573300` `#FFB224` `#F2A20D` `#FEF3DC` |
| green | `#EFFBEF` `#C6F1C7` `#45A557` `#297A3A` `#1B311E` | `#0B2212` `#0C451B` `#45A557` `#62C073` `#E5FBEA` |
| teal / purple / pink | 700 分别 `#12A594` / `#8E4EC6` / `#EA3E83` | dark 900 分别 `#0AC7B4` / `#BF7AF0` / `#F75F8F` |

- 规律：700/800 亮暗同值（实心填充色）；900/1000 在暗色翻转为亮色文本（如 blue-900 亮 `#0068D6` → 暗 `#52A8FF`）；100–400 在暗色是带色相的近黑底。

**焦点、阴影、表面（CSS 变量）**
- 焦点色 `--ds-focus-color`：light `blue-700 #0072F5`，dark `blue-900 #52A8FF`。
- ring-as-border：`--ds-shadow-border-base: 0 0 0 1px #00000014`（light）/ `#ffffff25`（dark）；`--ds-shadow-border = ring + 0 0 0 1px background-200`。
- 阴影叠层（light）：medium `0 2px 2px #0000000a, 0 8px 8px -8px #0000000a`；large `0 2px 2px #0000000a, 0 8px 16px -4px #0000000a`；menu `0 1px 1px #00000005, 0 4px 8px -4px #0000000a, 0 16px 24px -8px #0000000f`；modal `0 1px 1px #00000005, 0 8px 16px -4px #0000000a, 0 24px 32px -8px #0000000f`；全部再叠 ring 与 background border。

**对比度实测（自算，WCAG 2.x 相对亮度，sRGB）**

| 组合 | 比值 | 判定 |
| :--- | :---: | :--- |
| gray-1000 on background-100（L / D） | 17.93 / 16.91 | AAA |
| gray-900 on background-100（L / D） | 8.45 / 7.66 | AAA |
| gray-900 on background-200（L） | 8.10 | AAA |
| gray-700 on background-100（L / D） | 3.23 / 6.12 | 亮色仅大字 / 非文本 |
| gray-400 边线 on background-100（L / D） | 1.19 / 1.46 | 远低于 1.4.11 的 3:1 |
| blue-700 on white（focus，L）/ blue-900 on `#0A0A0A`（D） | 4.44 / 7.92 | 非文本 ≥3:1 通过；亮色文本临界 |
| red-700 / amber-700 / green-700 on white | 3.91 / 1.80 / 3.10 | 实心填充色，不作亮色文本 |
| green-900 on green-100（L / D） | 5.00 / 7.43 | AA |
| red-900 on red-100（L / D） | 4.85 / 5.95 | AA |

结论：Geist 的 "high contrast" 只对文本层（900/1000）成立；边线层（400）被刻意做弱。

## 5. 排版体系
**字族（事实）**：Geist Sans（UI/正文；9 weights；652 glyphs；387 Latin + 39 Cyrillic）、Geist Mono（代码/表格/标识符；9 weights；669 glyphs）、Geist Pixel（展示；5 variants，`ELSH` 轴）、Geist Serif（高对比展示；4 variants；854 glyphs）。cap height 710 / x-height 530 四族一致（二手，便于混排）。**不含 CJK**。字重 CSS 定义 400/500/600/700；UI 实际上限 600（标题 600、标签/按钮 500、正文 400；/design.md 制品规范另用 450 标题）。

| 类 | 字号/行高 | 字重 | tracking | 用途与备注 |
| :--- | :--- | :---: | :--- | :--- |
| `text-heading-72 … 40` | 72/72、64/64、56/56、48/56、40/48 | 600 | −4.32 … −2.40px（≈−0.06em） | 营销 / 页面大标题 |
| `text-heading-32 … 24` | 32/40、24/32 | 600 | −1.28 / −0.96px（−0.04em） | 区块标题 |
| `text-heading-20 … 14` | 20/26、16/24、14/20 | 600 | −0.40 / −0.32 / −0.28px（−0.02em） | 卡片 / 分组标题 |
| `text-button-16 / 14 / 12` | 16/20、14/20、12/16 | 500 | 默认 | 大按钮 / 默认按钮 / 输入框内 tiny 按钮 |
| `text-label-20 … 12` | 20/32、18/20、16/20、14/20、13/16、12/16 | 400（`strong` 修饰加粗） | 默认 | 单行标签；14 最常用；13 用于数字时开 tabular；另有 14/13/12-mono |
| `text-copy-24 … 13` | 24/36、20/36、18/28、16/24、14/20、13/18 | 400 | 默认 | 多行正文；14 最常用；13 用于空间紧张处；13-mono 行内代码 |

- **tracking 规律**：≈−0.06em（≥40px）→ −0.04em（24–32px）→ −0.02em（≤20px）；字号越大收得越紧，小字不额外放开。
- **tabular numbers**：label-13 表达数字时启用；Table 数字列、Slider 实时值、Badge 均用 tabular-nums 对齐。
- **Mono 与大小写**：Mono 只包 code、命令、路径、token、时间戳、短标识符、图表标签，不把整句放 Mono（`Kbd` 同理：一个键一个 Kbd，⌘ 在 Windows/Linux 自动换 Ctrl，标点放 Kbd 外）；产品 UI 用 Title Case（按钮 / 标签 / 表头），营销与描述用 sentence case（/design.md、Web Interface Guidelines）。
- 〔推断〕Geist 的排版优势在拉丁字形：大标题紧收 + 等宽数字。中文字形无 tracking 收益，只能借「层级比例、字重上限 600、按钮 500、数字 tabular、标识符 mono」。
## 6. 组件语法
**清单（事实）**：文档导航约 80 个 `/geist/*` 页面（含 5 个 foundation 页），组件 70+（OpenDesigner 2026-09 估算）。核心族：
- 按钮与动作：Button / ButtonLink / Split Button / Load More Button / Copy Button / Dots Menu
- 表单：Input / Search Input / Clearable Input / Textarea / Select / Combobox / Multi Select / Address Input / Checkbox / Radio / Switch / Toggle / Slider / Calendar / Fieldset / Label
- 浮层与反馈：Modal / Sheet / Drawer / Destructive Action Modal / Context Card / Context Menu / Menu / Command Menu / Tooltip / Toast / Note / Banner / Project Banner
- 数据展示：Table / Entity / Description / Badge / Status Dot / Skeleton / Spinner / Loading Dots / Progress / Gauge / Pie Gauge / Show More / Relative Time Card / Json View / Code / Snippet / Code Block / Terminal / File Tree
- 导航与布局：Tabs / Breadcrumbs / Pagination / Collapse / Separator / Grid / Empty State / Error / Error Card / Kbd / Avatar / Theme Switcher

| 组件 | 语法（variant / size / 状态） | 关键规则（官方文档要点） |
| :--- | :--- | :--- |
| Button | variant `default`（主）/ `secondary` / `tertiary` / `error` / `warning`；size `tiny`（仅图标）/ `small` / `medium`（默认）/ `large`；shape `square` / `circle` / `rounded`（+`shadow`）；状态 loading / disabled；props `prefix` `suffix` `svgOnly` `typeName`。**实测**（第三方 + 线上 CSS 一致）：高 32 / 36 / 40px（s/m/l），padding 0 6 / 10 / 14px，圆角 6px，字号 14 / 14 / 16px、500；light 主按钮 `#171717` 底白字，dark 主按钮 `#EDEDED` 底 `#0A0A0A` 字；secondary = 透明底 + `0 0 0 1px gray-400`；hover 只改填充不改边；无按压缩放；过渡 `150ms ease-in-out`；disabled：gray-100 底 / gray-700 字 / gray-400 ring | `primary` `success` `ghost` `violet` 不是合法 type；用 `loading` 而非换 spinner（保持 focus 与 busy 播报）；仅当动作不可能才 disabled 并配 Tooltip；图标按钮必须 `svgOnly` + `aria-label`，有可见文字时不加 `aria-label`；标题 Title Case 且 Verb + Noun |
| Input / Select | size small / medium（默认）/ large；`label`（字符串需配 `id`）、`error`（字符串）、`placeholder`、`prefix` / `suffix`（可去样式）、disabled、required | Input 单行自由文本，Textarea 多行，Combobox 可筛选列表；Select 只用于 <10 项固定列表，>10 用 Combobox，多选用 MultiSelect，2–3 项互斥用 Switch；校验在 blur 而非每次按键；error 点名字段与约束、以句号结尾、不用 "please"；placeholder 给示例不给指令 |
| Toggle | 布尔开关；size 默认 / `medium` / `large`；`color`；`icon.checked/unchecked`；`direction`；`labelCasing`（默认 title）；受控 `checked` + `onChange` | 立即生效的单一布尔设置；标签是「开启时为真的 Title Case 名词短语（1–4 词）」；描述只解释 ON 态；children / aria-label / aria-labelledby 三选一，缺省开发期告警 |
| Switch | 2–3 个互斥选项的分段控件；size small / 默认 / large；radio 语义，必须 `name` | 同一表面的 2–3 个视图；>3 项或长标签改 Tabs / Select；按最长文案定宽，避免选中胶囊跳动；图标选项配 Tooltip |
| Tabs | `selected` / `setSelected` / `tabs[{title,value,icon,disabled,tooltip}]`；variant `secondary`；整组 disabled | 只切同级视图，不用于页面导航；同排 ≤5–7（桌面）/ 3–4（移动）；←/→ 移焦，Enter/Space 激活；选中即时，写 URL；标题 Title Case 1–2 词，计数放 badge 不放标题 |
| Toast | `useToasts()` → `message` / `success` / `warning` / `error`；`text` `preserve` `action` `onUndoAction` | 只做非阻塞确认；默认自动消失，Undo 停留 5–10 秒；`aria-live="polite"`；不 stack toast 叙述一条 async 流程，只在终态发；完成式 `{Noun} {past-participle}`，不含 "successfully"；错误两句并含恢复步骤；动词与按钮 1:1 |
| Note | variant `success` / `error` / `warning` / `secondary` / `violet` / `cyan`（缺省为 info）；`fill`；size small / medium；`icon`（可 `null`）；NoteLabel 1–2 词 Title Case + 冒号；NoteAction 单个 inline CTA | 持久直到状态变化；一个概念一个 Note；无关闭按钮；页面级消息用 Banner，瞬时确认用 Toast，破坏性确认用 Modal |
| Modal | `active` `onClickOutside` `sticky` `initialFocusRef`；ModalHeader/Title/Subtitle、ModalBody、ModalInset、ModalActions/ModalAction（可 `fullWidth`） | 阻断式决策与破坏性确认；focus trap；非破坏性允许 Esc 与点击外部；破坏性默认焦点给 Cancel、需输入资源名才解锁主按钮；移动视口自动变 bottom sheet；`aria-labelledby` 指向 Modal.Title；标题是陈述句不是问句；正文 1–3 句、后果先行；按钮 Verb + Noun，Cancel 字面保留 Cancel，确认完用 Done 不用 OK |
| Table | TableRoot / Table / TableColgroup / TableCol / TableHeader / TableRow / TableHead / TableBody / TableCell / TableFooter；TableBody `striped` `bordered` `interactive` `virtualize` | 语义 `<table>`；行同构且列可比较时用；空表在表外渲染 EmptyState；未知值写 `—`（不写 N/A / null / 空串）；可排序列头是 button，箭头装饰；数字列 tabular-nums；表头 Title Case 名词；7 天内相对时间（`2m ago`），更早用 `Mar 14, 2026`；分页 Previous / Next |
| Skeleton | `width` `height` `boxHeight` `pill` / `rounded` / `squared` / `button`；`animated={false}` | shimmer 动画；低性能表面与 `prefers-reduced-motion` 时关动画；`aria-busy="true"`，完成用 `aria-live="polite"` 在目的容器播报；尺寸对齐终态防跳动；只给「已知布局的异步数据」，单次动作用 Spinner，已知进度用 Progress，无数据用 EmptyState |
| Tooltip | `text` `position`（top 默认）`boxAlign` `delay` `type`（success/error/warning/violet）`tip={false}` `center={false}` | 默认 ~150ms 延迟；hover 与键盘 focus 都开；Esc 关闭并还焦；图标触发器需自有 `aria-label`；不包已有 label 的 Input；只解释「为什么 / 限制」，不复述标签；实测 max-width 250px、13px/1.3、padding 8/6 |
| Badge | 8 色 `gray/blue/purple/amber/red/pink/green/teal` + `contrast="low"` 的 `-subtle`；另有 `inverted` / `trial` / `turbo` / `pill`；size sm/md/lg；`icon`；`title`；`asChild` | 非交互（不挂 onClick）；一行一个；文本 1–2 词 Title Case；不叠两个 icon；颜色不单独承载语义；无圆点模式（用 StatusDot）；实测高 24px、12px 字、圆角 999px、padding 2/12 |
| StatusDot | `state`: QUEUED / BUILDING / READY / ERROR / CANCELED / DELETED；`label`；`titlePrefix` | 只在 BUILDING / QUEUED 动画，终态静止，不加 spinner；不随轮询周期变色；`aria-label` 自生成（titlePrefix + 状态文案），行内已有状态文字时 `aria-hidden` |
| Fieldset | Fieldset / FieldsetContent（Title / Subtitle / ErrorText / WarningText / DisabledWall）/ FieldsetFooter（Status / Actions）；`type="error"\|"warning"`；`highlight` | 设置页基本单元：一张带边卡 = 标题 + 副标题 + 控件 + 可选 footer（状态行 + 1 个主操作，可配 1 个次操作）；禁用区用 DisabledWall + highlight 说明；校验 / 警告在内容内；多张卡 `gap-6` |
| EmptyState | `title` `description` `icon`（例 32px）`children` 作 actions；变体 no-results / blank slate / informational / cleared / permission / error | 最多 1 主 CTA + 1 次 CTA（"Three CTAs is a smell"）；CTA 必须是真 Button / Link 不是 onClick div；空结果引用原查询；错误态给 request ID + Try Again；不用空状态放关键持久警告 |

## 7. 动效规律
- **token（CSS 变量）**：`--ds-motion-popover-duration: .2s`；`--ds-motion-overlay-duration: .3s`；`--ds-motion-overlay-scale: .96`；`--ds-motion-timing-swift: cubic-bezier(.175, .885, .32, 1.1)`（末端轻微 overshoot）。Button / Input 过渡 `150ms ease-in-out`（实测）。
- **原则（/design.md）**："Default to stillness."；动效只在解释状态变化、保持连续或确认动作时存在；明确禁止 marquee、模拟打字光标、pulse status indicator、parallax、bounce、cinematic transition、sound；不得用动画门控阅读；reduced-motion 下立即呈现完整内容。
- **View transition**：150–180ms 淡入淡出、240ms 几何过渡、decelerating、无 bounce；不 tween 分类颜色或缺失值。
- **Web Interface Guidelines**：CSS → Web Animations API → JS 库；只动 `transform` / `opacity`，避免 `width` `height` `top` `left`；显式列出要动的属性，禁 `transition: all`；必须可中断、由输入驱动；>5s 的伴随运动需 pause / stop / hide；tooltip 组内首个延迟、同组后续无延迟；loading 指示延迟 150–300ms 出现、最短可见 300–500ms；reduced-motion 变体必须提供。
- **实现细节（二手）**：UI SDK 的 reduced-motion 用 `0.01ms` 而非 `transition: none`，让 `transitionend` 仍触发、退出动画立即完成；退出动画依赖 `data-ending-style` 延后卸载。
- 〔推断〕60/120Hz 换算：150ms ≈ 9 帧@60 / 18 帧@120；200ms ≈ 12 / 24；300ms ≈ 18 / 36。swift 曲线的 overshoot 适合 popover 入场，不适合开关 / 分段（会「弹」）；设置页宜用 decelerating（如现有 `(0.2,0,0,1)`）。加载防闪烁规则对「检查更新 / 重新查询」可直接照抄。
## 8. 信息密度与信息架构
- **密度（实测 / 文档）**：菜单宽 250px、圆角 12px、padding 6px；菜单行高 36px、圆角 6px、padding 0 8px、14px/400；Tooltip 13px/1.3；Fieldset 卡 padding 20px、描述区 8/0/20、footer min-height 56px、padding 12/12/12/20、亮色 footer 底 `#FAFAFA` + 1px `#EBEBEB` 上边；Dashboard 低密度管理页约束 ~1000px、浏览页全宽；Table 支持 `virtualize`（5,000 行示例 + sticky ShowMore）。
- **Settings 页结构**：按主题分组为独立 Fieldset 卡（官方例：Personal Information / Security / API Access）；每卡 = Title + Subtitle + 内容 + 可选 footer（`FieldsetFooterStatus` 在左、`FieldsetFooterActions` 在右）；主操作一个（`Save Changes`），成对时 `Cancel / Apply Changes`；footer 状态行放「Last updated: March 10, 2025」式事实；锁定区 = disabled 内容 + highlight footer + DisabledWall；卡级错误 `type="error"`、警告 `type="warning"`，行内校验用 ErrorText / WarningText。
- **空状态与降级**：EmptyState 六类；错误态 = 正文 + 可复制 request ID + `Try Again`；no-results 引用查询词；权限态整页用 permission 变体，tile 级受限用 Note。Skeleton 仅用于已知布局的加载，不用于空状态。
- **操作层级**：一屏 1 个主操作 + 至多 1 个次操作；破坏性操作与成功 toast 1:1 配动词；不可逆确认需输入资源名；Undo 只在可安全回滚时提供，文案固定 `Undo`。
- 〔推断〕Geist 的「控制台密度」= 14px 基准字 + 36px 行 + 1px ring 划分，不靠大留白；手机 411dp 上需把 24px 的 gap 压到 12–16dp，但 footer 56px 与菜单行 36px 可原样保留（触屏 ≥48dp 需另扩命中区）。
## 9. 可访问性
**官方机制（事实）**
- Focus：`:focus-visible` 统一 `--ds-focus-ring`（2px 背景色间隔 + 2px 焦点色环，总 4px）；sticky header / footer / overlay 不得遮挡焦点；Modal focus trap、按 WAI-ARIA Patterns 移入 / 归还焦点；破坏性 Modal 初始焦点给 Cancel。
- 语义：原生元素（`button` `a` `label` `table`）先于 `aria-*`；图标按钮 `aria-label` 描述动作与对象；装饰 `aria-hidden`；toast / 行内校验 `aria-live="polite"`；品牌名 / 代码 token / 技术标识符包 `translate="no"`；标题层级 + skip link。
- 非颜色线索：状态 / 错误 / 图表必须配文字或图形（StatusDot 的 title / label；Badge 变体 + 文本）；"Convey the same meaning with text"。
- 目标尺寸：视觉 <24px 时命中区扩到 ≥24px；移动端最小 44px（Web Interface Guidelines）；design.md："at least 24×24px, aiming for 44px on coarse pointers"。
- 对比度立场：自称 "A high contrast, accessible color system"，**未声明 WCAG 等级**；Web Interface Guidelines 偏好 APCA over WCAG 2，但未公布逐对色的 APCA 数值。
- 其他：`touch-action: manipulation`、不禁用缩放、移动端输入字号 ≥16px、`scroll-margin-top`、色盲友好图表、hover / active / focus 对比度递增。

**实测与社区指出的短板**（数值为本研究自算或第三方实测；评价为第三方）
1. **边线不过 1.4.11**：默认边 gray-400 对 background-100 仅 1.19:1（亮）/ 1.46:1（暗）；卡片轮廓靠 8% alpha 发丝线，第三方审计（colors.dotui.org、geist-grid skill）指其「消失」、不能作唯一状态线索。
2. **亮色次文偏弱**：gray-700 `#8F8F8F` 对白 3.23:1，第三方审计（peach-mitao）判 12–13px 说明文字「读不动」，改用 `#666`；官方把 900 留给次文是对的（8.45:1）。
3. **APCA 与 WCAG 背离**：暗色 `#A1A1A1` on `#0A0A0A` 过 WCAG 7.66:1，但第三方测得 APCA ≈ Lc −50.9，低于正文 Lc 60 门槛（二手）。
4. **色阶非单调**：亮色 gray-400 `#EBEBEB` 比 gray-300 `#E6E6E6` 浅；blue-900 `#0068D6` 比 blue-800 `#0062D1` 亮；amber-700 比 amber-600 亮——按「步号越大越深」的直觉会翻车。
5. **alpha 叠加漂移**：亮色 10 档 gray-alpha 只有约一半能精确叠出对应 solid step，暗色几乎全部落空（第三方，二手）。
6. **焦点环硬编码背景色**：间隔层写死 `var(--ds-background-100)`，放在 `background-200` 或彩色卡上会出现一圈底色 halo（〔推断〕自 CSS 源码）。
7. **Web 尺寸假设**：36–40px 控件高度低于 44px 移动目标；focus ring 依赖 `:focus-visible`，触屏上不可见。

〔推断〕以 WCAG 2.2 AA+ 为目标时：继承 Geist 的文本层（900/1000）、焦点公式（4px 环）、语义与文案规则；但边线层必须新增 ≥3:1 的「强边线」档（或选 gray-alpha-600 级），触控目标统一 ≥48dp，不照搬 36–40px。

## 10. 反模式
- **视觉**：glow / gradient / glass / paper simulation / colored rails / ornamental shadows / fake depth；card-per-feature；nested cards；decorative icon tiles；badge / pill 充当编辑标签；all-caps eyebrow；装饰性编号；同一界面混用多套图标风格（design.md）。
- **色彩**：颜色无意义、好值自动绿；仅靠颜色传意；亮色把 700 当文本色（amber-700 1.80:1、red-700 3.91:1）；用 gray-alpha 画结构边；在非 background-100 表面套默认 focus ring；默认边框当唯一状态线索。
- **动效**：pulse status indicator；marquee / 打字光标 / parallax / bounce / cinematic transition / sound；`transition: all`；动 width / height / top / left；滚动 reveal 门控阅读；>5s 伴随动画无暂停；加载指示闪烁；无 reduced-motion 变体。
- **交互与组件**：一个界面三个 CTA（"Three CTAs is a smell"）；Skeleton 当空状态或永久装饰；把主操作放进 Tooltip（触屏不可达）；Toast 堆叠叙述一条 async 流程；破坏性按钮默认焦点不在 Cancel；用 disabled 掩盖「当前不可能」而不给原因。
- **文案**：破坏性按钮写 Confirm / OK / 裸动词；"successfully"；toast 动词与按钮不一致；"please"；placeholder 当 label；错误不点名字段与约束；NoteLabel 写 "FYI" / "Note"；Badge 叠两个 icon；按钮文字与图标重复 `aria-label`。
- **API / 工程**：把 `primary` `success` `ghost` `violet` 传作 Button `type`；把第三方变量层整体复制 / 翻译后覆盖；营销页做成文档、文档做成营销页（design.md）。
## 11. 工程代价
- **token 结构**：两层——原始 `--ds-*-value`（HSL 三元组）+ 语义 `--ds-*`（`hsla()`；P3 用 `oklch()`）；度量 `--geist-*`；动效 `--ds-motion-*`；文本类 `text-{heading,button,label,copy}-*`（Tailwind）；material 类 8 个。约 92 个颜色 token（9 色相 ×10 + 2 背景 + alpha，第三方估算）。
- **可用性**：`@vercel/geistcn` 与 `@vercel/geistcn-assets` 在公开 npm 返回 404（本轮实测），不能作依赖；组件 API 是 React 19 + Tailwind 语义，Java 自绘无法复用代码，只能复用规范与数值。
- **字体**：SIL OFL 1.1（可嵌入、可修改、可再分发；不得单独售卖字体；保留版权与许可声明）。npm `geist` 提供 `next/font` 入口与分入口（pixel / serif / variable）；但**无 CJK**（652 glyphs，387 Latin + 39 Cyrillic）；Android 自绘若打包需 OTF / TTF + 中文回退混排 → 体积与复杂度双增，〔推断〕不划算，只借度规。
- **许可限制**：文档与示例可读可学；Vercel logo / wordmark 属品牌资产，有使用条款（`/geist/brands.md`），禁止挪用到模块图标或截图。token 数值与命名是事实，可重实现并改名（建议不照抄 `--ds-*` 前缀以免混淆）。
- **可移植性矩阵**：纯标量可移植（色值、10 步角色、4px 基准、6/12/16 圆角、32/36/40 高度、150/200/300ms、焦点公式、文案规则）；不可移植（React 组件、Radix 行为、Tailwind 类、`Grid` 组件、`:focus-visible`、APCA 偏好、P3 OKLCH 需自写转换）。
- **生态对照**：Geist UI React（MIT，已归档，2.2.5，styled-jsx）不可作依赖；v0 / shadcn 系（Tailwind v4 `@theme inline` + OKLCH + `--radius: 0.625rem`）是另一套 token；Vercel Labs UI SDK（Apache-2.0 beta，50+ headless behaviors、55 unstyled 组件、Agent Bridge）解决键盘 / 焦点 / 弹层行为，不提供视觉。
- **落地成本（〔推断〕）**：只需「灰阶 10 槽 × 2 主题 + 1 焦点色 + 4 状态色（各 3–4 槽）」≈ 45–60 个常量，`Palette.java` 约 200 行内；无需引入构建期代码生成。
## 12. 审美取向
- **一句话**：工程师的瑞士排版——纯黑白灰的控制台，用 1px 发丝线和极紧的 Geist 大标题建立秩序，高饱和色只留给焦点与状态。
- **三个关键词**：Monochrome（单色）、Hairline（发丝线）、Swiss Console（瑞士网格 × 开发者控制台）。
- **一眼认出**：`#171717` on `#FFFFFF` / `#FAFAFA`（暗色 `#EDEDED` on `#0A0A0A`）；主按钮是黑白反转而非品牌色；6px 圆角控件 + 12px 浮层 + 16px 全屏；`0 0 0 1px` 半透明 ring 当边框；大标题 −0.06em 紧收、600 封顶；Geist Mono 的大写小标签与数字；蓝色只出现在 focus ring 与链接；网格导引线与三角 Vercel 标。
## 13. 主要来源
- 官方文档：vercel.com/geist/introduction、/colors、/typography、/materials、/grid、/button、/input、/select、/switch、/toggle、/tabs、/toast、/note、/modal、/table、/skeleton、/tooltip、/badge、/status-dot、/fieldset、/empty-state、/keyboard-input、/slider（含 `.md` 镜像）；vercel.com/font；vercel.com/design/guidelines；vercel.com/design.md
- 线上 CSS：vercel.com/geist/colors 页面引用的 3 个 `_next/static/immutable/chunks/*.css`（`--ds-*`、`--geist-*`、`--ds-motion-*`、`text-*` 类）
- 官方博文：vercel.com/blog/ai-powered-prototyping-with-design-systems（2025-08-22）
- 代码与包：github.com/vercel/geist-font；github.com/vercel-labs/ui；npm `geist`（registry.npmjs.org/geist，2026-12-28 查询）；`@vercel/geistcn` 404；`@geist-ui/react` 2.2.5；github.com/geist-org/geist-ui
- 第三方实测 / 审计（B 级）：peach-mitao/peach `vercel-geist-semantics-measured.md`；colors.dotui.org/geist（摘要）；shadcn.io/design/vercel；OpenDesigner `benchmarks/systems/geist.md`；keyframery《What is Vercel's UI SDK》；InfoQ 2026-11 报道
## 14. 对下滑快捷键设置页的可借鉴清单
> 现状基线（docs/design.md 2.0「纸墨仪」）：411dp、左右 16dp、卡片圆角 20dp / 内边距 16dp / 1px 描边 / 亮色 1.5dp 投影；`bg #F6F3EC / card #FEFDFB / fg #231D17 / border #E1DCD2 / primary #975100 / muted #F0ECE5`；按钮高 40dp 圆角 10dp；分段高 30dp 圆角 10dp；行高 56–62dp；Lucide 24×24 2px 线性图标；状态点 2.2s 呼吸环；按压 140–180ms、开关 / 分段 240ms、诊断 260ms、帮助面板 340/240ms。
1. **10 步色阶的「角色槽」**
   - 借什么：100/200/300 = 底 / hover / active，400/500/600 = 边 / hover 边 / active 边，700/800 = 高对比底，900/1000 = 次文 / 主文；light / dark 逐槽对应。
   - 怎么落：在 `Palette.java` 给每类可交互表面派生固定状态槽（rest / pressed / focused / disabled），替代「亮 5% 墨、暗 8% 白」的临时叠色；禁用态照 Geist 用 `muted` 底 + `mutedFg` 字 + `border` 边；诊断卡展开 / 收起的按压反馈不再自造色。
   - 风险：Android 没有 hover，200/500 两槽只能借给 focus / 展开态；照搬 gray-400 的 1.19:1 边线会违反 WCAG 1.4.11，必须另设 ≥3:1 的「强边线」槽给开关轨道、分段选中框、输入与错误卡。
2. **Border-first：内描边 ring 取代投影，圆角降档**
   - 借什么：`0 0 0 1px` ring 当边（亮 8% 墨 / 暗 14–15% 白）+ 圆角阶梯 6（控件）/ 12（浮层、卡）/ 16（全屏 sheet）；无重阴影。
   - 怎么落：卡片圆角 20→16dp、内边距 16dp 不动；亮色去掉 1.5dp 投影（或只留 1 层 1dp、4% 墨）；描边 alpha 化（暖墨 8–12%），暗色描边从 `#282E37` 改到 ~14% 白；按钮 / 分段 10→8 或 6dp 二选一后全站统一；帮助面板顶部圆角 16dp。
   - 风险：8% 发丝线在户外强光下会「消失」，信息边界（卡片对底）建议至少 12–16% 暖墨或 ≥3:1；去掉投影会削弱「纸」的厚度感，与「纸墨仪」品牌温度冲突，建议保留 1 档最弱投影做 A/B 对比。
3. **视觉高度与命中区分离（32/36/40 vs 48dp）**
   - 借什么：Geist 控件视觉高 32/36/40px 的紧凑阶梯 + 150ms 按压反馈；Web 指南「视觉 <24px 则命中区 ≥24px，移动 ≥44px」。
   - 怎么落：`PillButton` 视觉保持 40dp（=large），用 `onTouchEvent` 额外上下 4dp 判定把命中区做到 48dp；分段控件 30→32dp（=small）；顶栏帮助按钮视觉 40dp、命中 48dp；行高 56–62dp 已达标；字号放大时视觉高按 32→36→40 三档生长而非只拉高 padding。
   - 风险：相邻按钮 / 分段间距 8dp 时外扩命中区会重叠 → 只对独立按钮外扩，分段维持整条命中；大字号下 40dp 视觉高 + 48dp 命中区会挤占诊断卡空间，「重新查询 / 复制诊断」在 fontScale ≥1.3 时需折成两行。
4. **排版：大字号收紧、数字等宽、Mono 只包标识符**
   - 借什么：tracking ≈ −0.02em（≤20px）→ −0.04em（24–32px）→ −0.06em（≥40px）；标题 600 封顶、按钮 / 标签 500；tabular-nums 给一切参与比较的数字；Geist Mono 只给标识符 / 路径 / 版本 / 时间。
   - 怎么落：状态标题 19sp、页标题 17sp 的 tracking 从 −0.015/−0.02em 收紧到 −0.02em；诊断 8 行的标签列用 mono + 大写 + 正字距，值列右对齐并开 `tnum`；「重新查询」「复制诊断」按钮字重确认 500；相对时间、版本号、心跳毫秒全部 `monospace` + `tnum`。
   - 风险：负字距对中文无效，中英混排同一行会「拉丁紧、中文松」→ 只对纯拉丁 / 数字串应用收紧；系统 `monospace` 的中文回退字宽约为拉丁 2 倍，诊断行在 411dp 可能溢出 → 按脚本切字族（拉丁 mono + 中文 sans），或整行 sans + `tnum`。
5. **状态点静止 + 颜色不单独表意**
   - 借什么：Geist StatusDot 只在 BUILDING / QUEUED 动画、终态静止、不加 spinner；状态文案与 `aria-label` 自描述；Badge 变体带文字。
   - 怎么落：取消 2.2s 呼吸环，改为静态 8dp 状态点（success / warning / danger）+ 19sp 状态标题 + 相对时间；只在用户点「重新查询」后播一次 260ms 淡入脉冲，`areAnimatorsEnabled()==false` 时跳过；`contentDescription` 写成「状态：运行中，2 分钟前更新」；异常时同时改卡片着色与副标题文案（已有），不再只靠颜色。
   - 风险：失去持续活性提示后用户可能误以为数据卡死 → 用「更新于 X 前」+ 点击刷新的触感补偿；若产品坚持呼吸环，需离屏停表、周期 ≥2s 且仅 RUNNING 态。
6. **动效 token 与加载防闪烁**
   - 借什么：150ms 微交互 / 200ms popover / 300ms overlay + scale 0.96；reduced-motion 全部即时落终态；loading 延迟 150–300ms 出现、最短可见 300–500ms。
   - 怎么落：按压保持 140–180ms、开关 / 分段 240ms 收口到 ≤240ms；帮助面板 340→300ms 并把内容入场从位移改为 `scale 0.96→1`（一次 `canvas.scale`，不改布局高度）；诊断展开 260→200ms；「检查更新 / 重新查询」加 show-delay 200ms + min-visible 350ms；`ValueAnimator.areAnimatorsEnabled()==false` 时全部 `end()`。
   - 风险：Geist 的 swift 曲线 `(.175,.885,.32,1.1)` 带 overshoot，在开关与分段上会显得「弹」，不建议替换现有 `(0.2,0,0,1)`；`canvas.scale` 在 120Hz 低端机需确保只做一次 transform、不重排 StaticLayout；最短可见时长会让「很快完成」的刷新看起来变慢。
7. **Fieldset 式设置卡 + 文案语法 + Undo**
   - 借什么：一卡 = Title + Subtitle + 控件 + 可选 footer（状态行 + 主操作）；`type=error|warning` 染整卡而非染正文；完成式 `{Noun} {past-participle}`、按钮 Verb + Noun、破坏性默认焦点 Cancel、Undo 5–10 秒。
   - 怎么落：偏好卡 4 行标签改为「开启时为真的短语」（震动反馈 / 详细日志），说明只写 ON 态；诊断卡 footer 加「上次查询：HH:mm」状态行并保留「重新查询」「复制诊断」两个 Verb + Noun 按钮；异常时整卡 8% danger 底 + danger 描边；Snackbar 对「恢复默认」提供 `撤销`（Undo），停留 6 秒。
   - 风险：中文无 Title Case，需退化为「2–6 字动宾短语」并统一现有文案；给每张卡加 footer 会让 411dp 首屏更挤（现首屏 2 卡 + 4 行）；Undo 需要全量旧配置快照，与「设置即时写入」架构冲突，需加 1 个内存快照槽。
8. **单色优先的比例，而不是换掉赭石**
   - 借什么：Design in monochrome——界面约 95% 灰度；强调色只给主操作、选中、焦点；状态色只给状态；主按钮可用黑白反转。
   - 怎么落：赭石的使用面积从「映射键浅底 `accentSoft` + 选中键填充 + 主按钮 + 开关 + 分段滑块」收缩为「选中 + 主操作」；5 个映射键的未选中态回到 `muted` 底 + `accentLine` 1px 边；「复制诊断」可改黑白反转（fg 底、bg 字）作为唯一高强调动作，赭石留给开关与选中；焦点环用独立 `focus` 令牌（2dp 环 + 2dp 间隔），在亮暗底都 ≥3:1。
   - 风险：赭石是「纸墨仪」品牌核心，收缩过头会丢辨识度；引入蓝色 focus 会产生第二个强调色，与暖色体系冲突 → 可保留赭石作 focus，但需把亮色 primary `#975100` 与暗色 `#E3A95E` 分别校验对相邻底 ≥3:1（现对比度契约只覆盖文本）；黑白反转按钮的「冷感」需截图验证。
