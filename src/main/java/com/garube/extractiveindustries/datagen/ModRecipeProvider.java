package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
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

        record MetalSet(String name, ItemLike block, ItemLike ingot, ItemLike nugget) {}
        for (MetalSet metal : List.of(
                new MetalSet("tin", ModBlocks.TIN_BLOCK.get(), ModItems.TIN_INGOT.get(), ModItems.TIN_NUGGET.get()),
                new MetalSet("bronze", ModBlocks.BRONZE_BLOCK.get(), ModItems.BRONZE_INGOT.get(), ModItems.BRONZE_NUGGET.get()),
                new MetalSet("brass", ModBlocks.BRASS_BLOCK.get(), ModItems.BRASS_INGOT.get(), ModItems.BRASS_NUGGET.get()),
                new MetalSet("zinc", ModBlocks.ZINC_BLOCK.get(), ModItems.ZINC_INGOT.get(), ModItems.ZINC_NUGGET.get()),
                new MetalSet("lead", ModBlocks.LEAD_BLOCK.get(), ModItems.LEAD_INGOT.get(), ModItems.LEAD_NUGGET.get()),
                new MetalSet("aluminum", ModBlocks.ALUMINUM_BLOCK.get(), ModItems.ALUMINUM_INGOT.get(), ModItems.ALUMINUM_NUGGET.get()),
                new MetalSet("neodynium", ModBlocks.NEODYNIUM_BLOCK.get(), ModItems.NEODYNIUM_INGOT.get(), ModItems.NEODYNIUM_NUGGET.get()),
                new MetalSet("silver", ModBlocks.SILVER_BLOCK.get(), ModItems.SILVER_INGOT.get(), ModItems.SILVER_NUGGET.get())
        )) {
            nineBlockStorageRecipesWithCustomPacking(
                    output,
                    RecipeCategory.MISC,
                    metal.ingot(),
                    RecipeCategory.BUILDING_BLOCKS,
                    metal.block(),
                    ExtractiveIndustries.MODID + ":" + metal.name() + "_block_from_ingots",
                    null
            );
            nineBlockStorageRecipesWithCustomPacking(
                    output,
                    RecipeCategory.MISC,
                    metal.nugget(),
                    RecipeCategory.MISC,
                    metal.ingot(),
                    ExtractiveIndustries.MODID + ":" + metal.name() + "_ingot_from_nuggets",
                    null
            );
        }

        nineBlockStorageRecipesWithCustomPacking(
                output,
                RecipeCategory.MISC,
                ModItems.COPPER_NUGGET.get(),
                RecipeCategory.MISC,
                Items.COPPER_INGOT,
                ExtractiveIndustries.MODID + ":copper_ingot_from_nuggets",
                null
        );
    }
}
