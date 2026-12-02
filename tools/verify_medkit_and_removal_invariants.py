#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
verify_medkit_and_removal_invariants.py —— 治愈装备发放与效果移除的静态守门
===============================================================

M1（五线）
  医疗箱由装备回调发放。真实死亡清零，重生只回填仍装备筹码的基础层数。登录和切换维度不得发放装备层数。
  周期结算先减半再补基础层数，深渊试剂的伤害吸收仅由该周期结算调用。

M2（Q3 · 效果移除拦截在「目标已无该效果」时放行，fabric）
  M2-a `ModEffectEvents#onModEffectRemovalPrevented` **必须**含 `hasEffect` 早退判据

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

LINES = ["neoforge-1.21.1", "forge-1.20.1", "neoforge-26.1.2", "fabric-1.20.1", "fabric-1.21.1"]

PKG = "com/merlinkitsune/astral_dice"

TRIGGER = "triggerMedkitOnEquip"
ABYSS_HEAL = "onPeriodicHealing"


def read(path):
    with open(path, "rb") as fh:
        return fh.read().decode("utf-8", "replace")


def method_body(src, name):
    """从方法声明开始配平花括号，找不到时返回 None。

    会跳过字符串 / 字符字面量与行/块注释中的花括号（本仓这些文件里没有，但保持稳健）。
    """
    # 找到方法签名（忽略 @SubscribeEvent 等注解）
    m = re.search(r"^\s*(?:public|protected|private)\s+(?:static\s+)?\w+\s+"
                  + re.escape(name) + r"\s*\(", src, re.MULTILINE)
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


def check_method(path, method, must_have=(), must_not_have=(), label=""):
    """返回 (ok, message)。"""
    if not os.path.isfile(path):
        return None, "文件不存在: " + os.path.relpath(path, ROOT)
    src = read(path)
    body = method_body(src, method)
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

    print("[M1] 治愈装备发放、死亡和周期结算（五线）")
    for line in LINES:
        base = os.path.join(ROOT, line, "src/main/java", PKG)
        plh = os.path.join(base, "event", "PlayerLifecycleHandler.java")
        run(TRIGGER not in strip_comments(read(plh)), line + " 生命周期不能发放医疗箱层数")
        run(*check_method(plh, "onPlayerDeathClearEffects",
                          must_have=("HealingManager.clear(",), label="M1-death"))
        run(*check_method(plh, "onPlayerRespawn",
                          must_have=("!event.isEndConquered()", "HealingManager.replenishAfterDeath("),
                          label="M1-respawn"))
        for chip in ("MedkitEmergencyChipItem", "MedkitCompleteChipItem"):
            cp = os.path.join(base, "item", "chip", chip + ".java")
            run(*check_method(cp, "onEquip", must_have=(TRIGGER,), label="M1-equip"))
        healing = os.path.join(base, "item", "HealingManager.java")
        run(*check_method(healing, "replenishAfterDeath",
                          must_have=("grantEquippedMedkits(player, false)", "grantAbyssReagentBase(player)"),
                          must_not_have=("clear(player)", "triggerHealing", ABYSS_HEAL),
                          label="M1-respawn-grants"))
        run(*check_method(healing, "onTimerEnded",
                          must_have=("getPoints(player) / 2 + equippedBasePoints(player)", ABYSS_HEAL),
                          label="M1-cycle"))
        combat = os.path.join(base, "combat", "DiceCombatEvents.java")
        if not os.path.isfile(combat):
            run(None, "文件不存在: " + os.path.relpath(combat, ROOT))
        else:
            combat_code = strip_comments(read(combat))
            run("HealingManager.onBlessingTriggered(" not in combat_code and ABYSS_HEAL not in combat_code,
                line + " 战斗或骰神赐福不得调用治愈周期结算")
        run(*check_method(healing, "updateEffect",
                          must_have=("forceAddEffect(", "EffectTimerGuard.forget("), label="M1-indicator"))
        abyss = os.path.join(base, "item", "chip", "AbyssReagentChipItem.java")
        run(*check_method(abyss, ABYSS_HEAL,
                          must_have=("effectiveHeal <= 0.0F", "PlayerEffectProtection.applyAbsorption("),
                          label="M1-absorption"))
        run(*check_method(healing, "equipTrigger", must_not_have=(ABYSS_HEAL,), label="M1-abyss"))

    # ── M2：Q3 效果移除拦截的「无此效果 ⇒ 放行」判据（fabric）─────────────
    print("[M2] Q3 效果移除拦截判据（fabric）")
    fab = os.path.join(ROOT, "fabric-1.20.1", "src/main/java", PKG)
    run(*check_method(os.path.join(fab, "event", "ModEffectEvents.java"),
                      "onModEffectRemovalPrevented",
                      must_have=("hasEffect(",),
                      label="M2-a"))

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
