package com.marrybye.easytweaks.mixins.client;

import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.tileentity.TileEntityChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The forced-single flag lives in the high metadata bit, so the chest renderer must use the low three bits. */
@Mixin(TileEntityChestRenderer.class)
public class MixinTileEntityChestRenderer {

    @Redirect(
        method = "renderTileEntityAt",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/tileentity/TileEntityChest;getBlockMetadata()I"))
    private static int easyTweaks$maskMetadata(TileEntityChest chest) {
        return chest.getBlockMetadata() & 7;
    }
}
