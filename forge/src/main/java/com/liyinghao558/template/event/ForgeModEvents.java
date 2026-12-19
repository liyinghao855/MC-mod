package com.liyinghao558.template.event;

import com.liyinghao558.template.TemplateMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TemplateMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ForgeModEvents {
    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        // 注册按键绑定
        ForgeTableEventListener.flightModeKey = new KeyMapping(
                "飞起来模式（必须在锻造台上面站5秒钟。)",
                -1, // 默认不绑定
                "好玩的锻造台"
        );
        event.register(ForgeTableEventListener.flightModeKey);
    }
}