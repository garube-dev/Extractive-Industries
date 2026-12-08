package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.materials.Material;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Appends always-visible dark grey italic chemical-name tooltips and Shift-revealed
 * chemical formula, molar mass, and formal charge tooltips.
 */
public final class ChemicalTooltips {
    public record ChemicalInfo(@Nullable String formula, @Nullable Double molarMass, @Nullable Integer formalCharge) {
        public boolean isEmpty() {
            return formula == null && molarMass == null && formalCharge == null;
        }
    }

    private static final DecimalFormat MOLAR_MASS_FORMAT =
            new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static volatile @Nullable Map<Item, String> itemTooltipKeys;
    private static volatile @Nullable Map<Item, ChemicalInfo> legacyChemicalInfo;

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
            String siliconDioxideKey = "tooltip.extractiveindustries.chemical.silicon_dioxide";
            built.put(Items.QUARTZ, siliconDioxideKey);
            built.put(Items.NETHER_QUARTZ_ORE, siliconDioxideKey);
            for (ModMineralOres ore : ModMineralOres.values()) {
                String key = ore.oreBlock().tooltipTranslationKey();
                if (key != null) {
                    if (ore.rawItem() != null) {
                        built.put(ore.rawItem(), key);
                    }
                    if (ore.gemItem() != null) {
                        built.put(ore.gemItem(), key);
                    }
                    if (ore.pulverizedItem() != null) {
                        built.put(ore.pulverizedItem(), key);
                    }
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
            built.put(ModItems.SALT_DUST.get(), ModMineralBlocks.HALITE.tooltipTranslationKey());
            built.put(ModItems.ALKALI_SALT_SAND_DUST.get(), ModMineralBlocks.ALKALI_SALT_SAND.tooltipTranslationKey());
            built.put(
                    ModItems.POTASSIUM_SALT_DUST.get(),
                    MaterialRegistry.materialTooltipKey("potassium_chloride")
            );

            for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
                String key = compound.tooltipTranslationKey();
                built.put(compound.dust(), key);
                built.put(compound.tinyDust(), key);
                built.put(compound.storageBlock().asItem(), key);
            }

            built.putAll(MaterialRegistry.getChemicalTooltipKeys());

            map = Map.copyOf(built);
            itemTooltipKeys = map;
        }
        return map;
    }

    private static Map<Item, ChemicalInfo> getLegacyChemicalInfo() {
        Map<Item, ChemicalInfo> map = legacyChemicalInfo;
        if (map == null) {
            Map<Item, ChemicalInfo> built = new HashMap<>();

            putMineralBlock(built, ModMineralBlocks.SALT_SAND, new ChemicalInfo("NaCl", 58.44, 0));
            putMineralBlock(built, ModMineralBlocks.LITHIUM_SALT_SAND, new ChemicalInfo("LiCl", 42.39, 0));
            putMineralBlock(built, ModMineralBlocks.LIMESTONE, new ChemicalInfo("CaCO₃", 100.09, 0));
            putMineralBlock(built, ModMineralBlocks.GYPSUM, new ChemicalInfo("CaSO₄", 136.14, 0));
            putMineralBlock(built, ModMineralBlocks.HALITE, new ChemicalInfo("NaCl", 58.44, 0));

            putMineralFamily(built, ModMineralOres.CHROMITE, new ChemicalInfo("FeCr₂O₄", 223.85, 0));
            putMineralFamily(built, ModMineralOres.RUBY, new ChemicalInfo("Al₂O₃", 101.96, 0));
            putMineralFamily(built, ModMineralOres.SAPPHIRE, new ChemicalInfo("Al₂O₃", 101.96, 0));
            putMineralFamily(built, ModMineralOres.BAUXITE, new ChemicalInfo("Al(OH)₃", 78.01, 0));
            putMineralFamily(built, ModMineralOres.BASTNASITE, new ChemicalInfo("LaCO₃F", 217.92, 0));
            putMineralFamily(built, ModMineralOres.MONAZITE, new ChemicalInfo("NdPO₄", 239.21, 0));
            putMineralFamily(built, ModMineralOres.WOLFRAMITE, new ChemicalInfo("FeWO₄", 303.69, 0));
            putMineralFamily(built, ModMineralOres.GALENA, new ChemicalInfo("PbS", 239.26, 0));
            putMineralFamily(built, ModMineralOres.SPHALERITE, new ChemicalInfo("ZnS", 97.44, 0));
            putMineralFamily(built, ModMineralOres.PITCHBLENDE, new ChemicalInfo("UO₂", 270.03, 0));
            putMineralFamily(built, ModMineralOres.CASSITERITE, new ChemicalInfo("SnO₂", 150.71, 0));
            putMineralFamily(built, ModMineralOres.CHALCOPYRITE, new ChemicalInfo("CuFeS₂", 183.52, 0));
            putMineralFamily(built, ModMineralOres.RUTILE, new ChemicalInfo("TiO₂", 79.87, 0));
            putMineralFamily(built, ModMineralOres.ILMENITE, new ChemicalInfo("FeTiO₃", 151.72, 0));
            putMineralFamily(built, ModMineralOres.ACANTHITE, new ChemicalInfo("Ag₂S", 247.80, 0));
            putMineralFamily(built, ModMineralOres.ERYTHRITE, new ChemicalInfo("Co₃(AsO₄)₂", 454.63, 0));
            putMineralFamily(built, ModMineralOres.PENTLANDITE, new ChemicalInfo("(Fe,Ni)₉S₈", null, 0));
            putMineralFamily(built, ModMineralOres.APATITE, new ChemicalInfo("Ca₃(PO₄)₂", 310.18, 0));
            putMineralFamily(built, ModMineralOres.SPODUMENE, new ChemicalInfo("LiAl(SiO₃)₂", 186.10, 0));
            putMineralFamily(built, ModMineralOres.CRYOLITE, new ChemicalInfo("Na₃AlF₆", 209.95, 0));
            putMineralFamily(built, ModMineralOres.FLUORITE, new ChemicalInfo("CaF₂", 78.08, 0));

            built.put(ModItems.SALT_DUST.get(), new ChemicalInfo("NaCl", 58.44, 0));
            built.put(ModItems.POTASSIUM_SALT_DUST.get(), new ChemicalInfo("KCl", 74.55, 0));

            ChemicalInfo silica = new ChemicalInfo("SiO₂", 60.08, 0);
            built.put(Items.QUARTZ, silica);
            built.put(Items.NETHER_QUARTZ_ORE, silica);

            ChemicalInfo chalcocite = new ChemicalInfo("Cu₂S", 159.16, 0);
            built.put(Items.COPPER_ORE, chalcocite);
            built.put(Items.DEEPSLATE_COPPER_ORE, chalcocite);
            built.put(Items.RAW_COPPER, chalcocite);
            built.put(Items.RAW_COPPER_BLOCK, chalcocite);
            built.put(ModItems.PULVERIZED_CHALCOCITE.get(), chalcocite);

            ChemicalInfo hematite = new ChemicalInfo("Fe₂O₃", 159.70, 0);
            built.put(Items.IRON_ORE, hematite);
            built.put(Items.DEEPSLATE_IRON_ORE, hematite);
            built.put(Items.RAW_IRON, hematite);
            built.put(Items.RAW_IRON_BLOCK, hematite);
            built.put(ModItems.PULVERIZED_HEMATITE.get(), hematite);

            ChemicalInfo goldOre = new ChemicalInfo("Au", 196.97, 0);
            built.put(Items.GOLD_ORE, goldOre);
            built.put(Items.DEEPSLATE_GOLD_ORE, goldOre);
            built.put(Items.NETHER_GOLD_ORE, goldOre);
            built.put(Items.RAW_GOLD, goldOre);
            built.put(Items.RAW_GOLD_BLOCK, goldOre);
            built.put(ModItems.PULVERIZED_GOLD.get(), goldOre);

            map = Map.copyOf(built);
            legacyChemicalInfo = map;
        }
        return map;
    }

    private static void putMineralBlock(Map<Item, ChemicalInfo> map, ModMineralBlocks block, ChemicalInfo info) {
        map.put(ModItems.mineralItem(block).get(), info);
    }

    private static void putMineralFamily(Map<Item, ChemicalInfo> map, ModMineralOres ore, ChemicalInfo info) {
        putMineralBlock(map, ore.oreBlock(), info);
        putMineralBlock(map, ore.deepslateOreBlock(), info);
        if (ore.rawItem() != null) {
            map.put(ore.rawItem(), info);
        }
        if (ore.gemItem() != null) {
            map.put(ore.gemItem(), info);
        }
        if (ore.pulverizedItem() != null) {
            map.put(ore.pulverizedItem(), info);
        }
    }

    public static @Nullable ChemicalInfo getChemicalInfo(Item item) {
        Material material = MaterialRegistry.getMaterialForItem(item);
        if (material != null) {
            ChemicalInfo info = new ChemicalInfo(
                    material.get(MaterialProperty.CHEMICAL_FORMULA),
                    material.get(MaterialProperty.MOLAR_MASS),
                    material.get(MaterialProperty.FORMAL_CHARGE)
            );
            if (!info.isEmpty()) {
                return info;
            }
        }
        return getLegacyChemicalInfo().get(item);
    }

    public static String formatMolarMass(double molarMass) {
        return MOLAR_MASS_FORMAT.format(molarMass);
    }

    public static String formatCharge(int charge) {
        return charge > 0 ? "+" + charge : Integer.toString(charge);
    }

    public static void appendChemicalTooltips(ItemStack stack, List<Component> tooltip) {
        appendChemicalTooltips(stack, tooltip, false);
    }

    public static void appendChemicalTooltips(ItemStack stack, List<Component> tooltip, boolean showDetails) {
        String key = getTooltipKeys().get(stack.getItem());
        if (key != null) {
            tooltip.add(
                    Component.translatable(key)
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
            );
        }
        if (!showDetails) {
            return;
        }
        ChemicalInfo info = getChemicalInfo(stack.getItem());
        if (info != null && !info.isEmpty()) {
            appendChemicalDetails(info, tooltip);
        }
    }

    public static void appendChemicalDetails(ChemicalInfo info, List<Component> tooltip) {
        if (info.formula() != null) {
            tooltip.add(
                    Component.translatable(
                                    "tooltip.extractiveindustries.chemical_formula",
                                    Component.literal(info.formula()).withStyle(ChatFormatting.AQUA)
                            )
                            .withStyle(ChatFormatting.GRAY)
            );
        }
        if (info.molarMass() != null) {
            tooltip.add(
                    Component.translatable(
                                    "tooltip.extractiveindustries.molar_mass",
                                    Component.literal(formatMolarMass(info.molarMass())).withStyle(ChatFormatting.AQUA)
                            )
                            .withStyle(ChatFormatting.GRAY)
            );
        }
        if (info.formalCharge() != null && info.formalCharge() != 0) {
            tooltip.add(
                    Component.translatable(
                                    "tooltip.extractiveindustries.formal_charge",
                                    Component.literal(formatCharge(info.formalCharge())).withStyle(ChatFormatting.AQUA)
                            )
                            .withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
