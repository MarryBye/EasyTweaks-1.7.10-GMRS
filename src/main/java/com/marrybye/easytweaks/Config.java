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

    public static Configuration configuration;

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

    public static void synchronizeConfiguration(File configFile) {
        configuration = new Configuration(configFile);

        enabled = configuration.getBoolean("enabled", GENERAL, enabled, "Master switch for EasyTweaks.");
        debugLogging = configuration.getBoolean(
            "debugLogging",
            GENERAL,
            debugLogging,
            "Write diagnostic messages to the log (off by default).");

        chestsAllowAdjacent = configuration.getBoolean(
            "chestsAllowAdjacent",
            CHESTS,
            chestsAllowAdjacent,
            "Allow chests to be placed next to any chest, not only when they form a valid large chest.");
        chestsSneakToSeparate = configuration.getBoolean(
            "chestsSneakToSeparate",
            CHESTS,
            chestsSneakToSeparate,
            "Sneaking while placing a chest keeps the new chest single, like modern Minecraft.");

        sugarCaneAnySoil = configuration.getBoolean(
            "sugarCaneAnySoil",
            PLANTS,
            sugarCaneAnySoil,
            "Sugar cane may be placed on mycelium and on OreDictionary dirt and sand soils.");
        vegetationAnySoil = configuration.getBoolean(
            "vegetationAnySoil",
            PLANTS,
            vegetationAnySoil,
            "Flowers, saplings and tall grass may be placed on mycelium and OreDictionary dirt soils.");
        cactusIgnoresNeighbors = configuration.getBoolean(
            "cactusIgnoresNeighbors",
            PLANTS,
            cactusIgnoresNeighbors,
            "Cactus no longer breaks when a solid block is placed next to it.");

        trapdoorsStayWithoutSupport = configuration.getBoolean(
            "trapdoorsStayWithoutSupport",
            BLOCKS,
            trapdoorsStayWithoutSupport,
            "Trapdoors stay in place when the block they are attached to is removed.");

        doorsFromSide = configuration.getBoolean(
            "doorsFromSide",
            PLACEMENT,
            doorsFromSide,
            "Doors may be placed by clicking a side face instead of only the top face.");
        bedsFromSide = configuration
            .getBoolean("bedsFromSide", PLACEMENT, bedsFromSide, "Beds may be placed by clicking a side face.");
        bedsNeedSupport = configuration.getBoolean(
            "bedsNeedSupport",
            PLACEMENT,
            bedsNeedSupport,
            "Require a solid block below both bed halves. Off matches modern floating beds.");

        boatsDontCrash = configuration.getBoolean(
            "boatsDontCrash",
            ENTITIES,
            boatsDontCrash,
            "Boats stop on landing instead of breaking into planks and sticks.");
        minecartChestNoExtraChest = configuration.getBoolean(
            "minecartChestNoExtraChest",
            ENTITIES,
            minecartChestNoExtraChest,
            "Breaking a minecart with chest no longer drops an extra chest.");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    public static void save() {
        if (configuration == null) {
            return;
        }

        configuration.get(GENERAL, "enabled", true, "Master switch for EasyTweaks.")
            .set(enabled);
        configuration.get(GENERAL, "debugLogging", false, "Write diagnostic messages to the log.")
            .set(debugLogging);

        configuration.get(CHESTS, "chestsAllowAdjacent", true, "Allow chests to be placed next to any chest.")
            .set(chestsAllowAdjacent);
        configuration.get(CHESTS, "chestsSneakToSeparate", true, "Sneaking keeps a placed chest single.")
            .set(chestsSneakToSeparate);

        configuration.get(PLANTS, "sugarCaneAnySoil", true, "Sugar cane on mycelium and OreDictionary soils.")
            .set(sugarCaneAnySoil);
        configuration.get(PLANTS, "vegetationAnySoil", true, "Plants on mycelium and OreDictionary dirt.")
            .set(vegetationAnySoil);
        configuration.get(PLANTS, "cactusIgnoresNeighbors", true, "Cactus ignores adjacent solid blocks.")
            .set(cactusIgnoresNeighbors);

        configuration.get(BLOCKS, "trapdoorsStayWithoutSupport", true, "Trapdoors need no attachment block.")
            .set(trapdoorsStayWithoutSupport);

        configuration.get(PLACEMENT, "doorsFromSide", true, "Doors can be placed from a side face.")
            .set(doorsFromSide);
        configuration.get(PLACEMENT, "bedsFromSide", true, "Beds can be placed from a side face.")
            .set(bedsFromSide);
        configuration.get(PLACEMENT, "bedsNeedSupport", false, "Beds require a solid floor under both halves.")
            .set(bedsNeedSupport);

        configuration.get(ENTITIES, "boatsDontCrash", true, "Boats do not break on landing.")
            .set(boatsDontCrash);
        configuration.get(ENTITIES, "minecartChestNoExtraChest", true, "Chest minecarts drop no extra chest.")
            .set(minecartChestNoExtraChest);

        configuration.save();
    }
}
