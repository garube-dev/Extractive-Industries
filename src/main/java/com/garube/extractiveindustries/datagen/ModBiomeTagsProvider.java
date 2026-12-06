package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBiomes;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModBiomeTagsProvider extends BiomeTagsProvider {
    public static final TagKey<Biome> PREFERRED_HYDROCARBON_BIOMES = TagKey.create(
            Registries.BIOME,
            ExtractiveIndustries.id("preferred_hydrocarbon_biomes")
    );

    public ModBiomeTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(PREFERRED_HYDROCARBON_BIOMES)
                .addOptionalTag(Tags.Biomes.IS_DESERT.location())
                .addOptional(ModBiomes.SALT_FLAT.location())
                .addOptional(ModBiomes.OIL_SANDS.location())
                .add(
                        Biomes.DESERT,
                        Biomes.SNOWY_PLAINS,
                        Biomes.SNOWY_TAIGA,
                        Biomes.ICE_SPIKES
                );

        tag(BiomeTags.IS_OVERWORLD).addOptional(ModBiomes.SALT_FLAT.location());
        tag(Tags.Biomes.IS_HOT_OVERWORLD).addOptional(ModBiomes.SALT_FLAT.location());
        tag(Tags.Biomes.IS_DRY_OVERWORLD).addOptional(ModBiomes.SALT_FLAT.location());
        tag(Tags.Biomes.IS_DESERT).addOptional(ModBiomes.SALT_FLAT.location());
        tag(Tags.Biomes.IS_WASTELAND).addOptional(ModBiomes.SALT_FLAT.location());

        tag(BiomeTags.IS_OVERWORLD).addOptional(ModBiomes.OIL_SANDS.location());
        tag(Tags.Biomes.IS_COLD_OVERWORLD).addOptional(ModBiomes.OIL_SANDS.location());
        tag(Tags.Biomes.IS_WASTELAND).addOptional(ModBiomes.OIL_SANDS.location());

        tag(BiomeTags.IS_NETHER).addOptional(ModBiomes.NETHER_SALT_FLAT.location());
        tag(Tags.Biomes.IS_WASTELAND).addOptional(ModBiomes.NETHER_SALT_FLAT.location());
    }
}
