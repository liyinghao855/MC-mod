package com.liyinghao558.template;

import com.liyinghao558.template.common.TemplateConstants;
import com.liyinghao558.template.event.FabricTableEventListener;

import net.fabricmc.api.ModInitializer;

public class TemplateMod implements ModInitializer {
    public static final String MOD_ID = TemplateConstants.MOD_ID;

    @Override
    public void onInitialize() {
        System.out.println(TemplateConstants.MOD_NAME + " (Fabric) 初始化中...");
        FabricTableEventListener.register();
    }
}
