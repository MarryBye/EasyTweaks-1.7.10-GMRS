package com.marrybye.easytweaks;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

/** Loads the mixins into optional mods once FML has made their jars available to the class loader. */
@LateMixin
public class EasyTweaksLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.easytweaks.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return loadedMods != null && loadedMods.contains("BiomesOPlenty")
            ? Collections.singletonList("MixinBopLeavesDecay")
            : Collections.<String>emptyList();
    }
}
