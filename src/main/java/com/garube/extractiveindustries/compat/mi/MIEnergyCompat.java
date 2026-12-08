package com.garube.extractiveindustries.compat.mi;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.api.energy.EnergyApi;
import aztech.modern_industrialization.api.energy.MIEnergyStorage;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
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

    public static long tryPushEu(
            Level level,
            BlockPos neighborPos,
            Direction neighborSide,
            ExtractiveEnergyStorage source,
            long maxTransferEu
    ) {
        if (source.getEuStored() <= 0 || maxTransferEu <= 0) {
            return 0L;
        }
        MIEnergyStorage target = level.getCapability(EnergyApi.SIDED, neighborPos, neighborSide);
        if (target == null || !target.canReceive()) {
            return 0L;
        }
        long available = source.extractEu(maxTransferEu, true);
        if (available <= 0) {
            return 0L;
        }
        long accepted = target.receive(available, false);
        if (accepted > 0) {
            source.extractEu(accepted, false);
        }
        return accepted;
    }

    public static boolean canReceive(Level level, BlockPos pos, Direction side) {
        MIEnergyStorage target = level.getCapability(EnergyApi.SIDED, pos, side);
        return target != null && target.canReceive();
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
