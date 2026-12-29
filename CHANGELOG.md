# 更新记录

## 3.0.0 — 墨衡

26 个设计体系研究 → 跨体系综合 → 「墨衡」设计系统；设置页重写为单画布引擎；热路径与诊断链路架构级重写。

- **设计系统「墨衡」**：宣纸 / 墨夜双主题、24 个语义色彩令牌（对比度由单测锁定，修正 v2 `toggleOff` 仅 1.5:1 的非文本对比度问题）；三种声音的排版（宋体结论 / 黑体界面 / 等宽数据）；4dp 网格、三桶圆角、48dp 命中下限；唯一赭石信号色；动效只服务信号（4 组阻尼/刚度弹簧，减少动态效果直接落终态）。
- **研究档案**：26 份独立档案（`docs/design/research/`：Material 3 Expressive、Apple HIG、Fluent 2、Carbon、Spectrum、GOV.UK、shadcn/ui、Radix、Base UI、React Aria、Ark UI、Mantine、MUI、Chakra、HeroUI、Ant Design、Ant Design X、daisyUI、MICL、Vercel Geist、Primer、Polaris、Atlassian、Arco、Semi、TDesign）+ 综合 + 16 条纲领 + 令牌/排版/动效/组件/可访问性/性能/方向/验收映射文档。
- **设置页**：整页 1 个 `SettingsSurface`（应用层 View 25 → 1）：一遍 onDraw、26 个共享文本画笔、relayout 预生成字符串、模块自身每帧零分配；虚拟无障碍节点（11/14/4 个，`AccessibilityNodeProvider`）；可互动手势演示（按住映射键向下拖，越过触发线轻震）+ 标定刻度尺（死区带 / 弹簧触发线 / 三档实时标注）；可撤销提示条（灵敏度切换带「撤销」）；外观 / 诊断 / 帮助 / 更多全部保留重排。
- **热路径**：`TouchCore` + `TouchPlan`（整数查表几何，与旧浮点几何逐像素等价）+ 懒棋盘守卫（MethodHandle，只在候选键上读 `getCurrentKbdType`）+ 配置监听器化（热路径不读 SharedPreferences）+ 动作 id 化。ART 实测：未映射键按下 199.4 → 19.6 ns（10.2×），分配 16 B → 0 B。
- **诊断链路**：`DiagStore` 内存权威快照 + 4 KB 滚动文件写穿；设置页刷新零文件 IO、零 `PackageManager` IPC；快照读取 106.8 µs → 1.98 ns（**53,967×**）。
- **工具与证据**：`tools/bench`（JVM / ART / 诊断三套基准）、`tools/render`（离屏渲染 12 张图 + 无障碍节点树 + 帧耗时/分配）、`tools/design`（三方向对比图渲染）；原始输出在 `docs/design/benchmarks/`。
- **体积**：APK 105 → 99 KB（删除 15 个 UI 类与 17 个图标 XML，图标内联为 13 条 `Path`，未新增任何依赖）；88 项单元测试全绿（58 → 88）。
- **站点与部署**：下载页更新为墨衡样式；阿里云镜像云特化——页面/样式/清单预压缩（zstd / br / gzip）由 Caddy `precompressed` 直发、资源内容哈希 + `immutable` 缓存、`/healthz` 探活、旧哈希资源自动清理、发布后 HTTPS 回读断言编码与缓存头。
- **兼容**：包名 `app.xuan.doubaoslide` 不变，versionCode 8；重装 APK 后需重启输入法进程。

## 2.0.0 — 纸墨仪

设计与设置页整体重构，模块侧新增可配置项，文档与发布链路重做。

- **设计系统**：以 shadcn/ui 语义令牌为骨架，定义暖纸 / 墨 / 赭石双主题调色板（OKLCH → sRGB，WCAG AA 对比度由单测锁定）；三方向对比后选定「纸墨仪」。
- **设置页**：全部改为自绘视图（首屏 25 个 View，旧版 36 个）——状态卡、26 键手势键位图（映射键图标与下滑演示）、开关 / 分段 / 操作行、可展开诊断卡、反色提示条、底部帮助面板。支持亮 / 暗 / 自动外观，动效遵循系统减少动态效果设置。
- **新设置**：震动反馈开关、三档下滑灵敏度（稳 72px / 标准 60px / 灵敏 48px，按视图高度缩放）；详细日志默认关闭，下一次按键生效。
- **诊断与帮助**：状态卡直给结论；诊断可重新查询、复制报告；应用内帮助面板覆盖用法、排障与边界；新增「检查更新」（读取阿里云 `latest.json`，仅点按时联网）。
- **性能**：热路径零分配（默认无逐键日志、连接查找不拷贝列表、复用归还任务）；诊断与包查询迁移到 IO 线程；纯判定 4.1 → 3.2ns/手势；滚动帧 p99 8 → 5ms 零掉帧；冷启动中位 122 → 109ms。
- **图标**：新自适应图标（暖墨底、键帽 + 箭头 + 赭石基线）与 17 个 Lucide 线性图标；最小 26 控件，无 AndroidX / Material 依赖。
- **文档与发布**：README 精简为入口页，新增 `docs/`（使用、设计、架构、开发、验收、逆向、历史）；静态下载页 + 阿里云镜像（Caddy immutable APK、no-cache 清单、无脚本 CSP）+ 原子发布脚本；GitHub Release 资产与镜像 SHA-256 一致。
- **兼容**：包名 `app.xuan.doubaoslide`；签名更换后需卸载重装。验收：OnePlus PLZ110 / Android 17 / LSPosed 2.2.2 / 豆包输入法 1.5.11。

## 1.2.0

- 迁移到 libxposed API 102（移除 legacy API 82 与 `xposed_init`）。
- 诊断改为显式组件广播 + 一次性令牌校验；设置页打开时经远程配置 ping 注入进程。
- 兼容豆包输入法 1.5.11 的 7 参 `nativeTouch`（5/6/7 参同时识别）。

## 1.1.1

- 兼容豆包输入法 1.5.6 的 6 参 `nativeTouch`（末尾延迟追踪 id）。
- `HookSignature` 签名契约与单测；心跳 `hooked=` / `svc=` 运行时健康信号。

## 1.1.0

- 新增设置页与运行时「详细日志」开关；动态健康信号取代版本号比对。
- 长按归还原生浮层，浮层内可横拖选字。

## 1.0.1

- 修复上滑输符号失效（整段补发）；修复多指误触发（`action=5` 直接补发）。
- `GestureGate` 判定抽成纯类；几何常数按布局 XML 修正（156.75 / 187.125）。

## 1.0.0

- 按住 C / V / X / A / Z 向下滑触发复制、粘贴、剪切、全选、撤销。
