package com.garube.extractiveindustries.menu;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

/**
 * Container menu for the Fluid Pump GUI, synchronizing EU storage, speed settings,
 * burrow depth, and fluid tank contents cleanly to the client screen.
 */
public class FluidPumpMenu extends MachineMenu {
    public static final int DATA_EU_LOW = 0;
    public static final int DATA_EU_HIGH = 1;
    public static final int DATA_MAX_EU_LOW = 2;
    public static final int DATA_MAX_EU_HIGH = 3;
    public static final int DATA_SPEED_PERCENT = 4;
    public static final int DATA_EFFECTIVE_TICKS = 5;
    public static final int DATA_DEPTH = 6;
    public static final int DATA_FLUID_AMOUNT_LOW = 7;
    public static final int DATA_FLUID_AMOUNT_HIGH = 8;
    public static final int DATA_FLUID_CAPACITY = 9;
    public static final int DATA_FLUID_ID = 10;
    public static final int DATA_COUNT = 11;

    public FluidPumpMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(
                containerId,
                extraData.readBlockPos(),
                playerInventory.player.level(),
                readInitialData(extraData)
        );
    }

    public FluidPumpMenu(int containerId, BlockPos pos, Level level, ContainerData data) {
        super(ModMenus.FLUID_PUMP.get(), containerId, pos, ModBlocks.FLUID_PUMP.get(), level, data);
    }

    private static SimpleContainerData readInitialData(RegistryFriendlyByteBuf buf) {
        SimpleContainerData initial = new SimpleContainerData(DATA_COUNT);
        initial.set(DATA_SPEED_PERCENT, buf.readVarInt());
        setInt32(initial, DATA_EU_LOW, buf.readVarInt());
        setInt32(initial, DATA_MAX_EU_LOW, buf.readVarInt());
        initial.set(DATA_EFFECTIVE_TICKS, buf.readVarInt());
        initial.set(DATA_DEPTH, buf.readVarInt());
        setInt32(initial, DATA_FLUID_AMOUNT_LOW, buf.readVarInt());
        initial.set(DATA_FLUID_CAPACITY, buf.readVarInt());
        initial.set(DATA_FLUID_ID, buf.readVarInt());
        return initial;
    }

    public int getEuStored() {
        return getInt32(data, DATA_EU_LOW);
    }

    public int getMaxEuStored() {
        return Math.max(1, getInt32(data, DATA_MAX_EU_LOW));
    }

    public int getSpeedPercent() {
        return clampSpeedPercent(data.get(DATA_SPEED_PERCENT));
    }

    public int getEffectiveTicks() {
        return Math.max(1, data.get(DATA_EFFECTIVE_TICKS));
    }

    public int getPipeDepth() {
        return Math.max(0, data.get(DATA_DEPTH));
    }

    public int getFluidAmount() {
        return Math.max(0, getInt32(data, DATA_FLUID_AMOUNT_LOW));
    }

    public int getFluidCapacity() {
        return Math.max(1, data.get(DATA_FLUID_CAPACITY));
    }

    @Nullable
    public Fluid getStoredFluid() {
        int id = data.get(DATA_FLUID_ID);
        if (id < 0) {
            return null;
        }
        Fluid fluid = BuiltInRegistries.FLUID.byId(id);
        return fluid == Fluids.EMPTY ? null : fluid;
    }
}
