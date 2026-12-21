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

import com.marrybye.easytweaks.Config;

/**
 * Explicit large chest pairing for 1.7.10. Vanilla pairs a chest with every adjacent chest of the same block, which is
 * why the game refuses to place two single chests side by side. EasyTweaks keeps the pairing in the tile entity but
 * only
 * links two chests that face the same way, sit on the left/right axis and are not already part of another pair.
 *
 * <p>
 * Pairing is sticky: a chest that already has a valid partner keeps it. Placing a third chest next to a large chest
 * must never dissolve the existing pair, otherwise the renderer (which draws only the negative-side half) and the
 * bounds (which use the same links) disagree and parts of the chest become invisible.
 */
public final class ChestRules {

    /** Metadata bit stored on a chest that was placed while sneaking. The low three bits stay the vanilla facing. */
    public static final int FORCED_SINGLE = 8;

    private ChestRules() {}

    public static int facing(int meta) {
        return meta & 7;
    }

    private static boolean isForcedSingle(int meta) {
        return (meta & FORCED_SINGLE) != 0;
    }

    /** Recomputes the partner links for one chest. At most one partner is allowed and triples stay single. */
    public static void refresh(TileEntityChest chest) {
        World world = chest.getWorldObj();
        if (world == null) {
            chest.adjacentChestChecked = false;
            return;
        }

        chest.adjacentChestChecked = true;

        int meta = world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord);
        int facing = facing(meta);
        if (isForcedSingle(meta) || facing < 2 || facing > 5) {
            clearLinks(chest);
            return;
        }

        boolean xAxis = facing == 2 || facing == 3;

        // Keep an existing pair. A third chest placed next to a large chest must not dissolve the pair.
        TileEntityChest existing = existingPartner(chest, xAxis, facing);
        if (existing != null) {
            linkPair(chest, existing);
            return;
        }

        clearLinks(chest);

        TileEntityChest negative = candidate(chest, xAxis ? -1 : 0, xAxis ? 0 : -1);
        TileEntityChest positive = candidate(chest, xAxis ? 1 : 0, xAxis ? 0 : 1);

        boolean negativeAvailable = negative != null && !hasOtherCandidate(negative, chest);
        boolean positiveAvailable = positive != null && !hasOtherCandidate(positive, chest);
        if (negativeAvailable == positiveAvailable) {
            // Both sides are occupied or neither is: keep the chest single, like a modern triple chest.
            return;
        }

        linkPair(chest, negativeAvailable ? negative : positive);
    }

    /** Returns the side of the block that should extend its bounds, or 0 for a single chest. */
    public static int boundsSide(TileEntityChest chest) {
        chest.checkForAdjacentChests();
        TileEntityChest partner = partner(chest);
        if (partner == null) {
            return 0;
        }
        if (partner.xCoord < chest.xCoord) {
            return 3;
        }
        if (partner.xCoord > chest.xCoord) {
            return 4;
        }
        if (partner.zCoord < chest.zCoord) {
            return 1;
        }
        if (partner.zCoord > chest.zCoord) {
            return 2;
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
        // Opening or reading the chest always uses the current blocks, even if a neighbour update was missed.
        refresh(chest);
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

    /** Returns the valid current partner, or null. Fields that no longer point at a real chest are ignored. */
    private static TileEntityChest partner(TileEntityChest chest) {
        World world = chest.getWorldObj();
        if (world == null) {
            return null;
        }

        int facing = facing(world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord));
        if (facing < 2 || facing > 5) {
            return null;
        }
        return existingPartner(chest, facing == 2 || facing == 3, facing);
    }

    /**
     * A partner is "existing" when one of the two merge-axis links is already set and the block at that side is still a
     * same-facing chest. This is deliberately based on the side, not on the old tile entity object: replacing one half
     * of a large chest must be able to repair the pair.
     */
    private static TileEntityChest existingPartner(TileEntityChest chest, boolean xAxis, int facing) {
        if (xAxis) {
            if (chest.adjacentChestXNeg != null) {
                TileEntityChest partner = validPartnerAt(chest, -1, 0, facing);
                if (partner != null) {
                    return partner;
                }
            }
            if (chest.adjacentChestXPos != null) {
                TileEntityChest partner = validPartnerAt(chest, 1, 0, facing);
                if (partner != null) {
                    return partner;
                }
            }
        } else {
            if (chest.adjacentChestZNeg != null) {
                TileEntityChest partner = validPartnerAt(chest, 0, -1, facing);
                if (partner != null) {
                    return partner;
                }
            }
            if (chest.adjacentChestZPos != null) {
                TileEntityChest partner = validPartnerAt(chest, 0, 1, facing);
                if (partner != null) {
                    return partner;
                }
            }
        }
        return null;
    }

    private static TileEntityChest candidate(TileEntityChest chest, int dx, int dz) {
        World world = chest.getWorldObj();
        if (world == null) {
            return null;
        }

        int facing = facing(world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord));
        if (facing < 2 || facing > 5) {
            return null;
        }
        return validPartnerAt(chest, dx, dz, facing);
    }

    private static TileEntityChest validPartnerAt(TileEntityChest chest, int dx, int dz, int facing) {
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

        int otherMeta = world.getBlockMetadata(x, y, z);
        if (facing(otherMeta) != facing || isForcedSingle(otherMeta)) {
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
        TileEntityChest existing = existingPartner(candidate, xAxis, facing);
        if (existing == exclude) {
            // The candidate already keeps this exact pair; a third chest must not break it.
            return false;
        }
        if (existing != null) {
            return true;
        }

        TileEntityChest negative = candidate(candidate, xAxis ? -1 : 0, xAxis ? 0 : -1);
        TileEntityChest positive = candidate(candidate, xAxis ? 1 : 0, xAxis ? 0 : 1);
        return (negative != null && negative != exclude) || (positive != null && positive != exclude);
    }

    private static void linkPair(TileEntityChest chest, TileEntityChest partner) {
        clearLinks(chest);
        clearLinks(partner);

        int dx = partner.xCoord - chest.xCoord;
        int dz = partner.zCoord - chest.zCoord;
        if (dx == -1) {
            chest.adjacentChestXNeg = partner;
            partner.adjacentChestXPos = chest;
        } else if (dx == 1) {
            chest.adjacentChestXPos = partner;
            partner.adjacentChestXNeg = chest;
        } else if (dz == -1) {
            chest.adjacentChestZNeg = partner;
            partner.adjacentChestZPos = chest;
        } else if (dz == 1) {
            chest.adjacentChestZPos = partner;
            partner.adjacentChestZNeg = chest;
        }

        partner.adjacentChestChecked = true;
        Config.debug(
            "Linked chest at ({}, {}, {}) with ({}, {}, {})",
            chest.xCoord,
            chest.yCoord,
            chest.zCoord,
            partner.xCoord,
            partner.yCoord,
            partner.zCoord);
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
