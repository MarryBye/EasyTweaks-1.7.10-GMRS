package com.marrybye.easytweaks.mixins;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.common.chest.ChestPartnerData;
import com.marrybye.easytweaks.common.chest.ChestRules;

/**
 * Provides the description-packet sync for EasyTweaks chest partners. TileEntityChest does not override the vanilla
 * methods, so injecting at the base class keeps the method names correctly remapped in production.
 */
@Mixin(TileEntity.class)
public class MixinTileEntity {

    @Inject(method = "getDescriptionPacket", at = @At("HEAD"), cancellable = true)
    private void easyTweaks$chestDescription(CallbackInfoReturnable<Packet> cir) {
        if (!((Object) this instanceof TileEntityChest) || !Config.isEnabled() || !Config.isChestsAllowAdjacent()) {
            return;
        }
        TileEntityChest chest = (TileEntityChest) (Object) this;
        NBTTagCompound tag = new NBTTagCompound();
        int side = ChestRules.getStoredSide(chest);
        if (side != 0) {
            tag.setInteger("EasyTweaksPartnerSide", side);
        }
        cir.setReturnValue(new S35PacketUpdateTileEntity(chest.xCoord, chest.yCoord, chest.zCoord, 0, tag));
    }

    @Inject(method = "onDataPacket", at = @At("HEAD"), cancellable = true, remap = false)
    private void easyTweaks$chestData(NetworkManager net, S35PacketUpdateTileEntity pkt, CallbackInfo ci) {
        if (!((Object) this instanceof TileEntityChest) || !Config.isEnabled() || !Config.isChestsAllowAdjacent()) {
            return;
        }
        TileEntityChest chest = (TileEntityChest) (Object) this;
        NBTTagCompound tag = pkt.func_148857_g();
        int side = tag != null && tag.hasKey("EasyTweaksPartnerSide") ? tag.getInteger("EasyTweaksPartnerSide") : 0;
        chest.adjacentChestXNeg = null;
        chest.adjacentChestXPos = null;
        chest.adjacentChestZNeg = null;
        chest.adjacentChestZPos = null;
        ((ChestPartnerData) (Object) chest).easyTweaks$setPendingPartnerSide(side);
        chest.adjacentChestChecked = false;
        if (chest.getWorldObj() != null) {
            ChestRules.refresh(chest);
        }
        ci.cancel();
    }
}
