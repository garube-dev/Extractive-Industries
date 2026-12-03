package com.garube.extractiveindustries.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Generates an Overworld surface oil spring with a vertical oil conduit leading straight down
 * into a sealed underground crude oil pocket.
 */
public class OilSpringFeature extends Feature<FluidPocketConfiguration> {
    public OilSpringFeature(Codec<FluidPocketConfiguration> codec) {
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

        if (!FluidPocketFeature.isValidSurfaceOrigin(level, origin, ry * 2 + 6)) {
            return false;
        }

        int minCenterY = level.getMinBuildHeight() + ry + 2;
        int maxCenterY = origin.getY() - ry - 4;
        if (maxCenterY < minCenterY) {
            return false;
        }

        int minTargetY = Math.max(minCenterY, origin.getY() - 40);
        int maxTargetY = Math.min(maxCenterY, Math.max(minTargetY, origin.getY() - 18));
        int pocketY = Mth.nextInt(random, minTargetY, maxTargetY);

        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos pocketCenter = new BlockPos(origin.getX(), pocketY, origin.getZ());
        BlockState fluidState = config.fluidBlock();

        FluidPocketFeature.PocketBounds bounds = FluidPocketFeature.placePocket(
                level,
                pocketCenter,
                rx,
                ry,
                rz,
                fluidState,
                originChunk,
                false
        );
        if (bounds == null) {
            return false;
        }

        // Carve and fill the vertical spring conduit connecting surface to pocket
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = origin.getY() - 1; y >= pocketY; y--) {
            cursor.set(origin.getX(), y, origin.getZ());
            FluidPocketFeature.sealShaftNeighbors(level, cursor, originChunk);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos sidePos = cursor.relative(dir);
                if (FluidPocketFeature.isWithinWriteMargin(sidePos, originChunk.x, originChunk.z)
                        && level.getBlockState(sidePos).isAir()
                        && y < origin.getY() - 1) {
                    BlockState wall = (y < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
                    level.setBlock(sidePos, wall, 2);
                }
            }
            level.setBlock(cursor, fluidState, 2);
        }

        // Shallow surface spring pool & central geyser spout
        int poolRadius = 2 + random.nextInt(2);
        for (int dx = -poolRadius; dx <= poolRadius; dx++) {
            for (int dz = -poolRadius; dz <= poolRadius; dz++) {
                double distSq = (dx * dx + dz * dz) / (double) (poolRadius * poolRadius);
                if (distSq > 1.05D) {
                    continue;
                }
                cursor.set(origin.getX() + dx, origin.getY() - 1, origin.getZ() + dz);
                if (!FluidPocketFeature.isWithinWriteMargin(cursor, originChunk.x, originChunk.z)) {
                    continue;
                }
                BlockPos supportPos = cursor.below();
                if (!level.getBlockState(supportPos).isFaceSturdy(level, supportPos, Direction.UP)) {
                    continue;
                }
                if (dx != 0 || dz != 0) {
                    boolean enclosed = true;
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        BlockState rim = level.getBlockState(cursor.relative(dir));
                        if (rim.isAir() && !rim.is(fluidState.getBlock())) {
                            enclosed = false;
                            break;
                        }
                    }
                    if (!enclosed && distSq > 0.45D) {
                        continue;
                    }
                }
                level.setBlock(cursor, fluidState, 2);
                level.setBlock(cursor.above(), Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(cursor.above(2), Blocks.AIR.defaultBlockState(), 2);
            }
        }

        // Place central oil geyser block(s) rising just above the pool
        level.setBlock(origin, fluidState, 2);
        if (origin.getY() + 1 < level.getMaxBuildHeight() - 1 && random.nextBoolean()) {
            level.setBlock(origin.above(), fluidState, 2);
        }

        return true;
    }
}
