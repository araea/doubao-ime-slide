# 组件矩阵 · 「墨衡」v3

所有组件都画在同一个 `SettingsSurface` 画布上；下表「节点」列是它暴露给 TalkBack 的虚拟节点 id
（`SettingsSurface.ID_*`，实测树见 `benchmarks/a11y-*.txt`）。

## 1. 组件清单

| 组件 | 形态与规格 | 状态 | 交互 | 无障碍节点 |
| :--- | :--- | :--- | :--- | :--- |
| **AppBar** | 56dp；品牌印 32dp（墨底纸箭 + 赭石点）或暗色反相；宋体 19sp 标题；版本 chip（mono 10.5sp，1dp 描边，高 18dp）；帮助圆钮（视觉 40dp，命中 48dp） | 默认 / 按压 | 帮助钮打开帮助面板 | `ID_HELP_BTN` (Button) |
| **StatusSheet** | 纸面 r24；状态点 9dp + 呼吸环；宋体 24sp 结论；右对齐 mono 年龄；`StaticLayout` 副标题；发丝线；三列指标（标签 micro / 值 12.5sp 600 / 最近快捷键 mono 赭石） | 中性 / 正常 / 留意 / 异常（整卡着色） | 正常态点按 = 重新查询；异常态点按 = 打开帮助 | `ID_STATUS` (Button，描述含 3 项指标与年龄) |
| **SectionHeader** | 40dp 带；2dp×11dp 赭石刻度；11.5sp 600 标签（字距 +0.10em）；右对齐 12sp 提示 | 静态 | — | 不暴露（并入后续组件） |
| **GaugeCard** | 纸面 r24；26 键键位图（10/9/7 行；键高 38dp、间距 4dp；映射键浅赭底 + 描边 + 动作图标）；**标定尺**（12 刻度、死区带、触发带、弹簧触发标记、标签）；说明行「C 复制 … 向下滑 · 松开触发」；原生提示「轻点打字 · 上滑输符号 · 长按浮层」 | 选中键（5 映射 + 21 未映射）；键按压；演示中；手指拖动跨线 | 点键选中/演示；按住映射键下滑 = 互动演示 | `ID_GAUGE`（点按轮换五个映射键说明） |
| **ToggleRow**（震动反馈 / 详细日志） | 行高 64dp；标题 14.5sp 500 + 说明 12sp fg3；开关 46×28，拨杆 22dp，行程 20dp；关闭轨道 `controlLine`（≥3:1），开启 `primary` | 开 / 关 / 按压 / 正在切换（弹簧） | 整行点按切换；乐观更新，写失败回退 + 提示条 | `ID_VIBRATE` / `ID_DEBUG`（Switch，checkable+checked+stateDescription） |
| **SegmentedRow**（下滑灵敏度 / 外观） | 行高 64dp；分段条高 36dp，轨道 `field` + 1dp `line`；选中滑块 = `sheet` 底 + 描边 r10，位置/宽度双弹簧；段内 14dp 边距 | 0/1/2 选中；按压整个条；窄屏折两行 | 点段切换；灵敏度变化带动刻度尺触发线滑动 + 可撤销提示条 | `ID_SENS` / `ID_APPEARANCE`（RadioGroup，stateDescription=当前值；点按循环） |
| **DiagnosticsCard** | 纸面 r24；头 56dp（状态点 + 14.5sp 结论 + 「详情/收起」+ 箭头）；展开体：8 行（标签 12sp fg3 左列 84dp+ / 等宽值 11sp 右列，超宽省略）；按钮行：次按钮（`field` 底）「重新查询」+ 主按钮（`primary` 底）「复制诊断」，高 44dp r14 | 折叠 / 展开 / 头部按压 / 按钮按压 / 布尔中间态 | 点头部展开；两个按钮触发查询/复制 | `ID_DIAG_HEADER`（Button）；展开时加 `ID_DIAG_BODY`（静态描述 8 行）、`ID_DIAG_REFRESH`、`ID_DIAG_COPY` |
| **MoreCard** | 纸面 r24；3 行 × 52dp：使用说明与常见问题（›）、检查更新（值 + 刷新图标）、GitHub 仓库（外链图标） | 默认 / 按压 / 更新值变化（点击检查→检查中…→有新版 vX / 已是最新 / 检查失败） | 打开帮助 / 检查更新或下载 / 开浏览器 | `ID_MORE_HELP` / `ID_MORE_UPDATE` / `ID_MORE_REPO` |
| **Footer** | 28dp；mono 10.5sp fg3 居中「为豆包输入法 26 键设计 · MIT · v3.0.0」 | 静态 | — | 不暴露（并入宿主描述） |
| **HelpSheet**（浮层） | 底部面板：顶部 r28，宽 = 内容宽；手柄 38×4dp；标题 22sp 宋体 + 关闭圆钮 36dp（命中 44+）；三段 StaticLayout 正文（怎么用 / 没反应？/ 小提示）；外链行 GitHub / 完整文档 / 验收记录（13sp 600 赭石） | 关闭 / 打开（弹簧）/ 拖动中 / 滚动 / 超滚回弹 | 点遮罩/关闭/下拉 ≥72dp/返回键关闭；正文惯性滚动；点外链 | `ID_HELP_CLOSE`、`ID_HELP_LINK_REPO/DOCS/ACC` |
| **Snackbar**（浮层） | 反色胶囊 r16 高 48dp，距底 inset+16dp，最大宽 = 内容宽；消息 13sp 500 inverseFg；操作 13sp 600 inverseAction | 隐藏 / 显示（弹簧）/ 隐藏中 | 点按执行操作或关闭；4s / 6s 自动退场 | `ID_SNACK`（可见时作为宿主子节点） |

## 2. 状态模型（单一枚举驱动外观）

来自 Radix / Ark / Base UI / React Aria 的状态语法，映射到画布：

| 状态 | 在「墨衡」里的表示 |
| :--- | :--- |
| default | 静止绘制 |
| pressed | `pressId == id`：`pressProgress`（SNAP 弹簧）→ `pressInk × pressAlpha` 叠层；键帽圆角内缩；按压中滑出目标区（>2×slop）取消 |
| toggling | `vibrateS/debugS`（EFFECTS 弹簧）进度驱动拨杆位置与颜色 |
| selected | `sensPillL/W`、`appPillL/W`（SPATIAL 弹簧）+ 索引弹簧 |
| expanded / collapsed | `expandS`（GENTLE 弹簧）+ 箭头 180°×e |
| busy | `model.updateValue = "检查中…"`（由 Activity 写入） |
| disabled | 无（页面没有禁用态控件；设置通道不可用时以提示条说明并回退） |
| error / warn / ok | `tone` 0–3 驱动状态卡着色与文案 |

## 3. 触摸目标与命中规则

| 目标 | 视觉尺寸 | 命中区 |
| :--- | :--- | :--- |
| 帮助钮 | 40dp 圆 | 48dp 圆（`ICON_BTN`） |
| 状态卡 / 各卡片行 | — | 整卡 / 整行（≥ 64dp 高） |
| 开关 | 46×28 | 整行 64dp |
| 分段 | 3 段 × 36dp | 分段条 ±6dp 纵向；整行 64dp 走按压层 |
| 键帽 | 键宽 × 38dp | 键矩形（与绘制同源几何 `keyL/keyT/keyW`） |
| 诊断按钮 | 44dp 高 | 按钮矩形 |
| 更多行 | 52dp | 整行 |
| 帮助面板链接 | 13sp 文字 | 文字左右 ±8dp、上下 26dp |

## 4. 内容契约（文案即设计）

- 状态卡标题只有五种：`运行中 / 未接入 / 钩子未挂载 / 动作通道未就绪 / 上次执行失败`（+`诊断读取失败` 兜底）。
- 异常副标题 = 原因 + 下一步动作，一句话说完（例：「豆包输入法的触摸接口已变化，手势不会触发；请更新模块」）。
- 数字一律等宽（`tnum`）；时间相对化（不到一分钟前 / N 分钟前 / N 小时前 / N 天前）。
- 不使用「请稍后重试」「对不起」这类无信息量文案；写入失败直接说「写入设置失败，请稍后重试」并回退控件。

## 5. 布局方程（摘）

```
内容宽 cw = min(availability − 2×16dp, 560dp)；contentLeft = insetL + (avail − cw)/2
keys: kw = (cw − 2×12dp − 9×4dp) / 10；row0 10 键、row1 a(1.5kw)+7+l(1.5kw)、row2 7 键居中
ruler: tx0 = 12dp + 10dp；tx1 = cw − 12dp − 82dp；坐标 = tx0 + (px / 90px) × (tx1 − tx0)
prefs: [64, 64|86, 64, 64|86]；segBar: 右对齐 cw − 20dp − total
diag: 56dp + (展开 ? 6dp + 8×25dp + 10dp + 44dp + 16dp : 0)
更多: 3 × 52dp；页脚: 28dp；底部收尾: insetB + 40dp
```
