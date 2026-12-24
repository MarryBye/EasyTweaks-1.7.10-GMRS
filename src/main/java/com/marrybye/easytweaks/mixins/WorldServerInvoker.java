package com.marrybye.easytweaks.mixins;

import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldServer.class)
public interface WorldServerInvoker {

    /** Random block ticks, snow, ice and lightning in the chunks around the players. */
    @Invoker("func_147456_g")
    void easyTweaks$tickBlocks();
}
