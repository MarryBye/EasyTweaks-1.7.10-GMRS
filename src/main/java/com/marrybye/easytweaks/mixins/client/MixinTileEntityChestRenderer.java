package com.marrybye.easytweaks.mixins.client;

import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Legacy EasyTweaks metadata bit 8 is ignored, so the chest renderer must use only the low three facing bits. */
@Mixin(TileEntityChestRenderer.class)
public class MixinTileEntityChestRenderer {

    @ModifyExpressionValue(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityChest;getBlockMetadata()I"))
    private int easyTweaks$maskMetadata(int original) {
        return original & 7;
    }
}
