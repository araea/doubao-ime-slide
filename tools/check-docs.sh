#!/usr/bin/env bash
# 校验文档与代码没脱节：版本、类数、单测数、验收编号与相对链接。只读。
set -eu
cd "$(dirname "$0")/.."
python3 - <<'PY'
import pathlib, re, sys
fail = []
def ok(msg): print('  ✓', msg)
def bad(msg): print('  ✗', msg); fail.append(msg)

version = re.search(r'versionName = "([^"]+)"', pathlib.Path('app/build.gradle.kts').read_text()).group(1)
code = re.search(r'versionCode = (\d+)', pathlib.Path('app/build.gradle.kts').read_text()).group(1)
print('1. 版本')
cl = pathlib.Path('CHANGELOG.md').read_text(encoding='utf-8')
(ok if f'## {version}' in cl else bad)(f'CHANGELOG.md 有 ## {version}')
(ok if pathlib.Path(f'docs/release-notes-{version}.md').exists() else bad)(f'docs/release-notes-{version}.md 存在')

print('2. 类数')
core = len(list(pathlib.Path('app/src/main/java/app/xuan/doubaoslide').glob('*.java')))
ui = len(list(pathlib.Path('app/src/main/java/app/xuan/doubaoslide/ui').glob('*.java')))
arch = pathlib.Path('docs/architecture.md').read_text(encoding='utf-8')
(ok if f'核心 {core} 个类' in arch else bad)(f'architecture.md 核心类数 = {core}')
(ok if f'设计层 {ui} 个类' in arch else bad)(f'architecture.md 设计层类数 = {ui}')

print('3. 单测数')
tests = {}
for f in pathlib.Path('app/src/test/java').rglob('*Test.java'):
    tests[f.stem] = len(re.findall(r'@Test', f.read_text(encoding='utf-8')))
total = sum(tests.values())
dev = pathlib.Path('docs/development.md').read_text(encoding='utf-8')
(ok if f'当前 {total} 项' in dev else bad)(f'development.md 总测试数 = {total}')
for name, n in sorted(tests.items()):
    (ok if f'`{name}` | {n} |' in dev or f'{name} {n}' in dev else bad)(f'development.md {name} = {n}')
(ok if str(total) in arch else bad)(f'architecture.md 提到总测试数 {total}')

print('4. 验收编号')
acc = pathlib.Path('docs/acceptance.md').read_text(encoding='utf-8')
nums = [int(x) for x in re.findall(r'^\| (\d+) \|', acc, re.M)]
seq = nums == list(range(1, len(nums) + 1))
(ok if seq else bad)(f'acceptance 编号 1–{nums[-1] if nums else 0} 连续')

print('5. 链接与旧路径')
docs = [pathlib.Path('README.md'), *pathlib.Path('docs').rglob('*.md')]
broken = 0
for f in docs:
    s = f.read_text(encoding='utf-8')
    for m in re.finditer(r'\[[^\]]*\]\(([^)\s]+)\)', s):
        target = m.group(1).split('#')[0]
        if not target or re.match(r'[a-z]+://', target) or target.startswith('mailto:') or target.startswith('../'):
            continue
        if target.startswith('images/') or target.startswith('assets/'):
            p = f.parent / target
        else:
            # 文档内部用唯一文件名互相引用
            cand = list(pathlib.Path('docs').rglob(target.split('/')[-1]))
            p = cand[0] if cand else f.parent / target
        if not p.exists():
            bad(f'{f}: 链接不存在 {target}'); broken += 1
(old := sum(1 for f in docs if re.search(r'`?doc/[0-9]{2}', f.read_text(encoding='utf-8'))))
(ok if broken == 0 else bad)('相对链接全部可达')
(ok if old == 0 else bad)('没有遗留 doc/NN 旧路径')

print()
if fail:
    print('结论：有不一致。'); sys.exit(1)
print('结论：文档与代码一致。')
PY
