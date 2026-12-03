package com.garube.extractiveindustries.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;

/**
 * Links each of the 15 mineral ores across its Ore Block, Raw Ore, and Pulverized Ore variants
 * along with its common metal tag suffixes ({@code c:ores/*}, {@code c:raw_materials/*}, {@code c:dusts/*}).
 */
public enum ModMineralOres {
    BASTNASITE(ModMineralBlocks.BASTNASITE_ORE, ModItems.RAW_BASTNASITE, ModItems.PULVERIZED_BASTNASITE, "lanthanum"),
    BAUXITE(ModMineralBlocks.BAUXITE_ORE, ModItems.RAW_BAUXITE, ModItems.PULVERIZED_BAUXITE, "aluminum"),
    CASSITERITE(ModMineralBlocks.CASSITERITE_ORE, ModItems.RAW_CASSITERITE, ModItems.PULVERIZED_CASSITERITE, "tin"),
    GALENA(ModMineralBlocks.GALENA_ORE, ModItems.RAW_GALENA, ModItems.PULVERIZED_GALENA, "lead"),
    MONAZITE(ModMineralBlocks.MONAZITE_ORE, ModItems.RAW_MONAZITE, ModItems.PULVERIZED_MONAZITE, "neodymium"),
    PITCHBLENDE(ModMineralBlocks.PITCHBLENDE_ORE, ModItems.RAW_PITCHBLENDE, ModItems.PULVERIZED_PITCHBLENDE, "uranium"),
    SPHALERITE(ModMineralBlocks.SPHALERITE_ORE, ModItems.RAW_SPHALERITE, ModItems.PULVERIZED_SPHALERITE, "zinc"),
    WOLFRAMITE(ModMineralBlocks.WOLFRAMITE_ORE, ModItems.RAW_WOLFRAMITE, ModItems.PULVERIZED_WOLFRAMITE, "tungsten", "iron"),
    CHALCOPYRITE(ModMineralBlocks.CHALCOPYRITE_ORE, ModItems.RAW_CHALCOPYRITE, ModItems.PULVERIZED_CHALCOPYRITE, "copper", "iron"),
    RUTILE(ModMineralBlocks.RUTILE_ORE, ModItems.RAW_RUTILE, ModItems.PULVERIZED_RUTILE, "titanium"),
    ILMENITE(ModMineralBlocks.ILMENITE_ORE, ModItems.RAW_ILMENITE, ModItems.PULVERIZED_ILMENITE, "titanium", "iron"),
    CHROMITE(ModMineralBlocks.CHROMITE_ORE, ModItems.RAW_CHROMITE, ModItems.PULVERIZED_CHROMITE, "chromium", "iron"),
    ACANTHITE(ModMineralBlocks.ACANTHITE_ORE, ModItems.RAW_ACANTHITE, ModItems.PULVERIZED_ACANTHITE, "silver"),
    ERYTHRITE(ModMineralBlocks.ERYTHRITE_ORE, ModItems.RAW_ERYTHRITE, ModItems.PULVERIZED_ERYTHRITE, "cobalt", "arsenic"),
    PENTLANDITE(ModMineralBlocks.PENTLANDITE_ORE, ModItems.RAW_PENTLANDITE, ModItems.PULVERIZED_PENTLANDITE, "nickel", "iron"),
    APATITE(ModMineralBlocks.APATITE_ORE, ModItems.RAW_APATITE, ModItems.PULVERIZED_APATITE, "calcium", "phosphate"),
    SPODUMENE(ModMineralBlocks.SPODUMENE_ORE, ModItems.RAW_SPODUMENE, ModItems.PULVERIZED_SPODUMENE, "lithium", "aluminum", "silicate"),
    CRYOLITE(ModMineralBlocks.CRYOLITE_ORE, ModItems.RAW_CRYOLITE, ModItems.PULVERIZED_CRYOLITE, "sodium", "fluoride", "aluminum"),
    LIMESTONE(ModMineralBlocks.LIMESTONE_ORE, ModItems.RAW_LIMESTONE, ModItems.PULVERIZED_LIMESTONE, "calcium", "carbonate"),
    HALITE(ModMineralBlocks.HALITE_ORE, ModItems.RAW_HALITE, ModItems.PULVERIZED_HALITE, "sodium", "chloride"),
    POTASH(ModMineralBlocks.POTASH_ORE, ModItems.RAW_POTASH, ModItems.PULVERIZED_POTASH, "potassium", "carbonate"),
    SYLVITE(ModMineralBlocks.SYLVITE_ORE, ModItems.RAW_SYLVITE, ModItems.PULVERIZED_SYLVITE, "potassium", "chloride"),
    GYPSUM(ModMineralBlocks.GYPSUM_ORE, ModItems.RAW_GYPSUM, ModItems.PULVERIZED_GYPSUM, "calcium", "sulfate");

    private final ModMineralBlocks oreBlock;
    private final Supplier<Item> rawItem;
    private final Supplier<Item> pulverizedItem;
    private final List<String> metalTags;

    ModMineralOres(
            ModMineralBlocks oreBlock,
            Supplier<Item> rawItem,
            Supplier<Item> pulverizedItem,
            String... metalTags
    ) {
        this.oreBlock = oreBlock;
        this.rawItem = rawItem;
        this.pulverizedItem = pulverizedItem;
        this.metalTags = List.of(metalTags);
    }

    public ModMineralBlocks oreBlock() {
        return oreBlock;
    }

    public Item rawItem() {
        return rawItem.get();
    }

    public Item pulverizedItem() {
        return pulverizedItem.get();
    }

    public List<String> metalTags() {
        return metalTags;
    }
}
