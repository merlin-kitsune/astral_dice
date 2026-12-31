# -*- coding: utf-8 -*-
"""范围伤害回归检查。按三线实际命中入口验证递归保护、窗口配对和重复命中。"""

import os
import re
import sys
# --- stdout/stderr 编码自愈（统一口径：python 侧强制 UTF-8；勿删）---
# 背景：Windows 默认代码页 936 下 python 子进程的 sys.stdout.encoding 为 gbk，
# 本脚本打印的 ⇒/⚠/✅/↔ 等符号 GBK 不可表示 ⇒ 直接 UnicodeEncodeError
# 退出码 1（“门会红但红的原因是崩溃”）。此块使脚本不依赖调用者环境与宿主编码。
# ⚠ 块内引用 sys ⇒ 必须位于**所有 import 之后**；也**不得**加 except-pass（会静默失效）。
def _astral_heal_stdio() -> None:  # pragma: no cover - 环境适配
    for _stream_name in ("stdout", "stderr"):
        _stream = getattr(sys, _stream_name, None)
        _reconf = getattr(_stream, "reconfigure", None)
        if _reconf is None:
            continue
        try:
            _reconf(encoding="utf-8", errors="replace")
        except Exception as _exc:  # noqa: BLE001 - 明确告警，绝不静默
            sys.stderr.write(
                "[astral-gate] WARN: %s.reconfigure(utf-8) failed: %r\n"
                % (_stream_name, _exc)
            )


_astral_heal_stdio()

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LINES = ['neoforge-1.21.1', 'forge-1.20.1', 'neoforge-26.1.2']
REL = 'src/main/java/com/merlinkitsune/astral_dice'

# A3：开窗点期望表（每线）—— 改扩散逻辑必须同步改这里
EXPECTED_BEGIN = {
    'combat/DiceCombatEvents.java': 2,          # ① 额外加伤段 ② 大当家「战斗爽·溅射」
    'combat/LivingPageImpact.java': 1,          # 活体书页主命中（card_spell，会进法伤链）
    'combat/OrbitalBombardmentManager.java': 1,  # 轨道轰炸单次落地
    'combat/SherryThrowManager.java': 1,        # 怪力侦探投掷落地
    'combat/ShootingStarManager.java': 1,       # 流星筹码命中
    'combat/ElectricShockDamage.java': 1,
    'combat/SwordInStoneRainManager.java': 1,
    'combat/DamageCardFxScheduler.java': 2,     # ① FX 命中主目标 ② 定向爆破 6 格 AOE
    'item/card/HuoCardItem.java': 1,            # 符卡-祸 立即命中
}

# A4：允许出现 `cardSpell` 的扩散文件（白名单，逐个都要有理由；放宽处由 A6 的补偿断言兜住）
#   · LivingPageImpact —— 活体书页**主命中**（有意走法伤链），全程只有一条枚举 ⇒ 无需去重
# 定向爆破与符卡使用效果牌伤害，雷击通过独立的技能伤害路径处理。
A4_ALLOWED_FILES = {
    'combat/LivingPageImpact.java',
    'combat/DamageCardFxScheduler.java',
    'item/card/HuoCardItem.java',
}

# 去重的**生效形态**：if (!DiceCombatEvents.markCardSplashHit(<实参>)) continue;
DEDUPE_EFFECTIVE_RX = re.compile(
    r'if\s*\(\s*!\s*DiceCombatEvents\s*\.\s*markCardSplashHit\s*\([^)]*\)\s*\)\s*continue\s*;')
# 波及窗口块（beginAoe()…endAoe()）
A6_WINDOW_RX = re.compile(r'beginAoe\(\);(.*?)endAoe\(\);', re.S)


def dedupe_inside_enumeration_window(src):
    """去重调用必须落在「同时含多目标枚举（`for (`）」的波及窗口块内。

    ⚠️ 只判「文件内出现过该形态」是不够的（独立复核实测：把去重行搬出 `for (e : nearby)` 循环、
    作为活代码放到别的方法里，仍能骗过纯子串/全文正则检查）。
    """
    for m in A6_WINDOW_RX.finditer(src):
        body = m.group(1)
        if 'for (' in body and DEDUPE_EFFECTIVE_RX.search(body):
            return True
    return False


def read(p):
    with open(p, encoding='utf-8') as fh:
        return fh.read()


# ⚠️ 所有判据都在**剥离注释后**的源码上跑：否则「把真码改成失效形态、再在被删位置留一条注释保住原文本」
#    即可骗过子串/正则检查（独立复核实测的把戏）。本函数是**宽松**剥离（不解析字符串字面量），
#    对本文件要匹配的模式足够；它只会让判据更严，不会放过真缺口。
_COMMENT_RX = re.compile(r'/\*.*?\*/|//[^\n]*', re.S)


def code_only(src):
    return _COMMENT_RX.sub('', src)


def read_code(p):
    """读源码并剥离注释（判据统一入口）。"""
    return code_only(read(p))


def java_files(line):
    base = os.path.join(ROOT, line, REL)
    for dirpath, _d, files in os.walk(base):
        for fn in files:
            if fn.endswith('.java'):
                yield os.path.join(dirpath, fn)


def check_a1(verbose):
    fails = []
    for line in LINES:
        p = os.path.join(ROOT, line, REL, 'combat/DiceCombatEvents.java')
        src = read_code(p)
        m = re.search(r'public static void onLivingDamagePre\(.*?\n(.*?\n)    \}', src, re.S)
        body = re.sub(r'\s+', '', m.group(1)) if m else ''
        counter = 'isInCounterChain()||hit.isCounter())return;'
        aoe = ('if(isInternalAoe())return;', 'if(isInternalAoe()||' + counter)
        if counter not in body or not any(check in body for check in aoe):
            fails.append(f'A1 {line}: onLivingDamagePre 缺少反击或范围伤害重入保护')
        elif verbose:
            print(f'    ok A1 {line}: 窗口早退在位')
    return fails


def check_a2(verbose):
    fails = []
    for line in LINES:
        for p in java_files(line):
            src = read_code(p)
            if 'aoeProcessing' in src:
                fails.append(f'A2 {os.path.relpath(p, ROOT)}: 旧布尔字段 aoeProcessing 仍存在（应已改为 aoeDepth）')
        if verbose and not any(line in f for f in fails):
            print(f'    ok A2 {line}: 无 aoeProcessing 残留')
    return fails


def check_a3(verbose):
    fails = []
    for line in LINES:
        for rel, want in sorted(EXPECTED_BEGIN.items()):
            p = os.path.join(ROOT, line, REL, rel)
            if not os.path.isfile(p):
                fails.append(f'A3 {line}/{rel}: 文件不存在')
                continue
            src = read_code(p)
            n_begin = len(re.findall(r'beginAoe\(\);', src))
            n_end = len(re.findall(r'endAoe\(\);', src))
            if n_begin != want:
                fails.append(f'A3 {line}/{rel}: 开窗点 {n_begin} 处，期望 {want} 处'
                             f'（改扩散逻辑须同步本脚本的 EXPECTED_BEGIN）')
            if n_begin != n_end:
                fails.append(f'A3 {line}/{rel}: beginAoe={n_begin} 与 endAoe={n_end} 不配对')
            elif verbose:
                print(f'    ok A3 {line}/{rel}: 开窗 {n_begin} 处、配对')
    return fails


def check_a4(verbose):
    fails = []
    for line in LINES:
        for rel in sorted(EXPECTED_BEGIN):
            p = os.path.join(ROOT, line, REL, rel)
            if not os.path.isfile(p):
                continue
            src = read_code(p)

            # 正则必须容忍 ModDamageTypes 与 .skillDamage( 之间的换行和缩进。
            TYPE_RX = re.compile(r'ModDamageTypes\s*\.\s*(\w+)\s*\(')

            # A4a 文件级：扩散文件里出现的伤害类型必须是 null-directEntity 家族
            allowed_sources = ('skillDamage', 'extraDamage', 'unreducibleDamage')
            for t in sorted(set(TYPE_RX.findall(src))):
                if t == 'selfDamage' and rel == 'item/card/HuoCardItem.java':
                    continue
                if t in allowed_sources:
                    continue
                if t == 'cardSpell' and rel in A4_ALLOWED_FILES:
                    continue
                if t == 'diceDamage' and rel == 'combat/DiceCombatEvents.java':
                    continue  # 反击注入（走 counterDepth）；由 A4b 保证它不落在扩散块内
                fails.append(f'A4a {line}/{rel}: 扩散文件里出现 `ModDamageTypes.{t}(` —— '
                             f'它{"" if t != "cardSpell" else "（法伤白名单类型）"}会重入'
                             f'{"法伤链" if t == "cardSpell" else "骰战结算"} ⇒ 扩散伤害必须用 '
                             f'{"/".join(allowed_sources)}')

            # A4b 块级：beginAoe()…endAoe() 块内不得出现「以玩家为 directEntity」的类型
            for m in re.finditer(r'beginAoe\(\);(.*?)endAoe\(\);', src, re.S):
                block = m.group(1)
                for bad in ('diceDamage', 'cardCost', 'playerAttack'):
                    if re.search(r'(?:ModDamageTypes\s*\.\s*%s\s*\(|damageSources\(\)\s*\.\s*%s\s*\()'
                                 % (bad, bad), block):
                        fails.append(f'A4b {line}/{rel}: 扩散窗口内出现 `{bad}(` '
                                     f'（以玩家为 directEntity ⇒ 会重入骰战结算 = 递归入口）')

            # A4c 实参级：.hurt(<直接写 cardSpell>)
            for _m in re.finditer(r'\.hurt\(\s*(?:[\w.]+\.)?ModDamageTypes\s*\.\s*cardSpell\s*\(', src):
                if rel not in A4_ALLOWED_FILES:
                    fails.append(f'A4c {line}/{rel}: 波及伤害直接用 cardSpell 作 hurt 实参')

        if verbose and not any(line in f for f in fails):
            print(f'    ok A4 {line}: 扩散伤害源均为 null-directEntity 家族、未重入法伤链/骰战')
    return fails


def check_a5(verbose):
    """A5：beginAoe() 的下一行必须是 try {（窗口真正被 try/finally 包住）。"""
    fails = []
    for line in LINES:
        for rel in sorted(EXPECTED_BEGIN):
            p = os.path.join(ROOT, line, REL, rel)
            if not os.path.isfile(p):
                continue
            src = read_code(p)
            windows = re.findall(r'beginAoe\(\);(.*?)endAoe\(\);', src, re.S)
            for window in windows:
                if not re.fullmatch(r'\s*(?:boolean\s+accepted;\s*)?try\s*\{.*\}\s*finally\s*\{\s*(?:target\.invulnerableTime = savedInvulnerable;\s*)?(?:DiceCombatEvents\.)?', window, re.S):
                    fails.append(f'A5 {line}/{rel}: 开窗后必须立即进入 try 并在 finally 关闭')
    return fails


def check_a6(verbose):
    fails = []
    for line in LINES:
        def source(rel):
            return read_code(os.path.join(ROOT, line, REL, rel + '.java'))
        blast = source('combat/DamageCardFxScheduler')
        events = source('combat/DiceCombatEvents')
        if ('DiceCombatEvents.runAsCardSplashResolution(' not in blast
                or not dedupe_inside_enumeration_window(blast)
                or 'cardSplashResolved = previous;' not in events):
            fails.append(f'A6 {line}: 定向爆破缺少单次结算窗口或枚举去重')
        shock = source('combat/ElectricShockDamage')
        checks = ('!attemptedVictims.contains(entity) && targets.test(entity)',
                  'DiceCombatEvents.beginAoe();', 'DiceCombatEvents.endAoe();',
                  'attemptedVictims.add(victim);', 'if (landed)', 'onHit.run();')
        offsets = [shock.find(x) for x in checks]
        if min(offsets) < 0 or offsets != sorted(offsets):
            fails.append(f'A6 {line}: 雷击目标过滤、去重或实际命中回调有误')
        scheduler = source('event/RailgunStrikeScheduler')
        if 'gloveStrike ? new HashSet<>() : attemptedRailgunVictims' not in scheduler:
            fails.append(f'A6 {line}: 电击手套与电磁炮需使用独立命中集合')
        for chip, damage_type in [('ElectricGloveChipItem', 'skillDamage'), ('RailgunChipItem', 'railgunLightning')]:
            item = source('item/chip/' + chip)
            if ('ElectricShockDamage.strike(' not in item or 'attemptedVictims,' not in item
                    or f'ModDamageTypes.{damage_type}(' not in item):
                fails.append(f'A6 {line}: {chip} 未接入技能雷击结算')
    return fails


def check_a7(verbose):
    """A7：固定数值在出牌时锁定，标记等目标条件仍在命中时读取。"""
    fails = []
    for line in LINES:
        def compact(rel):
            return re.sub(r'\s+', '', read_code(os.path.join(ROOT, line, REL, rel + '.java')))

        fx = compact('combat/DamageCardFxScheduler')
        if (fx.count('SpellDamageRegistry.effectCardDamageBonus(') != 1
                or 'privatefinalintcastBonus;' not in fx
                or 'this.castBonus=SpellDamageRegistry.effectCardDamageBonus(caster,damageSource);' not in fx
                or 'applySpellDamageAmount(pending,base+pending.castBonus);' not in fx
                or 'intdamage=BLAST_DAMAGE+p.castBonus;' not in fx
                or 'applySpellDamageAmount(p,damage);' not in fx
                or 'e.hurt(source,(float)damage);' not in fx):
            fails.append(f'A7 {line}: 光束、板砖和爆破（含次目标）须各用一次出牌时的固定加成')
        page = compact('event/LivingPageFlightScheduler')
        impact = compact('combat/LivingPageImpact')
        if (page.count('SpellDamageRegistry.livingPageImpactDamage(') != 1
                or 'privatefinalintcastDamage;' not in page
                or 'this.castDamage=SpellDamageRegistry.livingPageImpactDamage(caster,damageSource);' not in page
                or 'LivingPageImpact.resolve(p.level,p.caster,p.target,p.damageSource,p.page,p.castDamage);' not in page
                or impact.count('SpellDamageRegistry.livingPageImpactDamage(') != 1  # immediate overload only
                or 'effectCardDamageBonus(' in impact
                or 'intdealt=Math.max(1,castDamage);' not in impact
                or 'intmarkBefore=MarkManager.getLevel(target);' not in impact):
            fails.append(f'A7 {line}: 活体书页须固定出牌伤害并在命中时读取标记')
        registry = compact('combat/SpellDamageRegistry')
        if ('source!=null&&source.is(ModDamageTypes.CARD_SPELL)?effectCardDamageBonus(attacker):0;' not in registry
                or 'livingPageBonusPages(attacker)+effectCardDamageBonus(attacker,source);' not in registry
                or 'SpellDamageRegistry.livingPageImpactDamage(caster,pageSource)' not in impact):
            fails.append(f'A7 {line}: 仅效果牌伤害源可计入忍者加成')
        tooltip = compact('event/ModTooltipHandler')
        expected = ('intbaseDamage=stack.is(ModItems.MONSTER_LASER_CARD.get())?DamageCardFxScheduler.LASER_DAMAGE'
                    ':stack.is(ModItems.MONSTER_BRICK_CARD.get())?DamageCardFxScheduler.BRICK_DAMAGE'
                    ':stack.is(ModItems.ORBITAL_STRIKE_CARD.get())?DamageCardFxScheduler.ORBITAL_DAMAGE'
                    ':DamageCardFxScheduler.BLAST_DAMAGE;')
        if expected not in tooltip or 'tt(tooltipKey,baseDamage+effectCardBonus)' not in tooltip:
            fails.append(f'A7 {line}: 牌面须与四种命中共用基础伤害常量')
    return fails


def main():
    verbose = '-v' in sys.argv
    fails = []
    print('== 溅射/扩散伤害不变量（A1 窗口早退 / A2 旧布尔退役 / A3 开窗配对 / A4 不重入法伤链 / A5 紧邻 try / A6 范围去重 / A7 出牌伤害）==')
    fails += check_a1(verbose)
    fails += check_a2(verbose)
    fails += check_a3(verbose)
    fails += check_a4(verbose)
    fails += check_a5(verbose)
    fails += check_a6(verbose)
    fails += check_a7(verbose)
    if fails:
        print()
        for f in fails:
            print('  [FAIL]', f)
        print(f'\nGATE: FAIL（{len(fails)} 项）')
        return 1
    print('\nGATE: PASS（三线 A1~A7 全部通过）')
    return 0


if __name__ == '__main__':
    sys.exit(main())
