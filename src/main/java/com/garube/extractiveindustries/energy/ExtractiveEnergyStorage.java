package com.garube.extractiveindustries.energy;

import com.garube.extractiveindustries.Config;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Long-backed EU energy storage that bridges cleanly to both Modern Industrialization EU
 * and standard NeoForge Energy (FE) using the configured {@link Config#FE_PER_EU} ratio.
 */
public class ExtractiveEnergyStorage implements IEnergyStorage {
    private final long capacity;
    private final long maxReceive;
    private final long maxExtract;
    private final EnergyTier tier;
    private final Runnable onChanged;
    private long energy;

    public ExtractiveEnergyStorage(long capacity, long maxReceive, long maxExtract, EnergyTier tier) {
        this(capacity, maxReceive, maxExtract, tier, () -> {});
    }

    public ExtractiveEnergyStorage(
            long capacity,
            long maxReceive,
            long maxExtract,
            EnergyTier tier,
            Runnable onChanged
    ) {
        if (capacity < 0 || maxReceive < 0 || maxExtract < 0) {
            throw new IllegalArgumentException("Energy storage values must be non-negative");
        }
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
        this.tier = tier;
        this.onChanged = onChanged;
    }

    public EnergyTier getTier() {
        return tier;
    }

    public long receiveEu(long maxReceiveEu, boolean simulate) {
        if (!canReceiveEu() || maxReceiveEu <= 0) {
            return 0;
        }
        long accepted = Math.min(capacity - energy, Math.min(maxReceive, maxReceiveEu));
        if (!simulate && accepted > 0) {
            energy += accepted;
            onChanged.run();
        }
        return accepted;
    }

    public long extractEu(long maxExtractEu, boolean simulate) {
        if (!canExtractEu() || maxExtractEu <= 0) {
            return 0;
        }
        long extracted = Math.min(energy, Math.min(maxExtract, maxExtractEu));
        if (!simulate && extracted > 0) {
            energy -= extracted;
            onChanged.run();
        }
        return extracted;
    }

    public long getEuStored() {
        return energy;
    }

    public long getMaxEuStored() {
        return capacity;
    }

    public void setEuStored(long energy) {
        this.energy = Math.max(0L, Math.min(capacity, energy));
        onChanged.run();
    }

    public boolean canExtractEu() {
        return maxExtract > 0;
    }

    public boolean canReceiveEu() {
        return maxReceive > 0;
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("EnergyEu", energy);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        energy = Math.max(0L, Math.min(capacity, tag.getLong("EnergyEu")));
    }

    private long fePerEu() {
        return Math.max(1L, Config.FE_PER_EU.getAsInt());
    }

    private static int clampToInt(long value) {
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, value));
    }

    // --- NeoForge IEnergyStorage (FE bridge) ---

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (!canReceive() || toReceive <= 0) {
            return 0;
        }
        long ratio = fePerEu();
        long euToReceive = toReceive / ratio;
        if (euToReceive <= 0) {
            return 0;
        }
        return clampToInt(receiveEu(euToReceive, simulate) * ratio);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        if (!canExtract() || toExtract <= 0) {
            return 0;
        }
        long ratio = fePerEu();
        long euToExtract = toExtract / ratio;
        if (euToExtract <= 0) {
            return 0;
        }
        return clampToInt(extractEu(euToExtract, simulate) * ratio);
    }

    @Override
    public int getEnergyStored() {
        long ratio = fePerEu();
        if (energy > Integer.MAX_VALUE / ratio) {
            return Integer.MAX_VALUE;
        }
        return clampToInt(energy * ratio);
    }

    @Override
    public int getMaxEnergyStored() {
        long ratio = fePerEu();
        if (capacity > Integer.MAX_VALUE / ratio) {
            return Integer.MAX_VALUE;
        }
        return clampToInt(capacity * ratio);
    }

    @Override
    public boolean canExtract() {
        return canExtractEu();
    }

    @Override
    public boolean canReceive() {
        return canReceiveEu();
    }
}
