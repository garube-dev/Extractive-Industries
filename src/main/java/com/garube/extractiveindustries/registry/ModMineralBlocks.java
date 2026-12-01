package com.garube.extractiveindustries.registry;

import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.Nullable;

/**
 * Central definition table for all mineral, ore, and chemical blocks.
 * Edit display names, taglines, properties, and mining tags here, then run {@code runData}.
 */
public enum ModMineralBlocks {
    TAR_SAND("tar_sand", "Tar Sand Block", null,
            MapColor.COLOR_BLACK, 0.75F, 0.75F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.ORES),
    SPODUMENE("spodumene", "Spodumene Ore", "Lithium Aluminium Silicate",
            MapColor.COLOR_PINK, 2.5F, 4.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    PHOSPHORATE("phosphorate", "Apatite Ore", "Calcium Phosphate",
            MapColor.SAND, 2.0F, 3.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    GYPSUM("gypsum", "Gypsum Block", "Calcium Sulfate Dihydrate",
            MapColor.QUARTZ, 1.5F, 3.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    SALT("salt", "Salt Block", "Sodium Chloride",
            MapColor.SNOW, 0.8F, 1.5F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    ALKALI_SALT("alkali_salt", "Alkali Salt Block", null,
            MapColor.TERRACOTTA_WHITE, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    LIMESTONE("limestone", "Limestone Block", "Calcium Carbonate",
            MapColor.SAND, 1.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    QUICKLIME("quicklime", "Quicklime Block", "Calcium Oxide",
            MapColor.TERRACOTTA_WHITE, 0.8F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.CHEMICAL),
    SLACKED_LIME("slacked_lime", "Slacked Lime Block", "Calcium Hydroxide",
            MapColor.SNOW, 0.7F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.CHEMICAL),
    POTASH("potash", "Potash Block", "Potassium Carbonate",
            MapColor.TERRACOTTA_PINK, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    SODA_ASH("soda_ash", "Soda Ash Block", "Sodium Carbonate",
            MapColor.QUARTZ, 0.8F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.CHEMICAL),
    FLUORITE("fluorite", "Fluorite Ore", "Calcium Fluoride",
            MapColor.COLOR_PURPLE, 2.0F, 4.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    LITHIUM_CARBONATE("lithium_carbonate", "Lithium Carbonate Block", "Li2CO3",
            MapColor.SNOW, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.CHEMICAL),
    POTASSIUM_HYDROXIDE("potassium_hydroxide", "Potassium Hydroxide Block", "KOH",
            MapColor.TERRACOTTA_WHITE, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.CHEMICAL),
    SODIUM_HYDROXIDE("sodium_hydroxide", "Sodium Hydroxide Block", "NaOH",
            MapColor.SNOW, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.CHEMICAL),
    LITHIUM_HYDROXIDE("lithium_hydroxide", "Lithium Hydroxide Block", "LiOH",
            MapColor.SNOW, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.CHEMICAL),
    CHROMITE_ORE("chromite_ore", "Chromite Ore", "Chromium Oxide and Iron Oxide",
            MapColor.STONE, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    CORUNDUM_RUBY_ORE("corundum_ruby_ore", "Corundum Ruby Ore", "Aluminum Oxide",
            MapColor.COLOR_RED, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    CORUNDUM_SAPPHIRE_ORE("corundum_sapphire_ore", "Corundum Sapphire Ore", "Aluminum Oxide",
            MapColor.COLOR_BLUE, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    BAUXITE_ORE("bauxite_ore", "Bauxite Ore", "Aluminum Hydroxide",
            MapColor.TERRACOTTA_ORANGE, 2.5F, 4.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    QUARTZ_ORE("quartz_ore", "Quartz Ore", "Silicon Dioxide",
            MapColor.QUARTZ, 3.0F, 4.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    QUARTZITE("quartzite", "Quartzite Block", "Silicon Dioxide",
            MapColor.QUARTZ, 2.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    BASTNASITE_ORE("bastnasite_ore", "Bastnäsite Ore", "Cerium Fluorocarbonate",
            MapColor.GOLD, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    MONAZITE_ORE("monazite_ore", "Monazite Ore", "Neodynium Phosphate",
            MapColor.COLOR_ORANGE, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    WOLFRAMITE_ORE("wolframite_ore", "Wolframite Ore", "Iron Tungstate",
            MapColor.DEEPSLATE, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    GALENA_ORE("galena_ore", "Galena Ore", "Lead Sulfide",
            MapColor.DEEPSLATE, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    SPHALERITE_ORE("sphalerite_ore", "Sphalerite Ore", "Zinc Sulfide",
            MapColor.TERRACOTTA_BROWN, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    PITCHBLENDE_ORE("pitchblende_ore", "Pitchblende Ore", "Uranium Dioxide",
            MapColor.COLOR_BLACK, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    KAOLINITE("kaolinite", "Kaolinite Ore", "Aluminum Silicate",
            MapColor.TERRACOTTA_WHITE, 1.5F, 3.0F, SoundType.STONE, false,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.ORES),
    FIREBRICK("firebrick", "Firebrick Block", null,
            MapColor.TERRACOTTA_RED, 2.0F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.BUILDING),
    CERAMIC_FIBER("ceramic_fiber", "Ceramic Fiber Block", null,
            MapColor.SNOW, 0.8F, 2.0F, SoundType.WOOL, false,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.BUILDING);

    private final String id;
    private final String displayName;
    private final @Nullable String tagline;
    private final MapColor mapColor;
    private final float destroyTime;
    private final float explosionResistance;
    private final SoundType soundType;
    private final boolean requiresCorrectToolForDrops;
    private final List<TagKey<Block>> blockTags;

    @SafeVarargs
    ModMineralBlocks(
            String id,
            String displayName,
            @Nullable String tagline,
            MapColor mapColor,
            float destroyTime,
            float explosionResistance,
            SoundType soundType,
            boolean requiresCorrectToolForDrops,
            TagKey<Block>... blockTags
    ) {
        this.id = id;
        this.displayName = displayName;
        this.tagline = tagline;
        this.mapColor = mapColor;
        this.destroyTime = destroyTime;
        this.explosionResistance = explosionResistance;
        this.soundType = soundType;
        this.requiresCorrectToolForDrops = requiresCorrectToolForDrops;
        this.blockTags = List.of(blockTags);
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public @Nullable String tagline() {
        return tagline;
    }

    public @Nullable String tooltipTranslationKey() {
        return tagline != null ? "tooltip.extractiveindustries.chemical." + id : null;
    }

    public List<TagKey<Block>> blockTags() {
        return blockTags;
    }

    public BlockBehaviour.Properties createProperties() {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .strength(destroyTime, explosionResistance)
                .sound(soundType);
        if (requiresCorrectToolForDrops) {
            props.requiresCorrectToolForDrops();
        }
        return props;
    }
}
