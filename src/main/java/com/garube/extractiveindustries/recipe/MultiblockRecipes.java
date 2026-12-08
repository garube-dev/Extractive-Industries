package com.garube.extractiveindustries.recipe;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Central definition of all 3x3x3 multiblock machine recipes, shared by
 * {@link com.garube.extractiveindustries.block.MultiblockMachineBlockEntity} and JEI.
 */
public final class MultiblockRecipes {
    public record MultiblockRecipe(
            ResourceLocation id,
            MultiblockMachineType machineType,
            Ingredient inputA,
            int countA,
            @Nullable Ingredient inputB,
            int countB,
            ItemStack outputA,
            ItemStack outputB,
            int processTicks
    ) {
        public boolean matches(ItemStack stackA, ItemStack stackB) {
            if (!inputA.test(stackA) || stackA.getCount() < countA) {
                return false;
            }
            if (inputB == null) {
                return true;
            }
            return inputB.test(stackB) && stackB.getCount() >= countB;
        }

        public boolean acceptsInputItem(ItemStack stack) {
            return inputA.test(stack) || (inputB != null && inputB.test(stack));
        }

        public List<ItemStack> getDisplayInputsA() {
            return scaleStacks(inputA, countA);
        }

        public List<ItemStack> getDisplayInputsB() {
            return inputB == null ? List.of() : scaleStacks(inputB, countB);
        }

        private static List<ItemStack> scaleStacks(Ingredient ingredient, int count) {
            ItemStack[] raw = ingredient.getItems();
            List<ItemStack> scaled = new ArrayList<>(raw.length);
            for (ItemStack stack : raw) {
                ItemStack copy = stack.copy();
                copy.setCount(Math.max(1, count));
                scaled.add(copy);
            }
            return scaled;
        }
    }

    private static volatile Map<MultiblockMachineType, List<MultiblockRecipe>> cachedRecipes;

    private MultiblockRecipes() {
    }

    public static List<MultiblockRecipe> getRecipes(MultiblockMachineType type) {
        return getAllRecipes().getOrDefault(type, List.of());
    }

    public static boolean acceptsAsRecipeInput(MultiblockMachineType type, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (MultiblockRecipe recipe : getRecipes(type)) {
            if (recipe.acceptsInputItem(stack)) {
                return true;
            }
        }
        return false;
    }

    private static Map<MultiblockMachineType, List<MultiblockRecipe>> getAllRecipes() {
        Map<MultiblockMachineType, List<MultiblockRecipe>> existing = cachedRecipes;
        if (existing != null) {
            return existing;
        }
        synchronized (MultiblockRecipes.class) {
            if (cachedRecipes == null) {
                cachedRecipes = buildRecipes();
            }
            return cachedRecipes;
        }
    }

    private static Map<MultiblockMachineType, List<MultiblockRecipe>> buildRecipes() {
        Map<MultiblockMachineType, List<MultiblockRecipe>> map = new EnumMap<>(MultiblockMachineType.class);

        Item calciumCarbonateDust = materialPart("calcium_carbonate", EiParts.DUST);
        Item calciumOxideDust = materialPart("calcium_oxide", EiParts.DUST);
        Item calciumOxideTiny = materialPart("calcium_oxide", EiParts.TINY_DUST);
        Item calciumSulfateDust = materialPart("calcium_sulfate", EiParts.DUST);
        Item potassiumCarbonateTiny = materialPart("potassium_carbonate", EiParts.TINY_DUST);

        Item copperDust = materialPart("copper", EiParts.DUST);
        Item tinIngot = materialPart("tin", EiParts.INGOT);
        Item tinDust = materialPart("tin", EiParts.DUST);
        Item zincIngot = materialPart("zinc", EiParts.INGOT);
        Item zincDust = materialPart("zinc", EiParts.DUST);
        Item aluminumIngot = materialPart("aluminum", EiParts.INGOT);
        Item aluminumDust = materialPart("aluminum", EiParts.DUST);
        Item leadIngot = materialPart("lead", EiParts.INGOT);
        Item leadDust = materialPart("lead", EiParts.DUST);
        Item neodymiumIngot = materialPart("neodynium", EiParts.INGOT);
        Item neodymiumDust = materialPart("neodynium", EiParts.DUST);
        Item silverIngot = materialPart("silver", EiParts.INGOT);
        Item silverDust = materialPart("silver", EiParts.DUST);
        Item ironDust = materialPart("iron", EiParts.DUST);

        Ingredient limestoneOrCarbonate = Ingredient.of(ModItems.LIMESTONE.get(), calciumCarbonateDust);
        Ingredient clayOrBall = Ingredient.of(Items.CLAY, Items.CLAY_BALL);
        Ingredient ironIngotOrDust = CompoundIngredient.of(Ingredient.of(Tags.Items.INGOTS_IRON), Ingredient.of(ironDust));

        map.put(MultiblockMachineType.COKE_OVEN, List.of(
                recipe(MultiblockMachineType.COKE_OVEN, "logs_to_charcoal",
                        Ingredient.of(ItemTags.LOGS_THAT_BURN), 1, null, 0,
                        new ItemStack(Items.CHARCOAL, 2), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.COKE_OVEN, "tar_sand_to_coal",
                        Ingredient.of(ModItems.TAR_SAND.get()), 1, null, 0,
                        new ItemStack(Items.COAL, 1), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.COKE_OVEN, "limestone_to_quicklime",
                        limestoneOrCarbonate, 1, null, 0,
                        new ItemStack(calciumOxideDust, 1), ItemStack.EMPTY, 200)
        ));

        map.put(MultiblockMachineType.ALLOY_FOUNDRY, List.of(
                recipe(MultiblockMachineType.ALLOY_FOUNDRY, "bronze_ingot",
                        Ingredient.of(Items.COPPER_INGOT, copperDust), 3,
                        Ingredient.of(tinIngot, tinDust), 1,
                        new ItemStack(ModItems.BRONZE_INGOT.get(), 4), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.ALLOY_FOUNDRY, "brass_ingot",
                        Ingredient.of(Items.COPPER_INGOT, copperDust), 3,
                        Ingredient.of(zincIngot, zincDust), 1,
                        new ItemStack(ModItems.BRASS_INGOT.get(), 4), ItemStack.EMPTY, 200)
        ));

        map.put(MultiblockMachineType.BLAST_FURNACE, List.of(
                recipe(MultiblockMachineType.BLAST_FURNACE, "tin_ingot",
                        Ingredient.of(ModItems.CASSITERITE_ORE.get(), ModItems.RAW_CASSITERITE.get(), tinDust), 1, null, 0,
                        new ItemStack(tinIngot, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "aluminum_ingot",
                        Ingredient.of(ModItems.BAUXITE_ORE.get(), ModItems.RAW_BAUXITE.get(), aluminumDust), 1, null, 0,
                        new ItemStack(aluminumIngot, 1), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.BLAST_FURNACE, "lead_ingot",
                        Ingredient.of(ModItems.GALENA_ORE.get(), ModItems.RAW_GALENA.get(), leadDust), 1, null, 0,
                        new ItemStack(leadIngot, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "zinc_ingot",
                        Ingredient.of(ModItems.SPHALERITE_ORE.get(), zincDust), 1, null, 0,
                        new ItemStack(zincIngot, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "neodymium_ingot",
                        Ingredient.of(ModItems.MONAZITE_ORE.get(), ModItems.RAW_MONAZITE.get(), neodymiumDust), 1, null, 0,
                        new ItemStack(neodymiumIngot, 1), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.BLAST_FURNACE, "bronze_from_dust",
                        Ingredient.of(ModItems.BRONZE_DUST.get()), 1, null, 0,
                        new ItemStack(ModItems.BRONZE_INGOT.get(), 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "brass_from_dust",
                        Ingredient.of(ModItems.BRASS_DUST.get()), 1, null, 0,
                        new ItemStack(ModItems.BRASS_INGOT.get(), 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "silver_ingot",
                        Ingredient.of(silverDust), 1, null, 0,
                        new ItemStack(silverIngot, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "copper_ingot",
                        Ingredient.of(copperDust, Items.RAW_COPPER, Items.COPPER_ORE), 1, null, 0,
                        new ItemStack(Items.COPPER_INGOT, 1), ItemStack.EMPTY, 140),
                recipe(MultiblockMachineType.BLAST_FURNACE, "iron_ingot",
                        Ingredient.of(Items.RAW_IRON, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE), 1, null, 0,
                        new ItemStack(Items.IRON_INGOT, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.BLAST_FURNACE, "gold_ingot",
                        Ingredient.of(Items.RAW_GOLD, Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE), 1, null, 0,
                        new ItemStack(Items.GOLD_INGOT, 1), ItemStack.EMPTY, 160)
        ));

        map.put(MultiblockMachineType.KILN, List.of(
                recipe(MultiblockMachineType.KILN, "firebrick",
                        Ingredient.of(Items.BRICKS), 1, clayOrBall, 1,
                        new ItemStack(ModItems.FIREBRICK.get(), 2), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.KILN, "foundry_bricks",
                        Ingredient.of(ModItems.FIREBRICK.get()), 1, ironIngotOrDust, 1,
                        new ItemStack(ModItems.FOUNDRY_BRICKS.get(), 2), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.KILN, "blast_furnace_bricks",
                        Ingredient.of(ModItems.FIREBRICK.get()), 1, limestoneOrCarbonate, 1,
                        new ItemStack(ModItems.BLAST_FURNACE_BRICKS.get(), 2), ItemStack.EMPTY, 200),
                recipe(MultiblockMachineType.KILN, "glass_and_quicklime",
                        Ingredient.of(ItemTags.SAND), 1, limestoneOrCarbonate, 1,
                        new ItemStack(Items.GLASS, 2), new ItemStack(calciumOxideTiny, 1), 160),
                recipe(MultiblockMachineType.KILN, "ceramic_fiber",
                        clayOrBall, 1, Ingredient.of(ItemTags.SAND), 1,
                        new ItemStack(ModItems.CERAMIC_FIBER.get(), 2), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.KILN, "brick",
                        Ingredient.of(Items.CLAY_BALL), 1, null, 0,
                        new ItemStack(Items.BRICK, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "terracotta",
                        Ingredient.of(Items.CLAY), 1, null, 0,
                        new ItemStack(Items.TERRACOTTA, 1), ItemStack.EMPTY, 120),
                recipe(MultiblockMachineType.KILN, "glass",
                        Ingredient.of(ItemTags.SAND), 1, null, 0,
                        new ItemStack(Items.GLASS, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "stone",
                        Ingredient.of(Items.COBBLESTONE), 1, null, 0,
                        new ItemStack(Items.STONE, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "smooth_stone",
                        Ingredient.of(Items.STONE), 1, null, 0,
                        new ItemStack(Items.SMOOTH_STONE, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "cracked_stone_bricks",
                        Ingredient.of(Items.STONE_BRICKS), 1, null, 0,
                        new ItemStack(Items.CRACKED_STONE_BRICKS, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "nether_brick",
                        Ingredient.of(Items.NETHERRACK), 1, null, 0,
                        new ItemStack(Items.NETHER_BRICK, 1), ItemStack.EMPTY, 100),
                recipe(MultiblockMachineType.KILN, "quicklime",
                        limestoneOrCarbonate, 1, null, 0,
                        new ItemStack(calciumOxideDust, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.KILN, "calcium_sulfate",
                        Ingredient.of(ModItems.GYPSUM.get()), 1, null, 0,
                        new ItemStack(calciumSulfateDust, 1), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.KILN, "borosilicate_glass",
                        Ingredient.of(Items.GLASS), 1, Ingredient.of(Items.QUARTZ), 1,
                        new ItemStack(ModItems.BOROSILICATE_GLASS.get(), 2), ItemStack.EMPTY, 160),
                recipe(MultiblockMachineType.KILN, "borosilicate_glass_from_borate",
                        Ingredient.of(Items.GLASS), 1, Ingredient.of(materialPart("sodium_borate", EiParts.DUST)), 1,
                        new ItemStack(ModItems.BOROSILICATE_GLASS.get(), 4), ItemStack.EMPTY, 160)
        ));

        map.put(MultiblockMachineType.CHARCOAL_FURNACE, List.of(
                recipe(MultiblockMachineType.CHARCOAL_FURNACE, "double_log_pyrolysis",
                        Ingredient.of(ItemTags.LOGS_THAT_BURN), 1, Ingredient.of(ItemTags.LOGS_THAT_BURN), 1,
                        new ItemStack(Items.CHARCOAL, 4), new ItemStack(potassiumCarbonateTiny, 2), 220),
                recipe(MultiblockMachineType.CHARCOAL_FURNACE, "log_and_tar_sand_pyrolysis",
                        Ingredient.of(ItemTags.LOGS_THAT_BURN), 1, Ingredient.of(ModItems.TAR_SAND.get()), 1,
                        new ItemStack(Items.CHARCOAL, 3), new ItemStack(Items.COAL, 1), 200),
                recipe(MultiblockMachineType.CHARCOAL_FURNACE, "log_charring",
                        Ingredient.of(ItemTags.LOGS_THAT_BURN), 1, null, 0,
                        new ItemStack(Items.CHARCOAL, 2), new ItemStack(potassiumCarbonateTiny, 1), 140),
                recipe(MultiblockMachineType.CHARCOAL_FURNACE, "planks_charring",
                        Ingredient.of(ItemTags.PLANKS), 4, null, 0,
                        new ItemStack(Items.CHARCOAL, 2), new ItemStack(potassiumCarbonateTiny, 1), 140),
                recipe(MultiblockMachineType.CHARCOAL_FURNACE, "tar_sand_pyrolysis",
                        Ingredient.of(ModItems.TAR_SAND.get()), 1, null, 0,
                        new ItemStack(Items.COAL, 1), new ItemStack(Items.SAND, 1), 180)
        ));

        return Map.copyOf(map);
    }

    private static Item materialPart(String materialName, com.garube.extractiveindustries.materials.part.PartTemplate part) {
        return MaterialRegistry.getMaterial(materialName).getPart(part).asItem();
    }

    private static MultiblockRecipe recipe(
            MultiblockMachineType type,
            String name,
            Ingredient inputA,
            int countA,
            @Nullable Ingredient inputB,
            int countB,
            ItemStack outputA,
            ItemStack outputB,
            int processTicks
    ) {
        return new MultiblockRecipe(
                ExtractiveIndustries.id(type.id() + "/" + name),
                type,
                inputA,
                countA,
                inputB,
                countB,
                outputA,
                outputB,
                processTicks
        );
    }
}
