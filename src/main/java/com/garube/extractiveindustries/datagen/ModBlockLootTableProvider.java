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
        return blocks;
    }
}
