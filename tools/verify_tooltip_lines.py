"""Reject multiline translations sent to a single tooltip row on any loader."""
import json
from pathlib import Path
import re

from java_scan import JAVA, LANGS, LINES, arguments, calls, method_span, strip

ROOT = Path(__file__).resolve().parents[1]
BREAK = re.compile(r"[\r\n\v\f\x85\u2028\u2029]")
ESCAPED = re.compile(r"\\[rn]|\\u000[ad]|␊", re.I)
# Inspect literal calls throughout common and loader sources, including item subclasses.
# Dynamic routes are checked separately in their production methods below.
LOOKUP = re.compile(r"\b(?:tt|translatable(?:WithFallback|Escape)?|translationString|I18n\s*\.\s*get|"
                    r"Language\s*\.\s*getInstance\(\s*\)\s*\.\s*getOrDefault|addSignCounter(?:Inline)?)\s*\(")
SPLIT = re.compile(r"\bTooltipLines\s*\.\s*(append|split)\s*\(")
DYNAMIC = re.compile(r"(?:utilityCardTooltip|(?:\w+\s*\.\s*)?tooltipKey\s*\(\s*\))")


def lookups(code):
    """Key argument and enclosing split operation, if any. Only direct lookups are parsed."""
    code = strip(code)
    if not LOOKUP.search(code):
        return
    safe = []
    for match, args, _ in calls(code, SPLIT):
        parts = list(arguments(args))
        index = 1 if match[1] == "append" else 0
        if len(parts) > index:
            start = 0
            if index:
                # Find the outer separator, not a comma in the output list expression.
                first = args.index(parts[0])
                start = args.index(",", first + len(parts[0])) + 1
            start = match.end() + args.index(parts[index], start)
            safe.append((start, start + len(parts[index]), match[1]))
    for match, args, end in calls(code, LOOKUP):
        route = next((op for left, right, op in safe if left <= match.start() and end < right), None)
        parts = list(arguments(args))
        index = 1 if match[0].startswith("addSignCounter") else 0
        if len(parts) > index:
            yield parts[index], route


def unsplit_keys(code):
    return (key for key, route in lookups(code) if route is None)


def single_keys(code):
    return [key[1:-1] for key in unsplit_keys(code) if re.fullmatch(r'"[^"]+"', key)]


def unsplit_dynamic(code):
    return any(DYNAMIC.fullmatch(key) for key in unsplit_keys(code))


def split_effect(code):
    routes = [route for key, route in lookups(code) if key == "key"]
    return bool(routes) and all(route == "append" for route in routes)


def split_helper(body, name):
    # Signs split a local variable to handle indented children and note colors.
    # Other helpers pass the formatted value directly to append.
    if "Sign" in name:
        assignment = re.compile(r"\bString\s+(\w+)\s*=\s*translationString\s*\(\s*langKey\s*,\s*args\s*\)\s*;")
        match = assignment.search(strip(body, literals=True))
        if not match or list(lookups(body)) != [("langKey", None)]:
            return False
        text = match[1]
        uses = list(re.finditer(rf"\b{re.escape(text)}\b", strip(body, literals=True)))
        return (len(uses) == 2 and any(args.strip() == text and call[1] == "split"
                                      for call, args, _ in calls(body, SPLIT)))
    return list(lookups(body)) == [("langKey", "append")]


def dynamic_errors(code):
    problems = []
    code = strip(code)
    if unsplit_dynamic(code):
        problems.append("multiline chip or utility card passed to a single row")
    for name in ("addChipLines", "addCardLines", "addSignLines", "addSignNoteLines"):
        try:
            start, end = method_span(code, name)
        except ValueError:
            problems.append(f"missing {name}")
            continue
        if not split_helper(code[start:end], name):
            problems.append(f"{name} must split its translation")
    seen = set()
    for match, args, _ in calls(code, re.compile(r"\bAiSignText\s*\.\s*(append(?:Tokens)?)\s*\(")):
        seen.add(match[1])
        parts = list(arguments(args))
        routes = {3: "addSignLines", 4: "addSignNoteLines"} if match[1] == "append" else {1: "addSignNoteLines"}
        for index, helper in routes.items():
            callback = parts[index] if index < len(parts) else ""
            if not re.search(rf"\b{helper}\s*\(", strip(callback, literals=True)) or list(unsplit_keys(callback)):
                problems.append(f"AiSignText.{match[1]} argument {index + 1} must use {helper}")
    for name in ("append", "appendTokens"):
        if name not in seen:
            problems.append(f"missing AiSignText.{name}")
    # Both utility-card branches carry multiline text, including the formatted Donut.
    compact = re.sub(r"\s+", "", strip(code, literals=True))
    if not re.search(r"addChipLines\(\w+,\w+\.tooltipKey\(\),", compact):
        problems.append("missing multiline battle chip route")
    if not all(re.search(r"addCardLines\(\w+,utilityCardTooltip" + ending, compact) for ending in (",", r"\)")):
        problems.append("missing multiline utility card route")
    return problems


def verify(root):
    errors = []
    common = root / "common/src/main/java"
    shared = {file: single_keys(file.read_text(encoding="utf-8")) for file in common.rglob("*.java")}
    for line in LINES:
        src = root / line / "src/main"
        langs = src / "resources/assets/astral_dice/lang"
        keys = set()
        files = sorted(langs.glob("*.json"))
        if not set(LANGS) <= {file.stem for file in files}:
            errors.append(f"{line}: incomplete language set")
        for file in files:
            for key, text in json.loads(file.read_text(encoding="utf-8")).items():
                if ESCAPED.search(text):
                    errors.append(f"{line}/{file.name}: visible line break escape in {key}")
                if BREAK.search(text) and (key.startswith("tooltip.") or key.endswith(".description")):
                    keys.add(key)
        handler = root / line / JAVA / "event/ModTooltipHandler.java"
        effect = root / line / JAVA / ("mixin/client/EffectRenderingInventoryScreenMixin.java"
                                      if line.startswith("forge-") else "client/EffectTooltipDescriptions.java")
        local = {file: single_keys(file.read_text(encoding="utf-8")) for file in (src / "java").rglob("*.java")}
        for path, literals in (shared | local).items():
            for key in literals:
                if key in keys:
                    errors.append(f"{line}/{path.name}: multiline translation in a single row: {key}")
        chip = root / "common" / JAVA / "item/chip/BattleChipItem.java"
        if unsplit_dynamic(chip.read_text(encoding="utf-8")):
            errors.append(f"{line}/{chip.name}: dynamic chip tooltip must be split")
        for error in dynamic_errors(handler.read_text(encoding="utf-8")):
            errors.append(f"{line}/{handler.name}: {error}")
        if not split_effect(effect.read_text(encoding="utf-8")):
            errors.append(f"{line}/{effect.name}: effect descriptions must be split before rendering")
        print(f"{line}: {len(files)} languages, {len(keys)} multiline tooltip and effect keys")
    return errors


if __name__ == "__main__":
    failures = verify(ROOT)
    for failure in failures:
        print(failure)
    raise SystemExit(bool(failures))
