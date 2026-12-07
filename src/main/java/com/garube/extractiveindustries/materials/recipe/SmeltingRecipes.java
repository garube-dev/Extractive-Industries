package com.garube.extractiveindustries.materials.recipe;

import static com.garube.extractiveindustries.materials.part.EiParts.*;

import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.recipe.builder.SmeltingRecipeBuilder;

public final class SmeltingRecipes {
    private SmeltingRecipes() {
    }

    public static void apply(MaterialBuilder.RecipeContext ctx) {
        SmeltingRecipeBuilder.smeltAndBlast(ctx, TINY_DUST, NUGGET, 0.08F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, CRUSHED_DUST, INGOT, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, DUST, INGOT, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, ORE, INGOT, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, ORE_DEEPSLATE, INGOT, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, RAW_METAL, INGOT, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, ORE, GEM, 0.7F);
        SmeltingRecipeBuilder.smeltAndBlast(ctx, ORE_DEEPSLATE, GEM, 0.7F);
    }
}
