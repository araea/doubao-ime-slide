#!/usr/bin/env bash
# 设备 ART 基准：把同一份代码 D8 成 dex，用 app_process 在真机 ART 上跑（不占前台界面）。
# 用法：sh tools/bench/art.sh [轮数] [每轮次数]
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d "${TMPDIR:-/tmp}/artbench.XXXXXX")
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/app/xuan/doubaoslide
bt="${ANDROID_HOME:-$HOME/dev/android/sdk}/build-tools/35.0.0"
mkdir -p "$out/classes"
javac -nowarn -source 8 -target 8 -d "$out/classes" \
  "$src/Config.java" "$src/Geometry.java" "$src/TouchPlan.java" "$src/TouchCore.java" \
  tools/bench/legacy/Config.java tools/bench/legacy/Geometry.java tools/bench/legacy/GestureGate.java \
  tools/bench/OldPathModel.java tools/bench/Bench.java 2>/dev/null
"$bt/d8" --output "$out" $(find "$out/classes" -name '*.class') >/dev/null 2>&1
dex="${TMPDIR:-/tmp}/doubao-bench.dex"
cp "$out/classes.dex" "$dex"
trap 'rm -rf "$out" "$dex"' EXIT
su -c "CLASSPATH=$dex app_process /system/bin app.xuan.doubaoslide.Bench ${1:-9} ${2:-1000000}"
