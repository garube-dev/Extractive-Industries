package com.garube.extractiveindustries.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * Shared {@link AbstractContainerMenu} base for Extractive Industries machine GUIs,
 * providing 32-bit {@link ContainerData} integer helpers, reach checks, and speed clamping.
 */
public abstract class MachineMenu extends AbstractContainerMenu {
    public static final int DEFAULT_SPEED_PERCENT = 100;
    public static final int MIN_SPEED_PERCENT = 10;
    public static final int MAX_SPEED_PERCENT = 2000;

    protected final BlockPos pos;
    protected final ContainerLevelAccess access;
    protected final ContainerData data;
    private final Block expectedBlock;

    protected MachineMenu(
            MenuType<?> menuType,
            int containerId,
            BlockPos pos,
            Block expectedBlock,
            Level level,
            ContainerData data
    ) {
        super(menuType, containerId);
        this.pos = pos;
        this.expectedBlock = expectedBlock;
        this.access = ContainerLevelAccess.create(level, pos);
        this.data = data;
        addDataSlots(data);
    }

    public BlockPos getBlockPos() {
        return pos;
    }

    public static int clampSpeedPercent(int speedPercent) {
        return Mth.clamp(speedPercent, MIN_SPEED_PERCENT, MAX_SPEED_PERCENT);
    }

    public static int getInt32(ContainerData data, int lowSlot) {
        int low = data.get(lowSlot) & 0xFFFF;
        int high = data.get(lowSlot + 1) & 0xFFFF;
        return low | (high << 16);
    }

    public static int getLow16(int value) {
        return value & 0xFFFF;
    }

    public static int getHigh16(int value) {
        return (value >>> 16) & 0xFFFF;
    }

    protected static void setInt32(SimpleContainerData data, int lowSlot, int value) {
        data.set(lowSlot, getLow16(value));
        data.set(lowSlot + 1, getHigh16(value));
    }

    protected static void writeBaseExtraData(RegistryFriendlyByteBuf buf, BlockPos pos, int speedPercent) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(speedPercent);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, expectedBlock);
    }
}
