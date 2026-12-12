package com.marrybye.easytweaks.mixins;

import net.minecraft.tileentity.TileEntityChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.chest.ChestRules;

/** Replaces the vanilla "pair with every adjacent chest" check with the explicit EasyTweaks rule. */
@Mixin(TileEntityChest.class)
public class MixinTileEntityChest {

    @Inject(method = "checkForAdjacentChests", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$refresh(CallbackInfo ci) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }
        TileEntityChest chest = (TileEntityChest) (Object) this;
        if (chest.adjacentChestChecked) {
            ci.cancel();
            return;
        }
        ChestRules.refresh(chest);
        ci.cancel();
    }
}
