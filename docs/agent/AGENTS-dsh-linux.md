# DSH 在 Linux 原生宿主的规则正本（AGENTS-dsh-linux）

> **定位**：本文件是 **DSH 宿主在 Linux 原生环境**下的主规则。DSH 在 Linux 上先读本文件，再按根 `AGENTS.md` 的共同红线与按需索引执行；**Windows 规则**见 `docs/agent/AGENTS-dsh.md`（历史正本，仅对 Windows 宿主有效）。
> **冲突裁决**：同一宿主上两份文件冲突 ⇒ **Linux 宿主以本文件为准**，Windows 宿主以 `docs/agent/AGENTS-dsh.md` 为准；共同红线以根 `AGENTS.md` 为准。
> **红线原文不复制**：红线区逐字原文的唯一副本在 `docs/agent/AGENTS-dsh.md`〈📍 生效红线区〉（`docs/agent/verify-split.py` 项 1b 拿它和 `docs/agent/AGENTS-full.md` L2–L71 逐字比对）。本文件只给 **Linux 下的替换/补充口径**，复制第二份会让红线两处漂移。
> 工作树、依赖、构建结果与运行环境以本次实读为准，旧批次日志不能证明当前可用。
> 原生 Linux 与 Windows 共用 NTFS 工作树。先检查挂载、权限、换行与路径大小写。
> 本文按 Linux 原生环境记录三线测试和构建流程。版本信息以当前工作树为准。

## 🚀 会话启动第一步：加载 using-superpowers（2026-10-24 用户裁决，每次会话必做）

- 回复任何内容、调用任何工具**之前**，先调用 `skill` 工具、`name="using-superpowers"`。
- 该技能规定「先查技能目录，1% 可能适用就须加载」，并负责其它流程类技能（brainstorming / writing-plans / systematic-debugging / verification-before-completion 等）的按任务加载。
- `skill` 工具不可用（未注册 / 加载失败）时，**必须**在回复里明写「本次会话未能加载 superpowers」，不得假装已加载。

## ⚙️ 环境与工具链口径（Linux 原生）

### 1. 主机与桌面（实读）

- **物理机**：`systemd-detect-virt` = `none`，DMI `MS-7E59` / `Micro-Star International Co., Ltd.`；**不是 VMware / WSL / 容器**。
- 发行版 `Ubuntu 26.04.1 LTS`（`VERSION_CODENAME=resolute`），内核 `7.0.0-43-generic`；用户 `kitsune`，登录 shell `/bin/bash`。
- 桌面 = **KDE Plasma**，会话类型 **Wayland**：`XDG_SESSION_TYPE=wayland`、`WAYLAND_DISPLAY=wayland-0`、`DISPLAY=:0`、`XDG_RUNTIME_DIR=/run/user/1000`。
- **XWayland 是 MC 的硬前提**：MC 1.20.1 / 1.21.1 / 26.1.2 的 GLFW 只有 X11 后端，Wayland 会话下 `DISPLAY=:0` 必须存在（`run/start-*.sh` 在 `DISPLAY` 为空时会先尝试兜底：`/tmp/.X11-unix/X0` 存在即 `export DISPLAY=:0`，再从 `/run/user/$(id -u)/xauth_*` 取 `XAUTHORITY`；两段都不成立才 `exit 1`。各线窗口在 VM 期实测都是 X11 窗口，真机沿用同一结论）。
- **双系统互操作是本机的新前提**：本机 Linux 与 Windows 交替启动，共用同一块 NTFS 盘（Windows `F:` = `/mnt/f`，`D:` = `/mnt/d`）。用户硬约束（2026-10-31）：**Windows 下的开发配置与资产不可改**——本文件所有动作只动 Linux 侧、只动仓库内该动的文件。
- **AppArmor 已启用**（`/sys/module/apparmor/parameters/enabled=Y`，2026-11-10 实读）；无 SELinux；**没有** hgfs、9p、WSL、`~/Project`。

### 2. 路径（绝对路径纪律）

| 用途 | Linux 路径（实读） | Windows 侧同一批文件 |
|---|---|---|
| **主线工作树（`multi-main`，封版线）** | `/mnt/d/MCProject/astral_dice_multiloader` | `D:\MCProject\astral_dice_multiloader` |
| 前置库 starengine | `/mnt/d/MCProject/starengine` | `D:\MCProject\starengine` |
| **当前开发树（`multi-dev-next`，本会话树）** | `/mnt/d/MCProject/astral_dice_multiloader-next` | 同名 |
| 宿主互斥锁 | `/mnt/d/MCProject/.agent-locks/` | `D:\MCProject\.agent-locks\` |
| **整合包根（Minecraft 实例）** | `/mnt/d/.minecraft`（`MC_HOME` 可覆盖） | `D:\.minecraft` |
| 本机 mavenLocal | `/home/kitsune/.m2/repository/` | `%USERPROFILE%\.m2\repository`（**不是同一份**） |
| DSH 用户级配置 | `/home/kitsune/.dsh/` | `C:\Users\<user>\.dsh\`（**不是同一份**） |
| 盘挂载 | `/mnt/c`(ntfs3 **ro**) `/mnt/d` `/mnt/e` `/mnt/f`(ntfs3 rw) | `C:` `D:` `E:` `F:` |

- 直接在当前分支工作树操作，使用实际挂载路径。
- 日常命令使用仓库相对路径。跨工作树读取时用 `git -C <绝对路径> status --short --branch -uall`、`git -C <绝对路径> rev-parse HEAD` 分别核对实际分支、提交和未跟踪文件。
- 文档/交接一律写相对仓库根的路径；宿主绝对路径只放交接文档的「附录 A 快照」。
- `/mnt/c` 是 Windows 系统盘、**只读挂载**；任何产物都不要往 `/mnt/c` 写。

### 3. NTFS 挂载特性（替代旧 hgfs 节）

- 挂载实读：`/dev/nvme2n1p1 on /mnt/f type ntfs3 (rw,uid=1000,gid=1000,dmask=0077,fmask=0077,acl,iocharset=utf8,prealloc)`；`/mnt/d`（`/dev/nvme0n1p5`）同参数；`/mnt/c`（`/dev/nvme0n1p3`）为 `ro`；根 `/` 为 ext4（`/dev/sda2`）。
- **链接与原子写实测（2026-10-31，`/mnt/f` 临时目录）**：`ln -s` **OK**、硬链接 **OK**、同目录 `mv` **OK**、`sed -i` **OK**、`python3 os.replace` 原子替换 **OK**、`chmod +x` 后可直接执行 **OK**。
  - ⇒ VM hgfs 上「不能用 `write`/`edit`（硬链接 EPERM）、只能 `cat > <<'EOF'`」的限制**已消失**：Linux 侧文本编辑可直接用 `write`/`edit` 工具，改完仍按〈命令执行规范〉做 `file` / `wc -l` 自检。
- **目录属主坑（已修复，留作复发预案）**：2026-10-31 用户明确授权后，已对本机 4 个仓库（`astral_dice_multiloader` / `astral_dice_multiloader-next` / `starengine` / `starengine_next`）执行 `sudo chown -R kitsune:kitsune`，`uid 1001` / `gid 1002` 归零，并配好免密 sudo（`/etc/sudoers.d/90-kitsune-nopasswd`）。**历史症状**：`docs/agent/` 曾是 `1001:1002`/`755` ⇒ `kitsune`(1000) 对目录无写权限，`write` 的 tmpdir+rename 报 `EACCES`，只能覆盖已属自己的既有文件。**若复发**（从 Windows 侧新建/复制进来的文件可能带 Windows 侧 uid）：先 `stat -c '%u:%g %n' <路径>` 确认，再 `find <repo> -uid 1001` 列全，**报用户后再 chown**，不要自行扩大范围。
- **同一坑的第二面（构建树写不进去）**：症状是 `publishToMavenLocal` 报 `Could not write to file '.../build/publications/mavenJava/pom-default.xml'`，或 Gradle 写 `build/reports/problems/problems-report.html` 时 `AccessDeniedException`（**多线同一处失败，不是依赖问题**）。构建树已随上面的 chown 修好；**无需 root 的应急绕法**仍是：`mv <line>/build <line>/build.vmresidue-<日期>` → `cp -a` 复制回 `build/`（新目录属自己，mtime 保留）⇒ `createMinecraftArtifacts` 仍判 `UP-TO-DATE`，不重新 decompile；这样留下的残留目录要 root 才能删（2026-10-31 已清掉 7 个、约 478 MB）。
- **大小写**：Linux 的 ntfs3 视图**区分大小写**（`CaseTest.txt` 存在时 `casetest.txt` 不存在）；Windows 侧不区分。仓库 `core.ignorecase=true`（Windows 克隆遗留）⇒ **只改大小写的重命名**可能被 git 当成无改动；需要改名时用 `git mv` 并 `git status` 复核真实文件名。
- **权限位不可信**：挂载带 `dmask=0077,fmask=0077,acl`，文件常显示 `700`/`600`；**不要**用权限位判断可执行性，`gradlew`/`*.sh` 直接试跑（`bash gradlew` 永远可用）。
- **I/O 比 ext4 慢**：本机 ntfs3 的倍数**尚未系统实测**，不编数字；Gradle 缓存（`~/.gradle`，在 ext4 家目录）与 `build/`（在 NTFS）分居两盘。大临时文件优先 `/tmp/dsh-<session>/`。
- **双系统互操作**：同一时刻只有一个 OS 在跑；不要在 Windows 休眠/快速启动占用该盘时写盘。中文/日文目录名正常（`/mnt/d/.minecraft/versions/狐の航空学 Voxy Edition` 实读存在）。

### 4. JDK（daemon 统一 21；toolchain 17/21/25 由 Gradle 自动选）

- `/usr/lib/jvm/` 实读有 `java-17-openjdk-amd64`、`java-21-openjdk-amd64`、`java-25-openjdk-amd64`。
- **系统默认 `/usr/bin/java` = `openjdk 21.0.13.0.3 2026-10-24`**（2026-11-10 实读；**VM 期默认是 25，已变**——不要沿用旧文档的 25 口径）。
- **Gradle daemon JVM 必须 ≥ 21：本仓所有 `./gradlew …` 一律先 `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`**。
- 下表是各子项目的 **`java.toolchain.languageVersion` 编译目标**，**不是 daemon 选择依据**（daemon 固定 21，Gradle 自动选对应 JDK 编译）：

| 子项目 | 工具链 Java | 依据 |
|---|---|---|
| `neoforge-1.21.1` | 21 | `neoforge-1.21.1/build.gradle:63` `JavaLanguageVersion.of(21)` |
| `forge-1.20.1` | 17 | `forge-1.20.1/build.gradle:63` `of(17)` |
| `neoforge-26.1.2` | 25 | `neoforge-26.1.2/build.gradle:75` `of(25)` |

- `settings.gradle` 同时加载三个子项目。Gradle 守护进程与子项目编译用的 Java 工具链分别配置。
- toolchain 由 `settings.gradle` 的 `org.gradle.toolchains.foojay-resolver-convention` 1.0.0 解析；**优先本机 `/usr/lib/jvm`**，foojay 仅在本机缺该版本时才下载。策略：**以显式 `JAVA_HOME` 为主**，不把自动下载当默认兜底；本机三套 JDK 已在位。
- **不要**按线把 `JAVA_HOME` 切成 17 去跑 gradle；**统一 21** 作 daemon，各线构建与实机共同验证过（25 亦可跑，不作默认）。
- **wrapper 自检（本批实跑通过）**：`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew --version` ⇒ `Gradle 9.5.1` / `Launcher JVM: 21.0.13.0.3` / `Daemon JVM: /usr/lib/jvm/java-21-openjdk-amd64` / `OS: Linux 7.0.0-43-generic amd64`（2026-11-10 复核读数）。

### 5. Gradle（唯一构建入口）

- wrapper：每棵树自带 `gradlew`（`<树>/gradlew`，实读 8,733 B、可执行；`-next` 与主线树各一份，别混用），`gradle/wrapper/gradle-wrapper.properties` 的 `distributionUrl=https\://mirrors.aliyun.com/gradle/distributions/v9.5.1/gradle-9.5.1-bin.zip` ⇒ **Gradle 9.5.1，aliyun 镜像**（两棵树一致；旧文档 9.2.1 已过期）。
- **`~/.gradle` 已 3.4 GB 非空**（2026-11-10 实读：`dists/` 同时有 `9.2.1` 与 `9.5.1`，另有 `caches/`、`daemon/`、`native/`、`wrapper/`）⇒ 首次下 dist 的一次性成本**已付**。旧文档「迁移后为空」已过期；若哪次报 dist 缺失，先 `ls ~/.gradle/wrapper/dists/` 再决定重下，别误判成构建失败。
- 构建命令（**Linux 用 `./gradlew`，没有 `gradlew.bat`**）：

  ```bash
  cd /mnt/d/MCProject/astral_dice_multiloader-next   # 本会话树；要动主线树必须显式改成本仓主树路径
  export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64   # daemon JVM，必须 ≥21；不要看到线是 17/25 就改这里
  ./gradlew :neoforge-1.21.1:classes --console=plain
  ./gradlew :neoforge-1.21.1:jar --console=plain
  ```

- 铁律：**所有 `./gradlew …` 之前 `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`**；编译目标由 `java.toolchain` 决定，与 daemon JVM 无关。
- 根 `gradle.properties` 实读：`org.gradle.jvmargs=-Xmx3G`、`daemon=true`、`parallel=true`、`caching=true`、`configuration-cache=true`。
- **网络口径：Linux 原生宿主只有 TUN 直连，没有 Gradle 代理**（2026-11-10 用户裁决）——clash-verge-rev 以 **TUN 全局接管**路由，Gradle 与游戏 JVM **都走直连**；Windows 那套「设 `systemProp.*.proxy*` 指向 `http://127.0.0.1:7897`」在本机**不适用**，`~/.gradle/gradle.properties` 的代理块已按此删除（见〈依赖镜像〉后的出网条目）。
  - 由此，实机客户端里 Forge 自带 `[Forge Version Check/WARN] net.minecraftforge.fml.VersionChecker` 拉 `https://files.minecraftforge.net/...promotions_slim.json` 抛 `java.net.http.HttpConnectTimeoutException: HTTP connect timed out`（1.20.1 那轮 6 行 ERROR 级噪声）**只是该域名在 TUN 下不可达，不是代理缺失、不是回归、不阻断加载**。判断真伪看有没有新 crash-report 与 `AP_*` 标记，而不是数 ERROR 行数。
- **单 gradle 并发位**：同一工作树同一时间只允许一个 gradle；启动前查锁（〈互斥锁与并发〉）与 `pgrep -af gradle`。
- 先检查依赖源可用性，禁止预防性改动全局镜像。
  - ⇒ **不要创建 `~/.gradle/init.d/00-aliyun-central-mirror.gradle`**，也不要往仓库写镜像坐标；`~/.gradle/init.d/`、`~/.mc-mirror`、`~/.local/bin/neoforge-mirror-sync.sh` 不存在都是正常状态。
  - 首次构建前跑一次自检（坏了才动手，别预防性加镜像）：`curl -s -o /dev/null -w '%{http_code}\n' https://repo.maven.apache.org/maven2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.pom` ⇒ 期望 **200**。如返回 403，核对主机代理和镜像设置，不改仓库配置。
- **26.1.2 必须加 `--no-configuration-cache`**：`createMinecraftArtifacts` 的 `DefaultConfigurableFileCollection` 在配置缓存序列化阶段报 `error writing value of type …`（历史实测，与镜像无关）。
- 换线构建耗时与失败模式以**构建台账**为准（每次记录线 / 命令 / 耗时 / 结果），单次耗时不当 SLA。

- Gradle 版本由仓库的 Wrapper 固定。依赖解析报错时先核对网络、仓库和本地缓存。

### 5.1 datagen

- Forge 1.20.1 和 NeoForge 1.21.1 使用 `runData`。NeoForge 26.1.2 分别运行 `runServerData` 和 `runClientData`。

  ```bash
  cd /mnt/d/MCProject/astral_dice_multiloader-next
  export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
  ./gradlew --no-daemon :forge-1.20.1:runData :neoforge-1.21.1:runData \
    :neoforge-26.1.2:runServerData :neoforge-26.1.2:runClientData --console=plain
  ```

- **26.1.2 的 `runClientData` 在 Sodium 下必崩**（2026-11-10 实测，exit 134 / SIGBUS）：Sodium 探到 `LinuxPciAdapterInfo[vendor=NVIDIA, name=GB202 [GeForce RTX 5090]]` 后打 `[NVIDIA_THREADED_OPTIMIZATIONS_BROKEN, NO_ERROR_CONTEXT_UNSUPPORTED]`、"Modifying process environment"，随后 JVM 崩在 `ld-linux-x86-64.so.2`（JRE 25.0.5）。绕法：跑前把 `run/neoforge-26.1.2/mods/sodium-neoforge-*.jar` **与** `iris-neoforge-*.jar` 一起临时移出（只移 sodium 会因 iris 硬依赖报 `Mod iris requires sodium 0.6 or above`），跑完必须放回。
- **谁在跑 datagen 之前必须先补 starengine**（见〈6. 前置库 starengine〉），否则配置期就挂。
- **仓里 generated JSON 由 Gson 写出、无尾换行**；手抄 JSON 带尾换行 ⇒ 重跑 datagen 会以「去尾换行 / 键顺序」形式产生大量纯格式 diff。**以 datagen 输出为真值**，不要手工把手抄格式改回去。语义漂移（判据键 `has_star_coin_dust`→`has_blank_chip` 等）也要跟着接受。
- 数据生成器缺失时可能删除已生成文件。出现意外删除时，先核对对应 provider 是否注册，再检查生成结果。
- **`runClient` 跑前也必须 park 本线 jar（2026-11-10 实证，比 datagen 更隐蔽）**：`run/neoforge-1.21.1/mods/astral_dice-*.jar` 会被 runClient 当额外 mod 载入（log `Considering mod file candidate … Found valid mod file astral_dice-…jar`），与 `-Dfml.modFolders=…build/classes/java/main` 的同名 mod 并存 ⇒ **实机实际跑的是 jar 里的旧代码**，改源码+`compileJava` 完全不生效（本轮证据：源码 `setPos(pos.getY())` 已改，实机新生门 y 仍 `-59.75`）。处置：`mkdir -p temp/live-parked && mv run/<子项目名>/mods/astral_dice-*.jar temp/live-parked/`，跑完 `mv` 回。**任何「源码改了但实机没变」先查这条。**
- **P0 的 `runData` 跑前必须 park 本线 jar**（2026-11-10 实证）：`run/neoforge-1.21.1/mods` 与 `run/forge-1.20.1/mods` 里的 `astral_dice-*.jar` 会进 datagen 的 launch classpath（日志 `Found valid mod file astral_dice-…`），与 `-Dfml.modFolders=…build/classes/java/main` 的同名 mod 冲突 ⇒ datagen 实际跑**旧 jar 里的代码**，新加的 provider 一条都不生效（连跑两遍都「BUILD SUCCESSFUL 但产物没变」）。处置：跑前 `mv run/<子项目名>/mods/astral_dice-*.jar temp/datagen/parked/`，跑完放回。
- **`runData` 收尾不退出**（forge 1.20.1 实证）：provider 跑完 + `HashCache: Caching: total files: … written: N` 行出现 = 产物已落盘；之后 JVM 卡在 Collective 更新检查线程，`BUILD SUCCESSFUL` 可能永远不到（前台 `gradlew` 会一直挂到超时）。判据改用 `HashCache` 行 + `git status <线>/src/generated`，然后 `pkill -f dataRunProgramArgs`。**`pkill -f` 的 pattern 不能出现在同一条 `bash -c` 命令行里**，否则会把自己的 shell 一起打死（本轮连踩两次，表现为工具调用零输出）。
- **NTFS 上的假 M**：datagen 重写文件后 `git status` 会冒出几百条 M，但 `git diff` 为空、`git hash-object` 与索引一致、`git update-index --really-refresh` 仍报 needs update。处置：对目标路径 `git add` 一次即恢复干净；**判真正改动只看 `git diff --numstat`**。


### 6. 前置库 StarEngine

- 从三个 `gradle.properties` 读取当前的 `starengine_version`。
- 正确顺序：先在**库仓**发布到本机 mavenLocal，再构建本仓。缺哪条线的制品，哪条线就解析失败（`Could not resolve com.merlinkitsune.starengine:...`）。
- 本开发树使用 `starengine_next` 的 `next` 分支。只在开发工作树归集产物。
- 发布命令（daemon JVM 必须 21）：
  ```bash
  cd /mnt/d/MCProject/starengine_next   # 注意是本开发树对应的库仓，不是旧的 starengine
  export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
  ./gradlew :neoforge-1.21.1:publishToMavenLocal --console=plain
  ./gradlew :forge-1.20.1:publishToMavenLocal    --console=plain
  ./gradlew :neoforge-26.1.2:publishToMavenLocal --console=plain
  ```
  本机首次已发布成功（2026-10-31，各线 `BUILD SUCCESSFUL`，各约 1s——因为 Windows 时代的 `build/moddev` 产物被 `cp -a` 保留，未重新 decompile；若 `build/` 被清空，首次会触发 decompile+patch，VM 量级 12m23s / 12m46s）。发布完成的判据：`ls ~/.m2/repository/com/merlinkitsune/starengine/starengine-<线>/<引脚版本>/` **三件齐**（jar + pom + module），且版本号与该线 `starengine_version` 逐字符相等（2026-11-10 实读旧目录只有 3 件，旧文档写「四件」是错的）。
- **若解析失败属环境问题（BLOCKED），不是产品缺陷。**

### 7. git（真实工作树 + autocrlf + 无全局代理）

- **按树分别实读**。开发树使用 `multi-dev-next`，主线使用 `multi-main`。通过 `git -C <工作树> status --short --branch` 和 `git -C <工作树> rev-parse HEAD` 核实实际分支与提交。
- 仓库级 `core.autocrlf=true`、`core.ignorecase=true`（Windows 克隆遗留）；`core.eol` 未设。
  - `.gitattributes` 只对 `src/generated/**` 的 json/cache 与 `gradlew`、`*.sh`、`*.py`、`*.conf` 强制 LF，**`.md` 不强制**。
  - **行尾现状（本批实读）**：`AGENTS.md`、`docs/agent/PROJECT-REFERENCE.md`、`build.gradle` 是 **CRLF**；`docs/agent/AGENTS-dsh-linux.md`、`scripts/test/linux/*.sh` 是 **LF**。改 CRLF 文件要按字节替换保 CRLF（`edit` 工具按 `\r\n` 匹配容易失手），改 LF 文件直接写 LF。
  - **不要整份重写既有 `.md`**（会把 CRLF 全变 LF 造成假 diff）；新建文件用 LF 并如实报告编码。
  - **只改大小写**的重命名在 `core.ignorecase=true` 下可能被 git 忽略 ⇒ 用 `git mv` + `git status` 复核。
- 实读 `git status --short -uall`，保护其他人的编辑与本地文件。
- **出网 = clash-verge-rev TUN 全局接管，直连**（2026-10-31 用户裁决 + 实读 `/configs`：`tun.enable=true`、`device=Meta`、`auto-route=true`、`inet4-address=198.18.0.1/30`，内核 mihomo `v1.19.32`）⇒ 远程 git **直接执行，不加 `-c http.proxy=…`**，也不要 `export *_proxy`（环境里本来就没有）。
  - **仓库 `.git/config` 仍有 `http.proxy`/`https.proxy` = `http://127.0.0.1:7897`**（Windows 期遗留、与 Windows 共用，**不要改**）。按 2026-11-10「Linux 只有 TUN 直连、不用代理」裁决：**Linux 上执行远程 git 时用 `git -c http.proxy= -c https.proxy= <子命令>` 覆盖成严格直连**（这也是本机默认推荐口径）；**不要** `git config --unset`（会改到 Windows 共用配置）。
  - 查代理状态用 clash-verge-rev 外部控制：`curl -s -H 'Authorization: Bearer <secret>' http://127.0.0.1:9097/configs`（`/version` 看内核）；`secret` 取 `~/.local/share/io.github.clash-verge-rev.clash-verge-rev/config.yaml` 的 `secret:` 字段 —— **不要把明文 secret 写进仓库或日志**。`401 Unauthorized` 是 secret 不对，不代表断网。
- **git hooks 在 Linux 上空转**：四个 hook 是三段 旧 shell 探测版，本机 PATH 无 旧 shell（`/mnt/c` 里是 Windows PE，不可执行）⇒ 静默 `exit 0`，松散引用自愈不执行；遇 `HEAD -> unknown revision` 先查 `git reflog`。提交前**手动**跑 `python3 -B docs/agent/verify-split.py`（四项 `[OK]`）与 `python3 tools/verify_sign_display_names.py`（`GATE: PASS`）。

### 8. 测试收尾必须关闭游戏进程（2026-10-18 裁决的 Linux 版）

- 任何轮次（含中断/失败/超时）结束，**必须**把本轮起的 Minecraft 客户端进程收干净：`kill -TERM <PID>`（超过 10s 仍在 ⇒ `kill -KILL <PID>`），随后 `ps -eo pid,comm,args | grep -i '[j]ava'` 与 `pgrep -af 'net.minecraft|forge|neoforge'` 双核对，报告里贴**原文**与计数。
- **禁止无人观察驻留**；唯一例外是失败取证：标记 **`.mt_keep_alive-<版本>`**（语义与 Windows 一致）；取证完立刻收停。
- **只杀自己起的 PID/进程组**：禁 `pkill -f java`、`killall java`（会误杀用户其它 Minecraft / IDE / Gradle daemon）。
- 标准收停 = `bash scripts/test/linux/stop.sh --version <线>`（输出 `LINUX_STOP: OK` 才算无残留；`--purge-saves` 按需清测试世界）。
- 收尾还要确认没有残留 gradle daemon 占住构建位（`./gradlew --stop` 或保留 daemon 但记录 PID）。

## 下沉到 StarEngine 的判定规则（2026-10-19 裁决，**与宿主无关**，原文口径保留）

1. **不含饰品 API**：涉及 Curios 的类不下沉；`item/CurioSlotUtil` 明确排除。
2. **不下沉筹码流派体系类**：`item/ChargeManager`、`item/HealingManager`、`item/StarLightManager` 排除。
3. **第三方 API 注册放 starengine**，本仓只保留下沉后的关键联动点。
- 候选（按安全度）：`target/HoldToSelect`（最安全）> `event/EffectTimerGuard` > `combat/PartyRelations` > `combat/EliteTargets` > `target/SelfTargetable`。
- 下沉后必须回跑两线编译与守门；Linux 侧守门现状见〈测试台现状〉。

## ⛔ 代理协作契约 —— A 方案 + 子代理职业指定（Linux 宿主同样生效）

### A. 主 Agent 的额度与动作口径

- 主 Agent **每回合 ≤ 6 个请求**；**不亲自执行任何命令**（构建、测试、改源码一律派子代理）。
- **一次派发 + 一次等待**：`wait_agent` 用长超时（**≥ 600s**），**禁止**轮询（反复 `list_agents` / `wait_agent` 短超时）。
- **验收只看产物**：`文件:行号` + 命令输出片段 + `git rev-parse --short HEAD`；不认口头「已完成」。
- **上下文闸门**：> 15–20 回合或 > 25 万 tokens ⇒ 落盘 `plan.md` / `findings.md`（放 `temp/`，不入库）后新开会话。
- **子代理模型固定且唯一**：派活时显式写 `provider: "deepseek-account"` + `model: "deepseek-flash"`（= DeepSeek-V4.1-Flash，2026-11-10 实读本机注册表）。本机**没有** `deepseek-official` 这个 provider，旧文档写的那个会派活失败；换环境先用 `list_subagent_models` 实读再写。**不得**换其它 model/provider；路由失效 ⇒ 停下报用户，不自行降级。

### B. 子代理职业指定（brief 第一句）

- brief **第一句**必须是「你是一位<职业>（<加载器>/MC <版本>），<该职业的交付标准>」。
- 任务 → 职业对照：模组开发 / 跨加载器移植 / 项目文件分析员 / 本地化工程师 / 构建 CI 工程师 / JVM 崩溃排查 / 独立功能审查员 / 技术文档工程师 / 资源包与手册工程师。
- **免人设句必须原文带**（2026-10-22 起）：「不要使用任何人设 / 角色扮演 / 语气修饰 / 昵称自称，按你的职业身份以中性技术口吻输出」。
- 审查取证类一律用**全新** `subagent`（不吃本会话上下文，避免自证）。
- 职业指定的三个作用：约束动作边界、给质量标准、固定模型。

### B-2. 派活通道（只走 DSH 自带）

- 通道：`subagent` / `subagent_fork`；团队并行用 `spawn_teammate` + `team_task_*`（`write_scopes` 互不重叠、`blocked_by` 定序，写完由 Lead 复核最终 diff）。**复核不走 `code_review_*`**（2026-11-07 起弃用），见〈二次验证规范〉。
- 纪律：一次一件（一个可独立验收的改动面 + **一个**编译目标）；brief 宁可多写 3 行判据；同一任务最多重试 **1 次**；验收只看产物。
- 团队并行时写范围（子代理 brief 里的文件白名单）必须互不重叠；`send_message` 改需求，`interrupt_agent` 止血。

### C. 交接依据

按当前工作树、工程规范、已核实证据和用户决定记录交接。先看 `docs/agent/PROJECT-REFERENCE.md` 与 `KNOWN-ISSUES.md`，不从旧报告推断本轮通过。
## 📌 本文件的定位与自检

- 本文件 = **DSH on Linux 的规则正本**；`docs/agent/AGENTS-dsh.md` = **Windows 原生**历史正本（不删、不改红线区，`verify-split.py` 项 1b 依赖它）。
- 按 `docs/agent/AGENTS-TOC.md` 查阅 `docs/agent/AGENTS-full.md` 对应章节。运行 `python3 -B tools/gen_agents_toc.py --check` 核对索引。
- 派活 brief 里写区间 `L<a>–L<b>`（查 `AGENTS-TOC.md`），读规则由**子代理**执行，不要把大段原文贴进主会话。
- 自检：`python3 -B docs/agent/verify-split.py`（四项：快照保序包含 + `AGENTS-dsh.md` 红线区与快照 L2–L71 逐字一致 / 根 `AGENTS.md` 结构完整 / docs 引用存在 / 体量 < 32K 且 using-superpowers 段未删）。`--strict` 只把「docs 引用」提为致命。
- 改动本文件后同样跑一遍。`[[PENDING:…]]` 应清零；若某项事实源长期不可得（如某线尚未实跑），**保留标记并列为已知缺口**，不得删标记假装已验证。

## 📍 红线区 —— Linux 替换口径（原文见 `docs/agent/AGENTS-dsh.md`〈📍 生效红线区〉）

> 本节为 **Linux 替换口径**，**不参与** `verify-split.py` 的逐字校验；红线文字正本仍是 `AGENTS-full.md` L2–L71，Linux 只替换其中的路径 / 工具通道。

红线**文字**不重写，只替换其中的 Windows 口径；下列条目按原文顺序对应：

| 红线区原文中的 Windows 口径 | Linux 宿主替换为 |
|---|---|
| 工作树 `D:\MCProject\astral_dice_multiloader` | `/mnt/d/MCProject/astral_dice_multiloader`（**同一块 NTFS 盘的原生挂载**，不是副本、不是 hgfs） |
| 前置库 `D:\MCProject\starengine` | `/mnt/d/MCProject/starengine` |
| 「相对路径陷阱」 | **不变且更严**：双系统同盘 + 多工作树共存，任何跨仓命令都必须绝对路径 |
| 「分支归属纪律（禁止镜像/回填）」 | **不变**（宿主无关）；`~/Project` 副本层已不存在，不要按旧文档重建 |
| 发布投放（整合包 `versions/<实例>/mods`） | Linux 宿主**可**投放：根 = `/mnt/d/.minecraft`（`MC_HOME` 可覆盖，根 `build.gradle` 的 `mcHomePath` 统一解析：`MC_HOME` > `/mnt/d/.minecraft` > `D:/.minecraft`）；Windows 宿主同一批文件在 `D:\.minecraft`。**「默认不部署」红线不变**（仅用户明确下达时跑 `pushToGame`/`build`） |
| 出网 / git 代理 | **2026-11-10 用户裁决**：Linux 原生宿主用 clash-verge-rev **TUN 模式**全局接管（`tun.enable=true` / `198.18.0.1/30`）⇒ **Gradle / git / 游戏 JVM 全部直连，Windows 的 `127.0.0.1:7897` 代理口径在本机不适用**（`~/.gradle/gradle.properties` 代理块已删）；仓库 `.git/config` 的 `http(s).proxy=127.0.0.1:7897` 是 Windows 共用遗留、**不改**，Linux 上用命令级 `-c http.proxy= -c https.proxy=` 走直连；clash 未运行 ⇒ gradle 加 `--offline`；状态查 `127.0.0.1:9097`（Bearer secret） |
| 远程 push / 打 tag / 发布 | **不变**（须用户明确要求）；本地提交按根 `AGENTS.md` 第 3 / 8 条「早提交、勤提交」执行 |
| `models/` `images/` `sound/` 与 `run/` 内他人产物 | **不变**：出现不属于自己的改动 ⇒ 停手报告，不 add/commit/stash/checkout/删除 |
| 「Windows 开发配置不可动」 | **新增（2026-10-31 用户硬约束）**：本机与 Windows 共用同一块盘；只改 Linux 侧需要的文件，不删 / 不改 Windows 专属配置（`mt.conf` 的 Windows 路径、旧脚本（已删除）、`gradlew.bat`、`run/start-*.bat`、`.vscode` 的 `F:\` 配置一律保留原样） |

- 三个子项目均覆盖，跨线功能对照以 `neoforge-1.21.1` 为基准。

## 二次验证规范（与宿主无关，命令 Linux 化）

- 触发面（5 类）：改产品源码、改规则/守门脚本、改构建配置、改数据/配方、任何「已修好/已通过」的结论。
- **复核 = 一次性独立 `subagent` + `review-agent` 技能**（2026-11-07 用户裁决；`dsh_code_review` / `code_review_preview` / `code_review_execute` **已弃用**，不要再按旧文档走）。要点：全新 subagent（不吃本会话上下文）→ 加载 `review-agent` 技能 → 只给范围不给结论；**禁喂**主会话结论/倾向，让它自己 `git diff` 取证。
- 报告验收 5 条：① 结论有产物/行号级证据；② 每条判据可复现（给命令）；③ 区分 FAIL / ERROR / TIMEOUT / BLOCKED；④ 未做项与风险如实列出；⑤ 不给「大概/应该」。
- 两层守门不得互替：`verify-split.py` 管规则文件结构，独立复核子代理管代码/文档实质；一层通过不能替代另一层。

## 子代理与测试环境硬规则（2026-10-08 裁决，9 条 Linux 化）

1. **一 subagent 一任务，用完即弃**；不串任务、不复用上下文。
2. **测试/演示一律用非亡灵生物**（`minecraft:pillager` / `minecraft:cow`），不要用亡灵类。
3. **流程结束必关游戏进程**（见〈测试收尾〉），并核对无残留 java；收尾报告必须贴实际命令与输出原文。
4. **复核走一次性独立 `subagent` + `review-agent` 技能**（2026-11-07 起；旧口径「复核一律 `code_review_*`、不派 subagent」已作废）。
5. **实机必须由用户提示词明确下达**；未下达时禁止自行开客户端 / 连拍 / 探针。
6. **改动后旧实机证据作废**：先停旧实例，再谈新证据。
7. **开发流程**：改 → 编译 → 静态守门 → 实机（获授权后）→ 复核（分级 a–e）→ 收尾关进程。
8. **派子代理一律屏蔽人格注入**（免人设句原文带，见〈代理协作契约 B〉）。

## 命令执行规范（bash；Windows 宿主同一套 bash 口径，见 `docs/agent/AGENTS-dsh.md`〈⚙️ 环境与工具链口径〉）

1. **通道 = `run_code` 里的 `tools.bash`**（DSH PTC；一次调用一个新 shell，**不继承上一条的 `cd`/`export`**）⇒ 每条命令自带 `workdir` 或显式 `cd`，`JAVA_HOME` 逐条给。解释器 `SHELL=/bin/bash`（实读）；脚本首行 `#!/usr/bin/env bash` + `set -euo pipefail`。**禁止**再写 Windows 旧 shell 结论性命令（系统 PATH 无该解释器；旧件是 Windows 历史工具，Linux 侧不调用）。**不再新增**旧脚本 / 旧脚本模块（旧测试资产已按 `docs/features/` 下的测试资产退役登记文档退役；Windows 侧同一口径，入口 `bash scripts/test/win/mt.sh`）。
2. **禁止 `bash -c` 塞多行/嵌套引号**：多行逻辑落 `temp/tNN/<name>.sh`，显式 `bash /绝对路径/...sh` 执行，`tNN` = 本轮批次号（不入库）。
3. **长命令给超时**：`timeout --signal=TERM 300s <cmd>`；超时是独立结论（TIMEOUT ≠ FAIL ≠ ERROR）。长流程另落日志。
4. **后台任务**：`setsid bash /绝对路径/x.sh > temp/tNN/x.log 2>&1 &`，PID 记 `temp/tNN/x.pid`；禁止无日志裸跑；收尾按进程组杀 `kill -TERM -- -<PGID>`。
5. **日志纪律**：新日志落 `temp/tNN/` 或 `run/<子项目名>/logs/` 的新文件；**禁止**覆盖 `run/<子项目名>/logs/latest.log`（游戏在写）与既有 `run/datagen*.out.log`。
6. **不做无界全仓扫描**：搜索用 grep 工具（ripgrep），读文件用 read/`sed -n`；全仓 `find` / `grep -r` 会把 `build/`、`run/`、`.git` 拖进来（NTFS 上尤其慢）。
7. **权限与编码自检**：新建/改写文本后跑 `file <path>` 与 `wc -l`；`.sh` / `.py` / `.conf` 必须 LF（`.gitattributes` 已强制），`.md` 保持仓库既有形态（既有 CRLF 的别整份重写，新建建议 LF 并报告）。
8. **不提权**：不自行 `sudo`；需要 root 权限时停下报用户（凭据由用户提供，**密码严禁**写入任何文档/日志/提交）。目录权限不足（如 `docs/agent/`）时按 §3 的办法处理，不 chown。
9. **不读大文件全文**：`AGENTS-full.md` 等用区间 `sed -n`；> 200 行的目标文件先看标题/结构。

## Git 代理与操作规范

- **出网走 TUN 直连（2026-10-31 用户裁决）**：clash-verge-rev 以 TUN 接管全部路由（实读 `/configs`：`tun.enable=true`、`device=Meta`、`auto-route=true`、`198.18.0.1/30`，内核 mihomo `v1.19.32`）⇒ **远程 git 直接跑，不加 `-c http.proxy=…`**，也不要 export `*_proxy`。
  - 仓库 `.git/config` 仍有 `http.proxy`/`https.proxy` = `http://127.0.0.1:7897`（**Windows 共用配置，保留不动**）。**Linux 口径：远程 git 一律用 `git -c http.proxy= -c https.proxy= <子命令>` 走 TUN 直连**（2026-11-10 用户裁决：Linux 用 TUN，不套 Windows 代理）。
  - 排障：`curl -s -H 'Authorization: Bearer <secret>' http://127.0.0.1:9097/configs` 确认 `tun.enable=true`（secret 见 `~/.local/share/io.github.clash-verge-rev.clash-verge-rev/config.yaml`）；`/version` 看内核；`401` 是 secret 问题不是断网。Maven 侧 Central / aliyun / neoforged 直连 200，不需要镜像也不需要代理。
- 一律 `git -C /mnt/d/MCProject/astral_dice_multiloader <子命令>`；**默认不 push / tag / 发布**，本地提交按根 `AGENTS.md` 第 3 / 8 条执行；远程操作须用户明确要求。
- 提交前 `git status --short -uall` 必须只剩用户未跟踪素材（4 个文件，见〈git〉）；有他人改动 ⇒ 停手报告。
- `git add` 只加本轮明确产物；**禁止** `git add -A`、`git stash`、`git checkout --` 清别人的改动。

## 桌面控制与实机通道（Wayland）

- 桌面驱动 = DSH MCP **`computer-use-linux`**（bin `/home/kitsune/.local/bin/computer-use-linux-mcp`，stdio；KDE Wayland 下 AT-SPI + KWin 脚本后端 + `xdg-desktop-portal` RemoteDesktop/InputCapture）。**旧的 `computer-use`（`@mirsella/computer-use-mcp`）在本机不存在，不要按它写命令。**
- 2026-10-31 `doctor` 实读：AT-SPI `IsEnabled=true`、`can_build_accessibility_tree=true`、window backend `kwin` 可用（`list_windows`/`focused_window`/`activate_window` 可列可聚焦）、RemoteDesktop portal 可用（`AvailableDeviceTypes=7`，指针+键盘）、`can_send_development_input=true`；**screenshot 走 portal，capture 状态 `unverified`**（首次截图可能弹 portal 授权，需要人在桌面确认一次）。
- 工具面：`get_app_state` / `screenshot` / `list_windows` / `focused_window` / `activate_window` / `click` / `scroll` / `drag` / `type_text` / `press_key` / `set_value` / `perform_action` / `move_window` / `resize_window`；配 `mcp__screen-ocr__ocr_screen|ocr_find|ocr_image` 做屏幕文字定位（比纯坐标稳）。
- **本机缺的输入工具**（实读，不要假设存在）：`xdotool`、`wtype`、`wmctrl`、`grim`、`kdotool` **未安装**；`ydotool` 已装且 **socket 现已存在**（`/run/user/1000/.ydotool_socket`，2026-11-10 实读）——但按键语义未实测（布局/修饰键映射未知），**仍不要**拿它当默认通道。`spectacle` 已装（`/usr/bin/spectacle`），可做 KDE 原生截图兜底：`spectacle -b -n -a -o /tmp/mc-world.png`。
- **GUI 级驱动只在需要时用**：文字/坐标注入优先 `computer-use-linux` 的语义选择器（role/name），退而用坐标；坐标以**返回截图的 `coordinate_width/height`** 为准（可能被降采样），不要拿物理分辨率换算。
- **驱动优先级（2026-10-31 沿用）**：游戏内输入/状态读写**首选 AutoJS `eval_js`**（脚本上下文直接操作，绕过窗口焦点问题）；GUI 级（建世界、开关菜单）用 `computer-use-linux` / `spectacle` + OCR；Windows 侧的 `scripts/test/mt_inject.py`（ctypes user32 注入；原 Windows 键鼠 MCP 的替代物；该 MCP 已不在当前 DSH 环境注册，旧件仅作溯源）是 **Windows-only**，Linux 无等价实现。
- 游戏窗口是 **X11（XWayland）窗口**，`xwininfo -root -tree | grep -i minecraft` 可核对标题/几何；**GLFW 不暴露 AT-SPI**，`list_windows` 里可能看不到 MC —— 看不到就走整屏截图 + 坐标，不要卡在这里。
- 截图证据一律落 `temp/tNN/`（不入库）；不得用固定外部目录。

## AutoJS 运行时通道（Linux 侧口径）

> 运行条件与判定见 `scripts/test/TESTING-SPEC.md` 和 `scripts/test/linux/README.md`。

- 端点：Streamable HTTP `POST http://127.0.0.1:25585/mcp`，默认 bind `127.0.0.1`；探活 `GET /health` 期望 `200`：

  ```bash
  curl -fsS -m 3 http://127.0.0.1:25585/health
  ```

- 配置：`run/<子项目名>/config/autojs.json`（1.21.1 / 1.20.1 实读存在）；端口覆盖序 **`-Dautojs.port=` > `AUTOJS_PORT` > 配置文件**（`0` = 系统分配）。
- **同一时刻只能一条线占用 25585**（否则 `BindException`）；切线前先停旧客户端。
- **MCP 注册（2026-11-10 实读）**：`~/.dsh/profiles/web/cordis.patch.yml` 现注册 **4 个** server：`blockbench`（L34）/ `computer-use-linux`（L50）/ `screen-ocr`（L66）/ **`autojs`（L82）**——`transport: streamable-http`、`url: http://127.0.0.1:25585/mcp`、`headers.Accept: application/json, text/event-stream`、`failOnStartupError: false`。⇒ `mcp__autojs__{status,eval_js,kubejs_log,reload_scripts}` 已可用，**不必**再走 `curl` 打 JSON-RPC（`curl` 仍作兜底）。
  - 前提是 **25585 在听**：游戏/专用服没起时 `list_mcp_resources(autojs)` 报 `server is disconnected`，属**环境问题不是缺陷**（红线 1 仍适用：不得为验通道而自行起实机）。`~/.dsh/skills/` 仍不存在。
- 工具四件（HTTP 协议不变）：`status` / `eval_js { code, side: auto|server|client, timeout_ms }` / `kubejs_log { side, kind, limit }` / `reload_scripts { side, timeout_ms }`；返回 `{ ok, side, elapsedMs, type, value, diagnostics }`，**必看 `diagnostics`**。
- 铁律：`side` 必须明确（读权威数据用 `server`，读 HUD/FPS/输入用 `client`，`auto` 仅在两侧等价时用）；运行时不能新建注册表条目；只求值最后一个表达式；Rhino 不是 JS 反射；返回值必须 `JSON.stringify`。
- 错误归一：`isError` / `ok=false` 记 **BLOCKED**（环境问题），**不得**判成功能缺陷；端点没起同此。
- 客户端与服务端分别读取实际版本及当前上下文。不得假设脚本存在其他模组提供的全局对象。
- 安全边界：`unrestricted=true` 时**只绑 loopback**，禁 `0.0.0.0`。

## 🧪 测试台现状（Linux）

- 任务范围、命令和限制见 `scripts/test/linux/README.md` 和 `scripts/test/TESTING-SPEC.md`。
- 先取得实机授权。使用隔离实例与 AutoJS，按线串行执行。加载报错或超过 90 秒时留证、停止本轮实例并排查。
- 验证后关闭本轮进程，恢复语言、窗口和测试环境。记录未验证项，不以历史输出替代新实机。
## 互斥锁与并发

- 锁目录 `/mnt/d/MCProject/.agent-locks/`；DSH 动工作树前建 `dsh.lock`，收尾必删。**锁文件为三行口径**：`PID=` / `TIME=` / `TASK=`（见根 `AGENTS.md` 共同安全红线及 `docs/agent/AGENT-SPLIT.md` 第六节），可附加 `NOTE=` 说明行。
- 2026-11-10 实读：目录里只有 `dsh.lock`（`PID` 写的是当次 `bash -c` 的 shell，命令结束即变陈旧），`kill -0 <PID>` ⇒ 已退出，`env.sh` 报 `locks_stale=WARN`。⇒ **锁的 PID 字段不要写一次性 shell 的 PID**（写长驻会话/agent 主进程），否则每次刚建锁就被判陈旧、误导后续会话。
  - **教训（本会话踩到）**：锁里的 `PID=` 若写的是「执行 `bash -c` 那条命令的 shell PID」，命令一结束就变成陈旧锁；应写**长驻进程**（会话/agent 主进程）。陈旧锁按规则**不自行删除**，报用户后接管并改写，收尾再删。
- 动工作树或起 gradle 前：① 看锁是否存在、`kill -0 <pid>` 是否存活（`env.sh` 的 `locks_stale` 会自动报）；② 看 `build/` 最近 30 分钟有无修改；③ 存在他宿主的活跃锁（`kimi.lock` / `codex.lock` / `gemini.lock` 等）⇒ 停手等待，**陈旧锁不自行删除**，报用户。
- 同一工作树同一时间**只允许一个 gradle**；团队并行时写范围互不重叠。

## 交接与事实源（Linux 侧）

- 更新本轮交接依据与已验证结论，分开记录测试条件和未决项。
- **相对路径纪律**：交接文档、仓库内脚本、规则文本一律相对仓库根书写（脚本用 `ROOT="$(cd "$(dirname "$0")/.." && pwd)"` 自解析）；宿主绝对路径只允许出现在专题交接文档的附录快照里。

## 📇 规则索引

参阅 [现行领域规则索引](AGENTS-TOC.md)。路径、脚本和桌面操作采用本文件的 Linux 口径。
