package com.marrybye.easytweaks.network;

import net.minecraft.network.INetHandler;

import com.marrybye.easytweaks.Config;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Sends the dedicated server gameplay flags to a joining client. Debug logging stays client-local. */
public class PacketSyncConfig implements IMessage {

    private int mask;

    public PacketSyncConfig() {}

    public PacketSyncConfig(int mask) {
        this.mask = mask;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        mask = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(mask);
    }

    public static class Handler implements IMessageHandler<PacketSyncConfig, IMessage> {

        @Override
        public IMessage onMessage(PacketSyncConfig message, MessageContext ctx) {
            INetHandler handler = ctx.netHandler;
            if (handler != null) {
                Config.applyServerMask(message.mask);
            }
            return null;
        }
    }
}
