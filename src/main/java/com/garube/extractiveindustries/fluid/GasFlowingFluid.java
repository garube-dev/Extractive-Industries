package com.garube.extractiveindustries.fluid;

import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanMap;
import it.unimi.dsi.fastutil.shorts.Short2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * A lighter-than-air {@link BaseFlowingFluid} that spreads upwards toward ceilings and the sky
 * instead of flowing downwards. Uses {@link #FALLING} to represent a vertically rising gas column.
 */
public abstract class GasFlowingFluid extends BaseFlowingFluid {
    private static final int OCCLUSION_CACHE_SIZE = 200;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey>> GAS_OCCLUSION_CACHE =
            ThreadLocal.withInitial(() -> {
                Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey> map =
                        new Object2ByteLinkedOpenHashMap<>(OCCLUSION_CACHE_SIZE) {
                            @Override
                            protected void rehash(int newSize) {
                            }
                        };
                map.defaultReturnValue((byte) 127);
                return map;
            });

    protected GasFlowingFluid(Properties properties) {
        super(properties);
    }

    @Override
    public Vec3 getFlow(BlockGetter blockReader, BlockPos pos, FluidState fluidState) {
        double dx = 0.0;
        double dz = 0.0;
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            mutablePos.setWithOffset(pos, direction);
            FluidState neighborState = blockReader.getFluidState(mutablePos);
            if (affectsGasFlow(neighborState)) {
                float neighborHeight = neighborState.getOwnHeight();
                float delta = 0.0F;
                if (neighborHeight == 0.0F) {
                    if (blockReader.getBlockState(mutablePos).getCollisionShape(blockReader, mutablePos).isEmpty()) {
                        BlockPos aboveNeighbor = mutablePos.above();
                        FluidState aboveNeighborFluid = blockReader.getFluidState(aboveNeighbor);
                        if (affectsGasFlow(aboveNeighborFluid)) {
                            neighborHeight = aboveNeighborFluid.getOwnHeight();
                            if (neighborHeight > 0.0F) {
                                delta = fluidState.getOwnHeight() - (neighborHeight - 0.8888889F);
                            }
                        }
                    }
                } else if (neighborHeight > 0.0F) {
                    delta = fluidState.getOwnHeight() - neighborHeight;
                }

                if (delta != 0.0F) {
                    dx += (double) ((float) direction.getStepX() * delta);
                    dz += (double) ((float) direction.getStepZ() * delta);
                }
            }
        }

        Vec3 flow = new Vec3(dx, 0.0, dz);
        if (fluidState.getValue(FALLING)) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                mutablePos.setWithOffset(pos, direction);
                if (isSolidFace(blockReader, mutablePos, direction)
                        || isSolidFace(blockReader, mutablePos.below(), direction)) {
                    flow = flow.normalize().add(0.0, 6.0, 0.0);
                    break;
                }
            }
        }

        return flow.normalize();
    }

    private boolean affectsGasFlow(FluidState state) {
        return state.isEmpty() || state.getType().isSame(this);
    }

    @Override
    protected boolean isSolidFace(BlockGetter level, BlockPos neighborPos, Direction side) {
        BlockState blockState = level.getBlockState(neighborPos);
        FluidState fluidState = level.getFluidState(neighborPos);
        if (fluidState.getType().isSame(this)) {
            return false;
        } else if (side == Direction.DOWN) {
            return true;
        } else {
            return !(blockState.getBlock() instanceof IceBlock) && blockState.isFaceSturdy(level, neighborPos, side);
        }
    }

    @Override
    protected void spread(Level level, BlockPos pos, FluidState state) {
        if (state.isEmpty()) {
            return;
        }

        BlockState currentBlockState = level.getBlockState(pos);
        BlockPos abovePos = pos.above();
        if (!level.isOutsideBuildHeight(abovePos)) {
            BlockState aboveBlockState = level.getBlockState(abovePos);
            FluidState newFluid = getNewLiquid(level, abovePos, aboveBlockState);
            if (canSpreadTo(
                    level,
                    pos,
                    currentBlockState,
                    Direction.UP,
                    abovePos,
                    aboveBlockState,
                    level.getFluidState(abovePos),
                    newFluid.getType()
            )) {
                spreadTo(level, abovePos, aboveBlockState, Direction.UP, newFluid);
                if (gasSourceNeighborCount(level, pos) >= 3) {
                    spreadGasToSides(level, pos, state, currentBlockState);
                }
            } else if (state.isSource() || !isGasHole(level, newFluid.getType(), pos, currentBlockState, abovePos, aboveBlockState)) {
                spreadGasToSides(level, pos, state, currentBlockState);
            }
        } else {
            spreadGasToSides(level, pos, state, currentBlockState);
        }
    }

    private void spreadGasToSides(Level level, BlockPos pos, FluidState fluidState, BlockState blockState) {
        int spreadAmount = fluidState.getAmount() - getDropOff(level);
        if (fluidState.getValue(FALLING)) {
            spreadAmount = 7;
        }

        if (spreadAmount > 0) {
            Map<Direction, FluidState> spreadMap = getSpread(level, pos, blockState);
            for (Map.Entry<Direction, FluidState> entry : spreadMap.entrySet()) {
                Direction direction = entry.getKey();
                FluidState targetFluid = entry.getValue();
                BlockPos targetPos = pos.relative(direction);
                BlockState targetBlockState = level.getBlockState(targetPos);
                if (canSpreadTo(
                        level,
                        pos,
                        blockState,
                        direction,
                        targetPos,
                        targetBlockState,
                        level.getFluidState(targetPos),
                        targetFluid.getType()
                )) {
                    spreadTo(level, targetPos, targetBlockState, direction, targetFluid);
                }
            }
        }
    }

    @Override
    protected FluidState getNewLiquid(Level level, BlockPos pos, BlockState blockState) {
        int maxNeighborAmount = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborBlockState = level.getBlockState(neighborPos);
            FluidState neighborFluidState = neighborBlockState.getFluidState();
            if (neighborFluidState.getType().isSame(this)
                    && canPassThroughWall(direction, level, pos, blockState, neighborPos, neighborBlockState)) {
                maxNeighborAmount = Math.max(maxNeighborAmount, neighborFluidState.getAmount());
            }
        }

        BlockPos belowPos = pos.below();
        if (!level.isOutsideBuildHeight(belowPos)) {
            BlockState belowBlockState = level.getBlockState(belowPos);
            FluidState belowFluidState = belowBlockState.getFluidState();
            if (!belowFluidState.isEmpty()
                    && belowFluidState.getType().isSame(this)
                    && canPassThroughWall(Direction.DOWN, level, pos, blockState, belowPos, belowBlockState)) {
                return getFlowing(8, true);
            }
        }

        int newAmount = maxNeighborAmount - getDropOff(level);
        return newAmount <= 0 ? Fluids.EMPTY.defaultFluidState() : getFlowing(newAmount, false);
    }

    @Override
    protected Map<Direction, FluidState> getSpread(Level level, BlockPos pos, BlockState state) {
        int bestDistance = 1000;
        Map<Direction, FluidState> spreadTargets = Maps.newEnumMap(Direction.class);
        Short2ObjectMap<Pair<BlockState, FluidState>> stateCache = new Short2ObjectOpenHashMap<>();
        Short2BooleanMap gasHoleCache = new Short2BooleanOpenHashMap();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            short cacheKey = getGasCacheKey(pos, neighborPos);
            Pair<BlockState, FluidState> pair = stateCache.computeIfAbsent(cacheKey, k -> {
                BlockState neighborState = level.getBlockState(neighborPos);
                return Pair.of(neighborState, neighborState.getFluidState());
            });
            BlockState neighborState = pair.getFirst();
            FluidState neighborFluid = pair.getSecond();
            FluidState candidateFluid = getNewLiquid(level, neighborPos, neighborState);

            if (canPassThroughGas(level, candidateFluid.getType(), pos, state, direction, neighborPos, neighborState, neighborFluid)) {
                BlockPos aboveNeighborPos = neighborPos.above();
                boolean hasOpeningAbove = !level.isOutsideBuildHeight(aboveNeighborPos)
                        && gasHoleCache.computeIfAbsent(cacheKey, k -> {
                    BlockState aboveState = level.getBlockState(aboveNeighborPos);
                    return isGasHole(level, getFlowing(), neighborPos, neighborState, aboveNeighborPos, aboveState);
                });

                int distance = hasOpeningAbove
                        ? 0
                        : getGasSlopeDistance(
                        level,
                        neighborPos,
                        1,
                        direction.getOpposite(),
                        neighborState,
                        pos,
                        stateCache,
                        gasHoleCache
                );

                if (distance < bestDistance) {
                    spreadTargets.clear();
                }

                if (distance <= bestDistance) {
                    spreadTargets.put(direction, candidateFluid);
                    bestDistance = distance;
                }
            }
        }

        return spreadTargets;
    }

    private int getGasSlopeDistance(
            LevelReader level,
            BlockPos spreadPos,
            int distance,
            Direction incomingDirection,
            BlockState currentSpreadState,
            BlockPos sourcePos,
            Short2ObjectMap<Pair<BlockState, FluidState>> stateCache,
            Short2BooleanMap gasHoleCache
    ) {
        int bestDistance = 1000;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (direction == incomingDirection) {
                continue;
            }

            BlockPos nextPos = spreadPos.relative(direction);
            short cacheKey = getGasCacheKey(sourcePos, nextPos);
            Pair<BlockState, FluidState> pair = stateCache.computeIfAbsent(cacheKey, k -> {
                BlockState nextState = level.getBlockState(nextPos);
                return Pair.of(nextState, nextState.getFluidState());
            });
            BlockState nextState = pair.getFirst();
            FluidState nextFluid = pair.getSecond();

            if (canPassThroughGas(level, getFlowing(), spreadPos, currentSpreadState, direction, nextPos, nextState, nextFluid)) {
                BlockPos aboveNextPos = nextPos.above();
                boolean hasOpeningAbove = !level.isOutsideBuildHeight(aboveNextPos)
                        && gasHoleCache.computeIfAbsent(cacheKey, k -> {
                    BlockState aboveState = level.getBlockState(aboveNextPos);
                    return isGasHole(level, getFlowing(), nextPos, nextState, aboveNextPos, aboveState);
                });

                if (hasOpeningAbove) {
                    return distance;
                }

                if (distance < getSlopeFindDistance(level)) {
                    int nested = getGasSlopeDistance(
                            level,
                            nextPos,
                            distance + 1,
                            direction.getOpposite(),
                            nextState,
                            sourcePos,
                            stateCache,
                            gasHoleCache
                    );
                    if (nested < bestDistance) {
                        bestDistance = nested;
                    }
                }
            }
        }

        return bestDistance;
    }

    @Override
    protected boolean canConvertToSource(Level level) {
        return false;
    }

    @Override
    public boolean canConvertToSource(FluidState state, Level level, BlockPos pos) {
        return false;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluidIn, Direction direction) {
        return false;
    }

    @Override
    protected boolean canSpreadTo(
            BlockGetter level,
            BlockPos fromPos,
            BlockState fromBlockState,
            Direction direction,
            BlockPos toPos,
            BlockState toBlockState,
            FluidState toFluidState,
            Fluid fluid
    ) {
        return !level.isOutsideBuildHeight(toPos)
                && toFluidState.canBeReplacedWith(level, toPos, fluid, direction)
                && canPassThroughWall(direction, level, fromPos, fromBlockState, toPos, toBlockState)
                && canHoldGas(level, toPos, toBlockState, fluid);
    }

    @Override
    public float getHeight(FluidState state, BlockGetter level, BlockPos pos) {
        return state.getValue(FALLING) || hasSameBelow(state, level, pos) ? 1.0F : state.getOwnHeight();
    }

    private static boolean hasSameBelow(FluidState fluidState, BlockGetter level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        return !level.isOutsideBuildHeight(belowPos) && fluidState.getType().isSame(level.getFluidState(belowPos).getType());
    }

    private boolean isGasHole(BlockGetter level, Fluid fluid, BlockPos pos, BlockState state, BlockPos abovePos, BlockState aboveState) {
        if (level.isOutsideBuildHeight(abovePos)
                || !canPassThroughWall(Direction.UP, level, pos, state, abovePos, aboveState)) {
            return false;
        }
        return aboveState.getFluidState().getType().isSame(this) || canHoldGas(level, abovePos, aboveState, fluid);
    }

    private boolean canPassThroughGas(
            BlockGetter level,
            Fluid fluid,
            BlockPos pos,
            BlockState state,
            Direction direction,
            BlockPos spreadPos,
            BlockState spreadState,
            FluidState fluidState
    ) {
        return !(fluidState.getType().isSame(this) && fluidState.isSource())
                && canPassThroughWall(direction, level, pos, state, spreadPos, spreadState)
                && canHoldGas(level, spreadPos, spreadState, fluid);
    }

    private boolean canHoldGas(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        if (level.isOutsideBuildHeight(pos)) {
            return false;
        }
        Block block = state.getBlock();
        if (block instanceof LiquidBlockContainer container) {
            return container.canPlaceLiquid(null, level, pos, state, fluid);
        } else if (block instanceof DoorBlock
                || state.is(BlockTags.SIGNS)
                || state.is(Blocks.LADDER)
                || state.is(Blocks.SUGAR_CANE)
                || state.is(Blocks.BUBBLE_COLUMN)) {
            return false;
        } else {
            return !state.is(Blocks.NETHER_PORTAL)
                    && !state.is(Blocks.END_PORTAL)
                    && !state.is(Blocks.END_GATEWAY)
                    && !state.is(Blocks.STRUCTURE_VOID)
                    && state.getCollisionShape(level, pos).isEmpty();
        }
    }

    private int gasSourceNeighborCount(LevelReader level, BlockPos pos) {
        int count = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            FluidState neighborState = level.getFluidState(pos.relative(direction));
            if (neighborState.getType().isSame(this) && neighborState.isSource()) {
                count++;
            }
        }
        return count;
    }

    private static short getGasCacheKey(BlockPos sourcePos, BlockPos spreadPos) {
        int dx = spreadPos.getX() - sourcePos.getX();
        int dz = spreadPos.getZ() - sourcePos.getZ();
        return (short) ((dx + 128 & 0xFF) << 8 | dz + 128 & 0xFF);
    }

    private boolean canPassThroughWall(
            Direction direction,
            BlockGetter level,
            BlockPos pos,
            BlockState state,
            BlockPos spreadPos,
            BlockState spreadState
    ) {
        Object2ByteLinkedOpenHashMap<Block.BlockStatePairKey> cache =
                !state.getBlock().hasDynamicShape() && !spreadState.getBlock().hasDynamicShape()
                        ? GAS_OCCLUSION_CACHE.get()
                        : null;

        Block.BlockStatePairKey key = null;
        if (cache != null) {
            key = new Block.BlockStatePairKey(state, spreadState, direction);
            byte cached = cache.getAndMoveToFirst(key);
            if (cached != 127) {
                return cached != 0;
            }
        }

        VoxelShape fromShape = state.getCollisionShape(level, pos);
        VoxelShape toShape = spreadState.getCollisionShape(level, spreadPos);
        boolean unoccluded = !Shapes.mergedFaceOccludes(fromShape, toShape, direction);
        if (cache != null) {
            if (cache.size() == OCCLUSION_CACHE_SIZE) {
                cache.removeLastByte();
            }
            cache.putAndMoveToFirst(key, (byte) (unoccluded ? 1 : 0));
        }

        return unoccluded;
    }

    public static class Flowing extends GasFlowingFluid {
        public Flowing(Properties properties) {
            super(properties);
            registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }

    public static class Source extends GasFlowingFluid {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
}
