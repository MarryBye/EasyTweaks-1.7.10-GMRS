package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Invoker for the protected {@link Block#setBlockBounds} used by the chest bounds injection. */
@Mixin(Block.class)
public interface BlockBoundsAccessor {

    @Invoker("setBlockBounds")
    void easyTweaks$setBlockBounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ);
}
