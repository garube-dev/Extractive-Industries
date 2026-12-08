package com.garube.extractiveindustries.menu;

import com.garube.extractiveindustries.block.MultiblockMachineBlockEntity;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * Shared container menu for 3x3x3 multiblock machines.
 */
public class MultiblockMachineMenu extends AbstractContainerMenu {
    private final MultiblockMachineType machineType;
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final int machineSlotCount;
    private final int fuelSlotIndex;
    private final int outputStartIndex;

    public MultiblockMachineMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(
                containerId,
                playerInventory,
                buf.readBlockPos(),
                buf.readEnum(MultiblockMachineType.class),
                new ItemStackHandler(MultiblockMachineBlockEntity.INVENTORY_SIZE),
                new SimpleContainerData(MultiblockMachineBlockEntity.DATA_COUNT)
        );
    }

    public MultiblockMachineMenu(int containerId, Inventory playerInventory, MultiblockMachineBlockEntity machine) {
        this(
                containerId,
                playerInventory,
                machine.getBlockPos(),
                machine.getMachineType(),
                machine.getInventory(),
                machine.getData()
        );
    }

    private MultiblockMachineMenu(
            int containerId,
            Inventory playerInventory,
            BlockPos pos,
            MultiblockMachineType machineType,
            IItemHandler inventory,
            ContainerData data
    ) {
        super(ModMenus.MULTIBLOCK_MACHINE.get(), containerId);
        this.machineType = machineType;
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
        this.data = data;

        if (machineType.dualInput() && machineType.dualOutput()) {
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_INPUT_A, 44, 26));
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_INPUT_B, 66, 26));
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_FUEL, 55, 62));
            addSlot(new OutputSlot(inventory, MultiblockMachineBlockEntity.SLOT_OUTPUT_A, 120, 44));
            addSlot(new OutputSlot(inventory, MultiblockMachineBlockEntity.SLOT_OUTPUT_B, 142, 44));
            this.fuelSlotIndex = 2;
            this.outputStartIndex = 3;
            this.machineSlotCount = 5;
        } else if (machineType.dualInput()) {
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_INPUT_A, 44, 26));
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_INPUT_B, 66, 26));
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_FUEL, 55, 62));
            addSlot(new OutputSlot(inventory, MultiblockMachineBlockEntity.SLOT_OUTPUT_A, 124, 44));
            this.fuelSlotIndex = 2;
            this.outputStartIndex = 3;
            this.machineSlotCount = 4;
        } else {
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_INPUT_A, 55, 26));
            addSlot(new SlotItemHandler(inventory, MultiblockMachineBlockEntity.SLOT_FUEL, 55, 62));
            addSlot(new OutputSlot(inventory, MultiblockMachineBlockEntity.SLOT_OUTPUT_A, 124, 44));
            this.fuelSlotIndex = 1;
            this.outputStartIndex = 2;
            this.machineSlotCount = 3;
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 92 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 150));
        }

        addDataSlots(data);
    }

    public MultiblockMachineType getMachineType() {
        return machineType;
    }

    public boolean isFormed() {
        return data.get(MultiblockMachineBlockEntity.DATA_FORMED) != 0;
    }

    public int getProgress() {
        return data.get(MultiblockMachineBlockEntity.DATA_PROGRESS);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(MultiblockMachineBlockEntity.DATA_MAX_PROGRESS));
    }

    public int getBurnTime() {
        return data.get(MultiblockMachineBlockEntity.DATA_BURN_TIME);
    }

    public int getBurnDuration() {
        return Math.max(1, data.get(MultiblockMachineBlockEntity.DATA_BURN_DURATION));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        int invStart = machineSlotCount;
        int invEnd = slots.size();

        if (index >= outputStartIndex && index < machineSlotCount) {
            if (!moveItemStackTo(stack, invStart, invEnd, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, copy);
        } else if (index < machineSlotCount) {
            if (!moveItemStackTo(stack, invStart, invEnd, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (stack.getBurnTime(RecipeType.SMELTING) > 0) {
                if (!moveItemStackTo(stack, fuelSlotIndex, fuelSlotIndex + 1, false)
                        && !moveItemStackTo(stack, 0, fuelSlotIndex, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, fuelSlotIndex, false)) {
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
        Block expected = switch (machineType) {
            case COKE_OVEN -> ModBlocks.COKE_OVEN.get();
            case ALLOY_FOUNDRY -> ModBlocks.ALLOY_FOUNDRY.get();
            case BLAST_FURNACE -> ModBlocks.BLAST_FURNACE.get();
            case KILN -> ModBlocks.KILN.get();
            case CHARCOAL_FURNACE -> ModBlocks.CHARCOAL_FURNACE.get();
        };
        return stillValid(access, player, expected);
    }

    private static final class OutputSlot extends SlotItemHandler {
        private OutputSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }
}
