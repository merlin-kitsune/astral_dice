# AutoJS 测试库来源记录（PROVENANCE）

本文件记录测试库类 jar 的来源与本地分发坐标；各投放步骤只**追加**自己的记录，不覆盖他人内容。

### AutoJS Maven 分发记录（`scripts/test/tools/publish_autojs_maven.py`）

由 scripts/test/tools/`scripts/test/tools/publish_autojs_maven.py` 写入（本地 mavenLocal 分发；**不是** Curse/Modrinth 发布件）。

- `cc.sighs.autojs:AutoJS-forge-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-forge-1.20.1-1.0.0.jar`（SHA256 `3fc90d40204d87aae097016a99cce3eb0f9a497a62c2f4113bd3e15dd3680987`）
  - 构建来源: `temp/AutoJS-src/targets/forge-1.20.1/build/libs/AutoJS-forge-1.20.1-1.0.0.jar`
  - 装载方式: ModDevGradle legacyforge: modRuntimeOnly 解析期 SRG->named
- `cc.sighs.autojs:AutoJS-fabric-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-fabric-1.20.1-1.0.0.jar`（SHA256 `66fc361f4a030bc43bf152d29cbc24ca0860bb8d86d46ee71127fc83c661cda6`）
  - 构建来源: `temp/AutoJS-src/targets/fabric-1.20.1/build/libs/AutoJS-fabric-1.20.1-1.0.0.jar`
  - 装载方式: Fabric Loom: modRuntimeOnly 解析期 intermediary->named


### AutoJS vendor 记录（`scripts/test/win/mt.sh --phase env` 的手投放路线，2026-10-17 批次）

由 ``scripts/test/win/mt.sh --phase env`` 的 `AutoJS vendor 步骤` 使用：把 jar 直接复制进 `run/<版本>/mods`，
**不经** Maven（``scripts/test/tools/publish_autojs_maven.py`` 那条路走的是 mavenLocal + modRuntimeOnly，见上节）。

- 上游仓库：https://github.com/MerrySnow404/AutoJS
- 许可证：**GPL-3.0**（jar 内 `META-INF/neoforge.mods.toml` 的 `license` 字段同为 GPL-3.0）
- 克隆提交：`eb4d971d088cb2bde119a8393f97e8209a8702d5`（2026-10-17，`Expand AutoJS testing guidance`）
  —— 本地克隆目录 `temp/AutoJS-src`（**不入库**）
- 构建命令（在 `temp/AutoJS-src/targets/<target>` 下）：
  `.\gradlew.bat --no-daemon --console=plain build`（不传 `-Pautojs.localToolchain`，见 spec §1）
- **为什么不从 CurseForge / Modrinth 下载**：上游不发布现成 jar（没有 CurseForge / Modrinth 项目，
  也没有 GitHub Release 资产），只能从源码构建；而测试台要求在仓库内就能拿到**确定的**产物
  （否则每台机器 / 每次 CI 都得先能构建仓库之外的工程）。因此把构建产物当只读测试资产管理，
  钉死来源与哈希。

可直接手投放（生产映射 mojmap）的两条线：

| 文件 | 字节 | SHA256 | 投放目标 |
| --- | --- | --- | --- |
| `AutoJS-neoforge-1.21.1-1.0.0.jar` | 163541 | `75eae0435372ecda34c18d15cfd175c5fa9dd8efe6517c51ce7f1d84c0062688` | `run/1.21.1/mods` |
| `AutoJS-neoforge-26.1-1.0.0.jar` | 164568 | `28e24fa867ea1493cc887e1a36248f7ee7260b73357b1848364dfd2694161144` | `run/26.1.2/mods` |

``scripts/test/mt_preflight.py`` 的 `MT_PREFLIGHT_AUTOJS` 会逐个复核上表的 SHA256。

前置（rhino）：AutoJS 在自身 `mods.toml` 里把 `rhino` 声明为 **required**（两线 `versionRange` 均为
`[2101,)`），故**不额外 vendor rhino** —— 两条线的 `run/<版本>/mods` 里本来就有 KubeJS 带来的
`rhino-2101.2.8-build.91.jar`，重复投放会触发 FML `Duplicate mods:` 拒绝启动。
`AutoJS vendor 步骤` 投放后会复核「恰好一个 rhino 且满足区间」（区间从 AutoJS 的 jar 内读取，不硬编码）。

## forge-1.20.1 双产物口径（2026-10-22，dev=named / 整合包=reobf）

- **dev 运行**（`run/1.20.1/mods`）用 `build/devlibs/` 的 **named** jar，落地文件名 `*-dev.jar`。
- **整合包**（`1.20.1-Forge 模组测试/mods`）用 `build/libs/` 的 **reobf** jar。
- 两者**不可同目录共存**（同 modId 两份 ⇒ duplicate mod 拒绝启动），旧 jar 只能改名保留（`.jar.bak-*` / `.jar.reobf-*`）。
- 依据：`forgeclientuserdev` 运行环境发布**官方名（Mojmap）**，而 `build/libs` 是 reobf（SRG）——
  jar 内按 SRG 名调用 MC 的类会抛 `NoSuchMethodError`；`Error` 不被 MCP 的 `catch(Exception)` 兜住，
  故表现为启动期硬失败。取证：reobf jar 362 处 `m_xxxxx_` 调用点，devlibs jar 0 处。


### AutoJS Maven 分发记录（publish_autojs_maven.py）

由 scripts/test/tools/publish_autojs_maven.py 写入（本地 mavenLocal 分发；**不是** Curse/Modrinth 发布件）。

- `cc.sighs.autojs:AutoJS-forge-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-forge-1.20.1-1.0.0.jar`（SHA256 `3fc90d40204d87aae097016a99cce3eb0f9a497a62c2f4113bd3e15dd3680987`）
  - 构建来源: `temp/AutoJS-src/targets/forge-1.20.1/build/libs/AutoJS-forge-1.20.1-1.0.0.jar`
  - 装载方式: ModDevGradle legacyforge: modRuntimeOnly 解析期 SRG->named
- `cc.sighs.autojs:AutoJS-fabric-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-fabric-1.20.1-1.0.0.jar`（SHA256 `66fc361f4a030bc43bf152d29cbc24ca0860bb8d86d46ee71127fc83c661cda6`）
  - 构建来源: `temp/AutoJS-src/targets/fabric-1.20.1/build/libs/AutoJS-fabric-1.20.1-1.0.0.jar`
  - 装载方式: Fabric Loom: modRuntimeOnly 解析期 intermediary->named
- `cc.sighs.autojs:AutoJS-fabric-1.21.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-fabric-1.21.1-1.0.0.jar`（SHA256 `f498cf4a9d8df3a26554d09b09ce615eb2badba08120964460703677c4822fa3`）
  - 构建来源: `D:\MCProject\AutoJS\targets\fabric-1.21.1\build\libs\AutoJS-fabric-1.21.1-1.0.0.jar`
  - 装载方式: Fabric Loom: modRuntimeOnly 解析期 intermediary->named（依赖 rhino 2101 多加载器单 jar）


### AutoJS Maven 分发记录（publish_autojs_maven.py） `24a0b129752d592c`

由 scripts/test/tools/publish_autojs_maven.py 写入（本地 mavenLocal 分发；**不是** Curse/Modrinth 发布件）。

- `cc.sighs.autojs:AutoJS-forge-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-forge-1.20.1-1.0.0.jar`（SHA256 `3fc2ee4e45dd4dc14aa7a5ebe1910fa87b118180b6946c3b6a7e4947838ac3e9`）
  - 构建来源: `D:\MCProject\AutoJS\targets\forge-1.20.1\build\libs\AutoJS-forge-1.20.1-1.0.0.jar`
  - 装载方式: ModDevGradle legacyforge: modRuntimeOnly 解析期 SRG->named
- `cc.sighs.autojs:AutoJS-fabric-1.20.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-fabric-1.20.1-1.0.0.jar`（SHA256 `a44e8972691928a50b1fc68ce7e2693f5de60ded688f37577f2cf521fe135764`）
  - 构建来源: `D:\MCProject\AutoJS\targets\fabric-1.20.1\build\libs\AutoJS-fabric-1.20.1-1.0.0.jar`
  - 装载方式: Fabric Loom: modRuntimeOnly 解析期 intermediary->named
- `cc.sighs.autojs:AutoJS-fabric-1.21.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-fabric-1.21.1-1.0.0.jar`（SHA256 `ed5ad56b9e32f270c333b03a0034a2e6479268ac884f80739755042931d8c4d1`）
  - 构建来源: `D:\MCProject\AutoJS\targets\fabric-1.21.1\build\libs\AutoJS-fabric-1.21.1-1.0.0.jar`
  - 装载方式: Fabric Loom: modRuntimeOnly 解析期 intermediary->named（依赖 rhino 2101 多加载器单 jar）
- `cc.sighs.autojs:AutoJS-neoforge-1.21.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-neoforge-1.21.1-1.0.0.jar`（SHA256 `841dc74c093b3566a442dc9fea8a10a3ce1660e6d8aa9c4965c28e94e203a79b`）
  - 构建来源: `D:\MCProject\AutoJS\targets\neoforge-1.21.1\build\libs\AutoJS-neoforge-1.21.1-1.0.0.jar`
  - 装载方式: NeoForge 测试实例 mods 目录
- `cc.sighs.autojs:AutoJS-neoforge-26.1:1.0.0`
  - jar: `scripts/test/resources/mods/autojs/AutoJS-neoforge-26.1-1.0.0.jar`（SHA256 `129e89ec95abdb9a69d134268a09fe9447469277c880031a9dec9b0d6759774d`）
  - 构建来源: `D:\MCProject\AutoJS\targets\neoforge-26.1\build\libs\AutoJS-neoforge-26.1-1.0.0.jar`
  - 装载方式: NeoForge 测试实例 mods 目录

 ### 2026-12-02 五线重编译

 - 上游基线 `MerrySnow404/AutoJS` 的 `main` 提交为 `7138d72cda5641c8393850f39fe1a832177842f0`。本地 checkout 为 `67b585e1a613af39323a415505130ff92bc78911`，含 Fabric 1.21.1 适配。
 - Forge 使用 `reobfJar`，Fabric 使用 `remapJar`，NeoForge 使用 `jar`。各线保留原有编译期依赖配置，游戏测试使用 AutoJS 和 Rhino。
