package com.liyinghao558.template.event;

import com.liyinghao558.template.common.TemplateConstants;
import com.liyinghao558.template.client.NeoForgeClientEvents;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = TemplateConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
