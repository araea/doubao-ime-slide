# IBM Carbon Design System 研究档案

| 元信息 | 内容 |
| :--- | :--- |
| 名称 | Carbon Design System（IBM Carbon；当前稳定线 v11，v12 处于 beta） |
| 维护方 | IBM（Apache-2.0 开源；主仓库 `carbon-design-system/carbon`；另有 Carbon for Products、Carbon for AI、Carbon for Charts 与社区维护的 Cloud / AEM / IBMer / Salesforce / React Native 包） |
| 官方地址 | https://carbondesignsystem.com/ · https://github.com/carbon-design-system/carbon · https://www.ibm.com/design/language/ · 站点提供全量 `.md` 源页（索引见 https://carbondesignsystem.com/llms.txt） |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**：官方站点 `.md` 原文 + 官方 npm 包（`@carbon/themes@11.88.0`、`@carbon/type@11.73.0`、`@carbon/layout@11.65.0`、`@carbon/motion@11.59.0`、`@carbon/colors@11.64.0`、`@carbon/styles@1.122.0` 编译 CSS）逐值核对；标 (B) 为 HTML 页/搜索摘要；「推断：」为本报告判断；「更正：」为与任务简报不一致处 |
| 版本快照 | GitHub Releases：最新 `v12.0.0-beta.24`（2026-12-24），稳定线 `v11.123.0`；npm `latest`：`@carbon/react` 1.123.0 · `@carbon/styles` 1.122.0 · `@carbon/web-components` 2.70.0；`v12-beta` 线：react 2.0.0-beta.17 / web-components 3.0.0-beta.21 / themes 12.0.0-beta.3；仓库 9.7k stars / 2.4k forks / 377 contributors；周下载 `@carbon/styles` 25.5 万、`@carbon/react` 18.1 万、`@carbon/web-components` 7.3 万（均为 2026-12-28 查询） |

> **一句话**：Carbon 是「企业级、数据密集、冷静精确」的 IBM 官方设计系统——8px 网格 + 14px productive 正文 + 灰阶分层 + 唯一 IBM Blue 强调色，用 productive / expressive 双模（排版与动效）和 4 套主题、角色化 token 把可访问性写进底座。
> **读法**：未标注的数值/原则均来自官方原文或官方包源码（A/B）；以「推断：」开头的是本报告判断，综合时可推翻。

---

## 1. 身份与定位

- **事实**：Carbon 是 IBM 的开源设计系统，「Built on the IBM Design Language」，含可运行代码、设计工具、人机界面指南与社区。名字取自碳元素「由简单化合物组合成复杂结构」。资金来源与需求来自 IBM，但开源供任何人使用与贡献 (A)。
- **事实 · 生态分层**：Carbon Core（基础组件/模式/指南）→ Carbon for Products（IBM 软件产品用的 React 扩展，组件更多更复杂）→ Carbon for AI / Carbon for Charts；社区维护包含 Carbon for Cloud、Carbon for AEM、Carbon for IBMer Experience、Carbon for Salesforce、**Carbon React Native**（`@carbon/react-native` 9.x，TypeScript，Apache-2.0，社区包）(A/B)。**没有官方 Android/Compose 实现**。
- **事实 · 版本**：v11 为当前稳定线（2026-12 仍以每周多次节奏发 `v12.0.0-beta.N`，稳定补丁为 `v11.1xx`）。v11 的标志：`@carbon/styles` + CSS 自定义属性 `--cds-*`、`@carbon/react`、`@carbon/web-components`（Lit 3）、四主题 White / g10 / g90 / g100、IBM Plex。v12 预览要点：主题 token 改用 **OKLCH** 生成（71 个基础 token，仅在 `v12-light/v12-dark` 深导入，非公开 API）；按钮默认圆角从 0 变为 `$border-radius-max` 全圆；Menu/Popover 圆角 4/8px；Tag 去胶囊；Popover 去三角 (A：`docs/migration/v12.md`)。
- **事实 · 2x Grid 与版本的关系**：2x Grid 是 IBM Design Language 的几何基础，自 v10 起贯穿 Carbon；v11 文档把它归入 Foundations，并给出固定/流体/混合三种网格与 5 档断点 (A)。
- **事实 · 活跃度**：仓库最近提交为当日；issue/PR 官方承诺「Every issue and pull request receives a response」；377 名贡献者 (A)。
- **推断**：Carbon 的结构是「设计语言 → token 包 → 多框架实现」，对纯 Canvas 自绘工程而言可复用的是**数值与规则**（可整包转成一个 Java 常量类），组件代码与主题切换机制零复用。

## 2. 设计哲学与核心理念

**Carbon 的五条 guiding principles（官方原文，A）**

| 原则 | 含义 |
| :--- | :--- |
| Carbon is open | 分布式协作，用户即作者，鼓励贡献 |
| Carbon is inclusive | 为所有能力与处境的人设计、构建，可访问是底线 |
| Carbon is modular and flexible | 组件按需组合，最大执行弹性 |
| Carbon puts the user first | 以对真实用户需求的严格研究为准 |
| Carbon builds consistency | 一切元素从 IBM Design Language 出发，天然一致 |

- **更正**：任务简报中的「Carbon 3 条设计准则」在现行官网未找到对应原文；最接近的「三条」是 **Enterprise Design Thinking 三原则**：*A focus on user outcomes*、*Restless reinvention*（treat everything as a prototype）、*Diverse empowered teams*；配一个循环 **The Loop**：Observe → Reflect → Make (A)。
- **事实 · IBM Design Thinking 的 Keys**：**Hills**（写成有意义的用户成果的意图陈述，「tell you where to go, not how to get there」）、**Playbacks**（把相关方带入 Loop 讲故事、换反馈、暴露错位）、**Sponsor users**（「real-world users that regularly contribute their domain expertise to your team」，官方建议每个 Hill 至少配一名）。二手资料称每个项目最多 3 个 Hill、按 Who / What / Wow 拆写 (B)。
- **更正 ·「2× thinking」**：未找到名为 "2x thinking" 的 IBM 官方原则；官方概念是 **2x Grid**（「divide or multiply by two」的网格观）。可视为简报把 2x Grid 与 Design Thinking 混称，不建议在综合稿中当术语引用。
- **事实 · IBM Design Language 四原则**（2026-12-14 更新）：*Carefully Considered*（design is an exercise of decision-making）、*Uniquely Unified*、*Expertly Executed*、*Positively Progressive*；哲学口号 *Think → Guide*、*Here → There*、*Design is how we build bonds*，以及「A by-product of every experience with IBM should be time—time saved or time well-spent」(A)。
- **事实 · data-dense 取向**：Carbon 出身于 Cloud console 的设计系统；productive 字阶存在的理由就是「space efficiency is key… keeping content condensed」；Expressive 面向阅读与营销页 (A)。
- **推断**：三条内核可抽出用于综合——**可访问是契约**（对比度、键盘、禁用/只读语义都有成文规则）、**单一强调色**（灰阶是主角，Blue 60 只给主操作/焦点/链接）、**密度优先**（同一套 token 通过尺寸档位调密度，而非两套样式）。

## 3. 度量体系

- **2x Grid 基本单位**：现行官网原文「The basic unit of 2x Grid geometry is the **8-pixel square mini unit**」；IBM Design Language 2x Grid 页亦写「The **8px** mini unit guides everything in both software product and web environments」。**更正**：任务简报的「mini unit 4px」与现行原文不符；4px 是 `spacing-02`，2px 是 `spacing-01`。mini unit 随媒介与视距变化（手持印刷 2mm、海报 8mm……），产品/Web 固定 8px。尺寸倍率 1x/2x/3x/4x/6x/8x/10x/12x。
- **网格类型**：流体（列宽按 2 的幂相除）、固定（以 sizing scale 的盒子平铺，列数随宽增长）、混合（如 Header 宽流体/高固定）。内外边距永远是 mini unit 的固定倍数：所有标准断点 **padding 16px**；有 gutter 时「margin 与 padding 等值，合计 gutter 32px」；文字永远贴 padding 对齐。常用宽高比 1:1、2:1、2:3、3:2、4:3、16:9。
- **断点**：Small 320 / 4 列 / margin 0；Medium 672 / 8 列 / 16px；Large 1056 / 16 列 / 16px；X-Large 1312 / 16 列 / 16px；Max 1584 / 16 列 / 24px。

| Spacing token | 01 | 02 | 03 | 04 | 05 | 06 | 07 | 08 | 09 | 10 | 11 | 12 | 13 |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| rem | .125 | .25 | .5 | .75 | 1 | 1.5 | 2 | 2.5 | 3 | 4 | 5 | 6 | 10 |
| px | **2** | **4** | **8** | **12** | **16** | **24** | **32** | **40** | **48** | **64** | **80** | **96** | **160** |

- **其它尺寸 token（@carbon/layout 11.65.0，A）**：fluid-spacing 0 / 2vw / 5vw / 10vw；container-01..05 = 24 / 32 / 40 / 48 / 64px；size-xs..2xl = 24 / 32 / 40 / 48 / 64 / 80px；icon-size 01/02 = 16 / 20px；layout-01..07 = 16 / 24 / 32 / 48 / 64 / 96 / 160px。
- **圆角**：`border-radius-00` 0 · `-02` 2px · `-04` 4px · `-08` 8px · `-16` 16px · `-24` 24px · `-max` 999999px。v11 默认组件为 **0 圆角**（按钮 `$button-border-radius: 0`，Tile 直角）；v12 预览改为按钮全圆、Tile/菜单/弹层 4–8px（A）。
- **控件高度标尺**：Button xs 24 / sm 32 / md 40 / lg 48（productive 与 expressive 同高）/ xl 64 / 2xl 80（后两档为 full-bleed）；Data table 行高 xs 24 / sm 32 / md 40（默认）/ lg 48 / xl 64（容纳两行）；Toggle 默认 **48×24**（滑块 18）、small 32×16（滑块 10）；输入框默认高 **40px**。
- **表单堆叠**：标签顶对齐（唯一提供的排布）；独立页表单字段间距 **32px**，容器内（侧栏、弹窗、Tile）可降到 24 或 16px；组间距比字段间距大一档（24→32、32→40）；最后一个输入到按钮组 **48px**。
- **推断**：411dp 手机可把 Carbon 的「8px 节奏 + 16px 边距 + 12/16/24 三档内距」直接落地；Carbon 的 40px 控件 + 上下 16px = 72px 行高偏松，设置行可折中 56px（40 控件 + 8×2）。

## 4. 色彩与表面

- **色板**（@carbon/colors 11.64.0，A）：14 个家族——black、white、yellow、orange、red、magenta、purple、blue、cyan、teal、green、**gray**、**coolGray**、**warmGray**；每个彩色家族 10 个档（10 最浅→100 最深），加 100 个 hover 变体。gray（中性）为默认灰；coolGray/warmGray 为独立备选灰。
- **Gray 10→100**：`#f4f4f4 #e0e0e0 #c6c6c6 #a8a8a8 #8d8d8d #6f6f6f #525252 #393939 #262626 #161616`。**Blue 10→100**：`#edf5ff #d0e2ff #a6c8ff #78a9ff #4589ff #0f62fe #0043ce #002d9c #001d6c #001141`；Blue 60 `#0f62fe` 是全系统主操作色。
- **四主题**：White（`$background` `#ffffff`）、Gray 10（`#f4f4f4`）、Gray 90（`#262626`）、Gray 100（`#161616`）；`@carbon/react` 默认 White。用法靠主题类/属性：`.cds--white|g10|g90|g100` 或 `[data-carbon-theme='g100']` 下 `@include themes.theme($g100)`；可局内嵌套（inline theming）、可按 `prefers-color-scheme` 自动切 g10/g100 (A)。
- **取色范围规则**：亮主题 enabled UI 用 White–Gray 20、文字/图标用 Gray 100–Gray 60；暗主题 enabled UI 用 Gray 100–Gray 70、文字/图标用 White–Gray 50；disabled 亮：White–Gray 50，暗：Gray 90–Gray 40。
- **分层模型（layering model）**：亮主题每加一层在 White 与 Gray 10 间交替（White 主题：bg White → layer-01 Gray10 → layer-02 White → layer-03 Gray10；g10 相反）；暗主题**每加一层提亮一档**（g90：Gray90 → 80 → 70 → 60；g100：Gray100 → 90 → 80 → 70）。规则：亮色主题「Avoid use of midtones」（Gray 10 下拉置于 White 背景）；暗色主题「Do not apply components that are darker than the background unless using high-contrast mode」。高对比时刻用 `inverse` token（如 tooltip）。
- **核心 token 组**（10 组）：Background · Layer（含 layer-accent）· Field · Border · Text · Link · Icon · Support · Focus · Syntax（+ overlay / highlight / interactive / toggle-off / skeleton 等杂项）。**层集必须同号配套**：组件在 `layer-01` 上就用 `-02` 层集（field-02、border-strong-02…），在 `layer-02` 上用 `field-03`；border 与同号 field 配对。
- **交互态推导**（light 灰阶）：hover = 半档（100–70 提亮半档、60–White 压暗半档，如 layer-hover-01 `#e8e8e8`）；active = 两整档（`#c6c6c6`）；selected = 一整档（`#e0e0e0`）；overlay 全主题 `rgba(0,0,0,0.6)`；`$background-hover` `rgba(141,141,141,0.12)`、active 0.5、selected 0.2（White，A）。

| 语义 token（A，四主题逐值） | White | Gray 10 (g10) | Gray 90 (g90) | Gray 100 (g100) |
| :--- | :--- | :--- | :--- | :--- |
| `background` | `#ffffff` | `#f4f4f4` | `#262626` | `#161616` |
| `layer-01 / 02 / 03` | `#f4f4f4 / #ffffff / #f4f4f4` | `#ffffff / #f4f4f4 / #ffffff` | `#393939 / #525252 / #6f6f6f` | `#262626 / #393939 / #525252` |
| `layer-hover-01 / active-01 / selected-01` | `#e8e8e8 / #c6c6c6 / #e0e0e0` | 同左 | `#474747 / #6f6f6f / #525252` | `#333333 / #525252 / #393939` |
| `field-01 / 02` | `#f4f4f4 / #ffffff` | `#ffffff / #f4f4f4` | `#393939 / #525252` | `#262626 / #393939` |
| `border-subtle-00 / 01` | `#e0e0e0 / #c6c6c6` | `#c6c6c6 / #e0e0e0` | `#525252 / #6f6f6f` | `#393939 / #525252` |
| `border-strong-01` · `border-interactive` | `#8d8d8d` · `#0f62fe` | `#8d8d8d` · `#0f62fe` | `#8d8d8d` · `#4589ff` | `#6f6f6f` · `#4589ff` |
| `text-primary / secondary / helper` | `#161616 / #525252 / #6f6f6f` | 同左 | `#f4f4f4 / #c6c6c6 / #c6c6c6` | `#f4f4f4 / #c6c6c6 / #a8a8a8` |
| `text-error` · `link-primary` | `#da1e28` · `#0f62fe` | 同左 | `#ffb3b8` · `#78a9ff` | `#ff8389` · `#78a9ff` |
| `support-error / success / warning / info` | `#da1e28 / #24a148 / #f1c21b / #0043ce` | 同左 | `#ff8389 / #42be65 / #f1c21b / #4589ff` | `#fa4d56 / #42be65 / #f1c21b / #4589ff` |
| `support-*-inverse`（error/success/info） | `#fa4d56 / #42be65 / #4589ff` | 同左 | `#da1e28 / #24a148 / #0043ce` | 同 g90 |
| `focus` · `focus-inset` · `focus-inverse` | `#0f62fe` · `#ffffff` · `#ffffff` | 同左 | `#ffffff` · `#161616` · `#0f62fe` | 同 g90 |
| `toggle-off` · `highlight` | `#8d8d8d` · `#d0e2ff` | 同左 | `#8d8d8d` · `#002d9c` | `#6f6f6f` · `#001d6c` |

- 其它：`text-disabled` 亮 `rgba(22,22,22,.25)` / 暗 `rgba(244,244,244,.25)`；`text-placeholder` 同色 40%；`text-on-color` 白；`background-brand` `#0f62fe`（四主题同）；`interactive` `#0f62fe`（暗 `#4589ff`）；`link-visited` `#8a3ffc`（暗 `#be95ff`）；`border-strong-01` 与 `interactive` 承担 3:1 非文本对比；`toggle-off` 标注「3:1 AA contrast」。
- **对比度契约**：正文 4.5:1；大字 3:1（≥24px regular/light 或 ≥19px semibold）；UI 组件与图形 3:1；焦点态须过 3:1；disabled 不受 WCAG 对比约束、也无 hover/focus。
- **推断**：Carbon 用「灰阶层叠 + 一个蓝」换来的秩序感，映射到纸墨仪即「纸/卡/雾三层 + 唯一赭石」；需警惕 Carbon 的 `support-warning` `#f1c21b` 在 White 上仅约 1.6:1（计算值），所以官方警告文案用 `$text-primary`、只有图标用黄色——这是「状态色 ≠ 文本色」的范例。

## 5. 排版体系

- **字族**（IBM Plex，开源 ibm/plex）：Sans `'IBM Plex Sans', system-ui, -apple-system, … sans-serif`；Serif `'IBM Plex Serif', Georgia, Times, serif`；Mono `'IBM Plex Mono', Menlo, 'DejaVu Sans Mono', … monospace`（@carbon/type，A）。
- **字重**：Light 300 / Regular 400 / SemiBold 600（+ 斜体，仅用于强调词、作品名、术语，不用于长文；Semibold 适合小节标题，不用于长文本）。**字阶**：单一公式，y₀ = 12px，12/14/16/18/20/24/28/32/36/42/48/54/60/68/76/84/92。
- **两套 type set**：**Productive** 基准 14px、紧凑、标题固定（fixed）；**Expressive** 基准 16px、编辑式、标题随断点变化（fluid）。Body 与 Utility 用后缀区分：`-01` productive、`-02` expressive。配对规则：`body-compact-01` 配 `heading-compact-01`，`body-01` 配 `heading-01`。**混合使用**：只在「整页或 banner、无容器包裹」的 expressive moment 互换；同一组件/离散任务内不混两套。

| Token（productive 为主，A） | 字号 / 行高 | 字重 | 字距 | 备注 |
| :--- | :--- | :---: | :---: | :--- |
| `label-01` / `label-02` | 12/16 · 14/18 | 400 | +0.32px · +0.16px | 表单标签、组标签 |
| `helper-text-01` / `-02` | 12/16 · 14/18 | 400 | +0.32px · +0.16px | `$text-helper` |
| `body-compact-01` / `body-compact-02` | 14/18 · 16/22 | 400 | +0.16px · 0 | 紧凑正文（↔ body-short） |
| `body-01` / `body-02` | 14/20 · 16/24 | 400 | +0.16px · 0 | 长正文（↔ body-long） |
| `code-01` / `code-02` | 12/16 · 14/20 | 400 | +0.32px | 等宽 IBM Plex Mono |
| `heading-01` · `heading-compact-01` | 14/20 · 14/18 | 600 | +0.16px | heading-compact-01 = `productive-heading-01` |
| `heading-02` · `heading-compact-02` | 16/24 · 16/22 | 600 | 0 | heading-compact-02 = `productive-heading-02` |
| `heading-03` → `heading-07` | 20/×1.4 · 28/×1.286 · 32/×1.25 · 42/×1.199 · 54/×1.199 | 400, 400, 400, **300**, **300** | 0 | fixed |
| `fluid-heading-03` → `-06` | 20→24 · 28→32 · 32→60(300) · 32→60(600) | 400 / 600 | 0 | expressive，随断点变 |
| `fluid-display-01` → `-04` | 42 → 76 / 76 / 84 / 122+ | 300（-02 为 600） | 大字号负字距 | 仅页面级，禁止放进容器 |

- **规则**：sentence-style capitalization（除专名外仅首词大写）；正文保持中性色，Blue 只给链接与主操作，彩色字只给代码、警告、提示；图标与相邻文字同色、居中对齐。
- **推断**：用于中英混排时，Carbon 的 12/14px 对中文偏小；可借其「层级比例」（14→16→20→28）而把基准抬到 15–16sp，并把 +0.16/+0.32px 字距对中文归零（中文字距由字面自带）。

## 6. 组件语法

- **组件清单（Core，41 个，A）**：Accordion、AI label、Breadcrumb、Button、Checkbox、Code snippet、Contained list、Content switcher、Data table、Date picker、Dropdown、File uploader、Form、Inline loading、Link、List、Loading、Menu、Menu buttons、Modal、Multiselect、Notification、Number input、Pagination、Popover、Progress bar、Progress indicator、Radio button、Search、Select、Slider、Structured list、Tabs、Tag、Text input、Tile、Toggle、Toggletip、Tooltip、Tree view、UI shell。**Patterns（18）**：common-actions、dialogs、disabled-states、disclosures、empty-states、filtering、fluid-styles、forms、global-header、loading、login、notifications、overflow-content、read-only-states、search、status-indicators、text-toolbar 等。
- **状态语法**：enabled / hover / active / focus / disabled / **read-only** / invalid / warning / selected / skeleton。要点（A）：**disabled** = 组件 50% 透明、文字 25%、无 hover、不进屏幕阅读器，不受对比约束；**read-only** = 可聚焦、可被读屏读出、通过对比度、去掉一切可交互暗示（无 hover、无下划线），用于「流程进行中/锁定/权限」三类场景，不能拿来当 disabled 的替代；**invalid** = 边框 `$support-error` + 文案 `$text-error` + 错误图标；**warning** = 文案 `$text-primary` + 图标 `$support-warning`（黄不作文字）。
- **Button**：五变体 **primary / secondary / tertiary / ghost / danger**（danger 有 primary、tertiary、ghost 三式）。规则：每屏/每弹窗只一个 primary；secondary 只能与 primary 成对、承担否定动作（Cancel/Back），不得单独或表正向；同组不得两个高强调；组内按钮等宽；不做「只有名词」的标签，用「动词 + 名词」；标签左对齐、溢出换行不截断。尺寸 7 档（24/32/40/48/48/64/80px），不混用。
- **Toggle**：给「开/关即时生效」的二元设置；默认 48×24 或 small 32×16；关 = `$toggle-off`、开 = `$support-success`、滑块白；标签 `$label-01`（12px）≤ 3 词、状态文字 `$body-compact-01`（14px）；有 on/off/focus/disabled/read-only/skeleton。
- **Content switcher**：高对比（选中块 `$layer-selected-inverse` `#161616` + `$text-inverse` 白，未选 `$text-secondary`）与低对比（`$content-switcher-*`）两式；未选 hover `$background-hover`；选中态聚焦用 `$focus-inset` 内框。
- **Tile**：官方明确「**Carbon 没有 card 组件**」；Tile 是卡片的地基，四变体 base / clickable / selectable / expandable；**与页面同平面、无 elevation、禁止投影**；最小高度 2:1 宽高比；clickable tile 内不得再放交互元素；base tile 里的链接放左下、按钮撑满底部；组内不混变体。
- **Structured list**：default / selectable；按列排布「标签—值」的浏览型列表，行可含图标/多列；v12 选择态改用 `selection` prop 与常显单选图标。
- **Notification**：status（error / warning / success / info）× type（**Inline** 常驻可带一个 ghost 操作；**Toast** 短时滑入滑出，带操作则常驻直至用户关闭；**Actionable**）；另有 callout、banner、panel、modal；高对比样式用于紧急，低对比用于补充，二者不可混用；toast 固定宽度、正文 ≤ 3 行。
- **Data table**：行高五档（24/32/40/48/64px，默认 md 40），表头与行高一致，toolbar/pagination 高度随行高配对；列间距 16px；至少 3 列；行文字 `body-compact-01`。
- **Form**：标签顶对齐、1–3 词、不加冒号；helper 用描边「i」图标而非「?」；失焦时行内校验、错误文案写清「发生了什么 + 怎么改」；按钮写具体动作（不要 Submit）；主次按钮不可顶对齐。
- **推断**：我们的设置页「开关行 / 分段行 / 操作行 / 按钮 / 诊断卡 / 帮助面板 / 提示条」可一一映射到 Toggle / Content switcher / Button tertiary / Tile(expandable) / Modal+Notification，语法层面可直接借用状态定义。

## 7. 动效规律

- **两种风格**：**Productive**「creates a sense of efficiency and responsiveness, while remaining subtle and out of the way」——用于任务时刻（button 状态、dropdown、展开信息、表格/图表渲染）；**Expressive**「enthusiastic, vibrant, highly visible」——只给少数重要时刻（打开新页、点主操作、系统警示、通知出现）；productive 显著更快。
- **Easing（A）**：

| 曲线 | Productive | Expressive |
| :--- | :--- | :--- |
| standard（全程可见） | `cubic-bezier(0.2, 0, 0.38, 0.9)` | `cubic-bezier(0.4, 0.14, 0.3, 1)` |
| entrance（进入） | `cubic-bezier(0, 0, 0.38, 0.9)` | `cubic-bezier(0, 0, 0.3, 1)` |
| exit（离开） | `cubic-bezier(0.2, 0, 1, 0.9)` | `cubic-bezier(0.4, 0.14, 1, 1)` |

- **Duration token（A）**：`fast-01` 70ms（button/toggle）· `fast-02` 110ms（fade）· `moderate-01` 150ms（小展开、短距离）· `moderate-02` 240ms（展开、系统通信、toast）· `slow-01` 400ms（大展开、重要通知）· `slow-02` 700ms（背景压暗）。时长随位移/尺寸增大（非线性的时长标尺，官方有 Motion Generator）。
- **自检清单（A）**：微交互对用户输入用 ease-out、时长落在 **90–120ms**；「on mobile screens, subtle motions may be easily missed」；每个动作有目的、可响应、细致、不打扰（「best interface motion may go unnoticed」）。
- **编排（A）**：运动路径沿网格、**从不走对角线**（用圆角拐弯）；同类语义同运动（展开表格行与开 dropdown 同为 productive + entrance + standard，仅时长按尺寸不同）；离开视野但仍「停留在附近」的面板（侧栏）用 standard 而非 exit；多层元素错峰入场（如表格行每行 20ms，总时长 ≤ 500ms）；入场顺序：静态外壳 → 静态正文 → 动态内容 → 主操作 → 动画内容。
- **减少动态效果（A）**：「Always provide alternatives for interface state transitions… Consider simplified or reduced motion designs for mobile and tablet… always a way to communicate similar messages statically」；`@carbon/styles` 编译 CSS 含 81 处 `prefers-reduced-motion: reduce` 规则。
- **推断**：设置页属于纯任务界面，全站只用 productive；expressive 最多留给「状态由异常转正常」的瞬时强调；exit 应比 entrance 快。

## 8. 信息密度与信息架构

- **密度杠杆（A）**：① 尺寸档——Data table 行高 24–64 五档、Button 七档、Toggle 大小两档；② spacing scale——允许在断点处整档跳变（「跳一档 spacing」是官方认可做法），token 本身不响应式；③ 容器形态——default style（productive、可固定/流体宽）vs **fluid style**（贴容器边、用于 expressive moment 或模态/表单内，**不许用于密集或复杂表单**）；④ 版面——「Sections of a UI are allowed to be dense, but the whole page should not be crowded」，需要白空间让眼睛休息。
- **2x Grid 密度指引**：「For dense content, use mini units for further alignment and spatial guidance」；密集数据（如数据可视化）用固定 mini unit 网格而非流体列；关键线（key lines）纵横都要对齐。
- **页面模板/模式**：UI shell（global header + 侧导航 + 内容区 + 页脚）、Forms、Notifications、Disclosures（accordion / expandable tile / tabs）、Empty states、Loading、Status indicators、Dialogs；Carbon for Products 在其上再叠 21+ 组件与复杂模式 (B)。
- **层次**：默认最多三层 layer（base / layer-01 / layer-02 / layer-03）；更深的层次用 inline theming 的 inverse 面或浮层（modal/popover 带 overlay）。
- **推断**：手机设置页应对应「单列 + 16dp margin + 两层（页面 / 卡片）+ 卡内再分一层（控件底）」；信息架构上 Carbon 的「可展开 Tile」「Disclosure」与「状态指示 + 行内通知」正对应纸墨仪的诊断卡与状态卡。

## 9. 可访问性

- **目标（A）**：遵循 IBM Accessibility Checklist（基于 WCAG AA、Section 508 与欧洲标准）；Carbon 称主题在标准四套下满足对比度（WCAG AA：正文 4.5:1，大字 3:1，UI 组件 3:1）；「Don't rely on color alone to convey meaning」；色盲影响 8% 男性 / 0.4% 女性、低视力约 4% 人口。
- **焦点（A）**：编译 CSS 中 101 条 `outline: 2px solid var(--cds-focus, #0f62fe)`——**2px 实线焦点环**为主，另配合 `$focus-inset`（亮白/暗 `#161616`）做内衬、`$focus-inverse` 用于高对比面；按钮规范写 focus = border `$focus` + inset `$focus-inset`（1px）；焦点色须对相邻色 ≥ 3:1。亮主题焦点 Blue 60，暗主题焦点白。
- **触摸目标（A）**：交互图标「All touch targets for interactive icons need to be **44px or larger**」；官方示例 22px 图标置于 48px 目标中央。组件高度档（40px 输入、24px xs 控件）与 44px 命中区需分开看。
- **键盘（A）**：tab 顺序「header → 主导航 → 内容导航（从左到右、从上到下）→ 页脚」；优先原生语义元素与内置键盘行为，ARIA 只作补充；landmarks 告知屏幕阅读器区域；Enter/Space 激活。
- **屏幕阅读器与内容（A）**：标签要有意义（「Read more about pricing」而非「Click here」）；表格用 `<th>`/`scope`/`caption`；数据可视化配数据表替代；避免破折号、缩写（首次出现给全称）；减少认知负担。
- **IBM Equal Access**：开源仓库 `IBMa/equal-access` 承载 IBM Equal Access Toolkit 的自动化检查工具（浏览器扩展、CI 规则引擎）与指南，归属 ibm.com/able/toolkit 的 Verify 阶段 (A)。
- **推断**：Carbon 文档基准写的是 WCAG 2.1/AA + IBM checklist；面向 WCAG 2.2 时，Carbon 的 44px 目标远超 2.2 的 24×24 最低线，2px 焦点环对应「Focus Not Obscured」需在自绘里保证焦点环不被卡片裁剪。Android 侧对应：`setFocusable` + `onFocusChange`、`stateDescription`、`accessibilityLiveRegion`。

## 10. 反模式

- **按钮**：同组两个高强调/两个 primary；secondary 单独出现或表正向动作；secondary 与非 primary 混用；tertiary 与 danger tertiary 并排、primary 与 danger ghost 并排；组内按钮不等宽或混尺寸；截断按钮标签；只有名词的标签；标签居中；把「Submit」这类泛动词当标签。
- **表面**：给 Tile 加投影或拿它做通知/浮层（该用 modal/popover/dialog）；组内混 Tile 变体；clickable tile 内放交互元素；亮主题用中间调（「Avoid use of midtones」）；暗主题在背景上叠比背景更暗的组件（高对比模式除外）；跨模式切换带色背景的插图。
- **状态**：用 disabled 表达「暂时不可用但需要被读屏读到」的语义（应用 read-only）；把 read-only 当 disabled 用；disabled 还保留 hover/焦点；用颜色单独表示 error/success；用黄色 `#f1c21b` 当白底文字。
- **排版**：同一组件/区域混用 productive 与 expressive；把 fluid heading/display 放进容器；长文用 SemiBold；正文用彩色字；斜体作装饰。
- **动效**：装饰性/不自然的 easing；让用户频繁注意到动效；微交互超过 120ms 或用错缓动；toast 超过 3 行或随内容拉宽；同一语义不同组件用不同动效。
- **表单**：标签后加冒号；顶对齐主次按钮；把关键说明藏进 tooltip（「users should not have to dig around for a tooltip to access information that's essential」）；帮助图标用「?」（Carbon 用「i」）。
- **工程/社区**：Carbon 无官方 Android 实现，硬搬 React/Web Components 结构；`sass` 编译期主题与运行时 CSS 变量两套并存导致覆盖顺序混乱（推断）；大版本常改视觉默认值——v12 把按钮改为全圆、Tag 去胶囊、Toggle 标签间距从 `$spacing-05` 改 `$spacing-03`，照抄 v11 数值会与新版分叉 (A)。

## 11. 工程代价

- **@carbon/styles 1.122.0**（A）：Sass 源码（`@use '@carbon/styles'`，`with ($theme: themes.$g100)` 或 `$prefix` 配置）+ 预编译 `css/styles.css`。实测：未压缩 `css/styles.css` **1.40 MB**，878 个 `.cds--*` 选择器，659 个独立 `--cds-*` 自定义属性；包依赖 17 个，peer 为 `sass`；解压 4.1 MB。主题在运行时靠 `.cds--g100` 类或 `[data-carbon-theme='g100']` 切变量（A）。
- **@carbon/react 1.123.0**（A）：19 个依赖，peer `react` / `react-dom` / `react-is` / `sass`；解压 5.9 MB；组件全部走 `.cds--*` 类与 `--cds-*` 变量。
- **@carbon/web-components 2.70.0**（A）：自定义元素（Lit 3），依赖 `@lit/context`、`@floating-ui/dom`、`flatpickr`、`lodash-es` 等 11 个；解压 28.1 MB。
- **独立 token 包**（最可移植的一层）：`@carbon/themes`（每主题约 235 个 token 导出）· `@carbon/type` · `@carbon/layout` · `@carbon/motion` · `@carbon/colors`（14 家族 × 100 个值 + hover）· `@carbon/icons-react`（解压 17 MB，16px 画板为主，另有 20/24/32px）。
- **跨端**：Carbon React Native 为社区包（TypeScript，`@carbon/react-native` 9.x，含 Button/Accordion/DataTable 等）；无 Java/Android 官方包 (B)。
- **推断**：对纯 Canvas 自绘设置页，移植成本 = 「一张 token 表 + 三条规则」：把 spacing/radius/duration/easing/四主题色值写进 Java 常量与 `PathInterpolator`；SCSS/React/Web Components 全部不引入；需自行做 v11→v12 差异备忘（圆角、focus、toggle 间距），并在文档里锁版本。

## 12. 审美取向

- **一句话气质**：冷静、精确、工程化的企业工具感——用灰阶分层、8px 网格和 14px 密排文字让数据自己说话，只在唯一的主操作/焦点上放 IBM Blue。
- **三个关键词**：**网格秩序**（2x Grid、8px mini unit、13 档 spacing）· **克制的单强调色**（Gray 10–100 层叠 + Blue 60 唯一主色）· **productive 密度**（14px 正文、0 圆角硬边、1px 描边、Tile 不投影）。
- **一眼认出的形式特征**：直角矩形与 2px 蓝色焦点框；亮暗两套「White↔Gray10 / Gray90→80→70」阶梯面；42/54px Light 的 IBM Plex 大标题；16px 单色线性图标；左对齐的 12px 小标签 + 14px 正文；数据表 24/32/40/48 行高档位；`#0f62fe` 只在按钮、链接、焦点、选中条出现。

---

## 对下滑快捷键设置页的可借鉴清单

1. **一屏一个高强调 + 按钮三档化**
   - 借什么：Carbon Button 的 primary / secondary / tertiary / ghost / danger 语法与「每屏只一个 primary、secondary 只做否定且必须成对、组内等宽、标签用动词+名词」。
   - 怎么落到自绘设置页：给 `PillButton` 加 `role ∈ {PRIMARY, SECONDARY, GHOST, DANGER}`（压缩掉 secondary/tertiary 的区分，描边 = SECONDARY）；诊断卡展开后只留一个 PRIMARY（建议「复制诊断」，「重新查询」降为 SECONDARY 描边）；「更多」三行与帮助按钮用 GHOST；`PaletteTest` 外新增单测：遍历当前可见按钮断言 PRIMARY ≤ 1。
   - 风险：自绘页没有 hover，只能靠按压态（现有亮叠 5% 墨/暗叠 8% 白）；赭石 PRIMARY 与选中态开关/分段同色，若诊断卡与偏好卡同屏都出现赭石实心块会互相抢焦点——把 PRIMARY 限定在诊断卡展开时才出现。

2. **层叠语义替代「卡片 + 投影」**
   - 借什么：layering model：亮主题 White↔Gray10 交替、暗主题每层提亮一档；Tile 与页面同平面不投影，浮层才用 overlay（`rgba(0,0,0,.6)`）；layer-hover/active/selected 三态各有固定档差。
   - 怎么落到自绘设置页：把现有 `bg / card / muted` 明确为 L0 页面 / L1 卡片 / L2 卡内控件三层：亮色 L0 `#F6F3EC` → L1 `#FEFDFB` → L2 `#F0ECE5`；暗色 `#090C11` → `#13171E` → `#1E232B`（已满足「逐层提亮」）；卡片保留 1px 描边，投影由 1.5dp 降到 ≤1dp 或去掉；`HelpSheet`/`Snackbar` 才用 overlay + 更高对比描边；为 L2 补 hover/active/selected 派生色（沿用现有按按压叠色）。
   - 风险：暖纸底与白卡对比只有约 1.03:1，去掉投影后「温度」与层次感会明显下降；建议保留描边 + 极轻投影的折中，不照搬「Tile 无投影」。

3. **8px 节奏 + 七档 spacing + 控件高度标尺**
   - 借什么：spacing-01..13（2/4/8/12/16/24/32/40/48/64/80/96/160）；控件高度：Button xs 24 / sm 32 / md 40 / lg 48、输入 40、Toggle 默认 48×24（滑块 18）或 small 32×16、表格行 24/32/40/48。
   - 怎么落到自绘设置页：在 `Palette` 旁建 `Tokens.SPACE_1..13`，页面边距用 `SPACE_5` 16dp（已是 16）、卡片内边距 16dp、卡片间距 12dp（`SPACE_4`）、图标-文字 8dp、分组前 24dp（`SPACE_6`）；按钮 40dp（md）不动，顶栏帮助按钮与分段控件高 30→32dp（sm）；开关由 42×25 改为 48×24（滑块 21→18dp 视觉，命中区上下各扩 12dp 到 48dp 高）。
   - 风险：开关尺寸变化牵动 `ToggleRow` 绘制与触控断言；分段 32dp 会挤压当前 30dp 布局的上下留白；行高沿用 56dp（40 控件 + 8×2）而不是 Carbon 的 72dp，需在 411dp + 200% 字号下验证不截断。

4. **补齐 read-only / invalid / warning 三态，别用「灰掉」表达一切**
   - 借什么：disabled（不进无障碍树、无 hover、对比豁免）与 read-only（可聚焦、可读、达对比、无可交互暗示）是两个状态；invalid = `$support-error` 描边 + `$text-error` 文案 + 图标；warning = 正文色文案 + `$support-warning` 图标（黄不作文字）。
   - 怎么落到自绘设置页：模块未激活/未勾选作用域/输入法未运行时，设置行改为 read-only：仍可聚焦、`contentDescription` 读出当前值与原因，文字用 `mutedFg`（5.4:1/7.3:1）而非整体降透明度；不可用的分段项用 `border` 虚线 + `mutedFg` 标签，不设 `setEnabled(false)`；诊断卡错误行统一「原因 + 下一步」并用 `danger`，警告行用正文色 + `warning` 色图标点。
   - 风险：Android 上 `View.setEnabled(false)` 会让 TalkBack 直接跳过整行，用户听不到当前值——必须把「不可操作」与「不可聚焦」拆开实现；警告图标 16dp 最小，12sp 文案旁需重新对齐基线。

5. **productive 动效三件套：曲线、六档时长、移动端清单**
   - 借什么：productive standard `(0.2,0,0.38,0.9)`、entrance `(0,0,0.38,0.9)`、exit `(0.2,0,1,0.9)`；fast-01 70 / fast-02 110 / moderate-01 150 / moderate-02 240 / slow-01 400 / slow-02 700ms；微交互 ease-out 90–120ms；「移动端细微动效容易被错过」；减少动态效果时用静态方式传达同样信息。
   - 怎么落到自绘设置页：把 `Ui` 的 `PathInterpolator(0.2,0,0,1)` 换为 productive standard，另加 entrance/exit 两个；按压反馈 70ms；开关/分段滑块 240→150ms（moderate-01）；诊断展开 260→240ms（moderate-02）；帮助面板进入 340→240ms、退出 240→150ms（exit）；提示条进入 110ms、退出 150ms；键位下滑演示 520→400ms 且保留为页内唯一 expressive 时刻；`areAnimatorsEnabled()==false` 时仍直接落终态，呼吸环改静态点。
   - 风险：新曲线与现曲线在 240ms 内的视觉差异很小，真正收益在「exit 快于 enter」与时长收短；帮助面板 240ms 进入可能显得急，可保留 300ms 作为折中。

6. **表单语法：顶对齐标签、1–3 词、helper 另起一行、失焦校验**
   - 借什么：Carbon Form：标签顶对齐；sentence case、1–3 词、不加冒号；helper 用描边「i」图标而非「?」，且 helper 不充当标签；输入高 40px；字段间距 32/24/16px、末字段到按钮 48px；失焦时行内校验，错误文案说清怎么改；按钮写具体动作。
   - 怎么落到自绘设置页：偏好卡 4 行保持「左标题 + 右控件」，但把行标题压到 ≤ 6 个汉字（或 3 个英文词）、下方 helper 固定 12sp `mutedFg` 且与标题间距 2dp；帮助面板的「怎么用 / 没反应？/ 小提示」三节首段 ≤ 3 行、句子式大小写；诊断卡展开后「重新查询」失败时，错误直接写在诊断卡内（不被 Snackbar 替代），文案 = 「原因 + 下一步」；空状态/未映射键文案照此写。
   - 风险：Carbon 的「顶对齐标签」在 411dp 手机上会把每行拉高到 72px 以上，不适合设置行，只借到帮助面板与未来任何输入表单；「1–3 词」对中文不成立，需自定「中文 ≤ 6 字 / 英文 ≤ 3 词」的双轨约束。

7. **无障碍：2px 焦点环、44dp 命中、状态不靠颜色、四类对比契约**
   - 借什么：focus = 2px 实线 `$focus`（亮 Blue 60 / 暗白）+ 1px `$focus-inset` 内衬，焦点色对相邻 ≥ 3:1；交互图标触控目标 ≥ 44px（22px 图标配 48px 目标）；`toggle-off` 3:1；文字 4.5:1、大字 ≥ 24px regular 或 ≥ 19px semibold 为 3:1；状态永远「颜色 + 文字/图标」双编码。
   - 怎么落到自绘设置页：给 `ToggleRow` / `SegmentedRow` / `PillButton` / `KeyboardCardView` 的 5 个映射键加 `setFocusable(true)` 与 `onFocusChangeListener`，在 `onDraw` 最上层画 2dp `primary` 焦点环 + 1dp `card` 内衬（圆角随卡片 20dp）；帮助按钮与顶栏点击区视觉 40dp、命中 48dp；状态卡/键位图除色点外保留文字（「运行中 / 未映射」）；`PaletteTest` 扩成四类断言并覆盖三种底（`bg` / `card` / `muted`）与焦点环。
   - 风险：Canvas 视图默认可聚焦性要显式打开，且 TalkBack 触摸探索与焦点环会同时出现；暗色若焦点用白环，会多出「白」这一语义（现暗色用赭石作焦点/选中），需统一为「焦点 = 高对比中性色（亮蓝/暗白）、选中 = 赭石」；焦点环在 20dp 圆角卡片上需按路径描边而非矩形框。

8. **类型标尺：productive 14px 为体 + 六档收敛 + 只用 400/600 字重**
   - 借什么：body-compact-01 14/18、body-01 14/20、label-01 12/16、helper-text-01 12/16、code-01 12/16 mono、heading-compact-01 14/18 600、heading-03 20/28 400、heading-04 28/36 400；字重只用 300/400/600（Semibold 只做小节标题）；同一组件只用一套字阶。
   - 怎么落到自绘设置页：把现有 8 档字号收敛为 6 档——分组标签 11.5sp→12sp（label-01，中文字距归零）、说明 12.5sp→12sp helper、正文 13.5sp→14sp/20dp 行距（body-01）、行标题 14.5sp/500→14sp/600（heading-compact-01）、页标题 17sp→18 或 20sp、状态标题 19sp/600→28sp/400（heading-04，可保留 600 作强调变体）、等宽数据 10.5–11.5sp→12sp mono（code-01）；字重收敛为 400/600（去掉 500 与 700）。
   - 风险：状态标题 19→28sp 会改变状态卡构图（三列指标需重排）；去掉 500 后「行标题 vs 正文」只能靠 600 或 `fg`/`mutedFg` 区分；Carbon 的 12sp helper 对中文偏小，需要保留「中文全站 +1sp 或最小 12sp 仅辅助信息」的自定规则。

---

## 13. 来源

- Carbon 官网（`.md` 源页）：`/getting-started/about-carbon` · `/getting-started/designing/overview` · `/building-blocks/foundations/2x-grid/overview` 与 `/guidelines` · `/foundations/spacing/overview` · `/foundations/color/overview`、`/guidelines`、`/tokens` · `/foundations/themes/overview`、`/code` · `/foundations/typography/overview`、`/type-sets`、`/style-strategies` · `/foundations/motion/overview`、`/choreography` · `/foundations/accessibility/overview`、`/color`、`/keyboard`、`/developers` · `/foundations/icons/guidelines` · `/foundations/content` · `/core/components/overview` · `/core/components/button/guidelines`、`/specifications` · `/tile/guidelines` · `/structured-list/guidelines` · `/toggle/guidelines`、`/specifications` · `/content-switcher/specifications` · `/data-table/guidelines`、`/specifications` · `/notification/guidelines` · `/forms` · `/text-input/specifications` · `/patterns/disabled-states`、`/read-only-states`、`/fluid-styles`、`/notifications`
- IBM Design Language：https://www.ibm.com/design/language/2x-grid/ · /philosophy/principles · /philosophy/pov
- IBM Enterprise Design Thinking Framework：https://www.ibm.com/training/enterprise-design-thinking/framework
- npm 包（unpkg 逐值）：`@carbon/themes@11.88.0`（`white` / `g10` / `g90` / `g100` 生成 token）· `@carbon/type@11.73.0` · `@carbon/layout@11.65.0` · `@carbon/motion@11.59.0` · `@carbon/colors@11.64.0` · `@carbon/styles@1.122.0`（`css/styles.css`）
- GitHub：https://github.com/carbon-design-system/carbon（releases、README、`docs/migration/v12.md`）· https://github.com/IBMa/equal-access
- 版本与活跃度：npm registry / api.npmjs.org / shields.io（2026-12-28 查询）
