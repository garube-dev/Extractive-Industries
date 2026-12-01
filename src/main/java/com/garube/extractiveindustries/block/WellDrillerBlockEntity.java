package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.menu.WellDrillerMenu;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Powered vertical well driller that mines solid blocks straight down beneath itself,
 * extending a {@link PumpPipeBlock} shaft and exporting collected drops to adjacent inventories.
 */
public class WellDrillerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int BUFFER_SLOTS = 27;
    public static final long ENERGY_CAPACITY_EU = 8_000L;
    public static final long MAX_ENERGY_RECEIVE_EU = 256L;
    public static final long EU_PER_TICK = 8L;
    public static final int MAX_DRILL_DEPTH = 256;

    private final ExtractiveEnergyStorage energyStorage = new ExtractiveEnergyStorage(
            ENERGY_CAPACITY_EU,
            MAX_ENERGY_RECEIVE_EU,
            0L,
            EnergyTier.ANY,
            this::setChanged
    );

    private final ItemStackHandler itemBuffer = new ItemStackHandler(BUFFER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler extractOnlyHandler = MachineTransferHelper.createExtractOnlyHandler(itemBuffer);

    private int progress;
    private boolean finished;
    private int speedPercent = MachineMenu.DEFAULT_SPEED_PERCENT;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case WellDrillerMenu.DATA_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getEuStored());
                case WellDrillerMenu.DATA_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getEuStored());
                case WellDrillerMenu.DATA_MAX_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getMaxEuStored());
                case WellDrillerMenu.DATA_MAX_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getMaxEuStored());
                case WellDrillerMenu.DATA_SPEED_PERCENT -> speedPercent;
                case WellDrillerMenu.DATA_EFFECTIVE_TICKS -> getEffectiveWorkTicks();
                case WellDrillerMenu.DATA_DEPTH -> getCurrentPipeDepth();
                case WellDrillerMenu.DATA_STATUS -> getStatusCode();
                case WellDrillerMenu.DATA_TARGET_Y_LOW -> MachineMenu.getLow16(getNextTargetY());
                case WellDrillerMenu.DATA_TARGET_Y_HIGH -> MachineMenu.getHigh16(getNextTargetY());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == WellDrillerMenu.DATA_SPEED_PERCENT) {
                setSpeedPercent(value);
            }
        }

        @Override
        public int getCount() {
            return WellDrillerMenu.DATA_COUNT;
        }
    };

    public WellDrillerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WELL_DRILLER.get(), pos, state);
    }

    public int getSpeedPercent() {
        return speedPercent;
    }

    public void setSpeedPercent(int speedPercent) {
        int clamped = MachineMenu.clampSpeedPercent(speedPercent);
        if (this.speedPercent != clamped) {
            this.speedPercent = clamped;
            setChanged();
        }
    }

    public int getEffectiveWorkTicks() {
        return Math.max(1, Math.round(Config.WELL_DRILLER_WORK_TICKS.getAsInt() * 100.0F / speedPercent));
    }

    public int getCurrentPipeDepth() {
        if (level == null) {
            return 0;
        }
        int pipes = 0;
        while (pipes < MAX_DRILL_DEPTH) {
            BlockPos checkPos = worldPosition.below(pipes + 1);
            if (!level.isInWorldBounds(checkPos) || !level.getBlockState(checkPos).is(ModBlocks.PUMP_PIPE.get())) {
                break;
            }
            pipes++;
        }
        return pipes;
    }

    private int getNextTargetY() {
        return worldPosition.getY() - (getCurrentPipeDepth() + 1);
    }

    private int getStatusCode() {
        if (finished) {
            return WellDrillerMenu.STATUS_FINISHED;
        }
        if (energyStorage.getEuStored() < EU_PER_TICK) {
            return WellDrillerMenu.STATUS_LOW_POWER;
        }
        if (!MachineTransferHelper.hasBufferSpace(itemBuffer)) {
            return WellDrillerMenu.STATUS_BUFFER_FULL;
        }
        return WellDrillerMenu.STATUS_DRILLING;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.extractiveindustries.well_driller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new WellDrillerMenu(containerId, worldPosition, level, containerData);
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeVarInt(speedPercent);
        buf.writeVarInt((int) energyStorage.getEuStored());
        buf.writeVarInt((int) energyStorage.getMaxEuStored());
        buf.writeVarInt(getEffectiveWorkTicks());
        buf.writeVarInt(getCurrentPipeDepth());
        buf.writeVarInt(getStatusCode());
        buf.writeVarInt(getNextTargetY());
    }

    public ExtractiveEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public IItemHandler getExtractOnlyHandler() {
        return extractOnlyHandler;
    }

    public ItemStackHandler getItemBuffer() {
        return itemBuffer;
    }

    public boolean isFinished() {
        return finished;
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(itemBuffer.getSlots());
        for (int i = 0; i < itemBuffer.getSlots(); i++) {
            container.setItem(i, itemBuffer.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, container);
    }

    public void removePipeColumn(Level level) {
        for (int depth = 1; depth <= MAX_DRILL_DEPTH; depth++) {
            BlockPos pipePos = worldPosition.below(depth);
            if (!level.isInWorldBounds(pipePos) || !level.getBlockState(pipePos).is(ModBlocks.PUMP_PIPE.get())) {
                break;
            }
            level.setBlock(pipePos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WellDrillerBlockEntity driller) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        MachineTransferHelper.pushItemsToNeighbors(serverLevel, pos, driller.itemBuffer);

        if (driller.finished) {
            return;
        }

        int nextDepth = driller.getCurrentPipeDepth() + 1;
        BlockPos drillPos = pos.below(nextDepth);
        if (nextDepth > MAX_DRILL_DEPTH || !driller.canDrillBlock(serverLevel, drillPos)) {
            driller.finished = true;
            driller.progress = 0;
            driller.setChanged();
            return;
        }

        if (driller.energyStorage.getEuStored() < EU_PER_TICK || !MachineTransferHelper.hasBufferSpace(driller.itemBuffer)) {
            driller.progress = 0;
            return;
        }

        driller.energyStorage.setEuStored(driller.energyStorage.getEuStored() - EU_PER_TICK);
        driller.progress++;
        if (driller.progress >= driller.getEffectiveWorkTicks()) {
            driller.progress = 0;
            driller.performDrillStep(serverLevel, drillPos);
            MachineTransferHelper.pushItemsToNeighbors(serverLevel, pos, driller.itemBuffer);
        }
    }

    private boolean canDrillBlock(ServerLevel level, BlockPos drillPos) {
        if (!level.isInWorldBounds(drillPos) || !level.isLoaded(drillPos)) {
            return false;
        }
        BlockState state = level.getBlockState(drillPos);
        if (state.is(ModBlocks.PUMP_PIPE.get()) || state.is(ModBlocks.WELL_DRILLER.get())) {
            return false;
        }
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return true;
        }
        return state.getDestroySpeed(level, drillPos) >= 0.0F;
    }

    private void performDrillStep(ServerLevel level, BlockPos drillPos) {
        BlockState targetState = level.getBlockState(drillPos);
        if (!canDrillBlock(level, drillPos)) {
            return;
        }
        if (!targetState.isAir() && targetState.getFluidState().isEmpty()) {
            MachineTransferHelper.collectDrops(level, worldPosition, drillPos, targetState, itemBuffer);
        }
        level.setBlock(drillPos, ModBlocks.PUMP_PIPE.get().defaultBlockState(), 3);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        energyStorage.save(tag, registries);
        tag.put("Items", itemBuffer.serializeNBT(registries));
        tag.putInt("DrillProgress", progress);
        tag.putBoolean("Finished", finished);
        tag.putInt("SpeedPercent", speedPercent);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.load(tag, registries);
        if (tag.contains("Items")) {
            itemBuffer.deserializeNBT(registries, tag.getCompound("Items"));
        }
        progress = tag.getInt("DrillProgress");
        finished = tag.getBoolean("Finished");
        if (tag.contains("SpeedPercent")) {
            speedPercent = MachineMenu.clampSpeedPercent(tag.getInt("SpeedPercent"));
        }
    }
}
