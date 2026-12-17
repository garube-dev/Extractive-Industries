package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

public final class EiParts {
    public static final PartTemplate BLADE = new PartTemplate("Blade", "blade");
    public static final BlockPart BLOCK = new BlockPart();
    public static final PartTemplate BOLT = new PartTemplate("Bolt", "bolt");
    public static final PartTemplate COIL = new PartTemplate("Coil", "coil").asColumnBlock();
    public static final PartTemplate CRUSHED_DUST = new PartTemplate("Crushed Dust", "crushed_dust");
    public static final PartTemplate CURVED_PLATE = new PartTemplate("Curved Plate", "curved_plate");
    public static final PartTemplate DOUBLE_INGOT = new PartTemplate("Double Ingot", "double_ingot")
            .withTexture(new TextureGenParams.DoubleIngot());
    public static final PartTemplate DUST = new PartTemplate("Dust", "dust");
    public static final PartTemplate FINE_WIRE = new PartTemplate("Fine Wire", "fine_wire");
    public static final PartTemplate GEAR = new PartTemplate("Gear", "gear");
    public static final PartTemplate GEM = new PartTemplate("%s", "gem")
            .withRegister((partContext, part, itemPath, itemId, itemTag, englishName) -> {
                DeferredItem<Item> item = ModItems.ITEMS.registerSimpleItem(itemPath, new Item.Properties());
                List<TagKey<Item>> itemTags = new java.util.ArrayList<>();
                itemTags.add(Tags.Items.GEMS);
                itemTags.add(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "gems/" + itemPath)));
                if (Boolean.TRUE.equals(partContext.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT))) {
                    itemTags.add(ModTags.Items.CHEMICAL);
                    itemTags.add(ModTags.Items.SALT_ONLY);
                }
                MaterialRegistry.recordItem(new MaterialRegistry.RegisteredItemEntry(
                        item,
                        itemPath,
                        englishName,
                        partContext.getMaterialName(),
                        part,
                        List.copyOf(itemTags),
                        false,
                        Boolean.TRUE.equals(partContext.get(com.garube.extractiveindustries.materials.property.MaterialProperty.IS_SALT)),
                        partContext.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME)
                ));
            })
            .withTexture(new TextureGenParams.Gem())
            .withCustomPath("%s", "%s");

    public static final PartTemplate HOT_INGOT = new PartTemplate("Hot Ingot", "hot_ingot")
            .withTexture(new TextureGenParams.HotIngot());
    public static final PartTemplate INGOT = new PartTemplate("Ingot", "ingot");
    public static final PartTemplate LARGE_PLATE = new PartTemplate("Large Plate", "large_plate");
    public static final PartTemplate NUGGET = new PartTemplate("Nugget", "nugget");
    public static final OrePart ORE = new OrePart(OrePart.TYPE_STONE);
    public static final OrePart ORE_DEEPSLATE = new OrePart(OrePart.TYPE_DEEPSLATE);
    public static final PartTemplate PLATE = new PartTemplate("Plate", "plate");
    public static final RawMetalPart RAW_METAL = new RawMetalPart(false);
    public static final RawMetalPart RAW_METAL_BLOCK = new RawMetalPart(true);
    public static final PartTemplate RING = new PartTemplate("Ring", "ring");
    public static final PartTemplate ROD = new PartTemplate("Rod", "rod");
    public static final PartTemplate ROD_MAGNETIC = new PartTemplate("Magnetic %s Rod", "rod_magnetic").withOverlay(ROD, "magnetic");
    public static final PartTemplate ROTOR = new PartTemplate("Rotor", "rotor");
    public static final PartTemplate TINY_DUST = new PartTemplate("Tiny Dust", "tiny_dust");
    public static final PartTemplate WIRE = new PartTemplate("Wire", "wire");
    public static final PartTemplate WIRE_MAGNETIC = new PartTemplate("Magnetic %s Wire", "wire_magnetic").withOverlay(WIRE, "magnetic");
    public static final PartTemplate ATOMIC_SYMBOL = new PartTemplate("%s", "atomic_symbol")
            .withTexture(new TextureGenParams.AtomicSymbol())
            .withCustomPath("%s", "%s");

    public static final PartTemplate[] ITEM_PURE_NON_METAL = new PartTemplate[] { TINY_DUST, DUST, CRUSHED_DUST };
    public static final PartTemplate[] ITEM_PURE_SOLID = new PartTemplate[] { TINY_DUST, DUST };
    public static final PartTemplate[] ITEM_PURE_METAL = new PartTemplate[] { INGOT, NUGGET, TINY_DUST, DUST };
    public static final PartTemplate[] SALT_PARTS = new PartTemplate[] { TINY_DUST, DUST };

    public static final List<PartKey> TAGGED_PARTS_LIST = PartKeyProvider.of(
            BLOCK, DUST, GEAR, INGOT, NUGGET, ORE, ORE_DEEPSLATE, PLATE, ROD, TINY_DUST, RAW_METAL, RAW_METAL_BLOCK
    );
    public static final Set<PartKey> TAGGED_PARTS = new HashSet<>(TAGGED_PARTS_LIST);

    public static final Map<PartKey, CategoryTag> CATEGORY_TAGS = Map.ofEntries(
            Map.entry(BLOCK.key(), new CategoryTag(Tags.Items.STORAGE_BLOCKS, Tags.Blocks.STORAGE_BLOCKS)),
            Map.entry(DUST.key(), new CategoryTag(Tags.Items.DUSTS, null)),
            Map.entry(GEAR.key(), new CategoryTag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "gears")), null)),
            Map.entry(INGOT.key(), new CategoryTag(Tags.Items.INGOTS, null)),
            Map.entry(NUGGET.key(), new CategoryTag(Tags.Items.NUGGETS, null)),
            Map.entry(ORE.key(), new CategoryTag(Tags.Items.ORES, Tags.Blocks.ORES)),
            Map.entry(ORE_DEEPSLATE.key(), new CategoryTag(Tags.Items.ORES, Tags.Blocks.ORES)),
            Map.entry(PLATE.key(), new CategoryTag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "plates")), null)),
            Map.entry(ROD.key(), new CategoryTag(Tags.Items.RODS, null)),
            Map.entry(RAW_METAL.key(), new CategoryTag(Tags.Items.RAW_MATERIALS, null)),
            Map.entry(TINY_DUST.key(), new CategoryTag(ModTags.Items.TINY_DUSTS, null)),
            Map.entry(RAW_METAL_BLOCK.key(), new CategoryTag(Tags.Items.STORAGE_BLOCKS, Tags.Blocks.STORAGE_BLOCKS))
    );

    public static final Set<PartKey> BLOCK_PARTS = Set.copyOf(PartKeyProvider.of(
            ORE, ORE_DEEPSLATE, BLOCK, COIL, RAW_METAL_BLOCK
    ));

    public record CategoryTag(TagKey<Item> itemTag, @Nullable TagKey<Block> blockTag) {}

    private EiParts() {
    }
}
