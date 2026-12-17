package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration.HostMode;
import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration.OreEntry;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jetbrains.annotations.Nullable;

/**
 * Generates interconnected, weighted multi-ore geological veins and bedded deposits.
 * Replaces stone and deepslate hosts with matching ore variants while clustering
 * primary, secondary, trace, and optional gangue minerals together.
 */
public class GeologicalVeinFeature extends Feature<GeologicalVeinConfiguration> {
    private static final float INTRA_TIER_LENS_CHANCE = 0.35F;

    private enum Tier {
        PRIMARY,
        SECONDARY,
        TRACE,
        GANGUE
    }

    public GeologicalVeinFeature(Codec<GeologicalVeinConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<GeologicalVeinConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        GeologicalVeinConfiguration config = context.config();
        if (config.primaryOres().isEmpty()) {
            return false;
        }

        BlockPos start = resolveStartPos(level, context.origin(), config.hostMode());
        if (start == null) {
            return false;
        }

        ChunkPos originChunk = new ChunkPos(start);
        int targetCount = config.minBlocks()
                + random.nextInt(Math.max(1, config.maxBlocks() - config.minBlocks() + 1));
        double invRx = 1.0 / Math.max(1, config.horizontalRadius());
        double invRy = 1.0 / Math.max(1, config.verticalRadius());

        List<BlockPos> frontier = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        frontier.add(start);
        visited.add(start);

        Map<Tier, OreEntry> lastEntryByTier = new EnumMap<>(Tier.class);
        List<Direction> directions = new ArrayList<>(List.of(Direction.values()));

        int placed = 0;
        while (!frontier.isEmpty() && placed < targetCount) {
            // Pull mostly from the recent front with mild jitter for organic vein lobes.
            int pickIndex = frontier.size() <= 3 ? 0 : random.nextInt(Math.min(4, frontier.size()));
            BlockPos pos = frontier.remove(pickIndex);

            if (!SaltFloorUtils.isWithinWriteMargin(originChunk, pos) || !isValidHost(level, pos, config.hostMode())) {
                continue;
            }

            BlockState hostState = level.getBlockState(pos);
            boolean isDeepslate = hostState.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

            Tier tier = placed == 0 ? Tier.PRIMARY : rollTier(random, config);
            OreEntry entry = pickEntry(random, config, tier, lastEntryByTier);
            if (entry == null) {
                continue;
            }

            level.setBlock(pos, entry.stateFor(isDeepslate), 2);
            lastEntryByTier.put(tier, entry);
            placed++;

            shuffleDirections(directions, random);
            for (Direction dir : directions) {
                BlockPos next = pos.relative(dir);
                if (next.getY() <= level.getMinBuildHeight() || next.getY() >= level.getMaxBuildHeight() - 1) {
                    continue;
                }
                if (isInsideEllipsoid(start, next, invRx, invRy) && visited.add(next) && random.nextFloat() < 0.78F) {
                    frontier.add(next);
                }
            }
        }

        return placed > 0;
    }

    private static @Nullable BlockPos resolveStartPos(WorldGenLevel level, BlockPos origin, HostMode hostMode) {
        int minY = level.getMinBuildHeight() + 1;
        int maxY = level.getMaxBuildHeight() - 2;
        if (origin.getY() < minY || origin.getY() > maxY) {
            return null;
        }
        if (isValidHost(level, origin, hostMode)) {
            return origin;
        }
        if (hostMode != HostMode.SUBSOIL_LATERITE) {
            return null;
        }

        // Laterite spawns in tropical surface/sub-soil layers directly beneath grass, mud, or dirt.
        int floorY = Math.max(minY, origin.getY() - 28);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(origin.getX(), origin.getY(), origin.getZ());
        for (int y = origin.getY() - 1; y >= floorY; y--) {
            cursor.setY(y);
            if (isValidHost(level, cursor, hostMode)) {
                return cursor.immutable();
            }
        }
        return null;
    }

    static boolean isValidHost(WorldGenLevel level, BlockPos pos, HostMode hostMode) {
        if (pos.getY() <= level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight() - 1) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.STONE_ORE_REPLACEABLES) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)) {
            return true;
        }
        return switch (hostMode) {
            case STONE_OR_DEEPSLATE -> false;
            case SEDIMENTARY -> state.is(BlockTags.TERRACOTTA)
                    || state.is(Blocks.SANDSTONE)
                    || state.is(Blocks.RED_SANDSTONE)
                    || ((state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL)) && hasSolidCover(level, pos));
            case SUBSOIL_LATERITE -> (state.is(BlockTags.DIRT)
                    || state.is(Blocks.MUD)
                    || state.is(BlockTags.TERRACOTTA))
                    && hasSolidCover(level, pos);
        };
    }

    private static boolean hasSolidCover(WorldGenLevel level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return !above.isAir()
                && above.getFluidState().isEmpty()
                && !above.canBeReplaced()
                && !above.is(BlockTags.LEAVES)
                && !above.is(BlockTags.LOGS)
                && !above.is(BlockTags.SAPLINGS);
    }

    private static boolean isInsideEllipsoid(BlockPos origin, BlockPos candidate, double invRx, double invRy) {
        double nx = (candidate.getX() - origin.getX()) * invRx;
        double ny = (candidate.getY() - origin.getY()) * invRy;
        double nz = (candidate.getZ() - origin.getZ()) * invRx;
        return nx * nx + ny * ny + nz * nz <= 1.05;
    }

    private static Tier rollTier(RandomSource random, GeologicalVeinConfiguration config) {
        int primaryW = config.primaryOres().isEmpty() ? 0 : Math.max(0, config.primaryWeight());
        int secondaryW = config.secondaryOres().isEmpty() ? 0 : Math.max(0, config.secondaryWeight());
        int traceW = config.traceOres().isEmpty() ? 0 : Math.max(0, config.traceWeight());
        int gangueW = config.gangueOres().isEmpty() ? 0 : Math.max(0, config.gangueWeight());

        int total = primaryW + secondaryW + traceW + gangueW;
        if (total <= 0) {
            return Tier.PRIMARY;
        }
        int roll = random.nextInt(total);
        if (roll < primaryW) {
            return Tier.PRIMARY;
        }
        roll -= primaryW;
        if (roll < secondaryW) {
            return Tier.SECONDARY;
        }
        roll -= secondaryW;
        if (roll < traceW) {
            return Tier.TRACE;
        }
        return Tier.GANGUE;
    }

    private static @Nullable OreEntry pickEntry(
            RandomSource random,
            GeologicalVeinConfiguration config,
            Tier tier,
            Map<Tier, OreEntry> lastEntryByTier
    ) {
        List<OreEntry> entries = switch (tier) {
            case PRIMARY -> config.primaryOres();
            case SECONDARY -> config.secondaryOres();
            case TRACE -> config.traceOres();
            case GANGUE -> config.gangueOres();
        };
        if (entries.isEmpty()) {
            entries = config.primaryOres();
        }
        if (entries.isEmpty()) {
            return null;
        }

        OreEntry previous = lastEntryByTier.get(tier);
        if (previous != null && entries.size() > 1 && random.nextFloat() < INTRA_TIER_LENS_CHANCE) {
            return previous;
        }

        int totalWeight = 0;
        for (OreEntry entry : entries) {
            totalWeight += Math.max(1, entry.weight());
        }
        int roll = random.nextInt(totalWeight);
        for (OreEntry entry : entries) {
            roll -= Math.max(1, entry.weight());
            if (roll < 0) {
                return entry;
            }
        }
        return entries.get(entries.size() - 1);
    }

    private static void shuffleDirections(List<Direction> directions, RandomSource random) {
        for (int i = directions.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(directions, i, j);
        }
    }
}
