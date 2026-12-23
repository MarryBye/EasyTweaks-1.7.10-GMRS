package com.marrybye.easytweaks.mixins;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.SleepPercentage;

/**
 * Lets a part of the players skip the night. With the default of 100 percent the vanilla code runs unchanged. Et
 * Futurum
 * has the same game rule, but it never lowers the flag and lets one rested player skip the night: the count here
 * decides.
 */
@Mixin(WorldServer.class)
public abstract class MixinWorldServer {

    @Shadow
    private boolean allPlayersSleeping;

    @Inject(method = "updateAllPlayersSleepingFlag", at = @At("RETURN"))
    private void easyTweaks$countSleepers(CallbackInfo ci) {
        World world = (World) (Object) this;
        if (!Config.isEnabled() || world.playerEntities.isEmpty()) return;
        int percentage = SleepPercentage.get(world);
        if (percentage == SleepPercentage.DEFAULT) return;
        this.allPlayersSleeping = SleepPercentage.areEnoughSleeping(world, percentage, false);
    }

    @Inject(method = "areAllPlayersAsleep", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$enoughAsleep(CallbackInfoReturnable<Boolean> cir) {
        if (!this.allPlayersSleeping || !Config.isEnabled()) return;
        World world = (World) (Object) this;
        int percentage = SleepPercentage.get(world);
        if (percentage == SleepPercentage.DEFAULT) return;
        cir.setReturnValue(SleepPercentage.areEnoughSleeping(world, percentage, true));
    }
}
