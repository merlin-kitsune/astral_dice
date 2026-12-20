#!/usr/bin/env python3
"""三线事件选择退出协议。只读源文件，CI 无需启动客户端或构建开发包。"""
import argparse
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
from java_scan import JAVA, LINES, block, method_span, strip, utf8


def part(src, span):
    return src[span[0]:span[1]]


def method(src, name):
    return part(src, method_span(src, name))


def branch(src, condition):
    return block(src, r"\bif\s*\(\s*" + condition + r"\s*\)\s*\{")


def compact(src):
    return re.sub(r"\s+", "", strip(src, literals=True))


def ordered(src, *steps):
    pos = 0
    for step in steps:
        i = src.find(step, pos)
        if i < 0:
            return False
        pos = i + len(step)
    return True


def inspect(line, screen, server, packet):
    failures = []

    def check(ok, reason):
        if not ok:
            failures.append(reason)

    esc = (r"event\.isEscape\s*\(\s*\)" if line == "neoforge-26.1.2"
           else r"keyCode\s*==\s*GLFW\.GLFW_KEY_ESCAPE")
    check(compact(method(screen, "shouldCloseOnEsc")) == "returnfalse;", "Esc 不应由父类自动关屏")
    pressed = method(screen, "keyPressed")
    key = part(pressed, branch(pressed, esc))
    start, end = branch(key, r"!\s*this\.escalationWarned")
    first = key[start:end]
    before = compact(key[:start])
    after = compact(key[end+1:])
    check(ordered(before, "if(this.confirmed){returnsuper.keyPressed(", "if(this.escHeld){returntrue;}",
                  "this.escHeld=true;"), "已确认或长按时必须先返回")
    warning = re.search(r'ActionBars\.localNotice\s*\(\s*"message\.astral_dice\.event_choice\.esc_warning"\s*\);', first)
    check(warning and ordered(compact(first), "this.escalationWarned=true;", "ActionBars.localNotice();", "returntrue;")
          and compact(first).endswith("returntrue;") and compact(first).count("return") == 1,
          "首次 Esc 应发黄色本地警告并立即返回")
    check(after.startswith("requestExit();this.onClose();returntrue;")
          and compact(pressed).count("requestExit(") == 1 and compact(pressed).count("onClose(") == 1
          and "sendToServer(" not in compact(pressed), "仅第二次 Esc 可以请求退出")
    released = method(screen, "keyReleased")
    check("this.escHeld=false;" in compact(part(released, branch(released, esc))), "松开 Esc 应解除长按锁")
    check("if(!this.confirmed){requestExit();}" in compact(method(screen, "onClose")),
          "主动关闭应排除已确认状态")
    check("if(!this.confirmed&&!this.exitSent&&!this.closedByServer){requestExit();}" in compact(method(screen, "removed"))
          and "this.closedByServer=true;" in compact(method(screen, "markClosedByServer")),
          "被替换时补发退出，服务端关屏时禁止回送")

    suffix = "Message" if line == "forge-1.20.1" else "Payload"
    cancel = f"EventChoiceCancel{suffix}"
    confirm = f"EventChoiceConfirm{suffix}"
    request = compact(method(screen, "requestExit"))
    send = f".sendToServer(new{cancel}(this.token));"
    check(ordered(request, "if(this.confirmed||this.exitSent){return;}", "this.exitSent=true;", send)
          and compact(screen).count("new" + cancel + "(") == 1, "退出包只能在幂等守卫之后发送一次")
    check(compact(screen).count(".sendToServer(") == 2
          and f".sendToServer(new{confirm}(this.token,action,page));" in compact(method(screen, "sendChoice")),
          "应仅有确认和退出两个发包位置")
    token = "msg.token" if suffix == "Message" else "payload.token()"
    handle = re.sub(r"\s+", "", method(packet, "handle"))
    check(f'EventChoiceManager.exitWithoutChoice(player,{token},"esc");' in handle
          and compact(method(packet, "handle")).count("EventChoiceManager.exitWithoutChoice(") == 1,
          "退出包没有携带会话 token 到服务端")

    exit_path = compact(method(server, "exitWithoutChoice"))
    check(ordered(exit_path, "SESSIONS.get(player.getUUID());",
                  "if(session==null||session.token!=token||session.resolving>=0){", "return;}",
                  "forceFirst(player,session,reason);") and exit_path.count("forceFirst(") == exit_path.count("return;") == 1,
          "服务端应先排除失效会话，再强制结算")
    check(not re.search(r"\bvoid\s+cancel\s*\(\s*ServerPlayer\b", strip(server, True)), "旧 cancel 入口已废弃")
    force = compact(method(server, "forceFirst"))
    check(ordered(force, "if(session.resolving>=0)return;", "if(!(playerinstanceofServerPlayerserverPlayer))return;",
                  "if(!SignEquipCheck.isEquipped(player,ModItems.FANNY_SIGN.get())){cancelFor(serverPlayer,);return;}",
                  "if(!SESSIONS.remove(player.getUUID(),session))return;", "session.resolving=0;",
                  "forced=firstDispatchable(serverPlayer,session);",
                  "AstralEventDispatcher.trigger(serverPlayer,forced,AstralEventTrigger.ACTIVE_SKILL);")
          and force.count("return;") == 4
          and force.count("SESSIONS.remove(") == force.count("AstralEventDispatcher.trigger(") == 1,
          "需先核对玩家、原子移除会话，再派发首个可用事件一次")
    takeover = compact(method(server, "cancelFor"))
    check("SESSIONS.remove(" in takeover and "forceFirst(" not in takeover and ".trigger(" not in takeover,
          "动画接管只能关闭会话")
    return failures


def main():
    utf8()
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=ROOT)
    root = parser.parse_args().root
    failed = False
    for line in LINES:
        base = root / line / JAVA
        suffix = "Message" if line == "forge-1.20.1" else "Payload"
        paths = ("client/EventChoiceScreen.java", "event/EventChoiceManager.java",
                 f"network/EventChoiceCancel{suffix}.java")
        try:
            problems = inspect(line, *(strip((base / name).read_text("utf-8-sig")) for name in paths))
        except (OSError, ValueError) as exc:
            problems = [str(exc)]
        print(line, "FAIL " + " / ".join(problems) if problems else "PASS")
        failed |= bool(problems)
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
