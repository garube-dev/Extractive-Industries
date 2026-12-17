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
    BASTNASITE(ModMineralBlocks.BASTNASITE_ORE, ModMineralBlocks.DEEPSLATE_BASTNASITE_ORE, ModItems.RAW_BASTNASITE, null, ModItems.PULVERIZED_BASTNASITE,
            "lanthanum", "cerium", "praseodymium", "gadolinium"),
    BAUXITE(ModMineralBlocks.BAUXITE_ORE, ModMineralBlocks.DEEPSLATE_BAUXITE_ORE, ModItems.RAW_BAUXITE, null, ModItems.PULVERIZED_BAUXITE,
            "aluminum", "gallium"),
    CASSITERITE(ModMineralBlocks.CASSITERITE_ORE, ModMineralBlocks.DEEPSLATE_CASSITERITE_ORE, ModItems.RAW_CASSITERITE, null, ModItems.PULVERIZED_CASSITERITE, "tin"),
    GALENA(ModMineralBlocks.GALENA_ORE, ModMineralBlocks.DEEPSLATE_GALENA_ORE, ModItems.RAW_GALENA, null, ModItems.PULVERIZED_GALENA, "lead"),
    MONAZITE(ModMineralBlocks.MONAZITE_ORE, ModMineralBlocks.DEEPSLATE_MONAZITE_ORE, ModItems.RAW_MONAZITE, null, ModItems.PULVERIZED_MONAZITE,
            "neodynium", "neodymium", "cerium", "dysprosium", "erbium", "europium", "gadolinium", "holmium",
            "lanthanum", "lutetium", "praseodymium", "promethium", "samarium", "scandium", "terbium", "thorium", "thulium", "ytterbium"),
    PITCHBLENDE(ModMineralBlocks.PITCHBLENDE_ORE, ModMineralBlocks.DEEPSLATE_PITCHBLENDE_ORE, ModItems.RAW_PITCHBLENDE, null, ModItems.PULVERIZED_PITCHBLENDE,
            "uranium", "radium", "polonium"),
    SPHALERITE(ModMineralBlocks.SPHALERITE_ORE, ModMineralBlocks.DEEPSLATE_SPHALERITE_ORE, ModItems.RAW_SPHALERITE, null, ModItems.PULVERIZED_SPHALERITE, "zinc"),
    WOLFRAMITE(ModMineralBlocks.WOLFRAMITE_ORE, ModMineralBlocks.DEEPSLATE_WOLFRAMITE_ORE, ModItems.RAW_WOLFRAMITE, null, ModItems.PULVERIZED_WOLFRAMITE, "tungsten", "iron"),
    CHALCOPYRITE(ModMineralBlocks.CHALCOPYRITE_ORE, ModMineralBlocks.DEEPSLATE_CHALCOPYRITE_ORE, ModItems.RAW_CHALCOPYRITE, null, ModItems.PULVERIZED_CHALCOPYRITE, "copper", "iron"),
    RUTILE(ModMineralBlocks.RUTILE_ORE, ModMineralBlocks.DEEPSLATE_RUTILE_ORE, ModItems.RAW_RUTILE, null, ModItems.PULVERIZED_RUTILE, "titanium"),
    ILMENITE(ModMineralBlocks.ILMENITE_ORE, ModMineralBlocks.DEEPSLATE_ILMENITE_ORE, ModItems.RAW_ILMENITE, null, ModItems.PULVERIZED_ILMENITE, "titanium", "iron"),
    CHROMITE(ModMineralBlocks.CHROMITE_ORE, ModMineralBlocks.DEEPSLATE_CHROMITE_ORE, ModItems.RAW_CHROMITE, null, ModItems.PULVERIZED_CHROMITE, "chromium", "iron"),
    ACANTHITE(ModMineralBlocks.ACANTHITE_ORE, ModMineralBlocks.DEEPSLATE_ACANTHITE_ORE, ModItems.RAW_ACANTHITE, null, ModItems.PULVERIZED_ACANTHITE, "silver"),
    ERYTHRITE(ModMineralBlocks.ERYTHRITE_ORE, ModMineralBlocks.DEEPSLATE_ERYTHRITE_ORE, ModItems.RAW_ERYTHRITE, null, ModItems.PULVERIZED_ERYTHRITE, "cobalt", "arsenic"),
    PENTLANDITE(ModMineralBlocks.PENTLANDITE_ORE, ModMineralBlocks.DEEPSLATE_PENTLANDITE_ORE, ModItems.RAW_PENTLANDITE, null, ModItems.PULVERIZED_PENTLANDITE, "nickel", "iron"),
    APATITE(ModMineralBlocks.APATITE_ORE, ModMineralBlocks.DEEPSLATE_APATITE_ORE, ModItems.RAW_APATITE, null, ModItems.PULVERIZED_APATITE, "calcium", "phosphate", "phosphorus"),
    SPODUMENE(ModMineralBlocks.SPODUMENE_ORE, ModMineralBlocks.DEEPSLATE_SPODUMENE_ORE, ModItems.RAW_SPODUMENE, null, ModItems.PULVERIZED_SPODUMENE, "lithium", "aluminum", "silicate"),
    CRYOLITE(ModMineralBlocks.CRYOLITE_ORE, ModMineralBlocks.DEEPSLATE_CRYOLITE_ORE, ModItems.RAW_CRYOLITE, null, ModItems.PULVERIZED_CRYOLITE, "sodium", "fluoride", "aluminum"),
    SAPPHIRE(ModMineralBlocks.SAPPHIRE_ORE, ModMineralBlocks.DEEPSLATE_SAPPHIRE_ORE, null, ModItems.SAPPHIRE, null, "sapphire"),
    RUBY(ModMineralBlocks.RUBY_ORE, ModMineralBlocks.DEEPSLATE_RUBY_ORE, null, ModItems.RUBY, null, "ruby"),
    FLUORITE(ModMineralBlocks.FLUORITE_ORE, ModMineralBlocks.DEEPSLATE_FLUORITE_ORE, null, ModItems.FLUORITE_GEM, ModItems.PULVERIZED_FLUORITE, "calcium", "fluoride", "fluorine"),

    PLATINUM(ModMineralBlocks.PLATINUM_ORE, ModMineralBlocks.DEEPSLATE_PLATINUM_ORE, ModItems.RAW_PLATINUM, null, ModItems.PULVERIZED_PLATINUM, "platinum"),
    ARGENTITE(ModMineralBlocks.ARGENTITE_ORE, ModMineralBlocks.DEEPSLATE_ARGENTITE_ORE, ModItems.RAW_ARGENTITE, null, ModItems.PULVERIZED_ARGENTITE, "silver"),
    STIBNITE(ModMineralBlocks.STIBNITE_ORE, ModMineralBlocks.DEEPSLATE_STIBNITE_ORE, ModItems.RAW_STIBNITE, null, ModItems.PULVERIZED_STIBNITE, "antimony"),
    ARSENOPYRITE(ModMineralBlocks.ARSENOPYRITE_ORE, ModMineralBlocks.DEEPSLATE_ARSENOPYRITE_ORE, ModItems.RAW_ARSENOPYRITE, null, ModItems.PULVERIZED_ARSENOPYRITE, "arsenic", "iron"),
    BISMUTHINITE(ModMineralBlocks.BISMUTHINITE_ORE, ModMineralBlocks.DEEPSLATE_BISMUTHINITE_ORE, ModItems.RAW_BISMUTHINITE, null, ModItems.PULVERIZED_BISMUTHINITE, "bismuth"),
    GREENOCKITE(ModMineralBlocks.GREENOCKITE_ORE, ModMineralBlocks.DEEPSLATE_GREENOCKITE_ORE, ModItems.RAW_GREENOCKITE, null, ModItems.PULVERIZED_GREENOCKITE, "cadmium"),
    COBALTITE(ModMineralBlocks.COBALTITE_ORE, ModMineralBlocks.DEEPSLATE_COBALTITE_ORE, ModItems.RAW_COBALTITE, null, ModItems.PULVERIZED_COBALTITE, "cobalt", "arsenic"),
    GERMANITE(ModMineralBlocks.GERMANITE_ORE, ModMineralBlocks.DEEPSLATE_GERMANITE_ORE, ModItems.RAW_GERMANITE, null, ModItems.PULVERIZED_GERMANITE, "germanium", "copper", "iron"),
    INDITE(ModMineralBlocks.INDITE_ORE, ModMineralBlocks.DEEPSLATE_INDITE_ORE, ModItems.RAW_INDITE, null, ModItems.PULVERIZED_INDITE, "indium", "iron"),
    OSMIRIDIUM(ModMineralBlocks.OSMIRIDIUM_ORE, ModMineralBlocks.DEEPSLATE_OSMIRIDIUM_ORE, ModItems.RAW_OSMIRIDIUM, null, ModItems.PULVERIZED_OSMIRIDIUM, "iridium", "osmium"),
    CINNABAR(ModMineralBlocks.CINNABAR_ORE, ModMineralBlocks.DEEPSLATE_CINNABAR_ORE, ModItems.RAW_CINNABAR, null, ModItems.PULVERIZED_CINNABAR, "mercury"),
    MOLYBDENITE(ModMineralBlocks.MOLYBDENITE_ORE, ModMineralBlocks.DEEPSLATE_MOLYBDENITE_ORE, ModItems.RAW_MOLYBDENITE, null, ModItems.PULVERIZED_MOLYBDENITE, "molybdenum"),
    BRAGGITE(ModMineralBlocks.BRAGGITE_ORE, ModMineralBlocks.DEEPSLATE_BRAGGITE_ORE, ModItems.RAW_BRAGGITE, null, ModItems.PULVERIZED_BRAGGITE, "palladium", "platinum", "nickel"),
    SPERRYLITE(ModMineralBlocks.SPERRYLITE_ORE, ModMineralBlocks.DEEPSLATE_SPERRYLITE_ORE, ModItems.RAW_SPERRYLITE, null, ModItems.PULVERIZED_SPERRYLITE, "platinum", "arsenic"),
    RHENIITE(ModMineralBlocks.RHENIITE_ORE, ModMineralBlocks.DEEPSLATE_RHENIITE_ORE, ModItems.RAW_RHENIITE, null, ModItems.PULVERIZED_RHENIITE, "rhenium"),
    BOWIEITE(ModMineralBlocks.BOWIEITE_ORE, ModMineralBlocks.DEEPSLATE_BOWIEITE_ORE, ModItems.RAW_BOWIEITE, null, ModItems.PULVERIZED_BOWIEITE, "rhodium", "iridium", "platinum"),
    LAURITE(ModMineralBlocks.LAURITE_ORE, ModMineralBlocks.DEEPSLATE_LAURITE_ORE, ModItems.RAW_LAURITE, null, ModItems.PULVERIZED_LAURITE, "ruthenium"),
    CLAUSTHALITE(ModMineralBlocks.CLAUSTHALITE_ORE, ModMineralBlocks.DEEPSLATE_CLAUSTHALITE_ORE, ModItems.RAW_CLAUSTHALITE, null, ModItems.PULVERIZED_CLAUSTHALITE, "selenium", "lead"),
    CALAVERITE(ModMineralBlocks.CALAVERITE_ORE, ModMineralBlocks.DEEPSLATE_CALAVERITE_ORE, ModItems.RAW_CALAVERITE, null, ModItems.PULVERIZED_CALAVERITE, "tellurium", "gold"),
    LORANDITE(ModMineralBlocks.LORANDITE_ORE, ModMineralBlocks.DEEPSLATE_LORANDITE_ORE, ModItems.RAW_LORANDITE, null, ModItems.PULVERIZED_LORANDITE, "thallium", "arsenic"),
    LOPARITE(ModMineralBlocks.LOPARITE_ORE, ModMineralBlocks.DEEPSLATE_LOPARITE_ORE, ModItems.RAW_LOPARITE, null, ModItems.PULVERIZED_LOPARITE, "cerium", "sodium", "calcium", "titanium", "niobium"),
    ZIRCON(ModMineralBlocks.ZIRCON_ORE, ModMineralBlocks.DEEPSLATE_ZIRCON_ORE, ModItems.RAW_ZIRCON, null, ModItems.PULVERIZED_ZIRCON, "zirconium", "hafnium", "silicon"),
    PYROLUSITE(ModMineralBlocks.PYROLUSITE_ORE, ModMineralBlocks.DEEPSLATE_PYROLUSITE_ORE, ModItems.RAW_PYROLUSITE, null, ModItems.PULVERIZED_PYROLUSITE, "manganese"),
    COLUMBITE(ModMineralBlocks.COLUMBITE_ORE, ModMineralBlocks.DEEPSLATE_COLUMBITE_ORE, ModItems.RAW_COLUMBITE, null, ModItems.PULVERIZED_COLUMBITE, "niobium", "iron", "manganese"),
    TANTALITE(ModMineralBlocks.TANTALITE_ORE, ModMineralBlocks.DEEPSLATE_TANTALITE_ORE, ModItems.RAW_TANTALITE, null, ModItems.PULVERIZED_TANTALITE, "tantalum", "iron", "manganese"),
    URANINITE(ModMineralBlocks.URANINITE_ORE, ModMineralBlocks.DEEPSLATE_URANINITE_ORE, ModItems.RAW_URANINITE, null, ModItems.PULVERIZED_URANINITE, "uranium"),
    VANADINITE(ModMineralBlocks.VANADINITE_ORE, ModMineralBlocks.DEEPSLATE_VANADINITE_ORE, ModItems.RAW_VANADINITE, null, ModItems.PULVERIZED_VANADINITE, "vanadium", "lead", "chlorine"),
    WITHERITE(ModMineralBlocks.WITHERITE_ORE, ModMineralBlocks.DEEPSLATE_WITHERITE_ORE, ModItems.RAW_WITHERITE, null, ModItems.PULVERIZED_WITHERITE, "barium"),
    SIDERITE(ModMineralBlocks.SIDERITE_ORE, ModMineralBlocks.DEEPSLATE_SIDERITE_ORE, ModItems.RAW_SIDERITE, null, ModItems.PULVERIZED_SIDERITE, "iron"),
    MAGNESITE(ModMineralBlocks.MAGNESITE_ORE, ModMineralBlocks.DEEPSLATE_MAGNESITE_ORE, ModItems.RAW_MAGNESITE, null, ModItems.PULVERIZED_MAGNESITE, "magnesium"),
    SAMARSKITE(ModMineralBlocks.SAMARSKITE_ORE, ModMineralBlocks.DEEPSLATE_SAMARSKITE_ORE, ModItems.RAW_SAMARSKITE, null, ModItems.PULVERIZED_SAMARSKITE,
            "samarium", "yttrium", "cerium", "uranium", "iron", "niobium", "tantalum", "titanium"),
    XENOTIME(ModMineralBlocks.XENOTIME_ORE, ModMineralBlocks.DEEPSLATE_XENOTIME_ORE, ModItems.RAW_XENOTIME, null, ModItems.PULVERIZED_XENOTIME, "yttrium", "phosphorus"),
    BERYL(ModMineralBlocks.BERYL_ORE, ModMineralBlocks.DEEPSLATE_BERYL_ORE, ModItems.RAW_BERYL, null, ModItems.PULVERIZED_BERYL, "beryllium", "aluminum", "silicon"),
    BERTRANDITE(ModMineralBlocks.BERTRANDITE_ORE, ModMineralBlocks.DEEPSLATE_BERTRANDITE_ORE, ModItems.RAW_BERTRANDITE, null, ModItems.PULVERIZED_BERTRANDITE, "beryllium", "silicon"),
    POLLUCITE(ModMineralBlocks.POLLUCITE_ORE, ModMineralBlocks.DEEPSLATE_POLLUCITE_ORE, ModItems.RAW_POLLUCITE, null, ModItems.PULVERIZED_POLLUCITE, "cesium", "rubidium", "sodium", "aluminum", "silicon"),
    PETALITE(ModMineralBlocks.PETALITE_ORE, ModMineralBlocks.DEEPSLATE_PETALITE_ORE, ModItems.RAW_PETALITE, null, ModItems.PULVERIZED_PETALITE, "lithium", "aluminum", "silicon"),
    LEPIDOLITE(ModMineralBlocks.LEPIDOLITE_ORE, ModMineralBlocks.DEEPSLATE_LEPIDOLITE_ORE, ModItems.RAW_LEPIDOLITE, null, ModItems.PULVERIZED_LEPIDOLITE,
            "lithium", "rubidium", "potassium", "aluminum", "silicon", "fluorine"),
    BADDELEYITE(ModMineralBlocks.BADDELEYITE_ORE, ModMineralBlocks.DEEPSLATE_BADDELEYITE_ORE, ModItems.RAW_BADDELEYITE, null, ModItems.PULVERIZED_BADDELEYITE, "zirconium"),
    COLEMANITE(ModMineralBlocks.COLEMANITE_ORE, ModMineralBlocks.DEEPSLATE_COLEMANITE_ORE, ModItems.RAW_COLEMANITE, null, ModItems.PULVERIZED_COLEMANITE, "boron", "calcium"),
    ULEXITE(ModMineralBlocks.ULEXITE_ORE, ModMineralBlocks.DEEPSLATE_ULEXITE_ORE, ModItems.RAW_ULEXITE, null, ModItems.PULVERIZED_ULEXITE, "boron", "sodium", "calcium"),
    BARITE(ModMineralBlocks.BARITE_ORE, ModMineralBlocks.DEEPSLATE_BARITE_ORE, ModItems.RAW_BARITE, null, ModItems.PULVERIZED_BARITE, "barium", "sulfur"),
    ANHYDRITE(ModMineralBlocks.ANHYDRITE_ORE, ModMineralBlocks.DEEPSLATE_ANHYDRITE_ORE, ModItems.RAW_ANHYDRITE, null, ModItems.PULVERIZED_ANHYDRITE, "calcium", "sulfur"),
    CELESTITE(ModMineralBlocks.CELESTITE_ORE, ModMineralBlocks.DEEPSLATE_CELESTITE_ORE, ModItems.RAW_CELESTITE, null, ModItems.PULVERIZED_CELESTITE, "strontium", "sulfur"),
    CARNALLITE(ModMineralBlocks.CARNALLITE_ORE, ModMineralBlocks.DEEPSLATE_CARNALLITE_ORE, ModItems.RAW_CARNALLITE, null, ModItems.PULVERIZED_CARNALLITE,
            "potassium", "magnesium", "chlorine", "bromine"),
    SYLVITE(ModMineralBlocks.SYLVITE_ORE, ModMineralBlocks.DEEPSLATE_SYLVITE_ORE, ModItems.RAW_SYLVITE, null, ModItems.PULVERIZED_SYLVITE, "potassium", "chlorine"),
    LAUTARITE(ModMineralBlocks.LAUTARITE_ORE, ModMineralBlocks.DEEPSLATE_LAUTARITE_ORE, ModItems.RAW_LAUTARITE, null, ModItems.PULVERIZED_LAUTARITE, "iodine", "calcium"),
    DIETZEITE(ModMineralBlocks.DIETZEITE_ORE, ModMineralBlocks.DEEPSLATE_DIETZEITE_ORE, ModItems.RAW_DIETZEITE, null, ModItems.PULVERIZED_DIETZEITE, "iodine", "calcium", "chromium"),
    ZABUYITE(ModMineralBlocks.ZABUYITE_ORE, ModMineralBlocks.DEEPSLATE_ZABUYITE_ORE, ModItems.RAW_ZABUYITE, null, ModItems.PULVERIZED_ZABUYITE, "lithium"),
    TRONA(ModMineralBlocks.TRONA_ORE, ModMineralBlocks.DEEPSLATE_TRONA_ORE, ModItems.RAW_TRONA, null, ModItems.PULVERIZED_TRONA, "sodium"),
    GADOLINITE(ModMineralBlocks.GADOLINITE_ORE, ModMineralBlocks.DEEPSLATE_GADOLINITE_ORE, ModItems.RAW_GADOLINITE, null, ModItems.PULVERIZED_GADOLINITE,
            "yttrium", "beryllium", "iron", "silicon", "gadolinium");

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
