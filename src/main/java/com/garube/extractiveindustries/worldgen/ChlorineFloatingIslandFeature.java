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
 * Generates small floating salt islands suspended in Nether Salt Flat caverns
 * with a chlorine gas pool spilling over a breached rim edge.
 */
public class ChlorineFloatingIslandFeature extends Feature<NoneFeatureConfiguration> {
    public ChlorineFloatingIslandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() <= level.getMinBuildHeight() + 12 || origin.getY() >= level.getMaxBuildHeight() - 8) {
            return false;
        }

        int rx = 3 + random.nextInt(2);
        int rz = 3 + random.nextInt(2);
        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        // Confirm the island is genuinely suspended in open cavern air above and below.
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.05D) {
                    continue;
                }
                for (int dy = -6; dy <= 3; dy++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)
                            || !level.getBlockState(cursor).isAir()) {
                        return false;
                    }
                }
            }
        }

        BlockState salt = ModBlocks.HALITE.get().defaultBlockState();
        BlockState potassiumChloride = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_chloride")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock()
                .defaultBlockState();
        BlockState alkaliSalt = ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState();
        BlockState potassiumCarbonate = com.garube.extractiveindustries.materials.MaterialRegistry
                .getMaterial("potassium_carbonate")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.BLOCK)
                .asBlock()
                .defaultBlockState();
        BlockState chlorine = ModBlocks.CHLORINE_BLOCK.get().defaultBlockState();

        // Build tapered floating island body with a rimmed top basin.
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double norm = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
                if (norm > 1.05D) {
                    continue;
                }

                int undersideDepth = Math.max(1, (int) Math.round((1.0D - norm) * 3.2D) + random.nextInt(2));
                for (int dy = 0; dy >= -undersideDepth; dy--) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState block;
                    if (dy == -undersideDepth && random.nextInt(5) == 0) {
                        block = potassiumCarbonate;
                    } else if (dy == 0 && random.nextInt(4) == 0) {
                        block = alkaliSalt;
                    } else {
                        block = random.nextInt(6) == 0 ? potassiumChloride : salt;
                    }
                    level.setBlock(cursor, block, 2);
                }

                // Raised crater rim along the outer ring (0.45 < norm <= 1.05) and chlorine pool inside.
                cursor.set(origin.getX() + dx, origin.getY() + 1, origin.getZ() + dz);
                if (norm <= 0.45D) {
                    level.setBlock(cursor, chlorine, 2);
                    level.scheduleTick(cursor, chlorine.getBlock(), 1);
                } else {
                    level.setBlock(cursor, random.nextInt(3) == 0 ? alkaliSalt : salt, 2);
                }
            }
        }

        // Breach 1-2 rim sides with a notched spillway so dense chlorine gas leaks off the island.
        Direction primarySpill = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction[] spillDirs = random.nextBoolean()
                ? new Direction[]{primarySpill}
                : new Direction[]{primarySpill, primarySpill.getClockWise()};
        for (Direction dir : spillDirs) {
            for (int step = 1; step <= Math.max(rx, rz); step++) {
                cursor.set(origin.getX() + dir.getStepX() * step, origin.getY() + 1, origin.getZ() + dir.getStepZ() * step);
                if (!SaltFloorUtils.isWithinWriteMargin(originChunk, cursor)) {
                    break;
                }
                if (level.getBlockState(cursor).is(ModBlocks.HALITE.get())
                        || level.getBlockState(cursor).is(potassiumChloride.getBlock())
                        || level.getBlockState(cursor).is(ModBlocks.ALKALI_SALT_SAND.get())
                        || level.getBlockState(cursor).isAir()) {
                    level.setBlock(cursor, chlorine, 2);
                    level.scheduleTick(cursor, chlorine.getBlock(), 1);
                }
            }
            BlockPos dropPos = origin.relative(dir, Math.max(rx, rz) + 1);
            if (SaltFloorUtils.isWithinWriteMargin(originChunk, dropPos) && level.getBlockState(dropPos).isAir()) {
                level.setBlock(dropPos, chlorine, 2);
                level.scheduleTick(dropPos, chlorine.getBlock(), 1);
            }
        }

        return true;
    }
}
