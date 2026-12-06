package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.mixin.MultiNoiseBiomeSourceParameterListMixin;
import com.garube.extractiveindustries.registry.ModBiomes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Integrates the Salt Flat biome into Overworld climate parameter basins and provides its surface rules.
 */
public final class SaltFlatWorldGen {
    private static final long MIN_FLAT_DESERT_EROSION = Climate.quantizeCoord(0.45F);
    private static final long MAX_DRY_DESERT_HUMIDITY = Climate.quantizeCoord(-0.1F);
    private static final long MAX_WINDSWEPT_TUNDRA_EROSION = Climate.quantizeCoord(-0.2225F);
    public static final int OVERWORLD_SALT_FLAT_BASE_Y = 64;
    private static final int[][] BIOME_BLEND_OFFSETS = {
            {8, 0}, {-8, 0}, {0, 8}, {0, -8},
            {14, 0}, {-14, 0}, {0, 14}, {0, -14}
    };

    private SaltFlatWorldGen() {
    }

    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        var access = event.getServer().registryAccess();
        Optional<Registry<Biome>> biomesOpt = access.registry(Registries.BIOME);
        Optional<Registry<MultiNoiseBiomeSourceParameterList>> paramListsOpt =
                access.registry(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);
        if (biomesOpt.isEmpty() || paramListsOpt.isEmpty()) {
            return;
        }

        Registry<Biome> biomes = biomesOpt.get();
        boolean hasOverworldInjection = biomes.containsKey(ModBiomes.SALT_FLAT) || biomes.containsKey(ModBiomes.OIL_SANDS);
        boolean hasNetherSaltFlat = biomes.containsKey(ModBiomes.NETHER_SALT_FLAT);
        if (!hasOverworldInjection && !hasNetherSaltFlat) {
            return;
        }

        for (MultiNoiseBiomeSourceParameterList list : paramListsOpt.get()) {
            MultiNoiseBiomeSourceParameterListMixin accessor = (MultiNoiseBiomeSourceParameterListMixin) (Object) list;
            if (hasOverworldInjection
                    && accessor.extractiveindustries$getPreset() == MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD) {
                accessor.extractiveindustries$setParameters(
                        injectOverworldBiomes(accessor.extractiveindustries$getParameters(), biomes.asLookup())
                );
            } else if (hasNetherSaltFlat
                    && accessor.extractiveindustries$getPreset() == MultiNoiseBiomeSourceParameterList.Preset.NETHER) {
                accessor.extractiveindustries$setParameters(
                        injectNetherSaltFlatBiomes(accessor.extractiveindustries$getParameters(), biomes.asLookup())
                );
            }
        }
    }

    public static Climate.ParameterList<Holder<Biome>> injectOverworldBiomes(
            Climate.ParameterList<Holder<Biome>> original,
            HolderGetter<Biome> biomes
    ) {
        Optional<Holder.Reference<Biome>> saltFlatOpt = biomes.get(ModBiomes.SALT_FLAT);
        Optional<Holder.Reference<Biome>> oilSandsOpt = biomes.get(ModBiomes.OIL_SANDS);
        if (saltFlatOpt.isEmpty() && oilSandsOpt.isEmpty()) {
            return original;
        }

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> updated = new ArrayList<>(original.values().size());
        for (Pair<Climate.ParameterPoint, Holder<Biome>> entry : original.values()) {
            Climate.ParameterPoint point = entry.getFirst();
            Holder<Biome> biome = entry.getSecond();
            if (saltFlatOpt.isPresent() && shouldReplaceWithSaltFlat(point, biome)) {
                updated.add(Pair.of(point, saltFlatOpt.get()));
            } else if (oilSandsOpt.isPresent() && shouldReplaceWithOilSands(point, biome)) {
                updated.add(Pair.of(point, oilSandsOpt.get()));
            } else {
                updated.add(entry);
            }
        }
        return new Climate.ParameterList<>(updated);
    }

    private static boolean shouldReplaceWithOilSands(Climate.ParameterPoint point, Holder<Biome> biome) {
        // Inject as a narrow windswept microbiome strictly inside tundra (Snowy Plains) climate space.
        return biome.is(Biomes.SNOWY_PLAINS)
                && point.erosion().max() <= MAX_WINDSWEPT_TUNDRA_EROSION
                && point.humidity().max() <= 0L
                && point.weirdness().min() >= 0L;
    }

    private static boolean shouldReplaceWithSaltFlat(Climate.ParameterPoint point, Holder<Biome> biome) {
        return biome.is(Biomes.DESERT)
                && point.erosion().min() >= MIN_FLAT_DESERT_EROSION
                && point.humidity().max() <= MAX_DRY_DESERT_HUMIDITY;
    }

    /**
     * Shapes Overworld {@link ModBiomes#SALT_FLAT} columns to resemble deserts but much flatter,
     * filling stray shallow water basins and smoothly blending relief into neighboring biomes.
     */
    public static void shapeOverworldSaltFlatColumn(
            ChunkAccess chunk,
            BiomeManager biomeManager,
            int x,
            int z,
            int topY,
            boolean useLegacyRandomSource
    ) {
        if (topY < chunk.getMinBuildHeight() + 8 || topY >= chunk.getMaxBuildHeight() - 16) {
            return;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, topY, z);
        BlockState topState = chunk.getBlockState(cursor);
        BlockState saltSand = ModBlocks.SALT_SAND.get().defaultBlockState();
        BlockState halite = ModBlocks.HALITE.get().defaultBlockState();

        // Fill shallow aquifer basins at sea level into a dry salt-sand flat instead of stray water.
        if (topState.is(Blocks.WATER) && topY >= 54 && topY <= OVERWORLD_SALT_FLAT_BASE_Y) {
            int bedY = topY;
            while (bedY > 50 && chunk.getBlockState(cursor.set(x, bedY, z)).is(Blocks.WATER)) {
                bedY--;
            }
            for (int y = bedY + 1; y <= OVERWORLD_SALT_FLAT_BASE_Y; y++) {
                cursor.set(x, y, z);
                if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                    BlockState fill = y >= OVERWORLD_SALT_FLAT_BASE_Y - 2 ? saltSand : halite;
                    chunk.setBlockState(cursor, fill, false);
                }
            }
            return;
        }

        if (!topState.getFluidState().isEmpty()) {
            return;
        }

        int compressedY = topY >= OVERWORLD_SALT_FLAT_BASE_Y
                ? OVERWORLD_SALT_FLAT_BASE_Y + (int) Math.round((topY - OVERWORLD_SALT_FLAT_BASE_Y) * 0.16D)
                : Math.max(topY, OVERWORLD_SALT_FLAT_BASE_Y - 1);

        int matchingSamples = 0;
        int sampleY = useLegacyRandomSource ? 0 : topY + 1;
        for (int[] offset : BIOME_BLEND_OFFSETS) {
            if (biomeManager.getBiome(cursor.set(x + offset[0], sampleY, z + offset[1])).is(ModBiomes.SALT_FLAT)) {
                matchingSamples++;
            }
        }
        double saltFlatWeight = matchingSamples / (double) BIOME_BLEND_OFFSETS.length;
        int targetY = (int) Math.round(topY + (compressedY - topY) * saltFlatWeight);

        if (targetY < topY) {
            for (int y = topY; y > targetY; y--) {
                cursor.set(x, y, z);
                if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                    chunk.setBlockState(cursor, Blocks.AIR.defaultBlockState(), false);
                }
            }
            for (int y = targetY; y >= targetY - 2 && y >= chunk.getMinBuildHeight() + 1; y--) {
                cursor.set(x, y, z);
                BlockState existing = chunk.getBlockState(cursor);
                if (existing.isAir() || !existing.getFluidState().isEmpty()) {
                    break;
                }
                if (!existing.is(Blocks.BEDROCK)) {
                    chunk.setBlockState(cursor, saltSand, false);
                }
            }
        } else if (targetY > topY) {
            for (int y = topY + 1; y <= targetY; y++) {
                cursor.set(x, y, z);
                if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                    BlockState fill = y >= targetY - 2 ? saltSand : halite;
                    chunk.setBlockState(cursor, fill, false);
                }
            }
        }
    }

    public static SurfaceRules.RuleSource prependOverworldSurfaceRules(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource saltSandState = SurfaceRules.state(ModBlocks.SALT_SAND.get().defaultBlockState());
        SurfaceRules.RuleSource haliteState = SurfaceRules.state(ModBlocks.HALITE.get().defaultBlockState());
        SurfaceRules.RuleSource tarSandState = SurfaceRules.state(ModBlocks.TAR_SAND.get().defaultBlockState());
        SurfaceRules.RuleSource saltFlatRule = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(ModBiomes.SALT_FLAT),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, saltSandState),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, saltSandState),
                                SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, haliteState),
                                SurfaceRules.ifTrue(SurfaceRules.VERY_DEEP_UNDER_FLOOR, haliteState)
                        )
                )
        );
        SurfaceRules.RuleSource oilSandsRule = SurfaceRules.ifTrue(
                SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(
                        SurfaceRules.isBiome(ModBiomes.OIL_SANDS),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, tarSandState),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, tarSandState),
                                SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, tarSandState),
                                SurfaceRules.ifTrue(SurfaceRules.VERY_DEEP_UNDER_FLOOR, tarSandState)
                        )
                )
        );
        return SurfaceRules.sequence(saltFlatRule, oilSandsRule, original);
    }

    /**
     * Accents the windswept Tar Sand hills inside {@link ModBiomes#OIL_SANDS} with directional
     * wind-carved dune ridges on dry terrain above sea level.
     */
    public static void shapeOilSandsColumn(ChunkAccess chunk, int x, int z, int topY) {
        if (topY < 63 || topY >= chunk.getMaxBuildHeight() - 16) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, topY, z);
        if (!chunk.getBlockState(cursor).getFluidState().isEmpty()) {
            return;
        }

        double primaryRidge = Math.sin(x * 0.055D + Math.cos(z * 0.04D) * 1.3D);
        double secondaryDrift = Math.cos((x - z) * 0.08D);
        int hillBoost = Math.max(0, (int) Math.round(3.5D + 3.0D * primaryRidge + 1.5D * secondaryDrift));
        BlockState tarSand = ModBlocks.TAR_SAND.get().defaultBlockState();
        for (int y = Math.max(chunk.getMinBuildHeight(), topY - 3); y <= topY + hillBoost; y++) {
            cursor.set(x, y, z);
            if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                chunk.setBlockState(cursor, tarSand, false);
            }
        }
    }

    public static Climate.ParameterList<Holder<Biome>> injectNetherSaltFlatBiomes(
            Climate.ParameterList<Holder<Biome>> original,
            HolderGetter<Biome> biomes
    ) {
        Optional<Holder.Reference<Biome>> netherSaltFlatOpt = biomes.get(ModBiomes.NETHER_SALT_FLAT);
        if (netherSaltFlatOpt.isEmpty()) {
            return original;
        }

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> updated = new ArrayList<>(original.values().size() + 1);
        updated.addAll(original.values());
        updated.add(Pair.of(
                Climate.parameters(
                        Climate.Parameter.span(0.22F, 0.52F),
                        Climate.Parameter.span(-0.52F, -0.22F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.point(0.0F),
                        0.0F
                ),
                netherSaltFlatOpt.get()
        ));
        return new Climate.ParameterList<>(updated);
    }

    public static SurfaceRules.RuleSource prependNetherSaltFlatSurfaceRule(SurfaceRules.RuleSource original) {
        SurfaceRules.RuleSource saltState = SurfaceRules.state(ModBlocks.HALITE.get().defaultBlockState());
        SurfaceRules.RuleSource netherSaltFlatRule = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(ModBiomes.NETHER_SALT_FLAT),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, saltState),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, saltState),
                        SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, saltState),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, saltState)
                )
        );
        return SurfaceRules.sequence(netherSaltFlatRule, original);
    }

    public static final int NETHER_FLOOR_Y = 34;

    public static int computeNetherSaltFloorY(int x, int z) {
        double hillWave = Math.sin(x * 0.045D + 0.7D) * Math.cos(z * 0.045D - 0.4D)
                + 0.45D * Math.sin((x - z) * 0.075D);
        int hillOffset = Math.max(0, (int) Math.round(1.6D + 2.4D * hillWave));

        double wave = Math.sin(x * 0.025D + Math.cos(z * 0.022D) * 1.4D)
                + 0.45D * Math.cos(z * 0.028D - Math.sin(x * 0.018D));
        double ridge = Math.abs(wave);
        if (ridge >= 0.92D) {
            double wallFactor = Math.min(1.0D, (ridge - 0.92D) / 0.35D);
            return NETHER_FLOOR_Y + Math.max(hillOffset, (int) Math.round(wallFactor * 44.0D));
        }
        return NETHER_FLOOR_Y + hillOffset;
    }

    /**
     * Carves cavernous salt canyons with an extremely flat Salt Block floor at {@link #NETHER_FLOOR_Y}
     * and steep salt-faced canyon walls and ceiling inside {@link ModBiomes#NETHER_SALT_FLAT}.
     */
    public static void shapeNetherSaltFlatColumn(ChunkAccess chunk, int x, int z) {
        int floorTopY = computeNetherSaltFloorY(x, z);
        int ceilingY = 82 + (int) Math.round(6.0D * Math.sin(x * 0.03D + z * 0.03D));

        BlockState saltState = ModBlocks.HALITE.get().defaultBlockState();
        BlockState airState = Blocks.AIR.defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = 5; y <= floorTopY; y++) {
            cursor.set(x, y, z);
            if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                chunk.setBlockState(cursor, saltState, false);
            }
        }
        for (int y = floorTopY + 1; y <= ceilingY; y++) {
            cursor.set(x, y, z);
            if (!chunk.getBlockState(cursor).is(Blocks.BEDROCK)) {
                chunk.setBlockState(cursor, airState, false);
            }
        }
        for (int y = ceilingY + 1; y <= Math.min(122, ceilingY + 6); y++) {
            cursor.set(x, y, z);
            BlockState current = chunk.getBlockState(cursor);
            if (!current.is(Blocks.BEDROCK) && !current.isAir()) {
                chunk.setBlockState(cursor, saltState, false);
            }
        }
    }
}
