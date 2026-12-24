package com.marrybye.easytweaks.mixins;

import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.SleepPercentage;
import com.marrybye.easytweaks.debug.DebugSpeed;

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

    /**
     * {@code /easytweaks spawnspeed} repeats the whole pass, so every rule and cap of natural spawning still applies.
     */
    @WrapOperation(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/SpawnerAnimals;findChunksForSpawning(Lnet/minecraft/world/WorldServer;ZZZ)I"))
    private int easyTweaks$repeatSpawning(SpawnerAnimals spawner, WorldServer world, boolean hostile, boolean peaceful,
        boolean animals, Operation<Integer> original) {
        int result = original.call(spawner, world, hostile, peaceful, animals);
        int factor = DebugSpeed.getSpawns();
        if (factor > 1 && !world.playerEntities.isEmpty()) {
            DebugSpeed
                .repeat(factor - 1, () -> original.call(spawner, world, hostile, peaceful, DebugSpeed.isAnimalTurn()));
        }
        return result;
    }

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
