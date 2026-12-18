package com.marrybye.easytweaks;

import com.marrybye.easytweaks.client.EasyTweaksConfigProvider;
import com.marrybye.mbui.api.MbUiRegistry;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new EasyTweaksConfigProvider());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }
}
