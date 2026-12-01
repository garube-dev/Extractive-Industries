package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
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
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(
                        ModBlocks.TAR_SAND.get(),
                        ModBlocks.SALT.get(),
                        ModBlocks.ALKALI_SALT.get(),
                        ModBlocks.QUICKLIME.get(),
                        ModBlocks.SLACKED_LIME.get(),
                        ModBlocks.POTASH.get(),
                        ModBlocks.SODA_ASH.get(),
                        ModBlocks.LITHIUM_CARBONATE.get(),
                        ModBlocks.POTASSIUM_HYDROXIDE.get(),
                        ModBlocks.SODIUM_HYDROXIDE.get(),
                        ModBlocks.LITHIUM_HYDROXIDE.get()
                );

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        ModBlocks.SPODUMENE.get(),
                        ModBlocks.PHOSPHORATE.get(),
                        ModBlocks.GYPSUM.get(),
                        ModBlocks.SALT.get(),
                        ModBlocks.ALKALI_SALT.get(),
                        ModBlocks.LIMESTONE.get(),
                        ModBlocks.FLUORITE.get(),
                        ModBlocks.POTASH.get(),
                        ModBlocks.LITHIUM_CARBONATE.get(),
                        ModBlocks.POTASSIUM_HYDROXIDE.get(),
                        ModBlocks.SODIUM_HYDROXIDE.get(),
                        ModBlocks.LITHIUM_HYDROXIDE.get(),
                        ModBlocks.FLUID_PUMP.get(),
                        ModBlocks.WELL_DRILLER.get(),
                        ModBlocks.PUMP_PIPE.get(),
                        ModBlocks.QUARRY.get(),
                        ModBlocks.TUNNEL_BORER.get(),
                        ModBlocks.QUARRY_FRAME.get()
                );

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.SPODUMENE.get());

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
