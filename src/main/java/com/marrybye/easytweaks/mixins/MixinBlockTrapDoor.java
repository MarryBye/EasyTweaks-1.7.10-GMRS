package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.easytweaks.Config;

/** Keeps trapdoors in place when their attachment block is removed, like 1.9 and later. Redstone still works. */
@Mixin(BlockTrapDoor.class)
public class MixinBlockTrapDoor {

    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$keepTrapdoor(World world, int x, int y, int z, Block neighbour, CallbackInfo ci) {
        if (!Config.enabled || !Config.trapdoorsStayWithoutSupport) {
            return;
        }

        if (!world.isRemote) {
            boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
            if (powered || (neighbour != null && neighbour.canProvidePower())) {
                ((BlockTrapDoor) (Object) this).func_150120_a(world, x, y, z, powered);
            }
        }
        ci.cancel();
    }
}
