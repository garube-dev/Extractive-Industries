package com.garube.extractiveindustries.materials.set;

import org.jetbrains.annotations.Nullable;

public enum MaterialOreSet {
    IRON("iron"),
    GOLD("gold"),
    DIAMOND("diamond"),
    OLD("old"),
    LAPIS("lapis"),
    REDSTONE("redstone"),
    COPPER("copper"),
    EMERALD("emerald"),
    COAL("coal"),
    QUARTZ("quartz"),
    NETHER_GOLD("nether_gold");

    public final String name;

    MaterialOreSet(String name) {
        this.name = name;
    }

    public static @Nullable MaterialOreSet getByName(String oreSet) {
        for (MaterialOreSet set : values()) {
            if (set.name.equals(oreSet)) {
                return set;
            }
        }
        return null;
    }
}
