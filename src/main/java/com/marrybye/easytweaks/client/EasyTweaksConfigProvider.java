package com.marrybye.easytweaks.client;

import com.marrybye.easytweaks.Config;
import com.marrybye.easytweaks.EasyTweaks;
import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.ui.UiIcons;

public class EasyTweaksConfigProvider implements MbConfigScreenProvider {

    @Override
    public String getModId() {
        return EasyTweaks.MODID;
    }

    @Override
    public String getTitleKey() {
        return "config.easytweaks.title";
    }

    @Override
    public void build(MbConfigScreenBuilder builder) {
        MbConfigCategory general = builder.category("general", "config.easytweaks.category.general", UiIcons.COMPASS);
        builder.bool(
            general,
            "config.easytweaks.enabled",
            "config.easytweaks.enabled.tooltip",
            () -> Config.enabled,
            value -> Config.enabled = value,
            true);
        builder.bool(
            general,
            "config.easytweaks.debugLogging",
            "config.easytweaks.debugLogging.tooltip",
            () -> Config.debugLogging,
            value -> Config.debugLogging = value,
            false);

        MbConfigCategory chests = builder.category("chests", "config.easytweaks.category.chests", UiIcons.HOPPER);
        builder.bool(
            chests,
            "config.easytweaks.chestsAllowAdjacent",
            "config.easytweaks.chestsAllowAdjacent.tooltip",
            () -> Config.chestsAllowAdjacent,
            value -> Config.chestsAllowAdjacent = value,
            true);
        builder.bool(
            chests,
            "config.easytweaks.chestsSneakToSeparate",
            "config.easytweaks.chestsSneakToSeparate.tooltip",
            () -> Config.chestsSneakToSeparate,
            value -> Config.chestsSneakToSeparate = value,
            true);

        MbConfigCategory plants = builder.category("plants", "config.easytweaks.category.plants", UiIcons.SAPLING);
        builder.bool(
            plants,
            "config.easytweaks.sugarCaneAnySoil",
            "config.easytweaks.sugarCaneAnySoil.tooltip",
            () -> Config.sugarCaneAnySoil,
            value -> Config.sugarCaneAnySoil = value,
            true);
        builder.bool(
            plants,
            "config.easytweaks.vegetationAnySoil",
            "config.easytweaks.vegetationAnySoil.tooltip",
            () -> Config.vegetationAnySoil,
            value -> Config.vegetationAnySoil = value,
            true);
        builder.bool(
            plants,
            "config.easytweaks.cactusIgnoresNeighbors",
            "config.easytweaks.cactusIgnoresNeighbors.tooltip",
            () -> Config.cactusIgnoresNeighbors,
            value -> Config.cactusIgnoresNeighbors = value,
            true);
        builder.bool(
            plants,
            "config.easytweaks.leavesModernDecay",
            "config.easytweaks.leavesModernDecay.tooltip",
            () -> Config.leavesModernDecay,
            value -> Config.leavesModernDecay = value,
            true);

        MbConfigCategory blocks = builder
            .category("blocks", "config.easytweaks.category.blocks", UiIcons.CRAFTING_TABLE);
        builder.bool(
            blocks,
            "config.easytweaks.trapdoorsStayWithoutSupport",
            "config.easytweaks.trapdoorsStayWithoutSupport.tooltip",
            () -> Config.trapdoorsStayWithoutSupport,
            value -> Config.trapdoorsStayWithoutSupport = value,
            true);

        MbConfigCategory placement = builder.category("placement", "config.easytweaks.category.placement", UiIcons.MAP);
        builder.bool(
            placement,
            "config.easytweaks.doorsFromSide",
            "config.easytweaks.doorsFromSide.tooltip",
            () -> Config.doorsFromSide,
            value -> Config.doorsFromSide = value,
            true);
        builder.bool(
            placement,
            "config.easytweaks.bedsFromSide",
            "config.easytweaks.bedsFromSide.tooltip",
            () -> Config.bedsFromSide,
            value -> Config.bedsFromSide = value,
            true);
        builder.bool(
            placement,
            "config.easytweaks.bedsNeedSupport",
            "config.easytweaks.bedsNeedSupport.tooltip",
            () -> Config.bedsNeedSupport,
            value -> Config.bedsNeedSupport = value,
            false);

        MbConfigCategory entities = builder
            .category("entities", "config.easytweaks.category.entities", UiIcons.FEATHER);
        builder.bool(
            entities,
            "config.easytweaks.boatsDontCrash",
            "config.easytweaks.boatsDontCrash.tooltip",
            () -> Config.boatsDontCrash,
            value -> Config.boatsDontCrash = value,
            true);
        builder.bool(
            entities,
            "config.easytweaks.minecartChestNoExtraChest",
            "config.easytweaks.minecartChestNoExtraChest.tooltip",
            () -> Config.minecartChestNoExtraChest,
            value -> Config.minecartChestNoExtraChest = value,
            true);
        builder.bool(
            entities,
            "config.easytweaks.modernMobCap",
            "config.easytweaks.modernMobCap.tooltip",
            () -> Config.modernMobCap,
            value -> Config.modernMobCap = value,
            true);
        builder.bool(
            entities,
            "config.easytweaks.fairMobShare",
            "config.easytweaks.fairMobShare.tooltip",
            () -> Config.fairMobShare,
            value -> Config.fairMobShare = value,
            true);
        builder.bool(
            entities,
            "config.easytweaks.softerThaumcraftMobs",
            "config.easytweaks.softerThaumcraftMobs.tooltip",
            () -> Config.softerThaumcraftMobs,
            value -> Config.softerThaumcraftMobs = value,
            true);
        builder.bool(
            entities,
            "config.easytweaks.infinitePotions",
            "config.easytweaks.infinitePotions.tooltip",
            () -> Config.infinitePotions,
            value -> Config.infinitePotions = value,
            true);
        builder.integer(
            entities,
            "config.easytweaks.infinitePotionHours",
            "config.easytweaks.infinitePotionHours.tooltip",
            () -> Config.infinitePotionHours,
            value -> Config.infinitePotionHours = value,
            10,
            1,
            277);

        builder.onSave(Config::save);
    }
}
