package com.garube.extractiveindustries.materials.set;

import org.jetbrains.annotations.Nullable;

public enum MaterialBlockSet {
    IRON("iron"),
    GOLD("gold"),
    DIAMOND("diamond"),
    COPPER("copper"),
    LAPIS("lapis"),
    REDSTONE("redstone"),
    EMERALD("emerald"),
    COAL("coal"),
    NETHERITE("netherite");

    public final String name;

    MaterialBlockSet(String name) {
        this.name = name;
    }

    public String templateTextureId() {
        if (this == GOLD) {
            return "minecraft:textures/block/gold_block.png";
        }
        return "modern_industrialization:textures/materialsets/blocks/" + name + ".png";
    }

    public static @Nullable MaterialBlockSet getByName(String materialSet) {
        for (MaterialBlockSet set : values()) {
            if (set.name.equals(materialSet)) {
                return set;
            }
        }
        return null;
    }
}
