package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.ToolAndArmorSet.EquipmentPiece;
import com.garube.extractiveindustries.materials.set.MaterialSet;
import com.garube.extractiveindustries.registry.ModArmorMaterials;
import com.garube.extractiveindustries.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

/**
 * Fluent builder for data-driven tool and armor sets, modeled after {@link SaltBuilder}
 * and {@link MaterialBuilder}. Generates registry items, {@link ArmorMaterial}, {@link Tier},
 * tags, recipes, models, language entries, and textures at datagen/startup time.
 */
public final class ToolAndArmorBuilder {
    private final String englishName;
    private final String id;

    private @Nullable Integer meanRgb;
    private int @Nullable [] gradientColors;
    private @Nullable String colorampName;
    private MaterialSet materialSet = MaterialSet.COMMON;
    private String templateBase = "iron";

    private @Nullable TagKey<Item> repairTag;
    private @Nullable Supplier<? extends ItemLike> repairItem;
    private @Nullable Supplier<Ingredient> customRepairIngredient;

    private boolean toolsEnabled;
    private boolean armorEnabled;
    private final ToolOptions toolOptions = new ToolOptions();
    private final ArmorOptions armorOptions = new ArmorOptions();

    private ToolAndArmorBuilder(String englishName, String id, boolean toolsEnabled, boolean armorEnabled) {
        if (englishName.isBlank()) {
            throw new IllegalArgumentException("Equipment set English name must not be blank");
        }
        if (id.isBlank()) {
            throw new IllegalArgumentException("Equipment set id must not be blank");
        }
        this.englishName = englishName;
        this.id = id;
        this.toolsEnabled = toolsEnabled;
        this.armorEnabled = armorEnabled;
    }

    public static ToolAndArmorBuilder create(String englishName) {
        return new ToolAndArmorBuilder(englishName, toId(englishName), true, true);
    }

    public static ToolAndArmorBuilder create(String englishName, String id) {
        return new ToolAndArmorBuilder(englishName, id, true, true);
    }

    static ToolAndArmorBuilder forMaterial(String englishName, String id) {
        return new ToolAndArmorBuilder(englishName, id, false, false);
    }

    public String getId() {
        return id;
    }

    public String getEnglishName() {
        return englishName;
    }

    public ToolAndArmorBuilder color(int meanRgb) {
        this.meanRgb = meanRgb & 0xFFFFFF;
        return this;
    }

    public ToolAndArmorBuilder gradient(int... colors) {
        if (colors.length == 0) {
            throw new IllegalArgumentException("Gradient colors must not be empty for equipment set " + id);
        }
        int[] masked = new int[colors.length];
        for (int i = 0; i < colors.length; i++) {
            masked[i] = colors[i] & 0xFFFFFF;
        }
        this.gradientColors = masked;
        if (this.meanRgb == null) {
            this.meanRgb = masked[masked.length / 2];
        }
        return this;
    }

    public ToolAndArmorBuilder coloramp(String colorampName) {
        this.colorampName = colorampName;
        return this;
    }

    public ToolAndArmorBuilder shiny() {
        this.materialSet = MaterialSet.SHINY;
        return this;
    }

    public ToolAndArmorBuilder common() {
        this.materialSet = MaterialSet.COMMON;
        return this;
    }

    public ToolAndArmorBuilder materialSet(MaterialSet set) {
        this.materialSet = set;
        return this;
    }

    public ToolAndArmorBuilder templateBase(String templateBase) {
        this.templateBase = templateBase;
        return this;
    }

    public ToolAndArmorBuilder repairTag(String tagLocation) {
        String normalized = tagLocation.startsWith("#") ? tagLocation.substring(1) : tagLocation;
        return repairTag(ItemTags.create(ResourceLocation.parse(normalized)));
    }

    public ToolAndArmorBuilder repairTag(TagKey<Item> tag) {
        this.repairTag = tag;
        this.repairItem = null;
        return this;
    }

    public ToolAndArmorBuilder repairItem(Supplier<? extends ItemLike> item) {
        this.repairItem = item;
        this.repairTag = null;
        return this;
    }

    public ToolAndArmorBuilder repairIngredient(Supplier<Ingredient> ingredient) {
        this.customRepairIngredient = ingredient;
        return this;
    }

    public ToolAndArmorBuilder withTools() {
        this.toolsEnabled = true;
        return this;
    }

    public ToolAndArmorBuilder withoutTools() {
        this.toolsEnabled = false;
        return this;
    }

    public ToolAndArmorBuilder tools(Consumer<ToolOptions> configurer) {
        this.toolsEnabled = true;
        configurer.accept(this.toolOptions);
        return this;
    }

    public ToolAndArmorBuilder withArmor() {
        this.armorEnabled = true;
        return this;
    }

    public ToolAndArmorBuilder withoutArmor() {
        this.armorEnabled = false;
        return this;
    }

    public ToolAndArmorBuilder armor(Consumer<ArmorOptions> configurer) {
        this.armorEnabled = true;
        configurer.accept(this.armorOptions);
        return this;
    }

    public ToolAndArmorBuilder toolDurability(int durability) {
        return tools(t -> t.durability(durability));
    }

    public ToolAndArmorBuilder miningSpeed(float speed) {
        return tools(t -> t.miningSpeed(speed));
    }

    public ToolAndArmorBuilder attackDamageBonus(float bonus) {
        return tools(t -> t.attackDamageBonus(bonus));
    }

    public ToolAndArmorBuilder miningLevel(int level) {
        return tools(t -> t.miningLevel(level));
    }

    public ToolAndArmorBuilder armorDurabilityMultiplier(int multiplier) {
        return armor(a -> a.durabilityMultiplier(multiplier));
    }

    public ToolAndArmorBuilder armorDefense(int helmet, int chestplate, int leggings, int boots) {
        return armor(a -> a.defense(helmet, chestplate, leggings, boots));
    }

    public ToolAndArmorBuilder armorToughness(float toughness) {
        return armor(a -> a.toughness(toughness));
    }

    public ToolAndArmorBuilder armorKnockbackResistance(float knockbackResistance) {
        return armor(a -> a.knockbackResistance(knockbackResistance));
    }

    boolean isEnabled() {
        return toolsEnabled || armorEnabled;
    }

    void inheritMaterialDefaults(
            @Nullable Integer defaultMeanRgb,
            int @Nullable [] defaultGradientColors,
            @Nullable String defaultColorampName,
            @Nullable MaterialSet defaultMaterialSet,
            @Nullable TagKey<Item> defaultRepairTag
    ) {
        if (this.gradientColors == null && this.meanRgb == null) {
            if (defaultGradientColors != null && defaultGradientColors.length > 0) {
                this.gradientColors = defaultGradientColors.clone();
            }
            if (defaultMeanRgb != null && defaultMeanRgb != 0) {
                this.meanRgb = defaultMeanRgb & 0xFFFFFF;
            }
        }
        if (this.colorampName == null && defaultColorampName != null) {
            this.colorampName = defaultColorampName;
        }
        if (defaultMaterialSet != null && this.materialSet == MaterialSet.COMMON) {
            this.materialSet = defaultMaterialSet;
        }
        if (this.repairTag == null && this.repairItem == null && defaultRepairTag != null) {
            this.repairTag = defaultRepairTag;
        }
    }

    public ToolAndArmorSet build() {
        if (!isEnabled()) {
            throw new IllegalStateException("ToolAndArmorBuilder '" + id + "' must enable tools and/or armor");
        }
        int resolvedMeanRgb = meanRgb != null
                ? meanRgb
                : (gradientColors != null && gradientColors.length > 0 ? gradientColors[gradientColors.length / 2] : 0xFFFFFF);

        TagKey<Item> effectiveRepairTag = repairTag;
        if (effectiveRepairTag == null && repairItem == null) {
            effectiveRepairTag = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/" + id));
        }

        Supplier<Ingredient> ingredientSupplier;
        if (customRepairIngredient != null) {
            ingredientSupplier = customRepairIngredient;
        } else if (repairItem != null) {
            Supplier<? extends ItemLike> itemSup = repairItem;
            ingredientSupplier = () -> Ingredient.of(itemSup.get());
        } else {
            TagKey<Item> tag = effectiveRepairTag;
            ingredientSupplier = () -> Ingredient.of(tag);
        }

        Tier tier = null;
        if (toolsEnabled) {
            tier = new SimpleTier(
                    toolOptions.incorrectBlocksForDrops,
                    toolOptions.durability,
                    toolOptions.miningSpeed,
                    toolOptions.attackDamageBonus,
                    toolOptions.enchantability,
                    ingredientSupplier
            );
        }

        DeferredHolder<ArmorMaterial, ArmorMaterial> armorMaterialHolder = null;
        if (armorEnabled) {
            EnumMap<ArmorItem.Type, Integer> defenseMap = Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, armorOptions.bootsDefense);
                map.put(ArmorItem.Type.LEGGINGS, armorOptions.leggingsDefense);
                map.put(ArmorItem.Type.CHESTPLATE, armorOptions.chestplateDefense);
                map.put(ArmorItem.Type.HELMET, armorOptions.helmetDefense);
                map.put(ArmorItem.Type.BODY, armorOptions.bodyDefense >= 0 ? armorOptions.bodyDefense : armorOptions.chestplateDefense);
            });
            int armorEnchantability = armorOptions.enchantability;
            Holder<SoundEvent> equipSound = armorOptions.equipSound;
            float toughness = armorOptions.toughness;
            float knockbackResistance = armorOptions.knockbackResistance;
            List<ArmorMaterial.Layer> layers = List.of(new ArmorMaterial.Layer(ExtractiveIndustries.id(id)));
            armorMaterialHolder = ModArmorMaterials.ARMOR_MATERIALS.register(
                    id,
                    () -> new ArmorMaterial(
                            defenseMap,
                            armorEnchantability,
                            equipSound,
                            ingredientSupplier,
                            layers,
                            toughness,
                            knockbackResistance
                    )
            );
        }

        EnumMap<EquipmentPiece, DeferredItem<Item>> registeredItems = new EnumMap<>(EquipmentPiece.class);
        List<MaterialRegistry.RegisteredEquipmentEntry> entries = new ArrayList<>();

        if (toolsEnabled && tier != null) {
            final Tier finalTier = tier;
            if (toolOptions.swordEnabled) {
                int dmg = toolOptions.swordDamageBonus;
                float spd = toolOptions.swordAttackSpeed;
                registerPiece(
                        EquipmentPiece.SWORD,
                        () -> new SwordItem(finalTier, new Item.Properties().attributes(SwordItem.createAttributes(finalTier, dmg, spd))),
                        List.of(ItemTags.SWORDS, Tags.Items.TOOLS, Tags.Items.MELEE_WEAPON_TOOLS),
                        registeredItems,
                        entries
                );
            }
            if (toolOptions.pickaxeEnabled) {
                float dmg = toolOptions.pickaxeDamageBonus;
                float spd = toolOptions.pickaxeAttackSpeed;
                registerPiece(
                        EquipmentPiece.PICKAXE,
                        () -> new PickaxeItem(finalTier, new Item.Properties().attributes(PickaxeItem.createAttributes(finalTier, dmg, spd))),
                        List.of(ItemTags.PICKAXES, Tags.Items.TOOLS, Tags.Items.MINING_TOOL_TOOLS),
                        registeredItems,
                        entries
                );
            }
            if (toolOptions.axeEnabled) {
                float dmg = toolOptions.resolvedAxeDamageBonus();
                float spd = toolOptions.resolvedAxeAttackSpeed();
                registerPiece(
                        EquipmentPiece.AXE,
                        () -> new AxeItem(finalTier, new Item.Properties().attributes(AxeItem.createAttributes(finalTier, dmg, spd))),
                        List.of(ItemTags.AXES, Tags.Items.TOOLS, Tags.Items.MINING_TOOL_TOOLS, Tags.Items.MELEE_WEAPON_TOOLS),
                        registeredItems,
                        entries
                );
            }
            if (toolOptions.shovelEnabled) {
                float dmg = toolOptions.shovelDamageBonus;
                float spd = toolOptions.shovelAttackSpeed;
                registerPiece(
                        EquipmentPiece.SHOVEL,
                        () -> new ShovelItem(finalTier, new Item.Properties().attributes(ShovelItem.createAttributes(finalTier, dmg, spd))),
                        List.of(ItemTags.SHOVELS, Tags.Items.TOOLS, Tags.Items.MINING_TOOL_TOOLS),
                        registeredItems,
                        entries
                );
            }
            if (toolOptions.hoeEnabled) {
                float dmg = toolOptions.resolvedHoeDamageBonus();
                float spd = toolOptions.resolvedHoeAttackSpeed();
                registerPiece(
                        EquipmentPiece.HOE,
                        () -> new HoeItem(finalTier, new Item.Properties().attributes(HoeItem.createAttributes(finalTier, dmg, spd))),
                        List.of(ItemTags.HOES, Tags.Items.TOOLS, Tags.Items.MINING_TOOL_TOOLS),
                        registeredItems,
                        entries
                );
            }
        }

        if (armorEnabled && armorMaterialHolder != null) {
            final DeferredHolder<ArmorMaterial, ArmorMaterial> finalArmorMaterial = armorMaterialHolder;
            final int durabilityMultiplier = armorOptions.durabilityMultiplier;
            if (armorOptions.helmetEnabled) {
                registerPiece(
                        EquipmentPiece.HELMET,
                        () -> new ArmorItem(
                                finalArmorMaterial,
                                ArmorItem.Type.HELMET,
                                new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(durabilityMultiplier))
                        ),
                        List.of(ItemTags.HEAD_ARMOR, ItemTags.TRIMMABLE_ARMOR, Tags.Items.ARMORS),
                        registeredItems,
                        entries
                );
            }
            if (armorOptions.chestplateEnabled) {
                registerPiece(
                        EquipmentPiece.CHESTPLATE,
                        () -> new ArmorItem(
                                finalArmorMaterial,
                                ArmorItem.Type.CHESTPLATE,
                                new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(durabilityMultiplier))
                        ),
                        List.of(ItemTags.CHEST_ARMOR, ItemTags.TRIMMABLE_ARMOR, Tags.Items.ARMORS),
                        registeredItems,
                        entries
                );
            }
            if (armorOptions.leggingsEnabled) {
                registerPiece(
                        EquipmentPiece.LEGGINGS,
                        () -> new ArmorItem(
                                finalArmorMaterial,
                                ArmorItem.Type.LEGGINGS,
                                new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(durabilityMultiplier))
                        ),
                        List.of(ItemTags.LEG_ARMOR, ItemTags.TRIMMABLE_ARMOR, Tags.Items.ARMORS),
                        registeredItems,
                        entries
                );
            }
            if (armorOptions.bootsEnabled) {
                registerPiece(
                        EquipmentPiece.BOOTS,
                        () -> new ArmorItem(
                                finalArmorMaterial,
                                ArmorItem.Type.BOOTS,
                                new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(durabilityMultiplier))
                        ),
                        List.of(ItemTags.FOOT_ARMOR, ItemTags.TRIMMABLE_ARMOR, Tags.Items.ARMORS),
                        registeredItems,
                        entries
                );
            }
        }

        return new ToolAndArmorSet(
                id,
                englishName,
                resolvedMeanRgb,
                gradientColors,
                colorampName,
                materialSet,
                templateBase,
                effectiveRepairTag,
                repairItem,
                ingredientSupplier,
                tier,
                armorMaterialHolder,
                registeredItems,
                entries
        );
    }

    private void registerPiece(
            EquipmentPiece piece,
            Supplier<Item> factory,
            List<TagKey<Item>> tags,
            EnumMap<EquipmentPiece, DeferredItem<Item>> registeredItems,
            List<MaterialRegistry.RegisteredEquipmentEntry> entries
    ) {
        String path = id + "_" + piece.suffix();
        String itemEnglishName = englishName + " " + piece.englishSuffix();
        DeferredItem<Item> itemHolder = ModItems.ITEMS.register(path, factory);
        registeredItems.put(piece, itemHolder);
        entries.add(new MaterialRegistry.RegisteredEquipmentEntry(
                itemHolder,
                path,
                itemEnglishName,
                id,
                piece,
                List.copyOf(tags)
        ));
    }

    public static TagKey<Block> incorrectBlocksForMiningLevel(int miningLevel) {
        if (miningLevel <= 0) {
            return BlockTags.INCORRECT_FOR_WOODEN_TOOL;
        }
        if (miningLevel == 1) {
            return BlockTags.INCORRECT_FOR_STONE_TOOL;
        }
        if (miningLevel == 2) {
            return BlockTags.INCORRECT_FOR_IRON_TOOL;
        }
        if (miningLevel == 3) {
            return BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
        }
        return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
    }

    private static String toId(String englishName) {
        String id = englishName.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Could not derive registry id from equipment set name: " + englishName);
        }
        return id;
    }

    public static final class ToolOptions {
        private int durability = 250;
        private float miningSpeed = 6.0F;
        private float attackDamageBonus = 2.0F;
        private TagKey<Block> incorrectBlocksForDrops = BlockTags.INCORRECT_FOR_IRON_TOOL;
        private int enchantability = 14;

        private boolean swordEnabled = true;
        private boolean pickaxeEnabled = true;
        private boolean axeEnabled = true;
        private boolean shovelEnabled = true;
        private boolean hoeEnabled = true;

        private int swordDamageBonus = 3;
        private float swordAttackSpeed = -2.4F;
        private float pickaxeDamageBonus = 1.0F;
        private float pickaxeAttackSpeed = -2.8F;
        private @Nullable Float axeDamageBonus;
        private @Nullable Float axeAttackSpeed;
        private float shovelDamageBonus = 1.5F;
        private float shovelAttackSpeed = -3.0F;
        private @Nullable Float hoeDamageBonus;
        private @Nullable Float hoeAttackSpeed;

        public ToolOptions durability(int durability) {
            this.durability = durability;
            return this;
        }

        public ToolOptions speed(float speed) {
            this.miningSpeed = speed;
            return this;
        }

        public ToolOptions miningSpeed(float speed) {
            this.miningSpeed = speed;
            return this;
        }

        public ToolOptions damage(float bonus) {
            this.attackDamageBonus = bonus;
            return this;
        }

        public ToolOptions attackDamageBonus(float bonus) {
            this.attackDamageBonus = bonus;
            return this;
        }

        public ToolOptions miningLevel(int miningLevel) {
            this.incorrectBlocksForDrops = incorrectBlocksForMiningLevel(miningLevel);
            return this;
        }

        public ToolOptions incorrectBlocksForDrops(TagKey<Block> tag) {
            this.incorrectBlocksForDrops = tag;
            return this;
        }

        public ToolOptions enchantability(int enchantability) {
            this.enchantability = enchantability;
            return this;
        }

        public ToolOptions enchantValue(int enchantability) {
            return enchantability(enchantability);
        }

        public ToolOptions sword(boolean enabled) {
            this.swordEnabled = enabled;
            return this;
        }

        public ToolOptions pickaxe(boolean enabled) {
            this.pickaxeEnabled = enabled;
            return this;
        }

        public ToolOptions axe(boolean enabled) {
            this.axeEnabled = enabled;
            return this;
        }

        public ToolOptions shovel(boolean enabled) {
            this.shovelEnabled = enabled;
            return this;
        }

        public ToolOptions hoe(boolean enabled) {
            this.hoeEnabled = enabled;
            return this;
        }

        public ToolOptions swordAttributes(int damageBonus, float attackSpeed) {
            this.swordDamageBonus = damageBonus;
            this.swordAttackSpeed = attackSpeed;
            return this;
        }

        public ToolOptions pickaxeAttributes(float damageBonus, float attackSpeed) {
            this.pickaxeDamageBonus = damageBonus;
            this.pickaxeAttackSpeed = attackSpeed;
            return this;
        }

        public ToolOptions axeAttributes(float damageBonus, float attackSpeed) {
            this.axeDamageBonus = damageBonus;
            this.axeAttackSpeed = attackSpeed;
            return this;
        }

        public ToolOptions shovelAttributes(float damageBonus, float attackSpeed) {
            this.shovelDamageBonus = damageBonus;
            this.shovelAttackSpeed = attackSpeed;
            return this;
        }

        public ToolOptions hoeAttributes(float damageBonus, float attackSpeed) {
            this.hoeDamageBonus = damageBonus;
            this.hoeAttackSpeed = attackSpeed;
            return this;
        }

        private float resolvedAxeDamageBonus() {
            if (axeDamageBonus != null) {
                return axeDamageBonus;
            }
            return attackDamageBonus <= 2.5F ? 6.0F : 5.0F;
        }

        private float resolvedAxeAttackSpeed() {
            if (axeAttackSpeed != null) {
                return axeAttackSpeed;
            }
            return attackDamageBonus <= 2.5F ? -3.1F : -3.0F;
        }

        private float resolvedHoeDamageBonus() {
            if (hoeDamageBonus != null) {
                return hoeDamageBonus;
            }
            return -attackDamageBonus;
        }

        private float resolvedHoeAttackSpeed() {
            if (hoeAttackSpeed != null) {
                return hoeAttackSpeed;
            }
            return attackDamageBonus <= 2.5F ? -1.0F : 0.0F;
        }
    }

    public static final class ArmorOptions {
        private int durabilityMultiplier = 15;
        private int helmetDefense = 2;
        private int chestplateDefense = 6;
        private int leggingsDefense = 5;
        private int bootsDefense = 2;
        private int bodyDefense = -1;
        private int enchantability = 9;
        private float toughness = 0.0F;
        private float knockbackResistance = 0.0F;
        private Holder<SoundEvent> equipSound = SoundEvents.ARMOR_EQUIP_IRON;

        private boolean helmetEnabled = true;
        private boolean chestplateEnabled = true;
        private boolean leggingsEnabled = true;
        private boolean bootsEnabled = true;

        public ArmorOptions durabilityMultiplier(int durabilityMultiplier) {
            this.durabilityMultiplier = durabilityMultiplier;
            return this;
        }

        public ArmorOptions defense(int helmet, int chestplate, int leggings, int boots) {
            this.helmetDefense = helmet;
            this.chestplateDefense = chestplate;
            this.leggingsDefense = leggings;
            this.bootsDefense = boots;
            return this;
        }

        public ArmorOptions bodyDefense(int bodyDefense) {
            this.bodyDefense = bodyDefense;
            return this;
        }

        public ArmorOptions enchantability(int enchantability) {
            this.enchantability = enchantability;
            return this;
        }

        public ArmorOptions toughness(float toughness) {
            this.toughness = toughness;
            return this;
        }

        public ArmorOptions knockbackResistance(float knockbackResistance) {
            this.knockbackResistance = knockbackResistance;
            return this;
        }

        public ArmorOptions equipSound(Holder<SoundEvent> equipSound) {
            this.equipSound = equipSound;
            return this;
        }

        public ArmorOptions helmet(boolean enabled) {
            this.helmetEnabled = enabled;
            return this;
        }

        public ArmorOptions chestplate(boolean enabled) {
            this.chestplateEnabled = enabled;
            return this;
        }

        public ArmorOptions leggings(boolean enabled) {
            this.leggingsEnabled = enabled;
            return this;
        }

        public ArmorOptions boots(boolean enabled) {
            this.bootsEnabled = enabled;
            return this;
        }
    }
}
