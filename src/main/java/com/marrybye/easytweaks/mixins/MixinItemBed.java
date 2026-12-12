package com.marrybye.easytweaks.mixins;

import net.minecraft.block.BlockBed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBed;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;

/**
 * Allows a bed to be placed by clicking a side face. With bedsNeedSupport off the 1.7.10 floor requirement is dropped
 * as well, matching modern floating beds; the option keeps the conservative behaviour.
 */
@Mixin(ItemBed.class)
public class MixinItemBed {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$placeFromSide(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.bedsFromSide) {
            return;
        }
        if (world.isRemote) {
            cir.setReturnValue(true);
            return;
        }
        if (stack == null || stack.stackSize <= 0 || player == null) {
            return;
        }

        int targetX = x;
        int targetY = y;
        int targetZ = z;
        switch (side) {
            case 0:
                --targetY;
                break;
            case 1:
                ++targetY;
                break;
            case 2:
                --targetZ;
                break;
            case 3:
                ++targetZ;
                break;
            case 4:
                --targetX;
                break;
            case 5:
                ++targetX;
                break;
            default:
                return;
        }

        int facing = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int headX = targetX;
        int headZ = targetZ;
        if (facing == 0) {
            ++headZ;
        } else if (facing == 1) {
            --headX;
        } else if (facing == 2) {
            --headZ;
        } else {
            ++headX;
        }

        if (!player.canPlayerEdit(targetX, targetY, targetZ, side, stack)
            || !player.canPlayerEdit(headX, targetY, headZ, side, stack)) {
            cir.setReturnValue(false);
            return;
        }

        if (!world.isAirBlock(targetX, targetY, targetZ) || !world.isAirBlock(headX, targetY, headZ)) {
            cir.setReturnValue(false);
            return;
        }

        if (Config.bedsNeedSupport) {
            if (!World.doesBlockHaveSolidTopSurface(world, targetX, targetY - 1, targetZ)
                || !World.doesBlockHaveSolidTopSurface(world, headX, targetY - 1, headZ)) {
                cir.setReturnValue(false);
                return;
            }
        }

        BlockBed bed = (BlockBed) Blocks.bed;
        world.setBlock(targetX, targetY, targetZ, bed, facing, 3);
        if (world.getBlock(targetX, targetY, targetZ) == bed) {
            world.setBlock(headX, targetY, headZ, bed, facing + 8, 3);
        }

        --stack.stackSize;
        cir.setReturnValue(true);
    }
}
