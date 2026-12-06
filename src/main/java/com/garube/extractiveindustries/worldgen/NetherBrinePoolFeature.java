package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates large shallow pools of Caustic Brine surrounded by occasional Alkali Salt blocks on Nether Salt Flat floors.
 */
public class NetherBrinePoolFeature extends Feature<NoneFeatureConfiguration> {
    public NetherBrinePoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos surface = SaltFloorUtils.findSaltSurface(level, context.origin(), 5);
        if (surface == null) {
            return false;
        }

        RandomSource random = context.random();
        int rx = 5 + random.nextInt(4);
        int rz = 5 + random.nextInt(4);
        int depth = 2 + random.nextInt(2);
        ChunkPos originChunk = new ChunkPos(surface);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.45D) {
                    continue;
                }
                cursor.set(surface.getX() + dx, surface.getY() - 1, surface.getZ() + dz);
                if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)) {
                    return false;
                }
                BlockState ground = level.getBlockState(cursor);
                if (!ground.getFluidState().isEmpty() || (norm <= 0.75D && ground.isAir())) {
                    return false;
                }
                cursor.set(surface.getX() + dx, surface.getY() - depth - 1, surface.getZ() + dz);
                if (norm <= 1.0D && !level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                    return false;
                }
            }
        }

        BlockState causticBrineState = ModBlocks.CAUSTIC_BRINE_BLOCK.get().defaultBlockState();
        BlockState saltState = ModBlocks.HALITE.get().defaultBlockState();
        BlockState alkaliSaltState = ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState();

        for (int dx = -rx - 1; dx <= rx + 1; dx++) {
            for (int dz = -rz - 1; dz <= rz + 1; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.45D) {
                    continue;
                }

                if (norm <= 1.0D) {
                    int localDepth = norm <= 0.6D ? depth : 1;
                    for (int dy = 0; dy <= 2; dy++) {
                        cursor.set(surface.getX() + dx, surface.getY() + dy, surface.getZ() + dz);
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                    for (int dy = -1; dy >= -localDepth; dy--) {
                        cursor.set(surface.getX() + dx, surface.getY() + dy, surface.getZ() + dz);
                        level.setBlock(cursor, causticBrineState, 2);
                    }
                    cursor.set(surface.getX() + dx, surface.getY() - localDepth - 1, surface.getZ() + dz);
                    level.setBlock(cursor, random.nextInt(4) == 0 ? alkaliSaltState : saltState, 2);
                } else {
                    for (int dy = -1; dy >= -depth; dy--) {
                        cursor.set(surface.getX() + dx, surface.getY() + dy, surface.getZ() + dz);
                        if (!level.getBlockState(cursor).is(ModBlocks.CAUSTIC_BRINE_BLOCK.get())) {
                            BlockState rim = (dy == -1 && random.nextInt(5) < 2) ? alkaliSaltState : saltState;
                            level.setBlock(cursor, rim, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}
