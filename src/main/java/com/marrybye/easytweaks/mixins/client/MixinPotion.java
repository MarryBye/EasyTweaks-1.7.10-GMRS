package com.marrybye.easytweaks.mixins.client;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.common.InfinitePotions;

/** Shows the infinity sign wherever the game or a mod asks for the text of a duration. */
@Mixin(Potion.class)
public abstract class MixinPotion {

    @Inject(method = "getDurationString", at = @At("HEAD"), cancellable = true)
    private static void easyTweaks$infinitySign(PotionEffect effect, CallbackInfoReturnable<String> cir) {
        if (InfinitePotions.isInfinite(effect.getDuration())) cir.setReturnValue(InfinitePotions.SIGN);
    }
}
