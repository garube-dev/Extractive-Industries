package com.garube.extractiveindustries.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * A {@link BaseFlowingFluid} that behaves like lava rather than water:
 * it never converts flowing blocks into source blocks, resists arbitrary replacement,
 * and uses lava-like spread/recede delays.
 */
public abstract class FiniteLavaFlowingFluid extends BaseFlowingFluid {
    protected FiniteLavaFlowingFluid(Properties properties) {
        super(properties);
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
    protected int getSpreadDelay(Level level, BlockPos pos, FluidState currentState, FluidState newState) {
        int delay = this.getTickDelay(level);
        if (!currentState.isEmpty()
                && !newState.isEmpty()
                && !currentState.getValue(FALLING)
                && !newState.getValue(FALLING)
                && newState.getHeight(level, pos) > currentState.getHeight(level, pos)
                && level.getRandom().nextInt(4) != 0) {
            delay *= 4;
        }
        return delay;
    }

    public static class Flowing extends FiniteLavaFlowingFluid {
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

    public static class Source extends FiniteLavaFlowingFluid {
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
