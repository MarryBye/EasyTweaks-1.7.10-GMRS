package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityBoat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.marrybye.easytweaks.Config;

/**
 * Raises the horizontal-speed threshold and the fall-distance threshold that make a 1.7.10 boat break into planks and
 * sticks. Modern boats survive both and simply stop.
 */
@Mixin(EntityBoat.class)
public class MixinEntityBoat {

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.2D))
    private double easyTweaks$noCrash(double original) {
        return Config.enabled && Config.boatsDontCrash ? Double.MAX_VALUE : original;
    }

    @ModifyConstant(method = "updateFallState", constant = @Constant(floatValue = 3.0F))
    private float easyTweaks$noFallCrash(float original) {
        return Config.enabled && Config.boatsDontCrash ? Float.MAX_VALUE : original;
    }
}
