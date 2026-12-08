package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.menu.MultiblockMachineMenu;
import com.garube.extractiveindustries.recipe.MultiblockRecipes;
import com.garube.extractiveindustries.recipe.MultiblockRecipes.MultiblockRecipe;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModFluids;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for 3x3x3 brick multiblock machines. Only operates when all 26 surrounding
 * positions of the 3x3x3 cube match the required casing block or a {@link ValveBlock}.
 */
public class MultiblockMachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int SLOT_OUTPUT_A = 3;
    public static final int SLOT_OUTPUT_B = 4;
    public static final int INVENTORY_SIZE = 5;

    public static final long MULTIBLOCK_EU_PER_TICK = 4L;

    public static final int DATA_FORMED = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_MAX_PROGRESS = 2;
    public static final int DATA_BURN_TIME = 3;
    public static final int DATA_BURN_DURATION = 4;
    public static final int DATA_COUNT = 5;

    private static final int STRUCTURE_CHECK_INTERVAL = 20;

    private final MultiblockMachineType machineType;
    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == SLOT_OUTPUT_A || slot == SLOT_OUTPUT_B) {
                return false;
            }
            if (slot == SLOT_FUEL) {
                return stack.getBurnTime(RecipeType.SMELTING) > 0;
            }
            if (slot == SLOT_INPUT_B && !machineType.dualInput()) {
                return false;
            }
            return true;
        }
    };

    private final List<BlockPos> linkedValves = new ArrayList<>();
    private boolean formed = false;
    private int progress = 0;
    private int maxProgress = 200;
    private int burnTime = 0;
    private int burnDuration = 0;
    private int structureCheckCooldown = 0;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_FORMED -> formed ? 1 : 0;
                case DATA_PROGRESS -> progress;
                case DATA_MAX_PROGRESS -> maxProgress;
                case DATA_BURN_TIME -> burnTime;
                case DATA_BURN_DURATION -> burnDuration;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_FORMED -> formed = value != 0;
                case DATA_PROGRESS -> progress = value;
                case DATA_MAX_PROGRESS -> maxProgress = value;
                case DATA_BURN_TIME -> burnTime = value;
                case DATA_BURN_DURATION -> burnDuration = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public MultiblockMachineBlockEntity(MultiblockMachineType machineType, BlockPos pos, BlockState state) {
        super(resolveType(machineType), pos, state);
        this.machineType = machineType;
    }

    private static BlockEntityType<?> resolveType(MultiblockMachineType type) {
        return switch (type) {
            case COKE_OVEN -> ModBlockEntities.COKE_OVEN.get();
            case ALLOY_FOUNDRY -> ModBlockEntities.ALLOY_FOUNDRY.get();
            case BLAST_FURNACE -> ModBlockEntities.BLAST_FURNACE.get();
            case KILN -> ModBlockEntities.KILN.get();
            case CHARCOAL_FURNACE -> ModBlockEntities.CHARCOAL_FURNACE.get();
        };
    }

    public MultiblockMachineType getMachineType() {
        return machineType;
    }

    public IItemHandler getItemHandler() {
        return inventory;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ContainerData getData() {
        return data;
    }

    public boolean isFormed() {
        return formed;
    }

    public List<BlockPos> getLinkedValves() {
        return List.copyOf(linkedValves);
    }

    public void refreshFormation(Level level) {
        Direction facing = getBlockState().getValue(MultiblockMachineBlock.FACING);
        List<BlockPos> foundValves = new ArrayList<>();
        boolean isComplete = checkStructure(level, worldPosition, facing, machineType, foundValves);
        formed = isComplete;

        if (!isComplete) {
            unlinkValves(level);
            return;
        }

        Set<BlockPos> newSet = new HashSet<>(foundValves);
        for (BlockPos oldPos : linkedValves) {
            if (!newSet.contains(oldPos) && level.getBlockEntity(oldPos) instanceof ValveBlockEntity oldValve) {
                if (worldPosition.equals(oldValve.getLinkedControllerPos())) {
                    oldValve.setLinkedControllerPos(null);
                }
            }
        }
        linkedValves.clear();
        linkedValves.addAll(foundValves);
        for (BlockPos valvePos : linkedValves) {
            if (level.getBlockEntity(valvePos) instanceof ValveBlockEntity valve) {
                valve.setLinkedControllerPos(worldPosition);
            }
        }
    }

    public void unlinkValves(Level level) {
        for (BlockPos oldPos : linkedValves) {
            if (level.getBlockEntity(oldPos) instanceof ValveBlockEntity oldValve
                    && worldPosition.equals(oldValve.getLinkedControllerPos())) {
                oldValve.setLinkedControllerPos(null);
            }
        }
        linkedValves.clear();
    }

    public static boolean checkStructure(
            Level level,
            BlockPos controllerPos,
            Direction facing,
            MultiblockMachineType machineType
    ) {
        return checkStructure(level, controllerPos, facing, machineType, null);
    }

    public static boolean checkStructure(Level level, BlockPos controllerPos, Direction facing, Block requiredCasing) {
        return checkStructure(level, controllerPos, facing, requiredCasing, -1, 1, null);
    }

    private static boolean checkStructure(
            Level level,
            BlockPos controllerPos,
            Direction facing,
            MultiblockMachineType machineType,
            @Nullable List<BlockPos> foundValves
    ) {
        return checkStructure(
                level,
                controllerPos,
                facing,
                machineType.casingBlock(),
                machineType.minHeight(),
                machineType.maxHeight(),
                foundValves
        );
    }

    private static boolean checkStructure(
            Level level,
            BlockPos controllerPos,
            Direction facing,
            Block requiredCasing,
            int minHeight,
            int maxHeight,
            @Nullable List<BlockPos> foundValves
    ) {
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();
        for (int depth = 0; depth <= 2; depth++) {
            for (int width = -1; width <= 1; width++) {
                for (int height = minHeight; height <= maxHeight; height++) {
                    if (depth == 0 && width == 0 && height == 0) {
                        continue;
                    }
                    BlockPos checkPos = controllerPos
                            .relative(back, depth)
                            .relative(right, width)
                            .relative(Direction.UP, height);
                    BlockState state = level.getBlockState(checkPos);
                    boolean isCenter = depth == 1 && width == 0 && height > minHeight && height < maxHeight;
                    if (isCenter) {
                        if (!state.isAir()) {
                            return false;
                        }
                        continue;
                    }
                    if (state.is(requiredCasing)) {
                        continue;
                    }
                    if (state.getBlock() instanceof ValveBlock) {
                        if (foundValves != null) {
                            foundValves.add(checkPos.immutable());
                        }
                        continue;
                    }
                    return false;
                }
            }
        }
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MultiblockMachineBlockEntity machine) {
        if (machine.structureCheckCooldown-- <= 0) {
            machine.structureCheckCooldown = STRUCTURE_CHECK_INTERVAL;
            machine.refreshFormation(level);
        }

        boolean wasLit = state.getValue(MultiblockMachineBlock.LIT);
        boolean dirty = false;

        if (!machine.formed) {
            if (machine.progress > 0) {
                machine.progress = 0;
                dirty = true;
            }
            if (machine.burnTime > 0) {
                machine.burnTime = 0;
                dirty = true;
            }
        } else {
            if (machine.pullFromItemInletValves(level)) {
                dirty = true;
            }
            if (machine.pushToItemOutletValves(level)) {
                dirty = true;
            }

            if (machine.burnTime > 0) {
                machine.burnTime--;
                dirty = true;
            }

            MultiblockRecipe recipe = machine.findMatchingRecipe();
            if (recipe != null && machine.canAcceptOutputs(recipe)) {
                machine.maxProgress = recipe.processTicks();
                if (machine.burnTime <= 0) {
                    if (machine.tryConsumeEnergyFromValves(level, MULTIBLOCK_EU_PER_TICK)) {
                        machine.burnTime = 1;
                        machine.burnDuration = 1;
                        dirty = true;
                    } else {
                        ItemStack fuelStack = machine.inventory.getStackInSlot(SLOT_FUEL);
                        int fuelTicks = fuelStack.getBurnTime(RecipeType.SMELTING);
                        if (fuelTicks > 0) {
                            machine.burnTime = fuelTicks;
                            machine.burnDuration = fuelTicks;
                            if (fuelStack.hasCraftingRemainingItem()) {
                                machine.inventory.setStackInSlot(SLOT_FUEL, fuelStack.getCraftingRemainingItem());
                            } else {
                                fuelStack.shrink(1);
                            }
                            dirty = true;
                        } else {
                            int fluidFuelTicks = machine.tryConsumeFluidFuelFromValves(level);
                            if (fluidFuelTicks > 0) {
                                machine.burnTime = fluidFuelTicks;
                                machine.burnDuration = fluidFuelTicks;
                                dirty = true;
                            }
                        }
                    }
                }

                if (machine.burnTime > 0) {
                    machine.progress++;
                    dirty = true;
                    if (machine.progress >= machine.maxProgress) {
                        machine.craftRecipe(recipe);
                        machine.progress = 0;
                        machine.pushToItemOutletValves(level);
                    }
                } else if (machine.progress > 0) {
                    machine.progress = Math.max(0, machine.progress - 2);
                    dirty = true;
                }
            } else if (machine.progress > 0) {
                machine.progress = 0;
                dirty = true;
            }
        }

        boolean isLit = machine.formed && machine.burnTime > 0;
        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(MultiblockMachineBlock.LIT, isLit), Block.UPDATE_ALL);
            dirty = true;
        }
        if (dirty) {
            machine.setChanged();
        }
    }

    private boolean pullFromItemInletValves(Level level) {
        if (linkedValves.isEmpty()) {
            return false;
        }
        boolean movedAny = false;
        for (BlockPos valvePos : linkedValves) {
            if (!(level.getBlockEntity(valvePos) instanceof ValveBlockEntity valve)
                    || valve.getValveKind() != ValveKind.ITEM_INLET) {
                continue;
            }
            ItemStackHandler valveInv = valve.getItemInventory();
            for (int slot = 0; slot < valveInv.getSlots(); slot++) {
                ItemStack stack = valveInv.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                boolean isRecipeInput = MultiblockRecipes.acceptsAsRecipeInput(machineType, stack);
                boolean isFuel = stack.getBurnTime(RecipeType.SMELTING) > 0;

                if (isRecipeInput) {
                    ItemStack remaining = insertIntoControllerInputs(stack.copy());
                    int moved = stack.getCount() - remaining.getCount();
                    if (moved > 0) {
                        valveInv.extractItem(slot, moved, false);
                        movedAny = true;
                        continue;
                    }
                }
                if (isFuel && !isRecipeInput) {
                    ItemStack remaining = inventory.insertItem(SLOT_FUEL, stack.copy(), false);
                    int moved = stack.getCount() - remaining.getCount();
                    if (moved > 0) {
                        valveInv.extractItem(slot, moved, false);
                        movedAny = true;
                    }
                }
            }
        }
        return movedAny;
    }

    private ItemStack insertIntoControllerInputs(ItemStack stack) {
        ItemStack slotA = inventory.getStackInSlot(SLOT_INPUT_A);
        ItemStack slotB = inventory.getStackInSlot(SLOT_INPUT_B);

        if (!machineType.dualInput()) {
            return inventory.insertItem(SLOT_INPUT_A, stack, false);
        }

        if (!slotA.isEmpty() && ItemStack.isSameItemSameComponents(slotA, stack)) {
            return inventory.insertItem(SLOT_INPUT_A, stack, false);
        }
        if (!slotB.isEmpty() && ItemStack.isSameItemSameComponents(slotB, stack)) {
            return inventory.insertItem(SLOT_INPUT_B, stack, false);
        }
        if (slotA.isEmpty()) {
            return inventory.insertItem(SLOT_INPUT_A, stack, false);
        }
        return inventory.insertItem(SLOT_INPUT_B, stack, false);
    }

    private boolean pushToItemOutletValves(Level level) {
        if (linkedValves.isEmpty()) {
            return false;
        }
        boolean movedAny = false;
        int[] outputSlots = machineType.dualOutput()
                ? new int[]{SLOT_OUTPUT_A, SLOT_OUTPUT_B}
                : new int[]{SLOT_OUTPUT_A};

        for (int outSlot : outputSlots) {
            ItemStack inSlot = inventory.getStackInSlot(outSlot);
            if (inSlot.isEmpty()) {
                continue;
            }
            for (BlockPos valvePos : linkedValves) {
                if (!(level.getBlockEntity(valvePos) instanceof ValveBlockEntity valve)
                        || valve.getValveKind() != ValveKind.ITEM_OUTLET) {
                    continue;
                }
                ItemStack remainder = ItemHandlerHelper.insertItemStacked(valve.getItemInventory(), inSlot.copy(), false);
                int moved = inSlot.getCount() - remainder.getCount();
                if (moved > 0) {
                    inventory.extractItem(outSlot, moved, false);
                    inSlot = inventory.getStackInSlot(outSlot);
                    movedAny = true;
                    if (inSlot.isEmpty()) {
                        break;
                    }
                }
            }
        }
        return movedAny;
    }

    private boolean tryConsumeEnergyFromValves(Level level, long euNeeded) {
        for (BlockPos valvePos : linkedValves) {
            if (level.getBlockEntity(valvePos) instanceof ValveBlockEntity valve
                    && valve.getValveKind() == ValveKind.ENERGY_INLET
                    && valve.consumeEu(euNeeded)) {
                return true;
            }
        }
        return false;
    }

    private int tryConsumeFluidFuelFromValves(Level level) {
        for (BlockPos valvePos : linkedValves) {
            if (!(level.getBlockEntity(valvePos) instanceof ValveBlockEntity valve)
                    || valve.getValveKind() != ValveKind.FLUID_INLET) {
                continue;
            }
            FluidTank tank = valve.getFluidTank();
            FluidStack fluid = tank.getFluid();
            if (fluid.getAmount() < 10) {
                continue;
            }
            int burnPer10Mb = getFluidFuelBurnTicksPer10Mb(fluid);
            if (burnPer10Mb > 0) {
                FluidStack drained = tank.drain(10, IFluidHandler.FluidAction.EXECUTE);
                if (drained.getAmount() == 10) {
                    return burnPer10Mb;
                }
            }
        }
        return 0;
    }

    private static int getFluidFuelBurnTicksPer10Mb(FluidStack fluid) {
        if (fluid.is(FluidTags.LAVA)) {
            return 200;
        }
        if (fluid.is(ModFluids.ETHANOL.get()) || fluid.is(ModFluids.LIGHT_CRUDE_OIL.get())) {
            return 120;
        }
        if (fluid.is(ModFluids.SOUR_CRUDE_OIL.get()) || fluid.is(ModFluids.HEAVY_CRUDE_OIL.get())) {
            return 90;
        }
        return 0;
    }

    @Nullable
    private MultiblockRecipe findMatchingRecipe() {
        ItemStack stackA = inventory.getStackInSlot(SLOT_INPUT_A);
        ItemStack stackB = inventory.getStackInSlot(SLOT_INPUT_B);
        List<MultiblockRecipe> recipes = MultiblockRecipes.getRecipes(machineType);
        for (boolean dualPass : new boolean[]{true, false}) {
            for (MultiblockRecipe recipe : recipes) {
                if ((recipe.inputB() != null) != dualPass) {
                    continue;
                }
                if (recipe.matches(stackA, stackB)) {
                    return recipe;
                }
                if (machineType.dualInput() && recipe.matches(stackB, stackA)) {
                    return recipe;
                }
            }
        }
        return null;
    }

    private boolean canAcceptOutputs(MultiblockRecipe recipe) {
        ItemStack outA = recipe.outputA();
        ItemStack outB = recipe.outputB();
        if (outB.isEmpty()) {
            if (!machineType.dualOutput()) {
                return canInsertIntoSlot(SLOT_OUTPUT_A, outA);
            }
            return canInsertIntoSlot(SLOT_OUTPUT_A, outA) || canInsertIntoSlot(SLOT_OUTPUT_B, outA);
        }
        if (!machineType.dualOutput()) {
            return false;
        }
        return (canInsertIntoSlot(SLOT_OUTPUT_A, outA) && canInsertIntoSlot(SLOT_OUTPUT_B, outB))
                || (canInsertIntoSlot(SLOT_OUTPUT_A, outB) && canInsertIntoSlot(SLOT_OUTPUT_B, outA));
    }

    private boolean canInsertIntoSlot(int slot, ItemStack result) {
        if (result.isEmpty()) {
            return true;
        }
        ItemStack existing = inventory.getStackInSlot(slot);
        int limit = Math.min(inventory.getSlotLimit(slot), result.getMaxStackSize());
        if (existing.isEmpty()) {
            return result.getCount() <= limit;
        }
        return ItemStack.isSameItemSameComponents(existing, result)
                && existing.getCount() + result.getCount() <= Math.min(limit, existing.getMaxStackSize());
    }

    private void insertIntoSlot(int slot, ItemStack result) {
        if (result.isEmpty()) {
            return;
        }
        ItemStack existing = inventory.getStackInSlot(slot);
        if (existing.isEmpty()) {
            inventory.setStackInSlot(slot, result.copy());
        } else {
            existing.grow(result.getCount());
        }
    }

    private void craftRecipe(MultiblockRecipe recipe) {
        ItemStack stackA = inventory.getStackInSlot(SLOT_INPUT_A);
        ItemStack stackB = inventory.getStackInSlot(SLOT_INPUT_B);
        if (recipe.matches(stackA, stackB)) {
            stackA.shrink(recipe.countA());
            if (recipe.inputB() != null) {
                stackB.shrink(recipe.countB());
            }
        } else if (machineType.dualInput() && recipe.matches(stackB, stackA)) {
            stackB.shrink(recipe.countA());
            if (recipe.inputB() != null) {
                stackA.shrink(recipe.countB());
            }
        }

        ItemStack outA = recipe.outputA();
        ItemStack outB = recipe.outputB();
        if (outB.isEmpty()) {
            if (!machineType.dualOutput()) {
                insertIntoSlot(SLOT_OUTPUT_A, outA);
            } else {
                ItemStack existingA = inventory.getStackInSlot(SLOT_OUTPUT_A);
                ItemStack existingB = inventory.getStackInSlot(SLOT_OUTPUT_B);
                if (!existingA.isEmpty() && canInsertIntoSlot(SLOT_OUTPUT_A, outA)) {
                    insertIntoSlot(SLOT_OUTPUT_A, outA);
                } else if (!existingB.isEmpty() && canInsertIntoSlot(SLOT_OUTPUT_B, outA)) {
                    insertIntoSlot(SLOT_OUTPUT_B, outA);
                } else if (canInsertIntoSlot(SLOT_OUTPUT_A, outA)) {
                    insertIntoSlot(SLOT_OUTPUT_A, outA);
                } else {
                    insertIntoSlot(SLOT_OUTPUT_B, outA);
                }
            }
            return;
        }

        ItemStack existingA = inventory.getStackInSlot(SLOT_OUTPUT_A);
        ItemStack existingB = inventory.getStackInSlot(SLOT_OUTPUT_B);
        boolean directFits = canInsertIntoSlot(SLOT_OUTPUT_A, outA) && canInsertIntoSlot(SLOT_OUTPUT_B, outB);
        boolean swappedFits = canInsertIntoSlot(SLOT_OUTPUT_A, outB) && canInsertIntoSlot(SLOT_OUTPUT_B, outA);
        boolean preferSwapped = swappedFits && (
                (!existingA.isEmpty() && ItemStack.isSameItemSameComponents(existingA, outB))
                        || (!existingB.isEmpty() && ItemStack.isSameItemSameComponents(existingB, outA))
        );
        if (!directFits || preferSwapped) {
            insertIntoSlot(SLOT_OUTPUT_A, outB);
            insertIntoSlot(SLOT_OUTPUT_B, outA);
        } else {
            insertIntoSlot(SLOT_OUTPUT_A, outA);
            insertIntoSlot(SLOT_OUTPUT_B, outB);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeEnum(machineType);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.extractiveindustries." + machineType.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MultiblockMachineMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", inventory.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("BurnTime", burnTime);
        tag.putInt("BurnDuration", burnDuration);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
            if (inventory.getSlots() != INVENTORY_SIZE) {
                List<ItemStack> saved = new ArrayList<>(INVENTORY_SIZE);
                int copyCount = Math.min(inventory.getSlots(), INVENTORY_SIZE);
                for (int i = 0; i < copyCount; i++) {
                    saved.add(inventory.getStackInSlot(i));
                }
                inventory.setSize(INVENTORY_SIZE);
                for (int i = 0; i < saved.size(); i++) {
                    inventory.setStackInSlot(i, saved.get(i));
                }
            }
        }
        progress = tag.getInt("Progress");
        maxProgress = Math.max(1, tag.getInt("MaxProgress"));
        burnTime = tag.getInt("BurnTime");
        burnDuration = tag.getInt("BurnDuration");
    }
}
