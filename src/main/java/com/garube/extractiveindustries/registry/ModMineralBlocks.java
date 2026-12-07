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
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.NATURAL_BLOCKS),
    SALT_SAND("salt_sand", "Salt Sand Block", "Sodium Chloride",
            MapColor.SNOW, 0.7F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.SAND, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ALKALI_SALT_SAND("alkali_salt_sand", "Alkali Salt Sand Block", "Various Halide Salts",
            MapColor.TERRACOTTA_WHITE, 0.7F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.SAND, ModTags.Blocks.BUILDING),
    LITHIUM_SALT_SAND("lithium_salt_sand", "Lithium Salt Sand Block", "Lithium Chloride",
            MapColor.SNOW, 0.7F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.SAND, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    LIMESTONE("limestone", "Limestone", "Calcium Carbonate",
            MapColor.SAND, 1.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    GYPSUM("gypsum", "Gypsum", "Calcium Sulfate",
            MapColor.QUARTZ, 1.5F, 3.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    HALITE("halite", "Halite", "Sodium Chloride",
            MapColor.SNOW, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    CHROMITE_ORE("chromite_ore", "Chromite Ore", "Iron Chromium Tetraoxide",
            MapColor.STONE, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    RUBY_ORE("ruby_ore", "Ruby Ore", null,
            MapColor.COLOR_RED, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    SAPPHIRE_ORE("sapphire_ore", "Sapphire Ore", null,
            MapColor.COLOR_BLUE, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    BAUXITE_ORE("bauxite_ore", "Bauxite Ore", "Aluminum Hydroxide",
            MapColor.TERRACOTTA_ORANGE, 2.5F, 4.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    BASTNASITE_ORE("bastnasite_ore", "Bastnäsite Ore", "Lanthanum Fluorocarbonate",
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
    CASSITERITE_ORE("cassiterite_ore", "Cassiterite Ore", "Tin Oxide",
            MapColor.STONE, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    CHALCOPYRITE_ORE("chalcopyrite_ore", "Chalcopyrite Ore", "Copper Iron Sulfide",
            MapColor.GOLD, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    RUTILE_ORE("rutile_ore", "Rutile Ore", "Titanium Dioxide",
            MapColor.TERRACOTTA_RED, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.ORES),
    ILMENITE_ORE("ilmenite_ore", "Ilmenite Ore", "Iron Titanium Oxide",
            MapColor.DEEPSLATE, 3.5F, 5.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.ORES),
    ACANTHITE_ORE("acanthite_ore", "Acanthite Ore", "Silver Sulfide",
            MapColor.COLOR_LIGHT_GRAY, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    ERYTHRITE_ORE("erythrite_ore", "Erythrite Ore", "Cobalt Diarsenate",
            MapColor.COLOR_MAGENTA, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    PENTLANDITE_ORE("pentlandite_ore", "Pentlandite Ore", "Nickel Sulfide / Iron Sulfide",
            MapColor.TERRACOTTA_YELLOW, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    APATITE_ORE("apatite_ore", "Apatite Ore", "Calcium Phosphate",
            MapColor.COLOR_CYAN, 2.0F, 3.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    SPODUMENE_ORE("spodumene_ore", "Spodumene Ore", "Lithium Aluminum Silicate",
            MapColor.COLOR_PINK, 2.5F, 4.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    CRYOLITE_ORE("cryolite_ore", "Cryolite Ore", "Sodium Hexafluoroaluminate",
            MapColor.SNOW, 2.5F, 4.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    FLUORITE_ORE("fluorite_ore", "Fluorite Ore", "Calcium Fluoride",
            MapColor.COLOR_PURPLE, 2.0F, 4.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    FIREBRICK("firebrick", "Firebrick Block", null,
            MapColor.TERRACOTTA_RED, 2.0F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.BUILDING),
    CERAMIC_FIBER("ceramic_fiber", "Ceramic Fiber Block", null,
            MapColor.SNOW, 0.8F, 2.0F, SoundType.WOOL, false,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.BUILDING),
    BLAST_FURNACE_BRICKS("blast_furnace_bricks", "Blast Furnace Bricks", null,
            MapColor.TERRACOTTA_RED, 2.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.BUILDING),
    FOUNDRY_BRICKS("foundry_bricks", "Foundry Bricks", null,
            MapColor.DEEPSLATE, 2.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.BUILDING),
    BRONZE_CASING("bronze_casing", "Bronze Casing", null,
            MapColor.COLOR_ORANGE, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.BUILDING),
    SILVER_CASING("silver_casing", "Silver Casing", null,
            MapColor.QUARTZ, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.BUILDING),
    BRONZE_BLOCK("bronze_block", "Bronze Block", null,
            MapColor.COLOR_ORANGE, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    BRASS_BLOCK("brass_block", "Brass Block", null,
            MapColor.GOLD, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ELECTRUM_BLOCK("electrum_block", "Electrum Block", null,
            MapColor.GOLD, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    CUPRONICKEL_BLOCK("cupronickel_block", "Cupronickel Block", null,
            MapColor.TERRACOTTA_ORANGE, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    INVAR_BLOCK("invar_block", "Invar Block", null,
            MapColor.COLOR_LIGHT_GRAY, 4.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),

    DEEPSLATE_CHROMITE_ORE("deepslate_chromite_ore", "Deepslate Chromite Ore", "Iron Chromium Tetraoxide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_RUBY_ORE("deepslate_ruby_ore", "Deepslate Ruby Ore", null,
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_SAPPHIRE_ORE("deepslate_sapphire_ore", "Deepslate Sapphire Ore", null,
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_BAUXITE_ORE("deepslate_bauxite_ore", "Deepslate Bauxite Ore", "Aluminum Hydroxide",
            MapColor.DEEPSLATE, 4.0F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_BASTNASITE_ORE("deepslate_bastnasite_ore", "Deepslate Bastnäsite Ore", "Lanthanum Fluorocarbonate",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_MONAZITE_ORE("deepslate_monazite_ore", "Deepslate Monazite Ore", "Neodynium Phosphate",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_WOLFRAMITE_ORE("deepslate_wolframite_ore", "Deepslate Wolframite Ore", "Iron Tungstate",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_GALENA_ORE("deepslate_galena_ore", "Deepslate Galena Ore", "Lead Sulfide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_SPHALERITE_ORE("deepslate_sphalerite_ore", "Deepslate Sphalerite Ore", "Zinc Sulfide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_PITCHBLENDE_ORE("deepslate_pitchblende_ore", "Deepslate Pitchblende Ore", "Uranium Dioxide",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_CASSITERITE_ORE("deepslate_cassiterite_ore", "Deepslate Cassiterite Ore", "Tin Oxide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_CHALCOPYRITE_ORE("deepslate_chalcopyrite_ore", "Deepslate Chalcopyrite Ore", "Copper Iron Sulfide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_RUTILE_ORE("deepslate_rutile_ore", "Deepslate Rutile Ore", "Titanium Dioxide",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_ILMENITE_ORE("deepslate_ilmenite_ore", "Deepslate Ilmenite Ore", "Iron Titanium Oxide",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_ACANTHITE_ORE("deepslate_acanthite_ore", "Deepslate Acanthite Ore", "Silver Sulfide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_ERYTHRITE_ORE("deepslate_erythrite_ore", "Deepslate Erythrite Ore", "Cobalt Diarsenate",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_PENTLANDITE_ORE("deepslate_pentlandite_ore", "Deepslate Pentlandite Ore", "Nickel Sulfide / Iron Sulfide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_APATITE_ORE("deepslate_apatite_ore", "Deepslate Apatite Ore", "Calcium Phosphate",
            MapColor.DEEPSLATE, 3.5F, 3.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    DEEPSLATE_SPODUMENE_ORE("deepslate_spodumene_ore", "Deepslate Spodumene Ore", "Lithium Aluminum Silicate",
            MapColor.DEEPSLATE, 4.0F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_CRYOLITE_ORE("deepslate_cryolite_ore", "Deepslate Cryolite Ore", "Sodium Hexafluoroaluminate",
            MapColor.DEEPSLATE, 4.0F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_FLUORITE_ORE("deepslate_fluorite_ore", "Deepslate Fluorite Ore", "Calcium Fluoride",
            MapColor.DEEPSLATE, 3.5F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES);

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
