package com.garube.extractiveindustries.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Server-safe 47-tile connected-texture state logic for {@link BorosilicateTankBlock}.
 *
 * <p>Adjacent tank blocks connect visually only when they belong to the same multiblock cluster
 * (matching {@link BorosilicateTankBlockEntity#getMasterPos()} when block entities are present).
 */
public final class BorosilicateTankCtm {
    public static final String LOADER_NAME = "borosilicate_tank_ctm";

    public static final int UP = 1 << 0;
    public static final int RIGHT = 1 << 1;
    public static final int DOWN = 1 << 2;
    public static final int LEFT = 1 << 3;
    public static final int UP_RIGHT = 1 << 4;
    public static final int DOWN_RIGHT = 1 << 5;
    public static final int DOWN_LEFT = 1 << 6;
    public static final int UP_LEFT = 1 << 7;

    public static final int TILE_COUNT = 47;

    private static final int[] CANONICAL_MASKS = new int[TILE_COUNT];
    private static final int[] MASK_TO_TILE = new int[256];

    static {
        int index = 0;
        for (int mask = 0; mask < 256; mask++) {
            if (canonicalizeMask(mask) == mask) {
                CANONICAL_MASKS[index] = mask;
                MASK_TO_TILE[mask] = index;
                index++;
            }
        }
        if (index != TILE_COUNT) {
            throw new IllegalStateException("Expected 47 canonical CTM states, found " + index);
        }
        for (int mask = 0; mask < 256; mask++) {
            MASK_TO_TILE[mask] = MASK_TO_TILE[canonicalizeMask(mask)];
        }
    }

    private BorosilicateTankCtm() {
    }

    /**
     * Strips diagonal bits whose corresponding orthogonal edges are not both connected.
     */
    public static int canonicalizeMask(int mask) {
        int canonical = mask & (UP | RIGHT | DOWN | LEFT);
        if ((mask & (UP | RIGHT | UP_RIGHT)) == (UP | RIGHT | UP_RIGHT)) {
            canonical |= UP_RIGHT;
        }
        if ((mask & (DOWN | RIGHT | DOWN_RIGHT)) == (DOWN | RIGHT | DOWN_RIGHT)) {
            canonical |= DOWN_RIGHT;
        }
        if ((mask & (DOWN | LEFT | DOWN_LEFT)) == (DOWN | LEFT | DOWN_LEFT)) {
            canonical |= DOWN_LEFT;
        }
        if ((mask & (UP | LEFT | UP_LEFT)) == (UP | LEFT | UP_LEFT)) {
            canonical |= UP_LEFT;
        }
        return canonical;
    }

    public static int canonicalMaskForTile(int tile) {
        if (tile < 0 || tile >= TILE_COUNT) {
            return 0;
        }
        return CANONICAL_MASKS[tile];
    }

    public static int tileForMask(int mask) {
        return MASK_TO_TILE[mask & 0xFF];
    }

    public static String textureNameForTile(int tile) {
        return tile <= 0 ? "borosilicate_tank" : "borosilicate_tank_ctm_" + tile;
    }

    /**
     * World direction corresponding to the top edge ({@code v = 0}) of a block face in vanilla's {@code FaceInfo} UVs.
     */
    public static Direction upDirection(Direction face) {
        return switch (face) {
            case DOWN -> Direction.SOUTH;
            case UP -> Direction.NORTH;
            case NORTH, SOUTH, WEST, EAST -> Direction.UP;
        };
    }

    /**
     * World direction corresponding to the right edge ({@code u = 16}) of a block face in vanilla's {@code FaceInfo} UVs.
     */
    public static Direction rightDirection(Direction face) {
        return switch (face) {
            case DOWN, UP, SOUTH -> Direction.EAST;
            case NORTH -> Direction.WEST;
            case WEST -> Direction.SOUTH;
            case EAST -> Direction.NORTH;
        };
    }

    public static int computeTileIndex(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face) {
        return tileForMask(computeFaceMask(level, pos, state, face));
    }

    public static int computeFaceMask(BlockAndTintGetter level, BlockPos pos, BlockState state, Direction face) {
        BorosilicateTankBlockEntity selfBe =
                level.getBlockEntity(pos) instanceof BorosilicateTankBlockEntity be ? be : null;

        Direction upDir = upDirection(face);
        Direction rightDir = rightDirection(face);
        Direction downDir = upDir.getOpposite();
        Direction leftDir = rightDir.getOpposite();

        boolean up = doesConnect(level, state, selfBe, pos.relative(upDir));
        boolean right = doesConnect(level, state, selfBe, pos.relative(rightDir));
        boolean down = doesConnect(level, state, selfBe, pos.relative(downDir));
        boolean left = doesConnect(level, state, selfBe, pos.relative(leftDir));

        int mask = 0;
        if (up) {
            mask |= UP;
        }
        if (right) {
            mask |= RIGHT;
        }
        if (down) {
            mask |= DOWN;
        }
        if (left) {
            mask |= LEFT;
        }

        if (up && right && doesConnect(level, state, selfBe, pos.relative(upDir).relative(rightDir))) {
            mask |= UP_RIGHT;
        }
        if (down && right && doesConnect(level, state, selfBe, pos.relative(downDir).relative(rightDir))) {
            mask |= DOWN_RIGHT;
        }
        if (down && left && doesConnect(level, state, selfBe, pos.relative(downDir).relative(leftDir))) {
            mask |= DOWN_LEFT;
        }
        if (up && left && doesConnect(level, state, selfBe, pos.relative(upDir).relative(leftDir))) {
            mask |= UP_LEFT;
        }
        return mask;
    }

    private static boolean doesConnect(
            BlockAndTintGetter level,
            BlockState selfState,
            @Nullable BorosilicateTankBlockEntity selfBe,
            BlockPos neighborPos
    ) {
        BlockState neighborState = level.getBlockState(neighborPos);
        if (!neighborState.is(selfState.getBlock())) {
            return false;
        }
        if (selfBe != null && level.getBlockEntity(neighborPos) instanceof BorosilicateTankBlockEntity neighborBe) {
            return selfBe.getMasterPos().equals(neighborBe.getMasterPos());
        }
        return true;
    }
}
