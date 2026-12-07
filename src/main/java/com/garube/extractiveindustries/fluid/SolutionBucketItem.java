package com.garube.extractiveindustries.fluid;

import com.garube.extractiveindustries.registry.ModFluids;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

/**
 * Bucket item holding 1L (1000 mB) of a dissolved salt solution, naming itself after its solutes.
 */
public class SolutionBucketItem extends BucketItem {
    public SolutionBucketItem(Properties properties) {
        super(ModFluids.SOLUTION.get(), properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        SolutionData data = SolutionHelper.getSolution(stack);
        return data.isEmpty() ? super.getName(stack) : data.getBucketDisplayName();
    }
}
