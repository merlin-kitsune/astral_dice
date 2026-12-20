"""Read the startup screen of the AutoJS client owned by one test launch."""

import json
from pathlib import Path
import re
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "lib"))
from mt_autojs import AutoJs


def inspect_client(endpoint: str, config: str, attempt: str, world: str) -> tuple[int, str]:
    client = AutoJs(endpoint=endpoint, conf_path=config, timeout_ms=1500)
    status = client.call("status", timeout_ms=1500)
    if not status["ok"]:
        return 1, ""
    ready = {side["side"] for side in status["payload"].get("sides", []) if side.get("available")}
    if "client" not in ready:
        return 1, ""
    code = """(function(){
      function L(name) { return Java.loadClass(name); }
      var attempt = String(L("java.lang.System").getProperty("astral.dice.testLaunch"));
      if (attempt !== __ATTEMPT__) return JSON.stringify({attempt:attempt});
      var s = L("net.minecraft.client.Minecraft").getInstance().screen;
      var pid = Number(L("java.lang.ProcessHandle").current().pid());
      if (!s) return JSON.stringify({attempt:attempt,pid:pid});
      var ui = JSON.parse(String(AutoJS.ui()));
      var screen = ui.screen || {};
      var className = String(screen["class"] || "");
      var name = className.split(".").pop();
      var blocked = /^(?:ModLoadingError|Error|OutOfMemory|Disconnected)Screen$/.test(name);
      var detail = String(screen.title || "");
      if (name === "LoadingErrorScreen") {
        try {
          var forge = className.indexOf("net.minecraftforge.") === 0;
          var i18n = L(forge ? "net.minecraftforge.common.ForgeI18n" : "net.neoforged.fml.i18n.FMLTranslations");
          var proceed = String(i18n.parseMessage("fml.button.continue.launch"));
          var openMods = String(i18n.parseMessage("fml.button.open.mods.folder"));
          var widgets = s.children(), next = null, initialized = false;
          for (var i = 0; i < widgets.size(); i++) {
            var widget = widgets.get(i);
            if (typeof widget.getMessage !== "function") continue;
            var label = String(widget.getMessage().getString());
            if (label === proceed) next = widget;
            if (label === openMods) initialized = true;
          }
          // Both loaders show their continue button only when there are no loading errors.
          blocked = initialized && !next;
          if (next) {
            if (String(AutoJS.modVersion("minecraft")).indexOf("26.") === 0) next.onPress(null);
            else next.onPress();
          }
        } catch (error) {
          detail += " (" + String(error) + ")";
        }
      }
      return JSON.stringify({attempt:attempt,pid:pid,screen:name,blocked:blocked,title:detail});
    })()"""
    response = client.eval_js(code.replace("__ATTEMPT__", json.dumps(attempt)),
                              side="client", mode="raw", timeout_ms=1200)
    if not response["ok"]:
        return 1, ""
    state = response["value_parsed"]
    if not isinstance(state, dict):
        return 1, ""
    if state.get("attempt") != attempt:
        return 1, ""
    if state.get("blocked"):
        return 3, f'{state["screen"]}: {state["title"]}'
    if state.get("screen") == "LoadingErrorScreen":
        return 1, state["title"]
    pid = int(state["pid"])
    if world:
        if "server" not in ready:
            return 1, state.get("title") or state.get("screen", "")
        respawn = client.eval_js(
            IMMEDIATE_RESPAWN.replace("__ATTEMPT__", json.dumps(attempt))
                             .replace("__WORLD__", json.dumps(world)),
            side="server", mode="json", timeout_ms=1200
        )
        if not respawn["ok"] or respawn["value_parsed"] is not True:
            return 1, "预期测试存档尚未加载或立即重生尚未启用"
        return 0, f"AutoJS 双端就绪，立即重生已启用 pid={pid}"
    return 0, f"AutoJS 客户端已就绪 pid={pid}"


IMMEDIATE_RESPAWN = """(function(){
  if (String(Java.loadClass("java.lang.System").getProperty("astral.dice.testLaunch")) !== __ATTEMPT__) return false;
  if (!AutoJS.player()) return false;
  var server = AutoJS.server();
  var root = Java.loadClass("net.minecraft.world.level.storage.LevelResource").ROOT;
  var actual = server.getWorldPath(root).toAbsolutePath().normalize();
  var expected = Java.loadClass("java.nio.file.Paths").get(__WORLD__).toAbsolutePath().normalize();
  if (!actual.equals(expected)) return false;
  var rules = server.getGameRules();
  if (String(AutoJS.modVersion("minecraft")).indexOf("26.") === 0) {
    var key = Java.loadClass("net.minecraft.world.level.gamerules.GameRules").IMMEDIATE_RESPAWN;
    if (String(rules.get(key)) !== "true") rules.set(key, Java.loadClass("java.lang.Boolean").TRUE, server);
    return String(rules.get(key)) === "true";
  }
  var key = Java.loadClass("net.minecraft.world.level.GameRules").RULE_DO_IMMEDIATE_RESPAWN;
  var rule = rules.getRule(key);
  if (!rule.get()) rule.set(true, server);
  return rule.get();
})()"""


if __name__ == "__main__":
    endpoint, config, attempt, world = sys.argv[1:]
    if re.fullmatch(r"[0-9a-f]{32}", attempt) is None:
        sys.exit(2)
    code, detail = inspect_client(endpoint, config, attempt, world)
    if detail:
        print(" ".join(detail.splitlines()))
    sys.exit(code)
