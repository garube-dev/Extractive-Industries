package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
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
            built.put(ModItems.POTASH_DUST.get(), ModMineralBlocks.POTASH.tooltipTranslationKey());
            built.put(ModItems.SODA_ASH_DUST.get(), ModMineralBlocks.SODA_ASH.tooltipTranslationKey());
            built.put(ModItems.SALT_DUST.get(), ModMineralBlocks.HALITE.tooltipTranslationKey());
            built.put(ModItems.GYPSUM_DUST.get(), ModMineralBlocks.GYPSUM.tooltipTranslationKey());
            built.put(ModItems.KAOLIN_DUST.get(), ModMineralBlocks.KAOLINITE.tooltipTranslationKey());
            for (ModMineralOres ore : ModMineralOres.values()) {
                String key = ore.oreBlock().tooltipTranslationKey();
                if (key != null) {
                    if (ore.rawItem() != null) {
                        built.put(ore.rawItem(), key);
                    }
                    if (ore.gemItem() != null) {
                        built.put(ore.gemItem(), key);
                    }
                    built.put(ore.pulverizedItem(), key);
                }
            }
            String chalcociteKey = "tooltip.extractiveindustries.chemical.chalcocite";
            built.put(Items.COPPER_ORE, chalcociteKey);
            built.put(Items.DEEPSLATE_COPPER_ORE, chalcociteKey);
            built.put(Items.RAW_COPPER, chalcociteKey);
            built.put(ModItems.PULVERIZED_CHALCOCITE.get(), chalcociteKey);

            String hematiteKey = "tooltip.extractiveindustries.chemical.hematite";
            built.put(Items.IRON_ORE, hematiteKey);
            built.put(Items.DEEPSLATE_IRON_ORE, hematiteKey);
            built.put(Items.RAW_IRON, hematiteKey);
            built.put(ModItems.PULVERIZED_HEMATITE.get(), hematiteKey);

            String goldKey = "tooltip.extractiveindustries.chemical.gold";
            built.put(Items.GOLD_ORE, goldKey);
            built.put(Items.DEEPSLATE_GOLD_ORE, goldKey);
            built.put(Items.RAW_GOLD, goldKey);
            built.put(ModItems.PULVERIZED_GOLD.get(), goldKey);

            for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
                String key = compound.tooltipTranslationKey();
                built.put(compound.dust(), key);
                built.put(compound.tinyDust(), key);
                if (compound.storageBlock() != null) {
                    built.put(compound.storageBlock().asItem(), key);
                }
                if (compound.oreBlock() != null) {
                    built.put(compound.oreBlock().asItem(), key);
                }
                if (compound.gem() != null) {
                    built.put(compound.gem(), key);
                }
                if (compound.rawItem() != null) {
                    built.put(compound.rawItem(), key);
                }
            }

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
