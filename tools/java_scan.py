"""Small Java source helpers for the offline gates. Offsets always refer to the original source."""
from pathlib import Path
import re
import sys

LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")
JAVA = Path("src/main/java/com/merlinkitsune/astral_dice")
ASSETS = Path("src/main/resources/assets/astral_dice")
LANGS = ("zh_cn", "zh_tw", "en_us", "ja_jp")
TOKEN = re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/')
STRING = re.compile(r'"(?:\\.|[^"\\])*"')


def utf8():
    for stream in (sys.stdout, sys.stderr):
        if hasattr(stream, "reconfigure"):
            stream.reconfigure(encoding="utf-8", errors="replace")


def strip(text, literals=False):
    def blank(m):
        if literals or m[0].startswith("/"):
            return re.sub(r"[^\n]", " ", m[0])
        return m[0]
    return TOKEN.sub(blank, text)


def closing(mask, start):
    """Index of the matching delimiter in comment/string-masked source."""
    left = mask[start]
    right = {"(": ")", "{": "}", "[": "]"}[left]
    depth = 1
    for i in range(start + 1, len(mask)):
        if mask[i] == left:
            depth += 1
        elif mask[i] == right:
            depth -= 1
            if not depth:
                return i
    raise ValueError(f"unclosed {left} at offset {start}")


def calls(text, pattern):
    """Yield match, argument text and closing paren index. Pattern ends with opening paren."""
    mask = strip(text, literals=True)
    for match in pattern.finditer(mask):
        end = closing(mask, match.end() - 1)
        yield match, text[match.end():end], end


def arguments(text):
    """Split call or annotation arguments outside literals, nested calls and arrays."""
    mask = strip(text, literals=True)
    start = 0
    depth = 0
    for i, c in enumerate(mask):
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        elif c == "," and not depth:
            yield text[start:i].strip()
            start = i + 1
    if text[start:].strip():
        yield text[start:].strip()


def block(text, pattern):
    """Find a declaration/branch by its header, including its opening brace."""
    mask = strip(text, literals=True)
    match = re.search(pattern, mask)
    if not match:
        raise ValueError(f"missing block {pattern}")
    return match.end(), closing(mask, match.end() - 1)


def method_span(text, name):
    return block(text, rf"\b{re.escape(name)}\s*\([^;{{}}]*\)\s*\{{")
