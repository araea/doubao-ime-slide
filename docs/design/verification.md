# 验收映射：纲领 → 证据

> 每条纲领（[charter.md](charter.md) G1–G16）都必须有一个可运行、可审查、可复现的产出。
> 本表是索引；数字以引用文件为准。

## 1. 纲领 → 证据

| 纲领 | 产出（文件） | 验证方式 |
| :--- | :--- | :--- |
| G1 一屏一结论 | `images/v3/home-light.png`、`unlinked-light.png`；`SettingsSurface.drawStatus` | 渲染图审查；`acceptance.md` #67 |
| G2 三层令牌 | `ui/Palette.java`、`ui/Tokens.java`、`docs/design/tokens.md` | `PaletteTest`（88 项之一） |
| G3 4dp 网格 · 三桶圆角 | `Tokens.java`、`typography.md` §3 | `PaletteTest.tokensStayOnTheFourPointGrid` |
| G4 对比度契约 | `tokens.md` §4 矩阵 | `PaletteTest.lightPaletteMeetsContrast` / `darkPaletteMeetsContrast` |
| G5 三种声音 | `typography.md` §2、`SettingsSurface.Txt` | 渲染图；字阶表逐项可对代码 |
| G6 刻度即语言 | `images/v3/home-light.png` 手势卡；`directions.md` §4 | 渲染图；`motion.md` §4 |
| G7 可以试的手势 | `SettingsSurface.onTouchEvent`（MODE_KEY_DRAG）、`stepAnimations` | `SpringTest`；`acceptance.md` #67（真机）；离屏渲染不含动画中间帧 |
| G8 单画布零嵌套 | `SettingsSurface.java`、`architecture.md` §2 | 代码审查：应用层仅 1 个 View 子类；`performance.md` §2 |
| G9 模块自身零分配绘制 | `benchmarks/art-frame.txt` | `frame[...] alloc`；16 次 relayout 预生成字符串；残余 32 B/draw-call 为环境底噪（`alloc probe`） |
| G10 动效只服务信号 | `ui/Spring.java`、`docs/design/motion.md` | `SpringTest` 5 项（无过冲 / 回弹 ≤12% / 大帧稳定 / snap / 进度） |
| G11 触摸诚实 | `components.md` §2；`SettingsSurface.onTouchEvent` | 状态矩阵；代码审查 |
| G12 无障碍同构 | `benchmarks/a11y-home.txt` / `a11y-diagnostics.txt` / `a11y-help.txt` | 真实 `Provider.createAccessibilityNodeInfo` 输出 |
| G13 目标 ≥48dp | `components.md` §3；`a11y-home.txt` 边界 | 边界像素 ÷ 2.975 = dp |
| G14 大字号不破版 | `images/v3/large-font-light.png` | 1.3× 实渲染 |
| G15 密度 | `home-light.png`、`diagnostics-light.png` | 渲染图审查 |
| G16 快是设计的一部分 | `docs/design/performance.md`、`benchmarks/*.txt` | 3 个基准脚本可复跑 |

## 2. 交付物总清单

| 类别 | 位置 |
| :--- | :--- |
| 研究档案（26 份 + 索引） | `docs/design/research/` |
| 综合 / 纲领 / 方向 | `docs/design/synthesis.md`、`charter.md`、`directions.md` |
| 规范 | `docs/design/tokens.md`、`typography.md`、`motion.md`、`components.md` |
| 报告 | `docs/design/accessibility.md`、`performance.md`、本文件 |
| 基准原始输出 | `docs/design/benchmarks/`（jvm-hotpath、art-hotpath、art-diagnostics、art-frame、a11y-*、a11y-v2-tree.xml） |
| 截图（v3 离屏真实渲染，1216×2640） | `docs/images/v3/`（11 张：亮/暗、诊断、帮助、告警、提示条、未映射键、大字号） |
| 截图（v2 基线，真机） | `docs/images/v2-baseline/`（2 张） |
| 方向对比图 | `docs/images/v3-directions.png` |
| 代码 | `app/src/main/java/app/xuan/doubaoslide/`（核心 14 类 + `ui/` 5 类：Palette、Tokens、Spring、Glyphs、SettingsSurface） |
| 测试 | `app/src/test/java/`：TouchCoreTest、TouchPlanTest、GeometryTest、HookSignatureTest、DiagStoreTest、DiagnosticsTest、ui/PaletteTest、ui/SpringTest（88 项） |
| 基准 / 渲染工具 | `tools/bench/`（run.sh、art.sh、diag-art.sh、Bench、DiagBench、OldPathModel、legacy/）、`tools/render/`（run.sh、RenderBench）、`tools/design/render_directions.py` |
| 部署 | `CHANGELOG.md`、`docs/release-notes-3.0.0.md`、GitHub Release v3.0.0、阿里云镜像、本机安装 |

## 3. 没有做 / 受限的地方（如实列出）

- TalkBack 真人朗读、外接键盘 / Switch Access 未实测（见 `accessibility.md` §6）。
- 冷启动时间与进程内存未在本轮前台重测（遵守「不占用户前台」；架构层面的原因见 `performance.md` §4）。
- 动画中间帧没有逐帧截图（离屏渲染关闭了动画以取终态）；动画正确性由 `SpringTest` 与真机首轮截屏/交互保证。
- 横屏、悬浮键盘布局沿用 v2 的比例约定，未在本轮实测。
- 三方向对比图为 Pillow 近似渲染（非最终像素）；最终像素以 `images/v3/` 的真实 `SettingsSurface` 渲染为准。
