package com.garube.extractiveindustries.compat.mi;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.api.energy.EnergyApi;
import aztech.modern_industrialization.api.energy.MIEnergyStorage;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Modern Industrialization EU power compatibility.
 * Only classloaded when Modern Industrialization is present at runtime.
 */
public final class MIEnergyCompat {
    private MIEnergyCompat() {
    }

    public static <T extends BlockEntity> void registerEnergyBlockEntity(
            RegisterCapabilitiesEvent event,
            BlockEntityType<T> blockEntityType,
            BiFunction<T, Direction, ExtractiveEnergyStorage> storageLookup
    ) {
        event.registerBlockEntity(
                EnergyApi.SIDED,
                blockEntityType,
                (blockEntity, side) -> {
                    ExtractiveEnergyStorage storage = storageLookup.apply(blockEntity, side);
                    return storage == null ? null : wrap(storage);
                }
        );
    }

    public static MIEnergyStorage wrap(ExtractiveEnergyStorage storage) {
        return new MIEnergyStorage() {
            @Override
            public boolean canConnect(CableTier cableTier) {
                EnergyTier targetTier = storage.getTier();
                return targetTier == EnergyTier.ANY || cableTier.name.equals(targetTier.getMiTierName());
            }

            @Override
            public long receive(long maxReceive, boolean simulate) {
                return storage.receiveEu(maxReceive, simulate);
            }

            @Override
            public long extract(long maxExtract, boolean simulate) {
                return storage.extractEu(maxExtract, simulate);
            }

            @Override
            public long getAmount() {
                return storage.getEuStored();
            }

            @Override
            public long getCapacity() {
                return storage.getMaxEuStored();
            }

            @Override
            public boolean canExtract() {
                return storage.canExtractEu();
            }

            @Override
            public boolean canReceive() {
                return storage.canReceiveEu();
            }
        };
    }
}
