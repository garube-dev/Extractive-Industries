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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Generates a large vein containing both a primary and secondary ore side by side.
 */
public class PairedOreVeinFeature extends Feature<PairedOreVeinConfiguration> {
    public PairedOreVeinFeature(Codec<PairedOreVeinConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<PairedOreVeinConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        PairedOreVeinConfiguration config = context.config();

        if (origin.getY() <= level.getMinBuildHeight() + 4 || origin.getY() >= level.getMaxBuildHeight() - 4) {
            return false;
        }
        if (!isReplaceableHost(level.getBlockState(origin))) {
            return false;
        }

        int targetCount = config.minBlocks() + random.nextInt(Math.max(1, config.maxBlocks() - config.minBlocks() + 1));
        int radiusSq = config.radius() * config.radius();
        ChunkPos originChunk = new ChunkPos(origin);

        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(origin);
        visited.add(origin);

        int primaryPlaced = 0;
        int secondaryPlaced = 0;
        int totalPlaced = 0;

        while (!queue.isEmpty() && totalPlaced < targetCount) {
            BlockPos pos = queue.poll();
            BlockState hostState = level.getBlockState(pos);
            if (!SaltFloorUtils.isWithinWriteMargin(originChunk, pos) || !isReplaceableHost(hostState)) {
                continue;
            }

            boolean choosePrimary;
            if (primaryPlaced == 0) {
                choosePrimary = true;
            } else if (secondaryPlaced == 0) {
                choosePrimary = false;
            } else {
                choosePrimary = random.nextBoolean();
            }

            boolean isDeepslate = hostState.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
            BlockState oreToPlace = choosePrimary
                    ? (isDeepslate ? config.deepslatePrimaryOre().orElse(config.primaryOre()) : config.primaryOre())
                    : (isDeepslate ? config.deepslateSecondaryOre().orElse(config.secondaryOre()) : config.secondaryOre());
            level.setBlock(pos, oreToPlace, 2);
            if (choosePrimary) {
                primaryPlaced++;
            } else {
                secondaryPlaced++;
            }
            totalPlaced++;

            for (Direction dir : Direction.values()) {
                BlockPos next = pos.relative(dir);
                if (next.distSqr(origin) <= radiusSq && visited.add(next) && random.nextFloat() < 0.72F) {
                    queue.add(next);
                }
            }
        }

        return primaryPlaced > 0 && secondaryPlaced > 0;
    }

    static boolean isReplaceableHost(BlockState state) {
        return state.is(BlockTags.STONE_ORE_REPLACEABLES) || state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
    }
}
