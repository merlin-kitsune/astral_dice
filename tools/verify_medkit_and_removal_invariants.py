#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
verify_medkit_and_removal_invariants.py —— 治愈装备发放与结算的静态守门
===============================================================

M1（P0 三线）
  医疗箱由装备回调发放。真实死亡清零，重生只回填仍装备筹码的基础层数。登录和切换维度不得发放装备层数。
  周期结算先减半再补基础层数，深渊试剂的伤害吸收仅由该周期结算调用。

退出码
------
  0 = 全部通过；1 = 存在不满足的不变量；2 = 无法判定（文件缺失 / 方法未找到）

用法
----
  python tools/verify_medkit_and_removal_invariants.py [-v]
"""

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

LINES = ["neoforge-1.21.1", "forge-1.20.1", "neoforge-26.1.2"]

PKG = "com/merlinkitsune/astral_dice"

TRIGGER = "triggerMedkitOnEquip"
ABYSS_HEAL = "onPeriodicHealing"


def read(path):
    with open(path, "rb") as fh:
        return fh.read().decode("utf-8", "replace")


def method_body(src, name, first_type=None):
    """从方法声明开始配平花括号，找不到时返回 None。

    会跳过字符串 / 字符字面量与行/块注释中的花括号（本仓这些文件里没有，但保持稳健）。
    """
    # 找到方法签名（忽略 @SubscribeEvent 等注解）
    param = r"\s*" + re.escape(first_type) + r"\s+" if first_type else ""
    m = re.search(r"^\s*(?:(?:public|protected|private)\s+(?:static\s+)?|static\s+)\w+\s+"
                  + re.escape(name) + r"\s*\(" + param, src, re.MULTILINE)
    if not m:
        return None
    i = src.find("{", m.end())
    if i < 0:
        return None
    depth = 0
    j = i
    n = len(src)
    while j < n:
        c = src[j]
        if c == '"' or c == "'":
            q = c
            j += 1
            while j < n:
                if src[j] == "\\":
                    j += 2
                    continue
                if src[j] == q:
                    break
                j += 1
        elif c == "/" and j + 1 < n and src[j + 1] == "/":
            j = src.find("\n", j)
            if j < 0:
                break
            continue
        elif c == "/" and j + 1 < n and src[j + 1] == "*":
            j = src.find("*/", j)
            if j < 0:
                break
            j += 1
        elif c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                return src[i:j + 1]
        j += 1
    return None


def strip_comments(src):
    """去掉行注释与块注释（保留字符串/字符字面量）。

    防止把注释里的历史方法名误识别为调用。
    """
    out = []
    i = 0
    n = len(src)
    while i < n:
        c = src[i]
        if c == '"' or c == "'":
            q = c
            out.append(c)
            i += 1
            while i < n:
                if src[i] == "\\":
                    out.append(src[i:i + 2])
                    i += 2
                    continue
                out.append(src[i])
                if src[i] == q:
                    i += 1
                    break
                i += 1
            continue
        if c == "/" and i + 1 < n and src[i + 1] == "/":
            j = src.find("\n", i)
            if j < 0:
                break
            i = j
            continue
        if c == "/" and i + 1 < n and src[i + 1] == "*":
            j = src.find("*/", i)
            if j < 0:
                break
            i = j + 2
            continue
        out.append(c)
        i += 1
    return "".join(out)


def check_method(path, method, must_have=(), must_not_have=(), label="", first_type=None):
    """返回 (ok, message)。"""
    if not os.path.isfile(path):
        return None, "文件不存在: " + os.path.relpath(path, ROOT)
    src = strip_comments(read(path))
    body = method_body(src, method, first_type)
    if body is None:
        return None, "方法未找到: %s#%s" % (os.path.relpath(path, ROOT), method)
    code = strip_comments(body)
    rel = os.path.relpath(path, ROOT)
    for tok in must_have:
        if tok not in code:
            return False, "%s %s#%s 缺少必需调用/判据 `%s`" % (label, rel, method, tok)
    for tok in must_not_have:
        if tok in code:
            return False, "%s %s#%s 仍含已被移除的调用 `%s`" % (label, rel, method, tok)
    return True, ""


def file_excludes(path, token, message):
    if not os.path.isfile(path):
        return None, "文件不存在: " + os.path.relpath(path, ROOT)
    return token not in strip_comments(read(path)), message


def main():
    verbose = "-v" in sys.argv
    fails = []
    unresolved = []
    checks = 0

    def run(ok, msg):
        nonlocal checks
        checks += 1
        if ok is None:
            unresolved.append(msg)
            print("  ?? " + msg)
        elif ok:
            if verbose:
                print("  ok " + (msg or "pass"))
        else:
            fails.append(msg)
            print("  FAIL " + msg)

    print("[M1] 治愈装备发放、死亡和周期结算（P0 三线）")
    common = os.path.join(ROOT, "common", "src/main/java", PKG)
    constants = strip_comments(read(os.path.join(common, "component", "AstralGameplayConstants.java")))
    run(bool(re.search(r"\bMAX_HEALING\s*=\s*20\s*;", constants)), "治愈上限应为 20 层")
    run(bool(re.search(r"\bHEALING_HP_PER_POINT\s*=\s*2\s*;", constants)), "每层治愈应恢复 2 点生命")
    friendly = os.path.join(common, "item", "FriendlyHealing.java")
    badge = os.path.join(common, "item", "chip", "FriendshipBadgeChipItem.java")
    chip_dir = os.path.dirname(badge)
    rewards_path = os.path.join(chip_dir, "TransferRewards.java")
    rewards = strip_comments(method_body(read(rewards_path), "onTransfer") or "")
    for chip, key in (("FriendshipBadgeChipItem", "badge"), ("AtmChipItem", "atm")):
        call = "if (equipped." + key + ") " + chip + ".reward(sender, recipient)"
        run(rewards.count(call) == 1 and 0 <= rewards.find("sender.getUUID().equals(recipient.getUUID())")
            < rewards.find("return;") < rewards.find(call), chip + " 转账奖励排除自领，一次只结算一次")
    slots = strip_comments(read(rewards_path))
    run(slots.count('forEachCurioStack(sender, "chip"') == 1 and slots.count('hasDiceEquipped(sender)') == 1
        and slots.count("ChipResearch.permissions(sender)") == 1
        and slots.count("!ChipResearch.locked(permissions, stack.getItem())") == 2,
        "发币方只查一次骰子、权限和筹码栏")
    atm = os.path.join(chip_dir, "AtmChipItem.java")
    run(*check_method(atm, "reward", must_have=(
        'int light = com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("chip", "atm_chip", "starlight", TRANSFER_STARLIGHT)',
        'int coins = com.merlinkitsune.astral_dice.apiimpl.PackParameters.value("chip", "atm_chip", "coins", TRANSFER_COINS)',
        "grant(sender, light, coins);", "grant(recipient, light, coins);"),
                      must_not_have=("isSameTeam", "isEquipped", "else", "onTransfer("), label="ATM-transfer"))
    atm_code = strip_comments(read(atm))
    reward = method_body(atm_code, "reward") or ""
    run(re.search(r"\bvoid\s+grant\s*\(\s*Player\s+player\s*,\s*int\s+light\s*,\s*int\s+coins\s*\)\s*\{",
                  atm_code) is not None, "ATM-reward 参数按玩家、星光、星币绑定")
    run(len(re.findall(r"\bgrant\s*\(", reward)) == 2 and reward.count("PackParameters.value(") == 2
        and re.search(r"grant\(sender, light, coins\);\s*grant\(recipient, light, coins\);", reward) is not None,
        "ATM 两人各领一次，使用同一组星光和星币参数")
    run(*check_method(atm, "grant", must_have=(
        "if (light > 0) StarLightManager.add(player, light)",
        "if (coins > 0) ResourceConversion.giveItem(player, new ItemStack(ModItems.STAR_COIN.get(), coins))"),
                      must_not_have=("onTransfer(",), label="ATM-reward"))
    payout = method_body(atm_code, "grant") or ""
    run(payout.count("StarLightManager.add(") == 1 and payout.count("ResourceConversion.giveItem(") == 1
        and reward.count("StarLightManager.add(") == reward.count("ResourceConversion.giveItem(") == 0,
        "ATM-reward 每种奖励只发一次")
    run(*check_method(friendly, "giveLayers", first_type="Player", label="M1-layer-player",
                      must_have=("giveLayers((LivingEntity) giver, target, points);",),
                      must_not_have=("FriendshipBadgeChipItem.",)))
    run(*check_method(friendly, "giveLayers", first_type="LivingEntity",
                      must_have=("notifyGiver(giver, () -> FriendshipBadgeChipItem.onHealApplied(giver, target));",),
                      label="M1-layer-only"))
    run(*check_method(friendly, "notifyGiver", must_have=("badge.run()", "CardSettlement.after("),
                      label="M1-giver-passive"))
    for method, badge_flag in (("heal", "true"), ("healWithoutBadge", "false")):
        run(*check_method(friendly, method, first_type="Player", label="M1-player-" + method,
                          must_have=(f"return {method}((LivingEntity) giver, target, amount);",),
                          must_not_have=("applyHealing(", "FriendshipBadgeChipItem.")))
        run(*check_method(friendly, method, first_type="LivingEntity", label="M1-entity-" + method,
                          must_have=(f"return applyHealing(giver, target, amount, {badge_flag});",),
                          must_not_have=("FriendshipBadgeChipItem.",)))
    run(*check_method(friendly, "applyHealing",
                      must_have=("target.heal(amount)", "WitherChallenge.healed(giver, target, before)",
                                 "notifyBadge && accepted(", "FriendshipBadgeChipItem.onHealingEffect("),
                      label="M1-canceled-heal"))
    run(*check_method(friendly, "accepted", must_have=("amount > 0", "restored > 0 || before >= maximum"),
                      label="M1-full-or-restored"))
    run(*check_method(badge, "onHealingEffect", must_have=("EventEffects.isHealBlocked(",),
                      label="M1-healing-block"))
    run(*check_method(badge, "eligible", must_have=("!giver.getUUID().equals(target.getUUID())",
                                                  "FriendlyHealing.canReceive(target)", "isEquipped(giver)"),
                      must_not_have=("PartyRelations", "isSameTeam", "isFriendly", "isHostile"),
                      label="M1-other-target"))
    run("PartyRelations" not in read(badge) + slots + read(atm) and "LAST_HEAL" not in slots,
        "转账不另设队伍门槛，也不计入治疗间隔")
    run(*check_method(badge, "reward", must_have=("addPersonal(giver,", "addPersonal(target,"),
                      must_not_have=("giveLayers(", "onHealApplied("), label="M1-no-recursion"))
    run(*check_method(os.path.join(common, "entity", "AbstractLittleSlime.java"), "tick",
                      must_not_have=("giveLayers(", "onHealApplied(", "FriendlyHealing.heal("),
                      label="M1-slime-self-heal"))
    maid = os.path.join(common, "item", "MaidHealing.java")
    run(*check_method(maid, "resume",
                      must_have=("HealingManager.updateEffect(maid)", "schedule(level, maid)"),
                      label="M1-maid-reload"))
    run(*check_method(maid, "schedule",
                      must_have=("getHealingTimerEnd(current) != end", "getHealingPoints(current) / 2",
                                 "points * AstralGameplayConstants.HEALING_HP_PER_POINT"),
                      label="M1-maid-cycle"))
    for line in LINES:
        base = os.path.join(ROOT, line, "src/main/java", PKG)
        plh = os.path.join(base, "event", "PlayerLifecycleHandler.java")
        run(*file_excludes(plh, TRIGGER, line + " 生命周期不能发放医疗箱层数"))
        run(*check_method(plh, "onPlayerDeathClearEffects",
                          must_have=("HealingManager.clear(",), label="M1-death"))
        run(*check_method(plh, "onPlayerRespawn",
                          must_have=("!event.isEndConquered()", "HealingManager.replenishAfterDeath("),
                          label="M1-respawn"))
        for chip in ("MedkitEmergencyChipItem", "MedkitCompleteChipItem"):
            cp = os.path.join(base, "item", "chip", chip + ".java")
            run(*check_method(cp, "onEquip", must_have=(TRIGGER,), label="M1-equip"))
        healing = os.path.join(base, "item", "HealingManager.java")
        run(*check_method(healing, "triggerHealing",
                          must_have=("total * AstralGameplayConstants.HEALING_HP_PER_POINT",
                                     "player.getHealth() - before"), label="M1-hp-and-absorption"))
        run(*check_method(os.path.join(base, "event", "NewSignEvents.java"), "onMaidLoaded",
                          must_have=("instanceof LivingEntity", "MaidHealing.resume("), label="M1-companion-resume"))
        potion = os.path.join(base, "mixin", "HealOrHarmMobEffectMixin.java")
        run(*check_method(potion, "astralDice$popInstantHealSource",
                          must_have=("MobEffects.INSTANT_HEALTH" if line == "neoforge-26.1.2" else "MobEffects.HEAL",
                                     "!target.isInvertedHealAndHarm()", "FriendshipBadgeChipItem.onHealingEffect("),
                          label="M1-instant-heal"))
        lulu = os.path.join(base, "item", "sign", "LuluSignItem.java")
        hurt = strip_comments(method_body(read(lulu), "onHurt") or "")
        gate = "lastHurtTick >= 0 && nowTick - lastHurtTick < HURT_COOLDOWN_TICKS"
        attachments = read(os.path.join(base, "component", "ModAttachments.java"))
        run(re.search(r'"lulu_last_hurt_tick", [^\n]*?\(\) -> -1L', attachments) is not None
            and "HURT_COOLDOWN_TICKS = 300;" in read(lulu)
            and 0 <= hurt.find("getLuluLastHurtTick(player)") < hurt.find(gate)
            < hurt.find("return;") < hurt.find("setLuluLastHurtTick(player, nowTick)") < hurt.find("HealingManager.add(player, 1)"),
            line + " 史莱姆首次受击立即生效，随后间隔 300 tick")
        menu = os.path.join(base, "shop", "CardShopMenu.java")
        transfer = strip_comments(method_body(read(menu), "handleTransfer") or "")
        reward = "TransferRewards.onTransfer(owner, target, amount)"
        failed = re.search(r"if\s*\(!StarEngineEconomy\.transfer\([^;]+?\)\s*\{[^}]*return;\s*\}", transfer)
        run(failed is not None and transfer.count("TransferRewards.onTransfer(") == 1 and reward in transfer and transfer.index(reward) >= failed.end()
            and "AtmChipItem." not in transfer and "ATM_TRANSFER_" not in transfer,
            line + " 转账失败必须在发放转账奖励前返回，成功后只通知一次")
        hanna = strip_comments(read(os.path.join(base, "item", "sign", "HannaSignItem.java")))
        passing = method_body(hanna, "tickPassing", "LivingEntity") or ""
        run("tickPassing((LivingEntity) wearer);" in (method_body(hanna, "tickPassing", "Player") or ""),
            line + " 人偶师玩家入口委托给统一的路过结算")
        notify = re.search(r"if\s*\(wearer instanceof Player playerWearer\)\s*\{\s*"
                           r"TransferRewards\.onTransfer\(playerWearer, friend, transferred\);", passing)
        run(hanna.count("TransferRewards.onTransfer(") == 1 and notify is not None
            and 0 <= passing.find("int transferred = floating ? COIN_ON_PASS_FLOAT : COIN_ON_PASS")
            < passing.find("giveCoins(friend, transferred)") < passing.find("giveCoins(friend, COIN_ON_COMPLETE)")
            < passing.find("transferred += COIN_ON_COMPLETE") < passing.find("setHannaPassCooldownEnd(") < notify.start(),
            line + " 人偶师路过基础和额外发币合计只触发一次转账奖励，掷 6 自领不通知")
        run(*check_method(healing, "replenishAfterDeath",
                          must_have=("grantEquippedMedkits(player, false)", "grantAbyssReagentBase(player)"),
                          must_not_have=("clear(player)", "triggerHealing", ABYSS_HEAL),
                          label="M1-respawn-grants"))
        run(*check_method(healing, "revokeGrant",
                          must_not_have=("spend(", "onSpent("), label="M1-revoke-not-spend"))
        run(*check_method(healing, "spend",
                          must_have=("LuluPotential.onSpent(player, spent)",), label="M1-spend"))
        run(*check_method(healing, "onTimerEnded",
                          must_have=("before = getPoints(player)", "retained = before / 2",
                                     "retained + equippedBasePoints(player)", "LuluPotential.onSpent(player, before - retained)", ABYSS_HEAL),
                          label="M1-cycle"))
        combat = os.path.join(base, "combat", "DiceCombatEvents.java")
        run(*file_excludes(combat, "HealingManager.onBlessingTriggered(", line + " 骰神赐福不能触发治愈"))
        run(*file_excludes(combat, ABYSS_HEAL, line + " 战斗不能触发深渊试剂"))
        run(*check_method(healing, "updateEffect",
                          must_have=("forceAddEffect(", "EffectTimerGuard.forget("), label="M1-indicator"))
        abyss = os.path.join(base, "item", "chip", "AbyssReagentChipItem.java")
        run(*check_method(abyss, ABYSS_HEAL,
                          must_have=("effectiveHeal <= 0.0F", "PlayerEffectProtection.applyAbsorption("),
                          label="M1-absorption"))
        run(*check_method(healing, "equipTrigger", must_not_have=(ABYSS_HEAL,), label="M1-abyss"))

    print()
    if fails:
        print("GATE: FAIL  (%d 项不满足 / 共 %d 项)" % (len(fails), checks))
        for f in fails:
            print("  - " + f)
        return 1
    if unresolved:
        print("GATE: UNKNOWN  (%d 项无法判定 / 共 %d 项)" % (len(unresolved), checks))
        return 2
    print("GATE: PASS  (%d 项全部满足)" % checks)
    return 0


if __name__ == "__main__":
    sys.exit(main())
