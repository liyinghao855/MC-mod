package com.liyinghao558.template.event;

import com.liyinghao558.template.common.SmithingTableFlight;
import com.liyinghao558.template.common.TemplateConstants;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class NeoForgeTableEventListener {

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            SmithingTableFlight.serverTick(event.getServer());
        }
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
        event.getServer().getPlayerList().getPlayers()
                .forEach(player -> SmithingTableFlight.clear(player.getUUID()));
    }
}
