package com.marrybye.easytweaks;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.marrybye.easytweaks.network.NetworkHandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

public class CommonProxy {

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP) || event.player.worldObj == null
            || event.player.worldObj.isRemote) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || !server.isDedicatedServer()) {
            return;
        }
        NetworkHandler.sendConfig((EntityPlayerMP) event.player, Config.getSyncMask());
    }

    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        NetworkHandler.init();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    public void init(FMLInitializationEvent event) {
        EasyTweaks.LOG.info("EasyTweaks: placement and interaction tweaks registered.");
    }
}
