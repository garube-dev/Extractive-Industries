package com.garube.extractiveindustries.menu;

import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.Level;

/**
 * Container menu for the Tunnel Borer GUI, synchronizing EU storage, speed and diameter
 * settings, and current horizontal excavation progress to the client screen.
 */
public class TunnelBorerMenu extends MachineMenu {
    public static final int STATUS_FINISHED = 0;
    public static final int STATUS_BUILDING_FRAME = 1;
    public static final int STATUS_BORING = 2;
    public static final int STATUS_LOW_POWER = 3;
    public static final int STATUS_BUFFER_FULL = 4;

    public static final int DATA_EU_LOW = 0;
    public static final int DATA_EU_HIGH = 1;
    public static final int DATA_MAX_EU_LOW = 2;
    public static final int DATA_MAX_EU_HIGH = 3;
    public static final int DATA_SPEED_PERCENT = 4;
    public static final int DATA_DIAMETER = 5;
    public static final int DATA_MINE_TICKS = 6;
    public static final int DATA_FRAME_TICKS = 7;
    public static final int DATA_STATUS = 8;
    public static final int DATA_STATUS_ARG_LOW = 9;
    public static final int DATA_STATUS_ARG_HIGH = 10;
    public static final int DATA_PROGRESS_TOTAL = 11;
    public static final int DATA_COUNT = 12;

    public TunnelBorerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(
                containerId,
                extraData.readBlockPos(),
                playerInventory.player.level(),
                readInitialData(extraData)
        );
    }

    public TunnelBorerMenu(int containerId, BlockPos pos, Level level, ContainerData data) {
        super(ModMenus.TUNNEL_BORER.get(), containerId, pos, ModBlocks.TUNNEL_BORER.get(), level, data);
    }

    private static SimpleContainerData readInitialData(RegistryFriendlyByteBuf buf) {
        SimpleContainerData initial = new SimpleContainerData(DATA_COUNT);
        initial.set(DATA_SPEED_PERCENT, buf.readVarInt());
        initial.set(DATA_DIAMETER, buf.readVarInt());
        setInt32(initial, DATA_EU_LOW, buf.readVarInt());
        setInt32(initial, DATA_MAX_EU_LOW, buf.readVarInt());
        initial.set(DATA_MINE_TICKS, buf.readVarInt());
        initial.set(DATA_FRAME_TICKS, buf.readVarInt());
        initial.set(DATA_STATUS, buf.readVarInt());
        setInt32(initial, DATA_STATUS_ARG_LOW, buf.readVarInt());
        initial.set(DATA_PROGRESS_TOTAL, buf.readVarInt());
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

    public int getDiameter() {
        return Mth.clamp(data.get(DATA_DIAMETER), TunnelBorerBlockEntity.MIN_DIAMETER, TunnelBorerBlockEntity.MAX_DIAMETER);
    }

    public int getEffectiveMineTicks() {
        return Math.max(1, data.get(DATA_MINE_TICKS));
    }

    public int getEffectiveFrameTicks() {
        return Math.max(1, data.get(DATA_FRAME_TICKS));
    }

    public int getStatusCode() {
        return data.get(DATA_STATUS);
    }

    public int getStatusArg() {
        return getInt32(data, DATA_STATUS_ARG_LOW);
    }

    public int getProgressTotal() {
        return Math.max(1, data.get(DATA_PROGRESS_TOTAL));
    }
}
