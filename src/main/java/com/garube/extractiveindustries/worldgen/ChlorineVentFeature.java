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
 * Generates rare small mineral vents that emit Chlorine gas on Nether Salt Flat canyon floors.
 */
public class ChlorineVentFeature extends Feature<NoneFeatureConfiguration> {
    public ChlorineVentFeature(Codec<NoneFeatureConfiguration> codec) {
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
        ChunkPos originChunk = new ChunkPos(surface);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                cursor.set(surface.getX() + dx, surface.getY() - 1, surface.getZ() + dz);
                if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)
                        || !level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                    return false;
                }
            }
        }

        BlockState salt = ModBlocks.HALITE.get().defaultBlockState();
        BlockState alkaliSalt = ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState();
        BlockState potassiumCarbonate = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock()
                .defaultBlockState();
        BlockState chlorine = ModBlocks.CHLORINE_BLOCK.get().defaultBlockState();

        // Build a small vent rim and deeper mineral throat so dense chlorine gas pools out of the vent.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                cursor.set(surface.getX() + dx, surface.getY(), surface.getZ() + dz);
                if (level.getBlockState(cursor).isAir() || level.getBlockState(cursor).canBeReplaced()) {
                    BlockState rim = random.nextInt(3) == 0 ? potassiumCarbonate : (random.nextBoolean() ? alkaliSalt : salt);
                    level.setBlock(cursor, rim, 2);
                }
                cursor.set(surface.getX() + dx, surface.getY() - 1, surface.getZ() + dz);
                level.setBlock(cursor, random.nextBoolean() ? alkaliSalt : salt, 2);
            }
        }

        for (int dy = -2; dy <= 1; dy++) {
            cursor.set(surface.getX(), surface.getY() + dy, surface.getZ());
            level.setBlock(cursor, chlorine, 2);
            if (dy == 1) {
                level.scheduleTick(cursor, chlorine.getBlock(), 1);
            }
        }

        return true;
    }
}
