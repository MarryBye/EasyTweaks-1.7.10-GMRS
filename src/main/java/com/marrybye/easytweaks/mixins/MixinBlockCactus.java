package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;

/**
 * Drops the horizontal "no solid neighbours" rule of the cactus. The sand or cactus base is still required. This is a
 * deliberate deviation from 26.4, where a cactus still breaks when a block is placed next to it.
 */
@Mixin(BlockCactus.class)
public class MixinBlockCactus {

    @Inject(method = "canBlockStay", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$ignoreNeighbours(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.cactusIgnoresNeighbors) {
            return;
        }

        Block below = world.getBlock(x, y - 1, z);
        cir.setReturnValue(
            below == Blocks.cactus
                || below.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (IPlantable) (Object) this));
    }
}
