package com.garube.extractiveindustries.compat.jei;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

@JeiPlugin
public class ExtractiveIndustriesJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID = ExtractiveIndustries.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
                new ItemStack(ModItems.FLUID_PUMP.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".fluid_pump.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.QUARRY.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".quarry.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.WELL_DRILLER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".well_driller.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.TUNNEL_BORER.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".tunnel_borer.info")
        );

        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            Component info = Component.translatable("jei." + ExtractiveIndustries.MODID + "." + entry.name() + ".info");
            registration.addIngredientInfo(
                    new FluidStack(entry.source().get(), FluidType.BUCKET_VOLUME),
                    NeoForgeTypes.FLUID_STACK,
                    info
            );
            registration.addIngredientInfo(
                    new ItemStack(entry.bucket().get()),
                    VanillaTypes.ITEM_STACK,
                    info
            );
        }
    }
}
