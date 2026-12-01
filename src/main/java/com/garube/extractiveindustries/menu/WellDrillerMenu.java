package com.garube.extractiveindustries.menu;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.Level;

/**
 * Container menu for the Well Driller GUI, synchronizing EU storage, speed settings,
 * drill depth, and operational status to the client screen.
 */
public class WellDrillerMenu extends MachineMenu {
    public static final int STATUS_FINISHED = 0;
    public static final int STATUS_DRILLING = 1;
    public static final int STATUS_LOW_POWER = 2;
    public static final int STATUS_BUFFER_FULL = 3;

    public static final int DATA_EU_LOW = 0;
    public static final int DATA_EU_HIGH = 1;
    public static final int DATA_MAX_EU_LOW = 2;
    public static final int DATA_MAX_EU_HIGH = 3;
    public static final int DATA_SPEED_PERCENT = 4;
    public static final int DATA_EFFECTIVE_TICKS = 5;
    public static final int DATA_DEPTH = 6;
    public static final int DATA_STATUS = 7;
    public static final int DATA_TARGET_Y_LOW = 8;
    public static final int DATA_TARGET_Y_HIGH = 9;
    public static final int DATA_COUNT = 10;

    public WellDrillerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(
                containerId,
                extraData.readBlockPos(),
                playerInventory.player.level(),
                readInitialData(extraData)
        );
    }

    public WellDrillerMenu(int containerId, BlockPos pos, Level level, ContainerData data) {
        super(ModMenus.WELL_DRILLER.get(), containerId, pos, ModBlocks.WELL_DRILLER.get(), level, data);
    }

    private static SimpleContainerData readInitialData(RegistryFriendlyByteBuf buf) {
        SimpleContainerData initial = new SimpleContainerData(DATA_COUNT);
        initial.set(DATA_SPEED_PERCENT, buf.readVarInt());
        setInt32(initial, DATA_EU_LOW, buf.readVarInt());
        setInt32(initial, DATA_MAX_EU_LOW, buf.readVarInt());
        initial.set(DATA_EFFECTIVE_TICKS, buf.readVarInt());
        initial.set(DATA_DEPTH, buf.readVarInt());
        initial.set(DATA_STATUS, buf.readVarInt());
        setInt32(initial, DATA_TARGET_Y_LOW, buf.readVarInt());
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

    public int getDrillDepth() {
        return Math.max(0, data.get(DATA_DEPTH));
    }

    public int getStatusCode() {
        return data.get(DATA_STATUS);
    }

    public int getTargetY() {
        return getInt32(data, DATA_TARGET_Y_LOW);
    }
}
