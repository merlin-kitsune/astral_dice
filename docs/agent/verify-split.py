#!/usr/bin/env python3
"""检查现行规则的红线副本、宿主分派、根文档索引及体量。--strict 将失效链接视为错误。"""
import glob, os, re, sys

W = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
FULL = os.path.join(W, 'docs/agent/AGENTS-full.md')
AG = os.path.join(W, 'AGENTS.md')
DSH = os.path.join(W, 'docs/agent/AGENTS-dsh.md')
STRICT = '--strict' in sys.argv[1:]

def norm(p):
    return open(p, 'rb').read().decode('utf-8').replace('\r\n', '\n')

ok = True
warns = 0
def check(name, cond, extra=''):
    global ok
    print(('  [OK]  ' if cond else '  [FAIL]') + f' {name}' + (f'  {extra}' if extra else ''))
    ok = ok and bool(cond)

def warn(name, extra=''):
    global warns
    warns += 1
    print('  [WARN]' + f' {name}' + (f'  {extra}' if extra else ''))

print('== 1. 领域规则与生效红线 ==')
for title in ('发布流程硬规则', '测试环境与并发硬规则', '版本号递增约定', '自动化测试流程', '多宿主接手与本地交付规则'):
    check(f'领域规范保留 {title}', f'## {title}' in norm(FULL))
check('精简版 AGENTS-full.md 非空且含核心章节（≥ 1500 行）', norm(FULL).count('\n') >= 1500, f'lines={norm(FULL).count(chr(10))}')

_dsh = norm(DSH)
_dl = _dsh.split('\n')
_exp = '\n'.join(norm(FULL).split('\n')[1:71]).strip('\n')
_s = next((i + 1 for i, l in enumerate(_dl) if l.startswith('## 📍 生效红线区')), None)
_e = next((i for i, l in enumerate(_dl) if l.startswith('<!-- END 生效红线区')), None)
_act = '\n'.join(_dl[_s:_e]).strip('\n') if (_s is not None and _e is not None and _e > _s) else None
check('AGENTS-dsh.md 生效红线区块与 AGENTS-full.md L2–L71 逐字一致', _act == _exp,
      f'红线区 {len(_act):,} 字符' if _act is not None else '红线区标记缺失（## 📍 生效红线区 / <!-- END 生效红线区）')

print('== 2. AGENTS.md 结构完整（宿主分派 / 共同红线 / 按需索引）==')
ag = norm(AG)
hosts = re.findall(r'^\|\s*\*\*(.+?)\*\*\s*\|', ag, re.M)
want_hosts = ['Kimi Code', 'DSH', 'Codex', 'Gemini', '其他宿主']
missing_hosts = [h for h in want_hosts if h not in hosts]
check('宿主分派表含 5 个宿主（' + ' / '.join(want_hosts) + '）',
      not missing_hosts, f'hosts={hosts}' + (f' / 缺={missing_hosts}' if missing_hosts else ''))

bolds = re.findall(r'^(\d+)\.\s+\*\*(.+?)\*\*', ag, re.M)
nums = [int(n) for n, _ in bolds]
want_red = ['默认不启动实机', '默认不部署', '默认不 push / 打 tag / 发布', '保护素材与他人改动', '互斥锁', '不代改他人职责',
            '没有详细测试就没有发布版本', '早提交、勤提交',
            '单写者 + 实机互斥', '开发分支版本递增', '主线与开发线独立更新']
hit = [w for w in want_red if any(w in t for _, t in bolds)]
miss_red = [w for w in want_red if w not in hit]
check('共同安全红线 1–11 条齐全且编号连续', nums == list(range(1, len(want_red) + 1)) and not miss_red,
      f'编号={nums} / 命中 {len(hit)}/{len(want_red)} 条关键词' + (f' / 缺={miss_red}' if miss_red else ''))

HEAD_IDX = '## 三、按需文档索引'
idx_rows = 0
if HEAD_IDX in ag:
    tail = ag.split(HEAD_IDX, 1)[1].split('\n## ', 1)[0]
    idx_rows = sum(1 for l in tail.split('\n') if l.startswith('|') and 'docs/' in l)
check('「按需文档索引」节存在且 ≥ 6 行有效引用', idx_rows >= 6, f'rows={idx_rows}')

print('== 3. 规则库引用有效 ==')
refs = sorted(set(re.findall(r'`(docs/[^`\s]+\.md)`', ag)))
dead = [p for p in refs if '*' not in p and not os.path.exists(os.path.join(W, p))]
empty_globs = [p for p in refs if '*' in p and not glob.glob(os.path.join(W, p))]
bad = dead + empty_globs
if bad:
    msg = f'{len(bad)} 个引用指向不存在的文件：' + ' / '.join(bad)
    if STRICT:
        check(f'{len(refs)} 条 docs 引用全部存在', False, msg)
    else:
        warn(f'{len(refs)} 条 docs 引用全部存在（默认不致命；--strict 才 FAIL）', msg)
else:
    check(f'{len(refs)} 条 docs 引用全部存在', True)

print('== 4. 体量与驻留规则 ==')
check('AGENTS.md 未超 32K 字符', len(ag) < 32000, f'{len(ag):,} 字符')
dsh = norm(DSH)
check('AGENTS-dsh.md 保留用户裁决段〈会话启动第一步：加载 using-superpowers〉',
      '会话启动第一步' in dsh and 'using-superpowers' in dsh,
      f'AGENTS-dsh.md {len(dsh):,} 字符')

print()
print('结果：' + (('全部通过' + (f'（{warns} 个警告）' if warns else '')) if ok else '有失败项'))
sys.exit(0 if ok else 1)
