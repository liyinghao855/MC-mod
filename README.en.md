# Stand on a Smithing Table, Make Me Fly

A Minecraft 1.20.1 multi-loader mod built on [Architectury](https://docs.architectury.dev/) (Fabric / NeoForge / Forge). The core gameplay revolves around the smithing table: press the bound key while standing on a smithing table, and after a countdown you launch into the air and gain flight, while right-clicking the table summons an anvil.

- Mod ID: `template_mod`
- Root package: `com.liyinghao558.template`
- License: MIT

## Gameplay

- **Key-triggered takeoff**: Bind "飞起来模式（必须在锻造台上面站5秒钟。)" (Flight mode (must stand on a smithing table for 5 seconds.)) to any key (unbound by default; configure it under "Options → Controls → Key Binds → 好玩的锻造台"). While standing on a smithing table, pressing the key starts a 5-second countdown with a chat message each second; when the countdown ends, the player is teleported 25 blocks upward and gains flight, along with the message "你要起飞喽！" (Here you go, taking off!).
- **Right-click to summon an anvil**: While standing on a smithing table, right-click it to spawn an anvil 5 blocks above your head.
- **Standing counter**: Standing on a smithing table accumulates standing time, but this only counts; it does **not** trigger takeoff automatically. Takeoff must be triggered by the key.

## Requirements

- **JDK 17 (required)**: The compile toolchain and the JavaExec processes for `runClient` / `runServer` are both pinned to 17. Using JDK 21 will crash the Architectury Transformer.
- **Gradle Wrapper 8.6**: Use the bundled `./gradlew`; no local Gradle installation is needed, and the wrapper version is downloaded automatically on first run.
- **Network**: The first build requires network access to pull Minecraft, mappings and loader dependencies from the Fabric, Forge, NeoForge and Architectury Maven repositories. Once dependencies are cached, incremental builds can use `--offline`.

## Module Structure

```
common/    Cross-platform shared gameplay layer: gameplay logic written purely against vanilla APIs, plus common constants; no loader code
fabric/    Fabric platform module: mod entrypoint, client key binding, Fabric event hooks, fabric.mod.json and resources
neoforge/  NeoForge platform module: mod entrypoint, client key binding and registration, event hooks, META-INF/mods.toml and resources
forge/     Forge platform module: baseline implementation, left unchanged
```

Via Architectury's `common("fabric", "forge")` configuration, `common` is delivered to every platform module, which only handles event hooks and key registration.

## Build and Run

First confirm your JDK version:

```bash
export JAVA_HOME=/path/to/jdk-17
java -version    # must be 17.x
```

Build:

```bash
./gradlew build            # build all modules (common / fabric / neoforge / forge)
./gradlew :fabric:build    # build Fabric only
./gradlew :neoforge:build  # build NeoForge only
```

Artifacts are placed under each module's `build/libs` and can be copied directly into the game's `mods/` directory:

- `fabric/build/libs/template-mod-fabric-1.0.0-template-1.20.1.jar`
- `neoforge/build/libs/template-mod-neoforge-1.0.0-template-1.20.1.jar`
- `forge/build/libs/template-mod-forge-1.0.0-template-1.20.1.jar`

Run in a development environment:

```bash
./gradlew :fabric:runClient
./gradlew :fabric:runServer
./gradlew :neoforge:runClient
./gradlew :neoforge:runServer
```

Run directories:

| Task | Run directory |
| --- | --- |
| `:fabric:runClient` / `:fabric:runServer` | `fabric/run` |
| `:neoforge:runClient` | `neoforge/run/client` |
| `:neoforge:runServer` | `neoforge/run/server` |

On first server startup, an `eula.txt` is generated in the run directory above; change `eula=false` to `eula=true` (accepting the Minecraft EULA) and start again. The player name is taken from `minecraft_username` in `gradle.properties` (default `Developer`); the NeoForge client run configuration additionally passes `--username Player1`.

## Versions

| Component | Version |
| --- | --- |
| Minecraft | 1.20.1 |
| JDK | 17 (required) |
| Gradle | 8.6 (Wrapper) |
| Fabric Loader | 0.15.11 |
| Fabric API | 0.92.2+1.20.1 |
| NeoForge | 1.20.1-47.1.106 |
| Forge | 1.20.1-47.3.0 |
| Architectury API | 9.2.14 |

Versions are maintained centrally in [gradle.properties](gradle.properties); NeoForge 1.20.1 is published as `net.neoforged:forge` and shares the same APIs and Loom Forge platform pipeline as Forge 47.

## Directory and Code Guide

```
common/src/main/java/com/liyinghao558/template/common/
├── SmithingTableFlight.java   Core gameplay: standing counter, 5-second countdown, launch and flight, anvil summoning
└── TemplateConstants.java     Common constants (MOD_ID / MOD_NAME)

fabric/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           Fabric mod entrypoint (ModInitializer)
├── client/ClientInit.java     Client entrypoint: register the key binding and trigger the countdown
└── event/FabricTableEventListener.java  Server tick, right-click, logout/respawn event hooks

neoforge/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           NeoForge mod entrypoint
├── client/ClientInit.java     Client initialization
├── client/NeoForgeClientEvents.java    Client tick: consume the key press and trigger the countdown
├── event/NeoForgeModEvents.java        Register the key binding
└── event/NeoForgeTableEventListener.java  Server tick, right-click, logout/respawn event hooks

forge/src/main/java/com/liyinghao558/template/
├── TemplateMod.java           Forge baseline entrypoint
├── client/ClientInit.java     Client initialization
├── event/ForgeModEvents.java  Register the key binding
└── event/ForgeTableEventListener.java  Forge baseline gameplay implementation (unchanged)
```

- Gameplay logic lives in `SmithingTableFlight`, which depends only on vanilla Minecraft APIs; player state is keyed by UUID and cleared on logout, respawn and server shutdown.
- Platform event hooks live in `FabricTableEventListener` and `NeoForgeTableEventListener`; key registration lives in `NeoForgeModEvents` (Fabric registers the key directly in `ClientInit`).
- Mod metadata and resources: `fabric/src/main/resources/fabric.mod.json`, `neoforge/src/main/resources/META-INF/mods.toml`, `forge/src/main/resources/META-INF/mods.toml`, plus each module's `template_mod.mixins.json` and `assets/template_mod` resources.
