package com.marrybye.easytweaks.mixins;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.chest.ChestPartnerData;
import com.marrybye.easytweaks.common.chest.ChestRules;

/**
 * Keeps the explicit EasyTweaks chest pair in tile entity state: persists the partner side in NBT, sends it to clients
 * through the tile entity description packet and replaces the vanilla "pair with every adjacent chest" check.
 */
@Mixin(TileEntityChest.class)
public class MixinTileEntityChest implements ChestPartnerData {

    @Unique
    private int easyTweaks$pendingPartnerSide;

    @Override
    public int easyTweaks$getPendingPartnerSide() {
        return easyTweaks$pendingPartnerSide;
    }

    @Override
    public void easyTweaks$setPendingPartnerSide(int side) {
        easyTweaks$pendingPartnerSide = side;
    }

    @Inject(method = "checkForAdjacentChests", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$refresh(CallbackInfo ci) {
        if (!Config.isEnabled() || !Config.isChestsAllowAdjacent()) {
            return;
        }

        TileEntityChest chest = (TileEntityChest) (Object) this;
        World world = chest.getWorldObj();

        // Recompute on the client every time the renderer or tick asks for it, otherwise a broken or replaced half can
        // leave stale links. The server keeps the cached check while links are valid.
        if (world != null && !world.isRemote && chest.adjacentChestChecked) {
            ci.cancel();
            return;
        }

        ChestRules.refresh(chest);
        ci.cancel();
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void easyTweaks$writePartner(NBTTagCompound tag, CallbackInfo ci) {
        if (!Config.isEnabled() || !Config.isChestsAllowAdjacent()) {
            return;
        }
        TileEntityChest chest = (TileEntityChest) (Object) this;
        int side = ChestRules.getStoredSide(chest);
        if (side != 0) {
            tag.setInteger("EasyTweaksPartnerSide", side);
        }
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void easyTweaks$readPartner(NBTTagCompound tag, CallbackInfo ci) {
        if (!Config.isEnabled() || !Config.isChestsAllowAdjacent()) {
            return;
        }
        TileEntityChest chest = (TileEntityChest) (Object) this;
        chest.adjacentChestXNeg = null;
        chest.adjacentChestXPos = null;
        chest.adjacentChestZNeg = null;
        chest.adjacentChestZPos = null;
        easyTweaks$pendingPartnerSide = tag.hasKey("EasyTweaksPartnerSide") ? tag.getInteger("EasyTweaksPartnerSide")
            : 0;
        chest.adjacentChestChecked = false;
    }
}
