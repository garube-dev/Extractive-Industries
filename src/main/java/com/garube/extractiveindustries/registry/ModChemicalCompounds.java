package com.garube.extractiveindustries.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Central definition table for all 29 mineral/chemical compounds, their variants,
 * chemical descriptions, and common resource tags ({@code c:dusts/*}, {@code c:storage_blocks/*}, etc.).
 */
public enum ModChemicalCompounds {
    CALCIUM_CARBONATE("calcium_carbonate", "Calcium Carbonate", ModItems.CALCIUM_CARBONATE_DUST, ModItems.CALCIUM_CARBONATE_TINY_DUST, ModBlocks.CALCIUM_CARBONATE_BLOCK, "calcium", "carbonate", "chemical"),
    CALCIUM_OXIDE("calcium_oxide", "Calcium Oxide", ModItems.CALCIUM_OXIDE_DUST, ModItems.CALCIUM_OXIDE_TINY_DUST, ModBlocks.CALCIUM_OXIDE_BLOCK, "calcium", "oxide", "chemical"),
    CALCIUM_HYDROXIDE("calcium_hydroxide", "Calcium Hydroxide", ModItems.CALCIUM_HYDROXIDE_DUST, ModItems.CALCIUM_HYDROXIDE_TINY_DUST, ModBlocks.CALCIUM_HYDROXIDE_BLOCK, "calcium", "hydroxide", "chemical"),
    CALCIUM_SULFATE("calcium_sulfate", "Calcium Sulfate", ModItems.CALCIUM_SULFATE_DUST, ModItems.CALCIUM_SULFATE_TINY_DUST, ModBlocks.CALCIUM_SULFATE_BLOCK, "calcium", "sulfate", "chemical"),
    CALCIUM_PHOSPHATE("calcium_phosphate", "Calcium Phosphate", ModItems.CALCIUM_PHOSPHATE_DUST, ModItems.CALCIUM_PHOSPHATE_TINY_DUST, ModBlocks.CALCIUM_PHOSPHATE_BLOCK, "calcium", "phosphate", "chemical"),
    CALCIUM_NITRATE("calcium_nitrate", "Calcium Nitrate", ModItems.CALCIUM_NITRATE_DUST, ModItems.CALCIUM_NITRATE_TINY_DUST, ModBlocks.CALCIUM_NITRATE_BLOCK, "calcium", "nitrate", "chemical"),
    CALCIUM_FLUORIDE("calcium_fluoride", "Calcium Fluoride", ModItems.CALCIUM_FLUORIDE_DUST, ModItems.CALCIUM_FLUORIDE_TINY_DUST, ModBlocks.CALCIUM_FLUORIDE_BLOCK, "calcium", "fluoride", "chemical"),
    CALCIUM_CHLORIDE("calcium_chloride", "Calcium Chloride", ModItems.CALCIUM_CHLORIDE_DUST, ModItems.CALCIUM_CHLORIDE_TINY_DUST, ModBlocks.CALCIUM_CHLORIDE_BLOCK, "calcium", "chloride", "chemical"),

    SODIUM_CARBONATE("sodium_carbonate", "Sodium Carbonate", ModItems.SODIUM_CARBONATE_DUST, ModItems.SODIUM_CARBONATE_TINY_DUST, ModBlocks.SODIUM_CARBONATE_BLOCK, "sodium", "carbonate", "chemical"),
    SODIUM_HYDROXIDE("sodium_hydroxide", "Sodium Hydroxide", ModItems.SODIUM_HYDROXIDE_DUST, ModItems.SODIUM_HYDROXIDE_TINY_DUST, ModBlocks.SODIUM_HYDROXIDE_BLOCK, "sodium", "hydroxide", "chemical"),
    SODIUM_SULFATE("sodium_sulfate", "Sodium Sulfate", ModItems.SODIUM_SULFATE_DUST, ModItems.SODIUM_SULFATE_TINY_DUST, ModBlocks.SODIUM_SULFATE_BLOCK, "sodium", "sulfate", "chemical"),
    SODIUM_PHOSPHATE("sodium_phosphate", "Sodium Phosphate", ModItems.SODIUM_PHOSPHATE_DUST, ModItems.SODIUM_PHOSPHATE_TINY_DUST, ModBlocks.SODIUM_PHOSPHATE_BLOCK, "sodium", "phosphate", "chemical"),
    SODIUM_NITRATE("sodium_nitrate", "Sodium Nitrate", ModItems.SODIUM_NITRATE_DUST, ModItems.SODIUM_NITRATE_TINY_DUST, ModBlocks.SODIUM_NITRATE_BLOCK, "sodium", "nitrate", "chemical"),
    SODIUM_FLUORIDE("sodium_fluoride", "Sodium Fluoride", ModItems.SODIUM_FLUORIDE_DUST, ModItems.SODIUM_FLUORIDE_TINY_DUST, ModBlocks.SODIUM_FLUORIDE_BLOCK, "sodium", "fluoride", "chemical"),
    SODIUM_CHLORIDE("sodium_chloride", "Sodium Chloride", ModItems.SODIUM_CHLORIDE_DUST, ModItems.SODIUM_CHLORIDE_TINY_DUST, ModBlocks.SODIUM_CHLORIDE_BLOCK, "sodium", "chloride", "chemical"),

    POTASSIUM_CARBONATE("potassium_carbonate", "Potassium Carbonate", ModItems.POTASSIUM_CARBONATE_DUST, ModItems.POTASSIUM_CARBONATE_TINY_DUST, ModBlocks.POTASSIUM_CARBONATE_BLOCK, "potassium", "carbonate", "chemical"),
    POTASSIUM_HYDROXIDE("potassium_hydroxide", "Potassium Hydroxide", ModItems.POTASSIUM_HYDROXIDE_DUST, ModItems.POTASSIUM_HYDROXIDE_TINY_DUST, ModBlocks.POTASSIUM_HYDROXIDE_BLOCK, "potassium", "hydroxide", "chemical"),
    POTASSIUM_SULFATE("potassium_sulfate", "Potassium Sulfate", ModItems.POTASSIUM_SULFATE_DUST, ModItems.POTASSIUM_SULFATE_TINY_DUST, ModBlocks.POTASSIUM_SULFATE_BLOCK, "potassium", "sulfate", "chemical"),
    POTASSIUM_PHOSPHATE("potassium_phosphate", "Potassium Phosphate", ModItems.POTASSIUM_PHOSPHATE_DUST, ModItems.POTASSIUM_PHOSPHATE_TINY_DUST, ModBlocks.POTASSIUM_PHOSPHATE_BLOCK, "potassium", "phosphate", "chemical"),
    POTASSIUM_NITRATE("potassium_nitrate", "Potassium Nitrate", ModItems.POTASSIUM_NITRATE_DUST, ModItems.POTASSIUM_NITRATE_TINY_DUST, ModBlocks.POTASSIUM_NITRATE_BLOCK, "potassium", "nitrate", "chemical"),
    POTASSIUM_FLUORIDE("potassium_fluoride", "Potassium Fluoride", ModItems.POTASSIUM_FLUORIDE_DUST, ModItems.POTASSIUM_FLUORIDE_TINY_DUST, ModBlocks.POTASSIUM_FLUORIDE_BLOCK, "potassium", "fluoride", "chemical"),
    POTASSIUM_CHLORIDE("potassium_chloride", "Potassium Chloride", ModItems.POTASSIUM_CHLORIDE_DUST, ModItems.POTASSIUM_CHLORIDE_TINY_DUST, ModBlocks.POTASSIUM_CHLORIDE_BLOCK, "potassium", "chloride", "chemical"),

    LITHIUM_CARBONATE("lithium_carbonate", "Lithium Carbonate", ModItems.LITHIUM_CARBONATE_DUST, ModItems.LITHIUM_CARBONATE_TINY_DUST, ModBlocks.LITHIUM_CARBONATE_BLOCK, "lithium", "carbonate", "chemical"),
    LITHIUM_HYDROXIDE("lithium_hydroxide", "Lithium Hydroxide", ModItems.LITHIUM_HYDROXIDE_DUST, ModItems.LITHIUM_HYDROXIDE_TINY_DUST, ModBlocks.LITHIUM_HYDROXIDE_BLOCK, "lithium", "hydroxide", "chemical"),
    LITHIUM_SULFATE("lithium_sulfate", "Lithium Sulfate", ModItems.LITHIUM_SULFATE_DUST, ModItems.LITHIUM_SULFATE_TINY_DUST, ModBlocks.LITHIUM_SULFATE_BLOCK, "lithium", "sulfate", "chemical"),
    LITHIUM_PHOSPHATE("lithium_phosphate", "Lithium Phosphate", ModItems.LITHIUM_PHOSPHATE_DUST, ModItems.LITHIUM_PHOSPHATE_TINY_DUST, ModBlocks.LITHIUM_PHOSPHATE_BLOCK, "lithium", "phosphate", "chemical"),
    LITHIUM_NITRATE("lithium_nitrate", "Lithium Nitrate", ModItems.LITHIUM_NITRATE_DUST, ModItems.LITHIUM_NITRATE_TINY_DUST, ModBlocks.LITHIUM_NITRATE_BLOCK, "lithium", "nitrate", "chemical"),
    LITHIUM_FLUORIDE("lithium_fluoride", "Lithium Fluoride", ModItems.LITHIUM_FLUORIDE_DUST, ModItems.LITHIUM_FLUORIDE_TINY_DUST, ModBlocks.LITHIUM_FLUORIDE_BLOCK, "lithium", "fluoride", "chemical"),
    LITHIUM_CHLORIDE("lithium_chloride", "Lithium Chloride", ModItems.LITHIUM_CHLORIDE_DUST, ModItems.LITHIUM_CHLORIDE_TINY_DUST, ModBlocks.LITHIUM_CHLORIDE_BLOCK, "lithium", "chloride", "chemical");

    private final String id;
    private final String description;
    private final Supplier<Item> dust;
    private final Supplier<Item> tinyDust;
    private final Supplier<Block> storageBlock;
    private final List<String> resourceTags;

    ModChemicalCompounds(
            String id,
            String description,
            Supplier<Item> dust,
            Supplier<Item> tinyDust,
            Supplier<Block> storageBlock,
            String... resourceTags
    ) {
        this.id = id;
        this.description = description;
        this.dust = dust;
        this.tinyDust = tinyDust;
        this.storageBlock = storageBlock;
        this.resourceTags = List.of(resourceTags);
    }

    public String id() {
        return id;
    }

    public String description() {
        return description;
    }

    public String tooltipTranslationKey() {
        return "tooltip.extractiveindustries.compound." + id;
    }

    public Item dust() {
        return dust.get();
    }

    public Item tinyDust() {
        return tinyDust.get();
    }

    public Block storageBlock() {
        return storageBlock.get();
    }

    public List<String> resourceTags() {
        return resourceTags;
    }

    public boolean isChemical() {
        return resourceTags.contains("chemical");
    }
}
