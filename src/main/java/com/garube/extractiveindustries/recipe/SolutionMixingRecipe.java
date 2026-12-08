package com.garube.extractiveindustries.recipe;

import com.garube.extractiveindustries.fluid.SolutionData;
import com.garube.extractiveindustries.fluid.SolutionHelper;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModRecipes;
import java.util.TreeMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Shapeless crafting recipe mixing one or more salt dusts (900 mM) or tiny dusts (100 mM)
 * into a 1L water bucket or an existing solution bucket.
 */
public class SolutionMixingRecipe extends CustomRecipe {
    public SolutionMixingRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return parse(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        SolutionData result = parse(input);
        return result == null ? ItemStack.EMPTY : SolutionHelper.createSolutionBucket(result);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // The input water/solution bucket transforms directly into the output solution bucket,
        // so do not leave vanilla's Items.BUCKET craftRemainder behind.
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SOLUTION_MIXING.get();
    }

    private static @Nullable SolutionData parse(CraftingInput input) {
        SolutionData baseSolution = null;
        int bucketCount = 0;
        int saltCount = 0;
        TreeMap<String, Integer> additions = new TreeMap<>();

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(Items.WATER_BUCKET)) {
                bucketCount++;
                baseSolution = SolutionData.EMPTY;
            } else if (stack.is(ModItems.SOLUTION_BUCKET.get())) {
                bucketCount++;
                baseSolution = SolutionHelper.getSolution(stack);
            } else {
                var soluteOpt = SolutionHelper.getSaltSolute(stack);
                if (soluteOpt.isEmpty()) {
                    return null;
                }
                saltCount++;
                var solute = soluteOpt.get();
                additions.merge(solute.saltId(), solute.millimolar(), SolutionMixingRecipe::safeAdd);
            }
            if (bucketCount > 1) {
                return null;
            }
        }

        if (bucketCount != 1 || saltCount == 0 || baseSolution == null) {
            return null;
        }
        return baseSolution.withAddedAll(additions);
    }

    private static int safeAdd(int a, int b) {
        long sum = (long) a + (long) b;
        return sum >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
    }
}
