# 设计体系研究档案索引

26 个体系，每个体系一份独立档案，由独立研究子代理于 2026-12-28 完成（可用时联网核对官方文档 / 源码 / npm 制品，
不能核对的逐条标注「未联网核对」）。档案统一覆盖 12 个维度：身份与定位、设计哲学、度量体系、色彩与表面、
排版、组件语法、动效规律、信息密度与信息架构、可访问性、反模式、工程代价、审美取向，并在末尾给出
「对下滑快捷键设置页的可借鉴清单（借什么 / 怎么落到自绘 Canvas / 风险）」。

跨体系综合见 [../synthesis.md](../synthesis.md)，最终纲领见 [../charter.md](../charter.md)。

| # | 体系 | 档案 | 2026-12 快照要点 | 一句话气质 |
| :---: | :--- | :--- | :--- | :--- |
| 1 | Material 3 Expressive | [material-3-expressive.md](material-3-expressive.md) | Compose Material 3 1.5 转正；弹簧 0.6/800、0.8/380、0.8/200 | 胶囊优先、弹簧物理、双色容器层次 |
| 2 | Apple HIG | [apple-hig.md](apple-hig.md) | 2026-06 重列 8 原则；Liquid Glass；Dynamic Type 12 档 | 安静薄层、连续曲率、胶囊 |
| 3 | Fluent 2 | [fluent-2.md](fluent-2.md) | 8 档时长（含 250ms Gentle）、9 条曲线；控件高 24/32/40 | Calm · Layered · Systematic |
| 4 | IBM Carbon | [carbon.md](carbon.md) | v11 1.123；productive/expressive 双动效模；8px mini unit | 2× Grid、单强调蓝、productive 密度 |
| 5 | Adobe Spectrum | [spectrum.md](spectrum.md) | S2：8px 基准、几何级数间距、pill 按钮；无 motion token | 专业理性、圆润亲和、注意力分层 |
| 6 | GOV.UK Design System | [govuk-design-system.md](govuk-design-system.md) | govuk-frontend 6.6.0；编译 CSS 零 transition | 直白 · 克制 · 高对比的诚实表单 |
| 7 | shadcn/ui | [shadcn-ui.md](shadcn-ui.md) | 4.24.1；默认底座 2026-07 改为 Base UI；`--radius 0.625rem` | 克制 · 中性 · 可组合 |
| 8 | Radix UI | [radix-ui.md](radix-ui.md) | 持续发版；12 级色阶；100–120ms 微过渡 | 无样式内核、12 级色阶、data-state |
| 9 | Base UI | [base-ui.md](base-ui.md) | 1.10.0（2026-12-18）；39 组件；零 CSS | 状态枚举 + data-* 的 headless 行为层 |
| 10 | React Aria | [react-aria.md](react-aria.md) | 3.54.0 / RAC 1.23.0；S2 触摸 `--s2-scale: 1.25` | 交互状态诚实的工程美学 |
| 11 | Ark UI | [ark-ui.md](ark-ui.md) | 5.40.3；Zag.js 状态机；anatomy + `data-part` | anatomy + 状态机 |
| 12 | Mantine | [mantine.md](mantine.md) | v9 最新；v8 默认 radius 4px、spacing 16px | 中性 · 轻触 · 系统化 |
| 13 | MUI / Material UI | [mui-material-ui.md](mui-material-ui.md) | Material UI 9.6.0；8px spacing、zIndex 8 档、v9.1 reducedMotion | 单一强调色派生 + 层级表 |
| 14 | Chakra UI | [chakra-ui.md](chakra-ui.md) | 3.38.0；4px 基准 35 档；semantic token 8 槽 | 中性单色默认、配方化、发丝描边 |
| 15 | HeroUI | [heroui.md](heroui.md) | v3 3.2.9；去 framer-motion、OKLCH 派生 | Soft-neutral · Pill-rounded · Quiet elevation |
| 16 | Ant Design | [ant-design.md](ant-design.md) | 6.7.5；seed→map→alias 三层派生；控件高 24/32/40 | 克制 · 秩序 · 中性偏冷 |
| 17 | Ant Design X | [ant-design-x.md](ant-design-x.md) | 2.10.0；RICH 范式；四态数据化 | 克制 · 秩序 · 内容优先（AI 节奏） |
| 18 | daisyUI | [daisyui.md](daisyui.md) | 5.8.3；OKLCH 主题变量 28 个；shape 三桶 | 圆润柔和、可换肤、微立体 |
| 19 | MICL | [micl.md](micl.md) | Material-Inspired Component Library 10.0.0（真实公开项目） | M3 Expressive 的纯 Web 实现 |
| 20 | Vercel UI SDK / Geist | [vercel-geist.md](vercel-geist.md) | 官方 .md 文档 + 线上 CSS 变量；150/200/300ms | 黑白极简、边框优先、亮暗对称 |
| 21 | GitHub Primer | [primer.md](primer.md) | 圆角 3/6/12/full；14 套主题；五条曲线 | 冷静克制 · 开发者密度 · 语义一致 |
| 22 | Shopify Polaris | [polaris.md](polaris.md) | React 13.9.5 归档；Polaris 2.0 2026-10 稳定 | 商家后台的务实密度、heading/subheading |
| 23 | Atlassian Design System | [atlassian-design-system.md](atlassian-design-system.md) | tokens 20.17.0；三态主题（light/dark/increased-contrast） | Neutral-first · Crisp hierarchy · Practical |
| 24 | Arco Design | [arco-design.md](arco-design.md) | web-react 2.66.20；10 阶色板；亮色全白容器 | 克制 · 秩序 · 明快 |
| 25 | Semi Design | [semi-design.md](semi-design.md) | 2.106.0；16 色相 × 0–9；暗色整盘重映射 | 克制 · 扁平轻量 · 系统化 |
| 26 | TDesign | [tdesign.md](tdesign.md) | 移动端 63 / 桌面 67 组件；字号 +8 行高 | 中性 · 秩序 · 温和圆角 |

## 研究方法与限制

- 研究子代理互相独立（不共享上下文），各自产出后由主代理做跨体系综合，避免单一叙事污染。
- 子代理在可用时联网抓取官方文档 / npm 制品 / 源码并标证据等级（A 原文 / B 计算 / C 推断）；多个体系在其档案中
  纠正了任务简报给出的常见二手数字（如 Material UI 并无 Material 3、Radix 并未停更、Chakra v3 仍含 Emotion 运行时、
  shadcn 默认底座已换 Base UI、Apple HIG 已是 8 原则而非 clarity/deference/depth）。
- 多项对比度由子代理按 WCAG 公式复算，发现大量主流体系默认主题不达 AA（shadcn 的 muted-foreground 4.34:1、
  Mantine filled 3.56:1、HeroUI v3 accent 3.59:1、TDesign placeholder 2.85:1 等）——这些只借结构，不借数值。
