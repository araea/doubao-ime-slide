# 可访问性报告 · 「墨衡」v3

> 设备：OnePlus PLZ110（Android 17 / API 37）；画布 1216×2640 @476dpi。
> 本报告的所有数字来自真实代码路径：对比度由 `PaletteTest` 锁定；语义树来自 `SettingsSurface`
> 的真实 `AccessibilityNodeProvider` 输出（`tools/render/run.sh`，离屏、不占前台）。

## 1. WCAG 2.2 AA 对照

| 准则 | 要求 | 「墨衡」结果 | 证据 |
| :--- | :--- | :--- | :--- |
| 1.4.3 文本对比（AA） | 正文 4.5:1，大字 3:1 | 正文 14.85/16.54；次文 6.08–9.34；三级文 4.88–6.54；强调文字 4.67–9.82 | `tokens.md` §4，`PaletteTest` |
| 1.4.11 非文本对比（AA） | 控件边界 3:1 | 开关关闭轨道 3.75/3.12；映射键描边 3.34/3.70；分段轨道 1dp `line` 为装饰（选中滑块有形状差异） | 同上 |
| 1.4.1 不靠颜色 | 颜色不是唯一通道 | 状态点必配文案（运行中/未接入/…）；开关位移；分段滑块凸起；映射键有动作文字「复制」与图标 | `components.md` |
| 1.4.4 / 1.4.10 缩放与重排 | 支持放大；窄屏不截断 | `sp()` 走系统 fontScale；1.3× 实测 `images/v3/large-font-light.png`；分段行自动折两行；文本 `StaticLayout` 换行；超宽单行在 relayout 预省略 | 截图 + `layoutPrefs` |
| 2.4.7 / 2.4.11 焦点可见 | 键盘焦点可见且不被遮挡 | 虚拟焦点环 2dp `primary` 圆角 10dp 描边（`drawFocusRing`）；悬停探索（`dispatchHoverEvent`）同步高亮 | 代码 + `Provider.performAction` |
| 2.5.8 目标尺寸（AA，≥24px） | — | 最小 48dp（`TOUCH_MIN`）；行 64dp；键帽 38dp 高 × ≥40dp 宽；帮助 48dp 命中 | `components.md` §3，`a11y-home.txt` 边界 |
| 3.2.2 输入时无意外变化 | — | 无自动跳转；改设置在下一次手势/按键生效；外观即时但可撤回（重选即可） | `usage.md` |
| 4.1.2 名称/角色/值 | — | 11 个虚拟节点全部有 class、contentDescription、可点状态；Switch/RadioGroup 有 checkable/checked/stateDescription | `benchmarks/a11y-home.txt` |
| 1.3.1 信息与关系 | — | 阅读顺序 = 视觉顺序：帮助 → 状态 → 手势 → 震动 → 灵敏度 → 日志 → 外观 → 诊断 →（展开明细/按钮）→ 更多 | 节点 id 1..14 顺序 |

## 2. 虚拟语义树（真实 Provider 输出）

折叠态 11 个节点、诊断展开态 14 个、帮助面板打开时 4 个（模态，宿主只暴露帮助内节点）。抽样（完整见
`benchmarks/a11y-home.txt` / `a11y-diagnostics.txt` / `a11y-help.txt`）：

```
1  Button      click=true   [1025,143][1168,310]    打开使用帮助
2  Button      click=true   [48,322][1168,768]      运行中。豆包输入法 1.5.11 · LSPosed API 102。钩子 已挂载。动作通道 就绪。最近快捷键 copy → ok。不到一分钟前
3  ImageView   click=true   [48,929][1168,1697]     手势键位：按住 C 下滑复制，V 粘贴，X 剪切，A 全选，Z 撤销。轻点照常打字，上滑输符号，长按弹出原生浮层。当前选中 c，点按切换
4  Switch      checkable=true checked=true  state=已开启   [48,1858][1168,2048]  震动反馈，触发快捷键时轻震一下
5  RadioGroup  checkable=true checked=false state=标准     [48,2048][1168,2238]  下滑灵敏度：标准，触发线 60px · 死区 12px
6  Switch      checkable=true checked=false state=已关闭   [48,2238][1168,2428]  详细日志，逐次写入 LSPosed 日志，即时生效
7  RadioGroup  checkable=true checked=false state=自动     [48,2428][1168,2618]  外观：自动
8  Button      click=true   [48,2779][1168,2946]    诊断：一切正常，点击展开详情
12 Button      click=true   [48,3107][1168,3262]    使用说明与常见问题
13 Button      click=true   [48,3262][1168,3417]    检查更新，点击检查
14 Button      click=true   [48,3416][1168,3571]    GitHub 仓库
```

与 v2 的对比：v2 的无障碍树 25 个节点（含 5 层空容器 FrameLayout/LinearLayout/ScrollView 与 4 个无描述的
分隔 View，见 `benchmarks/a11y-v2-tree.xml`）；v3 的 11 个节点全部有语义、无空容器（宿主 `ViewGroup` +
11 虚拟节点）。代价是 TalkBack 的边界/角色由我们自己在 `Provider` 中维护（有单测级 dump 脚本保障）。

## 3. 动作映射（APG 键盘表的触屏等价物，借 React Aria / Ark）

| 动作 | 行为 |
| :--- | :--- |
| `ACTION_CLICK`（TalkBack 双击） | Button → 同点按；Switch → 切换复选框；RadioGroup → 循环到下一档（标准→灵敏→稳） |
| `ACTION_ACCESSIBILITY_FOCUS` / `CLEAR` | 记 `a11yFocusedId`，画 2dp 焦点环，发 `TYPE_VIEW_ACCESSIBILITY_FOCUSED` |
| `accessibilityActionScrollDown/Up` | 滚动 ±160dp（钳制在 0..maxScroll） |
| 悬停探索（`dispatchHoverEvent`） | 命中节点 → `a11yHoverId` + 焦点 + `TYPE_VIEW_HOVER_ENTER`；移出 `HOVER_EXIT` |
| 查找文本 `findAccessibilityNodeInfosByText` | 在可见节点文案里大小写不敏感匹配 |
| 播报 | 提示条、帮助打开用 `announceForAccessibility`；开关/分段切换发送 `TYPE_VIEW_CLICKED` 事件（带源节点） |

## 4. 动效偏好

- `ValueAnimator.areAnimatorsEnabled()` 为 false（系统「移除动画」/无障碍设置）→ 所有弹簧 `to(..., false)`
  直接落位、演示与呼吸环不启动、帮助/诊断/提示条即时切换。见 `motion.md` §1。
- 动画只在页面可见（attached + `onWindowVisibilityChanged(VISIBLE)`）时运行；离屏即停帧循环。

## 5. 其它无障碍维度

| 维度 | 结论 |
| :--- | :--- |
| 色觉障碍 | 状态色从不单独承载信息（均配文案与图形）；成功绿/警告橙/危险红在亮度上可分（对比度 4.86/5.24/5.74 亮） |
| 单手操作 | 所有主要控件在拇指可及的内容区；滚动惯性（`OverScroller` fling，最大速度 `ViewConfiguration`） |
| 动态字体 | 1.3× 实测不重叠（`large-font-light.png`）；更大的 `fontScale` 走同一套 `StaticLayout` 与折行逻辑 |
| RTL | 中文界面；`supportsRtl=true`；画布布局以内容宽计算，未硬编码屏幕宽度 |
| 横屏/平板 | 内容宽上限 560dp 居中；宽屏两侧留白 |
| 触摸误触 | 死区（12px/16px/8px）防手抖；按压滑出 >2×slop 取消；滚动接管阈值 = 系统 touchSlop |
| 无障碍事件源 | 虚拟节点 `setSource(SettingsSurface.this, id)`；宿主节点 `addChild` 列表随展开/帮助状态变化 |

## 6. 未验证项（如实记录）

- **TalkBack 真人朗读未在本轮执行**：虚拟节点由真实 Provider 代码在离屏环境 dump 验证（角色、checked、
  stateDescription、边界、描述齐全），但没有戴耳机听一遍朗读顺序。
- **Switch Access / 外接键盘**未实测。
- 字体缩放只实测 1.3×；1.5×/2.0× 未截图验证（布局逻辑同一路径）。
- 悬浮窗/分屏下不保证不遮挡（系统行为）。
