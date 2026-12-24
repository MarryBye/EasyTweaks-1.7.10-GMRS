package com.marrybye.easytweaks.common;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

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
 *
 * <p>
 * On top of 26.4 one kind of mob may be kept from taking the whole cap, see {@link #hasFairShare}.
 */
public final class MobCap {

    private static final double RANGE_SQ = 128.0D * 128.0D;
    /** How far a kind of mob may exceed the share of the cap that its spawn weight gives it. */
    private static final double SHARE_FACTOR = 2.0D;

    /** Creature type of mobs that no vanilla category matches, taken from the biome spawn lists. */
    private static final Map<Class<?>, EnumCreatureType> LISTED_TYPES = new HashMap<>();

    // State of the current pass, which runs on the server thread. Other mods may add creature types.
    private static EnumCreatureType[] types = EnumCreatureType.values();
    /** Mobs around each player by type and position in {@code World.playerEntities}. */
    private static int[][] counts = new int[0][];
    /** Mobs in the whole world by type. */
    private static int[] totals = new int[0];
    /** Mobs around each player by class. */
    private static final Map<Class<?>, int[]> KINDS = new HashMap<>();
    /** Type of the spawn list in use, set by the last check of a position. */
    private static EnumCreatureType currentType;
    /** Entities already counted. The spawner appends new mobs to the entity list, so the rest of it is new. */
    private static int counted;

    private MobCap() {}

    /** Called before every pass of the natural spawner. */
    public static void beginPass(World world) {
        types = EnumCreatureType.values();
        counts = new int[types.length][world.playerEntities.size()];
        totals = new int[types.length];
        KINDS.clear();
        currentType = null;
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

    /** Remembers the spawn list the next mobs come from. */
    public static void setCurrentType(EnumCreatureType type) {
        currentType = type;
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

    /**
     * Whether a kind of mob still has room in its part of the cap. 26.4 has no such rule: there, too, the mobs that
     * live longest pile up, but its lists hold no mobs that stay by day, fly and hide where nothing else spawns. The
     * lists of a modpack do, and such a mob ends up with the whole cap.
     *
     * <p>
     * The part follows from the weight of the mob in the spawn list of the place, doubled, and always fits one full
     * pack. A mob that has the list to itself or shares it with one equal is therefore never limited.
     */
    @SuppressWarnings("unchecked")
    public static boolean hasFairShare(World world, Entity mob, float x, float y, float z) {
        if (currentType == null || !(world instanceof WorldServer server)) return true;
        int blockX = MathHelper.floor_float(x);
        int blockY = MathHelper.floor_float(y);
        int blockZ = MathHelper.floor_float(z);
        List<BiomeGenBase.SpawnListEntry> list = server.getChunkProvider()
            .getPossibleCreatures(currentType, blockX, blockY, blockZ);
        list = ForgeEventFactory.getPotentialSpawns(server, currentType, blockX, blockY, blockZ, list);
        if (list == null) list = Collections.emptyList();
        Class<?> kind = findKind(list, mob.getClass());
        // Another mod put the mob in the place of the one from the list and it has nothing in common with it.
        if (kind == null) return true;

        int total = 0;
        int weight = 0;
        int pack = 1;
        for (BiomeGenBase.SpawnListEntry entry : list) {
            total += entry.itemWeight;
            if (entry.entityClass != kind) continue;
            weight += entry.itemWeight;
            pack = Math.max(pack, entry.maxGroupCount);
        }
        int cap = currentType.getMaxNumberOfCreature();
        int limit = Math.max(pack, MathHelper.ceiling_double_int(cap * SHARE_FACTOR * weight / total));
        if (limit >= cap) return true;

        countNewEntities(world);
        List<EntityPlayer> players = world.playerEntities;
        int[] around = new int[players.size()];
        for (Map.Entry<Class<?>, int[]> entry : KINDS.entrySet()) {
            if (findKind(list, entry.getKey()) != kind) continue;
            for (int i = 0; i < around.length; i++) around[i] += entry.getValue()[i];
        }
        for (int i = 0; i < around.length; i++) {
            if (around[i] < limit && inRange(players.get(i), x, z)) return true;
        }
        return false;
    }

    /**
     * The entry of the list a mob belongs to: its own class or the closest parent. Variants that other mods swap in
     * for the mob of the list, such as a husk for a zombie, share its part.
     */
    private static Class<?> findKind(List<BiomeGenBase.SpawnListEntry> list, Class<?> mobClass) {
        Class<?> kind = null;
        for (BiomeGenBase.SpawnListEntry entry : list) {
            if (entry.entityClass.isAssignableFrom(mobClass)
                && (kind == null || kind.isAssignableFrom(entry.entityClass))) kind = entry.entityClass;
        }
        return kind;
    }

    @SuppressWarnings("unchecked")
    private static void countNewEntities(World world) {
        List<Entity> entities = world.loadedEntityList;
        List<EntityPlayer> players = world.playerEntities;
        for (; counted < entities.size(); counted++) {
            Entity entity = entities.get(counted);
            if (!(entity instanceof EntityLiving mob) || mob.isDead || isPersistent(mob)) continue;
            int[] kind = KINDS.computeIfAbsent(mob.getClass(), key -> new int[players.size()]);
            for (int i = 0; i < kind.length; i++) {
                if (inRange(players.get(i), mob.posX, mob.posZ)) kind[i]++;
            }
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
