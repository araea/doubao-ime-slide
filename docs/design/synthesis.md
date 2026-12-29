# 跨体系综合：从 26 个设计体系到一套设计纲领

> 输入：[research/](research/README.md) 26 份档案（2026-12-28）。输出：[charter.md](charter.md)。
> 本文件只做一件事：把 26 个体系放在同一张桌子上比较，找出**共识不变量**、**结构性分歧**和**新体系必须自己回答的问题**，并记录每个取舍。

## 1. 比较维度

每份档案都按同一组问题采集，综合时归并为 9 个可比维度：

| 代号 | 维度 | 采集内容 |
| :--- | :--- | :--- |
| P | 哲学 | 官方原则 / 原话 / 核心隐喻 |
| M | 度量 | 网格基准、间距刻度、圆角阶梯、控件尺寸、层级/阴影 |
| C | 色彩 | 色彩模型、语义令牌分层、表面层级、暗色策略、对比度实测 |
| T | 排版 | 字族策略、字阶、行高/字距、数字排版、中文适配 |
| K | 组件语法 | 组件清单、variant/size、状态模型、组合方式 |
| A | 动效 | 时长、曲线、弹簧、编排、减少动态效果 |
| D | 密度与架构 | 每屏信息量、渐进披露、导航模式 |
| X | 可访问性 | 对比度门槛、焦点、读屏语义、触摸目标、动效偏好 |
| E | 工程代价 | 依赖体积、运行时、可移植性、自绘难度 |

## 2. 对照矩阵（摘要）

图例：● 强主张 / ◐ 有立场但不强 / ○ 无主张或明确不提供 / ⚠ 自身未达标（档案实测）。

| 体系 | P 关键词 | M 基准 | C 令牌分层 | T 字族 | K 状态模型 | A 时长档 | X 对比度 | E 运行时 |
| :--- | :--- | :---: | :---: | :--- | :--- | :--- | :---: | :---: |
| M3 Expressive | 表达性、形状语法 | 4dp | seed→role 三层 | Roboto Flex 可变 | state layer + shape morph | 弹簧 0.6/800 等 | AA 声明 | Compose 重 |
| Apple HIG | 8 原则、Liquid Glass | 8pt 惯例(B) | semantic 四级灰 | SF Pro / Dynamic Type 12 | 平台控件语义 | 可打断弹簧 | 4.5:1 原文 | SwiftUI 专有 |
| Fluent 2 | Calm、Layered | 4px | brand/neutral ramp → alias | Segoe UI Variable | appearance × size | 8 档 50–500ms + 9 曲线 | WCAG 2.1 AA | Griffel |
| Carbon | 2× Grid、单强调 | 8px 单位 | layer/field/text 语义 | IBM Plex productive/expressive | hover/active/readonly/invalid/warning | 6 档 + 双模动效 | AA | CSS 变量 |
| Spectrum S2 | rational/human/focused | 8px 几何级数 | 用途-属性-状态三层 | Adobe Clean | S/M/L/XL + 状态族 | 3 曲线，SC 自定义 130–220ms | AA 矩阵 | 54MB 解包 |
| GOV.UK | 一页一事、诚实 | 5px 刻度 | 固定色板，无暗色 | GDS Transport | error/inset/warning 语义组件 | 零动效 | AA 标杆 | 极轻 |
| shadcn/ui | 开放代码、可组合 | 4px | CSS 变量语义槽 | 中性无衬线 | data-state + CVA | 100–200ms | ⚠ muted 4.34 | 零依赖 |
| Radix UI | 无样式、可访问性第一 | 4px | 12 级色阶 | size 1–9 | data-state 枚举 | 100–120ms 微过渡 | AA | 0.5–1MB |
| Base UI | 行为与外观分离 | 无 | 无（data-* 输出） | 无 | 状态机 + data-* | two-phase style | 交给使用方 | 轻 |
| React Aria | 交互诚实 | S2 尺度 1.25 | 无 | 无 | press 状态机/keyboard modality | 可中断过渡 | ARIA 1.2 + APG | hooks 绑定 DOM |
| Ark UI | anatomy + 状态机 | 无 | data-scope/part 契约 | 无 | Zag 状态机 | presence 感知 | ARIA 内建 | 300KB gz |
| Mantine | 中性、系统化 | 4px | 10 色阶 + semantic | 系统字体 | variant × size | 200–250ms | ⚠ filled 3.56 | CSS-in-JS |
| MUI / Material UI | MD2 的 React 实现 | 8px | palette + tonalOffset | Roboto 13 档 | variant × color × size | 150–375ms，v9.1 reducedMotion | ⚠ 部分组件 | Emotion |
| Chakra v3 | 配方化、可换色 | 4px | semantic 8 槽 | Inter | recipe + slot recipe | 50–500ms | ⚠ fg.subtle 2.56 | Ark + Emotion |
| HeroUI v3 | 成品感、OKLCH 派生 | 8px 倍率 | OKLCH + color-mix | 系统 | variant × size | 150/100ms，按压 0.97 | ⚠ accent 3.59 | Tailwind |
| Ant Design | 确定性、自然 | 8 栅格/4 步进 | seed→map→alias | 系统 + 14px 正文 | variant orthogonal | 0.1/0.2/0.3s | ⚠ 默认多档 <4.5 | CSS-in-JS |
| Ant Design X | RICH、内容优先 | 继承 AntD | 别名 token | 对话排版 | 过程四态数据化 | 流式节奏 | 未建契约 | 19.9MB |
| daisyUI | 语义类名、换肤 | 形状三桶 | OKLCH 主题变量 | 由使用方 | 类名修饰 | 200ms | ⚠ 边框 1.53 | 纯 CSS |
| MICL | M3E 的纯 Web 实现 | 4px | tonal surface | 系统 | state layer | spatial/effects 双曲线 | ⚠ olivegreen 部分 | 纯 CSS |
| Vercel Geist | 黑白极简、边框优先 | 4px | 灰度 + accent | Geist Sans/Mono | variant × size | 150/200/300ms | ⚠ 默认边线 1.19 | CSS 变量 |
| Primer | 开发者密度 | 4px | 三主题语义 token | 系统 + Mona | variant × size | 100–500ms 五曲线 | AA 契约 | CSS 变量 |
| Polaris | 务实、商家任务 | 4px | 16 阶→226 语义 | Inter 450/550/650 | tone × variant | 100–500ms | WCAG 2.1 AA | tokens 包 |
| Atlassian | neutral-first | 4px | 四平面 + 10 色相 | Atlassian Sans | appearance | 0–600ms 共 91 个 | 三态主题 | CSS 变量 |
| Arco | 清晰、一致、韵律 | 8px 栅格 | 10 阶色板 + 语义 | 系统 | variant × size | 0.1–0.5s | ⚠ 多档 <4.5 | Less |
| Semi | 内容优先、统一连贯 | 8px | 三层令牌 | 系统 | variant × size | 100–300ms | ⚠ 暗色主按钮 2.47 | SCSS |
| TDesign | 中立、秩序、温和 | 8px | 四层灰 + 语义 | 系统 | theme × variant × size | 0.2–0.28s | ⚠ 多档 <4.5 | CSS 变量 |

## 3. 共识不变量（全部或接近全部体系共享）

| # | 不变量 | 支撑体系（节选） | 我们在「墨衡」的落实 |
| :---: | :--- | :--- | :--- |
| I1 | **三层令牌**：基色/标度 → 语义别名 → 组件只读别名 | AntD、Spectrum、Atlassian、Carbon、Fluent、M3 | `Tokens.java` 常量 + `Palette.java` 语义字段；组件只读 `pal.*`（`PaletteTest` 11 项契约） |
| I2 | **4/8px 基准网格**，间距收拢成 9 档以内 | Fluent、Primer、Polaris、Radix、Mantine、Chakra、Vercel | `Tokens.S1..S8` + `PAGE_GUTTER/SHEET_PAD` 全在 4dp 网格（单测锁定）；9 档 |
| I3 | **圆角按语义分桶**（面 / 控件 / 小片 / 键帽 / 胶囊） | daisyUI、Radix、Vercel、HeroUI、Polaris | `R_SHEET 24 / R_CONTROL 14 / R_CHIP 10 / R_KEY 9 / R_PILL`，单测锁定单调顺序 |
| I4 | **状态是显式的**：hover / pressed / focus / disabled / selected / error 由状态枚举驱动外观 | Radix、Ark、Base UI、React Aria、M3 state layer | 单画布的 `pressId/pressProgress` + 5 个 `Spring` 驱动状态；控件 `onInitializeAccessibilityNodeInfo` 声明状态 |
| I5 | **动效短而服务因果**：微反馈 ≤200ms、转场 ≤350ms，位移用弹簧，可打断，减少动态效果一等公民 | M3E、Apple、Fluent、Carbon、Radix、shadcn、Base UI | `Tokens.T_*` 90–340ms；4 组弹簧（`Spring` 单测锁收敛与回弹上限）；`ValueAnimator.areAnimatorsEnabled()` 为 false 时全部直接落终态 |
| I6 | **一屏一个高注意元素**（注意力预算），其余渐进披露 | Spectrum、Carbon、Atlassian、GOV.UK、Polaris | 唯一高强调 = 状态卡结论；诊断默认折叠；帮助面板按需展开 |
| I7 | **非文本对比度 ≥3:1，文字 ≥4.5:1**，焦点可见 | WCAG 2.2、GOV.UK、Carbon、Primer、Fluent | 调色板实测：正文 14.9/16.5、次文 6.1–9.3、控件线 3.1–3.8、描边 3.3–3.7；无障碍焦点环 2dp `primary` |
| I8 | **不靠颜色单独承载信息** | GOV.UK、Apple、Atlassian、Polaris、AntD X | 状态点永远伴随文字（运行中 / 未接入 / 需要关注）；开关有位移 + 颜色双通道；选中分段是「凸起滑块 + 墨色文字」 |
| I9 | **触摸目标 ≥44–48dp**，视觉尺寸可小于命中区 | Apple 44pt、M3 48dp、Primer 粗指针 44 | `TOUCH_MIN 48dp`；行高 64dp；帮助按钮视觉 40dp / 命中 48dp；分段整行可点 |
| I10 | **语义先于像素**：读屏树与视觉树同构 | React Aria、Radix、Ark、Base UI、GOV.UK | 单画布 + `AccessibilityNodeProvider` 虚拟节点：14 个节点（展开态）与视觉块一一对应（`docs/design/benchmarks/a11y-*.txt`） |
| I11 | **反模式清单化**：装饰性渐变/玻璃、低对比微文、无意义动效、二次确认滥用、自动消失的告警 | GOV.UK、Apple、Spectrum、AntD X、Carbon | 见 §6；Snackbar 只用于可逆/确认类提示且带「撤销」 |

## 4. 结构性分歧与裁决

| 分歧 | 一方 | 另一方 | 「墨衡」裁决与理由 |
| :--- | :--- | :--- | :--- |
| **装饰强度** | M3 Expressive / 玄璃类：形状形变、胶囊、材质 | Carbon / GOV.UK / Spectrum：直角、零装饰、生产级 | 取中间偏静：**静止页面是编辑排版（纸墨 + 衬线标题 + 等宽数据），只有「正在发生的信号」才动**（呼吸环、手指演示、刻度标记）。不引入渐变、模糊、玻璃 |
| **暗色策略** | 部分体系无暗色（GOV.UK 单主题）或靠算法派生（AntD darkAlgorithm） | 双主题独立调色（Primer、shadcn、Vercel） | 亮暗各自独立手调：亮 = 宣纸，暗 = 墨夜；两套均过同一组对比度契约（非反相） |
| **密度** | 企业中后台：32px 控件、14px 正文、紧凑 | 移动端：44–48dp、较大字号 | 移动优先：64dp 行、36dp 分段、44dp 按钮，但在**信息组织**上借中后台：表格化诊断、等宽数据、三列指标 |
| **动效时长** | 100–150ms 微过渡（Radix / Primer / Fluent fast） | 250–400ms 转场（M3 / Fluent slow） | 时间驱动反馈取 90–180ms；空间位移（分段滑块、帮助面板、展开）交给弹簧（等效 ~200–340ms，可打断） |
| **圆角** | 直角/2–6px（Carbon / Arco / GOV.UK） | 大圆角/胶囊（M3E / Apple / HeroUI） | 语义分桶：**面 24（纸页）、控件 14、键帽 9（键帽感）、胶囊全圆**——不追求全局胶囊，保留「键盘按键」的物理隐喻 |
| **强调色使用量** | 单一强调色只给主操作和焦点（Carbon / Primer / Polaris） | 多色相状态色板（Mantine / AntD） | 赭石唯一信号色：只给开启、选中、越过触发线、主按钮；success/warning/danger 只做状态点与告警文字，且总配文案 |
| **字体** | 自打包品牌字体（Geist / IBM Plex / Adobe Clean） | 系统字族（Arco / Semi / TDesign / AntD） | 系统字族三声部：**serif（标题/结论）+ sans（正文）+ monospace（数据）**。APK 不增 1KB 字体；衬线提供印刷编辑感，等宽提供仪器感 |
| **可访问性深度** | 声明符合但默认值失守（多数 Web 体系） | 把契约写成测试（GOV.UK、Primer 的语义令牌） | 对比度契约、4dp 网格、弹簧收敛、令牌单调顺序、判断等价全部**做成单测**（88 项），不靠声明 |
| **图标** | 410 个图标库（Octicons / Lucide 包） | 最小内联（Carbon 自有） | 13 个图标：Lucide 24 视框单线；类加载时解析成 `Path` 常量，**不用 VectorDrawable、不用资源**，onDraw 只做 translate/scale + `drawPath` |
| **动效的「装饰位」** | 大量入场/滚动动画 | GOV.UK 零动效、Carbon productive | 页面无入场动画；只有手势键位图首次自动演示一次（可跳过、尊重减少动态效果） |

## 5. 三组被证伪的「常识」

来自档案实测，直接影响选型：

1. **「主流设计系统默认主题一定过 WCAG AA」不成立。** 档案里 shadcn、Mantine、Chakra、HeroUI、TDesign、Arco、Semi、AntD、daisyUI、Vercel 的若干默认配色低于 4.5:1（有的低至 1.53:1）。→ 我们只借结构，数值全部重算并用 `PaletteTest` 锁定；v2 的 `toggleOff` 只有 1.5:1 也借此修到 3.75:1。
2. **「无样式库没有可借鉴的设计」不成立。** Base UI / Ark UI / React Aria 没有色彩，但它们贡献了这次最重要的一层：**状态模型、可打断动画（two-phase style / presence）、press 状态机（按下即反馈、滑出即取消、释放才生效）**——「墨衡」的触摸状态机与虚拟无障碍节点直接按这套语法写。
3. **「动效越丰富越现代表达」不成立。** M3 Expressive 给了弹簧参数与形状语法，但 GOV.UK / Carbon productive 提醒：工具型界面的价值在**可靠的可预期性**。→ 动效预算限定为「只为正在发生的信号」服务。

## 6. 跨体系反模式清单（合并去重）

| 反模式 | 出处 | 「墨衡」门禁 |
| :--- | :--- | :--- |
| 装饰性渐变、玻璃、光晕 | GOV.UK、Spectrum、AntD X | 代码内零 `RadialGradient`/`blur`；唯一渐变是状态栏下的纸色淡出（alpha → 0，无颜色变化） |
| 低对比「微妙文字」 | shadcn/Mantine/TDesign 等的实测短板 | `PaletteTest`：fg2/fg3 在所有表面 ≥4.5 |
| 只用颜色表状态 | MUI ToggleButton 批评、GOV.UK | 状态点 + 文案双编码；开关有位移；分段有滑块 |
| 无意义/无限动画 | MUI 无限动画批评、AntD X | 呼吸环 2.4s 且只在「运行中」+ 页面可见 + 允许动画时运行；离屏停 |
| 定时消失的告警 | Apple HIG | 带操作的提示条 6s、可撤销、点击即执行；纯确认 4s |
| 二次确认滥用 | AntD X、Apple | 所有设置项都是即时 + 可撤销（灵敏度「撤销」提示条），不弹确认 |
| 非 4pt 网格杂数 | Fluent / Primer / Polaris | 单测锁定网格令牌 |
| 右键/长按才有的隐藏功能 | Apple、GOV.UK | 页面无隐藏手势；帮助按钮与帮助行都在明面上 |
| 装饰字体塞 APK | Geist/Plex 等 | 系统字族；`serif` / `sans` / `monospace` 三声部 |
| 全屏重建式刷新 | 一般 Android 设置页 | 单画布 + 局部重绘；数据变化只 `relayout()` 不重建 View |

## 7. 综合结论：新体系要自己回答的三个问题

1. **它是什么？** 一个「测量仪器」：用户在调的不是四个开关，而是一把有阈值、有死区、有信号的手势尺。→ 签名元素必须是**刻度**（手势卡里的标定尺、分组标题的赭石刻度、状态卡的呼吸环）。
2. **它靠什么被一眼认出？** 三种声音的排版（宋体结论 / 黑体正文 / 等宽数据）+ 宣纸与墨夜的暖/冷对比 + 唯一赭石信号 + 行内刻度。所有体系里没有一个是「按键工具的仪器感」这个组合。
3. **它凭什么比别人好？** 不只靠观感：单画布零 View 的架构把「好看」与「快」绑在一起——0 视图测量、模块自身 0 分配绘制、诊断刷新 54,000×、热路径 10× 且零分配、APK 99KB。

→ 这些问题的答案写成 [charter.md](charter.md) 的 16 条纲领，每条都带 [verification.md](verification.md) 里的验证物。
