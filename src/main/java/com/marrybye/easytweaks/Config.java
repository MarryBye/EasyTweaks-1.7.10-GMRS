package com.marrybye.easytweaks;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Single Forge configuration facade for EasyTweaks. Values are read once during preInit and written back by the in-game
 * configuration screen.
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
    private static final String CHESTS_SNEAK_COMMENT = "Sneaking while placing a chest keeps the new chest single, like modern Minecraft.";
    private static final String SUGAR_CANE_COMMENT = "Sugar cane may be placed on mycelium and on OreDictionary dirt and sand soils.";
    private static final String VEGETATION_COMMENT = "Flowers, saplings and tall grass may be placed on mycelium and OreDictionary dirt soils.";
    private static final String CACTUS_COMMENT = "Cactus no longer breaks when a solid block is placed next to it.";
    private static final String TRAPDOOR_COMMENT = "Trapdoors stay in place when the block they are attached to is removed.";
    private static final String DOORS_COMMENT = "Doors may be placed by clicking a side face instead of only the top face.";
    private static final String BEDS_COMMENT = "Beds may be placed by clicking a side face instead of only the top face.";
    private static final String BEDS_SUPPORT_COMMENT = "Require a solid block below both bed halves. Off matches modern floating beds.";
    private static final String BOATS_COMMENT = "Boats stop on landing instead of breaking into planks and sticks.";
    private static final String MINECART_COMMENT = "Breaking a minecart with chest no longer drops an extra chest.";

    private static Configuration configuration;

    /** Master switch for every tweak in the mod. */
    public static boolean enabled = true;
    /** Write diagnostic messages to the log (off by default). */
    public static boolean debugLogging = false;

    // Chests
    /** Allow chests to be placed next to any chest, not only when they form a valid large chest. */
    public static boolean chestsAllowAdjacent = true;
    /** Sneaking while placing a chest keeps the new chest single, like modern Minecraft. */
    public static boolean chestsSneakToSeparate = true;

    // Plants
    /** Sugar cane may be placed on mycelium and on OreDictionary dirt and sand soils. */
    public static boolean sugarCaneAnySoil = true;
    /** Flowers, saplings and tall grass may be placed on mycelium and OreDictionary dirt soils. */
    public static boolean vegetationAnySoil = true;
    /** Cactus no longer breaks when a solid block is placed next to it. */
    public static boolean cactusIgnoresNeighbors = true;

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
    /** Breaking a minecart with chest no longer drops an extra chest. */
    public static boolean minecartChestNoExtraChest = true;

    private Config() {}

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

        trapdoorsStayWithoutSupport = configuration
            .getBoolean("trapdoorsStayWithoutSupport", BLOCKS, trapdoorsStayWithoutSupport, TRAPDOOR_COMMENT);

        doorsFromSide = configuration.getBoolean("doorsFromSide", PLACEMENT, doorsFromSide, DOORS_COMMENT);
        bedsFromSide = configuration.getBoolean("bedsFromSide", PLACEMENT, bedsFromSide, BEDS_COMMENT);
        bedsNeedSupport = configuration.getBoolean("bedsNeedSupport", PLACEMENT, bedsNeedSupport, BEDS_SUPPORT_COMMENT);

        boatsDontCrash = configuration.getBoolean("boatsDontCrash", ENTITIES, boatsDontCrash, BOATS_COMMENT);
        minecartChestNoExtraChest = configuration
            .getBoolean("minecartChestNoExtraChest", ENTITIES, minecartChestNoExtraChest, MINECART_COMMENT);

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

        configuration.save();
        debug("Configuration saved");
    }
}
