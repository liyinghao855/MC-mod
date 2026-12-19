# MC-mod 阶段一 复验报告（第二轮：飞行授予 + 多人服务端读秒）

- 复验时间：2026-12-19
- 复验对象：`phase1/fabric-neoforge-1.20.1`，HEAD `6e6f0b7`（交接包已覆盖更新）
- 环境：与第一轮相同 —— JDK 17、Gradle Wrapper 8.6、Forge/FML 47.1.106 + Fabric Loader 0.15.11、Architectury 9.2.14、Xvfb `:99` + llvmpipe 软渲染、RCON/xdotool 取证
- 复验方式：与上一轮一致。服务端用专用服务器（`runServer`）+ RCON 读取 `Pos`/`abilities`/方块判定；客户端用 `runClient` 真机渲染，键盘鼠标注入；单人模式用集成服务器
- **总结论：上一轮两个失败项均已修复，两个加载器的单人 + 多人路径全部通过；回归项全部通过；未发现新增缺陷。**

---

## 一、构建（与交接 jar 一致）

| 项 | 结果 | 证据 |
| --- | --- | --- |
| `./gradlew :fabric:build :neoforge:build`（JDK 17，`--offline`） | **通过** | `BUILD SUCCESSFUL` |
| 产物与交接 jar 一致性 | **通过** | 解包 `diff -rq` 逐文件比较，仅 `META-INF/jars/architectury-inject-*.jar` 文件名不同（由本地路径计算）；fabric jar 530 072 B vs 交接 530 071 B，差异仅 manifest 时间戳 |
| 依赖内嵌 | 正常 | `META-INF/jars/architectury-fabric-9.2.14.jar`（605 016 B）随包内嵌 |

## 二、服务端启动（两个加载器）

| 项 | Fabric | NeoForge |
| --- | --- | --- |
| 初始化日志 | `站锻造台，给我飞起来 (Fabric) 初始化中...` | `站锻造台，给我飞起来 (NeoForge) 初始化中...` |
| 启动完成 | `Done (2.464s)!` | `Done (2.598s)!` |
| 模组相关 ERROR/Exception | 0 | 0 |
| 环境性报错（非模组缺陷） | `Failed to request yggdrasil public key`（沙箱无外网认证）、`No key layers in MapLike[{}]`（测试用超平坦预设） | 同上 |

## 三、修复项 1：读秒结束后真正获得飞行

| 场景 | 结果 | 实测数据 |
| --- | --- | --- |
| Fabric 单人（集成服务器，生存） | **通过** | 读秒后 `Pos`: `-60 → -35`（+25）；`abilities`: `mayfly:1b, flying:1b`；等待 8 秒后仍为 `-35.0`（悬停不掉落）；按住空格 Y 由 `-35` 升至 `-24.13`（可主动飞行）；无摔落死亡 |
| Fabric 多人（专用服务器，生存） | **通过** | `Pos`: `-60 → -35`；`abilities`: `mayfly:1b, flying:1b`；8 秒后仍 `-35`；按住空格升至 `-26.0`；无死亡 |
| NeoForge 单人（集成服务器，生存） | **通过** | `Pos`: `-60 → -35`；`abilities`: `mayfly:1b, flying:1b`；8 秒后仍 `-35.0`；无死亡 |
| NeoForge 多人（专用服务器，生存） | **通过** | `Pos`: `-60 → -35`；`abilities`: `mayfly:1b, flying:1b`；8 秒后仍 `-35`；按住空格升至 `-25.26`；无死亡 |
| 附加：飞行态下右键不再生成铁砧 | 通过（与设计一致） | 已获飞行时对新锻造台右键，`execute if block 13 -55 -4 minecraft:anvil` → `Test failed`，同时 `mayfly:1b, flying:1b` |

对比上一轮：同样的操作在旧版本表现为 `mayfly:0b, flying:0b` + `fell from a high place` 死亡，现已在两个加载器、单人/多人四种组合上全部消失。

## 四、修复项 2：多人专用服务器由服务端读秒

| 场景 | 结果 | 实测数据 |
| --- | --- | --- |
| Fabric 专用服务器 | **通过** | 客户端出现 `倒计时开始！` → `倒计时: 4/3/2/1秒` → `你要起飞喽！`；服务端 RCON `Pos` 于读秒后由 `-60` 变为 `-35`，`abilities` 出现 `mayfly:1b`（说明服务端真实执行了读秒与传送，而非只有客户端提示） |
| NeoForge 专用服务器 | **通过** | 同上：`4/3/2/1秒` 递减 → 服务端 `Pos` `-60 → -35`，`mayfly:1b, flying:1b` |
| 读秒期间切菜单是否继续 | 通过 | 在多人服读秒中打开暂停菜单，聊天区仍继续 `4→3→2→1秒`（服务器未被客户端暂停），与"服务端读秒"一致 |
| 断线重连后再触发 | 通过 | NeoForge：重连后再次按 K，`Pos` `-60 → -35`、`mayfly:1b`，功能可重复使用 |

对比上一轮：旧版本在专用服务器只有一句客户端 `倒计时开始！`，8 秒内无递减、`Pos` 完全不动；现已修复。

## 五、回归项

| 回归项 | Fabric | NeoForge |
| --- | --- | --- |
| 站锻造台 5 秒只计数、不自动起飞 | **通过**：脚下确认为 `smithing_table`（`execute if block ~ ~-1 ~` → `Test passed`），站立 9~10 秒后 `Pos` 保持 `-60.0` 不变 | **通过**：站立 9 秒后 `Pos` 保持 `-60.0` |
| 右键锻造台在头顶 5 格生成铁砧 | **通过**：单人 `(17,-55,5)`、多人 `(-1,-55,2)` 均 `Test passed`（脚下方块为锻造台，铁砧出现在 `y+5`） | **通过**：多人 `(9,-55,-4)` `Test passed`，同列 `-60` 为 `Test failed`（位置精确） |
| 退出重进后状态清理 | **通过**：单人读秒到 `4秒` 时退出并重进 → `mayfly:0b`、`Pos` 仍 `-60.0`、无残留读秒/起飞；多人断开重连 → `mayfly:0b`、`Pos` 仍 `-60` | **通过**：读秒到 `4秒` 时断开并重连 → `Pos` `-60.0`、`mayfly:0b`，无 `+25` 传送；另测断线重连后 `mayfly` 由 `1b` 归 `0b` |
| 重生后状态清理 | **通过**：飞行中 `/kill @s` → 重生后 `abilities` 为 `mayfly:0b, flying:0b` | **通过**：RCON `kill` → 客户端点 Respawn → `mayfly:0b, flying:0b`，坐标回到出生点 |
| 铁砧后再飞行的顺序兼容 | 通过：先右键出铁砧再按键读秒，二者互不干扰 | 通过 |

## 六、复现步骤（供回归复用）

**A. 单人飞行授予（生存）**
1. 进入 1.20.1 生存世界并开启作弊（或从专用服务器世界复制存档）。
2. `/setblock <x> <y-1> <z> minecraft:smithing_table` 让自己站在锻造台上；用 `execute if block ~ ~-1 ~ minecraft:smithing_table` 确认站位。
3. 按绑定键（本轮仍通过 `options.txt` 绑定 `K`）。
4. 观察聊天区 `倒计时开始！` → `4/3/2/1秒` → `你要起飞喽！`。
5. `/data get entity @s Pos`：Y 增加 25；`/data get entity @s abilities`：`mayfly:1b, flying:1b`。
6. 静置 8 秒再取 `Pos`：Y 不变（悬停）；按住空格：Y 上升（可控飞行）。

**B. 多人服务端读秒**
1. 启动 `:fabric:runServer` / `:neoforge:runServer`（测试配置：`online-mode=false`、`enable-rcon=true`、`gamemode=survival`、`allow-flight=true`）。
2. 客户端直连 `localhost:25566` / `localhost:25567`。
3. RCON：`setblock` 锻造台于玩家脚下、`tp` 玩家上台、`setblock` 在空中 `+5` 处放一块石头（防止铁砧原版重力下落影响定位）。
4. 客户端按 `K`；RCON 前后各取 `data get entity <玩家> Pos` 与 `abilities`。

**C. 状态清理**
- 单人：读秒到 `4秒` 时"保存并退出到标题"，重进世界看 `Pos`/`abilities`；或飞行中 `/kill @s` 后点 Respawn。
- 多人：读秒到 `4秒` 时 `Disconnect`，重连后看 `Pos`/`abilities`。

## 七、限制与遗留（如实说明）

1. 图形仍为 llvmpipe 软渲染、无 OpenAL 设备、无外网 Mojang 认证：客户端可交互但帧率低、进场 1~4 分钟；`Failed to open OpenAL device` 属环境问题。
2. 本轮所有玩法结论都以服务端 RCON/实体 NBT 数据 + 客户端聊天文字为准，不依赖画面帧率。
3. **未修复的小问题（与上一轮相同）**：启动时仍报 `Using missing texture, unable to load template_mod:item/mod_icon`（`java.io.IOException: Could not load image: Image not of any type, or corrupt`）。仅影响物品图标显示，不影响玩法，建议后续修复资源。
4. 默认键位仍为 `GLFW_KEY_UNKNOWN`（不绑定），玩家必须先自行绑定按键；属可用性建议，非本次需求。
5. `allow-flight=true` 是测试配置（避免上升过程被服务端判作弊踢出）；若产品默认 `allow-flight=false`，25 格上升仍需评估是否会被踢，本轮未覆盖该项。
6. 单人"读秒进行中的重生"依旧无法构造（单人打开死亡界面会暂停集成服务器），重生清理改用"多人服 RCON kill + 客户端 Respawn"验证（更严格）。
7. 未修改业务源码；仅在运行目录改动 `server.properties`、`options.txt` 与测试世界方块。共享盘交接包只读未改动。

## 八、证据位置

- 截图（19 张）：`phase1-verify/evidence-r2/`
  - Fabric 单人：站立计数、铁砧、读秒、`Pos`/`abilities`、悬停、空格上升、重生清理、重进清理
  - Fabric 多人：铁砧、读秒递减、升空
  - NeoForge 单人：读秒、`abilities`、8 秒后 `-35`
  - NeoForge 多人：死亡界面（重生测试）、铁砧、读秒、升空
- 日志：`phase1-verify/logs-r2/`（`r2b.log` 构建、`r2-fabric-server.log`、`r2-fabric-client.log`、`r2-neoforge-server.log`、`r2-neoforge-client.log`）
- 恢复的仓库：`phase1-verify/mc-mod-r2`（分支 `phase1/fabric-neoforge-1.20.1`，HEAD `6e6f0b7`）
