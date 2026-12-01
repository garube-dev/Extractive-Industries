package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.menu.TunnelBorerMenu;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Powered horizontal quarry-equivalent machine that erects a gantry collar around the tunnel
 * entrance and excavates forward slice by slice (top-to-bottom within each vertical cross-section).
 */
public class TunnelBorerBlockEntity extends BlockEntity implements MenuProvider {
    public static final int BUFFER_SLOTS = 27;
    public static final long ENERGY_CAPACITY_EU = 16_000L;
    public static final long MAX_ENERGY_RECEIVE_EU = 512L;
    public static final long EU_PER_TICK = 16L;
    public static final int FRAME_LENGTH = 4;
    public static final int MIN_DIAMETER = 3;
    public static final int MAX_DIAMETER = 33;
    private static final int MAX_AIR_SCAN_PER_TICK = 81;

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

    private int miningSize;
    private int frameIndex;
    private boolean frameComplete;
    private boolean finished;
    private int scanBoreIndex = 1;
    private int scanDy;
    private int scanSideIndex;
    private int workTicks;
    private int speedPercent = MachineMenu.DEFAULT_SPEED_PERCENT;
    @Nullable
    private BlockPos targetPos;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case TunnelBorerMenu.DATA_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getEuStored());
                case TunnelBorerMenu.DATA_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getEuStored());
                case TunnelBorerMenu.DATA_MAX_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getMaxEuStored());
                case TunnelBorerMenu.DATA_MAX_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getMaxEuStored());
                case TunnelBorerMenu.DATA_SPEED_PERCENT -> speedPercent;
                case TunnelBorerMenu.DATA_DIAMETER -> getDiameter();
                case TunnelBorerMenu.DATA_MINE_TICKS -> getEffectiveMineTicks();
                case TunnelBorerMenu.DATA_FRAME_TICKS -> getEffectiveFrameTicks();
                case TunnelBorerMenu.DATA_STATUS -> getStatusCode();
                case TunnelBorerMenu.DATA_STATUS_ARG_LOW -> MachineMenu.getLow16(frameComplete ? scanBoreIndex : frameIndex);
                case TunnelBorerMenu.DATA_STATUS_ARG_HIGH -> MachineMenu.getHigh16(frameComplete ? scanBoreIndex : frameIndex);
                case TunnelBorerMenu.DATA_PROGRESS_TOTAL -> frameComplete ? getMaxBoreLength() : getFramePositions().size();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == TunnelBorerMenu.DATA_SPEED_PERCENT) {
                setSpeedPercent(value);
            } else if (index == TunnelBorerMenu.DATA_DIAMETER) {
                setDiameter(value);
            }
        }

        @Override
        public int getCount() {
            return TunnelBorerMenu.DATA_COUNT;
        }
    };

    public TunnelBorerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TUNNEL_BORER.get(), pos, state);
        this.miningSize = Mth.clamp(Config.TUNNEL_BORER_MINING_SIZE.getAsInt(), MIN_DIAMETER, MAX_DIAMETER);
        this.scanDy = this.miningSize - 1;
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

    public int getDiameter() {
        return Mth.clamp(miningSize, MIN_DIAMETER, MAX_DIAMETER);
    }

    public void setDiameter(int diameter) {
        int newSize = Mth.clamp(diameter, MIN_DIAMETER, MAX_DIAMETER);
        if (newSize == this.miningSize) {
            return;
        }
        if (level != null && !level.isClientSide) {
            removeFrameBlocks(level);
        }
        this.miningSize = newSize;
        this.frameIndex = 0;
        this.frameComplete = false;
        this.finished = false;
        this.scanBoreIndex = 1;
        this.scanDy = newSize - 1;
        this.scanSideIndex = 0;
        this.workTicks = 0;
        this.targetPos = null;
        if (level != null && !level.isClientSide) {
            syncToClient();
        } else {
            setChanged();
        }
    }

    public int getMaxBoreLength() {
        return Config.TUNNEL_BORER_LENGTH.getAsInt();
    }

    public int getEffectiveFrameTicks() {
        return Math.max(1, Math.round(Config.TUNNEL_BORER_FRAME_TICKS_PER_BLOCK.getAsInt() * 100.0F / speedPercent));
    }

    public int getEffectiveMineTicks() {
        return Math.max(1, Math.round(Config.TUNNEL_BORER_MINE_TICKS_PER_BLOCK.getAsInt() * 100.0F / speedPercent));
    }

    private int getStatusCode() {
        if (finished) {
            return TunnelBorerMenu.STATUS_FINISHED;
        }
        if (energyStorage.getEuStored() < EU_PER_TICK) {
            return TunnelBorerMenu.STATUS_LOW_POWER;
        }
        if (!MachineTransferHelper.hasBufferSpace(itemBuffer)) {
            return TunnelBorerMenu.STATUS_BUFFER_FULL;
        }
        return frameComplete ? TunnelBorerMenu.STATUS_BORING : TunnelBorerMenu.STATUS_BUILDING_FRAME;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.extractiveindustries.tunnel_borer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new TunnelBorerMenu(containerId, worldPosition, level, containerData);
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeVarInt(speedPercent);
        buf.writeVarInt(getDiameter());
        buf.writeVarInt((int) energyStorage.getEuStored());
        buf.writeVarInt((int) energyStorage.getMaxEuStored());
        buf.writeVarInt(getEffectiveMineTicks());
        buf.writeVarInt(getEffectiveFrameTicks());
        buf.writeVarInt(getStatusCode());
        buf.writeVarInt(frameComplete ? scanBoreIndex : frameIndex);
        buf.writeVarInt(frameComplete ? getMaxBoreLength() : getFramePositions().size());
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

    public boolean isFrameComplete() {
        return frameComplete;
    }

    public boolean isFinished() {
        return finished;
    }

    public int getFrameIndex() {
        return frameIndex;
    }

    public int getMiningSize() {
        return miningSize;
    }

    public int getScanBoreIndex() {
        return scanBoreIndex;
    }

    @Nullable
    public BlockPos getTargetPos() {
        return targetPos;
    }

    public Direction getFacing() {
        return getBlockState().getValue(TunnelBorerBlock.FACING);
    }

    public Direction getBoreDirection() {
        return getFacing().getOpposite();
    }

    public List<BlockPos> getFramePositions() {
        Direction facing = getFacing();
        Direction bore = facing.getOpposite();
        Direction right = facing.getClockWise();
        int minSide = -(miningSize / 2) - 1;
        int maxSide = minSide + miningSize + 1;
        int minDy = -1;
        int maxDy = miningSize;

        List<BlockPos> positions = new ArrayList<>();
        for (int b = 0; b <= FRAME_LENGTH; b++) {
            for (int dy = minDy; dy <= maxDy; dy++) {
                for (int s = minSide; s <= maxSide; s++) {
                    int edgeAxes = (s == minSide || s == maxSide ? 1 : 0)
                            + (b == 0 || b == FRAME_LENGTH ? 1 : 0)
                            + (dy == minDy || dy == maxDy ? 1 : 0);
                    if (edgeAxes >= 2 && !(dy == 0 && b == 0 && s == 0)) {
                        positions.add(worldPosition.relative(bore, b).relative(right, s).above(dy));
                    }
                }
            }
        }
        return positions;
    }

    public int[] getTunnelCrossSectionBounds() {
        Direction facing = getFacing();
        Direction bore = facing.getOpposite();
        Direction right = facing.getClockWise();
        int minSide = -(miningSize / 2);
        int maxSide = minSide + miningSize - 1;

        BlockPos c1 = worldPosition.relative(bore, 1).relative(right, minSide);
        BlockPos c2 = worldPosition.relative(bore, Math.max(FRAME_LENGTH, getMaxBoreLength())).relative(right, maxSide);
        return new int[]{
                Math.min(c1.getX(), c2.getX()),
                Math.max(c1.getX(), c2.getX()),
                worldPosition.getY(),
                worldPosition.getY() + miningSize - 1,
                Math.min(c1.getZ(), c2.getZ()),
                Math.max(c1.getZ(), c2.getZ())
        };
    }

    public void dropContents(Level level, BlockPos pos) {
        SimpleContainer container = new SimpleContainer(itemBuffer.getSlots());
        for (int i = 0; i < itemBuffer.getSlots(); i++) {
            container.setItem(i, itemBuffer.getStackInSlot(i));
        }
        Containers.dropContents(level, pos, container);
    }

    public void removeFrameBlocks(Level level) {
        for (BlockPos framePos : getFramePositions()) {
            if (level.isInWorldBounds(framePos) && level.getBlockState(framePos).is(ModBlocks.QUARRY_FRAME.get())) {
                level.setBlock(framePos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TunnelBorerBlockEntity borer) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        MachineTransferHelper.pushItemsToNeighbors(serverLevel, pos, borer.itemBuffer);

        if (borer.finished || borer.energyStorage.getEuStored() < EU_PER_TICK) {
            return;
        }

        if (!borer.frameComplete) {
            borer.tickFrameBuilding(serverLevel);
            return;
        }

        borer.tickBoring(serverLevel);
    }

    private void tickFrameBuilding(ServerLevel level) {
        List<BlockPos> framePositions = getFramePositions();
        while (frameIndex < framePositions.size()) {
            BlockPos next = framePositions.get(frameIndex);
            if (!level.isInWorldBounds(next)) {
                frameIndex++;
                continue;
            }
            BlockState existing = level.getBlockState(next);
            if (existing.is(ModBlocks.QUARRY_FRAME.get()) || existing.getDestroySpeed(level, next) < 0.0F) {
                frameIndex++;
                continue;
            }
            break;
        }

        if (frameIndex >= framePositions.size()) {
            frameComplete = true;
            workTicks = 0;
            syncToClient();
            return;
        }

        if (!MachineTransferHelper.hasBufferSpace(itemBuffer)) {
            return;
        }

        energyStorage.setEuStored(energyStorage.getEuStored() - EU_PER_TICK);
        workTicks++;
        if (workTicks >= getEffectiveFrameTicks()) {
            workTicks = 0;
            BlockPos framePos = framePositions.get(frameIndex);
            BlockState existing = level.getBlockState(framePos);
            if (!existing.isAir() && existing.getFluidState().isEmpty()) {
                MachineTransferHelper.collectDrops(level, worldPosition, framePos, existing, itemBuffer);
            }
            level.setBlock(framePos, ModBlocks.QUARRY_FRAME.get().defaultBlockState(), 3);
            frameIndex++;
            if (frameIndex >= framePositions.size()) {
                frameComplete = true;
            }
            setChanged();
        }
    }

    private void tickBoring(ServerLevel level) {
        if (targetPos == null || !isMineableTarget(level, targetPos)) {
            BlockPos previousTarget = targetPos;
            targetPos = findNextMineableTarget(level);
            if (targetPos == null) {
                if (finished || previousTarget != null) {
                    syncToClient();
                }
                return;
            }
            if (!targetPos.equals(previousTarget)) {
                syncToClient();
            }
        }

        if (!MachineTransferHelper.hasBufferSpace(itemBuffer)) {
            return;
        }

        energyStorage.setEuStored(energyStorage.getEuStored() - EU_PER_TICK);
        workTicks++;
        if (workTicks >= getEffectiveMineTicks()) {
            workTicks = 0;
            BlockState targetState = level.getBlockState(targetPos);
            if (isMineableTarget(level, targetPos)) {
                MachineTransferHelper.collectDrops(level, worldPosition, targetPos, targetState, itemBuffer);
                level.destroyBlock(targetPos, false);
                MachineTransferHelper.pushItemsToNeighbors(level, worldPosition, itemBuffer);
            }
            BlockPos previousTarget = targetPos;
            targetPos = findNextMineableTarget(level);
            if (!Objects.equals(previousTarget, targetPos)) {
                syncToClient();
            }
            setChanged();
        }
    }

    @Nullable
    private BlockPos findNextMineableTarget(ServerLevel level) {
        Direction bore = getBoreDirection();
        Direction right = getFacing().getClockWise();
        int minSide = -(miningSize / 2);
        int maxBore = getMaxBoreLength();

        int scanned = 0;
        while (scanned < MAX_AIR_SCAN_PER_TICK) {
            if (scanBoreIndex > maxBore) {
                finished = true;
                setChanged();
                return null;
            }

            BlockPos candidate = worldPosition
                    .relative(bore, scanBoreIndex)
                    .relative(right, minSide + scanSideIndex)
                    .above(scanDy);

            advanceScanCursor();
            scanned++;

            if (isMineableTarget(level, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private void advanceScanCursor() {
        scanSideIndex++;
        if (scanSideIndex >= miningSize) {
            scanSideIndex = 0;
            scanDy--;
            if (scanDy < 0) {
                scanDy = miningSize - 1;
                scanBoreIndex++;
            }
        }
    }

    private boolean isMineableTarget(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()
                || !state.getFluidState().isEmpty()
                || state.is(ModBlocks.TUNNEL_BORER.get())
                || state.is(ModBlocks.QUARRY_FRAME.get())) {
            return false;
        }
        return state.getDestroySpeed(level, pos) >= 0.0F;
    }

    private void syncToClient() {
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveClientState(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void saveClientState(CompoundTag tag) {
        tag.putInt("MiningSize", miningSize);
        tag.putBoolean("FrameComplete", frameComplete);
        tag.putBoolean("Finished", finished);
        if (targetPos != null) {
            tag.put("TargetPos", NbtUtils.writeBlockPos(targetPos));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        energyStorage.save(tag, registries);
        tag.put("Items", itemBuffer.serializeNBT(registries));
        tag.putInt("FrameIndex", frameIndex);
        tag.putInt("ScanBore", scanBoreIndex);
        tag.putInt("ScanDy", scanDy);
        tag.putInt("ScanSide", scanSideIndex);
        tag.putInt("WorkTicks", workTicks);
        tag.putInt("SpeedPercent", speedPercent);
        saveClientState(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.load(tag, registries);
        if (tag.contains("Items")) {
            itemBuffer.deserializeNBT(registries, tag.getCompound("Items"));
        }
        if (tag.contains("MiningSize")) {
            miningSize = Mth.clamp(tag.getInt("MiningSize"), MIN_DIAMETER, MAX_DIAMETER);
        }
        if (tag.contains("SpeedPercent")) {
            speedPercent = MachineMenu.clampSpeedPercent(tag.getInt("SpeedPercent"));
        }
        frameIndex = tag.getInt("FrameIndex");
        frameComplete = tag.getBoolean("FrameComplete");
        finished = tag.getBoolean("Finished");
        if (tag.contains("ScanBore")) {
            scanBoreIndex = Math.max(1, tag.getInt("ScanBore"));
        }
        if (tag.contains("ScanDy")) {
            scanDy = Mth.clamp(tag.getInt("ScanDy"), 0, miningSize - 1);
        } else {
            scanDy = miningSize - 1;
        }
        scanSideIndex = tag.getInt("ScanSide");
        workTicks = tag.getInt("WorkTicks");
        targetPos = NbtUtils.readBlockPos(tag, "TargetPos").orElse(null);
    }
}
