"""Offline regression checks for the local addon bundle. No real run directory or Gradle needed."""
import contextlib
import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

import package_addons as pkg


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
                                           LINES=("forge-1.20.1",)))
        stack.enter_context(patch.object(pkg, "sources", return_value=[(pkg.KID, self.jar, self.mods)]))
        stack.enter_context(patch.object(pkg, "check_rhino"))
        stack.enter_context(contextlib.redirect_stdout(io.StringIO()))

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
        self.assertEqual(self.dst.read_bytes(), old)
        self.assertEqual(self.index.read_bytes(), manifest)


if __name__ == "__main__":
    unittest.main()
