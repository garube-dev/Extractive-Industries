package com.garube.extractiveindustries.materials.recipe.builder;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import org.jetbrains.annotations.Nullable;

public class SmeltingRecipeBuilder implements MaterialRecipeBuilder {
    public final String recipeId;
    private final MaterialBuilder.RecipeContext context;
    private boolean canceled = false;
    private final @Nullable MaterialItemPart inputPart;
    private final @Nullable MaterialItemPart outputPart;
    private final int cookingTime;
    private final float experience;
    private final boolean blasting;

    public static void smeltAndBlast(
            MaterialBuilder.RecipeContext context,
            PartKeyProvider inputPart,
            PartKeyProvider outputPart,
            float experience
    ) {
        if (context.hasInternalPart(inputPart) || context.hasInternalPart(outputPart)) {
            new SmeltingRecipeBuilder(context, inputPart, outputPart, experience, false);
            new SmeltingRecipeBuilder(context, inputPart, outputPart, experience, true);
        }
    }

    public SmeltingRecipeBuilder(
            MaterialBuilder.RecipeContext context,
            PartKeyProvider inputPart,
            PartKeyProvider outputPart,
            int cookingTime,
            float experience,
            boolean blasting
    ) {
        this.recipeId = blasting
                ? "smelting/" + inputPart.key() + "_to_" + outputPart.key() + "_blasting"
                : "smelting/" + inputPart.key() + "_to_" + outputPart.key() + "_smelting";
        this.context = context;
        this.cookingTime = cookingTime;
        this.experience = experience;
        this.blasting = blasting;
        this.inputPart = context.getPart(inputPart);
        this.outputPart = context.getPart(outputPart);
        if (this.inputPart == null || this.outputPart == null) {
            this.canceled = true;
        } else {
            context.addRecipe(this);
        }
    }

    public SmeltingRecipeBuilder(
            MaterialBuilder.RecipeContext context,
            PartKeyProvider partInput,
            PartKeyProvider partOutput,
            float experience,
            boolean blasting
    ) {
        this(context, partInput, partOutput, blasting ? 100 : 200, experience, blasting);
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
        if (canceled || inputPart == null || outputPart == null) {
            return;
        }
        AbstractCookingRecipe.Factory<?> factory = blasting ? BlastingRecipe::new : SmeltingRecipe::new;
        AbstractCookingRecipe recipe = factory.create(
                "",
                CookingBookCategory.MISC,
                Ingredient.of(inputPart.asItem()),
                outputPart.asItem().getDefaultInstance(),
                experience,
                cookingTime
        );
        String fullId = "materials/" + context.getMaterialName() + "/" + recipeId;
        recipeOutput.accept(ExtractiveIndustries.id(fullId), recipe, null);
    }
}
