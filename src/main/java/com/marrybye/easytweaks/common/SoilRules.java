package com.marrybye.easytweaks.common;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Soil checks shared by the sugar cane and vegetation mixins. 1.7.10 has no block tags, so the modern
 * {@code #supports_sugar_cane} and {@code #supports_vegetation} tags map to explicit vanilla blocks plus the
 * OreDictionary names modded soils commonly use.
 */
public final class SoilRules {

    private SoilRules() {}

    public static boolean isWaterAdjacent(World world, int x, int y, int z) {
        return isWater(world.getBlock(x - 1, y, z)) || isWater(world.getBlock(x + 1, y, z))
            || isWater(world.getBlock(x, y, z - 1))
            || isWater(world.getBlock(x, y, z + 1));
    }

    public static boolean isDirtLike(Block block, int meta) {
        return block == Blocks.mycelium || hasOreName(block, meta, "dirt", "grass");
    }

    public static boolean isSandLike(Block block, int meta) {
        return block == Blocks.sand || hasOreName(block, meta, "sand");
    }

    public static boolean isSugarCaneSoil(Block block, int meta) {
        return block == Blocks.grass || block == Blocks.dirt
            || block == Blocks.sand
            || block == Blocks.mycelium
            || isDirtLike(block, meta)
            || isSandLike(block, meta);
    }

    private static boolean isWater(Block block) {
        return block.getMaterial() == Material.water;
    }

    private static boolean hasOreName(Block block, int meta, String... names) {
        Item item = Item.getItemFromBlock(block);
        if (item == null) {
            return false;
        }

        ItemStack stack = new ItemStack(item, 1, meta);
        for (int id : OreDictionary.getOreIDs(stack)) {
            String oreName = OreDictionary.getOreName(id);
            for (String name : names) {
                if (name.equals(oreName)) {
                    return true;
                }
            }
        }
        return false;
    }
}
