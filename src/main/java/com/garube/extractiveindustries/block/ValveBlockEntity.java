package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.compat.mi.MIEnergyCompat;
import com.garube.extractiveindustries.energy.EnergyTier;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import com.garube.extractiveindustries.menu.MachineMenu;
import com.garube.extractiveindustries.menu.ValveMenu;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Block entity backing item, fluid, and energy inlet/outlet valves.
 */
public class ValveBlockEntity extends BlockEntity implements MenuProvider {
    public static final int ITEM_SLOTS = 4;
    public static final int FLUID_CAPACITY_MB = 16_000;
    public static final long ENERGY_CAPACITY_EU = 16_000L;
    public static final long MAX_ENERGY_TRANSFER_EU = 512L;

    private static final String MI_MOD_ID = "modern_industrialization";

    private final ValveKind valveKind;
    private boolean autoTransfer = true;
    @Nullable
    private BlockPos linkedControllerPos;

    private final ItemStackHandler itemInventory = new ItemStackHandler(ITEM_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final IItemHandler insertOnlyItemHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return itemInventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemInventory.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return itemInventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemInventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return itemInventory.isItemValid(slot, stack);
        }
    };

    private final IItemHandler extractOnlyItemHandler = MachineTransferHelper.createExtractOnlyHandler(itemInventory);

    private final FluidTank fluidTank = new FluidTank(FLUID_CAPACITY_MB) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private final IFluidHandler fillOnlyFluidHandler = new IFluidHandler() {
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
            return fluidTank.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return fluidTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    private final IFluidHandler drainOnlyFluidHandler = new IFluidHandler() {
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

    private final ExtractiveEnergyStorage energyStorage;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case ValveMenu.DATA_PRIMARY_LOW -> MachineMenu.getLow16(getPrimaryAmount());
                case ValveMenu.DATA_PRIMARY_HIGH -> MachineMenu.getHigh16(getPrimaryAmount());
                case ValveMenu.DATA_MAX_LOW -> MachineMenu.getLow16(getPrimaryCapacity());
                case ValveMenu.DATA_MAX_HIGH -> MachineMenu.getHigh16(getPrimaryCapacity());
                case ValveMenu.DATA_FLUID_ID -> getStoredFluidRegistryId();
                case ValveMenu.DATA_AUTO_TRANSFER -> autoTransfer ? 1 : 0;
                case ValveMenu.DATA_LINKED -> isLinked() ? 1 : 0;
                case ValveMenu.DATA_FACING -> getFacing().get3DDataValue();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == ValveMenu.DATA_AUTO_TRANSFER) {
                autoTransfer = value != 0;
            }
        }

        @Override
        public int getCount() {
            return ValveMenu.DATA_COUNT;
        }
    };

    public ValveBlockEntity(ValveKind valveKind, BlockPos pos, BlockState state) {
        super(resolveType(valveKind), pos, state);
        this.valveKind = valveKind;
        long maxReceive = valveKind == ValveKind.ENERGY_INLET ? MAX_ENERGY_TRANSFER_EU : 0L;
        long maxExtract = valveKind == ValveKind.ENERGY_OUTLET ? MAX_ENERGY_TRANSFER_EU : 0L;
        this.energyStorage = new ExtractiveEnergyStorage(
                ENERGY_CAPACITY_EU,
                maxReceive,
                maxExtract,
                EnergyTier.ANY,
                this::setChanged
        );
    }

    private static BlockEntityType<?> resolveType(ValveKind kind) {
        return switch (kind) {
            case ITEM_INLET -> ModBlockEntities.ITEM_INLET_VALVE.get();
            case ITEM_OUTLET -> ModBlockEntities.ITEM_OUTLET_VALVE.get();
            case FLUID_INLET -> ModBlockEntities.FLUID_INLET_VALVE.get();
            case FLUID_OUTLET -> ModBlockEntities.FLUID_OUTLET_VALVE.get();
            case ENERGY_INLET -> ModBlockEntities.ENERGY_INLET_VALVE.get();
            case ENERGY_OUTLET -> ModBlockEntities.ENERGY_OUTLET_VALVE.get();
        };
    }

    public ValveKind getValveKind() {
        return valveKind;
    }

    public Direction getFacing() {
        BlockState state = getBlockState();
        return state.hasProperty(ValveBlock.FACING) ? state.getValue(ValveBlock.FACING) : Direction.NORTH;
    }

    public boolean isAutoTransfer() {
        return autoTransfer;
    }

    public void setAutoTransfer(boolean autoTransfer) {
        this.autoTransfer = autoTransfer;
        setChanged();
    }

    public boolean isLinked() {
        return linkedControllerPos != null;
    }

    @Nullable
    public BlockPos getLinkedControllerPos() {
        return linkedControllerPos;
    }

    public void setLinkedControllerPos(@Nullable BlockPos controllerPos) {
        if (controllerPos == null && this.linkedControllerPos == null) {
            return;
        }
        if (controllerPos != null && controllerPos.equals(this.linkedControllerPos)) {
            return;
        }
        this.linkedControllerPos = controllerPos == null ? null : controllerPos.immutable();
        setChanged();
    }

    public ItemStackHandler getItemInventory() {
        return itemInventory;
    }

    @Nullable
    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        if (valveKind.ioType() != ValveKind.IOType.ITEM) {
            return null;
        }
        return valveKind.isInlet() ? insertOnlyItemHandler : extractOnlyItemHandler;
    }

    public FluidTank getFluidTank() {
        return fluidTank;
    }

    @Nullable
    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        if (valveKind.ioType() != ValveKind.IOType.FLUID) {
            return null;
        }
        return valveKind.isInlet() ? fillOnlyFluidHandler : drainOnlyFluidHandler;
    }

    @Nullable
    public ExtractiveEnergyStorage getExternalEnergyStorage(@Nullable Direction side) {
        if (valveKind.ioType() != ValveKind.IOType.ENERGY) {
            return null;
        }
        if (valveKind == ValveKind.ENERGY_OUTLET && side != null && side != getFacing()) {
            return null;
        }
        return energyStorage;
    }

    public ExtractiveEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public boolean consumeEu(long amount) {
        if (valveKind != ValveKind.ENERGY_INLET || amount <= 0) {
            return false;
        }
        if (energyStorage.getEuStored() < amount) {
            return false;
        }
        energyStorage.setEuStored(energyStorage.getEuStored() - amount);
        return true;
    }

    public long receiveInternalEu(long amount) {
        if (valveKind != ValveKind.ENERGY_OUTLET || amount <= 0) {
            return 0L;
        }
        long space = energyStorage.getMaxEuStored() - energyStorage.getEuStored();
        long accepted = Math.min(space, amount);
        if (accepted > 0) {
            energyStorage.setEuStored(energyStorage.getEuStored() + accepted);
        }
        return accepted;
    }

    public ContainerData getData() {
        return data;
    }

    private int getPrimaryAmount() {
        return switch (valveKind.ioType()) {
            case FLUID -> fluidTank.getFluidAmount();
            case ENERGY -> (int) Math.min(Integer.MAX_VALUE, energyStorage.getEuStored());
            case ITEM -> 0;
        };
    }

    private int getPrimaryCapacity() {
        return switch (valveKind.ioType()) {
            case FLUID -> fluidTank.getCapacity();
            case ENERGY -> (int) Math.min(Integer.MAX_VALUE, energyStorage.getMaxEuStored());
            case ITEM -> ITEM_SLOTS;
        };
    }

    private int getStoredFluidRegistryId() {
        if (valveKind.ioType() != ValveKind.IOType.FLUID || fluidTank.isEmpty()) {
            return -1;
        }
        Fluid fluid = fluidTank.getFluid().getFluid();
        return fluid == Fluids.EMPTY ? -1 : BuiltInRegistries.FLUID.getId(fluid);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ValveBlockEntity valve) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (valve.linkedControllerPos != null) {
            if (!(serverLevel.getBlockEntity(valve.linkedControllerPos) instanceof MultiblockMachineBlockEntity controller)
                    || !controller.isFormed()) {
                valve.setLinkedControllerPos(null);
            }
        }
        if (!valve.autoTransfer) {
            return;
        }

        Direction portSide = valve.getFacing();
        BlockPos neighborPos = pos.relative(portSide);
        Direction neighborFace = portSide.getOpposite();

        switch (valve.valveKind) {
            case ITEM_INLET -> pullItemsFromNeighbor(serverLevel, neighborPos, neighborFace, valve.itemInventory);
            case ITEM_OUTLET -> pushItemsToNeighbor(serverLevel, neighborPos, neighborFace, valve.itemInventory);
            case FLUID_INLET -> {
                if (valve.fluidTank.getSpace() > 0) {
                    IFluidHandler neighbor = serverLevel.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos, neighborFace);
                    if (neighbor != null) {
                        FluidUtil.tryFluidTransfer(valve.fluidTank, neighbor, valve.fluidTank.getSpace(), true);
                    }
                }
            }
            case FLUID_OUTLET -> {
                if (!valve.fluidTank.isEmpty()) {
                    IFluidHandler neighbor = serverLevel.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos, neighborFace);
                    if (neighbor != null) {
                        FluidUtil.tryFluidTransfer(neighbor, valve.fluidTank, valve.fluidTank.getFluidAmount(), true);
                    }
                }
            }
            case ENERGY_INLET -> pullFeFromNeighbor(serverLevel, neighborPos, neighborFace, valve.energyStorage);
            case ENERGY_OUTLET -> pushEnergyToNeighbor(serverLevel, neighborPos, neighborFace, valve.energyStorage);
        }
    }

    private static void pullItemsFromNeighbor(
            ServerLevel level,
            BlockPos neighborPos,
            Direction neighborFace,
            ItemStackHandler dest
    ) {
        IItemHandler source = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, neighborFace);
        if (source == null) {
            return;
        }
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack available = source.extractItem(slot, 64, true);
            if (available.isEmpty()) {
                continue;
            }
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(dest, available, false);
            int moved = available.getCount() - remainder.getCount();
            if (moved > 0) {
                source.extractItem(slot, moved, false);
                return;
            }
        }
    }

    private static void pushItemsToNeighbor(
            ServerLevel level,
            BlockPos neighborPos,
            Direction neighborFace,
            ItemStackHandler source
    ) {
        IItemHandler dest = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, neighborFace);
        if (dest == null) {
            return;
        }
        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack inSlot = source.getStackInSlot(slot);
            if (inSlot.isEmpty()) {
                continue;
            }
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(dest, inSlot.copy(), false);
            int moved = inSlot.getCount() - remainder.getCount();
            if (moved > 0) {
                source.extractItem(slot, moved, false);
            }
        }
    }

    private static void pullFeFromNeighbor(
            ServerLevel level,
            BlockPos neighborPos,
            Direction neighborFace,
            ExtractiveEnergyStorage storage
    ) {
        if (storage.getEuStored() >= storage.getMaxEuStored()) {
            return;
        }
        IEnergyStorage source = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, neighborFace);
        if (source == null || !source.canExtract()) {
            return;
        }
        int maxAcceptedFe = storage.receiveEnergy(Integer.MAX_VALUE, true);
        if (maxAcceptedFe <= 0) {
            return;
        }
        int pulledFe = source.extractEnergy(maxAcceptedFe, true);
        if (pulledFe <= 0) {
            return;
        }
        int receivedFe = storage.receiveEnergy(pulledFe, false);
        if (receivedFe > 0) {
            source.extractEnergy(receivedFe, false);
        }
    }

    private static void pushEnergyToNeighbor(
            ServerLevel level,
            BlockPos neighborPos,
            Direction neighborFace,
            ExtractiveEnergyStorage storage
    ) {
        if (storage.getEuStored() <= 0) {
            return;
        }
        if (ModList.get().isLoaded(MI_MOD_ID)) {
            long movedEu = MIEnergyCompat.tryPushEu(level, neighborPos, neighborFace, storage, MAX_ENERGY_TRANSFER_EU);
            if (movedEu > 0 || storage.getEuStored() <= 0) {
                return;
            }
        }
        IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, neighborFace);
        if (target == null || !target.canReceive()) {
            return;
        }
        int availableFe = storage.extractEnergy(Integer.MAX_VALUE, true);
        if (availableFe <= 0) {
            return;
        }
        int acceptedFe = target.receiveEnergy(availableFe, false);
        if (acceptedFe > 0) {
            storage.extractEnergy(acceptedFe, false);
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        if (valveKind.ioType() == ValveKind.IOType.ITEM) {
            for (int i = 0; i < itemInventory.getSlots(); i++) {
                ItemStack stack = itemInventory.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }
        }
    }

    public void writeMenuData(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeEnum(valveKind);
        buf.writeBoolean(autoTransfer);
        buf.writeBoolean(isLinked());
        buf.writeEnum(getFacing());
        buf.writeVarInt(getPrimaryAmount());
        buf.writeVarInt(getPrimaryCapacity());
        buf.writeVarInt(getStoredFluidRegistryId());
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.extractiveindustries." + valveKind.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ValveMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("AutoTransfer", autoTransfer);
        if (linkedControllerPos != null) {
            tag.putLong("LinkedController", linkedControllerPos.asLong());
        }
        if (valveKind.ioType() == ValveKind.IOType.ITEM) {
            tag.put("Inventory", itemInventory.serializeNBT(registries));
        } else if (valveKind.ioType() == ValveKind.IOType.FLUID) {
            fluidTank.writeToNBT(registries, tag);
        } else {
            energyStorage.save(tag, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        autoTransfer = !tag.contains("AutoTransfer") || tag.getBoolean("AutoTransfer");
        linkedControllerPos = tag.contains("LinkedController") ? BlockPos.of(tag.getLong("LinkedController")) : null;
        if (valveKind.ioType() == ValveKind.IOType.ITEM && tag.contains("Inventory")) {
            itemInventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        } else if (valveKind.ioType() == ValveKind.IOType.FLUID) {
            fluidTank.readFromNBT(registries, tag);
        } else if (valveKind.ioType() == ValveKind.IOType.ENERGY) {
            energyStorage.load(tag, registries);
        }
    }
}
