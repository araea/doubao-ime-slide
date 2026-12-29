# Arco Design（字节跳动）研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Arco Design（ArcoDesign）；React 包 `@arco-design/web-react`、Vue 包 `@arco-design/web-vue`、移动端 Arco Design Mobile（`@arco-design/mobile-react`） |
| 维护方 | 字节跳动（GIP UED + 基础架构前端团队；官方介绍：「主要服务于字节跳动旗下中后台产品的体验设计和技术实现」） |
| 官方地址 | <https://arco.design> · <https://github.com/arco-design/arco-design> · <https://github.com/arco-design/arco-design-vue> · <https://github.com/arco-design/arco-design-mobile> · <https://github.com/arco-design/arco-design-pro> |
| 研究日期 | 2026-12-28 |
| 证据等级 | A＝已核对官方源码原文（GitHub `main` 分支 Less/Markdown）、npm registry、unpkg 构建产物（`@arco-design/web-react@2.66.20`）；B＝媒体报道；C＝本文自算或推断（随文标注） |
| 一句话 | 面向中后台的「务实而浪漫」企业级设计系统：10 阶色板 + 两层语义令牌 + Less 粒子变量，React / Vue 双实现，MIT |

## 1. 身份与定位

- 【A】官方介绍原文：「基于 Byte Design 升级而来，能力全面的企业级产品设计系统」「主要服务于字节跳动旗下中后台产品的体验设计和技术实现，主要由 UED 设计和开发同学共同构建及维护」。
- 【B】2021-10-27 首届稀土开发者大会开源；开源时已支持字节内部 4000+ 项目（媒体口径）。同批开源 React/Vue 组件库、Design Lab 风格配置平台、物料市场、Arco Pro。
- 【A】许可均为 MIT。生态：Figma 组件库、Design Lab（主题市场）、Arco Pro（16+ 页面模板，支持 next.js / vite / cra）、Mobile（H5 / WebView）。
- 【A】GitHub 仓库页（2026-12-28）：`arco-design` 5.8k star / 726 fork / 1,704 commits；`arco-design-vue` 3.1k / 603 / 1,905 commits；`arco-design-mobile` 505 / 90 / 486 commits（61 open issues）。
- 【A】npm 版本与节奏：web-react **2.66.20**（2026-12-16；2.66.0 为 2025-04-03，2026 年内发了 2.66.9–2.66.20 共 12 版）；web-vue **2.59.0**（2026-10-20）；mobile-react **2.39.1**（2026-06-03）；`@arco-design/color` 0.4.0。React 线约 1–2 月一版，Vue / Mobile 明显更慢；仍有维护，属节奏放缓而非停更（社区「停摆」说法【B】与 npm 记录不符）。
- 【A】React 包 peerDeps `react>=16`（支持 React 19）；dependencies 共 14 项：dayjs、lodash、b-tween、react-transition-group、react-focus-lock、@arco-design/color、resize-observer-polyfill、scroll-into-view-if-needed 等。

## 2. 设计哲学与核心理念

- 【A】设计语言「**务实的浪漫主义**」：务实＝同理心，浪漫＝想象力。
- 【A】四大价值观（官方原文）：**清晰**「清晰的指向亦是效率的提升」；**一致**「一致的设计产生品牌信赖感」；**韵律**「跳动的韵律构建字节的美感」；**开放**「开放包容是解决问题的思路」。清晰/一致＝务实，韵律/开放＝浪漫。注意：官方价值观不含「克制」「高效」二词（「效率」出现在清晰的口号里）。
- 【A】八条设计原则（官方原文标题）：及时反馈、贴近现实、系统一致性、防止错误发生、遵从习惯、突出重点、错误帮助、人性化帮助。原文金句：「用户的浏览动作不是读，不是看，而是扫」；帮助优先级「1 无需提示 → 2 一次性提示 → 3 常驻提示 → 4 帮助文档」；错误信息「用语言表达而不是比如 404 的代码」并给出下一步。
- 【C】可操作的 5 条理念提炼：
  1. **扫读优先**：用字号 / 字重 / 4 档文字色建立层级，弱化无关信息（清晰＋突出重点）。
  2. **令牌先行**：颜色、字号、圆角、时长先入 Less 粒子变量再进组件，可整站替换（一致＋开放）。
  3. **中性色打底、主色点睛**：界面主体是无彩色，主色只给主按钮 / 选中 / 链接。
  4. **反馈短而即时**：hover 0.1s、状态切换 0.2s、空间位移 0.3s；错误当场给原因和出路。
  5. **开放可配**：主题通过 `modifyVars` / Design Lab 重写，不 fork 组件。

## 3. 度量体系（A，源：`components/style/theme/global.less`、`default-theme.less`、各组件 `token.less`）

| 类别 | 令牌 / 规则 | 实测值 |
| :--- | :--- | :--- |
| 尺寸阶梯 | `@size-1..50` | **4px 步进**：4/8/12/16/20/24/28/32/36/40…48…64…（8px 为偶数主节奏，12/20/28/36 为 4 的奇数倍修正） |
| 控件高度 | `@size-mini / small / default / large` | **24 / 28 / 32 / 36 px**（Button、Input 同用此四档） |
| Button 规格 | 高度取 size 档 | 圆角统一 `@radius-small` **2px**；水平 padding 11/15/15/19px；字号 12/14/14/14px |
| 圆角 | none / small / medium / large / circle | **0 / 2 / 4 / 8 / 50%**；Button、Input、Tag 用 2px；Switch 高 24、圆角 12（=高一半）、min-width 40 |
| 间距 | `@spacing-1..22` | 2/4/6/8/10/12/16/20/24/32/36/40/48/56/60/64/72/80/84/96/100/120 px（2px 起步、4px 节奏、16/24/32 为页面主间距） |
| 字号 | display 1–3 / title 1–3 / body 1–3 / caption | 56/48/36 · 24/20/16 · 14/13/12 · 12 px（body-3=14 为主字号） |
| 行高 | `@line-height-base` | **1.5715**（14px→22px）；样式指南文字另称「默认行高 1.4 倍」，以代码为准 |
| 阴影 | `shadow1 / shadow2 / shadow3 / shadow-special` | 1 级：偏移 2px·模糊 5px·`rgba(0,0,0,.1)`；2 级：4px/10px/.1；3 级：8px/20px/.1；special：`0 0 1px rgba(0,0,0,.3)`；各自带 up/down/left/right 方向变体，默认为 `@shadow1-down` |
| 阴影级数说明 | 样式指南称「四层基础阴影高度」（卡片 1 级、hover 2 级、下拉与模态 3/4 级） | 源码中**不存在 `@shadow4`**；题述「5 级」= shadow1–3 + shadow-special，或含样式指南的第 4 层说法，属文档与代码不一致 |
| 栅格 | Row / Col | **24 列**（`span` 0–24，另有 offset / order / pull / push；gutter 可传响应式对象） |
| 断点 | xs…xxxl | xs <576 · sm ≥576 · md ≥768 · lg ≥992 · xl ≥1200 · xxl ≥1600 · xxxl ≥2000 px |
| 层级 | z-index | affix 999 · popup 1000 · drawer / modal 1001 · message / notification 1003 |
| 动效 | duration 1–5、loading | 0.1 / 0.2 / 0.3 / 0.4 / 0.5 s；loading 1s（详见 §7） |

## 4. 色彩与表面（A，源：`dist/css/arco.css` 与 `theme/default.less`）

- 【A】结构：**13 个色族 × 10 阶**——`arcoblue`（主色，`#165DFF` = arcoblue-6）、red、orange、gold、lime、green、cyan、purple、pinkpurple、magenta、gray，另有 blue / orangered / yellow。官方原文：「arco 的默认主色为 #165DFF」「提供了 13 种通用主色，并通过动态梯度色彩算法衍生出 13 套基础色板」。
- 【A】存储方式：色板以 `R,G,B` 三元组存 CSS 变量（`--arcoblue-6: 22,93,255`），消费时 `rgb(var(--arcoblue-6))`，所以能通过 `modifyVars` 整族替换。
- 【A】亮色关键色值（1 阶最浅 → 10 阶最深）：

| 色族 | 1 | 3 | 5 | 6（基准） | 7 | 10 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| arcoblue | `#E8F3FF` | `#94BFFF` | `#4080FF` | **`#165DFF`** | `#0E42D2` | `#000D4D` |
| gray | `#F7F8FA` | `#E5E6EB` | `#A9AEB8` | `#86909C` | `#6B7785` | `#1D2129` |
| red（danger） | `#FFECE8` | `#FBACA3` | `#F76560` | **`#F53F3F`** | `#CB2634` | `#4D000A` |
| orange（warning） | `#FFF7E8` | `#FFCF8B` | `#FF9A2E` | **`#FF7D00`** | `#D25F00` | `#4D1B00` |
| green（success） | `#E8FFEA` | `#7BE188` | `#23C343` | **`#00B42A`** | `#009A29` | `#004D1C` |
| gold / lime / cyan | 6 阶基准 | — | — | `#F7BA1E` / `#9FDB1D` / `#14C9C9` | — | — |
| purple / pinkpurple / magenta | 6 阶基准 | — | — | `#722ED1` / `#D91AD9` / `#F5319D` | — | — |

  gray 全阶：`#F7F8FA #F2F3F5 #E5E6EB #C9CDD4 #A9AEB8 #86909C #6B7785 #4E5969 #272E3B #1D2129`。
- 【A】暗色不是简单取反：`body[arco-theme='dark']` 把整条梯度倒序（arcoblue-1 `#000D4D` → arcoblue-6 `rgb(60,126,255)` → arcoblue-10 `#EAF4FF`），gray 换成中性纯灰（`#17171A #2E2E30 #484849 #5F5F60 #78787A #929293 #ABABAC #C5C5C5 #DFDFDF #F6F6F6`）。功能映射：danger=red、warning=orange、success=green、link=arcoblue、primary=arcoblue。
- 【A】两层语义令牌（第二层引用第一层）：

| 语义令牌 | 亮色 | 暗色（`body[arco-theme='dark']`） |
| :--- | :--- | :--- |
| `color-bg-1..5` | **全部 `#fff`** | `#17171A` / `#232324` / `#2A2A2B` / `#313132` / `#373739`（整体背景→一级容器→二级→三级→下拉 / Tooltip） |
| `color-text-1..4` | gray-10 / 8 / 6 / 4：`#1D2129` `#4E5969` `#86909C` `#C9CDD4` | 白 90% / 70% / 50% / 30%（标题正文 / 语句 / 次要 / 禁用） |
| `color-border-1..4` | gray-2 / 3 / 4 / 6 | 未显式重定义，随 `--gray-N` 翻转：`#2E2E30` `#484849` `#5F5F60` `#929293`【C，由变量链推出】；`--color-border` 明写 `#333335` |
| `color-fill-1..4` | gray-1..4 | 白 4% / 8% / 12% / 16% |
| `color-primary-light-1..4` | primary-1..4：`#E8F3FF` `#BEDAFF` `#94BFFF` `#6AA1FF` | primary-6 的 α 20% / 35% / 50% / 65% |
| `color-secondary`（hover / active / disabled） | neutral-2 / 3 / 4 / 1 | gray-9 α.08 / gray-8 α.16 / gray-7 α.24 / gray-9 α.08 |
| `color-*-light-1..4`（danger / success / warning / link） | 对应色族 1–4 阶 | 对应 6 阶的 α 20% / 35% / 50% / 65% |
| `color-mask-bg` | `rgba(29,33,41,.6)`（即 `#1D2129` 60%，与样式指南一致） | `rgba(23,23,26,.6)` |
| `color-tooltip-bg` | gray-10 `#1D2129` | `#373739` |
| `color-bg-white` | `#fff` | `#F6F6F6` |

- 【A】主色交互态（`.arco-btn-primary` 实测）：默认 primary-6 底 + `#fff` 字；hover primary-5；active primary-7；focus-visible 外环 `0 0 0 2px primary-3`；disabled `primary-light-3` 底 + 白字。暗色下 `#fff` 字写死为字面量，落在 `rgb(60,126,255)` 上。
- 【A】暗色切换机制：`@arco-theme-tag: body` → `body[arco-theme='dark']`，只换 CSS 变量，不改组件 DOM；@arco-design/color 提供梯度生成算法。

## 5. 排版体系（A）

- 字体栈（`default-theme.less` / 编译产物）：`Inter, -apple-system, BlinkMacSystemFont, PingFang SC, Hiragino Sans GB, noto sans, Microsoft YaHei, Helvetica Neue, Helvetica, Arial, sans-serif`；等宽 `Consolas, Menlo`。样式指南文字仍列 Nunito / Nunito for Arco / Byte Number（特殊数字）——**文档落后于代码**，以编译产物为准。
- 字号与行高：见 §3 表。样式指南量化要求：**最小可识别字号 12px**；层级字号差保持 **2–4px**；全产品 3–5 种层级；强调优先加字重而非加字号。
- 行高口径：样式指南称西文约 1.2 倍、中文 1.5–2 倍、「arco 默认 1.4 倍」；代码 `@line-height-base: 1.5715`。段落间距 ≥ 1.5 倍字号（14px → 21px，官方称对齐 WCAG AAA）。
- 字重：400 Regular / 500 Medium 为主；英文或数字加粗用 600 semibold；Light 300 仅特殊场景。
- 【A】官方文案 / 排版规范（对中英混排直接可用）：中英文之间加空格；中文与链接之间加空格；全角标点与英文 / 数字之间不加空格；完整英文句子用半角标点；中文与数字之间加空格（「7 号线」「3D 打印」类不表数量者除外）；四位以上数字千分撇分节；24 小时制；省略号用「…」；破折号占两个汉字；点号 / 结束引号 / 结束括号不出现在行首，开始引号 / 开始括号不出现在行尾；操作文案「动词＋名词」，统计文案「数字＋单位＋动词 / 名词」；不用敬称「您」；默认避免「不要 / 不能 / 请勿」；报错必须告知原因。

## 6. 组件语法（A）

- 规模：README「more than 60 crafted components」；`components/` 目录实测 **71 个目录**（含 ConfigProvider、Portal、Trigger、ResizeBox、Icon、Locale 等基础设施）。
- 分类速览：
  - 通用：Button、Icon、Link、Typography、Space、Divider、Layout、Grid。
  - 输入：Input、InputNumber、InputTag、AutoComplete、Mentions、Select、TreeSelect、Cascader、Checkbox、Radio、Switch、Slider、Rate、Upload、Transfer、DatePicker、TimePicker、ColorPicker、VerificationCode、Form。
  - 展示：Avatar、Badge、Calendar、Card、Carousel、Collapse、Comment、Descriptions、Image、List、Statistic、Table、Tabs、Tag、Timeline、Tooltip、Popover、Watermark、Empty、Skeleton。
  - 反馈：Alert、Drawer、Message、Modal、Notification、Popconfirm、Progress、Result、Spin。
  - 导航：Breadcrumb、Dropdown、Menu、PageHeader、Pagination、Steps、Anchor、Affix、BackTop。
- Button 变体语法（`interface.ts`）：`type` = default / primary / secondary / dashed / text / outline；`status` = warning / danger / success / default；`size` = mini / small / default / large；`shape` = square / round / circle；另有 `long`、`icon-only`、`loading`、`disabled`。
- 状态模型：hover / active / focus-visible / disabled / loading；focus-visible 统一 2px 主色系外环（`box-shadow: 0 0 0 2px rgb(var(--primary-6))` 或 primary-light-3；Button primary 用 primary-3）；secondary 按钮三态走 neutral-2/3/4。
- 表单控件语法：Input 四档高度 24/28/32/36，字号 12（仅 mini）/ 14，圆角 2px，带 prefix / suffix / addon / clear / status；Switch 高 24、min-width 40、圆角 12、轨道 `fill-4`、`transition: background-color .2s standard`；Tag 高度 20/24/28/32（small / default / medium / large）、字号 12/12/14/14。
- 页面模板（Arco Pro）：16+ 模板，覆盖表格、列表、表单、工作台、可视化；多架构 next / vite / cra；内置 Mock、I18n、暗色一键切换；卡片区块 padding 统一 20px（Pro changelog v2.2.0）。
- Arco Design Mobile（A + B）：README 称「50+ 组件」「简洁克制的 UI 设计 & 精确到像素的还原」「追求极致的手指交互效果」；构建产物实测 59 个组件样式目录；尺寸用 `.rem(font-size, 14)` mixin 按 base-font-size 转 rem，用 `use-var` 走 CSS 变量，暗色靠 Less 变量 `use-dark-mode=1`；Button 实测圆角 2px、主色 `#165DFF`（与桌面同源）；面向 H5 / WebView。

## 7. 动效规律（A）

- Duration tokens：`@transition-duration-1..5` = **0.1 / 0.2 / 0.3 / 0.4 / 0.5s**；`-loading` = 1s。
- Easing 5 条：linear `cubic-bezier(0, 0, 1, 1)`；**standard `(0.34, 0.69, 0.1, 1)`**；overshoot `(0.3, 1.3, 0.3, 1)`；decelerate `(0.4, 0.8, 0.74, 1)`；accelerate `(0.26, 0, 0.6, 0.2)`。
- 编译产物中的实际用法（对 `arco.css` 正则统计）：Button `transition: all .1s linear`（29 处同类）；hover 颜色变化 .1s linear；开关 / 滑块 / 选中过渡 .2s standard；位移 / 缩放 / 抽屉 / 弹窗 .3s standard 或 overshoot；opacity 长淡入 .4s overshoot；Message 用 `arco-msg-fade` + `arco-msg-scale` keyframes（另有 badge-scale、rate-scale、carousel slide-x/y）。
- 规律：小属性（颜色）0.1s 线性；状态切换 0.2s standard；空间位移 / 进出场 0.3s（带弹跳用 overshoot）；淡入最慢 0.4s。
- 减少动态效果：`arco.css`（2.66.20，676,044 B）中 `prefers-reduced-motion` 出现 **0 次**；库层未内建降级，使用方需自行覆盖【A 实测 → C 结论】。

## 8. 信息密度与信息架构

- 【A】中后台高密度配方：32px 默认控件高、14px 主字号、8/16/24px 间距、24 列栅格、卡片内边距 20px（Pro）、页面区块多而平（工作台 / 列表 / 表单 / 详情 / 监控）。
- 【A】分层手段：暗色用 bg-2/3/4 三档容器背景区分嵌套；亮色 bg-1..5 全为 `#fff`，只能靠 `border-2`（对白 1.25:1）与 10% 黑影分层。
- 【A】模板与骨架：Arco Pro 16+ 模板；Layout（Sider / Header / Content / Footer）+ Menu + Breadcrumb + PageHeader 的经典中后台骨架。
- 【C】对 411dp 手机：Arco 是鼠标密度。可借间距阶梯与字号层级；控件高度、行高、触控目标必须按 Android 放大，不能按 32px 照搬。

## 9. 可访问性

- 【C 自算，WCAG 2.x 相对亮度公式，亮色底 `#fff` / 暗色底 `#17171A`】：

| 配对 | 对比度 | AA 正文 4.5:1 |
| :--- | :---: | :--- |
| L text-1 `#1D2129` / `#fff` | 16.13 | 过（AAA） |
| L text-2 `#4E5969` / `#fff` | 7.10 | 过（AAA） |
| L text-3 `#86909C` / `#fff`（官方注释「次要信息」） | **3.24** | 不过 |
| L text-4 `#C9CDD4` / `#fff`（禁用态） | **1.59** | 不过 |
| L text-3 / fill-2 `#F2F3F5` | **2.92** | 不过 |
| L primary-6 `#165DFF` / `#fff`（主色文字、白字主按钮） | 5.19 | 过 |
| L white / primary-5 `#4080FF`（hover 主按钮） | **3.65** | 不过 |
| L white / primary-light-3 `#94BFFF`（disabled 主按钮） | 1.88 | 不过（禁用豁免） |
| L red-6 `#F53F3F` / `#fff`（danger 文字） | **3.71** | 不过 |
| L green-6 `#00B42A` / `#fff`（success 文字） | **2.78** | 不过 |
| L orange-6 `#FF7D00` / `#fff`（warning 文字） | **2.57** | 不过 |
| L border-2 `#E5E6EB` / `#fff`（非文本，AA 要求 3:1） | **1.25** | 不过 |
| D text-1 90% 白 / bg-1 | 14.60 | 过（AAA） |
| D text-2 70% 白 / bg-1 | 9.12 | 过（AAA） |
| D text-3 50% 白 / bg-1（在 bg-2 上 4.99） | 5.26（4.99） | 勉强过 |
| D text-4 30% 白 / bg-1 | **2.72** | 不过 |
| D 白 / dark primary-6 `rgb(60,126,255)`（主按钮） | **3.74** | 不过 |

- 【A】键盘：`arco.css` 含 81 处 `:focus-visible` 规则，统一 2px 外环；`outline: none` 后以 `box-shadow` 补环。
- 【A】字号下限：样式指南「最小可识别文字尺寸 12px」；正文 14px + 行高 1.57。
- 【A】缺口：无 `prefers-reduced-motion`；文档站 `site/docs/` 下无独立 accessibility 文档页（探测 404）；组件内 ARIA 属性（role / aria-expanded 等）未逐一核对。

## 10. 反模式（照搬会踩的坑）

1. **把 text-3 当次要正文**：3.24:1，直接违反 AA；官方注释却写「次要信息」。
2. **把状态色 −6 阶直接当文字色**：red / green / orange-6 在白底仅 2.6–3.7:1，只能做填充 / 图标底。
3. **在非 `#fff` 底上使用 alpha 令牌**：暗色 text / fill / primary-light 全是白或主色的透明度，叠在自定义暖色底上结果漂移，对比度不可控。
4. **亮色 5 级 bg 全 `#fff`**：层次全靠 1.25:1 的发丝边与 10% 黑影；放在暖纸底上会显脏、分层失效。
5. **桌面密度上手机**：24–32px 控件低于 48dp 触控目标。
6. **主色 hover 变浅**（primary-5）承载白字 → 3.65:1；hover / active 应更深或改深色字。
7. **全站套 overshoot** `(0.3,1.3,0.3,1)`：设置类静态界面会显得晃。
8. **令牌膨胀**：13 色族 × 10 阶 + 多组 light-1..4，自绘场景全盘照搬会多出上百个常量。

## 11. 工程代价

- 样式栈：Less 粒子变量（`modifyVars`）→ 编译为 CSS Custom Properties；官方明说「不兼容 IE」，需 `postcss-custom-properties` 降级。主题另有 Design Lab / 主题包 / `@arco-design/color` 梯度算法。
- 运行时：React（≥16，兼容 19）与 Vue 3 是两套独立实现，不共享内核；`@arco-design/web-react` 依赖 dayjs、lodash、b-tween、react-transition-group 等 14 个包。
- 体积（A）：npm unpacked 17.27 MB；全量 `dist/css/arco.css` 676,044 B，gzip 后 68.4 KB（本文实测）；支持按需加载（`@arco-plugins/*-react`、babel-plugin-import）。
- 迁移到本项目（Java 17、Canvas 自绘、零 AndroidX）：**代码 0 可复用**；可复用的是数值表、令牌命名法、两层映射（色板 → 语义）与对比度验收方法。代价是手写常量类并在 `PaletteTest` 锁死对比度。

## 12. 审美取向

- **一句话气质**：明亮、规整、克制的企业中后台「蓝 + 白 + 灰」，主色是画面唯一高饱和色；暗色是中性黑灰，不是冷蓝黑。
- **3 个关键词**：克制（Restrained）· 秩序（Ordered）· 明快（Crisp）。
- **一眼认出的形式特征**：
  - `#165DFF` 蓝主按钮 + **2px 小硬角**（不是 4/8px）。
  - 32px 高控件、14px 正文、4/8px 间距的紧凑桌面密度。
  - 10 阶同色相梯度：`#E8F3FF` 浅底 → `#165DFF` 主色 → `#0E42D2` 点击态。
  - 亮色整页纯白 + `#E5E6EB` 发丝边 + 2/4/8px 偏移的 10% 黑影。
  - 暗色 `#17171A → #373739` 五级中性灰表面 + 白 4/8/12/16% 填充。
  - 焦点统一 2px 主色外环；失败 / 警告色饱和直给。

## 13. 事实、推断与未核对

- 已核对原文（A）：设计价值观、设计原则、介绍、样式指南（GitHub `site/docs_spec/*.zh-CN.md`）；`global.less` / `default-theme.less` 令牌；`Button` / `Grid` / `Input` / `Switch` / `Tag` 的 token 与 interface；`arco.css`（2.66.20）全量变量、keyframes、focus-visible、primary 按钮四态；npm 版本与日期；仓库 star / commit；Mobile 构建产物 59 个组件 CSS 与 Button / rem 注释。
- 媒体口径（B）：开源时间 2021-10-27、内部 4000+ 项目；来源：[优设《ArcoDesign 设计系统正式开源》](https://www.uisdc.com/arcodesign)、[CSDN《一款无惧"魔改"的设计系统开源了》](https://csdnnews.blog.csdn.net/article/details/121010108)、[腾讯云《字节新开源 Arco Design》](https://cloud.tencent.cn/developer/article/1899306)。
- 自算 / 推断（C）：全部对比度数值；border 暗色值由变量链推出；「反模式」与「可借鉴清单」。
- 未核对：`arco.design` 文档站为 SPA，未能抓取正文（颜色 / 布局 / 动效等 spec 页仅以源码与样式指南为准）；Arco Mobile 的具体 px 规范未取得；ARIA 实现未逐一核对；Pro 模板逐页清单未取得（仅 README「16+」）。

## 14. 对下滑快捷键设置页的可借鉴清单

1. **4px 尺度阶梯与四档控件高（24/28/32/36）**
   - 借什么：Arco 的 `@size` 4px 阶梯、四档控件高、2/4/8 圆角、2/4/8/12/16/24/32 间距表。
   - 怎么落到自绘设置页：在 `Ui.java` 建 `S1=4dp, S2=8dp, S3=12dp, S4=16dp, S5=24dp, S6=32dp` 常量，分段高 30dp、按钮 40dp、行高 56–62dp 全部改为这些常量的组合；**触控命中区取 ≥48dp 等效**，不沿用 Arco 的 32dp。
   - 风险：Arco 是鼠标密度，直接照搬 32dp 控件会让行内开关 / 分段低于 Android 48dp 触控目标。

2. **「10 阶色板 → 语义令牌」两层结构**
   - 借什么：ramp（1–10 阶）只做原料，组件只读语义名；`primary-light-1..4` 作为浅底 / 浅边 / 强调四档。
   - 怎么落到自绘设置页：`Palette.java` 为赭石与墨各补一条 10 阶 OKLCH 明度 ramp（1 最浅 → 10 最深），把现有 `accentSoft` / `accentLine` 改为 `primaryLight1` / `primaryLight3` 的映射；暗色下 `primaryLight1..4` 用赭石 20/35/50/65% **预合成成不透明色**再进 `onDraw`。
   - 风险：`PaletteTest` 现有亮 / 暗各 9 组对比度契约要随新 ramp 重算；Canvas 运行时叠 alpha 层数多会掉帧。

3. **暗色五级表面 + 四级填充**
   - 借什么：`bg-1..5`（#17171A→#373739）与 `fill-1..4`（白 4/8/12/16%）的层级命名和档数。
   - 怎么落到自绘设置页：把「纸墨仪」暗色面扩成 5 档暖墨（页面 `#090C11`、卡片 `#13171E`、高一层卡片 / 帮助面板 `#1A1F27`、浮层 `#212731`、提示条 / Tooltip `#2A313C` 之类，以 OKLCH 定稿），填充档映射到按下态、分段轨道、键帽。
   - 风险：别把色相漂成 Arco 的中性纯灰；暖墨 5 档差值要 ≥ 可分辨阈值，否则层级白做。

4. **补全交互状态：default / hover / active / focus-visible / disabled**
   - 借什么：focus-visible 统一 2px 主色外环（`box-shadow: 0 0 0 2px`），disabled 用浅底而非降透明度。
   - 怎么落到自绘设置页：`ToggleRow`、`SegmentedRow`、`PillButton`、帮助按钮在 View 里维护 `focused` 布尔，`onFocusChangeListener` 时重绘 2dp 赭石外环；外环画在卡片内边距里，避免被圆角 clip 切掉。
   - 风险：Canvas 没有 `:focus-visible` 伪类，焦点态要自己跟踪；外环与卡片 1px 描边同色系时需拉开对比（用 `primary`，不用 `border`）。

5. **动效分层 token，并把 reduced-motion 做实**
   - 借什么：0.1s 线性（颜色）/ 0.2s standard（状态）/ 0.3s 过冲（位移进出场）的分层，及 standard 曲线 `(0.34, 0.69, 0.1, 1)`。
   - 怎么落到自绘设置页：`Ui.java` 已有 `(0.2, 0, 0, 1)` 与 `(0.16, 1, 0.3, 1)`；可把 standard 只给分段滑块与开关（240ms），overshoot 列入禁用清单不给设置项；保留 `areAnimatorsEnabled()` 即时落终态（Arco 库层没有，是反超点）。
   - 风险：曲线从 2 条变 3 条会削弱「纸墨仪」统一的缓动性格；新增曲线须同步动效时长契约表。

6. **状态色与文本色的分工（按对比度重选阶）**
   - 借什么：danger / warning / success 各有 10 阶，6 阶做填充，文字要往 7–8 阶取；`-light-1..4` 做浅底 / 描边。
   - 怎么落到自绘设置页：状态卡异常着色（浅底 + 描边 + 状态点）用 `light-1..3`；副标题与诊断值里的状态文字用 ramp 深阶并进 `PaletteTest`；提示条反色胶囊沿用现有 `fg`/`bg` 互换。
   - 风险：Arco 的 `-6` 阶做文字仅 2.6–3.7:1；暖纸底比纯白暖，深阶绿 / 红要在暖底上重新验证色相与对比（≥4.5:1）。

7. **官方文案与中英混排规范**
   - 借什么：中英文之间加空格、全角标点与数字间不加空格、24 小时制、「…」省略号、操作文案「动词＋名词」、报错给原因与下一步、不用「您」。
   - 怎么落到自绘设置页：用于帮助面板正文、诊断卡副标题、提示条与「更多」区字符串；页标题 / 行标题 / 说明的 14.5 / 13.5 / 12–12.5sp 与 Arco 14 / 13 / 12 阶梯对齐，分组标签 11.5sp 已低于 Arco 12px 下限，应提到 12sp 或只用于全大写 / 非关键标签。
   - 风险：改文案会牵动 `docs/acceptance.md` 与截图断言，需同步更新；11.5sp 分组标签调大后要复测 411dp 下一行放得下。

8. **（只借一半）24 列栅格与 7 档断点**
   - 借什么：只借「最大内容宽 + 居中」的单列规则；24 列栅格与 576/768/992/1200/1600/2000 断点是桌面中后台语义，不引入。
   - 怎么落到自绘设置页：沿用现有 `>560dp` 内容居中、411dp 视作 xs 单列、页边距 16dp（Arco 的 `spacing-7`），窄屏分段折两行的逻辑不动。
   - 风险：把断点表搬进自绘 View 只会增加不会走到的分支；宽屏居中阈值 560dp 与 Arco `sm=576` 不一致，不必强行对齐。
