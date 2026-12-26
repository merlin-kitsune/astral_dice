#!/usr/bin/env python3
"""逐处检查动作栏通道、静态语言键、红黄反馈和三线接线。无需构建或客户端。"""
from collections import defaultdict
import argparse
import json
from pathlib import Path
import re
import sys

from java_scan import ASSETS, JAVA, LANGS, LINES, arguments, calls, method_span, strip, utf8

ROOT = Path(__file__).resolve().parents[1]
KEY = re.compile(r'"((?:msg|hud|message|terminal)\.astral_dice\.[\w.]+)"(?!\s*\+)')
CONST = re.compile(r'\bString\s+(\w+)\s*=\s*"([\w.]+\.astral_dice\.[\w.]+)"')
CALL = re.compile(
    r"\b(displayClientMessage|sendOverlayMessage|setOverlayMessage|sendSystemMessage|"
    r"ActionBars\s*\.\s*(?:send|deny|notice|localNotice|localDeny|bindClient)|"
    r"ActionBarTransport\s*\.\s*send|ActionBarManager\s*\.\s*show|"
    r"sendSignActionBarColored|sendSignActionBar|notifyActionBar|sendActionBar|actionBar|showPrompt|"
    r"new\s+(?:\w+\.)*ActionBar(?:Message|Payload))\s*\("
)
PROMPT = "msg.astral_dice.target_select.prompt"
# 同一提示只允许一种语义。补充新键无需在这里登记，跨线检查还会比较调用方用色。
DENIED = set("""need_dice repulsion_not_owner repulsion_need_sign repulsion_invalid
    effect_card_barricade_invalid effect_card_repulsion_invalid blue_curse_blocked
    inkshadow_no_ground inkshadow_no_start effect_card_max_level effect_card_burst_full
    star_coin_wallet_nothing_to_deposit star_coin_wallet_withdraw_failed souri_no_ground abyss_no_ground z3000_too_far
    sign_active_in_effect event_animating event_global_cooldown no_target no_pursuit""".split())
NORMAL = set("""repulsion_hit repulsion_placed effect_card_barricade_placed
    expired cancelled effect_card_repulsion_placed locked esc_warning""".split())


def contract(sources, line):
    """仅平台适配器可构造服务端包，客户端 HUD 注册同一个显示回调。"""
    checks = []
    shared = sources["network/ActionBars.java"]
    compact = re.sub(r"\s+", "", strip(shared, True))
    for expr in ("playerinstanceofServerPlayerrecipient&&recipient.connection!=null", "ActionBarTransport.send(recipient,message,GameplayConstants.ACTIONBAR_DURATION_TICKS)",
                 "display.accept(message,GameplayConstants.ACTIONBAR_DURATION_TICKS)", "localDisplay=display;"):
        if expr not in compact:
            checks.append(f"ActionBars 缺少 {expr}")
    if "ActionBarManager" in compact or "net.minecraft.client." in compact:
        checks.append("共享入口直接加载客户端类")
    chat_raw = sources["network/ChatNotices.java"]
    chat = re.sub(r"\s+", "", strip(chat_raw, True))
    if not re.search(r'PREFIX_KEY\s*=\s*"party\.astral_dice\.notify\.prefix"\s*;', chat_raw):
        checks.append('ChatNotices 缺少 PREFIX_KEY="party.astral_dice.notify.prefix"')
    for expr in ("recipient.sendSystemMessage(prefixed(key,args));", "target!=actor"):
        if expr not in chat:
            checks.append(f"ChatNotices 缺少 {expr}")
    if "ActionBarManager" in chat or "net.minecraft.client." in chat:
        checks.append("ChatNotices 直接加载客户端类")
    sign = re.sub(r"\s+", "", strip(sources["item/sign/SignActionBar.java"], True))
    for rule in ("DEFAULT_COLOR=ChatFormatting.YELLOW;", "DENY_COLOR=ChatFormatting.RED;",
                 "ActionBars.notice(player,langKey,args);"):
        if rule not in sign:
            checks.append(f"立牌反馈缺少 {rule}")
    for name in ("notice", "deny", "localNotice", "localDeny"):
        start, end = method_span(shared, name)
        body = re.sub(r"\s+", "", strip(shared[start:end], True))
        color = "RED" if name.lower().endswith("deny") else "YELLOW"
        route = "local(" if name.startswith("local") else "send(player,"
        if route + f"Component.translatable(key,args).withStyle(ChatFormatting.{color}));" not in body:
            checks.append(f"ActionBars.{name} 分流或颜色异常")
    packet = ("ModNetwork.sendToPlayer(player,newModNetwork.ActionBarMessage(message,ticks));"
              if line == "forge-1.20.1" else "PacketDistributor.sendToPlayer(player,newActionBarPayload(message,ticks));")
    transport = re.sub(r"\s+", "", strip(sources["network/ActionBarTransport.java"], True))
    if transport.count(packet) != 1:
        checks.append("动作栏发包必须保留接收者、文本与时长")
    if line == LINES[0]:
        receiver = sources["network/ModNetwork.java"]
        registration = "ActionBarMessage.class,ActionBarMessage::encode,ActionBarMessage::decode,ActionBarMessage::handle)"
        delivery = "ActionBarManager.show(msg.message,msg.durationTicks)"
    else:
        receiver = sources["network/ModPayloads.java"]
        registration = "playToClient(ActionBarPayload.TYPE,ActionBarPayload.STREAM_CODEC,"
        delivery = "ActionBarManager.show(payload.message(),payload.durationTicks())"
    wire = re.sub(r"\s+", "", strip(receiver, True))
    if wire.count(registration) != 1 or wire.count(delivery) != 1:
        checks.append("客户端应注册且仅显示一次收到的动作栏消息")
    hud = re.sub(r"\s+", "", strip(sources["client/ModClientEvents.java"], True))
    if hud.count("ActionBars.bindClient(ActionBarManager::show);") != 1 or "ActionBarManager.render(" not in hud:
        checks.append("客户端动作栏未绑定或缺少 HUD 绘制")
    for path, sentry in (("client/EventChoiceScreen.java", "ActionBars.localNotice("),
                         ("item/card/BaseEffectCardItem.java", "ActionBars.localDeny(")):
        if sentry not in re.sub(r"\s+", "", strip(sources[path], True)):
            checks.append(f"{path} 缺少本地反馈")
    target = sources["client/TargetSelectionClient.java"]
    for name in ("refreshActionBarPrompt", "showPrompt"):
        start, end = method_span(target, name)
        if "ActionBarManager.show(prompt,ACTIONBAR_TICKS);" not in re.sub(r"\s+", "", strip(target[start:end], True)):
            checks.append(f"{name} 缺少选择器提示续期")
    if not re.search(r'ActionBars\.localDeny\(\s*"msg\.astral_dice\.effect_card_burst_full"', target):
        checks.append("选择器的出牌限制应走本地拒绝提示")
    return checks


def scan(line, sources):
    errors = contract(sources, line)
    keys = set()
    colors = defaultdict(set)
    constants = {(Path(file).stem, name): key for file, s in sources.items() for name, key in CONST.findall(s)}
    n = 0
    for file, text in sources.items():
        # 覆盖静态常量、转发函数和 common 下的调用，不依赖调用点前后若干行。
        for key in KEY.findall(text):
            if not key.startswith(("msg.", "hud.")):
                continue
            if key in (PROMPT, PROMPT + ".hold"):
                keys.update(key + "." + suffix for suffix in ("valid", "rejected", "no_target", "no_target_self"))
            elif not key.endswith("."):
                keys.add(key)
        if '"msg.astral_dice.target_select.category."' in text:
            keys.update("msg.astral_dice.target_select.category." + suffix for suffix in
                        ("hostile", "friendly", "neutral", "any", "player", "maid",
                         "ally_or_enemy", "player_or_registered", "enemy_or_rival",
                         "hostile_or_neutral", "creature", "creature_or_rival"))
        if not CALL.search(text):
            continue
        for m, raw, end in calls(text, CALL):
            name = re.sub(r"\s+", "", m[1])
            args = list(arguments(raw))
            loc = f"{file}:{text.count(chr(10), 0, m.start()) + 1}"
            if name in ("displayClientMessage", "sendSystemMessage"):
                if len(args) < 2 or args[-1] == "false":
                    continue
            if name in ("displayClientMessage", "sendSystemMessage", "sendOverlayMessage", "setOverlayMessage"):
                errors.append(f"{loc} 原版覆盖层 {name}")
                continue
            if name.startswith("new"):
                if file == "network/ModNetwork.java" and re.sub(r"\s+", "", raw) == "buf.readComponent(),buf.readVarInt()":
                    continue
                if file != "network/ActionBarTransport.java":
                    errors.append(f"{loc} 绕过 ActionBars 构造数据包")
                continue
            if name == "ActionBarManager.show":
                receiver = ("network/ModNetwork.java" if line == LINES[0] else "network/ModPayloads.java")
                prompt = (file == "client/TargetSelectionClient.java" and args == ["prompt", "ACTIONBAR_TICKS"]
                          and any(start <= m.start() < stop for start, stop in
                                  (method_span(text, method) for method in ("refreshActionBarPrompt", "showPrompt"))))
                receive = file == receiver and args == (["msg.message", "msg.durationTicks"] if line == LINES[0]
                                                         else ["payload.message()", "payload.durationTicks()"])
                if not (prompt or receive):
                    errors.append(f"{loc} 本地反馈应使用 ActionBars")
            if name == "ActionBarTransport.send" and file != "network/ActionBars.java":
                errors.append(f"{loc} 直接调用平台适配器")
            if name == "ActionBars.bindClient" and file != "client/ModClientEvents.java":
                errors.append(f"{loc} 非 HUD 注册点替换客户端显示器")
            if text[end+1:].lstrip().startswith("{"):
                continue
            n += 1
            if name == "ActionBars.send" and len(args) == 2:
                expr = args[1]
                if expr.isidentifier():
                    previous = re.findall(rf"\b{re.escape(expr)}\s*=\s*([^;]+);", text[:m.start()])
                    expr = previous[-1] if previous else expr
                if ".withStyle(" not in expr:
                    errors.append(f"{loc} 未设置动作栏样式")
                raw = expr
            explicit = set(re.findall(r"\bChatFormatting\.(\w+)", raw))
            for constant, color in (("DENY_COLOR", "RED"), ("DEFAULT_COLOR", "YELLOW")):
                if "SignActionBar." + constant in raw:
                    explicit.add(color)
            if explicit - {"YELLOW", "RED"}:
                errors.append(f"{loc} 动作栏颜色 {sorted(explicit)}")
            if name in ("ActionBars.deny", "ActionBars.localDeny"):
                explicit.add("RED")
            if name in ("ActionBars.notice", "ActionBars.localNotice", "sendSignActionBar"):
                explicit.add("YELLOW")
            used = set(KEY.findall(raw))
            if name.startswith("ActionBars."):
                used.update(re.findall(r'"([\w.]+\.astral_dice\.[\w.]+)"', raw))
            for arg in args:
                owner, _, ident = arg.rpartition(".")
                value = constants.get((owner.rsplit(".", 1)[-1] or Path(file).stem, ident))
                if value:
                    used.add(value)
            for key in used:
                if not key.endswith("."):
                    keys.add(key)
                    colors[key].update(explicit)
                    suffix = key.split(".")[-1]
                    expected = "RED" if suffix in DENIED else "YELLOW" if suffix in NORMAL else None
                    if expected and explicit != {expected}:
                        errors.append(f"{loc} {key} 应为 {expected}")
    return errors, keys, colors, n


def load(base):
    return {p.relative_to(base / JAVA).as_posix(): strip(p.read_text("utf-8-sig"))
            for p in (base / JAVA).rglob("*.java")}


def translations(doc, keys):
    required = keys | {key for key in doc if key.startswith(("msg.astral_dice.", "hud.astral_dice."))}
    for key in sorted(required):
        value = doc.get(key)
        if not isinstance(value, str) or not value.strip() or "§" in value:
            yield f"空缺或含格式码 {key}"


def main():
    utf8()
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=ROOT)
    root = parser.parse_args().root
    failures = []
    grouped = defaultdict(dict)
    try:
        shared = load(root / "common")
        for line in LINES:
            files = load(root / line)
            if files.keys() & shared.keys():
                raise ValueError(f"{line} 与 common 出现同名 Java 类")
            errors, keys, colors, count = scan(line, shared | files)
            for lang in LANGS:
                doc = json.loads((root / line / ASSETS / f"lang/{lang}.json").read_text("utf-8-sig"))
                errors.extend(f"{lang} {error}" for error in translations(doc, keys))
            for key, values in colors.items():
                if values:
                    grouped[key][line] = values
            print(f"{line} 调用 {count}，静态键 {len(keys)} × {len(LANGS)} 语，问题 {len(errors)}")
            failures.extend(f"{line}/{error}" for error in errors)
    except (OSError, ValueError, KeyError) as exc:
        failures.append(str(exc))
    for key, by_line in sorted(grouped.items()):
        if len(set.union(*by_line.values())) > 1:
            failures.append(f"同一消息混用色档 {key} {by_line}")
    for error in failures:
        print("FAIL", error)
    return int(bool(failures))


if __name__ == "__main__":
    sys.exit(main())
