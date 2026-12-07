package com.garube.extractiveindustries.materials.recipe.builder;

import net.minecraft.data.recipes.RecipeOutput;

public interface MaterialRecipeBuilder {
    String getRecipeId();

    void cancel();

    boolean isCanceled();

    void save(RecipeOutput recipeOutput);
}
