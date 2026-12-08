package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.registry.ModMetals;
import net.minecraft.sounds.SoundEvents;

/**
 * Central registration class for standalone tool and armor sets built with {@link ToolAndArmorBuilder}
 * and {@link MaterialRegistry#addToolAndArmor(ToolAndArmorBuilder)}.
 *
 * <p>Data-driven metals defined in {@link EiMaterials} can also define equipment inline via
 * {@link MaterialBuilder#toolsAndArmor(java.util.function.Consumer)}.
 */
public final class EiToolsAndArmor {
    private EiToolsAndArmor() {
    }

    public static void init() {
        MaterialRegistry.addToolAndArmor(ToolAndArmorBuilder.create("Bronze", "bronze")
                .color(ModMetals.BRONZE.rgb())
                .common()
                .repairTag("c:ingots/bronze")
                .tools(t -> t
                        .durability(200)
                        .miningSpeed(5.5F)
                        .attackDamageBonus(1.5F)
                        .miningLevel(2)
                        .enchantability(16))
                .armor(a -> a
                        .durabilityMultiplier(12)
                        .defense(2, 5, 4, 2)
                        .enchantability(14)
                        .toughness(0.0F)
                        .knockbackResistance(0.0F)
                        .equipSound(SoundEvents.ARMOR_EQUIP_IRON)));

        MaterialRegistry.addToolAndArmor(ToolAndArmorBuilder.create("Steel", "steel")
                .color(0x7A828C)
                .common()
                .repairTag("c:ingots/steel")
                .tools(t -> t
                        .durability(512)
                        .miningSpeed(7.0F)
                        .attackDamageBonus(2.5F)
                        .miningLevel(2)
                        .enchantability(14))
                .armor(a -> a
                        .durabilityMultiplier(22)
                        .defense(2, 7, 5, 2)
                        .enchantability(12)
                        .toughness(1.0F)
                        .knockbackResistance(0.0F)
                        .equipSound(SoundEvents.ARMOR_EQUIP_IRON)));
    }
}
