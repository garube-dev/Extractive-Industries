package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.materials.MaterialBuilder;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.property.MaterialProperty;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

public final class PartTemplate implements PartKeyProvider {
    private final PartEnglishNameFormatter englishNameFormatter;
    private final PartKey partKey;
    private final Register register;
    private final TextureGenParams textureGenParams;
    private final PartItemPathFormatter itemPathFormatter;

    public PartTemplate(String englishName, String key) {
        this(
                new PartEnglishNameFormatter.Default(englishName),
                key,
                (partContext, part, itemPath, itemId, itemTag, itemEnglishName) ->
                        createSimpleItem(itemEnglishName, itemPath, partContext, part, itemTag),
                new TextureGenParams.SimpleRecoloredItem()
        );
    }

    public PartTemplate(PartEnglishNameFormatter englishNameFormatter, String key) {
        this(
                englishNameFormatter,
                key,
                (partContext, part, itemPath, itemId, itemTag, itemEnglishName) ->
                        createSimpleItem(itemEnglishName, itemPath, partContext, part, itemTag),
                new TextureGenParams.SimpleRecoloredItem()
        );
    }

    public PartTemplate(String englishName, String key, Register register, TextureGenParams textureGenParams) {
        this(new PartEnglishNameFormatter.Default(englishName), key, register, textureGenParams);
    }

    public PartTemplate(PartEnglishNameFormatter englishNameFormatter, String key, Register register, TextureGenParams textureGenParams) {
        this(englishNameFormatter, new PartKey(key), register, textureGenParams, new PartItemPathFormatter.Default());
    }

    private PartTemplate(
            PartEnglishNameFormatter englishNameFormatter,
            PartKey key,
            Register register,
            TextureGenParams textureGenParams,
            PartItemPathFormatter itemPathFormatter
    ) {
        this.partKey = key;
        this.englishNameFormatter = englishNameFormatter;
        this.register = register;
        this.textureGenParams = textureGenParams;
        this.itemPathFormatter = itemPathFormatter;
    }

    public static DeferredItem<Item> createSimpleItem(
            String englishName,
            String itemPath,
            MaterialBuilder.PartContext partContext,
            PartKey part,
            String itemTag
    ) {
        DeferredItem<Item> item = ModItems.ITEMS.registerSimpleItem(itemPath, new Item.Properties());
        List<TagKey<Item>> itemTags = collectItemTags(partContext, part, itemTag);
        MaterialRegistry.recordItem(new MaterialRegistry.RegisteredItemEntry(
                item,
                itemPath,
                englishName,
                partContext.getMaterialName(),
                part,
                itemTags,
                false,
                Boolean.TRUE.equals(partContext.get(MaterialProperty.IS_SALT)),
                partContext.get(MaterialProperty.CHEMICAL_FORMULA)
        ));
        return item;
    }

    private static List<TagKey<Item>> collectItemTags(
            MaterialBuilder.PartContext partContext,
            PartKey part,
            String itemTag
    ) {
        List<TagKey<Item>> tags = new ArrayList<>();
        if (EiParts.TAGGED_PARTS.contains(part)) {
            if (itemTag.startsWith("#")) {
                tags.add(ItemTags.create(ResourceLocation.parse(itemTag.substring(1))));
            }
            EiParts.CategoryTag categoryTag = EiParts.CATEGORY_TAGS.get(part);
            if (categoryTag != null) {
                tags.add(categoryTag.itemTag());
            }
            if (part.equals(EiParts.ORE.key())) {
                tags.add(net.neoforged.neoforge.common.Tags.Items.ORES_IN_GROUND_STONE);
            } else if (part.equals(EiParts.ORE_DEEPSLATE.key())) {
                tags.add(net.neoforged.neoforge.common.Tags.Items.ORES_IN_GROUND_DEEPSLATE);
            }
        }
        String resourcePrefix = resourceTagPrefixForPart(part);
        if (resourcePrefix != null) {
            List<String> resourceTags = partContext.get(MaterialProperty.RESOURCE_TAGS);
            if (resourceTags != null) {
                for (String resource : resourceTags) {
                    tags.add(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", resourcePrefix + "/" + resource)));
                }
            }
        }
        if (Boolean.TRUE.equals(partContext.get(MaterialProperty.IS_SALT))) {
            tags.add(ModTags.Items.CHEMICAL);
            tags.add(ModTags.Items.SALT_ONLY);
        } else if (part.equals(EiParts.BLOCK.key())) {
            tags.add(ModTags.Items.BUILDING);
        }
        return List.copyOf(tags);
    }

    private static List<TagKey<Block>> collectBlockTags(
            MaterialBuilder.PartContext partContext,
            PartKey part,
            String itemTag,
            int miningLevel,
            SoundType soundType
    ) {
        List<TagKey<Block>> tags = new ArrayList<>();
        if (soundType == SoundType.SAND) {
            tags.add(BlockTags.MINEABLE_WITH_SHOVEL);
        } else {
            tags.add(BlockTags.MINEABLE_WITH_PICKAXE);
        }
        if (miningLevel == 1) {
            tags.add(BlockTags.NEEDS_STONE_TOOL);
        } else if (miningLevel == 2) {
            tags.add(BlockTags.NEEDS_IRON_TOOL);
        } else if (miningLevel >= 3) {
            tags.add(BlockTags.NEEDS_DIAMOND_TOOL);
        }
        if (EiParts.TAGGED_PARTS.contains(part) && itemTag.startsWith("#")) {
            tags.add(BlockTags.create(ResourceLocation.parse(itemTag.substring(1))));
            EiParts.CategoryTag categoryTag = EiParts.CATEGORY_TAGS.get(part);
            if (categoryTag != null && categoryTag.blockTag() != null) {
                tags.add(categoryTag.blockTag());
            }
        }
        String resourcePrefix = resourceTagPrefixForPart(part);
        if (resourcePrefix != null && "storage_blocks".equals(resourcePrefix)) {
            List<String> resourceTags = partContext.get(MaterialProperty.RESOURCE_TAGS);
            if (resourceTags != null) {
                for (String resource : resourceTags) {
                    tags.add(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)));
                }
            }
        }
        if (Boolean.TRUE.equals(partContext.get(MaterialProperty.IS_SALT))) {
            tags.add(ModTags.Blocks.CHEMICAL);
            tags.add(ModTags.Blocks.SALT_ONLY);
        } else if (part.equals(EiParts.BLOCK.key())) {
            tags.add(ModTags.Blocks.BUILDING);
        }
        return List.copyOf(tags);
    }

    private static @Nullable String resourceTagPrefixForPart(PartKey part) {
        if (part.equals(EiParts.DUST.key())) {
            return "dusts";
        }
        if (part.equals(EiParts.TINY_DUST.key())) {
            return "tiny_dusts";
        }
        if (part.equals(EiParts.BLOCK.key())) {
            return "storage_blocks";
        }
        return null;
    }

    public static void registerBlockItemAndRecord(
            DeferredBlock<Block> block,
            String itemPath,
            String itemEnglishName,
            MaterialBuilder.PartContext partContext,
            PartKey part,
            String itemTag,
            List<TagKey<Block>> blockTags,
            boolean isColumnBlock,
            @Nullable UniformInt oreXpDropped,
            @Nullable DeferredItem<Item> fortuneDropItem
    ) {
        DeferredItem<BlockItem> blockItem = ModItems.ITEMS.registerSimpleBlockItem(itemPath, block);
        List<TagKey<Item>> itemTags = collectItemTags(partContext, part, itemTag);
        MaterialRegistry.recordBlock(new MaterialRegistry.RegisteredBlockEntry(
                block,
                blockItem,
                itemPath,
                itemEnglishName,
                partContext.getMaterialName(),
                part,
                blockTags,
                itemTags,
                isColumnBlock,
                oreXpDropped,
                fortuneDropItem,
                Boolean.TRUE.equals(partContext.get(MaterialProperty.IS_SALT)),
                partContext.get(MaterialProperty.CHEMICAL_FORMULA)
        ));
    }

    public PartTemplate asBlock(
            TextureGenParams textureGenParams,
            float hardness,
            float resistance,
            int miningLevel,
            boolean doAllowSpawn
    ) {
        return asBlock(textureGenParams, hardness, resistance, miningLevel, doAllowSpawn, SoundType.STONE, MapColor.STONE);
    }

    public PartTemplate asBlock(
            TextureGenParams textureGenParams,
            float hardness,
            float resistance,
            int miningLevel,
            boolean doAllowSpawn,
            SoundType soundType,
            MapColor mapColor
    ) {
        Register blockRegister = (partContext, part, itemPath, itemId, itemTag, itemEnglishName) -> {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .mapColor(mapColor)
                    .strength(hardness, resistance)
                    .sound(soundType);
            if (soundType != SoundType.SAND) {
                props.requiresCorrectToolForDrops();
            }
            if (!doAllowSpawn) {
                props.isValidSpawn((state, level, pos, type) -> false);
            }
            DeferredBlock<Block> block = ModBlocks.BLOCKS.registerSimpleBlock(itemPath, props);
            List<TagKey<Block>> blockTags = collectBlockTags(partContext, part, itemTag, miningLevel, soundType);
            registerBlockItemAndRecord(block, itemPath, itemEnglishName, partContext, part, itemTag, blockTags, false, null, null);
        };
        return new PartTemplate(englishNameFormatter, partKey, blockRegister, textureGenParams, itemPathFormatter);
    }

    public PartTemplate asBlock(TextureGenParams textureGenParams, float hardness, float resistance, int miningLevel) {
        return asBlock(textureGenParams, hardness, resistance, miningLevel, true);
    }

    public PartTemplate asBlock(TextureGenParams textureGenParams) {
        return asBlock(textureGenParams, 5.0F, 6.0F, 1);
    }

    public PartTemplate asColumnBlock() {
        Register columnBlockRegister = (partContext, part, itemPath, itemId, itemTag, itemEnglishName) -> {
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops();
            DeferredBlock<Block> block = ModBlocks.BLOCKS.registerSimpleBlock(itemPath, props);
            List<TagKey<Block>> blockTags = collectBlockTags(partContext, part, itemTag, 1, SoundType.METAL);
            registerBlockItemAndRecord(block, itemPath, itemEnglishName, partContext, part, itemTag, blockTags, true, null, null);
        };
        return new PartTemplate(englishNameFormatter, partKey, columnBlockRegister, new TextureGenParams.ColumnBlock(), itemPathFormatter);
    }

    public PartTemplate withoutTextureRegister() {
        return withTexture(new TextureGenParams.NoTexture());
    }

    public PartTemplate withRegister(Register register) {
        return new PartTemplate(englishNameFormatter, partKey, register, textureGenParams, itemPathFormatter);
    }

    public PartTemplate withTexture(TextureGenParams textureGenParams) {
        return new PartTemplate(englishNameFormatter, partKey, register, textureGenParams, itemPathFormatter);
    }

    public PartTemplate withOverlay(PartKey normal, String overlay) {
        return withTexture(new TextureGenParams.SimpleRecoloredItem(normal, overlay));
    }

    public PartTemplate withOverlay(PartKeyProvider normal, String overlay) {
        return withOverlay(normal.key(), overlay);
    }

    public PartTemplate withCustomPath(String itemPath, String itemTag) {
        return new PartTemplate(englishNameFormatter, partKey, register, textureGenParams, new PartItemPathFormatter.Overridden(itemPath, itemTag));
    }

    public PartTemplate withCustomPath(String itemPath) {
        return withCustomPath(itemPath, itemPath);
    }

    public TextureGenParams getTextureGenParams() {
        return textureGenParams;
    }

    public MaterialItemPart create(String material, String materialEnglishName) {
        String itemPath = itemPathFormatter.getPartItemPath(material, partKey);
        String itemId = itemPathFormatter.getPartItemId(material, partKey);
        String itemTag = itemPathFormatter.getPartItemTag(material, partKey);
        String itemEnglishName = englishNameFormatter.format(materialEnglishName);

        return new MaterialItemPartImpl(
                partKey,
                itemTag,
                itemId,
                ctx -> register.register(ctx, partKey, itemPath, itemId, itemTag, itemEnglishName),
                textureGenParams,
                true
        );
    }

    @Override
    public PartKey key() {
        return partKey;
    }

    @FunctionalInterface
    public interface Register {
        void register(
                MaterialBuilder.PartContext partContext,
                PartKey part,
                String itemPath,
                String itemId,
                String itemTag,
                String itemEnglishName
        );
    }
}
