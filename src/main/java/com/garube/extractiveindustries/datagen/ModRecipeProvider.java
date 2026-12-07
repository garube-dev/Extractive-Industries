package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.recipe.SolutionMixingRecipe;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMetals;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.FLUID_PUMP.get())
                .pattern("ICI")
                .pattern("IBI")
                .pattern("IPI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('B', Items.BUCKET)
                .define('P', Items.PISTON)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.QUARRY.get())
                .pattern("IRI")
                .pattern("GIG")
                .pattern("IDI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('D', Items.DIAMOND_PICKAXE)
                .unlockedBy("has_diamond_pickaxe", has(Items.DIAMOND_PICKAXE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.WELL_DRILLER.get())
                .pattern("IGI")
                .pattern("IPI")
                .pattern("IXI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('P', Items.PISTON)
                .define('X', Items.IRON_PICKAXE)
                .unlockedBy("has_iron_pickaxe", has(Items.IRON_PICKAXE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.TUNNEL_BORER.get())
                .pattern("IGI")
                .pattern("RPR")
                .pattern("IDI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('P', Items.PISTON)
                .define('D', Items.DIAMOND_PICKAXE)
                .unlockedBy("has_diamond_pickaxe", has(Items.DIAMOND_PICKAXE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.COKE_OVEN.get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BBB")
                .define('B', ModItems.FIREBRICK.get())
                .define('F', Items.FURNACE)
                .unlockedBy("has_firebrick", has(ModItems.FIREBRICK.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ALLOY_FOUNDRY.get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BBB")
                .define('B', ModItems.FOUNDRY_BRICKS.get())
                .define('F', Items.FURNACE)
                .unlockedBy("has_foundry_bricks", has(ModItems.FOUNDRY_BRICKS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.BLAST_FURNACE.get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BBB")
                .define('B', ModItems.BLAST_FURNACE_BRICKS.get())
                .define('F', Items.BLAST_FURNACE)
                .unlockedBy("has_blast_furnace_bricks", has(ModItems.BLAST_FURNACE_BRICKS.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, Blocks.OAK_PLANKS, 4)
                .requires(ModItems.RUBBER_LOG.get())
                .unlockedBy("has_rubber_log", has(ModItems.RUBBER_LOG.get()))
                .save(output, ExtractiveIndustries.id("rubber_log_to_oak_planks"));

        for (ModMetals metal : ModMetals.values()) {
            if (metal.isVanillaBlock()) {
                continue;
            }
            nineBlockStorageRecipesWithCustomPacking(
                    output,
                    RecipeCategory.MISC,
                    metal.ingot(),
                    RecipeCategory.BUILDING_BLOCKS,
                    metal.block(),
                    ExtractiveIndustries.MODID + ":" + metal.id() + "_block_from_ingots",
                    null
            );
            nineBlockStorageRecipesWithCustomPacking(
                    output,
                    RecipeCategory.MISC,
                    metal.nugget(),
                    RecipeCategory.MISC,
                    metal.ingot(),
                    ExtractiveIndustries.MODID + ":" + metal.id() + "_ingot_from_nuggets",
                    null
            );
        }

        for (var material : com.garube.extractiveindustries.materials.MaterialRegistry.getMaterials().values()) {
            material.registerRecipes.accept(output);
        }

        for (var minecart : ModItems.EXPLOSIVE_MINECARTS) {
            var type = minecart.get().getExplosiveType();
            var block = ModBlocks.explosiveBlock(type).get();
            ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, minecart.get())
                    .pattern("E")
                    .pattern("M")
                    .define('E', block)
                    .define('M', Items.MINECART)
                    .unlockedBy("has_minecart", has(Items.MINECART))
                    .save(output);
        }

        SpecialRecipeBuilder.special(SolutionMixingRecipe::new)
                .save(output, ExtractiveIndustries.id("solution_mixing"));
    }
}
