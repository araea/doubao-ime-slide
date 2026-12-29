# Shopify Polaris 研究档案

| 项目 | 内容 |
| :--- | :--- |
| 名称 | Shopify Polaris（Polaris React v13.9.5 + Polaris web components 1.x / 2.0） |
| 维护方 | Shopify（monorepo `Shopify/polaris`，2026-09-11 归档只读；自定义 Shopify 许可，非标准 MIT） |
| 官方地址 | https://shopify.dev/docs/api/polaris （`polaris.shopify.com` 已 301 至此）；归档源码 https://github.com/Shopify/polaris |
| 研究日期 | 2026-12-28 |
| 证据等级 | A：token 源码、归档文档 `.mdx`、shopify.dev 现行文档与 changelog 均联网核对；Web Components 2.0 实际色值未公开，相关处标「推断」 |

> 标记约定：**F** = 联网核对的一手事实（附出处）；**I** = 推断或对本项目的移植判断。行内出处简写：`[tok]` = `polaris-tokens/src` 源码；`[doc]` = 归档站 `polaris.shopify.com/content`；`[dev]` = shopify.dev 现行文档 / changelog / npm registry。

---

## 1. 身份与定位 **F**

- Shopify 商家后台（Admin）及 App Home、Checkout、Customer accounts、POS 扩展的统一 UI 体系，定位是「数据密集、动作驱动的专业软件」而非营销网站（`[doc] design/layout` 原文："Software, not website"）。
- 开源 monorepo 含 `polaris-react`、`polaris-tokens`、`polaris-icons`、`stylelint-polaris`、`polaris.shopify.com`、`polaris-for-vscode`、`documentation`。GitHub 6.1k stars / 1.2k forks / 10,688 commits，**2026-09-11 归档**（`[dev]`）。
- 版本时间线：v12 引入 Pro 设计语言、Inter 字体与 primitive/semantic 两层 token；`@shopify/polaris` **13.9.5**（2025-03-26 发布，最终版，npm 标记 deprecated）；`@shopify/polaris-tokens` **9.4.2**（2025-03-17）；`@shopify/polaris-icons` **9.3.1**。
- 2025-10-01：Polaris **Web Components**（`<s-*>`、remote-dom、CDN 分发、框架无关）随 API 2025-10 GA，React 版转为弃用（`[dev] README + changelog`）。
- 2026-10-22：**Polaris 2.0** 稳定，`polaris-2.js` 携带「新 admin 外观」，运行时由 App Bridge 选择；Built for Shopify 应用须在 **2027-05-01** 前跟进（`[dev] polaris2.md + changelog`）。
- 规模：React 非弃用组件约 67 个（另有 22 deprecated、5 internal）；App Home Web Components 约 54 个；语义色 token 226 个（`[tok] color.ts` 计数）。

## 2. 设计哲学与核心理念

**Shopify experience values（6 条）** `[doc] foundations/experience-values.mdx` **F**：Considerate（跨屏、跨平台、跨语言可用，不假设理想环境）· Empowering（帮用户完成任务但不夺走决定权，复杂可藏但高级能力可达）· Crafted（用「专业工具的力量 + 消费产品的简洁」，靠有效而非装饰取悦人）· Efficient（快、准、省力，"we value productivity even more"）· Trustworthy（透明说明能做什么不能做什么，高风险动作给明确指引与恢复路径）· Familiar（沿用熟悉模式，跨产品一致）。

**Pro design language（v12 四支柱）** `[doc] design/pro-design-language.mdx` **F**：

1. **Assign meaning** — 颜色强绑定语义（红=危险、绿=通行），图标沿用公认符号（导入、导出、编辑、打印）。
2. **Increase density** — 数据密集区高密度，聚焦细节区低密度；用尺寸/字重/颜色建立层级，用空间分组。
3. **Craft juicy interactions** — 主交互点给「戏剧化」响应：按压改变位置与光感模拟物理按钮；hover 平滑不打扰，点击反馈更直接；勾选等细节动画引用真实世界动作。
4. **Make it predictable** — 外观相似的对象行为一致；跨界面复用同一符号降低学习成本。

**其他关键信条** **F**：

- **"Polaris is the floor, not the ceiling."** 工作法 Zoom out → Explore freely → Calibrate：先离开组件库从白纸解题，再回到系统对齐；"Merchants don't care about Shopify's internal organization."（`[doc] getting-started/designing-with-a-system.mdx`）
- **Color has purpose / impact / accessible**：后台刻意采用黑白底；「用颜色是装饰的」只属于插画；颜色只为状态与行动而出现（`[doc] design/colors/index.mdx`）。
- 动效三原则 **Purposeful · Responsive · Snappy**（§7）。

## 3. 度量体系 **F**（除注明外均为 `[tok]` 源码原值）

- **space**：4px 基准，token 数字 ÷ 25 = px。`050` 2 · `100` 4 · `150` 6 · `200` 8 · `300` 12 · `400` 16 · `500` 20 · `600` 24 · `800` 32 · `1000` 40 · `1200` 48 · `1600` 64 · `2000` 80 · `2400` 96 · `2800` 112 · `3200` 128（另有 `0`、`025`=1px；space 刻度不含 700/750/900，这三档只存在于 size/height/width 系列）。
- **专用空间**：`space-button-group-gap` = `space-200`（8px），`space-card-gap` / `space-card-padding` = `space-400`（16px），`space-table-cell-padding` = `space-150`（6px）。
- **radius**：`0` · `050` 2 · `100` 4 · `150` 6 · `200` 8 · `300` 12 · `400` 16 · `500` 20 · `750` 30 · `full` 9999px。默认 `200`=8px（按钮、卡片、浮层）。嵌套规则：内嵌 surface 的圆角要**小于**父级，不要给按钮/badge 单独改圆角（`[doc] design/layout/spacial-organization.mdx`）。
- **border-width**：`0165` 0.66 · `025` 1 · `050` 2 · `100` 4（px）。焦点环 = `border-width-050`（2px）solid `color-border-focus` + `outline-offset: space-025`（1px）（`[doc]` + Button/TextField CSS）。
- **shadow**：`100` `0 1px 0 0 rgba(26,26,26,.07)` · `200` `0 3px 1px -1px …07` · `300` `0 4px 6px -2px …20` · `400` `0 8px 16px -4px …22` · `500` `0 12px 20px -8px …24` · `600` `0 20px 20px -8px …28`；另有 `shadow-bevel-100`（4 层 1px inset，底边略亮）与 `shadow-button*` 多层 inset（主按钮带 1px 深色底边模拟物理键）。`light-mobile` 主题把 `shadow-100`、`shadow-bevel-100` 置为 `none`，按钮改为 1px `color-border` inset 环。深度原则：静态元素不加深度；按下时变暗下沉（`[doc] design/depth`）。
- **breakpoints**：`xs` 0 · `sm` 490 · `md` 768 · `lg` 1040 · `xl` 1440 px。
- **组件尺寸**（`[doc]` + `polaris-react` CSS）：Button 圆角 8px，最小高 micro 28 / slim·medium 32 / large 36px（窄容器依次 24 / 28 / 32px），iconOnly large 圆角 12px；内边距 slim·medium `space-150 space-300`（6×12px）；TextField 圆角 4px、内边距 6×12px；Badge 内边距 2×8px、圆角 8px、`font-weight-medium`(550)；图标容器 20×20px、内容安全区 16×16px、描边 1.5px（`[doc] design/icons/creating-icons.mdx`）。

## 4. 色彩与表面 **F**

- **三层架构**：primitive ramp（文档称 12 色相 × 16 阶 + gray + blackAlpha/whiteAlpha；源码 `colors.ts` 含 gray/azure/blue/cyan/green/lime/magenta/orange/purple/red/rose/teal/yellow 及两组 alpha，1 最浅 16 最深，同阶不同色相在灰 1 上对比一致）→ semantic token（226 个 `--p-color-*`）→ **color role**：`default / brand / info / success / caution / warning / critical / magic / emphasis / transparent / inverse`，另有专用 `input`（表单）、`nav`（后台侧栏，不得挪作 tabs/链接）。
- **命名语法**：`color-{属性}-{元素}-{状态}`，属性四组：`bg`（`bg` 页面底 / `bg-surface` 容器面 / `bg-fill` 实体填充）、`border`、`icon`、`text`；状态后缀 `-hover / -active / -selected / -disabled`；文字落在填充上必须用配对的 `color-text-*-on-bg-fill`。
- **语义五色**：`info`（azure，提示/新功能）· `success`（green，完成/正向）· `caution`（yellow，未完成/需留意）· `warning`（orange，进行中/待处理，最强非阻断）· `critical`（red，错误/不可恢复）；另有 `emphasis`（blue，编辑器焦点/选中）与 `magic`（purple，AI）。

| 角色 | 亮色（base = light） | 暗色（`dark-experimental`） |
| :--- | :--- | :--- |
| 页面底 `color-bg` | `#F1F1F1` gray[6] | `#1A1A1A` gray[16] |
| 容器面 `color-bg-surface` | `#FFFFFF` gray[1] | `#303030` gray[15] |
| 填充 `color-bg-fill` / 品牌填充 `color-bg-fill-brand` | `#FFFFFF` / `#303030` | `#303030` / `#FFFFFF`（黑白反转） |
| 主文本 `color-text` / 次文本 `color-text-secondary` / 禁用 | `#303030` / `#616161` / `#B5B5B5` | `#E3E3E3` / `#B5B5B5` / `#4A4A4A` |
| 图标 `color-icon` / 次图标 `color-icon-secondary` | `#4A4A4A` / `#8A8A8A` | `#E3E3E3` / `#B5B5B5` |
| 边线 `color-border` / 次边线 `color-border-secondary` | `#E3E3E3` / `#EBEBEB` | 未覆写 / `#4A4A4A` |
| 焦点 `color-border-focus` / 链接 `color-text-link` | `#005BD3` blue[13] | 同左（未覆写） |
| 语义填充 info/success/warning/caution/critical | `#91D0FF` / `#047B5D` / `#FFB800` / `#FFE600` / `#C70A24` | 未覆写 |
| 语义浅底 info/caution/critical | `#EAF4FF` / `#FFF8DB` / `#FEE8EB` | 未覆写 |
| 语义文本 critical/warning/caution/success/info | `#8E0B21` / `#5E4200` / `#4F4700` / `#014B40` / `#003A5A` | 未覆写 |

- **主题机制**：`metaThemes = { light（空 partial，全部继承 base）, light-mobile, light-high-contrast-experimental, dark-experimental }`；暗色只是约 40 条 token 的 partial 覆盖，语义浅底、语义文字、`color-border` 等**没有暗色值**，故仍标 experimental（`[tok] themes/dark.ts, index.ts`）。旧 React `ThemeProvider` 支持 `colorScheme: light | dark | inverse`；新 Web Components 的 `ThemeProvider` 被移除，外观由 CDN 库 + App Bridge 决定，应用无法用 CSS 进入 Shadow DOM 覆盖内部样式（`[dev] migrate-from-polaris-react.md`）。
- **高对比主题**：`light-high-contrast` 覆写 8 个 color token（`text`/`text-secondary`/`text-brand` → gray[16]，`border`/`border-secondary` → gray[12]，`input-border` → gray[14]，`bg-surface-secondary` → gray[6]）并加固 `shadow-bevel-100`。
- **用色纪律**：fill 不得配非 on-fill 文本；`icon` 色只给独立图标，不给文字；`link` 色只给句内链接；颜色不得单独承载信息——带色/带图标的 Badge 必须附 visually hidden 文本；`disabled` 统一用灰，不按 role 着色；subdued/透明按钮在信息密集处压低存在感。

## 5. 排版体系 **F**（`[tok] font.ts, text.ts, size.ts`）

- **字族**：Inter 可变字体（v12 引入），`font-family-sans = 'Inter', -apple-system, BlinkMacSystemFont, 'San Francisco', 'Segoe UI', Roboto, 'Helvetica Neue', sans-serif`，Inter 缺字形时回退系统字体（`[doc] font-and-typescale.mdx`）；`font-family-mono = ui-monospace, SFMono-Regular, 'SF Mono', Consolas, 'Liberation Mono', Menlo, monospace`，只给代码/可输入代码处；数字对齐用 tabular numbers，不靠 mono。**Polaris 2.0 换用 ShopifyInter**（`[dev] polaris2.md`）。
- **字重**：`regular 450` · `medium 550` · `semibold 650` · `bold 700`——是可变字体中间档，不是 400/500/600。
- **字号**：275→11 · 300→12 · 325→13 · 350→14 · 400→16 · 450→18 · 500→20 · 550→22 · 600→24 · 750→30 · 800→32 · 900→36 · 1000→40 px。**行高**：300→12 · 400→16 · 500→20 · 600→24 · 700→28 · 800→32 · 1000→40 · 1200→48 px（全部对齐 4px 网格）。**字距**：densest −0.54 · denser −0.3 · dense −0.2 · normal 0 px。
- **组合 token（共 11 个，无 label 系列）**：

| 变体 | 字号/行高 | 字重 | 字距 | 用途（推断 I） |
| :--- | :--- | :--- | :--- | :--- |
| heading-3xl / 2xl | 36/48 · 30/40 | 700 | −0.54 · −0.3 | 空状态、插画旁大标题 |
| heading-xl / lg | 24/32 · 20/24 | 700 · 650 | −0.2 | 页面标题、模态标题 |
| heading-md / sm | 14/20 · 13/20 | 650 | 0 | 卡片标题、小节标题 |
| heading-xs | 12/16 | 650 | 0 | 紧凑分组标题 |
| body-lg / md | 14/20 · 13/20 | 450 | 0 | 默认正文（**13px**） |
| body-sm / xs | 12/16 · 11/12 | 450 | 0 | 辅助说明、元信息 |

- 密度含义：正文 13px、卡片标题 14px，层级主要靠**字重 + 颜色 + 空间**而非字号；字号大到 16px+ 的只有 heading-xl 以上。

## 6. 组件语法

**清单（React v13，约 67 个非弃用组件）** **F**：Actions（Button、ButtonGroup、AccountConnection）；Feedback（Badge、Banner、ExceptionList、ProgressBar、Spinner、Skeleton×5）；Images（Avatar、Icon、KeyboardKey、Thumbnail、VideoThumbnail）；Layout（Box、BlockStack、InlineStack、InlineGrid、Grid、Layout、Card、Page、Divider、FormLayout、CalloutCard、EmptyState、MediaCard、Bleed）；Lists（ActionList、DescriptionList、List、Listbox、OptionList、ResourceItem、ResourceList）；Navigation（Link、Pagination、Tabs、FooterHelp）；Overlays（Popover、Tooltip；Modal/Toast 移至 App Bridge/internal）；Selection（Autocomplete、Checkbox、ChoiceList、Combobox、ColorPicker、DatePicker、DropZone、Filters、Form、InlineError、RadioButton、RangeSlider、Select、Tag、TextField）；Tables（DataTable、IndexTable）；Typography（Text）；Utilities（AppProvider、Collapsible、Scrollable）。

**Web Components（约 54 个 `s-*`，App Home 文档目录计数）** **F**：Actions 6（button、button-group、clickable、clickable-chip、link、menu）· Analytics 4 · Feedback 5（badge、banner、empty-state、progress、spinner）· Forms 17（checkbox、choice-list、select、switch、text-field、number-field…）· Layout 10（box、divider、grid、page、section、stack、table…）· Media 4 · Overlays 2（modal、popover）· Typography 6。**没有 `s-card`**：Card → `s-section` 或 app-card/callout-card composition；Tabs 与 RangeSlider 无直接等价物（`[dev] migrate-from-polaris-react.md`）。

**variant / tone / 状态** **F**：

- **Button**：`variant` = `primary | secondary | tertiary | plain | monochromePlain`；`tone` = `critical | success`（默认无 tone）；`size` = `micro | slim | medium | large`。primary 每个 section/屏幕最多一个；critical 仅用于删除或难以恢复的动作且应先弹确认；plain 外观近链接但用于卡片内次要动作。Polaris 2.0 中默认/secondary 按钮从描边改为灰底，critical 给浅红底，按钮变胶囊形（`[dev] polaris2.md`）。
- **Badge**：文档示例覆盖 default、small、informational、success、attention、warning、critical、incomplete、partially complete、complete；单色、过去式、一词（"refunded" 而非 "refund"）；只在无现成选项时新建。
- **Banner**：`tone` = info | success | warning | critical（+ default）；默认应可关闭，除非承载 critical 信息或必做动作；成功反馈优先 Toast（除非延迟、持久或带 CTA）；只讲一件事、最多一个 primary action；带 `tabindex="0"` 可被聚焦。
- **TextField / Select / ChoiceList**：label 必填，helpText、error 内联；错误可用 `s-text tone="critical"` 或 `s-banner`；`s-switch` 读 `event.currentTarget.checked`。
- **交互状态**：default / hover / active / focus-visible（2px `#005BD3` 环 + 1px offset）/ selected / disabled / loading（spinner；新组件无 skeleton 等价物）。状态原则："Be subtle, but clear" 与 "Keep things consistent"。

**Settings page 模板** **F**：

- **旧 pattern `app-settings-layout`**：`InlineGrid columns={{xs: '1fr', md: '2fr 5fr'}} gap="400"`——≥768px 两栏：左列 `headingMd` 标签 + `bodyMd` 说明（可扫读、便于找设置），右列 `Card` 内分组控件；小屏折为单列（左列 `paddingInlineStart/End: 400`），section 间 `smUp ? <Divider/> : null`。规则：没有帮助就别写描述；分组设置放卡片；所有分组纵向堆叠。
- **新模板 `patterns/templates/settings`**：`<form data-save-bar>` + `<s-page heading="Settings" inlineSize="small">` → 多个 `<s-section heading subheading>`。要点：用 `heading` 命名分组、`subheading` 解释它控制什么，**不要在正文再写段落**；`slot="accessory"` 放帮助链接/tooltip，`slot="supplemental"` 放状态 badge，`slot="primary-action"` / `slot="secondary-actions"` 放按钮；可逐项嵌套 `s-section`（"heading、subheading、action 同处 header"）；偏好行用 `padding="none"` 的 section + padded box + `gridTemplateColumns="1fr auto"` + 右侧 chevron + divider；破坏性操作单独成组、`s-modal` 确认；保存用 Toast API，未保存保护用 Save Bar API；页脚 footer help；最后是 Modal、Save Bar、Toast 三种 API。
- 两种模板的共同点：纵向堆叠、一组一卡/一节、标题即结论、动作在组头右侧。

## 7. 动效规律 **F**

- **原则**（`[doc] design/motion/index.mdx`）：Purposeful（帮助理解结果，不做装饰或娱乐）· Responsive（对交互即时反馈，动画规模与动作规模相称）· Snappy（快速起步、减速收尾）。三类用途：**Feedback**（确认动作已受理；反例：整行垂直位移、背景从左向右填充）、**Navigation**（方向与层级一致：进入更深层右→左，返回左→右；不要让 header 与内容各自动）、**Loading**（有进展感的 spinner；静态沙漏不行）。
- **Duration tokens**（ms，50 步进）：`0 · 50 · 100 · 150 · 200 · 250 · 300 · 350 · 400 · 450 · 500 · 5000`。用法分档（据文档与 React CSS 用法归纳，I）：100 按压/悬停即时反馈 · 150 颜色过渡/淡入 · 200 常规过渡 · 300 浮层/下拉 · 400 页面级过渡 · 5000 加载/骨架循环。
- **Easing tokens**：`ease` `cubic-bezier(0.25, 0.1, 0.25, 1)`（"Responds quickly and finishes with control"，默认首选）；`ease-in` `(0.42, 0, 1, 1)`（少用）；`ease-out` `(0.19, 0.91, 0.38, 1)`（少用）；`ease-in-out` `(0.42, 0, 0.58, 1)`（系统触发的过渡）；`linear` `(0, 0, 1, 1)`（旋转 spinner 等连续机械动画）。
- **Keyframes**：`bounce`（scale 1 → 0.85@75% → 1.05@82.5% → 1）、`fade-in`（opacity → 1）、`pulse`（scale 0.85→2.5 且 opacity 1→0）、`spin`（rotate 1turn）、`appear-above/below`（translateY ±`space-100` 8px + fade）。
- **减少动态效果**：归档文档与 tokens 中**没有**成体系的 prefers-reduced-motion 规范（全站只在 stylelint-polaris 示例与旧版 SCSS 里出现该媒体查询）；新 Web Components 样式位于 Shadow DOM、由 CDN 库提供，应用侧无法统一降级（**F** 检索结论 + **I** 推论：必须由自绘层负责）。

## 8. 信息密度与信息架构 **F**（`[doc] design/layout/density.mdx` 等）

- **高密度**：数据密集界面（索引页、数据表）默认高密度；用分隔线（divider lines）与 surface 色块做区隔；选项列表/popover 等 action 组件**永远**高密度；不要在同一 action 组件里突然切换密度。
- **低密度**：聚焦编辑/详情页（如商品详情）用低密度：更大点击目标、更啰嗦的按钮文案、卡片切换上下文；低密度卡片内可以容纳高密度组件（如富文本编辑器），但不要反过来把高密度表格混进低密度卡片。
- **一屏一任务**：settings 模板单列 `inlineSize="small"`，每组 = heading + subheading + 控件；每项状态与动作收在组头 slot；破坏性操作隔离在最后的 Tools 组。
- **两栏只在宽屏**：≥768px 的 app-settings-layout 才出现「左解释 / 右卡片」2fr:5fr；窄屏一律单列。
- **空间即关系**：接近 = 相关；同类数据或任务放同一卡片；用嵌套 surface 与更小圆角制造「内嵌」；分隔线只用于数据/索引表格，其余用面与留白分隔；避免在分组内打破对称。

## 9. 可访问性 **F**（`[doc] foundations/accessibility.mdx` + 组件文档）

- **标准**：目标 **WCAG 2.1 Level A + AA**（注意：不是 2.2），ARIA 1.1；组件以原生 HTML 为底，必要时用 ARIA。
- **焦点**：不得在无用户输入时程序化移动焦点（反例：后台内容更新时移焦点）；仅三种情况可移：点击页内链接跳转到某内容、必须进入浮层、表单提交出错移到错误信息；模态/浮层自行管理焦点（TrapFocus）。
- **键盘与标准交互**：按钮须可用 Enter/Space 激活；自定义非标准交互前先问能否用原生能力；若必须，提供清晰说明**并**给一条标准替代路径。
- **替代文本与语义**：图标/图片传达信息或动作时必须有 alt；带图标/颜色的 badge 用 visually hidden 文本朗读其 tone；Badge 文案用过去式。
- **颜色**：同阶色相对比一致、按 role 配 on-fill；低视力/色盲/语音/开关设备/屏幕阅读器均列为测试对象。
- **缺口（I）**：Polaris 面向桌面后台，默认控件高 32px，文档未给出移动端 44/48px 触摸目标条款；用于 411dp 手机必须另立触摸目标下限。

## 10. 反模式（`[doc]` 各页 Don't 汇总）**F**

- 颜色：用颜色装饰或分散注意力；同一区域出现多个 brand 主操作；用 `info` 表达需立即处理的事；滥用 `warning`/`critical`（原文："Seeing these banners can be stressful for merchants"）；把 `critical` 红用于点赞类正向动作；用 `secondary`/`tertiary` 涂满整块复杂表面；用 `nav` 色做 tabs 或链接；用 `input` 色做非表单元素。
- 排版：用 mono 对齐数字或装点"新功能"；大段使用 11–12px 的 `body-xs/sm` 做正文（低密度区不该用高密度字号）。
- 布局：用水平线分割非表格表面；嵌套元素圆角 ≥ 父级；给静态元素加阴影/深度；同一卡片混用低密度信息与高密度组件；按钮尺寸与任务重要性相反。
- 动效：给每个变化的元素都加动画；反馈动画与动作不匹配（整行滑入、从左填色）；导航动画方向与层级相反；用静态图标表示 loading；用复杂循环动画表现 loading。
- 文案：Banner 用许可式语言（"you can…"），应用祈使动词开头的行动句；按钮不以强动词开头；在不需要描述的分组里堆说明段落。

## 11. 工程代价 **F**（除注明外为 npm registry / 源码统计）

- **包体**：`@shopify/polaris@13.9.5` 解包 **4.65 MB / 2909 文件**（依赖 `@shopify/polaris-icons`、`@shopify/polaris-tokens`、`react-transition-group`、`react-fast-compare`）；`@shopify/polaris-tokens@9.4.2` 0.85 MB / 108 文件；`@shopify/polaris-icons@9.3.1` 1.84 MB / 1611 文件。Web Components 走 CDN（`polaris-2.js`）不再打进 bundle；Shopify Engineering 称 Checkout Blocks 迁移后 bundle 缩小 40–85%、中位加载约快 8%（搜索摘要，未逐字核对原文）。
- **许可**：`LICENSE.md` 为 Shopify 自定义条款——允许为与 Shopify 软件/服务集成而使用；独立应用须「与 Shopify 产品及服务视觉上明显不同」。**不能把 Polaris 的外观、图标资产直接搬进非 Shopify 产品**；可借鉴的是命名、尺度、规则与结构（**I** 合规判断）。
- **可移植性**：token 以 `--p-*` CSS 变量 / TS 对象（`@shopify/polaris-tokens`）导出，值为 sRGB `rgba()`，无 OKLCH / color-mix；新 Web Components 的关键词属性（`padding="400"`、`gap`、`borderRadius="base"` 等）背后的数值不公开，且 Shadow DOM 禁止外部覆盖（`[dev]`）。系统没有原生/Canvas/移动端实现，焦点管理、屏读语义、密度与动效降级都靠 Web 平台和组件库兜底。
- **对本项目（I）**：可零成本移植的是「数值表 + 规则」；不可移植的是 React 组件代码、图标包与 Polaris 品牌外观。

## 12. 审美取向

- **一句话**：黑白灰的「专业后台」底，只在语义处出现饱和色点；近白卡片浮在浅灰底上，按钮略带物理按键的倒角与内阴影，整体高密度、快起慢停。
- **三个关键词**：**Monochrome admin**（黑白后台、有色必有意）· **Dense & scannable**（高密度、可扫读）· **Tactile-snappy**（物理感按压、干脆动效）。
- **一眼认出的形式特征**：`#F1F1F1` 灰底 + `#FFFFFF` 白卡片 + `#303030` 深灰主按钮（暗色完全反转：`#1A1A1A` 底 / `#303030` 卡 / `#FFFFFF` 按钮）；8px 圆角 + 1px 灰边 + 顶部亮/底部暗的 bevel；2px `#005BD3` 蓝色焦点环；语义色一律「浅底 + 深字」（如 `#EAF4FF` 底 + `#003A5A` 字）；Inter 450/550/650 的微妙字重层级；Banner 用整块浅色底 + 左侧图标。**Polaris 2.0（2026-10 起）**：ShopifyInter、更大圆角、胶囊按钮、默认按钮灰底化、section 标题移到卡片上方（`[dev] polaris2.md`）。

---

## 对下滑快捷键设置页的可借鉴清单

1. **借 role 化的色彩命名与 on-fill 配对**（`color-{role}-{property}-{state}`）。
   - **怎么落到自绘设置页**：`Palette.java` 把现有 16 个平铺令牌重排为 role 表（default/brand/success/warning/danger/info × surface/fill/text/border/icon 槽位），保留 OKLCH 源值；`PaletteTest` 为每个 role 增加「fill ↔ on-fill」与「surface ↔ text」的 4.5:1（正文）/ 3:1（UI 边界）契约；亮暗两套都显式写全（引以为戒：Polaris 的 dark 只覆写约 40 条，语义浅底在暗色下失效）。
   - **风险**：Polaris 226 个 token 是后台规模，411dp 设置页只保留 5–6 个 role 即可，别为对齐命名而膨胀；赭石 primary 与状态色需重新配对 on-fill。
2. **借 4px/整数化的空间、圆角、描边尺度，以及「嵌套圆角递减」**。
   - **怎么落到自绘设置页**：在 `Ui.java` 固化 `space 2/4/6/8/12/16/20/24/32/40/48` dp 与 `radius 8/12/16/20` 档；卡片 20dp 时内嵌键帽/分段用更小圆角（如 10–12dp），内边距 16dp；焦点环用 2dp 描边 + 1dp 间隙替代 Polaris 的 2px `outline` + `space-025`；去掉 0.66px 这类亚像素档。
   - **风险**：现有 20dp 外圆角 + 10dp 内圆角在 4px 尺上不完全成比例，需在 `PaletteTest`/截图里确认视觉不「鼓包」；2dp 环在暗色下要换亮色并保 3:1。
3. **借「字重与颜色分层、字号克制」的 11 级文字体系**。
   - **怎么落到自绘设置页**：映射 `heading-md(14/20/650)`→卡片标题、`heading-sm(13/20/650)`→行标题/分组、`body-md(13/20/450)`→正文、`body-sm(12/16/450)`→说明、`heading-xs(12/16/650)`→微标签；行高全部取 4dp 整数倍；数字（诊断耗时、版本号）用 tabular figures 而非 mono 装饰（现 `monospace` 只留给诊断值，保留）。
   - **风险**：Android 系统字族没有 450/550/650，需用 400/500/600/700 近似且中文笔画会变粗，最小正文不要低于 12.5–13sp（Polaris `body-xs` 11px 不可用于中文）；`StaticLayout` 行距取整会略改现有版式，需重跑截图。
4. **借 settings 模板的结构语法：分组即卡片，heading 即结论，subheading 即解释，动作与状态在组头**。
   - **怎么落到自绘设置页**：偏好/诊断/状态三张卡都按「`标题(结论)` + `副标题(一句解释)` + 控件」组织，删掉正文段落；诊断卡的「一切正常 / 需要关注」作为 section header 的 supplemental 位（现在就在右侧，语义不变）；「重新查询 / 复制诊断」放 header 右侧 action 位；破坏性操作（如恢复默认）单独成组并走确认面板（对应 `s-modal`）。
   - **风险**：新模板的「逐项嵌套 s-section」会多一层容器，自绘 View 节点数（现 25 个）与单遍 Canvas 不允许多层叠卡；用同一卡片内的间距 + 发丝线模拟嵌套，不要新增 View 层级。
5. **借 density 规则与按钮层级纪律**。
   - **怎么落到自绘设置页**：键位图、诊断 8 行等数据区用发丝线分隔；偏好卡靠 `surface` 色阶与留白分区；每屏只留一个 primary（建议「重新查询」或主行动），「复制诊断」降为 secondary，纯文字操作（帮助/说明）用 plain；critical/danger 只给不可恢复动作并配确认；info/success 不做装饰性着色。
   - **风险**：现状赭石 `primary` 同时承担开关选中、分段选中、键位选中与主按钮，稀释「唯一主操作」；需要把「选中态填充」与「动作主色」在令牌层拆开（如 `accentSoft`/`primary` 分工），否则降级 primary 后主按钮会失去分量。
6. **借 motion tokens 的档位与「Purposeful / Responsive / Snappy」判据**。
   - **怎么落到自绘设置页**：把现有 140–520ms 时长归并到 5 档：100ms 按压/悬停、150ms 颜色与淡入、200ms 开关与分段滑块、300ms 诊断展开与帮助面板、520ms 键位下滑演示（改为一次性、可按 reduce-motion 跳过）；默认曲线 `(0.25, 0.1, 0.25, 1)`，强调出用 `(0.19, 0.91, 0.38, 1)`，呼吸环/spinner 类周期动画用 `linear` 或 `(0.42, 0, 0.58, 1)`；减少动态效果在 `areAnimatorsEnabled()` 之外补查 `Settings.Global.ANIMATOR_DURATION_SCALE == 0`。
   - **风险**：`ease-out (0.19, 0.91, 0.38, 1)` 起步极快，60Hz 下前 2–3 帧几乎瞬移，100–150ms 短的触屏反馈可能显得「跳」；Polaris 本身没有 reduced-motion 规范可抄，必须自己写进 `PaletteTest`/验收台账。
7. **借「2px 焦点环 + 颜色不单独承载信息 + 不主动移焦点」的可访问性契约**。
   - **怎么落到自绘设置页**：所有可聚焦自绘行/键帽/按钮在键盘或开关控制（Switch Access / 外接键盘）下画 2dp 焦点环 + 1dp offset（用赭石或高对比蓝，暗色换亮档）；映射键状态同时用图标/文字/形状表达，不靠赭石底色；Toast 用无障碍 live region 播报而不抢焦点；帮助面板打开时焦点移入、关闭归还；每个控件补齐 `AccessibilityNodeInfo` 的 role/checked/stateDescription。
   - **风险**：纯 Canvas View 的语义树、焦点顺序、触摸目标（≥48dp）全要手写，Polaris 组件自带的语义一点也借不到；#005BD3 焦点蓝与暖纸/赭石体系冲突，须按 3:1 非文本对比重新选色并进 `PaletteTest`。
8. **借「许可与移植边界」意识**。
   - **怎么落到自绘设置页**：只搬数值、命名法、密度与模板结构、动效档位等**规则**；不复制 Polaris 图标（`polaris-icons` 同受自定义许可约束）、不照做「黑白 + 8px 圆角 + 深灰主按钮」的品牌外观，保持「纸墨仪」的暖纸/墨/赭石识别度。
   - **风险**：若后续综合时把多个体系的外观混成「通用后台脸」，会同时丢掉纸墨仪的品牌感并贴近 Shopify 受限外观，需要以 OKLCH 纸墨色板作为不可变基底。
