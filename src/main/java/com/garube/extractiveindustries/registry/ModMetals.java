package com.garube.extractiveindustries.registry;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/**
 * Central metal definition table aligning {@code INGOTS.csv} metals (plus alloys) with their
 * storage block, block style, ingot, nugget, dust, tiny dust, color, and finish.
 */
public enum ModMetals {
    ALUMINUM("aluminum", "Aluminum", BlockStyle.NETHERITE, 0xDAE4EC, true,
            ModBlocks.ALUMINUM_BLOCK, ModItems.ALUMINUM_INGOT, ModItems.ALUMINUM_NUGGET, ModItems.ALUMINUM_DUST, ModItems.ALUMINUM_TINY_DUST),
    ARSENIC("arsenic", "Arsenic", BlockStyle.COAL, 0x6E7878, false,
            ModBlocks.ARSENIC_BLOCK, ModItems.ARSENIC_INGOT, ModItems.ARSENIC_NUGGET, ModItems.ARSENIC_DUST, ModItems.ARSENIC_TINY_DUST),
    CHROMIUM("chromium", "Chromium", BlockStyle.NETHERITE, 0xDCE4EB, true,
            ModBlocks.CHROMIUM_BLOCK, ModItems.CHROMIUM_INGOT, ModItems.CHROMIUM_NUGGET, ModItems.CHROMIUM_DUST, ModItems.CHROMIUM_TINY_DUST),
    COBALT("cobalt", "Cobalt", BlockStyle.EMERALD, 0x3E76DF, true,
            ModBlocks.COBALT_BLOCK, ModItems.COBALT_INGOT, ModItems.COBALT_NUGGET, ModItems.COBALT_DUST, ModItems.COBALT_TINY_DUST),
    COPPER("copper", "Copper", BlockStyle.IRON, 0xE57A4E, false,
            () -> Blocks.COPPER_BLOCK, () -> Items.COPPER_INGOT, ModItems.COPPER_NUGGET, ModItems.COPPER_DUST, ModItems.COPPER_TINY_DUST),
    GOLD("gold", "Gold", BlockStyle.DIAMOND, 0xF2CA38, true,
            () -> Blocks.GOLD_BLOCK, () -> Items.GOLD_INGOT, () -> Items.GOLD_NUGGET, ModItems.GOLD_DUST, ModItems.GOLD_TINY_DUST),
    IRON("iron", "Iron", BlockStyle.IRON, 0xD8D8DC, false,
            () -> Blocks.IRON_BLOCK, () -> Items.IRON_INGOT, () -> Items.IRON_NUGGET, ModItems.IRON_DUST, ModItems.IRON_TINY_DUST),
    LANTHANUM("lanthanum", "Lanthanum", BlockStyle.EMERALD, 0xD4B26A, true,
            ModBlocks.LANTHANUM_BLOCK, ModItems.LANTHANUM_INGOT, ModItems.LANTHANUM_NUGGET, ModItems.LANTHANUM_DUST, ModItems.LANTHANUM_TINY_DUST),
    LEAD("lead", "Lead", BlockStyle.COPPER, 0x6E718A, false,
            ModBlocks.LEAD_BLOCK, ModItems.LEAD_INGOT, ModItems.LEAD_NUGGET, ModItems.LEAD_DUST, ModItems.LEAD_TINY_DUST),
    NEODYNIUM("neodynium", "Neodynium", BlockStyle.IRON, 0xA69BB8, true,
            ModBlocks.NEODYNIUM_BLOCK, ModItems.NEODYNIUM_INGOT, ModItems.NEODYNIUM_NUGGET, ModItems.NEODYNIUM_DUST, ModItems.NEODYNIUM_TINY_DUST),
    NICKEL("nickel", "Nickel", BlockStyle.COPPER, 0xCFC38A, false,
            ModBlocks.NICKEL_BLOCK, ModItems.NICKEL_INGOT, ModItems.NICKEL_NUGGET, ModItems.NICKEL_DUST, ModItems.NICKEL_TINY_DUST),
    SILVER("silver", "Silver", BlockStyle.DIAMOND, 0xEAECF0, true,
            ModBlocks.SILVER_BLOCK, ModItems.SILVER_INGOT, ModItems.SILVER_NUGGET, ModItems.SILVER_DUST, ModItems.SILVER_TINY_DUST),
    TIN("tin", "Tin", BlockStyle.COPPER, 0xC8D2DC, false,
            ModBlocks.TIN_BLOCK, ModItems.TIN_INGOT, ModItems.TIN_NUGGET, ModItems.TIN_DUST, ModItems.TIN_TINY_DUST),
    TITANIUM("titanium", "Titanium", BlockStyle.EMERALD, 0xB4A9C8, true,
            ModBlocks.TITANIUM_BLOCK, ModItems.TITANIUM_INGOT, ModItems.TITANIUM_NUGGET, ModItems.TITANIUM_DUST, ModItems.TITANIUM_TINY_DUST),
    TUNGSTEN("tungsten", "Tungsten", BlockStyle.NETHERITE, 0x5E6472, false,
            ModBlocks.TUNGSTEN_BLOCK, ModItems.TUNGSTEN_INGOT, ModItems.TUNGSTEN_NUGGET, ModItems.TUNGSTEN_DUST, ModItems.TUNGSTEN_TINY_DUST),
    URANIUM("uranium", "Uranium", BlockStyle.COAL, 0x4E9E40, false,
            ModBlocks.URANIUM_BLOCK, ModItems.URANIUM_INGOT, ModItems.URANIUM_NUGGET, ModItems.URANIUM_DUST, ModItems.URANIUM_TINY_DUST),
    ZINC("zinc", "Zinc", BlockStyle.COPPER, 0xBAC4B4, false,
            ModBlocks.ZINC_BLOCK, ModItems.ZINC_INGOT, ModItems.ZINC_NUGGET, ModItems.ZINC_DUST, ModItems.ZINC_TINY_DUST),
    BRONZE("bronze", "Bronze", BlockStyle.COPPER, 0xD88642, false,
            ModBlocks.BRONZE_BLOCK, ModItems.BRONZE_INGOT, ModItems.BRONZE_NUGGET, ModItems.BRONZE_DUST, ModItems.BRONZE_TINY_DUST),
    BRASS("brass", "Brass", BlockStyle.COPPER, 0xE5BA4E, false,
            ModBlocks.BRASS_BLOCK, ModItems.BRASS_INGOT, ModItems.BRASS_NUGGET, ModItems.BRASS_DUST, ModItems.BRASS_TINY_DUST),
    ELECTRUM("electrum", "Electrum", BlockStyle.DIAMOND, 0xF3DB6B, true,
            ModBlocks.ELECTRUM_BLOCK, ModItems.ELECTRUM_INGOT, ModItems.ELECTRUM_NUGGET, ModItems.ELECTRUM_DUST, ModItems.ELECTRUM_TINY_DUST),
    CUPRONICKEL("cupronickel", "Cupronickel", BlockStyle.IRON, 0xD2A98E, false,
            ModBlocks.CUPRONICKEL_BLOCK, ModItems.CUPRONICKEL_INGOT, ModItems.CUPRONICKEL_NUGGET, ModItems.CUPRONICKEL_DUST, ModItems.CUPRONICKEL_TINY_DUST),
    INVAR("invar", "Invar", BlockStyle.IRON, 0xB8BCB2, false,
            ModBlocks.INVAR_BLOCK, ModItems.INVAR_INGOT, ModItems.INVAR_NUGGET, ModItems.INVAR_DUST, ModItems.INVAR_TINY_DUST);

    public enum BlockStyle {
        COAL("coal"),
        COPPER("copper"),
        DIAMOND("diamond"),
        EMERALD("emerald"),
        GOLD("gold"),
        IRON("iron"),
        LAPIS("lapis"),
        NETHERITE("netherite"),
        REDSTONE("redstone");

        private final String templateName;

        BlockStyle(String templateName) {
            this.templateName = templateName;
        }

        public String templateName() {
            return templateName;
        }

        public String templateTextureId() {
            if (this == GOLD) {
                return "minecraft:textures/block/gold_block.png";
            }
            return "modern_industrialization:textures/materialsets/blocks/" + templateName + ".png";
        }
    }

    private final String id;
    private final String displayName;
    private final BlockStyle blockStyle;
    private final int rgb;
    private final boolean shiny;
    private final Supplier<Block> block;
    private final Supplier<Item> ingot;
    private final Supplier<Item> nugget;
    private final Supplier<Item> dust;
    private final @Nullable Supplier<Item> tinyDust;

    ModMetals(
            String id,
            String displayName,
            BlockStyle blockStyle,
            int rgb,
            boolean shiny,
            Supplier<Block> block,
            Supplier<Item> ingot,
            Supplier<Item> nugget,
            Supplier<Item> dust,
            @Nullable Supplier<Item> tinyDust
    ) {
        this.id = id;
        this.displayName = displayName;
        this.blockStyle = blockStyle;
        this.rgb = rgb;
        this.shiny = shiny;
        this.block = block;
        this.ingot = ingot;
        this.nugget = nugget;
        this.dust = dust;
        this.tinyDust = tinyDust;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public BlockStyle blockStyle() {
        return blockStyle;
    }

    public int rgb() {
        return rgb;
    }

    public boolean shiny() {
        return shiny;
    }

    public Block block() {
        return block.get();
    }

    public Item ingot() {
        return ingot.get();
    }

    public Item nugget() {
        return nugget.get();
    }

    public Item dust() {
        return dust.get();
    }

    public @Nullable Item tinyDust() {
        return tinyDust != null ? tinyDust.get() : null;
    }

    public boolean isVanillaBlock() {
        return this == COPPER || this == GOLD || this == IRON;
    }

    public boolean isVanillaIngot() {
        return this == COPPER || this == GOLD || this == IRON;
    }

    public boolean isVanillaNugget() {
        return this == GOLD || this == IRON;
    }
}
