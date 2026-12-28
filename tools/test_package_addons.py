"""Offline regression checks for the local addon bundle. No real run directory or Gradle needed."""
import contextlib
import hashlib
import io
import json
import shutil
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

import package_addons as pkg


class PlatformChecks(unittest.TestCase):
    def test_kubejs_only_on_26(self):
        line = "neoforge-26.1.2"
        self.assertIn(line, pkg.LINES)
        self.assertNotIn(line, pkg.MAID_LINES)
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            kjs = root / "kjs"
            (kjs / line).mkdir(parents=True)
            (kjs / "gradle.properties").write_text("mod_version=test")
            (kjs / line / "gradle.properties").write_text("kubejs_version=26.1.2-8.0.8")
            with patch.multiple(pkg, ROOT=root, KJS=kjs, MAID=root / "missing"):
                rows = list(pkg.sources(line))
            prod = kjs / line / "build/libs/astral_dice_kubejs-neoforge-26.1.2-test.jar"
            runtime = kjs / line / "build/dev-runtime/kubejs-neoforge-26.1.2-8.0.8.jar"
            mods = root / "run" / line / "mods"
            self.assertCountEqual(rows, [(pkg.KID, prod, root / "build/libs"),
                                         (pkg.KID, prod, mods), ("kubejs", runtime, mods)])

    def test_26_host_needs_no_maid_archive_but_must_match_loader_build(self):
        line = "neoforge-26.1.2"
        version = "2.0.0-pre.11+neoforge_26.1.2"
        host = {"mod_version": version, "starengine_version": "2.0.0-pre.5"}
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            engine = "starengine-" + line
            engine_name = engine + "-" + host["starengine_version"] + ".jar"
            local = root / "maven/starengine" / engine / host["starengine_version"] / engine_name
            local.parent.mkdir(parents=True)
            local.write_bytes(b"engine")
            libs = root / "build/libs"
            libs.mkdir(parents=True)
            shutil.copyfile(local, libs / engine_name)
            name = "astral_dice-" + version + ".jar"
            built = root / line / "build/libs" / name
            built.parent.mkdir(parents=True)
            with patch.multiple(pkg, ROOT=root, MAVEN=root / "maven", MAID=root / "missing"):
                for actual in ("wrong", version):
                    with ZipFile(built, "w") as jar:
                        jar.writestr("META-INF/neoforge.mods.toml", "\n".join(
                            ("[[mods]]", 'modId="astral_dice"', f'version="{actual}"')))
                    shutil.copyfile(built, libs / name)
                    if actual == "wrong":
                        with self.assertRaisesRegex(ValueError, "Host production"):
                            pkg.check_upstream(line, host)
                    else:
                        pkg.check_upstream(line, host)
                with ZipFile(libs / name, "a") as jar:
                    jar.writestr("changed", b"changed")
                with self.assertRaisesRegex(ValueError, "Host production"):
                    pkg.check_upstream(line, host)

    def test_rhino_required_on_both_neoforge_lines(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            assets = root / "scripts/test/resources/test-assets.json"
            assets.parent.mkdir(parents=True)
            assets.write_text(json.dumps({"rhino": {"name": "fixture", "sha512": "test"}}))
            with patch.object(pkg, "ROOT", root), patch.object(pkg, "mod_ids", return_value={"rhino"}):
                with self.assertRaisesRegex(ValueError, "neoforge-1.21.1"):
                    pkg.check_rhino()
                jar = root / "run/neoforge-1.21.1/mods/rhino.jar"
                jar.parent.mkdir(parents=True)
                jar.write_bytes(b"fixture")
                assets.write_text(json.dumps({"rhino": {"name": "fixture",
                                 "sha512": hashlib.sha512(jar.read_bytes()).hexdigest()}}))
                with self.assertRaisesRegex(ValueError, "neoforge-26.1.2"):
                    pkg.check_rhino()


class BundleChecks(unittest.TestCase):
    def setUp(self):
        stack = self.enterContext(contextlib.ExitStack())
        self.root = Path(stack.enter_context(tempfile.TemporaryDirectory()))
        self.mods = self.root / "run/forge-1.20.1/mods"
        self.mods.mkdir(parents=True)
        self.jar = self.root / "example.jar"
        with ZipFile(self.jar, "w") as z:
            z.writestr("META-INF/mods.toml", '[[mods]]\nmodId="astral_dice_kubejs"\n')
        self.dst = self.mods / self.jar.name
        self.index = self.root / "run/.astral-addons.json"
        stack.enter_context(patch.multiple(pkg, ROOT=self.root, INDEX=self.index,
                                           LINES=("forge-1.20.1",), MAVEN=self.root / "maven"))
        stack.enter_context(patch.object(pkg, "sources", return_value=[(pkg.KID, self.jar, self.mods)]))
        stack.enter_context(patch.object(pkg, "check_rhino"))
        stack.enter_context(contextlib.redirect_stdout(io.StringIO()))

    def engine(self, version, *, pin="2.0.0-pre.5", line="neoforge-26.1.2"):
        project = self.root / line
        project.mkdir(exist_ok=True)
        (project / "gradle.properties").write_text("starengine_version=" + pin, encoding="utf-8")
        name = "starengine-" + line
        jar = self.root / "build/libs" / f"{name}-{version}.jar"
        jar.parent.mkdir(parents=True, exist_ok=True)
        with ZipFile(jar, "w") as z:
            z.writestr("META-INF/neoforge.mods.toml", '[[mods]]' + chr(10) + 'modId="starengine"')
        local = pkg.MAVEN / "starengine" / name / version / jar.name
        local.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(jar, local)
        return jar

    def test_only_verified_older_engines_are_removed(self):
        old = self.engine("2.0.0-pre.4")
        keep = [self.engine(v) for v in ("2.0.0-pre.5", "2.0.0-pre.10", "2.0.0-rc.1", "2.0.0",
                                         "2.0.0-pre.1-sources", "2.0.0-pre.3")]
        keep[-1].write_bytes(b"custom")
        pkg.stage()
        self.assertFalse(old.exists())
        self.assertTrue(all(jar.is_file() for jar in keep))
        self.assertTrue(any(pkg.MAVEN.rglob(old.name)))

    def test_reject_redirect_to_loader_output(self):
        old = self.engine("2.0.0-pre.4")
        self.engine("2.0.0-pre.5")
        loader = self.root / "neoforge-26.1.2/build/libs"
        # Simulate a Windows junction without requiring permission to create links.
        resolve = Path.resolve
        with patch.object(Path, "resolve", lambda path: loader if path == old.parent else resolve(path)):
            with self.assertRaisesRegex(ValueError, "Unexpected destination"):
                pkg.stage()
        self.assertTrue(old.exists())
        self.assertFalse(self.index.exists())

    def test_missing_or_unverified_current_jar_keeps_old_versions(self):
        old = self.engine("2.0.0-pre.2")
        self.engine("2.0.0-pre.3")
        pkg.stage()
        self.assertTrue(old.exists())
        self.engine("2.0.0-pre.5").write_bytes(b"modified")
        pkg.stage()
        self.assertTrue(old.exists())

    def test_26_retire_only_previous_managed_addon(self):
        folder = self.root / "run/neoforge-26.1.2/mods"
        old = folder / self.jar.name
        current = self.root / "new.jar"
        shutil.copyfile(self.jar, current)
        with patch.object(pkg, "sources", return_value=[(pkg.KID, self.jar, folder)]):
            pkg.stage()
        with patch.object(pkg, "sources", return_value=[(pkg.KID, current, folder)]):
            pkg.stage()
        self.assertFalse(old.exists())
        self.assertEqual(pkg.digest(current), pkg.digest(folder / current.name))

    def test_never_adopt_manual_copy(self):
        self.dst.write_bytes(self.jar.read_bytes())
        with self.assertRaisesRegex(ValueError, "Unmanaged"):
            pkg.stage()
        self.assertFalse(self.index.exists())

    def test_repeat_and_protect_modifications(self):
        pkg.stage()
        pkg.stage()
        self.assertEqual(json.loads(self.index.read_text())[self.dst.relative_to(self.root).as_posix()],
                         pkg.digest(self.jar))
        self.dst.write_bytes(b"manual edit")
        with self.assertRaisesRegex(ValueError, "modified"):
            pkg.stage()
        self.assertEqual(self.dst.read_bytes(), b"manual edit")

    def test_unrelated_metadata_does_not_block(self):
        with ZipFile(self.mods / "other.jar", "w") as z:
            z.writestr("META-INF/mods.toml", '[[mods]]\nmodId="other"\ncustom=nonstandard')
        pkg.stage()
        self.assertTrue(self.dst.exists())

    def test_conflict_by_id(self):
        (self.mods / "renamed.jar").write_bytes(self.jar.read_bytes())
        with self.assertRaisesRegex(ValueError, "renamed.jar"):
            pkg.stage()
        self.assertFalse(self.dst.exists())

    def test_restore_old_version_if_manifest_write_fails(self):
        pkg.stage()
        old_engine = self.engine("2.0.0-pre.4")
        self.engine("2.0.0-pre.5")
        old = self.dst.read_bytes()
        manifest = self.index.read_bytes()
        with ZipFile(self.jar, "a") as z:
            z.writestr("update", "new version")
        replace = Path.replace

        def fail_manifest(path, target):
            if path.name == "manifest.json":
                raise OSError("simulated failure")
            return replace(path, target)

        with patch.object(Path, "replace", fail_manifest):
            with self.assertRaisesRegex(OSError, "simulated failure"):
                pkg.stage()
        self.assertTrue(old_engine.is_file())
        self.assertEqual(self.dst.read_bytes(), old)
        self.assertEqual(self.index.read_bytes(), manifest)


if __name__ == "__main__":
    unittest.main()
