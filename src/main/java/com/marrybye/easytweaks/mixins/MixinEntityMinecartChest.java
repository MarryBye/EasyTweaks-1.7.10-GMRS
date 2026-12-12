package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.easytweaks.Config;

/** Removes the extra chest that a broken chest minecart drops, matching 1.19 and later. */
@Mixin(EntityMinecartChest.class)
public class MixinEntityMinecartChest {

    @Redirect(
        method = "killMinecart",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartChest;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private static EntityItem easyTweaks$noExtraChest(EntityMinecartChest minecart, Item item, int size, float offset) {
        if (Config.enabled && Config.minecartChestNoExtraChest) {
            return null;
        }
        return minecart.func_145778_a(item, size, offset);
    }
}
