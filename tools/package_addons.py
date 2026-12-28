"""Package both mainline addons for distribution and Mojmap development. Python 3.11+."""
from __future__ import annotations

import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import tomllib
from zipfile import BadZipFile, ZipFile

ROOT = Path(__file__).resolve().parents[1]
KJS = ROOT.parent / "astral_dice_kubejs"
MAID = ROOT.parent / "touhou_little_maid_astraldice"
MAID_LINES = ("forge-1.20.1", "neoforge-1.21.1")
HOST_LINES = (*MAID_LINES, "neoforge-26.1.2")
LINES = HOST_LINES
MAVEN = Path.home() / ".m2/repository/com/merlinkitsune"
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
    kt = props(KJS / line)
    k = f"{KID}-{line}-{props(KJS)['mod_version']}.jar"
    addons = [(KID, KJS, k)]
    runtime = {
        "kubejs": KJS / line / "build/dev-runtime" / f"kubejs-{loader}-{kt['kubejs_version']}.jar",
    }
    if line in MAID_LINES:
        mt = props(MAID / line)
        t = f"{TID}-{mt['mod_version']}.jar"
        if not t.endswith(f"+{loader}_{mc}.jar"):
            raise ValueError(f"Wrong TLMDice platform: {t}")
        addons.append((TID, MAID, t))
        tlm = f"touhoulittlemaid-{mt['touhou_little_maid_version']}-{loader}+mc{mc}"
        cache = MAID / "libs/local"
        runtime["touhou_little_maid"] = (cache / "tlm-mojmap" / (tlm + "-mojmap.jar") if forge
                                        else cache / "dev-mods" / (tlm + ".jar"))
    for mod, repo, filename in addons:
        prod = repo / line / "build/libs" / filename
        runtime[mod] = repo / line / "build/devlibs" / filename if forge else prod
        yield mod, prod, ROOT / "build/libs"
    for mod, source in runtime.items():
        yield mod, source, ROOT / "run" / line / "mods"


def check_rhino():
    # Forge loads Rhino through ModDevGradle. NeoForge reuses the testbench-owned runtime.
    asset = json.loads((ROOT / "scripts/test/resources/test-assets.json").read_text("utf-8"))["rhino"]
    for line in LINES:
        if line.startswith("neoforge-"):
            mods = ROOT / "run" / line / "mods"
            copies = [jar for jar in mods.glob("*.jar") if "rhino" in mod_ids(jar, {"rhino"})]
            if len(copies) != 1 or hashlib.sha512(copies[0].read_bytes()).hexdigest() != asset["sha512"]:
                raise ValueError(f"Expected one testbench Rhino ({asset['name']}) in {mods}, found {copies}")


def release_key(version):
    """Only compare numbered project releases. Leave snapshots, classifiers and custom builds alone."""
    match = re.fullmatch(r"([0-9]+)[.]([0-9]+)[.]([0-9]+)(?:-(pre|rc)[.]([0-9]+))?", version)
    if not match:
        return None
    major, minor, patch, phase, number = match.groups()
    return int(major), int(minor), int(patch), {"pre": 0, "rc": 1, None: 2}[phase], int(number or 0)


def stale_engines():
    """Retire only verified Maven copies in the main distribution directory."""
    libs = ROOT / "build/libs"
    # ROOT is canonical. A directory junction to a loader's own output must not pass this check.
    if libs.resolve() != libs:
        raise ValueError(f"Unexpected destination: {libs}")
    if not libs.is_dir():
        return
    for line in HOST_LINES:
        artifact = f"starengine-{line}"
        prefix = artifact + "-"
        versions = {jar.stem[len(prefix):]: jar for jar in libs.glob(prefix + "*.jar")}
        if len(versions) < 2:
            continue
        pin = props(ROOT / line)["starengine_version"]
        current = release_key(pin)
        if current is None or pin not in versions:
            continue

        def verified(version):
            jar = versions[version]
            local = MAVEN / "starengine" / artifact / version / jar.name
            return (not jar.is_symlink() and jar.is_file() and local.is_file()
                    and digest(jar) == digest(local) and mod_ids(jar) == {"starengine"})

        if verified(pin):
            for version, jar in versions.items():
                key = release_key(version)
                if key is not None and key < current and verified(version):
                    yield jar


def stage():
    # Check all inputs and destinations before changing any line. Never take ownership by glob.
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

    # Use the same backup and rollback as the addon replacements on both loaders.
    stale.extend(stale_engines())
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
    libs = ROOT / "build/libs"
    engine = "starengine-" + line
    version = host["starengine_version"]
    jar = f"{engine}-{version}.jar"
    if digest(libs / jar) != digest(MAVEN / "starengine" / engine / version / jar):
        raise ValueError(f"StarEngine Maven mismatch: {jar}")
    name = f"astral_dice-{host['mod_version']}.jar"
    if line not in MAID_LINES:
        # KubeJS compiles against StarEngine alone. There is no TLMDice archive for this target.
        built = ROOT / line / "build/libs" / name
        with ZipFile(built) as z:
            meta = tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode("utf-8-sig"))
        if (not any(m["modId"] == "astral_dice" and m["version"] == host["mod_version"]
                    for m in meta["mods"]) or payload(built) != payload(libs / name)):
            raise ValueError(f"Host production and mainline jar must match: {name}")
        return
    artifact = "astral_dice-" + line if line.startswith("forge-") else line
    version = host["mod_version"].split("+")[0] if line.startswith("forge-") else host["mod_version"]
    maven = MAVEN / "astral_dice" / artifact / version / f"{artifact}-{version}.jar"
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
        for repo in ((KJS, MAID) if line in MAID_LINES else (KJS,)):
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
