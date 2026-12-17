package com.garube.extractiveindustries.gametest;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.datagen.ModBiomeTagsProvider;
import com.garube.extractiveindustries.datagen.ModWorldGenProvider;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;

@GameTestHolder(ExtractiveIndustries.MODID)
@PrefixGameTestTemplate(false)
public final class WorldGenGameTests {
    private WorldGenGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(WorldGenGameTests.class);
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void worldgenRegistriesAndBiomesLoaded(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();

        Registry<ConfiguredFeature<?, ?>> configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.NATURAL_GAS_POCKET_CF), "Missing natural gas pocket configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.LIGHT_CRUDE_OIL_POCKET_CF), "Missing light oil pocket configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.SOUR_CRUDE_OIL_POCKET_CF), "Missing sour oil pocket configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.HEAVY_CRUDE_OIL_POCKET_CF), "Missing heavy oil pocket configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.CARBON_MONOXIDE_CAVE_CF), "Missing CO cave configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.CARBON_MONOXIDE_MINESHAFT_CF), "Missing CO mineshaft configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.LIGHT_OIL_SPRING_CF), "Missing light oil spring configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.SOUR_OIL_SPRING_CF), "Missing sour oil spring configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.HEAVY_OIL_SPRING_CF), "Missing heavy oil spring configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.GAS_CRATER_CF), "Missing gas crater configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.HYDROGEN_SULFIDE_NETHER_CF), "Missing Nether H2S configured feature");
        helper.assertTrue(configured.containsKey(ModWorldGenProvider.DEEP_LIGHT_OIL_GAS_RESERVOIR_CF), "Missing deep oil+gas reservoir configured feature");

        var placed = access.registryOrThrow(Registries.PLACED_FEATURE);
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.NATURAL_GAS_PREFERRED_PF), "Missing preferred natural gas placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.CARBON_MONOXIDE_CAVE_PF), "Missing CO cave placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.CARBON_MONOXIDE_MINESHAFT_PF), "Missing CO mineshaft placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.LIGHT_OIL_SPRING_PF), "Missing light oil spring placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.GAS_CRATER_PF), "Missing gas crater placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.HYDROGEN_SULFIDE_NETHER_PF), "Missing Nether H2S placed feature");
        helper.assertTrue(placed.containsKey(ModWorldGenProvider.DEEP_LIGHT_OIL_GAS_OVERWORLD_PF), "Missing deep oil+gas placed feature");
        for (var depositKey : java.util.List.of(
                ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_CF,
                ModWorldGenProvider.EPITHERMAL_SULFIDE_VEIN_CF,
                ModWorldGenProvider.ULTRAMAFIC_PGM_VEIN_CF,
                ModWorldGenProvider.REE_CARBONATITE_VEIN_CF,
                ModWorldGenProvider.PEGMATITE_VEIN_CF,
                ModWorldGenProvider.IRON_TITANIUM_ZIRCONIUM_BED_CF,
                ModWorldGenProvider.URANIUM_RADIOACTIVE_VEIN_CF,
                ModWorldGenProvider.EVAPORITE_SALT_BED_CF,
                ModWorldGenProvider.TROPICAL_LATERITE_BED_CF
        )) {
            helper.assertTrue(configured.containsKey(depositKey), "Missing geological vein configured feature: " + depositKey.location());
        }
        for (var placedDepositKey : java.util.List.of(
                ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_PF,
                ModWorldGenProvider.POLYMETALLIC_SULFIDE_BOOST_PF,
                ModWorldGenProvider.EPITHERMAL_SULFIDE_VEIN_PF,
                ModWorldGenProvider.ULTRAMAFIC_PGM_VEIN_PF,
                ModWorldGenProvider.REE_CARBONATITE_VEIN_PF,
                ModWorldGenProvider.PEGMATITE_VEIN_PF,
                ModWorldGenProvider.IRON_TITANIUM_ZIRCONIUM_BED_PF,
                ModWorldGenProvider.URANIUM_RADIOACTIVE_VEIN_PF,
                ModWorldGenProvider.EVAPORITE_SALT_BED_PF,
                ModWorldGenProvider.TROPICAL_LATERITE_BED_PF
        )) {
            helper.assertTrue(placed.containsKey(placedDepositKey), "Missing geological vein placed feature: " + placedDepositKey.location());
        }

        var biomeModifiers = access.registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_HYDROCARBONS_OVERWORLD), "Missing overworld biome modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_HYDROCARBONS_PREFERRED), "Missing preferred desert/tundra biome modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_CARBON_MONOXIDE_CAVES_AND_MINESHAFTS), "Missing CO cave/mineshaft biome modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.REMOVE_VANILLA_OVERWORLD_ORES), "Missing vanilla copper/iron/gold removal modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_MINERAL_ORES_OVERWORLD), "Missing mineral ores overworld modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_POLYMETALLIC_BOOST_ORES), "Missing polymetallic boost modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_REE_CARBONATITE_ORES), "Missing REE/carbonatite modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_PEGMATITE_ORES), "Missing pegmatite modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_EVAPORITE_BEDS), "Missing evaporite beds modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_TROPICAL_LATERITE_ORES), "Missing tropical laterite modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_SURFACE_HYDROCARBONS_OVERWORLD), "Missing surface oil spring / gas crater biome modifier");
        helper.assertTrue(biomeModifiers.containsKey(ModWorldGenProvider.ADD_HYDROGEN_SULFIDE_NETHER), "Missing Nether H2S biome modifier");

        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        var plainsHolder = biomes.getHolderOrThrow(Biomes.PLAINS);
        boolean plainsHasVanillaCopperOrIronOrGold = plainsHolder.value().getGenerationSettings().features().stream()
                .flatMap(net.minecraft.core.HolderSet::stream)
                .anyMatch(holder -> holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_COPPER)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_COPPER_LARGE)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_IRON_UPPER)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_IRON_MIDDLE)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_IRON_SMALL)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_GOLD)
                        || holder.is(net.minecraft.data.worldgen.placement.OrePlacements.ORE_GOLD_LOWER));
        helper.assertFalse(plainsHasVanillaCopperOrIronOrGold, "Expected vanilla Overworld copper/iron/gold ores to be removed");
        boolean plainsHasPolymetallicAndIronTiZr = plainsHolder.value().getGenerationSettings().features().stream()
                .flatMap(net.minecraft.core.HolderSet::stream)
                .anyMatch(holder -> holder.is(ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_PF));
        helper.assertTrue(plainsHasPolymetallicAndIronTiZr, "Expected Polymetallic Sulfide vein in Overworld biomes");
        helper.assertTrue(
                biomes.getHolderOrThrow(Biomes.DESERT).is(ModBiomeTagsProvider.EVAPORITE_DEPOSIT_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.JUNGLE).is(ModBiomeTagsProvider.LATERITE_DEPOSIT_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.SAVANNA).is(ModBiomeTagsProvider.LATERITE_DEPOSIT_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.BADLANDS).is(ModBiomeTagsProvider.REE_DEPOSIT_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.STONY_PEAKS).is(ModBiomeTagsProvider.PEGMATITE_DEPOSIT_BIOMES),
                "Expected geological deposit biome tags to match target biomes"
        );
        var preferredTag = biomes.getTag(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES).orElse(null);
        helper.assertTrue(preferredTag != null, "Missing preferred_hydrocarbon_biomes tag");
        helper.assertTrue(
                biomes.getHolderOrThrow(Biomes.DESERT).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                "Expected desert in preferred_hydrocarbon_biomes"
        );
        helper.assertTrue(
                biomes.getHolderOrThrow(Biomes.SNOWY_PLAINS).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.SNOWY_TAIGA).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES)
                        && biomes.getHolderOrThrow(Biomes.ICE_SPIKES).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                "Expected tundra biomes in preferred_hydrocarbon_biomes"
        );
        helper.assertTrue(
                !biomes.getHolderOrThrow(Biomes.SNOWY_SLOPES).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES)
                        && !biomes.getHolderOrThrow(Biomes.GROVE).is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                "Expected mountain snow slopes/groves not to force preferred natural gas pockets"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void fluidPocketFeaturePlacesSealedPocketAvoidingLava(GameTestHelper helper) {
        for (int x = 0; x <= 12; x++) {
            for (int y = 0; y <= 7; y++) {
                for (int z = 0; z <= 12; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                }
            }
        }
        // Place lava near edge to confirm pocket seals against hazards without exploding
        BlockPos lavaPos = new BlockPos(9, 4, 6);
        helper.setBlock(lavaPos, Blocks.LAVA);

        ServerLevel level = helper.getLevel();
        BlockPos absCenter = helper.absolutePos(new BlockPos(6, 4, 6));
        FluidPocketConfiguration config = new FluidPocketConfiguration(
                ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState(),
                4, 4, 2, 2
        );
        boolean placed = ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                absCenter,
                config
        ));
        helper.assertTrue(placed, "Expected FluidPocketFeature to place natural gas pocket in stone");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(6, 4, 6)).is(ModBlocks.NATURAL_GAS_BLOCK.get()),
                "Expected natural gas at pocket center"
        );
        helper.assertTrue(helper.getBlockState(lavaPos).is(Blocks.LAVA), "Expected lava block to remain intact");
        helper.assertTrue(
                !helper.getBlockState(lavaPos.west()).is(ModBlocks.NATURAL_GAS_BLOCK.get()),
                "Expected stone seal between natural gas pocket and lava"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void carbonMonoxideCaveFeaturePlacesOnCaveFloor(GameTestHelper helper) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }

        ServerLevel level = helper.getLevel();
        boolean placed = ModFeatures.CARBON_MONOXIDE_CAVE.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(2, 2, 2)),
                NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(placed, "Expected CarbonMonoxideCaveFeature to place CO on cave floor");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(2, 2, 2)).is(ModBlocks.CARBON_MONOXIDE_BLOCK.get()),
                "Expected carbon monoxide on cave floor"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_25x28x25", timeoutTicks = 40)
    public static void saltFlatBiomeAndBrineLakePlace(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();

        // Confirm all 6 new mineral/terrain blocks and items are registered
        helper.assertTrue(ModItems.TAR_SAND.get() != null && ModBlocks.TAR_SAND.get() != null, "Missing tar_sand");
        helper.assertTrue(ModItems.SPODUMENE_ORE.get() != null && ModBlocks.SPODUMENE_ORE.get() != null, "Missing spodumene_ore");
        helper.assertTrue(ModItems.APATITE_ORE.get() != null && ModBlocks.APATITE_ORE.get() != null, "Missing apatite_ore");
        helper.assertTrue(ModItems.GYPSUM.get() != null && ModBlocks.GYPSUM.get() != null, "Missing gypsum");
        helper.assertTrue(ModItems.HALITE.get() != null && ModBlocks.HALITE.get() != null, "Missing salt");
        helper.assertTrue(ModItems.SALT_SAND.get() != null && ModBlocks.SALT_SAND.get() != null, "Missing salt_sand");
        helper.assertTrue(ModBlocks.SALT_SAND.get() instanceof net.minecraft.world.level.block.FallingBlock,
                "Expected salt_sand to fall like regular sand");
        var saltSandState = ModBlocks.SALT_SAND.get().defaultBlockState();
        var saltSandStack = ModItems.SALT_SAND.get().getDefaultInstance();
        var sodiumBlockTag = net.minecraft.tags.BlockTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/sodium"));
        var chlorideBlockTag = net.minecraft.tags.BlockTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/chloride"));
        var sodiumItemTag = net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/sodium"));
        var chlorideItemTag = net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/chloride"));
        helper.assertTrue(
                saltSandState.is(net.minecraft.tags.BlockTags.SAND)
                        && saltSandState.is(Tags.Blocks.SANDS)
                        && saltSandState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.STORAGE_BLOCKS)
                        && saltSandState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.BUILDING)
                        && saltSandState.is(sodiumBlockTag)
                        && saltSandState.is(chlorideBlockTag),
                "salt_sand missing expected sand or halite-like block tags"
        );
        helper.assertTrue(
                saltSandStack.is(net.minecraft.tags.ItemTags.SAND)
                        && saltSandStack.is(Tags.Items.SANDS)
                        && saltSandStack.is(com.garube.extractiveindustries.registry.ModTags.Items.STORAGE_BLOCKS)
                        && saltSandStack.is(com.garube.extractiveindustries.registry.ModTags.Items.BUILDING)
                        && saltSandStack.is(sodiumItemTag)
                        && saltSandStack.is(chlorideItemTag),
                "salt_sand missing expected sand or halite-like item tags"
        );
        helper.assertTrue(ModItems.ALKALI_SALT_SAND.get() != null && ModBlocks.ALKALI_SALT_SAND.get() != null, "Missing alkali_salt_sand");

        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.containsKey(ModBiomes.SALT_FLAT), "Missing salt_flat biome");
        var saltFlatHolder = biomes.getHolderOrThrow(ModBiomes.SALT_FLAT);
        helper.assertTrue(saltFlatHolder.is(BiomeTags.IS_OVERWORLD), "Expected salt_flat in is_overworld");
        helper.assertTrue(saltFlatHolder.is(Tags.Biomes.IS_HOT_OVERWORLD), "Expected salt_flat in is_hot/overworld");
        helper.assertTrue(saltFlatHolder.is(Tags.Biomes.IS_DRY_OVERWORLD), "Expected salt_flat in is_dry/overworld");
        helper.assertTrue(saltFlatHolder.is(Tags.Biomes.IS_DESERT), "Expected salt_flat in c:is_desert");
        helper.assertTrue(
                saltFlatHolder.is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                "Expected salt_flat in preferred_hydrocarbon_biomes"
        );

        Registry<MultiNoiseBiomeSourceParameterList> paramLists =
                access.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        MultiNoiseBiomeSourceParameterList overworldParams =
                paramLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
        boolean injectedIntoOverworld = overworldParams.parameters().values().stream()
                .anyMatch(pair -> pair.getSecond().is(ModBiomes.SALT_FLAT));
        helper.assertTrue(injectedIntoOverworld, "Expected salt_flat biome injected into Overworld multi-noise parameters");

        // Build a salt sand crust basin over halite across the 25x25 test floor and place a large brine lake
        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                for (int y = 0; y <= 1; y++) {
                    helper.setBlock(new BlockPos(x, y, z), ModBlocks.HALITE.get());
                }
                for (int y = 2; y <= 3; y++) {
                    helper.setBlock(new BlockPos(x, y, z), ModBlocks.SALT_SAND.get());
                }
            }
        }

        boolean placed = ModFeatures.BRINE_LAKE.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(12, 4, 12)),
                NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(placed, "Expected BrineLakeFeature to place a brine lake on flat salt sand");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(12, 3, 12)).is(ModBlocks.BRINE_BLOCK.get()),
                "Expected brine block at lake center"
        );
        int brineCount = 0;
        int alkaliShoreCount = 0;
        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                if (helper.getBlockState(new BlockPos(x, 3, z)).is(ModBlocks.BRINE_BLOCK.get())) {
                    brineCount++;
                }
                for (int y = 2; y <= 4; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.ALKALI_SALT_SAND.get())) {
                        alkaliShoreCount++;
                    }
                }
            }
        }
        helper.assertTrue(brineCount >= 180, "Expected very large overworld brine lake (got " + brineCount + " surface blocks)");
        helper.assertTrue(alkaliShoreCount >= 1, "Expected occasional alkali salt deposits around the brine lake");
        helper.assertTrue(
                !helper.getBlockState(new BlockPos(12, 1, 12)).is(ModBlocks.BRINE_BLOCK.get()),
                "Expected brine lake to stay shallow (<= 2 blocks deep)"
        );

        // Verify Alkali Salt Sand (occasional) and Lithium Salt Sand (rarer) surface patches place cleanly
        var configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        var placedFeatures = access.registryOrThrow(Registries.PLACED_FEATURE);
        int alkaliRarity = extractRarityChance(placedFeatures.getOrThrow(ModWorldGenProvider.ALKALI_SALT_POCKET_PF));
        int lithiumRarity = extractRarityChance(placedFeatures.getOrThrow(ModWorldGenProvider.LITHIUM_SALT_POCKET_PF));
        helper.assertTrue(
                alkaliRarity > 0 && lithiumRarity > alkaliRarity,
                "Expected lithium salt sand patches (" + lithiumRarity + ") to be rarer than alkali salt sand patches (" + alkaliRarity + ")"
        );

        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                helper.setBlock(new BlockPos(x, 3, z), ModBlocks.SALT_SAND.get());
                helper.setBlock(new BlockPos(x, 4, z), Blocks.AIR);
            }
        }
        boolean alkaliPatchPlaced = configured.getOrThrow(ModWorldGenProvider.ALKALI_SALT_POCKET_CF).place(
                level, level.getChunkSource().getGenerator(), level.random, helper.absolutePos(new BlockPos(6, 4, 6))
        );
        boolean lithiumPatchPlaced = configured.getOrThrow(ModWorldGenProvider.LITHIUM_SALT_POCKET_CF).place(
                level, level.getChunkSource().getGenerator(), level.random, helper.absolutePos(new BlockPos(18, 4, 18))
        );
        helper.assertTrue(alkaliPatchPlaced && lithiumPatchPlaced, "Expected both alkali and lithium salt sand patches to place");
        helper.assertTrue(helper.getBlockState(new BlockPos(6, 3, 6)).is(ModBlocks.ALKALI_SALT_SAND.get()),
                "Expected alkali salt sand surface patch at (6, 3, 6)");
        helper.assertTrue(helper.getBlockState(new BlockPos(18, 3, 18)).is(ModBlocks.LITHIUM_SALT_SAND.get()),
                "Expected lithium salt sand surface patch at (18, 3, 18)");

        // Verify Salt Sand Block falls under gravity like regular sand
        BlockPos fallingStart = new BlockPos(0, 6, 0);
        BlockPos fallingTarget = new BlockPos(0, 4, 0);
        helper.setBlock(fallingTarget, Blocks.AIR);
        helper.setBlock(fallingStart, ModBlocks.SALT_SAND.get());
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(
                    helper.getBlockState(fallingStart).isAir()
                            && helper.getBlockState(fallingTarget).is(ModBlocks.SALT_SAND.get()),
                    "Expected salt_sand to fall down onto supporting crust"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_25x28x25", timeoutTicks = 40)
    public static void netherSaltFlatBiomeAndFeaturesGenerate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();

        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.containsKey(ModBiomes.NETHER_SALT_FLAT), "Missing nether_salt_flat biome");
        var netherSaltFlatHolder = biomes.getHolderOrThrow(ModBiomes.NETHER_SALT_FLAT);
        helper.assertTrue(netherSaltFlatHolder.is(BiomeTags.IS_NETHER), "Expected nether_salt_flat in is_nether");

        Registry<MultiNoiseBiomeSourceParameterList> paramLists =
                access.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        MultiNoiseBiomeSourceParameterList netherParams =
                paramLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER);
        boolean injectedIntoNether = netherParams.parameters().values().stream()
                .anyMatch(pair -> pair.getSecond().is(ModBiomes.NETHER_SALT_FLAT));
        helper.assertTrue(injectedIntoNether, "Expected nether_salt_flat biome injected into Nether multi-noise parameters");

        // Build a flat Halite canyon floor across the 25x25 test box for Nether Salt Flat features
        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                for (int y = 0; y <= 3; y++) {
                    helper.setBlock(new BlockPos(x, y, z), ModBlocks.HALITE.get());
                }
            }
        }

        // 1. Large Caustic Brine pool at (12, 4, 12) with Alkali Salt / Halite rim
        boolean poolPlaced = ModFeatures.NETHER_BRINE_POOL.get().place(new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(12, 4, 12)), NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(poolPlaced, "Expected NetherBrinePoolFeature to place pool");
        int causticBrineCount = 0;
        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                if (helper.getBlockState(new BlockPos(x, 3, z)).is(ModBlocks.CAUSTIC_BRINE_BLOCK.get())) {
                    causticBrineCount++;
                }
            }
        }
        helper.assertTrue(causticBrineCount >= 40, "Expected larger Nether Caustic Brine pool (count=" + causticBrineCount + ")");

        // Restore clean salt floor before stalagmite, vent & sylvite pillar placement
        for (int x = 0; x <= 24; x++) {
            for (int z = 0; z <= 24; z++) {
                for (int y = 0; y <= 3; y++) {
                    helper.setBlock(new BlockPos(x, y, z), ModBlocks.HALITE.get());
                }
            }
        }

        // 2. Potassium Carbonate & Sodium Carbonate stalagmite at (19, 4, 5)
        var potassiumCarbonateBlock = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock();
        var sodiumCarbonateBlock = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("sodium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock();
        var potassiumChlorideBlock = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_chloride")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock();

        boolean stalagmitePlaced = ModFeatures.SALT_STALAGMITE.get().place(new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(19, 4, 5)), NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(stalagmitePlaced, "Expected SaltStalagmiteFeature to place stalagmite");
        boolean foundCarbonateStalagmite = false;
        for (int y = 4; y <= 12; y++) {
            var state = helper.getBlockState(new BlockPos(19, y, 5));
            if (state.is(potassiumCarbonateBlock) || state.is(sodiumCarbonateBlock)) {
                foundCarbonateStalagmite = true;
                break;
            }
        }
        helper.assertTrue(foundCarbonateStalagmite, "Expected Potassium Carbonate or Sodium Carbonate blocks in stalagmite");

        // 3. Rare small Chlorine vent at (6, 4, 19)
        boolean ventPlaced = ModFeatures.CHLORINE_VENT.get().place(new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(6, 4, 19)), NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(ventPlaced, "Expected ChlorineVentFeature to place vent");
        helper.assertTrue(helper.getBlockState(new BlockPos(6, 5, 19)).is(ModBlocks.CHLORINE_BLOCK.get()),
                "Expected Chlorine gas coming out of vent");

        // 3b. Sylvite pillar at (5, 4, 5) (well outside floating island cavern clearance)
        boolean pillarPlaced = ModFeatures.SYLVITE_PILLAR.get().place(new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(5, 4, 5)), NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(pillarPlaced, "Expected SylvitePillarFeature to place pillar");
        boolean foundChloridePillar = false;
        for (int y = 4; y <= 18; y++) {
            if (helper.getBlockState(new BlockPos(5, y, 5)).is(potassiumChlorideBlock)) {
                foundChloridePillar = true;
                break;
            }
        }
        helper.assertTrue(foundChloridePillar, "Expected Potassium Chloride blocks in pillar");

        // 4. Verify Nether Salt Flat canyon shaper creates hilly Salt floor with canyon air above
        BlockPos absOrigin = helper.absolutePos(new BlockPos(12, 0, 12));
        var chunk = level.getChunk(absOrigin);
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = (chunk.getPos().x << 4) + dx;
                int wz = (chunk.getPos().z << 4) + dz;
                com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.shapeNetherSaltFlatColumn(chunk, wx, wz);
                int expectedY = com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.computeNetherSaltFloorY(wx, wz);
                helper.assertTrue(
                        chunk.getBlockState(new BlockPos(wx, expectedY, wz)).is(ModBlocks.HALITE.get())
                                && chunk.getBlockState(new BlockPos(wx, expectedY + 1, wz)).isAir(),
                        "Expected Halite floor at Y=" + expectedY + " with air above at (" + wx + "," + wz + ")"
                );
            }
        }
        int basinCols = 0;
        int minBasinY = Integer.MAX_VALUE;
        int maxBasinY = Integer.MIN_VALUE;
        for (int sx = 0; sx < 128; sx += 4) {
            for (int sz = 0; sz < 128; sz += 4) {
                int y = com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.computeNetherSaltFloorY(sx, sz);
                if (y >= com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.NETHER_FLOOR_Y
                        && y <= com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.NETHER_FLOOR_Y + 5) {
                    basinCols++;
                    minBasinY = Math.min(minBasinY, y);
                    maxBasinY = Math.max(maxBasinY, y);
                }
            }
        }
        helper.assertTrue(
                basinCols > 400 && maxBasinY > minBasinY,
                "Expected rolling hilly canyon floor across Nether Salt Flat (cols=" + basinCols + ", range=" + minBasinY + ".." + maxBasinY + ")"
        );

        // 5. Floating salt island suspended above floor at (12, 20, 12) with chlorine gas pool
        boolean islandPlaced = ModFeatures.CHLORINE_FLOATING_ISLAND.get().place(new FeaturePlaceContext<>(
                Optional.empty(), level, level.getChunkSource().getGenerator(), level.random,
                helper.absolutePos(new BlockPos(12, 20, 12)), NoneFeatureConfiguration.INSTANCE
        ));
        helper.assertTrue(islandPlaced, "Expected ChlorineFloatingIslandFeature to place floating island");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(12, 20, 12)).is(ModBlocks.HALITE.get())
                        || helper.getBlockState(new BlockPos(12, 20, 12)).is(potassiumChlorideBlock)
                        || helper.getBlockState(new BlockPos(12, 20, 12)).is(ModBlocks.ALKALI_SALT_SAND.get()),
                "Expected Salt body on floating island"
        );
        helper.assertTrue(
                helper.getBlockState(new BlockPos(12, 21, 12)).is(ModBlocks.CHLORINE_BLOCK.get()),
                "Expected Chlorine gas pool on floating island"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 20)
    public static void oilSandsBiomeNearTundraAndShapesTarSandHills(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();

        Registry<Biome> biomes = access.registryOrThrow(Registries.BIOME);
        helper.assertTrue(biomes.containsKey(ModBiomes.OIL_SANDS), "Missing oil_sands biome");
        var oilSandsHolder = biomes.getHolderOrThrow(ModBiomes.OIL_SANDS);
        helper.assertTrue(oilSandsHolder.is(BiomeTags.IS_OVERWORLD), "Expected oil_sands in is_overworld");
        helper.assertTrue(oilSandsHolder.is(Tags.Biomes.IS_COLD_OVERWORLD), "Expected oil_sands in is_cold/overworld");
        helper.assertTrue(
                oilSandsHolder.is(ModBiomeTagsProvider.PREFERRED_HYDROCARBON_BIOMES),
                "Expected oil_sands in preferred_hydrocarbon_biomes"
        );

        Registry<MultiNoiseBiomeSourceParameterList> paramLists =
                access.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        MultiNoiseBiomeSourceParameterList overworldParams =
                paramLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD);
        var oilSandsPoints = overworldParams.parameters().values().stream()
                .filter(pair -> pair.getSecond().is(ModBiomes.OIL_SANDS))
                .toList();
        helper.assertTrue(!oilSandsPoints.isEmpty(),
                "Expected oil_sands microbiome injected into Overworld multi-noise parameters");
        for (var pair : oilSandsPoints) {
            helper.assertTrue(pair.getFirst().temperature().max() <= 0L,
                    "Expected oil_sands to only inject into cold/tundra temperature bands");
        }

        var biomeModifiers = access.registryOrThrow(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        var mineralOresModifier = (net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier)
                biomeModifiers.get(ModWorldGenProvider.ADD_MINERAL_ORES_OVERWORLD);
        helper.assertTrue(mineralOresModifier != null, "Missing add_mineral_ores_overworld biome modifier");
        boolean overworldHasTarSand = mineralOresModifier.features().stream()
                .anyMatch(holder -> holder.is(ModWorldGenProvider.TAR_SAND_OVERWORLD_PF));
        helper.assertFalse(overworldHasTarSand,
                "Expected tar_sand_overworld NOT to spawn in general overworld biomes");

        boolean oilSandsHasTarSand = oilSandsHolder.value().getGenerationSettings().features().stream()
                .flatMap(net.minecraft.core.HolderSet::stream)
                .anyMatch(holder -> holder.is(ModWorldGenProvider.TAR_SAND_OVERWORLD_PF));
        helper.assertTrue(oilSandsHasTarSand,
                "Expected tar_sand_overworld to spawn inside oil_sands biome");

        BlockPos absOrigin = helper.absolutePos(new BlockPos(6, 0, 6));
        var chunk = level.getChunk(absOrigin);
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int boostedTarSandCols = 0;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int wx = minX + dx;
                int wz = minZ + dz;
                chunk.setBlockState(new BlockPos(wx, 70, wz), Blocks.STONE.defaultBlockState(), false);
                com.garube.extractiveindustries.worldgen.SaltFlatWorldGen.shapeOilSandsColumn(chunk, wx, wz, 70);
                if (chunk.getBlockState(new BlockPos(wx, 71, wz)).is(ModBlocks.TAR_SAND.get())) {
                    boostedTarSandCols++;
                }
            }
        }
        helper.assertTrue(boostedTarSandCols > 0, "Expected windswept Tar Sand hills on Oil Sands chunk");
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void geologicalVeinsPlaceMultiOreClustersAndMatchHosts(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        var configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);

        // 1. Validate tier weight proportions across all 8 deposits + epithermal sub-vein
        for (var key : java.util.List.of(
                ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_CF,
                ModWorldGenProvider.EPITHERMAL_SULFIDE_VEIN_CF,
                ModWorldGenProvider.ULTRAMAFIC_PGM_VEIN_CF,
                ModWorldGenProvider.REE_CARBONATITE_VEIN_CF,
                ModWorldGenProvider.PEGMATITE_VEIN_CF,
                ModWorldGenProvider.IRON_TITANIUM_ZIRCONIUM_BED_CF,
                ModWorldGenProvider.URANIUM_RADIOACTIVE_VEIN_CF,
                ModWorldGenProvider.EVAPORITE_SALT_BED_CF,
                ModWorldGenProvider.TROPICAL_LATERITE_BED_CF
        )) {
            var cfg = (com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration)
                    configured.getOrThrow(key).config();
            int total = cfg.primaryWeight() + cfg.secondaryWeight() + cfg.traceWeight() + cfg.gangueWeight();
            helper.assertTrue(total == 100 && !cfg.primaryOres().isEmpty(),
                    "Expected 100-weight geological vein config for " + key.location());
        }

        // 2. Place Polymetallic Sulfide veins in stone & verify weighted primary + secondary + trace/gangue co-occurrence
        fillStoneMonolith(helper, 45);
        BlockPos stoneOrigin = helper.absolutePos(new BlockPos(6, 25, 6));
        int primaryCount = 0;
        int companionCount = 0;
        for (int attempt = 0; attempt < 3; attempt++) {
            BlockPos origin = stoneOrigin.offset((attempt - 1) * 3, 0, 0);
            configured.getOrThrow(ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_CF)
                    .place(level, level.getChunkSource().getGenerator(), level.random, origin);
        }
        var polyCfg = (com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration)
                configured.getOrThrow(ModWorldGenProvider.POLYMETALLIC_SULFIDE_VEIN_CF).config();
        var polyPrimaryBlocks = polyCfg.primaryOres().stream().map(e -> e.stoneState().getBlock()).collect(java.util.stream.Collectors.toSet());
        var polyCompanionBlocks = java.util.stream.Stream.of(polyCfg.secondaryOres(), polyCfg.traceOres(), polyCfg.gangueOres())
                .flatMap(java.util.List::stream)
                .map(e -> e.stoneState().getBlock())
                .collect(java.util.stream.Collectors.toSet());
        for (BlockPos p : BlockPos.betweenClosed(stoneOrigin.offset(-6, -4, -5), stoneOrigin.offset(6, 4, 5))) {
            var block = level.getBlockState(p).getBlock();
            if (polyPrimaryBlocks.contains(block)) {
                primaryCount++;
            } else if (polyCompanionBlocks.contains(block)) {
                companionCount++;
            }
        }
        helper.assertTrue(primaryCount > 0 && companionCount > 0,
                "Expected Polymetallic Sulfide cluster with primary (" + primaryCount + ") and companion (" + companionCount + ") ores");

        // 3. Place Ultramafic PGM vein in deepslate & verify deepslate variants are chosen
        for (int x = 0; x <= 12; x++) {
            for (int y = 0; y <= 14; y++) {
                for (int z = 0; z <= 12; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.DEEPSLATE);
                }
            }
        }
        BlockPos deepslateOrigin = helper.absolutePos(new BlockPos(6, 7, 6));
        boolean pgmPlaced = configured.getOrThrow(ModWorldGenProvider.ULTRAMAFIC_PGM_VEIN_CF)
                .place(level, level.getChunkSource().getGenerator(), level.random, deepslateOrigin);
        helper.assertTrue(pgmPlaced, "Expected Ultramafic PGM vein to place inside deepslate");
        var pgmCfg = (com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration)
                configured.getOrThrow(ModWorldGenProvider.ULTRAMAFIC_PGM_VEIN_CF).config();
        var pgmDeepslateBlocks = java.util.stream.Stream.of(pgmCfg.primaryOres(), pgmCfg.secondaryOres(), pgmCfg.traceOres())
                .flatMap(java.util.List::stream)
                .map(e -> e.stateFor(true).getBlock())
                .collect(java.util.stream.Collectors.toSet());
        int deepslateOreCount = 0;
        for (BlockPos p : BlockPos.betweenClosed(deepslateOrigin.offset(-4, -4, -4), deepslateOrigin.offset(4, 4, 4))) {
            if (pgmDeepslateBlocks.contains(level.getBlockState(p).getBlock())) {
                deepslateOreCount++;
            }
        }
        helper.assertTrue(deepslateOreCount >= 6, "Expected deepslate ore variants inside deepslate host, found " + deepslateOreCount);

        // 4. Tropical Laterite subsoil placement beneath grass/dirt without breaking surface grass
        int grassRelY = 44;
        for (int x = 0; x <= 12; x++) {
            for (int z = 0; z <= 12; z++) {
                helper.setBlock(new BlockPos(x, grassRelY - 2, z), Blocks.DIRT);
                helper.setBlock(new BlockPos(x, grassRelY - 1, z), Blocks.MUD);
                helper.setBlock(new BlockPos(x, grassRelY, z), Blocks.GRASS_BLOCK);
                helper.setBlock(new BlockPos(x, grassRelY + 1, z), Blocks.AIR);
            }
        }
        BlockPos lateriteOrigin = helper.absolutePos(new BlockPos(6, grassRelY, 6));
        boolean lateritePlaced = configured.getOrThrow(ModWorldGenProvider.TROPICAL_LATERITE_BED_CF)
                .place(level, level.getChunkSource().getGenerator(), level.random, lateriteOrigin);
        helper.assertTrue(lateritePlaced, "Expected Tropical Laterite to seek subsurface soil directly beneath grass/mud/dirt");
        int bauxiteCount = 0;
        for (int x = 0; x <= 12; x++) {
            for (int z = 0; z <= 12; z++) {
                helper.assertTrue(helper.getBlockState(new BlockPos(x, grassRelY, z)).is(Blocks.GRASS_BLOCK),
                        "Expected Tropical Laterite not to overwrite surface grass block");
                for (int y = grassRelY - 3; y <= grassRelY - 1; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.BAUXITE_ORE.get())) {
                        bauxiteCount++;
                    }
                }
            }
        }
        helper.assertTrue(bauxiteCount > 0, "Expected Bauxite Ore in subsurface tropical laterite layers");

        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void oilSpringPlacesSurfaceSpringConduitAndPocket(GameTestHelper helper) {
        int surfaceY = 45;
        fillStoneMonolith(helper, surfaceY - 1);

        ServerLevel level = helper.getLevel();
        FluidPocketConfiguration config = new FluidPocketConfiguration(
                ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get().defaultBlockState(),
                4, 4, 2, 2
        );
        boolean placed = ModFeatures.OIL_SPRING.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, surfaceY, 6)),
                config
        ));
        helper.assertTrue(placed, "Expected OilSpringFeature to place oil spring and pocket");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(6, surfaceY, 6)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get())
                        && helper.getBlockState(new BlockPos(6, surfaceY - 1, 6)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get()),
                "Expected oil spring pool/spout at surface origin"
        );

        int conduitDepth = 0;
        for (int y = surfaceY - 1; y >= 1; y--) {
            if (helper.getBlockState(new BlockPos(6, y, 6)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get())) {
                conduitDepth++;
            }
        }
        helper.assertTrue(conduitDepth >= 16, "Expected vertical oil conduit reaching deep oil pocket, depth=" + conduitDepth);

        int undergroundOilCount = 0;
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 1; y <= surfaceY - 10; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get())) {
                        undergroundOilCount++;
                    }
                }
            }
        }
        helper.assertTrue(
                undergroundOilCount >= 25,
                "Expected oil spring conduit to feed underground oil pocket, count=" + undergroundOilCount
        );
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void gasCraterPlacesCraterAndShaftToBottomOfGasVein(GameTestHelper helper) {
        int surfaceY = 45;
        fillStoneMonolith(helper, surfaceY - 1);

        ServerLevel level = helper.getLevel();
        FluidPocketConfiguration config = new FluidPocketConfiguration(
                ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState(),
                4, 4, 2, 2
        );
        boolean placed = ModFeatures.GAS_CRATER.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, surfaceY, 6)),
                config
        ));
        helper.assertTrue(placed, "Expected GasCraterFeature to place crater, shaft, and gas vein");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(6, surfaceY - 1, 6)).isAir()
                        && helper.getBlockState(new BlockPos(5, surfaceY - 1, 6)).isAir(),
                "Expected carved crater bowl around surface origin"
        );

        int lowestGasY = Integer.MAX_VALUE;
        int undergroundGasCount = 0;
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 1; y <= surfaceY - 10; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
                        undergroundGasCount++;
                        if (y < lowestGasY) {
                            lowestGasY = y;
                        }
                    }
                }
            }
        }
        helper.assertTrue(
                undergroundGasCount >= 20,
                "Expected underground natural gas vein around crater shaft, count=" + undergroundGasCount
        );

        for (int y = surfaceY - 1; y >= lowestGasY; y--) {
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(6, y, 6)).isAir(),
                    "Expected open shaft down to bottom of gas vein (lowestGasY=" + lowestGasY + "), blocked at y=" + y
            );
        }
        for (int x = 0; x <= 12; x++) {
            for (int z = 0; z <= 12; z++) {
                for (int y = surfaceY - 3; y <= surfaceY + 2; y++) {
                    BlockState surfaceState = helper.getBlockState(new BlockPos(x, y, z));
                    helper.assertTrue(
                            !surfaceState.is(Blocks.SNOW)
                                    && !surfaceState.is(Blocks.SNOW_BLOCK)
                                    && !surfaceState.is(Blocks.POWDER_SNOW),
                            "Expected gas crater surface to contain no snow at " + x + "," + y + "," + z
                    );
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void netherHydrogenSulfideAndDeepOilGasReservoirPlace(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // 1) Hydrogen sulfide pocket inside Netherrack
        fillMonolith(helper, 8, Blocks.NETHERRACK);
        FluidPocketConfiguration netherConfig = new FluidPocketConfiguration(
                ModBlocks.HYDROGEN_SULFIDE_BLOCK.get().defaultBlockState(),
                4, 4, 2, 2
        );
        boolean h2sPlaced = ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 4, 6)),
                netherConfig
        ));
        helper.assertTrue(h2sPlaced, "Expected FluidPocketFeature to place hydrogen sulfide pocket in netherrack");
        helper.assertTrue(
                helper.getBlockState(new BlockPos(6, 4, 6)).is(ModBlocks.HYDROGEN_SULFIDE_BLOCK.get()),
                "Expected hydrogen sulfide at Nether pocket center"
        );

        // 2) Deep cave-sized oil reservoir covered in a natural gas cap inside Deepslate
        fillMonolith(helper, 12, Blocks.DEEPSLATE);
        FluidPocketConfiguration deepConfig = new FluidPocketConfiguration(
                ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get().defaultBlockState(),
                Optional.of(ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState()),
                4, 4, 4, 4
        );
        boolean deepPlaced = ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 6, 6)),
                deepConfig
        ));
        helper.assertTrue(deepPlaced, "Expected FluidPocketFeature to place deep gas-capped oil reservoir in deepslate");

        int oilCount = 0;
        int gasCapCount = 0;
        int maxOilY = Integer.MIN_VALUE;
        int minGasY = Integer.MAX_VALUE;
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 1; y <= 11; y++) {
                    var state = helper.getBlockState(new BlockPos(x, y, z));
                    if (state.is(ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get())) {
                        oilCount++;
                        maxOilY = Math.max(maxOilY, y);
                    } else if (state.is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
                        gasCapCount++;
                        minGasY = Math.min(minGasY, y);
                    }
                }
            }
        }
        helper.assertTrue(oilCount >= 40, "Expected large oil body in deep reservoir, count=" + oilCount);
        helper.assertTrue(gasCapCount >= 15, "Expected natural gas cap above deep oil reservoir, count=" + gasCapCount);
        helper.assertTrue(minGasY > maxOilY, "Expected natural gas cap strictly above oil (minGasY=" + minGasY + ", maxOilY=" + maxOilY + ")");
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void enormousVeinsAndRareSurfaceVentsConfigured(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        Registry<ConfiguredFeature<?, ?>> configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        var placedRegistry = access.registryOrThrow(Registries.PLACED_FEATURE);

        FluidPocketConfiguration gasPocket = (FluidPocketConfiguration) configured
                .getOrThrow(ModWorldGenProvider.NATURAL_GAS_POCKET_CF).config();
        helper.assertTrue(gasPocket.minRadiusXZ() >= 15 && gasPocket.maxRadiusXZ() >= 20,
                "Expected enormous natural gas XZ radii, got " + gasPocket.minRadiusXZ() + ".." + gasPocket.maxRadiusXZ());
        helper.assertTrue(gasPocket.minRadiusY() >= 10 && gasPocket.maxRadiusY() >= 14,
                "Expected enormous natural gas Y radii, got " + gasPocket.minRadiusY() + ".." + gasPocket.maxRadiusY());

        for (var oilKey : new net.minecraft.resources.ResourceKey[]{
                ModWorldGenProvider.LIGHT_CRUDE_OIL_POCKET_CF,
                ModWorldGenProvider.SOUR_CRUDE_OIL_POCKET_CF,
                ModWorldGenProvider.HEAVY_CRUDE_OIL_POCKET_CF
        }) {
            @SuppressWarnings("unchecked")
            FluidPocketConfiguration oilPocket = (FluidPocketConfiguration) configured
                    .getOrThrow((net.minecraft.resources.ResourceKey<ConfiguredFeature<?, ?>>) oilKey).config();
            helper.assertTrue(oilPocket.minRadiusXZ() >= 14 && oilPocket.maxRadiusXZ() >= 20,
                    "Expected enormous crude oil XZ radii for " + oilKey.location() + ": " + oilPocket.minRadiusXZ() + ".." + oilPocket.maxRadiusXZ());
            helper.assertTrue(oilPocket.minRadiusY() >= 8 && oilPocket.maxRadiusY() >= 12,
                    "Expected enormous crude oil Y radii for " + oilKey.location() + ": " + oilPocket.minRadiusY() + ".." + oilPocket.maxRadiusY());
        }

        for (var deepKey : new net.minecraft.resources.ResourceKey[]{
                ModWorldGenProvider.DEEP_LIGHT_OIL_GAS_RESERVOIR_CF,
                ModWorldGenProvider.DEEP_SOUR_OIL_GAS_RESERVOIR_CF,
                ModWorldGenProvider.DEEP_HEAVY_OIL_GAS_RESERVOIR_CF
        }) {
            @SuppressWarnings("unchecked")
            FluidPocketConfiguration deepPocket = (FluidPocketConfiguration) configured
                    .getOrThrow((net.minecraft.resources.ResourceKey<ConfiguredFeature<?, ?>>) deepKey).config();
            helper.assertTrue(deepPocket.minRadiusXZ() >= 17 && deepPocket.maxRadiusXZ() >= 20,
                    "Expected enormous deep reservoir XZ radii for " + deepKey.location());
            helper.assertTrue(deepPocket.minRadiusY() >= 11 && deepPocket.maxRadiusY() >= 14,
                    "Expected enormous deep reservoir Y radii for " + deepKey.location());
            helper.assertTrue(
                    deepPocket.gasCapBlock().isPresent() && deepPocket.gasCapBlock().get().is(ModBlocks.NATURAL_GAS_BLOCK.get()),
                    "Expected natural gas cap on mixed reservoir " + deepKey.location()
            );
        }

        int naturalGasOverworldChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.NATURAL_GAS_OVERWORLD_PF));
        int lightOilOverworldChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.LIGHT_OIL_OVERWORLD_PF));
        int sourOilOverworldChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.SOUR_OIL_OVERWORLD_PF));
        int heavyOilOverworldChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.HEAVY_OIL_OVERWORLD_PF));

        int gasCraterChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.GAS_CRATER_PF));
        int lightSpringChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.LIGHT_OIL_SPRING_PF));
        int sourSpringChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.SOUR_OIL_SPRING_PF));
        int heavySpringChance = extractRarityChance(placedRegistry.getOrThrow(ModWorldGenProvider.HEAVY_OIL_SPRING_PF));

        helper.assertTrue(gasCraterChance >= 500 && gasCraterChance >= naturalGasOverworldChance * 10,
                "Expected gas craters to be far rarer than gas pockets (crater=" + gasCraterChance + ", pocket=" + naturalGasOverworldChance + ")");
        helper.assertTrue(lightSpringChance >= 700 && lightSpringChance >= lightOilOverworldChance * 10,
                "Expected light oil springs far rarer than pockets (" + lightSpringChance + " vs " + lightOilOverworldChance + ")");
        helper.assertTrue(sourSpringChance >= 800 && sourSpringChance >= sourOilOverworldChance * 10,
                "Expected sour oil springs far rarer than pockets (" + sourSpringChance + " vs " + sourOilOverworldChance + ")");
        helper.assertTrue(heavySpringChance >= 800 && heavySpringChance >= heavyOilOverworldChance * 10,
                "Expected heavy oil springs far rarer than pockets (" + heavySpringChance + " vs " + heavyOilOverworldChance + ")");
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void mixedAndOverlappingVeinsKeepOilBelowNaturalGas(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        fillMonolith(helper, 24, Blocks.DEEPSLATE);

        FluidPocketConfiguration mixedConfig = new FluidPocketConfiguration(
                ModBlocks.SOUR_CRUDE_OIL_BLOCK.get().defaultBlockState(),
                Optional.of(ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState()),
                5, 5, 6, 6
        );
        boolean mixedPlaced = ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 12, 6)),
                mixedConfig
        ));
        helper.assertTrue(mixedPlaced, "Expected mixed oil+gas vein to place in deepslate");

        int mixedOilCount = 0;
        int mixedGasCount = 0;
        int maxMixedOilY = Integer.MIN_VALUE;
        int minMixedGasY = Integer.MAX_VALUE;
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 1; y <= 23; y++) {
                    var state = helper.getBlockState(new BlockPos(x, y, z));
                    if (state.is(ModBlocks.SOUR_CRUDE_OIL_BLOCK.get())) {
                        mixedOilCount++;
                        maxMixedOilY = Math.max(maxMixedOilY, y);
                    } else if (state.is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
                        mixedGasCount++;
                        minMixedGasY = Math.min(minMixedGasY, y);
                    }
                }
            }
        }
        helper.assertTrue(mixedOilCount > 100 && mixedGasCount > 100,
                "Expected substantial lower oil (" + mixedOilCount + ") and upper gas (" + mixedGasCount + ")");
        helper.assertTrue(maxMixedOilY < minMixedGasY,
                "Expected all mixed-vein oil strictly below natural gas (maxOilY=" + maxMixedOilY + ", minGasY=" + minMixedGasY + ")");

        // Ensure a later standalone oil pocket cannot spawn directly on top of an existing natural gas pocket
        fillMonolith(helper, 24, Blocks.STONE);
        ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 8, 6)),
                new FluidPocketConfiguration(ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState(), 4, 4, 4, 4)
        ));
        ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 12, 6)),
                new FluidPocketConfiguration(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get().defaultBlockState(), 4, 4, 4, 4)
        ));

        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 2; y <= 23; y++) {
                    if (helper.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get())) {
                        for (int dy = 1; dy <= 6 && y - dy >= 1; dy++) {
                            helper.assertTrue(
                                    !helper.getBlockState(new BlockPos(x, y - dy, z)).is(ModBlocks.NATURAL_GAS_BLOCK.get()),
                                    "Expected crude oil not to spawn above natural gas at " + x + "," + y + "," + z
                            );
                        }
                    }
                }
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void heliumSatellitesConfiguredAndPlaceNearNaturalGas(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Registry<ConfiguredFeature<?, ?>> configured = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);

        FluidPocketConfiguration gasPocket = (FluidPocketConfiguration) configured
                .getOrThrow(ModWorldGenProvider.NATURAL_GAS_POCKET_CF).config();
        helper.assertTrue(gasPocket.satellite().isPresent(), "Expected natural_gas_pocket to configure a helium satellite");
        FluidPocketConfiguration.SatelliteConfig gasSat = gasPocket.satellite().get();
        helper.assertTrue(gasSat.fluidBlock().is(ModBlocks.HELIUM_BLOCK.get()), "Expected helium satellite fluid on natural gas");
        helper.assertTrue(gasSat.chance() >= 0.10F && gasSat.chance() <= 0.30F,
                "Expected uncommon helium chance on natural gas, got " + gasSat.chance());
        helper.assertTrue(gasSat.maxRadiusXZ() <= 6 && gasSat.maxRadiusY() <= 4,
                "Expected small helium pocket bounds, got XZ<=" + gasSat.maxRadiusXZ() + ", Y<=" + gasSat.maxRadiusY());

        for (var deepKey : new net.minecraft.resources.ResourceKey[]{
                ModWorldGenProvider.DEEP_LIGHT_OIL_GAS_RESERVOIR_CF,
                ModWorldGenProvider.DEEP_SOUR_OIL_GAS_RESERVOIR_CF,
                ModWorldGenProvider.DEEP_HEAVY_OIL_GAS_RESERVOIR_CF
        }) {
            @SuppressWarnings("unchecked")
            FluidPocketConfiguration deepPocket = (FluidPocketConfiguration) configured
                    .getOrThrow((net.minecraft.resources.ResourceKey<ConfiguredFeature<?, ?>>) deepKey).config();
            helper.assertTrue(
                    deepPocket.satellite().isPresent()
                            && deepPocket.satellite().get().fluidBlock().is(ModBlocks.HELIUM_BLOCK.get())
                            && deepPocket.satellite().get().chance() <= 0.30F,
                    "Expected uncommon small helium satellite on deep reservoir " + deepKey.location()
            );
        }

        fillMonolith(helper, 26, Blocks.STONE);
        FluidPocketConfiguration testConfig = new FluidPocketConfiguration(
                ModBlocks.NATURAL_GAS_BLOCK.get().defaultBlockState(),
                Optional.empty(),
                2, 2, 2, 2,
                Optional.of(new FluidPocketConfiguration.SatelliteConfig(
                        ModBlocks.HELIUM_BLOCK.get().defaultBlockState(),
                        1.0F, 2, 2, 2, 2, 1, 1
                ))
        );
        boolean placed = ModFeatures.FLUID_POCKET.get().place(new FeaturePlaceContext<>(
                Optional.empty(),
                level,
                level.getChunkSource().getGenerator(),
                level.random,
                helper.absolutePos(new BlockPos(6, 6, 6)),
                testConfig
        ));
        helper.assertTrue(placed, "Expected natural gas pocket with helium satellite to place");

        java.util.List<BlockPos> gasPositions = new java.util.ArrayList<>();
        java.util.List<BlockPos> heliumPositions = new java.util.ArrayList<>();
        for (int x = 1; x <= 11; x++) {
            for (int z = 1; z <= 11; z++) {
                for (int y = 1; y <= 25; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    var state = helper.getBlockState(pos);
                    if (state.is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
                        gasPositions.add(pos);
                    } else if (state.is(ModBlocks.HELIUM_BLOCK.get())) {
                        heliumPositions.add(pos);
                    }
                }
            }
        }
        helper.assertTrue(!gasPositions.isEmpty(), "Expected natural gas pocket blocks");
        helper.assertTrue(!heliumPositions.isEmpty(), "Expected helium satellite blocks near natural gas pocket");

        double minDistSqr = Double.MAX_VALUE;
        for (BlockPos hePos : heliumPositions) {
            for (BlockPos gasPos : gasPositions) {
                minDistSqr = Math.min(minDistSqr, hePos.distSqr(gasPos));
            }
        }
        helper.assertTrue(
                minDistSqr <= 64.0D,
                "Expected helium vein to spawn right near the natural gas vein, minDistSqr=" + minDistSqr
        );
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void rubberTreesAndChemicalBlocksRegisteredAndGrow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var access = level.registryAccess();
        Registry<ConfiguredFeature<?, ?>> configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        var placedRegistry = access.registryOrThrow(Registries.PLACED_FEATURE);

        helper.assertTrue(configured.containsKey(ModWorldGenProvider.RUBBER_TREE_CF), "Missing rubber_tree configured feature");
        var junglePlaced = placedRegistry.getOrThrow(ModWorldGenProvider.RUBBER_TREE_JUNGLE_PF);
        var forestPlaced = placedRegistry.getOrThrow(ModWorldGenProvider.RUBBER_TREE_FOREST_PF);
        helper.assertTrue(extractRarityChance(junglePlaced) == -1, "Expected rubber trees in jungles to use count placement, not rarity filter");
        helper.assertTrue(extractRarityChance(forestPlaced) >= 10, "Expected rubber trees in forests to be rare");

        // Verify rubber sapling can be placed on dirt and advances stage
        helper.setBlock(new BlockPos(6, 1, 6), Blocks.DIRT);
        BlockPos saplingRel = new BlockPos(6, 2, 6);
        helper.setBlock(saplingRel, ModBlocks.RUBBER_SAPLING.get());
        BlockPos saplingAbs = helper.absolutePos(saplingRel);
        var saplingBlock = (net.minecraft.world.level.block.SaplingBlock) ModBlocks.RUBBER_SAPLING.get();
        saplingBlock.advanceTree(level, saplingAbs, level.getBlockState(saplingAbs), level.random);

        // Verify all mineral blocks and their dark grey italic chemical taglines
        for (var def : com.garube.extractiveindustries.registry.ModMineralBlocks.values()) {
            var blockItem = ModItems.mineralItem(def).get();
            helper.assertTrue(blockItem != null && ModBlocks.mineralBlock(def).get() != null,
                    "Missing mineral block or item: " + def.id());
            if (def.tagline() == null) {
                continue;
            }
            java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
            com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(
                    new net.minecraft.world.item.ItemStack(blockItem),
                    lines
            );
            helper.assertTrue(lines.size() == 1, "Expected 1 chemical tooltip on " + def.id());
            var line = lines.get(0);
            helper.assertTrue(def.tagline().equals(line.getString()),
                    "Expected tooltip '" + def.tagline() + "', got '" + line.getString() + "'");
            helper.assertTrue(
                    line.getStyle().isItalic()
                            && net.minecraft.ChatFormatting.DARK_GRAY.getColor().equals(
                                    line.getStyle().getColor() != null ? line.getStyle().getColor().getValue() : null
                            ),
                    "Expected dark grey italic style on " + def.id()
            );
        }

        // Verify c:ores, liquid, gas, machine, chemical, plant tags and sorted creative tab order
        java.util.Set<com.garube.extractiveindustries.registry.ModMineralBlocks> excludedChemicals = java.util.Set.of();
        for (var def : com.garube.extractiveindustries.registry.ModMineralBlocks.values()) {
            var blockState = ModBlocks.mineralBlock(def).get().defaultBlockState();
            var stack = ModItems.mineralItem(def).get().getDefaultInstance();
            if (excludedChemicals.contains(def)) {
                helper.assertFalse(blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.ORES),
                        def.id() + " must not have c:ores block tag");
                helper.assertFalse(stack.is(com.garube.extractiveindustries.registry.ModTags.Items.ORES),
                        def.id() + " must not have c:ores item tag");
                helper.assertTrue(stack.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL),
                        def.id() + " should have chemical item tag");
            } else if (def.blockTags().contains(com.garube.extractiveindustries.registry.ModTags.Blocks.BUILDING)) {
                helper.assertFalse(blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.ORES),
                        def.id() + " must not have c:ores block tag");
                helper.assertTrue(stack.is(com.garube.extractiveindustries.registry.ModTags.Items.BUILDING),
                        def.id() + " should have building item tag");
            } else if (def.blockTags().contains(com.garube.extractiveindustries.registry.ModTags.Blocks.NATURAL_BLOCKS)) {
                helper.assertFalse(blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.ORES),
                        def.id() + " must not have c:ores block tag");
                helper.assertTrue(blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.NATURAL_BLOCKS),
                        def.id() + " should have natural_blocks block tag");
                helper.assertTrue(stack.is(com.garube.extractiveindustries.registry.ModTags.Items.NATURAL_BLOCKS),
                        def.id() + " should have natural_blocks item tag");
            } else {
                helper.assertTrue(blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.ORES),
                        def.id() + " missing c:ores block tag");
                helper.assertTrue(stack.is(com.garube.extractiveindustries.registry.ModTags.Items.ORES),
                        def.id() + " missing c:ores item tag");
            }
        }
        for (var fluidEntry : com.garube.extractiveindustries.registry.ModFluids.entries()) {
            var fluidState = fluidEntry.source().get().defaultFluidState();
            var bucketStack = fluidEntry.bucket().get().getDefaultInstance();
            if (fluidEntry.gas()) {
                helper.assertTrue(fluidState.is(com.garube.extractiveindustries.registry.ModTags.Fluids.GAS),
                        fluidEntry.name() + " missing gas fluid tag");
                helper.assertTrue(bucketStack.is(com.garube.extractiveindustries.registry.ModTags.Items.GAS),
                        fluidEntry.name() + " missing gas item tag");
            } else {
                helper.assertTrue(fluidState.is(com.garube.extractiveindustries.registry.ModTags.Fluids.LIQUID),
                        fluidEntry.name() + " missing liquid fluid tag");
                helper.assertTrue(bucketStack.is(com.garube.extractiveindustries.registry.ModTags.Items.LIQUID),
                        fluidEntry.name() + " missing liquid item tag");
            }
        }
        helper.assertTrue(ModBlocks.QUARRY.get().defaultBlockState().is(com.garube.extractiveindustries.registry.ModTags.Blocks.MACHINE),
                "Quarry missing machine block tag");
        for (var raw : ModItems.RAW_MATERIALS) {
            helper.assertTrue(raw.get().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.RAW_MATERIALS),
                    raw.getId() + " missing c:raw_materials tag");
        }
        for (var gem : ModItems.GEMSTONES) {
            var gemStack = gem.get().getDefaultInstance();
            helper.assertTrue(
                    gemStack.is(com.garube.extractiveindustries.registry.ModTags.Items.GEMS)
                            && gemStack.is(com.garube.extractiveindustries.registry.ModTags.Items.GEMSTONES),
                    gem.getId() + " missing gems/gemstones tag"
            );
        }
        for (var dust : ModItems.DUSTS) {
            helper.assertTrue(dust.get().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.DUSTS),
                    dust.getId() + " missing c:dusts tag");
        }
        for (var tinyDust : ModItems.TINY_DUSTS) {
            helper.assertTrue(tinyDust.get().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.TINY_DUSTS),
                    tinyDust.getId() + " missing c:tiny_dusts tag");
        }
        for (var vanillaQuartz : java.util.List.of(net.minecraft.world.item.Items.QUARTZ, net.minecraft.world.item.Items.NETHER_QUARTZ_ORE)) {
            java.util.List<net.minecraft.network.chat.Component> quartzLines = new java.util.ArrayList<>();
            com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(
                    new net.minecraft.world.item.ItemStack(vanillaQuartz),
                    quartzLines
            );
            helper.assertTrue(
                    quartzLines.size() == 1 && "Silicon Dioxide".equals(quartzLines.get(0).getString()),
                    "Expected Silicon Dioxide tooltip on " + vanillaQuartz
            );
        }

        var sortedTabItems = com.garube.extractiveindustries.registry.ModCreativeTabs.buildSortedDisplayItems();
        helper.assertTrue(sortedTabItems.size() == com.garube.extractiveindustries.registry.ModItems.ITEMS.getEntries().size(),
                "Creative tab item count mismatch");
        int prevTab = -1;
        for (var stack : sortedTabItems) {
            int tab = com.garube.extractiveindustries.registry.ModCreativeTabs.classify(stack).ordinal();
            helper.assertTrue(tab >= prevTab, "Creative tab items out of order at " + stack.getItem());
            prevTab = tab;
        }
        helper.assertTrue(
                com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("sodium_chloride")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.SALTS
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("sodium_chloride")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.SALTS,
                "Chemical salt dusts and chemical storage blocks should be in SALTS tab"
        );
        helper.assertTrue(
                com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.PULVERIZED_CHALCOPYRITE.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.PULVERIZED_FLUORITE.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.ELECTRUM_INGOT.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.ELECTRUM_NUGGET.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.BRONZE_TINY_DUST.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("tin")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(
                        com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("tin")
                                .getPart(com.garube.extractiveindustries.materials.part.EiParts.NUGGET).asItem().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.ORES,
                "Non-salt dusts, ingots, and nuggets should be in ORES tab"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void chemicalCompoundsSyncAndTags(GameTestHelper helper) {
        for (var compound : com.garube.extractiveindustries.registry.ModChemicalCompounds.values()) {
            var dustStack = compound.dust().getDefaultInstance();
            var tinyDustStack = compound.tinyDust().getDefaultInstance();
            helper.assertTrue(
                    dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.DUSTS),
                    compound.id() + " dust missing c:dusts tag"
            );
            helper.assertTrue(
                    tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.TINY_DUSTS),
                    compound.id() + " tiny dust missing c:tiny_dusts tag"
            );
            helper.assertTrue(
                    dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL) == compound.isChemical()
                            && tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL) == compound.isChemical(),
                    compound.id() + " chemical tag mismatch"
            );

            for (String resource : compound.resourceTags()) {
                var dustTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "dusts/" + resource)
                );
                var tinyTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tiny_dusts/" + resource)
                );
                helper.assertTrue(dustStack.is(dustTag), compound.id() + " dust missing " + dustTag.location());
                helper.assertTrue(tinyDustStack.is(tinyTag), compound.id() + " tiny dust missing " + tinyTag.location());

                var blockState = compound.storageBlock().defaultBlockState();
                var blockItem = compound.storageBlock().asItem().getDefaultInstance();
                var blockTag = net.minecraft.tags.BlockTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)
                );
                var blockItemTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)
                );
                helper.assertTrue(
                        blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.STORAGE_BLOCKS)
                                && blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.CHEMICAL)
                                && blockState.is(blockTag),
                        compound.id() + " storage block missing tag " + blockTag.location()
                );
                helper.assertTrue(
                        blockItem.is(com.garube.extractiveindustries.registry.ModTags.Items.STORAGE_BLOCKS)
                                && blockItem.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL)
                                && blockItem.is(blockItemTag),
                        compound.id() + " storage block item missing tag " + blockItemTag.location()
                );
            }

            helper.assertFalse(
                    dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY)
                            || tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY)
                            || compound.storageBlock().defaultBlockState().is(com.garube.extractiveindustries.registry.ModTags.Blocks.SALT_ONLY)
                            || compound.storageBlock().asItem().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY),
                    compound.id() + " must not have salt_only tag"
            );

            java.util.List<net.minecraft.world.item.ItemStack> activeVariants = java.util.List.of(
                    dustStack,
                    tinyDustStack,
                    compound.storageBlock().asItem().getDefaultInstance()
            );
            for (var variantStack : activeVariants) {
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(variantStack, lines);
                helper.assertTrue(
                        lines.size() == 1 && compound.description().equals(lines.get(0).getString()),
                        "Expected tooltip '" + compound.description() + "' on " + variantStack.getItem()
                );
            }
        }

        int saltCount = 0;
        for (var material : com.garube.extractiveindustries.materials.MaterialRegistry.getMaterials().values()) {
            if (!Boolean.TRUE.equals(material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT))) {
                continue;
            }
            saltCount++;
            var dustStack = material.getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance();
            var tinyDustStack = material.getPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST).asItem().getDefaultInstance();
            var blockPart = material.getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK);
            var blockState = blockPart.asBlock().defaultBlockState();
            var blockItem = blockPart.asItem().getDefaultInstance();

            helper.assertTrue(
                    dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.DUSTS)
                            && dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL)
                            && dustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY),
                    material.name + " dust missing c:dusts, chemical, or salt_only tag"
            );
            helper.assertTrue(
                    tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.TINY_DUSTS)
                            && tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL)
                            && tinyDustStack.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY),
                    material.name + " tiny dust missing c:tiny_dusts, chemical, or salt_only tag"
            );
            helper.assertTrue(
                    blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.STORAGE_BLOCKS)
                            && blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.CHEMICAL)
                            && blockState.is(com.garube.extractiveindustries.registry.ModTags.Blocks.SALT_ONLY),
                    material.name + " storage block missing c:storage_blocks, chemical, or salt_only tag"
            );
            helper.assertTrue(
                    blockItem.is(com.garube.extractiveindustries.registry.ModTags.Items.STORAGE_BLOCKS)
                            && blockItem.is(com.garube.extractiveindustries.registry.ModTags.Items.CHEMICAL)
                            && blockItem.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY),
                    material.name + " storage block item missing c:storage_blocks, chemical, or salt_only tag"
            );

            java.util.List<String> expectedResources = new java.util.ArrayList<>();
            expectedResources.add(material.name);
            var resourceTags = material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.RESOURCE_TAGS);
            helper.assertTrue(resourceTags != null && resourceTags.size() >= 2,
                    material.name + " missing separate cation/anion resource tags");
            expectedResources.addAll(resourceTags);

            for (String resource : expectedResources) {
                var dustTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "dusts/" + resource)
                );
                var tinyTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "tiny_dusts/" + resource)
                );
                var blockTag = net.minecraft.tags.BlockTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)
                );
                var blockItemTag = net.minecraft.tags.ItemTags.create(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)
                );
                helper.assertTrue(dustStack.is(dustTag), material.name + " dust missing " + dustTag.location());
                helper.assertTrue(tinyDustStack.is(tinyTag), material.name + " tiny dust missing " + tinyTag.location());
                helper.assertTrue(blockState.is(blockTag), material.name + " block missing " + blockTag.location());
                helper.assertTrue(blockItem.is(blockItemTag), material.name + " block item missing " + blockItemTag.location());
            }

            String expectedTooltip = material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME);
            for (var variantStack : java.util.List.of(dustStack, tinyDustStack, blockItem)) {
                helper.assertTrue(
                        com.garube.extractiveindustries.registry.ModCreativeTabs.classify(variantStack)
                                == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.SALTS,
                        "Expected SALTS tab for " + variantStack.getItem()
                );
                java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
                com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(variantStack, lines);
                helper.assertTrue(
                        lines.size() == 1 && expectedTooltip != null && expectedTooltip.equals(lines.get(0).getString()),
                        "Expected tooltip '" + expectedTooltip + "' on " + variantStack.getItem()
                );
            }
        }
        int expectedSalts = (7 + 19) * com.garube.extractiveindustries.materials.SaltAnion.values().length;
        helper.assertTrue(
                saltCount == expectedSalts,
                "Expected " + expectedSalts + " salts in MaterialRegistry, found " + saltCount
        );
        var calciumOxide = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("calcium_oxide");
        helper.assertTrue(
                Boolean.TRUE.equals(calciumOxide.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                "Expected calcium_oxide to be registered as an EiSalts material"
        );

        // Verify alkali metals only exist as salts (no standalone elemental material)
        for (String alkali : java.util.List.of("lithium", "sodium", "potassium", "rubidium", "cesium", "francium")) {
            helper.assertTrue(
                    com.garube.extractiveindustries.materials.MaterialRegistry.getNullableMaterial(alkali) == null
                            && com.garube.extractiveindustries.materials.MaterialRegistry.getNullableMaterial(alkali + "_chloride") != null,
                    alkali + " must only exist as salts"
            );
        }

        // Verify mercury and bromine exist as liquids and not solid materials
        helper.assertTrue(
                com.garube.extractiveindustries.materials.MaterialRegistry.getNullableMaterial("mercury") == null
                        && com.garube.extractiveindustries.materials.MaterialRegistry.getNullableMaterial("bromine") == null
                        && !com.garube.extractiveindustries.registry.ModFluids.MERCURY.get().getFluidType().isLighterThanAir()
                        && !com.garube.extractiveindustries.registry.ModFluids.BROMINE.get().getFluidType().isLighterThanAir()
                        && com.garube.extractiveindustries.registry.ModFluids.NEON.get().getFluidType().isLighterThanAir()
                        && !com.garube.extractiveindustries.registry.ModFluids.OXYGEN.get().getFluidType().isLighterThanAir(),
                "Expected mercury/bromine as liquids and neon rising vs oxygen sinking gases"
        );

        // Verify Carbon, Sulfur, Phosphorus, Iodine (block, dust, tiny_dust only)
        for (String solidNonMetal : java.util.List.of("carbon", "sulfur", "phosphorus", "iodine")) {
            var mat = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(solidNonMetal);
            helper.assertTrue(
                    mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.DUST) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.INGOT) == null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.NUGGET) == null,
                    solidNonMetal + " must have block, dust, and tiny_dust only"
            );
        }

        // Verify Calcium, Magnesium, remaining metals, metalloids, and Selenium have block, ingot, nugget, dust, tiny_dust
        for (String solidElement : java.util.List.of(
                "calcium", "magnesium", "beryllium", "boron", "silicon", "germanium",
                "selenium", "antimony", "tellurium", "polonium", "platinum", "bismuth"
        )) {
            var mat = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(solidElement);
            helper.assertTrue(
                    mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.INGOT) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.NUGGET) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.DUST) != null
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST) != null,
                    solidElement + " missing block, ingot, nugget, dust, or tiny_dust"
            );
        }

        // Verify superheavies exist purely as their atomic symbol part, with full name and "Superheavy Element" tooltip
        for (String id : java.util.List.of(
                "rutherfordium", "dubnium", "seaborgium", "bohrium", "hassium",
                "meitnerium", "darmstadtium", "roentgenium", "copernicium", "nihonium",
                "flerovium", "moscovium", "livermorium", "tennessine", "oganesson"
        )) {
            var mat = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(id);
            helper.assertTrue(
                    mat.getParts().size() == 1
                            && mat.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.ATOMIC_SYMBOL) != null
                            && "Superheavy Element".equals(mat.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME)),
                    "Expected superheavy " + id + " to exist solely as atomic symbol with 'Superheavy Element' tooltip"
            );
        }

        // Verify updated existing ore tags & mineral tooltips plus new periodic-table ores
        var bauxiteGalliumTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ores/gallium")
        );
        var pitchblendePoloniumTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ores/polonium")
        );
        var bastnasiteCeriumTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ores/cerium")
        );
        var monaziteThoriumTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ores/thorium")
        );
        var haliteBromineTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/bromine")
        );
        var gypsumSulfurTag = net.minecraft.tags.ItemTags.create(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/sulfur")
        );
        helper.assertTrue(
                ModItems.BAUXITE_ORE.get().getDefaultInstance().is(bauxiteGalliumTag)
                        && ModItems.PITCHBLENDE_ORE.get().getDefaultInstance().is(pitchblendePoloniumTag)
                        && ModItems.BASTNASITE_ORE.get().getDefaultInstance().is(bastnasiteCeriumTag)
                        && ModItems.MONAZITE_ORE.get().getDefaultInstance().is(monaziteThoriumTag)
                        && ModItems.HALITE.get().getDefaultInstance().is(haliteBromineTag)
                        && ModItems.GYPSUM.get().getDefaultInstance().is(gypsumSulfurTag),
                "Expected accompanying element tags on existing ores and mineral blocks"
        );
        for (var ore : com.garube.extractiveindustries.registry.ModMineralOres.values()) {
            var stoneOre = ModItems.mineralItem(ore.oreBlock()).get();
            var deepslateOre = ModItems.mineralItem(ore.deepslateOreBlock()).get();
            helper.assertTrue(
                    stoneOre != net.minecraft.world.item.Items.AIR
                            && deepslateOre != net.minecraft.world.item.Items.AIR,
                    "Missing ore blocks for " + ore.name()
            );
            var stoneInfo = com.garube.extractiveindustries.block.ChemicalTooltips.getChemicalInfo(stoneOre);
            var deepslateInfo = com.garube.extractiveindustries.block.ChemicalTooltips.getChemicalInfo(deepslateOre);
            helper.assertTrue(
                    stoneInfo != null && stoneInfo.formula() != null && stoneInfo.molarMass() == null
                            && deepslateInfo != null && deepslateInfo.formula() != null && deepslateInfo.molarMass() == null,
                    "Expected formula without molar mass on ore blocks for " + ore.name()
            );
            if (ore.rawItem() != null) {
                var rawInfo = com.garube.extractiveindustries.block.ChemicalTooltips.getChemicalInfo(ore.rawItem());
                helper.assertTrue(
                        rawInfo != null && rawInfo.formula() != null && rawInfo.molarMass() == null,
                        "Expected formula without molar mass on raw item for " + ore.name()
                );
            }
            if (ore.pulverizedItem() != null) {
                var pulvInfo = com.garube.extractiveindustries.block.ChemicalTooltips.getChemicalInfo(ore.pulverizedItem());
                helper.assertTrue(
                        pulvInfo != null && pulvInfo.formula() != null && pulvInfo.molarMass() == null,
                        "Expected formula without molar mass on pulverized item for " + ore.name()
                );
            }
        }

        for (String metalId : java.util.List.of(
                "aluminum", "arsenic", "chromium", "cobalt", "copper", "gold", "iron",
                "lanthanum", "lead", "neodynium", "nickel", "silver", "tin", "titanium",
                "tungsten", "uranium", "zinc"
        )) {
            var metal = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(metalId);
            helper.assertFalse(
                    Boolean.TRUE.equals(metal.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                    metalId + " must not have IS_SALT"
            );
            var metalDust = metal.getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance();
            var metalTiny = metal.getPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST).asItem().getDefaultInstance();
            helper.assertFalse(
                    metalDust.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY)
                            || metalTiny.is(com.garube.extractiveindustries.registry.ModTags.Items.SALT_ONLY),
                    metalId + " metal dust must not have salt_only tag"
            );
            helper.assertTrue(
                    metal.getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK).asItem() != net.minecraft.world.item.Items.AIR
                            && metal.getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem() != net.minecraft.world.item.Items.AIR
                            && metal.getPart(com.garube.extractiveindustries.materials.part.EiParts.NUGGET).asItem() != net.minecraft.world.item.Items.AIR,
                    metalId + " missing block, ingot, or nugget part"
            );
            for (var anion : com.garube.extractiveindustries.materials.SaltAnion.values()) {
                var salt = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(metalId + "_" + anion.id());
                helper.assertTrue(
                        Boolean.TRUE.equals(salt.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                        salt.name + " must have IS_SALT"
                );
            }
        }
        helper.assertTrue(
                com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("copper")
                        .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem() == net.minecraft.world.item.Items.COPPER_INGOT
                        && com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("gold")
                        .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem() == net.minecraft.world.item.Items.GOLD_INGOT
                        && com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                        .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem() == net.minecraft.world.item.Items.IRON_INGOT,
                "Vanilla metals must use external vanilla ingot references"
        );

        var allAnionBuilders = com.garube.extractiveindustries.materials.SaltBuilder.forCation("Test")
                .allAnions()
                .toMaterialBuilders();
        helper.assertTrue(
                allAnionBuilders.size() == com.garube.extractiveindustries.materials.SaltAnion.values().length
                        && allAnionBuilders.size() >= 13,
                "Expected SaltBuilder.allAnions() count (" + allAnionBuilders.size() + ") to match SaltAnion.values() ("
                        + com.garube.extractiveindustries.materials.SaltAnion.values().length + ")"
        );
        java.util.Set<String> generatedIds = allAnionBuilders.stream()
                .map(com.garube.extractiveindustries.materials.MaterialBuilder::getMaterialName)
                .collect(java.util.stream.Collectors.toSet());
        for (var anion : com.garube.extractiveindustries.materials.SaltAnion.values()) {
            helper.assertTrue(generatedIds.contains("test_" + anion.id()), "Missing SaltBuilder output for test_" + anion.id());
        }

        // Verify EiMaterials-style MaterialBuilder fluent salt generation
        var parentMetal = new com.garube.extractiveindustries.materials.MaterialBuilder("Test Metal", "test_metal")
                .salts(s -> s.chloride().sulfate(0xABCDEF))
                .salt(com.garube.extractiveindustries.materials.SaltAnion.NITRATE)
                .gradient(0x112233, 0x445566);

        helper.assertTrue(
                !Boolean.TRUE.equals(parentMetal.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                "Parent MaterialBuilder must remain non-salt"
        );
        var metalSalts = parentMetal.toSaltMaterialBuilders();
        helper.assertTrue(metalSalts.size() == 3, "Expected 3 salt builders from parentMetal, found " + metalSalts.size());

        var saltById = metalSalts.stream().collect(java.util.stream.Collectors.toMap(
                com.garube.extractiveindustries.materials.MaterialBuilder::getMaterialName,
                java.util.function.Function.identity()
        ));
        var chloride = saltById.get("test_metal_chloride");
        var sulfate = saltById.get("test_metal_sulfate");
        var nitrate = saltById.get("test_metal_nitrate");
        helper.assertTrue(chloride != null && sulfate != null && nitrate != null, "Missing expected generated salt IDs from MaterialBuilder");

        helper.assertTrue("Test Metal Chloride".equals(chloride.getEnglishName()), "Unexpected English name for chloride");
        helper.assertTrue(
                Boolean.TRUE.equals(chloride.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                "Generated salt builder must have IS_SALT = true"
        );
        int[] chlorideGrad = chloride.get(com.garube.extractiveindustries.materials.property.MaterialProperty.GRADIENT_COLORS);
        helper.assertTrue(
                chlorideGrad != null && chlorideGrad.length == 2 && chlorideGrad[0] == 0x112233 && chlorideGrad[1] == 0x445566,
                "Expected chloride to inherit parent gradient colors"
        );
        helper.assertTrue(
                sulfate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.GRADIENT_COLORS) == null
                        && Integer.valueOf(0xABCDEF).equals(sulfate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.MEAN_RGB)),
                "Expected sulfate per-anion color override to clear inherited gradient and use 0xABCDEF"
        );
        var nitrateTags = nitrate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.RESOURCE_TAGS);
        helper.assertTrue(
                nitrateTags != null && nitrateTags.contains("test_metal") && nitrateTags.contains("nitrate"),
                "Expected nitrate RESOURCE_TAGS to include cation and anion"
        );
        helper.assertTrue(
                chloride.hasPart(com.garube.extractiveindustries.materials.part.EiParts.DUST)
                        && chloride.hasPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST)
                        && chloride.hasPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK),
                "Expected generated salt to include dust, tiny_dust, and block parts"
        );

        var allSaltMetal = new com.garube.extractiveindustries.materials.MaterialBuilder("All Salt Metal", "all_salt_metal")
                .color(0x778899)
                .allSalts()
                .saltName(com.garube.extractiveindustries.materials.SaltAnion.SULFATE, "Blue Vitriol")
                .salt(com.garube.extractiveindustries.materials.SaltAnion.ACETATE, opts -> opts.name("Verdigris", "verdigris").chemicalFormula("Cu(CH3COO)2"));
        var allMetalSalts = allSaltMetal.toSaltMaterialBuilders();
        helper.assertTrue(
                allMetalSalts.size() == com.garube.extractiveindustries.materials.SaltAnion.values().length,
                "Expected MaterialBuilder.allSalts() to generate all SaltAnion forms"
        );
        var allSaltById = allMetalSalts.stream().collect(java.util.stream.Collectors.toMap(
                com.garube.extractiveindustries.materials.MaterialBuilder::getMaterialName,
                java.util.function.Function.identity()
        ));
        var customSulfate = allSaltById.get("all_salt_metal_sulfate");
        var customAcetate = allSaltById.get("verdigris");
        var defaultChloride = allSaltById.get("all_salt_metal_chloride");
        helper.assertTrue(
                customSulfate != null
                        && "Blue Vitriol".equals(customSulfate.getEnglishName())
                        && "All Salt Metal Sulfate".equals(customSulfate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME)),
                "Expected custom salt name with preserved registry id and default chemical name tooltip"
        );
        helper.assertTrue(
                customAcetate != null
                        && "Verdigris".equals(customAcetate.getEnglishName())
                        && "Cu(CH3COO)2".equals(customAcetate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_FORMULA))
                        && customAcetate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.RESOURCE_TAGS).contains("all_salt_metal")
                        && customAcetate.get(com.garube.extractiveindustries.materials.property.MaterialProperty.RESOURCE_TAGS).contains("acetate"),
                "Expected custom salt name + id with cation/anion resource tags and custom formula"
        );
        helper.assertTrue(
                defaultChloride != null && "All Salt Metal Chloride".equals(defaultChloride.getEnglishName()),
                "Expected non-overridden salts to keep generated cation + anion English name"
        );

        var customSaltBuilderList = com.garube.extractiveindustries.materials.SaltBuilder.forCation("Sample")
                .allAnions()
                .oxide(opts -> opts.name("Quicklime"))
                .saltName(com.garube.extractiveindustries.materials.SaltAnion.HYDROXIDE, "Slaked Lime", "slaked_lime")
                .toMaterialBuilders();
        var customSaltMap = customSaltBuilderList.stream().collect(java.util.stream.Collectors.toMap(
                com.garube.extractiveindustries.materials.MaterialBuilder::getMaterialName,
                java.util.function.Function.identity()
        ));
        helper.assertTrue(
                customSaltMap.containsKey("sample_oxide")
                        && "Quicklime".equals(customSaltMap.get("sample_oxide").getEnglishName())
                        && "Sample Oxide".equals(customSaltMap.get("sample_oxide").get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME))
                        && customSaltMap.containsKey("slaked_lime")
                        && "Slaked Lime".equals(customSaltMap.get("slaked_lime").getEnglishName())
                        && "Sample Hydroxide".equals(customSaltMap.get("slaked_lime").get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME)),
                "Expected SaltBuilder custom salt name options to apply per-anion"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 120)
    public static void explosiveBlocksPropertiesAndDetonationBehavior(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        var nitro = ModBlocks.NITROGLYCERIN.get();
        var nuke = ModBlocks.NUCLEAR_WEAPON.get();
        var advNuke = ModBlocks.ADVANCED_NUCLEAR_WEAPON.get();
        var thermo = ModBlocks.THERMONUCLEAR_WEAPON.get();
        var dynamite = ModBlocks.DYNAMITE.get();
        var miningNuke = ModBlocks.MINING_NUKE.get();
        var stunt = ModBlocks.STUNT_EXPLOSIVE.get();

        helper.assertTrue(nitro.getExplosiveType().radius() == 8.0F && !nitro.getExplosiveType().isInstant()
                        && nitro.getExplosiveType().damagesBlocks() && nitro.getExplosiveType().dropsBlocks()
                        && !nitro.getExplosiveType().piercesStone() && !nitro.getExplosiveType().setsFire()
                        && nitro.getExplosiveType().damagesEntities()
                        && !nitro.getExplosiveType().sphericalBlast(),
                "Nitroglycerin must be 2x TNT (8.0F), fused, non-spherical, and drop blocks");
        helper.assertTrue(nuke.getExplosiveType().radius() == 20.0F && !nuke.getExplosiveType().isInstant()
                        && nuke.getExplosiveType().damagesBlocks() && nuke.getExplosiveType().dropsBlocks()
                        && nuke.getExplosiveType().piercesStone() && nuke.getExplosiveType().setsFire()
                        && nuke.getExplosiveType().damagesEntities()
                        && nuke.getExplosiveType().sphericalBlast(),
                "Nuclear Weapon must be 5x TNT (20.0F), fused, stone-piercing, fire-spreading, spherical, and drop blocks");
        helper.assertTrue(advNuke.getExplosiveType().radius() == 30.0F
                        && advNuke.getExplosiveType().radius() > nuke.getExplosiveType().radius()
                        && advNuke.getExplosiveType().radius() < thermo.getExplosiveType().radius()
                        && !advNuke.getExplosiveType().isInstant()
                        && advNuke.getExplosiveType().damagesBlocks() && advNuke.getExplosiveType().dropsBlocks()
                        && advNuke.getExplosiveType().piercesStone() && advNuke.getExplosiveType().setsFire()
                        && advNuke.getExplosiveType().damagesEntities()
                        && advNuke.getExplosiveType().sphericalBlast(),
                "Advanced Nuclear Weapon must be 7.5x TNT (30.0F), larger than Nuclear Weapon, smaller than Thermonuclear Weapon, fused, stone-piercing, fire-spreading, spherical, and drop blocks");
        helper.assertTrue(thermo.getExplosiveType().radius() == 90.0F && !thermo.getExplosiveType().isInstant()
                        && thermo.getExplosiveType().damagesBlocks() && thermo.getExplosiveType().dropsBlocks()
                        && thermo.getExplosiveType().piercesStone() && thermo.getExplosiveType().setsFire()
                        && thermo.getExplosiveType().damagesEntities()
                        && thermo.getExplosiveType().sphericalBlast(),
                "Thermonuclear Weapon must be 22.5x TNT (90.0F), fused, stone-piercing, fire-spreading, spherical, and drop blocks");
        helper.assertTrue(dynamite.getExplosiveType().radius() == 6.0F && dynamite.getExplosiveType().isInstant()
                        && dynamite.getExplosiveType().damagesBlocks() && !dynamite.getExplosiveType().dropsBlocks()
                        && dynamite.getExplosiveType().piercesStone() && !dynamite.getExplosiveType().setsFire()
                        && dynamite.getExplosiveType().damagesEntities()
                        && !dynamite.getExplosiveType().sphericalBlast(),
                "Dynamite must be 1.5x TNT (6.0F), instant, stone-piercing, and drop no blocks");
        helper.assertTrue(miningNuke.getExplosiveType().radius() == 12.0F && miningNuke.getExplosiveType().isInstant()
                        && miningNuke.getExplosiveType().damagesBlocks() && !miningNuke.getExplosiveType().dropsBlocks()
                        && miningNuke.getExplosiveType().piercesStone() && !miningNuke.getExplosiveType().setsFire()
                        && miningNuke.getExplosiveType().damagesEntities()
                        && !miningNuke.getExplosiveType().sphericalBlast(),
                "Mining Nuke must be 3x TNT (12.0F), instant, stone-piercing, and drop no blocks");
        helper.assertTrue(stunt.getExplosiveType().radius() == 20.0F && stunt.getExplosiveType().isInstant()
                        && !stunt.getExplosiveType().damagesBlocks() && !stunt.getExplosiveType().dropsBlocks()
                        && !stunt.getExplosiveType().damagesEntities()
                        && !stunt.getExplosiveType().sphericalBlast(),
                "Stunt Explosive must be 5x TNT (20.0F), instant, and deal no block or entity damage");

        for (var explosiveHolder : ModBlocks.EXPLOSIVES) {
            var block = explosiveHolder.get();
            helper.assertTrue(
                    block.getFlammability(block.defaultBlockState(), level, BlockPos.ZERO, net.minecraft.core.Direction.UP) == 100
                            && block.getFireSpreadSpeed(block.defaultBlockState(), level, BlockPos.ZERO, net.minecraft.core.Direction.UP) == 15,
                    block.getExplosiveType().id() + " must be flammable like TNT"
            );
            helper.assertTrue(
                    ModItems.ITEMS.getEntries().stream().anyMatch(h -> h.get() == block.asItem()),
                    block.getExplosiveType().id() + " missing item registration"
            );
            var minecartItem = ModItems.explosiveMinecart(block.getExplosiveType()).get();
            helper.assertTrue(
                    minecartItem.getExplosiveType() == block.getExplosiveType(),
                    block.getExplosiveType().id() + " minecart item mismatch"
            );
        }

        // Verify priming spawns PrimedExplosiveEntity for Nuclear, Advanced Nuclear, and Thermonuclear blocks without blowing up neighboring tests
        for (var fusedExplosive : java.util.List.of(nuke, advNuke, thermo)) {
            BlockPos pos = new BlockPos(2, 2, 2);
            BlockPos powerPos = new BlockPos(2, 3, 2);
            helper.setBlock(pos, fusedExplosive);
            helper.setBlock(powerPos, Blocks.REDSTONE_BLOCK);
            var primedList = level.getEntitiesOfClass(
                    com.garube.extractiveindustries.entity.PrimedExplosiveEntity.class,
                    helper.getBounds(),
                    e -> e.getBlockState().is(fusedExplosive)
            );
            helper.assertTrue(primedList.size() == 1, "Expected 1 PrimedExplosiveEntity for " + fusedExplosive.getExplosiveType().id());
            helper.assertTrue(primedList.get(0).getFuse() == com.garube.extractiveindustries.block.ExplosiveBlock.DEFAULT_FUSE_TICKS,
                    "Expected default TNT fuse for " + fusedExplosive.getExplosiveType().id());
            net.minecraft.nbt.CompoundTag primedTag = new net.minecraft.nbt.CompoundTag();
            primedList.get(0).saveWithoutId(primedTag);
            helper.assertTrue(primedTag.getBoolean("spherical_blast"),
                    "Expected spherical_blast NBT on primed " + fusedExplosive.getExplosiveType().id());
            primedList.forEach(net.minecraft.world.entity.Entity::discard);
            helper.setBlock(powerPos, Blocks.AIR);
        }

        // Encase interior chamber in bedrock so no blast rays escape and fire cannot light a Nether Portal
        for (int x = 1; x <= 11; x++) {
            for (int y = 1; y <= 7; y++) {
                for (int z = 1; z <= 11; z++) {
                    boolean shell = x == 1 || x == 11 || y == 1 || y == 7 || z == 1 || z == 11;
                    helper.setBlock(new BlockPos(x, y, z), shell ? Blocks.BEDROCK : Blocks.AIR);
                }
            }
        }

        // Fill inner 5x3x5 with solid STONE and verify Dynamite and Mining Nuke cut right through stone with no drops
        for (var instantExplosive : java.util.List.of(dynamite, miningNuke)) {
            for (int x = 4; x <= 8; x++) {
                for (int y = 3; y <= 5; y++) {
                    for (int z = 4; z <= 8; z++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                    }
                }
            }
            helper.setBlock(new BlockPos(6, 4, 6), instantExplosive);
            helper.setBlock(new BlockPos(6, 5, 6), Blocks.REDSTONE_BLOCK);

            helper.assertTrue(helper.getBlockState(new BlockPos(6, 4, 6)).isAir(),
                    instantExplosive.getExplosiveType().id() + " must detonate instantly on redstone");
            helper.assertTrue(helper.getBlockState(new BlockPos(6, 3, 6)).isAir()
                            && helper.getBlockState(new BlockPos(4, 4, 6)).isAir()
                            && helper.getBlockState(new BlockPos(8, 4, 6)).isAir(),
                    instantExplosive.getExplosiveType().id() + " must cut cleanly through multiple blocks of solid stone");
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds());
            helper.assertTrue(drops.isEmpty(),
                    instantExplosive.getExplosiveType().id() + " must drop no blocks, found " + drops.size());
        }

        // Test Stunt Explosive: no block damage, no entity damage, keeps knockback
        helper.setBlock(new BlockPos(5, 3, 6), Blocks.STONE);
        helper.setBlock(new BlockPos(7, 3, 6), Blocks.DIRT);
        net.minecraft.world.entity.animal.Pig stuntPig =
                helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.PIG, 6.5F, 2.0F, 8.5F);
        float pigInitialHealth = stuntPig.getHealth();

        helper.setBlock(new BlockPos(6, 3, 6), stunt);
        helper.setBlock(new BlockPos(6, 4, 6), Blocks.REDSTONE_BLOCK);

        helper.assertTrue(helper.getBlockState(new BlockPos(6, 3, 6)).isAir(),
                "Stunt Explosive must detonate instantly on redstone");
        helper.assertTrue(helper.getBlockState(new BlockPos(5, 3, 6)).is(Blocks.STONE)
                        && helper.getBlockState(new BlockPos(7, 3, 6)).is(Blocks.DIRT)
                        && helper.getBlockState(new BlockPos(6, 4, 6)).is(Blocks.REDSTONE_BLOCK),
                "Stunt Explosive must not damage stone, dirt, or redstone blocks");
        helper.assertTrue(stuntPig.getHealth() == pigInitialHealth,
                "Stunt Explosive must not damage entities");
        helper.assertTrue(stuntPig.getDeltaMovement().lengthSqr() > 0.05,
                "Stunt Explosive must keep knockback on entities, got " + stuntPig.getDeltaMovement());
        helper.setBlock(new BlockPos(6, 4, 6), Blocks.AIR);
        stuntPig.discard();

        // Test Nuclear Weapon and Advanced Nuclear Weapon stone piercing, spherical diagonal symmetry, and fire spread inside bedrock chamber
        for (var sphericalCharge : java.util.List.of(nuke, advNuke)) {
            for (int x = 2; x <= 10; x++) {
                for (int y = 2; y <= 6; y++) {
                    for (int z = 2; z <= 10; z++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                    }
                }
            }
            java.util.List<BlockPos> sphericalSampleStones = java.util.List.of(
                    new BlockPos(4, 2, 6),
                    new BlockPos(5, 2, 6),
                    new BlockPos(2, 2, 6),
                    new BlockPos(10, 2, 6),
                    new BlockPos(6, 6, 6),
                    new BlockPos(3, 5, 3),
                    new BlockPos(9, 5, 3),
                    new BlockPos(3, 5, 9),
                    new BlockPos(9, 5, 9)
            );
            for (BlockPos stonePos : sphericalSampleStones) {
                helper.setBlock(stonePos, Blocks.STONE);
            }
            com.garube.extractiveindustries.block.ExplosiveBlock.detonate(
                    level, null, null,
                    helper.absolutePos(new BlockPos(6, 2, 6)).getX() + 0.5,
                    helper.absolutePos(new BlockPos(6, 2, 6)).getY() + 0.5,
                    helper.absolutePos(new BlockPos(6, 2, 6)).getZ() + 0.5,
                    sphericalCharge.getExplosiveType().radius(),
                    sphericalCharge.getExplosiveType()
            );
            for (BlockPos stonePos : sphericalSampleStones) {
                var destroyedState = helper.getBlockState(stonePos);
                helper.assertTrue(
                        destroyedState.isAir() || destroyedState.is(net.minecraft.tags.BlockTags.FIRE),
                        sphericalCharge.getExplosiveType().id() + " spherical blast must clear stone at " + stonePos + " (found " + destroyedState + ")"
                );
            }
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(1, 2, 6)).is(Blocks.BEDROCK)
                            && helper.getBlockState(new BlockPos(6, 1, 6)).is(Blocks.BEDROCK)
                            && helper.getBlockState(new BlockPos(6, 7, 6)).is(Blocks.BEDROCK),
                    sphericalCharge.getExplosiveType().id() + " must remain blocked by bedrock walls"
            );
            int fireCount = 0;
            for (int x = 2; x <= 10; x++) {
                for (int z = 2; z <= 10; z++) {
                    if (helper.getBlockState(new BlockPos(x, 2, z)).is(net.minecraft.tags.BlockTags.FIRE)) {
                        fireCount++;
                    }
                }
            }
            helper.assertTrue(fireCount > 0, sphericalCharge.getExplosiveType().id() + " must spread fire outwards on detonation");
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds())
                    .forEach(net.minecraft.world.entity.Entity::discard);

            // Clear fires before next test
            for (int x = 2; x <= 10; x++) {
                for (int z = 2; z <= 10; z++) {
                    helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR);
                }
            }
        }

        // Test all 7 minecart variants (display state, drop/pick item, NBT round-trip, activator rail behavior)
        BlockPos railPos = new BlockPos(3, 2, 3);
        helper.setBlock(railPos, Blocks.ACTIVATOR_RAIL);
        for (var type : com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType.values()) {
            var cart = new com.garube.extractiveindustries.entity.ExplosiveMinecartEntity(
                    level,
                    helper.absolutePos(railPos).getX() + 0.5,
                    helper.absolutePos(railPos).getY() + 0.0625,
                    helper.absolutePos(railPos).getZ() + 0.5,
                    type
            );
            helper.assertTrue(cart.getDefaultDisplayBlockState().is(ModBlocks.explosiveBlock(type).get()),
                    "Minecart display block mismatch for " + type.id());
            helper.assertTrue(cart.getPickResult().is(ModItems.explosiveMinecart(type).get()),
                    "Minecart pick/drop item mismatch for " + type.id());
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            cart.saveWithoutId(tag);
            var reloaded = new com.garube.extractiveindustries.entity.ExplosiveMinecartEntity(
                    com.garube.extractiveindustries.registry.ModEntities.EXPLOSIVE_MINECART.get(), level);
            reloaded.load(tag);
            helper.assertTrue(reloaded.getExplosiveType() == type,
                    "Minecart NBT round-trip mismatch for " + type.id());
        }

        // Test instant minecart activation (Stunt Explosive Minecart keeps stone intact and removes cart)
        helper.setBlock(new BlockPos(4, 2, 3), Blocks.STONE);
        var stuntCart = new com.garube.extractiveindustries.entity.ExplosiveMinecartEntity(
                level,
                helper.absolutePos(railPos).getX() + 0.5,
                helper.absolutePos(railPos).getY() + 0.0625,
                helper.absolutePos(railPos).getZ() + 0.5,
                com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType.STUNT_EXPLOSIVE
        );
        level.addFreshEntity(stuntCart);
        stuntCart.activateMinecart(railPos.getX(), railPos.getY(), railPos.getZ(), true);
        helper.assertTrue(stuntCart.isRemoved(), "Instant Stunt Explosive minecart must detonate and discard on powered activator rail");
        helper.assertTrue(helper.getBlockState(new BlockPos(4, 2, 3)).is(Blocks.STONE),
                "Stunt Explosive minecart must not break stone");
        helper.setBlock(railPos, Blocks.AIR);
        helper.setBlock(new BlockPos(4, 2, 3), Blocks.AIR);

        // Test fused block-dropping detonation with Nitroglycerin inside the same obsidian chamber
        for (int x = 5; x <= 7; x++) {
            for (int y = 3; y <= 5; y++) {
                for (int z = 5; z <= 7; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.DIRT);
                }
            }
        }
        helper.setBlock(new BlockPos(6, 4, 6), nitro);
        helper.setBlock(new BlockPos(6, 5, 6), Blocks.REDSTONE_BLOCK);
        helper.assertEntityPresent(com.garube.extractiveindustries.registry.ModEntities.PRIMED_EXPLOSIVE.get());

        helper.runAfterDelay(85, () -> {
            helper.assertEntityNotPresent(com.garube.extractiveindustries.registry.ModEntities.PRIMED_EXPLOSIVE.get());
            helper.assertTrue(helper.getBlockState(new BlockPos(6, 3, 6)).isAir(),
                    "Nitroglycerin must destroy surrounding dirt after fuse expires");
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, helper.getBounds());
            helper.assertTrue(!drops.isEmpty(), "Nitroglycerin must drop destroyed blocks normally");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 260)
    public static void kilnAndCharcoalFurnaceMultiblocksOperateWithDualInputsAndOutputs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        var kilnBlock = ModBlocks.KILN.get();
        var charcoalBlock = ModBlocks.CHARCOAL_FURNACE.get();
        helper.assertTrue(
                kilnBlock.getMachineType().dualInput()
                        && kilnBlock.getMachineType().dualOutput()
                        && kilnBlock.getMachineType().casingBlock() == Blocks.TERRACOTTA
                        && kilnBlock.getMachineType().height() == 4,
                "Kiln must be 3x3x4 with Terracotta casing and support 2 inputs and 2 outputs"
        );
        helper.assertTrue(
                charcoalBlock.getMachineType().dualInput()
                        && charcoalBlock.getMachineType().dualOutput()
                        && charcoalBlock.getMachineType().casingBlock() == ModBlocks.FIREBRICK.get()
                        && charcoalBlock.getMachineType().height() == 3,
                "Charcoal Furnace must be 3x3x3 with Firebrick Block casing and support 2 inputs and 2 outputs"
        );
        helper.assertTrue(
                kilnBlock.defaultBlockState().is(com.garube.extractiveindustries.registry.ModTags.Blocks.MACHINE)
                        && charcoalBlock.defaultBlockState().is(com.garube.extractiveindustries.registry.ModTags.Blocks.MACHINE)
                        && ModItems.KILN.get().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.MACHINE)
                        && ModItems.CHARCOAL_FURNACE.get().getDefaultInstance().is(com.garube.extractiveindustries.registry.ModTags.Items.MACHINE),
                "Kiln and Charcoal Furnace must have machine tags"
        );
        helper.assertTrue(
                com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.KILN.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.MACHINES
                        && com.garube.extractiveindustries.registry.ModCreativeTabs.classify(ModItems.CHARCOAL_FURNACE.get().getDefaultInstance())
                        == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.MACHINES,
                "Kiln and Charcoal Furnace must belong to MACHINES creative tab"
        );

        // Verify Kiln controller recipe uses Terracotta + Furnace + Bricks
        var kilnRecipeInput = net.minecraft.world.item.crafting.CraftingInput.of(
                3, 3,
                java.util.List.of(
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FURNACE),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICKS),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TERRACOTTA)
                )
        );
        var kilnCraftRecipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, kilnRecipeInput, level);
        helper.assertTrue(
                kilnCraftRecipe.isPresent()
                        && kilnCraftRecipe.get().value().assemble(kilnRecipeInput, level.registryAccess()).is(ModItems.KILN.get()),
                "Expected Terracotta + Furnace + Bricks crafting recipe for Kiln"
        );

        // Build 3x3x4 Terracotta Kiln at controller (3, 2, 2) facing NORTH (cube z=2..4, y=1..4)
        BlockPos kilnPos = new BlockPos(3, 2, 2);
        buildMultiblock(helper, kilnPos, kilnBlock);
        // Build 3x3x3 Firebrick Charcoal Furnace at controller (9, 2, 2) facing NORTH (cube z=2..4, y=1..3)
        BlockPos charcoalPos = new BlockPos(9, 2, 2);
        buildMultiblock(helper, charcoalPos, charcoalBlock);

        var kilnBe = (com.garube.extractiveindustries.block.MultiblockMachineBlockEntity) helper.getBlockEntity(kilnPos);
        var charcoalBe = (com.garube.extractiveindustries.block.MultiblockMachineBlockEntity) helper.getBlockEntity(charcoalPos);

        // Verify non-empty center prevents formation for both 3x3x4 Kiln and 3x3x3 Charcoal Furnace
        BlockPos kilnUpperCenter = new BlockPos(3, 3, 3);
        BlockPos charcoalCenter = new BlockPos(9, 2, 3);
        helper.setBlock(kilnUpperCenter, Blocks.TERRACOTTA);
        helper.setBlock(charcoalCenter, ModBlocks.FIREBRICK.get());
        kilnBe.refreshFormation(level);
        charcoalBe.refreshFormation(level);
        helper.assertFalse(kilnBe.isFormed(), "Kiln must not form when its hollow center contains blocks");
        helper.assertFalse(charcoalBe.isFormed(), "Charcoal Furnace must not form when its hollow center contains blocks");

        helper.setBlock(kilnUpperCenter, Blocks.AIR);
        helper.setBlock(charcoalCenter, Blocks.AIR);
        kilnBe.refreshFormation(level);
        charcoalBe.refreshFormation(level);
        helper.assertTrue(kilnBe.isFormed(), "Kiln 3x3x4 terracotta structure with hollow center must form");
        helper.assertTrue(charcoalBe.isFormed(), "Charcoal Furnace 3x3x3 firebrick structure with hollow center must form");

        var kilnCap = level.getCapability(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(kilnPos),
                net.minecraft.core.Direction.NORTH
        );
        var charcoalCap = level.getCapability(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(charcoalPos),
                net.minecraft.core.Direction.NORTH
        );
        helper.assertTrue(kilnCap != null && charcoalCap != null, "Expected ItemHandler capabilities on both multiblocks");
        helper.assertTrue(
                !kilnCap.isItemValid(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICK))
                        && !kilnCap.isItemValid(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICK))
                        && !kilnCap.isItemValid(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SAND))
                        && kilnCap.isItemValid(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL)),
                "Expected output slots to reject items and fuel slot to accept only solid fuel"
        );

        // Verify 5-slot menu layout + stillValid for Kiln
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "multiblock-test");
        var player = new net.minecraft.server.level.ServerPlayer(
                level.getServer(), level, profile, net.minecraft.server.level.ClientInformation.createDefault()
        );
        var absKiln = helper.absolutePos(kilnPos);
        player.setPos(absKiln.getX() + 0.5, absKiln.getY(), absKiln.getZ() + 0.5);
        var kilnMenu = (com.garube.extractiveindustries.menu.MultiblockMachineMenu) kilnBe.createMenu(1, player.getInventory(), player);
        helper.assertTrue(kilnMenu != null && kilnMenu.stillValid(player), "Expected valid Kiln MultiblockMachineMenu");
        helper.assertTrue(kilnMenu.slots.size() == 41, "Expected 5 machine slots + 36 player slots (41 total), got " + kilnMenu.slots.size());

        // Queue Kiln 2-input -> 2-output recipe: Sand + Limestone -> 2 Glass + 1 Calcium Oxide Tiny Dust
        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_A, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SAND, 1));
        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_B, new net.minecraft.world.item.ItemStack(ModItems.LIMESTONE.get(), 1));
        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 2));

        // Queue Charcoal Furnace 2-input -> 2-output recipe: Oak Log + Tar Sand -> 3 Charcoal + 1 Coal
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_A, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, 1));
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_B, new net.minecraft.world.item.ItemStack(ModItems.TAR_SAND.get(), 1));
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 2));

        var calciumOxideTiny = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("calcium_oxide")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST).asItem();
        helper.runAfterDelay(220, () -> {
            var kilnOutA = kilnBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A);
            var kilnOutB = kilnBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B);
            helper.assertTrue(
                    kilnOutA.is(net.minecraft.world.item.Items.GLASS) && kilnOutA.getCount() == 2
                            && kilnOutB.is(calciumOxideTiny) && kilnOutB.getCount() == 1,
                    "Expected Kiln outputs (2 Glass, 1 Calcium Oxide Tiny Dust), got A=" + kilnOutA + ", B=" + kilnOutB
            );

            var charcoalOutA = charcoalBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A);
            var charcoalOutB = charcoalBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B);
            helper.assertTrue(
                    charcoalOutA.is(net.minecraft.world.item.Items.CHARCOAL) && charcoalOutA.getCount() == 3
                            && charcoalOutB.is(net.minecraft.world.item.Items.COAL) && charcoalOutB.getCount() == 1,
                    "Expected Charcoal Furnace outputs (3 Charcoal, 1 Coal), got A=" + charcoalOutA + ", B=" + charcoalOutB
            );

            // Verify quickMoveStack extracts from SLOT_OUTPUT_B into player inventory
            var moved = kilnMenu.quickMoveStack(player, com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B);
            helper.assertTrue(moved.is(calciumOxideTiny), "Expected shift-click on SLOT_OUTPUT_B to extract item");
            helper.assertTrue(
                    kilnBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B).isEmpty(),
                    "Expected SLOT_OUTPUT_B empty after quickMoveStack"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 280)
    public static void kilnAndCharcoalFurnaceRequireCompleteStructureAndSupportSpillover(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos kilnPos = new BlockPos(3, 2, 2);
        buildMultiblock(helper, kilnPos, ModBlocks.KILN.get());
        // Break one top-layer terracotta corner (height +2 -> y=4) to verify incomplete 3x3x4 structure halts operation
        BlockPos missingCorner = new BlockPos(4, 4, 4);
        helper.setBlock(missingCorner, Blocks.AIR);

        var kilnBe = (com.garube.extractiveindustries.block.MultiblockMachineBlockEntity) helper.getBlockEntity(kilnPos);
        kilnBe.refreshFormation(level);
        helper.assertFalse(kilnBe.isFormed(), "Kiln must not form when a Terracotta block is missing");

        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_A, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICKS, 1));
        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_B, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CLAY, 1));
        kilnBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COAL, 2));

        // Build complete Charcoal Furnace at (9, 2, 2) and run 2x Oak Log -> 4 Charcoal + 2 Potassium Carbonate Tiny Dust
        BlockPos charcoalPos = new BlockPos(9, 2, 2);
        buildMultiblock(helper, charcoalPos, ModBlocks.CHARCOAL_FURNACE.get());
        var charcoalBe = (com.garube.extractiveindustries.block.MultiblockMachineBlockEntity) helper.getBlockEntity(charcoalPos);
        charcoalBe.refreshFormation(level);
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_A, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, 1));
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_INPUT_B, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_LOG, 1));
        charcoalBe.getInventory().setStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_FUEL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHARCOAL, 2));

        var potashTiny = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("potassium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.TINY_DUST).asItem();

        helper.runAfterDelay(25, () -> {
            helper.assertTrue(
                    kilnBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A).isEmpty(),
                    "Incomplete Kiln must not process items"
            );
            // Restore corner so Kiln starts firing 2-input Bricks + Clay -> 2 Firebrick Block (200 ticks)
            helper.setBlock(missingCorner, Blocks.TERRACOTTA);
            kilnBe.refreshFormation(level);
            helper.assertTrue(kilnBe.isFormed(), "Kiln must form once missing Terracotta block is placed");
        });

        helper.runAfterDelay(245, () -> {
            var kilnOutA = kilnBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A);
            helper.assertTrue(
                    kilnOutA.is(ModItems.FIREBRICK.get()) && kilnOutA.getCount() == 2,
                    "Expected Kiln 2-input firing recipe (Bricks + Clay) to produce 2 Firebrick Block, got " + kilnOutA
            );

            var charcoalOutA = charcoalBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_A);
            var charcoalOutB = charcoalBe.getInventory().getStackInSlot(com.garube.extractiveindustries.block.MultiblockMachineBlockEntity.SLOT_OUTPUT_B);
            helper.assertTrue(
                    charcoalOutA.is(net.minecraft.world.item.Items.CHARCOAL) && charcoalOutA.getCount() == 4
                            && charcoalOutB.is(potashTiny) && charcoalOutB.getCount() == 2,
                    "Expected Charcoal Furnace 2-log recipe to produce 4 Charcoal + 2 Potassium Carbonate Tiny Dust, got A="
                            + charcoalOutA + ", B=" + charcoalOutB
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void guidebookRegistrationRecipeAndFirstJoinGrant(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var guidebookItem = ModItems.GUIDEBOOK.get();
        helper.assertTrue(
                guidebookItem.getDefaultInstance().getMaxStackSize() == 1,
                "Guidebook must have max stack size 1"
        );
        helper.assertTrue(
                "Resource Extraction and You".equals(net.minecraft.network.chat.Component.translatable(guidebookItem.getDescriptionId()).getString()),
                "Expected guidebook display name 'Resource Extraction and You', got '"
                        + net.minecraft.network.chat.Component.translatable(guidebookItem.getDescriptionId()).getString() + "'"
        );
        helper.assertTrue(
                com.garube.extractiveindustries.compat.guideme.EiGuideCompat.isLoaded()
                        && com.garube.extractiveindustries.compat.guideme.EiGuideCompat.isGuideRegistered(),
                "Expected GuideME guide extractiveindustries:guide to be registered"
        );
        helper.assertTrue(
                ExtractiveIndustries.class.getClassLoader().getResource("assets/extractiveindustries/guidebook/index.md") != null,
                "Missing guidebook index.md asset"
        );

        var ironDust = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem();
        var craftingInput = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(
                        new net.minecraft.world.item.ItemStack(ironDust),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK)
                )
        );
        var recipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, craftingInput, level);
        helper.assertTrue(
                recipe.isPresent()
                        && recipe.get().value().assemble(craftingInput, level.registryAccess()).is(guidebookItem),
                "Expected Iron Dust + Book shapeless recipe to craft Resource Extraction and You"
        );

        var ironChlorideDust = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron_chloride")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem();
        var saltInput = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(
                        new net.minecraft.world.item.ItemStack(ironChlorideDust),
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK)
                )
        );
        helper.assertFalse(
                level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, saltInput, level).isPresent(),
                "Iron Chloride Dust + Book must not craft Resource Extraction and You"
        );

        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "guidebook-test");
        var player = new net.minecraft.server.level.ServerPlayer(
                level.getServer(), level, profile, net.minecraft.server.level.ClientInformation.createDefault()
        );
        boolean firstJoin = com.garube.extractiveindustries.guidebook.GuidebookEvents.giveGuidebookIfFirstJoin(player);
        helper.assertTrue(firstJoin, "First world login must grant the guidebook");
        helper.assertTrue(
                player.getInventory().countItem(guidebookItem) == 1,
                "Expected exactly 1 guidebook in player inventory after first login"
        );
        helper.assertTrue(
                com.garube.extractiveindustries.guidebook.GuidebookSavedData.get(level.getServer())
                        .hasPlayerReceivedGuidebook(player),
                "GuidebookSavedData must record player UUID after first login"
        );

        boolean secondJoin = com.garube.extractiveindustries.guidebook.GuidebookEvents.giveGuidebookIfFirstJoin(player);
        helper.assertFalse(secondJoin, "Second world login must not grant a duplicate guidebook");
        helper.assertTrue(
                player.getInventory().countItem(guidebookItem) == 1,
                "Expected guidebook count to remain 1 after second login"
        );
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void hammersPulverizeOresAndConsumeDurability(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        var stone = ModItems.STONE_HAMMER.get().getDefaultInstance();
        var bronze = ModItems.BRONZE_HAMMER.get().getDefaultInstance();
        var iron = ModItems.IRON_HAMMER.get().getDefaultInstance();
        var steel = ModItems.STEEL_HAMMER.get().getDefaultInstance();

        helper.assertTrue(stone.getMaxDamage() == 64 && stone.getMaxStackSize() == 1, "Stone Hammer durability must be 64");
        helper.assertTrue(bronze.getMaxDamage() == 128 && bronze.getMaxStackSize() == 1, "Bronze Hammer durability must be 128");
        helper.assertTrue(iron.getMaxDamage() == 256 && iron.getMaxStackSize() == 1, "Iron Hammer durability must be 256");
        helper.assertTrue(steel.getMaxDamage() == 512 && steel.getMaxStackSize() == 1, "Steel Hammer durability must be 512");

        for (var hammer : ModItems.HAMMERS) {
            var stack = hammer.get().getDefaultInstance();
            helper.assertTrue(
                    stack.is(com.garube.extractiveindustries.registry.ModTags.Items.HAMMERS),
                    "Hammer missing extractiveindustries:hammers tag: " + hammer.getId()
            );
            helper.assertTrue(
                    com.garube.extractiveindustries.registry.ModCreativeTabs.classify(stack)
                            == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.MACHINES,
                    "Hammer must classify into MACHINES creative tab: " + hammer.getId()
            );
        }

        // Verify hammer crafting recipes
        assertHammerCrafted(helper, level, net.minecraft.world.item.Items.COBBLESTONE, ModItems.STONE_HAMMER.get());
        assertHammerCrafted(helper, level, ModItems.BRONZE_INGOT.get(), ModItems.BRONZE_HAMMER.get());
        assertHammerCrafted(helper, level, net.minecraft.world.item.Items.IRON_INGOT, ModItems.IRON_HAMMER.get());
        var steelIngots = net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(
                net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"))
        );
        if (steelIngots.isPresent() && steelIngots.get().size() > 0) {
            assertHammerCrafted(helper, level, steelIngots.get().get(0).value(), ModItems.STEEL_HAMMER.get());
        }

        // Verify every ModMineralOres ore, deepslate ore, and raw material crafts into its pulverized output
        int hammerIdx = 0;
        for (var ore : com.garube.extractiveindustries.registry.ModMineralOres.values()) {
            var pulverized = ore.pulverizedItem();
            if (pulverized == null) {
                continue;
            }
            var hammerItem = ModItems.HAMMERS.get(hammerIdx % ModItems.HAMMERS.size()).get();
            hammerIdx++;
            assertPulverizeRecipe(helper, level, hammerItem.getDefaultInstance(), new net.minecraft.world.item.ItemStack(ModItems.mineralItem(ore.oreBlock()).get()), pulverized);
            assertPulverizeRecipe(helper, level, hammerItem.getDefaultInstance(), new net.minecraft.world.item.ItemStack(ModItems.mineralItem(ore.deepslateOreBlock()).get()), pulverized);
            if (ore.rawItem() != null) {
                assertPulverizeRecipe(helper, level, hammerItem.getDefaultInstance(), new net.minecraft.world.item.ItemStack(ore.rawItem()), pulverized);
            }
        }

        // Verify vanilla Copper, Iron, and Gold ores/deepslate ores/raw materials
        assertPulverizeRecipe(helper, level, stone.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COPPER_ORE), ModItems.PULVERIZED_CHALCOCITE.get());
        assertPulverizeRecipe(helper, level, bronze.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DEEPSLATE_COPPER_ORE), ModItems.PULVERIZED_CHALCOCITE.get());
        assertPulverizeRecipe(helper, level, iron.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_COPPER), ModItems.PULVERIZED_CHALCOCITE.get());
        assertPulverizeRecipe(helper, level, steel.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_ORE), ModItems.PULVERIZED_HEMATITE.get());
        assertPulverizeRecipe(helper, level, stone.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DEEPSLATE_IRON_ORE), ModItems.PULVERIZED_HEMATITE.get());
        assertPulverizeRecipe(helper, level, bronze.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON), ModItems.PULVERIZED_HEMATITE.get());
        assertPulverizeRecipe(helper, level, iron.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_ORE), ModItems.PULVERIZED_GOLD.get());
        assertPulverizeRecipe(helper, level, steel.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DEEPSLATE_GOLD_ORE), ModItems.PULVERIZED_GOLD.get());
        assertPulverizeRecipe(helper, level, stone.copy(), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_GOLD), ModItems.PULVERIZED_GOLD.get());

        // Verify durability loss: 0 -> 1 on craft, and breaks cleanly on final durability point (63 -> EMPTY)
        var freshHammer = ModItems.STONE_HAMMER.get().getDefaultInstance();
        var freshInput = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(freshHammer, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON))
        );
        var freshRecipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, freshInput, level)
                .orElseThrow();
        var freshRemaining = freshRecipe.value().getRemainingItems(freshInput);
        helper.assertTrue(
                freshRemaining.get(0).is(ModItems.STONE_HAMMER.get()) && freshRemaining.get(0).getDamageValue() == 1,
                "Expected hammer remaining item to lose 1 durability (damage=1), got " + freshRemaining.get(0)
        );
        helper.assertTrue(freshRemaining.get(1).isEmpty(), "Expected raw ore slot to have no remainder");

        var nearlyBrokenHammer = ModItems.STONE_HAMMER.get().getDefaultInstance();
        nearlyBrokenHammer.setDamageValue(63);
        var breakInput = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(nearlyBrokenHammer, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON))
        );
        var breakRecipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, breakInput, level)
                .orElseThrow();
        helper.assertTrue(
                breakRecipe.value().assemble(breakInput, level.registryAccess()).is(ModItems.PULVERIZED_HEMATITE.get()),
                "Damaged hammer with 1 durability left must still craft pulverized item"
        );
        var breakRemaining = breakRecipe.value().getRemainingItems(breakInput);
        helper.assertTrue(
                breakRemaining.get(0).isEmpty(),
                "Expected hammer with 1 durability left to break on craft, got " + breakRemaining.get(0)
        );

        // Verify two damaged hammers do not combine via RepairItemRecipe (no duplication exploit)
        var damagedA = ModItems.STONE_HAMMER.get().getDefaultInstance();
        damagedA.setDamageValue(10);
        var damagedB = ModItems.STONE_HAMMER.get().getDefaultInstance();
        damagedB.setDamageValue(20);
        var repairInput = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(damagedA, damagedB)
        );
        helper.assertFalse(
                level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, repairInput, level).isPresent(),
                "Two damaged hammers must not combine via RepairItemRecipe"
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void chemicalPropertiesAndShiftTooltips(GameTestHelper helper) {
        // Every registered MaterialRegistry material (all 17 metals + all salts) must define formula, molar mass, and formal charge
        for (var material : com.garube.extractiveindustries.materials.MaterialRegistry.getMaterials().values()) {
            helper.assertTrue(
                    material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_FORMULA) != null
                            && material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.MOLAR_MASS) != null
                            && material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.FORMAL_CHARGE) != null,
                    material.name + " must define CHEMICAL_FORMULA, MOLAR_MASS, and FORMAL_CHARGE"
            );
        }

        // Verify representative metal properties from CSV
        assertMaterialChemistry(helper, "iron", "Fe", 55.85, 0);
        assertMaterialChemistry(helper, "copper", "Cu", 63.55, 0);
        assertMaterialChemistry(helper, "gold", "Au", 196.97, 0);
        assertMaterialChemistry(helper, "aluminum", "Al", 26.98, 0);
        assertMaterialChemistry(helper, "lead", "Pb", 207.2, 0);
        assertMaterialChemistry(helper, "uranium", "U", 238.03, 0);

        // Verify computed balanced salt stoichiometries, molar masses, and neutral charges
        assertMaterialChemistry(helper, "sodium_chloride", "NaCl", 58.44, 0);
        assertMaterialChemistry(helper, "calcium_carbonate", "CaCO₃", 100.09, 0);
        assertMaterialChemistry(helper, "calcium_chloride", "CaCl₂", 110.98, 0);
        assertMaterialChemistry(helper, "ammonium_sulfate", "(NH₄)₂SO₄", 132.14, 0);
        assertMaterialChemistry(helper, "aluminum_oxide", "Al₂O₃", 101.96, 0);
        assertMaterialChemistry(helper, "copper_sulfate", "CuSO₄", 159.61, 0);

        // Salts: chemical name always visible; Formula / Molar Mass hidden unless Shift is held (neutral charge omitted)
        var naclDust = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("sodium_chloride")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance();
        assertShiftTooltips(
                helper,
                naclDust,
                java.util.List.of("Sodium Chloride"),
                java.util.List.of("Sodium Chloride", "Formula: NaCl", "Molar Mass: 58.44 g/mol")
        );

        // Mod metals: hidden by default, shown on Shift
        var ironDust = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance();
        assertShiftTooltips(
                helper,
                ironDust,
                java.util.List.of(),
                java.util.List.of("Formula: Fe", "Molar Mass: 55.85 g/mol")
        );

        // Vanilla metal items mapped via MaterialItemPart.external(...)
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT),
                java.util.List.of(),
                java.util.List.of("Formula: Fe", "Molar Mass: 55.85 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_INGOT),
                java.util.List.of(),
                java.util.List.of("Formula: Au", "Molar Mass: 196.97 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COPPER_INGOT),
                java.util.List.of(),
                java.util.List.of("Formula: Cu", "Molar Mass: 63.55 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_BLOCK),
                java.util.List.of(),
                java.util.List.of("Formula: Fe", "Molar Mass: 55.85 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET),
                java.util.List.of(),
                java.util.List.of("Formula: Au", "Molar Mass: 196.97 g/mol")
        );

        // Vanilla ores/minerals: keep existing always-visible mineral name, reveal details on Shift
        // Pure quartz retains molar mass; ores omit molar mass
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.QUARTZ),
                java.util.List.of("Silicon Dioxide"),
                java.util.List.of("Silicon Dioxide", "Formula: SiO₂", "Molar Mass: 60.08 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHER_QUARTZ_ORE),
                java.util.List.of("Silicon Dioxide"),
                java.util.List.of("Silicon Dioxide", "Formula: SiO₂")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON),
                java.util.List.of("Iron Oxide"),
                java.util.List.of("Iron Oxide", "Formula: Fe₂O₃")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_COPPER),
                java.util.List.of("Copper Sulfide"),
                java.util.List.of("Copper Sulfide", "Formula: Cu₂S")
        );

        // Legacy ModMineralBlocks & ModMineralOres
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(ModItems.mineralItem(com.garube.extractiveindustries.registry.ModMineralBlocks.LIMESTONE).get()),
                java.util.List.of("Calcium Carbonate"),
                java.util.List.of("Calcium Carbonate", "Formula: CaCO₃", "Molar Mass: 100.09 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(ModItems.mineralItem(com.garube.extractiveindustries.registry.ModMineralBlocks.GALENA_ORE).get()),
                java.util.List.of("Lead Sulfide"),
                java.util.List.of("Lead Sulfide", "Formula: PbS")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(com.garube.extractiveindustries.registry.ModMineralOres.GALENA.rawItem()),
                java.util.List.of("Lead Sulfide"),
                java.util.List.of("Lead Sulfide", "Formula: PbS")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(ModItems.mineralItem(com.garube.extractiveindustries.registry.ModMineralBlocks.CRYOLITE_ORE).get()),
                java.util.List.of("Sodium Hexafluoroaluminate"),
                java.util.List.of("Sodium Hexafluoroaluminate", "Formula: Na₃AlF₆")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(ModItems.mineralItem(com.garube.extractiveindustries.registry.ModMineralBlocks.RUBY_ORE).get()),
                java.util.List.of(),
                java.util.List.of("Formula: Al₂O₃")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(com.garube.extractiveindustries.registry.ModMineralOres.RUBY.gemItem()),
                java.util.List.of(),
                java.util.List.of("Formula: Al₂O₃", "Molar Mass: 101.96 g/mol")
        );
        assertShiftTooltips(
                helper,
                new net.minecraft.world.item.ItemStack(ModItems.mineralItem(com.garube.extractiveindustries.registry.ModMineralBlocks.PENTLANDITE_ORE).get()),
                java.util.List.of("Nickel Sulfide / Iron Sulfide"),
                java.util.List.of("Nickel Sulfide / Iron Sulfide", "Formula: (Fe,Ni)₉S₈")
        );

        // Nonzero formal charges must still display on Shift, while 0 is omitted
        java.util.List<net.minecraft.network.chat.Component> positiveChargeLines = new java.util.ArrayList<>();
        com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalDetails(
                new com.garube.extractiveindustries.block.ChemicalTooltips.ChemicalInfo("Fe²⁺", 55.85, 2),
                positiveChargeLines
        );
        helper.assertTrue(
                java.util.List.of("Formula: Fe²⁺", "Molar Mass: 55.85 g/mol", "Formal Charge: +2")
                        .equals(positiveChargeLines.stream().map(net.minecraft.network.chat.Component::getString).toList()),
                "Expected positive formal charge tooltip line, got " + positiveChargeLines
        );

        java.util.List<net.minecraft.network.chat.Component> negativeChargeLines = new java.util.ArrayList<>();
        com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalDetails(
                new com.garube.extractiveindustries.block.ChemicalTooltips.ChemicalInfo("Cl⁻", 35.45, -1),
                negativeChargeLines
        );
        helper.assertTrue(
                java.util.List.of("Formula: Cl⁻", "Molar Mass: 35.45 g/mol", "Formal Charge: -1")
                        .equals(negativeChargeLines.stream().map(net.minecraft.network.chat.Component::getString).toList()),
                "Expected negative formal charge tooltip line, got " + negativeChargeLines
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void toolAndArmorSetsAndRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        var bronze = com.garube.extractiveindustries.materials.MaterialRegistry.getToolAndArmorSet("bronze");
        var steel = com.garube.extractiveindustries.materials.MaterialRegistry.getToolAndArmorSet("steel");
        var titanium = com.garube.extractiveindustries.materials.MaterialRegistry.getToolAndArmorSet("titanium");
        var tungsten = com.garube.extractiveindustries.materials.MaterialRegistry.getToolAndArmorSet("tungsten");

        net.minecraft.world.item.Item titaniumIngot = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("titanium")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem();
        net.minecraft.world.item.Item tungstenIngot = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("tungsten")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.INGOT).asItem();
        var steelTagItems = net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(
                net.minecraft.tags.ItemTags.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"))
        );
        net.minecraft.world.item.Item steelIngot = steelTagItems.isPresent() && steelTagItems.get().size() > 0
                ? steelTagItems.get().get(0).value()
                : null;

        assertEquipmentSet(
                helper, level, bronze, ModItems.BRONZE_INGOT.get(),
                200, 5.5F, 1.5F, 16, net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL,
                12, new int[]{2, 5, 4, 2}, 14, 0.0F, 0.0F
        );
        assertEquipmentSet(
                helper, level, steel, steelIngot,
                512, 7.0F, 2.5F, 14, net.minecraft.tags.BlockTags.INCORRECT_FOR_IRON_TOOL,
                22, new int[]{2, 7, 5, 2}, 12, 1.0F, 0.0F
        );
        assertEquipmentSet(
                helper, level, titanium, titaniumIngot,
                1650, 8.5F, 3.5F, 14, net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL,
                34, new int[]{3, 8, 6, 3}, 14, 2.5F, 0.05F
        );
        assertEquipmentSet(
                helper, level, tungsten, tungstenIngot,
                2200, 9.0F, 4.0F, 12, net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
                40, new int[]{3, 8, 6, 3}, 12, 3.5F, 0.15F
        );

        // Equipment with handles/non-pure assemblies should not misreport pure-chemical tooltips
        assertShiftTooltips(
                helper,
                titanium.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.PICKAXE).getDefaultInstance(),
                java.util.List.of(),
                java.util.List.of()
        );

        helper.succeed();
    }

    private static void assertEquipmentSet(
            GameTestHelper helper,
            ServerLevel level,
            com.garube.extractiveindustries.materials.ToolAndArmorSet set,
            @org.jetbrains.annotations.Nullable net.minecraft.world.item.Item repairIngot,
            int expectedToolDurability,
            float expectedMiningSpeed,
            float expectedDamageBonus,
            int expectedToolEnchantability,
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> expectedIncorrectTag,
            int expectedArmorMult,
            int[] expectedDefense,
            int expectedArmorEnchantability,
            float expectedToughness,
            float expectedKnockbackResistance
    ) {
        helper.assertTrue(set.hasTools() && set.hasArmor(), set.id() + " must enable both tools and armor");
        var tier = set.tier();
        helper.assertTrue(tier != null, set.id() + " missing Tier");
        helper.assertTrue(
                tier.getUses() == expectedToolDurability
                        && Math.abs(tier.getSpeed() - expectedMiningSpeed) < 0.001F
                        && Math.abs(tier.getAttackDamageBonus() - expectedDamageBonus) < 0.001F
                        && tier.getEnchantmentValue() == expectedToolEnchantability
                        && tier.getIncorrectBlocksForDrops().equals(expectedIncorrectTag),
                "Unexpected tier stats on " + set.id()
        );

        var armorMatHolder = set.armorMaterial();
        helper.assertTrue(armorMatHolder != null && armorMatHolder.isBound(), set.id() + " ArmorMaterial must be bound");
        var armorMat = armorMatHolder.get();
        helper.assertTrue(
                armorMat.defense().get(net.minecraft.world.item.ArmorItem.Type.HELMET) == expectedDefense[0]
                        && armorMat.defense().get(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE) == expectedDefense[1]
                        && armorMat.defense().get(net.minecraft.world.item.ArmorItem.Type.LEGGINGS) == expectedDefense[2]
                        && armorMat.defense().get(net.minecraft.world.item.ArmorItem.Type.BOOTS) == expectedDefense[3]
                        && armorMat.enchantmentValue() == expectedArmorEnchantability
                        && Math.abs(armorMat.toughness() - expectedToughness) < 0.001F
                        && Math.abs(armorMat.knockbackResistance() - expectedKnockbackResistance) < 0.001F,
                "Unexpected armor stats on " + set.id()
        );
        helper.assertTrue(
                !armorMat.layers().isEmpty()
                        && armorMat.layers().get(0).texture(false).equals(
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        com.garube.extractiveindustries.ExtractiveIndustries.MODID,
                                        "textures/models/armor/" + set.id() + "_layer_1.png"
                                ))
                        && armorMat.layers().get(0).texture(true).equals(
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                        com.garube.extractiveindustries.ExtractiveIndustries.MODID,
                                        "textures/models/armor/" + set.id() + "_layer_2.png"
                                )),
                "Unexpected armor layer textures on " + set.id()
        );

        for (var piece : com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.values()) {
            var item = set.getPiece(piece);
            var stack = item.getDefaultInstance();
            helper.assertTrue(
                    com.garube.extractiveindustries.registry.ModCreativeTabs.classify(stack)
                            == com.garube.extractiveindustries.registry.ModCreativeTabs.TabCategory.MACHINES,
                    "Equipment item must route to MACHINES creative tab: " + item
            );
            if (piece.isTool()) {
                helper.assertTrue(stack.getMaxDamage() == expectedToolDurability,
                        "Unexpected tool durability on " + item + ": " + stack.getMaxDamage());
                helper.assertTrue(stack.is(net.neoforged.neoforge.common.Tags.Items.TOOLS),
                        item + " missing c:tools tag");
            } else {
                var armorType = switch (piece) {
                    case HELMET -> net.minecraft.world.item.ArmorItem.Type.HELMET;
                    case CHESTPLATE -> net.minecraft.world.item.ArmorItem.Type.CHESTPLATE;
                    case LEGGINGS -> net.minecraft.world.item.ArmorItem.Type.LEGGINGS;
                    case BOOTS -> net.minecraft.world.item.ArmorItem.Type.BOOTS;
                    default -> throw new IllegalStateException("Unexpected armor piece: " + piece);
                };
                helper.assertTrue(stack.getMaxDamage() == armorType.getDurability(expectedArmorMult),
                        "Unexpected armor durability on " + item + ": " + stack.getMaxDamage());
                helper.assertTrue(stack.is(net.neoforged.neoforge.common.Tags.Items.ARMORS)
                                && stack.is(net.minecraft.tags.ItemTags.TRIMMABLE_ARMOR),
                        item + " missing armor/trimmable tags");
            }
            net.minecraft.tags.TagKey<net.minecraft.world.item.Item> pieceTag = switch (piece) {
                case SWORD -> net.minecraft.tags.ItemTags.SWORDS;
                case PICKAXE -> net.minecraft.tags.ItemTags.PICKAXES;
                case AXE -> net.minecraft.tags.ItemTags.AXES;
                case SHOVEL -> net.minecraft.tags.ItemTags.SHOVELS;
                case HOE -> net.minecraft.tags.ItemTags.HOES;
                case HELMET -> net.minecraft.tags.ItemTags.HEAD_ARMOR;
                case CHESTPLATE -> net.minecraft.tags.ItemTags.CHEST_ARMOR;
                case LEGGINGS -> net.minecraft.tags.ItemTags.LEG_ARMOR;
                case BOOTS -> net.minecraft.tags.ItemTags.FOOT_ARMOR;
            };
            helper.assertTrue(stack.is(pieceTag), item + " missing vanilla tag " + pieceTag.location());
            if (repairIngot != null) {
                if (piece.isTool()) {
                    helper.assertTrue(
                            ((net.minecraft.world.item.TieredItem) item).isValidRepairItem(stack, repairIngot.getDefaultInstance()),
                            item + " tool repair check failed"
                    );
                } else {
                    helper.assertTrue(
                            ((net.minecraft.world.item.ArmorItem) item).isValidRepairItem(stack, repairIngot.getDefaultInstance()),
                            item + " armor repair check failed"
                    );
                }
            }
        }

        if (repairIngot != null) {
            var m = new net.minecraft.world.item.ItemStack(repairIngot);
            var s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK);
            var e = net.minecraft.world.item.ItemStack.EMPTY;

            assertCraftingOutput(helper, level, 1, 3, java.util.List.of(m, m, s),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.SWORD));
            assertCraftingOutput(helper, level, 3, 3, java.util.List.of(m, m, m, e, s, e, e, s, e),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.PICKAXE));
            assertCraftingOutput(helper, level, 2, 3, java.util.List.of(m, m, m, s, e, s),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.AXE));
            assertCraftingOutput(helper, level, 1, 3, java.util.List.of(m, s, s),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.SHOVEL));
            assertCraftingOutput(helper, level, 2, 3, java.util.List.of(m, m, e, s, e, s),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.HOE));
            assertCraftingOutput(helper, level, 3, 2, java.util.List.of(m, m, m, m, e, m),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.HELMET));
            assertCraftingOutput(helper, level, 3, 3, java.util.List.of(m, e, m, m, m, m, m, m, m),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.CHESTPLATE));
            assertCraftingOutput(helper, level, 3, 3, java.util.List.of(m, m, m, m, e, m, m, e, m),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.LEGGINGS));
            assertCraftingOutput(helper, level, 3, 2, java.util.List.of(m, e, m, m, e, m),
                    set.getPiece(com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece.BOOTS));
        }
    }

    private static void assertCraftingOutput(
            GameTestHelper helper,
            ServerLevel level,
            int width,
            int height,
            java.util.List<net.minecraft.world.item.ItemStack> stacks,
            @org.jetbrains.annotations.Nullable net.minecraft.world.item.Item expectedOutput
    ) {
        if (expectedOutput == null) {
            return;
        }
        var input = net.minecraft.world.item.crafting.CraftingInput.of(width, height, stacks);
        var recipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(
                recipe.isPresent() && recipe.get().value().assemble(input, level.registryAccess()).is(expectedOutput),
                "Expected crafting grid (" + width + "x" + height + ") to produce " + expectedOutput
        );
    }

    private static void assertMaterialChemistry(
            GameTestHelper helper,
            String materialId,
            String expectedFormula,
            double expectedMolarMass,
            int expectedCharge
    ) {
        var mat = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial(materialId);
        String actualFormula = mat.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_FORMULA);
        Double actualMass = mat.get(com.garube.extractiveindustries.materials.property.MaterialProperty.MOLAR_MASS);
        Integer actualCharge = mat.get(com.garube.extractiveindustries.materials.property.MaterialProperty.FORMAL_CHARGE);
        helper.assertTrue(
                expectedFormula.equals(actualFormula)
                        && actualMass != null && Math.abs(actualMass - expectedMolarMass) < 0.001
                        && Integer.valueOf(expectedCharge).equals(actualCharge),
                "Unexpected chemistry for " + materialId + ": formula=" + actualFormula
                        + ", molarMass=" + actualMass + ", charge=" + actualCharge
        );
    }

    private static void assertShiftTooltips(
            GameTestHelper helper,
            net.minecraft.world.item.ItemStack stack,
            java.util.List<String> expectedHiddenLines,
            java.util.List<String> expectedShiftLines
    ) {
        java.util.List<net.minecraft.network.chat.Component> hidden = new java.util.ArrayList<>();
        com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(stack, hidden, false);
        java.util.List<String> actualHidden = hidden.stream().map(net.minecraft.network.chat.Component::getString).toList();
        helper.assertTrue(
                expectedHiddenLines.equals(actualHidden),
                "Unexpected default tooltips for " + stack.getItem() + ": expected " + expectedHiddenLines + " but got " + actualHidden
        );

        java.util.List<net.minecraft.network.chat.Component> shift = new java.util.ArrayList<>();
        com.garube.extractiveindustries.block.ChemicalTooltips.appendChemicalTooltips(stack, shift, true);
        java.util.List<String> actualShift = shift.stream().map(net.minecraft.network.chat.Component::getString).toList();
        helper.assertTrue(
                expectedShiftLines.equals(actualShift),
                "Unexpected Shift tooltips for " + stack.getItem() + ": expected " + expectedShiftLines + " but got " + actualShift
        );
    }

    private static void assertHammerCrafted(
            GameTestHelper helper,
            ServerLevel level,
            net.minecraft.world.item.Item material,
            net.minecraft.world.item.Item expectedHammer
    ) {
        var m = new net.minecraft.world.item.ItemStack(material);
        var s = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK);
        var e = net.minecraft.world.item.ItemStack.EMPTY;
        var input = net.minecraft.world.item.crafting.CraftingInput.of(
                3, 3,
                java.util.List.of(
                        m, m, m,
                        m, s, m,
                        e, s, e
                )
        );
        var recipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(
                recipe.isPresent() && recipe.get().value().assemble(input, level.registryAccess()).is(expectedHammer),
                "Expected hammer recipe for " + expectedHammer + " with material " + material
        );
    }

    private static void assertPulverizeRecipe(
            GameTestHelper helper,
            ServerLevel level,
            net.minecraft.world.item.ItemStack hammer,
            net.minecraft.world.item.ItemStack oreOrRaw,
            net.minecraft.world.item.Item expectedPulverized
    ) {
        var input = net.minecraft.world.item.crafting.CraftingInput.of(
                2, 1,
                java.util.List.of(hammer, oreOrRaw)
        );
        var recipe = level.getRecipeManager()
                .getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level);
        helper.assertTrue(
                recipe.isPresent() && recipe.get().value().assemble(input, level.registryAccess()).is(expectedPulverized),
                "Expected " + oreOrRaw.getItem() + " + " + hammer.getItem() + " to craft " + expectedPulverized
        );
    }

    private static void buildMultiblock(
            GameTestHelper helper,
            BlockPos controllerPos,
            com.garube.extractiveindustries.block.MultiblockMachineBlock controllerBlock
    ) {
        var machineType = controllerBlock.getMachineType();
        net.minecraft.core.Direction facing = net.minecraft.core.Direction.NORTH;
        net.minecraft.core.Direction back = facing.getOpposite();
        net.minecraft.core.Direction right = facing.getClockWise();
        int minHeight = machineType.minHeight();
        int maxHeight = machineType.maxHeight();
        net.minecraft.world.level.block.Block casing = machineType.casingBlock();
        for (int depth = 0; depth <= 2; depth++) {
            for (int width = -1; width <= 1; width++) {
                for (int height = minHeight; height <= maxHeight; height++) {
                    BlockPos pos = controllerPos.relative(back, depth).relative(right, width).relative(net.minecraft.core.Direction.UP, height);
                    if (depth == 0 && width == 0 && height == 0) {
                        helper.setBlock(pos, controllerBlock.defaultBlockState().setValue(com.garube.extractiveindustries.block.MultiblockMachineBlock.FACING, facing));
                    } else if (depth == 1 && width == 0 && height > minHeight && height < maxHeight) {
                        helper.setBlock(pos, Blocks.AIR);
                    } else {
                        helper.setBlock(pos, casing);
                    }
                }
            }
        }
    }

    private static int extractRarityChance(net.minecraft.world.level.levelgen.placement.PlacedFeature placedFeature) {
        for (var modifier : placedFeature.placement()) {
            var encoded = net.minecraft.world.level.levelgen.placement.PlacementModifier.CODEC
                    .encodeStart(com.mojang.serialization.JsonOps.INSTANCE, modifier)
                    .result();
            if (encoded.isPresent() && encoded.get().isJsonObject()) {
                var obj = encoded.get().getAsJsonObject();
                if (obj.has("type") && "minecraft:rarity_filter".equals(obj.get("type").getAsString()) && obj.has("chance")) {
                    return obj.get("chance").getAsInt();
                }
            }
        }
        return -1;
    }

    private static void fillStoneMonolith(GameTestHelper helper, int topY) {
        fillMonolith(helper, topY, Blocks.STONE);
    }

    private static void fillMonolith(GameTestHelper helper, int topY, net.minecraft.world.level.block.Block block) {
        for (int x = 0; x <= 12; x++) {
            for (int z = 0; z <= 12; z++) {
                for (int y = 0; y <= topY; y++) {
                    helper.setBlock(new BlockPos(x, y, z), block);
                }
            }
        }
    }
}
