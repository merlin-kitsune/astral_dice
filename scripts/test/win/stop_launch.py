"""Stop only the Java processes marked as belonging to one Windows test launch."""

from pathlib import Path
from subprocess import TimeoutExpired, run
import re
import sys
import time


def launch_processes(jps: str, attempt: str, project: str) -> tuple[set[int], set[int], set[int]]:
    command = f"-PastralDiceTestLaunch={attempt}"
    property_arg = f"-Dastral.dice.testLaunch={attempt}"
    jcmd = str(Path(jps).with_name("jcmd.exe"))
    prefix = Path(project).resolve().as_posix().casefold() + "/build/moddev/"
    requests, games, unresolved = set(), set(), set()
    rows = run([jps, "-mlv"], capture_output=True, text=True, errors="replace", check=True, timeout=5)
    for row in rows.stdout.splitlines():
        pid, _, args = row.partition(" ")
        if not pid.isdecimal():
            continue
        fields = args.split()
        if command in fields:
            requests.add(int(pid))
        elif property_arg in fields:
            games.add(int(pid))
        elif args.startswith("net.neoforged.devlaunch.Main") and prefix in args.replace("\\", "/").replace("//", "/").casefold():
            # jps can truncate JVM flags. Read the marker from the running game.
            try:
                properties = run([jcmd, pid, "VM.system_properties"], capture_output=True,
                                 text=True, errors="replace", timeout=3)
            except TimeoutExpired:
                unresolved.add(int(pid))
                continue
            if properties.returncode != 0:
                unresolved.add(int(pid))
            elif f"astral.dice.testLaunch={attempt}" in properties.stdout.splitlines():
                games.add(int(pid))
    return requests, games, unresolved


def stop_launch(jps: str, attempt: str, project: str) -> int:
    for _ in range(3):
        requests, games, _ = launch_processes(jps, attempt, project)
        for pid in sorted(requests) + sorted(games):
            # Stop the Gradle request without touching its shared daemon.
            result = run(["taskkill.exe", "/F", "/PID", str(pid)], capture_output=True, timeout=5)
            if result.returncode == 0:
                print(f"MT_LAUNCH_STOP: pid={pid} attempt={attempt}")
        time.sleep(0.45)
    requests, games, unresolved = launch_processes(jps, attempt, project)
    if requests or games:
        print(f"MT_LAUNCH_STOP: remaining={sorted(requests | games)}", file=sys.stderr)
    if unresolved:
        print(f"MT_LAUNCH_STOP: unverified={sorted(unresolved)}", file=sys.stderr)
    return int(bool(requests or games or unresolved))


if __name__ == "__main__":
    jps, attempt, project = sys.argv[1:]
    if re.fullmatch(r"[0-9a-f]{32}", attempt) is None:
        sys.exit(2)
    sys.exit(stop_launch(jps, attempt, project))
