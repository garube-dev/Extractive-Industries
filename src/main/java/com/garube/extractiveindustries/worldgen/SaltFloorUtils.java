package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Shared placement helpers for features generating on Nether Salt Flat canyon floors.
 */
final class SaltFloorUtils {
    private SaltFloorUtils() {
    }

    static @Nullable BlockPos findSaltSurface(WorldGenLevel level, BlockPos origin, int verticalRange) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy <= verticalRange; dy++) {
            for (int sign : dy == 0 ? new int[]{0} : new int[]{1, -1}) {
                int y = origin.getY() + dy * sign;
                if (y <= level.getMinBuildHeight() + 3 || y >= level.getMaxBuildHeight() - 2) {
                    continue;
                }
                cursor.set(origin.getX(), y, origin.getZ());
                BlockState atPos = level.getBlockState(cursor);
                BlockState below = level.getBlockState(cursor.below());
                if ((atPos.isAir() || atPos.canBeReplaced())
                        && (below.is(ModBlocks.HALITE.get()) || below.is(ModBlocks.ALKALI_SALT_SAND.get()))) {
                    return cursor.immutable();
                }
            }
        }
        return null;
    }

    static boolean isWithinWriteMargin(ChunkPos originChunk, BlockPos pos) {
        return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - originChunk.x) <= 1
                && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - originChunk.z) <= 1;
    }
}
