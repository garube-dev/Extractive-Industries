package com.garube.extractiveindustries.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Shared inventory collection and neighbor auto-output helpers for mining machines.
 */
public final class MachineTransferHelper {
    private MachineTransferHelper() {
    }

    public static IItemHandler createExtractOnlyHandler(ItemStackHandler itemBuffer) {
        return new IItemHandler() {
            @Override
            public int getSlots() {
                return itemBuffer.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return itemBuffer.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return stack;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return itemBuffer.extractItem(slot, amount, simulate);
            }

            @Override
            public int getSlotLimit(int slot) {
                return itemBuffer.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return false;
            }
        };
    }

    public static void collectDrops(
            ServerLevel level,
            BlockPos machinePos,
            BlockPos targetPos,
            BlockState targetState,
            ItemStackHandler itemBuffer
    ) {
        ItemStack virtualPickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        List<ItemStack> drops = Block.getDrops(
                targetState,
                level,
                targetPos,
                level.getBlockEntity(targetPos),
                null,
                virtualPickaxe
        );
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(itemBuffer, drop, false);
                if (!remainder.isEmpty()) {
                    Containers.dropItemStack(
                            level,
                            machinePos.getX() + 0.5D,
                            machinePos.getY() + 1.0D,
                            machinePos.getZ() + 0.5D,
                            remainder
                    );
                }
            }
        }
    }

    public static boolean hasBufferSpace(ItemStackHandler itemBuffer) {
        for (int i = 0; i < itemBuffer.getSlots(); i++) {
            if (itemBuffer.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void pushItemsToNeighbors(ServerLevel level, BlockPos machinePos, ItemStackHandler itemBuffer) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = machinePos.relative(direction);
            IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, direction.getOpposite());
            if (target == null) {
                continue;
            }
            for (int slot = 0; slot < itemBuffer.getSlots(); slot++) {
                ItemStack inSlot = itemBuffer.getStackInSlot(slot);
                if (inSlot.isEmpty()) {
                    continue;
                }
                ItemStack toInsert = inSlot.copy();
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(target, toInsert, false);
                int moved = inSlot.getCount() - remainder.getCount();
                if (moved > 0) {
                    itemBuffer.extractItem(slot, moved, false);
                }
            }
        }
    }
}
