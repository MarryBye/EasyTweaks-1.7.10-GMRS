package com.marrybye.easytweaks.mixins;

import net.minecraft.block.BlockTrapDoor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.easytweaks.Config;

/**
 * Keeps trapdoors in place when their attachment block is removed, like 1.9 and later. Only the support check in
 * {@code onNeighborBlockChange} is overridden; the rest of the vanilla method, including redstone handling, still runs.
 */
@Mixin(BlockTrapDoor.class)
public class MixinBlockTrapDoor {

    @ModifyExpressionValue(
        method = "onNeighborBlockChange",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockTrapDoor;func_150119_a(Lnet/minecraft/block/Block;)Z"))
    private boolean easyTweaks$keepTrapdoor(boolean original) {
        if (Config.isEnabled() && Config.isTrapdoorsStayWithoutSupport()) {
            return true;
        }
        return original;
    }
}
