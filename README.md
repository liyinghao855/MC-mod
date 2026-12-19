# 站锻造台，给我飞起来

基于 [Architectury](https://docs.architectury.dev/) 的 Minecraft 1.20.1 多加载器模组（Fabric / NeoForge / Forge），核心玩法围绕锻造台展开：站在锻造台上按键读秒，读秒结束后冲天而起并获得飞行能力，还能用右键召唤铁砧。

- Mod ID：`template_mod`
- 主包名：`com.liyinghao558.template`
- 许可证：MIT

## 玩法说明

- **按键起飞**：把「飞起来模式（必须在锻造台上面站5秒钟。)」绑定到任意按键（默认未绑定，在「选项 → 控制 → 按键绑定 → 好玩的锻造台」中设置）。站在锻造台上按下按键后开始 5 秒读秒，聊天栏逐秒提示；读秒结束后角色被传送上升 25 格并获得飞行能力，同时提示「你要起飞喽！」。
- **右键召唤铁砧**：站在锻造台上右键锻造台，会在头顶 5 格处生成一个铁砧。
- **站立计数**：站在锻造台上会累计站立时间，但仅做计数，**不会**自动起飞；起飞必须由按键触发。

## 环境要求

- **JDK 17（必须）**：编译 toolchain 与 `runClient` / `runServer` 的 JavaExec 均锁定 17，使用 JDK 21 会触发 Architectury Transformer 崩溃。
- **Gradle Wrapper 8.6**：使用仓库自带的 `./gradlew`，无需本机安装 Gradle，首次执行会自动下载对应版本。
- **网络**：首次构建需要联网，从 Fabric、Forge、NeoForge、Architectury 等 Maven 仓库拉取 Minecraft、映射与加载器依赖；依赖就绪后可使用 `--offline` 增量构建。

## 模块结构

```
common/    跨平台共用玩法层：纯原版 API 的玩法逻辑与公共常量，不含加载器代码
fabric/    Fabric 平台模块：模组入口、客户端按键、Fabric 事件接入、fabric.mod.json 与资源
neoforge/  NeoForge 平台模块：模组入口、客户端按键与按键注册、事件接入、META-INF/mods.toml 与资源
forge/     Forge 平台模块：保持基线实现未改动
```

`common` 通过 Architectury 的 `common("fabric", "forge")` 配置同时下发给各平台模块，平台模块只负责事件接入与按键注册。

## 构建与运行

先确认 JDK 版本：

```bash
export JAVA_HOME=/path/to/jdk-17
java -version    # 需为 17.x
```

构建：

```bash
./gradlew build            # 构建全部模块（common / fabric / neoforge / forge）
./gradlew :fabric:build    # 仅构建 Fabric
./gradlew :neoforge:build  # 仅构建 NeoForge
```

产物位于各模块的 `build/libs` 下，可直接放入游戏 `mods/` 目录：

- `fabric/build/libs/template-mod-fabric-1.0.0-template-1.20.1.jar`
- `neoforge/build/libs/template-mod-neoforge-1.0.0-template-1.20.1.jar`
- `forge/build/libs/template-mod-forge-1.0.0-template-1.20.1.jar`

开发环境启动：

```bash
./gradlew :fabric:runClient
./gradlew :fabric:runServer
./gradlew :neoforge:runClient
./gradlew :neoforge:runServer
```

运行目录：

| 任务 | 运行目录 |
| --- | --- |
| `:fabric:runClient` / `:fabric:runServer` | `fabric/run` |
| `:neoforge:runClient` | `neoforge/run/client` |
| `:neoforge:runServer` | `neoforge/run/server` |

首次启动服务端会在上述运行目录生成 `eula.txt`，需将其中的 `eula=false` 改为 `eula=true`（表示同意 Minecraft EULA）后再次启动。玩家名默认取自 `gradle.properties` 的 `minecraft_username`（默认 `Developer`）；NeoForge 客户端的运行配置额外指定了 `--username Player1`。

## 版本依赖

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| JDK | 17（必须） |
| Gradle | 8.6（Wrapper） |
| Fabric Loader | 0.15.11 |
| Fabric API | 0.92.2+1.20.1 |
| NeoForge | 1.20.1-47.1.106 |
| Forge | 1.20.1-47.3.0 |
| Architectury API | 9.2.14 |

版本统一在 [gradle.properties](gradle.properties) 中维护；NeoForge 1.20.1 通过 `net.neoforged:forge` 发布，与 Forge 47 共用同一套 API 与 Loom Forge 平台管线。

## 目录与代码导读

```
common/src/main/java/com/liyinghao558/template/common/
├── SmithingTableFlight.java   玩法核心：站立计数、5 秒读秒、上升与飞行、召唤铁砧
└── TemplateConstants.java     公共常量（MOD_ID / MOD_NAME）

fabric/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           Fabric 模组入口（ModInitializer）
├── client/ClientInit.java     客户端入口：注册按键并触发读秒
└── event/FabricTableEventListener.java  服务端 tick、右键、退出/重生事件接入

neoforge/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           NeoForge 模组入口
├── client/ClientInit.java     客户端初始化
├── client/NeoForgeClientEvents.java    客户端 tick：消费按键并触发读秒
├── event/NeoForgeModEvents.java        注册按键绑定
└── event/NeoForgeTableEventListener.java  服务端 tick、右键、退出/重生事件接入

forge/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           Forge 基线入口
├── client/ClientInit.java     客户端初始化
├── event/ForgeModEvents.java  注册按键绑定
└── event/ForgeTableEventListener.java  Forge 基线玩法实现（未改动）
```

- 玩法逻辑集中在 `SmithingTableFlight`，只依赖原版 Minecraft API，玩家状态以 UUID 为键保存，并在退出、重生与服务端关闭时清理。
- 各平台的事件接入分别位于 `FabricTableEventListener` 与 `NeoForgeTableEventListener`；按键注册位于 `NeoForgeModEvents`（Fabric 则在 `ClientInit` 中直接注册）。
- 模组元数据与资源：`fabric/src/main/resources/fabric.mod.json`、`neoforge/src/main/resources/META-INF/mods.toml`、`forge/src/main/resources/META-INF/mods.toml`，以及各自的 `template_mod.mixins.json` 与 `assets/template_mod` 资源。
