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
 * why the game refuses to place two single chests side by side. EasyTweaks keeps the pairing explicitly in the tile
 * entity: two chests merge only when they face the same way, sit on the left/right axis and the neighbour is still a
 * single chest. The partner side is saved in NBT and sent to clients through the tile entity description packet, so
 * pairs and adjacent large chests survive chunk reloads and stay in sync.
 */
public final class ChestRules {

    private static final int SIDE_NONE = 0;
    private static final int SIDE_X_NEG = 1;
    private static final int SIDE_X_POS = 2;
    private static final int SIDE_Z_NEG = 3;
    private static final int SIDE_Z_POS = 4;
    private static final String PARTNER_TAG = "EasyTweaksPartnerSide";

    private ChestRules() {}

    public static int facing(int meta) {
        return meta & 7;
    }

    /** Recomputes the partner links for one chest from its saved/synced partner side and the surrounding blocks. */
    public static void refresh(TileEntityChest chest) {
        World world = chest.getWorldObj();
        if (world == null) {
            chest.adjacentChestChecked = false;
            return;
        }

        int meta = world.getBlockMetadata(chest.xCoord, chest.yCoord, chest.zCoord);
        int facing = facing(meta);
        if (facing < 2 || facing > 5) {
            resetToSingle(chest, world);
            chest.adjacentChestChecked = true;
            return;
        }

        boolean xAxis = facing == 2 || facing == 3;
        TileEntityChest existing = existingPartner(chest, xAxis, facing);
        if (existing != null) {
            clearPending(chest);
            linkPair(chest, existing);
            chest.adjacentChestChecked = true;
            return;
        }

        int pending = getPendingSide(chest);
        if (pending != SIDE_NONE) {
            int nx = chest.xCoord + dx(pending);
            int nz = chest.zCoord + dz(pending);
            if (!world.blockExists(nx, chest.yCoord, nz)) {
                // The partner chunk is not loaded yet. Keep the pending side and retry on the next refresh.
                chest.adjacentChestChecked = false;
                return;
            }
            TileEntityChest candidate = validPartnerAt(chest, dx(pending), dz(pending), facing);
            if (candidate != null) {
                clearPending(chest);
                linkPair(chest, candidate);
                chest.adjacentChestChecked = true;
                return;
            }
            clearPending(chest);
        }

        resetToSingle(chest, world);
        chest.adjacentChestChecked = true;
    }

    /**
     * Called on the server when a player places a chest. The new chest pairs with the clockwise (left) single
     * neighbour first, then the counter-clockwise one, matching modern placement priority. Sneaking leaves the new
     * chest single for this placement without permanently blocking it from pairing later.
     */
    public static void onChestPlaced(World world, TileEntityChest chest, int facing, boolean sneaking) {
        clearLinks(chest);
        clearPending(chest);
        chest.adjacentChestChecked = true;
        if (sneaking) {
            return;
        }

        TileEntityChest partner = placementPartner(world, chest, facing);
        if (partner != null) {
            linkPair(chest, partner);
        } else if (!world.isRemote) {
            world.markBlockForUpdate(chest.xCoord, chest.yCoord, chest.zCoord);
        }
    }

    /** Returns the side of the block that should extend its bounds, or 0 for a single chest. */
    public static int boundsSide(TileEntityChest chest) {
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

    /** Returns true when the chest currently has a valid partner. */
    public static boolean hasPartner(TileEntityChest chest) {
        return partner(chest) != null;
    }

    /** Side code persisted in NBT and sent in the description packet (0 for a single chest). */
    public static int getStoredSide(TileEntityChest chest) {
        int side = linkedSide(chest);
        return side != SIDE_NONE ? side : getPendingSide(chest);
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
        if (!(block instanceof BlockChest) || block != ownBlock) {
            return null;
        }

        int otherMeta = world.getBlockMetadata(x, y, z);
        if (facing(otherMeta) != facing) {
            return null;
        }

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            return null;
        }
        return (TileEntityChest) tileEntity;
    }

    private static TileEntityChest placementPartner(World world, TileEntityChest chest, int facing) {
        int leftDx = 0;
        int leftDz = 0;
        int rightDx = 0;
        int rightDz = 0;
        switch (facing) {
            case 2:
                leftDx = 1;
                rightDx = -1;
                break;
            case 3:
                leftDx = -1;
                rightDx = 1;
                break;
            case 4:
                leftDz = -1;
                rightDz = 1;
                break;
            case 5:
                leftDz = 1;
                rightDz = -1;
                break;
            default:
                return null;
        }

        TileEntityChest left = placementCandidate(world, chest, leftDx, leftDz, facing);
        if (left != null) {
            return left;
        }
        return placementCandidate(world, chest, rightDx, rightDz, facing);
    }

    private static TileEntityChest placementCandidate(World world, TileEntityChest chest, int dx, int dz, int facing) {
        int x = chest.xCoord + dx;
        int y = chest.yCoord;
        int z = chest.zCoord + dz;
        Block ownBlock = world.getBlock(chest.xCoord, y, chest.zCoord);
        if (world.getBlock(x, y, z) != ownBlock) {
            return null;
        }

        int otherMeta = world.getBlockMetadata(x, y, z);
        if (facing(otherMeta) != facing) {
            return null;
        }

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityChest)) {
            return null;
        }
        TileEntityChest candidate = (TileEntityChest) tileEntity;
        if (hasPartner(candidate) || getPendingSide(candidate) != SIDE_NONE) {
            return null;
        }
        return candidate;
    }

    private static void resetToSingle(TileEntityChest chest, World world) {
        boolean changed = linkedSide(chest) != SIDE_NONE;
        clearPending(chest);
        if (changed) {
            clearLinks(chest);
            if (!world.isRemote) {
                world.markBlockForUpdate(chest.xCoord, chest.yCoord, chest.zCoord);
            }
        }
    }

    private static void linkPair(TileEntityChest chest, TileEntityChest partner) {
        boolean changed = !isLinkedTo(chest, partner) || !isLinkedTo(partner, chest);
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

        chest.adjacentChestChecked = true;
        partner.adjacentChestChecked = true;
        if (changed) {
            Config.debug(
                "Linked chest at ({}, {}, {}) with ({}, {}, {})",
                chest.xCoord,
                chest.yCoord,
                chest.zCoord,
                partner.xCoord,
                partner.yCoord,
                partner.zCoord);
            World world = chest.getWorldObj();
            if (world != null && !world.isRemote) {
                world.markBlockForUpdate(chest.xCoord, chest.yCoord, chest.zCoord);
                world.markBlockForUpdate(partner.xCoord, partner.yCoord, partner.zCoord);
            }
        }
    }

    private static boolean isLinkedTo(TileEntityChest chest, TileEntityChest partner) {
        int dx = partner.xCoord - chest.xCoord;
        int dz = partner.zCoord - chest.zCoord;
        if (dx == -1) {
            return chest.adjacentChestXNeg == partner;
        }
        if (dx == 1) {
            return chest.adjacentChestXPos == partner;
        }
        if (dz == -1) {
            return chest.adjacentChestZNeg == partner;
        }
        if (dz == 1) {
            return chest.adjacentChestZPos == partner;
        }
        return false;
    }

    private static int linkedSide(TileEntityChest chest) {
        if (chest.adjacentChestXNeg != null) {
            return SIDE_X_NEG;
        }
        if (chest.adjacentChestXPos != null) {
            return SIDE_X_POS;
        }
        if (chest.adjacentChestZNeg != null) {
            return SIDE_Z_NEG;
        }
        if (chest.adjacentChestZPos != null) {
            return SIDE_Z_POS;
        }
        return SIDE_NONE;
    }

    private static int getPendingSide(TileEntityChest chest) {
        return ((ChestPartnerData) (Object) chest).easyTweaks$getPendingPartnerSide();
    }

    private static void clearPending(TileEntityChest chest) {
        if (getPendingSide(chest) != SIDE_NONE) {
            ((ChestPartnerData) (Object) chest).easyTweaks$setPendingPartnerSide(SIDE_NONE);
        }
    }

    private static int dx(int side) {
        if (side == SIDE_X_NEG) {
            return -1;
        }
        if (side == SIDE_X_POS) {
            return 1;
        }
        return 0;
    }

    private static int dz(int side) {
        if (side == SIDE_Z_NEG) {
            return -1;
        }
        if (side == SIDE_Z_POS) {
            return 1;
        }
        return 0;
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
