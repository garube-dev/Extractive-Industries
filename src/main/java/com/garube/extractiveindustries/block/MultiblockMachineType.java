package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;

/**
 * Defines the three 3x3x3 brick multiblock machine variants and their required casing blocks.
 */
public enum MultiblockMachineType {
    COKE_OVEN("coke_oven", false, ModBlocks.FIREBRICK),
    ALLOY_FOUNDRY("alloy_foundry", true, ModBlocks.FOUNDRY_BRICKS),
    BLAST_FURNACE("blast_furnace", true, ModBlocks.BLAST_FURNACE_BRICKS);

    private final String id;
    private final boolean dualInput;
    private final Supplier<? extends Block> casingBlock;

    MultiblockMachineType(String id, boolean dualInput, Supplier<? extends Block> casingBlock) {
        this.id = id;
        this.dualInput = dualInput;
        this.casingBlock = casingBlock;
    }

    public String id() {
        return id;
    }

    public boolean dualInput() {
        return dualInput;
    }

    public Block casingBlock() {
        return casingBlock.get();
    }
}
