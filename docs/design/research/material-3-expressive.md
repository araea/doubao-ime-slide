# Material 3 Expressive 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Material 3 Expressive（M3 Expressive；M3 的表达性演进，官方明确「不是 M4，不废弃 M3」） |
| 维护方 | Google · Material Design 团队；Android 落地为 Jetpack Compose Material 3（`androidx.compose.material3`）与 MDC-Android（Views） |
| 官方地址 | https://m3.material.io/ · 发布博客 https://m3.material.io/blog/building-with-m3-expressive（2025-05-13）· 研究 https://design.google/library/expressive-material-design-google-research · 源码 https://github.com/androidx/androidx（compose/material3）、https://github.com/material-components/material-components-android |
| 研究日期 | 2026-12-28 |
| 证据等级 | A：官方博客/文档 + AndroidX 源码 token 直接核对（文中数值默认属此类）；【推断】= 研究者判断；【未联网核对】= 凭既有知识；【平台级】= Android 系统行为而非 M3 文档 |

> 核对方式：m3.material.io 为 JS 渲染页，经文本代理读取原文；组件尺寸/动效数值取自 AndroidX `androidx-main` 的 `material3` token 源码（2026-12-28 拉取，token 文件头 `VERSION: v0_210`）。

## 0. 一句话定位

一套以**情感与表达**为第一目标的 Material 3 增量：弹簧物理动效、10 级圆角 + 35 个可变形形状、30 个排印样式（15 baseline + 15 emphasized）、更饱和的 dynamic color、5 档按钮尺寸与一批围绕「分组/选中/短暂等待」的新组件；官方称其为 2014 年以来研究投入最大的一次更新（46 项研究、18,000+ 参与者）。

## 1. 身份与定位

- **谁做的 / 何时**：Google Material Design，2025-05-13 发布（博客 + blog.google 消费级公告）；随 Android 16 与 Wear OS 6 落地。Android 16 首发（2025-06-10）**不含** M3 Expressive 视觉；Pixel 于 Android 16 QPR1 / 2025-09-03 Pixel Drop 才推送（媒体核对，非官方页面）。
- **研究背书**：46 studies、18,000+ participants；18–24 岁偏好度最高 87%；10 个 app 眼动实验（Expressive vs 现 M3，随机顺序）关键元素识别最高快 4 倍；45+ 用户注视时间追平年轻组；属性打分在 energetic / emotive / positive vibe / creative / playful / friendly 更高；另有 +32% subculture、+34% modernity、+30% rebelliousness（引 Caleb Warren et al. 2019）。
- **生态位置**：Android 的系统级设计语言（Android 16 QPR1、Wear OS 6、Google 系 app），也是 Compose 的默认设计系统。
- **版本时间线（2026-12 时点）**：Compose Material 3 **1.5.0 stable（2026-11-18，随 Jetpack Compose 1.13）**把 Expressive API 转正：`MaterialExpressiveTheme`、`MotionScheme`、`MaterialShapes`、`ButtonGroup`、`SplitButton`、`ToggleButton`、`LoadingIndicator`/`ContainedLoadingIndicator`、`FloatingToolbar`、`ScrollField`、expressive `ListItem`/chips/time picker；`1.6.0-alpha03`（2026-12-16）调整 Typography 默认 emphasized 行为、ScrollField。MDC-Android（Views）最新 **1.14.0**（Google Maven 2026-05-13），仓库已宣布 **maintenance mode：「no more planned feature releases for Views」**；I/O 2026 宣布 Material Android 走向 **Compose-first**。
- **相对 M3 的增量**：① motion physics 取代 easing/duration 成为主系统；② 15 个 emphasized 字样式；③ 圆角从 3 级扩到 10 级 + 35 形状库 + shape morph；④ 更鲜活的 dynamic color（默认浅色 surface tone 99→98、neutral chroma 4→6、三档对比度）；⑤ 20+ 个新增/更新组件；⑥ 5 档组件尺寸（XS/S/M/L/XL）；⑦ 官方「7 条表达战术」。
- **2026 年后续**：2026-12-17《Material 2026 Wrapped》确认 expressive chips / text fields / time pickers 与新组件 ScrollField；Navigation 3 并入 Material adaptive 库；I/O 2026 宣布 Expressive layout system 与「lists and menus on Android」；Aug 2026 排版加入 language script height 自动行高。

## 2. 设计哲学与核心理念

官方原话（已核对）：
- 「Expressive interfaces have an emotional impact, fostering connection by evoking a feeling or mood through visual design and interaction.」
- 「people increasingly see their devices not as tools, but as extensions of themselves.」
- 「No amount of expressive design will beat basic functionality.」（design.google 研究的限定条件）

六条理念：
1. **表达性 = 情感冲击**：UI 不只传递功能，还要引发情绪与联结；「M3 Expressive is a set of new features, updated components, and design tactics for creating emotionally impactful UX」。
2. **研究驱动而非审美偏好**：每条结论有 46 项研究支撑；同时承认「a strong minority preferred calmer, less intense designs」。
3. **个性化（Material You 延续）**：dynamic color 从壁纸取色、用户可控三档对比度；官方把 personalization 与 expressiveness 并列为两大目标。
4. **动效物理化**：spring 的 stiffness / damping / initial velocity 取代固定曲线；「expressive scheme overshoots to add bounce；standard scheme eases into final values」。Expressive 是「opinionated… for most situations, particularly hero moments and key interactions」，standard 给「utilitarian products」。
5. **形状是一等语法**：shape morph、35 形状库、内角/外角、10 级圆角；「Shape can be a powerful communication tool」。
6. **战术可组合、但要克制**：官方 7 条 expressive tactics——① Use a variety of shapes ② Apply rich and nuanced colors ③ Guide attention with typography ④ Contain content for emphasis ⑤ Add fluid and natural motion ⑥ Leverage component flexibility ⑦ Combine tactics to create hero moments；「Stick to one or two hero moments in your product; too many moments can be overwhelming or distracting.」

## 3. 度量体系

- **间距刻度**：以 8dp 为基线单位（`space100`），官方 spacing tokens 共 19 档：0 / 2 / 4 / 6 / 8 / 10 / 12 / 14 / 16 / 20 / 24 / 32 / 36 / 40 / 48 / 56 / 64 / 72 dp（`MeasurementTokens.Space0…Space900`）。概念分为 padding（内）、gap（元素间）、margin（外）；「Material rarely uses margins in components」；嵌套优先用 padding + gap。基线栅格 4dp。
- **栅格与边距**：手机 compact 常用 16dp 页边距；搜索容器例：24dp 水平 margin（聚焦后 12dp）、8dp 垂直 padding、8dp gap。**Breakpoints**（2026-05 由 window size classes 更名）：compact <600dp、medium 600–839dp、expanded 840–1199dp、large 1200–1599dp、extra-large ≥1600dp（前两档已核对，后三档【未联网核对】）。
- **圆角 shape scale（10 级）**：None 0 / Extra small 4 / Small 8 / Medium 12 / Large 16 / Large increased 20 / Extra large 28 / Extra large increased 32 / Extra extra large 48 / Full（全圆）。组件按「所需圆润度」映射，不按容器大小（M2 是 3 级）。另有 `CornerExtraSmallTop`、`CornerLargeStart/End`、`CornerExtraLargeTop` 等单边 token 与「inner corners」（成组项的相邻内角）。
- **光学圆角法则**：「outer radius − padding = inner radius」，官网例子 48dp − 14dp = 34dp；禁止嵌套两层用同一半径。形状风格可整体从 rounded 切到 **cut**（切角），并提示信息密集组件用切角要加 padding。
- **35 个形状库（`MaterialShapes`，`androidx.graphics.shapes` 的 `RoundedPolygon`/`Morph`）**：Circle, Square, Slanted, Arch, Fan, Arrow, SemiCircle, Oval, Pill, Triangle, Diamond, ClamShell, Pentagon, Gem, VerySunny, Sunny, Cookie4/6/7/9/12Sided, Ghostish, Clover4Leaf, Clover8Leaf, Burst, SoftBurst, Boom, SoftBoom, Flower, Puffy, PuffyDiamond, PixelCircle, PixelTriangle, Bun, Heart（共 35）。全部归一化、可互相 Morph；官方建议只用于装饰性元素，避免套在文本密集容器上。
- **高程**：`ElevationTokens` Level0–5 = **0 / 1 / 3 / 6 / 8 / 12 dp**；M3 以 tonal elevation（surface 着色）为主、shadow 为辅；2026 强调「motion duration adapts across layouts based on element size and distance」。
- **尺寸阶梯（组件高度，dp；全部取自 token 源码）**：

| 组件 | XS | S | M | L | XL |
| :--- | :---: | :---: | :---: | :---: | :---: |
| Button（label / icon / 左右 padding） | 32（LabelLarge 14 / 20 / 12） | 40（LabelLarge / 20 / 16） | 56（TitleMedium 16 / 24 / 24） | 96（HeadlineSmall 24 / 32 / 48） | 136（HeadlineLarge 32 / 40 / 64） |
| Icon button | 32 | 40 | 56 | 96 | 136 |
| Split button | 32 | 40 | 56 | 96 | 136 |
| Icon button（默认 token） | — | 40（icon 24） | — | — | — |

- 其他关键尺寸：FAB baseline 56 / medium 80 / large 96（shape 16 / 20 / 28dp）；FAB menu 项 56dp、关闭钮 56dp、间距 4dp；Navigation bar 64dp（Tall 80dp，旧 M3 为 80dp）、活动指示器 4dp 间距 + 24dp 图标；Floating toolbar 高/宽 64dp、全圆角；Loading indicator 活跃 38dp、容器 48dp；Switch 52×32dp（handle 24/28dp）；Slider 轨道高 44dp 触摸区。
- **密度档位**：M3 **没有**官方的 compact/comfortable density token 体系（不同于 Fluent/IBM）；密度由 Android 设备 density（dp/sp）+ 组件 padding 决定，真正可调的是 5 档组件尺寸与三档对比度。【推断】因此「高密度设置页」在 M3 里只能用 S/XS 尺寸 + 8dp gap 自建，不能引用官方密度档。

## 4. 色彩与表面

- **色彩模型 HCT**：Hue（CAM16 色相）、Chroma（CAM16 色度）、Tone（= CIE L*，0–100）。`material-color-utilities`（Java/Kotlin/Swift/TS/Dart/C++）提供 hct / palettes / scheme / dynamiccolor / contrast / blend / score / quantize / dislike；Tone 与亮度对齐使「tone 差 ≈ 对比度差」可预测（tone 40 文字配 tone 100 底 ≥ 4.5:1；tone 80 配 tone 10 暗色同理）。
- **Tonal palette**：13 个 tone —— 0 / 10 / 20 / 30 / 40 / 50 / 60 / 70 / 80 / 90 / 95 / 99 / 100；6 组：primary、secondary、tertiary、neutral、neutral-variant、error（+ fixed 系列取 tone 80/90/10/30）。
- **语义角色（26+）**：`primary / onPrimary / primaryContainer / onPrimaryContainer`，secondary、tertiary、error 同构 4 件套；`surface / onSurface / onSurfaceVariant / surfaceDim / surfaceBright / surfaceContainerLowest / Low / (无后缀) / High / Highest`；`outline / outlineVariant / scrim / inverseSurface / inverseOnSurface / inversePrimary / shadow / surfaceTint`；`*Fixed / *FixedDim / on*Fixed / on*FixedVariant`（动态取色下不随壁纸变化，用于品牌锚点）。
- **明暗映射（light / dark，按 token 源码）**：primary 40/80、primaryContainer 90/30、secondary 40/80、tertiary 40/80、error 40/80、onPrimary 100/20、surface 98/6、surfaceContainerLowest 100/4、Low 96/10、(默认) 94/12、High 92/17、Highest 90/22、surfaceDim 87/6、surfaceBright 98/24、onSurface 10/90、onSurfaceVariant NV30/NV80、outline NV50/NV60、outlineVariant NV80/NV30、inverseSurface 20/90。**暗色不用纯黑**：最暗 surface 是 neutral tone 6，容器靠 tone 4→24 的阶梯表达层级。
- **Dynamic color**：Android 12+（verified：官方 Compose 文档）；从壁纸提取源色 → 生成 light/dark scheme；支持用户三档对比度 standard / medium / high（token 化），以及 chroma fidelity 等方案变体；error 默认静态；静态 baseline scheme 作为回退。2025 更新：浅色默认 surface 99→98、neutral chroma 4→6、默认强调色更 vibrant（官方称 vibrant color schemes）。
- **Elevation tint**：`surfaceTint = primary`；旧式 overlay 已被 tone-based surface 角色（surfaceContainer*）取代为「按层级选角色」，而不是叠 8% primary；暗色同理。
- **状态层（M3 通用）**：hover 8%、focus 10%、pressed 10%、dragged 16%（前景/容器着色叠加）；disabled 容器 10–12%（按钮 0.1、switch 轨道 0.12）、disabled 内容 38%。【未联网核对：状态层百分比为标准 M3 值，disabled 值已由 token 源码核对】
- **配对纪律**：官方明令「Container 角色是填充色，不应用于文字/图标」「只按 on-* 配对使用」；错误示例：tertiaryContainer 底 + primaryContainer 文字、primaryContainer 按钮——动态对比度切换后会不可读。

## 5. 排版体系

- **结构**：15 baseline + 15 **emphasized** = 30 个样式，五角色 display / headline / title / body / label × L/M/S；emphasized 与 baseline **同字号同字距，只升字重**（display/headline/title-large 400→500；title-medium/small、body、label 500→700 或 400→500）。token：`md.sys.typescale.emphasized.<role>`。
- **字号阶梯（size/line-height/tracking，sp；weight baseline→emphasized）**：

| 角色 | Size | Line height | Tracking | Weight → Emph. |
| :--- | :---: | :---: | :---: | :---: |
| Display Large | 57 | 64 | −0.25 | 400 → 500 |
| Display Medium | 45 | 52 | 0 | 400 → 500 |
| Display Small | 36 | 44 | 0 | 400 → 500 |
| Headline Large | 32 | 40 | 0 | 400 → 500 |
| Headline Medium | 28 | 36 | 0 | 400 → 500 |
| Headline Small | 24 | 32 | 0 | 400 → 500 |
| Title Large | 22 | 28 | 0 | 400 → 500 |
| Title Medium | 16 | 24 | +0.15 | 500 → 700 |
| Title Small | 14 | 20 | +0.1 | 500 → 700 |
| Body Large | 16 | 24 | +0.5 | 400 → 500 |
| Body Medium | 14 | 20 | +0.25 | 400 → 500 |
| Body Small | 12 | 16 | +0.4 | 400 → 500 |
| Label Large | 14 | 20 | +0.1 | 500 → 700 |
| Label Medium | 12 | 16 | +0.5 | 500 → 700 |
| Label Small | 11 | 16 | +0.5 | 500 → 700 |

- **规律**：行高 ≈ 字号 × 1.12（display）到 × 1.45（label small）；字号 ≥36sp 追踪收紧（−0.25），≤14sp 追踪放开（+0.1～+0.5）；默认字阶近似 Major Second（1.125），以 14sp 为基准锚点。
- **字族**：`brand`（display/headline，负责表达）与 `plain`（body/label，负责可读）两个 typeface token，默认均 Roboto（`FontFamily.SansSerif`）；变量字体 Roboto Flex（可调 weight、width 25–150、grade +150/−200、optical size、slant）官网明说「not yet part of the M3 typescale」（2026-12 仍如此）；2026 年页面出现 Google Sans Flex（六个变量轴、已开源）作为品牌字体宣传，【未联网核对：OFL 发布时间与是否已成默认】。
- **Emphasized 用法**：官方推荐用于 selection、actions、headlines、editorial treatments、badges、primary buttons、extended FAB、selected list/menu items；**Material 组件默认不使用**，需逐个把 baseline token 换成 emphasized token；用于「已加粗文本」与「选中/未读/关键交互」两种语境。
- **Language height（2026-08 新增，与中英混排直接相关）**：按文字系统自动调行高——Small（基准）：Latin/Cyrillic/Greek/Hebrew；**Medium（约 +7%）：Chinese、Japanese、Korean**、Arabic、Hindi、Thai、Vietnamese 等大多数语言；Large（约 +30%）：Burmese、Telugu；Extra large（约 +100%）：Nastaliq。默认按 Medium；**固定高度组件只按 Small 设计、不会自动适配**；忽视它会导致文字重叠。
- **定制规则**：可换 brand/plain 字体、可调行高与字距，但「Avoid changing the type size」；更重字体可能要更宽字距；定制后不再收到官方 token 更新。

## 6. 组件语法

- **Expressive 新增/大改（May 2025 起，20+ 个新增或更新）**：
  - **Button groups**：standard（相邻按钮独立，按下时该项宽度 +15% 并把邻项推开）与 connected（替代 segmented button，间隙 2dp，选中项内角 morph 成 50% 圆角，支持单选/多选/必选；S 号高 40dp）。segmented button 进入 deprecated（官方脚注建议改用 nav rail）。
  - **Split button**：主按钮 + 独立菜单按钮（展开时菜单钮旋转并变形）；5 档尺寸（XS–XL = 32/40/56/96/136dp，与按钮同阶梯；段间 2dp）、4 种颜色风格 Elevated / Filled / Tonal / Outlined；内角 50% 选中变形。
  - **FAB menu**：从 FAB 展开 2–6 个相关动作；所有 FAB 尺寸共用一种菜单项（56dp 全圆胶囊，关闭钮 56dp，间距 4dp）；primary/secondary/tertiary 三套色；**不配 extended FAB**；取代 speed dial 与堆叠小 FAB。
  - **Loading indicator**：用于 **5 秒以内**的等待，取代大多数不确定 circular progress；contained（48dp 容器 + 38dp 活跃形）或 uncontained；靠 MaterialShapes 形状变形 + 弹簧抓注意力；用于 pull-to-refresh；可缩放。
  - **Floating toolbar**：全圆角 64dp（水平）或 64dp 宽（垂直）悬浮条，含 standard / vibrant 两套配色；与 FAB 组合；bottom app bar 被弃用。
  - **Toggle button**（可选/未选双态，含 elevated/filled/tonal/outlined）、**flexible navigation bar**（更矮 64dp，medium 窗口可横向排布，活动项用对比色胶囊指示）、expressive slider（滑块 shape morph）、wavy progress、expressive chips / text fields / time pickers、**ScrollField**（2026 新组件，滚动选择数值，3 档尺寸）。
- **Button 家族与形态语法**：Elevated / Filled / Filled tonal / Outlined / Text × 5 档尺寸。默认 **round = 全圆胶囊**、square 变体（XS/S = 12dp，M = 16dp，L/XL = 28dp，即 Medium→Large→XL）；**按下时圆角收缩变形**（XS→8、S→8、M→12、L→16、XL→16）；选中态 round 再变（XS/S→12、M→16、L/XL→28）；描边 1dp（L 2dp、XL 3dp）。
- **状态模型**：enabled / hovered / focused / pressed / dragged / selected / disabled；每态有独立 token（Container、LabelText、Icon、Elevation、Shape）。动效配合：按压用 FastSpatial 弹簧，颜色用 FastEffects。
- **形状语法小结**：容器形状按「圆润度档位」分配而非按组件大小；成组控件的相邻角用 inner corner；按钮默认 pill，是 M3 Expressive 的第一识别特征；形状变形（press/select/expand）替代静态换图。
- **数量**：官方称 May 2025 更新含 20+ 个新增/更新组件；截至 2025 年中 Compose 上 **21 个组件默认使用 motion physics**。

## 7. 动效规律

- **主系统 = 弹簧物理（2025-05 起取代 easing/duration）**：三个属性 stiffness（越大越快）、damping（越大越快停；**damping = 1 完全无回弹**）、initial velocity。两个预设 scheme：**expressive**（回弹、用于大多数场景尤其是 hero 与关键交互）与 **standard**（最小回弹、antilitarian）；token 名 `md.sys.motion.spring.<fast|default|slow>.<spatial|effects>`，scheme 不在 token 名内。**spatial** = 位置、旋转、尺寸、圆角（可 overshoot）；**effects** = 颜色、透明度（不得 overshoot）。
- **Compose 实际参数（`ExpressiveMotionTokens` / `StandardMotionTokens`）**：

| 速度 | Expressive spatial（d / k） | Standard spatial（d / k） | Effects（两套相同，d / k） |
| :--- | :---: | :---: | :---: |
| fast | 0.6 / 800 | 0.9 / 1400 | 1.0 / 3800 |
| default | 0.8 / 380 | 0.9 / 700 | 1.0 / 1600 |
| slow | 0.8 / 200 | 0.9 / 300 | 1.0 / 800 |

- **Web/非弹簧平台换算（官方表）**：Expressive fast spatial `cubic-bezier(0.42,1.67,0.21,0.90)` 350ms；default `(0.38,1.21,0.22,1.00)` 500ms；slow `(0.39,1.29,0.35,0.98)` 650ms；Expressive/Standard effects fast `(0.31,0.94,0.34,1.00)` 150ms、default `(0.34,0.80,0.34,1.00)` 200ms、slow `(0.34,0.88,0.34,1.00)` 300ms；Standard spatial `(0.27,1.06,0.18,1.00)` 350/500/750ms。
- **速度选择**：多数动效用 default；小组件（switch、button）用 fast；大面积/全屏用 slow；「token 值随设备（wearable / phone / tablet）不同」。
- **旧 easing/duration 仍保留为过渡动效与回退**：duration short1–4 = 50/100/150/200ms，medium1–4 = 250/300/350/400ms，long1–4 = 450/500/550/600ms，extra-long1–4 = 700/800/900/1000ms；easing：emphasized `(0.2,0,0,1)`、emphasized accelerate `(0.3,0,0.8,0.15)`、emphasized decelerate `(0.05,0.7,0.1,1)`、standard `(0.2,0,0,1)`、standard accelerate `(0.3,0,1,1)`、standard decelerate `(0,0,0,1)`。
- **转场 6 模式**：Container transform（卡片→详情，持久容器）；Forward/backward（Android = Shared Axis X + 淡入淡出）；Lateral（同层 Tab，整体滑动不淡出）；Top level（Fade through：先快速淡出再淡入，对应 Navigation bar 切页）；Enter/exit（屏内沿 x/y 展开收起，**避免 scale 与 z 轴**；越屏 = 形变滑入滑出）；Skeleton loaders。
- **减少动态效果**：M3 文档未给出独立的 reduced-motion 规范页【未联网核对】；【平台级】Android「Remove animations」把 animator duration scale 设为 0：`ValueAnimator.areAnimatorsEnabled()`、`Settings.Global.ANIMATOR_DURATION_SCALE`、API 33+ `DurationScaleChangeListener`；Compose 弹簧/动画会直接跳到终态，但**自驱循环（loading indicator、呼吸环）必须自己停**；WCAG 2.2.2：运行超过 5 秒的自动更新/循环动效需可暂停。
- **触感**：blog.google 提到通知滑除的「satisfying haptic rumble」，M3 未公开 haptic token 数值。

## 8. 信息密度与信息架构

- **层级与留白**：官方主张「contain content for emphasis」「ample space and the brightest surface mapping」；组件内 padding 用 8dp 刻度，页面用 pane / spacer / margin 三件套；一个屏幕只保留 1 个最亮表面承载主内容。
- **Canonical layouts**：list-detail、supporting pane、feed 三种；2026-05 推出 **layout scaffold**、把 window size classes 更名 breakpoints、并把 Navigation 3 并入 adaptive 库（2026-11）。
- **导航按断点**：compact 用 navigation bar（**3–5 个**同权目的地，高度 64dp）；medium 用 navigation rail（或 flexible nav bar 横向项）；expanded/large 用 expanded navigation rail / permanent drawer；顶部用 top app bar（small/medium/large）或 floating toolbar，**bottom app bar 已弃用**。
- **渐进披露**：bottom sheet / side sheet / dialog / FAB menu（2–6 项）/ 可展开容器；ScrollField 用滚动选择降低输入密度；「one or two hero moments」控制每屏的强调预算。
- **对本项目（411dp 设置页）的参照**：M3 自己的 compact 页面通常 = 顶栏 + 1 个主内容面 + 底部导航，远低于我们当前「状态卡 + 键位图 + 4 偏好 + 诊断 + 更多」的同屏 7 块；M3 的表达性靠**形状/色彩/动效/字体**制造层次，而不是靠增加区块。【推断】

## 9. 可访问性

- **对比度**：小号文字 ≥ **4.5:1**；大号文字（≥14pt bold / 18pt regular）与图形 ≥ **3:1**；成组控件（如一排按钮）容器对底色也要 ≥ 3:1；独立元素（FAB）豁免；disabled 豁免。Tonal palette 的角色配对保证默认达标；用户可选 standard / medium / high 三档对比度。
- **触摸目标**：**48×48dp**（约 9mm；官方建议 7–10mm）；指针设备 44×44dp；相邻目标间距 ≥ **8dp**；24dp 图标靠 padding 凑满 48dp。M3 Expressive 研究称更大按钮与高对比容器对行动/视觉不便用户更友好。
- **排版与缩放**：字号用 sp 随系统字体缩放；Language height 四档（中/日/韩为 Medium +7%）；「固定高度组件只按 Small 设计」——大字体下需让行高自撑或折叠；避免截断。
- **焦点与语义**：每态有 `FocusIndicatorColor` token；TalkBack 语义在 Compose 走 `contentDescription`、role、`stateDescription`、toggleable/selectable；ScrollField 专门修过 TalkBack 焦点顺序（1.5.0 alpha）。
- **动效偏好**：见 §7 平台级说明。
- **WCAG 2.2 对照**：48dp 触摸 & 8dp 间距超过 2.5.8（24×24 CSS px）；4.5:1 对应 1.4.3；三档对比度对应 1.4.3/1.4.11 的用户定制；2.2.2 针对循环动效；2.4.7/2.4.11 焦点可见与不被遮挡需自检。【推断：M3 未逐条对 WCAG 2.2 编号表态】

## 10. 反模式

官方 Don't / Caution（已核对）：
- **形状**：不要给信息密集组件（如卡片）用大圆角或全圆；嵌套对象不要同半径；非常规形状不要用于文本密集容器；形状库「sparingly」；过小形状会让关键动作显得不重要；切角要加 padding。
- **颜色**：不要跨角色乱配（tertiaryContainer 底 + primaryContainer 字；primaryContainer 按钮）；没有对比的元素会糊在一起。
- **排版**：定制时不要改字号；emphasized 不要全站默认用（只给选中/动作/标题/徽标等）；不要忽略 language height（文字重叠、i18n 失败）。
- **动效**：effects 属性不得回弹；enter/exit 不用 scale/z 轴暗示高程变化；不要用 expressive 弹簧做功利性高频 UI（用 standard）；hero moments 超过 1–2 个即过度。
- **组件**：FAB menu 不配 extended FAB；不要再用 speed dial/堆叠小 FAB；5 秒以上的等待不要用 loading indicator；segmented button、bottom app bar 已弃用；不要用 FAB 做次要动作。
- **研究警示**：非常规排布（无列表的专辑封面播放列表）显得现代但可用性下降；去掉邮件动作的文字标签同样降低可用性；「a strong minority preferred calmer, less intense designs」——表达性不是普适偏好。
- 社区公认（非官方）：全套 pill + 超大按钮放进高密度设置页会挤压中英混排文本；dynamic color 满屏高饱和用于工具型界面易疲劳。【推断】

## 11. 工程代价

- **依赖体积（Google Maven 实测 content-length）**：`material3-android 1.5.0` AAR 4.77 MB；`foundation-android 1.10.0` 4.95 MB；`material 1.14.0`（MDC Views）2.74 MB；`graphics-shapes-android 1.1.0` 0.13 MB；另需 compose runtime/ui、Kotlin stdlib 等传递依赖，APK 增量以数 MB 计（含 R8 后仍远超我们 105 KB 整包）【推断：未做实际打包测量】。
- **Compose vs Views**：Compose 是唯一「默认带 motion physics 的组件 + 完整 Expressive 组件」的实现；Views（MDC-Android）有 `MaterialSpring` 主题属性（1.13.0+，基于 `androidx.dynamicanimation` SpringAnimation）与部分 Expressive 组件文档（Button groups、Split button 在组件页标注 Available），但官方板块标注「Not added to components」，且仓库已进入 maintenance mode、无新功能版本；I/O 2026 后 Material Android 为 Compose-first。
- **自绘（Canvas/Java）可移植性**：
  - 易：弹簧参数（damping/stiffness/初速度 → 每帧解析积分约 20 行）、10 级圆角、间距/尺寸 token、字阶与 emphasized 字重、明暗 role 映射、状态层叠色。
  - 中：HCT 需 CAM16 全套（我们的 OKLCH + WCAG 对比度管线目标等价，不必移植）；dynamic color 在 Android 12+ 可由系统 `ColorScheme`/壁纸取色，但本模块无 AndroidX，只能用 `android.app.WallpaperColors`（API 27+）自算【推断】。
  - 难：35 形状 + `Morph`（RoundedPolygon 圆角多边形归一化 + 顶点对齐插值）是数千行几何代码，只值得实现「圆↔圆角矩形↔少量自定义形」的手工 morph。
- **维护成本**：2025-05 发布 → 2026-11 才在 Compose 转正，其间 API/默认值仍变动（1.6.0-alpha 改 emphasized 默认、ScrollField 高度 200→120dp）；默认字体从 Roboto 向 Google Sans Flex 迁移中——把 M3 Expressive 当**规范参考**而非依赖是低成本做法。【推断】

## 12. 审美取向

- **一句话气质**：饱满、圆润、会呼吸的「玩具感工业设计」——高饱和双色容器 + 全圆胶囊 + 异形几何（饼干/三叶草/爆裂形）+ 按下会回弹变形的弹簧动效 + 加粗强调标题。
- **三个关键词**：胶囊优先（pill-first）、弹簧物理（springy physics）、双色容器层次（tonal container pairing）。
- **一眼认出的形式特征**：按钮/导航活动指示器/滑块都是全圆胶囊；按下时胶囊先压小圆角再弹回；悬浮工具栏与 FAB 用对比容器色并列；标题用 emphasized 粗体；页面里出现 1 个从方块 morph 成花瓣/三叶草/爆裂形的图形；独特的紫/蓝 dynamic 配色。

## 13. 对下滑快捷键设置页的可借鉴清单

1. **借：两套弹簧档位（standard / expressive）替代单一 PathInterpolator**
   - 落到自绘：开关、分段滑块、诊断展开用 standard spatial（d 0.9 / k 700；小件用 fast 0.9 / 1400），唯一 hero 时刻「手势键位图首次下滑演示」用 expressive fast（d 0.6 / k 800），颜色/透明度用 effects（d 1.0 / k 1600）。在 `Ui.java` 写零分配的解析弹簧状态（位置/速度/damping/stiffness 预分配字段），`onDraw` 只做积分 + invalidate；`areAnimatorsEnabled()==false` 时直接落终态。
   - 风险：onDraw 零分配约束下不能每帧 new 对象；弹簧需对 dt 限幅（如 ≤32ms）防掉帧后过冲；无限循环（呼吸环）必须单独停。
2. **借：shape morph 的按压语法（pill → 小圆角 → 回弹）**
   - 落到自绘：PillButton、分段选中块、键位图映射键在 `pressed`/`selected` 时把圆角从全圆（99dp 等效）插值到 12dp 再弹回；嵌套圆角按光学法则（卡片 20dp − 内 padding 12dp ≈ 内元素 8dp）重定 `CardLayout` 与键帽圆角，消除当前「同半径嵌套」。
   - 风险：圆角逐帧变化时 `Canvas.drawRoundRect` 便宜，但缓存了 Path 的键帽/图标要按半径失效重建，需缓存策略；不要给诊断等文本密集卡片加大圆角/异形。
3. **借：emphasized 排版——强调靠升字重，不靠换字号（并修正中文负字距）**
   - 落到自绘：把「状态标题 19sp/600」定义 emphasized 变体 700，只在状态切换/选中/主操作上使用；行标题 14.5/500、Emphasized 700；中文行高按 language height Medium（+7%）校核（现 13.5sp 正文行距 +4.5dp 可再验证）；大标题的 −0.015em/−0.02em 字距对 CJK 应回 0（负字距只留给拉丁文本）。
   - 风险：系统 `sans-serif` 未必有真正 600/700 区分，退化为同字重；需在 `PaletteTest` 或排版单测锁定字号/字重/行高契约，避免与 `check-docs.sh` 文档漂移。
4. **借：8dp 基线 + 19 档 spacing token`
   - 落到自绘：在 `Ui.java` 定义 `SPACE_2…SPACE_64`（2/4/6/8/12/16/24/32/48/64）常量，替换页面 16、卡片内 16、行间 8/6 等硬编码；页边距 16dp、卡片间距保持 12–16dp，维持「一屏只回答怎么设 / 现在成不成」。
   - 风险：全局间距改动会改变已验收的卡片高度与截图，需要真机复测 `docs/acceptance.md`；8dp 刻度在 411dp 窄屏上比 6dp 更吃宽度。
5. **借：surface-container 阶梯 + 3:1 聚类容器对比 + 固定强调色（fixed roles）**
   - 落到自绘：把现有 `bg / card / muted` 重命名映射为 `surface / surfaceContainerLow / surfaceContainerHigh`，浮层与展开区用更高层；`primary`（赭石）在亮暗两套保持同一色相（fixed 思路）；新增两条 `PaletteTest` 断言：正文 ≥4.5:1（已有 ≥7:1 更严），**相邻可点控件（分段轨道、开关轨道、键帽）对卡片底 ≥3:1**；中性色 chroma 从近 0 略升，暗色最暗保持非纯黑。
   - 风险：muted 键帽为达 3:1 需加深/变亮，可能削弱「暖纸」气质；令牌改名牵动 `Themed`/`Palette` 与文档；`PaletteTest` 合约数从 9 组扩到 11+ 组需同步更新。
6. **借：connected button group 语义 + 明确按钮尺寸档 + 48dp 触摸目标/8dp 间距**
   - 落到自绘：分段控件按 connected group 语法重做——段间 2dp、选中段内角变 50% 圆角、单选语义（RadioGroup + 值），折行时保持 2dp；按钮高度分档（行内次级 32–40dp，主操作 40dp 视觉 + 48dp 触摸区）；所有可点区 ≥48dp、彼此间距 ≥8dp；帮助按钮从 40dp 触摸区提到 48dp。
   - 风险：56dp 的 M 档按钮在 411dp + 中大字体下会挤爆中英标签，设置页应封顶 40dp 视觉高度；自绘 View 的 `contentDescription` / `stateDescription` 需逐控件手写，不能靠框架。
7. **借：loading indicator 的「小容器 + 形态变化」与 1–2 个 hero moment 预算**
   - 落到自绘：诊断卡「重新查询」按钮进行中时，在按钮尾部 24dp 位画一个 4 点圆↔方↔圆的自制 mini morph 指示器（对应 38/48dp 的缩放版），时长受 fast spatial 弹簧驱动；整个设置页只保留「手势下滑演示」这 1 个 hero，状态点呼吸环降为 effects 式透明度呼吸。
   - 风险：完整 MaterialShapes/Morph 引擎不值得搬；循环指示器必须在离屏、完成、减少动态效果时停止；等待 >5 秒的检查更新流程不应只用循环指示器，应给文字状态。
8. **借：官方反模式清单纳入评审门禁**
   - 落到自绘：把 §10 的「不要同半径嵌套、不要大圆角包文本密集卡、不要 effects 回弹、不要 expressive 用于高频功利控件、不要全站 emphasized、不要忽略中文行高」写成 `docs/design.md` 的检查项与单测断言（圆角/对比度/字重数值可测，动效参数可测）。
   - 风险：文档约定会漂移，必须挂到 `tools/check-docs.sh` 或单测；部分条目（如 heroes 数量）只能人工评审。

## 14. 来源与证据说明

- 已联网核对：m3.material.io 博客《Start building with Material 3 Expressive》（2025-05-13）、《Material 2026 Wrapped》（2026-12-17）；design.google《Expressive material design: Google research》；blog.google 发布公告；m3.material.io 的 motion overview/how-it-works/specs、shape corner-radius & shape-morph、spacing、color roles/choosing-a-scheme/system overview、typography overview/type-scale-tokens、designing structure & color-contrast、layout overview、navigation-bar/button-groups/split-button/fab-menu/loading-indicator overview；developer.android.com Compose Material 3 指南、MaterialExpressiveTheme 与 MotionScheme API 参考、compose-material3 发布页；AndroidX `androidx-main` 的 `MotionScheme.kt`、token 源文件（TypeScale/Shape/Motion/ExpressiveMotion/StandardMotion/Elevation/ColorLight/ColorDark/Measurement/Typeface、Button/IconButton/Fab/SplitButton/ButtonGroup/FloatingToolbar/LoadingIndicator/NavigationBar/Toolbar token）；MDC-Android GitHub README 与 `docs/theming/Motion.md`；Google Maven 元数据与 AAR 大小；material-color-utilities README。
- 未联网核对：状态层百分比标准值、Roboto Flex 轴范围细节、Google Sans Flex 开源时间、Android 16 QPR1 推送日期（来自搜索摘要/媒体，标注于正文）、部分 breakpoints 数值、reduced motion 的 M3 专项规范、「bottom app bar 弃用 / 20+ 组件」来自官方发布公告的搜索摘要而非原文页。
- 推断：所有标【推断】的段落（密度档位缺失的推论、自绘可移植性、体积影响、WCAG 逐条映射、对设置页的直接结论）。
