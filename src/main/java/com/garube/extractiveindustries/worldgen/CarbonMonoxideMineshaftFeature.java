package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Spawns carbon monoxide gas pockets inside mineshaft corridors when a chunk intersects a mineshaft.
 */
public class CarbonMonoxideMineshaftFeature extends Feature<NoneFeatureConfiguration> {
    public CarbonMonoxideMineshaftFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        ChunkAccess chunk = level.getChunk(origin);
        Registry<Structure> structureRegistry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        boolean hasMineshaft = chunk.getAllReferences().keySet().stream()
                .anyMatch(structure -> structureRegistry.getHolder(structureRegistry.getId(structure))
                        .map(holder -> holder.is(StructureTags.MINESHAFT))
                        .orElse(false));
        if (!hasMineshaft) {
            return false;
        }

        int minX = SectionPos.sectionToBlockCoord(chunk.getPos().x);
        int minZ = SectionPos.sectionToBlockCoord(chunk.getPos().z);
        int minY = Math.max(level.getMinBuildHeight() + 4, -52);
        int maxY = Math.min(level.getMaxBuildHeight() - 4, 56);

        BlockState coState = ModBlocks.CARBON_MONOXIDE_BLOCK.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int poolsPlaced = 0;

        for (int y = minY; y <= maxY && poolsPlaced < 6; y++) {
            for (int dx = 1; dx < 15 && poolsPlaced < 6; dx += 2) {
                for (int dz = 1; dz < 15 && poolsPlaced < 6; dz += 2) {
                    cursor.set(minX + dx, y, minZ + dz);
                    if (!isMineshaftIndicator(level.getBlockState(cursor))) {
                        continue;
                    }
                    if (random.nextInt(3) != 0) {
                        continue;
                    }

                    BlockPos poolCenter = cursor.above();
                    if (!CarbonMonoxideCaveFeature.canPlaceGasPool(level, poolCenter)) {
                        poolCenter = cursor.east();
                    }
                    if (CarbonMonoxideCaveFeature.canPlaceGasPool(level, poolCenter)) {
                        placeMineshaftPool(level, poolCenter, coState, 2 + random.nextInt(2), chunk.getPos().x, chunk.getPos().z);
                        poolsPlaced++;
                    }
                }
            }
        }

        return poolsPlaced > 0;
    }

    private static boolean isMineshaftIndicator(BlockState state) {
        return state.is(Blocks.OAK_PLANKS)
                || state.is(Blocks.DARK_OAK_PLANKS)
                || state.is(Blocks.OAK_FENCE)
                || state.is(Blocks.DARK_OAK_FENCE)
                || state.is(Blocks.RAIL);
    }

    private static void placeMineshaftPool(
            WorldGenLevel level,
            BlockPos center,
            BlockState coState,
            int radius,
            int centerChunkX,
            int centerChunkZ
    ) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    pos.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - centerChunkX) <= 1
                            && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - centerChunkZ) <= 1
                            && CarbonMonoxideCaveFeature.canPlaceGasPool(level, pos)) {
                        level.setBlock(pos, coState, 2);
                    }
                }
            }
        }
    }
}
