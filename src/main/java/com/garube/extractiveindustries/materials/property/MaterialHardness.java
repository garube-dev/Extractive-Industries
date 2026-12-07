package com.garube.extractiveindustries.materials.property;

public enum MaterialHardness {
    SOFT(1.0F, 2.0F, 0),
    AVERAGE(3.0F, 6.0F, 1),
    HARD(5.0F, 6.0F, 1),
    VERY_HARD(5.5F, 8.0F, 2);

    public final float destroyTime;
    public final float explosionResistance;
    public final int miningLevel;

    MaterialHardness(float destroyTime, float explosionResistance, int miningLevel) {
        this.destroyTime = destroyTime;
        this.explosionResistance = explosionResistance;
        this.miningLevel = miningLevel;
    }
}
