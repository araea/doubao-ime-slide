#!/usr/bin/env bash
# 诊断快照读取基准（设备 ART）：v2 Diagnostics.read(dir) vs v3 内存快照。
# 用法：sh tools/bench/diag-art.sh [轮数] [每轮次数]
set -euo pipefail
cd "$(dirname "$0")/../.."
out=$(mktemp -d "${TMPDIR:-/tmp}/diagbench.XXXXXX")
data=$(mktemp -d "${TMPDIR:-/tmp}/diagdata.XXXXXX")
dex="${TMPDIR:-/tmp}/doubao-diagbench.dex"
trap 'rm -rf "$out" "$data" "$dex"' EXIT
src=app/src/main/java/app/xuan/doubaoslide
bt="${ANDROID_HOME:-$HOME/dev/android/sdk}/build-tools/35.0.0"
jar="${ANDROID_HOME:-$HOME/dev/android/sdk}/platforms/android-35/android.jar"
mkdir -p "$out/classes"
javac -nowarn -source 8 -target 8 -cp "$jar" -d "$out/classes" \
  "$src/Config.java" "$src/Diagnostics.java" "$src/DiagStore.java" \
  tools/bench/legacy/Diagnostics.java tools/bench/DiagBench.java 2>/dev/null
"$bt/d8" --output "$out" $(find "$out/classes" -name '*.class') >/dev/null
cp "$out/classes.dex" "$dex"
su -c "CLASSPATH=$dex app_process /system/bin app.xuan.doubaoslide.DiagBench $data ${1:-7} ${2:-20000}"
