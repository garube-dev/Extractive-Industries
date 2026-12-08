package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.set.MaterialSet;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * Built tool and armor equipment set registered by {@link ToolAndArmorBuilder}.
 */
public final class ToolAndArmorSet {
    public enum EquipmentPiece {
        SWORD("sword", "Sword", false),
        PICKAXE("pickaxe", "Pickaxe", false),
        AXE("axe", "Axe", false),
        SHOVEL("shovel", "Shovel", false),
        HOE("hoe", "Hoe", false),
        HELMET("helmet", "Helmet", true),
        CHESTPLATE("chestplate", "Chestplate", true),
        LEGGINGS("leggings", "Leggings", true),
        BOOTS("boots", "Boots", true);

        private final String suffix;
        private final String englishSuffix;
        private final boolean armor;

        EquipmentPiece(String suffix, String englishSuffix, boolean armor) {
            this.suffix = suffix;
            this.englishSuffix = englishSuffix;
            this.armor = armor;
        }

        public String suffix() {
            return suffix;
        }

        public String englishSuffix() {
            return englishSuffix;
        }

        public boolean isArmor() {
            return armor;
        }

        public boolean isTool() {
            return !armor;
        }
    }

    private final String id;
    private final String englishName;
    private final int meanRgb;
    private final int @Nullable [] gradientColors;
    private final @Nullable String colorampName;
    private final MaterialSet materialSet;
    private final String templateBase;
    private final @Nullable TagKey<Item> craftingTag;
    private final @Nullable Supplier<? extends ItemLike> craftingItem;
    private final Supplier<Ingredient> craftingIngredient;
    private final @Nullable Tier tier;
    private final @Nullable DeferredHolder<ArmorMaterial, ArmorMaterial> armorMaterial;
    private final EnumMap<EquipmentPiece, DeferredItem<Item>> items;
    private final List<MaterialRegistry.RegisteredEquipmentEntry> entries;

    ToolAndArmorSet(
            String id,
            String englishName,
            int meanRgb,
            int @Nullable [] gradientColors,
            @Nullable String colorampName,
            MaterialSet materialSet,
            String templateBase,
            @Nullable TagKey<Item> craftingTag,
            @Nullable Supplier<? extends ItemLike> craftingItem,
            Supplier<Ingredient> craftingIngredient,
            @Nullable Tier tier,
            @Nullable DeferredHolder<ArmorMaterial, ArmorMaterial> armorMaterial,
            EnumMap<EquipmentPiece, DeferredItem<Item>> items,
            List<MaterialRegistry.RegisteredEquipmentEntry> entries
    ) {
        this.id = id;
        this.englishName = englishName;
        this.meanRgb = meanRgb;
        this.gradientColors = gradientColors == null ? null : gradientColors.clone();
        this.colorampName = colorampName;
        this.materialSet = materialSet;
        this.templateBase = templateBase;
        this.craftingTag = craftingTag;
        this.craftingItem = craftingItem;
        this.craftingIngredient = craftingIngredient;
        this.tier = tier;
        this.armorMaterial = armorMaterial;
        this.items = new EnumMap<>(items);
        this.entries = List.copyOf(entries);
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public int meanRgb() {
        return meanRgb;
    }

    public int @Nullable [] gradientColors() {
        return gradientColors == null ? null : gradientColors.clone();
    }

    public @Nullable String colorampName() {
        return colorampName;
    }

    public MaterialSet materialSet() {
        return materialSet;
    }

    public String templateBase() {
        return templateBase;
    }

    public @Nullable TagKey<Item> craftingTag() {
        return craftingTag;
    }

    public @Nullable ItemLike craftingUnlockItem() {
        return craftingItem != null ? craftingItem.get() : null;
    }

    public Ingredient craftingIngredient() {
        return craftingIngredient.get();
    }

    public @Nullable Tier tier() {
        return tier;
    }

    public @Nullable DeferredHolder<ArmorMaterial, ArmorMaterial> armorMaterial() {
        return armorMaterial;
    }

    public boolean hasTools() {
        return tier != null && items.keySet().stream().anyMatch(EquipmentPiece::isTool);
    }

    public boolean hasArmor() {
        return armorMaterial != null && items.keySet().stream().anyMatch(EquipmentPiece::isArmor);
    }

    public @Nullable DeferredItem<Item> getPieceHolder(EquipmentPiece piece) {
        return items.get(piece);
    }

    public Item getPiece(EquipmentPiece piece) {
        DeferredItem<Item> holder = items.get(piece);
        if (holder == null) {
            throw new IllegalArgumentException("Equipment piece " + piece + " is not enabled for set " + id);
        }
        return holder.get();
    }

    public Map<EquipmentPiece, DeferredItem<Item>> items() {
        return Map.copyOf(items);
    }

    public List<MaterialRegistry.RegisteredEquipmentEntry> entries() {
        return entries;
    }
}
