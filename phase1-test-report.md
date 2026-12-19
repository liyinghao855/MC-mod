# MC-mod 阶段一 验收测试报告（Fabric / NeoForge 1.20.1）

- 测试时间：2026-12-19
- 测试对象：本地分支 `phase1/fabric-neoforge-1.20.1`（基线提交 `0a8ec6e`），交接包 `mc-mod-phase1.bundle` + 两个成品 jar
- 测试环境：Linux 云端容器，JDK 17（`/home/trae/jdk17`），Gradle Wrapper 8.6（离线缓存），Forge 47.1.106 / FML 47.2.2，Fabric Loader 0.15.11，Architectury 9.2.14
- 图形环境：Xvfb 虚拟显示 `:99` + llvmpipe 软件渲染（无 GPU，无 OpenAL 音频设备），键盘鼠标通过 xdotool 注入，服务端通过 RCON 取值取证
- 结论：**构建、启动、站台计数、右键铁砧、按键读秒、上升 25 格 均通过；「读秒后获得飞行」在两个加载器上都失败；「多人（专用服务器）场景按键读秒」在两个加载器上都失败。**

---

## 一、构建验证：通过

| 项 | 结果 | 证据 |
| --- | --- | --- |
| `./gradlew :fabric:build` | 通过 | `BUILD SUCCESSFUL in 1m 11s`，产出 `fabric/build/libs/template-mod-fabric-1.0.0-template-1.20.1.jar` |
| `./gradlew :neoforge:build` | 通过 | `BUILD SUCCESSFUL`，产出 `neoforge/build/libs/template-mod-neoforge-1.0.0-template-1.20.1.jar` |
| 与交接 jar 一致性 | 通过 | 解包逐文件 `diff -rq`，除 `META-INF/jars/architectury-inject-*.jar` 文件名（由本地路径计算）外无差异；md5 不同仅因此 |
| neoforge 模块源码完整性 | 通过 | `common/fabric/neoforge` 三个模块均有 `src`，未出现"缺模块/缺源码"，无需重做升级 |

说明：bundle 恢复正常，`git clone -b phase1/fabric-neoforge-1.20.1` 成功，基线提交 `0a8ec6e` 存在。

## 二、服务端启动：通过（两个加载器）

| 项 | Fabric | NeoForge |
| --- | --- | --- |
| 模组进入列表 | `- template_mod 1.0.0-template-1.20.1` | 模组列表可见 `站锻造台，给我飞起来 1.0.0-template-1.20.1` |
| 初始化日志 | `站锻造台，给我飞起来 (Fabric) 初始化中...` | `站锻造台，给我飞起来 (NeoForge) 初始化中...` |
| 启动完成 | `Done (3.248s)! For help, type "help"` | `Done (3.187s)! For help, type "help"` |
| 模组相关异常 | 0（`grep template_mod.*(ERROR|Exception)` 命中 0） | 0 |
| 环境性报错（非模组缺陷） | `Failed to request yggdrasil public key`（沙箱无法访问 Mojang 认证）；`No key layers in MapLike[{}]`（测试用超平坦预设） | `Failed to request yggdrasil public key`；客户端另有 `Failed to open OpenAL device`（无声卡）、`template_mod:item/mod_icon` 贴图缺失警告 |

注：`neoforge` 模块实际运行在 `net.neoforged:forge 47.1.106`（NeoForge 正式分叉始于 1.20.2），因此"NeoForge 1.20.1"在运行时表现为 Forge 47.x，这是版本事实，不是缺陷。

## 三、游戏内玩法验证

测试场地：超平坦世界，锻造台置于脚下（`setblock ~ ~-1 ~ minecraft:smithing_table`），玩家站在台面上。

### 3.1 Fabric 1.20.1

| # | 用例 | 结果 | 实测证据 |
| --- | --- | --- | --- |
| F1 | 站锻造台 5 秒只计数、不自动起飞 | **通过** | 站台 13 秒后 `/data get entity @s Pos` 仍为 `[1.5, 100.0, 3.5]`，无传送、无提示（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/sp1.png)） |
| F2 | 右键锻造台在头顶 5 格生成铁砧 | **通过** | 多人服：脚下方块 `(10,-61,10)` 为锻造台，右键后 `execute if block 10 -55 10 minecraft:anvil` → `Test passed`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/mp5.png)） |
| F3 | 按键触发 5 秒读秒 | **通过** | 按 `K` 后聊天区依次出现 `倒计时开始！`/`倒计时: 4秒`…`1秒`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/sp3.png)） |
| F4 | 读秒结束传送上升 25 格 | **通过** | 读秒后 `Pos` 由 `100.0` 变为 `[1.5, 125.0, 3.5]`，并输出 `你要起飞喽！`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/sp14.png)） |
| F5 | 读秒后获得飞行 | **失败** | `abilities` 显示 `mayfly:0b, flying:0b`；生存模式下上升后直接坠落并死亡，死亡原因为 `Developer fell from a high place`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/sp15.png)、[死亡截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/sp4.png)） |
| F6 | 退出重进后状态清理 | **通过** | 读秒到 `4秒` 时"保存并退出到标题"，重进世界后无残留读秒、无起飞，`Pos` 仍为 `100.0` |
| F7 | 死亡/重生后状态清理 | 基本通过（有限证据） | 读秒中途 `/kill @s`：死亡界面期间读秒冻结（单人本地暂停），未出现 `你要起飞喽`；重生后无残留触发。因单人存档打开死亡界面会暂停集成服务器，无法构造"读秒进行中的重生"，此项证据强度有限 |
| F8 | 多人（专用服务器）按键读秒 | **失败** | 客户端出现 `倒计时开始！` 后 8 秒内无 `4秒…1秒`、无 `你要起飞喽`，RCON 查询 `Pos` 保持 `[10.5,-60.0,10.5]` 不变（[按键时](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/mp7.png)、[8 秒后](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/mp8.png)） |

### 3.2 NeoForge（Forge 47.1.106）1.20.1

| # | 用例 | 结果 | 实测证据 |
| --- | --- | --- | --- |
| N1 | 站锻造台 5 秒只计数、不自动起飞 | **通过** | 站台 12 秒后 `Pos` 仍为 `[1.5, 100.0, 3.5]`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nf8.png)） |
| N2 | 右键锻造台在头顶 5 格生成铁砧 | **通过** | 多人服：`execute if block 9 -55 -4 minecraft:anvil` → `Test passed`，同列 `-60` 为 `Test failed`（精确落在头顶 5 格） |
| N3 | 按键触发 5 秒读秒 | **通过** | `K` → `倒计时开始！`/`倒计时: 4秒`…（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nf9.png)） |
| N4 | 读秒结束传送上升 25 格 | **通过** | `Pos` 由 `100.0` → `[1.5, 125.0, 3.5]`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nf11.png)） |
| N5 | 读秒后获得飞行 | **失败** | `abilities`: `mayfly:0b, flying:0b`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nf12.png)）；重进存档时见到死亡界面 `Player1 fell from a high place`，即上升后坠落致死 |
| N6 | 退出重进后状态清理 | **通过** | 读秒到 `3秒` 时退出到标题并重进，无残留读秒/起飞，`Pos` 为 `[1.5, 100.0, 3.5]`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nsp5.png)、[退出前截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nsp4.png)） |
| N7 | 多人（专用服务器）按键读秒 | **失败** | 仅出现 `倒计时开始！`，8 秒后无递减、无起飞，`Pos` 保持 `[9.5,-60.0,-3.5]`（[按键时](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nmp9.png)、[8 秒后](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nmp10.png)） |
| N8 | 模组列表可见 | 通过 | Forge Mods 界面显示 `站锻造台，给我飞起来 1.0.0-template-1.20.1`（[截图](computer:///workspace/MC-mod-jng64qjq/phase1-verify/evidence/nmp1.png)） |

两个加载器行为完全一致（同一份 `common` 逻辑），**未发现加载器之间的行为差异**。

## 四、失败项复现步骤

### 失败项 1：读秒结束只上升、不授予飞行（Fabric / NeoForge 均复现）

1. 启动 `:fabric:runClient`（或 `:neoforge:runClient`），创建/进入 1.20.1 生存世界并开启作弊。
2. 站到锻造台上：`/setblock ~ ~-1 ~ minecraft:smithing_table`（或直接站上去）。
3. 按绑定键（默认未绑定；测试中在 `options.txt` 绑定为 `K`）。
4. 观察聊天区：`倒计时开始！`→`4/3/2/1秒`→`你要起飞喽！`。
5. `/data get entity @s Pos`：Y 由 100 变为 125（上升 25 格，符合预期）。
6. `/data get entity @s abilities`：`mayfly:0b`、`flying:0b`。
7. 结果：玩家随即自由落体，落地因摔落伤害死亡，聊天区出现 `<玩家> fell from a high place`。

**期望**：读秒结束时同时授予飞行能力（`mayfly=true`，并进入飞行/悬停状态），否则"上升 25 格 + 获得飞行"的验收标准只完成一半，且对生存玩家等于一次 25 格跳楼。

**定位线索（供开发参考，测试未改代码）**：`common/.../SmithingTableFlight.java` 的 `launch()` 只做 `teleportTo` + 发消息，没有触碰 `Player#getAbilities().mayfly/flying`；`FLIGHT_MODE` 表只在 `clear()` 里 `remove`，从未 `put(uuid, true)`，因此"是否已获得飞行"这条状态恒为 false。

### 失败项 2：多人（专用服务器）按键读秒无效（Fabric / NeoForge 均复现）

1. 启动 `:fabric:runServer`（`:neoforge:runServer`），客户端直连 `localhost:25566`（/25567）。
2. 用控制台/Rcon 在玩家脚下放锻造台并使玩家站上去（`tp <玩家> x y z`）。
3. 客户端按绑定键 `K`。
4. 客户端只显示 `倒计时开始！`；随后 8~10 秒内没有任何 `倒计时: N秒`、没有 `你要起飞喽！`。
5. 服务端 `data get entity <玩家> Pos` 位置不变，说明服务器侧根本没有开始读秒。

**原因说明**：倒计时状态是 JVM 内静态表，按键逻辑只跑在客户端、也没有向服务端发网络包；单人模式因客户端与集成服务器同 JVM 才"看起来可用"，专用服务器下两边状态不共享。属多人场景缺失同步，需加自定义网络包（或改为服务端按"玩家站在锻造台 + 使用按键物品/`use` 事件"触发）。

## 五、遗留/未覆盖项与限制

1. 无真实 GPU（llvmpipe 软件渲染）：客户端可运行、可交互，但帧率低、客户端启动与进场耗时 1~4 分钟；结论均以服务端 RCON/聊天数据为准，不依赖画面帧率。
2. 无音频设备（`Failed to open OpenAL device`），声音相关表现未验证。
3. 无外网 Mojang 认证，全部离线模式（`online-mode=false`）；玩家名分别是 `Developer`（Fabric 脚本）/ `Player1`（dev 默认），与正版账号无关。
4. 单人存档的"读秒中重生"无法构造（打开死亡界面即暂停集成服务器），该项只做到"死亡期间读秒未继续、重生后无残留触发"。
5. 铁砧用例在多人服上做；单人模式仅目视确认铁砧出现在头顶（有重力下落，落地后被原生重力拉到台面，属原版行为，非缺陷）。
6. 未验证 Fabric 端模组在真实客户端（非 dev run）下的按键默认值体验；当前两个加载器的按键默认值均为 `GLFW_KEY_UNKNOWN`（不绑定），玩家必须先自行绑定按键才可能触发玩法，建议在说明或默认键位上改进。
7. 未修改任何业务源码；为测试仅在运行目录改动 `server.properties`（开 RCON）、`options.txt`（绑定 K、降低视距）、以及测试世界方块。

## 六、给开发的修复建议（优先级从高到低）

1. **P0**：`launch()` 中授予飞行（`abilities.mayfly = true`，`flying = true` 并 `onUpdateAbilities()`），同时把 `FLIGHT_MODE` 标记置为 true，让"获得飞行后右键不再生成铁砧"的分支真正可达；否则生存玩家读秒结束必摔死。
2. **P0**：按键读秒改为"客户端按键 → 网络包 → 服务端校验并开始读秒"，修复专用服务器场景；当前多人下按键只有一句客户端提示，服务端无任何反应。
3. **P1**：读秒状态在玩家死亡（`LivingDeathEvent`/`PlayerEvent.Clone` 之前）也应清理，避免死亡界面期间继续读秒（单人下有暂停掩盖，多人服为真问题）。
4. **P2**：默认不绑定按键，玩家不知道有这个功能；建议给默认键或至少在模组说明中提示。
5. **P2**：`template_mod:item/mod_icon` 贴图缺失（`Using missing texture`），检查资源路径与 `pack.mcmeta` 下的 item 模型。

## 七、证据与日志位置

- 截图：`phase1-verify/evidence/`（19 张，覆盖 Fabric/NeoForge 的站立计数、读秒、上升、abilities、多人按键、重进清理）
- 完整日志：`phase1-verify/logs/`
  - `build1.log`（两个模块的构建输出）
  - `fabric-server.log`、`fabric-client.log`、`fabric-client2.log`
  - `neoforge-server.log`（首轮因并发内存压力被 OOM 杀掉，退出码 137）、`neoforge-server2.log`、`neoforge-client.log`、`neoforge-client2.log`
- 恢复出的仓库：`phase1-verify/mc-mod`（分支 `phase1/fabric-neoforge-1.20.1`）
