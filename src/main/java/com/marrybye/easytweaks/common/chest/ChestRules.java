package com.marrybye.easytweaks.common.chest;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Explicit large chest pairing for 1.7.10. Vanilla pairs a chest with every adjacent chest of the same block, which is
 * why the game refuses to place two single chests side by side. EasyTweaks keeps the pairing in the tile entity but
 * only
 * links two chests that face the same way, sit on the left/right axis and are not already part of another pair.
 */
public final class ChestRules {

    /** Metadata bit stored on a chest that was placed while sneaking. The low three bits stay the vanilla facing. */
    public static final int FORCED_SINGLE = 8;

    private ChestRules() {}

    public static int facing(int meta) {
        return meta & 7;
    }

    public static boolean isForcedSingle(int meta) {
        return (meta & FORCED_SINGLE) != 0;
    }

    public static boolean isForcedSingle(TileEntityChest chest) {
        World world = chest.getWorldObj();
        return world != null && isForcedSingle(world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord));
    }

    /** Recomputes the partner links for one chest. At most one partner is allowed and triples stay single. */
    public static void refresh(TileEntityChest chest) {
        World world = chest.getWorldObj();
        if (world == null) {
            chest.adjacentChestChecked = false;
            return;
        }

        chest.adjacentChestChecked = true;
        chest.adjacentChestZNeg = null;
        chest.adjacentChestXPos = null;
        chest.adjacentChestXNeg = null;
        chest.adjacentChestZPos = null;

        int meta = world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord);
        if (isForcedSingle(meta)) {
            return;
        }

        int facing = facing(meta);
        if (facing < 2 || facing > 5) {
            return;
        }

        boolean xAxis = facing == 2 || facing == 3;
        TileEntityChest negative = candidate(chest, xAxis ? -1 : 0, xAxis ? 0 : -1);
        TileEntityChest positive = candidate(chest, xAxis ? 1 : 0, xAxis ? 0 : 1);

        boolean negativeAvailable = negative != null && !hasOtherCandidate(negative, chest);
        boolean positiveAvailable = positive != null && !hasOtherCandidate(positive, chest);
        if (negativeAvailable == positiveAvailable) {
            // Both sides are occupied or neither is: keep the chest single, like a modern triple chest.
            return;
        }

        TileEntityChest partner = negativeAvailable ? negative : positive;
        clearLinks(partner);
        partner.adjacentChestChecked = true;

        if (partner == negative) {
            if (xAxis) {
                chest.adjacentChestXNeg = partner;
                partner.adjacentChestXPos = chest;
            } else {
                chest.adjacentChestZNeg = partner;
                partner.adjacentChestZPos = chest;
            }
        } else {
            if (xAxis) {
                chest.adjacentChestXPos = partner;
                partner.adjacentChestXNeg = chest;
            } else {
                chest.adjacentChestZPos = partner;
                partner.adjacentChestZNeg = chest;
            }
        }
    }

    /** Returns the side of the block that should extend its bounds, or 0 for a single chest. */
    public static int boundsSide(TileEntityChest chest) {
        chest.checkForAdjacentChests();
        if (chest.adjacentChestZNeg != null) {
            return 1;
        }
        if (chest.adjacentChestZPos != null) {
            return 2;
        }
        if (chest.adjacentChestXNeg != null) {
            return 3;
        }
        if (chest.adjacentChestXPos != null) {
            return 4;
        }
        return 0;
    }

    /** Builds the inventory shown by the chest GUI. Only the actual partner is included. */
    public static IInventory getInventory(World world, int x, int y, int z) {
        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            return null;
        }

        TileEntityChest chest = (TileEntityChest) tileEntity;
        chest.checkForAdjacentChests();
        if (isBlocked(world, x, y, z)) {
            return null;
        }

        TileEntityChest partner = partner(chest);
        if (partner == null) {
            return chest;
        }
        if (isBlocked(world, partner.xCoord, partner.yCoord, partner.zCoord)) {
            return null;
        }

        boolean partnerFirst = partner.xCoord < x || (partner.xCoord == x && partner.zCoord < z);
        return new InventoryLargeChest(
            "container.chestDouble",
            partnerFirst ? partner : chest,
            partnerFirst ? chest : partner);
    }

    public static TileEntityChest partner(TileEntityChest chest) {
        if (chest.adjacentChestXNeg != null) {
            return chest.adjacentChestXNeg;
        }
        if (chest.adjacentChestXPos != null) {
            return chest.adjacentChestXPos;
        }
        if (chest.adjacentChestZNeg != null) {
            return chest.adjacentChestZNeg;
        }
        return chest.adjacentChestZPos;
    }

    private static TileEntityChest candidate(TileEntityChest chest, int dx, int dz) {
        World world = chest.getWorldObj();
        if (world == null) {
            return null;
        }

        int x = chest.xCoord + dx;
        int y = chest.yCoord;
        int z = chest.zCoord + dz;
        Block block = world.getBlock(x, y, z);
        Block ownBlock = world.getBlock(chest.xCoord, y, chest.zCoord);
        if (!(block instanceof BlockChest) || !(ownBlock instanceof BlockChest)) {
            return null;
        }
        if (((BlockChest) block).field_149956_a != ((BlockChest) ownBlock).field_149956_a) {
            return null;
        }

        int ownFacing = facing(world.getBlockMetadata(chest.xCoord, y, chest.zCoord));
        int otherFacing = facing(world.getBlockMetadata(x, y, z));
        if (ownFacing < 2 || ownFacing > 5
            || ownFacing != otherFacing
            || isForcedSingle(world.getBlockMetadata(x, y, z))) {
            return null;
        }

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            return null;
        }
        return (TileEntityChest) tileEntity;
    }

    private static boolean hasOtherCandidate(TileEntityChest candidate, TileEntityChest exclude) {
        World world = candidate.getWorldObj();
        if (world == null) {
            return false;
        }

        int facing = facing(world.getBlockMetadata(candidate.xCoord, candidate.yCoord, candidate.zCoord));
        if (facing < 2 || facing > 5) {
            return false;
        }

        boolean xAxis = facing == 2 || facing == 3;
        TileEntityChest negative = candidate(candidate, xAxis ? -1 : 0, xAxis ? 0 : -1);
        TileEntityChest positive = candidate(candidate, xAxis ? 1 : 0, xAxis ? 0 : 1);
        return (negative != null && negative != exclude) || (positive != null && positive != exclude);
    }

    private static void clearLinks(TileEntityChest chest) {
        chest.adjacentChestZNeg = null;
        chest.adjacentChestXPos = null;
        chest.adjacentChestXNeg = null;
        chest.adjacentChestZPos = null;
    }

    private static boolean isBlocked(World world, int x, int y, int z) {
        if (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)) {
            return true;
        }

        List<?> cats = world
            .getEntitiesWithinAABB(EntityOcelot.class, AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1));
        for (Object object : cats) {
            if (object instanceof EntityOcelot && ((EntityOcelot) object).isSitting()) {
                return true;
            }
        }
        return false;
    }
}
