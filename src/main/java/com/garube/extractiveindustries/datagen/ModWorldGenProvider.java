package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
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
    public static final ResourceKey<ConfiguredFeature<?, ?>> BRINE_LAKE_CF = configuredKey("brine_lake");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAR_SAND_ORE_CF = configuredKey("tar_sand_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPODUMENE_ORE_CF = configuredKey("spodumene_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PHOSPHORATE_ORE_CF = configuredKey("phosphorate_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GYPSUM_ORE_CF = configuredKey("gypsum_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LIGHT_OIL_SPRING_CF = configuredKey("light_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SOUR_OIL_SPRING_CF = configuredKey("sour_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HEAVY_OIL_SPRING_CF = configuredKey("heavy_crude_oil_spring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GAS_CRATER_CF = configuredKey("gas_crater");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HYDROGEN_SULFIDE_NETHER_CF = configuredKey("hydrogen_sulfide_nether_pocket");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_LIGHT_OIL_GAS_RESERVOIR_CF = configuredKey("deep_light_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_SOUR_OIL_GAS_RESERVOIR_CF = configuredKey("deep_sour_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEEP_HEAVY_OIL_GAS_RESERVOIR_CF = configuredKey("deep_heavy_oil_gas_reservoir");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RUBBER_TREE_CF = configuredKey("rubber_tree");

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
    public static final ResourceKey<PlacedFeature> BRINE_LAKE_PF = placedKey("brine_lake");
    public static final ResourceKey<PlacedFeature> TAR_SAND_OVERWORLD_PF = placedKey("tar_sand_overworld");
    public static final ResourceKey<PlacedFeature> SPODUMENE_OVERWORLD_PF = placedKey("spodumene_overworld");
    public static final ResourceKey<PlacedFeature> PHOSPHORATE_OVERWORLD_PF = placedKey("phosphorate_overworld");
    public static final ResourceKey<PlacedFeature> GYPSUM_OVERWORLD_PF = placedKey("gypsum_overworld");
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
        RuleTest saltReplaceables = new BlockMatchTest(ModBlocks.SALT.get());
        RuleTest sandReplaceables = new TagMatchTest(BlockTags.SAND);

        BlockState alkaliSaltState = ModBlocks.ALKALI_SALT.get().defaultBlockState();
        context.register(
                ALKALI_SALT_POCKET_CF,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(saltReplaceables, alkaliSaltState),
                                        OreConfiguration.target(stoneReplaceables, alkaliSaltState)
                                ),
                                18
                        )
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

        BlockState spodumeneState = ModBlocks.SPODUMENE.get().defaultBlockState();
        context.register(
                SPODUMENE_ORE_CF,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(
                                List.of(
                                        OreConfiguration.target(stoneReplaceables, spodumeneState),
                                        OreConfiguration.target(deepslateReplaceables, spodumeneState)
                                ),
                                9
                        )
                )
        );

        context.register(
                PHOSPHORATE_ORE_CF,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(stoneReplaceables, ModBlocks.PHOSPHORATE.get().defaultBlockState(), 12)
                )
        );

        context.register(
                GYPSUM_ORE_CF,
                new ConfiguredFeature<>(
                        Feature.ORE,
                        new OreConfiguration(stoneReplaceables, ModBlocks.GYPSUM.get().defaultBlockState(), 14)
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

        // Salt Flat surface pockets & brine lakes
        context.register(
                ALKALI_SALT_POCKET_PF,
                new PlacedFeature(
                        configured.getOrThrow(ALKALI_SALT_POCKET_CF),
                        List.of(
                                CountPlacement.of(8),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(52), VerticalAnchor.absolute(96)),
                                BiomeFilter.biome()
                        )
                )
        );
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
        context.register(
                SPODUMENE_OVERWORLD_PF,
                new PlacedFeature(
                        configured.getOrThrow(SPODUMENE_ORE_CF),
                        List.of(
                                CountPlacement.of(4),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.triangle(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(32)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                PHOSPHORATE_OVERWORLD_PF,
                new PlacedFeature(
                        configured.getOrThrow(PHOSPHORATE_ORE_CF),
                        List.of(
                                CountPlacement.of(4),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(64)),
                                BiomeFilter.biome()
                        )
                )
        );
        context.register(
                GYPSUM_OVERWORLD_PF,
                new PlacedFeature(
                        configured.getOrThrow(GYPSUM_ORE_CF),
                        List.of(
                                CountPlacement.of(5),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.uniform(VerticalAnchor.absolute(8), VerticalAnchor.absolute(72)),
                                BiomeFilter.biome()
                        )
                )
        );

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
    }

    private static void bootstrapBiomes(BootstrapContext<Biome> context) {
        context.register(
                ModBiomes.SALT_FLAT,
                ModBiomes.saltFlat(
                        context.lookup(Registries.PLACED_FEATURE),
                        context.lookup(Registries.CONFIGURED_CARVER)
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
                                placed.getOrThrow(TAR_SAND_OVERWORLD_PF),
                                placed.getOrThrow(SPODUMENE_OVERWORLD_PF),
                                placed.getOrThrow(PHOSPHORATE_OVERWORLD_PF),
                                placed.getOrThrow(GYPSUM_OVERWORLD_PF)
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
