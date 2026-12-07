package com.garube.extractiveindustries.materials.part;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.set.MaterialOreSet;
import com.garube.extractiveindustries.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

public class OrePart implements PartKeyProvider {
    public static final ResourceLocation TYPE_STONE = ResourceLocation.withDefaultNamespace("stone");
    public static final ResourceLocation TYPE_DEEPSLATE = ResourceLocation.withDefaultNamespace("deepslate");

    public final ResourceLocation stoneType;

    @Override
    public PartKey key() {
        if (stoneType.equals(TYPE_STONE)) {
            return new PartKey("ore");
        }
        return new PartKey("ore_" + stoneType.getPath());
    }

    public OrePart(ResourceLocation stoneType) {
        this.stoneType = stoneType;
    }

    public PartTemplate of(OrePartParams oreParams) {
        boolean deepslate = stoneType.equals(TYPE_DEEPSLATE);
        String englishName = deepslate ? "Deepslate %s Ore" : "%s Ore";
        return new PartTemplate(englishName, key().key)
                .withRegister((partContext, part, itemPath, itemId, itemTag, itemEnglishName) -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(deepslate ? MapColor.DEEPSLATE : MapColor.STONE)
                            .strength(deepslate ? 4.5F : 3.0F, 3.0F)
                            .sound(deepslate ? SoundType.DEEPSLATE : SoundType.STONE)
                            .requiresCorrectToolForDrops();
                    DeferredBlock<Block> oreBlock = oreParams.xpDropped.getMaxValue() > 0
                            ? ModBlocks.BLOCKS.register(itemPath, () -> new DropExperienceBlock(oreParams.xpDropped, props))
                            : ModBlocks.BLOCKS.registerSimpleBlock(itemPath, props);

                    List<TagKey<Block>> blockTags = new ArrayList<>();
                    blockTags.add(BlockTags.MINEABLE_WITH_PICKAXE);
                    blockTags.add(BlockTags.NEEDS_IRON_TOOL);
                    blockTags.add(Tags.Blocks.ORES);
                    blockTags.add(BlockTags.create(ResourceLocation.fromNamespaceAndPath(
                            "c", "ores/" + partContext.getMaterialName())));
                    if (deepslate) {
                        blockTags.add(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE);
                    } else if (stoneType.equals(TYPE_STONE)) {
                        blockTags.add(Tags.Blocks.ORES_IN_GROUND_STONE);
                    }

                    PartTemplate.registerBlockItemAndRecord(
                            oreBlock,
                            itemPath,
                            itemEnglishName,
                            partContext,
                            part,
                            itemTag,
                            blockTags,
                            false,
                            oreParams.xpDropped,
                            null
                    );

                    if (oreParams.generate) {
                        MaterialRegistry.recordOreWorldGen(
                                partContext.getMaterialName(),
                                deepslate,
                                oreBlock,
                                oreParams
                        );
                    }
                })
                .withTexture(new TextureGenParams.Ore(stoneType, oreParams.set))
                .withCustomPath((stoneType.equals(TYPE_STONE) ? "" : "%s_".formatted(stoneType.getPath())) + "%s_ore", "ores/%s");
    }

    public static List<PartTemplate> ofAll(OrePartParams params) {
        return List.of(new OrePart(TYPE_DEEPSLATE).of(params), new OrePart(TYPE_STONE).of(params));
    }

    public static List<PartTemplate> ofAll(UniformInt xpProvider, int veinsPerChunk, int veinSize, int maxYLevel, MaterialOreSet set) {
        return ofAll(new OrePartParams(xpProvider, set, veinsPerChunk, veinSize, maxYLevel));
    }

    public static List<PartTemplate> ofAll(int veinsPerChunk, int veinSize, int maxYLevel, MaterialOreSet set) {
        return ofAll(new OrePartParams(UniformInt.of(0, 0), set, veinsPerChunk, veinSize, maxYLevel));
    }

    public static class OrePartParams {
        public final UniformInt xpDropped;
        public final MaterialOreSet set;
        public final boolean generate;
        public final TagKey<Biome> biomeTag;
        public final int veinsPerChunk;
        public final int veinSize;
        public final int minYLevel;
        public final int maxYLevel;

        private OrePartParams(
                UniformInt xpDropped,
                MaterialOreSet set,
                boolean generate,
                int veinsPerChunk,
                int veinSize,
                int minYLevel,
                int maxYLevel,
                TagKey<Biome> biomeTag
        ) {
            this.xpDropped = xpDropped;
            this.set = set;
            this.generate = generate;
            this.biomeTag = biomeTag;
            this.veinsPerChunk = veinsPerChunk;
            this.veinSize = veinSize;
            this.minYLevel = minYLevel;
            this.maxYLevel = maxYLevel;
        }

        public OrePartParams(UniformInt xpDropped, MaterialOreSet set) {
            this(xpDropped, set, false, 0, 0, -64, 0, BiomeTags.IS_OVERWORLD);
        }

        public OrePartParams(UniformInt xpDropped, MaterialOreSet set, int veinsPerChunk, int veinSize, int maxYLevel) {
            this(xpDropped, set, true, veinsPerChunk, veinSize, -64, maxYLevel, BiomeTags.IS_OVERWORLD);
        }

        public OrePartParams(UniformInt xpDropped, MaterialOreSet set, int veinsPerChunk, int veinSize, int minYLevel, int maxYLevel) {
            this(xpDropped, set, true, veinsPerChunk, veinSize, minYLevel, maxYLevel, BiomeTags.IS_OVERWORLD);
        }

        public OrePartParams(UniformInt xpDropped, MaterialOreSet set, int veinsPerChunk, int veinSize, int maxYLevel, TagKey<Biome> biomeTag) {
            this(xpDropped, set, true, veinsPerChunk, veinSize, -64, maxYLevel, biomeTag);
        }
    }
}
