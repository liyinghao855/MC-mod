package com.liyinghao558.template.common;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * 「站锻造台，给我飞起来」的玩法逻辑，行为与 Forge 1.20.1 基线版本一致。
 *
 * <p>只依赖原版 Minecraft API，不引用任何加载器类，由各平台模块负责事件接入与按键注册：
 * <ul>
 *     <li>站在锻造台上时累计站立时间（1.20.1 基线版本仅累计，不自动起飞）；</li>
 *     <li>按下绑定按键后站在锻造台上 → 开始 5 秒读秒，读秒结束上升 25 格；</li>
 *     <li>站在锻造台上右键锻造台 → 头顶 5 格生成铁砧（飞行模式下不生成）。</li>
 * </ul>
 *
 * <p>玩家状态以 UUID 为键保存，并在退出/重生时清理，避免旧实现用 {@code Player} 作键导致的泄漏。
 */
public final class SmithingTableFlight {
    /** 按键触发的读秒（秒） */
    private static final int COUNTDOWN_SECONDS = 5;
    private static final int TICKS_PER_SECOND = 20;
    /** 起飞高度（格） */
    private static final int LAUNCH_HEIGHT = 25;
    /** 铁砧生成高度（格） */
    private static final int ANVIL_HEIGHT = 5;

    /** 站在锻造台上的累计 tick */
    private static final Map<UUID, Integer> STAND_TICKS = new ConcurrentHashMap<>();
    /** 飞行模式（开启后不再生成铁砧） */
    private static final Map<UUID, Boolean> FLIGHT_MODE = new ConcurrentHashMap<>();
    /** 读秒剩余秒数 */
    private static final Map<UUID, Integer> COUNTDOWNS = new ConcurrentHashMap<>();

    private SmithingTableFlight() {
    }

    /** 玩家是否正站在锻造台上 */
    public static boolean isOnSmithingTable(Player player) {
        return player.level().getBlockState(player.blockPosition().below()).is(Blocks.SMITHING_TABLE);
    }

    /** 玩家是否开启了飞行模式 */
    public static boolean isFlightMode(Player player) {
        return FLIGHT_MODE.getOrDefault(player.getUUID(), false);
    }

    /**
     * 客户端按键触发：站在锻造台上时开始 5 秒读秒。
     * 客户端与服务端（单人游戏）共用同一份静态状态，因此无需额外的网络包。
     */
    public static void requestCountdown(Player player) {
        if (!isOnSmithingTable(player)) {
            return;
        }
        UUID id = player.getUUID();
        if (COUNTDOWNS.containsKey(id)) {
            return;
        }
        COUNTDOWNS.put(id, COUNTDOWN_SECONDS);
        player.sendSystemMessage(Component.literal("倒计时开始！"));
    }

    /** 服务端每 tick 调用一次 */
    public static void serverTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            tickPlayer(player);
        }
    }

    private static void tickPlayer(ServerPlayer player) {
        UUID id = player.getUUID();

        Integer remaining = COUNTDOWNS.get(id);
        if (remaining != null) {
            // 每 20 tick（1 秒）减少一次读秒
            if (player.tickCount % TICKS_PER_SECOND == 0) {
                int next = remaining - 1;
                if (next > 0) {
                    COUNTDOWNS.put(id, next);
                    player.sendSystemMessage(Component.literal("倒计时: " + next + "秒"));
                } else {
                    COUNTDOWNS.remove(id);
                    launch(player);
                }
            }
            return;
        }

        if (isOnSmithingTable(player)) {
            if (!isFlightMode(player)) {
                STAND_TICKS.merge(id, 1, Integer::sum);
            }
        } else {
            STAND_TICKS.remove(id);
        }
    }

    /** 起飞：原地上升 25 格 */
    private static void launch(ServerPlayer player) {
        player.teleportTo(player.getX(), player.getY() + LAUNCH_HEIGHT, player.getZ());
        player.sendSystemMessage(Component.literal("你要起飞喽！"));
    }

    /** 右键锻造台：站在锻造台上时在头顶 5 格生成铁砧 */
    public static void onRightClickBlock(Player player, BlockPos pos) {
        Level level = player.level();
        if (!level.getBlockState(pos).is(Blocks.SMITHING_TABLE)) {
            return;
        }
        if (!player.blockPosition().equals(pos.above())) {
            return;
        }
        if (isFlightMode(player)) {
            return;
        }
        if (level.isClientSide()) {
            return;
        }
        level.setBlockAndUpdate(player.blockPosition().above(ANVIL_HEIGHT), Blocks.ANVIL.defaultBlockState());
    }

    /** 玩家退出/重生时清理状态，防止状态泄漏 */
    public static void clear(UUID playerId) {
        STAND_TICKS.remove(playerId);
        FLIGHT_MODE.remove(playerId);
        COUNTDOWNS.remove(playerId);
    }
}
