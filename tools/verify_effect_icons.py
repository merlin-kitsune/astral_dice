#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""校验三线可见状态的图标。仅隐藏且通过源码检查的效果允许不提供 PNG。"""

from __future__ import annotations

import os
import re
import struct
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
EFFECT_TEXTURE_DIR = "src/main/resources/assets/astral_dice/textures/mob_effect"

def hidden_effects(line: str) -> set[str]:
    """Only exempt effects whose application sites explicitly suppress the icon."""
    from pathlib import Path
    sources = []
    for module in (line, "common"):
        for path in (Path(ROOT) / module / "src/main/java").rglob("*.java"):
            text = path.read_text(encoding="utf-8-sig")
            if "ModEffects." in text or "OLD_FISHING" in text:
                sources.append(re.sub(r"//[^\n]*|/\*.*?\*/", "", text, flags=re.S))
    java = "\n".join(sources)
    hidden = set()
    for eid in ("fen_swiftness", "jill_swiftness", "inkshadow_placing"):
        # All current hidden effects have a simple duration and zero amplifier.
        # Reject new/aliased uses for manual review instead of crossing a closing parenthesis.
        ref = r"\bModEffects\." + eid.upper() + r"\b(?:\.get\(\))?"
        ctor = (r"new\s+MobEffectInstance\s*\(\s*" + ref
                + r"\s*,\s*[\w.]+\s*,\s*0\s*,\s*false\s*,\s*false\s*,\s*false\s*\)")
        other, count = re.subn(ctor, "", java)
        other = re.sub(r"(?:hasEffect\(|(?:ModEffectRemoval.remove|PlayerEffectProtection.removeNow)\(\w+,\s*)"
                       + ref + r"\)", "", other)
        other = other.replace("}, ModEffects.FEN_SWIFTNESS, ModEffects.JILL_SWIFTNESS, ModEffects.INKSHADOW_PLACING);", "")
        if count and not re.search(ref, other):
            hidden.add(eid)
    # Obsolete fishing marker is registered solely for cleanup on existing saves.
    if "AiEffect.OLD_FISHING.clear(" in java and java.count("ModEffects.DEEPSEEK_FISHING") == 1 and "AiEffect.OLD_FISHING.apply" not in java:
        hidden.add("deepseek_fishing")
    return hidden


REGISTER_RE = re.compile(r'EFFECTS\.register\("([a-z0-9_]+)"')


def read_ids(line: str) -> list[str]:
    p = os.path.join(ROOT, line, "src/main/java/com/merlinkitsune/astral_dice/effect/ModEffects.java")
    with open(p, encoding="utf-8", errors="replace") as f:
        text = f.read()
    # 保持注册顺序、去重
    seen, out = set(), []
    for eid in REGISTER_RE.findall(text):
        if eid not in seen:
            seen.add(eid)
            out.append(eid)
    return out


def png_size(path: str):
    with open(path, "rb") as f:
        head = f.read(24)
    if len(head) < 24 or head[:8] != b"\x89PNG\r\n\x1a\n":
        return None
    w, h = struct.unpack(">II", head[16:24])
    return w, h


def main() -> int:
    total_ids = 0
    shared_texdir = os.path.join(ROOT, "common", EFFECT_TEXTURE_DIR)
    problems: list[str] = []
    for line in LINES:
        ids = read_ids(line)
        total_ids += len(ids)
        texdir = os.path.join(ROOT, line, EFFECT_TEXTURE_DIR)
        allow = hidden_effects(line)
        missing, bad, sizes = [], [], {}
        for eid in ids:
            filename = eid + ".png"
            p = os.path.join(texdir, filename)
            if not os.path.isfile(p):
                p = os.path.join(shared_texdir, filename)
            if not os.path.isfile(p):
                if eid not in allow:
                    missing.append(eid)
                continue
            sz = png_size(p)
            if sz is None:
                bad.append(eid)
            else:
                sizes[sz] = sizes.get(sz, 0) + 1
        covered = sum(sizes.values())
        print("   hidden (no icon required):", sorted(allow))
        size_txt = ", ".join("%dx%d×%d" % (w, h, n) for (w, h), n in sorted(sizes.items()))
        print("AP_EFFECT_ICONS: line=%-18s registered=%d covered=%d missing=%d bad=%d sizes=[%s]"
              % (line, len(ids), covered, len(missing), len(bad), size_txt))
        if missing:
            print("   MISSING: " + ", ".join(missing))
            problems.append("%s: 缺图标 %s" % (line, missing))
        if bad:
            print("   NOT_PNG: " + ", ".join(bad))
            problems.append("%s: 非法 PNG %s" % (line, bad))

    if problems:
        print()
        for p in problems:
            print("FAIL " + p)
        print("RESULT: FAIL —— 状态图标覆盖不完整（%d 处）" % len(problems))
        return 1
    print()
    print("RESULT: PASS —— 三条开发线共 %d 个 MOD_EFFECT 注册，可见状态图标覆盖完整，隐藏效果单列" % total_ids)
    return 0


if __name__ == "__main__":
    sys.exit(main())
