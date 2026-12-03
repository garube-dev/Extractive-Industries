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
 * Generates a small surface gas crater with an open shaft running down to the bottom
 * of an underground natural gas vein.
 */
public class GasCraterFeature extends Feature<FluidPocketConfiguration> {
    public GasCraterFeature(Codec<FluidPocketConfiguration> codec) {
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

        int minTargetY = Math.max(minCenterY, origin.getY() - 44);
        int maxTargetY = Math.min(maxCenterY, Math.max(minTargetY, origin.getY() - 20));
        int pocketY = Mth.nextInt(random, minTargetY, maxTargetY);

        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos pocketCenter = new BlockPos(origin.getX(), pocketY, origin.getZ());

        FluidPocketFeature.PocketBounds bounds = FluidPocketFeature.placePocket(
                level,
                pocketCenter,
                rx,
                ry,
                rz,
                config.fluidBlock(),
                originChunk,
                true
        );
        if (bounds == null) {
            return false;
        }

        // Carve a small surface crater bowl
        int craterRx = 3 + random.nextInt(2);
        int craterRz = 3 + random.nextInt(2);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -craterRx - 1; dx <= craterRx + 1; dx++) {
            for (int dz = -craterRz - 1; dz <= craterRz + 1; dz++) {
                double norm = (dx * dx) / (double) (craterRx * craterRx) + (dz * dz) / (double) (craterRz * craterRz);
                if (norm > 1.25D) {
                    continue;
                }
                cursor.set(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                if (!FluidPocketFeature.isWithinWriteMargin(cursor, originChunk.x, originChunk.z)) {
                    continue;
                }

                if (norm <= 1.0D) {
                    int depth = norm <= 0.35D ? 2 : 1;
                    for (int dy = 3; dy >= -depth; dy--) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        if (cursor.getY() > level.getMinBuildHeight() + 1) {
                            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                    cursor.set(origin.getX() + dx, origin.getY() - depth - 1, origin.getZ() + dz);
                    if (FluidPocketFeature.isReplaceableStratum(level.getBlockState(cursor)) && random.nextInt(3) == 0) {
                        BlockState scorched = random.nextBoolean()
                                ? Blocks.COBBLESTONE.defaultBlockState()
                                : Blocks.GRAVEL.defaultBlockState();
                        level.setBlock(cursor, scorched, 2);
                    }
                } else {
                    cursor.set(origin.getX() + dx, origin.getY() - 1, origin.getZ() + dz);
                    if (FluidPocketFeature.isReplaceableStratum(level.getBlockState(cursor)) && random.nextInt(4) == 0) {
                        level.setBlock(cursor, Blocks.GRAVEL.defaultBlockState(), 2);
                    }
                }
            }
        }

        // Carve the open shaft down to the bottom of the gas vein
        int veinBottomY = Math.max(level.getMinBuildHeight() + 2, bounds.minY());
        for (int y = origin.getY() - 2; y >= veinBottomY; y--) {
            cursor.set(origin.getX(), y, origin.getZ());
            FluidPocketFeature.sealShaftNeighbors(level, cursor, originChunk);
            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
        }

        // Ensure solid rock floor right below the bottom of the shaft
        BlockPos floorPos = new BlockPos(origin.getX(), veinBottomY - 1, origin.getZ());
        if (FluidPocketFeature.isWithinWriteMargin(floorPos, originChunk.x, originChunk.z)
                && !level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)) {
            BlockState baseRock = (floorPos.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState();
            level.setBlock(floorPos, baseRock, 2);
        }

        return true;
    }
}
