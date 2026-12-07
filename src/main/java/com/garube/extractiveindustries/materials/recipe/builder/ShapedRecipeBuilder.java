package com.garube.extractiveindustries.materials.recipe.builder;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.part.PartKeyProvider;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

public class ShapedRecipeBuilder implements MaterialRecipeBuilder {
    public final String recipeId;
    private final MaterialBuilder.RecipeContext context;
    private boolean canceled = false;
    private final @Nullable MaterialItemPart outputPart;
    private final int count;
    private final String @Nullable [] pattern;
    private final Map<Character, String> rawInputs = new HashMap<>();

    public ShapedRecipeBuilder(
            MaterialBuilder.RecipeContext context,
            PartKeyProvider result,
            int count,
            String id,
            String... pattern
    ) {
        this.recipeId = "craft/" + id;
        this.context = context;
        this.count = count;
        this.outputPart = context.getPart(result);
        if (this.outputPart == null) {
            this.pattern = null;
            this.canceled = true;
        } else {
            this.pattern = pattern;
        }
        context.addRecipe(this);
    }

    public ShapedRecipeBuilder addPart(char key, PartKeyProvider part) {
        MaterialItemPart found = context.getPart(part);
        if (found != null) {
            addInput(key, found.getItemId());
        } else {
            canceled = true;
        }
        return this;
    }

    public ShapedRecipeBuilder addTaggedPart(char key, PartKeyProvider part) {
        MaterialItemPart found = context.getPart(part);
        if (found != null) {
            addInput(key, found.getTaggedItemId());
        } else {
            canceled = true;
        }
        return this;
    }

    public ShapedRecipeBuilder addInput(char key, TagKey<Item> tag) {
        return addInput(key, "#" + tag.location());
    }

    public ShapedRecipeBuilder addInput(char key, String maybeTag) {
        if (!canceled) {
            if (rawInputs.containsKey(key)) {
                throw new IllegalArgumentException("Key mapping is already registered: " + key);
            }
            rawInputs.put(key, maybeTag);
        }
        return this;
    }

    public ShapedRecipeBuilder addInput(char key, ItemLike item) {
        return addInput(key, BuiltInRegistries.ITEM.getKey(item.asItem()).toString());
    }

    @Override
    public boolean isCanceled() {
        return canceled;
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
    public void save(RecipeOutput recipeOutput) {
        if (canceled || outputPart == null || pattern == null) {
            return;
        }
        int totalItems = 0;
        for (String row : pattern) {
            for (char c : row.toCharArray()) {
                if (c != ' ') {
                    totalItems++;
                }
            }
        }
        if (totalItems <= 1) {
            throw new IllegalStateException("Shaped recipe should have at least 2 items.");
        }

        Map<Character, Ingredient> inputs = new HashMap<>();
        for (Map.Entry<Character, String> entry : rawInputs.entrySet()) {
            String maybeTag = entry.getValue();
            Ingredient ingredient = maybeTag.startsWith("#")
                    ? Ingredient.of(ItemTags.create(ResourceLocation.parse(maybeTag.substring(1))))
                    : Ingredient.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(maybeTag)));
            inputs.put(entry.getKey(), ingredient);
        }

        String fullId = "materials/" + context.getMaterialName() + "/" + recipeId;
        recipeOutput.accept(
                ExtractiveIndustries.id(fullId),
                new ShapedRecipe(
                        "",
                        CraftingBookCategory.MISC,
                        ShapedRecipePattern.of(inputs, pattern),
                        new ItemStack(outputPart.asItem(), count)
                ),
                null
        );
    }
}
