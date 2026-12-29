# GOV.UK Design System 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | GOV.UK Design System（代码库：GOV.UK Frontend / `govuk-frontend`） |
| 维护方 | UK Government Digital Service（GDS）；开源，MIT |
| 官方地址 | https://design-system.service.gov.uk · https://github.com/alphagov/govuk-frontend · https://www.gov.uk/guidance/government-design-principles |
| 研究日期 | 2026-12-28 |
| 版本基准 | `govuk-frontend` 6.6.0（npm 2026-10-15）；并对照 6.0.0（2026-02-09）、5.14.0（`latest-v5`） |
| 证据等级 | **A**：官方文档原文 + npm 6.6.0 编译产物（`dist/govuk/govuk-frontend.min.css` / `.min.js`、`_measurements.scss`）实测。标 ✅ 为已核对；标 📖 为知识推断（未联网核对）；标 ⚠️ 为与任务简报不一致处 |

## 0. 核对记录：与简报数字不一致的地方（先看）

| 简报说法 | 实测（6.6.0） | 证据 |
| :--- | :--- | :--- |
| 链接蓝 `#1d70b8`、绿 `#00703c`、红 `#d4351c` | v6 功能色：`brand #1d70b8`、`link #1a65a6`、`success #0f7a52`、`error #ca3535`；`#00703c`/`#d4351c` 是 v5 的绿/红 ⚠️ | `:root` CSS 变量、v6.0.0 release notes |
| focus「3px 黄 + 1px 黑」 | 链接焦点 = `outline:3px solid transparent` + 黄底 `#fd0` + `box-shadow: 0 -2px #fd0, 0 4px #0b0c0c`（**4px 黑底条**）；输入控件 = `outline:3px solid #fd0` + 内阴影 2px 黑（边框 2→4px）⚠️ | 编译 CSS `.govuk-link:focus`、`.govuk-input:focus` |
| border 宽度 1/2/5/10px | 令牌实为 `narrow 4px`、`5px`（默认）、`wide 10px`、表单元素 `2px`、表单组错误 `5px`、focus `3px`；1px 只用于 summary list 行分隔与链接下划线 | `_measurements.scss` |
| 19→16 响应式降级 | v6 起 19/16 两档**不再降级**（19/25、16/20 固定）；旧比例是 19 点 16/20→19/25、16 点 14/16→16/20；14 点已删除（6.0.0） | `/styles/type-scale/`、v6.0.0 release notes |
| 页面最大宽 960px | 源码 `$govuk-page-width: 960px`；文档写 "default maximum page width is 1020px"（= 960 + 两侧 30px gutter） | `_measurements.scss`、`/styles/layout/` |

## 1. 身份与定位 ✅

- **是什么**：英国政府统一的服务设计系统，由 GDS 维护；含设计指南（design-system.service.gov.uk）、前端库 `govuk-frontend`、原型工具与社区。服务 `gov.uk` 及数百个中央/地方政府服务。
- **覆盖面**：37 个组件（Accordion、Back link、Breadcrumbs、Button、Character count、Checkboxes、Cookie banner、Date input、Details、Error message、Error summary、Exit this page、Feedback、Fieldset、File upload、Generic header、GOV.UK footer、GOV.UK header、Inset text、Language navigation、Notification banner、Pagination、Panel、Password input、Phase banner、Radios、Select、Service navigation、Skip link、Summary list、Table、Tabs、Tag、Task list、Text input、Textarea、Warning text）+ 样式 + 模式（question pages、check answers 等）。
- **活跃度**：v6 线 2026 年内发了 6.0.0（2 月）→ 6.6.0（10 月），约每月一个 minor；v5 仍在维护（5.14.0）。v6.0.0 是大改：Dart Sass ≥ 1.79、新字阶、新色板（green/red/purple/brown 改值，pink→magenta、turquoise→teal）、删 `light-blue`/`dark-grey` 等旧色、applied colours 更名 functional colours 并暴露为 CSS 自定义属性、默认按钮改绿。
- **定位关键词**：单一权威、保守、可访问性优先、无框架依赖、渐进增强。设计系统团队的自我定位是"让服务团队不必重新发明表单"。

## 2. 设计哲学与核心理念 ✅

**Government Design Principles**（现为 11 条，前 10 条为原始版，2025-04-02 新增第 11 条 "Minimise environmental impact"）：

1. **Start with user needs** — 先研究、看数据、访谈，不要假设；用户"要的"常不是真正"需要的"。
2. **Do less** — 只做政府非做不可的，复用现有平台与资源。
3. **Design with data** — 用真实使用证据决策，上线后持续测量与改进。
4. **Do the hard work to make it simple** — 复杂性留在后台，界面必须简单；不接受"历来如此"。
5. **Iterate. Then iterate again** — 小范围起步，早发布，持续测试、删减或重来。
6. **This is for everyone** — 为所有人设计，尤其优先服务最不会用的人。
7. **Understand context** — 考虑设备、地点、技术熟悉度等真实使用情境。
8. **Build digital services, not websites** — 对"完成一件事"的完整服务负责。
9. **Be consistent, not uniform** — 共用语言与模式，但允许因需而变。
10. **Make things open: it makes things better** — 开放代码、设计、失败。
11 + **Minimise environmental impact** — 降低服务全生命周期的能耗与材料消耗。

- **"一页一事"**：GOV.UK 的准确说法是 **"one thing per page"**（Service Manual《Structuring forms》，2016；GDS Design notes 2015-07-03；DS 模式 Question pages），并未检索到 "do one thing well per page" 的官方原句 ⚠️。理由：帮用户弄清在问什么、聚焦单个问题、适配手机、易从错误中恢复、可分支/循环/暂存，并利于按题埋点分析。
- **内容设计先于视觉**：GDS 以 "content design" 立身（📖 该词由 GDS 的 Sarah Richards 2012 年在博客中提出，未联网核对）；DS 的组件页先写"何时用/何时不用/文案规则"，再谈样式；错误文案规范细到禁用的词（"please"、"sorry"、"valid/invalid"）。
- **保守与信任**：宁可平淡、可预测，也不用新颖交互换取注意力；用户是压力下的普通公众，不是熟练玩家。

## 3. 度量体系 ✅

**Spacing scale（0–9）**——静态值 = 响应式大屏列：

| 刻度 | 响应式·小屏 (<640px) | 响应式·大屏 / 静态 | 刻度 | 小屏 | 大屏 / 静态 |
| :---: | :---: | :---: | :---: | :---: | :---: |
| 0 | 0 | 0 | 5 | 15 | 25 |
| 1 | 5 | 5 | 6 | 20 | 30 |
| 2 | 10 | 10 | 7 | 25 | 40 |
| 3 | 15 | 15 | 8 | 30 | 50 |
| 4 | 15 | 20 | 9 | 40 | 60 |

- 单位 px；0–3 不随屏幕变；大屏列用于 >640px（tablet breakpoint）。Sass：`govuk-spacing(n)`、`govuk-responsive-margin/padding`，可按方向、可负值（`govuk-spacing(-3)`）；覆盖类 `govuk-!-margin-*`、`govuk-!-static-margin-*`。
- **断点**（CSS `:root`）：mobile `20rem`(320px)、tablet `40.0625rem`(641px)、desktop `48.0625rem`(769px)。
- **容器与栅格**：`$govuk-page-width: 960px`（文档口径 1020px）；`$govuk-gutter: 30px`，半 gutter 15px；列宽只有 full / 3/4 / 2/3 / 1/2 / 1/3 / 1/4；主内容用 2/3 列；正文行宽 ≤ 75 字符；移动优先、小屏单列。
- **边框宽度**：narrow 4px、默认 5px、wide 10px、表单元素 2px、表单组错误 5px、focus 环 3px；Inset text 左边 10px；Warning text 圆形图标 35×35px、3px 边；Checkbox/Radio 点击区 40×40px + 2px 边。
- **区块节奏**：`govuk-section-break--l` 上下 20→30px、`--m` 15→20px；表单组、段落底部多为 15→20px / 20→30px / 30→50px。

## 4. 色彩与表面 ✅

**两层结构**（v6 核心）：`govuk-colour`（**色板**：11 个色组，每组 primary + tints 25/50/80/95 + shades 25/50；blue、green、teal、purple、magenta、red、orange、yellow、brown、black、white）→ `govuk-functional-colour`（**功能色**：语义用途，暴露为 `--govuk-*-colour` CSS 变量）。官方要求："Only use the variables in the context they're designed for"、"Do not copy the specific hexadecimal (hex) colour values"、"Always use the GOV.UK colour palette"。

| 功能色（v6 `:root`） | 值 | 功能色（续） | 值 |
| :--- | :--- | :--- | :--- |
| `brand` | `#1d70b8` | `focus` / `focus-text` | `#ffdd00` / `#0b0c0c` |
| `text` / `secondary-text` / `inverse-text` | `#0b0c0c` / `#484949` / `#ffffff` | `error` / `success` | `#ca3535` / `#0f7a52` |
| `link` / `link-hover` / `link-visited` / `link-active` | `#1a65a6` / `#0f385c` / `#54319f` / `#0b0c0c` | `border` / `input-border` / `hover` | `#cecece` / `#0b0c0c` / `#cecece` |
| `body-background` / `template-background` | `#ffffff` / `#f4f8fb` | `surface-background` / `surface-text` / `surface-border` | `#f4f8fb` / `#0b0c0c` / `#8eb8dc` |

- **表面**：页面纯白 `#ffffff`；模板外围淡蓝灰 `#f4f8fb`；无卡片阴影、无渐变、无玻璃；圆角几乎为零（按钮 `border-radius: 0`，tag 1px）。
- **状态色用法**：错误 = `error` 红（error summary 5px 边框 `#ca3535`、表单组 5px 左边、输入框 2px 边、error message 粗体红字）；成功 = `success` 绿（notification banner--success、默认按钮底）；链接有 visited（紫 `#54319f`）；焦点黄 **只允许用于焦点**（"Only use this colour to indicate which element is focused on"）。Tag 用 tint-80 底 + shade-50 字（blue `#d2e2f1/#0f385c`、green `#cfe4dc/#083d29`、red `#f4d7d7/#651b1b`、yellow `#ffee80/#7a3c1c`、grey `#cecece/#0b0c0c`）。
- **按钮色（6.6.0 实测）**：默认 = 绿底 `#0f7a52` + 白字 + 硬底影 `0 2px 0 #083d29`，hover `#0b5c3e`；secondary = `#f3f3f3` + 黑字 + `0 2px 0 #858686`，hover `#cecece`；warning = `#ca3535` + 白字 + `0 2px 0 #651b1b`，hover `#982828`；start 加箭头图标、字号 24px 粗体（小屏 21px）。padding `8px 10px 7px`，2px 透明边。
- **为什么没有暗色模式** ✅+📖：`govuk-frontend` 编译 CSS 中 `prefers-color-scheme` 出现 **0 次**；官方文档不提供暗色主题。原因综合自 GitHub issue #5884（Dark Mode）、#7080（functional colours 迁移）与 Roadmap：① 品牌一致性——部分服务暗、部分服务亮会造成跨站割裂；② 可访问性取舍未决——亮白底对部分阅读障碍用户造成疲劳，但另一些用户更适应黑字白底，暗色并非普适更好；③ 技术前提——需先把组件迁移到功能色（#7080）+ CSS 自定义属性，#7080 明确把"暗色主题设计"列为 out of scope；Roadmap 仅写"未来开展 dark mode discovery"，近年先加了 `inverse-text`。即：**不是遗漏，是刻意单主题**。
- **对比度要求**：文字与交互元素必须满足 WCAG 2.2 SC 1.4.3 Contrast (minimum) AA。

## 5. 排版体系 ✅

- **字族**：`"GDS Transport", arial, sans-serif`（v6 文档称 "New Transport font family"；📖 授权仅限 gov.uk 域，未联网核对）。默认开启抗锯齿；打印回退 `sans-serif`。根字号 16px，输出用 `rem`；CSS 仅 **400 / 700** 两个字重。
- **类型刻度（v6，>640px 为大屏）**：

| 点 | 小屏 px / 行高 | 大屏 px / 行高 | 用途 |
| :---: | :---: | :---: | :--- |
| 80 | 53 / 55 | 80 / 80 | 例外情况 |
| 48 | 32 / 35 | 48 / 50 | `govuk-heading-xl` |
| 36 | 27 / 30 | 36 / 40 | `govuk-heading-l` |
| 27 | 21 / 25 | 27 / 30 | 例外情况 |
| 24 | 21 / 25 | 24 / 30 | `govuk-heading-m`、`govuk-body-l` |
| 19 | 19 / 25 | 19 / 25 | `govuk-heading-s`、`govuk-body`、表格、hint、error |
| 16 | 16 / 20 | 16 / 20 | `govuk-body-s` |

- **规则**：所有行高都是 5px 的倍数（垂直节奏）；`govuk-!-font-size-*` 覆盖类；`govuk-font($size: 19, $weight: bold, $tabular: true)`；标题粗体 700，正文 400；caption 用 `secondary-text #484949`；正文内链接默认蓝色带下划线；hint 文案 "single short sentence, without any full stops"；每行 ≤75 字符。
- **与 2.0 纸墨仪对照**：纸墨仪正文/行标题 13.5–14.5sp、说明 12–12.5sp、分组标签 11.5sp，整体比 GOV.UK 的 16/19 基线小 2–3 级；GOV.UK 只有两档字重且层级靠字号 + 留白，不靠 5 个字重。

## 6. 组件语法 ✅

- **按钮**：default（每页主操作，**避免多个**）、secondary、warning（仅"严重且不可轻易撤销"的操作，且不能只靠红色传达严重性）、start（`<a role="button">`，因研究显示绿色 start 按钮提高点击率）、inverse（深底白按钮，对比 ≥4.5:1）；文案用 sentence case、描述动作（Continue / Save and continue / Pay）；主按钮左对齐；多按钮用 `govuk-button-group`；防双击用 `data-prevent-double-click`（仅 JS 开启时，服务端仍需处理）。
- **状态语法**：
  - hover：底色变深（默认按钮 `#0b5c3e`；secondary `#cecece`）；链接下划线由 1px 加粗为 `max(3px,.1875rem,.12em)` 且 `text-decoration-skip-ink: none`。
  - active：按钮 `top: 2px`（硬底影被"压平"）。
  - focus：链接/摘要/标签文字 = 黄底 + 黑字 + 4px 黑底条；输入类 = 3px 黄 outline + 内 2px 黑（边框视觉上变 4px）；radio/checkbox = 4px 边 + 4px 黄色光晕；按钮 = 黄底黑字 + `0 2px 0` 黑底影；error summary 容器本身 `outline: 3px solid #fd0`；**全部用 `:focus`（120 处），无 `:focus-visible`（0 处）**。
  - disabled：**不鼓励**——"Disabled buttons have poor contrast and can confuse some users, so avoid them if possible"；若用须同时 `disabled` + `aria-disabled="true"`，样式 `opacity: .5`。
- **表单与反馈**：Radios/Checkboxes 40×40px 输入框、整行 label 可点、conditionally reveal；Error summary（见 §8）；Error message 在问题与提示之后、输入框之上，19px 粗体红字，含视觉隐藏的 "Error:" 前缀，通过 `aria-describedby` 关联 hint + error，显示错误时**不清空已填内容**；Inset text = 10px 灰左边框的正文；Warning text = 35px 黑色圆形感叹号 + 粗体文本（**不上色**）；Details = 原生 `<details>`，仅藏"少数用户才需要"的内容；Tabs/Accordion 无 JS 时按顺序平铺（渐进增强）；Notification banner = 5px 全边框（brand 蓝或 success 绿），标题反白；Summary list = 行间 1px `#cecece` 底边，桌面端 key 列 30% 粗体、移动端堆叠；Tag = 粗体、`padding: 2px 8px 3px`、1px 圆角；Service navigation / Phase banner（alpha/beta）/ Back link / Skip link / Character count / Task list / Panel / Exit this page 各司其职。
- **错误状态组件组合**：Error summary（页顶，容器 5px 红边、padding 15→20px、标题 24px 粗体 "There is a problem"、`role="alert"` 嵌在内部元素、获得键盘焦点）+ 每个字段的 Error message + 字段红边同文复现。

## 7. 动效规律 ✅

- **实测**：6.6.0 编译 CSS 中 `transition` = **0**、`animation` = **0**、`@keyframes` = **0**、`cubic-bezier` = **0**、`prefers-reduced-motion` = **0**。全库唯一的"动"是状态瞬时切换：hover 变色/下划线加粗、active 下沉 2px、focus 换装；Details 用浏览器原生开合；Accordion/Tabs 由 JS 切 `hidden`，无滑动/淡入。
- **为什么**：① 渐进增强——无 JS、旧浏览器、打印都完整可用；② 低端设备与慢网优先，页面不做入场动画，首屏即终态；③ 认知可访问性——注意力缺陷、前庭敏感用户不被多余运动干扰；④ 无需 `prefers-reduced-motion` 分支，因为本来就没有可减之物。
- **对"减少动态效果"的启示**：GOV.UK 把"无动效"当默认而非降级；任何过渡都应视为增强，终态必须独立成立。

## 8. 信息密度与信息架构 ✅

- **Question pages**：每页先一题；每页必备 back link + 页面标题（`h1`，可为问句或陈述句）+ Continue 按钮（"Continue" 而非 "Next"，左对齐）；标题用 `label` 兼任可让读屏只播报一次；相关题经研究支持才合并，合并时用陈述句作标题；**不同页面不得复用同一标题**，用 caption（如 "About you"）给上下文；选项标 "(optional)"，**绝不用星号标必填**；hint 单句、无句号、不放链接。
- **进度指示**：默认不加，先改题目顺序/数量；不得一次列出全部问题或允许跳回前面；只有能可靠给出总数时才显示。
- **错误处理范式**：有验证错误就**总是**显示 error summary（哪怕只有 1 条）；置于 `<main>` 顶部、breadcrumbs/back link 之下、`<h1>` 之上；点加载即把焦点移到 summary；标题固定 "There is a problem"；每条错误是链接，指向对应字段（多字段指第一个；radio/checkbox 指第一个选项），文案与字段旁 Error message **逐字相同**；页面 `<title>` 前加 "Error: "；错误文案要求：复述题目用词（"How many hours…" → "Enter how many hours…"）、祈使句说明怎么改、plain English、不用 "please/sorry/valid/invalid/forgot"、不写 "An error occurred" 之类空话、不用幽默。
- **信息密度**：单列、2/3 栏宽、≤75 字符/行；大标题 + 大留白（区块 30–50px）；表格正文与正文同字号 19px；一屏内不塞多个主操作；信息靠标题层级与留白分隔，不靠卡片、底色块或装饰。

## 9. 可访问性 ✅

- **基准**：WCAG 2.2 AA（focus states 页明确对标 SC 1.4.11 Non-text contrast AA；色彩页对标 SC 1.4.3 AA）。官方声明 Design System "regularly tested against the most commonly used assistive technology and browser combinations"、"meets level AA of WCAG 2.2"（Service Manual），同时强调：**用了 DS 不等于服务自动可访问**，团队仍须手工按 WCAG 2.2 检查并做 AT 测试与残障用户研究。
- **焦点可见**：黄 `#ffdd00` 对深底高对比、粗黑边对浅底高对比，二者成对保证"任何底色上都有 ≥3:1 的指示"；黄单独对白仅约 1.3:1，所以黑底条不可省。官方称符合 WCAG 2.2 SC 1.4.11；DS 页面未提 2.4.11 Focus Appearance 或 2.4.13。
- **屏幕阅读器**：语义化原生 HTML 优先；error summary 的 `role="alert"` 从组件根移到内部元素（修复 JAWS 不读全文）、移除 `aria-labelledby`；error message 内置视觉隐藏 "Error:" 前缀；`aria-describedby` 串起 hint + error；`<title>` 加 "Error: " 前缀；skip link 首焦点可见；landmark 结构由 page template 提供。
- **键盘**：全部交互用原生控件（button/a/input/details/summary），无自造控件；`:focus` 样式全局统一；button group 中链接与按钮基线对齐；不使用 `:focus-visible` 区分，保证所有焦点可见。
- **用户研究**：2023 年 GDS 无障碍策略博客披露：4 年内做了 3 轮残障用户/AT 用户可访问性研究；测试分自动（流水线内，自评 "room for improvement"）、手动 + AT、可用性三类；问题优先级以"研究或证据"为准；自动工具只能发现约 30% 问题（📖 2017 GDS 研究口径，来自二手引述）。AT 矩阵参考：JAWS+Chrome/Edge、NVDA+Chrome/Firefox/Edge、VoiceOver+Safari、TalkBack+Chrome、放大镜、Dragon。
- **触控/尺寸**：checkbox/radio 40×40px；按钮 padding 8/10/7 + 19px 行高 → 约 38–44px 高；📖 未检索到 DS 明文的 44px 触控目标条款（WCAG 2.5.8 最低 24px 为 AA）。

## 10. 反模式 ✅

| GOV.UK 明确反对 | 原文/依据 |
| :--- | :--- |
| 禁用按钮 | "Disabled buttons have poor contrast and can confuse some users, so avoid them if possible" |
| 一页多个主按钮 / 过多 CTA | "Avoid using multiple default buttons on a single page"；"Pages with too many calls to action make it hard for users to know what to do next" |
| 装饰性图片 | "Avoid using images for unnecessary decoration. Only use images if there's a real user need"；"Do not use photography to represent abstract concepts"；"Avoid depicting people in illustrations" |
| 滥用图标 | "Avoid using icons in most cases"（仅高频熟练的 case working 系统例外）；"Do not use a single icon to represent more than one thing" |
| 图片里的文字 | "Generally, you should avoid using images that contain any sort of text" |
| 外链图标 | "Do not use an external link icon"，改为在链接文字中说明；新标签页须写 "opens in new tab" |
| placeholder 当标签/提示/示例 | "Do not use placeholder text in place of a label, or for hints or examples"（会消失、读屏可能漏读、可能对比不足） |
| 星号标必填 | "Never mark mandatory fields with asterisks"，用 "(optional)" |
| 错误文案里的 "please/sorry/valid/invalid/you forgot"、幽默、空话 | error message 页明列；"An error occurred"、"This field is required" 均禁用 |
| 出错清空表单 | "Do not clear any form fields when showing the Error message component" |
| 滑块题 | "Avoid using range slider questions"，若用须提供不依赖拖拽的替代（WCAG 2.5.1） |
| 细节藏多数人需要的内容 | Details："Do not use the details component to hide information that the majority of your users will need" |
| 靠红色单独传达危险 | Warning button："Do not only rely on the red colour of a warning button to communicate the serious nature of the action" |
| 花哨、装饰、新奇的交互/文案 | 贯穿全系统的保守取向（推断自原则与组件清单）📖 |

## 11. 工程代价 ✅

- **依赖**：npm `govuk-frontend@6.6.0` MIT，**零运行时依赖**；解包 6,002,841 B / 927 文件（含 Nunjucks 模板、文档、源码）。
- **产物**：`govuk-frontend.min.css` 136,345 B（gzip ≈ 16.0 KB）；`govuk-frontend.min.js` 46,777 B（gzip ≈ 11.4 KB）——无框架、原生 ES 模块、按组件初始化（`data-module`）。
- **技术栈**：SCSS（Dart Sass ≥ 1.79；6.2 起 `@use/@forward`，`@import` 已弃用；`govuk-font`、`govuk-spacing`、`govuk-responsive-margin` 等 mixin/function；`--govuk-*` 自定义属性）；Nunjucks 宏输出 HTML；JS 仅用于 Accordion、Tabs、Details 降级、字符计数、防双击、cookie banner、Exit this page 等。
- **渐进增强**：服务端渲染 HTML 是完整可用的；JS 失败时组件自然降级（如 Tabs 平铺、Accordion 全展开）；CSS 用 `@supports`、`@media (scripting)` 等门控。
- **可移植性**：极高——设计规则是纯文本（数字 + 用途映射），HTML/CSS 无框架绑定；社区已有 React/Vue 移植（📖 如 govuk-react，未核对）；样式刻度可直接映射到任何绘制引擎，包括 Canvas。

## 12. 审美取向

**一句话气质**：一张诚实的政府表单——白纸黑字、直角厚边、黄色焦点块，把复杂流程拆成一页一事，靠层级与留白而非装饰建立秩序。

**三个关键词**：直白（plainspoken）· 克制（restrained）· 高对比（high-contrast）

**一眼认出的形式特征**：
1. 纯白底 + 近黑 `#0b0c0c` 正文 + 蓝色下划线链接（visited 紫）+ 19px 基线字号与 GDS Transport/加粗标题。
2. 直角矩形按钮 + 2px 硬底影，按下下沉 2px；主按钮为绿色，次按钮浅灰。
3. 黄色 `#ffdd00` 焦点块 + 黑色粗底条/粗黑边——全系统唯一"高饱和瞬态"。
4. 粗侧边条语言：Error summary 5px 红框、Inset text 10px 灰左条、Notification banner 5px 蓝/绿框、Warning text 黑色圆形感叹号。
5. 无阴影、无渐变、无圆角卡片、几乎无图标（chevron、搜索、警告感叹号、start 箭头）；章节以 30–50px 留白 + 粗体 24/36/48px 标题分隔。

## 13. 事实与推断分界（速查）

- ✅ 已联网核对：v6.6.0 版本与日期、MIT、包体积、CSS/JS 字节数、`:root` 全部功能色、`_measurements.scss` 数值、spacing 0–9 表、type scale 表、断点、focus 规则、button/tag/error summary/inset text/warning text/details/radios/checkboxes 的 CSS 实测、37 个组件清单、11 条 Design Principles 及新增日期、question pages / error summary / error message / button / details / text input / images 页面规则、无暗色模式的原因（issue #5884/#7080 + roadmap）、可访问性策略博客与 Service Manual 口径。
- 📖 未联网核对（知识或二手）：GDS 归属部门变迁、GDS Transport 授权范围、content design 一词起源、govuk-react 等第三方移植、"2017 年自动工具约发现 30% 问题"的原始数字、WCAG 2.5.8 与 DS 触控尺寸的关系、v5 之前历史数值（v3/v4 的黄色 outline 焦点样式等）。

## 14. 对下滑快捷键设置页的可借鉴清单

| # | 借什么（GOV.UK 依据） | 怎么落到自绘设置页（Java / Canvas） | 风险 |
| :--- | :--- | :--- | :--- |
| 1 | **硬投影 + 按压下沉 + 黄底黑字焦点**的按钮状态语法：`0 2px 0` 实心底影、active 下移 2px、focus 换黄底黑字黑底影、默认/次/警示三档明确定义（§6） | `PillButton.onDraw` 用两层 `drawRoundRect`（主体 + 偏移 2dp 的实心底影，复用 Paint/RectF 零分配）；`drawableStateChanged()` 里按 `pressed` 下移 2dp 并收起底影，`focused` 切到焦点绘制分支；默认/次/警示/禁用对应主/次/异常按钮，每屏只留 1 个主按钮（如「重新查询」「复制诊断」二选一为主） | 与纸墨仪 20dp 圆角 + 1.5dp 柔投影语言冲突，须全页统一否则像拼贴；亮色下黄色对暖纸仅约 1.3:1，焦点必须成对画黑底条；120Hz 下若给下沉加动画会与"瞬时"取向矛盾，建议下沉本身瞬时、仅保留触感 |
| 2 | **双通道焦点环**：3px 黄 `#ffdd00` + 4px 黑底条（链接）/ 3px 黄 outline + 加粗黑边（输入），保证任何底色上 ≥3:1（§4、§9） | `Palette` 新增 `focus`（亮/暗均为 `#FFDD00`）与 `focusText`（`#0B0C0C`）；在 `CardLayout`/`ToggleRow`/`SegmentedRow`/`KeyboardCardView`/`ActionRow` 的 `onDraw` 开头判 `isFocused()`：先画圆角黄块或 3dp 黄描边，再在底部画 2–3dp 黑条；构造时 `setFocusable(true)`、`setDefaultFocusHighlightEnabled(false)`（API 26+）避免系统焦点框叠加；`PaletteTest` 增加 `focus`/`focusText` 对 bg、card、primary、primaryFg 的组合对比断言 | 焦点黄与赭石主色并置时观感冲突，必须限定只出现在焦点态、不做装饰；暗色主题下黄对 `#090C11` 足够，但黑底条在暗底上不可见，需改用"黄环包黑环"结构；TalkBack 线性导航每行都会获得焦点，全页同时出现黄块的概率高，会改变纸墨仪的暖调气质 |
| 3 | **错误摘要 → 字段的双处同文范式**：页顶摘要（5px 红框 + 固定标题 + 每条即链接）、字段旁同文错误、焦点自动移到摘要、读屏先播报（§6、§8） | 在状态卡与「偏好卡」之间预留错误摘要槽：当诊断/配置校验失败（如远程配置不可读、阈值越界）时绘制 5dp 红色左边框摘要块，标题用中性陈述（「需要处理 1 项」式，对应 "There is a problem"），每条以「做什么：…」开头；点按摘要项调用目标行 `requestFocus()` + `sendAccessibilityEvent(TYPE_VIEW_FOCUSED)` 并滚动到可见；同一错误文案写到该行 `stateDescription`；出现时用 `announceForAccessibility` 播报 | 设置页多为即时生效控件、没有"提交"时刻，常态显示摘要会变噪音——只在需要用户行动时出现；中英混排下标题/条目字符串长度差 30–50%，需按语言分别定行高与最大行数（`StaticLayout`）；红色 `#ca3535` 在暖纸底与暗墨底都需重新过 PaletteTest，不能直接借用 |
| 4 | **5 进制空间刻度 + 行高为 5 的倍数 + 每级字号绑定行高**：0/5/10/15/20/25/30/40/50/60，类型 16/20、19/25、24/30、36/40（§3、§5） | `Ui.java` 增 `space[0..9]` 刻度，取小屏列（0,5,10,15,15,15,20,25,30,40）作 411dp 静态值；新类型令牌写成 (sizeSp, lineHeightSp) 对：16/20（说明）、19/25（正文/行标题，中文放宽到 19/28）、24/30（卡片标题/摘要标题）、36/40（错误摘要大标题，可降到 27/30）；把现有 12–12.5sp 说明文字提到 14–16sp、11.5sp 分组标签提到 13–14sp 并保留 `+0.05–0.09em` 字距，靠近 GOV.UK 的 16/19 双基线 | 中文行高 19/25=1.32 偏紧，必须按语言分别定行高；5dp 刻度与现有 4dp/8dp 图标栅格、16dp 卡片内边距、20dp 圆角不整除，易出 1dp 半像素；sp 随系统字号缩放后行高须按字体度量推导（保留现有 `StaticLayout` 做法），否则 5 的倍数只在 1.0 缩放下成立 |
| 5 | **色板 / 功能色两层分离**：组件只读功能色，色板不得直接被引用；焦点黄仅用于焦点；成功/错误/visited 链接各有专门色（§4） | 明确 `Palette` 内的职责：功能层新增 `link`、`linkVisited`、`focus`、`focusText`、`hover`、`inputBorder`；`PillButton`/`ActionRow`/外链行只读功能层；链接行（GitHub 仓库、检查更新）用下划线 + visited 态，外链在文字里写明「在新窗口打开」而非外链图标；`PaletteTest` 从「9 组对比」升级为「功能色 × 允许底色」矩阵 | GOV.UK 是单浅色主题，色值不能照搬：其 `link #1a65a6` 对暗墨 `#090C11` 对比不足，暗色需换亮蓝（可用其 blue tint-50 `#8eb8dc`）；双主题让功能色矩阵膨胀到 16+ 组，测试与调色维护成本翻倍；visited 紫会打破纸墨仪"唯一强调色赭石"的克制 |
| 6 | **零动效默认 + 终态先成立**：所有状态瞬时切换、无 transition/animation/keyframes；hover/active/focus 全为即时换装（§7） | 把现有动效分两类：信息性（键位下滑演示 520ms 首次、诊断展开 260ms 揭示新内容）保留；装饰性（开关 240ms、分段滑块 240ms、提示条进出 240ms、状态点 2.2s 呼吸环）改为"瞬时切换 + 终态即模型"：任何动画启动前先把终值写入 model 并 `invalidate()`，`onDraw` 永远能只画终态；`areAnimatorsEnabled()` 之外再读 `Settings.Global.ANIMATOR_DURATION_SCALE == 0` 作为第二重降级；呼吸环在 reduced-motion 下改为静态实心点 | 纸墨仪的"温度"和高级感相当程度来自缓动曲线与呼吸环，全砍会变成冷冰冰的表格；提示条 3.2 秒停留时间原本依赖进出动画时长，取消动画后需重算；键位演示与诊断展开如果也瞬时，首次可理解性会下降 |
| 7 | **details 折叠纪律 + 一页一事的分层**：只折叠"少数用户才需要"的内容，多数人需要的常显；高频回访工具可例外（§2、§8、§10） | 用同一把尺子审现有 8 个分区：状态/键位/4 行偏好 = 多数人每次都要（常显）；诊断 8 行明细、帮助面板正文、外链 = 少数人按需（折叠，现有诊断卡"结论常显 + 明细展开"已符合）；进一步把 4 行偏好按使用频率重排，把「外观」「详细日志」这类低频项排后但不折叠；错误摘要每屏最多列 1–3 条并按影响排序 | GOV.UK 的 one-thing-per-page 面向一次性、低置信度的公众表单，设置页是高频回访工具，照搬分页/拆屏会适得其反（GOV.UK 自己也要求"经研究支持才合并或拆分"）；被折叠内容对 TalkBack 用户的可发现性依赖 `stateDescription`（如「已折叠，双击展开」），漏写等于隐藏 |
| 8 | **不靠颜色单独传达 + 图标节制 + 无装饰图**：Warning text 用黑色圆形感叹号 + 粗体文本；"Avoid using icons in most cases"、"一个图标只表一件事"、无装饰图片（§6、§10） | 状态点始终与文字标签同现（现有「运行中」已满足），异常时状态卡写「下一步做什么」而非只变色；26 键键位图的 5 个动作图标保留（属"高频熟练界面"例外），但严格一键一图标、不复用，未映射键不画图标只写「未映射」；删去任何纯装饰元素（品牌标保留为唯一品牌锚点） | 去装饰后纸墨仪的品牌辨识度被削弱，需要靠排版与焦点语法重建识别度；键位图减图标会降低 26 键小键盘的扫读速度，动作图标属于功能必需不能省 |

## 15. 参考来源

- 官方文档：design-system.service.gov.uk `/styles/spacing/`、`/styles/colour/`、`/styles/type-scale/`、`/styles/layout/`、`/styles/images/`、`/styles/links/`、`/get-started/focus-states/`、`/components/`（及 button、error-summary、error-message、details、text-input）、`/patterns/question-pages/`、`/accessibility/`
- 设计原则：https://www.gov.uk/guidance/government-design-principles（11 条，2025-04-02 更新）
- 源码与产物：`alphagov/govuk-frontend` v6.6.0 — `dist/govuk/govuk-frontend.min.css`（136,345 B）、`govuk-frontend.min.js`（46,777 B）、`src/govuk/settings/_measurements.scss`；npm registry `govuk-frontend`（latest 6.6.0，2026-10-15；6.0.0，2026-02-09；5.0.0，2023-12-08；`latest-v5` 5.14.0）
- 讨论与背景：GitHub `alphagov/govuk-design-system` issue #5884（Dark Mode）、`alphagov/govuk-frontend` issue #7080（functional colours）、Design System Roadmap；accessibility.blog.gov.uk《A new accessibility strategy for the GOV.UK Design System》（2023-01-06）；GDS design notes《One thing per page》（2015-07-03）；Service Manual《Structuring forms》
