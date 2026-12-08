package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.recipe.StandardRecipes;
import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialSet;
import net.minecraft.sounds.SoundEvents;

/**
 * Central registration class for data-driven materials built with {@link MaterialBuilder}
 * and {@link MaterialRegistry#addMaterial(MaterialBuilder)}.
 *
 * <p>Materials defined here can also generate salt forms directly via
 * {@link MaterialBuilder#salt(SaltAnion)}, {@link MaterialBuilder#salts(SaltAnion...)},
 * or {@link MaterialBuilder#allSalts()}, and tool/armor equipment via
 * {@link MaterialBuilder#toolsAndArmor(java.util.function.Consumer)}.
 */
public final class EiMaterials {
    private EiMaterials() {
    }

    public static void init() {
        metal("Aluminum", "aluminum", MaterialBlockSet.NETHERITE, 0xDAE4EC, true, 3.0F, 6.0F, 1, "Al", 26.98, 3);
        metal("Arsenic", "arsenic", MaterialBlockSet.COAL, 0x6E7878, false, 3.0F, 6.0F, 1, "As", 74.92, 3);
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
        return new MaterialBuilder(englishName, id)
                .color(rgb)
                .set(shiny ? MaterialSet.SHINY : MaterialSet.COMMON)
                .chemicalFormula(formula)
                .molarMass(molarMass)
                .formalCharge(0)
                .saltCation(formula, molarMass, cationCharge)
                .addParts(EiParts.ITEM_PURE_METAL)
                .addParts(EiParts.BLOCK.of(blockSet, hardness, resistance, miningLevel))
                .addRecipes(StandardRecipes::apply)
                .allSalts();
    }
}
