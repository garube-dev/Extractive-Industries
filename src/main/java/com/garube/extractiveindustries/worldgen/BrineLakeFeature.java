package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates shallow brine evaporation lakes flush with the salt crust in Salt Flat biomes.
 */
public class BrineLakeFeature extends Feature<NoneFeatureConfiguration> {
    public BrineLakeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() <= level.getMinBuildHeight() + 3) {
            return false;
        }

        BlockState groundState = level.getBlockState(origin.below());
        if (!groundState.is(ModBlocks.HALITE.get()) && !groundState.is(ModBlocks.ALKALI_SALT.get())) {
            return false;
        }

        int rx = 5 + random.nextInt(4);
        int rz = 5 + random.nextInt(4);
        int depth = 2 + random.nextInt(2);
        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        // Confirm flat, solid support across the pool footprint before carving.
        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.35D) {
                    continue;
                }
                cursor.set(origin.getX() + dx, origin.getY() - 1, origin.getZ() + dz);
                if (!isWithinWriteMargin(originChunk, cursor)) {
                    return false;
                }
                BlockState topState = level.getBlockState(cursor);
                if (topState.isAir() || !topState.getFluidState().isEmpty()) {
                    return false;
                }
                cursor.set(origin.getX() + dx, origin.getY() - depth - 1, origin.getZ() + dz);
                if (!level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                    return false;
                }
            }
        }

        BlockState brineState = ModBlocks.BRINE_BLOCK.get().defaultBlockState();
        BlockState saltState = ModBlocks.HALITE.get().defaultBlockState();
        BlockState alkaliSaltState = ModBlocks.ALKALI_SALT.get().defaultBlockState();

        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.35D) {
                    continue;
                }

                if (norm <= 1.0D) {
                    int localDepth = norm <= 0.55D ? depth : 1;
                    for (int dy = 0; dy <= 1; dy++) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                    for (int dy = -1; dy >= -localDepth; dy--) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        level.setBlock(cursor, brineState, 2);
                    }
                    cursor.set(origin.getX() + dx, origin.getY() - localDepth - 1, origin.getZ() + dz);
                    level.setBlock(cursor, random.nextInt(5) == 0 ? alkaliSaltState : saltState, 2);
                } else {
                    for (int dy = -1; dy >= -depth; dy--) {
                        cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        BlockState existing = level.getBlockState(cursor);
                        if (!existing.is(ModBlocks.BRINE_BLOCK.get())) {
                            BlockState rim = (dy == -1 && random.nextInt(5) == 0) ? alkaliSaltState : saltState;
                            level.setBlock(cursor, rim, 2);
                        }
                    }
                }
            }
        }

        return true;
    }

    private static boolean isWithinWriteMargin(ChunkPos originChunk, BlockPos pos) {
        return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - originChunk.x) <= 1
                && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - originChunk.z) <= 1;
    }
}
