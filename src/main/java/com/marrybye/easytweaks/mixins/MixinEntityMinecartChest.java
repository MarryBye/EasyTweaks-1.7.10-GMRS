package com.marrybye.easytweaks.mixins;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.easytweaks.Config;

/** Removes the extra chest that a broken chest minecart used to drop next to the standalone minecart item. */
@Mixin(EntityMinecartChest.class)
public class MixinEntityMinecartChest {

    @Redirect(
        method = "killMinecart",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartChest;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private EntityItem easyTweaks$noExtraChest(EntityMinecartChest minecart, Item item, int size, float offset) {
        if (Config.isEnabled() && Config.isMinecartChestNoExtraChest()) {
            return null;
        }
        return minecart.func_145778_a(item, size, offset);
    }
}
