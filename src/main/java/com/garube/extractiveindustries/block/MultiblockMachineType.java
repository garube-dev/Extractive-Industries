package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Defines the brick/terracotta multiblock machine variants, their required casing blocks, and shell height.
 */
public enum MultiblockMachineType {
    COKE_OVEN("coke_oven", false, false, 3, ModBlocks.FIREBRICK),
    ALLOY_FOUNDRY("alloy_foundry", true, false, 3, ModBlocks.FOUNDRY_BRICKS),
    BLAST_FURNACE("blast_furnace", true, false, 3, ModBlocks.BLAST_FURNACE_BRICKS),
    KILN("kiln", true, true, 4, () -> Blocks.TERRACOTTA),
    CHARCOAL_FURNACE("charcoal_furnace", true, true, 3, ModBlocks.FIREBRICK);

    private final String id;
    private final boolean dualInput;
    private final boolean dualOutput;
    private final int height;
    private final Supplier<? extends Block> casingBlock;

    MultiblockMachineType(
            String id,
            boolean dualInput,
            boolean dualOutput,
            int height,
            Supplier<? extends Block> casingBlock
    ) {
        this.id = id;
        this.dualInput = dualInput;
        this.dualOutput = dualOutput;
        this.height = height;
        this.casingBlock = casingBlock;
    }

    public String id() {
        return id;
    }

    public boolean dualInput() {
        return dualInput;
    }

    public boolean dualOutput() {
        return dualOutput;
    }

    public int height() {
        return height;
    }

    public int minHeight() {
        return -1;
    }

    public int maxHeight() {
        return height - 2;
    }

    public String dimensionsLabel() {
        return "3x3x" + height;
    }

    public Block casingBlock() {
        return casingBlock.get();
    }
}
