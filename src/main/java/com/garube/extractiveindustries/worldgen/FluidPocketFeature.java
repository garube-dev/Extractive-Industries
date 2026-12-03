package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jetbrains.annotations.Nullable;

/**
 * Generates sealed underground oil, gas, or gas-capped oil pockets inside Overworld and Nether strata.
 */
public class FluidPocketFeature extends Feature<FluidPocketConfiguration> {
    public record PocketBounds(int minY, int maxY, int placedCount) {
    }

    public FluidPocketFeature(Codec<FluidPocketConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<FluidPocketConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        FluidPocketConfiguration config = context.config();

        int rx = Mth.nextInt(random, config.minRadiusXZ(), Math.max(config.minRadiusXZ(), config.maxRadiusXZ()));
        int ry = Mth.nextInt(random, config.minRadiusY(), Math.max(config.minRadiusY(), config.maxRadiusY()));
        int rz = Mth.nextInt(random, config.minRadiusXZ(), Math.max(config.minRadiusXZ(), config.maxRadiusXZ()));

        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos pocketCenter = origin;
        if (level instanceof WorldGenRegion && Math.max(rx, rz) > 14) {
            int minX = originChunk.x * 16;
            int minZ = originChunk.z * 16;
            pocketCenter = new BlockPos(
                    Mth.clamp(origin.getX(), minX + 6, minX + 9),
                    origin.getY(),
                    Mth.clamp(origin.getZ(), minZ + 6, minZ + 9)
            );
        }

        PocketBounds bounds = placePocket(
                level,
                pocketCenter,
                rx,
                ry,
                rz,
                config.fluidBlock(),
                config.gasCapBlock().orElse(null),
                originChunk,
                false
        );
        if (bounds == null) {
            return false;
        }

        if (config.satellite().isPresent()) {
            FluidPocketConfiguration.SatelliteConfig satellite = config.satellite().get();
            if (random.nextFloat() < satellite.chance()) {
                placeSatellitePocket(level, random, pocketCenter, rx, ry, rz, originChunk, satellite);
            }
        }
        return true;
    }

    @Nullable
    public static PocketBounds placePocket(
            WorldGenLevel level,
            BlockPos center,
            int rx,
            int ry,
            int rz,
            BlockState fluidState,
            ChunkPos writeOriginChunk,
            boolean skipCenterColumn
    ) {
        return placePocket(level, center, rx, ry, rz, fluidState, null, writeOriginChunk, skipCenterColumn);
    }

    @Nullable
    public static PocketBounds placePocket(
            WorldGenLevel level,
            BlockPos center,
            int rx,
            int ry,
            int rz,
            BlockState fluidState,
            @Nullable BlockState gasCapState,
            ChunkPos writeOriginChunk,
            boolean skipCenterColumn
    ) {
        if (!isReplaceableStratum(level.getBlockState(center))) {
            return null;
        }

        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        int placedCount = 0;
        // In mixed veins, place all oil at or below center Y and natural gas strictly above it.
        int capStartDy = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();

        for (int dy = -ry; dy <= ry; dy++) {
            int y = center.getY() + dy;
            if (y <= level.getMinBuildHeight() + 2 || y >= level.getMaxBuildHeight() - 2) {
                continue;
            }
            BlockState layerState = (gasCapState != null && dy > capStartDy) ? gasCapState : fluidState;

            for (int dx = -rx; dx <= rx; dx++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    if (skipCenterColumn && dx == 0 && dz == 0) {
                        continue;
                    }
                    double norm = ((double) dx * dx) / ((double) rx * rx)
                            + ((double) dy * dy) / ((double) ry * ry)
                            + ((double) dz * dz) / ((double) rz * rz);
                    // Slight organic jitter near the pocket shell
                    double threshold = 0.90D + (hashJitter(center.getX() + dx, y, center.getZ() + dz) * 0.14D);
                    if (norm > threshold) {
                        continue;
                    }

                    cursor.set(center.getX() + dx, y, center.getZ() + dz);
                    if (!isWithinWriteMargin(cursor, writeOriginChunk.x, writeOriginChunk.z)) {
                        continue;
                    }
                    if (!isReplaceableStratum(level.getBlockState(cursor))) {
                        continue;
                    }
                    if (isExposedToAirOrHazard(level, cursor, fluidState, gasCapState)) {
                        continue;
                    }
                    if (violatesFluidStratification(level, cursor, layerState, checkPos)) {
                        continue;
                    }

                    level.setBlock(cursor, layerState, 2);
                    placedCount++;
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }

        return placedCount > 0 ? new PocketBounds(minY, maxY, placedCount) : null;
    }

    private static void placeSatellitePocket(
            WorldGenLevel level,
            RandomSource random,
            BlockPos primaryCenter,
            int primaryRx,
            int primaryRy,
            int primaryRz,
            ChunkPos originChunk,
            FluidPocketConfiguration.SatelliteConfig satellite
    ) {
        int satRx = Mth.nextInt(random, satellite.minRadiusXZ(), Math.max(satellite.minRadiusXZ(), satellite.maxRadiusXZ()));
        int satRy = Mth.nextInt(random, satellite.minRadiusY(), Math.max(satellite.minRadiusY(), satellite.maxRadiusY()));
        int satRz = Mth.nextInt(random, satellite.minRadiusXZ(), Math.max(satellite.minRadiusXZ(), satellite.maxRadiusXZ()));
        int gap = Mth.nextInt(random, satellite.minGap(), Math.max(satellite.minGap(), satellite.maxGap()));

        int minWriteX = (originChunk.x - 1) * 16 + satRx + 1;
        int maxWriteX = (originChunk.x + 1) * 16 + 15 - satRx - 1;
        int minWriteZ = (originChunk.z - 1) * 16 + satRz + 1;
        int maxWriteZ = (originChunk.z + 1) * 16 + 15 - satRz - 1;

        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * (Math.PI * 2.0D);
            double uy = 0.25D + random.nextDouble() * 0.65D;
            double horizMag = Math.sqrt(1.0D - uy * uy);
            double ux = Math.cos(angle) * horizMag;
            double uz = Math.sin(angle) * horizMag;

            double primaryShellDist = 1.0D / Math.sqrt(
                    (ux * ux) / ((double) primaryRx * primaryRx)
                            + (uy * uy) / ((double) primaryRy * primaryRy)
                            + (uz * uz) / ((double) primaryRz * primaryRz)
            );
            double satShellDist = 1.0D / Math.sqrt(
                    (ux * ux) / ((double) satRx * satRx)
                            + (uy * uy) / ((double) satRy * satRy)
                            + (uz * uz) / ((double) satRz * satRz)
            );
            double centerDist = primaryShellDist + satShellDist + gap;

            int rawX = primaryCenter.getX() + (int) Math.round(ux * centerDist);
            int rawZ = primaryCenter.getZ() + (int) Math.round(uz * centerDist);
            int clampedX = minWriteX <= maxWriteX ? Mth.clamp(rawX, minWriteX, maxWriteX) : primaryCenter.getX();
            int clampedZ = minWriteZ <= maxWriteZ ? Mth.clamp(rawZ, minWriteZ, maxWriteZ) : primaryCenter.getZ();

            int rawY = primaryCenter.getY() + (int) Math.round(uy * centerDist);
            double dx = clampedX - primaryCenter.getX();
            double dz = clampedZ - primaryCenter.getZ();
            double horizNormSq = (dx * dx) / ((double) primaryRx * primaryRx)
                    + (dz * dz) / ((double) primaryRz * primaryRz);
            if (horizNormSq < 1.0D) {
                double primaryTopAtColumn = primaryRy * Math.sqrt(1.0D - horizNormSq);
                int minSafeY = primaryCenter.getY() + (int) Math.ceil(primaryTopAtColumn) + satRy + gap;
                rawY = Math.max(rawY, minSafeY);
            }

            if (rawY - satRy <= level.getMinBuildHeight() + 3 || rawY + satRy >= level.getMaxBuildHeight() - 5) {
                continue;
            }

            BlockPos satCenter = new BlockPos(clampedX, rawY, clampedZ);
            if (placePocket(level, satCenter, satRx, satRy, satRz, satellite.fluidBlock(), originChunk, false) != null) {
                return;
            }
        }
    }

    public static boolean isValidSurfaceOrigin(WorldGenLevel level, BlockPos origin, int minHeightAboveBottom) {
        if (origin.getY() <= level.getMinBuildHeight() + minHeightAboveBottom
                || origin.getY() >= level.getMaxBuildHeight() - 10) {
            return false;
        }
        BlockState ground = level.getBlockState(origin.below());
        if (ground.isAir()
                || !ground.getFluidState().isEmpty()
                || !ground.isFaceSturdy(level, origin.below(), Direction.UP)
                || ground.is(BlockTags.LEAVES)
                || ground.is(BlockTags.LOGS)) {
            return false;
        }
        BlockState atOrigin = level.getBlockState(origin);
        return atOrigin.getFluidState().isEmpty();
    }

    public static void sealShaftNeighbors(WorldGenLevel level, BlockPos shaftPos, ChunkPos originChunk) {
        BlockState sealRock = (shaftPos.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = shaftPos.relative(direction);
            if (!isWithinWriteMargin(neighborPos, originChunk.x, originChunk.z)) {
                continue;
            }
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.is(BlockTags.FIRE)
                    || neighbor.getFluidState().is(FluidTags.LAVA)
                    || neighbor.getFluidState().is(FluidTags.WATER)) {
                level.setBlock(neighborPos, sealRock, 2);
            }
        }
    }

    public static boolean isWithinWriteMargin(BlockPos pos, int centerChunkX, int centerChunkZ) {
        return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - centerChunkX) <= 1
                && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - centerChunkZ) <= 1;
    }

    public static boolean isReplaceableStratum(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(BlockTags.BASE_STONE_NETHER)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(BlockTags.TERRACOTTA)
                || state.is(Blocks.SANDSTONE)
                || state.is(Blocks.RED_SANDSTONE)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SOUL_SAND)
                || state.is(Blocks.SOUL_SOIL);
    }

    private static boolean isExposedToAirOrHazard(
            WorldGenLevel level,
            BlockPos pos,
            BlockState targetFluid,
            @Nullable BlockState gasCapState
    ) {
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            if (neighbor.is(targetFluid.getBlock()) || (gasCapState != null && neighbor.is(gasCapState.getBlock()))) {
                continue;
            }
            if (neighbor.isAir()
                    || neighbor.is(BlockTags.FIRE)
                    || neighbor.getFluidState().is(FluidTags.LAVA)
                    || neighbor.getFluidState().is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }

    private static boolean violatesFluidStratification(
            WorldGenLevel level,
            BlockPos pos,
            BlockState targetState,
            BlockPos.MutableBlockPos checkPos
    ) {
        final int margin = 6;
        if (isCrudeOilBlock(targetState.getBlock())) {
            for (int d = 1; d <= margin; d++) {
                if (level.getBlockState(checkPos.setWithOffset(pos, 0, -d, 0)).is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
                    return true;
                }
            }
        } else if (targetState.is(ModBlocks.NATURAL_GAS_BLOCK.get())) {
            for (int d = 1; d <= margin; d++) {
                if (isCrudeOilBlock(level.getBlockState(checkPos.setWithOffset(pos, 0, d, 0)).getBlock())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isCrudeOilBlock(Block block) {
        return block == ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get()
                || block == ModBlocks.SOUR_CRUDE_OIL_BLOCK.get()
                || block == ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get();
    }

    private static double hashJitter(int x, int y, int z) {
        long h = (long) x * 341873128712L ^ (long) y * 132897987541L ^ (long) z * 42317861L;
        h = (h ^ (h >>> 15)) * 0x5bd1e995L;
        return ((h >>> 24) & 0xFF) / 255.0D;
    }
}
