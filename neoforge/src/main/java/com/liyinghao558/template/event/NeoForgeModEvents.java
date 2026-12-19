package com.liyinghao558.template.event;

import com.liyinghao558.template.TemplateConstants;
import com.liyinghao558.template.client.NeoForgeClientEvents;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class NeoForgeModEvents {

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        // 注册按键绑定
        NeoForgeClientEvents.flightModeKey = new KeyMapping(
                "飞起来模式（必须在锻造台上面站5秒钟。)",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, // 默认不绑定
                "好玩的锻造台"
        );
        event.register(NeoForgeClientEvents.flightModeKey);
    }
}
