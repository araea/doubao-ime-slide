# 「墨衡」设计纲领 · v3

> 名称：**墨衡（Ink Gauge）**。前身 v2「纸墨仪」保留了纸、墨、赭石的血统；v3 把它推进成一门
> **带刻度的手势仪器**：宋体结论、墨色正文、等宽数据、唯一赭石信号、会呼吸的刻度。
> 输入是 [synthesis.md](synthesis.md) 的 26 体系综合；每一条纲领都对应一个可验证产出（证据索引见
> [verification.md](verification.md)）。

## 0. 一句话定位

**一把看得见的手势尺**：设置页不是「配置列表」，而是一台测量仪器——它把「触发线 / 死区 / 钩子 /
动作通道」这些看不见的判定，画成可以读、可以拨、可以试的刻度。

**审美取向**：暖宣纸上的精密仪器（亮）/ 墨夜里的发光刻度（暗）。三个关键词：**刻度 · 留白 · 信号**。
一眼认出的形式特征：① 键位图下方的标定尺（死区带 + 弹簧滑动的触发线 + 越过闪亮）；② 宋体大结论
（运行中 / 未接入）；③ 分组标题前的 2dp 赭石刻度；④ 唯一信号色赭石，其余皆墨。

## 1. 第一性原理（为什么这样设计）

1. **用户打开设置页只问一件事：「现在成不成？」** → 首屏第一个高注意元素必须是状态结论，
   且在任何异常下第一行文字就是下一步怎么做。
2. **「阈值」是这个产品唯一的核心概念。** 死区 12px、触发 60px、长按 300ms——这些数字如果不被画出来，
   用户就永远在猜。→ 刻度尺与实时档位标注（稳 72 / 标准 60 / 48）。
3. **这个页面必须和模块本体一样快。** 一个跑了 100ms 才出来的设置页，配不上一个 20ns 判定一次手势的模块。
   → 单画布、零 View 嵌套、模块自身零分配绘制、零文件 IO 刷新。
4. **可预期 = 可学习。** 常见手势（轻点 / 按下滑动 / 开关 / 分段）的行为要从常识直接推出：
   按下即反馈、释放才生效、滑出取消、全部可撤销、无二次确认。
5. **克制是纪律不是风格。** 只有「正在发生的信号」被允许动：呼吸环、手指演示、触发线滑动、提示条。
   其他一切静止。

## 2. 十六条纲领（每条 → 可验证产出）

| # | 纲领 | 落地 | 验证物 |
| :---: | :--- | :--- | :--- |
| G1 | **一屏一结论**：状态卡是唯一高强调元素，标题 24sp 宋体，异常时整卡着色并直接给下一步 | `SettingsSurface.drawStatus` | `images/v3/home-light.png`、`unlinked-light.png`；`acceptance.md` #67 |
| G2 | **语义令牌三层**：基色表 → 语义别名（`Palette` 24 个字段）→ 组件只读别名 | `ui/Palette.java`、`ui/Tokens.java` | `PaletteTest`（亮暗各 11 组契约 + 网格 + 单调 + 动效顺序） |
| G3 | **4dp 网格、9 档间距、三桶圆角** | `Tokens.S1..S8`、`R_*` | `PaletteTest.tokensStayOnTheFourPointGrid` |
| G4 | **对比度不是声明是测试**：正文 ≥7、次文三级 ≥4.5、控件线 ≥3 | `Palette.light()/dark()` | `PaletteTest` 实测表（tokens.md §4） |
| G5 | **三种声音的排版**：serif 结论 / sans 正文与界面 / monospace 数据；数字统一 `tnum` | `SettingsSurface.Txt`、`Tokens.T_*` | `typography.md` §2 字阶表；`home-light.png` |
| G6 | **刻度即语言**：手势卡内标定尺（死区带、触发线弹簧滑动、越过闪亮、三档实时标注）；分组标题 2dp 赭石刻度 | `drawGauge`、`drawSection` | `home-light.png` 刻度区；`motion.md` §4；`directions.md` |
| G7 | **可以试的手势**：直接按住键位图向下拖，圆点跟手，越过触发线有一次轻震与高亮；首次进入自动演示一次（420ms 延迟 + 560ms） | `onTouchEvent` MODE_KEY_DRAG、`stepAnimations` | `acceptance.md` #67（真机）；`motion.md` §4 |
| G8 | **单画布、零 View 嵌套**：整页 1 个 `SettingsSurface`（+ 系统 DecorView）；一次 measure/layout；共享 26 个文本画笔 | `ui/SettingsSurface.java` | `architecture.md` §2；`performance.md` §3（视图 25 → 1） |
| G9 | **模块自身零分配绘制**：`onDraw` 内无 `new`、无字符串拼接、无 `getFontMetrics()`；残余 32B/call 为软件 Canvas 环境底噪 | `SettingsSurface.onDraw` | `docs/design/benchmarks/art-frame.txt`（onDraw 4.8KB/帧 ≈ 149 次 draw-call × 32B 环境底噪 + 交互探针 19/19） |
| G10 | **动效只服务信号**：时间驱动反馈 90–180ms；空间位移交给 4 组弹簧（阻尼比/刚度：空间 0.8/380、效果 1.0/600、快落 1.0/900、轻缓 1.0/300）；全部可打断；减少动态效果下直接落终态 | `ui/Spring.java`、`Tokens`、`Ui2.animationsEnabled` | `SpringTest`（无过冲、回弹上限 12%、50ms 大帧不发散）；`motion.md` |
| G11 | **触摸诚实**：按下即有反馈、滑出即取消、释放才生效；无二次确认；破坏性为 0，所有修改可撤销 | `onTouchEvent`、`tapSegment`、`showSnackbar(撤销)` | `acceptance.md` #67；`components.md` 状态矩阵 |
| G12 | **无障碍与视觉同构**：`AccessibilityNodeProvider` 暴露 11（折叠）/14（展开）/4（帮助）个虚拟节点，开关/单选有 checkable、checked、stateDescription；悬停探索与焦点环 | `Provider`、`dispatchHoverEvent` | `docs/design/benchmarks/a11y-home.txt`、`a11y-diagnostics.txt`、`a11y-help.txt`；`accessibility.md` |
| G13 | **触摸目标下限 48dp**：行 64dp、按钮 44dp 高、帮助钮视觉 40dp / 命中 48dp；分段整行可点 | `Tokens`、`hitTest` | `PaletteTest.tokensStayOnTheFourPointGrid`；`components.md` §3 |
| G14 | **大字号不破版**：字体缩放 1.3× 时分段控件自动折两行；文本块 `StaticLayout` 自动换行；行高由字体度量推导 | `layoutPrefs`、`relayout` | `images/v3/large-font-light.png` |
| G15 | **信息密度高而不挤**：首屏可见状态卡 + 完整手势卡 + 偏好卡上半；诊断折叠一行结论、展开 8 行等宽明细 + 2 按钮；更多 3 行 | `relayout` | `home-light.png`、`diagnostics-light.png` |
| G16 | **快是设计的一部分**：诊断刷新零文件 IO / 零 IPC（`DiagStore` volatile 快照 2ns vs 文件读 107µs）；热路径 10×（ART 199→19.6ns，分配 16B→0） | `DiagStore`、`TouchCore`、`TouchPlan` | `performance.md`；`docs/design/benchmarks/*.txt` |

## 3. 与 26 体系的关系（借什么 / 不借什么）

- **借结构**：AntD 的 seed→alias 分层、Spectrum 的注意力预算、Carbon 的 productive 纪律、GOV.UK 的
  「一屏一事 + 非颜色状态」、Primer/Polaris 的 4px 网格、Radix/Ark/Base UI 的状态枚举与可打断动效、
  React Aria 的 press 状态机、M3 Expressive 的弹簧参数化、Apple 的命中区与「按下即反馈」。
- **不借数值**：所有体系的默认色值（多数不过 AA）、桌面密度（32px 控件）、品牌字体、大圆角胶囊泛滥、
  渐变/玻璃材质。
- **不借的取舍**：GOV.UK 零暗色（我们两套主题都有需求）、M3 的形变切换（对工具页是噪音）、
  Snackbar 自动消失不可控（我们给可撤销项更长停留且可点按处理）。

## 4. 2030–2040 的设计语言判断（这份作品押注的方向）

1. **界面从「控件集合」回到「仪表」**：AI 时代信息过剩，工具类界面的竞争力在「一眼读懂状态」；
   刻度、量规、实时事实（钩子/通道/最近动作）比更多设置项重要。
2. **动效预算化**：不是「有动效」，而是「只有信号才动」；其余静止。减少动态效果是一等公民。
3. **架构即设计**：单画布自绘 + 虚拟无障碍 + 弹簧引擎，把「质感」与「帧预算/包体/启动」统一在
   一套架构里——美不是叠出来的，是省出来的。
4. **排版声部化**：衬线/无衬线/等宽各司其职（结论/界面/数据），在系统字族内完成「编辑感 + 仪器感」，
   零字体体积。
5. **可访问性契约化**：对比度、网格、状态、语义树全部写成测试与可机读档案，不靠宣言。
