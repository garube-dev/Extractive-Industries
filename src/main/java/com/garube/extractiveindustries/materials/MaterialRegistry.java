package com.garube.extractiveindustries.materials;

import com.garube.extractiveindustries.materials.part.OrePart;
import com.garube.extractiveindustries.materials.part.PartKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.HashSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

public final class MaterialRegistry {
    private static final Map<String, Material> MATERIALS = new TreeMap<>();
    private static final List<RegisteredItemEntry> REGISTERED_ITEMS = new ArrayList<>();
    private static final List<RegisteredBlockEntry> REGISTERED_BLOCKS = new ArrayList<>();
    private static final Map<String, OreWorldGenAccumulator> ORE_WORLDGEN = new LinkedHashMap<>();
    private static final Map<String, ToolAndArmorSet> EQUIPMENT_SETS = new TreeMap<>();
    private static final List<RegisteredEquipmentEntry> REGISTERED_EQUIPMENT_ITEMS = new ArrayList<>();

    private static boolean initialized = false;
    private static volatile @Nullable Set<Item> saltItemsCache;
    private static volatile @Nullable Map<Item, String> chemicalTooltipKeysCache;
    private static volatile @Nullable Map<Item, Material> itemMaterialsCache;

    private MaterialRegistry() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        EiMaterials.init();
        EiSalts.init();
        EiToolsAndArmor.init();
    }

    public static Material addMaterial(MaterialBuilder materialBuilder) {
        Material material = materialBuilder.build();
        if (MATERIALS.put(material.name, material) != null) {
            throw new IllegalStateException("Duplicate registration of material " + material.name);
        }
        ToolAndArmorBuilder toolAndArmorBuilder = materialBuilder.toToolAndArmorBuilder();
        if (toolAndArmorBuilder != null) {
            addToolAndArmor(toolAndArmorBuilder);
        }
        for (MaterialBuilder saltMaterialBuilder : materialBuilder.toSaltMaterialBuilders()) {
            addMaterial(saltMaterialBuilder);
        }
        return material;
    }

    public static ToolAndArmorSet addToolAndArmor(ToolAndArmorBuilder builder) {
        ToolAndArmorSet set = builder.build();
        if (EQUIPMENT_SETS.put(set.id(), set) != null) {
            throw new IllegalStateException("Duplicate registration of tool/armor set " + set.id());
        }
        REGISTERED_EQUIPMENT_ITEMS.addAll(set.entries());
        return set;
    }

    public static ToolAndArmorSet getToolAndArmorSet(String id) {
        ToolAndArmorSet set = EQUIPMENT_SETS.get(id);
        if (set == null) {
            throw new IllegalArgumentException("No such tool/armor set: " + id);
        }
        return set;
    }

    public static @Nullable ToolAndArmorSet getNullableToolAndArmorSet(String id) {
        return EQUIPMENT_SETS.get(id);
    }

    public static Map<String, ToolAndArmorSet> getToolAndArmorSets() {
        return Collections.unmodifiableMap(EQUIPMENT_SETS);
    }

    public static List<RegisteredEquipmentEntry> getRegisteredEquipmentItems() {
        return Collections.unmodifiableList(REGISTERED_EQUIPMENT_ITEMS);
    }

    public static Material addSalt(SaltBuilder saltBuilder) {
        return addSalts(saltBuilder).getFirst();
    }

    public static List<Material> addSalts(SaltBuilder saltBuilder) {
        List<MaterialBuilder> builders = saltBuilder.toMaterialBuilders();
        List<Material> materials = new ArrayList<>(builders.size());
        for (MaterialBuilder builder : builders) {
            materials.add(addMaterial(builder));
        }
        return List.copyOf(materials);
    }

    public static Material getMaterial(String name) {
        Material material = MATERIALS.get(name);
        if (material == null) {
            throw new IllegalArgumentException("No such material: " + name);
        }
        return material;
    }

    public static @Nullable Material getNullableMaterial(String name) {
        return MATERIALS.get(name);
    }

    public static Map<String, Material> getMaterials() {
        return Collections.unmodifiableMap(MATERIALS);
    }

    public static void recordItem(RegisteredItemEntry entry) {
        REGISTERED_ITEMS.add(entry);
        saltItemsCache = null;
        chemicalTooltipKeysCache = null;
        itemMaterialsCache = null;
    }

    public static void recordBlock(RegisteredBlockEntry entry) {
        REGISTERED_BLOCKS.add(entry);
        saltItemsCache = null;
        chemicalTooltipKeysCache = null;
        itemMaterialsCache = null;
    }

    public static void recordOreWorldGen(
            String materialName,
            boolean deepslate,
            DeferredBlock<Block> oreBlock,
            OrePart.OrePartParams params
    ) {
        OreWorldGenAccumulator acc = ORE_WORLDGEN.computeIfAbsent(
                materialName,
                k -> new OreWorldGenAccumulator(materialName, params)
        );
        if (deepslate) {
            acc.deepslateOre = oreBlock;
        } else {
            acc.stoneOre = oreBlock;
        }
    }

    public static List<RegisteredItemEntry> getRegisteredItems() {
        return Collections.unmodifiableList(REGISTERED_ITEMS);
    }

    public static List<RegisteredBlockEntry> getRegisteredBlocks() {
        return Collections.unmodifiableList(REGISTERED_BLOCKS);
    }

    public static List<WorldGenOreEntry> getOreWorldGenEntries() {
        List<WorldGenOreEntry> entries = new ArrayList<>(ORE_WORLDGEN.size());
        for (OreWorldGenAccumulator acc : ORE_WORLDGEN.values()) {
            entries.add(acc.toEntry());
        }
        return Collections.unmodifiableList(entries);
    }

    public static boolean isSaltItem(Item item) {
        Set<Item> cache = saltItemsCache;
        if (cache == null) {
            Set<Item> built = new HashSet<>();
            for (RegisteredItemEntry entry : REGISTERED_ITEMS) {
                if (entry.isSalt()) {
                    built.add(entry.item().get());
                }
            }
            for (RegisteredBlockEntry entry : REGISTERED_BLOCKS) {
                if (entry.isSalt()) {
                    built.add(entry.blockItem().get());
                }
            }
            cache = Set.copyOf(built);
            saltItemsCache = cache;
        }
        return cache.contains(item);
    }

    public static Map<Item, String> getChemicalTooltipKeys() {
        Map<Item, String> cache = chemicalTooltipKeysCache;
        if (cache == null) {
            Map<Item, String> built = new HashMap<>();
            for (RegisteredItemEntry entry : REGISTERED_ITEMS) {
                if (entry.chemicalName() != null) {
                    built.put(entry.item().get(), materialTooltipKey(entry.materialName()));
                }
            }
            for (RegisteredBlockEntry entry : REGISTERED_BLOCKS) {
                if (entry.chemicalName() != null) {
                    built.put(entry.blockItem().get(), materialTooltipKey(entry.materialName()));
                }
            }
            cache = Map.copyOf(built);
            chemicalTooltipKeysCache = cache;
        }
        return cache;
    }

    public static @Nullable Material getMaterialForItem(Item item) {
        Map<Item, Material> cache = itemMaterialsCache;
        if (cache == null) {
            Map<Item, Material> built = new HashMap<>();
            for (RegisteredItemEntry entry : REGISTERED_ITEMS) {
                Material mat = MATERIALS.get(entry.materialName());
                if (mat != null) {
                    built.put(entry.item().get(), mat);
                }
            }
            for (RegisteredBlockEntry entry : REGISTERED_BLOCKS) {
                Material mat = MATERIALS.get(entry.materialName());
                if (mat != null) {
                    built.put(entry.blockItem().get(), mat);
                }
            }
            for (Material material : MATERIALS.values()) {
                for (var part : material.getParts().values()) {
                    if (!part.isInternal()) {
                        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(part.getItemId());
                        if (id != null) {
                            Item externalItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id);
                            if (externalItem != net.minecraft.world.item.Items.AIR) {
                                built.putIfAbsent(externalItem, material);
                            }
                        }
                    }
                }
            }
            cache = Map.copyOf(built);
            itemMaterialsCache = cache;
        }
        return cache.get(item);
    }

    public static String materialTooltipKey(String materialName) {
        return "tooltip.extractiveindustries.material." + materialName;
    }

    public record RegisteredItemEntry(
            DeferredItem<Item> item,
            String path,
            String englishName,
            String materialName,
            PartKey partKey,
            List<TagKey<Item>> itemTags,
            boolean isBlockItem,
            boolean isSalt,
            @Nullable String chemicalName
    ) {}

    public record RegisteredEquipmentEntry(
            DeferredItem<Item> item,
            String path,
            String englishName,
            String setId,
            ToolAndArmorSet.EquipmentPiece piece,
            List<TagKey<Item>> itemTags
    ) {}

    public record RegisteredBlockEntry(
            DeferredBlock<Block> block,
            DeferredItem<BlockItem> blockItem,
            String path,
            String englishName,
            String materialName,
            PartKey partKey,
            List<TagKey<Block>> blockTags,
            List<TagKey<Item>> itemTags,
            boolean isColumnBlock,
            @Nullable UniformInt oreXpDropped,
            @Nullable DeferredItem<Item> fortuneDropItem,
            boolean isSalt,
            @Nullable String chemicalName
    ) {}

    public record WorldGenOreEntry(
            String materialName,
            @Nullable DeferredBlock<Block> stoneOre,
            @Nullable DeferredBlock<Block> deepslateOre,
            int veinsPerChunk,
            int veinSize,
            int minYLevel,
            int maxYLevel,
            TagKey<Biome> biomeTag
    ) {}

    private static final class OreWorldGenAccumulator {
        private final String materialName;
        private final OrePart.OrePartParams params;
        private @Nullable DeferredBlock<Block> stoneOre;
        private @Nullable DeferredBlock<Block> deepslateOre;

        private OreWorldGenAccumulator(String materialName, OrePart.OrePartParams params) {
            this.materialName = materialName;
            this.params = params;
        }

        private WorldGenOreEntry toEntry() {
            return new WorldGenOreEntry(
                    materialName,
                    stoneOre,
                    deepslateOre,
                    params.veinsPerChunk,
                    params.veinSize,
                    params.minYLevel,
                    params.maxYLevel,
                    params.biomeTag
            );
        }
    }
}
