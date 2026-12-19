package com.liyinghao558.template;

import com.liyinghao558.template.common.TemplateConstants;

import net.minecraftforge.fml.common.Mod;

@Mod(TemplateMod.MOD_ID)
public class TemplateMod {
    public static final String MOD_ID = TemplateConstants.MOD_ID;

    public TemplateMod() {
        System.out.println(TemplateConstants.MOD_NAME + " (NeoForge) 初始化中...");
    }
}
