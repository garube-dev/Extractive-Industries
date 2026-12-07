package com.garube.extractiveindustries.fluid;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3f;

/**
 * Water-based dynamic solution fluid type that preserves {@link SolutionData} components on
 * filled buckets and provides dynamic display names.
 */
public class SolutionFluidType extends CustomFluidType {
    public SolutionFluidType(
            Properties properties,
            ResourceLocation stillTexture,
            ResourceLocation flowingTexture,
            ResourceLocation overlayTexture,
            int tintColor,
            Vector3f fogColor
    ) {
        super(properties, stillTexture, flowingTexture, overlayTexture, tintColor, fogColor, false);
    }

    @Override
    public ItemStack getBucket(FluidStack stack) {
        return SolutionHelper.createSolutionBucket(SolutionHelper.getSolution(stack));
    }

    @Override
    public Component getDescription(FluidStack stack) {
        SolutionData data = SolutionHelper.getSolution(stack);
        return data.isEmpty() ? super.getDescription(stack) : data.getFluidDisplayName();
    }

    @Override
    public boolean move(FluidState state, LivingEntity entity, Vec3 movementVector, double gravity) {
        // Use standard NeoForge/vanilla water swimming physics rather than CustomFluidType's lava physics.
        return false;
    }
}
