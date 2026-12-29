# 动效规范 · 「墨衡」v3

代码：`ui/Tokens.java`（时长/弹簧常量）、`ui/Spring.java`（积分器）、`SettingsSurface.stepAnimations()`（唯一帧循环）。

## 1. 三条纪律

1. **只为信号而动**：呼吸环（运行中）、手指演示、触发线滑动、按压/开关/分段滑块、展开与提示条。页面没有入
   场动画、没有视差、没有装饰性循环。
2. **时间归时间，位移归弹簧**：颜色/进度类小反馈用固定时长；位置/尺寸类位移用弹簧（可打断、可重定向）。
3. **减少动态效果是一等公民**：`Ui2.animationsEnabled()`（`ValueAnimator.areAnimatorsEnabled()`）为 false
   时，所有 `Spring.to(target, false)` 直接 `snap`，`helpS/openHelp`、`expandS/setDiagExpanded`、`snackS`
   立即落终态；演示不启动；呼吸环不画。

## 2. 时长令牌

| 令牌 | ms | 用在 |
| :--- | :---: | :--- |
| `T_PRESS_IN` | 90 | 按压高亮进入（「按下即反馈」） |
| `T_PRESS_OUT` | 180 | 按压退出 |
| `T_COLOR` / `T_TOGGLE_COLOR` | 180 | 开关轨道与拨杆颜色插值 |
| `T_CHEVRON` | 260 | 诊断箭头旋转 |
| `T_SHEET_OUT` | 240 | 帮助面板退场（弹簧目标 0） |
| `T_SNACK_IN` / `T_SNACK_OUT` | 200 / 160 | 提示条进 / 出（进慢于出，Primer 规律） |
| `T_DEMO` (+`DELAY`) | 560 (+420) | 键位演示点 0→1（缓出 `1−(1−t)³`）；首次进入/点键后延迟 420ms |
| `T_PULSE` | 2400 | 状态点呼吸环周期（前 62% 扩散淡出，后 38% 静默） |
| `T_SNACK_HOLD` / `_ACTION` | 4000 / 6000 | 纯确认 / 带操作（撤销、下载）的停留 |

## 3. 弹簧（`Spring`：半隐式欧拉，1/240s 子步，静止阈值 0.001 / 0.01）

| 名称 | 阻尼比 ζ | 刚度 k | 用在 | 行为（`SpringTest` 锁定） |
| :--- | :---: | :---: | :--- | :--- |
| `SPATIAL` | 0.8 | 380 | 分段滑块位置/宽度、提示条进出、帮助面板、触发线标记 | 有 ≤12% 轻微回弹，<1s 落位 |
| `EFFECTS` | 1.0 | 600 | 开关拨杆（位置）、拨杆与轨道色 | 临界阻尼，不越过目标，<1s |
| `SNAP` | 1.0 | 900 | 按压进度（90ms 量级）、按键选中反馈 | 快落 |
| `GENTLE` | 1.0 | 300 | 诊断卡展开高度（等效 ~280ms） | 轻缓 |

- **单帧循环**：`postOnAnimation` 的 `frame` Runnable 是唯一驱动；`stepAnimations(dt, now)` 推进所有活跃弹簧，
  返回是否还有运动；全部静止后循环自动停止（不常驻）。页面不可见（`onWindowVisibilityChanged != VISIBLE`）
  或 detach 时停止排帧。
- **可打断**：`Spring.to(newTarget)` 在运动中途改目标不清速度——手指连续点分段 / 开关来回拨，滑块从当前
  位置与速度继续，不回跳、不重启。
- **无 `ValueAnimator`**：动效不创建动画对象，不分配 UpdateListener；帧推进只写 float 字段。

## 4. 手势卡：刻度与演示（签名动效）

| 元素 | 动效 | 时长/曲线 |
| :--- | :--- | :--- |
| 触发线标记 | 切换灵敏度时在尺上滑动到新位置（`fireS`，0..1 归一化坐标） | SPATIAL 0.8/380 |
| 刻度标注 | 「死区 Npx」「触发 Npx」随档位更新（relayout 预生成字符串） | 立即 |
| 演示点 | 选中映射键 → 延迟 420ms → 圆点从键帽 9dp 处下滑，越过死区/触发线；越过瞬间 `CLOCK_TICK` 轻震并让标记闪亮（2dp 下沉 + 圆点放大 1.5dp） | 560ms，缓出 3 次方 |
| 手指拖动 | 按下映射键 → 纵移超过 touchSlop 进入演示拖动：圆点跟手（0..1.15×触发线映射到键高的 9dp..(h−9dp)）；越过触发线一次轻震并「点亮」选中键 | 跟手（无插值） |
| 键帽按压 | 圆角 9dp → 8dp 内缩（按压缩小 1.5dp × pressProgress） | SNAP |
| 首次自动演示 | 页面第一次 attach 后 300ms 起播放选中键（默认 C） | 同演示点；`autoDemoDone` 只一次 |

## 5. 状态卡

- 呼吸环：`t = uptimeMillis % 2400`；前 62% 时间内半径 `5dp + 9dp × p`，alpha `96×(1−p)`；仅 `tone == OK`
  且允许动画且 attached 时运行。
- 异常着色无动画（瞬间到位）：整卡底色 `blend(sheet, tone, 11/255 亮 · 18/255 暗)`、描边 `blend(line, tone, 90/255)`。

## 6. 控件

| 控件 | 状态变化 | 动效 |
| :--- | :--- | :--- |
| 开关 | 点击（整行） | 拨杆位置 `vibrateS/debugS`（EFFECTS）+ 轨道/拨杆颜色随同一进度插值（`lerpColor`）；整行按压层 90/180ms |
| 分段 | 点按分段 | 滑块左/宽两弹簧（SPATIAL）+ 选中索引 `sensPosS`（供无障碍/未来扩展）；点按分段外无效但整行有按压层 |
| 诊断展开 | 点头部 | `expandS`（GENTLE）：体高 = e×bodyH 裁剪展开；下方「更多/页脚」用 `shift=(e−target)×bodyH` 同步上推/下拉；箭头旋转 180°×e |
| 帮助面板 | 打开 / 下拉关闭 / 返回 | `helpS`（SPATIAL）从底部滑入（偏移 `(1−p)×(helpH+40dp)`）；遮罩 alpha 随 p；拖动跟手 + 松手 <72dp 弹簧回位、≥72dp 关闭；正文滚动惯性 `helpScrollS` |
| 提示条 | 显示 / 点击 / 超时 | `snackS`（SPATIAL）位移 24dp + 透明度；点击操作先隐藏再执行；带操作 6s / 无操作 4s |
| 按压层 | 任意可点击行/按钮/卡片 | `pressSpring` 0→1（90ms 量级）；颜色 = `Palette.alpha(pressInk, pressAlpha × p)` |

## 7. 触感

| 场景 | 常量 |
| :--- | :--- |
| 点按钮 / 分段 / 开关 / 行 / 键位选中 / 演示越过触发线 | `HapticFeedbackConstants.CLOCK_TICK` |
| 快捷键真正触发（注入进程，`Actions.haptic`） | `KEYBOARD_TAP` + `FLAG_IGNORE_VIEW_SETTING`（受设置「震动反馈」门控） |

## 8. 与 26 体系的对应

- 弹簧参数化与（阻尼比, 刚度）双参数：M3 Expressive（0.8/380、0.6/800、1.0/600）。
- 退场短于进场、100–200ms 微过渡：Primer / Fluent `durationFast` / Radix。
- 可打断 + 状态先于动画：React Aria / Base UI two-phase style。
- 减少动态效果直接落终态：所有体系共识 + Android `areAnimatorsEnabled`。
