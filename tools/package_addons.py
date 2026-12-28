"""Package both mainline addons for distribution and Mojmap development. Python 3.11+."""
from __future__ import annotations

import hashlib
import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import tomllib
from zipfile import BadZipFile, ZipFile

ROOT = Path(__file__).resolve().parents[1]
KJS = ROOT.parent / "astral_dice_kubejs"
MAID = ROOT.parent / "touhou_little_maid_astraldice"
LINES = ("forge-1.20.1", "neoforge-1.21.1")
KID = "astral_dice_kubejs"
TID = "touhou_little_maid_astra_dice"
INDEX = ROOT / "run/.astral-addons.json"


def props(root):
    data = (root / "gradle.properties").read_text(encoding="utf-8-sig")
    return dict(line.strip().split("=", 1) for line in data.splitlines()
                if "=" in line and not line.lstrip().startswith("#"))


def digest(path):
    with path.open("rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()


def mod_ids(jar, interested=None):
    try:
        with ZipFile(jar) as z:
            for name in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
                if name in z.namelist():
                    raw = z.read(name)
                    # Unrelated mods may use loader-specific TOML extensions.
                    if interested and not any(key.encode() in raw for key in interested) and br"\u" not in raw:
                        continue
                    data = tomllib.loads(raw.decode("utf-8-sig"))
                    return {m["modId"] for m in data.get("mods", [])}
    except (BadZipFile, UnicodeError, tomllib.TOMLDecodeError, KeyError) as exc:
        raise ValueError(f"Cannot read mod metadata from {jar}: {exc}") from exc
    return set()


def sources(line):
    loader, mc = line.split("-")
    forge = loader == "forge"
    kt, mt = props(KJS / line), props(MAID / line)
    k = f"{KID}-{line}-{props(KJS)['mod_version']}.jar"
    t = f"{TID}-{mt['mod_version']}.jar"
    if not t.endswith(f"+{loader}_{mc}.jar"):
        raise ValueError(f"Wrong TLMDice platform: {t}")
    tlm = f"touhoulittlemaid-{mt['touhou_little_maid_version']}-{loader}+mc{mc}"
    cache = MAID / "libs/local"
    runtime = {
        "kubejs": KJS / line / "build/dev-runtime" / f"kubejs-{loader}-{kt['kubejs_version']}.jar",
        "touhou_little_maid": (cache / "tlm-mojmap" / (tlm + "-mojmap.jar") if forge
                               else cache / "dev-mods" / (tlm + ".jar")),
    }
    for mod, repo, filename in ((KID, KJS, k), (TID, MAID, t)):
        prod = repo / line / "build/libs" / filename
        runtime[mod] = repo / line / "build/devlibs" / filename if forge else prod
        yield mod, prod, ROOT / "build/libs"
    for mod, source in runtime.items():
        yield mod, source, ROOT / "run" / line / "mods"


def check_rhino():
    # Forge loads Rhino through ModDevGradle. NeoForge reuses the testbench-owned runtime.
    asset = json.loads((ROOT / "scripts/test/resources/test-assets.json").read_text("utf-8"))["rhino"]
    mods = ROOT / "run/neoforge-1.21.1/mods"
    copies = [jar for jar in mods.glob("*.jar") if "rhino" in mod_ids(jar, {"rhino"})]
    if len(copies) != 1 or hashlib.sha512(copies[0].read_bytes()).hexdigest() != asset["sha512"]:
        raise ValueError(f"Expected one testbench Rhino ({asset['name']}) in {mods}, found {copies}")


def stage():
    # Check all inputs and destinations before changing either line. Never take ownership by glob.
    check_rhino()
    previous = json.loads(INDEX.read_text("utf-8")) if INDEX.exists() else {}
    wanted = {}
    folders = {}
    for line in LINES:
        for mod, source, folder in sources(line):
            if mod not in mod_ids(source):
                raise ValueError(f"Expected {mod} in {source}")
            wanted[folder / source.name] = source
            folders.setdefault(folder, set()).add(mod)
    hashes = {dst.relative_to(ROOT).as_posix(): digest(src) for dst, src in wanted.items()}
    stale = []
    for folder, ids in folders.items():
        if not folder.resolve().is_relative_to(ROOT):
            raise ValueError(f"Unexpected destination: {folder}")
        for jar in folder.glob("*.jar"):
            key = jar.relative_to(ROOT).as_posix()
            if jar not in wanted and not (ids & mod_ids(jar, ids)):
                continue
            if jar.is_symlink() or digest(jar) != previous.get(key):
                raise ValueError(f"Unmanaged or modified jar: {jar}")
            if jar not in wanted:
                stale.append(jar)

    INDEX.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=INDEX.parent, prefix=".addons-") as tmp:
        copies = {}
        for dst, src in wanted.items():
            key = dst.relative_to(ROOT).as_posix()
            if dst.exists() and digest(dst) == hashes[key]:
                continue
            path = Path(tmp) / key
            path.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(src, path)
            if digest(path) != hashes[key]:
                raise OSError(f"Copy mismatch: {path}")
            copies[dst] = path
        manifest = Path(tmp) / "manifest.json"
        manifest.write_text(json.dumps(hashes, indent=2) + "\n", encoding="utf-8")
        backups, installed = {}, []
        try:
            for dst in [*stale, *copies, INDEX]:
                if dst.exists():
                    backup = Path(tmp) / "old" / dst.relative_to(ROOT)
                    backup.parent.mkdir(parents=True, exist_ok=True)
                    dst.replace(backup)
                    backups[dst] = backup
            for dst, path in [*copies.items(), (INDEX, manifest)]:
                dst.parent.mkdir(parents=True, exist_ok=True)
                path.replace(dst)
                installed.append(dst)
        except OSError:
            for dst in installed:
                dst.unlink()
            for dst, backup in backups.items():
                backup.replace(dst)
            raise
    for key, sha in hashes.items():
        print(sha, key)


def payload(jar):
    # Rebuilding the same classes changes the host build timestamp. Compare actual entries.
    with ZipFile(jar) as z:
        return {entry.filename: hashlib.sha256(z.read(entry)).digest() for entry in z.infolist()
                if not entry.is_dir() and entry.filename != "META-INF/astral_dice/build-info.json"}


def check_upstream(line, host):
    local = Path.home() / ".m2/repository/com/merlinkitsune"
    libs = ROOT / "build/libs"
    engine = "starengine-" + line
    version = host["starengine_version"]
    jar = f"{engine}-{version}.jar"
    if digest(libs / jar) != digest(local / "starengine" / engine / version / jar):
        raise ValueError(f"StarEngine Maven mismatch: {jar}")
    name = f"astral_dice-{host['mod_version']}.jar"
    artifact = "astral_dice-" + line if line.startswith("forge-") else line
    version = host["mod_version"].split("+")[0] if line.startswith("forge-") else host["mod_version"]
    maven = local / "astral_dice" / artifact / version / f"{artifact}-{version}.jar"
    if digest(maven) != digest(MAID / "libs/astra/dist" / name) or payload(maven) != payload(libs / name):
        raise ValueError(f"Host Maven, TLMDice archive and mainline jar must match: {name}")


def main():
    for repo, branch in ((ROOT, "multi-main"), (KJS, "master"), (MAID, "main")):
        for path in (repo / "build", repo / "build/libs", repo / "run"):
            if not path.resolve().is_relative_to(repo.resolve()):
                raise ValueError(f"Directory outside workspace: {path}")
        current = subprocess.check_output(["git", "branch", "--show-current"], cwd=repo, text=True)
        if current.strip() != branch:
            raise ValueError(f"Expected {branch} in {repo}")
    for line in LINES:
        host = props(ROOT / line)
        check_upstream(line, host)
        versions = (host["mod_version"].split("+")[0], host["starengine_version"])
        for repo in (KJS, MAID):
            addon = props(repo)
            if (addon["astral_dice_version"], addon["starengine_version"]) != versions:
                raise ValueError(f"{repo.name} must target {line} {versions}")
    for repo, extra in ((KJS, ["stageKubeJSRuntime"]), (MAID, [])):
        options = ["--offline"] if "--offline" in sys.argv else []
        subprocess.run(["bash", "gradlew", "--no-configuration-cache", *options, "build", *extra],
                       cwd=repo, check=True)
    stage()


if __name__ == "__main__":
    main()
