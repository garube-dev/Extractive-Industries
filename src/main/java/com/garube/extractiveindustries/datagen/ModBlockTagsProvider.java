package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Block block = ModBlocks.mineralBlock(def).get();
            for (TagKey<Block> blockTag : def.blockTags()) {
                tag(blockTag).add(block);
            }
        }

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        ModBlocks.FLUID_PUMP.get(),
                        ModBlocks.WELL_DRILLER.get(),
                        ModBlocks.PUMP_PIPE.get(),
                        ModBlocks.QUARRY.get(),
                        ModBlocks.TUNNEL_BORER.get(),
                        ModBlocks.QUARRY_FRAME.get()
                );

        tag(ModTags.Blocks.MACHINE)
                .add(
                        ModBlocks.FLUID_PUMP.get(),
                        ModBlocks.WELL_DRILLER.get(),
                        ModBlocks.QUARRY.get(),
                        ModBlocks.TUNNEL_BORER.get()
                );

        tag(ModTags.Blocks.PLANT)
                .add(
                        ModBlocks.RUBBER_LOG.get(),
                        ModBlocks.RUBBER_LEAVES.get(),
                        ModBlocks.RUBBER_SAPLING.get()
                );

        tag(BlockTags.LOGS)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.LEAVES)
                .add(ModBlocks.RUBBER_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.RUBBER_LEAVES.get());
        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.RUBBER_SAPLING.get());
    }
}
