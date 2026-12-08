package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.recipe.SolutionMixingRecipe;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMetals;
import com.garube.extractiveindustries.registry.ModMineralOres;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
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

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.KILN.get())
                .pattern("TTT")
                .pattern("TFT")
                .pattern("TBT")
                .define('T', Items.TERRACOTTA)
                .define('F', Items.FURNACE)
                .define('B', Items.BRICKS)
                .unlockedBy("has_terracotta", has(Items.TERRACOTTA))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.CHARCOAL_FURNACE.get())
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BCB")
                .define('B', ModItems.FIREBRICK.get())
                .define('F', Items.FURNACE)
                .define('C', Items.CAMPFIRE)
                .unlockedBy("has_firebrick", has(ModItems.FIREBRICK.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ITEM_INLET_VALVE.get())
                .pattern("IHI")
                .pattern("ICI")
                .pattern("IPI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('H', Items.HOPPER)
                .define('C', Tags.Items.CHESTS_WOODEN)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_hopper", has(Items.HOPPER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ITEM_OUTLET_VALVE.get())
                .pattern("IPI")
                .pattern("ICI")
                .pattern("IHI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('H', Items.HOPPER)
                .define('C', Tags.Items.CHESTS_WOODEN)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_hopper", has(Items.HOPPER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.FLUID_INLET_VALVE.get())
                .pattern("IBI")
                .pattern("ICI")
                .pattern("IPI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('B', Items.BUCKET)
                .define('C', Items.COPPER_INGOT)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.FLUID_OUTLET_VALVE.get())
                .pattern("IPI")
                .pattern("ICI")
                .pattern("IBI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('B', Items.BUCKET)
                .define('C', Items.COPPER_INGOT)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ENERGY_INLET_VALVE.get())
                .pattern("IRI")
                .pattern("ICI")
                .pattern("IPI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('C', Tags.Items.INGOTS_GOLD)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ENERGY_OUTLET_VALVE.get())
                .pattern("IPI")
                .pattern("ICI")
                .pattern("IRI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('C', Tags.Items.INGOTS_GOLD)
                .define('P', ModItems.BRONZE_INGOT.get())
                .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE))
                .save(output);

        addValveSwapRecipes(output, ModBlocks.ITEM_INLET_VALVE.get(), ModBlocks.ITEM_OUTLET_VALVE.get());
        addValveSwapRecipes(output, ModBlocks.FLUID_INLET_VALVE.get(), ModBlocks.FLUID_OUTLET_VALVE.get());
        addValveSwapRecipes(output, ModBlocks.ENERGY_INLET_VALVE.get(), ModBlocks.ENERGY_OUTLET_VALVE.get());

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

        ItemLike ironDust = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("iron")
                .getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST)
                .asItem();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GUIDEBOOK.get())
                .requires(ironDust)
                .requires(Items.BOOK)
                .unlockedBy("has_book", has(Items.BOOK))
                .unlockedBy("has_iron_dust", has(ironDust))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BOROSILICATE_GLASS.get(), 4)
                .pattern("GQG")
                .pattern("QLQ")
                .pattern("GQG")
                .define('G', Items.GLASS)
                .define('Q', Items.QUARTZ)
                .define('L', ModItems.LIMESTONE.get())
                .unlockedBy("has_glass", has(Items.GLASS))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.BOROSILICATE_TANK.get(), 2)
                .pattern("BIB")
                .pattern("I I")
                .pattern("BIB")
                .define('B', ModBlocks.BOROSILICATE_GLASS.get())
                .define('I', Tags.Items.INGOTS_IRON)
                .unlockedBy("has_borosilicate_glass", has(ModBlocks.BOROSILICATE_GLASS.get()))
                .save(output);

        addHammerRecipe(output, ModItems.STONE_HAMMER.get(), ItemTags.STONE_TOOL_MATERIALS);
        addHammerRecipe(output, ModItems.BRONZE_HAMMER.get(), ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/bronze")));
        addHammerRecipe(output, ModItems.IRON_HAMMER.get(), Tags.Items.INGOTS_IRON);
        addHammerRecipe(output, ModItems.STEEL_HAMMER.get(), ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/steel")));

        for (ModMineralOres ore : ModMineralOres.values()) {
            Item pulverized = ore.pulverizedItem();
            if (pulverized == null) {
                continue;
            }
            String name = ore.name().toLowerCase(Locale.ROOT);
            Item stoneOre = ModItems.mineralItem(ore.oreBlock()).get();
            Item deepslateOre = ModItems.mineralItem(ore.deepslateOreBlock()).get();
            addHammerPulverizeRecipe(
                    output,
                    "pulverize_" + name + "_ore",
                    Ingredient.of(stoneOre, deepslateOre),
                    pulverized,
                    stoneOre
            );
            if (ore.rawItem() != null) {
                addHammerPulverizeRecipe(
                        output,
                        "pulverize_raw_" + name,
                        Ingredient.of(ore.rawItem()),
                        pulverized,
                        ore.rawItem()
                );
            }
        }

        addHammerPulverizeRecipe(
                output,
                "pulverize_copper_ore",
                Ingredient.of(Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE),
                ModItems.PULVERIZED_CHALCOCITE.get(),
                Items.COPPER_ORE
        );
        addHammerPulverizeRecipe(
                output,
                "pulverize_raw_copper",
                Ingredient.of(Items.RAW_COPPER),
                ModItems.PULVERIZED_CHALCOCITE.get(),
                Items.RAW_COPPER
        );
        addHammerPulverizeRecipe(
                output,
                "pulverize_iron_ore",
                Ingredient.of(Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE),
                ModItems.PULVERIZED_HEMATITE.get(),
                Items.IRON_ORE
        );
        addHammerPulverizeRecipe(
                output,
                "pulverize_raw_iron",
                Ingredient.of(Items.RAW_IRON),
                ModItems.PULVERIZED_HEMATITE.get(),
                Items.RAW_IRON
        );
        addHammerPulverizeRecipe(
                output,
                "pulverize_gold_ore",
                Ingredient.of(Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE),
                ModItems.PULVERIZED_GOLD.get(),
                Items.GOLD_ORE
        );
        addHammerPulverizeRecipe(
                output,
                "pulverize_raw_gold",
                Ingredient.of(Items.RAW_GOLD),
                ModItems.PULVERIZED_GOLD.get(),
                Items.RAW_GOLD
        );

        for (var set : com.garube.extractiveindustries.materials.MaterialRegistry.getToolAndArmorSets().values()) {
            addToolAndArmorRecipes(output, set);
        }

        SpecialRecipeBuilder.special(SolutionMixingRecipe::new)
                .save(output, ExtractiveIndustries.id("solution_mixing"));
    }

    private static void addToolAndArmorRecipes(
            RecipeOutput output,
            com.garube.extractiveindustries.materials.ToolAndArmorSet set
    ) {
        Ingredient material = set.craftingIngredient();
        for (var entry : set.entries()) {
            Item item = entry.item().get();
            ShapedRecipeBuilder builder = switch (entry.piece()) {
                case SWORD -> ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, item)
                        .pattern("M")
                        .pattern("M")
                        .pattern("S")
                        .define('M', material)
                        .define('S', Items.STICK);
                case PICKAXE -> ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, item)
                        .pattern("MMM")
                        .pattern(" S ")
                        .pattern(" S ")
                        .define('M', material)
                        .define('S', Items.STICK);
                case AXE -> ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, item)
                        .pattern("MM")
                        .pattern("MS")
                        .pattern(" S")
                        .define('M', material)
                        .define('S', Items.STICK);
                case SHOVEL -> ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, item)
                        .pattern("M")
                        .pattern("S")
                        .pattern("S")
                        .define('M', material)
                        .define('S', Items.STICK);
                case HOE -> ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, item)
                        .pattern("MM")
                        .pattern(" S")
                        .pattern(" S")
                        .define('M', material)
                        .define('S', Items.STICK);
                case HELMET -> ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, item)
                        .pattern("MMM")
                        .pattern("M M")
                        .define('M', material);
                case CHESTPLATE -> ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, item)
                        .pattern("M M")
                        .pattern("MMM")
                        .pattern("MMM")
                        .define('M', material);
                case LEGGINGS -> ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, item)
                        .pattern("MMM")
                        .pattern("M M")
                        .pattern("M M")
                        .define('M', material);
                case BOOTS -> ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, item)
                        .pattern("M M")
                        .pattern("M M")
                        .define('M', material);
            };
            ItemLike unlockItem = set.craftingUnlockItem();
            if (unlockItem != null) {
                builder.unlockedBy("has_material", has(unlockItem));
            } else if (set.craftingTag() != null) {
                builder.unlockedBy("has_material", has(set.craftingTag()));
            } else {
                var items = material.getItems();
                builder.unlockedBy("has_material", items.length > 0 ? has(items[0].getItem()) : has(Items.CRAFTING_TABLE));
            }
            builder.save(output);
        }
    }

    private static void addHammerRecipe(RecipeOutput output, ItemLike hammer, TagKey<Item> headMaterial) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, hammer)
                .pattern("MMM")
                .pattern("MSM")
                .pattern(" S ")
                .define('M', headMaterial)
                .define('S', Items.STICK)
                .unlockedBy("has_material", has(headMaterial))
                .save(output);
    }

    private static void addHammerPulverizeRecipe(
            RecipeOutput output,
            String recipeName,
            Ingredient input,
            ItemLike result,
            ItemLike unlockItem
    ) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(ModTags.Items.HAMMERS)
                .requires(input)
                .unlockedBy("has_hammer", has(ModTags.Items.HAMMERS))
                .unlockedBy("has_input", has(unlockItem))
                .save(output, ExtractiveIndustries.id(recipeName));
    }

    private static void addValveSwapRecipes(RecipeOutput output, com.garube.extractiveindustries.block.ValveBlock inlet, com.garube.extractiveindustries.block.ValveBlock outlet) {
        String inletId = inlet.getValveKind().id();
        String outletId = outlet.getValveKind().id();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, inlet)
                .requires(outlet)
                .unlockedBy("has_" + outletId, has(outlet))
                .save(output, ExtractiveIndustries.id(inletId + "_from_outlet"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, outlet)
                .requires(inlet)
                .unlockedBy("has_" + inletId, has(inlet))
                .save(output, ExtractiveIndustries.id(outletId + "_from_inlet"));
    }
}
