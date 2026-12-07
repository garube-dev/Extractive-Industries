package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
import com.garube.extractiveindustries.worldgen.PairedOreVeinConfiguration;
import com.garube.extractiveindustries.worldgen.ProximityOreVeinConfiguration;
import com.garube.extractiveindustries.worldgen.SaltPatchConfiguration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModWorldGenProvider extends DatapackBuiltinEntriesProvider {
    public static final ResourceKey<ConfiguredFeature<?, ?>> NATURAL_GAS_POCKET_CF = configuredKey("natural_gas_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIGHT_CRUDE_OIL_POCKET_CF = configuredKey("light_crude_oil_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SOUR_CRUDE_OIL_POCKET_CF = configuredKey("sour_crude_oil_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEAVY_CRUDE_OIL_POCKET_CF = configuredKey("heavy_crude_oil_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARBON_MONOXIDE_CAVE_CF = configuredKey("carbon_monoxide_cave");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CARBON_MONOXIDE_MINESHAFT_CF = configuredKey("carbon_monoxide_mineshaft");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ALKALI_SALT_POCKET_CF = configuredKey("alkali_salt_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LITHIUM_SALT_POCKET_CF = configuredKey("lithium_salt_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BRINE_LAKE_CF = configuredKey("brine_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAR_SAND_ORE_CF = configuredKey("tar_sand_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPODUMENE_ORE_CF = configuredKey("spodumene_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> APATITE_ORE_CF = configuredKey("apatite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIMESTONE_ORE_CF = configuredKey("limestone_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GYPSUM_ORE_CF = configuredKey("gypsum_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLUORITE_ORE_CF = configuredKey("fluorite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAUXITE_ORE_CF = configuredKey("bauxite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHROMITE_ORE_CF = configuredKey("chromite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GALENA_SPHALERITE_ORE_CF = configuredKey("galena_sphalerite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PITCHBLENDE_ORE_CF = configuredKey("pitchblende_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WOLFRAMITE_ORE_CF = configuredKey("wolframite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MONAZITE_ORE_CF = configuredKey("monazite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BASTNASITE_ORE_CF = configuredKey("bastnasite_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> POTASH_ORE_CF = configuredKey("potash_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBY_ORE_CF = configuredKey("ruby_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAPPHIRE_ORE_CF = configuredKey("sapphire_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIGHT_OIL_SPRING_CF = configuredKey("light_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SOUR_OIL_SPRING_CF = configuredKey("sour_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEAVY_OIL_SPRING_CF = configuredKey("heavy_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GAS_CRATER_CF = configuredKey("gas_crater");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HYDROGEN_SULFIDE_NETHER_CF = configuredKey("hydrogen_sulfide_nether_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_LIGHT_OIL_GAS_RESERVOIR_CF = configuredKey("deep_light_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_SOUR_OIL_GAS_RESERVOIR_CF = configuredKey("deep_sour_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_HEAVY_OIL_GAS_RESERVOIR_CF = configuredKey("deep_heavy_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBBER_TREE_CF = configuredKey("rubber_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_BRINE_POOL_CF = configuredKey("nether_brine_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SALT_STALAGMITE_CF = configuredKey("salt_stalagmite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SYLVITE_PILLAR_CF = configuredKey("sylvite_pillar");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHLORINE_VENT_CF = configuredKey("chlorine_vent");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHLORINE_FLOATING_ISLAND_CF = configuredKey("chlorine_floating_island");

    public static final ResourceKey<PlacedFeature> NATURAL_GAS_OVERWORLD_PF = placedKey("natural_gas_pocket_overworld");
    public static final ResourceKey<PlacedFeature> LIGHT_OIL_OVERWORLD_PF = placedKey("light_crude_oil_pocket_overworld");
    public static final ResourceKey<PlacedFeature> SOUR_OIL_OVERWORLD_PF = placedKey("sour_crude_oil_pocket_overworld");
    public static final ResourceKey<PlacedFeature> HEAVY_OIL_OVERWORLD_PF = placedKey("heavy_crude_oil_pocket_overworld");

    public static final ResourceKey<PlacedFeature> NATURAL_GAS_PREFERRED_PF = placedKey("natural_gas_pocket_preferred");
    public static final ResourceKey<PlacedFeature> LIGHT_OIL_PREFERRED_PF = placedKey("light_crude_oil_pocket_preferred");
    public static final ResourceKey<PlacedFeature> SOUR_OIL_PREFERRED_PF = placedKey("sour_crude_oil_pocket_preferred");
    public static final ResourceKey<PlacedFeature> HEAVY_OIL_PREFERRED_PF = placedKey("heavy_crude_oil_pocket_preferred");

    public static final ResourceKey<PlacedFeature> CARBON_MONOXIDE_CAVE_PF = placedKey("carbon_monoxide_cave");
    public static final ResourceKey<PlacedFeature> CARBON_MONOXIDE_MINESHAFT_PF = placedKey("carbon_monoxide_mineshaft");
    public static final ResourceKey<PlacedFeature> ALKALI_SALT_POCKET_PF = placedKey("alkali_salt_pocket");
    public static final ResourceKey<PlacedFeature> LITHIUM_SALT_POCKET_PF = placedKey("lithium_salt_pocket");
    public static final ResourceKey<PlacedFeature> BRINE_LAKE_PF = placedKey("brine_lake");
    public static final ResourceKey<PlacedFeature> TAR_SAND_OVERWORLD_PF = placedKey("tar_sand_overworld");
    public static final ResourceKey<PlacedFeature> SPODUMENE_OVERWORLD_PF = placedKey("spodumene_overworld");
    public static final ResourceKey<PlacedFeature> APATITE_OVERWORLD_PF = placedKey("apatite_overworld");
    public static final ResourceKey<PlacedFeature> GYPSUM_OVERWORLD_PF = placedKey("gypsum_overworld");
    public static final ResourceKey<PlacedFeature> LIMESTONE_OVERWORLD_PF = placedKey("limestone_overworld");
    public static final ResourceKey<PlacedFeature> FLUORITE_OVERWORLD_PF = placedKey("fluorite_overworld");
    public static final ResourceKey<PlacedFeature> BAUXITE_OVERWORLD_PF = placedKey("bauxite_overworld");
    public static final ResourceKey<PlacedFeature> CHROMITE_OVERWORLD_PF = placedKey("chromite_overworld");
    public static final ResourceKey<PlacedFeature> GALENA_SPHALERITE_OVERWORLD_PF = placedKey("galena_sphalerite_overworld");
    public static final ResourceKey<PlacedFeature> PITCHBLENDE_OVERWORLD_PF = placedKey("pitchblende_overworld");
    public static final ResourceKey<PlacedFeature> WOLFRAMITE_OVERWORLD_PF = placedKey("wolframite_overworld");
    public static final ResourceKey<PlacedFeature> MONAZITE_OVERWORLD_PF = placedKey("monazite_overworld");
    public static final ResourceKey<PlacedFeature> BASTNASITE_OVERWORLD_PF = placedKey("bastnasite_overworld");
    public static final ResourceKey<PlacedFeature> POTASH_OVERWORLD_PF = placedKey("potash_overworld");
    public static final ResourceKey<PlacedFeature> RUBY_OVERWORLD_PF = placedKey("ruby_overworld");
    public static final ResourceKey<PlacedFeature> SAPPHIRE_OVERWORLD_PF = placedKey("sapphire_overworld");
    public static final ResourceKey<PlacedFeature> LIGHT_OIL_SPRING_PF = placedKey("light_crude_oil_spring");
    public static final ResourceKey<PlacedFeature> SOUR_OIL_SPRING_PF = placedKey("sour_crude_oil_spring");
    public static final ResourceKey<PlacedFeature> HEAVY_OIL_SPRING_PF = placedKey("heavy_crude_oil_spring");
    public static final ResourceKey<PlacedFeature> GAS_CRATER_PF = placedKey("gas_crater");
    public static final ResourceKey<PlacedFeature> HYDROGEN_SULFIDE_NETHER_PF = placedKey("hydrogen_sulfide_nether_pocket");
    public static final ResourceKey<PlacedFeature> DEEP_LIGHT_OIL_GAS_OVERWORLD_PF = placedKey("deep_light_oil_gas_overworld");
    public static final ResourceKey<PlacedFeature> DEEP_SOUR_OIL_GAS_OVERWORLD_PF = placedKey("deep_sour_oil_gas_overworld");
    public static final ResourceKey<PlacedFeature> DEEP_HEAVY_OIL_GAS_OVERWORLD_PF = placedKey("deep_heavy_oil_gas_overworld");
    public static final ResourceKey<PlacedFeature> DEEP_LIGHT_OIL_GAS_PREFERRED_PF = placedKey("deep_light_oil_gas_preferred");
    public static final ResourceKey<PlacedFeature> DEEP_SOUR_OIL_GAS_PREFERRED_PF = placedKey("deep_sour_oil_gas_preferred");
    public static final ResourceKey<PlacedFeature> DEEP_HEAVY_OIL_GAS_PREFERRED_PF = placedKey("deep_heavy_oil_gas_preferred");
    public static final ResourceKey<PlacedFeature> RUBBER_TREE_JUNGLE_PF = placedKey("rubber_tree_jungle");
    public static final ResourceKey<PlacedFeature> RUBBER_TREE_FOREST_PF = placedKey("rubber_tree_forest");
    public static final ResourceKey<PlacedFeature> NETHER_BRINE_POOL_PF = placedKey("nether_brine_pool");
    public static final ResourceKey<PlacedFeature> SALT_STALAGMITE_PF = placedKey("salt_stalagmite");
    public static final ResourceKey<PlacedFeature> SYLVITE_PILLAR_PF = placedKey("sylvite_pillar");
    public static final ResourceKey<PlacedFeature> CHLORINE_VENT_PF = placedKey("chlorine_vent");
    public static final ResourceKey<PlacedFeature> CHLORINE_FLOATING_ISLAND_PF = placedKey("chlorine_floating_island");

    public static final ResourceKey<BiomeModifier> ADD_HYDROCARBONS_OVERWORLD = biomeModifierKey("add_hydrocarbons_overworld");
    public static final ResourceKey<BiomeModifier> ADD_HYDROCARBONS_PREFERRED = biomeModifierKey("add_hydrocarbons_preferred");
    public static final ResourceKey<BiomeModifier> ADD_CARBON_MONOXIDE_CAVES_AND_MINESHAFTS = biomeModifierKey("add_carbon_monoxide");
    public static final ResourceKey<BiomeModifier> ADD_MINERAL_ORES_OVERWORLD = biomeModifierKey("add_mineral_ores_overworld");
    public static final ResourceKey<BiomeModifier> ADD_SURFACE_HYDROCARBONS_OVERWORLD = biomeModifierKey("add_surface_hydrocarbons_overworld");
    public static final ResourceKey<BiomeModifier> ADD_HYDROGEN_SULFIDE_NETHER = biomeModifierKey("add_hydrogen_sulfide_nether");
    public static final ResourceKey<BiomeModifier> ADD_RUBBER_TREES_JUNGLE = biomeModifierKey("add_rubber_trees_jungle");
    public static final ResourceKey<BiomeModifier> ADD_RUBBER_TREES_FOREST = biomeModifierKey("add_rubber_trees_forest");

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldGenProvider::bootstrapConfiguredFeatures)
            .add(Registries.PLACED_FEATURE, ModWorldGenProvider::bootstrapPlacedFeatures)
            .add(Registries.BIOME, ModWorldGenProvider::bootstrapBiomes)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldGenProvider::bootstrapBiomeModifiers);

    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(ExtractiveIndustries.MODID));
    }

    private static void bootstrapConfiguredFeatures(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        Optional<FluidPocketConfiguration.SatelliteConfig> gasHeliumSatellite = Optional.of(
                new FluidPocketConfiguration.SatelliteConfig(
                        ModBlocks.HELIUM_BLOCK.get().defaultBlockState(),
                        0.20F, 3, 5, 2, 4, 2, 6
                )
        );
        Optional<FluidPocketConfiguration.SatelliteConfig> deepHeliumSatellite = Optional.of(
                new FluidPocketConfiguration.SatelliteConfig(
                        ModBlocks.HELIUM_BLOCK.get().defaultBlockState(),
                        0.15F, 3, 5, 2, 4, 2, 6
                )
        );

        registerPocket(context, NATURAL_GAS_POCKET_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.NATURAL_GAS_BLOCK.get(), Optional.empty(), 15, 22, 10, 15, gasHeliumSatellite);
        registerPocket(context, LIGHT_CRUDE_OIL_POCKET_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get(), 14, 21, 8, 13);
        registerPocket(context, SOUR_CRUDE_OIL_POCKET_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.SOUR_CRUDE_OIL_BLOCK.get(), 14, 21, 9, 14);
        registerPocket(context, HEAVY_CRUDE_OIL_POCKET_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get(), 15, 22, 9, 15);

        registerPocket(context, LIGHT_OIL_SPRING_CF, ModFeatures.OIL_SPRING.get(), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get(), 11, 16, 6, 9);
        registerPocket(context, SOUR_OIL_SPRING_CF, ModFeatures.OIL_SPRING.get(), ModBlocks.SOUR_CRUDE_OIL_BLOCK.get(), 11, 16, 6, 9);
        registerPocket(context, HEAVY_OIL_SPRING_CF, ModFeatures.OIL_SPRING.get(), ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get(), 12, 17, 6, 10);
        registerPocket(context, GAS_CRATER_CF, ModFeatures.GAS_CRATER.get(), ModBlocks.NATURAL_GAS_BLOCK.get(), 13, 19, 7, 11);
        registerPocket(context, HYDROGEN_SULFIDE_NETHER_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.HYDROGEN_SULFIDE_BLOCK.get(), 7, 12, 4, 7);

        Optional<BlockState> naturalGasCap = Optional.of(ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState());
        registerPocket(context, DEEP_LIGHT_OIL_GAS_RESERVOIR_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get(), naturalGasCap, 17, 22, 11, 15, deepHeliumSatellite);
        registerPocket(context, DEEP_SOUR_OIL_GAS_RESERVOIR_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.SOUR_CRUDE_OIL_BLOCK.get(), naturalGasCap, 17, 22, 11, 15, deepHeliumSatellite);
        registerPocket(context, DEEP_HEAVY_OIL_GAS_RESERVOIR_CF, ModFeatures.FLUID_POCKET.get(), ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get(), naturalGasCap, 18, 22, 12, 16, deepHeliumSatellite);

        context.register(
                CARBON_MONOXIDE_CAVE_CF,
                new ConfiguredFeature<>(ModFeatures.CARBON_MONOXIDE_CAVE.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                CARBON_MONOXIDE_MINESHAFT_CF,
                new ConfiguredFeature<>(ModFeatures.CARBON_MONOXIDE_MINESHAFT.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                BRINE_LAKE_CF,
                new ConfiguredFeature<>(ModFeatures.BRINE_LAKE.get(), NoneFeatureConfiguration.INSTANCE)
        );

        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest sandReplaceables = new TagMatchTest(BlockTags.SAND);

        context.register(
                ALKALI_SALT_POCKET_CF,
                new ConfiguredFeature<>(
                        ModFeatures.SALT_PATCH.get(),
                        new SaltPatchConfiguration(ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState(), 3, 5, 2)
                )
        );
        context.register(
                LITHIUM_SALT_POCKET_CF,
                new ConfiguredFeature<>(
                        ModFeatures.SALT_PATCH.get(),
                        new SaltPatchConfiguration(ModBlocks.LITHIUM_SALT_SAND.get().defaultBlockState(), 2, 4, 2)
                )
        );

        BlockState tarSandState = ModBlocks.TAR_SAND.get().defaultBlockState();
        context.register(
                TAR_SAND_ORE_CF,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(sandReplaceables, tarSandState),
                                        OreConfiguration.target(stoneReplaceables, tarSandState)
                                ),
                                16
                        )
                )
        );

        registerStoneDeepslateOre(context, SPODUMENE_ORE_CF, ModBlocks.SPODUMENE_ORE.get(), ModBlocks.DEEPSLATE_SPODUMENE_ORE.get(), 24, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, APATITE_ORE_CF, ModBlocks.APATITE_ORE.get(), ModBlocks.DEEPSLATE_APATITE_ORE.get(), 28, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, GYPSUM_ORE_CF, ModBlocks.GYPSUM.get(), 64, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, LIMESTONE_ORE_CF, ModBlocks.LIMESTONE.get(), 64, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, FLUORITE_ORE_CF, ModBlocks.FLUORITE_ORE.get(), ModBlocks.DEEPSLATE_FLUORITE_ORE.get(), 26, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, BAUXITE_ORE_CF, ModBlocks.BAUXITE_ORE.get(), ModBlocks.DEEPSLATE_BAUXITE_ORE.get(), 28, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, PITCHBLENDE_ORE_CF, ModBlocks.PITCHBLENDE_ORE.get(), ModBlocks.DEEPSLATE_PITCHBLENDE_ORE.get(), 24, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, WOLFRAMITE_ORE_CF, ModBlocks.WOLFRAMITE_ORE.get(), ModBlocks.DEEPSLATE_WOLFRAMITE_ORE.get(), 24, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, MONAZITE_ORE_CF, ModBlocks.MONAZITE_ORE.get(), ModBlocks.DEEPSLATE_MONAZITE_ORE.get(), 5, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, BASTNASITE_ORE_CF, ModBlocks.BASTNASITE_ORE.get(), ModBlocks.DEEPSLATE_BASTNASITE_ORE.get(), 5, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, RUBY_ORE_CF, ModBlocks.RUBY_ORE.get(), ModBlocks.DEEPSLATE_RUBY_ORE.get(), 24, stoneReplaceables, deepslateReplaceables);
        registerStoneDeepslateOre(context, SAPPHIRE_ORE_CF, ModBlocks.SAPPHIRE_ORE.get(), ModBlocks.DEEPSLATE_SAPPHIRE_ORE.get(), 24, stoneReplaceables, deepslateReplaceables);

        context.register(
                GALENA_SPHALERITE_ORE_CF,
                new ConfiguredFeature<>(
                        ModFeatures.PAIRED_ORE_VEIN.get(),
                        new PairedOreVeinConfiguration(
                                ModBlocks.GALENA_ORE.get().defaultBlockState(),
                                ModBlocks.SPHALERITE_ORE.get().defaultBlockState(),
                                Optional.of(ModBlocks.DEEPSLATE_GALENA_ORE.get().defaultBlockState()),
                                Optional.of(ModBlocks.DEEPSLATE_SPHALERITE_ORE.get().defaultBlockState()),
                                24, 36, 5
                        )
                )
        );
        context.register(
                CHROMITE_ORE_CF,
                new ConfiguredFeature<>(
                        ModFeatures.PROXIMITY_ORE_VEIN.get(),
                        new ProximityOreVeinConfiguration(
                                List.of(),
                                Optional.of(BlockTags.IRON_ORES),
                                ModBlocks.CHROMITE_ORE.get().defaultBlockState(),
                                Optional.of(ModBlocks.DEEPSLATE_CHROMITE_ORE.get().defaultBlockState()),
                                18, 30, 6, false, false
                        )
                )
        );
        context.register(
                POTASH_ORE_CF,
                new ConfiguredFeature<>(
                        ModFeatures.PROXIMITY_ORE_VEIN.get(),
                        new ProximityOreVeinConfiguration(
                                List.of(ModBlocks.APATITE_ORE.get(), ModBlocks.DEEPSLATE_APATITE_ORE.get()),
                                Optional.empty(),
                                com.garube.extractiveindustries.materials.MaterialRegistry
                                        .getMaterial("potassium_carbonate")
                                        .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                                        .asBlock()
                                        .defaultBlockState(),
                                20, 34, 7, true, false
                        )
                )
        );

        context.register(
                RUBBER_TREE_CF,
                new ConfiguredFeature<>(
                        Feature.TREE,
                        new TreeConfiguration.TreeConfigurationBuilder(
                                BlockStateProvider.simple(ModBlocks.RUBBER_LOG.get()),
                                new StraightTrunkPlacer(5, 3, 1),
                                BlockStateProvider.simple(ModBlocks.RUBBER_LEAVES.get()),
                                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                                new TwoLayersFeatureSize(1, 0, 1)
                        ).ignoreVines().build()
                )
        );

        context.register(
                NETHER_BRINE_POOL_CF,
                new ConfiguredFeature<>(ModFeatures.NETHER_BRINE_POOL.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                SALT_STALAGMITE_CF,
                new ConfiguredFeature<>(ModFeatures.SALT_STALAGMITE.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                SYLVITE_PILLAR_CF,
                new ConfiguredFeature<>(ModFeatures.SYLVITE_PILLAR.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                CHLORINE_VENT_CF,
                new ConfiguredFeature<>(ModFeatures.CHLORINE_VENT.get(), NoneFeatureConfiguration.INSTANCE)
        );
        context.register(
                CHLORINE_FLOATING_ISLAND_CF,
                new ConfiguredFeature<>(ModFeatures.CHLORINE_FLOATING_ISLAND.get(), NoneFeatureConfiguration.INSTANCE)
        );

        for (var ore : com.garube.extractiveindustries.materials.MaterialRegistry.getOreWorldGenEntries()) {
            List<OreConfiguration.TargetBlockState> targets = new java.util.ArrayList<>();
            if (ore.stoneOre() != null) {
                targets.add(OreConfiguration.target(stoneReplaceables, ore.stoneOre().get().defaultBlockState()));
            }
            if (ore.deepslateOre() != null) {
                targets.add(OreConfiguration.target(deepslateReplaceables, ore.deepslateOre().get().defaultBlockState()));
            }
            if (!targets.isEmpty()) {
                context.register(
                        configuredKey(ore.materialName() + "_material_ore"),
                        new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(targets, ore.veinSize()))
                );
            }
        }
    }

    private static void registerPocket(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            Feature<FluidPocketConfiguration> feature,
            Block fluidBlock,
            int minXZ,
            int maxXZ,
            int minY,
            int maxY
    ) {
        registerPocket(context, key, feature, fluidBlock, Optional.empty(), minXZ, maxXZ, minY, maxY, Optional.empty());
    }

    private static void registerPocket(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            Feature<FluidPocketConfiguration> feature,
            Block fluidBlock,
            Optional<BlockState> gasCapBlock,
            int minXZ,
            int maxXZ,
            int minY,
            int maxY,
            Optional<FluidPocketConfiguration.SatelliteConfig> satellite
    ) {
        context.register(
                key,
                new ConfiguredFeature<>(
                        feature,
                        new FluidPocketConfiguration(
                                fluidBlock.defaultBlockState(),
                                gasCapBlock,
                                minXZ,
                                maxXZ,
                                minY,
                                maxY,
                                satellite
                        )
                )
        );
    }

    private static void bootstrapPlacedFeatures(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // Overworld baseline spawns (everywhere)
        registerPocketPlacement(context, configured, NATURAL_GAS_OVERWORLD_PF, NATURAL_GAS_POCKET_CF, 30, -20, 44);
        registerPocketPlacement(context, configured, LIGHT_OIL_OVERWORLD_PF, LIGHT_CRUDE_OIL_POCKET_CF, 36, -34, 16);
        registerPocketPlacement(context, configured, SOUR_OIL_OVERWORLD_PF, SOUR_CRUDE_OIL_POCKET_CF, 38, -44, 4);
        registerPocketPlacement(context, configured, HEAVY_OIL_OVERWORLD_PF, HEAVY_CRUDE_OIL_POCKET_CF, 38, -50, -8);

        // Preferred Desert & Tundra bonus spawns
        registerPocketPlacement(context, configured, NATURAL_GAS_PREFERRED_PF, NATURAL_GAS_POCKET_CF, 10, -20, 48);
        registerPocketPlacement(context, configured, LIGHT_OIL_PREFERRED_PF, LIGHT_CRUDE_OIL_POCKET_CF, 12, -34, 20);
        registerPocketPlacement(context, configured, SOUR_OIL_PREFERRED_PF, SOUR_CRUDE_OIL_POCKET_CF, 12, -44, 8);
        registerPocketPlacement(context, configured, HEAVY_OIL_PREFERRED_PF, HEAVY_CRUDE_OIL_POCKET_CF, 12, -50, -4);

        // Carbon monoxide in caves and mineshafts
        context.register(
                CARBON_MONOXIDE_CAVE_PF,
                new PlacedFeature(
                        configured.getOrThrow(CARBON_MONOXIDE_CAVE_CF),
                        List.of(
                                CountPlacement.of(3),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(-52), VerticalAnchor.absolute(48)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                CARBON_MONOXIDE_MINESHAFT_PF,
                new PlacedFeature(
                        configured.getOrThrow(CARBON_MONOXIDE_MINESHAFT_CF),
                        List.of(
                                CountPlacement.of(1),
                                BiomeFilter.biome()
                        )
                )
        );

        // Salt Flat surface salt-sand patches & large shallow brine lakes
        registerSurfacePlacement(context, configured, ALKALI_SALT_POCKET_PF, ALKALI_SALT_POCKET_CF, 2);
        registerSurfacePlacement(context, configured, LITHIUM_SALT_POCKET_PF, LITHIUM_SALT_POCKET_CF, 7);
        registerSurfacePlacement(context, configured, BRINE_LAKE_PF, BRINE_LAKE_CF, 4);
        registerSurfacePlacement(context, configured, LIGHT_OIL_SPRING_PF, LIGHT_OIL_SPRING_CF, 750);
        registerSurfacePlacement(context, configured, SOUR_OIL_SPRING_PF, SOUR_OIL_SPRING_CF, 900);
        registerSurfacePlacement(context, configured, HEAVY_OIL_SPRING_PF, HEAVY_OIL_SPRING_CF, 900);
        // Deep enormous cave-sized crude oil reservoirs capped with natural gas
        registerPocketPlacement(context, configured, DEEP_LIGHT_OIL_GAS_OVERWORLD_PF, DEEP_LIGHT_OIL_GAS_RESERVOIR_CF, 40, -40, -12);
        registerPocketPlacement(context, configured, DEEP_SOUR_OIL_GAS_OVERWORLD_PF, DEEP_SOUR_OIL_GAS_RESERVOIR_CF, 40, -42, -14);
        registerPocketPlacement(context, configured, DEEP_HEAVY_OIL_GAS_OVERWORLD_PF, DEEP_HEAVY_OIL_GAS_RESERVOIR_CF, 40, -44, -16);

        registerPocketPlacement(context, configured, DEEP_LIGHT_OIL_GAS_PREFERRED_PF, DEEP_LIGHT_OIL_GAS_RESERVOIR_CF, 14, -40, -12);
        registerPocketPlacement(context, configured, DEEP_SOUR_OIL_GAS_PREFERRED_PF, DEEP_SOUR_OIL_GAS_RESERVOIR_CF, 14, -42, -14);
        registerPocketPlacement(context, configured, DEEP_HEAVY_OIL_GAS_PREFERRED_PF, DEEP_HEAVY_OIL_GAS_RESERVOIR_CF, 14, -44, -16);

        // Nether hydrogen sulfide pockets
        registerPocketPlacement(context, configured, HYDROGEN_SULFIDE_NETHER_PF, HYDROGEN_SULFIDE_NETHER_CF, 12, 16, 108);

        // Gas craters are much rarer than enormous gas pockets and do not accompany every pocket
        registerSurfacePlacement(context, configured, GAS_CRATER_PF, GAS_CRATER_CF, 600);

        // Overworld mineral & tar sand deposits
        context.register(
                TAR_SAND_OVERWORLD_PF,
                new PlacedFeature(
                        configured.getOrThrow(TAR_SAND_ORE_CF),
                        List.of(
                                RarityFilter.onAverageOnceEvery(4),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(32), VerticalAnchor.absolute(76)),
                                BiomeFilter.biome()
                        )
                )
        );
        // Fairly rare large veins
        registerOreRarityPlacement(context, configured, SPODUMENE_OVERWORLD_PF, SPODUMENE_ORE_CF, 8, -48, 32, true);
        registerOreRarityPlacement(context, configured, PITCHBLENDE_OVERWORLD_PF, PITCHBLENDE_ORE_CF, 10, -64, 16, true);
        registerOreRarityPlacement(context, configured, WOLFRAMITE_OVERWORLD_PF, WOLFRAMITE_ORE_CF, 8, -64, 24, true);
        registerOreRarityPlacement(context, configured, RUBY_OVERWORLD_PF, RUBY_ORE_CF, 6, -64, 16, true);
        registerOreRarityPlacement(context, configured, SAPPHIRE_OVERWORLD_PF, SAPPHIRE_ORE_CF, 6, -64, 16, true);
        // Exceedingly rare small veins
        registerOreRarityPlacement(context, configured, MONAZITE_OVERWORLD_PF, MONAZITE_ORE_CF, 36, -64, 16, false);
        registerOreRarityPlacement(context, configured, BASTNASITE_OVERWORLD_PF, BASTNASITE_ORE_CF, 36, -64, 16, false);
        // Very common marble/granite-like deposits
        registerOreCountPlacement(context, configured, LIMESTONE_OVERWORLD_PF, LIMESTONE_ORE_CF, 3, -16, 96);
        registerOreCountPlacement(context, configured, GYPSUM_OVERWORLD_PF, GYPSUM_ORE_CF, 3, -16, 96);
        // Somewhat common large veins
        registerOreCountPlacement(context, configured, APATITE_OVERWORLD_PF, APATITE_ORE_CF, 3, -16, 56);
        registerOreCountPlacement(context, configured, FLUORITE_OVERWORLD_PF, FLUORITE_ORE_CF, 3, -48, 48);
        registerOreCountPlacement(context, configured, BAUXITE_OVERWORLD_PF, BAUXITE_ORE_CF, 3, -16, 72);
        // Paired & proximity-constrained ores
        registerOreCountPlacement(context, configured, GALENA_SPHALERITE_OVERWORLD_PF, GALENA_SPHALERITE_ORE_CF, 2, -32, 48);
        registerOreCountPlacement(context, configured, CHROMITE_OVERWORLD_PF, CHROMITE_ORE_CF, 10, -48, 64);
        registerOreCountPlacement(context, configured, POTASH_OVERWORLD_PF, POTASH_ORE_CF, 10, -16, 56);

        context.register(
                RUBBER_TREE_JUNGLE_PF,
                new PlacedFeature(
                        configured.getOrThrow(RUBBER_TREE_CF),
                        VegetationPlacements.treePlacement(
                                PlacementUtils.countExtra(1, 0.5F, 1),
                                ModBlocks.RUBBER_SAPLING.get()
                        )
                )
        );
        context.register(
                RUBBER_TREE_FOREST_PF,
                new PlacedFeature(
                        configured.getOrThrow(RUBBER_TREE_CF),
                        VegetationPlacements.treePlacement(
                                RarityFilter.onAverageOnceEvery(16),
                                ModBlocks.RUBBER_SAPLING.get()
                        )
                )
        );

        context.register(
                NETHER_BRINE_POOL_PF,
                new PlacedFeature(
                        configured.getOrThrow(NETHER_BRINE_POOL_CF),
                        List.of(
                                RarityFilter.onAverageOnceEvery(2),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(33), VerticalAnchor.absolute(42)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                SALT_STALAGMITE_PF,
                new PlacedFeature(
                        configured.getOrThrow(SALT_STALAGMITE_CF),
                        List.of(
                                CountPlacement.of(3),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(33), VerticalAnchor.absolute(42)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                SYLVITE_PILLAR_PF,
                new PlacedFeature(
                        configured.getOrThrow(SYLVITE_PILLAR_CF),
                        List.of(
                                CountPlacement.of(2),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(33), VerticalAnchor.absolute(42)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                CHLORINE_VENT_PF,
                new PlacedFeature(
                        configured.getOrThrow(CHLORINE_VENT_CF),
                        List.of(
                                RarityFilter.onAverageOnceEvery(12),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(33), VerticalAnchor.absolute(42)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                CHLORINE_FLOATING_ISLAND_PF,
                new PlacedFeature(
                        configured.getOrThrow(CHLORINE_FLOATING_ISLAND_CF),
                        List.of(
                                RarityFilter.onAverageOnceEvery(6),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(48), VerticalAnchor.absolute(66)),
                                BiomeFilter.biome()
                        )
                )
        );

        for (var ore : com.garube.extractiveindustries.materials.MaterialRegistry.getOreWorldGenEntries()) {
            if (ore.stoneOre() == null && ore.deepslateOre() == null) {
                continue;
            }
            registerOreCountPlacement(
                    context,
                    configured,
                    placedKey(ore.materialName() + "_material_ore"),
                    configuredKey(ore.materialName() + "_material_ore"),
                    ore.veinsPerChunk(),
                    ore.minYLevel(),
                    ore.maxYLevel()
            );
        }
    }

    private static void bootstrapBiomes(BootstrapContext<Biome> context) {
        context.register(
                ModBiomes.SALT_FLAT,
                ModBiomes.saltFlat(
                        context.lookup(Registries.PLACED_FEATURE),
                        context.lookup(Registries.CONFIGURED_CARVER)
                )
        );
        context.register(
                ModBiomes.NETHER_SALT_FLAT,
                ModBiomes.netherSaltFlat(
                        context.lookup(Registries.PLACED_FEATURE),
                        context.lookup(Registries.CONFIGURED_CARVER)
                )
        );
        context.register(
                ModBiomes.OIL_SANDS,
                ModBiomes.oilSands(
                        context.lookup(Registries.PLACED_FEATURE),
                        context.lookup(Registries.CONFIGURED_CARVER)
                )
        );
    }

    private static void registerStoneDeepslateOre(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            Block oreBlock,
            int veinSize,
            RuleTest stoneReplaceables,
            RuleTest deepslateReplaceables
    ) {
        registerStoneDeepslateOre(context, key, oreBlock, oreBlock, veinSize, stoneReplaceables, deepslateReplaceables);
    }

    private static void registerStoneDeepslateOre(
            BootstrapContext<ConfiguredFeature<?, ?>> context,
            ResourceKey<ConfiguredFeature<?, ?>> key,
            Block stoneOre,
            Block deepslateOre,
            int veinSize,
            RuleTest stoneReplaceables,
            RuleTest deepslateReplaceables
    ) {
        context.register(
                key,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(stoneReplaceables, stoneOre.defaultBlockState()),
                                        OreConfiguration.target(deepslateReplaceables, deepslateOre.defaultBlockState())
                                ),
                                veinSize
                        )
                )
        );
    }

    private static void registerOreCountPlacement(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> placedKey,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            int countPerChunk,
            int minY,
            int maxY
    ) {
        context.register(
                placedKey,
                new PlacedFeature(
                        configured.getOrThrow(configuredKey),
                        List.of(
                                CountPlacement.of(countPerChunk),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)),
                                BiomeFilter.biome()
                        )
                )
        );
    }

    private static void registerOreRarityPlacement(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> placedKey,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            int averageOnceEveryChunks,
            int minY,
            int maxY,
            boolean triangle
    ) {
        PlacementModifier height = triangle
                ? HeightRangePlacement.triangle(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY))
                : HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY));
        context.register(
                placedKey,
                new PlacedFeature(
                        configured.getOrThrow(configuredKey),
                        List.of(
                                RarityFilter.onAverageOnceEvery(averageOnceEveryChunks),
                                InSquarePlacement.spread(),
                                height,
                                BiomeFilter.biome()
                        )
                )
        );
    }

    private static void registerPocketPlacement(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> placedKey,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            int averageOnceEveryChunks,
            int minY,
            int maxY
    ) {
        List<PlacementModifier> modifiers = List.of(
                RarityFilter.onAverageOnceEvery(averageOnceEveryChunks),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)),
                BiomeFilter.biome()
        );
        context.register(placedKey, new PlacedFeature(configured.getOrThrow(configuredKey), modifiers));
    }

    private static void registerSurfacePlacement(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> placedKey,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            int averageOnceEveryChunks
    ) {
        List<PlacementModifier> modifiers = List.of(
                RarityFilter.onAverageOnceEvery(averageOnceEveryChunks),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                BiomeFilter.biome()
        );
        context.register(placedKey, new PlacedFeature(configured.getOrThrow(configuredKey), modifiers));
    }

    private static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);

        context.register(
                ADD_HYDROCARBONS_OVERWORLD,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(NATURAL_GAS_OVERWORLD_PF),
                                placed.getOrThrow(LIGHT_OIL_OVERWORLD_PF),
                                placed.getOrThrow(SOUR_OIL_OVERWORLD_PF),
                                placed.getOrThrow(HEAVY_OIL_OVERWORLD_PF),
                                placed.getOrThrow(DEEP_LIGHT_OIL_GAS_OVERWORLD_PF),
                                placed.getOrThrow(DEEP_SOUR_OIL_GAS_OVERWORLD_PF),
                                placed.getOrThrow(DEEP_HEAVY_OIL_GAS_OVERWORLD_PF)
                        ),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_HYDROCARBONS_PREFERRED,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                        HolderSet.direct(
                                placed.getOrThrow(NATURAL_GAS_PREFERRED_PF),
                                placed.getOrThrow(LIGHT_OIL_PREFERRED_PF),
                                placed.getOrThrow(SOUR_OIL_PREFERRED_PF),
                                placed.getOrThrow(HEAVY_OIL_PREFERRED_PF),
                                placed.getOrThrow(DEEP_LIGHT_OIL_GAS_PREFERRED_PF),
                                placed.getOrThrow(DEEP_SOUR_OIL_GAS_PREFERRED_PF),
                                placed.getOrThrow(DEEP_HEAVY_OIL_GAS_PREFERRED_PF)
                        ),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_CARBON_MONOXIDE_CAVES_AND_MINESHAFTS,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(CARBON_MONOXIDE_CAVE_PF),
                                placed.getOrThrow(CARBON_MONOXIDE_MINESHAFT_PF)
                        ),
                        GenerationStep.Decoration.UNDERGROUND_DECORATION
                )
        );

        context.register(
                ADD_MINERAL_ORES_OVERWORLD,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(LIMESTONE_OVERWORLD_PF),
                                placed.getOrThrow(GYPSUM_OVERWORLD_PF),
                                placed.getOrThrow(APATITE_OVERWORLD_PF),
                                placed.getOrThrow(FLUORITE_OVERWORLD_PF),
                                placed.getOrThrow(BAUXITE_OVERWORLD_PF),
                                placed.getOrThrow(SPODUMENE_OVERWORLD_PF),
                                placed.getOrThrow(PITCHBLENDE_OVERWORLD_PF),
                                placed.getOrThrow(WOLFRAMITE_OVERWORLD_PF),
                                placed.getOrThrow(RUBY_OVERWORLD_PF),
                                placed.getOrThrow(SAPPHIRE_OVERWORLD_PF),
                                placed.getOrThrow(MONAZITE_OVERWORLD_PF),
                                placed.getOrThrow(BASTNASITE_OVERWORLD_PF),
                                placed.getOrThrow(GALENA_SPHALERITE_OVERWORLD_PF),
                                placed.getOrThrow(CHROMITE_OVERWORLD_PF),
                                placed.getOrThrow(POTASH_OVERWORLD_PF)
                        ),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_SURFACE_HYDROCARBONS_OVERWORLD,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(LIGHT_OIL_SPRING_PF),
                                placed.getOrThrow(SOUR_OIL_SPRING_PF),
                                placed.getOrThrow(HEAVY_OIL_SPRING_PF),
                                placed.getOrThrow(GAS_CRATER_PF)
                        ),
                        GenerationStep.Decoration.LAKES
                )
        );

        context.register(
                ADD_HYDROGEN_SULFIDE_NETHER,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_NETHER),
                        HolderSet.direct(placed.getOrThrow(HYDROGEN_SULFIDE_NETHER_PF)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_RUBBER_TREES_JUNGLE,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                        HolderSet.direct(placed.getOrThrow(RUBBER_TREE_JUNGLE_PF)),
                        GenerationStep.Decoration.VEGETAL_DECORATION
                )
        );

        context.register(
                ADD_RUBBER_TREES_FOREST,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_FOREST),
                        HolderSet.direct(placed.getOrThrow(RUBBER_TREE_FOREST_PF)),
                        GenerationStep.Decoration.VEGETAL_DECORATION
                )
        );

        for (var ore : com.garube.extractiveindustries.materials.MaterialRegistry.getOreWorldGenEntries()) {
            if (ore.stoneOre() == null && ore.deepslateOre() == null) {
                continue;
            }
            context.register(
                    biomeModifierKey("add_" + ore.materialName() + "_material_ore"),
                    new BiomeModifiers.AddFeaturesBiomeModifier(
                            biomes.getOrThrow(ore.biomeTag()),
                            HolderSet.direct(placed.getOrThrow(placedKey(ore.materialName() + "_material_ore"))),
                            GenerationStep.Decoration.UNDERGROUND_ORES
                    )
            );
        }
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ExtractiveIndustries.id(name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ExtractiveIndustries.id(name));
    }

    private static ResourceKey<BiomeModifier> biomeModifierKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ExtractiveIndustries.id(name));
    }
}
