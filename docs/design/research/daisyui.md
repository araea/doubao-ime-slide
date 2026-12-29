# daisyUI 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | daisyUI（研究版本 5.8.3） |
| 维护方 | Pouya Saadeghi（GitHub `saadeghi`，伊斯坦布尔；MIT；独立维护） |
| 官方地址 | https://daisyui.com · https://github.com/saadeghi/daisyui · npm `daisyui` |
| 研究日期 | 2026-12-28 |
| 证据等级 | A：官方文档 + 官方 npm 包 CSS 实测 + npm registry；B：GitHub issue 原文；推断条目逐条标注 |

> 标记约定：**事实**＝官方文档/官方包实测（括注出处）；**推断**＝研究者判断；**社区**＝第三方 issue，非官方立场。
> 一句话：daisyUI = Tailwind CSS 4 上的纯 CSS 组件库 + 一套 28 变量的主题 schema；对自绘设置页最有价值的是后者，而非它的外观。

## 1. 身份与定位

- **事实** 定位：Tailwind CSS 组件库（GitHub 描述 "The most popular, free and open-source Tailwind CSS component library"）。v5 起以 CSS 插件接入：`@import "tailwindcss"; @plugin "daisyui";`，不再使用 `tailwind.config.js`。
- **事实** 沿革（npm registry）：2020-11-28 建仓；v1.0.0 2021-05-22；v4.0.0 2023-11-12；v5.0.0 2025-02-28；本文核对时最新 5.8.3（2026-11-26）。发布说明自称修复了 v4 以来 95% 以上的 open issues。
- **事实** 规模与活跃度（2026-12-28）：GitHub 43.3k stars、1.8k forks、3,311 commits；npm 周下载 1,852,306（2026-12-21～12-27，api.npmjs.org）；MIT，0 运行时依赖。5.7.45（09-24）→ 5.8.3（11-26）两个月 10 个版本，以 patch 与小特性为主（5.8.0 加 reduced-motion 门控与 forced-colors 修复）。
- **事实** 生态位：官方集成文档覆盖 30+ 框架（React/Vue/Svelte/Astro/HTMX/Laravel/Rails/Django/WordPress…），站点 26 语言，发布 `llms.txt` 供 LLM 读取，CDN 支持按单组件取 CSS。
- **推断** 风险画像：单一维护者 + 高发布频率 + 强依赖 Tailwind 4 新能力（原生 CSS nesting、`color-mix()`、`:has()`）。适合愿意跟版本的新项目，不适合冻结依赖的存量项目。

## 2. 设计哲学与核心理念

1. **Utility-first, not utility-only**：在原子类之上再放"分子"组件类；作者原话 "component classes on top of utility classes is the best of both worlds"，约 90% 的 UI 用组件类提速、10% 用 utility 定制。不反 Tailwind，只补 Tailwind 缺的组件层。
2. **语义类名，不写视觉值**：类名描述角色而非色值/像素——`btn`、`card-title`、`toggle-primary`、`alert-error`；具体值由主题变量供给，同一段 HTML 换 `data-theme` 即换肤。
3. **主题是一等公民**：一个主题 = 一组 CSS 自定义属性（20 个颜色 + 8 个形状/效果）；可整站换、可任意嵌套（官方："You can nest themes and there is no limit"）、可按名称继承内置主题后只改几项。
4. **纯 CSS、零 JS**：交互全部借原生 HTML——checkbox/radio 承载状态、`<dialog>` 做 modal、`<details>` 做折叠、Popover API 做下拉；官方明确"不用 div/span + role 模拟原生元素"；必须有 JS 的组件（日期选择器等）刻意不做，交给 headless 库。
5. **不绑架**：只给类名，不给 DOM 结构组件；框架无关；可 `prefix` 加前缀、`include/exclude` 裁剪、`root` 限定变量作用域；任何 utility 都能覆盖（`!` 仅作最后手段）。
6. **默认即成品**：`btn` 裸类自带底色、描边、depth 阴影、内高光与 200ms 过渡；这些审美决定全部落在 `--depth`/`--radius-*`/`--border` 上，可整体归零。

## 3. 度量体系

- **事实** 尺寸刻度是 **xs / sm / md / lg / xl 五档**（默认 md），**不是 1–12 的数字档**（任务提示有误；daisyUI 从未用数字尺寸）。v5 新增 `xl`（首批 16 个组件支持）；同一组件只加一档；modifier 默认响应式（`btn-xs sm:btn-sm md:btn-md…`）。
- **事实** 两条基准变量驱动全部尺寸（light/dark 默认均为 `0.25rem`，即 1 单位 = 4px）：
  - `--size-field`：field 类组件（button、input、select、tab、table…）的基数。btn 各档 = 基数 × 6/8/10/12/14 → **24/32/40/48/56px**（md 默认 40px，v4 为 48px，v5 整体调矮）；input 默认 = 基数 × 10 = 40px。
  - `--size-selector`：selector 类组件（checkbox、radio、toggle、badge、status…）的基数。各档 = 基数 × 4/5/6/7/8 → **16/20/24/28/32px**。
  - 官方推荐的可选基准：大 0.28125 / 0.3125rem，小 0.21875 / 0.1875rem。
- **事实** 三个圆角变量按"部件角色"分工（light/dark 实测默认相同）：`--radius-box: 0.5rem`（容器：card、table、modal、alert…）、`--radius-field: 0.25rem`（控件：btn、input、select、tab、menu item…）、`--radius-selector: 0.5rem`（选择器：checkbox、radio、toggle、badge、status…）；推荐取值 0 / 0.25 / 0.5 / 1 / 2rem。
- **事实** 三个效果变量：`--border: 1px`（推荐 0.5 / 1 / 1.5 / 2px，统一全组件边宽）；`--depth: 1`（0/1，控制阴影、内高光与按压位移强度：btn 阴影混入 `depth*30%`、内高光 `depth*6%`）；`--noise: 0`（0/1，field/selector 上的噪点纹理）。
- **推断** 精髓是"基准 × 乘数 + 按角色分桶"：改一个基准即可整站缩放（对字体缩放/大字号无障碍极省事）；三档 radius 把容器/控件/选择器分开而无需逐组件写圆角，结构可直接照搬。

## 4. 色彩与表面

- **事实** 20 个颜色变量 = 10 对"填充色 + 承诺前景色"：`base-100/200/300` 三级表面 + `base-content`（正文/图标）；`primary/secondary/accent/neutral`；`info/success/warning/error`；每个非 base 色都有 `-content` 对（如 `primary-content` 专用于 `primary` 上的文字）。
- **事实** 内置 `light` 主题实测（OKLCH）：`base-100 oklch(100% 0 0)`、`base-200 98%`、`base-300 95%`、`base-content oklch(21% .006 285.885)`、`primary oklch(45% .24 277.023)`、`primary-content oklch(93% .034 272.788)`、`secondary oklch(65% .241 354.308)`、`accent oklch(77% .152 181.912)`、`neutral oklch(14% .005 285.823)`、`info oklch(74% .16 232.661)`、`success oklch(76% .177 163.223)`、`warning oklch(82% .189 84.429)`、`error oklch(71% .194 13.428)`。
- **事实** 内置 `dark` 主题实测：`base-100 oklch(25.33% .016 252.42)`、`base-200 23.26%`、`base-300 21.15%`（暗色下 base-200/300 比 base-100 更暗，即"下沉"而非"抬升"）、`base-content oklch(97.807% .029 256.847)`、`primary oklch(58% .233 277.117)`。
- **事实** OKLCH 与 v4→v5：v4 用短名 `--b1/--b2/--b3/--bc/--p/--pc/…` 存裸三元组；v5 改为全名 `--color-base-100` 等并直接写 `oklch(...)`。v5 接受任意 CSS 颜色格式且不做构建期转换（依赖 Tailwind 4 的 CSS 变量 + `color-mix()` 处理透明度）；内置主题全部用 OKLCH，官方推荐自定义主题也用 OKLCH；v5 移除了 `*-content` 的自动计算。
- **事实** 透明度与弱化：`bg-primary/50` 支持 0–100；弱化文本惯用 `text-base-content/60`（或 `/50`、`/40`）；`-content` 必须与配对色有清晰对比。
- **事实** 主题切换机制：`data-theme="name"` 挂在 `<html>` 或任意元素（可嵌套）；默认只启用 `light --default, dark --prefersdark`（后者跟随 `prefers-color-scheme: dark`）；`theme-controller` 组件用纯 CSS `:root:has(input.theme-controller[value=light]:checked)` 切换，支持 checkbox/radio/toggle/swap/button/dropdown item；持久化需自行写 localStorage。
- **事实** 35 个内置主题（各对应一个 `theme/*.css`）：light、dark、cupcake、bumblebee、emerald、corporate、synthwave、retro、cyberpunk、valentine、halloween、garden、forest、aqua、lofi、pastel、fantasy、wireframe、black、luxury、dracula、cmyk、autumn、business、acid、lemonade、night、coffee、winter、dim、nord、sunset、caramellatte、abyss、silk。v5 新增后三个并重调了旧主题的对比度与和谐度。
- **事实** 主题生成器（daisyui.com/theme-generator/）：可调 9 组颜色、radius（box/field/selector）、depth/noise、xs–xl 缩放与 field/selector 基准、border、color-scheme，输出 `@plugin "daisyui/theme" { … }`；官方称带"新的调色板生成算法"。
- **事实** 官方用色规则（llms.txt）：大部分表面用 `base-*`；`primary` 只给页面最重要的一个元素；不要用 `dark:` 搭配 daisyUI 颜色；避免固定 Tailwind 色（`red-500`）做语义色，暗色主题下不可读。
- **推断** 成对令牌比 shadcn 的扁平语义名更防呆（每个填充色自带承诺前景）。纸墨仪只有赭石一个强调色，`secondary/accent/neutral` 可舍；应取"三级表面 + 成对前景 + 状态四色"的结构。

## 5. 排版体系

- **事实** daisyUI 5 不定义字体令牌：主题变量里没有 font-family（v5 移除了 Cyberpunk/Wireframe 的默认自定义字体）；字体交给 Tailwind，组件 CSS 只引用 `--default-font-family`/`--font-mono`（prose、kbd 等），不加载任何字体资源。
- **事实** 组件内字号阶梯（实测 CSS）：控件与正文基线 `0.875rem`（14px）——btn 为 14px/600、`gap .375rem`、`padding-inline 1rem`；input 最小字号 14px；table 14px；menu 五档 11/12/14/18/22px（md 14px，行 padding-block .375rem / padding-inline .75rem）。
- **事实** `card-title` 默认 `1.125rem`（18px）/ 600 / `display:flex` / `gap .5rem`，随 card 尺寸档变（实测 xs .875rem、md 1.125rem、xl 1.375rem）；`card-body` 五档 padding .5/1/1.5/2/2.5rem、font-size .6875/.75/.875/1/1.125rem、gap .5rem；默认 md = padding 24px / 14px 字。
- **推断** 这是"组件内相对阶梯"而非全局 type scale；字重几乎只用 400 与 600。对自绘系统的启示：字号绑定在组件组上（卡片一套、列表行一套），比一张全局字号表更抗漂移。

## 6. 组件语法

- **事实** 规模：官网组件页与 `llms.txt` 列 **68 个组件**，npm 包内 61 个 component CSS 文件（Accordion=`collapse`，Pagination 复用 `join`+`btn` 等）。分类：Actions 6、Data display 19、Navigation 9、Feedback 7、Data input 15、Layout 8、Mockup 4。v5 新增 8 个：List、Status、Fieldset、Label、Filter、Calendar、Validator、Dock。
- **事实** 命名语法 `[component] + 部件类(-part) + 修饰类`，层级最多两层：
  - 部件：`card-body`/`card-title`/`card-actions`、`collapse-title`/`collapse-content`、`modal-box`/`modal-action`/`modal-backdrop`、`drawer-toggle`/`drawer-content`/`drawer-side`/`drawer-overlay`、`dropdown-content`、`menu-title`、`tab-content`、`stat-value`、`timeline-middle`…
  - 样式修饰：`-outline`、`-dash`、`-soft`、`-ghost`、`-link`（btn/badge/alert）；`card-border`、`card-dash`、`card-side`、`image-full`。
  - 颜色修饰：`-primary/-secondary/-accent/-neutral/-info/-success/-warning/-error` 几乎每个交互组件全套。
  - 行为/状态：`btn-active`、`btn-disabled`（需配 `tabindex="-1" role="button" aria-disabled="true"`）、`menu-active`、`tab-active`、`modal-open`、`collapse-open`、`swap-active`、`loading`。
  - 尺寸修饰：`-xs/-sm/-md/-lg/-xl`；扩展修饰 `btn-wide/btn-block/btn-square/btn-circle`。
- **事实** 组合原语：`join` + `join-item`（把按钮/输入拼成一体，取代 v4 的 `btn-group`/`input-group`；分页 = join + btn）；`indicator` + `indicator-item`（角标/状态点叠放，默认右上）；另有 `stack`、`swap`、`divider`、`avatar-group`、`drawer`。数据展示：`list` + `list-row`（+`list-col-wrap`/`list-col-grow`）、`menu`（`menu-title`/`menu-dropdown`）、`stats`/`stat`、`status`。
- **事实** 静态配方（实测 CSS）：`btn` 裸类 = base-200 底 + 描边 + 阴影；`btn-soft` = 8% 主题色混入 base-100 作底、文字用主题色；`btn-outline`/`btn-dash` 透明底 + 同色实/虚线描边；`btn-ghost` 全透明、hover 叠 10% 前景；`btn-link` 透明 + 下划线；禁用 = 前景 base-content 20% + 透明底 + 无阴影。
- **推断** 这是"组件 × 修饰"的笛卡尔积，枚举极少而组合极多；映射到自绘 View 即 `draw(state, style, color, size)` 四元组，配方表驱动。

## 7. 动效规律

- **事实** 短而统一：btn `transition-property: color, background-color, border-color, box-shadow, transform; duration .2s; cubic-bezier(0,0,.2,1)`；toggle `background-color .1s, translate .2s, inset-inline-start .2s`；rating `animation .25s ease-out` + `transition: scale .2s`；skeleton `1.8s ease-in-out infinite`；menu-paged 翻页 `delay 60ms / .2s cubic-bezier(0,0,.2,1)`。
- **事实** 按压反馈：v5 删除了 v4 的 `--animation-btn`/`--btn-focus-scale` 变量，不再缩放；active 改为底色混 5% 黑、描边混 7% 黑、撤掉阴影与内高光、`translate: 0 .5px`（"下沉半像素"）；`aria-pressed=true`/`btn-active`/`aria-checked=true` 时不触发按压样式。hover 混 7% 黑且只在 `@media (hover:hover)` 下生效。
- **事实** `theme-controller` 切主题是瞬时的，没有过渡动画。
- **事实** 减少动态效果：5.8.0 起批量加 `prefers-reduced-motion` 门控；5.8.3 完整 CSS 实测 381 处 `no-preference` 门控、26 处 `reduce` 分支；但核心 `.btn` 的 0.2s transition 未加门控（button.css 中 0 处），属部分覆盖。
- **推断** "200ms + cubic-bezier(0,0,.2,1) + 下沉 1px 替代 scale"是低眩晕、低成本的按压配方，与我们 140–180ms 按压同一量级；`--depth` 把"有没有阴影/位移"做成主题开关，很契合"减少动态效果即降级为即时"的思路。

## 8. 信息密度与信息架构

- **事实** 默认密度中等偏松：btn md 40px 高 / 14px 600；input 40px；card md 内边距 24px、14px 字、gap 8px、标题 18px；menu md 行约 32–36px。xs 档可到 btn 24px、card padding 8px + 11px 字。
- **事实** 三个密度旋钮：组件 size 档（局部）、主题级 `--size-field/--size-selector` 基准（全局）、`compact` 类替换（v5：`card-compact`→`card-sm`，`timeline-compact`，`menu-xs`）。
- **事实** 不提供"设置页"模板，只给积木：Navbar/Drawer/Footer/Dock + Card/List/Menu/Stat/Table/Fieldset 拼装；表单行 = `fieldset` + `label` + 控件 + `validator-hint`；列表行 = `list-row`（第二个子元素自动占满剩余宽度，`list-col-wrap` 换行）。
- **推断** 它的 md 控件 40px 与纸墨仪按钮 40dp、分段 30dp 同量级，但行密度（menu md ~32–36px）远低于我们 56–62dp 的整行可点行高；对 411dp 触屏，我们的行高更合适，daisyUI 的 card-md 24px 内边距可作卡片留白上限参考。

## 9. 可访问性

- **事实（官方立场）** 原生语义优先：官方称不用 `div/span` + role 模拟原生元素；modal 推荐 `<dialog>`、下拉用 `<details>`/Popover API、toggle 用原生 checkbox、rating 用原生 radio；示例故意省略 `alt`/`aria-label` 以让编辑器提醒调用者补全。
- **事实（组件级 ARIA，llms.txt）** alert 用 `role="alert"`；radial-progress 用 `role="progressbar"` + `aria-valuenow`；countdown 用 `aria-live="polite"` + `aria-label`；class 禁用时必须 `tabindex="-1" role="button" aria-disabled="true"`；焦点环 `outline-offset: 2px`。
- **事实（官方修补）** 5.7.49–5.8.0 集中修了 forced-colors（Windows 高对比）下 divider/loading/progress/rating/timeline/checkbox 的可见性，并加 reduced-motion 门控。
- **社区（#4922，2026-12-10，open）** `.input/.select/.textarea/.file-input/.checkbox/.radio` 边框用 `--color-base-content` 20% 透明 → 对 base-100 仅 **1.53:1（亮）/ 1.87:1（暗）**，低于 WCAG 1.4.11 的 3:1；50% 才达 3.38 / 4.74。
- **社区（#4858，open）** `.menu-title`（40% 透明）2.52:1 亮 / 3.59:1 暗；未激活 `.tab`（50%）3.40:1 亮；`thead/tfoot` 用 `base-content/60`，35 个主题中 15 个低于 4.5:1（最差 retro 2.98、silk 3.04、winter 3.05）。
- **社区（#4708，2026-08-27 开，2026-09-24 以 not planned 关闭）** 审计得 35 个主题中 19 个共 40 对颜色/前景落在 3:1–4.5:1（含亮/暗的 `btn-secondary` 3.05）；仓库 `contrast.test.js` 的底线是 **3:1**（大字标准），而 btn 是 14px/600（正文标准需 4.5:1）。作者回应 "WCAG is an outdated formula"，建议用主题生成器自调；报告者反驳同一配色在 APCA 下同样不达标。
- **社区（第三方）** CSS-only checkbox modal 不困焦点，键盘交互与 `aria-expanded` 等仍需自备 JS/ARIA。
- **推断** daisyUI 的 AA 不是默认保证，而是"可调到位"；其 3:1 自动测试底线恰是纸墨仪不能接受的。可借"成对令牌 + 生成期对比度检测"的流程，不借默认值。

## 10. 反模式

- **事实（官方文档明令）**：不要 utility-only 也不要 component-only；要定制就叠加 utility，而非重写组件内部 CSS；`!` 仅最后手段。不要 `dark:` 配 daisyUI 颜色；不要用固定 Tailwind 色当语义色；不要在 `base-*` 背景上乱配 Tailwind 文本色；不要无必要地写 `bg-base-100 text-base-content`；不要默认加自定义字体；同一组件不要叠多档 size；一个 alert 只取一个样式 + 一个颜色 + 一个方向；无必要时不用 CDN。
- **事实（v5 破坏性变更，迁移即踩坑）**：变量全体改名（`--b1`→`--color-base-100`、`--rounded-box`→`--radius-box`、`--rounded-btn`/`--tab-radius`→`--radius-field`、`--rounded-badge`→`--radius-selector`、`--border-btn`→`--border`）；类名改名 `btn-group`/`input-group`→`join`、`card-compact`→`card-sm`、`btm-nav*`→`dock*`、`form-control`→`fieldset`、avatar `online`→`avatar-online`；删除 `artboard`、`mask-parallelogram`、`--animation-btn`。
- **推断（体系性代价）**：默认对比度不达 AA（§9）；强绑定 Tailwind 4 + 原生 `:has()`（theme-controller 需 Chrome 105+/Safari 15.4+/Firefox 121+）；单一维护者的 bus factor；默认 look（圆角 + depth 阴影 + 轻噪点）辨识度高，直接用默认主题容易"一看就是 daisyUI"。

## 11. 工程代价

- **事实** 纯 CSS：0 运行时依赖、0 JS；npm 5.8.3 包 `dependencies: null`、345 文件、unpacked 2.90 MB（v5.0 发布说明称安装体积由 4.7 MB 降至 1.8 MB）；MIT；ESM 兼容。
- **事实** 体积：v5 发布说明称 CDN `daisyui.css` 压缩后 34 kB（v5.0 口径）。本次对 5.8.3 实测：完整 CDN 文件 1,182,543 B 原始、jsDelivr Brotli 42,437 B、`gzip -9` 66,994 B；走 Tailwind 构建只输出用到的类，远小于此；另有 per-component 微文件（如 `components/toggle.css`）与 `chunks.css`。
- **事实** 主题可移植性极高：一个主题 = 20 个 `--color-*` + 8 个形状/效果变量（`--radius-box/field/selector`、`--size-field/selector`、`--border`、`--depth`、`--noise`），共 **28 个 CSS 自定义属性**；复制 28 行即可跨项目复用；`root` 可把变量限定到任意选择器（Shadow DOM/微前端）。
- **事实** 耦合与分发：仅 Tailwind CSS 4（CSS-first 配置），无 `tailwind.config.js`；框架无关；CDN 单文件 + 35 个主题文件 + `llms.txt`；另有模板、Figma 库、Blueprint MCP 等商业配套。
- **推断** 对 Android 自绘项目，可移植的是"28 变量主题 schema"而不是 CSS 本身；其 0 JS/单文件/可裁剪的思路与"不引入 AndroidX、APK 百 KB 级"的工程红线同构。

## 12. 审美取向

- **一句话气质**：温和、圆润、带一点玩具感的"通用起点"UI——方便被改成任何品牌，自己本身不强烈表态。
- **3 个关键词**：圆润柔和（soft & rounded）、微立体触感（depth/noise）、可换肤（theme-first）。
- **一眼认出的形式特征**：`btn`/`card`/`badge`/`toggle` 这样"组件 + 修饰"的类名串；统一的 1px 描边与 0.25rem 基准圆角；默认 `--depth: 1` 带来的 1px 内高光 + 底阴影"轻凸"按钮；`data-theme` 属性与 cupcake/dracula/cyberpunk 等 35 套命名主题；`base-100/200/300` 三级表面 + 成对的 `-content` 前景色。
- **推断** 与纸墨仪的气质有距离：daisyUI 偏 web 卡片/玩具感，纸墨仪偏印刷纸感；可取的是 shape token 的纪律与成对配色，而非它的 look。

## 对下滑快捷键设置页的可借鉴清单（推断）

> 以下 7 条均为研究者推断，落到 `ui/Palette.java`、`ui/Ui.java` 与各 `*View.java`；每条给出 借什么 / 怎么落 / 风险。

1. **按角色分桶的 shape 令牌（radius-box / field / selector + size 基准 + border + depth + noise）**
   - 借什么：daisyUI 把圆角、尺寸基准、描边、深度、噪点从组件里抽出来做成 8 个主题变量，按"容器/控件/选择器"分桶。
   - 怎么落：在 `Palette.java` 现有 17 个色令牌旁补一组 `shape` 字段：`radiusBox`（卡片 20dp）、`radiusField`（按钮/分段 10dp）、`radiusSelector`（开关胶囊）、`sizeField`（8dp 基准）、`sizeSelector`（4dp 基准）、`borderWidth`（1dp）、`depth`（1/0）、`noise`（0/1，可先恒 0）；所有 View 只读这些字段，删掉各自硬编码的 20/10/12dp；`PaletteTest` 增加亮暗主题 shape 一致性断言。
   - 风险：若再照搬 `--color-*` 等英文名会与现有 shadcn 语义名双轨；只吸收"按角色分桶 + 基准×乘数"的结构，不改现有令牌命名。改动面覆盖全部自绘 View，需一次性替换并真机回归。

2. **尺寸刻度：xs–xl 五档 + 两条基准的乘数表**
   - 借什么：field 档 = 基准 × 6/8/10/12/14（24/32/40/48/56px），selector 档 = 基准 × 4/5/6/7/8（16–32px）；默认 md 40px 控件，五档之外不发明新尺寸；可整体调基准做字号缩放。
   - 怎么落：在 `Ui.java` 写 `fieldSize(step)` 与 `selectorSize(step)` 两个纯函数（field 基准 8dp：3/4/5/6/7 倍 → 24/32/40/48/56dp，恰好覆盖现有按钮 40dp；分段 30dp 归入 selector 档或新增一档 30dp 需登记）；行高改为 `fieldSize(md) + 2×rowPadding` 推导，替代写死的 56–62dp；字体缩放时只改基准。
   - 风险：现有 56–62dp 行高与 30dp 分段是真机调过的触控尺寸，纯套 5 档可能把行压到 56dp 下限；必须保留"整行可点"保证点击区 ≥48dp 等效，并在 `PaletteTest` 里锁死最小档位。

3. **成对前景令牌 + 把对比度测试底线设为 4.5:1（而非 daisyUI 的 3:1）**
   - 借什么：每个填充色自带 `-content` 承诺前景可读；主题生成器对每对颜色做对比度校验。同时吸取 #4708 教训：daisyUI 测试底线 3:1（大字标准）放过了 19/35 个主题的 40 对按钮配色。
   - 怎么落：把 `primaryFg` 的模式推广为 `onPrimary/onSuccess/onWarning/onDanger/onMuted` 五对；`PaletteTest` 用"填充色 × 对应前景"枚举断言 ≥4.5:1（正文配对 ≥7:1），并加反例断言：任何 14sp/600 的文字前景对不得只按 3:1 通过。
   - 风险：低。唯一成本是令牌数量上升、测试枚举变长；注意别把 daisyUI 的 3:1 底线带进来。

4. **描边/轨道等"必要边界"按 WCAG 1.4.11 补 3:1 检查**
   - 借什么：daisyUI #4922 的失败模式——输入框/复选/单选边框只有 1.53:1；#4858 的 `menu-title` 40% 透明只有 2.52:1。实测纸墨仪 `toggleOff` 亮色 `#D4CFC5` 对 card `#FEFDFB` 恰为 **1.53:1**（对 bg 1.40:1），暗色 `#2D333C` 对 card 仅 **1.41:1**，与 daisyUI 的边框问题同构；`border` 对 bg 也仅 1.23/1.43:1。
   - 怎么落：把关闭态开关轨道、分段轨道、未选中控件的边界色从 `toggleOff` 中拆出并提到对相邻表面 ≥3:1（亮色约需 #8A8177 一级的灰，暗色约需 #6B7480 一级）；卡片装饰描边可豁免（非必要边界），但控件边界必须过；`PaletteTest` 增加 3 条"控件边界 ≥3:1"断言（亮/暗 × toggleTrack、segmentTrack、switchThumb）。
   - 风险：关闭态开关变深会改变"纸墨"的轻盈观感；需在真机亮/暗各截图确认，且作为新增契约不破坏现有 9 组对比度契约。

5. **`--depth` 驱动的"按压下沉 1px"替代缩放**
   - 借什么：depth=0/1 统一开关阴影/内高光/按压位移；btn 按下 = 底色混 5% 黑 + 描边混 7% + 撤阴影 + `translate: 0 .5px`，v5 已删掉缩放反馈；hover 只在 `(hover:hover)` 下生效。
   - 怎么落：`Palette` 加 `depth`；`PillButton`/`ToggleRow`/`SegmentedRow`/`ActionRow` 按下一律改为"叠 5% 墨（亮）/ 8% 白（暗，对应现有）+ 取消亮色 1.5dp 投影 + 下移 1dp"，时长沿用 140–180ms；depth=0 时（投影关）只保留叠色；触屏无 hover，直接省略该分支。绘制时在 `onDraw` 用已缓存的 float 偏移，不新建对象。
   - 风险：纸墨仪亮色卡片有 1.5dp 投影，按下撤投影会有 1dp 级跳动；需把位移与阴影一起做过渡（现有 `ValueAnimator` 即可），且离屏时停止。

6. **把交互控件写成 `draw(state, style, color, size)` 纯配方表**
   - 借什么：daisyUI 的状态/样式/颜色/尺寸是正交修饰键，配方静态（如 `soft` = 8% 主题色混 base-100 底 + 主题色文字；`disabled` = 20% 前景 + 透明底 + 无阴影），不依赖任何运行时库。
   - 怎么落：在 `ui/` 新增一个 `StyleSpec`（不可变记录：state ∈ normal/pressed/selected/disabled，style ∈ solid/soft/outline/ghost，color ∈ primary/neutral/danger，size ∈ xs–xl），`ToggleRow`/`SegmentedRow`/`PillButton`/`ActionRow` 的配色全部查同一张静态配方表；禁用态统一走 20% 前景而非另调灰；只登记实际用到的 6–8 个组合（如 solid-primary、soft-primary、outline-neutral、ghost-neutral、disabled），其余由测试禁止引用。
   - 风险：四维笛卡尔积会膨胀绘制分支与测试矩阵；限定为枚举白名单可避免；引入新 Java 类会让 APK 略增（当前 105 KB，仍应保持百 KB 级）。

7. **主题 = 整表可替换对象，切换瞬时且可持久（theme-controller 的启发）**
   - 借什么：daisyUI 用 `data-theme` 属性 + 纯 CSS 瞬时生效，持久化交给外层；主题是可命名、可整表替换、可嵌套作用域的。
   - 怎么落：把 `Palette` 收敛为 `Theme.LIGHT / Theme.DARK / Theme.AUTO` 三张完整的 28 令牌表（含上条的 shape 与按压叠色字段），`Themed` 接口只接收 `Theme`；「外观（自动/浅色/深色）」切换保持无动画瞬时完成；状态栏/导航栏色也从同一张表派生，未来加"高对比/单色"主题零改 View。
   - 风险：现有亮暗按压叠色不对称（亮 5% 墨 / 暗 8% 白），必须把"按压叠色"也做成每主题字段，否则新主题会继承错配；低风险。
