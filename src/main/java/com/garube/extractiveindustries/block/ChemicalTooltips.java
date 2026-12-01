package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Appends dark grey italic chemical-name/formula tooltips for mineral and reagent blocks.
 */
public final class ChemicalTooltips {
    private static volatile Map<Block, String> blockTooltipKeys;

    private ChemicalTooltips() {
    }

    private static Map<Block, String> getTooltipKeys() {
        Map<Block, String> map = blockTooltipKeys;
        if (map == null) {
            map = Map.ofEntries(
                    Map.entry(ModBlocks.LIMESTONE.get(), "tooltip.extractiveindustries.chemical.limestone"),
                    Map.entry(ModBlocks.QUICKLIME.get(), "tooltip.extractiveindustries.chemical.quicklime"),
                    Map.entry(ModBlocks.SLACKED_LIME.get(), "tooltip.extractiveindustries.chemical.slacked_lime"),
                    Map.entry(ModBlocks.POTASH.get(), "tooltip.extractiveindustries.chemical.potash"),
                    Map.entry(ModBlocks.SODA_ASH.get(), "tooltip.extractiveindustries.chemical.soda_ash"),
                    Map.entry(ModBlocks.FLUORITE.get(), "tooltip.extractiveindustries.chemical.fluorite"),
                    Map.entry(ModBlocks.LITHIUM_CARBONATE.get(), "tooltip.extractiveindustries.chemical.lithium_carbonate"),
                    Map.entry(ModBlocks.POTASSIUM_HYDROXIDE.get(), "tooltip.extractiveindustries.chemical.potassium_hydroxide"),
                    Map.entry(ModBlocks.SODIUM_HYDROXIDE.get(), "tooltip.extractiveindustries.chemical.sodium_hydroxide"),
                    Map.entry(ModBlocks.LITHIUM_HYDROXIDE.get(), "tooltip.extractiveindustries.chemical.lithium_hydroxide")
            );
            blockTooltipKeys = map;
        }
        return map;
    }

    public static void appendChemicalTooltips(ItemStack stack, List<Component> tooltip) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            String key = getTooltipKeys().get(blockItem.getBlock());
            if (key != null) {
                tooltip.add(
                        Component.translatable(key)
                                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
                );
            }
        }
    }
}
