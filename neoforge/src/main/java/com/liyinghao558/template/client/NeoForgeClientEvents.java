package com.liyinghao558.template.client;

import com.liyinghao558.template.SmithingTableFlight;
import com.liyinghao558.template.TemplateConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class NeoForgeClientEvents {
    /** 按键绑定：站在锻造台上开启 5 秒读秒 */
    public static KeyMapping flightModeKey;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (flightModeKey == null) {
            return;
        }
        while (flightModeKey.consumeClick()) {
            LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
            if (player != null) {
                SmithingTableFlight.requestCountdown(player);
            }
        }
    }
}
