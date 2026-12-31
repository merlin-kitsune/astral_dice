"""Offline publication regression tests. All jars, releases and network responses are fixtures."""
import contextlib
import io
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import Mock, patch
from urllib.error import HTTPError
from zipfile import ZipFile

import curseforge_upload as cf
import release_check as rc

RC = "2.0.0-rc.1"
COMMIT = "a" * 40
FORGE, NEO, FUTURE = rc.LINES


def sample_binding():
    config = {"projectId": 1662159, "slug": "astral-dice", "lines": []}
    for line in rc.LINES:
        loader, mc = line.split("-")
        required = {"curios": 309927, "starengine": 1755415}
        if line == FORGE:
            required["mixinbooster"] = 980731
        relations = [dict(slug=slug, projectID=pid, type="requiredDependency") for slug, pid in required.items()]
        config["lines"].append(dict(key=line.replace("-", "_"), loader=loader, mc=mc, relations=relations))
    return config


class TestBuild(unittest.TestCase):
    def setUp(self):
        tmp = TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.dist = self.root / "dist"
        for line in rc.LINES:
            self.set_version(line)
        self.build = rc.plan(self.root, RC)

    def set_version(self, line, value=RC, engine=RC):
        folder = self.root / line
        folder.mkdir(exist_ok=True)
        (folder / "gradle.properties").write_text(
            f"mod_version={value}+{line.replace('-', '_')}\nstarengine_version={engine}\n"
            f"minecraft_version={line.split('-')[1]}\n", encoding="utf-8")

    def jar(self, line, folder=None, *, built="today", commit=COMMIT, content=b"test", change=None,
            suffix="", major=None, booster=True, maid_minimum=6):
        loader, mc = line.split("-")
        name = self.build.jar(line)
        dest = (folder or self.root / line / "build/libs") / name
        dest.parent.mkdir(exist_ok=True, parents=True)
        v = self.build.line_version(line) + "+" + line.replace("-", "_")
        deps = {loader: rc.LOADERS[line], "minecraft": f"[{mc}]", "curios": rc.CURIOS[line],
                "starengine": f"[{RC},2.0.0-snapshot),[2.0.0],[2.0.0+{line.replace('-', '_')}]"}
        deps.update(change or {})
        provider = "[47,48)" if line == FORGE else "[1,)"
        desc = f'modLoader="javafml"\nloaderVersion="{provider}"\n'
        desc += f'[[mods]]\nmodId="astral_dice"\nversion="{v}"\n'
        flag = 'mandatory=true' if line == FORGE else 'type="required"'
        for key, val in deps.items():
            desc += f'[[dependencies.astral_dice]]\nmodId="{key}"\nversionRange="{val}"\n{flag}\nside="BOTH"\n'
        optional = 'mandatory=false' if line == FORGE else 'type="optional"'
        for addon, minimum in (("astral_dice_kubejs", 3), ("touhou_little_maid_astra_dice", maid_minimum)):
            if line == FUTURE and addon == "touhou_little_maid_astra_dice":
                continue
            spec = f"[1.0.0-rc,1.0.0-snapshot),[1.0.0,1.0.0-pre),[1.0.0-pre.{minimum},)"
            desc += (f'[[dependencies.astral_dice]]\nmodId="{addon}"\nversionRange="{spec}"\n'
                     f'{optional}\nordering="NONE"\nside="BOTH"\n')
        with ZipFile(dest, "w") as z:
            if line == FORGE and booster:
                desc += ('[[dependencies.astral_dice]]\nmodId="mixinbooster"\nversionRange="[0.1.3,)"\n'
                         'mandatory=false\nside="BOTH"\n')
                z.writestr("com/merlinkitsune/astral_dice/init/MixinRuntimeGate.class", b"gate")
            desc += suffix
            header = b"\xca\xfe\xba\xbe\x00\x00" + (major or rc.CLASS_VERSIONS[line]).to_bytes(2, "big")
            z.writestr("com/merlinkitsune/astral_dice/AstralDiceMod.class", header + content)
            z.writestr("META-INF/" + ("mods.toml" if line == FORGE else "neoforge.mods.toml"), desc)
            if line != FUTURE:
                z.writestr("META-INF/astral_dice/build-info.json", json.dumps(
                    dict(builtAt=built, version=v, commit=commit)))
        return dest

    def staged(self):
        for line in self.build.lines:
            self.jar(line)
        return rc.stage(self.root, self.dist, self.build, COMMIT)

    def release(self):
        assets = [{"name": name, "state": "uploaded", "digest": "sha256:" + digest}
                  for name, digest in self.staged().items()]
        return dict(tag_name=RC, draft=False, immutable=False, assets=assets)

    def test_channel(self):
        for version, kind in [("2.0.0", "release"), (RC, "beta"), ("2.0.0-pre.3", "beta"),
                              ("2.0.0-alpha.1", "alpha"), ("27.1-SNAPSHOT.30", "snapshot")]:
            self.assertEqual(kind, rc.channel(version))
        for bad in ["2.0.0-rc.1-extra", "v2.0.0", "2.0.0-rc.1\n", "../x", "2.0.0+forge_1.20.1"]:
            self.assertRaises(ValueError, rc.channel, bad)

    def test_tag_and_suffix(self):
        for wrong in ("1.6.4", "v" + RC, RC + "+forge_1.20.1"):
            self.assertRaises(ValueError, rc.plan, self.root, wrong)
        for line in rc.LINES:
            self.set_version(line, "27.1-SNAPSHOT.30")
        self.assertEqual("snapshot", rc.plan(self.root).kind)
        self.assertRaises(ValueError, rc.plan, self.root, "27.1-SNAPSHOT.30")
        self.set_version(FORGE, "27.1-SNAPSHOT.30+other")
        self.assertRaises(ValueError, rc.plan, self.root)

    def test_no_snapshot_engine_for_distributable_versions(self):
        snapshot = "27.1-SNAPSHOT.30"
        for version in ("2.0.0", RC, "2.0.0-pre.12"):
            for line in rc.LINES:
                self.set_version(line, version, snapshot)
            self.assertRaises(ValueError, rc.plan, self.root, version)
            self.assertRaises(ValueError, rc.plan, self.root, version, FORGE, targeted=True)
        for line in rc.LINES:
            self.set_version(line, snapshot, snapshot)
        self.assertEqual("snapshot", rc.plan(self.root).kind)

    def test_pin(self):
        self.set_version(NEO, engine="2.0.0-pre.6")
        self.assertRaises(ValueError, rc.plan, self.root)
        self.set_version(NEO)
        workflow = self.root / ".github/workflows/build.yml"
        workflow.parent.mkdir(parents=True)
        workflow.write_text(f"repository: merlin-kitsune/StarEngine\n  ref: {COMMIT} # StarEngine {RC}\n",
                            encoding="utf-8")
        for line in rc.LINES:
            with (self.root / line / "gradle.properties").open("a", encoding="utf-8") as out:
                out.write(f"lib_version={RC}\n")
        with patch.object(subprocess, "check_output", return_value=COMMIT):
            rc.check_engine(self.root, self.build, self.root)
        with patch.object(subprocess, "check_output", return_value="b" * 40):
            self.assertRaises(ValueError, rc.check_engine, self.root, self.build, self.root)

    def test_mixed_and_backfill(self):
        self.set_version(NEO, "2.0.0-pre.12")
        self.assertRaises(ValueError, rc.plan, self.root, RC, FORGE)
        self.assertRaises(ValueError, rc.plan, self.root, RC, NEO, targeted=True)
        self.assertRaises(ValueError, rc.plan, self.root, "1.6.4", build_only=True)
        mixed = rc.plan(self.root, RC, build_only=True)
        self.assertEqual("mixed", mixed.kind)
        self.assertIn("pre.12", mixed.jar(NEO))
        self.build = rc.plan(self.root, RC, FORGE + ", " + FUTURE, targeted=True)
        self.assertEqual((FORGE, FUTURE), self.build.lines)
        self.assertEqual(2, len(self.staged()))

    def test_targeted_output(self):
        outputs = self.root / "output"
        argv = ["release_check.py", "--targeted", "--only", FORGE, "--tag", RC]
        with patch.object(rc, "ROOT", self.root), patch.object(os, "environ", {"GITHUB_OUTPUT": str(outputs)}), \
                patch.object(sys, "argv", argv):
            rc.main()
        self.assertIn("targeted=true", outputs.read_text(encoding="utf-8").splitlines())

    def test_publication_arguments(self):
        with patch.object(rc, "ROOT", self.root):
            for extra in (["--build-only", "--cf-out", "plan"], ["--build-only", "--existing", "meta"],
                          ["--existing", "meta"], ["--missing-out", "list"],
                          ["--only", FORGE, "--targeted", "--notes-out", "notes"]):
                argv = ["release_check.py", "--tag", RC, "--verify", str(self.dist), *extra]
                with patch.object(sys, "argv", argv), self.assertRaises(ValueError):
                    rc.main()

    def test_selections(self):
        self.assertEqual(rc.LINES, rc.plan(self.root, RC, NEO).lines)
        self.assertEqual((NEO,), rc.plan(self.root, RC, NEO).cf_lines)
        for wrong in [",", "forge", FORGE + ",", NEO + "," + NEO, "  ", "bad\nfile=0"]:
            self.assertRaises(ValueError, rc.plan, self.root, RC, wrong, targeted=True)
        self.assertRaises(ValueError, rc.plan, self.root, only=FORGE, targeted=True)

    def test_notes_and_fallback(self):
        self.assertEqual(3, rc.notes(self.root, RC).count(".jar"))
        folder = self.root / "release" / RC
        folder.mkdir(parents=True)
        for suffix, text in [("_ZH", "中文"), ("", "English")]:
            file = "CHANGELOG" + suffix + ".md"
            (self.root / file).write_text(f"## {RC}\n- {text}\n## 1.6.4\n- old", encoding="utf-8")
            page = folder / ("PLAYER_" + file)
            page.write_text(f"# {RC}\n- {text}\nMixin Booster Sinytra Connector StarEngine", encoding="utf-8")
            if suffix:
                with self.assertRaises((FileNotFoundError, ValueError)):
                    rc.notes(self.root, RC)
        body = rc.notes(self.root, RC)
        self.assertLess(body.index("中文"), body.index("English"))
        page.write_text(f"# {RC}\n- changed\nMixin Booster Sinytra Connector StarEngine", encoding="utf-8")
        self.assertRaises(ValueError, rc.notes, self.root, RC)

    def test_stage_and_store(self):
        self.assertEqual(3, len(self.staged()))
        with patch.object(cf, "load_binding", side_effect=sample_binding), \
                patch.object(cf, "api_upload", side_effect=AssertionError), \
                patch.object(cf, "resolve_token", side_effect=AssertionError):
            rc.check_store(self.dist, self.build)
        (self.dist / "old-dev.jar").touch()
        self.assertRaises(ValueError, rc.verify, self.dist, self.build)

    def test_engine_range_and_entry_point(self):
        for line in rc.LINES:
            for spec in (f"[{RC},)", f"[{RC},2.0.0-snapshot),[2.0.0],[2.0.0+wrong]"):
                bad = self.jar(line, change={"starengine": spec})
                self.assertRaises(ValueError, rc.check_jar, bad, self.build, line)
            self.assertRaises(ValueError, rc.check_jar, self.jar(line, major=52), self.build, line)
            self.assertRaises(ValueError, rc.check_jar, self.jar(line, content=b""), self.build, line)
            duplicate = '[[dependencies.astral_dice]]\nmodId="starengine"\n'
            self.assertRaises(ValueError, rc.check_jar, self.jar(line, suffix=duplicate), self.build, line)
            embedded = self.jar(line)
            with ZipFile(embedded, "a") as z:
                z.writestr("com/merlinkitsune/starengine/StarEngineLib.class", b"embedded")
            self.assertRaises(ValueError, rc.check_jar, embedded, self.build, line)

    def test_store_checks_project_ids(self):
        self.staged()
        config = sample_binding()
        config["lines"][0]["relations"][-1]["projectID"] = 1  # Wrong Forge Mixin Booster.
        with patch.object(cf, "load_binding", return_value=config):
            self.assertRaises(ValueError, rc.check_store, self.dist, self.build)
            self.assertRaises(ValueError, rc.check_store, self.dist, rc.plan(self.root, RC, FORGE, targeted=True))
            rc.check_store(self.dist, rc.plan(self.root, RC, NEO, targeted=True))

    def test_tlmdice_minimum(self):
        for line in (FORGE, NEO):
            with self.subTest(line=line):
                rc.check_jar(self.jar(line, maid_minimum=6), self.build, line)
                with self.assertRaisesRegex(ValueError, "incorrect optional dependency touhou_little_maid_astra_dice"):
                    rc.check_jar(self.jar(line, maid_minimum=5), self.build, line)
        rc.check_jar(self.jar(FUTURE), self.build, FUTURE)

    def test_wrong_metadata(self):
        for dep in ("forge", "curios", "minecraft", "starengine"):
            with self.subTest(dep=dep):
                file = self.jar(FORGE, change={dep: "[0,)"})
                self.assertRaises(ValueError, rc.check_jar, file, self.build, FORGE)
        self.assertRaises(ValueError, rc.check_jar, self.jar(NEO, commit="wrong"), self.build, NEO, COMMIT)

    def test_frozen_release(self):
        info = self.release()
        with patch.object(subprocess, "run", side_effect=AssertionError):
            self.assertEqual([], rc.existing_assets(self.dist, info, self.build))
            missing = info["assets"].pop()
            self.assertEqual([missing["name"]], rc.existing_assets(self.dist, info, self.build))
            for extra in (dict(tag_name="wrong"), dict(draft=True), dict(immutable=True), dict(immutable=None),
                          dict(immutable=0), dict(immutable="false"),
                          dict(assets=info["assets"] * 2)):
                self.assertRaises(ValueError, rc.existing_assets, self.dist, info | extra, self.build)
            for change in [dict(digest=None), dict(state="starter"), dict(name="foreign.jar")]:
                self.assertRaises(ValueError, rc.existing_assets, self.dist,
                                  info | {"assets": [missing | change]}, self.build)

    def test_release_without_immutable_needs_confirmation(self):
        info = self.release()
        del info["immutable"]
        state = dict(tagName=RC, isDraft=False, isImmutable=False)
        with patch.object(subprocess, "check_output", return_value=json.dumps(state)) as view:
            self.assertEqual([], rc.existing_assets(self.dist, info, self.build))
            view.assert_called_once_with(["gh", "release", "view", RC, "--json", "tagName,isDraft,isImmutable"],
                                         text=True)
            for reply in [{}, state | dict(isDraft=True), state | dict(isImmutable=True), state | dict(tagName="old")]:
                view.return_value = json.dumps(reply)
                self.assertRaises(ValueError, rc.existing_assets, self.dist, info, self.build)
            view.side_effect = subprocess.CalledProcessError(1, "gh")
            self.assertRaises(subprocess.CalledProcessError, rc.existing_assets, self.dist, info, self.build)

    def test_release_and_snapshot_engine_dependencies(self):
        self.assertRaises(ValueError, rc.check_jar, self.jar(FORGE, booster=False), self.build, FORGE)
        for version, cap in (("2.0.0", "3.0.0"), ("27.1-SNAPSHOT.30", "27.2-alpha")):
            for line in rc.LINES:
                self.set_version(line, version, version)
            self.build = rc.plan(self.root)
            for line in rc.LINES:
                full = version + "+" + line.replace("-", "_")
                for spec in (f"[{version},)", f"[{full}]", f"[{version},{cap})"):
                    rc.check_jar(self.jar(line, change=dict(starengine=spec)), self.build, line)
                for spec in ("[1.0.0,)", f"[{version}]", f"[{version},{version})", f"[{version},1.9.9)",
                             f"[{version},", f"[{version},garbage)", f"[{version},)tail", f"[{version}+wrong]"):
                    self.assertRaises(ValueError, rc.check_jar,
                                      self.jar(line, change=dict(starengine=spec)), self.build, line)

    def test_rerun_and_payload_drift(self):
        info = self.release()
        for content, commit, ok in [(b"test", COMMIT, True), (b"changed", COMMIT, False), (b"test", "bad", False)]:
            file = self.jar(FORGE, self.root / "published", built="yesterday", content=content, commit=commit)
            info["assets"][0]["digest"] = "sha256:" + rc.check_jar(file, self.build, FORGE)

            def download(cmd, check):
                self.assertTrue(check)
                self.assertEqual(["gh", "release", "download", RC, "--pattern", file.name, "--dir"], cmd[:-1])
                shutil.copyfile(file, Path(cmd[-1]) / file.name)

            with patch.object(subprocess, "run", side_effect=download):
                if ok:
                    self.assertEqual([], rc.existing_assets(self.dist, info, self.build, COMMIT))
                else:
                    self.assertRaises(ValueError, rc.existing_assets, self.dist, info, self.build, COMMIT)
        with patch.object(subprocess, "run", side_effect=subprocess.CalledProcessError(1, "gh")):
            self.assertRaises(subprocess.CalledProcessError, rc.existing_assets, self.dist, info, self.build, COMMIT)


class TestReceipt(unittest.TestCase):
    def test_unambiguous_positive_id(self):
        for obj in ({"id": 15}, {"data": {"id": "15"}}, {"fileID": 15, "fileId": "15"}):
            self.assertEqual(15, cf.extract_file_id(json.dumps(obj)))
        for obj in ({"data": {"fileID": 12}}, {"data": {"fileId": 12}},
                    [], 1, {}, {"id": 1, "data": {"id": 2}}, {"id": 0}, {"id": "null"}, {"id": True},
                    {"fileID": []}, {"id": -1}, {"id": 2.1}):
            self.assertIsNone(cf.extract_file_id(json.dumps(obj)))
        self.assertIsNone(cf.extract_file_id("<html>"))
        self.assertIsNone(cf.extract_file_id('{"id": 12, "id": 13}'))
        self.assertIsNone(cf.extract_file_id('{"id": 12, "data": {"fileId": 13}}'))

    def test_stop_batch_without_resending(self):
        jobs = [dict(jar=Path(f"{i}.jar"), _relations=[]) for i in range(3)]
        ctx = dict(opener=None, project_id=0, token=None)
        good = (200, '{"id": 42}')
        for bad in ((200, "ok"), (200, "{}"), (503, "err"), (0, ""), good, TimeoutError()):
            sent = []
            with patch.object(cf, "api_upload", side_effect=[good, bad]) as api, \
                    patch.object(cf, "upload_metadata", return_value={}), contextlib.redirect_stdout(io.StringIO()):
                self.assertFalse(cf.upload_jobs(ctx, None, jobs, cf.StepLog(), sent))
                self.assertEqual(2, api.call_count)
                self.assertEqual([("0.jar", 42), ("1.jar", None)], sent)

    def test_upload_entry_points(self):
        binding = sample_binding()
        context = dict(opener=None, project_id="1662159", token="fixture", proxy=None, binding=binding,
                       token_src="test", api_key_src="test")
        catalog = {"types": {"1": "Environment", "2": "Minecraft 1", "3": "Modloader"},
                   "versions": [{"id": n, "gameVersionTypeID": group, "name": value}
                                for n, (group, value) in enumerate([(1, "Client"), (1, "Server"), (2, "1.20.1"),
                                                                   (2, "1.21.1"), (2, "26.1.2"), (3, "Forge"),
                                                                   (3, "NeoForge")], 1)]}
        with TemporaryDirectory() as tmp, patch.object(cf, "make_ctx", return_value=context), \
                patch.object(cf, "load_catalog", return_value=(catalog, "fixture")), \
                patch.object(cf, "load_catalog_offline", return_value=(None, "fixture")), \
                patch.object(cf, "api_upload") as api, contextlib.redirect_stdout(io.StringIO()):
            args = []
            for line in rc.LINES:
                jar = Path(tmp) / f"astral_dice-{RC}+{line.replace('-', '_')}.jar"
                jar.write_bytes(b"fixture")
                args += ["--jar", str(jar)]
            for command in ([], ["push"]):
                api.reset_mock()
                self.assertEqual(0, cf.main(command + args))
                api.assert_not_called()
                api.side_effect = [(200, '{"id":42}'), (200, '{}')]
                self.assertEqual(1, cf.main(command + args + ["--apply"]))
                self.assertEqual(2, api.call_count)
                api.reset_mock()
                api.side_effect = [(200, json.dumps({"id": k})) for k in (1, 2, 3)]
                self.assertEqual(0, cf.main(command + args + ["--apply"]))
                self.assertEqual(3, api.call_count)
                for sent, ids in zip(api.call_args_list, ([3, 6], [4, 7], [5, 7])):
                    meta = sent.args[3]
                    self.assertEqual(meta["gameVersions"], [1, 2, *ids])
                    self.assertEqual(meta["releaseType"], "beta")
                    self.assertEqual(meta["changelog"], "")
            for wrong in (catalog["versions"][1:], catalog["versions"] + catalog["versions"][:1]):
                api.reset_mock()
                with patch.object(cf, "load_catalog", return_value=(catalog | {"versions": wrong}, "fixture")):
                    self.assertRaises(SystemExit, cf.main, args + ["--apply"])
                api.assert_not_called()

    def test_wrong_batch_stops_before_first_post(self):
        ctx = dict(opener=None, project_id="1662159", token="fixture", binding=sample_binding())
        with TemporaryDirectory() as tmp, patch.object(cf, "make_ctx", return_value=ctx), \
                patch.object(cf, "load_catalog", return_value=(None, "fixture")), \
                patch.object(cf, "plan_ids", return_value=([1, 2, 3, 4], {})), patch.object(cf, "api_upload") as api:
            first = Path(tmp) / f"astral_dice-{RC}+forge_1.20.1.jar"
            other = Path(tmp) / f"starengine-neoforge-1.21.1-{RC}.jar"
            snapshot = Path(tmp) / "astral_dice-27.1-SNAPSHOT.30+neoforge_1.21.1.jar"
            for path in (first, other, snapshot):
                path.write_bytes(b"fixture")
            args = cf.build_legacy_parser().parse_args(["--jar", str(snapshot), "--dry-run"])
            job, = cf.build_jobs(args, ctx["binding"], None, offline=True)
            self.assertEqual(job["releaseType"], "snapshot")
            for command in ([], ["push"]):
                for last, cause in ((first, "重复"), (other, "分别上传"), (snapshot, "开发快照")):
                    with self.assertRaisesRegex(SystemExit, cause):
                        cf.main(command + ["--jar", str(first), "--jar", str(last), "--release-type", "release", "--apply"])
                    api.assert_not_called()

    def test_transport_does_not_forward_or_replay_failed_posts(self):
        self.assertIsNone(cf.NoRedirect().redirect_request(None, None, 307, "", {}, "https://example.invalid"))
        with TemporaryDirectory() as tmp, patch.object(cf, "_curl_multipart") as fallback:
            jar = Path(tmp) / "sample.jar"
            jar.write_bytes(b"fixture")
            opener = Mock()
            for status in (301, 307, 401, 403, 500, 503):
                opener.open.side_effect = HTTPError("", status, "fixture", {}, io.BytesIO(b"error"))
                self.assertEqual((status, "error"), cf.api_upload(opener, 1, "fixture", {}, jar))
            fallback.assert_not_called()
            self.assertEqual(6, opener.open.call_count)
            opener.open.side_effect = HTTPError("", 403, "fixture", {}, io.BytesIO(b"cf-mitigated"))
            cf.api_upload(opener, 1, "fixture", {}, jar)
            fallback.assert_called_once()

    def test_upload_error_preserves_type_without_private_details(self):
        out = io.StringIO()
        job = dict(jar=Path("1.jar"), _relations=[])
        ctx = dict(opener=None, project_id=1, token=None)
        with patch.object(cf, "api_upload", side_effect=TimeoutError("private details")), \
                patch.object(cf, "upload_metadata", return_value={}), contextlib.redirect_stdout(out):
            self.assertFalse(cf.upload_jobs(ctx, None, [job], cf.StepLog(), []))
        self.assertIn("TimeoutError", out.getvalue())
        self.assertNotIn("private details", out.getvalue())

    def test_proxy_and_interrupted_response(self):
        with patch.object(cf, "_curl_run", return_value=(0, "")) as curl:
            cf._curl_with_fallback(lambda: ["url"], "proxy")
            curl.assert_called_once_with(["-x", "proxy", "url"])
        failed = subprocess.CompletedProcess([], 18, '{"id": 12}\n__HTTP__200')
        with patch.object(subprocess, "run", return_value=failed) as run:
            self.assertEqual(0, cf._curl_run([])[0])
            self.assertEqual(run.call_args.args[0][:2], [cf.CURL_BIN, "-q"])


if __name__ == "__main__":
    unittest.main()
