package com.garube.extractiveindustries.fluid;

import com.garube.extractiveindustries.registry.ModFluids;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper;

/**
 * {@link net.neoforged.neoforge.fluids.capability.IFluidHandlerItem} wrapper for
 * {@link SolutionBucketItem} that preserves {@link SolutionData} during NeoForge tank/pipe transfers.
 */
public class SolutionBucketWrapper extends FluidBucketWrapper {
    public SolutionBucketWrapper(ItemStack container) {
        super(container);
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return fluid.is(ModFluids.SOLUTION.get());
    }

    @Override
    public FluidStack getFluid() {
        if (container.getItem() instanceof SolutionBucketItem) {
            return SolutionHelper.createSolutionFluid(
                    SolutionHelper.getSolution(container),
                    FluidType.BUCKET_VOLUME
            );
        }
        return FluidStack.EMPTY;
    }
}
