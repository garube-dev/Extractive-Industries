package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.registry.ModBlocks;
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
        dropSelf(ModBlocks.TAR_SAND.get());
        dropSelf(ModBlocks.SPODUMENE.get());
        dropSelf(ModBlocks.PHOSPHORATE.get());
        dropSelf(ModBlocks.GYPSUM.get());
        dropSelf(ModBlocks.SALT.get());
        dropSelf(ModBlocks.ALKALI_SALT.get());
        dropSelf(ModBlocks.LIMESTONE.get());
        dropSelf(ModBlocks.QUICKLIME.get());
        dropSelf(ModBlocks.SLACKED_LIME.get());
        dropSelf(ModBlocks.POTASH.get());
        dropSelf(ModBlocks.SODA_ASH.get());
        dropSelf(ModBlocks.FLUORITE.get());
        dropSelf(ModBlocks.LITHIUM_CARBONATE.get());
        dropSelf(ModBlocks.POTASSIUM_HYDROXIDE.get());
        dropSelf(ModBlocks.SODIUM_HYDROXIDE.get());
        dropSelf(ModBlocks.LITHIUM_HYDROXIDE.get());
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
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ModBlocks.TAR_SAND.get(),
                ModBlocks.SPODUMENE.get(),
                ModBlocks.PHOSPHORATE.get(),
                ModBlocks.GYPSUM.get(),
                ModBlocks.SALT.get(),
                ModBlocks.ALKALI_SALT.get(),
                ModBlocks.LIMESTONE.get(),
                ModBlocks.QUICKLIME.get(),
                ModBlocks.SLACKED_LIME.get(),
                ModBlocks.POTASH.get(),
                ModBlocks.SODA_ASH.get(),
                ModBlocks.FLUORITE.get(),
                ModBlocks.LITHIUM_CARBONATE.get(),
                ModBlocks.POTASSIUM_HYDROXIDE.get(),
                ModBlocks.SODIUM_HYDROXIDE.get(),
                ModBlocks.LITHIUM_HYDROXIDE.get(),
                ModBlocks.RUBBER_LOG.get(),
                ModBlocks.RUBBER_LEAVES.get(),
                ModBlocks.RUBBER_SAPLING.get(),
                ModBlocks.FLUID_PUMP.get(),
                ModBlocks.WELL_DRILLER.get(),
                ModBlocks.QUARRY.get(),
                ModBlocks.TUNNEL_BORER.get()
        );
    }
}
