# Apple Human Interface Guidelines（HIG）研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Apple Human Interface Guidelines（HIG）；当前视觉语言 Liquid Glass |
| 维护方 | Apple Inc.，Human Interface Design 团队（design 团队 + 平台框架团队共同维护，HIG 与 SwiftUI/UIKit 文档同源） |
| 官方地址 | https://developer.apple.com/design/human-interface-guidelines/ ；Liquid Glass 落地指南：https://developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass ；WWDC25 219 / 356 / 284 |
| 研究日期 | 2026-12-28（页面取自 developer.apple.com 官方 DocC JSON 与 WWDC25 讲稿原文；HIG 版权页标注 © 2026 Apple Inc.） |
| 证据等级 | **A**：直取官方 HIG 页面原文（design-principles / layout / typography / color / materials / motion / accessibility / buttons / toggles / segmented-controls / sheets / alerts / context-menus / settings / lists-and-tables / dark-mode / writing / voiceover / playing-haptics / branding / icons 等 25+ 页 + Adopting Liquid Glass + WWDC25 讲稿）；**B**：官方讲稿里的非正式数字、UIKit 实现提取值、第三方对 iOS 27 的转述；**推断**：本档案的推论，均显式标注 |
| 时效说明 | 当前平台为 iOS/iPadOS/macOS 27（2026-09）+ 延续的 Liquid Glass；HIG 仍在高频更新（最近条目 2026-11-06） |
| 适用对象 | 下滑快捷键 3.0 设置页（411dp 宽、Java 17 纯 Canvas 自绘、无 AndroidX/Material/Compose），研究用于跨体系综合，不是直接照搬 Apple 外观 |

> 读法：每条关键事实后标注来源与等级。未标「B / 推断」的数值与引文均为 A 级官方原文。`→` 表示对下滑快捷键设置页的初步推论。

## 0. 速览

- Apple HIG 在 **2026-06-08 重新引入「设计原则」**，不再是 2013–2021 的 clarity / deference / depth 三条，而是 **Purpose · Agency · Responsibility · Familiarity · Flexibility · Simplicity · Craft · Delight** 八条；clarity/deference/depth 降级为社区启发式，但仍是理解 Apple 视觉的钥匙。
- 2025-06-09 起 **Liquid Glass** 成为跨 iPhone / iPad / Mac / TV / Vision / Watch 的统一材料层：只属于「控件与导航的功能层」，不进内容层；regular（自适应）与 clear（高透 + 遮罩）二选一、不可混用、不可玻璃叠玻璃。
- 可直接拿走的硬数字：触摸目标 **44×44 pt**（绝对下限 28×28）、带边框控件周围约 **12 pt** / 无边框约 **24 pt** 间距、默认字号 **17 pt** / 最小 **11 pt**、正文对比 **4.5:1**（大字/粗体 3:1，自定义色建议 7:1）、行高/字号 **1.18–1.38×**、列表行高与内边距在 iOS 26 后**变大**。
- 最值得借鉴的是 **语义层级**（label / secondaryLabel / tertiaryLabel / quaternaryLabel 四级前景 + 三级背景）、**concentric 圆角公式**（子半径 = 父半径 − 内边距）、**「不靠颜色单独传意」**、**「少用定时自动消失的 UI」** 与 **Reduce Motion 五条具体做法**。

## 1. 身份与定位

- 【A】Apple 平台官方规范，只覆盖 Apple 平台（iOS/iPadOS/macOS/tvOS/visionOS/watchOS），不开源、不发布跨平台 token 文件，也无公开版本号，只有逐页 Change log（例：Layout 页 2026-09-09「Updated guidance to reflect current best practices」）。
- 【A】活跃度极高：Liquid Glass 2025-06-09 加入 HIG（Materials / Color / Motion / Layout 同日更新），2025-09-09 大更，2025-12-16 更新系统色值与 Dynamic Type 强调字重，2026-06-08 重写 Design principles，2026-09-09 再次更新 Layout。设计资源侧 2026-09-17 发布 iOS/iPadOS/macOS 27 Figma UI Kit（What's New 页，A）。
- 【A】Liquid Glass 的扩散路径：WWDC25 发布 → iOS 26 / iPadOS 26 / macOS 26 / tvOS 26 / watchOS 26 / visionOS 26 用标准组件自动获得；tvOS 的导航、Top Shelf、控制中心与聚焦按钮采用，visionOS 本来就用玻璃材料，watchOS 在导航与模态中使用。Adopting Liquid Glass：「If your app uses standard components from SwiftUI, UIKit, or AppKit, your interface picks up the latest look and feel」。
- 【B】iOS 27（2026-06 发布、2026-09 正式版）延续 Liquid Glass 并细化：新增系统级 Liquid Glass 透明→着色滑杆、统一 toolbar、macOS 统一窗口圆角；未换设计语言。
- 【推断】HIG 是移动端事实基准：Material 3 Expressive、HarmonyOS、HyperOS 等都与其对照；但 Apple 的「可移植部分」是原则、度量、组件语义与无障碍规则，「不可移植部分」是字体、材质渲染与符号库。

## 2. 设计哲学与核心理念

**演变（A/B）**：2013–2021 年 HIG 头条是 clarity / deference / depth（iOS 7 起，B：据历史资料）；2022 改版后该页下线（B）；**2026-06-08「Reintroduced design principles」（A，官方 Change log）**，改为八条并声明「There's no one right way to apply these principles… tools to help you weigh competing priorities」。

| 原则 | 官方原话要点（A） | 对设置页的含义（推断） |
| :--- | :--- | :--- |
| Purpose | Create value；Keep focused（只把最重要的事做好）；Find new ways to solve the problem | 一屏只回答「怎么设 / 现在成不成」与本条一致 |
| Agency | Stay out of the way；Give people the freedom to explore；Help people recover from mistakes | 设置可撤销、有默认值、无强制流程 |
| Responsibility | Be fully transparent about what your product does and why；Keep people's information safe | 诊断/日志默认关闭，说清采集什么 |
| Familiarity | Use concepts that people know；Keep visuals and interactions consistent；Provide clear feedback | 同级控件全页同款；状态变化有反馈 |
| Flexibility | Design for everyone（无障碍优先）；Preserve a person's context；Consider a variety of input methods | 字体缩放、TalkBack、单手可达 |
| Simplicity | Include just what's necessary（「Simplicity isn't minimalism」）；Be concise；Establish hierarchy | 层级靠字号/字重/色阶，而非装饰 |
| Craft | Quality sets the tone；Experiment and iterate；Maintain your craft | 像素对齐、动画曲线、文案精确 |
| Delight | 「Don't mistake delight for decoration」；Create defining moments；Consider the whole | 小惊喜只能加在不妨碍任务的时刻 |

- **hierarchy / harmony / consistency 的现代归属（A）**：Establish hierarchy 在 Simplicity 下；Keep visuals and interactions consistent 在 Familiarity 下；harmony 未列入八条，但在 WWDC25-356 反复出现（「harmonize with Liquid Glass」「play in the same music key」）。
- **Liquid Glass 的材料观（A）**：不是模拟一种物理材料，而是 WWDC25-219 所说的「digital meta-material」——实时弯曲与汇聚光线（lensing）、高光与阴影随背后内容自适应、受触时呈凝胶状弹性（flex / energize）、按体积改变厚度感（形变到大尺寸时阴影更深、折射更明显）。它属于 **functional layer**（控件、导航、浮层），永远浮在内容层之上；内容可滚动透出并用 **scroll edge effect** 取代硬底色。
- **Deference 的现代形态（A）**：控件从「减法」升级为「浮起的薄层」：系统组件优先、自定义背景越少越好、控件与内容必须分层、内容主体始终可读。

## 3. 度量体系

- **8pt 网格**：抓取的 Layout / Typography / 所有页面均无「8-point grid」字样【A：未出现】。8/4pt 网格是社区与 Apple 设计模板惯例（1pt=2px@2x、3px@3x，8 的倍数落在整数像素上）【B】。Apple 的官方约束是 **margins / safe area / size classes / 控件最小尺寸**。
- **Layout margins**：iPhone 竖屏紧凑宽度约 16 pt、常规宽度约 20 pt（`systemMinimumLayoutMargins` 行为）【B】；tvOS 官方要求内容上下内缩 60 pt、左右 80 pt【A】；visionOS 可聚焦按钮中心间距 ≥60 pt【A】。
- **Safe area（A 原文）**：「the area within a window that isn't covered on the edge by a hardware feature or another view within the window, like a toolbar, tab bar, or status bar」；iPhone 刘海/灵动岛机型顶部约 59 pt、底部 home indicator 34 pt【B，设备相关】。
- **触摸目标（A）**：iOS/iPadOS 默认控件 **44×44 pt**，可访问性页写的最小控件 **28×28 pt**（44 是设计目标，28 是硬下限）；tvOS 66×66、visionOS 60×60、watchOS 44×44。Buttons 页：「a button needs a hit region of at least 44x44 pt」。
- **控件间距（A，Accessibility 页）**：「add about **12 points** of padding around elements that include a bezel. For elements without a bezel, about **24 points** of padding」。
- **圆角与同心（A，WWDC25-356）**：三种形状——fixed（固定半径）、capsule（半径 = 高度 ÷ 2）、concentric（**子半径 = 父半径 − 内边距**）；嵌套容器与设备边缘用 concentric，圆角「过尖或外翻」会破坏平衡；单按钮优先 capsule；手机贴边按钮用带外边距的 capsule。
- **iOS 26 后的密度（A）**：lists / tables / forms 行高与内边距更大、section 圆角更大，section header 不再全大写而用 Title Case；sheet 圆角更大、半屏 sheet 距屏幕边缘内缩；控件新增 X-Large 尺寸；「the shape of the hardware informs the curvature of controls」。
- **Size classes（A）**：compact / regular × 水平与垂直；「Determine layout based on size classes, not device type or orientation」；功能不随尺寸类变化，只变可见量与排布（→ 411dp 属于「紧凑宽 + 常规高」，>560dp 内容宽居中的做法与 Apple 的大屏居中一致）。

## 4. 色彩与表面

- **语义色（A，Color 页）**：iOS 定义两套动态背景色——系统组 `systemBackground / secondarySystemBackground / tertiarySystemBackground`（非分组）与分组组 `systemGroupedBackground / secondarySystemGroupedBackground / tertiarySystemGroupedBackground`。层级规则：Primary 用于整体视图，Secondary 用于分组内容，Tertiary 用于次级元素内再分组。前景：`label / secondaryLabel / tertiaryLabel / quaternaryLabel / placeholderText / separator / opaqueSeparator / link`。另有 `tintColor` 与 12 个系统色（red…brown）+ `systemGray 1–6`，每个都给出 light / dark / increased-contrast light / increased-contrast dark 四列（HIG 页面里是色块图片，数值见下）。
- **典型数值（B，社区从 UIKit/Flutter 提取；HIG 本身只出图不出 hex，禁止硬编码）**：label 亮 `#000000` / 暗 `#FFFFFF`；secondaryLabel 亮 `#3C3C43` 60% / 暗 `#EBEBF5` 60%，高对比 68%；tertiaryLabel 30%；quaternaryLabel 18%；separator 亮 `#3C3C43` 29% / 暗 `#545458` 65%；systemBackground `#FFFFFF`/`#000000`；secondarySystemBackground `#F2F2F7`/`#1C1C1E`；tertiarySystemBackground 亮 `#FFFFFF` / 暗 `#2C2C2E`；secondarySystemGroupedBackground 亮 `#FFFFFF` / 暗 `#1C1C1E`；systemBlue `#007AFF`/`#0A84FF`。
- **动态色的铁律（A）**：「Avoid hard-coding system color values」；「Avoid redefining the semantic meanings of dynamic system colors」（不要把 separator 当文字色、不要把 secondaryLabel 当背景色）；自定义色必须同时给 light、dark 与 increased contrast 变体；文档色值会随版本漂移。
- **Dark Mode（A）**：暗色不是亮色的简单反转（「aren't necessarily inversions」）；「Avoid offering an app-specific appearance setting」；对比度至少 4.5:1，自定义前景/背景在小字上争取 7:1；白色图片在暗色下要压暗。
- **Vibrancy（A）**：只在 material 上使用；labels 四级（默认级对比最高，quaternary 最低，thin/ultraThin 上避免 quaternary）；fills 三级（fill / secondaryFill / tertiaryFill）；separator 只有一级；material 上应使用 vibrant 的语义色，不要自己调色。
- **Materials（A）**：iOS/iPadOS 除 Liquid Glass 外保留四档标准材料 ultraThin / thin / regular（默认）/ thick——越厚对比越好，越薄越能透出上下文；按语义选材料，不要按「它看起来的颜色」选。Liquid Glass 两变体：**regular**（模糊并调亮度、绝大部分系统组件与含文字组件用）与 **clear**（高透，只用于媒体丰富背景，需调暗层：底层亮时加 **35% 不透明度**暗层或 localized dimming）；两者「should never be mixed」。
- **Liquid Glass 的用法边界（A）**：不进 content layer（内容层里的瞬态交互控件如 slider/toggle 交互时可临时「浮起」成玻璃）；「Use Liquid Glass effects sparingly」；「always avoid glass on glass」；不要给多个控件背景上色；有色玻璃只给真正需要强调的一个主操作。
- **Tint（A）**：accent color 只给主操作或状态指示（「Apply your app's accent color judiciously」）；品牌色更适合放进内容层被玻璃透出；不要用与内容层相近的颜色做按钮文字。
- **与现状对照（推断）**：现有 `fg / mutedFg / border / card / bg / muted / primary` 与 Apple 的 `label / secondaryLabel / separator / secondarySystemBackground / systemBackground / tertiarySystemBackground / tint` 几乎一一对应；缺的是 **第三级前景**（tertiaryLabel）与 **increased-contrast 变体**，且「纸墨仪」的 `card ≠ bg` 而 Apple 的二级背景是「更深/更灰」而非「更亮/更白」。

## 5. 排版体系

- **字族（A）**：San Francisco 家族（SF Pro 为 iOS/iPadOS/macOS/tvOS/visionOS 系统字，SF Compact 为 watchOS，另有多语种与 Rounded、Condensed/Expanded 宽度）；New York 为衬线系统字；SF Mono。系统字体是可变字体，带动态 optical size；「don't embed system fonts in your app」。「Minimize the number of typefaces you use」。
- **中文（B）**：抓取的 Typography 页未提 PingFang；Apple 中文系统字为苹方（PingFang SC/HK/TC），与 SF 混排由 Core Text 自动回退；中文没有 Dynamic Type 单独表，随同一套档位缩放。
- **默认与最小字号（A）**：iOS/iPadOS 默认 **17 pt** / 最小 **11 pt**；macOS 13 / 10；tvOS 29 / 23；visionOS 17 / 12；watchOS 16 / 12。避免 Ultralight / Thin / Light，推荐 Regular / Medium / Semibold / Bold。
- **Text styles 默认档 Large（A，单位 pt，字号/行高）**：Large Title 34/41 Regular（强调 Bold）· Title 1 28/34（Bold）· Title 2 22/28（Bold）· Title 3 20/25 Regular（Semibold）· Headline 17/22 Semibold · Body 17/22 Regular（强调 Semibold）· Callout 16/21 · Subhead 15/20 · Footnote 13/18 · Caption 1 12/16 · Caption 2 11/13。行高/字号约 1.18–1.38×（正文 1.29×，大标题 1.21×，Caption 1.18×）。
- **Dynamic Type 共 12 档（A，纠正「11 档」）**：7 档标准 xSmall / Small / Medium / Large / xLarge / xxLarge / xxxLarge + 5 档无障碍 AX1–AX5。以 Large Title 计：31 · 32 · 33 · **34** · 36 · 38 · 40 · 44 · 48 · 52 · 56 · 60；Body：14 · 15 · 16 · **17** · 19 · 21 · 23 · 28 · 33 · 40 · 47 · 53；Caption 2：11 ×4 · 13 · 15 · 17 · 20 · 24 · 29 · 34 · 40。AX 档远不止线性放大——Body 从 17 到 53（3.1×）。
- **Tracking（A，仅有 macOS 表；iOS/visionOS 表为图片未能取数）**：按 1/1000 em：11 pt +6 · 12 pt 0 · 13 pt −6 · 14 pt −11 · 15 pt −16 · 16 pt −20 · 17 pt −26 · 18 pt −25 · 20 pt −23 · 24 pt +3 · 26 pt +8 · 28 pt +14 · 32 pt +13 · 40 pt +10 · 52 pt +6 · 80 pt 0。运行期系统字体自行调 tracking，只在做静态稿时需要套表。
- **动态缩放规则（A）**：大字号时优先放大用户关心的内容而非全部文字；图标随字号放大；尽量不截断、可换行；水平并排元素可改为纵向堆叠；列数随字号减少；层级不因字号改变。
- **数字与对齐**：抓取的 Typography 页无 tabular figures 专节【A：未出现】；SF 提供等宽数字变体（`monospacedDigitSystemFont`）【B】。iOS 26 起 alert / onboarding 等关键文字改为**左对齐 + 更粗**（WWDC25-356，A）。Writing 页：按钮用动词、标题/句子大小写全应用一致、少用物主代词、错误提示写「怎么改」而非「你错了」。
- **与现状对照（推断）**：现有字号阶梯（19 / 17 / 14.5 / 13.5 / 12 / 11.5 / 10.5–11.5）比 Apple 的默认档更密、整体偏小 2–4 pt（因为 Android 手机 411dp 与 iOS 393–402pt 接近，但 Apple 正文 17pt 是 iOS 的可读底线，而本项目正文 13.5sp 在 `fontScale=1` 时低于 Apple 默认/最小之间的舒适区）；已经用了 `sp()`，但阶梯没有对应「AX 档」的重排规则。

## 6. 组件语法

- **按钮（A）**：三属性 style / content / role；role = normal / primary / cancel / destructive；「Assign the primary role to the button people are most likely to choose」「Don't assign the primary role to a button that performs a destructive action」；每屏 prominent 按钮 1–2 个；用样式而非尺寸区分主次；必须有按压态；标签以动词开头；耗时操作在按钮内显示 activity indicator。
- **iOS 按钮样式（A：WWDC25-284 + UIKit 文档）**：经典 `plain / gray / tinted / filled / bordered / borderedProminent`；iOS 26 新增 `glass / prominentGlass / clearGlass / prominentClearGlass`。语义（推断自命名与 HIG 语境）：filled / prominentGlass = 主操作；tinted = 次强调、无填充；gray = 中性次要；bordered = 中性描边；plain = 列表/工具栏内的低层操作；glass = 浮在内容上的控件。iOS 26 下旧样式会自动「玻璃化」，要保留旧观感需显式退出。
- **Toggles（A）**：iOS 只在 list row 里用 switch，行内容提供上下文所以不加 label；默认绿可改成 accent，但必须与关闭态有足够对比；「Avoid relying solely on different colors to communicate state」；列表之外改用「按钮式 toggle」。
- **Segmented control（A）**：2 段以上、等宽、单选、段间内容尺寸相近；iPhone 上不超过约 5 段（宽界面 5–7）；文本或图标二选一不混用；用名词短语；用于切换紧密相关的子视图；不要在同一控件里混合「选择态」与「动作」。
- **Sliders（A，WWDC25-284）**：iOS 26 支持 tick marks、neutral value、拖动保动量（momentum）与拉伸（stretch）；滑块 thumb 交互时呈 Liquid Glass。
- **列表（A）**：iOS 用 grouped / inset grouped（header、footer 与额外间距分组；iOS 26 后行高、padding、section 圆角都加大）；行内只放「一个主标签 + 可选副标签 + 尾部 detail/开关/chevron」；info button 只用于「更多信息」，钻取用 disclosure indicator；行文字要短，长文改为主标题 + 详情页。
- **Sheet（A）**：承载与当前上下文紧密相关的「有边界的任务」；iOS 可模态或非模态；detents = large + medium（约一半高度）+ 自定义；可调整大小的 sheet 必须带 grabber（可点按循环 detents，也支持 VoiceOver）；支持下滑关闭；同时只显示一个 sheet；有 Done 必须配 Cancel 或 Back，三者不同现；Cancel 在 leading、Done 在 trailing；编辑类 sheet 下滑前如有未保存修改要确认（action sheet）。iOS 26：圆角更大、半屏内缩、展开到全高时更不透明。
- **Alert（A）**：「Use alerts sparingly」；只放关键且可行动的信息；标题具体（不写「Error」）；可选说明文字；**最多 3 个按钮**；破坏性动作放末尾/底部并配 Cancel；默认按钮在横排 trailing / 竖排顶部；不要用于启动告知或可撤销的常见操作；iOS 上「提供多个相关选择」用 action sheet 而非 alert；避免会出现滚动的 alert。
- **Context menu（A）**：长按唤出；只放当前上下文最可能需要的命令，不放冷门/高级；条目要少，分组不超过约 3 组；**隐藏不可用项而非置灰**；破坏性项放末尾并标红；子菜单最多一层；尽量带内容预览；「Always make context menu items available in the main interface, too」；同一 item 不同时提供 context menu 与 edit menu。
- **反馈（A）**：状态反馈就近、被动（Feedback 页「integrate status feedback into your interface」）；成功确认只留给足够重要的动作；失败要说明原因与下一步（「Show people when a command can't be carried out and help them understand why」）。
- **触感（A，Playing haptics）**：系统控件自带固定语义的触感；短促、离散、与视觉/声音同步；可关闭；「Avoid overusing haptics」；不要用同一触感表示相反结果。

## 7. 动效规律

- **HIG Motion 页只有定性规则（A）**：有目的（不堆装饰）；可选（「Make motion optional」）；反馈运动要符合手势方向（「if someone reveals a view by sliding it down from the top, they don't expect to dismiss the view by sliding it to the side」）；短促精确；「generally avoid adding motion to UI interactions that occur frequently」；「Let people cancel motion」；不要让动画成为唯一的信息通道，配合触感/声音。
- **弹簧参数（B，WWDC23-10158 + 社区换算）**：SwiftUI 弹簧改为两参数 `duration` + `bounce`；bounce 0 平滑，约 0.15 微弹，0.3 明显弹，>0.4 慎用；「When you're not sure, use a spring with bounce 0」。三个预设 `.smooth / .snappy / .bouncy` 的默认 duration 为 0.5 s，bounce 约 0 / 0.15 / 0.3（社区表，Apple 讲稿未印数字）；`.interactiveSpring()` 更短、更跟手。
- **iOS 26 的动效语义（A，WWDC25-219 / 284 / 356）**：玻璃用 materialize / dematerialize（调节 lensing 而非 alpha 淡入淡出）；控件按压缩放并回弹（`isInteractive`）；按钮**形变**成 menu / popover 并保持同源连续；导航转场**可中断**（interruptible）——转场未结束即可右滑返回、滚动或连点返回；滑杆带动量与拉伸；拖动 sheet 上行时玻璃后撤、更不透明并略增大；多个玻璃元素靠近会像水滴一样融合（UIGlassContainerEffect）。
- **Reduce Motion 的具体做法（A，Accessibility 页）**：收紧弹簧减少回弹；动画直接跟随手势；不做 z 轴深度动画；x/y/z 位移改为淡入淡出；避免进出模糊。Liquid Glass 在 Reduce Transparency / Reduce Motion 下自动退化（Adopting Liquid Glass）。
- **与现状对照（推断）**：现有 `ValueAnimator.areAnimatorsEnabled()` 等价于「Animator duration scale = 0」，覆盖开发者选项与无障碍的「移除动画」主开关，但不等于 iOS 的 Reduce Motion 语义（后者要求换转场而非全关）；现有曲线 `PathInterpolator(0.2,0,0,1)` 是 iOS 风格的长缓出，与 Apple 弹簧「先快后缓、无过冲」观感一致；缺的是「打断后从当前值继续」和「位移改淡入淡出」。

## 8. 信息密度与信息架构

- **渐进披露（A，Layout 页）**：「An interface with too much content and too many choices makes it harder to find information quickly」；用 disclosure、menus、嵌套视图减少首屏，或用可滚动分区承载更多内容。
- **视觉层级（A，Layout 页）**：重要内容放顶部与 leading；对齐 = 相关，缩进 = 从属；用负空间、容器形状、分隔线表达分组；控件与内容必须分离（「Differentiate controls from content」）。
- **Settings 页（A，Settings 页）**：给最大多数人最好的默认值；**最小化设置数量**；通用、不常改的放设置页；任务相关的选项放任务现场（「prefer letting people modify task-specific options without going to your settings area」）；**尊重且不重复系统设置**（外观、无障碍、滚动等）；设置标签写「开启时发生什么」；要引导用户去系统设置时给直达按钮。
- **导航与容器（A）**：层级用 navigation stack（大标题 → 详情）；sheet 用 medium/large detent 做两级披露；行级次操作放 context menu 或 swipe actions；iOS 26 起可从内容区任意位置右滑返回，且返回手势可打断转场；sidebar 在 iPad/Mac 浮起并可自动从 tab bar 变形。
- **信息密度取向（A + 推断）**：Apple 的设置页是「一行一事、一屏 6–9 行、每组 2–6 行、每组一个 Title Case 标题」；iOS 26 主动加行高与留白（降低密度换可读性）。本项目行高 56–62dp、首屏 4 行偏好 + 状态卡 + 键位图，密度高于 Apple 但处于合理区间。

## 9. 可访问性

- **三目标（A）**：Intuitive（熟悉一致）、Perceivable（不只靠一种感官）、Adaptable（适配系统辅助功能与个人偏好）。
- **Vision（A）**：支持文字放大**至少 200%**（watchOS 140%）；默认/最小字号表；WCAG AA 对比表——**≤17 pt 全部 4.5:1，18 pt 或任何粗体 3:1**；不靠颜色单独区分（「Convey information with more than color alone… distinct shapes or icons」）；VoiceOver 标签；Increase Contrast 打开时至少提供更高对比方案；同时检查亮暗两种外观。
- **Hearing（A）**：字幕/文字稿；听觉提示配触觉与视觉。
- **Mobility（A）**：控件 ≥44×44 pt（下限 28）；间距与尺寸同等重要（12 / 24 pt）；常用交互用最简单手势，避免多指；**每个手势都要有替代途径**（下滑关闭之外要有按钮）；支持 Voice Control、Switch Control、Full Keyboard Access。
- **Cognitive（A）**：简单、可记忆、优先系统手势；**「Minimize use of time-boxed interface elements」——自动消失的视图对需要更多处理时间的人不友好，优先用显式动作关闭**；谨慎使用快速移动/闪烁动画；Reduce Motion；Assistive Access 下拆分多步流程、难恢复的操作二次确认。
- **VoiceOver 细节（A，VoiceOver 页）**：所有关键元素与自定义元素都要替代标签；装饰图排除；用标题/分组/顺序表达层级；布局或内容变化要发通知；支持 rotor。Adopting Liquid Glass：每个图标都必须有 accessibility label。
- **系统开关清单（A 页面提及 + B 常见项）**：VoiceOver、Dynamic Type / Larger Text、Bold Text、Button Shapes、Differentiate Without Color、Increase Contrast、Reduce Motion、Reduce Transparency、Voice Control、Switch Control、Full Keyboard Access、Assistive Access。（Differentiate Without Color 与 Reduce Transparency 在抓取页面里未单列为条目，但被 Color / Materials / Dark Mode 页反复引用。）
- **与现状对照（推断）**：现有对比度契约（正文 15:1、次文 5.4:1）超过 Apple 表；缺 **Increase Contrast 档**（Android「高对比度文字」）与 **Reduce Transparency**（本项目无玻璃，可忽略）；最小触摸目标 40dp 低于 44pt（尤其帮助按钮、按钮高 40dp、分段高 30dp、开关 42×25dp 需确认命中区）。

## 10. 反模式（官方禁止或批评）

- **不遵循平台**：自定义控件丢掉 Dynamic Type / Increase Contrast / Reduce Motion 的自动适配（Typography、Accessibility 页）；App 自带外观开关（Dark Mode 页「Avoid offering an app-specific appearance setting」）；硬编码颜色与色值（Color 页）；重定义系统语义色（Color 页）；在设置里重复系统级选项（Settings 页）。
- **滥用透明与玻璃**：content layer 里用 Liquid Glass；glass on glass；多个自定义控件都套玻璃；混用 regular 与 clear；clear 不加暗层；给多个控件背景上色（Materials / Color 页，WWDC25-219）。
- **信息过密**：一屏过多内容与选择（Layout）；设置项过多（Settings）；分段 >5 段（iPhone）；单选组 >5 项；context menu 过长；alert 滚屏（Alerts）。
- **色彩误用**：仅靠颜色传递状态；同一个颜色表示不同含义；按钮文字与彩色内容背景同色系（Color 页）。
- **按钮与弹窗误用**：靠尺寸而非样式区分主次；一屏多个 prominent 按钮；把 primary 给破坏性操作；用 alert 做纯告知、启动弹窗、确认可撤销的常见操作；有 Done 没有 Cancel/Back；用「OK」当需要确认时的默认按钮（Buttons / Alerts 页）。
- **动效误用**：给高频交互加动画；动画不可取消；只用动画表达重要信息；动画作为装饰喧宾夺主（Motion 页）。
- **定时消失的反馈**（Accessibility 页 Cognitive）；只靠触感/声音传意；长时震动（Haptics 页）。
- **品牌误用**：启动页当品牌位；满屏 logo；用品牌色覆盖全部控件（Branding 页）。
- **图标**：工具栏图标不写 accessibility label；自定义图标与 SF Symbols 字重不匹配（Adopting Liquid Glass、Typography 页）。

## 11. 工程代价

- **平台专有**：HIG 只对 Apple 平台有效；它给出的所有可执行件（SF Pro、SF Symbols、Dynamic Type API、`glassEffect` / `UIGlassEffect`、`UIButton.Configuration`、concentricRectangle）都绑定 SwiftUI / UIKit / AppKit，**没有 Android、Web 或跨平台版本**。
- **字体与符号授权**：SF Pro 与苹方只能通过系统 API 在 Apple 平台使用，不能打包进 Android APK；SF Symbols 仅 Apple 平台可用（推断自许可条款）。
- **Liquid Glass 无法真正复刻**：lensing、实时自适应模糊与高光依赖系统渲染层，Android Canvas 只能近似（`RenderEffect` 需 API 31+，`BlurMaskFilter` 低端机掉帧）；本项目方向 B「夜航玻璃」被否的理由与此一致（事实：本项目既有评估，非 Apple 结论）。
- **自绘设置页需要自己补齐的成本**：`sp()` 与系统 fontScale 联动（已有）；reading Android 的 animator scale / remove animations；TalkBack 语义（已有 contentDescription，需补自定义控件的 role/state）；命中区扩边；concentric 半径计算；弹簧物理（可用 `SpringForce`）；高对比度变体；RTL。
- **可移植的部分**：度量（44pt、12/24pt、12 档缩放比例）、语义层级命名与映射、组件语义、无障碍规则、文案原则——这些在 Android 上同样成立；不可移植的是外观（玻璃、胶囊、字体、图标形状）与 Apple 特有交互（长按菜单预览、右滑返回等，Android 有各自对应）。

## 12. 审美取向

- **一句话气质**：内容在前的「安静薄层」——控件轻盈、圆润、半透明地浮在内容之上，一切服务于可读与可预期。
- **三个关键词**：Harmonized（跨平台同一种语言）· Fluid & adaptive（会随触控与内容呼吸）· Concentric & capsule（同一套曲率，从硬件到最小控件）。
- **一眼认出的形式特征**：连续大圆角 + capsule 胶囊按钮/分段/开关；Liquid Glass 浮起的半透明导航与工具栏（内容透出 + scroll edge 渐隐）；主按钮用饱和 tint 填充、次按钮无填充；SF Pro 的粗体左对齐标题与 SF Symbols；分组圆角卡片列表（行高宽松、section 圆角更大、Title Case 标题）；四级前景灰阶 + 12 个系统色（每色四套变体）；按压时微弹、转场可打断。

## 对下滑快捷键设置页的可借鉴清单

**1. 三级前景 + 三级背景的语义层级**
- 借什么：`label / secondaryLabel / tertiaryLabel` 的前景层级与「Primary 整体 / Secondary 分组 / Tertiary 组内再分」的背景层级（A）。
- 怎么落到自绘设置页：在 `Palette.java` 把现有 `fg / mutedFg` 扩成 `fg / fg2 / fg3` 三级（行标题、行说明、占位/元信息各用一级），卡片内表面最多三层（`bg → card → muted`，对应 systemBackground → secondary → tertiary）；确认它们都进 `PaletteTest` 的对比度契约。
- 风险：现有 `mutedFg` 只有 5.4:1，再加一级 `fg3` 容易跌破 4.5:1（Apple 的 tertiaryLabel 是 30% 透明度，亮色下远低于 4.5:1，只用于非关键文字，不能进入正文对比度契约）；「纸墨仪」的 `card` 比 `bg` 更亮，与 Apple 的二级背景方向相反，别为了像 iOS 把暖纸改灰。

**2. 把「视觉尺寸」与「命中区」分开，统一到 44–48dp**
- 借什么：44×44 pt 命中区、28×28 pt 硬下限、带边框控件周围约 12 pt / 无边框约 24 pt 间距（A）。
- 怎么落到自绘设置页：开关行整行可点已达标；把帮助按钮（40dp）、按钮高（40dp）、分段高（30dp）、开关（42×25dp）的触摸判定扩到行内至少 48dp 高、分段每段至少 44dp 宽；相邻可点元素（分段段间、诊断卡两个按钮之间）留 ≥12dp 间距。
- 风险：扩边后在 411dp 窄卡片里相邻行的命中区可能重叠，需要「按行分配」而不是全屏矩形；分段只有 3 段时每段自然 ≥60dp，主要风险在底部两个胶囊按钮与帮助按钮。

**3. 12 档 Dynamic Type 的缩放策略与「按优先级放大」**
- 借什么：7 + 5 = 12 档缩放表（Body 17→53、Large Title 34→60）、大字号时堆叠重排、图标随字号放大、不截断（A）。
- 怎么落到自绘设置页：`Ui.sp()` 已经跟随系统 fontScale；建议把字号按 Apple 比例换算成相对阶梯（正文基准 ×1.0，标题 ×1.2–2.0），设置 fontScale 上限 2.0，正文与状态标题全量放大、分组标签与等宽元信息限幅 1.3×；fontScale > 1.3 时状态卡三列指标与分段行自动纵向堆叠（`SegmentedRow` 已有折叠逻辑，可复用）。
- 风险：`StaticLayout` 按 (字号, 宽度) 缓存，fontScale 变化要整体重建；等宽诊断 8 行在 2.0× 下会溢出卡片宽度，需要横向滚动或自动换行。

**4. 「不靠颜色单独传意」——开关、分段、状态点、键位图全部双编码**
- 借什么：Differentiate Without Color；「Avoid relying solely on different colors to communicate state」；用形状、图标、文字补充（A）。
- 怎么落到自绘设置页：状态点除 success / warning / danger 三色外保留文字标题与不同符号（圆点 / 三角 / 叉）；开关除赭石色外保留滑块位置与轨道内小标记；分段选中态用滑块 + 字重 + 字色三重编码；键位图「已映射 / 未映射 / 选中」分别用填充、虚线与图标区分，而不只是浅灰。
- 风险：加符号与描边会增加 `onDraw` 分支和视觉噪音，削弱「纸墨仪」的克制；未映射键用虚线可能被误读为禁用，需要副标题文案兜底。

**5. Reduce Motion 全量降级 + 可中断动效**
- 借什么：Reduce Motion 五条（收紧弹簧、跟随手势、不做 z 轴深度、位移改淡入淡出、避免进出模糊）+「Let people cancel motion」+ iOS 26 的可中断转场（A）。
- 怎么落到自绘设置页：把散落在 `StatusCardView`、`DiagnosticsCard`、`HelpSheet`、`KeyboardCardView`、`SnackbarView` 的时长统一收口到 `Ui.animationsEnabled()`；除 `ValueAnimator.areAnimatorsEnabled()` 外再读 `Settings.Global.ANIMATOR_DURATION_SCALE`，为 0 时呼吸环静态、键位演示只显示终态、面板与诊断展开直接落到终态；分段滑块与开关动画改为从当前值起步（不重置），诊断展开中途再点按能从当前高度反向。
- 风险：`areAnimatorsEnabled()` 已是主开关，额外读 Global 设置需要处理 `Settings` 读取异常（已有 try/catch 模式）；可中断动画会提升 `ValueAnimator` 状态管理复杂度，注意 `onDetachedFromWindow` 时取消，避免泄漏。

**6. 用「渐进披露 + 少而准的设置」重排信息架构**
- 借什么：Settings 页五条（好默认值、最小化设置数、任务选项就地、不重复系统设置、标签写「开启时发生什么」）+ segmented ≤5 段 + context menu 只放相关项（A）。
- 怎么落到自绘设置页：保留 4 行偏好但把「详细日志」降级进诊断卡、把「外观」注明「跟随系统为默认」；诊断卡默认折叠（已做）且异常时自动展开头部说明；「更多」区的帮助 / 更新 / 仓库三项按使用频率排序，帮助放最前；所有行副标题写成「开启时会怎样」而非「关闭时会怎样」。
- 风险：Apple 明确反对 App 自带外观开关（Dark Mode 页），而 Android 没有全局 per-app 强制，这项要作为「有意识的例外」在设计文档里注明；把「详细日志」藏进诊断会增加排障时的查找成本。

**7. concentric 圆角与按钮层级语法**
- 借什么：fixed / capsule / concentric 三形状（子半径 = 父半径 − 内边距）、每屏 1–2 个 prominent 按钮、用样式不用尺寸区分主次（A）。
- 怎么落到自绘设置页：卡片 20dp、内边距 16dp 时内层圆角应为 4dp，或把内边距改为 8dp 让内层 12dp 与现有键帽 / 按钮 10dp 接近；开关、分段轨道、胶囊按钮统一用 capsule（半径 = 高度 ÷ 2）；保留「重新查询」为主按钮，把「复制诊断」降为 gray/plain 样式，避免同尺寸同色两个按钮并列。
- 风险：改圆角会牵动 `CardLayout` 及各 View 的 Path、阴影与 `PaletteTest` 截图基线；全盘 capsule 化会让页面明显「iOS 化」，与「纸墨仪」的 10–20dp 圆角纸卡语言冲突，建议只在交互控件（开关、分段、按钮）用 capsule。

**8. 去掉「定时自动消失」的提示条**
- 借什么：「Minimize use of time-boxed interface elements… Prefer dismissing views with an explicit action」（A，Accessibility 页 Cognitive）。
- 怎么落到自绘设置页：`SnackbarView` 从 `postDelayed(dismiss, 3200)` 改为「手动关闭 + 最短停留 2 s（仅成功类）+ 不自动消失（错误类）」；「复制诊断」「检查更新」这类结果优先内联到诊断卡 / 更多行尾，只有「设置已生效」这类轻量确认用提示条并可撤销。
- 风险：不自动消失会遮挡键位图或底部按钮，需要给它固定在顶栏下方、不盖住可点区域，且 TalkBack 要播报；常驻提示会增加「撤销」状态管理的复杂度。

---

**来源（本次联网直取，2026-12-28）**：developer.apple.com/design/human-interface-guidelines/ 下 design-principles、layout、typography、color、materials、motion、accessibility、buttons、toggles、segmented-controls、sliders、sheets、alerts、context-menus、lists-and-tables、settings、dark-mode、icons、images、branding、writing、voiceover、playing-haptics、feedback、loading；developer.apple.com/documentation/technologyoverviews/adopting-liquid-glass；WWDC25 sessions 219 / 356 / 284 / 243 讲稿；WWDC23 session 10158（弹簧参数，经搜索摘要转述）；UIKit `UIButton.Configuration` 文档（经搜索摘要转述）；iOS 27 Liquid Glass 细化（MacRumors / MacStories 等转述，B 级）。
