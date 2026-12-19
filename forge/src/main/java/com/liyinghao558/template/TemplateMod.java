package com.liyinghao558.template;

import net.minecraftforge.fml.common.Mod;

@Mod(TemplateMod.MOD_ID)
public class TemplateMod {
    public static final String MOD_ID = "template_mod";

    public TemplateMod() {
        System.out.println("站锻造台，给我飞起来 (Forge) 初始化中...");
        // 注册事件监听器等初始化操作
    }
}