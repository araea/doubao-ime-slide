# Atlassian Design System（ADS）研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Atlassian Design System（ADS）；组件库品牌 Atlaskit（`@atlaskit/*`） |
| 维护方 | Atlassian（设计系统团队；交付物在 Atlassian Frontend monorepo） |
| 官方地址 | <https://atlassian.design> · <https://atlassian.design/DESIGN.md>（alpha 0.0.7 机读摘要）· npm `@atlaskit/tokens`、`@atlaskit/primitives`、`@atlaskit/button`、`@atlaskit/icon` |
| 研究日期 | 2026-12-28 |
| 证据等级 | **A**：官方文档页 + 官方 npm 包解包实测（`@atlaskit/tokens@20.17.0` 等）；**B**：Atlassian 官方博客；**C**：二手资料（仅用于 2023–2025 品牌年份与旧色值，已标注） |
| 核对方式 | WebFetch 官方页 15+；`curl` 拉取 npm tarball 解包读 `tokens-raw` 原始值并统计（非凭记忆）；GitHub 仓库 `github.com/atlassian/design-system` 当日返回 404，未核对仓库数据 |

> 标记约定：**【事实】**＝官方页面或 npm 包内可直接复核；**【推断】**＝面向「下滑快捷键」设置页的判断，不是 Atlassian 的说法。

---

## 1. 身份与定位

【事实】

- 自我定义：「The Atlassian Design System is a collection of design guidelines, foundations, tools, and components」，供 Atlassian 内部、Marketplace 伙伴与外部用户使用；愿景「be the cornerstone of crafting quality user interfaces in Atlassian apps」。
- 首页口号「Better teamwork by design」「A unified design language」，覆盖全部产品集合（collections），使 Jira、Confluence、Trello、Rovo 等「every app feels cohesive and familiar」；2025–2026 的主叙事是「Design for AI / Rovo UI」。
- 演化线（B/C 级）：2012 Atlassian Design Guidelines（ADG，配 AUI 框架）→ 2016 ADG 3 + Atlaskit 转向 React → 2020-08-11 atlassian.design 统一为 ADS（团队 Medium 公告，B）→ 2024 Team '24 与 Pentagram（Michael Bierut 团队）发布新品牌视觉，口号「Impossible alone, Possible together」（官方博客，2024-07-29，B）→ 2025 新排版 Atlassian Sans/Mono 与 16px 新图标系统全量上线（官方 whats-new，2025-04-10，A）。
- 活跃度（A，npm registry 2026-12-28）：`@atlaskit/tokens` 最新 **20.17.0**（2026-12-17 更新，2021-07 起 387 个版本）；`@atlaskit/primitives` **23.2.3**（2026-12-24）；`@atlaskit/button` **25.8.7**（2026-12-24）；`@atlaskit/icon` **38.5.1**（2026-12-15）。周级发版，独立语义版本，无系统级大版本号。
- 规模（A，按 /components 页面条目自数）：约 **89** 条，含 Forms and inputs 14、Text and data display 7、Messaging 7、Images and icons 7、Labels 5、Navigation 6、Overlays 4、Primitives 13、Libraries 7、Tooling 5、Deprecated 6 等；头部组件：Button、Text field、Select、Modal dialog、Flag、Lozenge、Avatar、Table、Tabs。布局原语是 Box/Stack/Inline/Flex/Grid/Bleed/Pressable/Text/Heading/Anchor/Responsive；源码托管在 Bitbucket `atlassian-frontend-monorepo`（包 CHANGELOG 提交链接可证，A）；GitHub 公开仓库 `atlassian/design-system` 当日 404，星标/外部贡献状态未核对。

## 2. 设计哲学与核心理念

【事实·官方原文（A）】

| 层 | 内容 |
| :--- | :--- |
| **ADS Values**（about 页） | **Foundational**（解决共性问题，「reject infinite flexibility」）· **Harmonious**（构建块协同，像一家人）· **Empowering, for everyone**（自助、降低门槛） |
| **ADS Principles**（about 页） | ① **Trusted fundamentals before comprehensive patterns**：先给有主见的 building blocks，再谈整页模式 ② **Meet system needs before delivering individual features**：文档/支持/工具/维护都算产品 ③ **Bring people on the journey before helping for the moment**：共创、自助、让使用者成为倡导者 |
| **Voice traits**（voice-tone 页） | **Bold** · **Optimistic** · **Practical, with a wink**；按用户处境调音量：熟练用户/成功时刻加 bold 与 wink，报错/受挫/新用户则一切从简，「wink」只用于成功、被认可、松一口气的时刻 |
| **内容六原则** | Inform to build trust · Empower to inspire action · Encourage people along the path · Motivate by showing possibilities · Satisfy by meeting expectations · Delight with unexpectedly pleasing experiences |

【推断】对设置页的启示：①「先地基后模式」＝先把令牌、排版、对比度契约钉死，再拼页面；②「有主张的构建块」＝开关/分段/状态点规格写死，不允许每张卡片自定义；③「practical first, wink last」。

## 3. 度量体系

【事实·`@atlaskit/tokens@20.17.0` tokens-raw（A）；与 atlassian.design/foundations/spacing 一致】

**Space（8px 基准，后缀＝8px 的百分比；4px 粒度）**

| Token | 025 | 050 | 075 | 100 | 150 | 200 | 250 | 300 | 400 | 500 | 600 | 800 | 1000 |
| :--- | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| px | 2 | 4 | 6 | 8 | 12 | 16 | 20 | 24 | 32 | 40 | 48 | 64 | 80 |

- 三档区间：Small `space.0–100`（0–8，紧凑）· Medium `150–300`（12–24，常规界面）· Large `400–1000`（32–80，页面与布局）。负数 `space.negative.025–400`（−2…−32）；另有语义别名 `space.gap.*`（2/4/6/8/12/16/24）与 `space.inset.*`（2/4/6/8/12/16/20/24/32/48）。共 40 个 spacing token。间距五原则：相似分组、邻近分组、次序与层级、节奏、光学修正。

**Radius / Border（shape 主题，共 12 token）**

| Token | xsmall | small | medium | large | xlarge | xxlarge | full | tile |
| :--- | :-: | :-: | :-: | :-: | :-: | :-: | :-: | :-: |
| px | 2 | 4 | 6 | 8 | 12 | 16 | 9999 | 25%（仅 tile） |
| 用途 | 徽标/复选/键帽 | 标签/lozenge/紧凑按钮 | 按钮/输入/选项/导航项 | 卡片/容器/浮层/菜单 | 弹窗/整页容器/表格 | 视频等大容器 | 头像/胶囊 | 图标瓦片 |

- 焦点环半径 = 元素半径 + 2px（`radius.focus.*`：4/6/8/10/14/18）；边框宽 `border.width`（默认 1px）、`selected` 2px、`focused` 2px、`dropindicator` 2px。

**Elevation（表面 4 层 + 交互态）**：`elevation.surface`（default）、`.sunken`、`.raised`、`.overlay`，各带 `.hovered` / `.pressed`；阴影 `elevation.shadow.raised`、`.overlay`、`.overflow.spread` / `.perimeter`。桌面端有 `container`（透明叠加层）。

**字体 token（typography 主题，共 23 个）**：family 5、weight 4、heading 7、body 3、metric 3、code 1（见 §5）。

**尺寸档位**：ADS 没有全局 size token，按组件给出档位——Button `spacing="default" | "compact"`；Avatar `xsmall 16 / small 24 / medium 32 / large 40 / xlarge 96 / xxlarge 128`；Spinner `12/16/24/48/96`；Toggle `32×16`（thumb 12，行程 200）与 `large 40×20`（thumb 16，行程 250）；Modal 宽 `400/600/800/968`；TextField `standard / subtle / none` × 常规/compact。图标核心网格 **16×16、1.5px 描边**，12px 仅用于 chevron、校验、标签等。

【推断】ADS 的「档位」是按组件给枚举而不是全局 `size.small/medium/large`；设置页同样应为开关、分段、按钮、键帽各定一张固定规格表，而不是变量化尺寸。

## 4. 色彩与表面

【事实·light / dark / 高对比 三套主题实测（A）；颜色值为 sRGB 8 位十六进制 `#RRGGBBAA`，alpha 在后】

**命名语法**：`color.<property>.<role>.<emphasis>.<state>`，例 `color.background.danger.bold.hovered`；property ∈ text / icon / border / background / link；role ∈ neutral / brand / information / success / warning / danger / discovery / accent / inverse / input / selected；emphasis ∈ subtlest / subtler / subtle / default / bold / bolder / boldest；state ∈ default / hovered / pressed / selected / focused / disabled。

| 语义 | Token（light → dark） | 高对比（lightHC） |
| :--- | :--- | :--- |
| 正文 | `color.text` `#292A2E` → `#CECFD2` | `#1E1F21` / `#E2E3E4` |
| 次文 / 最浅文 | `color.text.subtle` `#505258` → `#A9ABAF`；`.subtlest` `#6B6E76` → `#96999E` | subtle 升为 `#292A2E` / `#CECFD2` |
| 反色文字 | `color.text.inverse` `#FFFFFF` → `#1F1F21` | 同 |
| 禁用 | `color.text.disabled` `#080F214A` / `#E5E9F640`；`opacity.disabled 0.4` | — |
| 链接 | `color.link` `#1868DB` → `#669DF1`；visited `#803FA5` → `#D8A0F7` | `#123263` / `#CFE1FD` |
| 图标 | `color.icon` 同正文；danger `#C9372C`→`#F15B50`；warning `#E06C00`；success `#6A9A23`→`#82B536`；info `#357DE8`→`#4688EC`；discovery `#AF59E1`→`#BF63F3` | 各自加深 |
| 边框 | `color.border` `#0B120E24` → `#E3E4F21F`；bold `#7D818A` → `#7E8188`；input `#8C8F97` | border 变实色 `#E9F0FB5C` |
| 焦点 | `color.border.focused` `#4688EC` → `#8FB8F6`；20.17.0 新增 `.bold`（`#292A2E`/`#FFFFFF`）与 `.inverse`（`#FFFFFF`/`#1F1F21`）用于彩底 | `#1558BC` |
| 中性底 | `background.neutral`（透明叠层）`#0515240F`→`#CECED912`；bold `#292A2E`→`#CECFD2`；subtle 全透明 | 同 |
| 选中 | `background.selected` `#E9F2FE`→`#1C2B42`；`.bold` `#1868DB`→`#669DF1`；`border.selected` 同 brand | `#123263` / `#CFE1FD` |
| 品牌 | `background.brand.bold` `#1868DB`→`#669DF1`；subtlest `#E9F2FE`→`#1C2B42` | `#123263` / `#CFE1FD` |
| danger | 底 `#FFECEB`→`#42221F`；bold `#C9372C`→`#F87168` | bold 反转为浅底深字 |
| warning | 底 `#FFF5DB`→`#3A2C1F`；bold `#FBC828`（亮暗相同）；专用 `text.warning.inverse` `#292A2E`/`#1F1F21` | bold 反转为深底浅字 |
| success | 底 `#EFFFD6`→`#28311B`；bold `#5B7F24`→`#94C748` | 反转 |
| discovery | 底 `#F8EEFE`→`#35243F`；bold `#964AC0`→`#C97CF4` | 反转 |
| info | 底 `#E9F2FE`→`#1C2B42`；bold `#1868DB`→`#669DF1` | 反转 |

**表面（四平面）**：`elevation.surface` 亮 `#FFFFFF` / 暗 `#1F1F21`；`.sunken` `#F8F8F8` / `#18191A`；`.raised` `#FFFFFF` / `#242528`；`.overlay` `#FFFFFF` / `#2B2C2F`；hovered `#F0F1F2`，pressed `#DDDEE1`（亮）。阴影（亮）：raised `0 1px 1px #1E1F2140, 0 0 1px #1E1F214F`；overlay `0 8px 12px #1E1F2126, 0 0 1px #1E1F214F`；暗色在 raised/overlay 上再加 1px 内描边与更实的投影。

**规则**：sunken 只用于默认平面上的「井」，不得放在 raised/overlay 上；raised 只给可移动卡片或全屏唯一焦点；卡片默认用 1px border 而非阴影；overlay 配 overlay shadow，可叠 overlay；`color.background.neutral` 是透明色（随层自适应），`elevation.surface.sunken` 是不透明色（亮暗都变暗）；遮罩 `color.blanket` `#050C1F75` / `#10121499`；按压叠层 `color.interaction.hovered` `#00000029`/`#ffffff33`、`pressed` `#00000052`/`#ffffff5c`。

**色相**：10 个 accent 色相 lime / red / orange / yellow / green / teal / blue / purple / magenta / gray，各带 subtlest→boldest 多阶；语义色不得用 accent 替代（「Don't use an accent when the color has semantic meaning」）。高对比主题实测：light 主题 476 个 token 中 **257** 个在 light-increased-contrast 改值，dark 中 189 个（A，自数）。

**新品牌视觉（2023–2025）**：产品品牌蓝 `#1868DB`（旧 `#0052CC` 与旧渐变 A 标已退役，C 级二手一致）；「Atlassian Sans」用于产品、「Charlie Display/Text」只用于市场；2024 品牌刷新由 Pentagram 主导，强调「defamiliarize the ordinary」的字体与混合媒介，去除旧渐变、压平山形标（B/C）。【推断】对本项目：**只借「单一品牌强调色 + 语义色专用 + 表面分四层」，不借其蓝/紫/绿营销色**。

## 5. 排版体系

【事实（A）】

- 字族：`Atlassian Sans`（Inter Variable 的衍生版，用于全部 UI 非代码文本）、`Atlassian Mono`（JetBrains Mono 衍生，仅代码）、`Charlie Display/Text`（品牌，仅市场）。两者共享基线、描边宽度与 x-height。
- 字重 token：`regular 400`、`medium 500`、`semibold 600`（慎用，回退字体不支持）、`bold 653`（Atlassian Sans 可变字重轴上的「半粗偏粗」；finesse 主题下标题为 600）。
- 比例：minor third（1.2），四舍五入到 4 的倍数，rem 基准 16px；标题行高 ≈1.2×，正文 ≈1.5×，均取 4 的倍数；最小字号从 11px 提到 **12px**；**移除全大写字样**。
- OpenType：大写 I 带衬线、G 带刺、平顶 3、德式 ß 变体、方形引号标点「总是开启」；斜线零仅数据点；tabular figures 用于表格与列表；Mono 禁用连字。

| Token | px / 行高 | 字重 | 典型用途 |
| :--- | :--- | :-: | :--- |
| `font.heading.xxlarge` | 32 / 36 | 653 | 品牌/市场 |
| `font.heading.xlarge` | 28 / 32 | 653 | 品牌/市场 |
| `font.heading.large` | 24 / 28 | 653 | 应用页标题、表单标题 |
| `font.heading.medium` | 20 / 24 | 653 | 弹窗等大组件标题 |
| `font.heading.small` | 16 / 20 | 653 | 空间受限的小组件标题 |
| `font.heading.xsmall` | 14 / 20 | 653 | 小标题 |
| `font.heading.xxsmall` | 12 / 16 | 653 | 细字，少用 |
| `font.body.large` | 16 / 24 | 400 | 长文 |
| `font.body` | 14 / 20 | 400 | 默认正文、组件标签 |
| `font.body.small` | 12 / 16 | 400 | 次要说明、语义消息 |
| `font.metric.large / medium / small` | 28/32 · 24/28 · 16/20 | 653 | 强调数字 |
| `font.code` | 0.875em / 1（文档页标 12/20） | 400 | 行内代码；行内随容器字号，文档页示例 14px 容器渲染为 12.25px |

- 组合规则：标题用组件语义（h1–h6 不跳级、一页一个 h1）而非手写粗体；正文默认 Regular，与线性图标并排用 Medium（500），Bold 少用；段落间距由 Stack 控制而非段落 token。

【推断】纸墨仪现状（正文 13.5sp、说明 12–12.5、标签 11.5、数据 10.5–11.5、四级字重 400/500/600/700）与 ADS 的差距：字号下限与字重档位过多、标题字重不统一；可借「最小 12sp + 标题单一重字重 + 等宽 tabular 数字」，但中文没有 653，需映射到 600/700。

## 6. 组件语法

【事实（A）】

- **Button（v25 新 API）**：`appearance` = `default`（无 prop，次要常规操作）· `primary`（一页/一区仅一个，不是每屏都需要）· `subtle`（与 primary 搭配的次要操作，工具栏/相邻按钮）· `warning`（确认可能导致重大变更或数据丢失）· `danger`（不可逆破坏性操作的最终确认）· `discovery`（新功能 CTA）· `rovo`（AI 操作，如打开 Rovo Chat）。状态与 prop：`isDisabled`、`isSelected`、`isLoading`（转圈替换标签并阻断交互）、`iconBefore/iconAfter`、`spacing="default"|"compact"`、`shouldFitContainer`、窄容器省略号截断且读屏保留全文。旧 API 另有 `subtle-link`、`link`、`inverse` 等 appearance——题设那份列表属于 legacy Button；现行 `disabled` 是状态不是 appearance。
- 规格（官方 DESIGN.md）：default = `background-neutral-subtle` 底 + `text-subtle` + 1px `border`，radius medium(6)，body 14 + medium(500)，padding block `075`(6) / inline `150`(12)；primary/danger/discovery = `*-bold` 底 + `text-inverse`；warning = `warning-bold`(黄) + `text-warning-inverse`；disabled = 透明底 + `text-disabled` + `border-disabled`；compact padding `025`/`100`，用于表格；icon-button 32px 方/圆，compact 24px。
- **Toggle**：轨道 `background-neutral-bold`、thumb `icon-inverse`、radius full、32×16；**checked 用 `background-success-bold`**（不是品牌色）；large 40×20。**Radio** 16px、命中区 24px、选中 `background-selected-bold` + 6px 反色圆点。**Checkbox** 16px、radius small、选中 `background-selected-bold` + 反色勾。**Text field**：`background-input` + 1px `border-input` + radius medium，focused 为 `border-focused`，invalid `border-danger`；label/help/error 用 body-small。**Lozenge**：高 20px（spacious 32px），radius small（spacious medium），1px `border-bold`，不靠颜色单独表意。**Modal**：radius xlarge，宽 400/600/800/968，header padding `300`/`200`，title `heading.medium`，blanket 遮罩。**Tooltip**：`background-neutral-bold` 底 + `text-inverse`，radius small，max 240px。
- **样式方案**：全部组件通过 `token('color.text')` → `var(--ds-text, fallback)` 取令牌；布局用 `@atlaskit/primitives`（Box/Stack/Inline/Flex/Grid/Bleed/Pressable/Text/Heading/Anchor），样式走 **xcss**：`xcss({...})` 强类型绑定「token 只能用于匹配的 CSS 属性」（`space.200` 只能给 padding，不能给 color），禁止后代选择器与嵌套媒体查询，目的是封装与防漂移。官方注明 xcss 计划弃用、推荐 `@atlaskit/css` 的 `cssMap`（编译期原子 CSS，@compiled/react）；primitive 目前仍依赖 Emotion 输出 className。

【推断】对设置页可借的组件语法是「外观枚举 + 一区一主操作 + 禁用态尽量改成可点后给原因」；不能借的是 hover 态与 32px 桌面按钮高度。

## 7. 动效规律

【事实·tokens-raw 实测（A）】

- **基础时长 8 档**（`motion.duration.*`）：instant 0、xxshort 50、xshort 100、short 150、medium 200、long 250、xlong 400、xxlong 600 ms。文档页给的区间：交互 50–150ms，过渡（进/出/移动）150–400ms，下拉进入 150ms、模态进入 250ms，高频交互 <150ms。**题设的 150/250/350/500/700 五档在 20.17.0 包内不存在**（已核对）。
- **缓动 7 条**：`out.bold` `cubic-bezier(0,0.4,0,1)`（快起慢停）、`inout.bold` `cubic-bezier(0.4,0,0,1)`（缩放/位移）、`in.practical` `cubic-bezier(0.6,0,0.8,0.6)`（退出）、`out.practical` `cubic-bezier(0.4,1,0.6,1)`（日常进入）、`out.expo` `cubic-bezier(0.16,1,0.3,1)`（面板入场后的浮动控件）、`out.quart` `cubic-bezier(0.25,1,0.5,1)`（浮动控件随面板退出）、`spring`（`linear(...)` 60+ 停靠点）。
- **语义 motion token（共 91 个，节选）**：`motion.button.hovered/pressed` 150ms out.practical（background/border-color）；`motion.listitem.hovered` 50ms、`pressed/selected` 100ms；`motion.input.toggle` 150ms out.practical（background/transform）；`motion.popup.enter.top` 150ms out.practical（SlideIn 8px + FadeIn），exit 100ms in.practical（SlideOut 4px + FadeOut）；`motion.modal.enter` 250ms inout.bold（Scale 95→100），exit 200ms in.practical；`motion.blanket.enter` 250ms / exit 200ms；`motion.flag.enter` 250ms out.bold（SlideIn 50% + Fade）；`motion.panel.enter` 200ms out.expo（SlideIn 100%），exit 200ms out.quart；`motion.tab.indicator` enter 150ms out.bold / exit 100ms in.practical（8px 横移 + fade）。
- **减少动态效果**：原则「honors reduced-motion settings」；「when reduced motion is active, motion is off and instant」；禁止闪烁、快速振荡、大面积扫动；验收要求「Verify the interface remains fully usable with all motion disabled」。

【推断】ADS 的关键不是时长数字而是「语义配对」：进入用 out、退出用 in 且更短，位移仅 4–8px；纸墨仪现有的 340/240ms 面板与 520ms 手势演示偏长，可整体压缩约三分之一并让退出短于进入。

## 8. 信息密度与信息架构

【事实（A）】

- 栅格断点以视口宽度计：`xxs` 320–479（2 列，gutter 12，margin 16）· `xs` 480–767（6 列）· `s` 768–1023（6 列）· `m` 1024–1439（12 列，gutter 16，margin 32）· `l` 1440–1767 · `xl` 1768+；固定宽 **1296px**（默认）/ **864px**（长文）/ 流式；只有顶层容器对齐栅格，按钮图标用 space token；浮层（modal/tooltip/dropdown）不入栅格；分栏与侧栏显隐不改变断点。
- 密度靠「同一组件双档」：Button `compact` 专为表格；Table cell padding 常规 `050/100`、compact `025/075`；table head 2px 底线，row 之间 1px `border`；卡片默认平面 + 描边，只有「可移动」（Jira/Trello 卡片）才 raised。
- 页面骨架：全局侧导航 + 顶栏 + 内容区（固定宽或流式）+ 右面板；信息层级用「四平面（default/sunken/raised/overlay）+ 标题阶梯 32→12」表达；表格、lozenge、flag（页顶横幅）、section message（页内区块提示）承担状态与反馈；Rovo AI 入口作为独立 CTA。官方组件目录无独立「页面模板」库（Figma 模板未公开检索到，未核对）。

【推断】协作工具的中高密度是「14px 正文 + 6/8px 单元间距 + 描边分组而非留白分组」；411dp 手机上对应 `xxs` 断点（margin 16、gutter 12、2 列）——与纸墨仪 16dp 页边一致，可借「描边优先、留白从紧、浮层离栅格」。

## 9. 可访问性

【事实（A/B）】

- 对比度底线：正文 4.5:1（<24px）、大字与关键图形 3:1（color 页与 accessibility 页一致）；官方 DESIGN.md 写明「Accessibility floor is WCAG 2.2 AA」，并列出键盘可用、320px 宽度、200% 缩放、可见标签、尊重减少动态效果。
- 焦点环：`border.width.focused` 2px + `color.border.focused`，**离组件 2px（offset）**，**半径 = 组件半径 + 2px**（`radius.focus.*`），由 Focusable 原语自动处理；浮动背景上用 `.inverse`，浅彩底上用 `.bold`（20.17.0 新增原因：`color.border.focused` 在部分彩底达不到 3:1）；「Use `color.border.focused` only for focus indicators」「Don't use link, brand, or focused tokens to communicate selection」。
- 选中：「preserve the selected treatment and add the focus indicator」；必须加第二线索（勾、下划线、边框或形状），不靠颜色单独表意。
- 对比度契约自动化：tokens 包 `generated-pairs.js` 自动生成「前景×背景」配对并标 `desiredContrast`——实测 **4.5 档 1,342 对、3.0 档 2,113 对、2.4 档（非文本）600 对**，用于自定义主题对比度检查器。
- 禁用与提示：避免禁用按钮（不进 Tab 序、无 hover/focus/click、不解释原因），表单改为可点后校验；禁用的元素上不放 tooltip；按钮与链接语义不可互换。
- 其他：绝不「rely on color alone」；语义 HTML（header/nav/footer）；文本替代；`rem` 缩放；低缩放/高缩放 reflow；用无障碍工具与残障用户测试；图标配文字标签，装饰图标隐藏。

【推断】自绘 Canvas View 没有 DOM 焦点，但公式可照搬：焦点环 = 2dp 描边 + 2dp 外距 + 半径 + 2dp；并用「明度差」重做一套高对比 Palette。

## 10. 反模式（官方明示的 Don't）

【事实】

- 色彩：语义色不用 accent 代替；不在 warning bold 上直接压普通文字（用 `*.inverse`）；不拿 link/brand/focused 表选中；不把选中与聚焦互相替代（要叠加）；不假定亮色达标暗色就达标（overlay 上的文字要单独查暗色对比）。
- 表面：不混用阴影与表面 token；不把 raised 当分组工具（「border or white space would suffice」）；不把 sunken 放在 raised/overlay 上；不同时用「elevation 过渡」与「hovered/pressed 表面 token」；浮动按钮不并排多个、app 页最多一个 raised 焦点区。
- 组件与文案：一页/一区只放一个 primary；不用按钮代替链接；不禁用按钮也不给禁用控件挂 tooltip；不用 Title Case 或全大写；按钮标签动词开头、短、无标点。
- 动效：不做闪烁、快速振荡、大面积扫动；减动态时必须完全可用、即时。
- 品牌：logo 不用未批准配色、不加投影/描边/复杂背景、不自行改圆角、不套额外容器。
- 工程（自 tokens 包与 xcss 文档读出）：xcss 已计划弃用（迁 `@atlaskit/css`）；raw token 的 `name` 会带 `.[default]` 后缀而 `cleanName` 不带（20.17.0 breaking change 教训：按 `cleanName` 匹配）；`UNSAFE_*` 主题与 `UNSAFE_themeOptions` 只作逃生舱；legacy Light/Dark/Brand-refresh 三套命名并存是历史债。

## 11. 工程代价

【事实·npm 包实测（A）】

- 体量：`@atlaskit/tokens@20.17.0`，Apache-2.0，tarball **1.38 MB**、解包 **20.7 MB**（cjs/es2019/esm 多份 + artifacts + figma + babel-plugin）；`@atlaskit/primitives@23.2.3` 依赖 `@compiled/react`、`@emotion/react`、`@atlaskit/css`、`tokens ^20.17.0` 等 15 个包。
- token 规模（自数）：单套颜色主题 **476** 个（color 451 + elevation 21 + opacity 2 + utility 2）；spacing **40**、shape **12**、typography **23**、motion **91**；另有 390 个 brand-refresh 子集（非默认）。
- 主题模型：两类 theme kind——颜色主题 `light` / `dark` / `light-increased-contrast` / `dark-increased-contrast`（另有 legacy/future/UNSAFE）；非颜色主题 `spacing` / `typography` / `shape` / `motion`。`setGlobalTheme({ colorMode: 'auto'|'light'|'dark', contrastMode, light, dark, spacing, typography, shape, motion })` 在 `<html>` 上写 `data-theme`/`data-color-mode` 等属性与 CSS 自定义属性（`--ds-space-150`、`--ds-radius-medium`，颜色去掉 `color.` 前缀如 `--ds-text`、`--ds-elevation-surface-raised`）；`token('color.text', fallback)` 返回 `var(--ds-text, fallback)`；Babel 插件可在构建期把 token() 内联为 CSS 变量并自动带默认主题 fallback；`getThemeStyles` 只下发首屏所需主题的 CSS（light 主题产物约 21 KB、motion 约 15 KB、spacing 约 1.6 KB）。
- 颜色格式：8 位 hex `#RRGGBBAA`（alpha 在末尾），与 Android `#AARRGGBB` 相反，直接抄值会出错。
- 可移植性：令牌表是纯数据，可整表搬进 Java（`int[token][theme]`）；运行时主题切换只是换数组下标，零分配；真正昂贵的是 React/Emotion/Compiled 技术栈，对自绘 Canvas 不适用。

【推断】对下滑快捷键：只借「数据」（命名 + 值 + 配对契约），不借「运行时」；全表 3 套主题约 600 个 int，常驻内存 < 5 KB，APK 增量 < 10 KB，符合百 KB 级约束。

## 12. 审美取向

【事实/概括】一句话：**中性灰白为底、单一品牌蓝点睛、1px 细描边 + 6/8px 圆角的扁平四层表面，配 14px 正文与 653 字重标题的高密度专业协作工具感**。

- 三个关键词：**Neutral-first（中性优先）** · **Crisp hierarchy（清晰层级：描边/四平面/标题阶梯）** · **Everyday practical（克制、直接、偶有 wink）**。
- 一眼认出的形式特征：白/浅灰画布上 1px 半透明描边卡片；主按钮 `#1868DB` 扁平蓝 + 反白字；选中态浅蓝底 `#E9F2FE` + 蓝字/蓝边；紧凑 6–8px 圆角控件、12px 圆角弹窗；极轻双层阴影；lozenge/flag/section message 的语义浅底；16px/1.5px 描边的圆角-尖内角图标；sentence case 文案；Atlassian Sans 653 标题。

---

## 13. 对下滑快捷键设置页的可借鉴清单

1. **四平面 + 描边优先（elevation.surface / border）**
   - 借什么：default / sunken / raised / overlay 四层；卡片默认「平面 + 1px 描边」而非投影；一屏最多一个 raised；sunken 只做默认平面上的「井」；overlay 必配 overlay 阴影。
   - 怎么落到自绘设置页：`Palette` 增 4 个表面令牌与 2 组阴影（raised≈1dp 下 + 1px 环；overlay≈8dp 下 + 1px 环，暗色加内描边）；`CardLayout` 默认改为 1px 描边、无投影；键位图键帽与指标井用 sunken；帮助面板、提示条、诊断展开浮层用 overlay。
   - 风险：暖纸底色明度差更窄，sunken 在亮色下需重算对比；去掉全部卡片投影会让「纸感」变平——只保留状态卡一个 raised。
2. **焦点环公式（2px + 2px offset + 半径 + 2px）**
   - 借什么：`border.width.focused` 2px + `color.border.focused` 专色 + 外距 2px + 同心半径；复合底色用 `.bold`/`.inverse` 变体；焦点色不挪作选中色。
   - 怎么落到自绘设置页：`Ui` 增 `drawFocusRing(canvas, rect, radiusDp, color)`，半径 = 控件圆角 + 2dp；按钮 10→12dp、卡片 20→22dp；开关、分段、键位图每键、诊断按钮统一调用，在 `onDraw` 末尾按 `hasFocus()`/键盘导航或 TalkBack 焦点绘制。
   - 风险：纯触屏几乎不显示，只有外接键盘/开关控制/TalkBack 才可见；24dp 小键帽外扩 2dp 会互相碰撞，需要内嵌焦点环或缩小键间距。
3. **选中三件套 + 一区一主操作 + 状态色专用**
   - 借什么：selected = 浅底（`background.selected`）+ 2px 描边（`border.selected`）+ 第二线索（勾/图标/形状）；一页一区只有一个 primary；yellow bold 上用专用 inverse 文字；开关 checked 用 success bold（ADS 做法）。
   - 怎么落到自绘设置页：键位图选中键 = `accentSoft` 底 + 2px `accentLine` + 动作图标 + 小勾；诊断卡两按钮定一主（「复制诊断」primary）一次（「重新查询」default/subtle）；「更多」列表统一 neutral-subtle 行；状态点用 success/warning/danger，不与赭石主色混用。
   - 风险：开关若照搬 ADS 用绿色会与赭石品牌冲突，建议保留赭石（【推断】不照搬）；warning 与赭石色相相近，需靠图标/形状区分；26 键小键盘放不下「2px 边 + 勾」，只在选中键上出现。
4. **语义动效 token：进入 out、退出 in、距离 4–8px**
   - 借什么：8 档时长 + 5 条通用 easing + 语义配对：popup 进入 150ms / 退出 100ms（4–8px slide + fade）；modal 进入 250ms inout-bold（95→100 缩放）/ 退出 200ms；按压 50–150ms；减少动态 = 0ms 即时。
   - 怎么落到自绘设置页：`Ui` 里建 `Duration`/`Ease` 常量与 `MotionSpec`（sheet 200/200、snackbar 150/100、toggle 150、segmented 150、diagnose-expand 200、键位演示 520→360ms）；提示条 240→150/100ms；帮助面板 340/240→200/200ms；诊断展开 260→200ms；`ValueAnimator.areAnimatorsEnabled()` 为 false 时全部直落终态。
   - 风险：现有曲线 `(0.2,0,0,1)` 与 out-practical 接近，替换收益小；200ms 弹层在 120Hz 上偏急，需要真机并排对比；不借 flag 的 50% 位移，只借 8px 以内的小位移。
5. **排版下限 12sp、标题单一重字重、等宽 tabular 数字**
   - 借什么：最小 12px（原 11px 被废）；标题统一一个重字重（653，中文取 600）；body 14/20、small 12/16；标题行高≈1.2×、正文≈1.5×，取 4 的倍数；取消 ALL CAPS；数字用 tabular figures。
   - 怎么落到自绘设置页：`Palette`/`Ui` 字阶改为——状态标题 19–20sp/600、页标题 17sp/600、卡片与行标题 14–14.5sp/600·500（保留）、正文 13.5–14sp/400、说明 12sp/400、分组标签 11.5→**12sp**/600（保留 +0.09em 字距以适配中文）、数据与元信息 10.5–11.5→**12sp** 等宽 + `tnum`；字重只留 400/500/600 三档。
   - 风险：诊断 8 行等宽数据升到 12sp 后标签列变宽，411dp 下值列余量需重算；微标签从 11.5→12sp 会略微增加卡片高度，需重截 411dp 参考图并跑 `check-docs` 相关对比度测试。
6. **4px 基准 + 语义 gap/inset + 收敛圆角档位**
   - 借什么：space 4/8/12/16/20/24/32/40/48/64/80 与 `space.gap.*`/`space.inset.*` 语义别名；圆角档 2/4/6/8/12/16/full（卡片 8、弹窗 12、控件 6）。
   - 怎么落到自绘设置页：`Ui` 建 `Space`/`Radius` 常量类（全部 4 的倍数）：页边 16、卡内 16、卡间 12、行内垂直 8、组内 6；圆角映射为键帽 6、按钮/分段/开关轨道 8–10、卡片 16（由 20 降）、帮助面板顶 16、胶囊 full、细节点 2。
   - 风险：20dp 圆角是纸墨仪现在的识别特征，降到 16dp 会「更工具化」，建议先做单变量对比再定；ADS 按钮 32dp 高是桌面密度，Android 触摸区仍须 ≥48dp 等效，不可照搬。
7. **三层主题（light / dark / 高对比）+ 命名升级 + 对比度契约化**
   - 借什么：`color.<property>.<role>.<emphasis>.<state>` 五段式与 surface/elevation 分离；高对比主题不是另一套设计，而是同一批 token 重映射（border 从透明 alpha 变实色、`text.subtle` 直接升到正文色、`border.focused` 加深）；自动生成前景×背景配对表做测试。
   - 怎么落到自绘设置页：`Palette` 由 `bg/card/fg/muted/…` 扁平字段改为 `color.text`、`color.text.muted`、`color.background.neutral.muted`、`color.border`、`color.border.focused`、`elevation.surface.card` 等命名表；`Theme` 枚举 LIGHT / DARK / HIGH_CONTRAST；`PaletteTest` 改为读取「配对表」断言 4.5 / 3.0，并新增高对比一套；`onDraw` 只读 `int[]` 缓存。
   - 风险：重命名牵动 16 个视图类；若设置页没有高对比入口，该主题是死代码，可先只落测试契约；`#RRGGBBAA` 与 Android `#AARRGGBB` 相反，抄值时需转换并加单测。
8. **文案语气：sentence case、动词开头、报错给「原因 + 下一步」，wink 只给成功**
   - 借什么：按钮动词开头、短、无标点；错误信息给原因与修法；wink（一点俏皮）只出现在成功、松一口气的时刻，绝不出现在报错与受挫时。
   - 怎么落到自绘设置页：诊断卡异常副标题写成「原因 + 下一步」（如「未检测到豆包输入法进程 · 点『重新查询』」）；提示条在复制诊断/检查更新成功时才允许轻度俏皮（「诊断已复制，去提 issue 吧」），失败提示保持直述；帮助面板标题用小写/句式语气。
   - 风险：中文没有大小写，sentence case 只对英文副标题生效；俏皮文案需避开权限/崩溃等严肃场景，且要同步英文文案检查长度（411dp 卡片单行约 18–20 个中文字）。

---

## 14. 来源

- 官方文档：<https://atlassian.design/> · </get-started/about-atlassian-design-system> · </foundations/spacing> · </foundations/radius> · </foundations/border> · </foundations/elevation> · </foundations/color> · </foundations/typography> · </foundations/typography/product-typefaces-and-scale> · </foundations/iconography> · </foundations/grid> · </foundations/motion> · </foundations/accessibility> · </foundations/content/voice-tone> · </foundations/logos> · </components> · </components/button/usage> · </components/button/examples> · </components/primitives/xcss/usage> · </components/tokens/examples> · <https://atlassian.design/DESIGN.md>
- 官方博客：<https://atlassian.design/whats-new/implementing-typography-at-scale>（2025-04-10）· <https://www.atlassian.com/blog/company-news/our-journey-to-a-reimagined-visual-system>（2024-07-29）· <https://www.atlassian.com/blog/design/behind-the-screens-building-atlassians-new-icon-system>
- 官方 npm 包（2026-12-28 拉取）：`@atlaskit/tokens@20.17.0`（`dist/esm/artifacts/tokens-raw/*`、`theme-ids.js`、`set-global-theme.js`、`generated-pairs.js`、`CHANGELOG.md`）、`@atlaskit/primitives@23.2.3`、`@atlaskit/button@25.8.7`、`@atlaskit/icon@38.5.1`
- 二手（仅 C 级）：<https://medium.com/designing-atlassian/our-new-home-for-atlassian-design-system-7ec766cf36cd>（ADS 2020-08-11 上线）、品牌蓝变更与旧渐变退役的第三方整理（madegooddesigns、nickharty）
- 未核对：`github.com/atlassian/design-system` 与 `atlassian/design-system-frontend` 当日 404；GitHub API 限流；ADS 仓库星标/PR 数据、Figma 页面模板库未核对。
