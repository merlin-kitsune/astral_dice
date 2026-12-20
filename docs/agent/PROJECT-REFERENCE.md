# 工程参考（PROJECT-REFERENCE）

本页供各宿主定位代码和构建入口。工作约定见仓库根目录 [AGENTS.md](../../AGENTS.md) 及其指定的宿主文件。版本、HEAD 和工作树状态均以本地实读为准。

## 1. 仓库与分支

| 工作树 | 用途 | 分支 |
|---|---|---|
| `D:/MCProject/astral_dice_multiloader-next` | Astral Dice 开发 | `multi-dev-next` |
| `D:/MCProject/starengine_next` | StarEngine 开发 | `next` |
| `D:/MCProject/astral_dice_multiloader` | Astral Dice 发布 | `multi-main` |
| `D:/MCProject/starengine` | StarEngine 发布 | `main` |

开发和发布工作树独立维护。自测与队伍 API 检查按分支选库，非标准路径可设置 `STARENGINE_LIB_ROOT`，自测也接受 `--lib-repo-path`。开发产物只归集到本工作树。各宿主写入前按根目录约定检查 `D:/MCProject/.agent-locks/`，并核实各自仓库的状态。

## 2. 各线基线

| Gradle 子项目 | 加载器版本字段 | Java 工具链 | 构建插件 |
|---|---|---|---|
| `forge-1.20.1` | `forge_version` | 17 | `net.neoforged.moddev.legacyforge` |
| `neoforge-1.21.1` | `neo_version` | 21 | `net.neoforged.moddev` |
| `neoforge-26.1.2` | `neo_version` | 25 | `net.neoforged.moddev` |

三线 `mod_version` 共用基础版本，分别带 `+forge_1.20.1`、`+neoforge_1.21.1` 或 `+neoforge_26.1.2`。StarEngine 单独计数。核对各子项目的 `starengine_version`、依赖区间及 CI 固定的库提交。FFAPI 兼容由两条 NeoForge 线维护。

## 3. 目录职责

| 路径 | 内容 |
|---|---|
| `settings.gradle`、`build.gradle` | 项目范围、公共任务与构建配置 |
| `common/src/main/java` | 三线共享源码，使用 Java 17 兼容语法 |
| `<子项目>/src/main/java/com/merlinkitsune/astral_dice/` | 各平台实现、事件、物品、战斗、商店和渲染 |
| `<子项目>/src/main/resources/assets/astral_dice/lang/` | 简中、英文和日文语言文件 |
| `<子项目>/src/generated/resources/` | 生成的资源，配方目录在 Forge 为 `recipes/`，在 NeoForge 为 `recipe/` |
| `scripts/test/` | 测试预检、各平台启动脚本与用例 |
| `scripts/verify/`、`tools/` | 内容、规则与构建校验 |
| `docs/` | 适配、功能规格、历史记录和工作约定 |
| `run/<子项目>/` | 各线独立测试实例 |
| `models/`、`images/`、`sound/` | 用户维护的素材，按授权范围处理 |

### 立牌与筹码展示顺序

三线 `ModCreativeTabs` 共用 [CreativeItemOrder](../../common/src/main/java/com/merlinkitsune/astral_dice/init/CreativeItemOrder.java)。立牌按 [Astral Party Wiki 的 Characters 视觉列表](https://astralparty.miraheze.org/wiki/Characters) 排列，金鲤接在常规角色末尾。联动角色排在常规角色之后，最后依次为大肥鱼、小克、龙娘、哈基米。

筹码按星光、治愈、标记、充能、无流派、高阶分组，各组按稀有、史诗、传奇排列。同品质保留既有相对顺序。高阶单独展示，仍属无流派。空白立牌与空白筹码留在材料区。JEI 的筹码商店页仅对当前可售列表的副本排序，数据包追加的物品保留原相对顺序。展示顺序不参与商店抽选。

新增物品时同步更新共享清单与资料表。运行 `python -B tools/verify_creative_tab_chip_order.py` 核对三线顺序、标签与品质，再用 `python -B scripts/verify/verify_chip_acquisition.py` 核对获取途径。

## 4. 常用命令（Git Bash）

在 Astral Dice 开发仓根目录执行。先核对目标分支和依赖，再选择需要的检查或归集任务。

```bash
git branch --show-current
git rev-parse HEAD
git status --short -uall
git -C ../starengine_next status --short --branch
grep -E '^(mod_version|starengine_version|forge_version|neo_version)=' \
  forge-1.20.1/gradle.properties neoforge-{1.21.1,26.1.2}/gradle.properties

./gradlew --no-configuration-cache --console=plain \
  :forge-1.20.1:check :neoforge-1.21.1:check :neoforge-26.1.2:check
./gradlew --no-configuration-cache --console=plain \
  :forge-1.20.1:pushToRootBuild :neoforge-1.21.1:pushToRootBuild :neoforge-26.1.2:pushToRootBuild
```

依赖缺失时，先核对 StarEngine 开发仓对应版本并运行其 `publishToMavenLocal` 任务。需要本地生产包时，使用上面的归集任务，避免触发投放任务。

## 5. 校验入口

- [.github/workflows/build.yml](../../.github/workflows/build.yml) 列出 CI 实际运行的三线语言同步、双语更新日志、筹码获取、事件与近战检查。
- `python -B docs/agent/verify-split.py --strict` 检查规则文件结构和引用，`python -B tools/gen_agents_toc.py --check` 检查章节索引。
- `scripts/test/mt_preflight.py` 只将 `multi-main` 识别为发布分支。开发仓的分支提示应结合测试目标判断。

## 6. 本地产物

`build/libs/` 按平台归集 Astral Dice 与独立前置 StarEngine。核对文件名、加载器、游戏版本、依赖区间和 SHA-256。Forge 开发环境所需的 named jar 与生产包分开存放。实机、整合包投放和远程发布均遵循根目录的授权约定。

## 6.1 Linux 宿主

使用仓库相对路径，按 [Linux 测试台说明](../../scripts/test/linux/README.md) 核对运行目录、Java 工具链和 AutoJS。Windows 入口见 [Windows 测试台说明](../../scripts/test/win/README.md)。

## 7. 交接文件

- [开发线更新素材](../2.0.0-draft.md) 汇总相对 1.6.4 的实际变化。
- [项目布局](../multiloader-layout.md) 说明三线的源码与资源边界。
- [待核查项](../../KNOWN-ISSUES.md) 记录当前未决问题。实机按 [测试规范](../../scripts/test/TESTING-SPEC.md) 取证。
- [规则章节索引](AGENTS-TOC.md) 可按任务查阅领域规范。
