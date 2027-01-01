"""Check isolated AutoJS damage samples. No game process or network required."""
import argparse
import json
import math
from pathlib import Path


RED, GREEN = 0xFF5555, 0x7CFC00
# Incoming, after armor, POST, HP lost, visible spell number. Values in HP.
LASER = {
    "plain": (4, 4, 4, 4, 4),
    "ring": (4, 2.4, 2.4, 2.4, 2),
    "charm": (4, 14, 14, 14, 14),
    "charged": (4, 12.4, 12.4, 12.4, 12),
    "second": (4, 6.4, 6.4, 6.4, 6),
    "third": (4, 4, 4, 4, 4),
    "double": (4, 8, 8, 8, 8),
}
DIGITS = {
    "red": [(RED, 3)], "green": [(GREEN, 4)], "red-again": [(RED, 7)],
    "dual": [(RED, 3), (GREEN, 4)], "round-zero": [(GREEN, 4)],
    "sum": [(RED, 7)], "lethal": [(GREEN, 4)], "unowned": [],
    "maid-spell": [(GREEN, 4)], "maid-skill": [(GREEN, 5)],
    "maid-counter": [(RED, 2)], "maid-chip": [(GREEN, 6)], "maid-extra": [(RED, 3)],
}


def require(ok, message):
    if not ok:
        raise ValueError(message)


def check(name, sample):
    rows = sample["rows"]
    require(len(rows) < 512 and not any("error" in r for r in rows), "incomplete or invalid trace")
    post = [r for r in rows if r["phase"] == "POST"]
    if name == "blocked":
        # Early cancellation can precede the first hook. Require a rejected hurt call and measured HP.
        target = sample["target"]
        require(target is not None and sample["accepted"] is False and sample["alive"] is True
                and sample["before"] == sample["after"] == 1 and sample["loss"] == 0,
                "friendly hit was not blocked")
        require(not post and not any(d[0] == target for d in sample["digits"]), "unexpected hit")
        require(all(r["source"] == "astral_dice:self_damage" and
                    r["direct"] == r["attacker"] == r["target"] == target for r in rows),
                "ordinary self-hit attribution")
        return
    require(post and not any(r["canceled"] for r in rows), "missing POST or canceled hit")
    targets = {r["target"] for r in post}
    digits = sorted((color, value) for target, value, color, _ in sample["digits"] if target in targets)
    if name == "bomb-lethal":
        require(len(post) == 1 and not digits and sample["alive"] is False and sample["loss"] == 1
                and sample["before"] == 1 and sample["after"] == 0 and sample["accepted"] is True,
                "lethal bomb result")
        require([r["phase"] for r in rows] == ["INCOMING", "AFTER_ARMOR", "POST"]
                and rows[0]["tick"] is not None and len({r["tick"] for r in rows}) == 1,
                "lethal bomb phases or tick")
        # Forge POST reports HP lost, NeoForge POST reports the full hit in this fixture.
        expected_post = {"1.20.1": 1, "1.21.1": 8}[sample["mc"]]
        require(all(r["health"] == 1 and r["amount"] == 8 for r in rows[:2])
                and post[0]["health"] == 0 and post[0]["amount"] == expected_post,
                "lethal bomb damage or HP at wrong stage")
        require(sample["target"] is not None and all(r["source"] == "astral_dice:self_damage" and
                    r["direct"] == r["attacker"] == r["target"] == sample["target"] for r in rows),
                "lethal bomb attribution")
        return
    if name == "bomb":
        # Supply the in-range ids independently, including the holder. Missing victims must fail.
        victims = sample["victims"]
        require(len(set(victims)) == len(victims) and sorted(victims) == sorted(r["target"] for r in post),
                "missing or repeated bomb hit")
        for r in rows:
            require(r["source"] == "astral_dice:self_damage" and r["direct"] == r["attacker"] == r["target"],
                    "bomb source or attribution")
        require(all(r["amount"] == 8 for r in post) and not digits, "unmitigated self-hit or digits")
        require(len({r["tick"] for r in post}) == 1, "expected a single detonation")
        losses = {int(k): v for k, v in sample["losses"].items()}
        require(sample["holder"] in victims and set(losses) > set(victims) and
                all(value == (8 if target in victims else 0) for target, value in losses.items()),
                "post-settlement HP loss or outside victim")
        return

    require(len(targets) == 1 and len({r["tick"] for r in post}) == 1, "expected one target and tick")
    if name == "melee-extras":
        expected = [("apothic_attributes:current_hp_damage", 17.25),
                    ("apothic_attributes:fire_damage", 21), ("apothic_attributes:cold_damage", 12),
                    ("minecraft:player_attack", 1)]
        require([(r["source"], r["amount"]) for r in post] == expected, "separate melee hits")
        require(all(r["attacker"] == sample["actor"] for r in post), "melee attribution")
        require(sample["loss"] == 51.25 and digits == [(RED, 1)], "melee HP loss or digits")
        return
    if name in LASER:
        expected = LASER[name]
        require([r["phase"] for r in rows] == ["INCOMING", "AFTER_ARMOR", "POST"], "duplicate or missing phase")
        require(all(r["source"] == "astral_dice:card_spell" and r["target"] in targets
                    and r["attacker"] == sample["actor"] and r["skipAttributes"] for r in rows), "card routing")
        actual = [r["amount"] for r in rows] + [sample["loss"]]
        require(all(math.isclose(x, y, abs_tol=0.0001) for x, y in zip(actual, expected)),
                f"damage stages {actual}, expected {expected[:4]}")
        require(digits == [(GREEN, expected[4])], f"laser digits {digits}")
        return

    if name in {"maid-basic", "maid-melee", "maid-arrow"}:
        require(len(post) == 1 and post[0]["attacker"] == sample["actor"] != sample["owner"], "maid credit")
        expected_source = "minecraft:arrow" if name == "maid-arrow" else "minecraft:mob_attack"
        require(post[0]["source"] == expected_source and sample["loss"] > 0, "positive maid hit required")
        require(math.isclose(post[0]["amount"], sample["loss"], abs_tol=0.0001), "maid HP loss")
        if name == "maid-arrow":
            require(sample["loss"] == 4 and post[0]["direct"] not in (None, sample["actor"]), "arrow fixture")
        require(digits == [(RED, math.floor(sample["loss"] + .5))], "maid attack digits")
        return
    expected = DIGITS[name]
    require(digits == sorted(expected), f"digits {digits}, expected {expected}")
    require(len(post) == (2 if name in {"dual", "round-zero", "sum"} else 1), "unexpected hit count")
    source = {
        "red": "extra_damage", "green": "card_spell", "red-again": "extra_damage",
        "sum": "extra_damage", "lethal": "card_spell", "unowned": "card_spell",
        "maid-spell": "card_spell", "maid-skill": "skill_damage", "maid-extra": "extra_damage",
        "maid-counter": "counter_damage", "maid-chip": "chip_spell",
    }.get(name)
    sources = [source] * len(post) if source else ["extra_damage", "card_spell"]
    require([r["source"] for r in post] == ["astral_dice:" + s for s in sources], "incorrect source")
    if name.startswith("maid-"):
        require(post[0]["attacker"] == sample["actor"] != sample["owner"], "maid credit lost")
    if name == "lethal":
        require(rows[0]["phase"] == "INCOMING" and rows[0]["health"] == 1 and rows[0]["amount"] == 4 and sample["loss"] == 1, "overkill fixture")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("capture", type=Path, help="UTF-8 JSON object keyed by case name")
    samples = json.loads(parser.parse_args().capture.read_text(encoding="utf-8"))
    require(isinstance(samples, dict) and samples, "empty or invalid capture")
    for case, data in samples.items():
        try:
            check(case, data)
        except (ValueError, KeyError, TypeError) as exc:
            raise SystemExit(f"FAIL {case}: {exc}") from exc
    if "blocked" in samples and "bomb-lethal" in samples:
        if samples["blocked"]["target"] != samples["bomb-lethal"]["target"]:
            raise SystemExit("FAIL protected: different victims")
    sequence = [samples[k]["rows"] for k in ("red", "green", "red-again") if k in samples]
    if len(sequence) == 3:
        hits = [next(r for r in rows if r["phase"] == "POST") for rows in sequence]
        if len({r["target"] for r in hits}) != 1 or not all(
                0 < b["tick"] - a["tick"] < 40 for a, b in zip(hits, hits[1:])):
            raise SystemExit("FAIL color sequence: target changed or incorrect interval")
    for case in samples:
        print("PASS", case)
