package com.garube.extractiveindustries.datagen;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ModDataGenServer {
    private ModDataGenServer() {
    }

    public static void configure(
            DataGenerator gen,
            ExistingFileHelper fileHelper,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            boolean run,
            boolean runtimeDatagen
    ) {
        PackOutput packOutput = gen.getPackOutput();

        ModBlockTagsProvider blockTagsProvider =
                new ModBlockTagsProvider(packOutput, lookupProvider, fileHelper);
        gen.addProvider(run, blockTagsProvider);
        gen.addProvider(run, new ModFluidTagsProvider(packOutput, lookupProvider, fileHelper));
        gen.addProvider(run, new ModItemTagsProvider(
                packOutput,
                lookupProvider,
                blockTagsProvider.contentsGetter(),
                fileHelper
        ));
        gen.addProvider(run, new LootTableProvider(
                packOutput,
                Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK)),
                lookupProvider
        ));
        gen.addProvider(run, new ModBiomeTagsProvider(packOutput, lookupProvider, fileHelper));
        gen.addProvider(run, new ModWorldGenProvider(packOutput, lookupProvider));
        gen.addProvider(run, new ModRecipeProvider(packOutput, lookupProvider));
    }
}
