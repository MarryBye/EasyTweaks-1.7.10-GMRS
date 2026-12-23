package com.marrybye.easytweaks.mixins;

import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.common.InfinitePotions;

/** Keeps an infinite effect from running out. */
@Mixin(PotionEffect.class)
public abstract class MixinPotionEffect {

    @Shadow
    private int duration;

    @Inject(method = "deincrementDuration", at = @At("HEAD"))
    private void easyTweaks$keepInfinite(CallbackInfoReturnable<Integer> cir) {
        this.duration = InfinitePotions.beforeCountdown(this.duration);
    }
}
