package com.garube.extractiveindustries.client.datagen;

import com.garube.extractiveindustries.datagen.ModBlockStateProvider;
import com.garube.extractiveindustries.datagen.ModItemModelProvider;
import com.garube.extractiveindustries.datagen.ModLanguageProvider;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ModDataGenClient {
    private ModDataGenClient() {
    }

    public static void configure(
            DataGenerator gen,
            ExistingFileHelper fileHelper,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            boolean run,
            boolean runtimeDatagen
    ) {
        PackOutput packOutput = gen.getPackOutput();
        gen.addProvider(run, new ModTexturesProvider(packOutput, fileHelper, runtimeDatagen));
        gen.addProvider(run, new ModBlockStateProvider(packOutput, fileHelper));
        gen.addProvider(run, new ModItemModelProvider(packOutput, fileHelper));
        gen.addProvider(run, new ModLanguageProvider(packOutput));
    }
}
