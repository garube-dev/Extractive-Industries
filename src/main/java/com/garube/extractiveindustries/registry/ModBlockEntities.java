package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.BorosilicateTankBlockEntity;
import com.garube.extractiveindustries.block.FluidPumpBlockEntity;
import com.garube.extractiveindustries.block.MultiblockMachineBlockEntity;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.block.QuarryBlockEntity;
import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.garube.extractiveindustries.block.ValveBlockEntity;
import com.garube.extractiveindustries.block.ValveKind;
import com.garube.extractiveindustries.block.WellDrillerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExtractiveIndustries.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPumpBlockEntity>> FLUID_PUMP =
            BLOCK_ENTITIES.register(
                    "fluid_pump",
                    () -> BlockEntityType.Builder.of(
                            FluidPumpBlockEntity::new,
                            ModBlocks.FLUID_PUMP.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuarryBlockEntity>> QUARRY =
            BLOCK_ENTITIES.register(
                    "quarry",
                    () -> BlockEntityType.Builder.of(
                            QuarryBlockEntity::new,
                            ModBlocks.QUARRY.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WellDrillerBlockEntity>> WELL_DRILLER =
            BLOCK_ENTITIES.register(
                    "well_driller",
                    () -> BlockEntityType.Builder.of(
                            WellDrillerBlockEntity::new,
                            ModBlocks.WELL_DRILLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TunnelBorerBlockEntity>> TUNNEL_BORER =
            BLOCK_ENTITIES.register(
                    "tunnel_borer",
                    () -> BlockEntityType.Builder.of(
                            TunnelBorerBlockEntity::new,
                            ModBlocks.TUNNEL_BORER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockMachineBlockEntity>> COKE_OVEN =
            BLOCK_ENTITIES.register(
                    "coke_oven",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MultiblockMachineBlockEntity(MultiblockMachineType.COKE_OVEN, pos, state),
                            ModBlocks.COKE_OVEN.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockMachineBlockEntity>> ALLOY_FOUNDRY =
            BLOCK_ENTITIES.register(
                    "alloy_foundry",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MultiblockMachineBlockEntity(MultiblockMachineType.ALLOY_FOUNDRY, pos, state),
                            ModBlocks.ALLOY_FOUNDRY.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockMachineBlockEntity>> BLAST_FURNACE =
            BLOCK_ENTITIES.register(
                    "blast_furnace",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MultiblockMachineBlockEntity(MultiblockMachineType.BLAST_FURNACE, pos, state),
                            ModBlocks.BLAST_FURNACE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockMachineBlockEntity>> KILN =
            BLOCK_ENTITIES.register(
                    "kiln",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MultiblockMachineBlockEntity(MultiblockMachineType.KILN, pos, state),
                            ModBlocks.KILN.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockMachineBlockEntity>> CHARCOAL_FURNACE =
            BLOCK_ENTITIES.register(
                    "charcoal_furnace",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new MultiblockMachineBlockEntity(MultiblockMachineType.CHARCOAL_FURNACE, pos, state),
                            ModBlocks.CHARCOAL_FURNACE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> ITEM_INLET_VALVE =
            BLOCK_ENTITIES.register(
                    "item_inlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.ITEM_INLET, pos, state),
                            ModBlocks.ITEM_INLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> ITEM_OUTLET_VALVE =
            BLOCK_ENTITIES.register(
                    "item_outlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.ITEM_OUTLET, pos, state),
                            ModBlocks.ITEM_OUTLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> FLUID_INLET_VALVE =
            BLOCK_ENTITIES.register(
                    "fluid_inlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.FLUID_INLET, pos, state),
                            ModBlocks.FLUID_INLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> FLUID_OUTLET_VALVE =
            BLOCK_ENTITIES.register(
                    "fluid_outlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.FLUID_OUTLET, pos, state),
                            ModBlocks.FLUID_OUTLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> ENERGY_INLET_VALVE =
            BLOCK_ENTITIES.register(
                    "energy_inlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.ENERGY_INLET, pos, state),
                            ModBlocks.ENERGY_INLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveBlockEntity>> ENERGY_OUTLET_VALVE =
            BLOCK_ENTITIES.register(
                    "energy_outlet_valve",
                    () -> BlockEntityType.Builder.of(
                            (pos, state) -> new ValveBlockEntity(ValveKind.ENERGY_OUTLET, pos, state),
                            ModBlocks.ENERGY_OUTLET_VALVE.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BorosilicateTankBlockEntity>> BOROSILICATE_TANK =
            BLOCK_ENTITIES.register(
                    "borosilicate_tank",
                    () -> BlockEntityType.Builder.of(
                            BorosilicateTankBlockEntity::new,
                            ModBlocks.BOROSILICATE_TANK.get()
                    ).build(null)
            );

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
