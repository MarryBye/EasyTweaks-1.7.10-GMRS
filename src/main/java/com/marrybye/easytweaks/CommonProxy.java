package com.marrybye.easytweaks;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
    }

    public void init(FMLInitializationEvent event) {
        EasyTweaks.LOG.info("EasyTweaks: placement and interaction tweaks registered.");
    }

    public void postInit(FMLPostInitializationEvent event) {}
}
