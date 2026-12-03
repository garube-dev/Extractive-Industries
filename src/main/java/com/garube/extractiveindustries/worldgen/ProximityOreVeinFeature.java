package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jetbrains.annotations.Nullable;

/**
 * Places a large ore vein adjacent to nearby anchor blocks (e.g. Chromite near Iron,
 * Kaolinite near underground Clay/Gravel, or Potash near Apatite).
 */
public class ProximityOreVeinFeature extends Feature<ProximityOreVeinConfiguration> {
    public ProximityOreVeinFeature(Codec<ProximityOreVeinConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<ProximityOreVeinConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        ProximityOreVeinConfiguration config = context.config();

        BlockPos anchor = findAnchor(level, origin, config);
        if (anchor == null) {
            return false;
        }

        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos startPos = findAdjacentHost(level, originChunk, anchor, config);
        if (startPos == null) {
            return false;
        }

        int targetCount = config.minBlocks() + random.nextInt(Math.max(1, config.maxBlocks() - config.minBlocks() + 1));
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(startPos);
        visited.add(startPos);
        visited.add(anchor);

        int placed = 0;
        while (!queue.isEmpty() && placed < targetCount) {
            BlockPos pos = queue.poll();
            if (!SaltFloorUtils.isWithinWriteMargin(originChunk, pos) || !isValidHost(level, pos, config)) {
                continue;
            }
            BlockState hostState = level.getBlockState(pos);
            if (isAnchor(hostState, config)) {
                continue;
            }

            BlockState oreToPlace = hostState.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES)
                    ? config.deepslateOreState().orElse(config.oreState())
                    : config.oreState();
            level.setBlock(pos, oreToPlace, 2);
            placed++;

            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                if (next.distSqr(startPos) <= 25 && visited.add(next) && random.nextFloat() < 0.72F) {
                    queue.add(next);
                }
            }
        }

        return placed > 0;
    }

    private static @Nullable BlockPos findAnchor(WorldGenLevel level, BlockPos origin, ProximityOreVeinConfiguration config) {
        ChunkPos originChunk = new ChunkPos(origin);
        int r = config.searchRadius();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -r; dy <= r; dy++) {
            int y = origin.getY() + dy;
            if (y <= level.getMinBuildHeight() + 3 || y >= level.getMaxBuildHeight() - 4) {
                continue;
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    cursor.set(origin.getX() + dx, y, origin.getZ() + dz);
                    if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)) {
                        continue;
                    }
                    if (!isAnchor(level.getBlockState(cursor), config)) {
                        continue;
                    }
                    if (config.undergroundOnly() && !isUnderground(level, cursor)) {
                        continue;
                    }
                    return cursor.immutable();
                }
            }
        }
        return null;
    }

    private static @Nullable BlockPos findAdjacentHost(
            WorldGenLevel level,
            ChunkPos originChunk,
            BlockPos anchor,
            ProximityOreVeinConfiguration config
    ) {
        for (Direction dir : Direction.values()) {
            BlockPos candidate = anchor.relative(dir);
            if (SaltFloorUtils.isWithinWriteMargin(originChunk, candidate) && isValidHost(level, candidate, config)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isAnchor(BlockState state, ProximityOreVeinConfiguration config) {
        if (config.anchorTag().isPresent() && state.is(config.anchorTag().get())) {
            return true;
        }
        for (var block : config.anchorBlocks()) {
            if (state.is(block)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidHost(WorldGenLevel level, BlockPos pos, ProximityOreVeinConfiguration config) {
        if (config.undergroundOnly() && !isUnderground(level, pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (PairedOreVeinFeature.isReplaceableHost(state)) {
            return true;
        }
        return config.allowGravelOrDirtHost()
                && (state.is(Blocks.GRAVEL) || state.is(BlockTags.DIRT));
    }

    private static boolean isUnderground(WorldGenLevel level, BlockPos pos) {
        if (pos.getY() > 56) {
            return false;
        }
        if (level.getChunk(pos).hasPrimedHeightmap(Heightmap.Types.OCEAN_FLOOR_WG)) {
            int surfaceY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, pos.getX(), pos.getZ());
            return pos.getY() <= surfaceY - 3;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 1; dy <= 3; dy++) {
            cursor.set(pos.getX(), pos.getY() + dy, pos.getZ());
            if (level.getBlockState(cursor).isAir() || !level.getBlockState(cursor).getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
