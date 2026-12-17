package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration;
import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration.HostMode;
import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration.OreEntry;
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
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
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
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.heightproviders.WeightedListHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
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
    public static final ResourceKey<ConfiguredFeature<?, ?>> POLYMETALLIC_SULFIDE_VEIN_CF = configuredKey("polymetallic_sulfide_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EPITHERMAL_SULFIDE_VEIN_CF = configuredKey("epithermal_sulfide_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ULTRAMAFIC_PGM_VEIN_CF = configuredKey("ultramafic_pgm_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> REE_CARBONATITE_VEIN_CF = configuredKey("ree_carbonatite_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PEGMATITE_VEIN_CF = configuredKey("pegmatite_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> IRON_TITANIUM_ZIRCONIUM_BED_CF = configuredKey("iron_titanium_zirconium_bed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> URANIUM_RADIOACTIVE_VEIN_CF = configuredKey("uranium_radioactive_vein");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EVAPORITE_SALT_BED_CF = configuredKey("evaporite_salt_bed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TROPICAL_LATERITE_BED_CF = configuredKey("tropical_laterite_bed");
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
    public static final ResourceKey<PlacedFeature> POLYMETALLIC_SULFIDE_VEIN_PF = placedKey("polymetallic_sulfide_vein");
    public static final ResourceKey<PlacedFeature> POLYMETALLIC_SULFIDE_BOOST_PF = placedKey("polymetallic_sulfide_boost");
    public static final ResourceKey<PlacedFeature> EPITHERMAL_SULFIDE_VEIN_PF = placedKey("epithermal_sulfide_vein");
    public static final ResourceKey<PlacedFeature> ULTRAMAFIC_PGM_VEIN_PF = placedKey("ultramafic_pgm_vein");
    public static final ResourceKey<PlacedFeature> REE_CARBONATITE_VEIN_PF = placedKey("ree_carbonatite_vein");
    public static final ResourceKey<PlacedFeature> PEGMATITE_VEIN_PF = placedKey("pegmatite_vein");
    public static final ResourceKey<PlacedFeature> IRON_TITANIUM_ZIRCONIUM_BED_PF = placedKey("iron_titanium_zirconium_bed");
    public static final ResourceKey<PlacedFeature> URANIUM_RADIOACTIVE_VEIN_PF = placedKey("uranium_radioactive_vein");
    public static final ResourceKey<PlacedFeature> EVAPORITE_SALT_BED_PF = placedKey("evaporite_salt_bed");
    public static final ResourceKey<PlacedFeature> TROPICAL_LATERITE_BED_PF = placedKey("tropical_laterite_bed");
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
    public static final ResourceKey<BiomeModifier> REMOVE_VANILLA_OVERWORLD_ORES = biomeModifierKey("remove_vanilla_overworld_ores");
    public static final ResourceKey<BiomeModifier> ADD_MINERAL_ORES_OVERWORLD = biomeModifierKey("add_mineral_ores_overworld");
    public static final ResourceKey<BiomeModifier> ADD_POLYMETALLIC_BOOST_ORES = biomeModifierKey("add_polymetallic_boost_ores");
    public static final ResourceKey<BiomeModifier> ADD_REE_CARBONATITE_ORES = biomeModifierKey("add_ree_carbonatite_ores");
    public static final ResourceKey<BiomeModifier> ADD_PEGMATITE_ORES = biomeModifierKey("add_pegmatite_ores");
    public static final ResourceKey<BiomeModifier> ADD_EVAPORITE_BEDS = biomeModifierKey("add_evaporite_beds");
    public static final ResourceKey<BiomeModifier> ADD_TROPICAL_LATERITE_ORES = biomeModifierKey("add_tropical_laterite_ores");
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

        // Deposit 1: Polymetallic Sulfide Vein (Hydrothermal Copper-Lead-Zinc)
        context.register(
                POLYMETALLIC_SULFIDE_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                14, 22, 4, 4, HostMode.STONE_OR_DEEPSLATE,
                                55,
                                List.of(
                                        ore(ModMineralOres.CHALCOPYRITE, 4),
                                        ore(ModMineralOres.GALENA, 3),
                                        ore(ModMineralOres.SPHALERITE, 3)
                                ),
                                30,
                                List.of(
                                        ore(ModMineralOres.ARGENTITE, 3),
                                        ore(ModMineralOres.ACANTHITE, 1),
                                        vanillaOre(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, 3),
                                        singleBlockOre(Blocks.NETHER_QUARTZ_ORE, 2),
                                        ore(ModMineralOres.ARSENOPYRITE, 2),
                                        ore(ModMineralOres.STIBNITE, 2),
                                        ore(ModMineralOres.BISMUTHINITE, 2),
                                        ore(ModMineralOres.COBALTITE, 2),
                                        ore(ModMineralOres.ERYTHRITE, 1)
                                ),
                                9,
                                List.of(
                                        ore(ModMineralOres.GREENOCKITE, 2),
                                        ore(ModMineralOres.GERMANITE, 2),
                                        ore(ModMineralOres.INDITE, 2),
                                        ore(ModMineralOres.MOLYBDENITE, 2),
                                        ore(ModMineralOres.RHENIITE, 1),
                                        ore(ModMineralOres.CLAUSTHALITE, 2),
                                        ore(ModMineralOres.CALAVERITE, 2)
                                ),
                                6,
                                bridgeGangueOres(2, 2, 1, 1, 1)
                        )
                )
        );

        // Deposit 1 Epithermal Sub-Vein (Shallow Cinnabar-Lorandite-Stibnite)
        context.register(
                EPITHERMAL_SULFIDE_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                6, 10, 3, 2, HostMode.STONE_OR_DEEPSLATE,
                                60,
                                List.of(
                                        ore(ModMineralOres.CINNABAR, 3),
                                        ore(ModMineralOres.STIBNITE, 2)
                                ),
                                30,
                                List.of(
                                        ore(ModMineralOres.LORANDITE, 2),
                                        ore(ModMineralOres.STIBNITE, 1)
                                ),
                                10,
                                List.of(
                                        ore(ModMineralOres.ARGENTITE, 1),
                                        ore(ModMineralOres.FLUORITE, 1)
                                ),
                                0,
                                List.of()
                        )
                )
        );

        // Deposit 2: Ultramafic & Platinum-Group (PGM) Vein
        context.register(
                ULTRAMAFIC_PGM_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                9, 14, 3, 3, HostMode.STONE_OR_DEEPSLATE,
                                60,
                                List.of(
                                        ore(ModMineralOres.CHROMITE, 1),
                                        ore(ModMineralOres.PENTLANDITE, 1)
                                ),
                                25,
                                List.of(
                                        ore(ModMineralOres.PLATINUM, 1),
                                        ore(ModMineralOres.SPERRYLITE, 1)
                                ),
                                15,
                                List.of(
                                        ore(ModMineralOres.OSMIRIDIUM, 1),
                                        ore(ModMineralOres.BRAGGITE, 1),
                                        ore(ModMineralOres.BOWIEITE, 1),
                                        ore(ModMineralOres.LAURITE, 1)
                                ),
                                0,
                                List.of()
                        )
                )
        );

        // Deposit 3: Rare Earth Element (REE), Carbonatite & Phosphate Vein
        context.register(
                REE_CARBONATITE_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                12, 18, 4, 3, HostMode.STONE_OR_DEEPSLATE,
                                55,
                                List.of(
                                        ore(ModMineralOres.BASTNASITE, 2),
                                        ore(ModMineralOres.MONAZITE, 2),
                                        ore(ModMineralOres.APATITE, 3)
                                ),
                                25,
                                List.of(
                                        ore(ModMineralOres.XENOTIME, 2),
                                        ore(ModMineralOres.FLUORITE, 2),
                                        ore(ModMineralOres.BARITE, 2)
                                ),
                                14,
                                List.of(
                                        ore(ModMineralOres.LOPARITE, 2),
                                        ore(ModMineralOres.SAMARSKITE, 2),
                                        ore(ModMineralOres.GADOLINITE, 2)
                                ),
                                6,
                                bridgeGangueOres(2, 2, 1, 1, 1)
                        )
                )
        );

        // Deposit 4: Pegmatite Vein (Tin-Tungsten-Niobium-Tantalum-Lithium)
        context.register(
                PEGMATITE_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                10, 16, 3, 3, HostMode.STONE_OR_DEEPSLATE,
                                55,
                                List.of(
                                        ore(ModMineralOres.CASSITERITE, 3),
                                        ore(ModMineralOres.WOLFRAMITE, 2),
                                        ore(ModMineralOres.SPODUMENE, 3)
                                ),
                                30,
                                List.of(
                                        ore(ModMineralOres.COLUMBITE, 2),
                                        ore(ModMineralOres.TANTALITE, 2),
                                        ore(ModMineralOres.BERYL, 2),
                                        ore(ModMineralOres.BERTRANDITE, 2),
                                        ore(ModMineralOres.CRYOLITE, 1)
                                ),
                                15,
                                List.of(
                                        ore(ModMineralOres.POLLUCITE, 2),
                                        ore(ModMineralOres.LEPIDOLITE, 2),
                                        ore(ModMineralOres.PETALITE, 2),
                                        ore(ModMineralOres.RUBY, 1),
                                        ore(ModMineralOres.SAPPHIRE, 1)
                                ),
                                0,
                                List.of()
                        )
                )
        );

        // Deposit 5: Iron-Titanium-Zirconium & Manganese Oxide Beds
        context.register(
                IRON_TITANIUM_ZIRCONIUM_BED_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                14, 22, 4, 3, HostMode.STONE_OR_DEEPSLATE,
                                60,
                                List.of(
                                        vanillaOre(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, 4),
                                        ore(ModMineralOres.SIDERITE, 3),
                                        ore(ModMineralOres.ILMENITE, 3)
                                ),
                                25,
                                List.of(
                                        ore(ModMineralOres.RUTILE, 2),
                                        ore(ModMineralOres.PYROLUSITE, 3)
                                ),
                                15,
                                List.of(
                                        ore(ModMineralOres.ZIRCON, 2),
                                        ore(ModMineralOres.BADDELEYITE, 1)
                                ),
                                0,
                                List.of()
                        )
                )
        );

        // Deposit 6: Uranium & Radioactive Vein (Polonium & Radium hosted within Pitchblende)
        context.register(
                URANIUM_RADIOACTIVE_VEIN_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                8, 12, 3, 2, HostMode.STONE_OR_DEEPSLATE,
                                80,
                                List.of(
                                        ore(ModMineralOres.URANINITE, 2),
                                        ore(ModMineralOres.PITCHBLENDE, 3)
                                ),
                                15,
                                List.of(
                                        ore(ModMineralOres.GALENA, 2),
                                        ore(ModMineralOres.ARGENTITE, 1)
                                ),
                                5,
                                List.of(
                                        ore(ModMineralOres.PITCHBLENDE, 1)
                                ),
                                0,
                                List.of()
                        )
                )
        );

        // Deposit 7: Evaporite, Salt & Borate Beds (wide, flat-lying sedimentary sheets)
        Block potashBlock = MaterialRegistry.getMaterial("potassium_carbonate")
                .getPart(EiParts.BLOCK)
                .asBlock();
        context.register(
                EVAPORITE_SALT_BED_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                20, 30, 6, 2, HostMode.SEDIMENTARY,
                                55,
                                List.of(
                                        blockOre(ModMineralBlocks.HALITE, 3),
                                        blockOre(ModMineralBlocks.GYPSUM, 3),
                                        ore(ModMineralOres.SYLVITE, 2)
                                ),
                                28,
                                List.of(
                                        ore(ModMineralOres.CARNALLITE, 2),
                                        ore(ModMineralOres.MAGNESITE, 2),
                                        blockOre(ModMineralBlocks.LIMESTONE, 3),
                                        singleBlockOre(potashBlock, 2),
                                        ore(ModMineralOres.ANHYDRITE, 1),
                                        ore(ModMineralOres.TRONA, 1)
                                ),
                                11,
                                List.of(
                                        ore(ModMineralOres.COLEMANITE, 2),
                                        ore(ModMineralOres.ULEXITE, 2),
                                        ore(ModMineralOres.LAUTARITE, 2),
                                        ore(ModMineralOres.DIETZEITE, 2),
                                        ore(ModMineralOres.CELESTITE, 2),
                                        ore(ModMineralOres.ZABUYITE, 1)
                                ),
                                6,
                                bridgeGangueOres(1, 2, 2, 1, 1)
                        )
                )
        );

        // Deposit 8: Tropical Laterite Surface Deposits (Aluminum & Gallium in Bauxite + Hematite)
        context.register(
                TROPICAL_LATERITE_BED_CF,
                new ConfiguredFeature<>(
                        ModFeatures.GEOLOGICAL_VEIN.get(),
                        new GeologicalVeinConfiguration(
                                16, 24, 5, 2, HostMode.SUBSOIL_LATERITE,
                                85,
                                List.of(
                                        ore(ModMineralOres.BAUXITE, 1)
                                ),
                                0,
                                List.of(),
                                15,
                                List.of(
                                        vanillaOre(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, 8),
                                        ore(ModMineralOres.RUBY, 1),
                                        ore(ModMineralOres.SAPPHIRE, 1)
                                ),
                                0,
                                List.of()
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
        // Geological Vein / Deposit Systems (8 interconnected deposits + epithermal sub-vein)
        registerOreHeightPlacement(
                context, configured, POLYMETALLIC_SULFIDE_VEIN_PF, POLYMETALLIC_SULFIDE_VEIN_CF,
                10, peakedHeightRange(-32, 16, 80)
        );
        registerOreHeightPlacement(
                context, configured, POLYMETALLIC_SULFIDE_BOOST_PF, POLYMETALLIC_SULFIDE_VEIN_CF,
                4, peakedHeightRange(-32, 16, 80)
        );
        registerOreHeightPlacement(
                context, configured, EPITHERMAL_SULFIDE_VEIN_PF, EPITHERMAL_SULFIDE_VEIN_CF,
                2, TrapezoidHeight.of(VerticalAnchor.absolute(20), VerticalAnchor.absolute(90))
        );
        registerOreCountPlacement(context, configured, ULTRAMAFIC_PGM_VEIN_PF, ULTRAMAFIC_PGM_VEIN_CF, 2, -64, -16);
        registerOreHeightPlacement(
                context, configured, REE_CARBONATITE_VEIN_PF, REE_CARBONATITE_VEIN_CF,
                3, TrapezoidHeight.of(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(32))
        );
        registerOreHeightPlacement(
                context, configured, PEGMATITE_VEIN_PF, PEGMATITE_VEIN_CF,
                5, TrapezoidHeight.of(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(64))
        );
        registerOreHeightPlacement(
                context, configured, IRON_TITANIUM_ZIRCONIUM_BED_PF, IRON_TITANIUM_ZIRCONIUM_BED_CF,
                8, peakedHeightRange(-16, 32, 96)
        );
        registerOreCountPlacement(context, configured, URANIUM_RADIOACTIVE_VEIN_PF, URANIUM_RADIOACTIVE_VEIN_CF, 2, -64, 0);
        registerOreCountPlacement(context, configured, EVAPORITE_SALT_BED_PF, EVAPORITE_SALT_BED_CF, 6, 32, 84);
        registerOreCountPlacement(context, configured, TROPICAL_LATERITE_BED_PF, TROPICAL_LATERITE_BED_CF, 5, 56, 100);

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

    private static OreEntry ore(ModMineralOres mineral, int weight) {
        return new OreEntry(
                ModBlocks.mineralBlock(mineral.oreBlock()).get().defaultBlockState(),
                ModBlocks.mineralBlock(mineral.deepslateOreBlock()).get().defaultBlockState(),
                weight
        );
    }

    private static OreEntry blockOre(ModMineralBlocks block, int weight) {
        return new OreEntry(ModBlocks.mineralBlock(block).get().defaultBlockState(), weight);
    }

    private static OreEntry vanillaOre(Block stoneBlock, Block deepslateBlock, int weight) {
        return new OreEntry(stoneBlock.defaultBlockState(), deepslateBlock.defaultBlockState(), weight);
    }

    private static OreEntry singleBlockOre(Block block, int weight) {
        return new OreEntry(block.defaultBlockState(), weight);
    }

    private static List<OreEntry> bridgeGangueOres(
            int fluoriteWeight,
            int bariteWeight,
            int celestiteWeight,
            int witheriteWeight,
            int vanadiniteWeight
    ) {
        return List.of(
                ore(ModMineralOres.FLUORITE, fluoriteWeight),
                ore(ModMineralOres.BARITE, bariteWeight),
                ore(ModMineralOres.CELESTITE, celestiteWeight),
                ore(ModMineralOres.WITHERITE, witheriteWeight),
                ore(ModMineralOres.VANADINITE, vanadiniteWeight)
        );
    }

    private static HeightProvider peakedHeightRange(int minY, int peakY, int maxY) {
        int upperSymmetric = 2 * peakY - minY;
        SimpleWeightedRandomList.Builder<HeightProvider> builder = SimpleWeightedRandomList.builder();
        builder.add(TrapezoidHeight.of(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(upperSymmetric)), 3);
        builder.add(TrapezoidHeight.of(VerticalAnchor.absolute(minY), VerticalAnchor.absolute(maxY)), 1);
        return new WeightedListHeight(builder.build());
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

    private static void registerOreHeightPlacement(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configured,
            ResourceKey<PlacedFeature> placedKey,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            int countPerChunk,
            HeightProvider heightProvider
    ) {
        context.register(
                placedKey,
                new PlacedFeature(
                        configured.getOrThrow(configuredKey),
                        List.of(
                                CountPlacement.of(countPerChunk),
                                InSquarePlacement.spread(),
                                HeightRangePlacement.of(heightProvider),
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
                REMOVE_VANILLA_OVERWORLD_ORES,
                new BiomeModifiers.RemoveFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(OrePlacements.ORE_COPPER),
                                placed.getOrThrow(OrePlacements.ORE_COPPER_LARGE),
                                placed.getOrThrow(OrePlacements.ORE_IRON_UPPER),
                                placed.getOrThrow(OrePlacements.ORE_IRON_MIDDLE),
                                placed.getOrThrow(OrePlacements.ORE_IRON_SMALL),
                                placed.getOrThrow(OrePlacements.ORE_GOLD_EXTRA),
                                placed.getOrThrow(OrePlacements.ORE_GOLD),
                                placed.getOrThrow(OrePlacements.ORE_GOLD_LOWER)
                        ),
                        Set.of(GenerationStep.Decoration.UNDERGROUND_ORES)
                )
        );

        context.register(
                ADD_MINERAL_ORES_OVERWORLD,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placed.getOrThrow(POLYMETALLIC_SULFIDE_VEIN_PF),
                                placed.getOrThrow(EPITHERMAL_SULFIDE_VEIN_PF),
                                placed.getOrThrow(ULTRAMAFIC_PGM_VEIN_PF),
                                placed.getOrThrow(IRON_TITANIUM_ZIRCONIUM_BED_PF),
                                placed.getOrThrow(URANIUM_RADIOACTIVE_VEIN_PF)
                        ),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_POLYMETALLIC_BOOST_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.POLYMETALLIC_BOOST_BIOMES),
                        HolderSet.direct(placed.getOrThrow(POLYMETALLIC_SULFIDE_BOOST_PF)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_REE_CARBONATITE_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.REE_DEPOSIT_BIOMES),
                        HolderSet.direct(placed.getOrThrow(REE_CARBONATITE_VEIN_PF)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_PEGMATITE_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.PEGMATITE_DEPOSIT_BIOMES),
                        HolderSet.direct(placed.getOrThrow(PEGMATITE_VEIN_PF)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_EVAPORITE_BEDS,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.EVAPORITE_DEPOSIT_BIOMES),
                        HolderSet.direct(placed.getOrThrow(EVAPORITE_SALT_BED_PF)),
                        GenerationStep.Decoration.UNDERGROUND_ORES
                )
        );

        context.register(
                ADD_TROPICAL_LATERITE_ORES,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(ModBiomeTagsProvider.LATERITE_DEPOSIT_BIOMES),
                        HolderSet.direct(placed.getOrThrow(TROPICAL_LATERITE_BED_PF)),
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
