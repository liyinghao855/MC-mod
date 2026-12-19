package com.liyinghao558.template.client;

import com.liyinghao558.template.common.SmithingTableFlight;
import com.liyinghao558.template.common.TemplateConstants;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

public class ClientInit implements ClientModInitializer {
    /** 按键绑定：站在锻造台上开启 5 秒读秒 */
    public static KeyMapping flightModeKey;

    @Override
    public void onInitializeClient() {
        System.out.println(TemplateConstants.MOD_NAME + " 客户端初始化中 (Fabric)...");

        flightModeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "飞起来模式（必须在锻造台上面站5秒钟。)",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, // 默认不绑定
                "好玩的锻造台"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (flightModeKey.consumeClick()) {
                LocalPlayer player = client.player;
                if (player != null) {
                    SmithingTableFlight.requestCountdown(player);
                }
            }
        });
    }
}
