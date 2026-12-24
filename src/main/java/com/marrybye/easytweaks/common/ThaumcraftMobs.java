package com.marrybye.easytweaks.common;

import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import com.marrybye.easytweaks.Config;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Brings the champions and the furious zombie of Thaumcraft 4 closer to ordinary mobs.
 *
 * <p>
 * A champion has 30 extra health and three times the damage, and the Mighty kind multiplies that by four more: on Hard
 * such a zombie kills a player in full iron armour with one hit. The furious zombie of dark nodes has 60 health and
 * hits harder every time it is hurt.
 *
 * <p>
 * Thaumcraft is not a dependency, so its attribute modifiers are found by their ids. Bosses keep everything, and so do
 * champions that never despawn, like the guards of the key rooms in the Outer Lands.
 */
public final class ThaumcraftMobs {

    private static final UUID CHAMPION_HEALTH = UUID.fromString("a62bef38-48cc-42a6-ac5e-ef913841c4fd");
    private static final UUID CHAMPION_DAMAGE = UUID.fromString("a340d2db-d881-4c25-ac62-f0ad14cd63b0");
    private static final UUID MIGHTY_DAMAGE = UUID.fromString("7163897f-07f5-49b3-9ce4-b74beb83d2d3");
    private static final double CHAMPION_HEALTH_BONUS = 10.0D;
    private static final double CHAMPION_DAMAGE_BONUS = 0.25D;
    private static final double MIGHTY_DAMAGE_BONUS = 0.5D;

    private static final String FURIOUS_ZOMBIE = "thaumcraft.common.entities.monster.EntityGiantBrainyZombie";
    /** The zombie sets the base value of its damage on every tick, so only a modifier can lower it. */
    private static final AttributeModifier FURIOUS_HEALTH = new AttributeModifier(
        UUID.fromString("3f0f7c1e-52a4-4f1b-9d0c-6e2b7a8c1d55"),
        "EasyTweaks furious zombie health",
        -0.5D,
        2);
    private static final AttributeModifier FURIOUS_DAMAGE = new AttributeModifier(
        UUID.fromString("b8b1d1f2-0c7e-4a59-8a3e-14d9c5f6e2a7"),
        "EasyTweaks furious zombie damage",
        -0.6D,
        2);

    /** Runs after Thaumcraft, which picks its champions in the same event. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !Config.isSofterThaumcraftMobs()
            || !(event.entity instanceof EntityMob mob)
            || mob instanceof IBossDisplayData
            || mob.isNoDespawnRequired()) return;
        IAttributeInstance health = mob.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        IAttributeInstance damage = mob.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        lower(health, CHAMPION_HEALTH, CHAMPION_HEALTH_BONUS);
        lower(damage, CHAMPION_DAMAGE, CHAMPION_DAMAGE_BONUS);
        lower(damage, MIGHTY_DAMAGE, MIGHTY_DAMAGE_BONUS);
        if (mob.getClass()
            .getName()
            .equals(FURIOUS_ZOMBIE)) {
            add(health, FURIOUS_HEALTH);
            add(damage, FURIOUS_DAMAGE);
        }
        trimHealth(mob);
    }

    private static void lower(IAttributeInstance attribute, UUID id, double limit) {
        AttributeModifier modifier = attribute.getModifier(id);
        if (modifier == null || modifier.getAmount() <= limit) return;
        attribute.removeModifier(modifier);
        attribute.applyModifier(new AttributeModifier(id, modifier.getName(), limit, modifier.getOperation()));
    }

    private static void add(IAttributeInstance attribute, AttributeModifier modifier) {
        if (attribute.getModifier(modifier.getID()) == null) attribute.applyModifier(modifier);
    }

    private static void trimHealth(EntityLivingBase mob) {
        if (mob.getHealth() > mob.getMaxHealth()) mob.setHealth(mob.getMaxHealth());
    }
}
