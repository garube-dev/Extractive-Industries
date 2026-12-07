package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.menu.MultiblockMachineMenu;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModItems;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for 3x3x3 brick multiblock machines. Only operates when all 26 surrounding
 * positions of the 3x3x3 cube match the required casing block.
 */
public class MultiblockMachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_INPUT_A = 0;
    public static final int SLOT_INPUT_B = 1;
    public static final int SLOT_FUEL = 2;
    public static final int SLOT_OUTPUT = 3;
    public static final int INVENTORY_SIZE = 4;

    public static final int DATA_FORMED = 0;
    public static final int DATA_PROGRESS = 1;
    public static final int DATA_MAX_PROGRESS = 2;
    public static final int DATA_BURN_TIME = 3;
    public static final int DATA_BURN_DURATION = 4;
    public static final int DATA_COUNT = 5;

    private static final int STRUCTURE_CHECK_INTERVAL = 20;

    private record MachineRecipe(
            Predicate<ItemStack> inputA,
            int countA,
            @Nullable Predicate<ItemStack> inputB,
            int countB,
            ItemStack output,
            int processTicks
    ) {
        boolean matches(ItemStack stackA, ItemStack stackB) {
            if (!inputA.test(stackA) || stackA.getCount() < countA) {
                return false;
            }
            if (inputB == null) {
                return true;
            }
            return inputB.test(stackB) && stackB.getCount() >= countB;
        }
    }

    private static final List<MachineRecipe> COKE_OVEN_RECIPES = List.of(
            new MachineRecipe(s -> s.is(ItemTags.LOGS_THAT_BURN), 1, null, 0, new ItemStack(Items.CHARCOAL, 2), 160),
            new MachineRecipe(s -> s.is(ModItems.TAR_SAND.get()), 1, null, 0, new ItemStack(Items.COAL, 1), 200),
            new MachineRecipe(s -> s.is(ModItems.LIMESTONE.get()) || s.is(MaterialRegistry.getMaterial("calcium_carbonate").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("calcium_oxide").getPart(EiParts.DUST).asItem(), 1), 200)
    );

    private static final List<MachineRecipe> ALLOY_FOUNDRY_RECIPES = List.of(
            new MachineRecipe(
                    s -> s.is(Items.COPPER_INGOT) || s.is(MaterialRegistry.getMaterial("copper").getPart(EiParts.DUST).asItem()), 3,
                    s -> s.is(MaterialRegistry.getMaterial("tin").getPart(EiParts.INGOT).asItem()) || s.is(MaterialRegistry.getMaterial("tin").getPart(EiParts.DUST).asItem()), 1,
                    new ItemStack(ModItems.BRONZE_INGOT.get(), 4), 200
            ),
            new MachineRecipe(
                    s -> s.is(Items.COPPER_INGOT) || s.is(MaterialRegistry.getMaterial("copper").getPart(EiParts.DUST).asItem()), 3,
                    s -> s.is(MaterialRegistry.getMaterial("zinc").getPart(EiParts.INGOT).asItem()) || s.is(MaterialRegistry.getMaterial("zinc").getPart(EiParts.DUST).asItem()), 1,
                    new ItemStack(ModItems.BRASS_INGOT.get(), 4), 200
            )
    );

    private static final List<MachineRecipe> BLAST_FURNACE_RECIPES = List.of(
            new MachineRecipe(s -> s.is(ModItems.CASSITERITE_ORE.get()) || s.is(ModItems.RAW_CASSITERITE.get()) || s.is(MaterialRegistry.getMaterial("tin").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("tin").getPart(EiParts.INGOT).asItem(), 1), 160),
            new MachineRecipe(s -> s.is(ModItems.BAUXITE_ORE.get()) || s.is(ModItems.RAW_BAUXITE.get()) || s.is(MaterialRegistry.getMaterial("aluminum").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("aluminum").getPart(EiParts.INGOT).asItem(), 1), 200),
            new MachineRecipe(s -> s.is(ModItems.GALENA_ORE.get()) || s.is(ModItems.RAW_GALENA.get()) || s.is(MaterialRegistry.getMaterial("lead").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("lead").getPart(EiParts.INGOT).asItem(), 1), 160),
            new MachineRecipe(s -> s.is(ModItems.SPHALERITE_ORE.get()) || s.is(MaterialRegistry.getMaterial("zinc").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("zinc").getPart(EiParts.INGOT).asItem(), 1), 160),
            new MachineRecipe(s -> s.is(ModItems.MONAZITE_ORE.get()) || s.is(ModItems.RAW_MONAZITE.get()) || s.is(MaterialRegistry.getMaterial("neodynium").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("neodynium").getPart(EiParts.INGOT).asItem(), 1), 200),
            new MachineRecipe(s -> s.is(ModItems.BRONZE_DUST.get()), 1, null, 0, new ItemStack(ModItems.BRONZE_INGOT.get(), 1), 160),
            new MachineRecipe(s -> s.is(ModItems.BRASS_DUST.get()), 1, null, 0, new ItemStack(ModItems.BRASS_INGOT.get(), 1), 160),
            new MachineRecipe(s -> s.is(MaterialRegistry.getMaterial("silver").getPart(EiParts.DUST).asItem()), 1, null, 0, new ItemStack(MaterialRegistry.getMaterial("silver").getPart(EiParts.INGOT).asItem(), 1), 160),
            new MachineRecipe(s -> s.is(MaterialRegistry.getMaterial("copper").getPart(EiParts.DUST).asItem()) || s.is(Items.RAW_COPPER) || s.is(Items.COPPER_ORE), 1, null, 0, new ItemStack(Items.COPPER_INGOT, 1), 140),
            new MachineRecipe(s -> s.is(Items.RAW_IRON) || s.is(Items.IRON_ORE) || s.is(Items.DEEPSLATE_IRON_ORE), 1, null, 0, new ItemStack(Items.IRON_INGOT, 1), 160),
            new MachineRecipe(s -> s.is(Items.RAW_GOLD) || s.is(Items.GOLD_ORE) || s.is(Items.DEEPSLATE_GOLD_ORE), 1, null, 0, new ItemStack(Items.GOLD_INGOT, 1), 160)
    );

    private final MultiblockMachineType machineType;
    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == SLOT_OUTPUT) {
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

    public void refreshFormation(Level level) {
        formed = checkStructure(level, worldPosition, getBlockState().getValue(MultiblockMachineBlock.FACING), machineType.casingBlock());
    }

    public static boolean checkStructure(Level level, BlockPos controllerPos, Direction facing, Block requiredCasing) {
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();
        for (int depth = 0; depth <= 2; depth++) {
            for (int width = -1; width <= 1; width++) {
                for (int height = -1; height <= 1; height++) {
                    if (depth == 0 && width == 0 && height == 0) {
                        continue;
                    }
                    BlockPos checkPos = controllerPos
                            .relative(back, depth)
                            .relative(right, width)
                            .relative(Direction.UP, height);
                    if (!level.getBlockState(checkPos).is(requiredCasing)) {
                        return false;
                    }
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
            if (machine.burnTime > 0) {
                machine.burnTime--;
                dirty = true;
            }

            MachineRecipe recipe = machine.findMatchingRecipe();
            if (recipe != null && machine.canAcceptOutput(recipe.output())) {
                machine.maxProgress = recipe.processTicks();
                if (machine.burnTime <= 0) {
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
                    }
                }

                if (machine.burnTime > 0) {
                    machine.progress++;
                    dirty = true;
                    if (machine.progress >= machine.maxProgress) {
                        machine.craftRecipe(recipe);
                        machine.progress = 0;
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

    @Nullable
    private MachineRecipe findMatchingRecipe() {
        ItemStack stackA = inventory.getStackInSlot(SLOT_INPUT_A);
        ItemStack stackB = inventory.getStackInSlot(SLOT_INPUT_B);
        List<MachineRecipe> recipes = switch (machineType) {
            case COKE_OVEN -> COKE_OVEN_RECIPES;
            case ALLOY_FOUNDRY -> ALLOY_FOUNDRY_RECIPES;
            case BLAST_FURNACE -> BLAST_FURNACE_RECIPES;
        };
        for (MachineRecipe recipe : recipes) {
            if (recipe.matches(stackA, stackB)) {
                return recipe;
            }
            if (machineType.dualInput() && recipe.matches(stackB, stackA)) {
                return recipe;
            }
        }
        return null;
    }

    private boolean canAcceptOutput(ItemStack result) {
        ItemStack existing = inventory.getStackInSlot(SLOT_OUTPUT);
        if (existing.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(existing, result)
                && existing.getCount() + result.getCount() <= existing.getMaxStackSize();
    }

    private void craftRecipe(MachineRecipe recipe) {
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

        ItemStack existing = inventory.getStackInSlot(SLOT_OUTPUT);
        if (existing.isEmpty()) {
            inventory.setStackInSlot(SLOT_OUTPUT, recipe.output().copy());
        } else {
            existing.grow(recipe.output().getCount());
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
        }
        progress = tag.getInt("Progress");
        maxProgress = Math.max(1, tag.getInt("MaxProgress"));
        burnTime = tag.getInt("BurnTime");
        burnDuration = tag.getInt("BurnDuration");
    }
}
