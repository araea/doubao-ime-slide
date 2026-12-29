# TDesign 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | TDesign（腾讯企业级设计体系） |
| 维护方 | 腾讯 Tencent（内部开源协同委员会孵化，2021-12-28 正式开源，MIT） |
| 官方地址 | https://tdesign.tencent.com/ · https://github.com/Tencent/tdesign |
| 研究日期 | 2026-12-28（适配版本：tdesign-mobile-vue 1.17.3 · tdesign-vue-next 1.21.1 · tdesign-common `develop`） |
| 证据等级 | **A** 源码/仓库直读 · **B** 官网/权威转述（经搜索摘要核对） · **C** 推断（逐条括注） |
| 研究对象 | TDesign 桌面端 + 移动端 + Design Token，用于「下滑快捷键」设置页新设计系统的跨体系综合 |

## 0. 证据口径

- **A（本次直读）**：`Tencent/tdesign-common@develop` 的 `style/mobile/theme/*.less`、`style/web/theme/*.less`、`style/mobile/_variables.less`、组件 `_var.less`、`docs/mobile|web/overview.md`、`docs/mobile/_design/*.md`、`docs/dark-mode.md`；`tdesign-mobile-vue`、`tdesign-vue-next` 仓库源码与 API 文档；`tdesign/docs/introduce_zh-CN.md`；npm registry 与 GitHub 仓库页。
- **B（未直连）**：`tdesign.tencent.com/design/{values,layout,fonts,motion,dark}` 正文（官网为 SPA，WebFetch 只返回标题，正文经搜索摘要核对）。**C**：本文推断；对比度除注明外均由本次按 WCAG 2.x 公式对 A 级色值**复算**。

## 1. 身份与定位

- 定位：腾讯企业级设计体系；把内部多年设计经验沉淀为「统一价值观 + 设计指南 + 多端组件库 + 设计资产」，**多端一致、跨技术栈 API 一致**是核心卖点（A：`introduce_zh-CN.md`）。
- 起源：2019 年成立开源协同委员会整合各自割裂的内部组件库（B），2021-12-28 正式开源（B）；官方称关闭 1k+ Issue、5k+ 次 CR、保持每周迭代（A：`introduce_zh-CN.md`）。
- 覆盖面（A）：桌面 `tdesign-vue`（Vue 2）、`tdesign-vue-next`（Vue 3，已含 `packages/mobile-components`）、`tdesign-react`；移动 `tdesign-mobile-vue`（已迁移至 vue-next monorepo）、`tdesign-mobile-react`、`tdesign-miniprogram`（含 Uniapp）、`tdesign-flutter`；共享 `tdesign-icons`、`tdesign-common`；另有 Starter Kit、Figma/Sketch/Axure/XD 资源与主题生成器。
- 产品特性三条（A）：**完整**（全技术栈 + 全设计工具）、**一致**（设计语言 + 跨栈 API/产物一致）、**易用**（通用指南 + Design Token 扩展 + Starter）。

| 包 | 最新版（2026-12-28 查 npm） | 最近发布 | 版本数 | 仓库 star |
| :--- | :--- | :--- | ---: | ---: |
| tdesign-vue-next | 1.21.1 | 2026-12-08 | 342 | 2.2k |
| tdesign-react | 1.19.1 | 2026-12-17 | 399 | 995 |
| tdesign-mobile-vue | 1.17.3 | 2026-11-30 | 138 | 443（已迁移） |
| tdesign-mobile-react | 1.0.1 | 2026-11-23 | 45 | — |
| tdesign-miniprogram | 1.18.1 | 2026-12-10 | 181 | 1.8k |
| 主仓库 tdesign | — | — | — | 4.2k / 352 fork |

- 结论（C）：多端覆盖最全的国产体系之一，移动端主线是「移动 Web + 小程序 + Flutter」，**没有原生 Android View 实现**；发版活跃（桌面/小程序 2026-12 仍有新版），适合作为 token 与交互语法参照，而非代码依赖。

## 2. 设计哲学与核心理念

1. **包容（Inclusiveness）**：兼容并蓄、以人为本；在繁杂业务场景中找共性，为不同产品保留定制空间（B：values 页）。
2. **多元（Diversity）**：森罗万象、不设边界；多技术栈、多业务类型、多端并存（B）。
3. **进化（Evolution）**：随技术、体验、设计趋势持续演进，内核坚定（B）。
4. **连接（Connect）**：源自腾讯「连接一切」，连接用户、企业、生态，开放共享资产（B）。
5. **完整 · 一致 · 易用**：上述价值观在产品层的三条落点（A）。
6. **开放协同**：内源式协作，方案、组件设计、API 制定全程公开，平等、公开、严格（A：`introduce_zh-CN.md`）。

- 落地观察（A→C）：价值观偏「组织与生态」，不直接指导界面判断；真正的操作规则藏在设计指南（8px 网格、字号 +8 行高、两档字重）与组件设计指南的「推荐/慎用」图例里。界面风格是**中性、克制、低装饰**：平铺容器 + 细线 + 语义色，动效短而功能化。

## 3. 度量体系（Design Token）

**移动端**（A：`style/mobile/theme`）：

| 类别 | Token / 取值 |
| :--- | :--- |
| spacing | `--td-spacer: 8px`，步进 12 / 16 / 24 / 32 / 48 / 80（无 4px 档） |
| radius | small 3 · default 6 · large 9 · extraLarge 12 · round 999 · circle 50%（px） |
| shadow | `--td-shadow-1..3` 各为三层叠加（接触影 + 中距 + 远距柔影），light 最高 12% 黑、dark 最高 20% 黑；另有 inset 0.5px 内描边 token |
| z-index | overlay 1000 · popup/popover 1500 · dropdown 1600 · toast 2000 · loading 3500 · message 5000 |
| 组件尺寸 | 不设通用 `comp-size`，按组件定义：Button 高 28 / 32 / 40 / 48 × 水平 padding 8 / 12 / 16 / 20、圆角 6；Switch 39×24 / 45×28 / 52×32，滑块 18 / 22 / 26；Cell padding 16×16；Navbar 48；CellGroup 标题行高 45 |

**桌面端**（A：`style/web/theme/_size.less`、`_radius.less`）：

| 类别 | 取值（px） |
| :--- | :--- |
| size 基础阶 | 2, 4, 6, 8, 12, 16, 20, 24, 28, 32, 36, 40, 48, 56, 64, 72（`--td-size-1..16`） |
| comp-size | xxxs 16 · xxs 20 · xs 24 · s 28 · m 32 · l 36 · xl 40 · xxl 48 · xxxl 56 · xxxxl 64 · xxxxxl 72 |
| comp-padding | LR：xxs 2 · xs 4 · s 8 · m 12 · l 16 · xl 24 · xxl 32；TB 同阶；comp-margin xxs 2 … xxxxl 40；pop-padding 4 … 16 |
| radius | small 2 · default 3 · medium 6 · large 9 · extraLarge 12 · round 999 |

- **8px 栅格**（B：`design/layout`）：网格基数 8px；间距在 8 的倍数上增加 **4、12** 两档小间距；栅格 gutter 16、安全边距 24；断点 sm 768 / md 992 / lg 1200；侧边栏展开 232、收起 64。
- 观察（C）：粒度 = 2px 微调 + 8px 节奏 + 4px 半档；移动端靠组件自带尺寸表（Button 四档、Switch 三档），桌面端才用通用 `comp-size` 阶梯。

## 4. 色彩与表面

- **品牌色**：light `--td-brand-color: --td-brand-color-7` = **#0052d9**；dark 改用 `--td-brand-color-8` = **#4582e6**（A）。
- **色阶与功能色**（A）：brand / warning / error / success 各 10 阶（1 最浅 → 10 最深；dark 阶序反向提亮），gray 14 阶（#f3f3f3 → #181818）；功能色 light warning-5 #e37318 · error-6 #d54941 · success-5 #2ba471，dark warning-5 #cf6e2d · error-6 #c64751 · success-5 #059465。
- **语义 token**（`--td-*`）（A）：

| 语义 | Light | Dark |
| :--- | :--- | :--- |
| `--td-bg-color-page` | gray-1 `#f3f3f3` | gray-14 `#181818` |
| `--td-bg-color-container` | white `#fff` | gray-13 `#242424` |
| `--td-bg-color-secondarycontainer` | gray-1 `#f3f3f3` | gray-12 `#2c2c2c` |
| `--td-bg-color-component` | gray-3 `#e8e8e8` | gray-11 `#393939` |
| `--td-text-color-primary` | `rgba(0,0,0,.9)` | `rgba(255,255,255,.9)` |
| `--td-text-color-secondary` | `rgba(0,0,0,.6)` | `rgba(255,255,255,.55)` |
| `--td-text-color-placeholder` | `rgba(0,0,0,.4)` | `rgba(255,255,255,.35)` |
| `--td-text-color-disabled` | `rgba(0,0,0,.26)` | `rgba(255,255,255,.22)` |
| `--td-component-stroke` / `border-level-2` | gray-3 `#e8e8e8` / gray-4 `#ddd` | gray-11 `#393939` / gray-9 `#5e5e5e` |
| `--td-mask-active` | `rgba(0,0,0,.6)` | `rgba(0,0,0,.4)` |

- **状态族**：每个语义色派生 `focus / active / disabled / light / light-active`，桌面另有 `hover`；如 light `brand-active = brand-8`、`brand-disabled = brand-3`、`brand-light = brand-1`、`brand-focus = brand-2`（桌面；移动端为 brand-1）（A）。
- **暗色机制**：所有颜色均为 CSS Variables；`<html theme-mode="dark">` 或 `.dark` 类切换两套 `:root`；暗色是独立手调色阶，不是自动反转（A：`docs/dark-mode.md`）。
- **表面语法**（A + C）：亮色灰页底 `#f3f3f3` 上放白容器；暗色 `#181818` 上放 `#242424`，嵌套再抬到 `#2c2c2c` / `#393939`；主体靠底色分层 + 细描边，**投影只给浮层**（shadow-1/2/3 对应下层/中层/顶层）；无毛玻璃、渐变、纹理。
- **与「纸墨仪」对照**（C）：TDesign 是冷灰 + 品牌蓝，全套 sRGB 十六进制与透明度；「纸墨仪」的暖纸 / 墨 / 赭石是温度化叙事，两者只在「语义命名」层可对接。

## 5. 排版体系

- **字体栈**（A）：`--td-font-family: PingFang SC, Microsoft YaHei, Arial Regular`，`--td-font-family-medium` 同栈。无自有品牌字、不打包 webfont，依赖系统字体。
- **字重**（A）：只有 400 与 600 两档；mark / title / headline / display 全部 600，body / link 常规（B 亦称官方只定义 Regular 与 Semibold）。
- **字号 / 行高**（A：`style/mobile/theme/_font.less`，单位 px）：

| 类别 | 档位（字号/行高） |
| :--- | :--- |
| body | 10/16（extraSmall，仅移动端） · 12/20 · **14/22（基准）** · 16/24 |
| title（600） | 14/22 · 16/24 · 18/26 · 20/28 |
| headline（600） | 24/32 · 28/36 · 36/44 |
| display（600） | 48/56 · 64/72 |
| mark（600） | 10/16 · 12/20 · 14/22 · 16/24 |
| link | 12/20 · 14/22 · 16/24 |

- **行高规则**（B：`design/fonts`）：`line-height = font-size + 8`（10px extraSmall 为 16，即 +6，是例外）。
- **组件里用法**（A）：Cell 标题 body-large 16/24、说明 body-medium 14/22；Navbar 标题 title-large 18/26；Button 文案 mark-large 16（medium/large）或 mark-medium 14（small/extra-small）；Form label body-large 16；CellGroup 标题 14px。
- 无 `letter-spacing` token、无数字等宽 token（A：缺省；中文不加字距，C：依赖系统字体默认）。判断（C）：基准正文 14px 比 Material/iOS 的 16–17sp 更紧凑，适合信息密集型移动 Web；直接放到 411dp 手机设置页会显小。

## 6. 组件语法

- **组件规模**（A：`docs/*/overview.md`）：移动端 63 个、5 类——基础 6（Button/Divider/Fab/Icon/Layout/Link）、导航 8（BackTop/Drawer/Indexes/Navbar/SideBar/Steps/TabBar/Tabs）、输入 17（Calendar/Cascader/CheckBox/ColorPicker/DateTimePicker/Form/Input/Picker/Radio/Rate/Search/Slider/Stepper/Switch/Textarea/TreeSelect/Upload）、数据展示 19（Avatar/Badge/Cell/Collapse/CountDown/Comment/Empty/Footer/Grid/Image/ImageViewer/List/Progress/Result/Skeleton/Sticky/Swiper/Table/Tag）、反馈 13（ActionSheet/Dialog/DropdownMenu/Guide/Loading/Message/NoticeBar/Overlay/Popover/Popup/PullDownRefresh/SwipeCell/Toast）。桌面端 67 个、6 类（基础 4 / 布局 4 / 导航 8 / 输入 20 / 数据展示 23 / 消息提醒 8）。
- **Button 的属性笛卡尔积**（A：API 文档）：

| 维度 | 移动端取值 | 桌面端取值 |
| :--- | :--- | :--- |
| theme | default / primary / danger / light | default / primary / danger / warning / success |
| variant | base / outline / dashed / text | base / outline / dashed / text |
| size | extra-small / small / medium / large | small / medium / large |
| shape / 其他 | rectangle / square / round / circle；block、ghost、icon、loading、disabled | shape 同左；其余同左 |

- **核心语法**：`theme`（语义）× `variant`（填充方式）× `size` × `state`（default / active / disabled / focus，桌面多 hover）。`theme=light` 是「浅品牌底 + 品牌字」的弱强调按钮；默认按钮（default）在亮色是**浅灰填充** `#e8e8e8` 而非描边（A：`button/_var.less`）。规则通过组件级 CSS 变量（`--td-button-*`，约 90 个）覆盖全局语义 token（A）。组件 API 名称与默认值跨栈对齐，但移动端与桌面端故意不同：移动端 Button 无 warning/success 主题，桌面端无 light 主题（A）。
- **设置 / 列表类构件语法**（A）：
  - `Cell`：左图标 + 标题（16）+ 说明（14，次文）+ 右侧 note/箭头；整行可点；组内分隔线左缩进 16px；`CellGroup` 带 45px 高灰底标题条。
  - `Form`：label 16，item 上下/左右 padding 16；`Navbar` 48px + 标题 18/26；`TabBar` 底部；`Popup` 默认圆角 12，支持 top/bottom/left/right/center。
  - 选择类：`Switch`（开启 = 品牌色，关闭 = 浅灰）、`Radio`（整行 16 padding）、`Checkbox`、`Slider`（轨道 4px，滑块 20）、`Stepper`；反馈类：`Toast`（居中、`mask-active` 半透明黑底、圆角 6、白字）、`Dialog`（居中确认）、`ActionSheet`（底部动作列表）。

## 7. 动效规律

- **时长 token**（A，桌面与移动端同值）：`--td-anim-duration-base: .2s` · `moderate: .24s` · `slow: .28s`。
- **缓动 token**（A）：标准 `cubic-bezier(0.38, 0, 0.24, 1)`；进入 `ease-out cubic-bezier(0, 0, 0.15, 1)`；退出 `ease-in cubic-bezier(0.82, 0, 1, 0.9)`。
- **组件级实测**（A）：Popup slide / fade 过渡 0.3s、fade-zoom 0.35s；Switch `transition: all .3s ease`；Toast opacity 300ms；Button `transition: all .3s`；桌面 Dialog 用 ease-out 进入、独立退出曲线。
- **动效原则**（B，设计文章转述）：三条原则「理解、聚焦、共情」；三种模式——空间关系变化用轴移动、内容共享用容器过渡、无逻辑递进用淡入淡出；总时长约 200ms 级，短而功能化、不做装饰动画。
- **缺口**（A）：`tdesign-common` 的 `style/` 与 `docs/` 中 **0 处** `prefers-reduced-motion`；移动 Web 组件自带过渡多为 0.3s，比本项目按压 140–180ms 慢。**曲线解读**（C）：标准曲线 `(0.38, 0, 0.24, 1)` 是「慢起—快中段—缓收」，比本项目 `(0.2, 0, 0, 1)` 启动更柔；ease-out `(0, 0, 0.15, 1)` 与 Material emphasized-decelerate 同族，适合进入与展开。

## 8. 信息密度与信息架构

- **两套密度**（A）：
  - 桌面中后台：12 栅格 + 8px 基线；标准画板 1440px、侧栏 232px（内容 1208px）、可收起 64px、992px 断点折叠；组件默认高度 32px（comp-size-m），紧凑档 24/28，宽松 40/48；内容区最大宽度建议 1688px（B）。高密度、表格/表单导向。
  - 移动 Web：单列；Navbar 48 → 分组标题条 45 → Cell 上下 16、左右 16，标题 16 + 说明 14；页面底 `#f3f3f3`、Cell 组白底；默认按钮高 40、大号 48、小号 32。
- **移动端设置页惯例**（A，综合 Cell/Form/Navbar/Popup 设计指南）：
  - 一屏 = Navbar + 若干 `CellGroup`（标题条 + 连续 Cell）；布尔项尾部放 Switch，枚举项尾部放箭头/值，点击进 Picker/Popup；危险操作用红色主题按钮 + Dialog 二次确认。
  - 任务流程用**底部 Popup**；筛选入口用右侧 Popup；重要决策用居中 Dialog；被动、无需操作的反馈用居中 Toast（30 字内）；需要关注的公告用 NoticeBar（不自动消失）。
  - 指南明示：Cell 作为入口不要承载过多内容、不要在一个 Cell 内再放其他操作；单选框不用于开关功能，应使用 Switch。
- 判断（C）：TDesign 移动端是「移动 Web 密度」（14px 正文、16px 页边距、整行可点 Cell、最小按钮 28px），比 Android 原生密度更紧、触摸目标更小；其 CellGroup 分组 + 尾部控件与 2.0 的「卡片 + 行」同构，可借分组与列表语义，尺寸须按 411dp 与 WCAG 2.2 重定。

## 9. 可访问性

- **官方承诺**（B）：暗色设计指南写明符合 **WCAG 2.0、正文对比度 ≥ 4.5:1（AA）**；色彩规范称中性色常用文字对比度 > 4.5。规范层有承诺，实测有缺口（见下表）。
- **对比度复算**（A 级色值，本次按 WCAG 2.x 公式计算）：

| 组合 | 对比度 | 判定 |
| :--- | ---: | :--- |
| light 次文 60% 黑 on 白 | 5.74 | 通过 AA（正文 90% 黑为 17.49） |
| light placeholder 40% 黑 on 白 | 2.85 | **不通过**（不可作正文级说明） |
| dark 正文 90% 白 on #242424 | 12.80 | 通过 |
| dark 次文 55% 白 on #242424 | 5.69 | 通过 AA |
| dark placeholder 35% 白 on #242424 | 3.16 | **不通过** |
| 白字 on light 品牌 #0052d9 | 6.54 | 通过 AA（未达 AAA 7:1） |
| 白字 on dark 品牌 #4582e6 | 3.76 | **不通过 AA 正文**（仅大号字 3:1） |
| dark 品牌字 #4582e6 on dark 容器 #242424 | 4.13 | **不通过 AA** |
| 白字 on light error #d54941 / warning #e37318 / success #2ba471 | 4.32 / 3.12 / 3.16 | 仅 error 接近 4.5；三者均不达 AA 正文 |
| dark 容器上 error #c64751 / warning #cf6e2d / success #059465 | 3.27 / 4.38 / 4.01 | 均不通过 AA 正文 |
| 分隔线 #e8e8e8 on 白；dark 描边 #393939 on #242424 | 1.23；1.34 | 仅装饰性分隔（非控件边界） |

- **触摸目标**（A）：组件高 28 / 32 / 40 / 48（Button）、Switch 高 28、Cell 整行可点；**未找到**官方最小热区数值或 iOS 44pt / Android 48dp 的硬性规范（C）。
- **键盘 / ARIA / 减少动态效果**（A）：`tdesign-mobile-vue` 源码中仅 Button 带 `aria-disabled`，Switch、Cell、Radio 无 `role`/`aria-*`；桌面端依赖组件库内置键盘支持（本轮未逐项核对）；`tdesign-common` 文档无独立无障碍章节；`style/` 与 `docs/` 无 `prefers-reduced-motion`。
- **结论**（C）：TDesign 的可访问性是「有对比度意识、缺系统化落地」——**不能照抄 token 数值来满足 WCAG 2.2 AA**；可借的是「色阶 + 语义分层」的命名结构，以及 placeholder / disabled / secondary 层级的明确区分。

## 10. 反模式

**官方设计指南明示**（A：`docs/mobile/_design/*.md` 推荐/慎用图例）：

| 组件 | 反模式 |
| :--- | :--- |
| Button | 同时使用多个主按钮；主次不分 |
| Cell | 作为入口却承载过多、过复杂内容；在一个单元格内再放其他操作 |
| Switch | 开关颜色与状态语义混淆；文案与开关状态不一致 |
| Radio | 用单选框开启/关闭某个功能（应使用 Switch） |
| Toast | 文案超过 30 字；与 Message / NoticeBar 选型错位 |
| Message | 同时堆叠多条消息通知；通知栏内按钮超过 1 个 |
| Dialog | 一个对话框内混用多种输入类组件；危险操作确认按钮文案不说明后果 |
| ActionSheet / Collapse / Fab | 操作项过多需滚动、用 icon 代替文字；嵌套折叠、用右箭头表示展开（会被误认为跳转）；遮挡重要内容、图标 + 文字超过 2–4 字 |

**体系层反模式**（C：由上文事实推导）：

- 把 placeholder（40% / 35% 透明度）或 disabled 文字当作说明文字——对比度 2.85 / 3.16，不满足 AA。
- 深色下沿用 `brand-8 #4582e6` 做实心按钮 + 白字（3.76），或做暗底上的品牌色文字（4.13）——均不满足 AA 正文。
- 用 28px 高的小号按钮 / 28px 高的 Switch 作为移动端唯一操作入口——小于 44/48dp 触摸目标。
- 把 14px 基准正文直接搬到原生设置页——411dp 上显小，Android 字体缩放后与 8px 网格脱节。
- 把 0.3s `transition: all` 用在按压反馈上（高频操作迟钝）；把浮层 `z-index 1500–5000` 的层级表搬进自绘 Canvas（Canvas 没有 z-index，层级应靠绘制顺序显式建模）。

## 11. 工程代价

- **token 承载**（A）：五类 Design Token（颜色、字体、圆角、阴影、尺寸）全部用 CSS Variables；全局 `:root` 定义色阶与语义，组件级 `--td-{component}-*` 再覆盖；主题切换 = 替换 CSS 变量或引入主题生成器导出的 CSS 文件；less 变量支持 `modifyVars` 做构建期定制（`docs/mobile/theme.md`）。
- **多端实现**（A）：桌面 3 栈 + 移动 5 栈，每端完整实现 60–80 个组件；共享层只有 `tdesign-common`（less 样式 + 工具函数）与 `tdesign-icons`，组件逻辑各写各的；`tdesign-mobile-vue` 并入 `tdesign-vue-next` monorepo 的 `packages/mobile-components`（82 个目录），降低分叉。
- **包体积**（A：npm unpacked，含 esm/lib/dist/源码，不等于业务打包体积）：tdesign-mobile-vue 59.1 MB / 6279 文件；tdesign-vue-next 69.0 MB / 8485；tdesign-react 54.8 MB / 9348；tdesign-vue 85.0 MB / 9652；tdesign-miniprogram 1.7 MB / 1195；tdesign-icons-vue-next 122.7 MB / 14298。官方 README 声明支持 tree-shaking。`tdesign-mobile-vue` 运行时依赖 9 个：dayjs、lodash-es、validator、sortablejs、tinycolor2、@vueuse/core、@babel/runtime、@use-gesture/vanilla、tdesign-icons-vue-next。
- **移植到自绘 Canvas（Java）的代价**（C）：
  - **可移植**：token 名 → `Palette` 静态常量（`int[]` 色阶 + 语义字段）；spacing / radius / font 表 → `dp()` 常量或数组；三套缓动 → `PathInterpolator(0.38f, 0f, 0.24f, 1f)` 等；对比度校验可加入 `PaletteTest`。
  - **不可直接移植**：CSS 变量级联（全局 → 语义 → 组件三层覆盖）在 Java 需扁平化为「语义字段 + 组件常量」，否则 token 爆炸；tokens 的 px 在移动 Web 里即逻辑像素，落到 Android 需按 dp/sp 换算；圆角、开关、滑块等组件尺寸要按 411dp 与最小触控区重写；暗色是独立色阶，切换主题要重建全部 `Paint` 颜色并让文字块缓存失效（现有 `Themed` / `Palette` 机制可承接）。**无原生实现**：没有 Android View / drawable / 资源可抄，只有数值与规则可借；图标来自 `tdesign-icons`（SVG 包），线条风格与现有 Lucide 线性图标不同源，不建议混用。

## 12. 审美取向

- **一句话气质**：克制、规整、亲和的「大厂工具底色」——蓝白灰 + 6px 圆角 + 细线分隔，把注意力留给内容与主操作。
- **三个关键词**：**中性**（#0052d9 单品牌蓝 + 14 级灰 + 低饱和语义色）、**秩序**（8px 网格、2px 半档、四档尺寸、字号 +8 行高）、**温和圆角**（3/6/9/12 圆角阶梯、胶囊开关、圆角按钮）。
- **一眼认出的形式特征**：
  1. 品牌蓝 `#0052d9` 实心主按钮（圆角 6）+ 浅灰 `#e8e8e8` 填充的次按钮（不是描边）+ 透明文字按钮；
  2. 亮色 `#f3f3f3` 页底 + 白容器 + `#e8e8e8` 细线；暗色 `#181818` / `#242424` / `#2c2c2c` / `#393939` 四层灰；
  3. 600 字重标题（14–20px）+ 14px 正文 + 透明度 60% 次文；
  4. 开关 45×28 胶囊、Cell 整行 16px 内边距 + 组标题灰条；浮层三层阴影、Toast 居中半透明黑底圆角 6。
- **与 2.0「纸墨仪」的关系**（C）：两者共享「语义令牌 + 亮暗双主题 + 轻描边卡片」骨架；TDesign 提供的是**中性冷色的度量与组件语法参照**，不是风格模板。可综合的是尺寸阶梯、状态族、Cell 语法与动效 token；应拒绝的是冷灰品牌气质、14px 基准密度与偏弱的对比度 / 无障碍数值。

## 13. 对下滑快捷键设置页的可借鉴清单

1. **三层语义令牌（色阶 → 语义 → 组件常量）**
   - 借什么：TDesign 的 `brand-1..10` 色阶 + `--td-bg-color-*` / `--td-text-color-*` / `--td-component-stroke` 语义层 + `--td-button-*` 组件层；每个语义色派生 active / disabled / light / focus 状态族。
   - 怎么落到自绘设置页：`Palette.java` 增加由现有赭石 OKLCH 生成的 `PRIMARY_SCALE`（亮暗各 4–5 阶，只留用到的）；语义字段保持现有 14 个，补 `primarySoft` / `onPrimarySoft`（对应 brand-light / brand-7）替换或别名化 `accentSoft` / `accentLine`，供映射键浅底与分段选中底使用；组件只读语义字段，不直读色阶；`PaletteTest` 锁定每对新增组合 ≥ 4.5:1。
   - 风险：自绘页只有约 20 个用色点，10 阶全量色阶属于「为体系而体系」；状态族的 disabled 档容易造出 < 3:1 的不可读组合，只允许用于不可点控件。
2. **8px 节奏 + 4/12 半档与四档尺寸阶梯**
   - 借什么：8px 基数、4/12 小间距、radius 3/6/9/12、Button 40 默认 / 48 大、Cell 16px 内边距、Switch 48×28 轨道。
   - 怎么落到自绘设置页：`Ui.java` 固化 `SPACE = {4, 8, 12, 16, 24, 32, 48}`；现有页面边距 16、卡片内边距 16、行高 56（=7×8）已对齐；把主按钮由 40dp 提到 48dp，开关由 42×25 改为 48×28（滑块 24dp），圆角由 20dp 收敛出 12dp 档用于分段 / 按钮 / 提示条；新增 `MetricsTest` 断言所有可点热区 ≥ 48dp。
   - 风险：改开关与圆角牵动 `CardLayout`、`ToggleRow`、`SegmentedRow` 的绘制与动画坐标；48dp 主按钮 + 48dp 开关会减少同屏信息（首屏要容下状态卡 + 键位图 + 4 行偏好）；绝不采用 TDesign 的 28/32 小号按钮。
3. **Cell 解剖：整行 + 左标题/说明 + 尾部控件 + 缩进分隔线**
   - 借什么：Cell 的结构语法（标题 + 说明次文 + 尾部控件右对齐 + 分隔线左缩进 16px + 整行可点）与 CellGroup 分组头。
   - 怎么落到自绘设置页：把偏好卡 4 行统一为 Cell 解剖——左侧 `行标题 14.5sp/500` + 可选 `说明 12–12.5sp mutedFg`，右侧尾部控件（开关 / 分段）固定对齐到卡片 16dp 内边距；行间分隔线改为从文字左缘起画（覆盖 `ToggleRow`、`SegmentedRow`）；`ActionRow`（使用说明 / 检查更新 / GitHub）保持尾部箭头；分组标签沿用现有 `SectionHeaderView`。
   - 风险：TDesign Cell 是 16/14 的移动 Web 字号，411dp 中英混排会挤压尾部开关；只借结构与分隔线规则，保留现有 14.5/12.5 字号；整行可点要避免和行内分段控件抢触摸（需保留分段自身的命中区）。
4. **「浅底弱强调」第三档按钮与状态族**
   - 借什么：`theme=light`（brand-1 底 + brand-7 字）的弱强调档，以及用 active 档而非常规叠色表达按压。
   - 怎么落到自绘设置页：`PillButton` 由主 / 次两档扩为主 / 弱强调 / 次三档：弱强调用于「重新查询」「复制诊断」等次级操作（亮色 `accentSoft` 底 + `primary` 字，暗色 `#37230E` 底 + `#E3A95E` 字）；按压态改用 `primary` 的 active 档替代现在的 5–8% 叠黑/叠白，使按压前后对比度可预测。
   - 风险：暗色下 TDesign 的 brand-1 `#1b2f51` + brand-8 `#4582e6` 只有 3.56:1，说明「浅底弱强调」在暗色最易翻车；赭石暗色本身已提亮，弱强调必须用暗底 + 亮赭字并进 `PaletteTest`。
5. **动效 token 化（3 曲线 × 3 时长）与「功能化动效」**
   - 借什么：`base 200 / moderate 240 / slow 280` 三档时长与 `(0.38, 0, 0.24, 1)` 标准曲线、`(0, 0, 0.15, 1)` 进入曲线；「短、功能化、无装饰」原则。
   - 怎么落到自绘设置页：`Ui.java` 把散落时长收敛为 `DUR_BASE=200`、`DUR_MOD=240`、`DUR_SLOW=280`：开关 / 分段 240、提示条 240、诊断展开 280（现 260）；按压保持 140–180ms 的 base 档并用现有快起曲线；进入类曲线用 `(0.38, 0, 0.24, 1)` 与 `(0.16, 1, 0.3, 1)` 做真机对比；键位「手指下滑」520ms 属内容演示，不进 token 档；**保留** `areAnimatorsEnabled()` 降级（TDesign 缺此项）。
   - 风险：TDesign 组件实测 0.3s `ease` 比现有按压慢，照搬会让高频轻点发黏；慢起曲线用于按压会显迟滞——按压不得改用标准曲线。
6. **对比度红线：拒绝 40%/35% placeholder 与暗色品牌白字**
   - 借什么：TDesign 的反面教训——placeholder 40% / 35%（2.85 / 3.16:1）不可承载说明文字；dark 品牌实心 + 白字 3.76:1 不达 AA；功能色作文字（3.12–4.38）不达 AA；同时借其语义分层来组织审计。
   - 怎么落到自绘设置页：承载信息的说明文字只用 `mutedFg`（现有 5.4 / 7.3:1），placeholder 级仅用于不可用态；`PaletteTest` 增加「禁止组合表」（primaryFg 只配 primary、mutedFg 不画在 muted 上、状态色不直接作正文色）；状态卡异常态只用状态色着 surface / 描边，文字仍用 `fg`，实施「图标 + 文字」双编码。
   - 风险：禁止组合表会与状态卡「异常时底色 / 描边轻微着色」的现有设计冲突，需把着色限定在 surface 层并单列例外；暗色新增的弱强调底色必须实测后再入表。
7. **反馈选型矩阵：Toast / Message / NoticeBar / Dialog / Popup / ActionSheet**
   - 借什么：被动短反馈用 Toast（≤30 字、自动消失）；需操作的用 Message；持续提醒用 NoticeBar；重要决策用 Dialog（危险操作按钮写明后果）；任务流程用底部 Popup；动作列表用 ActionSheet（不以 icon 替代文字）；Popup 默认圆角 12。
   - 怎么落到自绘设置页：现有 `SnackbarView`（反色胶囊、3.2s、可选操作）保留底部位置，文案硬限 30 字以内；`HelpSheet` 顶圆角由 20dp 收到 12–16dp（拖拽手柄已有）；「复制诊断 / 重新查询」结果走提示条而非 Dialog；仅对不可逆操作（如清除配置）引入居中 Dialog，按钮文案写明后果。
   - 风险：Toast 居中会遮住状态卡与键位图（本页核心内容），不可照搬；30 字上限可能截断中文诊断信息，应允许两行并延长停留或可点开。
8. **表面分层与「投影只给浮层」**
   - 借什么：亮色灰页底 + 白容器，暗色四层灰（#181818 / #242424 / #2c2c2c / #393939）；容器靠 1px `component-stroke` + 0.5px inset 描边，投影只给浮层（shadow-1/2/3 分别给下层 / 中层 / 顶层）；无毛玻璃。
   - 怎么落到自绘设置页：保留纸墨色相，把现有令牌映射为四层表面角色 `bg / card / muted / mutedActive`；为 `HelpSheet`、`SnackbarView` 定义两级浮层投影（暗色下提高不透明度），卡片维持 1px 描边 + 轻投影，不引入第三层阴影；遮罩沿用现有 `#73000000`。
   - 风险：自绘 Canvas 多层 `setShadowLayer` 会拖慢滚动（现滚动帧耗时 p99 为 5ms，余量有限），阴影只能留在浮层且需预烘焙或降级为纯描边；暗色四层灰与现有墨色层次接近，强行对齐需重做对比度契约。
