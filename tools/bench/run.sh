#!/usr/bin/env bash
# 纯 JVM 热路径基准：坐标换算 + 手势判定（按下 → 10 次移动 → 抬起）。
# 用法：sh tools/bench/run.sh [轮数] [每轮次数]
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/app/xuan/doubaoslide
javac -d "$out" "$src/Config.java" "$src/Geometry.java" "$src/GestureGate.java" tools/bench/HotPathBench.java
java -cp "$out" app.xuan.doubaoslide.HotPathBench "${1:-8}" "${2:-2000000}"
