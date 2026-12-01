package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Appends dark grey italic chemical-name/formula tooltips for mineral, reagent, and quartz items.
 */
public final class ChemicalTooltips {
    private static volatile Map<Item, String> itemTooltipKeys;

    private ChemicalTooltips() {
    }

    private static Map<Item, String> getTooltipKeys() {
        Map<Item, String> map = itemTooltipKeys;
        if (map == null) {
            Map<Item, String> built = new HashMap<>();
            for (ModMineralBlocks def : ModMineralBlocks.values()) {
                String key = def.tooltipTranslationKey();
                if (key != null) {
                    built.put(ModItems.mineralItem(def).get(), key);
                }
            }
            String siliconDioxideKey = ModMineralBlocks.QUARTZ_ORE.tooltipTranslationKey();
            if (siliconDioxideKey != null) {
                built.put(Items.QUARTZ, siliconDioxideKey);
                built.put(Items.NETHER_QUARTZ_ORE, siliconDioxideKey);
            }
            built.put(ModItems.LIMESTONE_DUST.get(), ModMineralBlocks.LIMESTONE.tooltipTranslationKey());
            built.put(ModItems.QUICKLIME_DUST.get(), ModMineralBlocks.QUICKLIME.tooltipTranslationKey());
            built.put(ModItems.SLACKED_LIME_DUST.get(), ModMineralBlocks.SLACKED_LIME.tooltipTranslationKey());
            built.put(ModItems.POTASH_DUST.get(), ModMineralBlocks.POTASH.tooltipTranslationKey());
            built.put(ModItems.SODA_ASH_DUST.get(), ModMineralBlocks.SODA_ASH.tooltipTranslationKey());
            built.put(ModItems.SALT_DUST.get(), ModMineralBlocks.SALT.tooltipTranslationKey());
            built.put(ModItems.GYPSUM_DUST.get(), ModMineralBlocks.GYPSUM.tooltipTranslationKey());
            built.put(ModItems.LITHIUM_CARBONATE_DUST.get(), ModMineralBlocks.LITHIUM_CARBONATE.tooltipTranslationKey());
            built.put(ModItems.LITHIUM_HYDROXIDE_DUST.get(), ModMineralBlocks.LITHIUM_HYDROXIDE.tooltipTranslationKey());
            built.put(ModItems.POTASSIUM_HYDROXIDE_DUST.get(), ModMineralBlocks.POTASSIUM_HYDROXIDE.tooltipTranslationKey());
            built.put(ModItems.SODIUM_HYDROXIDE_DUST.get(), ModMineralBlocks.SODIUM_HYDROXIDE.tooltipTranslationKey());
            built.put(ModItems.KAOLIN_DUST.get(), ModMineralBlocks.KAOLINITE.tooltipTranslationKey());
            map = Map.copyOf(built);
            itemTooltipKeys = map;
        }
        return map;
    }

    public static void appendChemicalTooltips(ItemStack stack, List<Component> tooltip) {
        String key = getTooltipKeys().get(stack.getItem());
        if (key != null) {
            tooltip.add(
                    Component.translatable(key)
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
            );
        }
    }
}
