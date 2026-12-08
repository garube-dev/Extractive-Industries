package com.garube.extractiveindustries.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Hand hammer used in crafting grids to pulverize ores and raw materials, losing 1 durability per craft.
 */
public class HammerItem extends Item {
    public HammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getDamageValue() + 1 < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int nextDamage = stack.getDamageValue() + 1;
        if (nextDamage >= stack.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        ItemStack remaining = stack.copy();
        remaining.setDamageValue(nextDamage);
        return remaining;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        // Prevent vanilla RepairItemRecipe from leaving crafting-remaining hammers in the grid.
        return false;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltipComponents,
            TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(
                Component.translatable("tooltip.extractiveindustries.hammer")
                        .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
    }
}
