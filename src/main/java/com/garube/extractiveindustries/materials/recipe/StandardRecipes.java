package com.garube.extractiveindustries.materials.recipe;

import static com.garube.extractiveindustries.materials.part.EiParts.*;

import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import com.garube.extractiveindustries.materials.recipe.builder.ShapedRecipeBuilder;
import com.garube.extractiveindustries.materials.recipe.builder.ShapelessRecipeBuilder;

public final class StandardRecipes {
    private StandardRecipes() {
    }

    public static void apply(MaterialBuilder.RecipeContext ctx) {
        add3By3Crafting(ctx, TINY_DUST, DUST);
        add3By3Crafting(ctx, NUGGET, INGOT);
        if (ctx.getPart(INGOT) != null) {
            add3By3Crafting(ctx, INGOT, BLOCK);
        } else {
            add3By3Crafting(ctx, DUST, BLOCK);
        }
        add3By3Crafting(ctx, RAW_METAL, RAW_METAL_BLOCK);
    }

    private static void add3By3Crafting(
            MaterialBuilder.RecipeContext ctx,
            PartKeyProvider smallPart,
            PartKeyProvider bigPart
    ) {
        if (ctx.hasInternalPart(smallPart) || ctx.hasInternalPart(bigPart)) {
            new ShapedRecipeBuilder(ctx, bigPart, 1, bigPart.key() + "_from_" + smallPart.key(), "xxx", "xyx", "xxx")
                    .addPart('y', smallPart)
                    .addTaggedPart('x', smallPart);
            new ShapelessRecipeBuilder(ctx, smallPart, 9, smallPart.key() + "_from_" + bigPart.key())
                    .addPart(bigPart);
        }
    }
}
