package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModBlockEntities;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity for {@link BorosilicateTankBlock}. Each tank block contributes
 * {@value #CAPACITY_PER_BLOCK} mB (10 buckets) to its connected multiblock fluid tank.
 *
 * <p>The block at the lowest (Y, Z, X) coordinate in a connected component acts as the master
 * and stores the shared {@link FluidTank}; all other members delegate fluid, comparator, light,
 * and client rendering queries dynamically to that master.
 */
public class BorosilicateTankBlockEntity extends BlockEntity {
    public static final int CAPACITY_PER_BLOCK = 10 * FluidType.BUCKET_VOLUME;
    public static final int MAX_MULTIBLOCK_BLOCKS = 512;

    private static final Comparator<BlockPos> MASTER_ORDER =
            Comparator.comparingInt((BlockPos p) -> p.getY())
                    .thenComparingInt(p -> p.getZ())
                    .thenComparingInt(p -> p.getX());

    private BlockPos masterPos;
    private int clusterSize = 1;
    private int minY;
    private int[] layerCounts = new int[] { 1 };
    private final List<BlockPos> memberPositions = new ArrayList<>();

    private boolean removing = false;
    private boolean rebuilding = false;
    private boolean needsStructureCheck = false;
    private boolean wasEmptyLastCheck = true;
    private int lastLightLevel = 0;

    private final FluidTank fluidTank = new FluidTank(CAPACITY_PER_BLOCK) {
        @Override
        protected void onContentsChanged() {
            handleFluidChanged();
        }
    };

    private final IFluidHandler externalFluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.getTanks() : 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.getFluidInTank(tank) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.getTankCapacity(tank) : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null && master.fluidTank.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            BorosilicateTankBlockEntity master = resolveActiveMaster();
            return master != null ? master.fluidTank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    };

    public BorosilicateTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOROSILICATE_TANK.get(), pos, state);
        this.masterPos = pos.immutable();
        this.minY = pos.getY();
        this.memberPositions.add(this.masterPos);
    }

    public static void serverTick(Level level, BorosilicateTankBlockEntity tank) {
        if (level.isClientSide || tank.removing) {
            return;
        }
        if (tank.needsStructureCheck) {
            tank.needsStructureCheck = false;
            tank.rebuildFromHere(level);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            needsStructureCheck = true;
        }
    }

    public IFluidHandler getFluidHandler() {
        return externalFluidHandler;
    }

    public BlockPos getMasterPos() {
        return masterPos;
    }

    public boolean isMaster() {
        return worldPosition.equals(masterPos);
    }

    public int getClusterSize() {
        BorosilicateTankBlockEntity master = resolveMaster();
        return master != null ? master.clusterSize : clusterSize;
    }

    public int getTotalCapacity() {
        BorosilicateTankBlockEntity master = resolveMaster();
        return master != null ? master.fluidTank.getCapacity() : CAPACITY_PER_BLOCK;
    }

    public FluidStack getMasterFluid() {
        BorosilicateTankBlockEntity master = resolveMaster();
        return master != null ? master.fluidTank.getFluid() : FluidStack.EMPTY;
    }

    public int getAnalogOutputSignal() {
        BorosilicateTankBlockEntity master = resolveMaster();
        if (master == null || master.fluidTank.getCapacity() <= 0 || master.fluidTank.isEmpty()) {
            return 0;
        }
        float ratio = (float) master.fluidTank.getFluidAmount() / (float) master.fluidTank.getCapacity();
        return Math.min(15, Math.max(1, (int) Math.floor(ratio * 14.0F) + 1));
    }

    public int getLightLevel() {
        BorosilicateTankBlockEntity master = resolveMaster();
        if (master == null || master.fluidTank.isEmpty()) {
            return 0;
        }
        FluidStack fluid = master.fluidTank.getFluid();
        return Math.clamp(fluid.getFluid().getFluidType().getLightLevel(fluid), 0, 15);
    }

    public float getLayerFillFraction(int y) {
        BorosilicateTankBlockEntity master = resolveMaster();
        if (master == null) {
            return 0.0F;
        }
        FluidStack stack = master.fluidTank.getFluid();
        if (stack.isEmpty() || master.layerCounts.length == 0) {
            return 0.0F;
        }
        int layerIndex = y - master.minY;
        if (layerIndex < 0 || layerIndex >= master.layerCounts.length) {
            return 0.0F;
        }
        int remaining = stack.getAmount();
        for (int i = 0; i < layerIndex; i++) {
            int layerCap = Math.max(0, master.layerCounts[i]) * CAPACITY_PER_BLOCK;
            remaining -= Math.min(remaining, layerCap);
            if (remaining <= 0) {
                return 0.0F;
            }
        }
        int thisLayerCap = Math.max(1, master.layerCounts[layerIndex]) * CAPACITY_PER_BLOCK;
        return Math.clamp((float) remaining / (float) thisLayerCap, 0.0F, 1.0F);
    }

    public Component getStatusMessage() {
        BorosilicateTankBlockEntity master = resolveMaster();
        if (master == null) {
            return Component.translatable("message.extractiveindustries.borosilicate_tank.empty", 0, CAPACITY_PER_BLOCK, 1);
        }
        FluidStack fluid = master.fluidTank.getFluid();
        int capacity = master.fluidTank.getCapacity();
        int blocks = master.clusterSize;
        if (fluid.isEmpty()) {
            return Component.translatable("message.extractiveindustries.borosilicate_tank.empty", 0, capacity, blocks);
        }
        return Component.translatable(
                "message.extractiveindustries.borosilicate_tank.status",
                fluid.getHoverName(),
                fluid.getAmount(),
                capacity,
                blocks
        );
    }

    @Nullable
    public BorosilicateTankBlockEntity resolveMaster() {
        if (removing) {
            return null;
        }
        if (worldPosition.equals(masterPos)) {
            return this;
        }
        if (level == null) {
            return null;
        }
        if (level.getBlockEntity(masterPos) instanceof BorosilicateTankBlockEntity master && !master.removing) {
            return master;
        }
        return null;
    }

    @Nullable
    private BorosilicateTankBlockEntity resolveActiveMaster() {
        BorosilicateTankBlockEntity master = resolveMaster();
        if (master == null && !removing && level != null && !level.isClientSide) {
            rebuildFromHere(level);
            master = resolveMaster();
        }
        return master;
    }

    public void rebuildFromHere(Level level) {
        if (level.isClientSide || removing) {
            return;
        }
        rebuildComponent(level, worldPosition, null, null, null);
    }

    public void handleBlockRemoved(Level level) {
        if (level.isClientSide || removing) {
            return;
        }
        BorosilicateTankBlockEntity oldMaster = resolveMaster();
        BlockPos capturedOldMasterPos = oldMaster != null ? oldMaster.worldPosition.immutable() : worldPosition.immutable();
        FluidStack pooledFluid = oldMaster != null ? oldMaster.fluidTank.getFluid().copy() : FluidStack.EMPTY;

        if (oldMaster != null) {
            oldMaster.rebuilding = true;
            oldMaster.fluidTank.setFluid(FluidStack.EMPTY);
            oldMaster.wasEmptyLastCheck = true;
            oldMaster.rebuilding = false;
        }
        this.removing = true;

        Set<BlockPos> visited = new HashSet<>();
        visited.add(this.worldPosition.immutable());
        List<BorosilicateTankBlockEntity> subMasters = new ArrayList<>();

        if (oldMaster != null && oldMaster != this && !oldMaster.removing && level.isLoaded(oldMaster.worldPosition)) {
            BorosilicateTankBlockEntity sub = rebuildComponent(
                    level, oldMaster.worldPosition, this.worldPosition, visited, capturedOldMasterPos
            );
            if (sub != null) {
                subMasters.add(sub);
            }
        }

        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = this.worldPosition.relative(dir);
            if (visited.contains(neighborPos) || !level.isLoaded(neighborPos)) {
                continue;
            }
            if (!(level.getBlockEntity(neighborPos) instanceof BorosilicateTankBlockEntity neighbor) || neighbor.removing) {
                continue;
            }
            if (!capturedOldMasterPos.equals(neighbor.masterPos)) {
                continue;
            }
            BorosilicateTankBlockEntity sub = rebuildComponent(
                    level, neighborPos, this.worldPosition, visited, capturedOldMasterPos
            );
            if (sub != null) {
                subMasters.add(sub);
            }
        }

        int remaining = pooledFluid.getAmount();
        for (BorosilicateTankBlockEntity subMaster : subMasters) {
            if (remaining > 0) {
                int cap = subMaster.fluidTank.getCapacity();
                int assign = Math.min(remaining, cap);
                FluidStack part = pooledFluid.copyWithAmount(assign);
                subMaster.rebuilding = true;
                subMaster.fluidTank.setFluid(part);
                subMaster.wasEmptyLastCheck = part.isEmpty();
                subMaster.rebuilding = false;
                subMaster.syncClusterMembers(level, true);
                remaining -= assign;
            } else {
                subMaster.needsStructureCheck = true;
            }
        }
    }

    @Nullable
    private static BorosilicateTankBlockEntity rebuildComponent(
            Level level,
            BlockPos seedPos,
            @Nullable BlockPos ignoredPos,
            @Nullable Set<BlockPos> externalVisited,
            @Nullable BlockPos requiredMasterPos
    ) {
        if (!level.isLoaded(seedPos)) {
            return null;
        }
        if (!(level.getBlockEntity(seedPos) instanceof BorosilicateTankBlockEntity seedBe) || seedBe.removing) {
            return null;
        }
        if (requiredMasterPos != null && !requiredMasterPos.equals(seedBe.masterPos)) {
            return null;
        }

        Set<BlockPos> visited = new HashSet<>();
        List<BorosilicateTankBlockEntity> component = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();

        FluidStack lockedFluid = getOwnOrMasterFluidRaw(level, seedBe);
        if (lockedFluid.isEmpty() && requiredMasterPos == null) {
            lockedFluid = chooseInitialLockedFluid(level, seedPos, ignoredPos);
        }
        visited.add(seedPos.immutable());
        queue.add(seedPos.immutable());

        while (!queue.isEmpty() && component.size() < MAX_MULTIBLOCK_BLOCKS) {
            BlockPos currentPos = queue.poll();
            if (!(level.getBlockEntity(currentPos) instanceof BorosilicateTankBlockEntity currentBe) || currentBe.removing) {
                continue;
            }
            component.add(currentBe);
            if (externalVisited != null) {
                externalVisited.add(currentPos);
            }

            for (Direction dir : Direction.values()) {
                if (component.size() + queue.size() >= MAX_MULTIBLOCK_BLOCKS) {
                    break;
                }
                BlockPos nextPos = currentPos.relative(dir);
                if (nextPos.equals(ignoredPos) || visited.contains(nextPos) || !level.isLoaded(nextPos)) {
                    continue;
                }
                if (!(level.getBlockEntity(nextPos) instanceof BorosilicateTankBlockEntity nextBe) || nextBe.removing) {
                    continue;
                }
                if (requiredMasterPos != null && !requiredMasterPos.equals(nextBe.masterPos)) {
                    continue;
                }
                FluidStack nextFluid = getOwnOrMasterFluidRaw(level, nextBe);
                if (!lockedFluid.isEmpty() && !nextFluid.isEmpty()
                        && !FluidStack.isSameFluidSameComponents(lockedFluid, nextFluid)) {
                    continue;
                }
                if (lockedFluid.isEmpty() && !nextFluid.isEmpty()) {
                    lockedFluid = nextFluid.copy();
                }
                visited.add(nextPos.immutable());
                queue.add(nextPos.immutable());
            }
        }

        if (component.isEmpty()) {
            return null;
        }

        component.sort(Comparator.comparing(BlockEntity::getBlockPos, MASTER_ORDER));
        BorosilicateTankBlockEntity newMaster = component.getFirst();

        FluidStack fluidTemplate = FluidStack.EMPTY;
        long totalFluidAmount = 0L;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        Map<Integer, Integer> countsByY = new HashMap<>();

        for (BorosilicateTankBlockEntity member : component) {
            FluidStack own = member.fluidTank.getFluid();
            if (!own.isEmpty()) {
                if (fluidTemplate.isEmpty()) {
                    fluidTemplate = own.copy();
                }
                if (FluidStack.isSameFluidSameComponents(fluidTemplate, own)) {
                    totalFluidAmount += own.getAmount();
                }
            }
            int y = member.worldPosition.getY();
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            countsByY.merge(y, 1, Integer::sum);
        }

        int layerSpan = maxY - minY + 1;
        int[] layers = new int[layerSpan];
        for (int y = minY; y <= maxY; y++) {
            layers[y - minY] = countsByY.getOrDefault(y, 0);
        }

        int totalCapacity = component.size() * CAPACITY_PER_BLOCK;
        int clampedAmount = (int) Math.min(totalCapacity, totalFluidAmount);
        FluidStack mergedFluid = (clampedAmount > 0 && !fluidTemplate.isEmpty())
                ? fluidTemplate.copyWithAmount(clampedAmount)
                : FluidStack.EMPTY;

        BlockPos newMasterPos = newMaster.worldPosition.immutable();
        List<BlockPos> allMemberPositions = new ArrayList<>(component.size());
        for (BorosilicateTankBlockEntity member : component) {
            allMemberPositions.add(member.worldPosition.immutable());
        }

        for (BorosilicateTankBlockEntity member : component) {
            member.rebuilding = true;
            member.masterPos = newMasterPos;
            member.needsStructureCheck = false;
            member.memberPositions.clear();
            if (member == newMaster) {
                member.clusterSize = component.size();
                member.minY = minY;
                member.layerCounts = layers;
                member.memberPositions.addAll(allMemberPositions);
                member.fluidTank.setCapacity(totalCapacity);
                member.fluidTank.setFluid(mergedFluid);
                member.wasEmptyLastCheck = mergedFluid.isEmpty();
            } else {
                member.clusterSize = 1;
                member.minY = member.worldPosition.getY();
                member.layerCounts = new int[] { 1 };
                member.memberPositions.add(member.worldPosition.immutable());
                member.fluidTank.setCapacity(CAPACITY_PER_BLOCK);
                member.fluidTank.setFluid(FluidStack.EMPTY);
                member.wasEmptyLastCheck = true;
            }
            member.rebuilding = false;
        }

        newMaster.syncClusterMembers(level, true);
        return newMaster;
    }

    private static FluidStack getOwnOrMasterFluidRaw(Level level, BorosilicateTankBlockEntity be) {
        if (!be.fluidTank.isEmpty()) {
            return be.fluidTank.getFluid();
        }
        BlockPos targetMasterPos = be.masterPos;
        if (!be.worldPosition.equals(targetMasterPos) && level.isLoaded(targetMasterPos)) {
            if (level.getBlockEntity(targetMasterPos) instanceof BorosilicateTankBlockEntity master && !master.removing) {
                return master.fluidTank.getFluid();
            }
        }
        return FluidStack.EMPTY;
    }

    private static FluidStack chooseInitialLockedFluid(
            Level level,
            BlockPos seedPos,
            @Nullable BlockPos ignoredPos
    ) {
        Set<BlockPos> emptyVisited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        emptyVisited.add(seedPos.immutable());
        queue.add(seedPos.immutable());

        record Candidate(FluidStack fluid, Set<BlockPos> touchedBlocks, Set<BlockPos> countedMasters) {
            int score() {
                return touchedBlocks.size();
            }
        }

        List<Candidate> candidates = new ArrayList<>();
        while (!queue.isEmpty() && emptyVisited.size() < MAX_MULTIBLOCK_BLOCKS) {
            BlockPos currentPos = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos nextPos = currentPos.relative(dir);
                if (nextPos.equals(ignoredPos) || emptyVisited.contains(nextPos) || !level.isLoaded(nextPos)) {
                    continue;
                }
                if (!(level.getBlockEntity(nextPos) instanceof BorosilicateTankBlockEntity nextBe) || nextBe.removing) {
                    continue;
                }
                FluidStack nextFluid = getOwnOrMasterFluidRaw(level, nextBe);
                if (nextFluid.isEmpty()) {
                    emptyVisited.add(nextPos.immutable());
                    queue.add(nextPos.immutable());
                } else {
                    Candidate match = null;
                    for (Candidate candidate : candidates) {
                        if (FluidStack.isSameFluidSameComponents(candidate.fluid(), nextFluid)) {
                            match = candidate;
                            break;
                        }
                    }
                    if (match == null) {
                        match = new Candidate(nextFluid.copy(), new HashSet<>(), new HashSet<>());
                        candidates.add(match);
                    }
                    match.touchedBlocks().add(nextPos.immutable());
                    match.countedMasters().add(nextBe.masterPos.immutable());
                }
            }
        }

        if (candidates.isEmpty()) {
            return FluidStack.EMPTY;
        }
        Candidate best = candidates.getFirst();
        long bestAmount = totalMasterFluid(level, best.countedMasters());
        for (int i = 1; i < candidates.size(); i++) {
            Candidate challenger = candidates.get(i);
            long challengerAmount = totalMasterFluid(level, challenger.countedMasters());
            if (challenger.score() > best.score()
                    || (challenger.score() == best.score() && challengerAmount > bestAmount)) {
                best = challenger;
                bestAmount = challengerAmount;
            }
        }
        return best.fluid();
    }

    private static long totalMasterFluid(Level level, Set<BlockPos> masters) {
        long sum = 0L;
        for (BlockPos masterPos : masters) {
            if (level.isLoaded(masterPos) && level.getBlockEntity(masterPos) instanceof BorosilicateTankBlockEntity be) {
                sum += be.fluidTank.getFluidAmount();
            }
        }
        return sum;
    }

    private void handleFluidChanged() {
        if (rebuilding || removing || level == null || level.isClientSide) {
            setChanged();
            return;
        }
        boolean nowEmpty = fluidTank.isEmpty();
        if (!wasEmptyLastCheck && nowEmpty) {
            needsStructureCheck = true;
        }
        wasEmptyLastCheck = nowEmpty;
        syncClusterMembers(level, false);
    }

    private void syncClusterMembers(Level level, boolean structureChanged) {
        if (!(level instanceof ServerLevel serverLevel)) {
            setChanged();
            return;
        }
        int newLight = getLightLevel();
        boolean lightChanged = newLight != lastLightLevel;
        lastLightLevel = newLight;

        if (memberPositions.isEmpty()) {
            memberPositions.add(worldPosition.immutable());
        }

        for (BlockPos memberPos : memberPositions) {
            if (!serverLevel.isLoaded(memberPos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(memberPos) instanceof BorosilicateTankBlockEntity member) {
                member.setChanged();
                BlockState state = member.getBlockState();
                if (structureChanged || lightChanged || member == this) {
                    serverLevel.sendBlockUpdated(memberPos, state, state, Block.UPDATE_CLIENTS);
                }
                if (lightChanged || structureChanged) {
                    serverLevel.getChunkSource().getLightEngine().checkBlock(memberPos);
                }
                serverLevel.updateNeighbourForOutputSignal(memberPos, state.getBlock());
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveSyncedState(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        BlockPos oldMaster = this.masterPos;
        int oldClusterSize = this.clusterSize;
        super.handleUpdateTag(tag, registries);
        if (level != null && level.isClientSide) {
            refreshClientLighting();
            if (!oldMaster.equals(this.masterPos) || oldClusterSize != this.clusterSize) {
                refreshClientModelData();
            }
        }
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        BlockPos oldMaster = this.masterPos;
        int oldClusterSize = this.clusterSize;
        super.onDataPacket(net, pkt, registries);
        if (level != null && level.isClientSide) {
            refreshClientLighting();
            if (!oldMaster.equals(this.masterPos) || oldClusterSize != this.clusterSize) {
                refreshClientModelData();
            }
        }
    }

    private void refreshClientModelData() {
        if (level == null || !level.isClientSide) {
            return;
        }
        requestModelDataUpdate();
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos neighborPos = worldPosition.offset(dx, dy, dz);
                    if (level.isLoaded(neighborPos)
                            && level.getBlockEntity(neighborPos) instanceof BorosilicateTankBlockEntity neighbor) {
                        neighbor.requestModelDataUpdate();
                        BlockState neighborState = neighbor.getBlockState();
                        level.sendBlockUpdated(neighborPos, neighborState, neighborState, Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    private void refreshClientLighting() {
        if (level == null) {
            return;
        }
        int light = getLightLevel();
        if (light == lastLightLevel) {
            return;
        }
        lastLightLevel = light;
        level.getLightEngine().checkBlock(worldPosition);
        if (isMaster()) {
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> queue = new ArrayDeque<>();
            seen.add(worldPosition.immutable());
            queue.add(worldPosition.immutable());
            while (!queue.isEmpty() && seen.size() < MAX_MULTIBLOCK_BLOCKS) {
                BlockPos curr = queue.poll();
                for (Direction dir : Direction.values()) {
                    BlockPos next = curr.relative(dir);
                    if (seen.contains(next) || !level.isLoaded(next)) {
                        continue;
                    }
                    if (level.getBlockEntity(next) instanceof BorosilicateTankBlockEntity other
                            && worldPosition.equals(other.masterPos)) {
                        seen.add(next.immutable());
                        queue.add(next.immutable());
                        other.lastLightLevel = light;
                        level.getLightEngine().checkBlock(next);
                    }
                }
            }
        }
    }

    private void saveSyncedState(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("MasterPos", NbtUtils.writeBlockPos(masterPos));
        tag.putInt("ClusterSize", clusterSize);
        tag.putInt("MinY", minY);
        tag.putIntArray("LayerCounts", layerCounts);
        tag.putInt("Capacity", fluidTank.getCapacity());
        fluidTank.writeToNBT(registries, tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveSyncedState(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        masterPos = NbtUtils.readBlockPos(tag, "MasterPos").orElse(worldPosition).immutable();
        clusterSize = Math.max(1, tag.getInt("ClusterSize"));
        if (tag.contains("MinY")) {
            minY = tag.getInt("MinY");
        } else {
            minY = worldPosition.getY();
        }
        if (tag.contains("LayerCounts")) {
            int[] loaded = tag.getIntArray("LayerCounts");
            layerCounts = loaded.length > 0 ? loaded : new int[] { 1 };
        } else {
            layerCounts = new int[] { 1 };
        }
        int capacity = tag.contains("Capacity") ? Math.max(CAPACITY_PER_BLOCK, tag.getInt("Capacity")) : CAPACITY_PER_BLOCK;
        rebuilding = true;
        fluidTank.setCapacity(capacity);
        fluidTank.readFromNBT(registries, tag);
        wasEmptyLastCheck = fluidTank.isEmpty();
        rebuilding = false;
    }
}
