package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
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
 * Generates tapered stalagmites made of Potassium Carbonate and Sodium Carbonate on Nether Salt Flat canyon floors.
 */
public class SaltStalagmiteFeature extends Feature<NoneFeatureConfiguration> {
    public SaltStalagmiteFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos surface = SaltFloorUtils.findSaltSurface(level, context.origin(), 4);
        if (surface == null) {
            return false;
        }

        RandomSource random = context.random();
        int height = 3 + random.nextInt(6);
        if (surface.getY() + height >= level.getMaxBuildHeight() - 2) {
            return false;
        }

        int baseRadius = height >= 6 ? 2 : 1;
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

        BlockState potassiumCarbonate = MaterialRegistry.getMaterial("potassium_carbonate").getPart(EiParts.BLOCK).asBlock().defaultBlockState();
        BlockState sodiumCarbonate = MaterialRegistry.getMaterial("sodium_carbonate").getPart(EiParts.BLOCK).asBlock().defaultBlockState();
        boolean mostlyPotassiumCarbonate = random.nextBoolean();

        for (int y = 0; y < height; y++) {
            double progress = y / (double) Math.max(1, height - 1);
            double radius = baseRadius * (1.0D - progress * 0.85D);
            int rInt = (int) Math.ceil(radius);
            for (int dx = -rInt; dx <= rInt; dx++) {
                for (int dz = -rInt; dz <= rInt; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 0.25D) {
                        continue;
                    }
                    cursor.set(surface.getX() + dx, surface.getY() + y, surface.getZ() + dz);
                    if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)) {
                        continue;
                    }
                    BlockState existing = level.getBlockState(cursor);
                    if (existing.isAir() || existing.canBeReplaced()) {
                        boolean usePrimary = random.nextInt(5) != 0;
                        BlockState material = (mostlyPotassiumCarbonate == usePrimary) ? potassiumCarbonate : sodiumCarbonate;
                        level.setBlock(cursor, material, 2);
                    }
                }
            }
        }

        return true;
    }
}
