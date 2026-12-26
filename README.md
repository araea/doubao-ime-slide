# 下滑快捷键

在豆包输入法的 26 键键盘上**按住字母向下滑**：C 复制、V 粘贴、X 剪切、A 全选、Z 撤销。轻点照常打字，上滑输符号，长按浮层保持原生。

<p align="center">
  <img src="docs/images/home-light.png" width="36%" alt="浅色主题：运行状态、手势键位图与偏好设置">
  &nbsp;&nbsp;
  <img src="docs/images/home-dark.png" width="36%" alt="深色主题：运行状态、手势键位图与偏好设置">
</p>

## 手势

| 按住下滑 | 动作 |
| :---: | :--- |
| `C` | 复制 |
| `V` | 粘贴 |
| `X` | 剪切 |
| `A` | 全选 |
| `Z` | 撤销 |

只在 26 键字母面（拼音 / 英文）生效，数字、符号、表情面完全原生。两指同时落键不触发快捷键。

## 安装

需要 Android 8.0+、root 与 LSPosed（libxposed API 102）。豆包输入法 1.5.3 / 1.5.6 / 1.5.11 已验证。

1. 安装 [最新 APK](https://github.com/araea/doubao-ime-slide/releases/latest) 或从[阿里云镜像](https://120.26.241.127/doubao-ime-slide/)下载。
2. 在 LSPosed 中启用「下滑快捷键」，作用域只勾选「豆包输入法」。
3. 重启输入法或手机；打开应用，顶部显示「运行中」即生效。

> 更换签名（例如从上游原版切到本分支）需要先卸载旧版。

## 设置与帮助

- **偏好**：震动反馈、下滑灵敏度（稳 / 标准 / 灵敏）、详细日志（默认关闭，改完下一次按键生效）、外观（自动 / 浅色 / 深色）。
- **诊断**：钩子、动作通道、最近快捷键、心跳与进程数；可重新查询或一键复制报告。
- **帮助**：应用内 `?` 面板有用法、没反应时的排查步骤与已知边界。
- **检查更新**：点按时读取镜像上的 `latest.json`，不随启动联网。

## 文档

| 文档 | 内容 |
| --- | --- |
| [使用与排障](docs/usage.md) | 手势边界、设置项、状态含义、日志格式、已知限制 |
| [设计系统](docs/design.md) | 三方向对比、shadcn 令牌、排版、组件、动效与性能 |
| [架构](docs/architecture.md) | 类职责、触摸调用链、配置与诊断数据流 |
| [开发与发布](docs/development.md) | 构建、测试、发布到 GitHub 与阿里云镜像 |
| [验收记录](docs/acceptance.md) | 逐项实测、证据等级、回退项与开放问题 |
| [逆向资料](docs/reference/) · [历史修复](docs/history/) | 豆包 1.5.3 反编译资料与已关闭问题的定位过程 |

## 许可

MIT。基于 [Yxuan18/doubao-ime-slide](https://github.com/Yxuan18/doubao-ime-slide)；编译期依赖 `io.github.libxposed:api:102.0.0`，运行时依赖 `io.github.libxposed:service:102.0.0`（Apache 2.0）。
