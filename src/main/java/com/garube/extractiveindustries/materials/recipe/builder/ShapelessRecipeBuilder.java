package com.garube.extractiveindustries.materials.recipe.builder;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.Nullable;

public class ShapelessRecipeBuilder implements MaterialRecipeBuilder {
    public final String recipeId;
    private final MaterialBuilder.RecipeContext context;
    private boolean canceled = false;
    private final @Nullable MaterialItemPart outputPart;
    private final int count;
    private final List<MaterialItemPart> ingredientParts = new ArrayList<>();

    public ShapelessRecipeBuilder(
            MaterialBuilder.RecipeContext context,
            PartKeyProvider result,
            int count,
            String id
    ) {
        this.recipeId = "craft/" + id;
        this.context = context;
        this.count = count;
        this.outputPart = context.getPart(result);
        if (this.outputPart == null) {
            canceled = true;
        }
        context.addRecipe(this);
    }

    public ShapelessRecipeBuilder addPart(PartKeyProvider part) {
        MaterialItemPart found = context.getPart(part);
        if (found != null) {
            ingredientParts.add(found);
        } else {
            canceled = true;
        }
        return this;
    }

    @Override
    public String getRecipeId() {
        return recipeId;
    }

    @Override
    public void cancel() {
        canceled = true;
    }

    @Override
    public boolean isCanceled() {
        return canceled;
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        if (canceled || outputPart == null) {
            return;
        }
        NonNullList<Ingredient> ingredients = NonNullList.create();
        for (MaterialItemPart part : ingredientParts) {
            ingredients.add(Ingredient.of(part.asItem()));
        }
        String fullId = "materials/" + context.getMaterialName() + "/" + recipeId;
        recipeOutput.accept(
                ExtractiveIndustries.id(fullId),
                new ShapelessRecipe(
                        "",
                        CraftingBookCategory.MISC,
                        new ItemStack(outputPart.asItem(), count),
                        ingredients
                ),
                null
        );
    }
}
