package com.garube.extractiveindustries.energy;

/**
 * Voltage tiers aligned with Modern Industrialization's cable tiers.
 */
public enum EnergyTier {
    LV("lv", 32L),
    MV("mv", 128L),
    HV("hv", 1024L),
    EV("ev", 8192L),
    SUPERCONDUCTOR("superconductor", 128_000_000L),
    ANY("any", Long.MAX_VALUE);

    private final String miTierName;
    private final long maxEuPerTick;

    EnergyTier(String miTierName, long maxEuPerTick) {
        this.miTierName = miTierName;
        this.maxEuPerTick = maxEuPerTick;
    }

    public String getMiTierName() {
        return miTierName;
    }

    public long getMaxEuPerTick() {
        return maxEuPerTick;
    }
}
