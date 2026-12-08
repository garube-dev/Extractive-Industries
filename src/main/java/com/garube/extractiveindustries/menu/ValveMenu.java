package com.garube.extractiveindustries.menu;

import com.garube.extractiveindustries.block.ValveBlock;
import com.garube.extractiveindustries.block.ValveBlockEntity;
import com.garube.extractiveindustries.block.ValveKind;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Container menu for item, fluid, and energy inlet/outlet valves.
 */
public class ValveMenu extends AbstractContainerMenu {
    public static final int DATA_PRIMARY_LOW = 0;
    public static final int DATA_PRIMARY_HIGH = 1;
    public static final int DATA_MAX_LOW = 2;
    public static final int DATA_MAX_HIGH = 3;
    public static final int DATA_FLUID_ID = 4;
    public static final int DATA_AUTO_TRANSFER = 5;
    public static final int DATA_LINKED = 6;
    public static final int DATA_FACING = 7;
    public static final int DATA_COUNT = 8;

    public static final int BUTTON_TOGGLE_AUTO = 0;
    public static final int BUTTON_CYCLE_FACING = 1;

    private final ValveKind valveKind;
    private final BlockPos blockPos;
    private final Level level;
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final int valveSlotCount;

    public ValveMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(
                containerId,
                playerInventory,
                buf.readBlockPos(),
                buf.readEnum(ValveKind.class),
                new ItemStackHandler(ValveBlockEntity.ITEM_SLOTS),
                readInitialData(buf)
        );
    }

    public ValveMenu(int containerId, Inventory playerInventory, ValveBlockEntity valve) {
        this(
                containerId,
                playerInventory,
                valve.getBlockPos(),
                valve.getValveKind(),
                valve.getItemInventory(),
                valve.getData()
        );
    }

    private ValveMenu(
            int containerId,
            Inventory playerInventory,
            BlockPos pos,
            ValveKind valveKind,
            IItemHandler itemInventory,
            ContainerData data
    ) {
        super(ModMenus.VALVE.get(), containerId);
        this.valveKind = valveKind;
        this.blockPos = pos;
        this.level = playerInventory.player.level();
        this.access = ContainerLevelAccess.create(this.level, pos);
        this.data = data;

        if (valveKind.ioType() == ValveKind.IOType.ITEM) {
            for (int i = 0; i < ValveBlockEntity.ITEM_SLOTS; i++) {
                addSlot(new ItemValveSlot(itemInventory, i, 26 + i * 18, 44, valveKind.isInlet()));
            }
            this.valveSlotCount = ValveBlockEntity.ITEM_SLOTS;
        } else {
            this.valveSlotCount = 0;
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    private static SimpleContainerData readInitialData(RegistryFriendlyByteBuf buf) {
        SimpleContainerData initial = new SimpleContainerData(DATA_COUNT);
        boolean autoTransfer = buf.readBoolean();
        boolean linked = buf.readBoolean();
        Direction facing = buf.readEnum(Direction.class);
        int amount = buf.readVarInt();
        int capacity = buf.readVarInt();
        int fluidId = buf.readVarInt();
        initial.set(DATA_AUTO_TRANSFER, autoTransfer ? 1 : 0);
        initial.set(DATA_LINKED, linked ? 1 : 0);
        initial.set(DATA_FACING, facing.get3DDataValue());
        MachineMenu.setInt32(initial, DATA_PRIMARY_LOW, amount);
        MachineMenu.setInt32(initial, DATA_MAX_LOW, capacity);
        initial.set(DATA_FLUID_ID, fluidId);
        return initial;
    }

    public ValveKind getValveKind() {
        return valveKind;
    }

    public boolean isAutoTransfer() {
        return data.get(DATA_AUTO_TRANSFER) != 0;
    }

    public boolean isLinked() {
        return data.get(DATA_LINKED) != 0;
    }

    public Direction getFacing() {
        int val = Math.floorMod(data.get(DATA_FACING), 6);
        return Direction.from3DDataValue(val);
    }

    public int getPrimaryAmount() {
        return Math.max(0, MachineMenu.getInt32(data, DATA_PRIMARY_LOW));
    }

    public int getPrimaryCapacity() {
        return Math.max(1, MachineMenu.getInt32(data, DATA_MAX_LOW));
    }

    @Nullable
    public Fluid getStoredFluid() {
        if (valveKind.ioType() != ValveKind.IOType.FLUID) {
            return null;
        }
        int id = data.get(DATA_FLUID_ID);
        if (id < 0) {
            return null;
        }
        Fluid fluid = BuiltInRegistries.FLUID.byId(id);
        return fluid == Fluids.EMPTY ? null : fluid;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!stillValid(player)) {
            return false;
        }
        if (level.isClientSide) {
            return id == BUTTON_TOGGLE_AUTO || id == BUTTON_CYCLE_FACING;
        }
        if (!(level.getBlockEntity(blockPos) instanceof ValveBlockEntity valve)) {
            return false;
        }
        if (id == BUTTON_TOGGLE_AUTO) {
            valve.setAutoTransfer(!valve.isAutoTransfer());
            return true;
        }
        if (id == BUTTON_CYCLE_FACING) {
            BlockState state = level.getBlockState(blockPos);
            if (state.hasProperty(ValveBlock.FACING)) {
                Direction current = state.getValue(ValveBlock.FACING);
                Direction next = Direction.from3DDataValue((current.get3DDataValue() + 1) % 6);
                level.setBlock(blockPos, state.setValue(ValveBlock.FACING, next), Block.UPDATE_ALL);
            }
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int playerStart = valveSlotCount;
        int playerEnd = slots.size();

        if (index < valveSlotCount) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else if (valveKind.ioType() == ValveKind.IOType.ITEM && valveKind.isInlet()) {
            if (!moveItemStackTo(stack, 0, valveSlotCount, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            int hotbarStart = playerStart + 27;
            if (index < hotbarStart) {
                if (!moveItemStackTo(stack, hotbarStart, playerEnd, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, playerStart, hotbarStart, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.valveBlock(valveKind).get());
    }

    private static final class ItemValveSlot extends SlotItemHandler {
        private final boolean allowPlace;

        private ItemValveSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition, boolean allowPlace) {
            super(itemHandler, index, xPosition, yPosition);
            this.allowPlace = allowPlace;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return allowPlace && super.mayPlace(stack);
        }
    }
}
