# 星之骰戏 · Astral Dice

[English](README.md) · **中文**　|　[玩家更新日志](release/2.0.0-rc.2/PLAYER_CHANGELOG_ZH.md) · [MC 百科介绍稿](release/2.0.0-rc.1/MCMOD.md) · [实机图集](release/2.0.0-rc.1/GALLERY.md)

在 Minecraft 生存里，戴上骰子，配好卡牌。近战交锋时，你掷出的点数加到攻击上，对手的点数加到防御上。想让下一击更重，可以把费用留给攻击牌。也可以带上闪避反击，等对方先出手。

![樱花树下的星愿铁砧，周围陈列着骰子、立牌和卡牌](release/2.0.0-rc.1/screenshots/anvil.jpg)

*2.0.0-rc.1 · 三线本体共用同一套玩法。图中物品为布景陈列。*

## 第一局从两枚骰子开始

1. **做骰子。** 工作台中央放 1 个石英块，周围放 8 份红石粉。做两次，一枚装进饰品栏的骰子槽，另一枚留给看板娘立牌。
2. **试一次骰战。** 拿剑等合适的近战武器，等攻击蓄满后打中一只僵尸。看双方骰点，再找状态栏的「骰神赐福」。用空手或普通镐子主动攻击无法发起骰战。
3. **请米米帮忙。** 从钱包取出星币。用 8 枚星币围住黏土球做空白立牌，再按下表合成看板娘立牌。与骰子一起佩戴，多出 1 个筹码槽。
4. **配牌。** 按 **H** 打开卡牌栏。攻防两侧分别计算费用。效果牌留在物品栏，拿在手上使用。按 **J** 发动立牌主动技能，改过键就以控制设置为准。

| 看板娘立牌 | 左 | 中 | 右 |
| --- | --- | --- | --- |
| 上 | 白色染料 | 白色染料 | 白色染料 |
| 中 | 星币 | 空白立牌 | 星币 |
| 下 | 蓝色染料 | 骰子 | 蓝色染料 |

需要选目标时，默认左键确认，右键取消。允许对自己使用的技能可按 **Ctrl + 左键** 选中自己。

## 选一条成长路线

| 想试什么 | 可以从这里开始 |
| --- | --- |
| 换个角色 | 从 42 张立牌中选一张。用摩托车手撞飞敌人，或用魔女向友方赠牌。星愿铁砧可以把立牌升到 LV6，部分角色还能激发潜能。 |
| 配一套牌 | 13 种骰子、13 张战斗牌、22 张效果牌和 81 枚成品筹码。忍者每打出 3 张效果牌就复制最后一张，后续效果牌和筹码的伤害累计增加 1 点。 |
| 探索世界 | 从战利品箱找谜之闪存，插入派对社区终端。完成 5 条研究线的 16 项委托，解锁星光、治愈、标记、充能和高阶筹码。[材料与委托条件](docs/features/chip-research.md) |
| 和朋友组队 | 从物品栏邀请队友、查看名单。一起应对 14 种公共事件，给队友转账，或击败秘密侦探指定的调查目标，触发隐匿调查。[队伍与敌对规则](docs/features/party-system.md) |

![摩托车手立牌在樱花赛道发动技能](release/2.0.0-rc.1/screenshots/luka.jpg)

*摩托车手的骑行从起步开始计时。基础 10 秒，LV3 提高到 12 秒。发动时已装备的战斗牌每点费用再加 1 秒。画面使用展示用赛车服。*

「双派实战」要在**同一次骰神赐福**中发动立牌主动技能、使用效果牌并击败首领，顺序不限。先装好两个已解锁流派的筹码，第一次计入进度后保持这两个流派。「据点决胜」按整座结构计数，同一座末地城的塔、桥和末地船共用进度。

## 安装与联动

**2.0.0-rc.2 是候选版。** 先备份世界和玩家数据，客户端与服务端都安装同一平台的 **Astral Dice 2.0.0-rc.2**、[StarEngine 2.0.0-rc.1](https://github.com/merlin-kitsune/StarEngine) 和下列前置。移除旧版重复文件。

| Minecraft | Java | 加载器 | 其他必需模组 |
| --- | --- | --- | --- |
| [1.20.1](forge-1.20.1/gradle.properties) | 17 | Forge 47.1.47 至 47.x | Curios API ≥5.14.1 (<6)，另选 Mixin Booster ≥0.1.3 或 Sinytra Connector |
| [1.21.1](neoforge-1.21.1/gradle.properties) | 21 | NeoForge 21.1.x | Curios API ≥9.6.1 |
| [26.1.2](neoforge-26.1.2/gradle.properties) | 25 | NeoForge 26.1.2.x | Curios API ≥15.0.1 |

- 有对应版本时，可用 Patchouli 阅读入门用的《恋的规则书》和可搜索的《米米的设计稿》，用 JEI 查询配方。两条 NeoForge 线支持 Forgified Fabric API。
- Astral Dice KubeJS ≥1.0.0-pre.3 支持三线。女仆附属 TLMDice ≥1.0.0-pre.5 只支持 Forge 1.20.1 与 NeoForge 1.21.1。它们各自需要对应的基础模组。
- Magic Coins 和 SG-Economy 与本版不兼容，关闭钱包也无法共用。其他组合见[兼容提醒](KNOWN-ISSUES.md)。

## 开发与构建

准备 Java 17、21、25。按[工作流](.github/workflows/build.yml)固定的提交检出 StarEngine。三线分别解析本地 Maven 中匹配的平台库。

在 StarEngine 仓库中执行

```bash
./gradlew :forge-1.20.1:publishToMavenLocal :neoforge-1.21.1:publishToMavenLocal :neoforge-26.1.2:publishToMavenLocal
```

在星之骰戏仓库中执行

```bash
./gradlew :forge-1.20.1:pushToRootBuild :neoforge-1.21.1:pushToRootBuild :neoforge-26.1.2:pushToRootBuild
```

生产包在本仓 `build/libs/`。第三方模组依赖通过 Curse Maven 或 Modrinth Maven 获取，可用 `python tools/check_mod_sources.py` 核查来源。附属开发者可查阅[随从与研究接口](docs/features/companion-and-research-api.md)。`:packageAddons` 是独立的整套打包任务，会检查两个附属的源码依赖版本并更新测试目录。当前两仓仍锁定星骰 pre.12 和库 pre.6，不能用该任务重建这套 RC 的附属。

pre 与 rc 版本默认只构建和校验。发布时先准备 StarEngine，再更新本体。手动发布须从匹配的标签运行，`release_apply` 和 `cf_apply` 分别控制 GitHub Release 和 CurseForge，默认关闭。`cf_only` 仅筛选 CurseForge 平台。

[完整日志](CHANGELOG_ZH.md) · [工程结构](docs/multiloader-layout.md) · [测试规范](scripts/test/TESTING-SPEC.md) · [发布记录](https://github.com/merlin-kitsune/astral_dice/releases)

## 许可

- **源代码**：Java 源码、Gradle 脚本、`tools/` 与 `scripts/` 下的工具、以及 `docs/` 下的文档，按 **GNU 通用公共许可证第 3 版（仅第 3 版，`GPL-3.0-only`）**发布，全文见 [LICENSE](LICENSE)。每个已发布 jar 的源码就是本仓库对应 tag 上的那棵树。
- **1.3.7 及以前的版本**：截至并包含 **1.3.7** 的全部发布（各线都算，含 `1.3.7-hotfix` 刷新版与 `1.3.7-alpha` / `1.3.7-beta` 预发布）**继续按 MIT 许可**，该授权不可撤回，MIT 原文见对应发布 tag（如 `1.3.7`）的 `LICENSE`；本工作树不再单独保留 MIT 文本。
- **游戏内资产**：本模组随包发布的全部贴图、方块/物品/实体模型、动画、粒子贴图、GUI 贴图、字体、音效与音乐，以及帕秋莉手册的正文与插图（即三个子项目 `src/main/resources/assets/astral_dice/` 下**除 `lang/` 以外**的内容，连同 `models/`、`images/`、`sound/` 三处素材），按 **CC BY-NC-SA 4.0**（[知识共享 署名—非商业性使用—相同方式共享 4.0 国际](https://creativecommons.org/licenses/by-nc-sa/4.0/deed.zh-hans)）授权：可自由分享与改编用于非商业用途，但必须署名 *Astral Dice* / MerlinKitsune，并以相同方式共享你的演绎作品。**上述 GPL 不适用于这些文件。**
- **数据与语言文件**：配方、战利品、标签、世界生成的 JSON 与 `lang/*.json` 随代码按 `GPL-3.0-only` 授权。
- **商业用途**：付费整合包、付费服务器、付费转载或转售资产需先取得作者授权；免费整合包、免费视频与直播无需授权，欢迎使用。
- **例外**：属于第三方的素材保留其原许可，见下文「第三方资源」。

## 第三方资源

- **铁-艾尔登法环像素粒子库**：179 张 shuimo0413 手工绘制的 32x32 粒子贴图（[仓库](https://github.com/shuimo0413/Iron-Elden-Ring-Particle-library)，MIT 许可）。各线都在 `assets/astral_dice/textures/particle/ier/` 下随包发布，并由生成的 `assets/astral_dice/particles/particle_library.json` 逐一列出。许可全文与归属声明见 [docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt](docs/third-party/Iron-Elden-Ring-Particle-library-LICENSE.txt)。
- 游戏内这些贴图以粒子类型 `astral_dice:particle_library` 暴露，选项为 `variant`、`scale`、`rgb`：
  - 1.21.1 与 26.1.2：`/particle astral_dice:particle_library{variant:12,scale:1.5,rgb:16755200}`
  - 1.20.1 用位置参数，三项都必填：`/particle astral_dice:particle_library 12 1.5 16755200`
- 增删贴图后用 `python tools/gen_particle_library.py` 重新生成接线；加 `--check` 只校验不写盘。新特效应使用这些贴图，不要临时另造或退回原版粒子。
