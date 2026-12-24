package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.MobCap;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * Applies the 26.4 mob cap to every position the natural spawner tries. The check runs before the mob is created, so
 * a full area costs less than in vanilla. The hook also fits the spawner that Hodgepodge puts in place of the vanilla
 * one, and it leaves the animals of world generation alone.
 */
@Mixin(SpawnerAnimals.class)
public class MixinSpawnerAnimals {

    @Inject(method = "findChunksForSpawning", at = @At("HEAD"))
    private void easyTweaks$beginPass(WorldServer world, boolean hostile, boolean peaceful, boolean animals,
        CallbackInfoReturnable<Integer> cir) {
        if (Config.isModernMobCap()) MobCap.beginPass(world);
    }

    /** Counts mobs as 26.4 does and skips the whole type when there is no room for it around any player. */
    @WrapOperation(
        method = "findChunksForSpawning",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;countEntities(Lnet/minecraft/entity/EnumCreatureType;Z)I",
            remap = false))
    private int easyTweaks$countMobs(WorldServer world, EnumCreatureType type, boolean forSpawnCount,
        Operation<Integer> original) {
        return Config.isModernMobCap() ? MobCap.countInWorld(world, type) : original.call(world, type, forSpawnCount);
    }

    @WrapOperation(
        method = "findChunksForSpawning",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/SpawnerAnimals;canCreatureTypeSpawnAtLocation(Lnet/minecraft/entity/EnumCreatureType;Lnet/minecraft/world/World;III)Z"))
    private boolean easyTweaks$checkMobCap(EnumCreatureType type, World world, int x, int y, int z,
        Operation<Boolean> original) {
        if (Config.isModernMobCap()) {
            if (!MobCap.canSpawn(world, type, x + 0.5D, z + 0.5D)) return false;
            MobCap.setCurrentType(type);
        }
        return original.call(type, world, x, y, z);
    }

    /** A hostile mob from the list of animals or bats also needs room among the monsters, and no kind takes it all. */
    @WrapOperation(
        method = "findChunksForSpawning",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;canEntitySpawn(Lnet/minecraft/entity/EntityLiving;Lnet/minecraft/world/World;FFF)Lcpw/mods/fml/common/eventhandler/Event$Result;",
            remap = false))
    private Event.Result easyTweaks$checkHostileMob(EntityLiving mob, World world, float x, float y, float z,
        Operation<Event.Result> original) {
        if (Config.isModernMobCap() && !MobCap.canSpawn(world, mob, x, z)
            || Config.isFairMobShare() && !MobCap.hasFairShare(world, mob, x, y, z)) return Event.Result.DENY;
        return original.call(mob, world, x, y, z);
    }
}
