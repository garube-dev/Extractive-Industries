package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.recipe.SolutionMixingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ExtractiveIndustries.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SolutionMixingRecipe>> SOLUTION_MIXING =
            RECIPE_SERIALIZERS.register(
                    "solution_mixing",
                    () -> new SimpleCraftingRecipeSerializer<>(SolutionMixingRecipe::new)
            );

    private ModRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
