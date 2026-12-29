# 下滑快捷键

豆包输入法 26 键键盘的下滑快捷键 LSPosed 模块。v3「墨衡」：一把看得见的手势尺。

[下载最新版](https://github.com/araea/doubao-ime-slide/releases/latest)

| 按住下滑 | 动作 |
| --- | --- |
| `C` | 复制 |
| `V` | 粘贴 |
| `X` | 剪切 |
| `A` | 全选 |
| `Z` | 撤销 |

## 安装

需要 Android 8.0+、root 与 LSPosed（libxposed API 102）。安装 APK 后在 LSPosed 中启用模块，作用域只勾选「豆包输入法」，重启输入法或手机，应用顶部显示「运行中」即生效。

只在 26 键字母面生效；两指同时落键不触发。

## 这是什么

- **墨衡设计系统**：26 个设计体系（Material 3 Expressive、Apple HIG、Fluent 2、Carbon、Spectrum、GOV.UK、shadcn/ui、Radix、Base UI、React Aria、Ark UI、Ant Design、MUI、Chakra、HeroUI、Mantine、Ant Design X、daisyUI、MICL、Vercel Geist、Primer、Polaris、Atlassian、Arco、Semi、TDesign）研究 → 综合 → 16 条纲领 → 令牌 / 排版 / 动效 / 组件 / 可访问性 / 性能报告。从一个页面进去：[docs/design/charter.md](docs/design/charter.md)。
- **单画布设置页**：整页 1 个 View；标定刻度尺 + 可互动手势演示 + 可撤销提示条；虚拟无障碍节点；模块自身每帧零分配。
- **快**：热路径 199 → 19.6 ns（ART，10×）且零分配；诊断快照刷新 106.8 µs → 1.98 ns（53,967×）。
- **小**：APK 99 KB，零 AndroidX / Material / 第三方依赖，88 项单元测试。

## 文档

- [使用与排障](docs/usage.md)
- [设计系统 · 墨衡](docs/design.md)
- [设计纲领与 26 体系研究](docs/design/charter.md)（[综合](docs/design/synthesis.md) · [研究档案](docs/design/research/README.md) · [方案对比](docs/design/directions.md)）
- [性能报告](docs/design/performance.md) · [可访问性报告](docs/design/accessibility.md)
- [架构](docs/architecture.md) · [开发与发布](docs/development.md) · [验收记录](docs/acceptance.md)
