package com.marrybye.easytweaks.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockReed;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.SoilRules;

/** Extends sugar cane to mycelium and to modded soils registered in the OreDictionary as dirt or sand. */
@Mixin(BlockReed.class)
public class MixinBlockReed {

    @Inject(method = "canPlaceBlockAt", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$allowSoils(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.enabled || !Config.sugarCaneAnySoil) {
            return;
        }

        Block soil = world.getBlock(x, y - 1, z);
        if (soil == Blocks.reeds) {
            cir.setReturnValue(true);
            return;
        }

        if (soil.canSustainPlant(world, x, y - 1, z, ForgeDirection.UP, (IPlantable) (Object) this)) {
            cir.setReturnValue(true);
            return;
        }

        if (SoilRules.isSugarCaneSoil(soil, world.getBlockMetadata(x, y - 1, z))
            && SoilRules.isWaterAdjacent(world, x, y - 1, z)) {
            cir.setReturnValue(true);
        }
    }
}
