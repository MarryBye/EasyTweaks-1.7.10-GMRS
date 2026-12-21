package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.marrybye.easytweaks.Config;

/**
 * Makes a broken chest minecart drop a chest minecart instead of an empty minecart. The separate chest drop from
 * {@link MixinEntityMinecartChest} is suppressed at the same time, so the whole chest minecart is returned to the
 * player.
 */
@Mixin(EntityMinecart.class)
public class MixinEntityMinecart {

    @ModifyVariable(method = "killMinecart", at = @At("STORE"), ordinal = 0)
    private ItemStack easyTweaks$dropChestMinecart(ItemStack original) {
        if (Config.isEnabled() && Config.isMinecartChestNoExtraChest()
            && (Object) this instanceof EntityMinecartChest) {
            return new ItemStack(Items.chest_minecart, original.stackSize);
        }
        return original;
    }
}
