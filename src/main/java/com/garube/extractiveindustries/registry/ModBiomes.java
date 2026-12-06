package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.datagen.ModWorldGenProvider;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientMoodSettings;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class ModBiomes {
    public static final ResourceKey<Biome> SALT_FLAT = ResourceKey.create(
            Registries.BIOME,
            ExtractiveIndustries.id("salt_flat")
    );

    public static final ResourceKey<Biome> NETHER_SALT_FLAT = ResourceKey.create(
            Registries.BIOME,
            ExtractiveIndustries.id("nether_salt_flat")
    );

    public static final ResourceKey<Biome> OIL_SANDS = ResourceKey.create(
            Registries.BIOME,
            ExtractiveIndustries.id("oil_sands")
    );

    private ModBiomes() {
    }

    public static Biome saltFlat(
            HolderGetter<PlacedFeature> placedFeatures,
            HolderGetter<ConfiguredWorldCarver<?>> worldCarvers
    ) {
        MobSpawnSettings.Builder mobSpawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.desertSpawns(mobSpawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, worldCarvers);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE_EXTRA_UNDERGROUND);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CANYON);
        generation.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_UNDERGROUND);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);

        generation.addFeature(
                GenerationStep.Decoration.LAKES,
                placedFeatures.getOrThrow(ModWorldGenProvider.BRINE_LAKE_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.UNDERGROUND_ORES,
                placedFeatures.getOrThrow(ModWorldGenProvider.ALKALI_SALT_POCKET_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.UNDERGROUND_ORES,
                placedFeatures.getOrThrow(ModWorldGenProvider.LITHIUM_SALT_POCKET_PF)
        );

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0F)
                .downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x62B3A8)
                        .waterFogColor(0x285E58)
                        .fogColor(0xE4E9EA)
                        .skyColor(calculateSkyColor(2.0F))
                        .grassColorOverride(0xBFB755)
                        .foliageColorOverride(0xAEA42A)
                        .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_DESERT))
                        .build())
                .mobSpawnSettings(mobSpawns.build())
                .generationSettings(generation.build())
                .build();
    }

    public static Biome netherSaltFlat(
            HolderGetter<PlacedFeature> placedFeatures,
            HolderGetter<ConfiguredWorldCarver<?>> worldCarvers
    ) {
        MobSpawnSettings.Builder mobSpawns = new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.GHAST, 8, 1, 2))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SKELETON, 10, 1, 3))
                .addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.MAGMA_CUBE, 6, 1, 3));

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, worldCarvers);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.NETHER_CAVE);

        generation.addFeature(
                GenerationStep.Decoration.LAKES,
                placedFeatures.getOrThrow(ModWorldGenProvider.NETHER_BRINE_POOL_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                placedFeatures.getOrThrow(ModWorldGenProvider.SALT_STALAGMITE_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                placedFeatures.getOrThrow(ModWorldGenProvider.SYLVITE_PILLAR_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                placedFeatures.getOrThrow(ModWorldGenProvider.CHLORINE_VENT_PF)
        );
        generation.addFeature(
                GenerationStep.Decoration.SURFACE_STRUCTURES,
                placedFeatures.getOrThrow(ModWorldGenProvider.CHLORINE_FLOATING_ISLAND_PF)
        );

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0F)
                .downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x62B3A8)
                        .waterFogColor(0x285E58)
                        .fogColor(0x7B7468)
                        .skyColor(calculateSkyColor(2.0F))
                        .ambientParticle(new AmbientParticleSettings(ParticleTypes.WHITE_ASH, 0.015F))
                        .ambientLoopSound(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP)
                        .ambientMoodSound(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 6000, 8, 2.0D))
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_BASALT_DELTAS))
                        .build())
                .mobSpawnSettings(mobSpawns.build())
                .generationSettings(generation.build())
                .build();
    }

    public static Biome oilSands(
            HolderGetter<PlacedFeature> placedFeatures,
            HolderGetter<ConfiguredWorldCarver<?>> worldCarvers
    ) {
        MobSpawnSettings.Builder mobSpawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.snowySpawns(mobSpawns);

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, worldCarvers);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CAVE_EXTRA_UNDERGROUND);
        generation.addCarver(GenerationStep.Carving.AIR, Carvers.CANYON);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        generation.addFeature(
                GenerationStep.Decoration.UNDERGROUND_ORES,
                placedFeatures.getOrThrow(ModWorldGenProvider.TAR_SAND_OVERWORLD_PF)
        );

        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.1F)
                .downfall(0.1F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x4E4638)
                        .waterFogColor(0x28231B)
                        .fogColor(0xA6A095)
                        .skyColor(calculateSkyColor(0.2F))
                        .grassColorOverride(0x6D6A4E)
                        .foliageColorOverride(0x5E5B42)
                        .ambientMoodSound(AmbientMoodSettings.LEGACY_CAVE_SETTINGS)
                        .backgroundMusic(Musics.createGameMusic(SoundEvents.MUSIC_BIOME_SPARSE_JUNGLE))
                        .build())
                .mobSpawnSettings(mobSpawns.build())
                .generationSettings(generation.build())
                .build();
    }

    private static int calculateSkyColor(float temperature) {
        float clamped = Mth.clamp(temperature / 3.0F, -1.0F, 1.0F);
        return Mth.hsvToRgb(0.62222224F - clamped * 0.05F, 0.5F + clamped * 0.1F, 1.0F);
    }
}
