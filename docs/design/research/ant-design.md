# Ant Design 研究档案

| 项 | 内容 |
| :--- | :--- |
| 名称 | Ant Design（React 实现包名 `antd`） |
| 维护方 | 蚂蚁集团（Ant Group）体验技术部 / Ant Design 团队，MIT 开源，社区贡献 |
| 官方地址 | <https://ant.design> · <https://github.com/ant-design/ant-design> |
| 研究日期 | 2026-12-28 |
| 版本基线 | antd **6.7.5**（npm latest，2026-12-24 发布）；v5 维护线 5.29.3（2025-12-18）；v5.0.0 2022-11-18，v6.0.0 2025-11-21（npm）/ 公告 11-22 |
| 证据等级 | **A**：官方文档 + 官方仓库 `master` token 源码 + npm registry 联网核对；对比度、色板、包体为本机实测 |
| 标注约定 | `[文档]` 官方文档原文核对 · `[源码]` 读 token 生成源码 · `[实测]` 本机计算/运行 · `[三方]` 第三方统计 · `[推断]` 研究者推断 |

> 一句话结论：Ant Design 是「确定性优先」的企业级中后台设计系统；它最可迁移的不是蓝白外观，而是 **Seed → Map → Alias 的纯函数派生链**、**状态色成套出现**、**variant × color × size 正交枚举**、**动效收成 3 档时长 + 命名曲线** 这四件工程结构。默认色板与 32dp 桌面密度不能照搬到 411dp 触屏。

---

## 1. 身份与定位

- **是什么**：蚂蚁集团开源的企业级 UI 设计语言 + React 组件库，口号 "An enterprise-class UI design language and React UI library"（npm `description` 原文）。2015 年起公开开源，MIT。
- **体量（2026-12 快照）**：GitHub 约 100.8k stars、约 54.6k forks、2,600+ contributors、近一年 52/52 周有提交 `[三方]`；npm `antd` 周下载 5,342,185（2026-12-21～27），`@ant-design/icons` 周下载 6,087,477 `[实测]`。第三方健康报告指出 bus factor = 2（头部贡献者集中）`[三方]`。
- **组件规模**：v6.7.5 组件总览共 79 条 = 73 个官方组件 + 6 个重型组件（ProComponents）；`List` 已标弃用 `[文档]`。
- **版本脉络**：v5（2022-11）引入 Seed/Map/Alias token 与 CSS-in-JS；v6.0.0（2025-11）改为默认纯 CSS 变量、新增全组件语义结构 `classNames`/`styles`、`zeroRuntime`、遮罩模糊、要求 React ≥18，并停止支持 IE；v5 公告称进入 1 年维护期（至 2026-11 前后）`[文档]`。
- **生态**：Ant Design Pro / ProComponents（ProLayout、PageContainer）、Ant Design Mobile（独立移动体系，不在本档范围）、Ant Design X（AI 场景，未核对）、`@ant-design/icons`、`@ant-design/colors`、`@ant-design/cssinjs`。
- **定位判断** `[推断]`：中后台桌面 Web 的事实标准，强在表单、表格、弹层等「高密度工作台」；不是移动端设计系统，直接搬上手机需重做尺寸与密度。

## 2. 设计哲学与核心理念

**四条设计价值观**（官方 values 页原文要点 `[文档]`）：

| 价值观 | 官方子项 | 要义 |
| :--- | :--- | :--- |
| 自然 | 感知自然 · 行为自然 | 视觉/听觉/触觉遵循自然规律降低认知成本；按场景组织功能，节约脑力体力 |
| 确定性 | 设计者确定 · 用户确定 | 「高确定性、低合作熵」；保持克制（能做但想清楚不做）、面向对象的方法（把色值换算、间距排版抽象成对象）、模块化设计；跨产品/终端/系统一致 |
| 意义感 | 结果的意义 · 过程的意义 | 明确目标、即时反馈；挑战适中、全情投入（「如无必要，勿增实体」） |
| 生长性 | 价值连接 · 人机共生 | 提升功能与价值的可发现性；人、机两端共同生长 |

**十条设计原则** `[文档]`：亲密性、对齐、对比、重复、直截了当（Make it Direct）、足不出户（Stay on the Page）、简化交互（Keep it Lightweight）、提供邀请（Provide an Invitation）、巧用过渡（Use Transition）、即时反应（React Immediately）。

- `[推断]` 四条价值观里唯一能工程化的是「确定性」：「面向对象的方法」就是 Design Token 三层派生的哲学前身；「保持克制」解释了为什么默认组件几乎零装饰、语义色只做状态不做装饰。
- `[推断]` 「足不出户」是 Ant 反对「用 Modal 做二次确认」的理论依据（见 §10）。

## 3. 度量体系

| 项目 | 数值（默认 seed / 派生） | 来源 |
| :--- | :--- | :--- |
| 间距原子 | `sizeUnit` 4、`sizeStep` 4 → `sizeXXS` 4 / `XS` 8 / `SM` 12 / `size` 16 / `MD` 20 / `LG` 24 / `XL` 32 / `XXL` 48；Alias `padding`/`margin` 16 | `[源码]` genSizeMapToken |
| 栅格 | 24 列、基数 **8**、统一画板 1440（内容宽 1168）；「网格的基数为 8」；Row `gutter` 默认 0，模板惯用 16 或 24 `[推断]` | `[文档]` layout-cn |
| 断点 token | `screenXS` 480 / `SM` 576 / `MD` 768 / `LG` 992 / `XL` 1200 / `XXL` 1600 / `XXXL` 1920（XXXL 为 v6.3 新增） | `[源码]` alias.ts |
| 圆角 | seed `borderRadius` 6 → `XS` 2 / `SM` 4 / `LG` 8 / `Outer` 4；公式：seed 6–15 → LG=seed+2、SM=4、XS=2、Outer=4；seed ≥16 → LG=16、SM=8、XS=2、Outer=6 | `[源码]` genRadius |
| 控件高度 | `controlHeight` 32 → `XS` 16（×0.5）/ `SM` 24（×0.75）/ `LG` 40（×1.25）；compact 为 28；Button large/medium/small = 40/32/24，paddingInline 15/15/7 | `[源码]` genControlHeight + `[文档]` Button |
| 阴影层级 | 高度 4 层：0 贴地无阴影 / 1 悬停抬升 / 2 浮层 / 3 独立浮层；v5 起 3 个 token（见下） | `[文档]` shadow |
| 表单 | `itemMarginBottom` 24、`labelHeight` 32、`labelFontSize` 14、labelAlign 默认 `end`、`labelCol`/`wrapperCol` 走 24 栅格 span；横向排布在视口 ≤575px 自动改为上下堆叠 | `[文档]` Form |

- 阴影 token 原文 `[文档]`：
  - `boxShadowTertiary`：`0 1px 2px 0 rgba(0,0,0,0.05), 0 1px 6px -1px rgba(0,0,0,0.03), 0 2px 4px 0 rgba(0,0,0,0.03)`（页内卡片）
  - `boxShadowSecondary` = `boxShadow`（Modal）：`0 6px 16px 0 rgba(0,0,0,0.08), 0 3px 6px -4px rgba(0,0,0,0.12), 0 9px 28px 8px rgba(0,0,0,0.05)`
- 纠偏：任务简报里的「控件高度 32/40/48」与 Ant 不符——Ant 默认族是 **24/32/40**（桌面默认 32）`[源码]`；「4px 基准」准确说是 **组件间距原子 4**，栅格/画板基数是 **8**。8px 双数组、偶数思维是官方原文，4 倍数是 token 实现细节。

## 4. 色彩与表面

**四层结构**：Seed Token（设计意图）→ Map Token（算法派生的色阶/尺寸梯度）→ Alias Token（按用途起名，如 `colorBgContainer`、`colorTextSecondary`）→ Component Token（`theme.components.Button.xxx` 覆盖）。`theme.algorithm` 是纯函数 `(seed) => map`，可数组叠加 `[文档]` `[源码]`。

| 层 | 关键默认值 |
| :--- | :--- |
| Seed | `colorPrimary` `#1677ff`、`colorSuccess` `#52c41a`、`colorWarning` `#faad14`、`colorError` `#ff4d4f`、`colorInfo` `#1677ff`、`colorLink` 缺省取 info；`colorBgBase` `#fff`、`colorTextBase` `#000`；12 个预设色族 × 10 档 = 120 色 |
| 色板取档（亮） | `colorPrimary` = 第 6 档 = seed 本色；hover = 第 5 档更浅 `#4096ff`；active = 第 7 档更深 `#0958d9`；bg = 第 1 档 `#e6f4ff`；bgHover `#bae0ff`；border = 第 3 档 `#91caff` `[实测]` @ant-design/colors |
| 中性色（亮） | 黑 + 透明度：text 0.88 / secondary 0.65 / tertiary 0.45 / quaternary 0.25；`colorBgLayout` `#f5f5f5`（darken 4%）、`colorBgContainer` `#fff`、`colorBgElevated` `#fff`、`colorBgSpotlight` `rgba(0,0,0,.85)`；`colorBorder` `#d9d9d9`（15%）、`colorBorderSecondary` `#f0f0f0`（6%）；`colorBgMask` `rgba(0,0,0,.45)` |
| 暗色算法（darkAlgorithm） | 底色 `#000`、字色 `#fff`；text 0.85/0.65/0.45/0.25；`colorBgContainer` `#141414`（lighten 8%）、`colorBgElevated` `#1f1f1f`（12%）、`colorBgLayout` `#000`、`colorBgSpotlight` `#424242`（26%）；border 26%、borderSecondary 19%（`#303030`）；`colorPrimaryBg` 改取 `colorPrimaryBorder`；色阶映射反转（base 仍为第 6 档 `#1668dc`，hover 取更深、active 取更浅） |
| 紧凑算法（compactAlgorithm） | 以 `fontSizeSM`(12) 为基准字号，`controlHeight` = 28，`sizeStep` 2；可 `[darkAlgorithm, compactAlgorithm]` 叠加 |

- 表面层级语义：`colorBgLayout` 页面底 → `colorBgContainer` 卡片/控件容器 → `colorBgElevated` 下拉/浮层 → `colorBgSpotlight` 反色提示（Tooltip）。
- **对比度实测**（vs `#fff`，WCAG 2.x 相对亮度）`[实测]`：`colorText` 16.48、secondary 7.00、tertiary **3.36**、quaternary/disabled **1.84**；`colorPrimary` **4.10**、`colorSuccess` **2.27**、`colorWarning` **1.90**、`colorError` **3.27**；白字在 primary 上 4.10；暗色 tertiary 4.43、quaternary 2.03。
- 关键发现：亮色下 `*Text` 档（如 `colorErrorText`）取色板第 6 档 = seed 本色，**并未加深** `[源码]+[实测]`；所以 Ant 把语义色限制在点、边、浅底，正文一律用 `colorText`。`[推断]` 这是「默认值不达 AA」的根因，也是纸墨仪必须保留自算深档状态色的理由。
- `[推断]` 中性色用「黑/白 + alpha」而非绝对值，使组件在任何底色上自动协调；纸墨仪是 OKLCH 绝对值，可借 alpha 思路处理浮层与暗色表面。

## 5. 排版体系

- 基准 **14px / 行高 22px**（`lineHeight` 1.5714）；行高公式 **`(fontSize + 8) / fontSize`** `[源码]` genFontSizes。
- 字阶公式：`base × e^(i/5)`（i = −1…8），取偶 → 10 档 `[源码]`：

| 档位 | SM | base | LG | XL | H5 | H4 | H3 | H2 | H1 | — |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| 字号 / 行高 | 12/20 | 14/22 | 16/24 | 20/28 | 16/24 | 20/28 | 24/32 | 30/38 | 38/46 | 46/54、56/64、68/76 |

- 字重：Regular 400、Medium 500 足够，英文加粗用 Semibold 600；`fontWeightStrong` 600；`fontSizeIcon` 12 `[文档]+[源码]`。
- 数字：`font-variant-numeric: tabular-nums`，保证纵向对齐 `[文档]`。
- 字体栈：系统 UI 栈 `-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans', sans-serif` + 三个 Emoji 字体；代码 `'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, Courier, monospace`；**不指定中文字族**，靠系统 fallback `[文档]+[源码]`。
- 官方建议：整套系统控制在 3–5 种字号；正文与标题对比度 7:1 以上（引用 WCAG AAA）`[文档]`。
- `[推断]` 公式字阶每级约 ×1.22、行高线性 +8，减少「凭感觉挑字号」；后三档（46/56/68）中后台几乎不用，411dp 设置页只需 12–24 段。

## 6. 组件语法

- **分类（v6.7.5，共 73 个官方组件）** `[文档]`：通用 4、布局 7、导航 7、数据录入 18、数据展示 21、反馈 11、其他 5；另有重型组件 6（ProComponents）。
- **状态模型**：default → hover → active → focus → disabled；focus 由 `focusOutline`（seed 默认 true）派生 `lineWidthFocus` = 3px、`controlOutlineWidth` = 2px；disabled 用 `colorTextDisabled` = quaternary、`colorBgContainerDisabled` = fillTertiary；`opacityLoading` 0.65；校验错误切换整组 `colorErrorBg/Border/Text` `[源码]`。
- **Button = variant × color × size × shape** `[文档]`：
  - `variant`：`outlined`（默认）/ `dashed` / `solid` / `filled` / `text` / `link`（5.21 引入，5.25 可全局配）；`color`：`default` / `primary` / `danger` / 13 个预设色族；`type` 是旧语法糖，同时给 `variant` 与 `color` 时以后者为准。
  - `size`：`large` 40 / `medium` 32 / `small` 24；`shape`：`default` / `round` / `circle`；`autoInsertSpace` 默认 true（两个汉字间自动插空格）。
  - 层级规则：**一个操作区最多一个主按钮**；1 主 + n 次；**超过 3 个操作收进 Dropdown**；危险是属性不是类型（4.0 起）。
- **Form 布局**：`layout` = horizontal（默认）/ vertical / inline；`labelCol` / `wrapperCol` 用 24 栅格 span，Item 级覆盖 Form 级；≤575px 水平自动堆叠；Item 间距 24 `[文档]`。
- **静态方法 vs hooks** `[文档]`：`message.success` / `Modal.confirm` / `notification.open` **无法消费 Context**——「ConfigProvider 的数据也不会生效」；推荐 `message.useMessage()` 返回 `[api, contextHolder]` 并将 contextHolder 挂进子树，或顶层包 `<App>` 用 `App.useApp()` 取 `message/notification/modal`；`App` 必须在 `ConfigProvider` 之下才能吃到 token。
- **v6 语法变化** `[文档]`：所有组件暴露语义槽 `classNames`/`styles`（支持函数式，可由 ConfigProvider 全局配）；尺寸枚举统一为 `large | medium | small`（6.3 起 `middle` → `medium`）；Mask 支持模糊（6.0–6.2 默认开，6.3 起默认关）；逻辑方位 `start`/`end` 替代 left/right。

## 7. 动效规律

- 三原则 `[文档]`：**Natural**（遵循自然规律）、**Performant**（过渡时间尽量短，不掉帧）、**Concise**（有理由、不喧宾夺主）；消失动画要「更快甩出、无延迟」，让列表项一起消失。
- **时长由 seed 推导** `[源码]`：`motion`(true)、`motionUnit` 0.1、`motionBase` 0 → `motionDurationFast` **0.1s** / `Mid` **0.2s** / `Slow` **0.3s**。
- **曲线 token（seed 原文）** `[源码]`：

| Token | cubic-bezier | 语义 |
| :--- | :--- | :--- |
| `motionEaseInOut` | `0.645, 0.045, 0.355, 1` | 默认往返/展开 |
| `motionEaseOut` | `0.215, 0.61, 0.355, 1` | 减速入场 |
| `motionEaseOutCirc` | `0.08, 0.82, 0.17, 1` | 急停减速 |
| `motionEaseInOutCirc` | `0.78, 0.14, 0.15, 0.86` | 强往返 |
| `motionEaseOutBack` | `0.12, 0.4, 0.29, 1.46` | 过冲入场 |
| `motionEaseInBack` | `0.71, -0.46, 0.88, 0.6` | 回拉退场 |
| `motionEaseInQuint` / `motionEaseOutQuint` | `0.755, 0.05, 0.855, 0.06` / `0.23, 1, 0.32, 1` | 强加速 / 强减速 |

- **减少动态效果**：① `theme.token.motion = false` 时派生层把三档时长全部置 `0s` `[源码]` alias.ts；② v6.3.1 起 Button/Checkbox/Radio/Switch/Segmented 等内置 `@media (prefers-reduced-motion: reduce)`，后续版本扩到伪元素过渡与 FloatButton.BackTop `[源码]` CHANGELOG；③ **没有组件级 motion prop**（issue #56334），只能子树包 ConfigProvider 或自写 CSS；官方不主动读系统偏好，需要应用把 `matchMedia` 结果喂给 seed `[推断]`。
- `[推断]` 把动效做成「seed + 派生层」而非组件内各自 if，是自绘系统最值得抄的工程决策：减少动态只需改一个派生入口。

## 8. 信息密度与信息架构

- **默认密度**：`controlHeight` 32、`fontSize` 14、Item 间距 24、容器 padding 16 `[源码]`。
- **compact 密度**：`controlHeight` 28、`fontSize` 12、间距 step 2（`size` 8、`SM` 8、`MD` 12、`LG` 16、`XL` 32、`XXL` 48）；与 dark 可叠加 `[源码]`。
- **Pro 模板页面结构**（ProLayout + PageContainer）`[文档]`：`layout` side / top / mix；Header 高 **56**（token `heightLayoutHeader`）；`siderWidth` 默认 256（mix 215，旧版常用 208）；PageContainer 内容区 `paddingBlock` 24、`paddingInline` 40；面包屑与页头由 PageContainer 读路由自动生成；`contentWidth` Fluid | Fixed；`fixedHeader`、`fixSiderbar`。
- **设计模式清单** `[文档]`：全局规则 反馈 / 导航 / 数据录入 / 数据展示 / 数据格式 / 文案 / 按钮 / 数据列表；页面模板 表单页 / 工作台 / 列表页 / 结果页 / 异常页 / 详情页 / 数据可视化页。
- `[推断]` 桌面 B 端 IA = 侧栏 + 页头 + 面包屑 + 内容卡；411dp 设置页无侧栏/面包屑位置，只借「页头 = 标题 + 一句说明 + 主操作」与「分组标题 → 行」的层级，以及「一页一个任务」的模板观。

## 9. 可访问性

- **官方口径**：设计规范要求正文/标题对比 ≥7:1（引用 WCAG AAA），色彩页提 WCAG 2.0 `[文档]`；仓库用 axe-core 做 `accessibilityTest` / `accessibilityDemoTest`，目标 **WCAG 2.1 AA** `[三方]`；未找到独立「无障碍规范」文档页（探测 4 个候选 URL 均 404）。
- **键盘与焦点**：focus 描边 `lineWidthFocus` 3px（seed `focusOutline` 默认 true）`[源码]`；Tooltip 默认 trigger 只有 hover，键盘不可达 → `trigger={['hover','focus']}` 或 ConfigProvider 全局配；Modal/Drawer 的焦点圈闭与恢复由组件实现，官方文档未展开 `[三方]`。
- **ARIA**：组件透传 `aria-*`，但图标按钮、仅靠 placeholder 的 Select 需调用方自补 `aria-label`；虚拟滚动 Select/Table 会向读屏隐藏选项 → `virtual={false}`；Form.Item 用原生 `<label>` 关联；v6 CHANGELOG 持续修：DatePicker 键盘、装饰图标 `aria-hidden`、Pagination 语义、Collapse Space 键 + `aria-controls`、Input.OTP `aria-invalid` 等 `[文档]`。
- **默认色短板** `[实测]`：primary 4.10、success 2.27、warning 1.90、error 3.27（白底）；文字 tertiary 3.36、quaternary/disabled 1.84（亮），tertiary 4.43、quaternary 2.03（暗）——全部低于 AA 4.5:1；axe 测试允许用 `disabledRules` 排除 `color-contrast` `[三方]`。
- `[推断]` Ant 的 AA 是「组件语义 + 自动化测试」撑起来的，不是色板默认达标；自绘体系必须像现有 `PaletteTest` 那样自己锁对比度契约。

## 10. 反模式

| 反模式 | 来源 | 说明 |
| :--- | :--- | :--- |
| 同一操作区多个主按钮；>3 个操作不收进菜单 | 官方 Button 文档 `[文档]` | 「一个操作区域只能有一个主按钮」；1 主 + n 次，多者进 Dropdown |
| 用 Modal 做二次确认 | 官方 Stay on the Page（列为 bad example）`[文档]` | 打断心流、带不进上下文、不可撤销；应先执行 + 提供撤销，必要时 Popconfirm |
| 用静态方法弹全局提示/确认框 | 官方 Message 文档 `[文档]` | 消费不到 ConfigProvider 的 theme/locale；改用 hooks 或 `App.useApp()` |
| 把功能色原色当正文文字 | 源码 + 实测 `[源码][实测]` | 白底对比 primary 4.10 / success 2.27 / warning 1.90 / error 3.27；`*Text` 档在亮色下不加深 |
| 用 tertiary/quaternary 文字做说明或占位 | 实测 `[实测]` | 3.36 / 1.84，不达 AA；Ant 自身只用于 disabled、占位等非关键文本 |
| Tooltip 只配 hover；长列表保留虚拟滚动 | 官方 FAQ `[文档]` | 键盘与读屏用户不可达 |
| 用 `!important` 改内部 DOM（如 `.ant-modal-close-x`） | 社区 `[三方]` | 升级即碎；v6 的 `classNames`/`styles` 语义槽是官方缓解方案 |
| 把 antd 默认外观直接当品牌 | 社区 `[三方]` | 「千篇一律」「Ant Design 成了技术债」；强势默认审美 + 32dp 桌面密度，触屏目标低于 48dp `[推断]` |
| 在 SSR/低端设备上忽视样式运行时 | 社区 + 官方 `[三方]` | v5 CSS-in-JS 运行时算样式；v6 用 CSS 变量默认 + `zeroRuntime` 回应 |

## 11. 工程代价

| 指标 | 数值 | 说明 |
| :--- | :--- | :--- |
| npm 包体 | antd 6.7.5 解包 52.26 MB / 3,992 文件 / 47 个直接依赖；v5.29.3 为 48.38 MB / 49 依赖 `[实测]` | 含 dist、es、lib、locale；依赖含 30+ `@rc-component/*` |
| UMD 产物体积 | `dist/antd.min.js` 1,475,560 B（min）、460,238 B（gzip -9）`[实测]` | 全量 React 组件库，不可与自绘 APK 类比 |
| 样式运行时 | v5：`@ant-design/cssinjs` 运行时生成并注入（2.2.1 解包 239 KB）；v6：默认纯 CSS 变量，`theme={{ zeroRuntime: true }}` + `@ant-design/static-style-extract` 可零运行时 `[文档][实测]` | zeroRuntime 要求构建期提取，且放弃 IE、需 React ≥18 |
| token 可移植性 | 派生链是纯函数：`default/index.ts` 依次调 `genColorMapToken` / `genFontMapToken` / `genSizeMapToken` / `genControlHeight` / `genCommonMapToken`，不依赖 React `[源码]` | 外部数学依赖仅 `@ant-design/colors`（HSB 色板生成）与 `@ant-design/fast-color`（lighten/darken/setA/mix） |
| 移植到 Java 的重写量 | 色板生成（10 档 × 12 族 HSB 旋转）、暗色反转映射、alpha/solid 混色、四层合并优先级 `[推断]` | 约 15 个生成函数；自绘只需其中 5–6 个 |
| 自绘实现难度 | 低：字号/行高/尺寸/圆角/时长公式。中：色板与亮暗反转。高：三层复合阴影（Canvas `setShadowLayer` 走软渲染、成本高）。不可移植：语义 classNames/styles、CSS-in-JS、SSR `[推断]` | 阴影应降级为单层低模糊或描边/表面提亮 |

`[推断]` 自绘设置页的合理终点：主题切换时一次性把 seed 派生到 25–35 个固定槽位（`int[]` 颜色表 + dp 表 + 时长表），`onDraw` 只查表，延续现有「onDraw 不分配对象」红线。

## 12. 审美取向

- **一句话气质**：理性克制的企业级中后台工作台——`#1677ff` 蓝是唯一高饱和色，白色容器浮在 `#f5f5f5` 灰底上，靠 1px `#d9d9d9` 描边与极轻的冷阴影分层，动效短而稳。
- **三个关键词**：克制（Restrained）· 秩序（Ordered）· 中性偏冷（Neutral-cool）。
- **一眼认出的形式特征**：6px 圆角、15px 横向内边距、32px 高的蓝色主按钮；悬停变浅（`#4096ff`）、按下变深（`#0958d9`）；14/22 正文；24 列 8 基准栅格；右对齐 label + 24px 项距的表单；换肤 = 换 seed 整包派生，不是逐组件改色。
- `[推断]` 与纸墨仪的关系：Ant 是冷白 + 高饱和蓝，纸墨仪是暖纸 + 赭石；借它的派生结构、状态成套、变体正交、动效分档，不借色相与桌面密度。

---

## 13. 对下滑快捷键设置页的可借鉴清单

**1. Seed → Map → Alias 纯函数派生**
- 借什么：十余个 seed 派生整套语义槽与状态色阶，亮/暗/紧凑由算法生成而非手调色值。
- 怎么落：把 `ui/Palette.java` 扩成 `resolve(seed, mode)`：seed 只留 12–16 项（赭石 primary、success/warning/danger、纸/墨底、radius、sizeStep、fontSize、motion），主题切换时一次算出约 30 个 `int` 槽（如 `accentBg / accentBorder / accentText`）存进 `int[]`，`onDraw` 只查表；`PaletteTest` 对每个槽锁对比度。
- 风险：全量颜色算法（HSB 色板 + 暗色反转）移植工作量大且易偏色；纸墨仪的 OKLCH 暖色气质会被 Ant 蓝灰中性稀释——只借派生结构，seed 仍用现有 OKLCH 值。

**2. 4/8 基准的间距与控件高度族**
- 借什么：`sizeUnit` 4 / `sizeStep` 4 的间距阶梯（4/8/12/16/20/24/32/48）与 `controlHeight` 一族（×0.75 / ×1.25）。
- 怎么落：在 `Ui.java` 定义 `Space.xxs..xxl` 与 `Control.sm 32 / md 40 / lg 48`（移动端上调后），卡片内边距 16、卡间距 12–16、行高 56–62、圆角与图标尺寸全部取 4dp 倍数；现有 2.0 的 16dp 页边距、40dp 按钮本就近 4dp 网格，此举是制度化而非重做。
- 风险：Ant 默认 32dp 在触屏低于 WCAG 2.5.8 的 24px 下限之上的舒适区（Android 建议 48dp），直接照搬会破坏现有「行与按钮 ≥40dp、主操作 ≥48dp」契约——seed 必须按移动端上调。

**3. 圆角族 + elevation 分级（阴影/描边/表面提亮）**
- 借什么：`borderRadius` 派生 XS 2 / SM 4 / LG 8 的「半径族」，以及 0–3 层 elevation 语义（贴地 / 悬停 / 浮层 / 独立浮层）；暗色用表面提亮（container +8%、elevated +12%）代替阴影。
- 怎么落：定义 `elev0..elev3` 令牌：卡片 elev0（1px 描边，亮色保留 1.5dp 轻投影）、提示条 elev2、帮助面板 elev3；暗色下 elev2/elev3 改用 `muted` 提亮 + 描边；内部控件圆角归并成 4/8/10/20 的有限族（现分段 10、按钮 10、卡片 20）。
- 风险：Canvas `setShadowLayer` 成本高，Ant 的三层 composite shadow 无法 1:1；6/8px 小圆角比现有 20dp 更「硬」，全盘照搬会丢纸墨仪温度——只借分级，不借具体半径值。

**4. 状态色成套（bg / border / text 深档），不用原色写字**
- 借什么：每个功能色自带浅底、描边、悬停、按下、文字档；文字档在亮色下必须比底色达 AA。
- 怎么落：给现有 `success / warning / danger / primary` 各补 `bgSoft / borderSoft / textOnPaper`（亮暗各一套，亮色用现有 `#B06D00`、`#3D865A`、`#CF2222` 这类已过 AA 的深档）；状态卡异常态 = `warningBg + warningBorder + warningText`，诊断卡「需要关注」、帮助面板警示复用同组；`PaletteTest` 按组锁 ≥4.5:1。
- 风险：令牌从 4 个单色变 16 个槽，测试量增加；暗色若简单沿用亮色深档会在墨底上对比不足，需按 Ant 暗色「反转映射」思路单独取档。

**5. 公式字阶 + 函数行高 + 数字等宽**
- 借什么：14px 基准、行高 `(size+8)/size`、字阶几何生成且限于 3–5 档、400/500/600 三级字重、`tabular-nums` 数字、H1–H5 = 38/30/24/20/16。
- 怎么落：把现有 7 级排版映射为 H4 20（大状态标题）、H5 16（卡片标题/行标题可从 14.5 调至 15–16 取整）、base 14（正文与说明分 14/12 两档）、11–12 mono（元信息）；行高统一走 `(size+8)` 公式（正文 13.5→14、行高 22）；数字继续 `tnum`。
- 风险：正文 14/22 比现 13.5sp 略大，411dp 下 4 行偏好卡与 8 行诊断更挤，可能挤压「同屏两问」的密度——基准保持 13.5–14 之间不变，只吸收公式与取整，不整体放大。

**6. 正交变体语法 + 主按钮配额**
- 借什么：`variant × color × size` 三轴枚举（outlined/dashed/solid/filled/text/link × default/primary/danger × 40/32/24）与「一个操作区最多一个主按钮」的硬规则。
- 怎么落：`PillButton` 改为 `variant ∈ {solid, outlined, tonal, text}` × `color ∈ {primary, neutral, danger}` × `size ∈ {sm 32, md 40, lg 48}`，用一张查表给出 bg/border/fg；应用：诊断卡「复制诊断」= 唯一 solid，「重新查询」= outlined；帮助面板外链 = text/link；行内操作全 text；整页同一时刻只允许一个 solid。
- 风险：Ant 的 dashed 偏「添加」、link 在触屏无 hover，两种删掉；`filled`（浅底强调）在暖纸底上对比可能不足，需 `PaletteTest` 验 `tonal` 的文字对比。

**7. 动效收成三档时长 + 命名曲线，减少动态由派生入口统一清零**
- 借什么：fast 0.1s / mid 0.2s / slow 0.3s 三档；命名曲线（easeInOut、easeOut、easeOutCirc、easeOutBack）；入场减速、出场更快；`motion:false` 一次性归零。
- 怎么落：`Ui.java` 把散落时长收敛为 `Motion.fast 100 / mid 200 / slow 300`（按压 140–180→100、开关与分段 240→200、提示条 240→200、诊断展开 260→300、帮助面板进 340→300 / 退 240→200）；`areAnimatorsEnabled()==false` 时只把 `Motion.scale=0` 交给派生层，所有动画自动落到终态；呼吸环属循环动效，减少动态时直接画静态环。
- 风险：现有 520ms 的键位下滑演示是教学型动效，压进 slow 300ms 会看不清「手指下滑」；保留为独立的 `Motion.demo`，不塞进三档；Ant 的 `easeOutBack` 过冲在纸墨仪上显俏皮，只用 easeOut / easeOutCirc。

**8. 窄屏（<576px）标签堆叠规则**
- 借什么：Ant Form 在视口 ≤575px 时把横向 label/control 自动改为上下堆叠；`labelCol/wrapperCol` 与统一项距 24。
- 怎么落：411dp 手机恒满足 `<576px`，把现有「分段行放不下就折叠」提升为通用 `RowLayout` 决策：宽度不足或 `fontScale ≥1.15` 时，行统一切成「标题+说明在上、控件在下」两段式，项距用 `sizeLG=24`（正常密度）或 `sizeMD=20`（紧凑）；默认仍保持 56–62dp 的整行可点列表式。
- 风险：全部改纵向会挤掉首屏的状态卡+键位图+4 行偏好；Ant 的 24 列栅格在 411dp 无意义——只借断点与堆叠规则，不借栅格。

## 14. 主要来源

- 设计价值观：<https://ant.design/docs/spec/values-cn> · 介绍与原则：<https://ant.design/docs/spec/introduce-cn>
- 色彩：<https://ant.design/docs/spec/colors> · 字体：<https://ant.design/docs/spec/font> · 布局：<https://ant.design/docs/spec/layout> · 阴影：<https://ant.design/docs/spec/shadow> · 动效：<https://ant.design/docs/spec/motion> · 暗黑：<https://ant.design/docs/spec/dark-cn>
- 定制主题（Token 三层 / 算法）：<https://ant.design/docs/react/customize-theme> · v5→v6 迁移：<https://ant.design/docs/react/migration-v6>
- 组件文档：<https://ant.design/components/overview-cn> · <https://ant.design/components/button-cn> · <https://ant.design/components/form-cn> · <https://ant.design/components/app-cn> · <https://ant.design/components/message-cn>
- 源码（master）：`components/theme/themes/seed.ts`、`themes/shared/gen*.ts`、`themes/default/*`、`themes/dark/*`、`themes/compact/*`、`util/alias.ts`、`CHANGELOG.zh-CN.md`（<https://github.com/ant-design/ant-design>）
- v6.0 公告：<https://github.com/ant-design/ant-design/issues/55804> · ProLayout：<https://procomponents.ant.design/components/layout>
- 数据：npm registry `antd`（6.7.5 / 5.29.3）、api.npmjs.org 周下载、unpkg `antd@6.7.5/dist/antd.min.js`、GitHub 仓库页与第三方健康快照
