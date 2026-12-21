package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;

/**
 * Allows the vanilla wooden and iron doors to be placed by clicking a side face, like the modern placement context.
 * Modded {@link ItemDoor} subclasses keep their own behaviour. Clicking a replaceable block targets that block
 * directly, and the vertical bounds keep the two-block door inside the world.
 */
@Mixin(ItemDoor.class)
public class MixinItemDoor {

    @Shadow
    private Material doorMaterial;

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$placeFromSide(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.isEnabled() || !Config.isDoorsFromSide()) {
            return;
        }
        if ((Object) this != Items.wooden_door && (Object) this != Items.iron_door) {
            return;
        }
        if (side == 1 || side == 0) {
            return;
        }
        if (stack == null || stack.stackSize <= 0 || player == null) {
            return;
        }

        int targetX = x;
        int targetY = y;
        int targetZ = z;
        if (!world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) {
            switch (side) {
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

        if (targetY < 1 || targetY >= 255) {
            cir.setReturnValue(false);
            return;
        }
        if (!player.canPlayerEdit(targetX, targetY, targetZ, side, stack)
            || !player.canPlayerEdit(targetX, targetY + 1, targetZ, side, stack)) {
            cir.setReturnValue(false);
            return;
        }

        Block door = doorMaterial == Material.wood ? Blocks.wooden_door : Blocks.iron_door;
        if (!door.canPlaceBlockAt(world, targetX, targetY, targetZ)) {
            cir.setReturnValue(false);
            return;
        }

        int facing = MathHelper.floor_double((double) ((player.rotationYaw + 180.0F) * 4.0F / 360.0F) - 0.5D) & 3;
        ItemDoor.placeDoorBlock(world, targetX, targetY, targetZ, facing, door);
        --stack.stackSize;
        cir.setReturnValue(true);
    }
}
