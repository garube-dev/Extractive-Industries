package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.property.MaterialHardness;
import com.garube.extractiveindustries.materials.recipe.StandardRecipes;
import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialSet;
import java.util.Locale;
import net.minecraft.sounds.SoundEvents;

/**
 * Central registration class for data-driven materials built with {@link MaterialBuilder}
 * and {@link MaterialRegistry#addMaterial(MaterialBuilder)}.
 */
public final class EiMaterials {
    private EiMaterials() {
    }

    public static void init() {
        // Core metals with curated registered salt forms
        metal("Aluminum", "aluminum", MaterialBlockSet.NETHERITE, 0xDAE4EC, true, 3.0F, 6.0F, 1, "Al", 26.98, 3);
        metal("Arsenic", "arsenic", MaterialBlockSet.COAL, 0x6E7878, false, 3.0F, 6.0F, 1, "As", 74.92, 3);
        MaterialRegistry.addMaterial(metalBuilder(
                "Calcium", "calcium", MaterialBlockSet.IRON, 0xE8E8E8, false, 2.5F, 5.0F, 1, "Ca", 40.08, 2)
                .salts(s -> s
                        .gradient(0x161616, 0x8E8E8E, 0xF6F6F6, 0xFFFFFF)
                        .allAnions()
                        .saltName(SaltAnion.CARBONATE, "Limestone", "calcium_carbonate")
                        .saltName(SaltAnion.HYDROXIDE, "Slaked Lime", "calcium_hydroxide")
                        .fluoride(SaltBuilder.SaltAnionOptions::shiny)));
        metal("Chromium", "chromium", MaterialBlockSet.NETHERITE, 0xDCE4EB, true, 4.5F, 6.0F, 2, "Cr", 52.00, 3);
        metal("Cobalt", "cobalt", MaterialBlockSet.EMERALD, 0x3E76DF, true, 4.0F, 6.0F, 2, "Co", 58.93, 2);

        MaterialRegistry.addMaterial(new MaterialBuilder("Copper", "copper")
                .color(0xE57A4E)
                .set(MaterialSet.COMMON)
                .chemicalFormula("Cu")
                .molarMass(63.55)
                .formalCharge(0)
                .saltCation("Cu", 63.55, 2)
                .addMaterialItemParts(
                        MaterialItemPart.external(EiParts.BLOCK, "#c:storage_blocks/copper", "minecraft:copper_block"),
                        MaterialItemPart.external(EiParts.INGOT, "#c:ingots/copper", "minecraft:copper_ingot")
                )
                .addParts(EiParts.NUGGET, EiParts.TINY_DUST, EiParts.DUST)
                .addRecipes(StandardRecipes::apply)
                .allSalts());

        MaterialRegistry.addMaterial(new MaterialBuilder("Gold", "gold")
                .color(0xF2CA38)
                .set(MaterialSet.SHINY)
                .chemicalFormula("Au")
                .molarMass(196.97)
                .formalCharge(0)
                .saltCation("Au", 196.97, 3)
                .addMaterialItemParts(
                        MaterialItemPart.external(EiParts.BLOCK, "#c:storage_blocks/gold", "minecraft:gold_block"),
                        MaterialItemPart.external(EiParts.INGOT, "#c:ingots/gold", "minecraft:gold_ingot"),
                        MaterialItemPart.external(EiParts.NUGGET, "#c:nuggets/gold", "minecraft:gold_nugget")
                )
                .addParts(EiParts.TINY_DUST, EiParts.DUST)
                .addRecipes(StandardRecipes::apply)
                .allSalts());

        MaterialRegistry.addMaterial(new MaterialBuilder("Iron", "iron")
                .color(0xD8D8DC)
                .set(MaterialSet.COMMON)
                .chemicalFormula("Fe")
                .molarMass(55.85)
                .formalCharge(0)
                .saltCation("Fe", 55.85, 3)
                .addMaterialItemParts(
                        MaterialItemPart.external(EiParts.BLOCK, "#c:storage_blocks/iron", "minecraft:iron_block"),
                        MaterialItemPart.external(EiParts.INGOT, "#c:ingots/iron", "minecraft:iron_ingot"),
                        MaterialItemPart.external(EiParts.NUGGET, "#c:nuggets/iron", "minecraft:iron_nugget")
                )
                .addParts(EiParts.TINY_DUST, EiParts.DUST)
                .addRecipes(StandardRecipes::apply)
                .allSalts());

        metal("Lanthanum", "lanthanum", MaterialBlockSet.EMERALD, 0xD4B26A, true, 3.5F, 6.0F, 1, "La", 138.91, 3);
        metal("Lead", "lead", MaterialBlockSet.COPPER, 0x6E718A, false, 3.5F, 6.0F, 1, "Pb", 207.2, 2);
        MaterialRegistry.addMaterial(metalBuilder(
                "Magnesium", "magnesium", MaterialBlockSet.IRON, 0xD0D4D8, true, 2.5F, 5.0F, 1, "Mg", 24.31, 2)
                .salts(s -> s
                        .gradient(0x121314, 0x73767A, 0xDCE0E4, 0xFFFFFF)
                        .allAnions()
                        .chloride(SaltBuilder.SaltAnionOptions::shiny)
                        .fluoride(SaltBuilder.SaltAnionOptions::shiny)
                        .sulfate(SaltBuilder.SaltAnionOptions::shiny)));
        metal("Neodynium", "neodynium", MaterialBlockSet.IRON, 0xA69BB8, true, 4.0F, 6.0F, 1, "Nd", 144.24, 3);
        metal("Nickel", "nickel", MaterialBlockSet.COPPER, 0xCFC38A, false, 3.5F, 6.0F, 1, "Ni", 58.69, 2);
        metal("Silver", "silver", MaterialBlockSet.DIAMOND, 0xEAECF0, true, 3.5F, 6.0F, 1, "Ag", 107.87, 1);
        metal("Tin", "tin", MaterialBlockSet.COPPER, 0xC8D2DC, false, 3.0F, 6.0F, 1, "Sn", 118.71, 2);
        MaterialRegistry.addMaterial(metalBuilder("Titanium", "titanium", MaterialBlockSet.EMERALD, 0xB4A9C8, true, 5.0F, 6.0F, 2, "Ti", 47.87, 4)
                .toolsAndArmor(eq -> eq
                        .tools(t -> t
                                .durability(1650)
                                .miningSpeed(8.5F)
                                .attackDamageBonus(3.5F)
                                .miningLevel(3)
                                .enchantability(14))
                        .armor(a -> a
                                .durabilityMultiplier(34)
                                .defense(3, 8, 6, 3)
                                .enchantability(14)
                                .toughness(2.5F)
                                .knockbackResistance(0.05F)
                                .equipSound(SoundEvents.ARMOR_EQUIP_DIAMOND))));
        MaterialRegistry.addMaterial(metalBuilder("Tungsten", "tungsten", MaterialBlockSet.NETHERITE, 0x5E6472, false, 5.5F, 8.0F, 2, "W", 183.84, 6)
                .toolsAndArmor(eq -> eq
                        .tools(t -> t
                                .durability(2200)
                                .miningSpeed(9.0F)
                                .attackDamageBonus(4.0F)
                                .miningLevel(4)
                                .enchantability(12))
                        .armor(a -> a
                                .durabilityMultiplier(40)
                                .defense(3, 8, 6, 3)
                                .enchantability(12)
                                .toughness(3.5F)
                                .knockbackResistance(0.15F)
                                .equipSound(SoundEvents.ARMOR_EQUIP_NETHERITE))));
        metal("Uranium", "uranium", MaterialBlockSet.COAL, 0x4E9E40, false, 4.5F, 6.0F, 2, "U", 238.03, 4);
        metal("Zinc", "zinc", MaterialBlockSet.COPPER, 0xBAC4B4, false, 3.0F, 6.0F, 1, "Zn", 65.38, 2);

        // Remaining metals, metalloids, and selenium (block, ingot, nugget, dust, tiny_dust)
        solidMetal("Beryllium", "beryllium", MaterialBlockSet.EMERALD, 0xA8C89E, true, 4.0F, 6.0F, 2, "Be", 9.01);
        solidMetal("Boron", "boron", MaterialBlockSet.COAL, 0x5A4E52, false, 5.0F, 6.0F, 2, "B", 10.81);
        solidMetal("Silicon", "silicon", MaterialBlockSet.COAL, 0x626A76, true, 4.0F, 6.0F, 2, "Si", 28.09);
        solidMetal("Scandium", "scandium", MaterialBlockSet.IRON, 0xD2D6DC, true, 3.5F, 6.0F, 1, "Sc", 44.96);
        solidMetal("Vanadium", "vanadium", MaterialBlockSet.IRON, 0x8F94A4, false, 4.5F, 6.0F, 2, "V", 50.94);
        solidMetal("Manganese", "manganese", MaterialBlockSet.IRON, 0xB8A4AE, false, 4.0F, 6.0F, 2, "Mn", 54.94);
        solidMetal("Gallium", "gallium", MaterialBlockSet.COPPER, 0xB6C4D4, true, 2.0F, 4.0F, 1, "Ga", 69.72);
        solidMetal("Germanium", "germanium", MaterialBlockSet.IRON, 0x8C969E, true, 3.5F, 6.0F, 1, "Ge", 72.63);
        solidMetal("Selenium", "selenium", MaterialBlockSet.COAL, 0x9C686E, false, 2.5F, 4.0F, 1, "Se", 78.97);
        solidMetal("Strontium", "strontium", MaterialBlockSet.IRON, 0xD6CE98, false, 2.5F, 4.0F, 1, "Sr", 87.62);
        solidMetal("Yttrium", "yttrium", MaterialBlockSet.IRON, 0xC6D2CC, true, 3.5F, 6.0F, 1, "Y", 88.91);
        solidMetal("Zirconium", "zirconium", MaterialBlockSet.NETHERITE, 0xB2B8C2, true, 4.5F, 6.0F, 2, "Zr", 91.22);
        solidMetal("Niobium", "niobium", MaterialBlockSet.IRON, 0x969EB0, true, 4.5F, 6.0F, 2, "Nb", 92.91);
        solidMetal("Molybdenum", "molybdenum", MaterialBlockSet.NETHERITE, 0x848CA0, true, 5.0F, 6.0F, 2, "Mo", 95.95);
        solidMetal("Technetium", "technetium", MaterialBlockSet.IRON, 0x7A9CA0, true, 4.0F, 6.0F, 2, "Tc", 98.0);
        solidMetal("Ruthenium", "ruthenium", MaterialBlockSet.NETHERITE, 0x88949A, true, 5.0F, 6.0F, 2, "Ru", 101.07);
        solidMetal("Rhodium", "rhodium", MaterialBlockSet.DIAMOND, 0xD4D8DF, true, 5.0F, 6.0F, 2, "Rh", 102.91);
        solidMetal("Palladium", "palladium", MaterialBlockSet.DIAMOND, 0xC6CBD2, true, 4.0F, 6.0F, 2, "Pd", 106.42);
        solidMetal("Cadmium", "cadmium", MaterialBlockSet.COPPER, 0xAEBAC8, false, 2.5F, 5.0F, 1, "Cd", 112.41);
        solidMetal("Indium", "indium", MaterialBlockSet.COPPER, 0x9FA8BA, true, 2.0F, 4.0F, 1, "In", 114.82);
        solidMetal("Antimony", "antimony", MaterialBlockSet.IRON, 0xA8A6BA, true, 3.0F, 5.0F, 1, "Sb", 121.76);
        solidMetal("Tellurium", "tellurium", MaterialBlockSet.IRON, 0xB8AE9A, true, 3.0F, 5.0F, 1, "Te", 127.6);
        solidMetal("Barium", "barium", MaterialBlockSet.IRON, 0xC2CCA8, false, 2.5F, 4.0F, 1, "Ba", 137.33);
        solidMetal("Cerium", "cerium", MaterialBlockSet.IRON, 0xC8C2AA, true, 3.5F, 6.0F, 1, "Ce", 140.12);
        solidMetal("Praseodymium", "praseodymium", MaterialBlockSet.IRON, 0xB4CCA6, true, 3.5F, 6.0F, 1, "Pr", 140.91);
        solidMetal("Promethium", "promethium", MaterialBlockSet.EMERALD, 0x8CE2B2, true, 3.5F, 6.0F, 1, "Pm", 145.0);
        solidMetal("Samarium", "samarium", MaterialBlockSet.IRON, 0xBAC4B8, true, 3.5F, 6.0F, 1, "Sm", 150.36);
        solidMetal("Europium", "europium", MaterialBlockSet.IRON, 0x9AE0BA, true, 3.0F, 5.0F, 1, "Eu", 151.96);
        solidMetal("Gadolinium", "gadolinium", MaterialBlockSet.IRON, 0xB4D4CC, true, 3.5F, 6.0F, 1, "Gd", 157.25);
        solidMetal("Terbium", "terbium", MaterialBlockSet.IRON, 0xA8CEC2, true, 3.5F, 6.0F, 1, "Tb", 158.93);
        solidMetal("Dysprosium", "dysprosium", MaterialBlockSet.IRON, 0x9BC6BE, true, 3.5F, 6.0F, 1, "Dy", 162.5);
        solidMetal("Holmium", "holmium", MaterialBlockSet.IRON, 0x8EC0BA, true, 3.5F, 6.0F, 1, "Ho", 164.93);
        solidMetal("Erbium", "erbium", MaterialBlockSet.IRON, 0xC4B4C2, true, 3.5F, 6.0F, 1, "Er", 167.26);
        solidMetal("Thulium", "thulium", MaterialBlockSet.IRON, 0x9CC2B4, true, 3.5F, 6.0F, 1, "Tm", 168.93);
        solidMetal("Ytterbium", "ytterbium", MaterialBlockSet.IRON, 0xA6C0AE, true, 3.0F, 5.0F, 1, "Yb", 173.05);
        solidMetal("Lutetium", "lutetium", MaterialBlockSet.IRON, 0x98BAAC, true, 4.0F, 6.0F, 2, "Lu", 174.97);
        solidMetal("Hafnium", "hafnium", MaterialBlockSet.NETHERITE, 0x8A9AA8, true, 5.0F, 6.0F, 2, "Hf", 178.49);
        solidMetal("Tantalum", "tantalum", MaterialBlockSet.NETHERITE, 0x7A8498, true, 5.5F, 7.0F, 2, "Ta", 180.95);
        solidMetal("Rhenium", "rhenium", MaterialBlockSet.NETHERITE, 0x7E8C9E, true, 5.5F, 7.0F, 2, "Re", 186.21);
        solidMetal("Osmium", "osmium", MaterialBlockSet.NETHERITE, 0x6A7FA2, true, 5.5F, 8.0F, 3, "Os", 190.23);
        solidMetal("Iridium", "iridium", MaterialBlockSet.DIAMOND, 0xB8C6D6, true, 5.5F, 8.0F, 3, "Ir", 192.22);
        solidMetal("Platinum", "platinum", MaterialBlockSet.DIAMOND, 0xD8E2EC, true, 4.5F, 6.0F, 2, "Pt", 195.08);
        solidMetal("Thallium", "thallium", MaterialBlockSet.COPPER, 0x888496, false, 2.5F, 4.0F, 1, "Tl", 204.38);
        solidMetal("Bismuth", "bismuth", MaterialBlockSet.EMERALD, 0xC8A4CC, true, 2.5F, 5.0F, 1, "Bi", 208.98);
        solidMetal("Polonium", "polonium", MaterialBlockSet.COAL, 0x9C7A54, false, 3.0F, 5.0F, 1, "Po", 209.0);
        solidMetal("Radium", "radium", MaterialBlockSet.EMERALD, 0x7CE080, true, 2.5F, 5.0F, 1, "Ra", 226.03);
        solidMetal("Actinium", "actinium", MaterialBlockSet.IRON, 0x8AB4F4, true, 3.5F, 6.0F, 2, "Ac", 227.03);
        solidMetal("Thorium", "thorium", MaterialBlockSet.NETHERITE, 0x6C7A88, false, 4.5F, 6.0F, 2, "Th", 232.04);
        solidMetal("Protactinium", "protactinium", MaterialBlockSet.IRON, 0x7898B8, true, 4.0F, 6.0F, 2, "Pa", 231.04);
        solidMetal("Neptunium", "neptunium", MaterialBlockSet.IRON, 0x628EC8, true, 4.0F, 6.0F, 2, "Np", 237.05);
        solidMetal("Plutonium", "plutonium", MaterialBlockSet.COAL, 0x527CE0, false, 4.5F, 6.0F, 2, "Pu", 244.06);
        solidMetal("Americium", "americium", MaterialBlockSet.IRON, 0x8C7AE0, true, 4.0F, 6.0F, 2, "Am", 243.0);
        solidMetal("Curium", "curium", MaterialBlockSet.IRON, 0x967CE6, true, 4.0F, 6.0F, 2, "Cm", 247.0);
        solidMetal("Berkelium", "berkelium", MaterialBlockSet.IRON, 0xA070DC, true, 4.0F, 6.0F, 2, "Bk", 247.0);
        solidMetal("Californium", "californium", MaterialBlockSet.IRON, 0xAC62D4, true, 4.0F, 6.0F, 2, "Cf", 251.0);
        solidMetal("Einsteinium", "einsteinium", MaterialBlockSet.IRON, 0xB854CC, true, 4.0F, 6.0F, 2, "Es", 252.0);
        solidMetal("Fermium", "fermium", MaterialBlockSet.IRON, 0xBC4AC0, true, 4.0F, 6.0F, 2, "Fm", 257.0);
        solidMetal("Mendelevium", "mendelevium", MaterialBlockSet.IRON, 0xBE42B2, true, 4.0F, 6.0F, 2, "Md", 258.0);
        solidMetal("Nobelium", "nobelium", MaterialBlockSet.IRON, 0xC2389A, true, 4.0F, 6.0F, 2, "No", 259.0);
        solidMetal("Lawrencium", "lawrencium", MaterialBlockSet.IRON, 0xCA3082, true, 4.0F, 6.0F, 2, "Lr", 266.0);

        // Carbon, sulfur, phosphorus, iodine (and solid halogen astatine): blocks, dusts, and tiny dusts
        solidNonMetal("Carbon", "carbon", MaterialBlockSet.COAL, 0x383A40, false, 2.5F, 5.0F, 0, "C", 12.01);
        solidNonMetal("Phosphorus", "phosphorus", MaterialBlockSet.REDSTONE, 0xD86848, false, 1.5F, 3.0F, 0, "P", 30.97);
        solidNonMetal("Sulfur", "sulfur", MaterialBlockSet.REDSTONE, 0xE6D84E, false, 1.5F, 3.0F, 0, "S", 32.06);
        solidNonMetal("Iodine", "iodine", MaterialBlockSet.COAL, 0x6C2A78, true, 2.0F, 4.0F, 0, "I", 126.90);
        solidNonMetal("Astatine", "astatine", MaterialBlockSet.COAL, 0x5C484A, false, 2.0F, 4.0F, 0, "At", 210.0);

        // Superheavies (104-118): exist purely as their atomic symbol
        superheavy("Rutherfordium", "Rf", 267.0, 0xCC2255);
        superheavy("Dubnium", "Db", 268.0, 0xD2284B);
        superheavy("Seaborgium", "Sg", 269.0, 0xDA2E42);
        superheavy("Bohrium", "Bh", 270.0, 0xE03438);
        superheavy("Hassium", "Hs", 277.0, 0xE43E30);
        superheavy("Meitnerium", "Mt", 278.0, 0xE84828);
        superheavy("Darmstadtium", "Ds", 281.0, 0xEC5422);
        superheavy("Roentgenium", "Rg", 282.0, 0xF0601C);
        superheavy("Copernicium", "Cn", 285.0, 0xF26C18);
        superheavy("Nihonium", "Nh", 286.0, 0xD8648C);
        superheavy("Flerovium", "Fl", 289.0, 0xBE5CA6);
        superheavy("Moscovium", "Mc", 289.0, 0xA454C0);
        superheavy("Livermorium", "Lv", 293.0, 0x8C4CD6);
        superheavy("Tennessine", "Ts", 294.0, 0x7258E0);
        superheavy("Oganesson", "Og", 294.0, 0x5872EA);
    }

    private static void metal(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel,
            String formula,
            double molarMass,
            int cationCharge
    ) {
        MaterialRegistry.addMaterial(metalBuilder(
                englishName, id, blockSet, rgb, shiny, hardness, resistance, miningLevel, formula, molarMass, cationCharge
        ));
    }

    private static MaterialBuilder metalBuilder(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel,
            String formula,
            double molarMass,
            int cationCharge
    ) {
        return solidMetalBuilder(englishName, id, blockSet, rgb, shiny, hardness, resistance, miningLevel, formula, molarMass)
                .saltCation(formula, molarMass, cationCharge)
                .allSalts();
    }

    private static void solidMetal(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel,
            String formula,
            double molarMass
    ) {
        MaterialRegistry.addMaterial(solidMetalBuilder(
                englishName, id, blockSet, rgb, shiny, hardness, resistance, miningLevel, formula, molarMass
        ));
    }

    private static MaterialBuilder solidMetalBuilder(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel,
            String formula,
            double molarMass
    ) {
        return new MaterialBuilder(englishName, id)
                .color(rgb)
                .set(shiny ? MaterialSet.SHINY : MaterialSet.COMMON)
                .chemicalFormula(formula)
                .molarMass(molarMass)
                .formalCharge(0)
                .addParts(EiParts.ITEM_PURE_METAL)
                .addParts(EiParts.BLOCK.of(blockSet, hardness, resistance, miningLevel))
                .addRecipes(StandardRecipes::apply);
    }

    private static void solidNonMetal(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel,
            String formula,
            double molarMass
    ) {
        MaterialRegistry.addMaterial(new MaterialBuilder(englishName, id)
                .color(rgb)
                .set(shiny ? MaterialSet.SHINY : MaterialSet.COMMON)
                .hardness(MaterialHardness.SOFT)
                .chemicalFormula(formula)
                .molarMass(molarMass)
                .formalCharge(0)
                .addParts(EiParts.ITEM_PURE_SOLID)
                .addParts(EiParts.BLOCK.of(blockSet, hardness, resistance, miningLevel))
                .addRecipes(StandardRecipes::apply));
    }

    private static void superheavy(String fullName, String symbol, double molarMass, int rgb) {
        MaterialRegistry.addMaterial(new MaterialBuilder(fullName, fullName.toLowerCase(Locale.ROOT))
                .color(rgb)
                .set(MaterialSet.SHINY)
                .chemicalName("Superheavy Element")
                .chemicalFormula(symbol)
                .molarMass(molarMass)
                .formalCharge(0)
                .addParts(EiParts.ATOMIC_SYMBOL));
    }
}
