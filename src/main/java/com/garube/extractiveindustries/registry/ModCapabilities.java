package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.compat.mi.MIEnergyCompat;
import com.garube.extractiveindustries.energy.ExtractiveEnergyStorage;
import com.garube.extractiveindustries.fluid.SolutionBucketWrapper;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModCapabilities {
    private static final String MI_MOD_ID = "modern_industrialization";

    private ModCapabilities() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(EventPriority.HIGH, ModCapabilities::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        Item[] bucketItems = ModItems.BUCKETS.stream()
                .map(DeferredHolder::get)
                .toArray(Item[]::new);
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new FluidBucketWrapper(stack),
                bucketItems
        );
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> new SolutionBucketWrapper(stack),
                ModItems.SOLUTION_BUCKET.get()
        );

        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.FLUID_PUMP.get(),
                (pump, side) -> (side == Direction.UP || side == null) ? pump.getTopFluidHandler() : null
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.FLUID_PUMP.get(),
                (pump, side) -> side != Direction.DOWN ? pump.getEnergyStorage() : null
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.QUARRY.get(),
                (quarry, side) -> quarry.getExtractOnlyHandler()
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.QUARRY.get(),
                (quarry, side) -> quarry.getEnergyStorage()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.WELL_DRILLER.get(),
                (driller, side) -> side != Direction.DOWN ? driller.getExtractOnlyHandler() : null
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.WELL_DRILLER.get(),
                (driller, side) -> side != Direction.DOWN ? driller.getEnergyStorage() : null
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.TUNNEL_BORER.get(),
                (borer, side) -> borer.getExtractOnlyHandler()
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.TUNNEL_BORER.get(),
                (borer, side) -> borer.getEnergyStorage()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.COKE_OVEN.get(),
                (machine, side) -> machine.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.ALLOY_FOUNDRY.get(),
                (machine, side) -> machine.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.BLAST_FURNACE.get(),
                (machine, side) -> machine.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.KILN.get(),
                (machine, side) -> machine.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.CHARCOAL_FURNACE.get(),
                (machine, side) -> machine.getItemHandler()
        );

        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.ITEM_INLET_VALVE.get(),
                (valve, side) -> valve.getExternalItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.ITEM_OUTLET_VALVE.get(),
                (valve, side) -> valve.getExternalItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.FLUID_INLET_VALVE.get(),
                (valve, side) -> valve.getExternalFluidHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.FLUID_OUTLET_VALVE.get(),
                (valve, side) -> valve.getExternalFluidHandler(side)
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.ENERGY_INLET_VALVE.get(),
                (valve, side) -> valve.getExternalEnergyStorage(side)
        );
        registerEnergyBlockEntity(
                event,
                ModBlockEntities.ENERGY_OUTLET_VALVE.get(),
                (valve, side) -> valve.getExternalEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.BOROSILICATE_TANK.get(),
                (tank, side) -> tank.getFluidHandler()
        );
    }

    /**
     * Registers both NeoForge FE and Modern Industrialization EU (when MI is loaded)
     * for any future machine or generator block entity.
     */
    public static <T extends BlockEntity> void registerEnergyBlockEntity(
            RegisterCapabilitiesEvent event,
            BlockEntityType<T> blockEntityType,
            BiFunction<T, Direction, ExtractiveEnergyStorage> storageLookup
    ) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, blockEntityType, storageLookup::apply);
        if (ModList.get().isLoaded(MI_MOD_ID)) {
            MIEnergyCompat.registerEnergyBlockEntity(event, blockEntityType, storageLookup);
        }
    }
}
