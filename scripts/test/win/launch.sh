#!/usr/bin/env bash
# ============================================================================
# scripts/test/win/launch.sh — Astral Dice 测试台 · Windows(git bash) 启动路径
#
# 语义 = Linux 蓝本 launch.sh 的 Windows 对应物 + 旧编排器最小集：
#   拉起 gradlew.bat :<子项目>:runClient（带 -Pquickplay）→ 轮询就绪 → 打印机器行。
#   不复刻旧编排器的窗口注入/截图/世界清场/OP 闸门（见 README「分工边界」）。
#
# 用法：
#   bash scripts/test/win/launch.sh --version <ver> [--timeout <sec>] [--wait-world 0]
#                                   [--quickplay testworld|--no-quickplay]
#                                   [--kill-on-timeout] [--log-dir DIR]
#                                   [--launch-mode bg|start] [--dry-run]
#
# AutoJS 检查当前启动标识、加载错误和预期世界。日志标记仅补充世界加载信息。
#   * 世界就绪：marker 命中另打 LAUNCH: WORLD_READY（Windows 侧用 quickplay 开世界）。
#
# 退出码：0=READY/WORLD_READY；1=启动失败/进程提前退出/Gradle 构建失败；
#         2=用法错误或 ERROR；11=BLOCKED
#         （缺 daemon JVM / run 目录不存在 / 同线已有客户端）；12=TIMEOUT；130=用户中断
#
# 进程所有权：gradlew.bat 由本脚本以 `cmd //c` 在后台拉起（git bash 无 setsid），
#   pidfile 记 Windows PID（run/<ver>/win-run.pid）；本脚本退出后游戏继续跑，
#   收停请用 scripts/test/win/stop.sh --version <ver>。
# ============================================================================
set -uo pipefail

WIN_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=lib/common.sh
. "$WIN_DIR/lib/common.sh"

MT_REPO_ROOT="$(mt_resolve_repo_root "$WIN_DIR")" || MT_REPO_ROOT=""
if [ -z "$MT_REPO_ROOT" ]; then
    echo "LAUNCH: ERROR — 无法定位仓库根（git rev-parse 与 settings.gradle 上溯都失败）" >&2
    exit 2
fi
export MT_REPO_ROOT
LOG_DIR="${MT_WIN_LOG_DIR:-$WIN_DIR/logs}"

VERSION=""
TIMEOUT="${MT_LAUNCH_READY_TIMEOUT_SEC:-}"
WAIT_WORLD="${MT_LAUNCH_WAIT_WORLD_SEC:-0}"
QUICKPLAY="${MT_LAUNCH_QUICKPLAY:-testworld}"
DRY=0
LAUNCH_MODE="${MT_WIN_LAUNCH_MODE:-bg}"

usage() {
    cat <<'USAGE'
用法：
  bash scripts/test/win/launch.sh --version <ver> [--timeout <sec>] [--wait-world 0]
                                  [--quickplay <世界名>|--no-quickplay]
                                  [--kill-on-timeout] [--log-dir DIR]
                                  [--launch-mode bg|start] [--dry-run]

  --version <ver>   1.21.1 | 1.20.1 | 26.1.2（必填）
  --timeout <sec>   等待 AutoJS 就绪的上限，默认 90 秒
  --wait-world <秒> READY 后再等世界 marker 的秒数，默认 0=不额外等
  --quickplay <名>  透传 -Pquickplay=<名>（默认 testworld；build.gradle 三线已配置）
  --no-quickplay    不带 -Pquickplay（客户端停在标题画面；就绪只能靠 AutoJS）
  --kill-on-timeout 兼容旧命令，超时会自动结束当次客户端。
  --log-dir <dir>   日志目录，默认 scripts/test/win/logs
  --launch-mode bg|start
                    Forge/NeoForge 保留可收停的后台启动进程，两个模式均可用。
  --dry-run         只打印将执行的命令与判定依据，不启动任何进程

就绪时输出 READY，命中世界加载标记后另输出 WORLD_READY。
USAGE
}

while [ $# -gt 0 ]; do
    case "$1" in
        --version)        VERSION="${2:-}"; shift 2 ;;
        --version=*)      VERSION="${1#*=}"; shift ;;
        --timeout)        TIMEOUT="${2:-}"; shift 2 ;;
        --timeout=*)      TIMEOUT="${1#*=}"; shift ;;
        --wait-world)     WAIT_WORLD="${2:-}"; shift 2 ;;
        --wait-world=*)   WAIT_WORLD="${1#*=}"; shift ;;
        --quickplay)      QUICKPLAY="${2:-}"; shift 2 ;;
        --quickplay=*)    QUICKPLAY="${1#*=}"; shift ;;
        --no-quickplay)   QUICKPLAY=""; shift ;;
        --kill-on-timeout) shift ;;
        --log-dir)        LOG_DIR="${2:-}"; shift 2 ;;
        --log-dir=*)      LOG_DIR="${1#*=}"; shift ;;
        --launch-mode)    LAUNCH_MODE="${2:-}"; shift 2 ;;
        --launch-mode=*)  LAUNCH_MODE="${1#*=}"; shift ;;
        --dry-run)        DRY=1; shift ;;
        -h|--help)        usage; exit 0 ;;
        *) echo "用法错误：未知参数 $1（-h 看用法）" >&2; exit 2 ;;
    esac
done

if [ -z "$VERSION" ]; then
    echo "用法错误：必须给 --version（$MT_ALL_VERSIONS）；-h 看用法" >&2
    exit 2
fi
if ! mt_is_version "$VERSION"; then
    echo "用法错误：未知 --version $VERSION（可选 $MT_ALL_VERSIONS）" >&2
    exit 2
fi
TIMEOUT="${TIMEOUT:-90}"
case "$TIMEOUT" in ''|*[!0-9]*) echo "用法错误：--timeout 必须是整数秒" >&2; exit 2 ;; esac
case "$WAIT_WORLD" in ''|*[!0-9]*) echo "用法错误：--wait-world 必须是整数秒（0=不等）" >&2; exit 2 ;; esac
case "$LAUNCH_MODE" in
    bg|start) ;;
    *) echo "用法错误：--launch-mode 只接受 bg | start" >&2; exit 2 ;;
esac

PROJECT="$(mt_subproject "$VERSION")"
TOOLCHAIN_VER="$(mt_toolchain "$VERSION")"

RUN_DIR="$MT_REPO_ROOT/run/$PROJECT"
Gradle_TASK="runClient"
AJ_ARG=""
if [ "$VERSION" = "1.20.1" ]; then AJ_ARG="-PautojsTestMod=1"; fi
MODS_LABEL="run/$PROJECT/mods"
PIDFILE="$RUN_DIR/win-run.pid"
ENDPOINT="$(mt_aj_endpoint)"
BASE_URL="${ENDPOINT%/mcp}"

# 世界闸门（2026-11-26）：实机世界必须是 mt_env.py world 建立的超平坦世界。
if [ "$DRY" != "1" ]; then
    if ! mt_world_verify "$VERSION" "$QUICKPLAY"; then
        echo "LAUNCH: BLOCKED — 世界未通过超平坦校验；先跑 bash scripts/test/win/mt.sh --version $VERSION --phase world" >&2
        exit 11
    fi
fi

launch_marker_hit() {
    mt_log_marker_hit "$1" "$VERSION"
}
launch_marker_name() {
    mt_log_marker_name "$VERSION"
}
launch_cmdline_matches() {
    mt_cmdline_matches_version "$VERSION" "$1"
}

# ── 判定依据：daemon JVM / run 目录 / AutoJS jar / 同线残留 ────────────────
BLOCKERS=""

DAEMON_JDK="$(mt_find_daemon_jdk 2>/dev/null || true)"
if [ -z "$DAEMON_JDK" ]; then
    BLOCKERS="$BLOCKERS daemon_jvm_missing"
fi
if [ ! -d "$RUN_DIR" ]; then
    BLOCKERS="$BLOCKERS run_dir_missing"
fi
if [ ! -f "$MT_REPO_ROOT/gradlew.bat" ]; then
    BLOCKERS="$BLOCKERS gradlew_bat_missing"
fi

aj_n=0
aj_names=""
if [ -d "$RUN_DIR/mods" ]; then
    aj_n="$(mt_autojs_jar_count "$RUN_DIR" 2>/dev/null || echo 0)"
    stats="$(mt_mods_stats "$RUN_DIR" 2>/dev/null || true)"
    aj_names="$(printf '%s' "$stats" | cut -d' ' -f4-)"
fi
probe_side=client
ready_side=client
if [ -n "$QUICKPLAY" ]; then ready_side=server; fi
autojs_injected=0
if [ -n "$AJ_ARG" ]; then autojs_injected=1; fi
if [ "$autojs_injected" = 1 ]; then
    aj_names="${aj_names}（$AJ_ARG → AutoJS 走 mavenLocal 运行期 classpath）"
fi
ready_by="AutoJS GET $BASE_URL/health==ok + tools/call status($ready_side available=true)"

residue_note=""
procs_ok=1
rows=""
if ! rows="$(mt_jps_java_rows 2>/dev/null)"; then
    procs_ok=0
    rows=""
fi
if [ "$procs_ok" = 1 ]; then
    pid=""
    while IFS=$'\t' read -r pid cmd; do
        [ -n "$pid" ] || continue
        if launch_cmdline_matches "$cmd"; then
            BLOCKERS="$BLOCKERS same_line_running"
            residue_note="$residue_note PID $pid(jps)；"
            break
        fi
    done <<< "$rows"
    # pidfile：进程仍活着也算同线残留（jps 只列 JVM，wrapper/端口兜住边界）
    if [ -f "$PIDFILE" ]; then
        pf_pid="$(tr -d '\r\n' < "$PIDFILE" 2>/dev/null)"
        case "$pf_pid" in
            ''|*[!0-9]*) : ;;
            *)
                if mt_pid_alive "$pf_pid"; then
                    case "$residue_note" in
                        *"PID $pf_pid"*) : ;;
                        *) BLOCKERS="$BLOCKERS same_line_running"
                           residue_note="$residue_note PID $pf_pid(pidfile)；" ;;
                    esac
                fi
                ;;
        esac
    fi
    # 三个测试台端口任一 LISTENING ⇒ 已有实机在跑（同一时刻只允许一条线）
    for port in $MT_GAME_PORTS; do
        for p in $(mt_port_pids "$port" 2>/dev/null); do
            case "$residue_note" in
                *"PID $p"*) : ;;
                *) BLOCKERS="$BLOCKERS same_line_running"
                   residue_note="$residue_note PID $p(port $port)；" ;;
            esac
        done
    done
fi

# 额外 Gradle 前置参数（MT_GRADLE_PRE_ARGS，形如 -Dorg.gradle.java.installations.paths=...）：
# 必须落在任务名之前（Gradle 只从命令行前段取 -D）。用于规避本机环境问题——例如
# 缓存里某个 auto-detect 到的 JDK 带 Low 完整性标签，用它拉起的游戏进程写不了 run/<v>/logs
# （2026-11-02 实测：1.20.1 报 logs\latest.log 拒绝访问，1.21.1 正常）。
PRE_ARGS=""
[ -n "${MT_GRADLE_PRE_ARGS:-}" ] && PRE_ARGS="${MT_GRADLE_PRE_ARGS} "
win_py="${MT_PYTHON_EXE:-$(command -v python3 || command -v python || true)}"
[ -n "$win_py" ] || { mt_launch_err "BLOCKED — 缺少 Python，无法装配测试运行时"; exit 11; }
# Only the client and the Gradle request from this launch receive the same token.
attempt="$("$win_py" -c 'import sys, uuid; sys.stdout.write(uuid.uuid4().hex)')"
if ! [[ "$attempt" =~ ^[a-f0-9]{32}$ ]]; then
    mt_launch_err "BLOCKED — 无法生成启动标识"
    exit 11
fi
CMD_DESC=""
if [ -n "$QUICKPLAY" ]; then
    CMD_DESC="gradlew.bat ${PRE_ARGS}:$PROJECT:$Gradle_TASK --console=plain -Pquickplay=$QUICKPLAY"
else
    CMD_DESC="gradlew.bat ${PRE_ARGS}:$PROJECT:$Gradle_TASK --console=plain"
fi
# Forge 的测试依赖走本地 Maven。
[ -n "$AJ_ARG" ] && CMD_DESC="$CMD_DESC $AJ_ARG"
[ -n "$attempt" ] && CMD_DESC="$CMD_DESC -PastralDiceTestLaunch=$attempt"
TS="$(date +%Y%m%d-%H%M%S)"
LOG="$LOG_DIR/$VERSION-$TS.log"

if [ "$DRY" = 1 ]; then
    mt_launch "DRY-RUN — 未启动任何进程"
    mt_detail "version      = $VERSION"
    mt_detail "project      = :$PROJECT"
    mt_detail "loader       = $(mt_loader "$VERSION")"
    mt_detail "daemon_jvm   = ${DAEMON_JDK:-<未找到>}（Gradle daemon JVM，需 ≥21；三线统一）"
    mt_detail "toolchain    = $TOOLCHAIN_VER（Gradle 自动发现；本机需在位）"
    mt_detail "run_dir      = $RUN_DIR"
    mt_detail "launch_mode  = $LAUNCH_MODE"
    mt_detail "cmd          = mt_cmdwin \"$CMD_DESC\"（cwd=$MT_REPO_ROOT，JAVA_HOME=$(mt_to_win "${DAEMON_JDK:-<none>}")）"
    mt_detail "log          = $LOG"
    mt_detail "pid_file     = $PIDFILE"
    mt_detail "timeout      = ${TIMEOUT}s（等 AutoJS $ready_side 侧 READY）"
    mt_detail "wait_world   = ${WAIT_WORLD}s（READY 后额外等世界 marker，0=不等）"
    mt_detail "autojs_jar   = ${aj_n} 个${aj_names}"
    mt_detail "autojs_line  = $MODS_LABEL，Gradle 注入=$autojs_injected"
    mt_detail "ready_by     = $ready_by"
    mt_detail "world_marker = $(launch_marker_name)"
    mt_detail "procs_scan   = $( [ "$procs_ok" = 1 ] && printf 'jps 可用，同线残留=%s' "${residue_note:-无}" || printf 'jps 查询失败（无法判残留）' )"
    if [ -n "$BLOCKERS" ]; then
        mt_detail "blockers     =$BLOCKERS（真启动会 exit 11 BLOCKED）"
    else
        mt_detail "blockers     = none"
    fi
    exit 0
fi

# ── 真启动前的阻塞判定 ───────────────────────────────────────────────────
if [ -z "$DAEMON_JDK" ]; then
    mt_launch_err "BLOCKED — 未找到 Gradle daemon JVM（需 ≥21）：设 MT_GRADLE_DAEMON_JAVA_HOME，或装 JDK 21+（Microsoft 21/25 均可）"
    exit 11
fi
if [ ! -d "$RUN_DIR" ]; then
    mt_launch_err "BLOCKED — $RUN_DIR 不存在，请先检查测试实例"
    exit 11
fi
if [ ! -f "$MT_REPO_ROOT/gradlew.bat" ]; then
    mt_launch_err "BLOCKED — 缺 gradlew.bat（$MT_REPO_ROOT/gradlew.bat）"
    exit 11
fi
if [ "$procs_ok" = 0 ]; then
    mt_launch_err "BLOCKED — jps -lvm 不可用（未找到 \$JAVA_HOME/bin/jps 或 PATH 的 jps），无法判断同线是否已在运行"
    exit 11
fi
if [ -n "$residue_note" ]; then
    mt_launch_err "BLOCKED — 同一线客户端已在运行（jps/pidfile/端口）：$residue_note"
    mt_launch_err "  先收停：bash scripts/test/win/stop.sh --version $VERSION（只打印 PID；由 Agent 用 windows MCP 终止）"
    exit 11
fi
# 其它项目测试客户端可能尚未监听端口。
while IFS=$'\t' read -r pid cmd; do
    [ -n "$pid" ] || continue
    for ov in $MT_ALL_VERSIONS; do
        [ "$ov" = "$VERSION" ] && continue
        if mt_cmdline_matches_version "$ov" "$cmd"; then
            mt_launch_err "BLOCKED — 其它线（$ov）客户端在跑：PID $pid"
            exit 11
        fi
    done
done <<< "$rows"

win_jps="$(mt_jps_exe 2>/dev/null || true)"
expected_world=""
if [ -n "$QUICKPLAY" ]; then
    expected_world="$(mt_to_win "$RUN_DIR/saves/$QUICKPLAY")"
fi

abort_guarded_launch() {
    local code="$1"; shift
    trap '' INT TERM
    mt_launch_err "$*"
    # Cancel the shell request before scanning for Java, even if Gradle has not started yet.
    if [ -n "$BG_PID" ]; then kill -TERM "$BG_PID" 2>/dev/null || true; fi
    mt_detail "log = $LOG" >&2
    tail -n 40 "$LOG" >&2 2>/dev/null || true
    if ! "$win_py" "$WIN_DIR/stop_launch.py" "$(mt_to_win "$win_jps")" "$attempt" "$MT_REPO_ROOT/$PROJECT" >&2; then
        mt_launch_err "ERROR — 无法确认本次客户端已退出（attempt=$attempt）"
    fi
    if [ -n "$BG_PID" ] && kill -0 "$BG_PID" 2>/dev/null; then
        mt_launch_err "ERROR — 无法确认本次启动命令已退出（attempt=$attempt）"
    fi
    exit "$code"
}

interrupt_launch_wait() {
    mt_launch_err "INTERRUPTED — 已退出启动等待。"
    printf '  收停：bash scripts/test/win/stop.sh --version %s\n' "$VERSION" >&2
    exit 130
}

"$win_py" "$MT_REPO_ROOT/scripts/test/mt_env.py" runtime --version "$VERSION" --side "$probe_side" || exit $?

# ── 启动 ─────────────────────────────────────────────────────────────────
mkdir -p "$LOG_DIR" 2>/dev/null || {
    mt_launch_err "ERROR — 无法创建日志目录 $LOG_DIR"
    exit 2
}

mt_launch "starting $VERSION (:$PROJECT) …"
mt_detail "launch_mode  = $LAUNCH_MODE"
mt_detail "cmd          = mt_cmdwin \"$CMD_DESC\""
mt_detail "log          = $LOG"
mt_detail "daemon_jvm   = $DAEMON_JDK（≥21；toolchain $TOOLCHAIN_VER 由 Gradle 自动发现）"

interrupted=0
trap 'interrupted=1' INT TERM

OLD_PWD="$PWD"
cd "$MT_REPO_ROOT" || { mt_launch_err "ERROR — 无法进入仓库根 $MT_REPO_ROOT"; exit 2; }
export JAVA_HOME="$(mt_to_win "$DAEMON_JDK")"
export PATH="$DAEMON_JDK/bin:$PATH"
export MT_WIN_LAUNCH=1

BG_PID=""
if [ "$interrupted" = 1 ]; then interrupt_launch_wait; fi
(exec cmd.exe //c "$CMD_DESC") >"$LOG" 2>&1 </dev/null &
BG_PID=$!
winpid=""
for _ in {1..20}; do
    launcher="$(readlink "/proc/$BG_PID/exe" 2>/dev/null)"
    case "${launcher,,}" in
        */cmd|*/cmd.exe)
            winpid="$(cat "/proc/$BG_PID/winpid" 2>/dev/null | tr -d '\r\n')"
            [ -n "$winpid" ] && break
            ;;
    esac
    kill -0 "$BG_PID" 2>/dev/null || break
    sleep 0.05
done
printf '%s\n' "$winpid" > "$PIDFILE" 2>/dev/null || true
cd "$OLD_PWD" 2>/dev/null || cd "$MT_REPO_ROOT"

mt_detail "wrapper_pid  = ${winpid:-未知}（Windows PID；pidfile $PIDFILE）"
trap 'abort_guarded_launch 130 "INTERRUPTED — 收停本轮启动"' INT TERM
if [ "$interrupted" = 1 ]; then abort_guarded_launch 130 "INTERRUPTED — 收停本轮启动"; fi

# ── 轮询 ─────────────────────────────────────────────────────────────────
deadline=$(( $(date +%s) + TIMEOUT ))
aj_ok=0
aj_detail=""
health_seen=0
marker=""
last_probe=0

while [ "$(date +%s)" -lt "$deadline" ]; do
    now="$(date +%s)"
    [ -z "$marker" ] && launch_marker_hit "$LOG" && marker="$(launch_marker_name)"

    [ "$(mt_aj_health_code 2)" = "200" ] && health_seen=1
    loader_error="$(grep -m 1 -A 8 -E 'Missing or unsupported mandatory dependencies:|Mod [Ll]oading has failed' "$LOG" 2>/dev/null)"
    if [ -n "$loader_error" ]; then
        abort_guarded_launch 1 "FAIL — 加载器报告错误：$loader_error"
    fi

    if [ $((now - last_probe)) -ge 5 ]; then
        last_probe=$now
        if [ "$health_seen" = 1 ]; then
            inspect_rc=0
            aj_detail="$(PYTHONIOENCODING=utf-8 "$win_py" "$WIN_DIR/launch_guard.py" "$ENDPOINT" \
                "$MT_REPO_ROOT/scripts/test/mt.conf" "$attempt" "$expected_world")" || inspect_rc=$?
            if [ "$inspect_rc" = 3 ]; then
                abort_guarded_launch 1 "FAIL — 客户端加载被错误界面阻塞（$aj_detail）"
            fi
            if [ "$inspect_rc" = 0 ] && [ "$(date +%s)" -lt "$deadline" ]; then
                trap interrupt_launch_wait INT TERM
                aj_ok=1
                break
            fi
        fi
    fi

    if [ -n "$BG_PID" ] && ! kill -0 "$BG_PID" 2>/dev/null; then
        abort_guarded_launch 1 "FAIL — 启动进程提前退出（AutoJS health=$health_seen；$aj_detail）"
    fi

    if grep -qE 'BUILD FAILED|FAILURE: Build failed' "$LOG" 2>/dev/null; then
        abort_guarded_launch 1 "FAIL — Gradle 构建失败"
    fi

    sleep 2
done

if [ "$aj_ok" != 1 ]; then
    abort_guarded_launch 12 "TIMEOUT — ${TIMEOUT}s 内客户端未就绪（AutoJS health=$health_seen；$aj_detail）"
else
    mt_launch "READY — $VERSION $probe_side 端就绪（AutoJS $ready_side available=true）"
    mt_detail "autojs      = $aj_detail"
    mt_detail "health      = ok（HTTP 200 @ $BASE_URL/health）"
fi

# ── 世界就绪（marker）─────────────────────────────────────────────────────
if [ -z "$marker" ] && [ "$WAIT_WORLD" -gt 0 ]; then
    world_deadline=$(( $(date +%s) + WAIT_WORLD ))
    while [ "$(date +%s)" -lt "$world_deadline" ]; do
        if launch_marker_hit "$LOG"; then marker="$(launch_marker_name)"; break; fi
        sleep 2
    done
fi
if [ -n "$marker" ]; then
    mt_launch "WORLD_READY — 世界已加载（marker: $marker）"
else
    if [ "$WAIT_WORLD" -gt 0 ]; then
        mt_launch_err "WARN — --wait-world ${WAIT_WORLD}s 内未见世界 marker（仍为 READY，exit 0）"
    else
        mt_detail "world       = 未命中 marker（需要世界就用默认 -Pquickplay，或 --wait-world N）"
    fi
fi

game_pid=""
reported_pid="${aj_detail##*pid=}"
[[ "$reported_pid" =~ ^[0-9]+$ ]] && game_pid="$reported_pid"
mt_detail "game_pid    = ${game_pid:-未找到（可能仍在启动早期；用 jps/端口判线）}"
mt_detail "log         = $LOG"
mt_detail "pid_file    = $PIDFILE"
mt_detail "收停        = bash scripts/test/win/stop.sh --version $VERSION"
exit 0
