package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.chest.ChestRules;

/**
 * Lets two chests sit next to each other without forcing a large chest. Pairing is explicit: two chests merge only when
 * they face the same way, sit on the left/right axis and are not already part of a pair. Sneaking keeps the new chest
 * single through the metadata bit in {@link ChestRules#FORCED_SINGLE}.
 */
@Mixin(BlockChest.class)
public class MixinBlockChest {

    private void applyBounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        ((BlockBoundsAccessor) (Object) this).easyTweaks$setBlockBounds(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$canPlaceBlockAt(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }
        cir.setReturnValue(
            world.getBlock(x, y, z)
                .isReplaceable(world, x, y, z));
    }

    @Inject(method = "onBlockPlacedBy", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn,
        CallbackInfo ci) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }

        int yawIndex = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int facing;
        if (yawIndex == 0) {
            facing = 2;
        } else if (yawIndex == 1) {
            facing = 5;
        } else if (yawIndex == 2) {
            facing = 3;
        } else {
            facing = 4;
        }

        boolean forcedSingle = Config.chestsSneakToSeparate && placer instanceof EntityPlayer
            && ((EntityPlayer) placer).isSneaking();
        world.setBlockMetadataWithNotify(x, y, z, facing | (forcedSingle ? ChestRules.FORCED_SINGLE : 0), 3);

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest) tileEntity;
            if (itemIn != null && itemIn.hasDisplayName()) {
                chest.func_145976_a(itemIn.getDisplayName());
            }
            chest.updateContainingBlockInfo();
            chest.checkForAdjacentChests();
        }

        refreshNeighbours(world, x, y, z);
        ci.cancel();
    }

    /**
     * Vanilla rewrites the metadata of every chest around a newly added one. EasyTweaks keeps valid facings untouched;
     * invalid metadata is only oriented when the chest really has no facing yet (world generation and the renderer).
     */
    @Inject(method = "func_149954_e", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$orientChest(World world, int x, int y, int z, CallbackInfo ci) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }

        int meta = world.getBlockMetadata(x, y, z);
        int facing = ChestRules.facing(meta);
        if (facing >= 2 && facing <= 5) {
            refreshChest(world, x, y, z);
            ci.cancel();
            return;
        }

        int newFacing = 0;
        Block negativeZ = world.getBlock(x, y, z - 1);
        Block positiveZ = world.getBlock(x, y, z + 1);
        Block negativeX = world.getBlock(x - 1, y, z);
        Block positiveX = world.getBlock(x + 1, y, z);

        if (negativeZ instanceof BlockChest || positiveZ instanceof BlockChest
            || negativeX instanceof BlockChest
            || positiveX instanceof BlockChest) {
            newFacing = adjacentFacing(world, x, y, z);
        }

        if (newFacing == 0) {
            newFacing = 3;
            if (negativeZ.func_149730_j() && !positiveZ.func_149730_j()) {
                newFacing = 3;
            }
            if (positiveZ.func_149730_j() && !negativeZ.func_149730_j()) {
                newFacing = 2;
            }
            if (negativeX.func_149730_j() && !positiveX.func_149730_j()) {
                newFacing = 5;
            }
            if (positiveX.func_149730_j() && !negativeX.func_149730_j()) {
                newFacing = 4;
            }
        }

        world.setBlockMetadataWithNotify(x, y, z, newFacing, 3);
        refreshChest(world, x, y, z);
        ci.cancel();
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$setBlockBounds(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            applyBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
            ci.cancel();
            return;
        }

        switch (ChestRules.boundsSide((TileEntityChest) tileEntity)) {
            case 1:
                applyBounds(0.0625F, 0.0F, 0.0F, 0.9375F, 0.875F, 0.9375F);
                break;
            case 2:
                applyBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 1.0F);
                break;
            case 3:
                applyBounds(0.0F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
                break;
            case 4:
                applyBounds(0.0625F, 0.0F, 0.0625F, 1.0F, 0.875F, 0.9375F);
                break;
            default:
                applyBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
                break;
        }
        ci.cancel();
    }

    @Inject(method = "func_149951_m", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$getInventory(World world, int x, int y, int z, CallbackInfoReturnable<IInventory> cir) {
        if (!Config.enabled || !Config.chestsAllowAdjacent) {
            return;
        }
        cir.setReturnValue(ChestRules.getInventory(world, x, y, z));
    }

    private static int adjacentFacing(World world, int x, int y, int z) {
        int[][] offsets = new int[][] { { 0, -1 }, { 0, 1 }, { -1, 0 }, { 1, 0 } };
        for (int[] offset : offsets) {
            Block block = world.getBlock(x + offset[0], y, z + offset[1]);
            if (block instanceof BlockChest) {
                int facing = ChestRules.facing(world.getBlockMetadata(x + offset[0], y, z + offset[1]));
                if (facing >= 2 && facing <= 5) {
                    return facing;
                }
            }
        }
        return 0;
    }

    private static void refreshNeighbours(World world, int x, int y, int z) {
        refreshChest(world, x, y, z);
        refreshChest(world, x, y, z - 1);
        refreshChest(world, x, y, z + 1);
        refreshChest(world, x - 1, y, z);
        refreshChest(world, x + 1, y, z);
    }

    private static void refreshChest(World world, int x, int y, int z) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (tileEntity instanceof TileEntityChest) {
            TileEntityChest chest = (TileEntityChest) tileEntity;
            chest.updateContainingBlockInfo();
            chest.checkForAdjacentChests();
        }
    }
}
