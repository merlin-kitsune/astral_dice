# Multiloader 单仓结构 / Multiloader Repository Layout

开发线 `multi-dev-next` 在同一个工作树维护三个子项目。发布线 `multi-main` 使用独立工作树，两个工作树各自归集产物。平台由 Gradle 子项目决定。

## 结构总览

```
astral_dice_multiloader-next/
├── settings.gradle / build.gradle / gradle.properties
├── gradle/wrapper + gradlew(.bat)
├── common/src/main/java/          # 共享业务源码
├── forge-1.20.1/                  # Java 17
├── neoforge-1.21.1/               # Java 21
├── neoforge-26.1.2/               # Java 25
├── scripts/ / tools/ / docs/
├── build/libs/                    # 本开发线的生产包及配套 StarEngine
└── run/<子项目名>/                 # 各平台独立测试实例
```

> `settings.gradle` 只包含上列三个加载器子项目。

## 源码与依赖

三个子项目各自编译 `common/src/main/java` 和本平台的源码。数据组件、加载器事件、Curios 与渲染差异由平台实现处理。FFAPI 兼容属于 NeoForge 1.21.1 和 26.1.2，需保留两线的战利品注入与重载验证。

前置库由 `starengine_next` 的 `next` 分支提供。`starengine_version`、库侧 `lib_version` 与 CI 固定的库提交需匹配。开发构建从本地 Maven 解析依赖，游戏中安装同平台的独立 StarEngine JAR。

## 本地检查与归集

在各自的工作树根目录执行命令。

| 工作树 | 命令 | 作用 |
|---|---|---|
| StarEngine | `./gradlew build publishToMavenLocal` | 构建三线前置库，供消费方本地解析。 |
| Astral Dice | `./gradlew projects` | 查看包含的子项目。 |
| Astral Dice | `./gradlew :forge-1.20.1:check :neoforge-1.21.1:check :neoforge-26.1.2:check` | 执行三线 Gradle 检查。 |
| Astral Dice | `./gradlew :forge-1.20.1:pushToRootBuild :neoforge-1.21.1:pushToRootBuild :neoforge-26.1.2:pushToRootBuild` | 仅归集本工作树的生产 JAR。 |

- 游戏版本、加载器和模组版本取自各子项目的 `gradle.properties`。三线分别使用 `+forge_1.20.1`、`+neoforge_1.21.1`、`+neoforge_26.1.2` 后缀。
- `run/<子项目名>/` 分别存放各线的测试模组、配置和存档。实际启动、部署和远程发布按根 [AGENTS.md](../AGENTS.md) 执行。
- 脚本与文档随仓库维护。中英文更新日志按版本和条目一一对应。
