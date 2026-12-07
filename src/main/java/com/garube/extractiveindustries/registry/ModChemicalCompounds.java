package com.garube.extractiveindustries.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Central definition table for remaining non-salt chemical compounds, their variants,
 * chemical descriptions, and common resource tags ({@code c:dusts/*}, {@code c:storage_blocks/*}, etc.).
 * All salt compounds are registered through {@link com.garube.extractiveindustries.materials.EiSalts}.
 */
public enum ModChemicalCompounds {
    ;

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
