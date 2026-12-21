package com.marrybye.easytweaks.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Soil checks shared by the sugar cane and vegetation rules. 1.7.10 has no block tags, so the modern
 * {@code #supports_sugar_cane} and {@code #supports_vegetation} tags map to explicit vanilla blocks plus the
 * OreDictionary names modded soils commonly use.
 */
public final class SoilRules {

    private static final int FLAG_DIRT_OR_GRASS = 1;
    private static final int FLAG_SAND = 2;

    /** Cache keyed by block registry id and metadata; the boolean result flags avoid OreDictionary on the hot path. */
    private static final Map<Long, Integer> ORE_FLAGS = new ConcurrentHashMap<>();

    private static volatile boolean oreIdsResolved;
    private static int dirtOreId = -1;
    private static int grassOreId = -1;
    private static int sandOreId = -1;

    private SoilRules() {}

    public static boolean isWaterAdjacent(IBlockAccess world, int x, int y, int z) {
        return isWater(world.getBlock(x - 1, y, z)) || isWater(world.getBlock(x + 1, y, z))
            || isWater(world.getBlock(x, y, z - 1))
            || isWater(world.getBlock(x, y, z + 1));
    }

    public static boolean isDirtLike(Block block, int meta) {
        return block == Blocks.mycelium || (oreFlags(block, meta) & FLAG_DIRT_OR_GRASS) != 0;
    }

    public static boolean isSandLike(Block block, int meta) {
        return block == Blocks.sand || (oreFlags(block, meta) & FLAG_SAND) != 0;
    }

    public static boolean isSugarCaneSoil(Block block, int meta) {
        return block == Blocks.grass || block == Blocks.dirt || isDirtLike(block, meta) || isSandLike(block, meta);
    }

    private static boolean isWater(Block block) {
        return block.getMaterial() == Material.water;
    }

    private static int oreFlags(Block block, int meta) {
        long key = ((long) Block.getIdFromBlock(block) << 32) | (meta & 0xFFFFFFFFL);
        Integer cached = ORE_FLAGS.get(key);
        if (cached != null) {
            return cached;
        }

        int flags = computeOreFlags(block, meta);
        ORE_FLAGS.put(key, flags);
        return flags;
    }

    private static int computeOreFlags(Block block, int meta) {
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return 0;
        }

        resolveOreIds();
        int flags = 0;
        int[] ids = OreDictionary.getOreIDs(new ItemStack(item, 1, meta));
        for (int id : ids) {
            if (id == dirtOreId || id == grassOreId) {
                flags |= FLAG_DIRT_OR_GRASS;
            }
            if (id == sandOreId) {
                flags |= FLAG_SAND;
            }
        }
        return flags;
    }

    private static void resolveOreIds() {
        if (oreIdsResolved) {
            return;
        }
        synchronized (SoilRules.class) {
            if (oreIdsResolved) {
                return;
            }
            dirtOreId = lookupOreId("dirt");
            grassOreId = lookupOreId("grass");
            sandOreId = lookupOreId("sand");
            oreIdsResolved = true;
        }
    }

    private static int lookupOreId(String name) {
        return OreDictionary.doesOreNameExist(name) ? OreDictionary.getOreID(name) : -1;
    }
}
