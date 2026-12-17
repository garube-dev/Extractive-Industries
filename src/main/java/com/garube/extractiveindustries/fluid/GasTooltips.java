package com.garube.extractiveindustries.fluid;

import com.garube.extractiveindustries.block.CombustibleLiquidBlock;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Appends shared gas classification tooltips (buoyancy, flammability, explosiveness)
 * for gas buckets, containers, and machine fluid displays.
 */
public final class GasTooltips {
    public static final int FLAMMABLE_ORANGE_RGB = 0xFF8800;

    private GasTooltips() {
    }

    public static void appendGasTooltips(FluidStack fluidStack, List<Component> tooltip) {
        if (fluidStack.isEmpty()) {
            return;
        }

        Fluid fluid = fluidStack.getFluid();
        if (!(fluid.getFluidType() instanceof CustomFluidType custom) || !custom.isGas()) {
            return;
        }

        if (custom.isLighterThanAir()) {
            tooltip.add(
                    Component.translatable("tooltip.extractiveindustries.lighter_than_air")
                            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
            );
        }

        Block fluidBlock = fluid.defaultFluidState().createLegacyBlock().getBlock();
        if (fluidBlock instanceof CombustibleLiquidBlock combustible) {
            CombustibleLiquidBlock.CombustionProperties combustion = combustible.getCombustion();
            if (combustion.isExplosive()) {
                tooltip.add(
                        Component.translatable("tooltip.extractiveindustries.explosive")
                                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD, ChatFormatting.ITALIC)
                );
            } else if (combustion.isFlammable()) {
                tooltip.add(
                        Component.translatable("tooltip.extractiveindustries.flammable")
                                .withStyle(style -> style.withColor(FLAMMABLE_ORANGE_RGB).withBold(true).withItalic(true))
                );
            }
        }
    }
}
