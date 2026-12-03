package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import com.garube.extractiveindustries.menu.FluidPumpMenu;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Powered fluid pump that slowly extends a {@link PumpPipeBlock} column downwards through
 * air and non-solid fluids, drains connected fluid source blocks into an internal buffer,
 * and outputs fluid through its top face to adjacent pipes or tanks.
 */
public class FluidPumpBlockEntity extends BlockEntity implements MenuProvider {
    public static final int TANK_CAPACITY_MB = 16_000;
    public static final long ENERGY_CAPACITY_EU = 3_200L;
    public static final long MAX_ENERGY_RECEIVE_EU = 128L;
    public static final long EU_PER_TICK = 4L;
    public static final int WORK_TICKS = 20;
    public static final int MAX_BURROW_DEPTH = 64;
    private static final int MAX_POOL_SEARCH = 512;
    private static final int MAX_HORIZONTAL_RADIUS = 16;

    private final ExtractiveEnergyStorage energyStorage = new ExtractiveEnergyStorage(
            ENERGY_CAPACITY_EU,
            MAX_ENERGY_RECEIVE_EU,
            0L,
            EnergyTier.ANY,
            this::setChanged
    );

    private final FluidTank fluidTank = new FluidTank(TANK_CAPACITY_MB) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler topFluidHandler = new IFluidHandler() {
        @Override
        public int getTanks() {
            return fluidTank.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return fluidTank.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return fluidTank.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return fluidTank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return fluidTank.drain(maxDrain, action);
        }
    };

    private int progress;
    private int speedPercent = MachineMenu.DEFAULT_SPEED_PERCENT;

    private final ContainerData containerData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case FluidPumpMenu.DATA_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getEuStored());
                case FluidPumpMenu.DATA_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getEuStored());
                case FluidPumpMenu.DATA_MAX_EU_LOW -> MachineMenu.getLow16((int) energyStorage.getMaxEuStored());
                case FluidPumpMenu.DATA_MAX_EU_HIGH -> MachineMenu.getHigh16((int) energyStorage.getMaxEuStored());
                case FluidPumpMenu.DATA_SPEED_PERCENT -> speedPercent;
                case FluidPumpMenu.DATA_EFFECTIVE_TICKS -> getEffectiveWorkTicks();
                case FluidPumpMenu.DATA_DEPTH -> getCurrentPipeDepth();
                case FluidPumpMenu.DATA_FLUID_AMOUNT_LOW -> MachineMenu.getLow16(fluidTank.getFluidAmount());
                case FluidPumpMenu.DATA_FLUID_AMOUNT_HIGH -> MachineMenu.getHigh16(fluidTank.getFluidAmount());
                case FluidPumpMenu.DATA_FLUID_CAPACITY -> fluidTank.getCapacity();
                case FluidPumpMenu.DATA_FLUID_ID -> fluidTank.isEmpty()
                        ? -1
                        : BuiltInRegistries.FLUID.getId(fluidTank.getFluid().getFluid());
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == FluidPumpMenu.DATA_SPEED_PERCENT) {
                setSpeedPercent(value);
            }
        }

        @Override
        public int getCount() {
            return FluidPumpMenu.DATA_COUNT;
        }
    };

    public FluidPumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_PUMP.get(), pos, state);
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
        return Math.max(1, Math.round(Config.PUMP_WORK_TICKS.getAsInt() * 100.0F / speedPercent));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.extractiveindustries.fluid_pump");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidPumpMenu(containerId, worldPosition, level, containerData);
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeVarInt(speedPercent);
        buf.writeVarInt((int) energyStorage.getEuStored());
        buf.writeVarInt((int) energyStorage.getMaxEuStored());
        buf.writeVarInt(getEffectiveWorkTicks());
        buf.writeVarInt(getCurrentPipeDepth());
        buf.writeVarInt(fluidTank.getFluidAmount());
        buf.writeVarInt(fluidTank.getCapacity());
        buf.writeVarInt(fluidTank.isEmpty() ? -1 : BuiltInRegistries.FLUID.getId(fluidTank.getFluid().getFluid()));
    }

    public ExtractiveEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public IFluidHandler getTopFluidHandler() {
        return topFluidHandler;
    }

    public FluidTank getFluidTank() {
        return fluidTank;
    }

    public int getCurrentPipeDepth() {
        if (level == null) {
            return 0;
        }
        int pipes = 0;
        while (pipes < MAX_BURROW_DEPTH) {
            BlockPos checkPos = worldPosition.below(pipes + 1);
            if (!level.isInWorldBounds(checkPos) || !level.getBlockState(checkPos).is(ModBlocks.PUMP_PIPE.get())) {
                break;
            }
            pipes++;
        }
        return pipes;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluidPumpBlockEntity pump) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        pump.pushFluidUp(serverLevel);

        if (pump.energyStorage.getEuStored() < EU_PER_TICK || !pump.hasPotentialWork(serverLevel)) {
            pump.progress = 0;
            return;
        }

        pump.energyStorage.setEuStored(pump.energyStorage.getEuStored() - EU_PER_TICK);
        pump.progress++;
        if (pump.progress >= pump.getEffectiveWorkTicks()) {
            pump.progress = 0;
            pump.performPumpStep(serverLevel);
            pump.pushFluidUp(serverLevel);
        }
    }

    private void pushFluidUp(ServerLevel level) {
        if (fluidTank.isEmpty()) {
            return;
        }
        BlockPos abovePos = worldPosition.above();
        IFluidHandler targetHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, abovePos, Direction.DOWN);
        if (targetHandler != null) {
            FluidUtil.tryFluidTransfer(targetHandler, fluidTank, fluidTank.getFluidAmount(), true);
        }
    }

    private boolean hasPotentialWork(ServerLevel level) {
        if (fluidTank.getSpace() < FluidType.BUCKET_VOLUME) {
            return false;
        }
        int depth = getCurrentPipeDepth() + 1;
        if (depth > MAX_BURROW_DEPTH) {
            return false;
        }
        BlockPos intakePos = worldPosition.below(depth);
        if (!level.isInWorldBounds(intakePos)) {
            return false;
        }
        if (findDrainableSource(level, intakePos) != null) {
            return true;
        }
        return canBurrowInto(level, intakePos);
    }

    private void performPumpStep(ServerLevel level) {
        int depth = getCurrentPipeDepth() + 1;
        if (depth > MAX_BURROW_DEPTH) {
            return;
        }
        BlockPos intakePos = worldPosition.below(depth);
        if (!level.isInWorldBounds(intakePos)) {
            return;
        }

        BlockPos sourcePos = findDrainableSource(level, intakePos);
        if (sourcePos != null) {
            drainSourceBlock(level, sourcePos);
            return;
        }

        if (canBurrowInto(level, intakePos)) {
            level.setBlock(intakePos, ModBlocks.PUMP_PIPE.get().defaultBlockState(), 3);
            setChanged();
        }
    }

    private boolean canBurrowInto(Level level, BlockPos pos) {
        if (!level.isInWorldBounds(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.PUMP_PIPE.get())) {
            return false;
        }
        if (state.isAir() || !state.getFluidState().isEmpty()) {
            return true;
        }
        return state.canBeReplaced() && state.getCollisionShape(level, pos).isEmpty();
    }

    @Nullable
    private BlockPos findDrainableSource(ServerLevel level, BlockPos intakePos) {
        FluidState intakeFluid = level.getFluidState(intakePos);
        if (intakeFluid.isEmpty()) {
            return null;
        }

        Fluid targetFluid = intakeFluid.getType();
        FluidStack candidate = new FluidStack(
                targetFluid instanceof net.minecraft.world.level.material.FlowingFluid ff ? ff.getSource() : targetFluid,
                FluidType.BUCKET_VOLUME
        );
        if (fluidTank.fill(candidate, IFluidHandler.FluidAction.SIMULATE) < FluidType.BUCKET_VOLUME) {
            return null;
        }

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        BlockPos bestSource = null;
        int bestY = Integer.MIN_VALUE;
        double bestDistSqr = -1.0D;

        BlockPos start = intakePos.immutable();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty() && visited.size() < MAX_POOL_SEARCH) {
            BlockPos current = queue.poll();
            FluidState currentFluid = level.getFluidState(current);
            if (currentFluid.isSource() && currentFluid.getType().isSame(targetFluid)) {
                int y = current.getY();
                double distSqr = current.distSqr(intakePos);
                if (y > bestY || (y == bestY && distSqr > bestDistSqr)) {
                    bestSource = current;
                    bestY = y;
                    bestDistSqr = distSqr;
                }
            }

            for (Direction direction : Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                if (neighbor.getY() < intakePos.getY()
                        || Math.abs(neighbor.getX() - intakePos.getX()) > MAX_HORIZONTAL_RADIUS
                        || Math.abs(neighbor.getZ() - intakePos.getZ()) > MAX_HORIZONTAL_RADIUS) {
                    continue;
                }
                if (!level.isInWorldBounds(neighbor) || !visited.add(neighbor)) {
                    continue;
                }
                FluidState neighborFluid = level.getFluidState(neighbor);
                if (!neighborFluid.isEmpty() && neighborFluid.getType().isSame(targetFluid)) {
                    queue.add(neighbor);
                }
            }
        }

        return bestSource;
    }

    private void drainSourceBlock(ServerLevel level, BlockPos sourcePos) {
        BlockState sourceState = level.getBlockState(sourcePos);
        FluidState fluidState = sourceState.getFluidState();
        if (!fluidState.isSource()) {
            return;
        }

        FluidStack drained = new FluidStack(fluidState.getType(), FluidType.BUCKET_VOLUME);
        if (fluidTank.fill(drained, IFluidHandler.FluidAction.SIMULATE) < FluidType.BUCKET_VOLUME) {
            return;
        }

        if (sourceState.getBlock() instanceof BucketPickup pickup) {
            pickup.pickupBlock(null, level, sourcePos, sourceState);
        }
        if (level.getFluidState(sourcePos).isSource()) {
            level.setBlock(sourcePos, Blocks.AIR.defaultBlockState(), 3);
        }
        fluidTank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        energyStorage.save(tag, registries);
        fluidTank.writeToNBT(registries, tag);
        tag.putInt("PumpProgress", progress);
        tag.putInt("SpeedPercent", speedPercent);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energyStorage.load(tag, registries);
        fluidTank.readFromNBT(registries, tag);
        progress = tag.getInt("PumpProgress");
        if (tag.contains("SpeedPercent")) {
            speedPercent = MachineMenu.clampSpeedPercent(tag.getInt("SpeedPercent"));
        }
    }
}
