#!/usr/bin/env bash
# 离屏渲染 v3 设置页（app_process + Bitmap），不碰前台。
# 用法：sh tools/render/run.sh [输出目录]
set -euo pipefail
cd "$(dirname "$0")/../.."
out="${1:-$TMPDIR/v3-render}"
mkdir -p "$out"
work=$(mktemp -d "${TMPDIR:-/tmp}/render.XXXXXX")
dex="${TMPDIR:-/tmp}/doubao-render.dex"
trap 'rm -rf "$work" "$dex"' EXIT
src=app/src/main/java/app/xuan/doubaoslide/ui
bt="${ANDROID_HOME:-$HOME/dev/android/sdk}/build-tools/35.0.0"
jar="${ANDROID_HOME:-$HOME/dev/android/sdk}/platforms/android-35/android.jar"
mkdir -p "$work/classes"
javac -nowarn -source 8 -target 8 -cp "$jar" -d "$work/classes" \
  "$src/Palette.java" "$src/Tokens.java" "$src/Spring.java" "$src/Glyphs.java" "$src/SettingsSurface.java" \
  tools/render/RenderBench.java 2>/dev/null
"$bt/d8" --lib "$jar" --output "$work" $(find "$work/classes" -name '*.class') >/dev/null
cp "$work/classes.dex" "$dex"
su -c "CLASSPATH=$dex app_process /system/bin app.xuan.doubaoslide.ui.RenderBench $out"
