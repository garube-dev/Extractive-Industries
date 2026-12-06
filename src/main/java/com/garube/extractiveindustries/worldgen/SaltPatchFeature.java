package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * Places irregular surface patches of specialized salt sands (such as Alkali Salt Sand
 * or rarer Lithium Salt Sand) flush with the Overworld Salt Flat crust, avoiding brine lakes.
 */
public class SaltPatchFeature extends Feature<SaltPatchConfiguration> {
    public SaltPatchFeature(Codec<SaltPatchConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<SaltPatchConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        SaltPatchConfiguration config = context.config();
        RandomSource random = context.random();

        if (origin.getY() <= level.getMinBuildHeight() + 4 || origin.getY() >= level.getMaxBuildHeight() - 2) {
            return false;
        }

        BlockState centerGround = level.getBlockState(origin.below());
        if (!isReplaceableSaltSurface(centerGround) || !level.getBlockState(origin).getFluidState().isEmpty()) {
            return false;
        }

        int radius = config.minRadius()
                + random.nextInt(Math.max(1, config.maxRadius() - config.minRadius() + 1));
        int maxScan = radius + 2;
        double phaseA = random.nextDouble() * Math.PI * 2.0D;
        double phaseB = random.nextDouble() * Math.PI * 2.0D;
        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean placedAny = false;

        for (int dx = -maxScan; dx <= maxScan; dx++) {
            for (int dz = -maxScan; dz <= maxScan; dz++) {
                double angle = Math.atan2(dz, dx);
                double wobble = 1.0D
                        + 0.18D * Math.sin(angle * 3.0D + phaseA)
                        + 0.12D * Math.cos(angle * 5.0D + phaseB);
                double effectiveRadius = radius * wobble;
                if (dx * dx + dz * dz > effectiveRadius * effectiveRadius) {
                    continue;
                }

                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                cursor.set(wx, origin.getY(), wz);
                if (!isWithinWriteMargin(originChunk, cursor)) {
                    continue;
                }

                // Locate top exposed salt-sand crust near origin Y while skipping flooded lake columns.
                for (int sy = 2; sy >= -2; sy--) {
                    int surfaceAirY = origin.getY() + sy;
                    cursor.set(wx, surfaceAirY, wz);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.getFluidState().isEmpty()) {
                        break;
                    }
                    if (!above.isAir() && !above.canBeReplaced()) {
                        continue;
                    }
                    BlockState topSolid = level.getBlockState(cursor.below());
                    if (isReplaceableSaltSurface(topSolid)) {
                        for (int d = 1; d <= config.depth(); d++) {
                            BlockPos targetPos = cursor.below(d);
                            BlockState current = level.getBlockState(targetPos);
                            if (d == 1 || isReplaceableSaltSurface(current)) {
                                level.setBlock(targetPos, config.patchBlock(), 2);
                                placedAny = true;
                            }
                        }
                        break;
                    }
                }
            }
        }

        return placedAny;
    }

    private static boolean isReplaceableSaltSurface(BlockState state) {
        return state.is(ModBlocks.SALT_SAND.get())
                || state.is(ModBlocks.HALITE.get())
                || state.is(ModBlocks.ALKALI_SALT_SAND.get());
    }

    private static boolean isWithinWriteMargin(ChunkPos originChunk, BlockPos pos) {
        return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - originChunk.x) <= 1
                && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - originChunk.z) <= 1;
    }
}
