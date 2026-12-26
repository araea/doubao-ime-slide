# AGENTS.md — 仓库入口

给代码助手与新贡献者的最短路径。详细资料在 `docs/`。

## 这是什么

LSPosed 模块（libxposed API 102，Java 17）：在豆包输入法 26 键键盘上按住字母向下滑执行复制 / 粘贴 / 剪切 / 全选 / 撤销；轻点、上滑、横滑、长按保持原生。模块自带一个无 AndroidX 依赖的自绘设置页。

## 先读什么

1. [README.md](README.md) — 用户入口：功能、安装、文档索引
2. [docs/architecture.md](docs/architecture.md) — 类职责、触摸链路、三条不变量、配置契约
3. [docs/development.md](docs/development.md) — 构建 / 测试 / 发布、工程红线、路线图
4. [docs/acceptance.md](docs/acceptance.md) — 逐项证据台账；**改手势行为前必读**
5. [docs/design.md](docs/design.md) — 改设置页或色彩前必读（令牌与对比度契约）

## 常用命令

```bash
# 单测（58 项，必须全绿）
./gradlew :app:testDebugUnitTest
# 构建（Termux 上额外加 -Pandroid.aapt2FromMavenOverride=$(command -v aapt2) 与 GRADLE_OPTS=-Dorg.gradle.native=false）
./gradlew :app:assembleRelease
# 真机：装包后必须重启输入法进程
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell su -c 'am force-stop com.bytedance.android.doubaoime'
adb shell su -c 'ime set com.bytedance.android.doubaoime/.ImeService'
# 看模块日志
adb shell su -c 'ls -t /data/adb/lspd/log/modules_*.log | head -1'
# 校验文档 / 版本 / 测试数一致性
sh tools/check-docs.sh
```

## 硬规则

- 只用 libxposed API 102；`io.github.libxposed:api:102.0.0` 必须 `compileOnly`，`service:102.0.0` 才 `implementation`。
- 绝不调用 `KeyboardJni` 静态入口；输入法进程不能崩，异常一律捕获并交回引擎。
- 不写空 `catch`；日志不放密码 / token / 输入内容。
- 改 `.java` 必须跑单测；改手势或设置页必须在真机验证并补 [docs/acceptance.md](docs/acceptance.md)。
- 声称完成前必须真的执行过；没执行就写「没执行」。
- UI 改色 / 改字号：先改 `ui/Palette.java` 并让 `PaletteTest` 通过；`onDraw` 不分配对象。

## 输出风格

结论先行；不复述已有记录；能一句说完不写三段；需要拍板只问一个具体问题。
