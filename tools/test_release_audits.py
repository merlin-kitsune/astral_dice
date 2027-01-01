#!/usr/bin/env python3
"""离线审计回归。负例仅修改内存副本，无需启动游戏或改动玩家文件。"""
from contextlib import redirect_stdout
import io
import json
import sys
import tempfile
import unittest
from unittest.mock import patch

import audit_actionbar as bars
import audit_mixin_injection as mixin
import verify_sign_display_names as names
import verify_tooltip_lines as rows
from java_scan import JAVA, LINES, strip

sys.path.insert(0, str(bars.ROOT / "scripts/verify"))
import verify_event_choice_exit as events

sys.path.insert(0, str(bars.ROOT / "scripts/audit"))
import tooltip_color_audit as colors


class TooltipLineTests(unittest.TestCase):
    def test_literal_callers(self):
        key = "tooltip.astral_dice.chip.star_coin_hammer"
        for call in ("Component.translatable", "Component.translatableWithFallback",
                     "tt", "translationString", "I18n.get", "Language.getInstance().getOrDefault"):
            with self.subTest(call=call):
                code = f'{call}(\n/* localized */ "{key}", value)'
                self.assertEqual([key], rows.single_keys(code))
                self.assertEqual([], rows.single_keys(f'/* {call}("{key}") */'))
        self.assertEqual([key], rows.single_keys(f'addSignCounterInline(rows, "{key}");'))
        self.assertEqual([], rows.single_keys(f'addChipLines(rows, "{key}", style);'))

    def test_split_lookup_is_safe(self):
        key = "tooltip.astral_dice.chip.star_coin_hammer"
        call = f'I18n.get("{key}")'
        for expression in [f"TooltipLines.append(rows, {call}, style)",
                           f'TooltipLines.append(out(a, b), Component.translatable("{key}").getString(), style)',
                           f'TooltipLines.split(net.minecraft.client.resources.language.I18n.get("{key}"))',
                           f"TooltipLines.split( /* desc */ {call})"]:
            self.assertEqual([], rows.single_keys(expression))
            self.assertEqual([key], rows.single_keys(expression + "; " + call))
        dynamic = "Language.getInstance().getOrDefault(utilityCardTooltip)"
        self.assertEqual([], list(rows.unsplit_keys(f"TooltipLines.append(rows, {dynamic}, style)")))
        self.assertEqual(["utilityCardTooltip"], list(rows.unsplit_keys(dynamic)))
        self.assertEqual(["tooltipKey()"], list(rows.unsplit_keys("Component.translatableEscape(tooltipKey())")))
        self.assertEqual([key], rows.single_keys(f'addSignCounter(getRows(a, b), "{key}");'))

    def test_chip_and_effect(self):
        chip = 'Component.translatableEscape(tooltipKey()).getString()'
        self.assertTrue(rows.unsplit_dynamic(chip))
        self.assertFalse(rows.unsplit_dynamic(f"TooltipLines.split({chip})"))
        correct = "TooltipLines.append(tooltip, I18n.get(key), style);"
        wrong = "tooltip.add(Component.literal(I18n.get(key)));"
        self.assertTrue(rows.split_effect(correct))
        qualified = "net.minecraft.client.resources.language.I18n.get(key)"
        self.assertTrue(rows.split_effect(f"TooltipLines.append(out(a,b), {qualified}, style);"))
        self.assertFalse(rows.split_effect(f"TooltipLines.append(out({qualified}), other, style);"))
        self.assertFalse(rows.split_effect(wrong))
        self.assertFalse(rows.split_effect(correct + wrong))

    def test_split_helpers_reject_partial_bypasses(self):
        text = "translationString(langKey, args)"
        wrong = "if (args.length == 0) { tooltip.add(Component.translatable(langKey)); return; }"
        for name in ("addChipLines", "addCardLines", "addSignLines", "addSignNoteLines"):
            with self.subTest(name=name):
                if "Sign" in name:
                    body = f"String text = {text}; for (String line : TooltipLines.split(text)) {{}}"
                    self.assertFalse(rows.split_helper(body + "rows.add(Component.literal(text));", name))
                else:
                    body = f"TooltipLines.append(rows, {text}, style);"
                self.assertTrue(rows.split_helper(body, name))
                self.assertFalse(rows.split_helper(wrong + body, name))

    def test_dynamic_callers(self):
        for line in LINES:
            source = (bars.ROOT / line / JAVA / "event/ModTooltipHandler.java").read_text(encoding="utf-8")
            with self.subTest(line=line):
                self.assertEqual([], rows.dynamic_errors(source))
                for route in ("appendTokens", "append"):
                    broken = source.replace(f"AiSignText.{route}(", "single(")
                    self.assertIn(f"missing AiSignText.{route}", rows.dynamic_errors(broken))
                for before, after in [
                        ("addSignNoteLines(tooltip, key, args)",
                         "{ if (args.length == 0) tooltip.add(Component.translatable(key)); "
                         "else addSignNoteLines(tooltip, key, args); }"),
                        ("addSignLines(tooltip, key, args)",
                         "{ tooltip.add(tt(key, args)); addSignLines(tooltip, key, args); }"),
                        ("addChipLines(tooltip, chip.tooltipKey()", "single(tooltip, chip.tooltipKey()"),
                        ("addCardLines(tooltip, utilityCardTooltip)", "single(tooltip, utilityCardTooltip)"),
                        ("addCardLines(tooltip, utilityCardTooltip,", "single(tooltip, utilityCardTooltip,"),
                        ("addChipLines(tooltip, chip.tooltipKey()", "tt(chip.tooltipKey()"),
                        ("addCardLines(tooltip, utilityCardTooltip", "tt(utilityCardTooltip"),
                        ("addCardLines(tooltip, utilityCardTooltip)",
                         "tooltip.add(Component.literal(Language.getInstance().getOrDefault(utilityCardTooltip)))"),
                        ("addSignNoteLines(tooltip, key, args)", "tt(key, args)"),
                        ("addSignLines(tooltip, key, args)", "tt(key, args)"),
                        ("TooltipLines.append(", "single("), ("TooltipLines.split(", "single(")]:
                    self.assertIn(before, source)
                    offset = 0
                    while (pos := source.find(before, offset)) >= 0:
                        offset = pos + len(before)
                        with self.subTest(before=before, after=after, at=pos):
                            errors = rows.dynamic_errors(source[:pos] + after + source[offset:])
                            if after.startswith(("tt(utility", "tt(chip", "tooltip.add(Component.literal")):
                                self.assertIn("multiline chip or utility card passed to a single row", errors)
                            else:
                                self.assertTrue(errors)


class TooltipColorTests(unittest.TestCase):
    def test_damage_reduction_is_a_benefit(self):
        key = "tooltip.astral_dice.chip.little_snake_plush"
        for decrease, increase, problems in [
                ("§a", "§a", 0), ("§c", "§a", 1), ("§a", "§c", 1), ("§c", "§c", 2)]:
            text = f"受到的伤害 {decrease}-%s§7，攻击力 {increase}+%s§7"
            with self.subTest(text=text), patch.object(colors, "get_pairs", return_value=[(key, text)]):
                found = colors.invoke_audit_lang("zh_cn.json", {key: "§7"}, set())
                self.assertEqual(["R1"] * problems, [row[0] for row in found])

    def test_cost_still_requires_red(self):
        self.assertEqual("§c", colors.signed_color("tooltip.astral_dice.chip.test_cost", "-%s", 0))


class ActionBarTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        # 用各线自己的协议、HUD 和选择器；负例只替换内存中的单个文件。
        paths = {
            "network/ActionBars.java", "network/ChatNotices.java", "network/ActionBarTransport.java",
            "client/ModClientEvents.java", "client/EventChoiceScreen.java", "client/TargetSelectionClient.java",
            "item/card/BaseEffectCardItem.java", "item/sign/SignActionBar.java", "event/EventAnimationLock.java",
        }
        shared = bars.load(bars.ROOT / "common")
        cls.samples = {}
        for line in LINES:
            receiver = "network/ModNetwork.java" if line == LINES[0] else "network/ModPayloads.java"
            files = shared | bars.load(bars.ROOT / line)
            cls.samples[line] = {path: files[path] for path in paths | {receiver}}

    def test_clean_routes(self):
        for line, files in self.samples.items():
            with self.subTest(line=line):
                self.assertEqual([], bars.scan(line, files)[0])

    def scan(self, text):
        return bars.scan(LINES[1], self.samples[LINES[1]] | {"Probe.java": strip(text)})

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
                     "ActionBarTransport.send(player, msg, 40)", "ActionBarManager.show(msg, 20)",
                     "ModClientEvents.showActionBar(msg, ticks)", "showActionBar(msg, ticks)"):
            with self.subTest(code=code):
                self.assertTrue(self.scan(code)[0])

    def test_packet_receiver_missing_or_twice(self):
        for line, files in self.samples.items():
            name = "network/ModNetwork.java" if line == LINES[0] else "network/ModPayloads.java"
            text = files[name]
            call = bars.display_entry(line) + "("
            self.assertIn(call, text)
            for altered in (text.replace(call, "ignored("), text + text[text.index(call):],
                            text.replace("msg.durationTicks" if line == LINES[0] else "payload.durationTicks()", "20")):
                issues = bars.contract(files | {name: altered}, line)
                self.assertTrue(any("仅显示一次" in issue for issue in issues), line)

    def test_hud_and_prompts_cannot_bypass_display_entry(self):
        for line, files in self.samples.items():
            tracked = line != "neoforge-26.1.2"
            expected, wrong = (bars.TRACKED, bars.DIRECT) if tracked else (bars.DIRECT, bars.TRACKED)
            hud, target = files[bars.HUD], files[bars.SELECTOR]
            broken = hud.replace(expected.replace(".", "::"), wrong.replace(".", "::"))
            self.assertTrue(bars.contract(files | {bars.HUD: broken}, line), line)
            for method in bars.PROMPT_METHODS:
                start, end = bars.method_span(target, method)
                altered = target[:start] + target[start:end].replace(expected, wrong) + target[end:]
                issues = bars.contract(files | {bars.SELECTOR: altered}, line)
                self.assertTrue(any(method in issue for issue in issues), line)

    def test_avoidance_requires_one_record_and_one_forward(self):
        for line in ("forge-1.20.1", "neoforge-1.21.1"):
            files = self.samples[line]
            hud = files[bars.HUD]
            show = "ActionBarManager.show(msg, ticks);"
            record = "ActionBarAvoidance.recordShow(msg, ticks, now);"
            for altered in (hud.replace(record, ""), hud.replace(show, show + show),
                            hud.replace(show, ""), hud.replace(show, "ActionBarManager.show(msg, 60);"),
                            hud.replace(show, "ActionBarAvoidance.recordShow(msg, 1, now);" + show),
                            hud.replace(record, "").replace(show, show + record)):
                with self.subTest(line=line):
                    self.assertNotEqual(hud, altered)
                    self.assertTrue(any("避让" in issue for issue in bars.contract(files | {bars.HUD: altered}, line)))
            for invocation in (show, "showActionBar(msg, ticks);"):
                extra = hud.replace("public static void showActionBar(",
                                    "void other(){ " + invocation + " } public static void showActionBar(")
                issues = bars.scan(line, files | {bars.HUD: extra})[0]
                self.assertTrue(any("本地反馈" in issue for issue in issues))

    def test_avoidance_applies_offset_before_rendering(self):
        for line in ("forge-1.20.1", "neoforge-1.21.1"):
            files = self.samples[line]
            hud = files[bars.HUD]
            for translation in ("", "pose.translate(0, 0, 0);"):
                with self.subTest(line=line, translation=translation):
                    altered = hud.replace("pose.translate(0, offsetY, 0);", translation)
                    self.assertNotEqual(hud, altered)
                    self.assertTrue(any("避让" in issue for issue in bars.contract(files | {bars.HUD: altered}, line)))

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


class SignNameTests(unittest.TestCase):
    def test_generic_instruction_does_not_hide_unknown_signs(self):
        key = "terminal.astral_dice.advanced.task.2.brief"
        instruction = "• Use sign active"

        def scan(value):
            with patch.object(names, "checks", 0):
                return names.scan_structural("test", {"en": {key: value}, "ja": {}}, [])

        self.assertEqual([], scan(instruction))
        for bad in ("Unknown Sign", "Use Unknown sign active", "Use Sign", "Use sign activity", "Detective Sign"):
            with self.subTest(bad=bad):
                errors = scan(instruction + "\n• " + bad)
                self.assertEqual(1, len(errors))
                self.assertIn(bad, errors[0])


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


class AstralDamageTests(unittest.TestCase):
    def test_skill_rides_block_input_and_transfer_without_blocking_cleanup(self):
        bridge = bars.ROOT / "common" / JAVA / "mixin/bridge"
        for entry, target, method in (("SkillRideMixin", "Player", "wantsToStopRiding"),
                                      ("SkillRideTransferMixin", "Entity", "canRide")):
            for line in LINES:
                config = bars.ROOT / line / "src/main/resources/astral_dice.mixins.json"
                self.assertIn("bridge." + entry, json.loads(config.read_text(encoding="utf-8"))["mixins"])
            code = "".join(strip((bridge / (entry + ".java")).read_text("utf-8")).split())
            self.assertIn(f"@Mixin({target}.class)", code)
            self.assertIn(f'@Inject(method="{method}",at=@At("HEAD"),cancellable=true,require=1)', code)
            self.assertIn("LukaRide.isRiding(", code)
            self.assertIn("callback.setReturnValue(false)", code)
            self.assertEqual(1, code.count("@Inject("))


    def test_apothic_exclusion_is_scoped_to_non_melee_astral_sources(self):
        for line in LINES:
            root = bars.ROOT / line
            data = root / "src/main/resources/data"
            if line != LINES[0]:
                expected = {"astral_dice:" + p.stem for p in (data / "astral_dice/damage_type").glob("*.json")}
                expected.remove("astral_dice:dice_damage")
                for name in ("cannot_critically_strike", "is_non_physical"):
                    tag = data / "apothic_attributes/tags/damage_type" / (name + ".json")
                    values = json.loads(tag.read_text(encoding="utf-8"))
                    self.assertIs(values.get("replace", False), False)
                    self.assertEqual(sorted(expected), sorted(values["values"]))
            config = json.loads((root / "src/main/resources/astral_dice.mixins.json").read_text(encoding="utf-8"))
            for entry in ("bridge.ApothicCriticalStrikeMixin", "bridge.ApothicDefenseMixin"):
                self.assertIn(entry, config["mixins"])
            bridge = root / JAVA / "mixin/bridge"
            code = "".join(strip((bridge / "ApothicCriticalStrikeMixin.java").read_text(encoding="utf-8")).split())
            forge = line == LINES[0]
            package = "attributeslib" if forge else "apothic_attributes"
            self.assertIn(f'@Pseudo@Mixin(targets="dev.shadowsoffire.{package}.impl.AttributeEvents",', code)
            prefix = "net/minecraftforge" if forge else "net/neoforged/neoforge"
            living = prefix + "/event/entity/living/"
            event = "LivingHurtEvent" if forge else "LivingIncomingDamageEvent"
            critical = f'"apothCriticalStrike(L{living}{event};)V"'
            self.assertIn('@Inject(method=' + critical, code)
            self.assertIn('@Redirect(method=' + critical, code)
            self.assertIn('event.setAmount(amount);DamageRuleRegistry.captureApothicCritical(', code)
            self.assertEqual(4 if forge else 5, code.count('at=@At("HEAD"),cancellable=true,remap=false,require=0)'))
            self.assertEqual(4 if forge else 5, code.count('if(DamageRuleRegistry.skipsApothicAttributes(event.getSource()))callback.cancel();'))
            attack = "LivingAttackEvent" if forge else event
            for method in ("meleeDamageAttributes", "dodge"):
                self.assertIn(f'"{method}(L{living}{attack};)V"', code)
            post = event if forge else "LivingDamageEvent$Post"
            self.assertIn(f'"lifeStealOverheal(L{living}{post};)V"', code)
            if not forge:
                self.assertIn(f'"projDmg(L{living}{event};)V"', code)
            defense = (bridge / "ApothicDefenseMixin.java").read_text(encoding="utf-8")
            self.assertIn(f'dev.shadowsoffire.{package}.api.ALCombatRules', defense)
            self.assertEqual(2, defense.count("DamageRuleRegistry.skipsApothicAttributes(source)"))


class MixinTests(unittest.TestCase):
    def test_compiled_artifact_matches_loader_and_version(self):
        for line, prefix, key in zip(LINES, ("forge-", "neoforge-", "minecraft-patched-"),
                                     ("forge_version", "neo_version", "neo_version")):
            with self.subTest(line=line), patch.object(mixin.Path, "read_text", return_value=f"{key}=1.2.3\n"):
                base = mixin.Path(line)
                self.assertEqual(base / "build/moddev/artifacts" / (prefix + "1.2.3.jar"),
                                 mixin.artifact(base))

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

    def test_maid_guard_requires_both_methods_and_exact_point(self):
        for line in LINES[:2]:
            self.assertIn(mixin.MAID_HEALTH, mixin.required(line))
            path = bars.ROOT / line / JAVA / "mixin/bridge/MaidSpellBombHealthMixin.java"
            src = strip(path.read_text(encoding="utf-8"))
            (match, body, end), = mixin.calls(src, mixin.ANNOTATION)
            params = mixin.attrs(body)
            methods = mixin.method_names(params["method"])
            handler = src[end+1:src.index("{", end+1)]
            mixin.guard_points(line, match[1], params, methods, handler, src)
            wrong = params["at"].replace("ordinal = 0", "ordinal = 1").replace("isFriendlyDamage", "other")
            for changed, targets in (({"at": wrong}, methods), ({"ordinal": "1"}, methods),
                                     ({"allow": "1"}, methods), ({}, methods[:1]), ({}, methods[1:])):
                with self.subTest(line=line, changed=changed, targets=targets), self.assertRaises(ValueError):
                    mixin.guard_points(line, match[1], params | changed, targets, handler, src)
        self.assertNotIn(mixin.MAID_HEALTH, mixin.required(LINES[2]))

    def test_maid_guard_needs_matching_boolean_store_and_unique_call(self):
        attempt, death = mixin.GUARD_METHODS
        code = mixin.MethodCode()
        code.append((46, mixin.FRIENDLY))
        code.first_istore = (49, 2)
        jar = mixin.Path("test.jar")
        with patch.object(mixin, "bytecode", return_value={attempt: code, death: code}):
            with self.assertRaises(mixin.Unknown):
                mixin.verify_guard(jar, LINES[0])
            code.booleans = [(50, 2, "friendly"), (89, 4, "alreadyCaptured")]
            mixin.verify_guard(jar, LINES[0])
            for store in ((49, 3), (87, 4), None):
                code.first_istore = store
                with self.assertRaises(ValueError):
                    mixin.verify_guard(jar, LINES[0])
        for other in ([], [(10, "wrong")], [(10, mixin.FRIENDLY), (20, mixin.FRIENDLY)]):
            with patch.object(mixin, "bytecode", return_value={attempt: code, death: other}), self.assertRaises(ValueError):
                mixin.verify_guard(jar, LINES[1])

    def test_maid_guard_no_implicit_download_or_unverified_cache(self):
        with tempfile.TemporaryDirectory() as root, patch.object(mixin.subprocess, "check_output") as fetch:
            base = mixin.Path(root) / LINES[0]
            with self.assertRaises(mixin.Unknown):
                mixin.maid_spell_jar(base)
            fetch.assert_not_called()
            fetch.return_value = b"incorrect"
            with self.assertRaisesRegex(ValueError, "SHA-256"):
                mixin.maid_spell_jar(base, fetch=True)
            with self.assertRaises(mixin.Unknown):
                mixin.maid_spell_jar(base)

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
