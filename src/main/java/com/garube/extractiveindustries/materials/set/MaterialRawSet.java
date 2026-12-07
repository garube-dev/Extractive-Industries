package com.garube.extractiveindustries.materials.set;

import org.jetbrains.annotations.Nullable;

public enum MaterialRawSet {
    IRON("iron"),
    GOLD("gold"),
    COPPER("copper"),
    URANIUM("uranium"),
    IRIDIUM("iridium");

    public final String name;

    MaterialRawSet(String name) {
        this.name = name;
    }

    public static @Nullable MaterialRawSet getByName(String materialSet) {
        for (MaterialRawSet set : values()) {
            if (set.name.equals(materialSet)) {
                return set;
            }
        }
        return null;
    }
}
