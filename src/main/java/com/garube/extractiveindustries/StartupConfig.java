package com.garube.extractiveindustries;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class StartupConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DATAGEN_ON_STARTUP = BUILDER
            .comment("Run Extractive Industries runtime datagen on startup for materials, salts, and textures.")
            .gameRestart()
            .define("datagenOnStartup", true);

    public static final ModConfigSpec.BooleanValue LOAD_RUNTIME_GENERATED_RESOURCES = BUILDER
            .comment("Additionally load runtime-generated resources from extractiveindustries/generated_resources.")
            .gameRestart()
            .define("loadRuntimeGeneratedResources", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private StartupConfig() {
    }
}
