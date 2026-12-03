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
    LIMESTONE("limestone", "Calcium Carbonate", ModItems.LIMESTONE_DUST, ModBlocks.LIMESTONE_BLOCK, null, null, ModItems.RAW_LIMESTONE, "calcium", "carbonate"),
    QUICKLIME("quicklime", "Calcium Oxide", ModItems.QUICKLIME_DUST, null, null, null, null, "calcium", "oxide"),
    SLAKED_LIME("slaked_lime", "Calcium Hydroxide", ModItems.SLAKED_LIME_DUST, null, null, null, null, "calcium", "hydroxide"),
    GYPSUM("gypsum", "Calcium Sulfate", ModItems.GYPSUM_DUST, ModBlocks.GYPSUM_BLOCK, null, null, ModItems.RAW_GYPSUM, "calcium", "sulfate"),
    CALCIUM_PHOSPHATE("calcium_phosphate", "Calcium Phosphate", ModItems.CALCIUM_PHOSPHATE_DUST, null, null, null, null, "calcium", "phosphate"),
    CALCIUM_NITRATE("calcium_nitrate", "Calcium Nitrate", ModItems.CALCIUM_NITRATE_DUST, null, null, null, null, "calcium", "nitrate"),
    FLUORITE("fluorite", "Calcium Fluoride", ModItems.FLUORITE_DUST, null, ModBlocks.FLUORITE_ORE, ModItems.FLUORITE_GEM, null, "calcium", "fluoride"),
    CALCIUM_CHLORIDE("calcium_chloride", "Calcium Chloride", ModItems.CALCIUM_CHLORIDE_DUST, null, null, null, null, "calcium", "chloride"),

    SODA_ASH("soda_ash", "Sodium Carbonate", ModItems.SODA_ASH_DUST, null, null, null, null, "sodium", "carbonate"),
    SODIUM_HYDROXIDE("sodium_hydroxide", "Sodium Hydroxide", ModItems.SODIUM_HYDROXIDE_DUST, null, null, null, null, "sodium", "hydroxide"),
    SODIUM_SULFATE("sodium_sulfate", "Sodium Sulfate", ModItems.SODIUM_SULFATE_DUST, null, null, null, null, "sodium", "sulfate"),
    SODIUM_PHOSPHATE("sodium_phosphate", "Sodium Phosphate", ModItems.SODIUM_PHOSPHATE_DUST, null, null, null, null, "sodium", "phosphate"),
    SODIUM_NITRATE("sodium_nitrate", "Sodium Nitrate", ModItems.SODIUM_NITRATE_DUST, null, null, null, null, "sodium", "nitrate"),
    SODIUM_FLUORIDE("sodium_fluoride", "Sodium Fluoride", ModItems.SODIUM_FLUORIDE_DUST, null, null, null, null, "sodium", "fluoride"),
    HALITE("halite", "Sodium Chloride", ModItems.HALITE_DUST, ModBlocks.HALITE_BLOCK, null, null, ModItems.RAW_HALITE, "sodium", "chloride"),

    POTASH("potash", "Potassium Carbonate", ModItems.POTASH_DUST, ModBlocks.POTASH_BLOCK, null, null, ModItems.RAW_POTASH, "potassium", "carbonate"),
    POTASSIUM_HYDROXIDE("potassium_hydroxide", "Potassium Hydroxide", ModItems.POTASSIUM_HYDROXIDE_DUST, null, null, null, null, "potassium", "hydroxide"),
    POTASSIUM_SULFATE("potassium_sulfate", "Potassium Sulfate", ModItems.POTASSIUM_SULFATE_DUST, null, null, null, null, "potassium", "sulfate"),
    POTASSIUM_PHOSPHATE("potassium_phosphate", "Potassium Phosphate", ModItems.POTASSIUM_PHOSPHATE_DUST, null, null, null, null, "potassium", "phosphate"),
    POTASSIUM_NITRATE("potassium_nitrate", "Potassium Nitrate", ModItems.POTASSIUM_NITRATE_DUST, null, null, null, null, "potassium", "nitrate"),
    POTASSIUM_FLUORIDE("potassium_fluoride", "Potassium Fluoride", ModItems.POTASSIUM_FLUORIDE_DUST, null, null, null, null, "potassium", "fluoride"),
    SYLVITE("sylvite", "Potassium Chloride", ModItems.SYLVITE_DUST, ModBlocks.SYLVITE_BLOCK, null, null, ModItems.RAW_SYLVITE, "potassium", "chloride"),

    LITHIUM_CARBONATE("lithium_carbonate", "Lithium Carbonate", ModItems.LITHIUM_CARBONATE_DUST, null, null, null, null, "lithium", "carbonate"),
    LITHIUM_HYDROXIDE("lithium_hydroxide", "Lithium Hydroxide", ModItems.LITHIUM_HYDROXIDE_DUST, null, null, null, null, "lithium", "hydroxide"),
    LITHIUM_SULFATE("lithium_sulfate", "Lithium Sulfate", ModItems.LITHIUM_SULFATE_DUST, null, null, null, null, "lithium", "sulfate"),
    LITHIUM_PHOSPHATE("lithium_phosphate", "Lithium Phosphate", ModItems.LITHIUM_PHOSPHATE_DUST, null, null, null, null, "lithium", "phosphate"),
    LITHIUM_NITRATE("lithium_nitrate", "Lithium Nitrate", ModItems.LITHIUM_NITRATE_DUST, null, null, null, null, "lithium", "nitrate"),
    LITHIUM_FLUORIDE("lithium_fluoride", "Lithium Fluoride", ModItems.LITHIUM_FLUORIDE_DUST, null, null, null, null, "lithium", "fluoride"),
    LITHIUM_SALT("lithium_salt", "Lithium Chloride", ModItems.LITHIUM_SALT_DUST, ModBlocks.LITHIUM_SALT_BLOCK, null, null, null, "lithium", "chloride");

    private final String id;
    private final String description;
    private final Supplier<Item> dust;
    private final @Nullable Supplier<Block> storageBlock;
    private final @Nullable Supplier<Block> oreBlock;
    private final @Nullable Supplier<Item> gem;
    private final @Nullable Supplier<Item> rawItem;
    private final List<String> resourceTags;

    ModChemicalCompounds(
            String id,
            String description,
            Supplier<Item> dust,
            @Nullable Supplier<Block> storageBlock,
            @Nullable Supplier<Block> oreBlock,
            @Nullable Supplier<Item> gem,
            @Nullable Supplier<Item> rawItem,
            String... resourceTags
    ) {
        this.id = id;
        this.description = description;
        this.dust = dust;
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
}
