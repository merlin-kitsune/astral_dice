"""Offline release checks for the three public Astral Dice platforms. Requires Python 3.11+."""
import argparse
from dataclasses import dataclass
from hashlib import file_digest
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
from tempfile import TemporaryDirectory
import tomllib
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
LINES = ("forge-1.20.1", "neoforge-1.21.1", "neoforge-26.1.2")
LOADERS = dict(zip(LINES, ("[47.1.47,48)", "[21.1,21.2)", "[26.1.0.0,26.2)")))
CLASS_VERSIONS = dict(zip(LINES, (61, 65, 69)))  # Java 17, 21, 25
CURIOS = dict(zip(LINES, ("[5.14.1,6)", "[9.6.1,)", "[15.0.1,)")))


def require(condition, message):
    if not condition:
        raise ValueError(message)


def channel(version):
    if re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", version):
        return "release"
    m = re.fullmatch(r"[0-9]+\.[0-9]+(?:\.[0-9]+)?-(rc|pre|alpha|beta|SNAPSHOT)\.[0-9]+", version)
    require(m, f"Invalid version {version!r}")
    return {"alpha": "alpha", "SNAPSHOT": "snapshot"}.get(m[1], "beta")


def selected(only):
    if not only.strip():
        return LINES
    names = tuple(name.strip() for name in only.split(","))
    require(set(names) <= set(LINES) and len(names) == len(set(names)), f"Invalid platform list {only!r}")
    return names


def properties(root, line):
    props = {}
    for row in (root / line / "gradle.properties").read_text(encoding="utf-8").splitlines():
        key, sep, value = row.partition("=")
        key = key.strip()
        if sep and key in ("mod_version", "starengine_version", "lib_version", "minecraft_version"):
            require(key not in props, f"{line}: duplicate {key}")
            props[key] = value.strip()
    require(props["minecraft_version"] == line.split("-")[1], f"{line}: Minecraft version mismatch")
    require(props["mod_version"].partition("+")[2] == line.replace("-", "_"), f"{line}: platform suffix mismatch")
    channel(props["mod_version"].split("+", 1)[0])
    return props


@dataclass(frozen=True)
class Build:
    versions: tuple
    engine: str
    lines: tuple
    cf_lines: tuple

    @property
    def version(self):
        return self.versions[0] if len(set(self.versions)) == 1 else "mixed"

    @property
    def kind(self):
        return "mixed" if self.version == "mixed" else channel(self.version)

    def line_version(self, line):
        return self.versions[self.lines.index(line)]

    def jar(self, line):
        return f"astral_dice-{self.line_version(line)}+{line.replace('-', '_')}.jar"


def plan(root, tag="", only="", targeted=False, build_only=False):
    # An explicit CurseForge-only backfill may use a tag on which other lines had different versions.
    picked = selected(only)
    if targeted:
        require(tag and only.strip(), "A targeted backfill needs a tag and at least one platform")
    lines = picked if targeted else LINES
    data = [properties(root, line) for line in lines]
    versions = tuple(row["mod_version"].split("+", 1)[0] for row in data)
    engines = {row["starengine_version"] for row in data}
    require(len(engines) == 1, "Mismatched StarEngine versions")
    build = Build(versions, engines.pop(), lines, picked)
    if channel(build.engine) == "snapshot":
        require(all(channel(v) == "snapshot" for v in versions),
                "A distributable build cannot depend on a development snapshot of StarEngine")
    if build.kind == "mixed":
        require(build_only and not targeted, "Publication requires matching versions")
        print("::warning::Mixed versions. Only explicit per-platform uploads are available.")
    if tag:
        require(tag in versions and re.fullmatch(r"\d+\.\d+\.\d+(?:-(?:rc|pre|alpha|beta)\.\d+)?", tag),
                f"Invalid tag {tag!r} for {versions}")
    return build


def check_engine(path, build, root=ROOT):
    # The SHA in the consumer workflow is the authoritative checkout reference.
    text = (root / ".github/workflows/build.yml").read_text(encoding="utf-8")
    refs = re.findall(r"repository: merlin-kitsune/StarEngine\s+ref: ([0-9a-f]{40})\s+# StarEngine (\S+)", text)
    actual = subprocess.check_output(["git", "-C", str(path), "rev-parse", "HEAD"], text=True).strip()
    require(refs == [(actual, build.engine)], "Wrong StarEngine commit or version")
    for line in build.lines:
        props = properties(path, line)
        require(props["lib_version"] == build.engine and props["mod_version"].split("+")[0] == build.engine,
                f"{line}: wrong StarEngine pin")
    print(f"StarEngine {build.engine} at {actual}")


def notes(root, version):
    base = root / "release" / version
    if not any((base / name).exists() for name in ("PLAYER_CHANGELOG.md", "PLAYER_CHANGELOG_ZH.md")):
        print(f"::warning::No player notes available for {version}. Falling back to the list of jars.")
        return "**附件 / Attachments**\n\n" + "".join(
            f"- astral_dice-{version}+{line.replace('-', '_')}.jar\n" for line in LINES)
    texts = []
    sizes = []
    for name in ("CHANGELOG_ZH.md", "CHANGELOG.md"):
        log = (root / name).read_text(encoding="utf-8")
        sections = re.split(r"^## ", log, flags=re.MULTILINE)[1:]
        require(sections and sections[0].partition("\n")[0] == version, f"{name}: wrong release heading")
        text = (root / "release" / version / ("PLAYER_" + name)).read_text(encoding="utf-8")
        require(text.startswith("# ") and re.search(rf"(?<!\S){re.escape(version)}(?!\S)", text.splitlines()[0]),
                f"Wrong player notes for {version}")
        def items(body):
            return re.findall(r"^- (\S.*)$", body, re.MULTILINE)
        entries = items(sections[0])
        require(entries and entries == items(text), f"{name}: player notes missing, changed or reordered items")
        require("Mixin Booster" in text and "Sinytra Connector" in text and "StarEngine" in text,
                f"{name}: missing installation requirements")
        texts.append(text.strip())
        sizes.append(len(entries))
    require(sizes[0] == sizes[1], "Player note counts differ")
    return "\n\n---\n\n".join(texts) + "\n"


def engine_range_matches(spec, version, line):
    """Accept this project's release ranges, including the actual platform-suffixed jar version."""
    suffix = "+" + line.replace("-", "_")
    base = version.split("-", 1)[0]
    if re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+-(pre|rc)\.[0-9]+", version):
        return spec == f"[{version},{base}-snapshot),[{base}],[{base}{suffix}]"
    if spec in (f"[{version},)", f"[{version}{suffix}]"):
        return True
    # A bounded release must end at a later numeric version, e.g. 2.0.0 or 27.2-alpha.
    match = re.fullmatch(r"\[" + re.escape(version) + r",([0-9]+\.[0-9]+(?:\.[0-9]+)?)(?:-alpha)?\)", spec)
    if not match:
        return False

    def triple(value):
        parts = [int(x) for x in value.split(".")]
        return tuple((parts + [0])[:3])

    return triple(match[1]) > triple(base)


def check_jar(file, build, line, source_commit=""):
    loader, mc = line.split("-")
    require(file.name == build.jar(line) and file.is_file() and not file.is_symlink(), f"Missing jar: {file}")
    with ZipFile(file) as z:
        require(z.testzip() is None and len(z.namelist()) == len(set(z.namelist())), f"Damaged jar: {file}")
        entry = z.read("com/merlinkitsune/astral_dice/AstralDiceMod.class")
        require(entry.startswith(b"\xca\xfe\xba\xbe\x00\x00" + CLASS_VERSIONS[line].to_bytes(2, "big"))
                and len(entry) > 8, f"{file}: invalid entry point or Java version")
        require(not any(name.startswith(("com/merlinkitsune/starengine/", "META-INF/jarjar/"))
                        for name in z.namelist()), f"{file}: unexpected embedded dependency")
        descriptor = "mods.toml" if loader == "forge" else "neoforge.mods.toml"
        meta = tomllib.loads(z.read("META-INF/" + descriptor).decode())
        version = build.line_version(line) + "+" + line.replace("-", "_")
        mods = meta["mods"]
        require(len(mods) == 1 and mods[0]["modId"] == "astral_dice" and mods[0]["version"] == version,
                f"Incorrect mod or version in {file}")
        forge = loader == "forge"
        require(meta["modLoader"] == "javafml" and meta["loaderVersion"] == ("[47,48)" if forge else "[1,)"),
                f"{file}: wrong language provider")
        rows = meta["dependencies"]["astral_dice"]
        by_id = {dep["modId"]: dep for dep in rows}
        require(len(by_id) == len(rows), f"{file}: duplicate dependency")
        deps = {key: dep for key, dep in by_id.items()
                if (dep.get("mandatory") is True if forge else dep.get("type") == "required")}
        require(set(deps) == {"minecraft", loader, "curios", "starengine"}
                and all(dep["side"] == "BOTH" for dep in deps.values())
                and deps["minecraft"]["versionRange"] == f"[{mc}]" and deps[loader]["versionRange"] == LOADERS[line]
                and deps["curios"]["versionRange"] == CURIOS[line], f"{file}: wrong required dependencies")
        if forge:
            booster = by_id.get("mixinbooster", {})
            require(booster.get("mandatory") is False and booster["versionRange"] == "[0.1.3,)"
                    and booster["side"] == "BOTH"
                    and "com/merlinkitsune/astral_dice/init/MixinRuntimeGate.class" in z.namelist(),
                    f"{file}: Forge requires Mixin Booster or Connector")
        addons = {"astral_dice_kubejs": 3}
        if mc != "26.1.2":
            addons["touhou_little_maid_astra_dice"] = 5
        for mod_id, minimum in addons.items():
            row = by_id.get(mod_id, {})
            expected = f"[1.0.0-rc,1.0.0-snapshot),[1.0.0,1.0.0-pre),[1.0.0-pre.{minimum},)"
            require((row.get("mandatory") is False if forge else row.get("type") == "optional")
                    and row.get("versionRange") == expected and row.get("ordering") == "NONE"
                    and row.get("side") == "BOTH", f"{file}: incorrect optional dependency {mod_id}")
        engine = deps["starengine"]["versionRange"]
        require(engine_range_matches(engine, build.engine, line), f"{file}: incorrect StarEngine range")
        if mc != "26.1.2":
            info = json.loads(z.read("META-INF/astral_dice/build-info.json"))
            require(info["version"] == version and (not source_commit or info["commit"] == source_commit),
                    f"Wrong build provenance in {file}")
    with file.open("rb") as f:
        return file_digest(f, "sha256").hexdigest()


def verify(folder, build, source_commit=""):
    expected = {build.jar(line) for line in build.lines}
    require({p.name for p in folder.iterdir()} == expected, f"Unexpected artifact contents in {folder}")
    return {build.jar(line): check_jar(folder / build.jar(line), build, line, source_commit) for line in build.lines}


def stage(root, folder, build, source_commit=""):
    # A flat, exact list avoids stale, dev or add-on jars from previously used workspaces.
    files = [root / line / "build/libs" / build.jar(line) for line in build.lines]
    for line, file in zip(build.lines, files):
        check_jar(file, build, line, source_commit)
    folder.mkdir(parents=True, exist_ok=False)
    for file in files:
        shutil.copyfile(file, folder / file.name)
    return verify(folder, build, source_commit)


def check_store(folder, build):
    """Exercise the upload planner without loading credentials, launching curl or querying the catalog."""
    import curseforge_upload as cf
    config = cf.load_binding()
    require(str(config["projectId"]) == "1662159", "Unexpected CurseForge project")
    for line in build.cf_lines:
        file = folder / build.jar(line)
        args = cf.build_legacy_parser().parse_args(["--dry-run", "--jar", str(file)])
        job, = cf.build_jobs(args, config, None, offline=True)
        meta = cf.upload_metadata(args, job)
        required = [(p["slug"], p["projectID"]) for p in meta["relations"]["projects"]
                    if p["type"] == "requiredDependency"]
        expected = {"starengine": 1755415, "curios": 309927}
        if line.startswith("forge-"):
            expected["mixinbooster"] = 980731
        kind = channel(build.line_version(line))
        require(expected == dict(required) and len(required) == len(expected),
                f"{line}: incorrect CurseForge dependencies")
        require(job["ver"] == build.line_version(line) and job["_line"] == line.replace("-", "_"), f"{line}: wrong jar")
        require(meta["releaseType"] == kind, f"{line}: incorrect publishing channel")


def same_payload(old, new):
    """ZIP timestamps and build-info.builtAt can differ across reruns of the exact same source."""
    with ZipFile(old) as a, ZipFile(new) as b:
        if set(a.namelist()) != set(b.namelist()):
            return False
        for path in a.namelist():
            one, two = a.read(path), b.read(path)
            if one == two:
                continue
            if path != "META-INF/astral_dice/build-info.json":
                return False
            left, right = json.loads(one), json.loads(two)
            if not left.pop("builtAt", None) or not right.pop("builtAt", None) or left != right:
                return False
    return True


def existing_assets(folder, info, build, source_commit=""):
    """Preflight all assets before uploading a missing jar. Never overwrite published bytes."""
    require(build.lines == LINES, "GitHub requires all platforms")
    require(info["tag_name"] == build.version and info["draft"] is False,
            "Refusing to edit a draft or mismatched tag")
    if "immutable" in info:
        require(info["immutable"] is False, "Release is immutable or has an invalid lock state")
    else:
        # Older REST responses can omit the field. Confirm editability before uploading any file.
        state = json.loads(subprocess.check_output(
            ["gh", "release", "view", build.version, "--json", "tagName,isDraft,isImmutable"], text=True))
        require(state.get("tagName") == build.version and state.get("isDraft") is False
                and state.get("isImmutable") is False, "Cannot confirm that this release is editable")
    expected = verify(folder, build, source_commit)
    lines = {build.jar(line): line for line in build.lines}
    for asset in info["assets"]:
        name = asset["name"]
        require(name in expected, f"Unexpected or duplicate release asset: {name}")
        digest = asset.get("digest")
        require(asset["state"] == "uploaded" and isinstance(digest, str) and re.fullmatch(r"sha256:[0-9a-f]{64}", digest),
                f"Cannot verify remote digest of {name}. Inspect the release before retrying.")
        if digest != "sha256:" + expected[name]:
            # Download only a known jar name into a private, empty directory. Never run its contents.
            with TemporaryDirectory() as tmp:
                old = Path(tmp) / name
                subprocess.run(["gh", "release", "download", build.version, "--pattern", name,
                                "--dir", tmp], check=True)
                actual = check_jar(old, build, lines[name], source_commit)
                require(digest == "sha256:" + actual and same_payload(old, folder / name),
                        f"Published {name} differs. Refusing to replace it or mix releases.")
                print(f"Keeping the published {name} (same contents, different build timestamp)")
        del expected[name]
    return list(expected)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--engine", type=Path, help="Verify pinned StarEngine checkout before Gradle")
    parser.add_argument("--tag", default="")
    parser.add_argument("--only", default="")
    parser.add_argument("--targeted", action="store_true", help="Only for manual, selected CurseForge backfill")
    parser.add_argument("--source-commit", default="")
    parser.add_argument("--build-only", action="store_true", help="Allow mixed versions without publishing")
    files = parser.add_mutually_exclusive_group()
    files.add_argument("--stage", type=Path, help="New directory for the exact production set")
    files.add_argument("--verify", type=Path, help="Check the artifact downloaded for publication")
    parser.add_argument("--notes-out", type=Path)
    parser.add_argument("--existing", type=Path, help="JSON metadata of an existing GitHub Release")
    parser.add_argument("--missing-out", type=Path, help="Output filenames of missing GitHub assets")
    parser.add_argument("--cf-out", type=Path, help="Output the validated filenames for CurseForge")
    args = parser.parse_args()
    build = plan(ROOT, args.tag, args.only, args.targeted, args.build_only)
    if args.build_only:
        require(not (args.cf_out or args.existing or args.missing_out or args.targeted),
                "Mixed-version builds cannot publish")
    if args.engine:
        check_engine(args.engine, build)
    if args.notes_out:
        require(not args.targeted and build.kind != "mixed", "GitHub publication requires all platforms")
        args.notes_out.write_text(notes(ROOT, build.version), encoding="utf-8")
    if args.existing or args.missing_out or args.cf_out:
        require(args.verify and args.tag, "Publication checks require --verify and --tag")
    if args.existing or args.missing_out:
        require(args.existing and args.missing_out and not args.targeted, "Both asset paths and all lines required")
        data = json.loads(args.existing.read_text(encoding="utf-8"))
        missing = existing_assets(args.verify, data, build, args.source_commit)
        args.missing_out.write_text("".join(name + "\n" for name in missing), encoding="utf-8")
    if args.stage or args.verify:
        hashes = (stage(ROOT, args.stage, build, args.source_commit) if args.stage
                  else verify(args.verify, build, args.source_commit))
        check_store(args.stage or args.verify, build)
        if args.cf_out:
            args.cf_out.write_text("".join(build.jar(line) + "\n" for line in build.cf_lines), encoding="utf-8")
        for filename, digest in hashes.items():
            print(digest, filename)
    print(f"Validated {build.version} ({build.kind}) with StarEngine {build.engine} on {build.lines}")
    if os.environ.get("GITHUB_OUTPUT"):
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as f:
            print(f"version={build.version}\nchannel={build.kind}\nengine={build.engine}", file=f)
            print(f"targeted={str(args.targeted).lower()}", file=f)


if __name__ == "__main__":
    main()
