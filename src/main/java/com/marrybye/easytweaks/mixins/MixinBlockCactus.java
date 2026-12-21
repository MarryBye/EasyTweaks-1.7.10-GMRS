package com.marrybye.easytweaks.mixins;

import net.minecraft.block.BlockCactus;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.easytweaks.Config;

/**
 * Drops the horizontal "no solid neighbours" rule of the cactus by overriding only the material checks in
 * {@code canBlockStay}. The sand or cactus base is still required. This is a deliberate deviation from 26.4, where a
 * cactus still breaks when a block is placed next to it.
 */
@Mixin(BlockCactus.class)
public class MixinBlockCactus {

    @ModifyExpressionValue(
        method = "canBlockStay",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/material/Material;isSolid()Z"))
    private boolean easyTweaks$ignoreNeighbours(boolean original) {
        if (Config.isEnabled() && Config.isCactusIgnoresNeighbors()) {
            return false;
        }
        return original;
    }
}
