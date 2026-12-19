package com.liyinghao558.template.event;

import com.liyinghao558.template.common.SmithingTableFlight;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;

public final class FabricTableEventListener {

    private FabricTableEventListener() {
    }

    public static void register() {
        // 服务端每 tick 检查玩家是否站在锻造台上
        ServerTickEvents.END_SERVER_TICK.register(SmithingTableFlight::serverTick);

        // 右键锻造台：站在锻造台上时在头顶生成铁砧
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            SmithingTableFlight.onRightClickBlock(player, hitResult.getBlockPos());
            return InteractionResult.PASS;
        });

        // 玩家退出与重生时清理状态，避免状态泄漏
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> SmithingTableFlight.clear(handler.getPlayer().getUUID()));
        ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> SmithingTableFlight.clear(newPlayer.getUUID()));
    }
}
