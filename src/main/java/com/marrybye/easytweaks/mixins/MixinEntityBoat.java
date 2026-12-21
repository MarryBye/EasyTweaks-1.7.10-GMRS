package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityBoat;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.marrybye.easytweaks.Config;

/**
 * Raises the horizontal-speed threshold and stops the fall-destruction branch that make a 1.7.10 boat break into
 * planks and sticks. Modern boats survive both and simply stop. During a landing above three blocks the fall damage
 * callback, the death and the plank/stick drops are skipped, while the vanilla reset of {@code fallDistance} to zero
 * still runs so the field does not accumulate across landings.
 */
@Mixin(EntityBoat.class)
public class MixinEntityBoat {

    private static boolean easyTweaks$active() {
        return Config.isEnabled() && Config.isBoatsDontCrash();
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.2D))
    private double easyTweaks$noCrash(double original) {
        return easyTweaks$active() ? Double.MAX_VALUE : original;
    }

    @WrapWithCondition(
        method = "updateFallState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityBoat;fall(F)V"))
    private boolean easyTweaks$skipFallDamage(EntityBoat boat, float distance) {
        return !easyTweaks$active();
    }

    @WrapWithCondition(
        method = "updateFallState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityBoat;setDead()V"))
    private boolean easyTweaks$skipFallDeath(EntityBoat boat) {
        return !easyTweaks$active();
    }

    @WrapWithCondition(
        method = "updateFallState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityBoat;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private boolean easyTweaks$skipFallDrops(EntityBoat boat, Item item, int size, float offset) {
        return !easyTweaks$active();
    }

    @Inject(method = "updateFallState", at = @At("RETURN"))
    private void easyTweaks$resetFallDistance(double distanceFallenThisTick, boolean isOnGround, CallbackInfo ci) {
        if (isOnGround && easyTweaks$active()) {
            ((EntityBoat) (Object) this).fallDistance = 0.0F;
        }
    }
}
