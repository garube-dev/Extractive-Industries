package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            dropSelf(ModBlocks.mineralBlock(def).get());
        }
        dropSelf(ModBlocks.RUBBER_LOG.get());
        dropSelf(ModBlocks.RUBBER_SAPLING.get());
        add(
                ModBlocks.RUBBER_LEAVES.get(),
                block -> createLeavesDrops(block, ModBlocks.RUBBER_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES)
        );
        dropSelf(ModBlocks.FLUID_PUMP.get());
        dropSelf(ModBlocks.WELL_DRILLER.get());
        dropSelf(ModBlocks.QUARRY.get());
        dropSelf(ModBlocks.TUNNEL_BORER.get());
        dropSelf(ModBlocks.COKE_OVEN.get());
        dropSelf(ModBlocks.ALLOY_FOUNDRY.get());
        dropSelf(ModBlocks.BLAST_FURNACE.get());
        dropSelf(ModBlocks.KILN.get());
        dropSelf(ModBlocks.CHARCOAL_FURNACE.get());
        dropSelf(ModBlocks.BOROSILICATE_GLASS.get());
        dropSelf(ModBlocks.BOROSILICATE_TANK.get());
        for (var valve : ModBlocks.VALVES) {
            dropSelf(valve.get());
        }
        for (var explosive : ModBlocks.EXPLOSIVES) {
            dropSelf(explosive.get());
        }

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            Block block = entry.block().get();
            if (entry.partKey().equals(com.garube.extractiveindustries.materials.part.EiParts.ORE.key())
                    || entry.partKey().equals(com.garube.extractiveindustries.materials.part.EiParts.ORE_DEEPSLATE.key())) {
                var material = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(entry.materialName());
                var dropPart = material.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.RAW_METAL);
                if (dropPart == null) {
                    dropPart = material.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.GEM);
                }
                if (dropPart != null) {
                    var finalDropPart = dropPart;
                    add(block, b -> createOreDrop(b, finalDropPart.asItem()));
                } else {
                    dropSelf(block);
                }
            } else {
                dropSelf(block);
            }
        }
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        List<Block> blocks = new ArrayList<>();
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            blocks.add(ModBlocks.mineralBlock(def).get());
        }
        blocks.add(ModBlocks.RUBBER_LOG.get());
        blocks.add(ModBlocks.RUBBER_LEAVES.get());
        blocks.add(ModBlocks.RUBBER_SAPLING.get());
        blocks.add(ModBlocks.FLUID_PUMP.get());
        blocks.add(ModBlocks.WELL_DRILLER.get());
        blocks.add(ModBlocks.QUARRY.get());
        blocks.add(ModBlocks.TUNNEL_BORER.get());
        blocks.add(ModBlocks.COKE_OVEN.get());
        blocks.add(ModBlocks.ALLOY_FOUNDRY.get());
        blocks.add(ModBlocks.BLAST_FURNACE.get());
        blocks.add(ModBlocks.KILN.get());
        blocks.add(ModBlocks.CHARCOAL_FURNACE.get());
        blocks.add(ModBlocks.BOROSILICATE_GLASS.get());
        blocks.add(ModBlocks.BOROSILICATE_TANK.get());
        for (var valve : ModBlocks.VALVES) {
            blocks.add(valve.get());
        }
        for (var explosive : ModBlocks.EXPLOSIVES) {
            blocks.add(explosive.get());
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            blocks.add(entry.block().get());
        }
        return blocks;
    }
}
