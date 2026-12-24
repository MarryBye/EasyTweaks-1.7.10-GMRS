package com.marrybye.easytweaks;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Single Forge configuration facade for EasyTweaks. Values are read once during preInit and written back by the in-game
 * configuration screen.
 *
 * <p>
 * Gameplay code must query the effective getters ({@link #isEnabled()}, {@link #isChestsAllowAdjacent()} and so on)
 * instead of reading the local fields directly. On a dedicated server the server sends its gameplay flags to the
 * client when the player joins; the client then uses those effective values for the session while keeping its own
 * local configuration file untouched. The override is cleared when the client disconnects.
 */
public final class Config {

    private static final String GENERAL = "general";
    private static final String CHESTS = "chests";
    private static final String PLANTS = "plants";
    private static final String BLOCKS = "blocks";
    private static final String PLACEMENT = "placement";
    private static final String ENTITIES = "entities";

    private static final String ENABLED_COMMENT = "Master switch for EasyTweaks.";
    private static final String DEBUG_COMMENT = "Write diagnostic messages to the log (off by default).";
    private static final String CHESTS_ALLOW_ADJACENT_COMMENT = "Allow chests to be placed next to any chest, not only when they form a valid large chest.";
    private static final String CHESTS_SNEAK_COMMENT = "Sneaking while placing a chest keeps the new chest single, like modern Minecraft. Works only while chestsAllowAdjacent is enabled.";
    private static final String SUGAR_CANE_COMMENT = "Sugar cane may be placed on mycelium and on OreDictionary dirt and sand soils.";
    private static final String VEGETATION_COMMENT = "Flowers, saplings and tall grass may be placed on mycelium and OreDictionary dirt soils.";
    private static final String CACTUS_COMMENT = "Cactus no longer breaks when a solid block is placed next to it.";
    private static final String LEAVES_COMMENT = "Biomes O' Plenty leaves survive up to six blocks from a log, like modern leaves, so wide crowns do not fall apart.";
    private static final String TRAPDOOR_COMMENT = "Trapdoors stay in place when the block they are attached to is removed.";
    private static final String DOORS_COMMENT = "Doors may be placed by clicking a side face instead of only the top face.";
    private static final String BEDS_COMMENT = "Beds may be placed by clicking a side face instead of only the top face.";
    private static final String BEDS_SUPPORT_COMMENT = "Require a solid block below both bed halves. Off matches modern floating beds.";
    private static final String BOATS_COMMENT = "Boats stop on landing instead of breaking into planks and sticks.";
    private static final String MINECART_COMMENT = "Breaking a minecart with chest drops one chest minecart with its contents, not a minecart plus a separate chest.";
    private static final String MOB_CAP_COMMENT = "Natural spawning checks the mob cap around the players for every chunk, like modern Minecraft, instead of once per pass. Applies to every mob type. Spawner blocks and raids are not affected.";

    private static final String FAIR_SHARE_COMMENT = "One kind of mob takes at most twice the part of the mob cap that its spawn weight gives it, so mobs of one mod cannot crowd out all others. Needs modernMobCap. Spawner blocks, raids and zombie sieges are not affected.";

    private static final String SOFTER_THAUMCRAFT_COMMENT = "Champions of Thaumcraft get 10 extra health instead of 30 and up to twice the damage instead of 3 to 12 times. The furious zombie of dark nodes has half its health and less than half its damage. Bosses and mobs that never despawn keep their strength.";

    private static final String INFINITE_POTIONS_COMMENT = "Very long potion effects never run out and show the infinity sign, like infinite effects of modern Minecraft. Off keeps the countdown.";
    private static final String INFINITE_POTION_HOURS_COMMENT = "Potion effects of at least this many hours are infinite. Needs infinitePotions. Use the same value on the server and the client.";

    private static final int BIT_ENABLED = 1 << 0;
    private static final int BIT_CHESTS_ALLOW_ADJACENT = 1 << 1;
    private static final int BIT_CHESTS_SNEAK = 1 << 2;
    private static final int BIT_SUGAR_CANE = 1 << 3;
    private static final int BIT_VEGETATION = 1 << 4;
    private static final int BIT_CACTUS = 1 << 5;
    private static final int BIT_TRAPDOOR = 1 << 6;
    private static final int BIT_DOORS = 1 << 7;
    private static final int BIT_BEDS_FROM_SIDE = 1 << 8;
    private static final int BIT_BEDS_NEED_SUPPORT = 1 << 9;
    private static final int BIT_BOATS = 1 << 10;
    private static final int BIT_MINECART = 1 << 11;
    private static final int BIT_LEAVES = 1 << 12;
    private static final int SYNC_MASK = (1 << 13) - 1;

    private static Configuration configuration;
    /** Bit mask sent by a dedicated server, or -1 when no server override is active. */
    private static int serverMask = -1;

    // Local, file-backed values. Gameplay code must use the effective getters below so a server override applies.

    /** Master switch for every tweak in the mod. */
    public static boolean enabled = true;
    /** Write diagnostic messages to the log (off by default). */
    public static boolean debugLogging = false;

    // Chests
    /** Allow chests to be placed next to any chest, not only when they form a valid large chest. */
    public static boolean chestsAllowAdjacent = true;
    /**
     * Sneaking while placing a chest keeps the new chest single, like modern Minecraft. Works only with
     * chestsAllowAdjacent.
     */
    public static boolean chestsSneakToSeparate = true;

    // Plants
    /** Sugar cane may be placed on mycelium and on OreDictionary dirt and sand soils. */
    public static boolean sugarCaneAnySoil = true;
    /** Flowers, saplings and tall grass may be placed on mycelium and OreDictionary dirt soils. */
    public static boolean vegetationAnySoil = true;
    /** Cactus no longer breaks when a solid block is placed next to it. */
    public static boolean cactusIgnoresNeighbors = true;
    /** Biomes O' Plenty leaves survive up to six blocks from a log, like modern leaves. */
    public static boolean leavesModernDecay = true;

    // Blocks
    /** Trapdoors stay in place when the block they are attached to is removed. */
    public static boolean trapdoorsStayWithoutSupport = true;

    // Placement
    /** Doors may be placed by clicking a side face instead of only the top face. */
    public static boolean doorsFromSide = true;
    /** Beds may be placed by clicking a side face instead of only the top face. */
    public static boolean bedsFromSide = true;
    /** Keep the 1.7.10 requirement of a solid block below both bed halves. Off matches modern floating beds. */
    public static boolean bedsNeedSupport = false;

    // Entities
    /** Boats stop on landing instead of breaking into planks and sticks. */
    public static boolean boatsDontCrash = true;
    /**
     * Breaking a minecart with chest drops one chest minecart with its contents, not a minecart plus a separate chest.
     */
    public static boolean minecartChestNoExtraChest = true;
    /** Natural spawning checks the mob cap around the players for every chunk instead of once per pass. */
    public static boolean modernMobCap = true;
    /** One kind of mob cannot take the whole mob cap. Needs modernMobCap. */
    public static boolean fairMobShare = true;
    /** Champions and furious zombies of Thaumcraft are closer to ordinary mobs. */
    public static boolean softerThaumcraftMobs = true;
    /** Very long potion effects never run out and show the infinity sign. */
    public static boolean infinitePotions = true;
    /**
     * Length from which an effect is infinite. Mods use 999999 ticks (almost 14 hours) and more for permanent effects,
     * while real timers stay below 8 hours.
     */
    public static int infinitePotionHours = 10;

    private Config() {}

    public static boolean isEnabled() {
        return effective(BIT_ENABLED, enabled);
    }

    public static boolean isChestsAllowAdjacent() {
        return effective(BIT_CHESTS_ALLOW_ADJACENT, chestsAllowAdjacent);
    }

    public static boolean isChestsSneakToSeparate() {
        return effective(BIT_CHESTS_SNEAK, chestsSneakToSeparate);
    }

    public static boolean isSugarCaneAnySoil() {
        return effective(BIT_SUGAR_CANE, sugarCaneAnySoil);
    }

    public static boolean isVegetationAnySoil() {
        return effective(BIT_VEGETATION, vegetationAnySoil);
    }

    public static boolean isCactusIgnoresNeighbors() {
        return effective(BIT_CACTUS, cactusIgnoresNeighbors);
    }

    public static boolean isLeavesModernDecay() {
        return effective(BIT_LEAVES, leavesModernDecay);
    }

    public static boolean isTrapdoorsStayWithoutSupport() {
        return effective(BIT_TRAPDOOR, trapdoorsStayWithoutSupport);
    }

    public static boolean isDoorsFromSide() {
        return effective(BIT_DOORS, doorsFromSide);
    }

    public static boolean isBedsFromSide() {
        return effective(BIT_BEDS_FROM_SIDE, bedsFromSide);
    }

    public static boolean isBedsNeedSupport() {
        return effective(BIT_BEDS_NEED_SUPPORT, bedsNeedSupport);
    }

    public static boolean isBoatsDontCrash() {
        return effective(BIT_BOATS, boatsDontCrash);
    }

    public static boolean isMinecartChestNoExtraChest() {
        return effective(BIT_MINECART, minecartChestNoExtraChest);
    }

    /** Runs only on the server that owns the world, so the value is not synced. */
    public static boolean isModernMobCap() {
        return enabled && modernMobCap;
    }

    /** Runs only on the server that owns the world, so the value is not synced. */
    public static boolean isFairMobShare() {
        return isModernMobCap() && fairMobShare;
    }

    /** Runs only on the server that owns the world, so the value is not synced. */
    public static boolean isSofterThaumcraftMobs() {
        return enabled && softerThaumcraftMobs;
    }

    /** The server keeps the effects and the client only shows them, each by its own value. */
    public static boolean isInfinitePotions() {
        return enabled && infinitePotions;
    }

    private static boolean effective(int bit, boolean local) {
        return serverMask < 0 ? local : (serverMask & bit) != 0;
    }

    /** Builds the gameplay flag mask sent from the server. Debug logging is client-local and never synced. */
    public static int getSyncMask() {
        int mask = 0;
        if (enabled) mask |= BIT_ENABLED;
        if (chestsAllowAdjacent) mask |= BIT_CHESTS_ALLOW_ADJACENT;
        if (chestsSneakToSeparate) mask |= BIT_CHESTS_SNEAK;
        if (sugarCaneAnySoil) mask |= BIT_SUGAR_CANE;
        if (vegetationAnySoil) mask |= BIT_VEGETATION;
        if (cactusIgnoresNeighbors) mask |= BIT_CACTUS;
        if (leavesModernDecay) mask |= BIT_LEAVES;
        if (trapdoorsStayWithoutSupport) mask |= BIT_TRAPDOOR;
        if (doorsFromSide) mask |= BIT_DOORS;
        if (bedsFromSide) mask |= BIT_BEDS_FROM_SIDE;
        if (bedsNeedSupport) mask |= BIT_BEDS_NEED_SUPPORT;
        if (boatsDontCrash) mask |= BIT_BOATS;
        if (minecartChestNoExtraChest) mask |= BIT_MINECART;
        return mask;
    }

    /** Applies the dedicated server gameplay flag mask for the current client session. */
    public static void applyServerMask(int mask) {
        serverMask = mask & SYNC_MASK;
    }

    /** Restores the local configuration after disconnecting from a dedicated server. */
    public static void clearServerMask() {
        serverMask = -1;
    }

    public static void debug(String message, Object... args) {
        if (debugLogging) {
            EasyTweaks.LOG.info("[DEBUG] " + message, args);
        }
    }

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);

        enabled = configuration.getBoolean("enabled", GENERAL, enabled, ENABLED_COMMENT);
        debugLogging = configuration.getBoolean("debugLogging", GENERAL, debugLogging, DEBUG_COMMENT);

        chestsAllowAdjacent = configuration
            .getBoolean("chestsAllowAdjacent", CHESTS, chestsAllowAdjacent, CHESTS_ALLOW_ADJACENT_COMMENT);
        chestsSneakToSeparate = configuration
            .getBoolean("chestsSneakToSeparate", CHESTS, chestsSneakToSeparate, CHESTS_SNEAK_COMMENT);

        sugarCaneAnySoil = configuration.getBoolean("sugarCaneAnySoil", PLANTS, sugarCaneAnySoil, SUGAR_CANE_COMMENT);
        vegetationAnySoil = configuration
            .getBoolean("vegetationAnySoil", PLANTS, vegetationAnySoil, VEGETATION_COMMENT);
        cactusIgnoresNeighbors = configuration
            .getBoolean("cactusIgnoresNeighbors", PLANTS, cactusIgnoresNeighbors, CACTUS_COMMENT);
        leavesModernDecay = configuration.getBoolean("leavesModernDecay", PLANTS, leavesModernDecay, LEAVES_COMMENT);

        trapdoorsStayWithoutSupport = configuration
            .getBoolean("trapdoorsStayWithoutSupport", BLOCKS, trapdoorsStayWithoutSupport, TRAPDOOR_COMMENT);

        doorsFromSide = configuration.getBoolean("doorsFromSide", PLACEMENT, doorsFromSide, DOORS_COMMENT);
        bedsFromSide = configuration.getBoolean("bedsFromSide", PLACEMENT, bedsFromSide, BEDS_COMMENT);
        bedsNeedSupport = configuration.getBoolean("bedsNeedSupport", PLACEMENT, bedsNeedSupport, BEDS_SUPPORT_COMMENT);

        boatsDontCrash = configuration.getBoolean("boatsDontCrash", ENTITIES, boatsDontCrash, BOATS_COMMENT);
        minecartChestNoExtraChest = configuration
            .getBoolean("minecartChestNoExtraChest", ENTITIES, minecartChestNoExtraChest, MINECART_COMMENT);
        modernMobCap = configuration.getBoolean("modernMobCap", ENTITIES, modernMobCap, MOB_CAP_COMMENT);
        fairMobShare = configuration.getBoolean("fairMobShare", ENTITIES, fairMobShare, FAIR_SHARE_COMMENT);
        softerThaumcraftMobs = configuration
            .getBoolean("softerThaumcraftMobs", ENTITIES, softerThaumcraftMobs, SOFTER_THAUMCRAFT_COMMENT);
        infinitePotions = configuration
            .getBoolean("infinitePotions", ENTITIES, infinitePotions, INFINITE_POTIONS_COMMENT);
        infinitePotionHours = configuration
            .getInt("infinitePotionHours", ENTITIES, infinitePotionHours, 1, 277, INFINITE_POTION_HOURS_COMMENT);

        if (configuration.hasChanged()) {
            configuration.save();
        }
        debug("Configuration loaded from {}", configFile.getName());
    }

    public static void save() {
        if (configuration == null) {
            return;
        }

        configuration.get(GENERAL, "enabled", true, ENABLED_COMMENT)
            .set(enabled);
        configuration.get(GENERAL, "debugLogging", false, DEBUG_COMMENT)
            .set(debugLogging);

        configuration.get(CHESTS, "chestsAllowAdjacent", true, CHESTS_ALLOW_ADJACENT_COMMENT)
            .set(chestsAllowAdjacent);
        configuration.get(CHESTS, "chestsSneakToSeparate", true, CHESTS_SNEAK_COMMENT)
            .set(chestsSneakToSeparate);

        configuration.get(PLANTS, "sugarCaneAnySoil", true, SUGAR_CANE_COMMENT)
            .set(sugarCaneAnySoil);
        configuration.get(PLANTS, "vegetationAnySoil", true, VEGETATION_COMMENT)
            .set(vegetationAnySoil);
        configuration.get(PLANTS, "cactusIgnoresNeighbors", true, CACTUS_COMMENT)
            .set(cactusIgnoresNeighbors);
        configuration.get(PLANTS, "leavesModernDecay", true, LEAVES_COMMENT)
            .set(leavesModernDecay);

        configuration.get(BLOCKS, "trapdoorsStayWithoutSupport", true, TRAPDOOR_COMMENT)
            .set(trapdoorsStayWithoutSupport);

        configuration.get(PLACEMENT, "doorsFromSide", true, DOORS_COMMENT)
            .set(doorsFromSide);
        configuration.get(PLACEMENT, "bedsFromSide", true, BEDS_COMMENT)
            .set(bedsFromSide);
        configuration.get(PLACEMENT, "bedsNeedSupport", false, BEDS_SUPPORT_COMMENT)
            .set(bedsNeedSupport);

        configuration.get(ENTITIES, "boatsDontCrash", true, BOATS_COMMENT)
            .set(boatsDontCrash);
        configuration.get(ENTITIES, "minecartChestNoExtraChest", true, MINECART_COMMENT)
            .set(minecartChestNoExtraChest);
        configuration.get(ENTITIES, "modernMobCap", true, MOB_CAP_COMMENT)
            .set(modernMobCap);
        configuration.get(ENTITIES, "fairMobShare", true, FAIR_SHARE_COMMENT)
            .set(fairMobShare);
        configuration.get(ENTITIES, "softerThaumcraftMobs", true, SOFTER_THAUMCRAFT_COMMENT)
            .set(softerThaumcraftMobs);
        configuration.get(ENTITIES, "infinitePotions", true, INFINITE_POTIONS_COMMENT)
            .set(infinitePotions);
        configuration.get(ENTITIES, "infinitePotionHours", 10, INFINITE_POTION_HOURS_COMMENT, 1, 277)
            .set(infinitePotionHours);

        configuration.save();
        debug("Configuration saved");
    }
}
