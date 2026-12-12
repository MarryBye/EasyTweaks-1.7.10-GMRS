package com.marrybye.easytweaks;

import com.marrybye.configui.api.ConfigUiRegistry;
import com.marrybye.easytweaks.client.EasyTweaksConfigProvider;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ConfigUiRegistry.register(new EasyTweaksConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }
}
