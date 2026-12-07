package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.materials.part.MaterialItemPart;
import com.garube.extractiveindustries.materials.recipe.StandardRecipes;
import com.garube.extractiveindustries.materials.set.MaterialBlockSet;
import com.garube.extractiveindustries.materials.set.MaterialSet;

/**
 * Central registration class for data-driven materials built with {@link MaterialBuilder}
 * and {@link MaterialRegistry#addMaterial(MaterialBuilder)}.
 *
 * <p>Materials defined here can also generate salt forms directly via
 * {@link MaterialBuilder#salt(SaltAnion)}, {@link MaterialBuilder#salts(SaltAnion...)},
 * or {@link MaterialBuilder#allSalts()}.
 */
public final class EiMaterials {
    private EiMaterials() {
    }

    public static void init() {
        metal("Aluminum", "aluminum", MaterialBlockSet.NETHERITE, 0xDAE4EC, true, 3.0F, 6.0F, 1);
        metal("Arsenic", "arsenic", MaterialBlockSet.COAL, 0x6E7878, false, 3.0F, 6.0F, 1);
        metal("Chromium", "chromium", MaterialBlockSet.NETHERITE, 0xDCE4EB, true, 4.5F, 6.0F, 2);
        metal("Cobalt", "cobalt", MaterialBlockSet.EMERALD, 0x3E76DF, true, 4.0F, 6.0F, 2);

        MaterialRegistry.addMaterial(new MaterialBuilder("Copper", "copper")
                .color(0xE57A4E)
                .set(MaterialSet.COMMON)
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
                .addMaterialItemParts(
                        MaterialItemPart.external(EiParts.BLOCK, "#c:storage_blocks/iron", "minecraft:iron_block"),
                        MaterialItemPart.external(EiParts.INGOT, "#c:ingots/iron", "minecraft:iron_ingot"),
                        MaterialItemPart.external(EiParts.NUGGET, "#c:nuggets/iron", "minecraft:iron_nugget")
                )
                .addParts(EiParts.TINY_DUST, EiParts.DUST)
                .addRecipes(StandardRecipes::apply)
                .allSalts());

        metal("Lanthanum", "lanthanum", MaterialBlockSet.EMERALD, 0xD4B26A, true, 3.5F, 6.0F, 1);
        metal("Lead", "lead", MaterialBlockSet.COPPER, 0x6E718A, false, 3.5F, 6.0F, 1);
        metal("Neodynium", "neodynium", MaterialBlockSet.IRON, 0xA69BB8, true, 4.0F, 6.0F, 1);
        metal("Nickel", "nickel", MaterialBlockSet.COPPER, 0xCFC38A, false, 3.5F, 6.0F, 1);
        metal("Silver", "silver", MaterialBlockSet.DIAMOND, 0xEAECF0, true, 3.5F, 6.0F, 1);
        metal("Tin", "tin", MaterialBlockSet.COPPER, 0xC8D2DC, false, 3.0F, 6.0F, 1);
        metal("Titanium", "titanium", MaterialBlockSet.EMERALD, 0xB4A9C8, true, 5.0F, 6.0F, 2);
        metal("Tungsten", "tungsten", MaterialBlockSet.NETHERITE, 0x5E6472, false, 5.5F, 8.0F, 2);
        metal("Uranium", "uranium", MaterialBlockSet.COAL, 0x4E9E40, false, 4.5F, 6.0F, 2);
        metal("Zinc", "zinc", MaterialBlockSet.COPPER, 0xBAC4B4, false, 3.0F, 6.0F, 1);
    }

    private static void metal(
            String englishName,
            String id,
            MaterialBlockSet blockSet,
            int rgb,
            boolean shiny,
            float hardness,
            float resistance,
            int miningLevel
    ) {
        MaterialRegistry.addMaterial(new MaterialBuilder(englishName, id)
                .color(rgb)
                .set(shiny ? MaterialSet.SHINY : MaterialSet.COMMON)
                .addParts(EiParts.ITEM_PURE_METAL)
                .addParts(EiParts.BLOCK.of(blockSet, hardness, resistance, miningLevel))
                .addRecipes(StandardRecipes::apply)
                .allSalts());
    }
}
