package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.init.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.SoilRules;

/** Allows flowers, saplings and tall grass on mycelium and on modded dirt, matching the modern vegetation tag. */
@Mixin(BlockBush.class)
public class MixinBlockBush {

    @Inject(method = "canPlaceBlockOn", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$allowDirt(Block ground, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.vegetationAnySoil) {
            return;
        }
        if (ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.farmland) {
            return;
        }
        if (SoilRules.isDirtLike(ground, 0)) {
            cir.setReturnValue(true);
        }
    }
}
