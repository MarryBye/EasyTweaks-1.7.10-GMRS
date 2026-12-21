package com.marrybye.easytweaks.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.easytweaks.EasyTweaks;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** Registers the EasyTweaks network channel and sends the server configuration to clients. */
public final class NetworkHandler {

    private static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(EasyTweaks.MODID);

    private NetworkHandler() {}

    public static void init() {
        INSTANCE.registerMessage(PacketSyncConfig.Handler.class, PacketSyncConfig.class, 0, Side.CLIENT);
    }

    public static void sendConfig(EntityPlayerMP player, int mask) {
        INSTANCE.sendTo(new PacketSyncConfig(mask), player);
    }
}
