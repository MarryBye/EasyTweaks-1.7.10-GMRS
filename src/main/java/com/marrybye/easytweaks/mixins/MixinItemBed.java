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
 * as well, matching modern floating beds; the option keeps the conservative behaviour. The two options are
 * independent: floating beds still work with bedsFromSide turned off, while bedsNeedSupport on and bedsFromSide off
 * falls back to vanilla placement entirely.
 */
@Mixin(ItemBed.class)
public class MixinItemBed {

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$placeFromSide(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.isEnabled()) {
            return;
        }
        boolean sidePlacement = side != 1;
        if (sidePlacement && !Config.isBedsFromSide()) {
            return;
        }
        if (!Config.isBedsFromSide() && Config.isBedsNeedSupport()) {
            return;
        }
        if (world.isRemote) {
            cir.setReturnValue(true);
            return;
        }
        if (stack == null || stack.stackSize <= 0 || player == null) {
            return;
        }

        if ((side == 0 && y == 0) || (side == 1 && y == 255)) {
            cir.setReturnValue(false);
            return;
        }

        int targetX = x;
        int targetY = y;
        int targetZ = z;
        if (!world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) {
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
        }
        if (targetY < 0 || targetY >= 256) {
            cir.setReturnValue(false);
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

        if (!world.getBlock(targetX, targetY, targetZ)
            .isReplaceable(world, targetX, targetY, targetZ)
            || !world.getBlock(headX, targetY, headZ)
                .isReplaceable(world, headX, targetY, headZ)) {
            cir.setReturnValue(false);
            return;
        }

        if (Config.isBedsNeedSupport()) {
            if (!World.doesBlockHaveSolidTopSurface(world, targetX, targetY - 1, targetZ)
                || !World.doesBlockHaveSolidTopSurface(world, headX, targetY - 1, headZ)) {
                cir.setReturnValue(false);
                return;
            }
        }

        BlockBed bed = (BlockBed) Blocks.bed;
        boolean footPlaced = world.setBlock(targetX, targetY, targetZ, bed, facing, 3);
        if (!footPlaced || world.getBlock(targetX, targetY, targetZ) != bed) {
            cir.setReturnValue(false);
            return;
        }
        boolean headPlaced = world.setBlock(headX, targetY, headZ, bed, facing + 8, 3);
        if (!headPlaced || world.getBlock(headX, targetY, headZ) != bed) {
            world.setBlockToAir(targetX, targetY, targetZ);
            cir.setReturnValue(false);
            return;
        }

        --stack.stackSize;
        cir.setReturnValue(true);
    }
}
