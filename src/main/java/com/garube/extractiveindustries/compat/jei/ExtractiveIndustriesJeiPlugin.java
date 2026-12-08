package com.garube.extractiveindustries.compat.jei;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.recipe.MultiblockRecipes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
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
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (MultiblockMachineType type : MultiblockMachineType.values()) {
            registration.addRecipeCategories(new MultiblockRecipeCategory(guiHelper, type));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (MultiblockMachineType type : MultiblockMachineType.values()) {
            registration.addRecipeCatalyst(
                    new ItemStack(MultiblockRecipeCategory.controllerBlock(type)),
                    MultiblockRecipeCategory.recipeType(type)
            );
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (MultiblockMachineType type : MultiblockMachineType.values()) {
            registration.addRecipes(
                    MultiblockRecipeCategory.recipeType(type),
                    MultiblockRecipes.getRecipes(type)
            );
        }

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
        registration.addIngredientInfo(
                new ItemStack(ModItems.BOROSILICATE_GLASS.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".borosilicate_glass.info")
        );
        registration.addIngredientInfo(
                new ItemStack(ModItems.BOROSILICATE_TANK.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei." + ExtractiveIndustries.MODID + ".borosilicate_tank.info")
        );

        Component valveInfo = Component.translatable("jei." + ExtractiveIndustries.MODID + ".valve.info");
        for (var valve : ModItems.VALVES) {
            registration.addIngredientInfo(
                    new ItemStack(valve.get()),
                    VanillaTypes.ITEM_STACK,
                    valveInfo
            );
        }

        Component hammerInfo = Component.translatable("jei." + ExtractiveIndustries.MODID + ".hammer.info");
        for (var hammer : ModItems.HAMMERS) {
            registration.addIngredientInfo(
                    new ItemStack(hammer.get()),
                    VanillaTypes.ITEM_STACK,
                    hammerInfo
            );
        }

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

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientJeiGuiHandlers.register(registration);
        }
    }
}
