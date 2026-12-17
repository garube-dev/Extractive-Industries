package com.garube.extractiveindustries.block;

import com.garube.extractiveindustries.chemistry.ChemicalSaltItem;
import com.garube.extractiveindustries.chemistry.PotentialSalt;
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
            built.put(ModItems.SALT_DUST.get(), MaterialRegistry.materialTooltipKey("sodium_chloride"));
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
            putMineralBlock(built, ModMineralBlocks.HALITE, new ChemicalInfo("NaCl / NaBr", 58.44, 0));

            putOreFamily(built, ModMineralOres.CHROMITE, "FeCr₂O₄");
            putMineralFamily(built, ModMineralOres.RUBY, new ChemicalInfo("Al₂O₃", 101.96, 0));
            putMineralFamily(built, ModMineralOres.SAPPHIRE, new ChemicalInfo("Al₂O₃", 101.96, 0));
            putOreFamily(built, ModMineralOres.BAUXITE, "Al(OH)₃ / Ga(OH)₃");
            putOreFamily(built, ModMineralOres.BASTNASITE, "(La,Ce,Pr,Gd)CO₃F");
            putOreFamily(built, ModMineralOres.MONAZITE, "(Ce,La,Nd,Pr,Sm,Gd,Dy,Er,Yb,Eu,Tb,Ho,Tm,Lu,Pm,Sc,Th)PO₄");
            putOreFamily(built, ModMineralOres.WOLFRAMITE, "FeWO₄");
            putOreFamily(built, ModMineralOres.GALENA, "PbS");
            putOreFamily(built, ModMineralOres.SPHALERITE, "ZnS");
            putOreFamily(built, ModMineralOres.PITCHBLENDE, "UO₂ / RaO / PoO₂");
            putOreFamily(built, ModMineralOres.CASSITERITE, "SnO₂");
            putOreFamily(built, ModMineralOres.CHALCOPYRITE, "CuFeS₂");
            putOreFamily(built, ModMineralOres.RUTILE, "TiO₂");
            putOreFamily(built, ModMineralOres.ILMENITE, "FeTiO₃");
            putOreFamily(built, ModMineralOres.ACANTHITE, "Ag₂S");
            putOreFamily(built, ModMineralOres.ERYTHRITE, "Co₃(AsO₄)₂");
            putOreFamily(built, ModMineralOres.PENTLANDITE, "(Fe,Ni)₉S₈");
            putOreFamily(built, ModMineralOres.APATITE, "Ca₃(PO₄)₂");
            putOreFamily(built, ModMineralOres.SPODUMENE, "LiAl(SiO₃)₂");
            putOreFamily(built, ModMineralOres.CRYOLITE, "Na₃AlF₆");
            putMineralFamily(built, ModMineralOres.FLUORITE, new ChemicalInfo("CaF₂", 78.08, 0));

            putOreFamily(built, ModMineralOres.PLATINUM, "Pt");
            putOreFamily(built, ModMineralOres.ARGENTITE, "Ag₂S");
            putOreFamily(built, ModMineralOres.STIBNITE, "Sb₂S₃");
            putOreFamily(built, ModMineralOres.ARSENOPYRITE, "FeAsS");
            putOreFamily(built, ModMineralOres.BISMUTHINITE, "Bi₂S₃");
            putOreFamily(built, ModMineralOres.GREENOCKITE, "CdS");
            putOreFamily(built, ModMineralOres.COBALTITE, "CoAsS");
            putOreFamily(built, ModMineralOres.GERMANITE, "Cu₁₃Fe₂Ge₂S₁₆");
            putOreFamily(built, ModMineralOres.INDITE, "FeIn₂S₄");
            putOreFamily(built, ModMineralOres.OSMIRIDIUM, "OsIr");
            putOreFamily(built, ModMineralOres.CINNABAR, "HgS");
            putOreFamily(built, ModMineralOres.MOLYBDENITE, "MoS₂");
            putOreFamily(built, ModMineralOres.BRAGGITE, "(Pt,Pd,Ni)S");
            putOreFamily(built, ModMineralOres.SPERRYLITE, "PtAs₂");
            putOreFamily(built, ModMineralOres.RHENIITE, "ReS₂");
            putOreFamily(built, ModMineralOres.BOWIEITE, "(Rh,Ir,Pt)₂S₃");
            putOreFamily(built, ModMineralOres.LAURITE, "RuS₂");
            putOreFamily(built, ModMineralOres.CLAUSTHALITE, "PbSe");
            putOreFamily(built, ModMineralOres.CALAVERITE, "AuTe₂");
            putOreFamily(built, ModMineralOres.LORANDITE, "TlAsS₂");
            putOreFamily(built, ModMineralOres.LOPARITE, "(Ce,Na,Ca)(Ti,Nb)O₃");
            putOreFamily(built, ModMineralOres.ZIRCON, "(Zr,Hf)SiO₄");
            putOreFamily(built, ModMineralOres.PYROLUSITE, "MnO₂");
            putOreFamily(built, ModMineralOres.COLUMBITE, "(Fe,Mn)Nb₂O₆");
            putOreFamily(built, ModMineralOres.TANTALITE, "(Fe,Mn)Ta₂O₆");
            putOreFamily(built, ModMineralOres.URANINITE, "UO₂");
            putOreFamily(built, ModMineralOres.VANADINITE, "Pb₅(VO₄)₃Cl");
            putOreFamily(built, ModMineralOres.WITHERITE, "BaCO₃");
            putOreFamily(built, ModMineralOres.SIDERITE, "FeCO₃");
            putOreFamily(built, ModMineralOres.MAGNESITE, "MgCO₃");
            putOreFamily(built, ModMineralOres.SAMARSKITE, "(Y,Ce,U,Fe,Sm)₃(Nb,Ta,Ti)₅O₁₆");
            putOreFamily(built, ModMineralOres.XENOTIME, "YPO₄");
            putOreFamily(built, ModMineralOres.BERYL, "Be₃Al₂(SiO₃)₆");
            putOreFamily(built, ModMineralOres.BERTRANDITE, "Be₄Si₂O₇(OH)₂");
            putOreFamily(built, ModMineralOres.POLLUCITE, "(Cs,Rb,Na)₂Al₂Si₄O₁₂·2H₂O");
            putOreFamily(built, ModMineralOres.PETALITE, "LiAlSi₄O₁₀");
            putOreFamily(built, ModMineralOres.LEPIDOLITE, "K(Li,Al,Rb)₃(Al,Si)₄O₁₀(F,OH)₂");
            putOreFamily(built, ModMineralOres.BADDELEYITE, "ZrO₂");
            putOreFamily(built, ModMineralOres.COLEMANITE, "Ca₂B₆O₁₁·5H₂O");
            putOreFamily(built, ModMineralOres.ULEXITE, "NaCaB₅O₆(OH)₆·5H₂O");
            putOreFamily(built, ModMineralOres.BARITE, "BaSO₄");
            putOreFamily(built, ModMineralOres.ANHYDRITE, "CaSO₄");
            putOreFamily(built, ModMineralOres.CELESTITE, "SrSO₄");
            putOreFamily(built, ModMineralOres.CARNALLITE, "KMg(Cl,Br)₃·6H₂O");
            putOreFamily(built, ModMineralOres.SYLVITE, "KCl");
            putOreFamily(built, ModMineralOres.LAUTARITE, "Ca(IO₃)₂");
            putOreFamily(built, ModMineralOres.DIETZEITE, "Ca₂(IO₃)₂(CrO₄)·H₂O");
            putOreFamily(built, ModMineralOres.ZABUYITE, "Li₂CO₃");
            putOreFamily(built, ModMineralOres.TRONA, "Na₃(CO₃)(HCO₃)·2H₂O");
            putOreFamily(built, ModMineralOres.GADOLINITE, "Y₂FeBe₂Si₂O₁₀");

            built.put(ModItems.SALT_DUST.get(), new ChemicalInfo("NaCl", 58.44, 0));
            built.put(ModItems.POTASSIUM_SALT_DUST.get(), new ChemicalInfo("KCl", 74.55, 0));

            ChemicalInfo silica = new ChemicalInfo("SiO₂", 60.08, 0);
            ChemicalInfo silicaOre = new ChemicalInfo("SiO₂", null, 0);
            built.put(Items.QUARTZ, silica);
            built.put(Items.NETHER_QUARTZ_ORE, silicaOre);

            ChemicalInfo chalcociteOre = new ChemicalInfo("Cu₂S", null, 0);
            built.put(Items.COPPER_ORE, chalcociteOre);
            built.put(Items.DEEPSLATE_COPPER_ORE, chalcociteOre);
            built.put(Items.RAW_COPPER, chalcociteOre);
            built.put(Items.RAW_COPPER_BLOCK, chalcociteOre);
            built.put(ModItems.PULVERIZED_CHALCOCITE.get(), chalcociteOre);

            ChemicalInfo hematiteOre = new ChemicalInfo("Fe₂O₃", null, 0);
            built.put(Items.IRON_ORE, hematiteOre);
            built.put(Items.DEEPSLATE_IRON_ORE, hematiteOre);
            built.put(Items.RAW_IRON, hematiteOre);
            built.put(Items.RAW_IRON_BLOCK, hematiteOre);
            built.put(ModItems.PULVERIZED_HEMATITE.get(), hematiteOre);

            ChemicalInfo goldOre = new ChemicalInfo("Au", null, 0);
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

    private static void putOreFamily(Map<Item, ChemicalInfo> map, ModMineralOres ore, String formula) {
        putMineralFamily(map, ore, new ChemicalInfo(formula, null, 0));
    }

    private static void putMineralFamily(Map<Item, ChemicalInfo> map, ModMineralOres ore, ChemicalInfo info) {
        // Ores and processed ore forms omit molar mass; pure gem drops keep it.
        ChemicalInfo oreInfo = info.molarMass() == null ? info : new ChemicalInfo(info.formula(), null, info.formalCharge());
        putMineralBlock(map, ore.oreBlock(), oreInfo);
        putMineralBlock(map, ore.deepslateOreBlock(), oreInfo);
        if (ore.rawItem() != null) {
            map.put(ore.rawItem(), oreInfo);
        }
        if (ore.gemItem() != null) {
            map.put(ore.gemItem(), info);
        }
        if (ore.pulverizedItem() != null) {
            map.put(ore.pulverizedItem(), oreInfo);
        }
    }

    public static @Nullable ChemicalInfo getChemicalInfo(ItemStack stack) {
        if (stack.getItem() instanceof ChemicalSaltItem) {
            PotentialSalt salt = ChemicalSaltItem.getSaltData(stack).resolve();
            if (salt != null) {
                return new ChemicalInfo(salt.formula(), salt.molarMass(), 0);
            }
        }
        return getChemicalInfo(stack.getItem());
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
        if (stack.getItem() instanceof ChemicalSaltItem) {
            PotentialSalt salt = ChemicalSaltItem.getSaltData(stack).resolve();
            if (salt != null) {
                tooltip.add(
                        Component.literal(salt.chemicalName())
                                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)
                );
                if (showDetails) {
                    appendChemicalDetails(new ChemicalInfo(salt.formula(), salt.molarMass(), 0), tooltip);
                }
                return;
            }
        }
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
