package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityBoat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.marrybye.easytweaks.Config;

/** Raises the small horizontal-speed threshold that makes a 1.7.10 boat break into planks and sticks. */
@Mixin(EntityBoat.class)
public class MixinEntityBoat {

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.2D))
    private double easyTweaks$noCrash(double original) {
        return Config.enabled && Config.boatsDontCrash ? Double.MAX_VALUE : original;
    }
}
