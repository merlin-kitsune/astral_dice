#!/usr/bin/env python3
"""Forge 1.20.1 and NeoForge 1.21.1 check: a mob without ATTACK_DAMAGE must not crash the server.

Incident (2026-10-29, player-reported, whole server went down):

    java.lang.IllegalArgumentException: Can't find attribute minecraft:attack_damage
      at AttributeSupplier.getAttributeInstance / LivingEntity.getAttributeValue
      at DiceCombatEvents.enchantedMobAttack(DiceCombatEvents.java:1225)
      at DiceCombatEvents.resolveMobMeleeAttack(...)
      at DiceCombatEvents.onLivingDamagePre(...)
      at ServerPlayer.hurt <- twilightforest HydraHeadContainer.executeAttacks(:690)

Twilight's Hydra has no `attack_damage` attribute at all (its damage is a
scripted fixed value handed straight to `player.hurt(...)`), so any attribute-less
mob meleeing a dice-carrying player crashed the server.  `AttributeSupplier`
:18-25 throws `IllegalArgumentException("Can't find attribute " + key)` from
`getAttributeInstance`, and 1.20.1 and 1.21.1 share that code.

Required shape on BOTH lines (`neoforge-1.21.1` and `forge-1.20.1`)
=================================================================
C1 (never crash)      read the attribute through `getAttribute(...)` (nullable)
                      and never reach `getAttributeValue(...)` for a mob.
C2 (keep the mechanism) `resolveMobMeleeAttack` detects "attrless" and uses this
                      hit's vanilla damage as the attack-power proxy; the
                      damage then receives armor defense, resistance/protection
                      and absorption once each.

Why the two lines are not mirror images
======================================
Each line hooks a different point of the vanilla pipeline, so "this hit's
vanilla damage" is a different quantity on each side (verified from the shipped
`*-sources.jar` artifacts, not from memory):

* neoforge-1.21.1 -- `LivingEntity#hurt` builds
  `new DamageContainer(source, amount)` from the **raw `hurt()` argument**
  (:1152); armor (:1787) and resistance+protection (:1788) only rewrite
  `newDamage`; `LivingDamageEvent.Pre` is dispatched afterwards (:1789).
  => The ARMOR reduction callback captures the current damage after the incoming
  event, shield and cooldown. This is an attack-side value, so resistance and
  protection still apply in the settlement.
* forge-1.20.1 -- `ForgeHooks#onLivingDamage` is called from `actuallyHurt`
  :1680, i.e. AFTER armor (:1667) -> resistance+protection (:1668) ->
  absorption (:1669-1670), and the class comment says "armor, potion and
  absorption modifiers have already been applied ... this is FINAL value".
  => `event.getAmount()` there is POST-mitigation. The actuallyHurt mixin captures
  the pre-armor amount and absorption in a snapshot for that invocation. The mob branch
  reads that snapshot so the Forge path can apply defense and mitigation once.
* Both paths select their pre-mitigation proxy before the guarded attribute read.
  A mob's attack attribute and weapon enchantment are used only for an opposed
  hit with an existing attack attribute instance.

Assertions (semantic / regex anchored -- never hard line numbers)
==============================================================
 01 neo    no unguarded `mob.getAttributeValue(Attributes.ATTACK_DAMAGE)` in the file
 02 forge  same
 03 neo    the resolver reads the instance only in the non-attrless dice battle branch
 04 forge  same
 05 neo    `resolveMobMeleeAttack` has an `attrless` branch fed by the PRE-mitigation
           damage recorded in the ARMOR reduction callback
 06 forge  ... fed by the PRE-mitigation damage from the actuallyHurt snapshot
 07 neo    pairing: pre-mitigation proxy => `magicAbsorbFactor` stays UNCONDITIONAL
 08 forge  same, with a check that the snapshot records the pre-mitigation amount
 09 neo    `magicAbsorbFactor` still present in the mob melee path
 10 forge  same (deleting it would silently disable mitigation for every mob)
 11 both   worktree EOL: zero CR bytes (this repo's index and worktree are both
           LF, so a CRLF worktree file -- or any stray CR -- is EOL drift and
           FAILS the gate; it is not a warning)

Exit code 0 when every assertion holds, 1 otherwise.

Usage:
    python scripts/verify/verify_dice_combat_attrless_guard.py [--root <repo-root>]

`--root` runs the same assertions against another tree, e.g. a
`git show HEAD:<file>` snapshot, so the gate can be proven to FAIL on the old
code without touching the working tree.

Standard library only. Comments are stripped before matching, so prose can never
satisfy an assertion.
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]

REL_NEO = "neoforge-1.21.1/src/main/java/com/merlinkitsune/astral_dice/combat/DiceCombatEvents.java"
REL_FORGE = "forge-1.20.1/src/main/java/com/merlinkitsune/astral_dice/combat/DiceCombatEvents.java"

# --- anchors -----------------------------------------------------------------
ATTR = "Attributes.ATTACK_DAMAGE"
# The crashing form: an unguarded read that goes through AttributeSupplier.
CRASH_READ = "mob.getAttributeValue(" + ATTR + ")"
# The safe form: fetch the instance (nullable) instead.
SAFE_READ = "mob.getAttribute(" + ATTR + ")"
MAGIC_FACTOR = "magicAbsorbFactor"

FN_RESOLVE = "private static void resolveMobMeleeAttack("

# The captured damage is used until a guarded dice battle replaces it.
NEO_PROXY_RE = re.compile(r"\bdouble\s+attackPoints\s*=\s*preArmorDamage\s*;")
FORGE_PROXY_RE = re.compile(r"\bdouble\s+attackPoints\s*=\s*meleeSnapshot\.rawDamage\(\)\s*;")
# Instance assignment: `AttributeInstance x = mob.getAttribute(Attributes.ATTACK_DAMAGE);`
INST_RE = re.compile(
    r"(\w+)\s*=\s*mob\.getAttribute\(\s*Attributes\.ATTACK_DAMAGE\s*\)"
)
# Null-derived flag: `boolean attrless = <inst> == null;`
FLAG_RE_TMPL = r"boolean\s+(\w+)\s*=\s*{inst}\s*==\s*null"
# Factor skipped when attrless: `if (!attrless) { ... magicAbsorbFactor`
SKIP_GUARD_RE = re.compile(r"if\s*\(\s*!\s*attrless\s*\)\s*\{[^{}]*?" + MAGIC_FACTOR, re.S)


def strip_comments(text: str) -> str:
    """Blank out // and /* */ comments, preserving offsets and newlines.

    String literals are kept verbatim (machine rows such as `AP_CURSE_APPLY`
    live inside one).
    """
    out: list[str] = []
    i = 0
    n = len(text)
    in_line = False
    in_block = False
    in_str = False
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if in_line:
            if c == "\n":
                in_line = False
                out.append(c)
            else:
                out.append(" ")
            i += 1
            continue
        if in_block:
            if c == "*" and nxt == "/":
                out.append("  ")
                i += 2
                in_block = False
                continue
            out.append("\n" if c == "\n" else " ")
            i += 1
            continue
        if in_str:
            out.append(c)
            if c == "\\" and nxt:
                out.append(nxt)
                i += 2
                continue
            if c == '"':
                in_str = False
            i += 1
            continue
        if c == "/" and nxt == "/":
            in_line = True
            out.append(" ")
            i += 1
            continue
        if c == "/" and nxt == "*":
            in_block = True
            out.append(" ")
            i += 1
            continue
        if c == '"':
            in_str = True
        out.append(c)
        i += 1
    return "".join(out)


def hits(lines: list[str], needle: str) -> list[int]:
    """1-based line numbers where needle appears."""
    return [i for i, line in enumerate(lines, start=1) if needle in line]


def method_span(lines: list[str], signature: str) -> tuple[int, int] | None:
    """(first line, last line) of the method whose declaration contains signature.

    Brace matched, so the span covers the whole body no matter how the
    declaration is wrapped.
    """
    start = None
    for i, line in enumerate(lines, start=1):
        if signature in line:
            start = i
            break
    if start is None:
        return None
    depth = 0
    opened = False
    for i in range(start, len(lines) + 1):
        for ch in lines[i - 1]:
            if ch == "{":
                depth += 1
                opened = True
            elif ch == "}":
                depth -= 1
                if opened and depth == 0:
                    return start, i
    return None


class Line:
    """One loader line: path, raw text, comment-stripped code text."""

    def __init__(self, tag: str, path: Path):
        self.tag = tag
        self.path = path
        self.exists = path.is_file()
        if not self.exists:
            self.raw = ""
            self.code = ""
            self.lines: list[str] = []
            self.cr = 0
            self.bytes_len = 0
            return
        raw_bytes = path.read_bytes()
        self.bytes_len = len(raw_bytes)
        self.cr = raw_bytes.count(b"\r")
        self.raw = raw_bytes.decode("utf-8")
        self.code = strip_comments(self.raw)
        self.lines = self.code.splitlines()

    def span(self, signature: str) -> tuple[int, int] | None:
        return method_span(self.lines, signature) if self.exists else None

    def body(self, signature: str) -> str:
        span = self.span(signature)
        if span is None:
            return ""
        return "\n".join(self.lines[span[0] - 1 : span[1]])

    def lines_in(self, span: tuple[int, int] | None, needle: str) -> list[int]:
        if span is None:
            return []
        return [i for i in range(span[0], span[1] + 1) if needle in self.lines[i - 1]]

    def first_line_in(self, span: tuple[int, int] | None, needle: str) -> int | None:
        found = self.lines_in(span, needle)
        return found[0] if found else None

    def line_of(self, span: tuple[int, int] | None, regex: re.Pattern[str]) -> int | None:
        """First line inside span matching a multi-line regex (matched on the body)."""
        if span is None:
            return None
        body = "\n".join(self.lines[span[0] - 1 : span[1]])
        m = regex.search(body)
        if not m:
            return None
        return span[0] + body[: m.start()].count("\n")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Dual-line attrless (no ATTACK_DAMAGE) mob-melee guard assertions"
    )
    parser.add_argument(
        "--root",
        default=str(REPO_ROOT),
        help="repo root to inspect (default: two levels above this script)",
    )
    args = parser.parse_args(argv)
    root = Path(args.root)

    neo = Line("neo", root / REL_NEO)
    forge = Line("forge", root / REL_FORGE)

    for line in (neo, forge):
        if line.exists:
            print(f"[target] {line.tag}: {line.path}  ({line.bytes_len} bytes)")
            print(
                f"[info]   {line.tag}: CR bytes = {line.cr} "
                f"(LF-only baseline -- asserted hard as the EOL gate below; a CRLF "
                f"worktree file is EOL drift, never a warning)"
            )
        else:
            print(f"[target] {line.tag}: {line.path}  [FILE NOT FOUND]")
    print()

    results: list[tuple[str, bool, str]] = []

    def add(name: str, ok: bool, detail: str) -> None:
        results.append((name, ok, detail))

    # ---- C1: no read that can reach AttributeSupplier#getAttributeInstance ---
    for line in (neo, forge):
        if not line.exists:
            add(f"{line.tag}: no unguarded `{CRASH_READ}`", False, f"{line.path}: file not found")
            continue
        crash_hits = hits(line.lines, CRASH_READ)
        safe_hits = hits(line.lines, SAFE_READ)
        ok = not crash_hits and bool(safe_hits)
        if crash_hits:
            detail = (
                f"{line.path}:{crash_hits} still reads through getAttributeValue "
                f"(crash path); safe `{SAFE_READ}` @ {safe_hits or 'MISSING'}"
            )
        elif not safe_hits:
            detail = f"{line.path}: `{SAFE_READ}` MISSING (attribute is never read? investigate)"
        else:
            detail = (
                f"{line.path}: no `{CRASH_READ}`; null-checked `{SAFE_READ}` @ {safe_hits}"
            )
        add(f"{line.tag}: no unguarded `{CRASH_READ}`", ok, detail)

    # Both loaders resolve the attack attribute inside the same non-null branch.
    for line in (neo, forge):
        name = f"{line.tag}: resolveMobMeleeAttack null-guards the inline attribute read"
        body = line.body(FN_RESOLVE)
        instance = INST_RE.search(body)
        if instance is None:
            add(name, False, f"{line.path}: nullable attack attribute lookup missing")
            continue
        inst = instance.group(1)
        flag = re.search(FLAG_RE_TMPL.format(inst=re.escape(inst)), body)
        if flag is None:
            add(name, False, f"{line.path}: null check for {inst} missing")
            continue
        block = re.search(r"if\s*\(\s*opposed\s*&&\s*!\s*" + re.escape(flag.group(1))
                          + r"\s*\)\s*\{([^{}]*)\}", body)
        read = f"DiceCombatModifiers.diceAttackAttribute(mob, {inst}, hit.weapon())"
        ok = block is not None and block.group(1).count(read) == body.count(read) == 1
        add(name, ok, f"{line.path}: {read} is only reached for dice battles with an attack attribute")

    # ---- C2: attrless branch fed by this hit's vanilla damage ---------------
    def proxy_assert(line: Line, regex: re.Pattern[str], accessor: str, wording: str) -> None:
        span = line.span(FN_RESOLVE)
        name = f"{line.tag}: attrless branch uses this hit's {wording} damage as proxy"
        if not line.exists:
            add(name, False, f"{line.path}: file not found")
            return
        if span is None:
            add(name, False, f"{line.path}: `{FN_RESOLVE}` not found")
            return
        body = line.body(FN_RESOLVE)
        flag_line = line.first_line_in(span, "boolean attrless")
        accessor_line = line.first_line_in(span, accessor)
        proxy_line = line.line_of(span, regex)
        ok = flag_line is not None and accessor_line is not None and proxy_line is not None
        add(
            name,
            ok,
            f"{line.path}: `boolean attrless` @ {'L' + str(flag_line) if flag_line else 'MISSING'}; "
            f"`{accessor}` @ {'L' + str(accessor_line) if accessor_line else 'MISSING'}; "
            f"attack proxy from `{accessor}` @ {'L' + str(proxy_line) if proxy_line else 'MISSING'}"
            + ("" if MAGIC_FACTOR in body else f"; WARNING `{MAGIC_FACTOR}` absent from this body"),
        )

    proxy_assert(neo, NEO_PROXY_RE, "preArmorDamage", "PRE-mitigation")
    proxy_assert(forge, FORGE_PROXY_RE, "meleeSnapshot.rawDamage()", "PRE-mitigation")

    neo_recorder = neo.body("public static void onIncomingCreatureMeleeDamage(")
    neo_consumer = neo.body("public static void onLivingDamagePre(")
    add(
        "neo: capture incoming-adjusted damage before armor and consume it by damage container",
        "event.addReductionModifier(DamageContainer.Reduction.ARMOR" in neo_recorder
        and "((DamageRuleRegistry.HitStorage) hit).astralDice$getDamageHit()" in neo_recorder
        and "capturePreArmorDamage(hit.getNewDamage())" in neo_recorder
        and "var storage = (DamageRuleRegistry.HitStorage) event.getContainer();" in neo_consumer
        and "var hit = storage.astralDice$getDamageHit();" in neo_consumer
        and "hit.preArmorDamage()" in neo_consumer,
        str(neo.path),
    )

    snapshot = Line("forge-hit", forge.path.with_name("ForgeMeleeSettlement.java"))
    mixins = forge.path.parent.parent / "mixin/bridge"
    capture = Line("forge-snapshot-mixin", mixins / "MeleeDamageSnapshotMixin.java")
    invocation = Line("forge-invocation-mixin", mixins / "MeleeDamageInvocationMixin.java")
    scope = snapshot.body("public static void duringHit(")
    hurt_scope = Line("forge-hurt-scope", forge.path.with_name("ForgeDamageScopePlugin.java"))
    hurt = hurt_scope.body("private static void scopeHurt(")
    add(
        "forge: each hurt invocation owns its snapshot and restores the previous frame in finally",
        "ForgeMeleeSettlement.duringHit(target, source, amount," in invocation.body(
            "private void astralDice$scopeMeleeSnapshot("
        )
        and capture.exists and "ForgeHooks;onLivingHurt(" in capture.path.read_text(encoding="utf-8")
        and "new Snapshot(target.getAbsorptionAmount(), shield, hit.rawDamage)" in snapshot.body(
            "public static void captureAbsorption("
        )
        and "hit.target == target && hit.source == source" in snapshot.body("private static Hit currentHit(")
        and "finally" in scope and "hit.applyingDamage = false" in scope
        and "return previous" in snapshot.body("public static Hit enter(")
        and "CURRENT.set(previous)" in snapshot.body("public static void exit(")
        and 'SETTLEMENT, "enter"' in hurt
        and "method.instructions.insertBefore(instruction, restore(previous))" in hurt
        and "new TryCatchBlockNode(start, end, handler, null)" in hurt
        and "method.instructions.add(restore(previous))" in hurt
        and 'SETTLEMENT, "exit"' in hurt_scope.body("private static InsnList restore(")
        and "ForgeMeleeSettlement.snapshotFor(target, source)" in forge.body("public static void onLivingDamagePre("),
        f"{snapshot.path} via {invocation.path}",
    )

    for line in (neo, forge):
        body = line.body(FN_RESOLVE)
        add(
            f"{line.tag}: magicAbsorbFactor applied exactly once to the pre-mitigation attack",
            body.count(MAGIC_FACTOR) == 1 and not SKIP_GUARD_RE.search(body),
            f"{line.path}:{line.lines_in(line.span(FN_RESOLVE), MAGIC_FACTOR) or 'MISSING'}",
        )

    # ---- EOL gate (assertion 11): repo baseline is LF, so no CR at all ------
    for line in (neo, forge):
        add(
            f"{line.tag}: worktree file is LF-only (zero CR bytes) [EOL gate]",
            line.exists and line.cr == 0,
            f"{line.path}: CR bytes = {line.cr} (expected 0; a CRLF worktree file or "
            f"a stray CR is EOL drift)",
        )

    all_ok = all(ok for _, ok, _ in results)
    for name, ok, detail in results:
        print(f"[{'OK' if ok else 'FAIL'}] {name}")
        print(f"       {detail}")
    print()
    if not all_ok:
        print("[FAIL] missing invariants:")
        for name, ok, _ in results:
            if not ok:
                print(f"       - {name}")
        print()
    print("RESULT: " + ("PASS" if all_ok else "FAIL"))
    return 0 if all_ok else 1


if __name__ == "__main__":
    sys.exit(main())
