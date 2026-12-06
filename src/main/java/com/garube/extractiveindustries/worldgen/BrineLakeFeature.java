package com.garube.extractiveindustries.worldgen;

import com.garube.extractiveindustries.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates very large organic brine evaporation lakes with occasional alkali salt deposits
 * around the shorelines across Overworld Salt Flat biomes.
 */
public class BrineLakeFeature extends Feature<NoneFeatureConfiguration> {
    public BrineLakeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (origin.getY() <= level.getMinBuildHeight() + 5) {
            return false;
        }

        BlockState groundState = level.getBlockState(origin.below());
        if (!isSaltGround(groundState) || !level.getBlockState(origin).getFluidState().isEmpty()) {
            return false;
        }

        int waterY = origin.getY() - 1;
        int rx = 11 + random.nextInt(7);
        int rz = 11 + random.nextInt(7);
        int depth = 1 + random.nextInt(2);
        double phaseA = random.nextDouble() * Math.PI * 2.0D;
        double phaseB = random.nextDouble() * Math.PI * 2.0D;
        ChunkPos originChunk = new ChunkPos(origin);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        // Confirm solid salt support under the center core (tolerating gentle 1-block desert slopes).
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 9) {
                    continue;
                }
                cursor.set(origin.getX() + dx, waterY, origin.getZ() + dz);
                if (!isWithinWriteMargin(originChunk, cursor)) {
                    return false;
                }
                int localTopY = findSurfaceSolidY(level, origin.getX() + dx, waterY, origin.getZ() + dz);
                if (localTopY == Integer.MIN_VALUE || localTopY < waterY - 2) {
                    return false;
                }
                cursor.set(origin.getX() + dx, waterY - depth - 1, origin.getZ() + dz);
                if (!level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                    return false;
                }
            }
        }

        int maxExtentX = (int) Math.ceil(rx * 1.35D) + 2;
        int maxExtentZ = (int) Math.ceil(rz * 1.35D) + 2;
        int widthX = maxExtentX * 2 + 1;
        int widthZ = maxExtentZ * 2 + 1;

        double[][] norms = new double[widthX][widthZ];
        boolean[][] wantsBrine = new boolean[widthX][widthZ];
        boolean[][] solidTerrain = new boolean[widthX][widthZ];

        for (int dx = -maxExtentX; dx <= maxExtentX; dx++) {
            int ix = dx + maxExtentX;
            for (int dz = -maxExtentZ; dz <= maxExtentZ; dz++) {
                int iz = dz + maxExtentZ;
                double norm = computeWarpedNorm(dx, dz, rx, rz, phaseA, phaseB);
                norms[ix][iz] = norm;
                if (norm > 1.35D) {
                    continue;
                }
                cursor.set(origin.getX() + dx, waterY, origin.getZ() + dz);
                if (!isWithinWriteMargin(originChunk, cursor)) {
                    continue;
                }
                int localTopY = findSurfaceSolidY(level, origin.getX() + dx, waterY, origin.getZ() + dz);
                if (localTopY == Integer.MIN_VALUE || localTopY < waterY - 2) {
                    continue;
                }
                solidTerrain[ix][iz] = true;
                if (norm <= 1.0D) {
                    int localDepth = computeLocalDepth(norm, depth);
                    cursor.set(origin.getX() + dx, waterY - localDepth - 1, origin.getZ() + dz);
                    if (level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP)) {
                        wantsBrine[ix][iz] = true;
                    }
                }
            }
        }

        boolean[][] placeBrine = new boolean[widthX][widthZ];
        boolean placedAnyBrine = false;
        for (int ix = 1; ix < widthX - 1; ix++) {
            for (int iz = 1; iz < widthZ - 1; iz++) {
                if (!wantsBrine[ix][iz]) {
                    continue;
                }
                if ((wantsBrine[ix - 1][iz] || solidTerrain[ix - 1][iz])
                        && (wantsBrine[ix + 1][iz] || solidTerrain[ix + 1][iz])
                        && (wantsBrine[ix][iz - 1] || solidTerrain[ix][iz - 1])
                        && (wantsBrine[ix][iz + 1] || solidTerrain[ix][iz + 1])) {
                    placeBrine[ix][iz] = true;
                    placedAnyBrine = true;
                }
            }
        }
        if (!placedAnyBrine) {
            return false;
        }

        BlockState brineState = ModBlocks.BRINE_BLOCK.get().defaultBlockState();
        BlockState haliteState = ModBlocks.HALITE.get().defaultBlockState();
        BlockState saltSandState = ModBlocks.SALT_SAND.get().defaultBlockState();
        BlockState alkaliSaltState = ModBlocks.ALKALI_SALT_SAND.get().defaultBlockState();

        for (int dx = -maxExtentX; dx <= maxExtentX; dx++) {
            int ix = dx + maxExtentX;
            for (int dz = -maxExtentZ; dz <= maxExtentZ; dz++) {
                int iz = dz + maxExtentZ;
                if (!solidTerrain[ix][iz]) {
                    continue;
                }
                double norm = norms[ix][iz];
                int wx = origin.getX() + dx;
                int wz = origin.getZ() + dz;
                if (placeBrine[ix][iz]) {
                    int localDepth = computeLocalDepth(norm, depth);
                    for (int y = waterY + 1; y <= waterY + 4; y++) {
                        cursor.set(wx, y, wz);
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                    for (int y = waterY; y >= waterY - localDepth + 1; y--) {
                        cursor.set(wx, y, wz);
                        level.setBlock(cursor, brineState, 2);
                    }
                    cursor.set(wx, waterY - localDepth, wz);
                    level.setBlock(cursor, random.nextInt(6) == 0 ? alkaliSaltState : haliteState, 2);
                } else if (norm <= 1.28D || touchesBrine(placeBrine, ix, iz)) {
                    for (int y = waterY; y >= waterY - depth; y--) {
                        cursor.set(wx, y, wz);
                        BlockState existing = level.getBlockState(cursor);
                        if (!existing.is(ModBlocks.BRINE_BLOCK.get())
                                && (existing.isAir() || y >= waterY - depth + 1 || existing.is(ModBlocks.SALT_SAND.get()))) {
                            BlockState rim = (y == waterY && random.nextInt(3) == 0) ? saltSandState : haliteState;
                            level.setBlock(cursor, rim, 2);
                        }
                    }
                }
            }
        }

        placeShorelineAlkaliDeposits(level, origin, originChunk, random, rx, rz, phaseA, phaseB,
                maxExtentX, maxExtentZ, widthX, widthZ, placeBrine, brineState.getBlock(), alkaliSaltState);
        return true;
    }

    private static int findSurfaceSolidY(WorldGenLevel level, int x, int referenceY, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = referenceY + 3; y >= referenceY - 2; y--) {
            cursor.set(x, y, z);
            BlockState state = level.getBlockState(cursor);
            if (!state.getFluidState().isEmpty()) {
                return Integer.MIN_VALUE;
            }
            if (!state.isAir() && !state.canBeReplaced()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static boolean isSaltGround(BlockState state) {
        return state.is(ModBlocks.SALT_SAND.get())
                || state.is(ModBlocks.HALITE.get())
                || state.is(ModBlocks.ALKALI_SALT_SAND.get());
    }

    private static double computeWarpedNorm(int dx, int dz, int rx, int rz, double phaseA, double phaseB) {
        double angle = Math.atan2(dz, dx);
        double wobble = 1.0D
                + 0.14D * Math.sin(angle * 3.0D + phaseA)
                + 0.08D * Math.cos(angle * 5.0D + phaseB);
        double base = (dx * dx) / (double) (rx * rx) + (dz * dz) / (double) (rz * rz);
        return base / (wobble * wobble);
    }

    private static int computeLocalDepth(double norm, int depth) {
        if (norm <= 0.50D) {
            return depth;
        }
        return 1;
    }

    private static boolean touchesBrine(boolean[][] placeBrine, int ix, int iz) {
        return (ix > 0 && placeBrine[ix - 1][iz])
                || (ix + 1 < placeBrine.length && placeBrine[ix + 1][iz])
                || (iz > 0 && placeBrine[ix][iz - 1])
                || (iz + 1 < placeBrine[0].length && placeBrine[ix][iz + 1]);
    }

    private static void placeShorelineAlkaliDeposits(
            WorldGenLevel level,
            BlockPos origin,
            ChunkPos originChunk,
            RandomSource random,
            int rx,
            int rz,
            double phaseA,
            double phaseB,
            int maxExtentX,
            int maxExtentZ,
            int widthX,
            int widthZ,
            boolean[][] placeBrine,
            net.minecraft.world.level.block.Block brineBlock,
            BlockState alkaliSaltState
    ) {
        int clusterCount = 2 + random.nextInt(3);
        double startAngle = random.nextDouble() * Math.PI * 2.0D;
        double step = (Math.PI * 2.0D) / clusterCount;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int i = 0; i < clusterCount; i++) {
            double theta = startAngle + i * step + (random.nextDouble() - 0.5D) * step * 0.45D;
            double cos = Math.cos(theta);
            double sin = Math.sin(theta);

            // Walk outward from the basin center along theta to find the actual shoreline edge.
            int lastBrineDist = 0;
            int maxRay = Math.max(maxExtentX, maxExtentZ);
            for (int r = 1; r <= maxRay; r++) {
                int dx = (int) Math.round(cos * r);
                int dz = (int) Math.round(sin * r);
                int gix = dx + maxExtentX;
                int giz = dz + maxExtentZ;
                if (gix < 0 || gix >= widthX || giz < 0 || giz >= widthZ) {
                    break;
                }
                if (placeBrine[gix][giz]) {
                    lastBrineDist = r;
                }
            }
            if (lastBrineDist <= 0) {
                continue;
            }

            int depositDist = lastBrineDist + 1 + random.nextInt(2);
            int cx = origin.getX() + (int) Math.round(cos * depositDist);
            int cz = origin.getZ() + (int) Math.round(sin * depositDist);

            for (int ox = -2; ox <= 2; ox++) {
                for (int oz = -2; oz <= 2; oz++) {
                    int d2 = ox * ox + oz * oz;
                    if (d2 > 5 || (d2 == 5 && random.nextBoolean())) {
                        continue;
                    }
                    int px = cx + ox;
                    int pz = cz + oz;
                    int gix = (px - origin.getX()) + maxExtentX;
                    int giz = (pz - origin.getZ()) + maxExtentZ;
                    if (gix >= 0 && gix < widthX && giz >= 0 && giz < widthZ && placeBrine[gix][giz]) {
                        continue;
                    }
                    cursor.set(px, origin.getY() - 1, pz);
                    if (!isWithinWriteMargin(originChunk, cursor)) {
                        continue;
                    }
                    for (int sy = 2; sy >= -2; sy--) {
                        int surfaceY = origin.getY() + sy;
                        cursor.set(px, surfaceY, pz);
                        BlockState above = level.getBlockState(cursor);
                        BlockState below = level.getBlockState(cursor.below());
                        if (!above.is(brineBlock) && (above.isAir() || above.canBeReplaced()) && isSaltGround(below)) {
                            level.setBlock(cursor.below(), alkaliSaltState, 2);
                            if (d2 <= 2 && !level.getBlockState(cursor.below(2)).is(brineBlock)) {
                                level.setBlock(cursor.below(2), alkaliSaltState, 2);
                            }
                            if (d2 <= 1 && above.isAir() && random.nextInt(2) == 0 && !isAdjacentToBrine(level, cursor, brineBlock)) {
                                level.setBlock(cursor, alkaliSaltState, 2);
                            }
                            break;
                        }
                    }
                }
            }
        }
    }

    private static boolean isAdjacentToBrine(WorldGenLevel level, BlockPos pos, net.minecraft.world.level.block.Block brineBlock) {
        return level.getBlockState(pos.below().north()).is(brineBlock)
                || level.getBlockState(pos.below().south()).is(brineBlock)
                || level.getBlockState(pos.below().east()).is(brineBlock)
                || level.getBlockState(pos.below().west()).is(brineBlock);
    }

    private static boolean isWithinWriteMargin(ChunkPos originChunk, BlockPos pos) {
        return Math.abs(SectionPos.blockToSectionCoord(pos.getX()) - originChunk.x) <= 1
                && Math.abs(SectionPos.blockToSectionCoord(pos.getZ()) - originChunk.z) <= 1;
    }
}
