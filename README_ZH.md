# Astral Dice（星之骰戏）

[English](README.md) · **中文**

玩家可佩戴骰子、配置攻防战斗牌，用立牌切换角色，在星愿铁砧升级或激发潜能。通过卡牌商店、筹码商店和派对社区终端构建流派。独立队伍、全体事件和挑战进度支持多人游玩。

## 从哪里开始

1. 把骰子装入饰品栏，再装备立牌。用控制设置中的按键打开卡牌栏、发动立牌技能。
2. 启用 Patchouli 时，从《恋的规则书》学习基本操作，用《米米的设计稿》查阅配方、技能与规则。
3. 从战利品箱收集谜之闪存，在终端完成委托。详见[研究权限](docs/features/chip-research.md)、[商店](docs/chip-shop-logic-plan.md)与[队伍](docs/features/party-system.md)。

## 开发环境

2.0.0-pre.9 使用 StarEngine 2.0.0-pre.3，支持附属接入随从原生装备栏。附属开发者可查看[随从与派对社区终端 API](docs/features/companion-and-research-api.md)及可独立编译的 Java 示例。

先构建并核验 StarEngine，再由 Astral Dice 检出固定的库提交，校验三线版本并发布到本机 Maven 后构建主模组。仅正式版主线推送可自动打标签。pre 和 rc 默认仅本地提交，不推送、不投放整合包、不发布 GitHub Release、不上传 CurseForge。得到明确指令后，选取与版本一致的标签手动运行工作流。release_apply 与 cf_apply 分别控制 GitHub Release 与 CurseForge，均默认关闭。cf_only 只选择平台。

| 子项目 | 加载器 | Java |
| --- | --- | --- |
| [Forge 1.20.1](forge-1.20.1/gradle.properties) | 47.1.47 | 17 |
| [NeoForge 1.21.1](neoforge-1.21.1/gradle.properties) | 21.1.268 | 21 |
| [NeoForge 26.1.2](neoforge-26.1.2/gradle.properties) | 26.1.2.130 | 25 |

需要单独安装对应平台的 StarEngine 和 Curios API。Forge 1.20.1 还需要 Mixin Booster 或 Sinytra Connector，二者任选其一。三个子项目的 `gradle.properties` 定义开发版本和依赖，StarEngine 集成了对应的 GeckoLib 组件。FFAPI 兼容适用于两条 NeoForge 线。可选联动以各线提供的实现为准。

[更新临时总结](docs/2.0.0-draft.md) · [完整开发日志](CHANGELOG_ZH.md) · [工程结构](docs/multiloader-layout.md) · [发布前检查](KNOWN-ISSUES.md) · [已发布版本](https://github.com/merlin-kitsune/astral_dice/releases)

## 构建

```bash
./gradlew assemble
./gradlew :forge-1.20.1:pushToRootBuild
./gradlew :neoforge-1.21.1:pushToRootBuild
./gradlew :neoforge-26.1.2:pushToRootBuild
```

- 第三方模组（含前端模组）只从 **Curse Maven**（`curse.maven:`）或 **Modrinth Maven**（`maven.modrinth:`）获取。`build.gradle` 的 `exclusiveContent` 在依赖解析时强制这一点，`tools/check_mod_sources.py` 负责静态检查，细则见 `AGENTS.md`。模组 jar 不入库。
- 库从 mavenLocal 解析。做新版本时先发布：在 StarEngine 仓库里执行 `./gradlew :<platform>:publishToMavenLocal`。

先归集 StarEngine 和星骰到 `build/libs` 并安装配套本地 Maven 依赖，再在主线工作区用 `bash gradlew :packageAddons` 构建并归集三线 KubeJS 与双线 TLMDice。需要 Python 3.11+、同级的两个附属主仓及 TLMDice 本地女仆依赖缓存。两条 NeoForge 线的测试目录均需有 `scripts/test/resources/test-assets.json` 固定的 Rhino。整套打包使用此任务，普通 `build` 和单线任务仍独立构建。

`:packageAddons` 同时检查三条主线的 `build/libs` 归集包。按各平台的 `starengine_version` 清理旧版 StarEngine，只有当前包与旧包的 SHA-256 均匹配本地 Maven 时才清理。子项目输出和 Maven 缓存保持原样。

生产包进入 `build/libs`，三线的 `run/<平台>/mods` 均归集星骰 KubeJS 附属和 KubeJS。仅 Forge 1.20.1 与 NeoForge 1.21.1 额外归集 TLMDice 和车万女仆。NeoForge 26.1.2 用本线的星骰生产包核验。Forge 开发目录使用 Mojmap 包。`run/.astral-addons.json` 记录文件和 SHA-256，发现手工副本或已修改的包会停止。此任务不启动游戏、不投放整合包。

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
