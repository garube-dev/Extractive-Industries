package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates tall crystalline Sylvite pillars rising from Nether Salt Flat canyon floors and hills.
 */
public class SylvitePillarFeature extends Feature<NoneFeatureConfiguration> {
    public SylvitePillarFeature(Codec<NoneFeatureConfiguration> codec) {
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
        int height = 6 + random.nextInt(9);
        if (surface.getY() + height >= level.getMaxBuildHeight() - 2) {
            return false;
        }

        int baseRadius = height >= 10 ? 2 : 1;
        ChunkPos originChunk = new ChunkPos(surface);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -baseRadius; dx <= baseRadius; dx++) {
            for (int dz = -baseRadius; dz <= baseRadius; dz++) {
                cursor.set(surface.getX() + dx, surface.getY() - 1, surface.getZ() + dz);
                if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)
                        || !level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                    return false;
                }
            }
        }

        BlockState potassiumChloride = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_chloride")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock()
                .defaultBlockState();
        BlockState potassiumCarbonate = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock()
                .defaultBlockState();
        BlockState alkaliSalt = ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState();

        for (int y = 0; y < height; y++) {
            double progress = y / (double) Math.max(1, height - 1);
            double radius;
            if (y <= 1) {
                radius = baseRadius;
            } else if (y >= height - 2) {
                radius = Math.max(0.75D, baseRadius * 0.65D);
            } else {
                radius = Math.max(1.0D, baseRadius * (0.95D - progress * 0.25D));
            }

            int rInt = (int) Math.ceil(radius);
            for (int dx = -rInt; dx <= rInt; dx++) {
                for (int dz = -rInt; dz <= rInt; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 0.3D) {
                        continue;
                    }
                    cursor.set(surface.getX() + dx, surface.getY() + y, surface.getZ() + dz);
                    if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)) {
                        continue;
                    }
                    BlockState existing = level.getBlockState(cursor);
                    if (existing.isAir() || existing.canBeReplaced()) {
                        BlockState material = potassiumChloride;
                        if (y <= 1 && random.nextInt(6) == 0) {
                            material = random.nextBoolean() ? alkaliSalt : potassiumCarbonate;
                        }
                        level.setBlock(cursor, material, 2);
                    }
                }
            }
        }

        return true;
    }
}
