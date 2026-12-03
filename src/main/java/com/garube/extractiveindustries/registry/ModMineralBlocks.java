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
    PHOSPHORATE("phosphorate", "Apatite Ore", "Calcium Phosphate",
            MapColor.SAND, 2.0F, 3.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    GYPSUM("gypsum", "Gypsum Block", "Calcium Sulfate",
            MapColor.QUARTZ, 1.5F, 3.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ALKALI_SALT("alkali_salt", "Alkali Salt Block", null,
            MapColor.TERRACOTTA_WHITE, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    LIMESTONE("limestone", "Limestone Block", "Calcium Carbonate",
            MapColor.SAND, 1.5F, 6.0F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    POTASH("potash", "Potash Block", "Potassium Carbonate",
            MapColor.TERRACOTTA_PINK, 0.9F, 1.8F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    SODA_ASH("soda_ash", "Soda Ash Block", "Sodium Carbonate",
            MapColor.QUARTZ, 0.8F, 1.5F, SoundType.SAND, false,
            BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    CHROMITE_ORE("chromite_ore", "Chromite Ore", "Iron Chromium Tetraoxide",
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
    BASTNASITE_ORE("bastnasite_ore", "Bastnäsite Ore", "Lanthanum Fluorocarbonate",
            MapColor.GOLD, 3.0F, 4.5F, SoundType.STONE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    MONAZITE_ORE("monazite_ore", "Monazite Ore", "Neodymium Phosphate",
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
    GYPSUM_ORE("gypsum_ore", "Gypsum Ore", "Calcium Sulfate",
            MapColor.QUARTZ, 1.5F, 3.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    KAOLINITE("kaolinite", "Kaolinite Ore", "Aluminum Silicate",
            MapColor.TERRACOTTA_WHITE, 1.5F, 3.0F, SoundType.STONE, false,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_SHOVEL, ModTags.Blocks.ORES),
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
    TIN_BLOCK("tin_block", "Tin Block", null,
            MapColor.METAL, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    BRONZE_BLOCK("bronze_block", "Bronze Block", null,
            MapColor.COLOR_ORANGE, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    BRASS_BLOCK("brass_block", "Brass Block", null,
            MapColor.GOLD, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ZINC_BLOCK("zinc_block", "Zinc Block", null,
            MapColor.COLOR_LIGHT_GRAY, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    LEAD_BLOCK("lead_block", "Lead Block", null,
            MapColor.DEEPSLATE, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ALUMINUM_BLOCK("aluminum_block", "Aluminum Block", null,
            MapColor.SNOW, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    NEODYNIUM_BLOCK("neodynium_block", "Neodynium Block", null,
            MapColor.COLOR_LIGHT_GRAY, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    SILVER_BLOCK("silver_block", "Silver Block", null,
            MapColor.QUARTZ, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    ARSENIC_BLOCK("arsenic_block", "Arsenic Block", null,
            MapColor.DEEPSLATE, 3.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    CHROMIUM_BLOCK("chromium_block", "Chromium Block", null,
            MapColor.SNOW, 4.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    COBALT_BLOCK("cobalt_block", "Cobalt Block", null,
            MapColor.COLOR_BLUE, 4.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    LANTHANUM_BLOCK("lanthanum_block", "Lanthanum Block", null,
            MapColor.GOLD, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    NICKEL_BLOCK("nickel_block", "Nickel Block", null,
            MapColor.TERRACOTTA_YELLOW, 3.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    TITANIUM_BLOCK("titanium_block", "Titanium Block", null,
            MapColor.COLOR_LIGHT_GRAY, 5.0F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    TUNGSTEN_BLOCK("tungsten_block", "Tungsten Block", null,
            MapColor.DEEPSLATE, 5.5F, 8.0F, SoundType.NETHERITE_BLOCK, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    URANIUM_BLOCK("uranium_block", "Uranium Block", null,
            MapColor.COLOR_GREEN, 4.5F, 6.0F, SoundType.METAL, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    FLUORITE_ORE("fluorite_ore", "Fluorite Ore", "Calcium Fluoride",
            MapColor.COLOR_PURPLE, 2.0F, 4.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    FLUORITE_BLOCK("fluorite_block", "Fluorite Block", "Calcium Fluoride",
            MapColor.COLOR_PURPLE, 2.0F, 4.0F, SoundType.CALCITE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    HALITE("halite", "Halite", "Sodium Chloride",
            MapColor.SNOW, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    SYLVITE_BLOCK("sylvite_block", "Sylvite Block", "Potassium Chloride",
            MapColor.TERRACOTTA_ORANGE, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),
    LITHIUM_SALT_BLOCK("lithium_salt_block", "Lithium Salt Block", "Lithium Chloride",
            MapColor.SNOW, 1.0F, 2.0F, SoundType.CALCITE, false,
            BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.STORAGE_BLOCKS, ModTags.Blocks.BUILDING),

    DEEPSLATE_PHOSPHORATE("deepslate_phosphorate", "Deepslate Apatite Ore", "Calcium Phosphate",
            MapColor.DEEPSLATE, 3.5F, 3.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    DEEPSLATE_CHROMITE_ORE("deepslate_chromite_ore", "Deepslate Chromite Ore", "Iron Chromium Tetraoxide",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_CORUNDUM_RUBY_ORE("deepslate_corundum_ruby_ore", "Deepslate Corundum Ruby Ore", "Aluminum Oxide",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_CORUNDUM_SAPPHIRE_ORE("deepslate_corundum_sapphire_ore", "Deepslate Corundum Sapphire Ore", "Aluminum Oxide",
            MapColor.DEEPSLATE, 5.0F, 5.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_BAUXITE_ORE("deepslate_bauxite_ore", "Deepslate Bauxite Ore", "Aluminum Hydroxide",
            MapColor.DEEPSLATE, 4.0F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_QUARTZ_ORE("deepslate_quartz_ore", "Deepslate Quartz Ore", "Silicon Dioxide",
            MapColor.DEEPSLATE, 4.5F, 4.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_BASTNASITE_ORE("deepslate_bastnasite_ore", "Deepslate Bastnäsite Ore", "Lanthanum Fluorocarbonate",
            MapColor.DEEPSLATE, 4.5F, 4.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL, ModTags.Blocks.ORES),
    DEEPSLATE_MONAZITE_ORE("deepslate_monazite_ore", "Deepslate Monazite Ore", "Neodymium Phosphate",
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
    DEEPSLATE_GYPSUM_ORE("deepslate_gypsum_ore", "Deepslate Gypsum Ore", "Calcium Sulfate",
            MapColor.DEEPSLATE, 3.0F, 3.0F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
    DEEPSLATE_KAOLINITE("deepslate_kaolinite", "Deepslate Kaolinite Ore", "Aluminum Silicate",
            MapColor.DEEPSLATE, 3.0F, 3.5F, SoundType.DEEPSLATE, true,
            BlockTags.MINEABLE_WITH_PICKAXE, ModTags.Blocks.ORES),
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
