package com.marrybye.easytweaks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = EasyTweaks.MODID,
    version = Tags.VERSION,
    name = EasyTweaks.NAME,
    guiFactory = "com.marrybye.easytweaks.client.EasyTweaksConfigScreenFactory",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib@[0.12.17,);required-after:configui;required-after:unimixins")
public class EasyTweaks {

    public static final String MODID = "easytweaks";
    public static final String NAME = "EasyTweaks";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.marrybye.easytweaks.ClientProxy", serverSide = "com.marrybye.easytweaks.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
