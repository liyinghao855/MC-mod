package com.liyinghao558.template.client;

import com.liyinghao558.template.common.SmithingTableFlight;
import com.liyinghao558.template.common.TemplateConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class NeoForgeClientEvents {
    /** 按键绑定：站在锻造台上开启 5 秒读秒 */
    public static KeyMapping flightModeKey;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || flightModeKey == null) {
            return;
        }
        while (flightModeKey.consumeClick()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                SmithingTableFlight.requestCountdown(player);
            }
        }
    }
}
