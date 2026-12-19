package com.liyinghao558.template.event;

import com.liyinghao558.template.SmithingTableFlight;
import com.liyinghao558.template.TemplateConstants;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class NeoForgeTableEventListener {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        SmithingTableFlight.serverTick(event.getServer());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        SmithingTableFlight.onRightClickBlock(event.getEntity(), event.getPos());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SmithingTableFlight.clear(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        SmithingTableFlight.clear(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        // 服务端关闭时清理所有在线玩家状态
        event.getServer().getPlayerList().getPlayers()
                .forEach(player -> SmithingTableFlight.clear(player.getUUID()));
    }
}
