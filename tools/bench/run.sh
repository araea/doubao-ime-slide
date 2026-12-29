#!/usr/bin/env bash
# JVM 基准：v2 模型 vs v3 核心（同一进程，HotSpot）。
# 用法：sh tools/bench/run.sh [轮数] [每轮次数]
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d "${TMPDIR:-/tmp}/bench.XXXXXX")
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/app/xuan/doubaoslide
javac -nowarn -d "$out" \
  "$src/Config.java" "$src/Geometry.java" "$src/TouchPlan.java" "$src/TouchCore.java" \
  tools/bench/legacy/Config.java tools/bench/legacy/Geometry.java tools/bench/legacy/GestureGate.java \
  tools/bench/OldPathModel.java tools/bench/Bench.java
java -cp "$out" app.xuan.doubaoslide.Bench "${1:-9}" "${2:-1000000}"
