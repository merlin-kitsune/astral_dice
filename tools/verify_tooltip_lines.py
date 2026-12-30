"""Reject multiline translations sent to a single tooltip row on any loader."""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")
PACKAGE = Path("java/com/merlinkitsune/astral_dice")
BREAK = re.compile(r"[\r\n\v\f\x85\u2028\u2029]")
ESCAPED = re.compile(r"\\[rn]|\\u000[ad]|␊", re.I)
# A translation passed directly to these helpers must fit one text component.
SINGLE = re.compile(r'\b(?:tt|translatable|translationString|I18n\.get|addSignCounter(?:Inline)?)'
                    r'\s*\(\s*(?:tooltip\s*,\s*)?"([^"]+)"')


def verify(root):
    errors = []
    for line in LINES:
        src = root / line / "src/main"
        langs = src / "resources/assets/astral_dice/lang"
        keys = set()
        files = sorted(langs.glob("*.json"))
        if not {"zh_cn", "zh_tw", "ja_jp", "en_us"} <= {file.stem for file in files}:
            errors.append(f"{line}: incomplete language set")
        for file in files:
            for key, text in json.loads(file.read_text(encoding="utf-8")).items():
                if ESCAPED.search(text):
                    errors.append(f"{line}/{file.name}: visible line break escape in {key}")
                if BREAK.search(text) and (key.startswith("tooltip.") or key.endswith(".description")):
                    keys.add(key)
        handler = src / PACKAGE / "event/ModTooltipHandler.java"
        effect = src / PACKAGE / ("mixin/client/EffectRenderingInventoryScreenMixin.java"
                                  if line.startswith("forge-") else "client/EffectTooltipDescriptions.java")
        for path in (handler, effect):
            code = path.read_text(encoding="utf-8")
            code = re.sub(r'/\*.*?\*/|//[^\n]*', '', code, flags=re.S)
            for key in SINGLE.findall(code):
                if key in keys:
                    errors.append(f"{line}/{path.name}: multiline translation in a single row: {key}")
            if path == effect and not re.search(r'TooltipLines\.append\(\s*tooltip,\s*I18n\.get\(key\),', code):
                errors.append(f"{line}/{path.name}: effect descriptions must be split before rendering")
        print(f"{line}: {len(files)} languages, {len(keys)} multiline tooltip and effect keys")
    return errors


if __name__ == "__main__":
    failures = verify(ROOT)
    for failure in failures:
        print(failure)
    raise SystemExit(bool(failures))
