package com.marrybye.easytweaks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.marrybye.easytweaks.common.CommandSleepPercentage;
import com.marrybye.easytweaks.debug.CommandEasyTweaks;
import com.marrybye.easytweaks.debug.DebugSpeed;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = EasyTweaks.MODID,
    version = Tags.VERSION,
    name = EasyTweaks.NAME,
    guiFactory = "com.marrybye.easytweaks.client.EasyTweaksConfigScreenFactory",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:mbui@[2.1.0,);required-after:unimixins@[0.3.2,)")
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
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandSleepPercentage());
        DebugSpeed.reset();
        event.registerServerCommand(new CommandEasyTweaks());
    }
}
