# Astral Dice（星之骰戏）

[English](README.md) | **中文**

星之骰戏是一个以骰战为核心的 Minecraft 生存扩展。戴上骰子，在卡牌栏配好攻击牌和防御牌，再通过近战触发骰神赐福。立牌提供主动与被动技能，筹码可以围绕治愈、星光、标记与充能搭配。

## 1.6.0 更新内容

### 新方块

**星愿铁砧**用星币与经验给骰子升星，最高 3 星。升级会保留已装卡牌和每张牌的剩余耐久。

### 装备、骰战与战利品

- 新增 5 张立牌和 3 枚筹码，立牌总数增至 36，筹码池增至 70。
- 卡牌界面和战斗 HUD 使用同一套攻防计算。同种卡牌各自保留耐久，费用允许时，新牌可直接放入空槽。
- 秘密侦探的战斗奖励可以抽到暗影突袭。看板娘按实际送达的战斗牌发放星币，动作栏显示玩家实际收到的数量。
- 埋藏宝箱固定保留 1 枚空白筹码，常规与末地城宝箱的空白筹码出货率提高到 6%。
- Forge 1.20.1 与 NeoForge 1.21.1 可选装 KubeJS 附属，用服务端脚本接入内容、钱包、伤害与战斗属性。

[自 1.5.1 以来的完整玩家更新日志](release/1.6.0/PLAYER_CHANGELOG_ZH.md) · [版本历史](CHANGELOG_ZH.md)

## 下载与安装

| Minecraft | 加载器 | Java | Astral Dice 1.6.0 |
|---|---|---:|---|
| 1.21.1 | NeoForge | 21 | GitHub Releases 与 CurseForge |
| 1.20.1 | Forge 47.1.47 或更新版本 | 17 | GitHub Releases 与 CurseForge |
| 26.1.2 | NeoForge | 25 | GitHub Releases 与 CurseForge |
| 1.20.1 | Fabric Loader 0.19.5 或更新版本 | 17 | GitHub Releases 与 CurseForge |
| 1.21.1 | Fabric Loader 0.20.1 或更新版本 | 21 | GitHub Releases 与 CurseForge |

将同一 Minecraft 版本、同一加载器的 **StarEngine 1.2.1** 和 Astral Dice 一起放入 `mods`。本模组接受 1.2.1 及以上、低于 2.0.0 的 StarEngine，所需的 GeckoLib 组件由 StarEngine 提供。[Astral Dice 下载](https://www.curseforge.com/minecraft/mc-mods/astral-dice/files) · [StarEngine 下载](https://www.curseforge.com/minecraft/mc-mods/starengine/files) · [GitHub Releases](https://github.com/merlin-kitsune/astral_dice/releases)

- **Forge 1.20.1** 需要 Curios 5.x，以及 Mixin Booster 0.1.3 或更新版本，也可以用 Sinytra Connector 提供所需的 Mixin 运行时。
- **NeoForge** 1.21.1 需要 Curios 9 或更新版本，26.1.2 需要 Curios 15 或更新版本。
- **Fabric** 需要包含 Fabric Data Attachment API 的 Fabric API，以及对应构建支持的饰品栏模组。Minecraft 1.20.1 请使用 Fabric API 0.92.12 或更新的同版本构建。手动安装 Fabric 1.20.1 时，饰品栏可选 Trinkets 或 Accessories。CurseForge 会安装 Trinkets。Fabric 1.21.1 使用 Trinkets，并声明与 Accessories 不兼容。
- **联机**使用互通协议 1.6。从 1.5.x 升级时，客户端与服务端需一并更新。整合包启动前请移除 Magic Coins 和 SG-Economy。
- **可选联动**包括提供游戏内手册的帕秋莉，以及显示防御力和支持方块信息的 Jade。Bountiful 的支持随加载器而异。

## 构建

```bash
./gradlew build                      # 全部子项目
./gradlew :neoforge-1.21.1:build     # 1.21.1 NeoForge
./gradlew :forge-1.20.1:build        # 1.20.1 Forge
./gradlew :neoforge-26.1.2:build     # 26.1.2 NeoForge
./gradlew :fabric-1.20.1:build       # 1.20.1 Fabric
./gradlew :fabric-1.21.1:build       # Fabric 1.21.1
```

- 第三方模组（含前端模组）只从 **Curse Maven**（`curse.maven:`）或 **Modrinth Maven**（`maven.modrinth:`）获取。`build.gradle` 的 `exclusiveContent` 在依赖解析时强制这一点，`tools/check_mod_sources.py` 负责静态检查，细则见 `AGENTS.md`。模组 jar 不入库。
- 库从 mavenLocal 解析。做新版本时先发布：在 StarEngine 仓库里执行 `./gradlew :<platform>:publishToMavenLocal`。

## 许可

- **源代码**：Java 源码、Gradle 脚本、`tools/` 与 `scripts/` 下的工具、以及 `docs/` 下的文档，按 **GNU 通用公共许可证第 3 版（仅第 3 版，`GPL-3.0-only`）**发布，全文见 [LICENSE](LICENSE)。每个已发布 jar 的源码就是本仓库对应 tag 上的那棵树。
- **1.3.7 及以前的版本**：截至并包含 **1.3.7** 的全部发布（各线都算，含 `1.3.7-hotfix` 刷新版与 `1.3.7-alpha` / `1.3.7-beta` 预发布）**继续按 MIT 许可**，该授权不可撤回，MIT 原文见对应发布 tag（如 `1.3.7`）的 `LICENSE`；本工作树不再单独保留 MIT 文本。
- **游戏内资产**：本模组随包发布的全部贴图、方块/物品/实体模型、动画、粒子贴图、GUI 贴图、字体、音效与音乐，以及帕秋莉手册的正文与插图（即各加载器子项目 `src/main/resources/assets/astral_dice/` 下**除 `lang/` 以外**的内容，连同 `models/`、`images/`、`sound/` 三处素材），按 **CC BY-NC-SA 4.0**（[知识共享 署名—非商业性使用—相同方式共享 4.0 国际](https://creativecommons.org/licenses/by-nc-sa/4.0/deed.zh-hans)）授权：可自由分享与改编用于非商业用途，但必须署名 *Astral Dice* / MerlinKitsune，并以相同方式共享你的演绎作品。**上述 GPL 不适用于这些文件。**
- **数据与语言文件**：配方、战利品、标签、世界生成的 JSON 与 `lang/*.json` 随代码按 `GPL-3.0-only` 授权。
- **商业用途**：付费整合包、付费服务器、付费转载或转售资产需先取得作者授权；免费整合包、免费视频与直播无需授权，欢迎使用。
- **例外**：属于第三方的素材保留其原许可，见下文「第三方资源」。

## 第三方资源

- **铁-艾尔登法环像素粒子库**：179 张 shuimo0413 手工绘制的 32x32 粒子贴图（[仓库](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library)，MIT 许可）。各线都在 `assets/astral_dice/textures/particle/ier/` 下随包发布，并由生成的 `assets/astral_dice/particles/particle_library.json` 逐一列出。许可全文与归属声明见 [docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt](docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt)。
- 游戏内这些贴图以粒子类型 `astral_dice:particle_library` 暴露，选项为 `variant`、`scale`、`rgb`：
  - 1.21.1 与 26.1.2：`/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`
  - 1.20.1 用位置参数，三项都必填：`/particle astral_dice:particle_library 12 1.5 16755200`
- 增删贴图后用 `python tools/gen_particle_library.py` 重新生成接线；加 `--check` 只校验不写盘。新特效应使用这些贴图，不要临时另造或退回原版粒子。
