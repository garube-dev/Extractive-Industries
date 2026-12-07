package com.garube.extractiveindustries.registry;

import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Legacy metal definition table for remaining alloys not yet migrated to {@code EiMaterials}.
 */
public enum ModMetals {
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
        return false;
    }

    public boolean isVanillaIngot() {
        return false;
    }

    public boolean isVanillaNugget() {
        return false;
    }
}
