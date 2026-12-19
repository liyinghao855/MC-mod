# 站锻造台，给我飞起来（MC 1.20.1 / Fabric + NeoForge）

基于 [Architectury](https://docs.architectury.dev/) 的 Minecraft 1.20.1 多加载器模组工程。

本阶段（第一阶段）范围：**Minecraft 1.20.1 下支持 Fabric 与 NeoForge，并保持「锻造台起飞」玩法与 Forge 基线版本一致**。
Forge 加载器模块保持原样，1.21.x 及以上的升级留到后续阶段。

## 版本矩阵

| 组件 | 版本 |
| --- | --- |
| Minecraft | 1.20.1 |
| JDK | 17（必须，JDK 21 会触发 Architectury Transformer 崩溃） |
| Gradle | 8.6（Wrapper） |
| architectury-plugin | 3.4.164 |
| Architectury Loom | 1.6.402 |
| Fabric Loader / Fabric API | 0.15.11 / 0.92.2+1.20.1 |
| NeoForge | 1.20.1-47.1.106（以 `net.neoforged:forge` 发布，复用 Forge 平台管线） |
| Forge（基线，未改动） | 1.20.1-47.3.0 |

版本统一在 `gradle.properties` 中维护。

## 目录结构

```
common/     跨平台公共层：玩法逻辑（com.liyinghao558.template.common.SmithingTableFlight）
fabric/     Fabric 入口、按键绑定、Fabric 事件接入、fabric.mod.json 与资源
neoforge/   NeoForge 入口、按键绑定、NeoForge 事件接入、META-INF/mods.toml 与资源
forge/      Forge 基线实现（本阶段未改动）
```

## 玩法（与 Forge 基线一致）

- 站在锻造台上时累计站立时间；
- 绑定「飞起来模式」按键后站在锻造台上 → 5 秒读秒，读秒结束上升 25 格并提示「你要起飞喽！」；
- 站在锻造台上右键锻造台 → 头顶 5 格生成铁砧（飞行模式下不生成）；
- 玩家退出 / 重生时清理状态（状态以 UUID 为键，修复旧实现按 Player 保存导致的泄漏）。

## 构建

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew build            # 构建全部模块
./gradlew :fabric:build    # 仅 Fabric
./gradlew :neoforge:build  # 仅 NeoForge
```

产物位置：

- `fabric/build/libs/template-mod-fabric-1.0.0-template-1.20.1.jar`
- `neoforge/build/libs/template-mod-neoforge-1.0.0-template-1.20.1.jar`

## 运行（开发环境）

```bash
./gradlew :fabric:runClient
./gradlew :fabric:runServer
./gradlew :neoforge:runClient
./gradlew :neoforge:runServer
```

运行目录分别为 `fabric/run`、`neoforge/run`，玩家名默认取 `gradle.properties` 的 `minecraft_username`。
