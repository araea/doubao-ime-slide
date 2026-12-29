# Semi Design 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Semi Design（组件库 `@douyinfe/semi-ui` / `semi-foundation` / `semi-icons` / `semi-illustrations` / `semi-theme-default`） |
| 维护方 | 抖音前端团队 + MED 产品设计团队（字节跳动；官网首页写「抖音前端与 UED 团队」） |
| 官方地址 | https://semi.design ・ https://github.com/DouyinFE/semi-design ・ DSM https://semi.design/dsm ・ 设计语言手册 https://semi.design/design/zh-CN/handbook/intro |
| 研究日期 | 2026-12-28 |
| 版本基线 | v2.106.0（npm 与 GitHub Release 均为 2026-12-22）；2.x 共 287 个版本，首个 2.0.0 发布于 2021-10-25 |
| 许可 | MIT |
| 证据等级 | A（官方文档原文 + v2.106.0 npm 产物 semi.css / semi-theme-default / semi-foundation SCSS 直读；对比度为本地 WCAG 公式计算）。标注约定：【事实】直读官方文档或产物；【计算】本地算得；B=第三方转述；【推断】研究者判断 |

> 题面纠偏（【事实】）：官方口径是「80+ 标准组件」，总览页实列 84 条（含 VChart、ConfigProvider、LocaleProvider），不是 60+；色板是 16 个色相 × 0–9 共 160 色（另有 black/white 常量与 AI 系列），不止 blue…purple；没有「Foundation 图标」族——Foundation 是 F/A 架构的逻辑层，图标分面性（filled）/线性（Stroked）/AI 三套，另有彩色 `@douyinfe/semi-icons-lab`（v2.48 起）与 `@douyinfe/semi-illustrations` 插画；动效 token 名不是 fast/base/slow，出厂值全部是 0ms（见 §7）。

## 1. 身份与定位

- 【事实】Semi Design 是「由抖音前端团队，MED 产品设计团队设计、开发并维护的设计系统」，定位中后台「现代应用 UI 解决方案」，从字节各业务线复杂场景提炼，支撑近千平台产品、内外部 10 万+ 用户；名字取「一半」，意为业务逻辑之外的前端界面那一半。
- 【事实】衍生：组件、页面模板与 Design Token 通过 DSM 主题商店输出（抖音创作服务、剪映、飞书 Universe Design、火山引擎等官方主题）；D2C（Figma → React JSX + CSS）已覆盖 80% 基础组件，官网首页标称「3-5s 一键点击」；OpenApi / NodeSdk 仅字节内部可用，社区只有 Figma 插件。
- 【事实】活跃度（2026-12-28 抓取）：GitHub 10.9k star、898 fork、5,514 commits，main 最近提交与 release 都在 2026-12-22；npm `@douyinfe/semi-ui` 周下载 48,032（2026-12-21～27）；迭代节奏约每月 1 个 minor（v2.102 七月 → v2.106 十二月）。
- 【事实】技术底座：React 16–19（peerDependencies），v2.0 起 TypeScript 重写；样式为 SCSS 编译产物 + 运行时 CSS 变量；兼容性只要求现代浏览器（依赖 CSS variable，不支持 IE11）。
- 【推断】Semi 是「中后台组件库 + 可运营的主题平台」双轮：开源库负责默认基础，DSM/主题商店负责品牌差异化，D2C 负责设计研发闭环——三者共同构成它的护城河，单体代码本身并不难替代。

## 2. 设计哲学与核心理念

| 来源 | 原文 | 解读 |
| :--- | :--- | :--- |
| 设计语言手册 | **内容优先** | 信息是核心，减少不必要的元素与视觉「噪声」；「简单并不等于元素越少越好」，而是不堆干扰项 |
| 设计语言手册 | **统一连贯** | 界面层：颜色、字体、圆角、阴影、布局一致；同类功能交互形式统一；术语层：设计/产品/开发/用户说同一套话 |
| 设计语言手册 | **简单和整洁** | 低认知成本、干净优雅，帮用户进入「心流」；简单不排斥灵活，以「能完成任务」为前提 |
| Introduction | **不变与多变** | 「坚守优质且稳定的默认基础（不变），并在需要时充分开放自定义的灵活度（多变）」——不固化统一规范，而是在默认之上模块化解耦 |
| Introduction | **简洁轻量、现代化** | 官方对风格的自我描述 |
| 官网/D2C | **Design to Code** | 用 Code2Design + Design2Code 双向链路、DSM 设计变量双向同步，消掉「设计稿 → 代码」还原损耗 |

- 【事实】「中性、克制、高效」并非官方原词（在官方介绍、设计语言手册中均未检索到这组词）；官方原词是手册三条 + Introduction 的「不变与多变」「简洁轻量、现代化」；「高效」只出现在降低搭建成本、释放生产力的愿景表述里。
- 【事实】A11y 姿态坦诚：官方称已从语义化标签、色盘算法对比度、文本感知性实现无障碍，但「尚未在所有组件上提供完备键盘与焦点无障碍功能」（A11y Issue #205）。
- 【推断】其理念可归纳为：**可替换的默认值 > 强制的规范**。这套「默认克制、允许品牌覆盖」的思路，对自绘设置页的启示是令牌分层与可测试的默认，而不是照搬视觉。

## 3. 度量体系

- 【事实】下表除圆角与阴影是运行时 `--semi-*` CSS 变量外，高度、描边、图标尺寸、间距、栅格、z-index（以及 §5 的字号/字体/字重）都是 **SCSS 编译期变量**（`semi-theme-default/scss/variables.scss`），不产出 `--semi-*` 运行时 CSS 变量；运行时可变的只有颜色、圆角、阴影、transition/transform。

| 类别 | 令牌（SCSS 名 → 值） | 备注 |
| :--- | :--- | :--- |
| 控件高度 height | `height-control-small` 24px / `default` 32px / `large` 40px | 按钮、输入框同阶梯：`.semi-button-size-small` 24、默认 32、`-large` 40 |
| 描边 border | `border-thickness` 0 / `control` 1px / `control-focus` 1px | 按钮默认无边框（light/solid），outline 模式 1px |
| 图标尺寸 | 8 / 12 / 16 / 20 / 24（`extra-small`→`extra-large`，`Icon` 的 `default`=16），另有 `inherit` | |
| 间距 spacing | `none` 0、`super-tight` 2、`extra-tight` 4、`tight` 8、`base-tight` 12、`base` 16、`base-loose` 20、`loose` 24、`extra-loose` 32、`super-loose` 40 | 2 起步、4/8 为主步进的紧凑刻度 |
| 圆角 borderRadius | `extra-small` 3px、`small` 3px、`medium` 6px、`large` 12px、`circle` 50%、`full` 9999px | 语义：small=Button/Tag/Tabs，medium=Dropdown/ScrollList/Transfer，large=Modal，full=胶囊 |
| 阴影 shadow | `--semi-shadow-elevated`：亮 `0 0 1px rgba(0,0,0,.3), 0 4px 14px rgba(0,0,0,.1)`；暗 `inset 0 0 0 1px rgba(255,255,255,.1), 0 4px 14px rgba(0,0,0,.25)`；`--semi-color-shadow: rgba(0,0,0,.04)` 用于 Table 等拟边阴影 | 全库仅 1 个 elevation 级，12 处选择器引用 |
| 栅格 Grid | 24 列 + Row/Col，gutter 推荐 `(16+8n)px`；响应档 `xs <576`、`sm ≥575/576`、`md ≥768`、`lg ≥992`、`xl ≥1200`、`xxl ≥1600` | 照搬 Bootstrap 六档命名 |
| z-index | portal 1、affix/backtop/badge 10、table-fixed 101、modal/mask 1000、toast/notification 1010、popover 1030、dropdown 1050、tooltip 1060、image preview 1070、拖拽 2000 | 5 段清晰阶梯 |

- 【推断】它的度量基调是「4/8 为骨、2 为肉」：控件 8 的倍数（24/32/40），间距主序列 8/16/24/32/40，中间插 2/4/12/20 做微调；圆角只有 3/6/12 三档，所以视觉上「几乎方的、但不到直角」。

## 4. 色彩与表面

**基础色盘（【事实】，`--semi-{hue}-{0..9}` 存为 `R,G,B` 三元组，消费时 `rgba(var(--semi-blue-5), 1)`）**

- 16 个色相：red、pink、purple、violet、indigo、blue、light-blue、cyan、teal、green、light-green、lime、yellow、amber、orange、grey，各 0–9 共 160 色；另有 `ai-purple` 0–9 与 `ai-general` 0–9 渐变（4 个色标 `linear-gradient(278deg, …)`，**不能**作 `background-color`，只能作 `background-image/background`）。`black`/`white` 为常量（不随主题切换的 static 色）。
- 基准色值：blue-0 `#EAF5FF`、blue-1 `#CBE7FE`、blue-2 `#98CDFD`、blue-3 `#65B2FC`、blue-4 `#3295FB`、**blue-5 `#0064FA`（0,100,250，默认主色）**、blue-6 `#0062D6`、blue-7 `#004FB3`、blue-8 `#003D8F`、blue-9 `#002C6B`；grey-0 `#F9F9F9`、grey-1 `#E6E8EA`、grey-5 `#6B7075`、grey-8 `#2E3238`、grey-9 `#1C1F23`；green-5 `rgb(59,179,70)`、orange-5 `rgb(252,136,0)`、red-5 `rgb(249,57,32)`、light-blue-5 `rgb(0,149,238)`、cyan-5 `rgb(5,164,182)`、purple-5 `rgb(158,40,179)`、pink-5 `rgb(233,30,99)`、ai-purple-5 `rgb(166,71,255)`。

**语义 token（【事实】，`--semi-color-*`，`semi.css` 中 113 个去重名）**

| 族 | 亮色取值（组件） | 说明 |
| :--- | :--- | :--- |
| primary | blue-5；hover blue-6；active blue-7；disabled blue-2；`light-default/hover/active` = blue-0 / blue-1 / blue-2 | 默认主色 `#0064FA` |
| secondary | light-blue-5（hover 6 / active 7 / light 0,1,2） | 次于 primary 的强调 |
| tertiary | grey-5（hover grey-6 / active grey-7 / light grey-0,1,2） | 非强调中性操作，可多次用 |
| info / success / warning / danger | blue-5 / green-5 / orange-5 / red-5；各有 `-hover`(6)、`-active`(7)、`-disabled`(2)、`-light-default/hover/active`(0/1/2) | 警告色不是黄而是橙，危险色是偏橙的红 |
| text-0..3 | grey-9 @ 100% / 80% / 62% / 35% | 四级文字与图标层级 |
| bg-0..4 | 亮色 5 级全部 `white` | 亮色层级靠描边/阴影，不靠底色 |
| border / fill-0..2 | border `grey-9 @ .08`；fill-0/1/2 = `grey-8 @ .05/.09/.13` | fill 是「背景不固定」时的替代填充（表单控件） |
| link / focus-border | blue-5（hover 6 / active 7 / visited 5）；`color-focus-border` = blue-5 | |
| disabled | text `grey-9 @ .35`、border `grey-1`、bg `grey-1`、fill `grey-8 @ .04` | 禁用四件套 |
| 其他 | `overlay-bg rgba(22,22,26,.6)`；`nav-bg` 白；`highlight-bg` yellow-4；`data-0..19` 20 色图表色（亮暗各一套）；`default*` 三个 token 官方注释「不建议使用」 | |

**暗色（【事实】，选择器 `body[theme-mode="dark"], body .semi-always-dark, :host([theme-mode="dark"]), :host .semi-always-dark`；亮色同时有 `body[theme-mode="dark"] .semi-always-light` 反选）**

- 机制是**整套色盘重映射**，不是逐组件改色：16 色相 × 0–9 全部在 dark 块重定义（例：blue-5 → `rgb(84,169,255)`；grey-0 → `rgb(28,31,35)`，grey-9 → `rgb(249,249,249)`，灰阶反转）。语义映射仍写「blue-5」，解析出的颜色不同；`light-*` 在暗色改为 `base @ .2/.3/.4`，`fill` 改为 `white @ .12/.16/.20`，`border` `white @ .08`，`text-2` 透明度从 .62 调 .60。
- 暗色表面：bg-0 `rgb(22,22,26)`（`#16161A`）、bg-1 `rgb(35,36,41)`（`#232429`）、bg-2 `rgb(53,54,60)`（`#35363C`）、bg-3 `rgb(67,68,74)`（`#43444A`）、bg-4 `rgb(79,81,89)`（`#4F5159`）；`--semi-color-white` 改为 `rgb(228,231,245)`；`nav-bg` = bg-1。局部暗/亮用 `.semi-always-dark` / `.semi-always-light` 类（弹层需 `getPopupContainer` 才生效）。
- 切换方式：给 `body` 设/删 `theme-mode="dark"` 属性；系统跟随用 `prefers-color-scheme` 监听。

**对比度核算（【计算】，sRGB 相对亮度，WCAG 2.x；用于 §9 与反例）**

| 组合（亮色） | 对比度 | 组合（暗色） | 对比度 |
| :--- | :---: | :--- | :---: |
| text-0 / bg-0 | 16.54 | text-0 / bg-0 | 17.14 |
| text-1 / bg-0 | 8.65 | text-1 / bg-0 | 11.20 |
| text-2 / bg-0 | 4.68 | text-2 / bg-0（/ bg-1） | 6.76（6.20） |
| text-3 / bg-0 | 2.16 | text-3 / bg-0 | 3.13 |
| white / blue-5（主按钮） | 5.00 | white / blue-5 | 2.47（若用 `--semi-color-white` 仅 2.01） |
| primary blue-5 / white | 5.00 | blue-5 / bg-0 | 7.30 |
| focus outline（primary-light-active=blue-2）/ white | **1.68** | border（white@8%）/ bg-1 | 1.28 |
| success / warning / danger 文字 on white | 2.72 / 2.42 / 3.73 | green-5 / orange-5 / red-5 on bg-0 | 8.05 / 9.78 / 6.61 |
| border（grey-9@8%）/ white | 1.17 | bg-1 / bg-0；bg-2 / bg-0 | 1.17；1.50 |

- 【推断】结论：Semi 的**正文与主色单色**达标，但（a）亮色下 success/warning/danger 当文字色都 < 4.5；（b）focus 环用 `primary-light-active`，对白底仅 1.68:1，WCAG 2.2 焦点外观不足；（c）暗色 solid 主按钮白字对 dark blue-5 仅 2.47:1——这三条是「不能照抄」的红线，借鉴时必须自行重新配对。

## 5. 排版体系

- 【事实】字体栈：`"Inter", -apple-system, BlinkMacSystemFont, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Segoe UI", "Helvetica Neue", Helvetica, Arial, sans-serif`；`-webkit-font-smoothing: antialiased`。Inter 默认**不打包**，官方要求业务自行 `@font-face`（避免首屏体积）。
- 【事实】字号↔行高是**成对绑定**（`semi-theme-default/scss/_font.scss` 的 mixin），字重仅三档：`light 200` / `regular 400` / `bold 600`（`Title` 组件另可选 light/regular/medium/semibold/bold，v2.34 起）。
- 【事实】全局 token 未覆盖 `line-height`、`letter-spacing`、`media query`（官方「尚未支持的变量」明确列出）。

| 层级 | 字号 / 行高 | 说明 |
| :--- | :--- | :--- |
| small | 12 / 16 | 辅助文本、说明 |
| regular | 14 / 20 | 正文与控件（Button、输入框、表格主体） |
| h6 | 16 / 22 | 六级标题，最小标题 |
| h5 | 18 / 24 | |
| h4 | 20 / 28 | |
| h3 | 24 / 32 | |
| h2 | 28 / 40 | |
| h1 | 32 / 44 | 页面级大标题 |

- 【事实】组件语法：`Typography.Title` 的 `heading` 1–6 对应 `h1`–`h6`；`Text` 有 `small`(12)/`normal`(14)/`inherit`；`Paragraph` 另有 `spacing="extended"`；`Numeral` 做数字/百分比/字节格式化；`ellipsis` 中间截断、可展开、可复制需 JS 截断，官方建议少用（多次 reflow）。
- 【推断】Semi 的排版「没有字距 token、没有 500 字重」使它偏 Web 中后台而非编辑型：层级靠**字号跃迁 + 600 字重**，不靠字距；中文用 PingFang SC 兜底，所以行高比 1.5 略紧（14/20=1.43，16/22=1.375）。

## 6. 组件语法

- 【事实】总览页 84 条、官方 brief 写「80+ 标准组件」，分 8 组：基础 7（Divider、Grid、Icon、Layout、Space、Typography、FloatButton）；AI 6（AIIcon、AIButton、AITag、AIFloatButton、AIChatInput、AIChatDialogue）；Plus 9（CodeHighlight、Markdown、Lottie、Chat、HotKeys、DragMove、JsonViewer、AudioPlayer、VideoPlayer）；输入 19（AutoComplete、Cascader、Button、Checkbox、DatePicker、Form、Input、InputNumber、PinCode、Radio、Rating、Select、Slider、Switch、TagInput、TimePicker、Transfer、TreeSelect、Upload）；导航 8（Anchor、BackTop、Breadcrumb、Navigation、Pagination、Steps、Tabs、Tree）；展示 25（Avatar、Badge、Calendar、Card、Carousel、Collapse、Collapsible、Descriptions、Dropdown、Empty、Highlight、Image、Cropper、List、Modal、OverflowList、Popover、ScrollList、SideSheet、Table、Tag、Timeline、Tooltip、UserGuide、VChart）；反馈 8（Banner、Notification、Feedback、Popconfirm、Progress、Skeleton、Spin、Toast）；其他 2（ConfigProvider、LocaleProvider）。
- 【事实】**Button** 是最完整的语法样本：`type` ∈ primary（默认）/ secondary / tertiary / warning / danger；`theme` ∈ light（默认，底色 `fill-0` + 语义文字色）/ solid（语义底色 + 白字）/ borderless（无底）/ outline（透明底 + `color-border` 边）；`size` ∈ small 24 / default 32 / large 40；圆角 `border-radius-small` 3px，左右内边距 12（large 16），字 14/20/600；状态 = default / hover / active / disabled / loading；另有 `block`、`icon`、ButtonGroup、SplitButtonGroup、AI 彩色按钮（`--semi-color-ai-general` 渐变）。
- 【事实】**Switch**：40×24（small 26×16，large 54×32），滑块 18dp，`checked` 底色是 `--semi-color-success`（绿）而非 primary；滑块 `translateX(2px→18px)`、按压缩放 `width 18→24px`，`transition: transform 200ms ease-in-out, width 200ms ease-in-out`；禁用态为透明底 + border；原生控件 `role="switch"` + `aria-checked`。
- 【事实】**Form**：布局 `vertical`（默认，文档明言「Semi Design 更推荐表单采用垂直布局」）或 `horizontal`；`labelPosition` ∈ `top` / `left`，`labelAlign`、`labelWidth` 可配；校验用 `async-validator`。
- 【事实】**图标**：`@douyinfe/semi-icons` v2.106.0 共 527 个图标组件（面性 283 个含 AI 多阶、线性 `*Stroked` 197 个、AI 单色 25 个；口径为 JS 产物计数），尺寸 8/12/16/20/24 + `inherit`，默认不着色、随 `currentColor`；官方说明仅单色 AI 图标可随 `color` 改色，双色/多色（Level2/Level3）不可；`@douyinfe/semi-icons-lab` 彩色图标需单独安装。
- 【事实】其它可见状态约定：`disabled` 四件套（text/border/bg/fill）；`loading` 用 `Spin`；`Empty` 配 `semi-illustrations`（18 组、亮/暗成对共 36 个插画）；浮层统一用 `--semi-shadow-elevated`；组件焦点统一 `outline: 2px solid var(--semi-color-primary-light-active)`（Switch 为 `.semi-switch-focus` 同一颜色）。

## 7. 动效规律

- 【事实】全局动效 token（`semi-theme-default/scss/animation.scss`）：`--semi-transition_duration-{slowest,slower,slow,normal,fast,faster,fastest,none}`、`--semi-transition_function-{linear,ease,easeIn,easeOut,easeInOut,easeInIOut}`（注意官方拼写就是 `easeInIOut`）、`--semi-transition_delay-*`、`--semi-transform_scale-{none,small,medium,large}`、`--semi-transform_rotate-*`。
- 【事实】**出厂默认所有 duration 都是 0ms**；同一文件被注释掉的「has animation」预设值为 slowest/slower/slow/normal 500ms、fast 200ms、faster 100ms、fastest 50ms，scale 1.04/1.08/1.12。即全局默认「不动」，动效由各组件在自己的 `animation.scss` 里写死。
- 【事实】逐组件实测（`semi-foundation/*/animation.scss` 与 `semi.min.css` 的 58 个 `@keyframes`）：

| 组件 | 时长 | 曲线 |
| :--- | :--- | :--- |
| Tooltip / Popover | 100ms in/out | `cubic-bezier(0.215, 0.61, 0.355, 1)`（easeOutCubic） |
| Modal | 120ms；遮罩 90ms | 同上 |
| SideSheet / Sidebar | 180ms（遮罩与面板同） | `cubic-bezier(0.25, 0.46, 0.45, 0.94)`（easeOutQuad） |
| Switch 背景/滑块、Tabs 面板 | 200ms | `ease-in-out`（token 写 `easeIn`） |
| Toast / Notification | 300ms | Notification 用 `cubic-bezier(0.62, 0.63, 0, 1.13)`（回弹） |
| Button 颜色过渡 | 0ms（`duration-none`） | `ease-in` |

- 【事实】`semi.min.css` 中 `prefers-reduced-motion` 出现 **0 次**——Semi 没有减少动态效果的样式降级。
- 【推断】可提炼的规律：**出现/消失 100–300ms、层级越重越长**（内联提示 100 < 弹窗 120 < 侧板 180 < 通知 300）；主曲线是 easeOutCubic，侧板类大位移用 easeOutQuad 保证尾段稳；按钮等高频状态切换干脆 0ms。这是一套「默认无动效、按需给 100–300ms」的克制模型，与我们 2.0 的 140–520ms 相比整体更快。

## 8. 信息密度与信息架构

- 【事实】紧凑度：控件默认高 32（24/32/40 三档），按钮左右 12（large 16）；间距刻度中 8/12/16/20/24 承担组件间与容器内边距；中后台页面 = Layout（Header/Sider/Content）+ 24 栅格 + Card/Form 分组。
- 【事实】表面层级：亮色 bg-0..4 全是白，靠 `color-border`（grey-9@8%）与唯一 `--semi-shadow-elevated` 区分；暗色改用 bg-0→4 由 `#16161A` 递亮到 `#4F5159` 区分前后。浮层层级 z-index：Modal 1000 < Toast/Notification 1010 < Popover 1030 < Dropdown 1050 < Tooltip 1060。
- 【事实】「设置」不是独立组件，而是 `Form(vertical)` + `Switch` / `Radio` / `Select` / `InputNumber` + `Button` 的组合；设置分组用 `Card` / `Descriptions`；抽屉式设置用 `SideSheet`（180ms、遮罩 `rgba(22,22,26,.6)`）。
- 【推断】Semi 的「信息密度」是**中等偏紧**的桌面中后台密度（32dp 控件 + 14sp 字 + 8/16 间距），比消费型/编辑型产品紧凑，但仍是点按友好的桌面尺度；其结构原则（页面底 bg-0 / 卡片 bg-1 / 浮层 bg-2 / 提示 bg-3 + 单一阴影级）可直接映射到自绘设置页的「页面底 / 卡片 / 面板 / 提示条」四层。

## 9. 可访问性

- 【事实】有专用 A11y 主题 `@semi-bot/semi-theme-a11y`：提高基础色盘各色对比度并加大 font-size token。这只是**主题级替换**，默认主题并不保证全部达标。
- 【事实】文档给出的阈值：文本 ≥ 4.5:1（≥18px 可 3:1），禁用文本豁免；组件 active/hover/focus 与相邻色 ≥ 3:1；描边组件只需描边对底色 ≥ 3:1；不得以颜色作为唯一信息通道；`Button` 图标按钮必须有 `aria-label`、`aria-disabled` 与 disabled 同步；`Switch` 用 `role="switch"` + `aria-checked`，Space 切换；键盘：Tab/Shift+Tab 顺序可预期、方向键在单选组/菜单内移动、Enter 激活、Esc 关弹层；焦点三原则：初始焦点、导航可逆、关闭后焦点返回触发点。
- 【事实】组件级焦点样式：2px 实线 outline（`primary-light-active`，危险/警告按钮用各自 `-light-active`）；输入类另有 `color-focus-border` = blue-5。
- 【计算/推断】缺口（见 §4 表）：亮色 focus outline 对白底 1.68:1，不满足 WCAG 2.2 SC 1.4.11/2.4.13 对焦点外观 3:1 的预期；暗色 primary 实底按钮白字 2.47:1 不满足 1.4.3；亮色 success/warning/danger 当文字色不达标（只适合做圆点/描边等非文本）。另外 `text-3` 亮色 2.16:1 只可用于占位/禁用类场景。Semi 的 A11y 说明里「已从色盘算法保证对比度」与实测存在落差，引用时应以实测为准。

## 10. 反模式

- 【事实】文案：按钮必须以强动词开头，用「{动词}+{名词}」（Apply permission 而非 Apply），Sentence case；链接禁止「Click here / Here」，禁止整句做链接，链接文本不带冠词；Switch 标签首字母大写、无标点、直说开关什么。
- 【事实】官方标注的「不建议 / 不支持」：`--semi-color-default*` 三个 token「不建议使用」；AI general 渐变不能作 `background-color`；JS 截断（中间省略/可展开/复制）会造成多次 reflow，避免大量使用；不要直接改 npm 主题包，应走 DSM/本地 SCSS/插件变量三层覆盖；不建议直接引 UMD 全量包（无法 tree-shaking）；`Inter` 因体积大默认不加载。
- 【事实/推断】工程与可访问性上的「反面教材」（由上面实测得出）：暗色主按钮不重算前景色导致 2.47:1；focus 环使用 200 级别浅色导致 1.68:1；全局 motion token 默认 0 会让「以为改 token 就能统一动效」的团队踩空（真正生效的是组件级 SCSS）；缺少 `prefers-reduced-motion`；运行时 CSS 变量只覆盖颜色/圆角/阴影/动效，改间距、高度、字号必须重编译 SCSS。
- 【推断】审美上的风险面：默认蓝 `#0064FA` 饱和度高，配 3px 小圆角与全白表面在「高信息密度」下容易显得平庸、像后台模板；不加品牌干预时辨识度主要靠蓝色 + 3px 圆角 + 32px 高度，这三者都不独特。

## 11. 工程代价

| 项 | 数据（【事实】，v2.106.0） |
| :--- | :--- |
| npm 包体积（unpacked） | `semi-ui` 61.8 MB / 2,378 文件；`semi-foundation` 10.1 MB / 2,430 文件；`semi-icons` 5.6 MB / 3,210 文件（527 图标 × js/d.ts/svg）；`semi-illustrations` 1.77 MB / 113 文件；`semi-theme-default` 56 KB / 10 文件 |
| 样式产物 | `dist/css/semi.css` 778 KB，`semi.min.css` 686 KB（gzip 77.2 KB） |
| 运行时依赖 | 36 个直接依赖：@tiptap/* 13 个 + prosemirror-state（富文本）、dnd-kit ×3、@douyinfe/semi-* 5 个、lodash、date-fns(+tz)、react-window、react-resizable、async-validator、classnames、prop-types、fast-copy、jsonc-parser、scroll-into-view-if-needed 等；peer 仅 react/react-dom ≥16 |
| 主题定制 | 优先级从低到高：DSM 生成的 npm 主题包 → 项目内本地 SCSS → 构建插件变量键值对；必须用 `@douyinfe/semi-webpack-plugin` / `semi-vite-plugin` 在编译期注入 SCSS 变量；运行时换肤仅限颜色/圆角/阴影/transition（`--semi-*`），且靠 `body[theme-mode]` 切换 |
| 框架 | F/A 分层（Foundation 框架无关 JS + Adapter 碰 DOM），官方只交付 React Adapter；Vue/Angular/Svelte/WebComponent 仅「可复用 Foundation」，无官方成品 |
| Token 数量 | 官网称 3000+ Design Token（含组件级 SCSS 变量）；`semi.css` 中实际去重 `--semi-*` 运行时变量 382 个，其中颜色 113 个去重名 |

- 【推断】可移植性结论：**颜色与暗色切换模型**（色盘 RGB 三元组 + 语义别名 + `[theme-mode=dark]` 整盘重映射）几乎零成本可搬到 Java 常量表；**间距/高度/字号/组件级动效**是编译期 SCSS 变量，跨语言移植时必须自己补一套运行时令牌表；组件 JS/CSS 本体对纯 Canvas/Java 环境没有复用价值，只能借语法与数值。

## 12. 审美取向

- 【推断】**一句话气质**：克制的现代中后台工具感——全白/浅灰底、单一高饱和蓝、3px 小圆角、几乎无阴影的扁平表面、紧凑的 32px 控件，精致但刻意不出挑。
- 【推断】**三个关键词**：克制（restrained）、扁平轻量（flat & lightweight）、系统化（DSM-driven systematic）。
- 【推断】**一眼认出的形式特征**：默认主色 `#0064FA` 的 solid 主按钮（白字 14/20 600、3px 圆角、32 高）；1px 发丝边 grey-9@8%；亮色下五级背景全白、只靠单一 `--semi-shadow-elevated` 托起浮层；线性 16px 图标 + 中文 14/20 正文；AI 场景的紫粉蓝 278° 渐变（`ai-general`）是整套系统里唯一「炫技」的例外。

## 13. 事实、计算与推断的分界

- 本文无 C 级（未联网）内容；所有官方原文出自 semi.design / GitHub raw 文档（v2.106.0 包内 `content/`），所有数值出自 npm 包 `@douyinfe/semi-ui@2.106.0` 的 `dist/css/semi.css`、`semi-theme-default@2.106.0/scss/*`、`semi-foundation@2.106.0/*/animation.scss` 与 npm registry / GitHub 页面抓取（2026-12-28）。
- 唯一接触到的 B 级转述是「2021 年 9 月开源」（搜索摘要中的媒体标题），未进入正文结论；正文的起始日期以 npm 首个 2.0.0 的 2021-10-25 为准（A）。
- 全部对比度数字为【计算】；对 Semi 可访问性缺口、审美评价、对下滑快捷键的迁移建议均为【推断】，非 Semi 官方结论。

## 14. 对下滑快捷键设置页的可借鉴清单

> 以下均为【推断/建议】，对照 `docs/design.md` 2.0「纸墨仪」现状（暖纸 `#F6F3EC` / 墨 / 赭石、OKLCH、Canvas 自绘、Java 17）。

1. **三层令牌 + 暗色整盘重映射 + 局部主题**
   - 借什么：palette（色相 0–9 RGB 三元组）→ 语义别名 → 组件变量三层；暗色不改组件分支，而是整盘换色（含 `light-*` 改 base@.2/.3/.4、fill 改白 @.12/.16/.20、border 改白 @.08）；`.semi-always-dark` 支持局部强制主题。
   - 落到自绘设置页：`Palette.java` 拆成 `Ramp`（每个状态色 0–9，亮暗各一张表）+ 语义字段由 Ramp 派生；键位图卡片作为「豆包键盘镜像」固定使用 dark 子调色板（对应 `.semi-always-dark`），不随「外观」设置变；`PaletteTest` 对亮 / 暗 / 键盘预览暗三套各跑对比度契约。
   - 风险：Palette 字段约翻倍（约 40 → 90），必须表驱动测试；预览区与页面主题不一致需在图注写明「键盘预览」，否则用户以为主题坏了。

2. **状态族命名 + 补齐 disabled 四件套**
   - 借什么：`{primary, secondary, tertiary, info, success, warning, danger} × {base, hover, active, disabled, light-default, light-hover, light-active}`；`disabled-text/bg/border/fill`。
   - 落到自绘设置页：把 `Palette` 里零散的 `accentSoft`/`accentLine`/`toggleOff` 收编为等价语义（`accentSoft`≈primary-light-default、`accentLine`≈primary-light-active）；新增 disabled 态给「重新查询」「复制诊断」在查询中 / 无数据时绘制；分段轨道用 `fill` 等价（亮灰、暗白 12%）。
   - 风险：半透明在 Canvas 需 `Paint.setAlpha` 或预算合成色，`StaticLayout` 的颜色缓存要随状态重建（`onDraw` 零分配约束）；禁用文字对比度仅 2.16:1（亮），虽豁免仍必须配 `stateDescription`。

3. **高度 24/32/40、4px 间距、3/6/12/full 圆角**
   - 借什么：控件高度 24/32/40（默认 32）；间距 0/2/4/8/12/16/20/24/32/40；圆角 small=控件、medium=菜单/容器、large=模态、full=胶囊；栅格 gutter `(16+8n)`。
   - 落到自绘设置页：分段 30 → 32dp（对齐默认控件高），按钮保持 40（=large），诊断卡内小按钮 32；页边 16、卡片内 16、卡片间 12、分组间 24 固化进 `Ui.java` 常量；圆角：键帽 6、按钮/分段 8–10、卡片 16、帮助面板顶 20、胶囊/提示条 full。
   - 风险：32dp < 48dp 触控目标，必须依赖整行可点与外扩 hit rect；卡片圆角从 20 降到 12–16 会削弱「纸墨仪」的柔和，需三方向出图对比后再定；`CardLayout` 的描边/投影缓存需重录。

4. **字号-行高成对阶梯（12/16 → 32/44）与 600 字重**
   - 借什么：12/16、14/20、16/22、18/24、20/28、24/32、28/40、32/44 的成对 token；400/600 两档足够；中文回退栈 `PingFang SC / Hiragino Sans GB / Microsoft YaHei`（Android 上映射为系统 sans-serif）。
   - 落到自绘设置页：`Ui.java` 把字号 + 行高 + 字重 + 字距打包成 `TypeToken`；现有层级映射：元信息 10.5–11.5 → 12/16 mono，说明 12.5 → 12/16，正文 13.5 → 14/20（行距 +5dp），行标题 14.5/500 → 14/20/600 或 16/22/600，卡片标题 14.5/600 → 16/22/600，页标题 17/600 → 18/24/600，状态标题 19/600 → 20/28/600；负字距只留给 ≥20sp。
   - 风险：正文 +0.5sp、标题 +1sp，首屏约增高 8–14dp，411dp 宽下「状态 + 键位图 + 4 行偏好」可能需滚动；系统 fontScale 1.3 时行高必须由 `FontMetrics` 推导，不能死用 pair。

5. **动效取 Semi 实测梯度，并把 reduced-motion 做对**
   - 借什么：出现/消失 100–300ms 分层（内联提示 100、弹窗 120、侧板 180、通知 300）；easeOutCubic `(0.215,0.61,0.355,1)` 用于弹层、easeOutQuad `(0.25,0.46,0.45,0.94)` 用于大位移面板；高频状态色切换 0ms；「默认不动、按需给时长」的克制。
   - 落到自绘设置页：帮助面板 340/240 → 180/160ms easeOutQuad；诊断展开 260 → 200ms；开关 240 → 200ms ease-in-out；提示条 240 → 200ms（生命周期 3.2s 不变）；按压叠色改即时（0ms）+ 轻微 pressed overlay；键位演示 520ms 保留（教学内容）；`areAnimatorsEnabled()==false` 全落终态（补上 Semi 缺失的 reduced-motion）。
   - 风险：100–180ms 在 60Hz 仅 6–11 帧，低端机首帧抖动会让面板「跳出来」；退出若与进入等长会显仓促，可让 exit 取 enter 的 0.8×；改时长后需重跑 `gfxinfo` p99 冒烟。

6. **Switch 按压拉伸微交互（只借动作，不借颜色）**
   - 借什么：Semi Switch 按压时滑块 `18→24px` 拉长、松开回弹，`200ms ease-in-out`；checked 轨道用 success 绿（而非 primary）。
   - 落到自绘设置页：`ToggleRow` 保持 42×25 与 21dp 滑块，按下时滑块右缘拉长 4dp（不越出轨道内边距），抬起后回弹并位移到对侧，`PathInterpolator` 用标准 ease-in-out；checked 仍用赭石 primary（不引入第二个强色）；关闭态轨道从现在的 `toggleOff` 深灰改到 `fill-0` 等价浅灰（亮 `#E6E8EA` 级）。
   - 风险：滑块拉伸需在 `onDraw` 按 pressed 进度算 `RoundRect` 缓存，易引入分配；拉伸过度会「果冻化」，需 60Hz 与 120Hz 真机各看一次；若改成绿色会与状态卡「运行中」绿点语义撞车，故明确不借。

7. **焦点环与对比度红线（Semi 的反例要绕开）**
   - 借什么：`outline: 2px` 实线焦点环的做法 + 「文本 4.5:1 / 非文本 3:1（含状态与描边）/ 禁用豁免 / 颜色不作唯一信号」的门槛；A11y 主题用「加对比 + 加大字号」整体替换。
   - 落到自绘设置页：所有可点自绘 View `setFocusable(true)`，焦点时画 2dp 环；环色用 `primary` 赭石（对页面底：亮 `#975100`/`#F6F3EC` 5.43:1，暗 `#E3A95E`/`#090C11` 9.42:1）而**不用** Semi 的 `primary-light-active`（亮色仅 1.68:1）；主按钮文字色由对比度计算挑选（亮暗各 ≥ 4.5），不写死白字；禁止把 `success`/`warning`/`danger` 原色直接当文字色，只做状态点与浅底着色。
   - 风险：触屏几乎不出现焦点态，需外接键盘/开关控制验证才知是否可用；内缩环占 2dp，卡片 16dp 内边距需预留；前景色自动选择会打破 `primaryFg` 单值假设，`PaletteTest` 契约要加「按钮文字 × 按钮底」组。

8. **文案规范与「不只靠颜色」的状态表达**
   - 借什么：按钮「动词 + 名词」、图标按钮必有 `aria-label`；链接文本写去向、禁「点击这里」；状态不能只有颜色，要配文字/形状；Switch 标签直述对象。
   - 落到自绘设置页：「复制诊断」「重新查询」「检查更新」已合规，保留；「更多」这类泛动词改为具体动作（如「打开使用说明」「查看更新」）；帮助面板三个外链写清目的地（如「GitHub 仓库（源码与更新日志）」），不写「点这里」；状态卡的 `运行中 / 需留意 / 异常` 同时用 点形状（实心圆 / 三角 / 叉）+ 文字 + 副标题，而不只变颜色；`contentDescription` 读出状态词与下一步。
   - 风险：中文「动词+名词」多为 4–5 字（约 68–84dp），411dp 宽下诊断卡并排两按钮需重新量宽，必要时改上下堆叠；文案变长会触发 `StaticLayout` 缓存尺寸变化，需在字体缩放回归用例里覆盖。
