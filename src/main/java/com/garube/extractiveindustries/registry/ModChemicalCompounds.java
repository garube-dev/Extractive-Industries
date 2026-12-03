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
    LIMESTONE("limestone", "Calcium Carbonate", ModItems.LIMESTONE_DUST, ModItems.LIMESTONE_TINY_DUST, ModBlocks.LIMESTONE, null, null, null, "calcium", "carbonate"),
    QUICKLIME("quicklime", "Calcium Oxide", ModItems.QUICKLIME_DUST, ModItems.QUICKLIME_TINY_DUST, null, null, null, null, "calcium", "oxide", "chemical"),
    SLAKED_LIME("slaked_lime", "Calcium Hydroxide", ModItems.SLAKED_LIME_DUST, ModItems.SLAKED_LIME_TINY_DUST, null, null, null, null, "calcium", "hydroxide", "chemical"),
    GYPSUM("gypsum", "Calcium Sulfate", ModItems.GYPSUM_DUST, ModItems.GYPSUM_TINY_DUST, ModBlocks.GYPSUM, null, ModItems.GYPSUM_GEM, null, "calcium", "sulfate"),
    CALCIUM_PHOSPHATE("calcium_phosphate", "Calcium Phosphate", ModItems.CALCIUM_PHOSPHATE_DUST, ModItems.CALCIUM_PHOSPHATE_TINY_DUST, null, null, null, null, "calcium", "phosphate", "chemical"),
    CALCIUM_NITRATE("calcium_nitrate", "Calcium Nitrate", ModItems.CALCIUM_NITRATE_DUST, ModItems.CALCIUM_NITRATE_TINY_DUST, null, null, null, null, "calcium", "nitrate", "chemical"),
    FLUORITE("fluorite", "Calcium Fluoride", ModItems.FLUORITE_DUST, ModItems.FLUORITE_TINY_DUST, ModBlocks.FLUORITE_BLOCK, ModBlocks.FLUORITE_ORE, ModItems.FLUORITE_GEM, null, "calcium", "fluoride"),
    CALCIUM_CHLORIDE("calcium_chloride", "Calcium Chloride", ModItems.CALCIUM_CHLORIDE_DUST, ModItems.CALCIUM_CHLORIDE_TINY_DUST, null, null, null, null, "calcium", "chloride", "chemical"),

    SODA_ASH("soda_ash", "Sodium Carbonate", ModItems.SODA_ASH_DUST, ModItems.SODA_ASH_TINY_DUST, ModBlocks.SODA_ASH, null, null, null, "sodium", "carbonate"),
    SODIUM_HYDROXIDE("sodium_hydroxide", "Sodium Hydroxide", ModItems.SODIUM_HYDROXIDE_DUST, ModItems.SODIUM_HYDROXIDE_TINY_DUST, null, null, null, null, "sodium", "hydroxide", "chemical"),
    SODIUM_SULFATE("sodium_sulfate", "Sodium Sulfate", ModItems.SODIUM_SULFATE_DUST, ModItems.SODIUM_SULFATE_TINY_DUST, null, null, null, null, "sodium", "sulfate", "chemical"),
    SODIUM_PHOSPHATE("sodium_phosphate", "Sodium Phosphate", ModItems.SODIUM_PHOSPHATE_DUST, ModItems.SODIUM_PHOSPHATE_TINY_DUST, null, null, null, null, "sodium", "phosphate", "chemical"),
    SODIUM_NITRATE("sodium_nitrate", "Sodium Nitrate", ModItems.SODIUM_NITRATE_DUST, ModItems.SODIUM_NITRATE_TINY_DUST, null, null, null, null, "sodium", "nitrate", "chemical"),
    SODIUM_FLUORIDE("sodium_fluoride", "Sodium Fluoride", ModItems.SODIUM_FLUORIDE_DUST, ModItems.SODIUM_FLUORIDE_TINY_DUST, null, null, null, null, "sodium", "fluoride", "chemical"),
    HALITE("halite", "Sodium Chloride", ModItems.HALITE_DUST, ModItems.HALITE_TINY_DUST, ModBlocks.HALITE, null, null, null, "sodium", "chloride"),

    POTASH("potash", "Potassium Carbonate", ModItems.POTASH_DUST, ModItems.POTASH_TINY_DUST, ModBlocks.POTASH, null, null, null, "potassium", "carbonate"),
    POTASSIUM_HYDROXIDE("potassium_hydroxide", "Potassium Hydroxide", ModItems.POTASSIUM_HYDROXIDE_DUST, ModItems.POTASSIUM_HYDROXIDE_TINY_DUST, null, null, null, null, "potassium", "hydroxide", "chemical"),
    POTASSIUM_SULFATE("potassium_sulfate", "Potassium Sulfate", ModItems.POTASSIUM_SULFATE_DUST, ModItems.POTASSIUM_SULFATE_TINY_DUST, null, null, null, null, "potassium", "sulfate", "chemical"),
    POTASSIUM_PHOSPHATE("potassium_phosphate", "Potassium Phosphate", ModItems.POTASSIUM_PHOSPHATE_DUST, ModItems.POTASSIUM_PHOSPHATE_TINY_DUST, null, null, null, null, "potassium", "phosphate", "chemical"),
    POTASSIUM_NITRATE("potassium_nitrate", "Potassium Nitrate", ModItems.POTASSIUM_NITRATE_DUST, ModItems.POTASSIUM_NITRATE_TINY_DUST, null, null, null, null, "potassium", "nitrate", "chemical"),
    POTASSIUM_FLUORIDE("potassium_fluoride", "Potassium Fluoride", ModItems.POTASSIUM_FLUORIDE_DUST, ModItems.POTASSIUM_FLUORIDE_TINY_DUST, null, null, null, null, "potassium", "fluoride", "chemical"),
    SYLVITE("sylvite", "Potassium Chloride", ModItems.SYLVITE_DUST, ModItems.SYLVITE_TINY_DUST, ModBlocks.SYLVITE_BLOCK, null, null, null, "potassium", "chloride"),

    LITHIUM_CARBONATE("lithium_carbonate", "Lithium Carbonate", ModItems.LITHIUM_CARBONATE_DUST, ModItems.LITHIUM_CARBONATE_TINY_DUST, null, null, null, null, "lithium", "carbonate", "chemical"),
    LITHIUM_HYDROXIDE("lithium_hydroxide", "Lithium Hydroxide", ModItems.LITHIUM_HYDROXIDE_DUST, ModItems.LITHIUM_HYDROXIDE_TINY_DUST, null, null, null, null, "lithium", "hydroxide", "chemical"),
    LITHIUM_SULFATE("lithium_sulfate", "Lithium Sulfate", ModItems.LITHIUM_SULFATE_DUST, ModItems.LITHIUM_SULFATE_TINY_DUST, null, null, null, null, "lithium", "sulfate", "chemical"),
    LITHIUM_PHOSPHATE("lithium_phosphate", "Lithium Phosphate", ModItems.LITHIUM_PHOSPHATE_DUST, ModItems.LITHIUM_PHOSPHATE_TINY_DUST, null, null, null, null, "lithium", "phosphate", "chemical"),
    LITHIUM_NITRATE("lithium_nitrate", "Lithium Nitrate", ModItems.LITHIUM_NITRATE_DUST, ModItems.LITHIUM_NITRATE_TINY_DUST, null, null, null, null, "lithium", "nitrate", "chemical"),
    LITHIUM_FLUORIDE("lithium_fluoride", "Lithium Fluoride", ModItems.LITHIUM_FLUORIDE_DUST, ModItems.LITHIUM_FLUORIDE_TINY_DUST, null, null, null, null, "lithium", "fluoride", "chemical"),
    LITHIUM_SALT("lithium_salt", "Lithium Chloride", ModItems.LITHIUM_SALT_DUST, ModItems.LITHIUM_SALT_TINY_DUST, ModBlocks.LITHIUM_SALT_BLOCK, null, null, null, "lithium", "chloride");

    private final String id;
    private final String description;
    private final Supplier<Item> dust;
    private final Supplier<Item> tinyDust;
    private final @Nullable Supplier<Block> storageBlock;
    private final @Nullable Supplier<Block> oreBlock;
    private final @Nullable Supplier<Item> gem;
    private final @Nullable Supplier<Item> rawItem;
    private final List<String> resourceTags;

    ModChemicalCompounds(
            String id,
            String description,
            Supplier<Item> dust,
            Supplier<Item> tinyDust,
            @Nullable Supplier<Block> storageBlock,
            @Nullable Supplier<Block> oreBlock,
            @Nullable Supplier<Item> gem,
            @Nullable Supplier<Item> rawItem,
            String... resourceTags
    ) {
        this.id = id;
        this.description = description;
        this.dust = dust;
        this.tinyDust = tinyDust;
        this.storageBlock = storageBlock;
        this.oreBlock = oreBlock;
        this.gem = gem;
        this.rawItem = rawItem;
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

    public @Nullable Block storageBlock() {
        return storageBlock != null ? storageBlock.get() : null;
    }

    public @Nullable Block oreBlock() {
        return oreBlock != null ? oreBlock.get() : null;
    }

    public @Nullable Item gem() {
        return gem != null ? gem.get() : null;
    }

    public @Nullable Item rawItem() {
        return rawItem != null ? rawItem.get() : null;
    }

    public List<String> resourceTags() {
        return resourceTags;
    }

    public boolean isChemical() {
        return resourceTags.contains("chemical");
    }
}
