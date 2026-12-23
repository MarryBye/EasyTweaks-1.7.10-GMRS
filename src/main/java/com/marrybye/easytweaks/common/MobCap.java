package com.marrybye.easytweaks.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * 26.4 {@code LocalMobCapCalculator} for the natural spawner of 1.7.10.
 *
 * <p>
 * 1.7.10 compares the mob cap with the world once per pass and then spawns packs in every chunk around the players, so
 * a single pass may overshoot the cap many times over. 26.4 checks the cap around the players again for every chunk: a
 * spawn needs one player within 128 blocks who still has less than the cap of that mob category around them.
 *
 * <p>
 * Only the natural spawner asks this class. Mob spawner blocks, spawn eggs, raids and other direct spawns are never
 * refused, although the mobs they leave behind count towards the cap as in 26.4.
 */
public final class MobCap {

    private static final double RANGE_SQ = 128.0D * 128.0D;

    /** Creature type of mobs that no vanilla category matches, taken from the biome spawn lists. */
    private static final Map<Class<?>, EnumCreatureType> LISTED_TYPES = new HashMap<>();

    // State of the current pass, which runs on the server thread. Other mods may add creature types.
    private static EnumCreatureType[] types = EnumCreatureType.values();
    /** Mobs around each player by type and position in {@code World.playerEntities}. */
    private static int[][] counts = new int[0][];
    /** Mobs in the whole world by type. */
    private static int[] totals = new int[0];
    /** Entities already counted. The spawner appends new mobs to the entity list, so the rest of it is new. */
    private static int counted;

    private MobCap() {}

    /** Called before every pass of the natural spawner. */
    public static void beginPass(World world) {
        types = EnumCreatureType.values();
        counts = new int[types.length][world.playerEntities.size()];
        totals = new int[types.length];
        counted = 0;
    }

    /**
     * Mobs of a type that count towards the cap of the whole world, which grows with the area the players load. It is
     * out of reach when every player is surrounded by a full cap, so that the spawner skips the type.
     */
    public static int countInWorld(World world, EnumCreatureType type) {
        countNewEntities(world);
        for (int count : counts[type.ordinal()]) {
            if (count < type.getMaxNumberOfCreature()) return totals[type.ordinal()];
        }
        return Integer.MAX_VALUE;
    }

    /** Whether the natural spawner may place one more mob of this type at the given column. */
    @SuppressWarnings("unchecked")
    public static boolean canSpawn(World world, EnumCreatureType type, double x, double z) {
        countNewEntities(world);
        List<EntityPlayer> players = world.playerEntities;
        int[] around = counts[type.ordinal()];
        for (int i = 0; i < around.length; i++) {
            if (around[i] < type.getMaxNumberOfCreature() && inRange(players.get(i), x, z)) return true;
        }
        return false;
    }

    /**
     * Whether there is room for a mob the spawner has picked. Some mods list hostile mobs among the animals or bats:
     * they need room under the cap of monsters, whatever list they come from.
     */
    public static boolean canSpawn(World world, Entity mob, double x, double z) {
        return !isHostile(mob) || canSpawn(world, EnumCreatureType.monster, x, z);
    }

    @SuppressWarnings("unchecked")
    private static void countNewEntities(World world) {
        List<Entity> entities = world.loadedEntityList;
        List<EntityPlayer> players = world.playerEntities;
        for (; counted < entities.size(); counted++) {
            Entity entity = entities.get(counted);
            if (!(entity instanceof EntityLiving mob) || mob.isDead || isPersistent(mob)) continue;
            for (EnumCreatureType type : types) {
                if (!isOfType(mob, type)) continue;
                totals[type.ordinal()]++;
                int[] around = counts[type.ordinal()];
                for (int i = 0; i < around.length; i++) {
                    if (inRange(players.get(i), mob.posX, mob.posZ)) around[i]++;
                }
            }
        }
    }

    /** 26.4 leaves these mobs out: named or equipped by a player, riding something or on a lead. */
    private static boolean isPersistent(EntityLiving mob) {
        return mob.isNoDespawnRequired() || mob.ridingEntity != null || mob.getLeashed();
    }

    private static boolean isHostile(Entity mob) {
        return mob.isCreatureType(EnumCreatureType.monster, true);
    }

    private static boolean isOfType(EntityLiving mob, EnumCreatureType type) {
        // A mob has one category in 26.4: a hostile bat is a monster and takes no place of the bats.
        if (type.getPeacefulCreature() && isHostile(mob)) return false;
        if (mob.isCreatureType(type, true)) return true;
        // Some mods list mobs that belong to no vanilla category. Without this they would have no cap at all.
        Class<?> mobClass = mob.getClass();
        if (!LISTED_TYPES.containsKey(mobClass)) LISTED_TYPES.put(mobClass, findListedType(mob));
        return LISTED_TYPES.get(mobClass) == type;
    }

    @SuppressWarnings("unchecked")
    private static EnumCreatureType findListedType(Entity entity) {
        for (EnumCreatureType candidate : types) {
            // Without the spawn count flag: a mob may exclude itself from its category on purpose.
            if (entity.isCreatureType(candidate, false)) return null;
        }
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            for (EnumCreatureType candidate : types) {
                List<BiomeGenBase.SpawnListEntry> entries = biome.getSpawnableList(candidate);
                if (entries == null) continue;
                for (BiomeGenBase.SpawnListEntry entry : entries) {
                    if (entry.entityClass == entity.getClass()) return candidate;
                }
            }
        }
        return null;
    }

    private static boolean inRange(EntityPlayer player, double x, double z) {
        double dx = player.posX - x;
        double dz = player.posZ - z;
        return dx * dx + dz * dz < RANGE_SQ;
    }
}
