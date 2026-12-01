package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Industrial gantry frame block that connects cleanly along edges to adjacent frame and quarry blocks.
 */
public class QuarryFrameBlock extends Block {
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty UP = PipeBlock.UP;
    public static final BooleanProperty DOWN = PipeBlock.DOWN;

    private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape CORE_SHAPE = Block.box(5.0D, 5.0D, 5.0D, 11.0D, 11.0D, 11.0D);

    public QuarryFrameBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition.any()
                        .setValue(NORTH, false)
                        .setValue(EAST, false)
                        .setValue(SOUTH, false)
                        .setValue(WEST, false)
                        .setValue(UP, false)
                        .setValue(DOWN, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateConnections(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.isClientSide && !oldState.is(this)) {
            BlockState updated = updateConnections(level, pos, state);
            if (!updated.equals(state)) {
                level.setBlock(pos, updated, 3);
            }
        }
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction facing,
            BlockState facingState,
            LevelAccessor level,
            BlockPos currentPos,
            BlockPos facingPos
    ) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(facing), connectsTo(facingState));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE_SHAPE;
        if (state.getValue(NORTH)) shape = Shapes.or(shape, Block.box(5.0D, 5.0D, 0.0D, 11.0D, 11.0D, 5.0D));
        if (state.getValue(SOUTH)) shape = Shapes.or(shape, Block.box(5.0D, 5.0D, 11.0D, 11.0D, 11.0D, 16.0D));
        if (state.getValue(WEST)) shape = Shapes.or(shape, Block.box(0.0D, 5.0D, 5.0D, 5.0D, 11.0D, 11.0D));
        if (state.getValue(EAST)) shape = Shapes.or(shape, Block.box(11.0D, 5.0D, 5.0D, 16.0D, 11.0D, 11.0D));
        if (state.getValue(DOWN)) shape = Shapes.or(shape, Block.box(5.0D, 0.0D, 5.0D, 11.0D, 5.0D, 11.0D));
        if (state.getValue(UP)) shape = Shapes.or(shape, Block.box(5.0D, 11.0D, 5.0D, 11.0D, 16.0D, 11.0D));
        return shape;
    }

    private BlockState updateConnections(BlockGetter level, BlockPos pos, BlockState state) {
        BlockState result = state;
        for (Direction direction : Direction.values()) {
            BlockState neighbor = level.getBlockState(pos.relative(direction));
            result = result.setValue(PROPERTY_BY_DIRECTION.get(direction), connectsTo(neighbor));
        }
        return result;
    }

    private static boolean connectsTo(BlockState neighbor) {
        return neighbor.is(ModBlocks.QUARRY_FRAME.get())
                || neighbor.is(ModBlocks.QUARRY.get())
                || neighbor.is(ModBlocks.TUNNEL_BORER.get());
    }
}
