package com.garube.extractiveindustries.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * Links each mineral ore across its Ore Block, Raw Ore or Gemstone, and Pulverized Ore variants
 * along with its common resource tag suffixes ({@code c:ores/*}, {@code c:raw_materials/*}, {@code c:gems/*}, {@code c:dusts/*}).
 */
public enum ModMineralOres {
    BASTNASITE(ModMineralBlocks.BASTNASITE_ORE, ModMineralBlocks.DEEPSLATE_BASTNASITE_ORE, ModItems.RAW_BASTNASITE, null, ModItems.PULVERIZED_BASTNASITE, "lanthanum"),
    BAUXITE(ModMineralBlocks.BAUXITE_ORE, ModMineralBlocks.DEEPSLATE_BAUXITE_ORE, ModItems.RAW_BAUXITE, null, ModItems.PULVERIZED_BAUXITE, "aluminum"),
    CASSITERITE(ModMineralBlocks.CASSITERITE_ORE, ModMineralBlocks.DEEPSLATE_CASSITERITE_ORE, ModItems.RAW_CASSITERITE, null, ModItems.PULVERIZED_CASSITERITE, "tin"),
    GALENA(ModMineralBlocks.GALENA_ORE, ModMineralBlocks.DEEPSLATE_GALENA_ORE, ModItems.RAW_GALENA, null, ModItems.PULVERIZED_GALENA, "lead"),
    MONAZITE(ModMineralBlocks.MONAZITE_ORE, ModMineralBlocks.DEEPSLATE_MONAZITE_ORE, ModItems.RAW_MONAZITE, null, ModItems.PULVERIZED_MONAZITE, "neodynium"),
    PITCHBLENDE(ModMineralBlocks.PITCHBLENDE_ORE, ModMineralBlocks.DEEPSLATE_PITCHBLENDE_ORE, ModItems.RAW_PITCHBLENDE, null, ModItems.PULVERIZED_PITCHBLENDE, "uranium"),
    SPHALERITE(ModMineralBlocks.SPHALERITE_ORE, ModMineralBlocks.DEEPSLATE_SPHALERITE_ORE, ModItems.RAW_SPHALERITE, null, ModItems.PULVERIZED_SPHALERITE, "zinc"),
    WOLFRAMITE(ModMineralBlocks.WOLFRAMITE_ORE, ModMineralBlocks.DEEPSLATE_WOLFRAMITE_ORE, ModItems.RAW_WOLFRAMITE, null, ModItems.PULVERIZED_WOLFRAMITE, "tungsten", "iron"),
    CHALCOPYRITE(ModMineralBlocks.CHALCOPYRITE_ORE, ModMineralBlocks.DEEPSLATE_CHALCOPYRITE_ORE, ModItems.RAW_CHALCOPYRITE, null, ModItems.PULVERIZED_CHALCOPYRITE, "copper", "iron"),
    RUTILE(ModMineralBlocks.RUTILE_ORE, ModMineralBlocks.DEEPSLATE_RUTILE_ORE, ModItems.RAW_RUTILE, null, ModItems.PULVERIZED_RUTILE, "titanium"),
    ILMENITE(ModMineralBlocks.ILMENITE_ORE, ModMineralBlocks.DEEPSLATE_ILMENITE_ORE, ModItems.RAW_ILMENITE, null, ModItems.PULVERIZED_ILMENITE, "titanium", "iron"),
    CHROMITE(ModMineralBlocks.CHROMITE_ORE, ModMineralBlocks.DEEPSLATE_CHROMITE_ORE, ModItems.RAW_CHROMITE, null, ModItems.PULVERIZED_CHROMITE, "chromium", "iron"),
    ACANTHITE(ModMineralBlocks.ACANTHITE_ORE, ModMineralBlocks.DEEPSLATE_ACANTHITE_ORE, ModItems.RAW_ACANTHITE, null, ModItems.PULVERIZED_ACANTHITE, "silver"),
    ERYTHRITE(ModMineralBlocks.ERYTHRITE_ORE, ModMineralBlocks.DEEPSLATE_ERYTHRITE_ORE, ModItems.RAW_ERYTHRITE, null, ModItems.PULVERIZED_ERYTHRITE, "cobalt", "arsenic"),
    PENTLANDITE(ModMineralBlocks.PENTLANDITE_ORE, ModMineralBlocks.DEEPSLATE_PENTLANDITE_ORE, ModItems.RAW_PENTLANDITE, null, ModItems.PULVERIZED_PENTLANDITE, "nickel", "iron"),
    APATITE(ModMineralBlocks.APATITE_ORE, ModMineralBlocks.DEEPSLATE_APATITE_ORE, ModItems.RAW_APATITE, null, ModItems.PULVERIZED_APATITE, "calcium", "phosphate"),
    SPODUMENE(ModMineralBlocks.SPODUMENE_ORE, ModMineralBlocks.DEEPSLATE_SPODUMENE_ORE, ModItems.RAW_SPODUMENE, null, ModItems.PULVERIZED_SPODUMENE, "lithium", "aluminum", "silicate"),
    CRYOLITE(ModMineralBlocks.CRYOLITE_ORE, ModMineralBlocks.DEEPSLATE_CRYOLITE_ORE, ModItems.RAW_CRYOLITE, null, ModItems.PULVERIZED_CRYOLITE, "sodium", "fluoride", "aluminum"),
    SAPPHIRE(ModMineralBlocks.SAPPHIRE_ORE, ModMineralBlocks.DEEPSLATE_SAPPHIRE_ORE, null, ModItems.SAPPHIRE, null, "sapphire"),
    RUBY(ModMineralBlocks.RUBY_ORE, ModMineralBlocks.DEEPSLATE_RUBY_ORE, null, ModItems.RUBY, null, "ruby"),
    FLUORITE(ModMineralBlocks.FLUORITE_ORE, ModMineralBlocks.DEEPSLATE_FLUORITE_ORE, null, ModItems.FLUORITE_GEM, ModItems.PULVERIZED_FLUORITE, "calcium", "fluoride");

    private final ModMineralBlocks oreBlock;
    private final ModMineralBlocks deepslateOreBlock;
    private final @Nullable Supplier<Item> rawItem;
    private final @Nullable Supplier<Item> gemItem;
    private final @Nullable Supplier<Item> pulverizedItem;
    private final List<String> metalTags;

    ModMineralOres(
            ModMineralBlocks oreBlock,
            ModMineralBlocks deepslateOreBlock,
            @Nullable Supplier<Item> rawItem,
            @Nullable Supplier<Item> gemItem,
            @Nullable Supplier<Item> pulverizedItem,
            String... metalTags
    ) {
        this.oreBlock = oreBlock;
        this.deepslateOreBlock = deepslateOreBlock;
        this.rawItem = rawItem;
        this.gemItem = gemItem;
        this.pulverizedItem = pulverizedItem;
        this.metalTags = List.of(metalTags);
    }

    public ModMineralBlocks oreBlock() {
        return oreBlock;
    }

    public ModMineralBlocks deepslateOreBlock() {
        return deepslateOreBlock;
    }

    public @Nullable Item rawItem() {
        return rawItem != null ? rawItem.get() : null;
    }

    public @Nullable Item gemItem() {
        return gemItem != null ? gemItem.get() : null;
    }

    public @Nullable Item pulverizedItem() {
        return pulverizedItem != null ? pulverizedItem.get() : null;
    }

    public List<String> metalTags() {
        return metalTags;
    }
}
