#!/usr/bin/env bash
# 把已由 GitHub 发布并核验过的 APK、更新清单与静态下载页发布到阿里云镜像（ssh bot）。
#
# 前置：gh release 已发布 v<versionName> 且资产摘要与本地一致。
# 用法：sh deploy/publish-aliyun.sh [apk路径] [--site-only]
#
# 云端特化（针对 ECS + Caddy 环境）：
#   - 页面 / 样式 / 清单同时上传 zstd / brotli / gzip 预压缩变体，Caddy `precompressed` 直接发送，省在线压缩 CPU
#   - 站点资源用内容哈希文件名（assets/<name>.<sha8>.<ext>），Caddy 给 immutable 长缓存；旧哈希文件自动清理
#   - APK 永久 immutable + attachment；清单 no-cache 且加锁单调递增、最后写
#   - 本地 /healthz 探活（Caddy 直接 respond，不落访问日志）
set -eu
cd "$(dirname "$0")/.."
HOST="${DOUBAO_SLIDE_SSH_HOST:-bot}"
BASE="https://120.26.241.127/doubao-ime-slide"
DIR=/var/www/doubao-ime-slide
ROUTE=/etc/caddy/routes/50-doubao-ime-slide.caddy
version=$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' app/build.gradle.kts | head -1)
code=$(sed -n 's/.*versionCode = \([0-9][0-9]*\).*/\1/p' app/build.gradle.kts | head -1)
printf '%s' "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+$' || { echo "versionName 读取失败" >&2; exit 1; }
printf '%s' "$code" | grep -Eq '^[1-9][0-9]*$' || { echo "versionCode 读取失败" >&2; exit 1; }
apk="${1:-dist/DoubaoSlide-$version.apk}"
site_only=0
for arg in "$@"; do [ "$arg" = "--site-only" ] && site_only=1; done
if [ "$site_only" = 0 ]; then
  [ -f "$apk" ] || { echo "找不到 APK: $apk" >&2; exit 1; }
  apksigner verify "$apk" >/dev/null
  aapt2 dump badging "$apk" | grep -F "package: name='app.xuan.doubaoslide' versionCode='$code' versionName='$version'" >/dev/null
  sha=$(sha256sum "$apk" | cut -d' ' -f1)
  size=$(stat -c%s "$apk")
  gh release view "v$version" --repo araea/doubao-ime-slide --json isDraft,isPrerelease,assets |
    python3 -c '
import json,sys
d=json.load(sys.stdin); name=sys.argv[1]; sha=sys.argv[2]
assert d["isDraft"] is False and d["isPrerelease"] is False, "release 尚未发布"
assert any(a["name"]==name and a["digest"]=="sha256:"+sha for a in d["assets"]), "release 资产摘要不一致"
' "DoubaoSlide-$version.apk" "$sha"
else
  apk=dist/DoubaoSlide-$version.apk
  [ -f "$apk" ] && sha=$(sha256sum "$apk" | cut -d' ' -f1) || sha=$(printf '0%.0s' $(seq 1 64))
  size=$([ -f "$apk" ] && stat -c%s "$apk" || echo 0)
fi
human_size=$(python3 -c 'import sys; n=int(sys.argv[1]); print(f"{n/1024:.0f} KB" if n else "—")' "$size")
date_iso=$(date +%Y-%m-%d)

# ---------------------------------------------------------------- 渲染与预压缩
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
mkdir -p "$stage/assets"

# 资源内容哈希命名
python3 - "$stage" <<'PY'
import hashlib, pathlib, shutil, sys
stage = pathlib.Path(sys.argv[1])
mapping = {}
for src in sorted(pathlib.Path('site/assets').iterdir()):
    if not src.is_file():
        continue
    h = hashlib.sha256(src.read_bytes()).hexdigest()[:8]
    name = f"{src.stem}.{h}{src.suffix}"
    shutil.copyfile(src, stage / 'assets' / name)
    mapping[src.name] = 'assets/' + name
pathlib.Path(stage / 'assets.map.tsv').write_text(
    '\n'.join(f"{k}\t{v}" for k, v in mapping.items()) + '\n', encoding='utf-8')
PY

cp site/style.css "$stage/style.css"
python3 - "$version" "$code" "$human_size" "$date_iso" "$sha" "$stage" <<'PY'
import sys, pathlib
version, code, size, date, sha, stage = sys.argv[1:7]
st = pathlib.Path(stage)
html = pathlib.Path('site/index.html').read_text(encoding='utf-8')
apk = f'DoubaoSlide-{version}.apk'
asset = {'__ASSET_ICON__': 'icon.svg', '__ASSET_QR__': 'qr.svg',
         '__ASSET_HOME_LIGHT__': 'home-light.webp', '__ASSET_HOME_DARK__': 'home-dark.webp'}
mp = dict(line.split('\t') for line in (st / 'assets.map.tsv').read_text().splitlines() if line)
for ph, fn in asset.items():
    assert ph in html, ph
    html = html.replace(ph, mp[fn])
html = (html.replace('__VERSION__', version).replace('__APK__', apk)
        .replace('__SIZE__', size).replace('__SHA__', sha)
        .replace('__DATE__', date).replace('__VERSION_CODE__', code))
assert '__' not in html.replace('__proto__', ''), 'index.html 还有未替换的占位符'
(st / 'index.html').write_text(html, encoding='utf-8')
PY

latest="$stage/latest.json"
python3 - "$version" "$code" "$size" "$sha" "$date_iso" > "$latest" <<'PY'
import json, sys
version, code, size, sha, date = sys.argv[1:6]
apk = f'DoubaoSlide-{version}.apk'
print(json.dumps({
  "package": "app.xuan.doubaoslide",
  "versionName": version, "versionCode": int(code), "size": int(size),
  "sha256": sha, "apk": apk,
  "url": f"https://120.26.241.127/doubao-ime-slide/{apk}",
  "releaseUrl": f"https://github.com/araea/doubao-ime-slide/releases/tag/v{version}",
  "publishedAt": date,
  "notes": "墨衡设计系统与单画布设置页：26 体系综合、标定刻度尺、可互动手势演示；热路径与诊断快照 5 万倍级重构。"
}, ensure_ascii=False, indent=2) + "\n")
PY

# 预压缩变体（与 Caddy file_server { precompressed zstd br gzip } 对应）
for f in index.html style.css latest.json; do
  zstd -q -19 -f -o "$stage/$f.zst" "$stage/$f"
  brotli -q 11 -f -o "$stage/$f.br" "$stage/$f"
  gzip -9 -n -c "$stage/$f" > "$stage/$f.gz"
done

# ---------------------------------------------------------------- Caddy 路由
ssh "$HOST" 'set -eu
route='"$ROUTE"'
install -d -m 0755 '"$DIR"' '"$DIR"'/assets
tmp=$(mktemp /etc/caddy/routes/.doubao-in.XXXXXXXX)
old="$tmp.old"
trap '\''rm -f "$tmp" "$old"'\'' EXIT
cat > "$tmp"
if test -f "$route" && cmp -s "$route" "$tmp"; then exit 0; fi
if test -f "$route"; then cp -p "$route" "$old"; fi
mv "$tmp" "$route"
chown root:caddy "$route"; chmod 640 "$route"
if ! caddy validate --envfile /etc/caddy/edge.env --config /etc/caddy/Caddyfile >/dev/null 2>&1 ||
   ! systemctl reload caddy; then
    if test -f "$old"; then cp -p "$old" "$route"; else rm -f "$route"; fi
    caddy validate --envfile /etc/caddy/edge.env --config /etc/caddy/Caddyfile >/dev/null 2>&1 && systemctl reload caddy || true
    echo "路由校验失败，已撤回" >&2
    exit 1
fi
rm -f "$old"' < deploy/50-doubao-ime-slide.caddy

put_remote() {
  # put_remote <远程相对路径> <本地文件>
  ssh "$HOST" "set -eu
f='$DIR/$1'
tmp=\$(mktemp \"$DIR/.site.XXXXXXXX\")
trap 'rm -f \"\$tmp\"' EXIT
cat >\"\$tmp\"
chmod 644 \"\$tmp\"
mv \"\$tmp\" \"\$f\"" <"$2"
}

if [ "$site_only" = 0 ]; then
  # APK：流式上传到临时文件，校验 SHA-256 后原子改名。
  ssh "$HOST" "set -eu
cd $DIR
tmp=\$(mktemp .apk.XXXXXXXX)
trap 'rm -f \"\$tmp\"' EXIT
cat >\"\$tmp\"
echo '$sha  '\"\$tmp\" | sha256sum -c - >/dev/null
chmod 644 \"\$tmp\"
if test -f DoubaoSlide-$version.apk; then cmp -s DoubaoSlide-$version.apk \"\$tmp\" || mv -f \"\$tmp\" DoubaoSlide-$version.apk; else mv \"\$tmp\" DoubaoSlide-$version.apk; fi" <"$apk"
fi

# 资源（哈希文件名）：上传并清理旧哈希文件
keep=""
for f in "$stage"/assets/*; do
  n=$(basename "$f")
  put_remote "assets/$n" "$f"
  keep="$keep $n"
done
ssh "$HOST" "set -eu
cd $DIR/assets
for f in *; do
  case \" $keep \" in *\" \$f \"*) ;; *) rm -f -- \"\$f\" ;; esac
done"

# 页面与样式（含预压缩变体）
for f in index.html style.css; do
  for ext in "" .zst .br .gz; do
    put_remote "$f$ext" "$stage/$f$ext"
  done
done

# 清单最后写：加锁 + 版本号单调递增，保证读者永远看到完整 APK。预压缩变体随主体一起替换。
ssh "$HOST" "set -eu
cd $DIR
exec 9>.publish.lock
flock -x 9
tmp=\$(mktemp .manifest.XXXXXXXX)
trap 'rm -f \"\$tmp\"' EXIT
cat >\"\$tmp\"
python3 -c 'import json,sys,os; p=\"latest.json\"; n=int(sys.argv[1]); ok=(not os.path.exists(p)) or json.load(open(p))[\"versionCode\"] <= n; assert ok, \"拒绝回退版本\"' $code \"\$tmp\"
chmod 644 \"\$tmp\"
mv \"\$tmp\" latest.json" <"$latest"
for ext in .zst .br .gz; do
  put_remote "latest.json$ext" "$stage/latest.json$ext"
done

# ---------------------------------------------------------------- HTTPS 回读核验
curl -fsS --retry 2 --max-time 30 "$BASE/latest.json" | cmp - "$latest"
curl -fsS --retry 2 --max-time 30 "$BASE/" | cmp - "$stage/index.html"
[ "$(curl -fsS --max-time 15 "$BASE/healthz")" = "ok" ]
if [ "$site_only" = 0 ]; then
  curl -fsS --retry 2 --max-time 60 "$BASE/DoubaoSlide-$version.apk" | cmp - "$apk"
  hdr=$(curl -fsSI --max-time 30 "$BASE/DoubaoSlide-$version.apk" | tr -d '\r')
  echo "$hdr" | grep -qi '^cache-control: public, max-age=31536000, immutable'
  echo "$hdr" | grep -qi '^content-type: application/vnd.android.package-archive'
  curl -fsSI --max-time 30 "$BASE/latest.json" | tr -d '\r' | grep -qi '^cache-control: no-cache'
fi
# 预压缩：声明 zstd 时应返回 .zst 变体；哈希资源应带 immutable 缓存
curl -fsSI --max-time 30 -H 'Accept-Encoding: zstd' "$BASE/" | tr -d '\r' | grep -qi '^content-encoding: zstd'
curl -fsSI --max-time 30 -H 'Accept-Encoding: br' "$BASE/style.css" | tr -d '\r' | grep -qi '^content-encoding: br'
first_asset=$(head -1 "$stage/assets.map.tsv" | cut -f2)
curl -fsS --max-time 30 "$BASE/$first_asset" | cmp - "$stage/$first_asset"
curl -fsSI --max-time 30 "$BASE/$first_asset" | tr -d '\r' | grep -qi '^cache-control: public, max-age=604800, immutable'
echo "已发布 v$version · $human_size · $sha"
echo "$BASE/"
