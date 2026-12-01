package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Spawns pooling patches of heavier-than-air carbon monoxide on underground cave floors.
 */
public class CarbonMonoxideCaveFeature extends Feature<NoneFeatureConfiguration> {
    public CarbonMonoxideCaveFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos caveFloor = findCaveFloor(level, origin);
        if (caveFloor == null) {
            return false;
        }

        int centerChunkX = SectionPos.blockToSectionCoord(origin.getX());
        int centerChunkZ = SectionPos.blockToSectionCoord(origin.getZ());
        int radius = Mth.nextInt(random, 5, 8);
        BlockState coState = ModBlocks.CARBON_MONOXIDE_BLOCK.get().defaultBlockState();
        boolean placed = false;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 2) {
                    continue;
                }
                for (int dy = -2; dy <= 2; dy++) {
                    cursor.set(caveFloor.getX() + dx, caveFloor.getY() + dy, caveFloor.getZ() + dz);
                    if (Math.abs(SectionPos.blockToSectionCoord(cursor.getX()) - centerChunkX) > 1
                            || Math.abs(SectionPos.blockToSectionCoord(cursor.getZ()) - centerChunkZ) > 1) {
                        continue;
                    }
                    if (canPlaceGasPool(level, cursor)) {
                        level.setBlock(cursor, coState, 2);
                        placed = true;
                    }
                }
            }
        }
        return placed;
    }

    private static BlockPos findCaveFloor(WorldGenLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos cursor = origin.mutable();
        for (int dy = 6; dy >= -12; dy--) {
            cursor.setY(origin.getY() + dy);
            if (cursor.getY() <= level.getMinBuildHeight() + 2 || cursor.getY() >= level.getMaxBuildHeight() - 2) {
                continue;
            }
            if (canPlaceGasPool(level, cursor)) {
                return cursor.immutable();
            }
        }
        return null;
    }

    static boolean canPlaceGasPool(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.isAir()) {
            return false;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        return belowState.isFaceSturdy(level, below, Direction.UP) && belowState.getFluidState().isEmpty();
    }
}
