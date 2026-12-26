#!/usr/bin/env python3
"""离线审计回归。负例仅修改内存副本，无需启动游戏或改动玩家文件。"""
from contextlib import redirect_stdout
import io
import sys
import unittest
from unittest.mock import patch

import audit_actionbar as bars
import audit_mixin_injection as mixin
from java_scan import LINES, strip

sys.path.insert(0, str(bars.ROOT / "scripts/verify"))
import verify_event_choice_exit as events


class ActionBarTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.files = bars.load(bars.ROOT / LINES[1]) | bars.load(bars.ROOT / "common")
        # 减小负例的扫描集合。保留实际的公共入口、接线、预检、协议等文件。
        cls.sample = {k: v for k, v in cls.files.items() if k in {
            "network/ActionBars.java", "network/ActionBarTransport.java", "network/ModPayloads.java",
            "client/ModClientEvents.java", "client/EventChoiceScreen.java", "client/TargetSelectionClient.java",
            "item/card/BaseEffectCardItem.java", "item/sign/SignActionBar.java", "event/EventAnimationLock.java",
        }}

    def scan(self, text):
        return bars.scan(LINES[1], self.sample | {"Probe.java": strip(text)})

    def test_comments_strings_and_chat(self):
        errors, *_ = self.scan('''// player.displayClientMessage(msg, true);
            String code = "gui.setOverlayMessage(a, true)";
            /* ActionBarManager.show(msg, ticks); */
            player.sendSystemMessage(message);
            player.displayClientMessage(Component.translatable("text", x), false);''')
        self.assertEqual([], errors)

    def test_bypasses(self):
        for code in ("p.displayClientMessage(\nComponent.translatable(key, foo(x, y)), true)",
                     "p.sendSystemMessage(msg, true)", "gui.setOverlayMessage(msg, false)",
                     "p.sendOverlayMessage(msg)", "new ActionBarPayload(msg, 60)",
                     "ActionBarTransport.send(player, msg, 40)", "ActionBarManager.show(msg, 20)"):
            with self.subTest(code=code):
                self.assertTrue(self.scan(code)[0])

    def test_packet_receiver_missing_or_twice(self):
        for line in LINES:
            forge = line == LINES[0]
            name = "network/ModNetwork.java" if forge else "network/ModPayloads.java"
            text = strip((bars.ROOT / line / bars.JAVA / name).read_text("utf-8-sig"))
            for altered in (text.replace("ActionBarManager.show(", "ignored("),
                            text + text[text.index("ActionBarManager.show("):]):
                issues = bars.contract(self.sample | {name: altered}, line)
                self.assertTrue(any("仅显示一次" in issue for issue in issues), line)

    def test_key_resolution(self):
        errors, keys, colors, _ = self.scan('''
            String text = "not_a_translation";
            ActionBars.notice(player, com.merlinkitsune.astral_dice.event.EventAnimationLock.NOTICE_KEY, text);
            Component msg = Component.translatable("msg.astral_dice.need_dice").withStyle(SignActionBar.DEFAULT_COLOR);
            ActionBars.send(player, msg);''')
        self.assertNotIn("not_a_translation", keys)
        self.assertIn("YELLOW", colors["msg.astral_dice.event_animating"])
        for name in ("event_animating", "need_dice"):
            self.assertTrue(any(name in issue and "RED" in issue for issue in errors))

    def test_ui_only_and_missing_localization(self):
        ui = "terminal.astral_dice.study"
        _, keys, *_ = self.scan(f'Component.translatable("{ui}");')
        self.assertNotIn(ui, keys)
        self.assertEqual([], list(bars.translations({ui: "§aUI"}, set())))
        for doc in ({}, {ui: " "}, {ui: "§rtest"}):
            self.assertTrue(list(bars.translations(doc, {ui})))


class ExitTests(unittest.TestCase):
    def test_event_warning_drawn_once_after_menu_blur(self):
        for line in LINES:
            draw = "extractRenderState" if line == "neoforge-26.1.2" else "render"
            with self.subTest(line=line):
                client = bars.ROOT / line / bars.JAVA / "client"
                screen = strip((client / "EventChoiceScreen.java").read_text("utf-8-sig"))
                layers = strip((client / "ModClientEvents.java").read_text("utf-8-sig"))
                frame = events.compact(events.method(screen, draw))
                overlay = events.compact(events.method(layers.split("class ActionBarOverlay", 1)[1], "render"))
                self.assertTrue(events.ordered(overlay, "if(mc.screeninstanceofEventChoiceScreen)return;",
                                               "ActionBarManager.render("))
                self.assertTrue(events.ordered(frame, f"super.{draw}(", "if(this.minecraft.screen==this){",
                                               "ActionBarManager.render("))
                self.assertEqual(1, frame.count("ActionBarManager.render("))
                self.assertNotIn("gui.", events.compact(events.method(screen, "originY")))
                self.assertTrue(events.ordered(frame, "pose.translate(0,actionBarOffset(",
                                               "ActionBarManager.render(", "finally{pose.pop"))

    def test_negative_paths(self):
        for line in LINES:
            base = bars.ROOT / line / bars.JAVA
            suffix = "Message" if line == LINES[0] else "Payload"
            screen, server, packet = [strip((base / name).read_text("utf-8-sig")) for name in
                                      ("client/EventChoiceScreen.java", "event/EventChoiceManager.java",
                                       f"network/EventChoiceCancel{suffix}.java")]
            self.assertEqual([], events.inspect(line, screen, server, packet))
            for modified in (
                (screen.replace("ActionBars.localNotice(", "oldWarning("), server, packet),
                (screen.replace("this.escalationWarned = true;", "this.escalationWarned = true; requestExit();"), server, packet),
                (screen.replace("this.escHeld = false;", ""), server, packet),
                (screen, server.replace("session.token != token", "false"), packet),
                (screen, server.replace("session.resolving = 0;", "return;"), packet),
                (screen, server, packet.replace('"esc"', '"other"')),
            ):
                with self.subTest(line=line):
                    self.assertTrue(events.inspect(line, *modified))


class MixinTests(unittest.TestCase):
    def check(self, methods, selectors, points, minimum=2, maximum=-1, expected=-1):
        with patch.object(mixin, "bytecode", return_value=methods):
            return mixin.validate(None, ["Test"], selectors, points, minimum, maximum, expected)

    def test_aggregate_per_class(self):
        methods = {"a()V": [(2, "read")], "b()V": [(2, "read")]}
        self.assertEqual("Test=2", self.check(methods, ["a", "b"], [("read", -1)]))
        with self.assertRaises(ValueError):
            self.check({"a()V": [(1, "read"), (2, "read")], "b()V": []}, ["a", "b"], [("read", -1)])

    def test_exclusive_overloads_may_forward_to_the_injected_overload(self):
        short, full = "drop(F)F", "drop(FLSlot;)F"
        calls = [(29, "visit"), (67, "visit")]
        def wrapper(member, *extra):
            code = mixin.MethodCode()
            code.extend([(0, "HEAD"), (5, member)])
            code.opcodes = ["fload_0", *extra, "aconst_null", "invokestatic", "freturn"]
            return code

        methods = {short: wrapper("LTest;" + full), full: calls}
        for pair in ([short, full], [full, short]):
            self.assertEqual("Test=1", self.check(methods, pair, [("visit", 1)], 1, 1))
        for body in (mixin.MethodCode(), wrapper("LOther;" + full), wrapper("LTest;" + full, "ifeq"),
                     wrapper("LTest;" + full, "invokestatic"), calls):
            with self.subTest(body=body), self.assertRaises(ValueError):
                self.check({short: body, full: calls}, [short, full], [("visit", 1)], 1, 1)
        with self.assertRaises(ValueError):
            self.check({short: methods[short], full: calls[:1]}, [short, full], [("visit", 1)], 1, 1)
        with self.assertRaises(ValueError):
            self.check({"other(F)F": methods[short], full: calls}, ["other(F)F", full], [("visit", 1)], 1, 1)
        with patch.object(mixin, "bytecode", side_effect=[methods, {short: [], full: calls}]):
            with self.assertRaisesRegex(ValueError, "未覆盖方法"):
                mixin.validate(None, ["Test", "Other"], [short, full], [("visit", 1)], 1, 1, -1)

    def test_distinct_sites_and_required_branches(self):
        methods = {"hurt()V": [(7, "die"), (11, "post")]}
        self.check(methods, ["hurt"], [("die", -1), ("post", -1)])
        for points in ([("die", -1), ("die", 0)], [("die", 0), ("missing", -1)]):
            with self.assertRaises(ValueError):
                self.check(methods, ["hurt"], points)
        with self.assertRaises(ValueError):
            self.check({"hurt()V": [(1, "die"), (2, "die")]}, ["hurt"], [("die", -1), ("post", -1)])

    def test_ordinal_allow_and_debug_expect(self):
        methods = {"a()V": [(3, "read"), (8, "read")]}
        with self.assertRaises(ValueError):
            self.check(methods, ["a"], [("read", -1)], 1, 1)
        self.check(methods, ["a"], [("read", -1)], 1, -1, 1)
        with redirect_stdout(io.StringIO()) as output:
            self.check(methods, ["a"], [("read", 1)], 1, -1, 2)
        self.assertIn("WARN", output.getvalue())

    def test_historical_crashes(self):
        for name in mixin.VIBRATIONS:
            with self.assertRaises(ValueError):
                mixin.critical(LINES[0], name, "Inject", "Holder<GameEvent> e,", ["canReceiveVibration"], "", 1)
        with self.assertRaises(ValueError):
            mixin.critical(LINES[0], mixin.EFFECTS, "Redirect", "", ["renderEffects"],
                           '@At(value="INVOKE",target="Ljava/util/List;of(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/List;")', 2)

    def test_mixed_shifts_need_asm_evidence(self):
        with self.assertRaises(mixin.Unknown):
            mixin.invocations('{@At(value="INVOKE",target="LTest;read()V"),'
                              '@At(value="INVOKE",target="LTest;read()V",shift=At.Shift.AFTER)}')

    def test_selector_arrays_do_not_drop_constants(self):
        self.assertEqual(["a()V", "b"], mixin.method_names('{"a" + "()V", "b"}'))
        for expr in ('{"a", SECOND}', '{FIRST, SECOND}', '{"a", "b" + DESC}'):
            with self.assertRaises(mixin.Unknown):
                mixin.method_names(expr)

    def test_render_pair_requires_one_each(self):
        for target in mixin.RENDER_TARGETS:
            methods = {"renderEffects()V": [(2, target), (7, target)]}
            with patch.object(mixin, "bytecode", return_value=methods), self.assertRaises(ValueError):
                mixin.validate(None, ["Test"], ["renderEffects"], [(target, -1)], 1, -1, -1, target)

    def test_spell_head_is_not_a_death_branch(self):
        with self.assertRaises(ValueError):
            mixin.critical(LINES[2], mixin.SPELL, "Inject", "astralDice$completeSpellHit(",
                           ["hurtServer"], '@At("HEAD")', 2)

    def test_missing_redirect_with_unavailable_bytecode(self):
        original = mixin.Path.read_text

        def without_second(path, *args, **kwargs):
            text = original(path, *args, **kwargs)
            if path.name == "EffectRenderingInventoryScreenMixin.java":
                return text[:text.rindex("@Redirect(")]
            return text

        with patch.object(mixin.Path, "read_text", without_second), \
                patch.object(mixin, "bytecode", side_effect=mixin.Unknown("missing jar")), \
                redirect_stdout(io.StringIO()):
            failures, pending = mixin.audit(bars.ROOT / LINES[0])
        self.assertTrue(pending)
        self.assertEqual(1, len(failures))
        self.assertIn("Ljava/util/List;of", failures[0])
        self.assertIsNone(mixin.unresolved_rule(mixin.SPELL, "Inject", 2, "void other()", ""))

    def test_constant_redirect_preserves_sibling_check(self):
        body = 'method="renderEffects", at=@At(value="INVOKE", target=DESCRIPTOR)'
        for target, callback in mixin.RENDER_TARGETS.items():
            pending = mixin.unresolved_rule(mixin.EFFECTS, "Redirect", 1, "private Object " + callback + " (", body)
            self.assertEqual(target, pending)
            self.assertEqual(1, len(set(mixin.RENDER_TARGETS) - {pending}))
        self.assertIsNone(mixin.unresolved_rule(mixin.EFFECTS, "Redirect", 1, "void other()", body))

    def test_wrong_kind_is_not_pending(self):
        body = "method=METHOD, at=@At(target=DESCRIPTOR)"
        for callback in mixin.RENDER_TARGETS.values():
            handler = "private Object " + callback + "("
            self.assertIsNone(mixin.unresolved_rule(mixin.EFFECTS, "Inject", 1, handler, body))
            self.assertIsNone(mixin.unresolved_rule(mixin.EFFECTS, "Redirect", 2, handler, body))
        self.assertIsNone(mixin.unresolved_rule(mixin.SPELL, "Redirect", 2,
                                                "void astralDice$completeSpellHit(", body))

    def test_missing_evidence(self):
        with self.assertRaises(mixin.Unknown):
            mixin.bytecode(bars.ROOT / "missing-test-artifact.jar", "Probe")
        with self.assertRaises(mixin.Unknown):
            mixin.invocations('@At("INVOKE_ASSIGN")')
        with self.assertRaises(mixin.Unknown):
            self.check({"a()V": [], "a(I)V": []}, ["a"], [("HEAD", -1)])
        with patch.object(mixin, "audit", return_value=([], ["missing"])), \
                patch.object(sys, "argv", ["audit"]), redirect_stdout(io.StringIO()):
            self.assertEqual(2, mixin.main())


if __name__ == "__main__":
    unittest.main()
