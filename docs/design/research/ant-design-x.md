# Ant Design X 研究档案

| 字段 | 内容 |
| :--- | :--- |
| 名称 | Ant Design X（`@ant-design/x`，monorepo 另含 `@ant-design/x-markdown`、`x-sdk`、`x-card`、`x-skill`） |
| 维护方 | 蚂蚁集团 Ant Design 团队（GitHub `ant-design/x`，MIT） |
| 官方地址 | https://x.ant.design · https://github.com/ant-design/x · npm `@ant-design/x` |
| 研究日期 | 2026-12-28 |
| 版本快照 | `@ant-design/x` **2.10.0**（npm 与 GitHub Release 均为 2026-10-29）；1.0.0 为 2024-11-22，2.0.0 为 2025-11-22；仓库 `pushed_at` 2026-12-24 |
| 证据等级 | **A（在线核对）**：范式与规范取自 x.ant.design 及仓库 `packages/x/docs/spec/*.zh-CN.md`；数值取自组件源码 `style/*.ts`、`hooks/useTyping.ts` 与 AntD seed；版本、体积、活跃度取自 npm registry 与 GitHub API。文中【推断】= 我的推论，【未联网核对】= 未查证 |

## 1. 身份与定位

- 蚂蚁 Ant Design 团队面向 AI 产品的 **React 组件库 + 设计范式**：设计层是 RICH 范式与四阶段规范，资产层是原子组件；官网口号 "Craft AI-driven interfaces effortlessly"。
- 时间线（npm registry）：仓库 2024-05-09 创建 → 2024-09-06 首个 alpha → **1.0.0 2024-11-22** → **2.0.0 2025-11-22**（v2 重构为 monorepo，与 Ant Design 6.0 在 SEE Conf 2025 同期，媒体报道）→ 2.10.0 2026-10-29。2026 年 1–10 月连发 2.2.1 至 2.10.0，活跃度高。
- 社区（2026-12-28 GitHub API）：4,891 stars、1,185 forks、160 open issues、25 watchers；未归档。
- 组成：`x` 有 24 个目录，其中 16 个对外组件（Actions、Attachments、Bubble、CodeHighlighter、Conversations、FileCard、Folder、Mermaid、Notification、Prompts、Sender、Sources、Suggestion、Think、ThoughtChain、Welcome）+ XProvider；`x-markdown` = 流式 Markdown 渲染；`x-sdk` = 数据流 hooks（useXChat / useXConversations / Chat Provider，v2 删除 useXAgent）；`x-card` = A2UI 动态卡片；`x-skill` = 技能 CLI。
- 官网首页把移动端 "Mobile - APP" 标为 "In development, stay tuned"（2026-12-28 抓取）。**结论：X 是桌面 Web 起家的体系，没有成文的移动端规格，对 411dp 自绘设置页只能借范式、状态与时序，不能借尺寸。**（【推断】）

## 2. 设计哲学与核心理念

- **RICH 范式**（基于蚂蚁内部 50+ AI 产品实践，2023 年底成立 AI 设计研究小组；原序 IRCH，为便于记忆改序）：
  - **Role 角色** — AI 扮演某种身份角色来匹配用户意图，保障互动顺畅、符合预期；三原则：真实一致（性格/视觉/语言/行为前后一致）、流畅自然（语法/语气/逻辑自然）、有人情味（情感适应、语言丰富、互动个性化、视觉表现力）。
  - **Intention 意图** — 听懂用户意图，自动完成方案计划和步骤拆解；规范要求明确意图类型（清晰/模糊、咨询/执行）、提供意图预期（告知能力边界）、引导意图表达。
  - **Conversation 会话** — 模糊意图通过会话逐步对焦、拆解，指令结合其中。通用原则：①信息充分且真实（写明引用数据源、告知能力界限）②话术清晰易懂（任务相关、词汇普及、术语一致、句式简洁）③自然友好并尊重用户（回避敏感话题、不主动输出未请求的信息）。
  - **Hybrid UI 混合界面** — 执行动作与结果反馈承载在融合多种交互方式的界面中；三类模式：**Do 为主**（Quick Bar、固定指令式、内嵌生成式）、**Do + Chat 均衡**（双区联动、交互式操作气泡）、**Chat 为主**（侧边 Copilot、独立 Web Bot）。
- **用户感知 AI 的四阶段**（Hybrid UI 规范）：**唤醒 Awaken**（欢迎&提示、AI 标识）→ **表达 Express**（用户输入、用户发送、快捷命令、槽位填词、引用输入）→ **确认 Confirm**（生成过程：动画加载 / 流式输出 / 进度展示；生成失败 / 终止；思考过程）→ **反馈 Feedback**（结果展示；结果应用：复制、重新生成、反馈、删除、朗读、引用）。
- **确认分级**（confirm 规范）：错误成本高或不可逆操作 → **显性确认**（暂停并等待明确同意）；低风险 → **隐性确认**（在后续响应里复述关键参数）；高置信度 → **无需确认**。
- **对设置页的定位**：设置页属于「Do 为主，偶发自动化快捷指令」——AI 式的等待、生成、确认只是局部，不应把设置做成聊天。【推断】

## 3. 度量体系

继承 Ant Design seed：`fontSize 14`、`sizeUnit/sizeStep 4`、`controlHeight 32`、`borderRadius 6`、`lineWidth 1`、`motionUnit 0.1s`。派生：间距 4/8/12/16/20/24/32/48；圆角 `XS 2 / SM 4 / 6 / LG 8`；控件高 `16/24/32/40`；动效 `Fast 0.1s / Mid 0.2s / Slow 0.3s`；默认缓动 `cubic-bezier(0.645, 0.045, 0.355, 1)`。

| 组件 token（源码 `prepareComponentToken` / 样式核对） | 数值 |
| :--- | :--- |
| Bubble 内容块 | `paddingBlock 12`、`paddingInline 16`、`minHeight 46`（22 行高 + 24）；正文 14 / 1.5714 |
| Bubble shape / variant | `default` 圆角 12；`round` 半高 23；`corner` 圆角 12 + 起角 2；filled（`colorFillContent` 底）/ outlined（1px `colorBorderSecondary`）/ shadow（`boxShadowTertiary`）/ borderless（无内边距） |
| Bubble.System / List | System：字号 12、`paddingInline 12`、`paddingBlock 8`、`minHeight 38`；列表项上下 16，start 气泡右留 15%、end 气泡左留 15%；滚动条 8px |
| Sender | 圆角 12、`boxShadowTertiary`、内边距 12、`autoSize { maxRows: 8 }`、操作按钮 32×32；内容最大宽 = 100% − 40 |
| Conversations | 条目高 40、左右 8、圆角 8、过渡 0.2s；新会话按钮 padding 8/12、圆角 8、主色 15% 底 |
| Prompts / Welcome | Prompts 项 padding 12/16、圆角 8、1px 描边、过渡 0.3s；Welcome filled padding 16/12、圆角 8、标题 `fontSizeHeading3 24`、gap 16 |
| ThoughtChain | `iconSize 14`、`itemBorderRadius 6`、节点 padding 12、连线 1px `colorFillContent`（solid / dashed / dotted / false） |
| Attachments / FileCard | `maxCount`、`overflow wrap｜scrollX｜scrollY`、placeholder `inline｜drop`；FileCard `size small｜default`、文件大小字段 `byte` |

【推断】整体是 4px 网格、14px 正文、32px 控件、8px 主圆角的桌面密度，直接平移到触摸屏会偏小；**只借 4px 网格与 12/16 的内外边距关系，不借字号与控件高**。

## 4. 色彩与表面

- Seed：`colorPrimary #1677ff`、`colorSuccess #52c41a`、`colorWarning #faad14`、`colorError #ff4d4f`，外加 blue / purple / cyan / green / magenta / red / orange / yellow / volcano / geekblue / gold / lime 预设色板；暗色由算法派生（各别暗色值【未联网核对】）。
- 组件只消费语义别名：文本 `colorText / Secondary / Tertiary / Description / Quaternary`；表面 `colorBgContainer / Layout / Elevated / ContainerDisabled`；填充 `colorFill / Secondary / Tertiary / Quaternary / Content`；边框 `colorBorder / Secondary`。
- **表面层级靠中性填充，不靠彩色**：Bubble 默认 `filled` 只是 `colorFillContent`；欢迎卡、Prompts 也是中性底 + 1px 描边，无渐变、无毛玻璃。
- **没有独立「AI 色」**：AI 身份靠四芒星闪光标识（wake-up-ai-icon 规范）+ 官网首页的蓝紫渐变（抓取 x.ant.design：127°/180° 线性渐变 `#6fb3e2→#6c57ff`、`#ba2cb8→#6c37e8`、`#d857ff→#8594ff`、`#f7c348→#f75972`）。组件内部强调一律 `colorPrimary`（loading 三点、输入光标、ThoughtChain 进行中）。
- 状态与禁用：ThoughtChain status 进行中 = `colorPrimary`、成功 = `colorSuccess`、失败 = `colorError`；禁用态统一 45% alpha（如 `colorPrimaryDisabled rgba(22,119,255,0.45)`）；主色低透明度铺底（`creationBgColor rgba(22,119,255,0.15)`）。
- 光效只有三种：扫光 blink（`linear-gradient(90deg, transparent, colorTextBlink, transparent)` 1s）、流式光标闪烁、淡入；**没有大面积发光或光晕**。
- 映射到「纸墨仪」：`muted↔fillTertiary`、`card↔bgContainer`、`border↔borderSecondary`、`primary↔colorPrimary`、`accentSoft↔creationBgColor`；借「层级数量与低透明度铺底」，不借蓝色相。

## 5. 排版体系

- 字族：`-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans', sans-serif, 'Apple Color Emoji', 'Segoe UI Emoji', 'Segoe UI Symbol', 'Noto Color Emoji'`；等宽 `'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, Courier, monospace`。
- 字阶：基准 14，按 `base × e^(i/5)` 取偶 → 12 / 14 / 16 / 20 / 24 / 30 / 38；行高 `(fontSize + 8) / fontSize` → 12→1.667、14→1.571（22px）、16→1.5、24→1.333；不用负字距，靠字号 + 行高建立层级。
- 对话文本：Bubble 正文 14 / 1.5714，`white-space: pre-wrap; word-break: break-word`；System 气泡 12；ThoughtChain 标题/描述 14，描述用 `colorTextDescription`，`white-space: break-spaces`。
- Markdown（`@ant-design/x-markdown`）：基于 `marked`，自称 100% CommonMark + GFM，默认安全；任意标签可映射为自定义组件（Think、Sources 就是 Markdown 自定义标签的映射）；插件含 LaTeX（katex）、代码高亮、Mermaid、表格。
- 代码块（CodeHighlighter）：专用容器 + 等宽 + 语法高亮（`react-syntax-highlighter`，`prismLightMode` 默认按需加载语言）+ 头部语言名 + 复制按钮（默认开）；`showLineNumber` 默认 false、`wrapLongLines` 默认 false；过长横向滚动保持格式（结果展示规范）。
- 流式排版：未写完语法默认 `incompleteMarkdown: 'placeholder'` 扣住或占位，可选 `'complete'` 立即按完整文本显示；`incremental` 在顶格 ATX 标题处分段，只重解析增长中的最后一段；`maxSentenceChars` 120 防止长 URL 或单行 JSON 长时间不显示；尾缀默认 `▋`。

## 6. 组件语法

| 组件 | 形态与关键属性 | 状态 / 行为 |
| :--- | :--- | :--- |
| Welcome | icon / title / description / extra；`variant filled｜borderless` | 传达能力范围与预期，「降低学习成本」；filled 为中性底卡片 |
| Prompts | items（label / description / icon / disabled / children 嵌套）、title、`vertical`、`wrap`、`fadeIn`、`fadeInLeft` | 与当前上下文相关的预定义问题；嵌套渲染为 `subList / subItem` |
| Suggestion | 输入触发（children 渲染函数给 `onTrigger` / `onKeyDown`）、items 可嵌套、`block`、`open`、`onSelect` | 输入框快捷提示浮层 |
| Conversations | items（含 divider）、`activeKey`、`menu`、`groupable`（Today / Yesterday 折叠带计数）、`creation`、`shortcutKeys`（Alt/⌥+数字切会话、⌘/Win+K 新建） | 多会话管理；条目高 40 |
| Bubble | `placement start｜end`、`variant`、`shape`、`loading`、`typing`、`streaming`、`editable`（2.0）、header / footer / avatar / extra 插槽、`contentRender` | `MessageStatus`：local / loading / updating / success / error / abort |
| Bubble.List / System / Divider | List：`items`（key、role 必填）、`autoScroll` 默认 true、`role` 默认配置；System 默认 `variant=shadow`；Divider 分隔线 | `streaming=true` 期间不触发 `onTypingComplete`，直到 `streaming=false` 且内容播完 |
| Sender | value、placeholder、`loading`、disabled、readOnly、`onSubmit`、`onCancel`、`submitType enter｜shiftEnter`、`autoSize { maxRows: 8 }`、prefix / header / footer / suffix、`allowSpeech`、词槽（slotConfig / skill） | loading 时发送按钮切为 LoadingButton，点击触发 `onCancel` |
| Attachments / FileCard | items、maxCount、overflow、placeholder（inline / drop）、imageProps、`cardType` | 文件卡片；上传状态继承 antd Upload |
| ThoughtChain / Think / Sources | ThoughtChain：items（title、description、content、footer、icon、collapsible、blink、status）、line、expandedKeys、`destroyOnHidden` 默认 true；Think：title、loading、`defaultExpanded` 默认 true、blink；Sources：items、inline、`popoverOverlayWidth 300` | ThoughtChain status：loading / success / error / abort |
| Actions | items、`variant borderless｜outlined｜filled`；子组件 Copy（text / icon）、Feedback（like / dislike / default）、Audio（default / loading / running / error）、Item（status） | 复制后图标切完成态；反馈即时选中 |

## 7. 动效规律

| 场景 | 参数（源码核对） |
| :--- | :--- |
| 时长阶梯 | AntD：Fast 0.1s / Mid 0.2s / Slow 0.3s；折叠展开 height + opacity 0.2s ease-in-out；Prompts hover 0.3s |
| Bubble loading | 3 个 4px `colorPrimary` 圆点；`loadingMove` 2s linear infinite（0%→0，10% +4px，20% 0，30% −4px，40% 0，其余静止）；三点延迟 0 / 0.2 / 0.4s |
| Bubble typing | `{ effect: 'typing', step: 6, interval: 100, keepPrefix: true }`；`effect` 默认 `fade-in`（每步 1s linear 淡入）；光标 `|` 在 `:last-child::after`，字重 900，左距 0.1em，`cursorBlink 0.8s linear infinite`（1→0→1） |
| x-markdown 流式 | 打字机 `minCps 24 / maxCps 3000`（随 chunk 节奏自适应），`char` 或 `sentence`（分隔符 `。！？.!?\n`），`maxSentenceChars 120`，`pauseMs` 默认 0；淡入 200ms ease-in-out；尾缀 `▋` |
| ThoughtChain 扫光 | `blink` 1s linear 渐变扫过文字（`animationFillMode: forwards`）；节点 hover 0.2s；展开 0.2s |
| 减少动态效果 | x-markdown highlight 淡入在 `prefers-reduced-motion: reduce` 时不淡入；Bubble 的 `useTyping` 源码未见 reduced-motion 判断（grep 未命中）→ 由应用层关闭 `typing` / `enableAnimation`；XProvider 继承 antd ConfigProvider 的主题能力【未联网核对：motion 全局开关】 |

节奏原则（规范原文）：动画加载「即时触发、简洁克制」；流式输出「默认使用打字机光标效果……但在模型响应速度非常快时，应直接展示完整内容」；思考过程「耗时较长展示完整步骤，耗时较短仅展示当前思考状态」。

## 8. 信息密度与信息架构

- **一次只给一件事**：四阶段各有单一目标；唤醒阶段只列 2–3 个高频功能，「避免详述细节」，「而不是给他们一种正在接受教程的感觉」（start 规范）。
- **渐进呈现**：思考细节可展开/收起（Think 默认展开，ThoughtChain 节点 `collapsible` 默认 false）；结果超过一屏提供折叠、默认预览；参考来源默认收起、hover 或点击看详情（结果展示规范；注意 Sources 组件 `defaultExpanded` 代码默认 true，规范与实现不一致）。
- **可中断**：停止生成放在输入框附近；发送按钮 loading 即取消；用户主动终止后**保留已生成内容**并清晰提示当前状态；系统终止要说明原因并给建议。
- **请求节奏**：同一意图两次尝试失败后主动结束、承认局限、给替代方案；退出 / 取消 / 停止 / 再见默认支持，「除非会丢失重大进展，否则不要进行二次确认」（end 规范）。
- **确认节奏**：不可逆或错误成本高才显性确认，其余隐性确认或无需确认（见 §2）。
- 【推断】这是「任务对话」的节奏；设置页应借「先结论、后细节、失败给下一步、可中断」，而不是把设置项做成对话轮次。

## 9. 可访问性

- 官方规范目录没有独立无障碍章节（仓库 `packages/x/docs` 无 accessib / a11y 文件）；2025 年 SEE Conf 的媒体报道把「增强无障碍（Accessibility）支持」列为 X 2.0 之后的未来计划（二手来源）。
- 工程侧有 `jest-axe` 的 `accessibilityTest` 做组件级扫描；`aria` 等通用属性透传 antd。
- 源码事实：`Bubble.tsx` / `Sender.tsx` 自身不输出 `aria-live`、`aria-busy`、`role`；快照中的 `aria-live="polite"` + `aria-busy="true"` 来自 antd `Spin`。**流式文本没有内建的 `aria-live="polite"` 节流播报**。
- 做得好的：状态用图标 + 颜色双编码（ThoughtChain 四态）；装饰图标 `aria-hidden`；Sender 的 Enter / Shift+Enter 可配置；Conversations 提供 Alt+数字、⌘/Win+K 快捷键；disabled 语义完整。
- 对比度没有公开契约；AntD 默认 `colorTextTertiary ≈ rgba(0,0,0,0.45)` 在白底约 3.4:1，只够大字或非文本（【推断】，按默认 token 估算）。
- 【推断】对自绘 Canvas：无障碍只能自建，X 可抄的是「状态数据化」这个做法，而不是任何实现。

## 10. 反模式

| 反模式 | X 的立场（规范依据） |
| :--- | :--- |
| 教程式欢迎、一次讲完能力 | start：简单列举 2–3 个高频功能，避免详述细节，不制造「正在接受教程的感觉」 |
| 让用户背命令 | hint：「不要让用户发出固定指令」「给提示而不是命令」，用动词短语描述可执行动作 |
| 信息过载、满屏强调 | 结果展示：长内容折叠、高亮加粗控制频率；生成过程：思考细节展开/收起；参考来源默认收起 |
| 黑盒等待、为动效而打字机 | 生成过程：流式输出及时响应；「响应速度非常快时，应直接展示完整内容」；进度用真实百分比或阶段，长任务给预估时间 |
| 假进度、来源不明的断言 | 【推断】由「信息充分且真实：写明引用数据源」「告知能力界限」推出，规范无「假进度」原词 |
| 无退路（不能停、停了清空） | 用户输入：停止生成在输入框附近；终止后「保留已生成内容，清晰提示当前状态」 |
| 纠缠、过度道歉、过度承诺 | error：两次失败后主动结束、承认局限、给替代方案；end：避免一直说「对不起」，仅在有计划构建时才说「我还不能做 X」 |
| 多余二次确认 | end：「除非会丢失重大进展，否则不要进行二次确认」；显性确认只留给不可逆或高错误成本操作 |
| 角色跳戏、术语漂移 | 真实一致：性格/视觉/语言/行为前后一致；会话规范：术语一致性 |
| 越界打扰 | 会话规范：对用户未主动请求的信息保持谨慎，回避敏感话题 |

## 11. 工程代价

| 项 | 实测 / 原文 |
| :--- | :--- |
| peer 依赖 | `react >=18`、`react-dom >=18`、**`antd ^6.1.1`**（2.0 起要求 antd 6.x；迁移文档称 2.1.0 兼容多数 antd 5.x 组件但部分样式有差异） |
| 运行时依赖（`@ant-design/x` 2.10.0） | `@ant-design/cssinjs ~2.1.2`、`@rc-component/motion`、`react-syntax-highlighter ^16.1.0`、`mermaid ^11.12.1`、`@ant-design/icons ^6`、`@ant-design/colors ^8`、`lodash.throttle`、`clsx`、`fast-color`、`resize-observer`、`@babel/runtime` 等 |
| 包体积（npm `dist.unpackedSize`，未压缩，2026-12-28） | `x` 19.9 MB / 666 files；`x-markdown` 6.2 MB / 207（marked、katex、dompurify、html-react-parser）；`x-sdk` 3.3 MB；`x-card` 0.3 MB；`x-skill` 0.6 MB（CLI） |
| 主题接入 | `XProvider` 继承 antd `ConfigProvider`；locale 需合并 `antd/locale/zh_CN` 与 `@ant-design/x/locale/zh_CN`；token 走 seed → alias → 组件 token |
| 与 AntD v5 关系 | v1 基于 AntD 5.x；v2 要求 AntD 6.x；v2 破坏性变更：删 `useXAgent`、`messageRender→contentRender`、`actions→suffix`、`Attachments.FileCard→FileCard` |
| 可移植性 | 范式、四阶段、状态枚举、时序数值、文案原则与框架无关，可移植；组件代码（React + CSS-in-JS + DOM）不可移植到 Android Canvas；对本项目（Java 17、无 AndroidX、百 KB 级 APK）只能手抄常量与规则【推断】 |

## 12. 审美取向

- **一句话气质**：克制、专业、略带未来感的「企业级 AI 工作台」——Ant 蓝 + 中性灰 + 细描边 + 8px 圆角，AI 感只从四芒星标识与官网蓝紫渐变透出，产品界面内部几乎无渐变。
- **三个关键词**：克制（中性填充分层）、秩序（4px 网格 + 固定状态色）、内容优先（动效只服务等待预期）。
- **一眼认出的形式特征**：四芒星 AI 标识；start / end 两侧圆角气泡（12 / 半高 23 / 起角 2px）；三点主色 loading；流式光标 `|` 与尾缀 `▋`；带连线与四态图标的 ThoughtChain；输入框右下角圆形发送/停止按钮；Prompts 推荐卡片；蓝紫渐变首页。

## 来源（2026-12-28 抓取）

- 官网与规范：https://x.ant.design/ · https://x.ant.design/docs/spec/introduce-cn · https://ant-design-x.antgroup.com/docs/spec/{wake-up-welcome-message,expression-user-send,confirm-generation-process,feedback-result-display}-cn
- 组件文档：https://x.ant.design/components/{bubble,sender,conversations,prompts,welcome,suggestion,attachments,thought-chain}-cn
- 仓库源码（main）：`packages/x/components/{bubble,sender,conversations,prompts,welcome,thought-chain,style}/**`、`packages/x/docs/spec/*.zh-CN.md`、`packages/x/docs/x-markdown/*.zh-CN.md`、`packages/x/docs/react/migration-v2.zh-CN.md`、`packages/x/package.json`、`packages/x/tests/shared/accessibilityTest.tsx`
- AntD 令牌：`ant-design/ant-design` 的 `components/theme/themes/seed.ts` 与 `shared/gen*Token.ts`
- 版本与统计：npm registry `@ant-design/x`（及各子包）· GitHub API `repos/ant-design/x`、`releases`、`git/trees/main`

## 对下滑快捷键设置页的可借鉴清单

**1. 过程四态 + 默认折叠的明细**
- 借什么：ThoughtChain 的 loading / success / error / abort 四态数据化；耗时短只给当前状态、耗时长才展示完整步骤，细节默认收起（Think / Sources 规范）。
- 怎么落到自绘设置页：诊断卡、检查更新、重新查询共用一个状态枚举驱动状态点、副标题、按钮与无障碍描述；折叠只露一句结论 + 状态点，展开才画 8 行等宽明细；「查询中」在一行内用 1s 线性亮带扫过（借 ThoughtChain blink），不用旋转菊花；成功/失败用图标 + 文案双编码。
- 风险：扫光每帧 `invalidate` 会破坏 0 掉帧——只在单行、仅页面可见时跑，`ValueAnimator.areAnimatorsEnabled()` 为 false 时直接落终态；折叠入口必须是文字「查看详情」而非纯图标。

**2. 「停止/取消」原地替换主按钮**
- 借什么：Sender 的 `loading → LoadingButton + onCancel`，停止生成放在输入框附近——异步操作进行中，原按钮原地变取消，不新增第二个按钮。
- 怎么落到自绘设置页：「检查更新」「重新查询」点按后原地变「停止」，再点即取消并显示「已取消」；用请求序号或 `AtomicBoolean` 丢弃迟到回调；取消后保留上次结果与时间戳（借「终止后保留已生成内容」）。
- 风险：竞态——迟到结果不能覆盖新状态；「已取消」用中性色与「失败」区分，不占用 danger。

**3. 就地反馈，删除或不可逆才二次确认**
- 借什么：Actions.Copy 点击后图标切完成态、Feedback 立即选中；end 规范「除非会丢失重大进展，否则不要进行二次确认」。
- 怎么落到自绘设置页：「复制诊断」在 180–240ms 内切对勾（与现有 Snackbar 二选一为主，不要重复说同一句）；「重新查询」不弹确认；帮助面板下拉关闭不询问；将来若有「重置全部设置」再上确认弹层。
- 风险：对勾图标必须预建（`VectorDrawable` 或复用 Path），`onDraw` 零分配；Snackbar 3.2s 与按钮对勾要错开信息层级。

**4. 异常文案三件套 + 两次止损**
- 借什么：error 规范——明确错误信息、解释原因、给可执行的下一步；两次尝试失败后主动停止、不纠缠；避免过度道歉与过度承诺；失败提示「醒目但不刺激」。
- 怎么落到自绘设置页：状态卡异常态副标题直接写动作（如「未检测到豆包输入法进程 · 点按重新查询」）；诊断失败保留旧数据 + 时间戳；检查更新连续失败两次后按钮改为「打开 GitHub 发布页」；文案不用「请稍后重试」「对不起」。
- 风险：诊断涉及 root 与输入法进程，不得暴露路径等敏感信息；文案须与 `docs/acceptance.md` 的排障措辞一致，避免两套说法。

**5. 流式节奏只服务等待预期，不逐字打完**
- 借什么：Bubble typing（step 6 / interval 100ms）与 x-markdown（minCps 24 / maxCps 3000、maxSentenceChars 120、淡入 200ms、尾缀 `▋`），以及「响应很快时直接展示完整内容」。
- 怎么落到自绘设置页：唯一保留的过程动画是键位图下滑演示（520ms）与结果文本 200ms 淡入；诊断明细、更新结果、Snackbar 一律直接出现；若刷新时需要「正在写」的暗示，只在末尾放 1 个静态 `▋` 或 0.8s 闪烁光标，且只作用于单行。
- 风险：设置页是工具不是聊天，逐字动画会把 100ms 能读完的状态拖到 1s 以上；必须响应减少动态效果；演示动画不得阻塞输入。

**6. Token 三层：seed → 语义别名 → 组件 token**
- 借什么：X 组件只读 `colorFillContent / colorTextDescription` 等别名，尺寸与动效也全部 token 化（`typingAnimationDuration`、`itemBorderRadius`、`iconSize`）。
- 怎么落到自绘设置页：`Palette.java` 管颜色；在 `Ui.java` 增设尺寸/圆角/时长常量表（页边距 16、卡片圆角 20、间距 4/8/12、时长 140/240/260/520ms），`DiagnosticsCard`、`KeyboardCardView`、`StatusCardView` 不再写字面量；`PaletteTest` 扩成 token 契约测试。
- 风险：不要照抄 AntD 的 14px 正文、32px 控件、8px 圆角——411dp 手机上沿用 13.5–19sp 字阶、20dp 圆角与 ≥48dp 触摸目标；只借层级与命名，不借数值。

**7. 色彩纪律：中性填充分层，强调色只给状态与主操作**
- 借什么：Bubble filled 用 `colorFillContent`、禁用态统一 45% alpha、主色只出现在 loading 点 / 光标 / 进行中图标；AI 感靠四芒星标识而非渐变。
- 怎么落到自绘设置页：维持「纸墨仪」现状——赭石只给开关、选中键、主按钮、呼吸环；新增任何「智能」装饰只用现有赭石 + 呼吸环，不引入渐变或光晕；映射键类浅底继续用现有 `accentSoft`（相当于 15% 主色铺底）。
- 风险：与现有「单遍 Canvas，无模糊 / 光晕」约束冲突；`RadialGradient` / `LinearGradient` 大范围填充在低端机上成本高，且稀释暖纸 / 墨的品牌辨识。

**8. 无障碍：抄「状态数据化」，不抄实现**
- 借什么：X 把每次交互显式建模为 `MessageStatus`（6 态）与 ThoughtChain status（4 态），同一份状态驱动视觉；但 Bubble / Sender 源码没有内建 `aria-live`，这是其公开缺口（SEE Conf 2025 把无障碍列为未来计划）。
- 怎么落到自绘设置页：每个自绘卡片持有状态枚举，只在**终态**发一次 `AccessibilityEvent` 或 `announceForAccessibility`（如「诊断完成：一切正常」）；loading、扫光、呼吸环对 TalkBack 静默；开关保留 `Switch + checked + stateDescription`，分段保留 `RadioGroup`，触摸目标 ≥48dp。
- 风险：Canvas 自绘无子节点，必须整卡手写虚拟无障碍节点或聚合 `contentDescription`；播报过频会打断 TalkBack；这是 X 没有解决的区域，不能以它为依据。
