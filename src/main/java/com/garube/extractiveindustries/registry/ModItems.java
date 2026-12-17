package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType;
import com.garube.extractiveindustries.chemistry.ChemicalSaltItem;
import com.garube.extractiveindustries.fluid.SolutionBucketItem;
import com.garube.extractiveindustries.item.ExplosiveMinecartItem;
import com.garube.extractiveindustries.item.GuidebookItem;
import com.garube.extractiveindustries.item.HammerItem;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(ExtractiveIndustries.MODID);

    public static final DeferredItem<BucketItem> LIGHT_CRUDE_OIL_BUCKET =
            registerBucket("light_crude_oil_bucket", ModFluids.LIGHT_CRUDE_OIL);
    public static final DeferredItem<BucketItem> HEAVY_CRUDE_OIL_BUCKET =
            registerBucket("heavy_crude_oil_bucket", ModFluids.HEAVY_CRUDE_OIL);
    public static final DeferredItem<BucketItem> SOUR_CRUDE_OIL_BUCKET =
            registerBucket("sour_crude_oil_bucket", ModFluids.SOUR_CRUDE_OIL);
    public static final DeferredItem<BucketItem> BRINE_BUCKET =
            registerBucket("brine_bucket", ModFluids.BRINE);
    public static final DeferredItem<BucketItem> SOLUTION_BUCKET = ITEMS.register(
            "solution_bucket",
            () -> new SolutionBucketItem(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1))
    );
    public static final DeferredItem<ChemicalSaltItem> CHEMICAL_SALT = ITEMS.register(
            "chemical_salt",
            () -> new ChemicalSaltItem(new Item.Properties(), false)
    );
    public static final DeferredItem<ChemicalSaltItem> TINY_CHEMICAL_SALT = ITEMS.register(
            "tiny_chemical_salt",
            () -> new ChemicalSaltItem(new Item.Properties(), true)
    );
    public static final DeferredItem<GuidebookItem> GUIDEBOOK = ITEMS.register(
            "guidebook",
            () -> new GuidebookItem(new Item.Properties().stacksTo(1))
    );
    public static final DeferredItem<HammerItem> STONE_HAMMER = ITEMS.register(
            "stone_hammer",
            () -> new HammerItem(new Item.Properties().durability(64))
    );
    public static final DeferredItem<HammerItem> BRONZE_HAMMER = ITEMS.register(
            "bronze_hammer",
            () -> new HammerItem(new Item.Properties().durability(128))
    );
    public static final DeferredItem<HammerItem> IRON_HAMMER = ITEMS.register(
            "iron_hammer",
            () -> new HammerItem(new Item.Properties().durability(256))
    );
    public static final DeferredItem<HammerItem> STEEL_HAMMER = ITEMS.register(
            "steel_hammer",
            () -> new HammerItem(new Item.Properties().durability(512))
    );
    public static final List<DeferredItem<HammerItem>> HAMMERS = List.of(
            STONE_HAMMER,
            BRONZE_HAMMER,
            IRON_HAMMER,
            STEEL_HAMMER
    );
    public static final DeferredItem<BucketItem> ETHANOL_BUCKET =
            registerBucket("ethanol_bucket", ModFluids.ETHANOL);
    public static final DeferredItem<BucketItem> NITRIC_ACID_BUCKET =
            registerBucket("nitric_acid_bucket", ModFluids.NITRIC_ACID);
    public static final DeferredItem<BucketItem> SULFURIC_ACID_BUCKET =
            registerBucket("sulfuric_acid_bucket", ModFluids.SULFURIC_ACID);
    public static final DeferredItem<BucketItem> HYDROFLUORIC_ACID_BUCKET =
            registerBucket("hydrofluoric_acid_bucket", ModFluids.HYDROFLUORIC_ACID);
    public static final DeferredItem<BucketItem> HYDROCHLORIC_ACID_BUCKET =
            registerBucket("hydrochloric_acid_bucket", ModFluids.HYDROCHLORIC_ACID);
    public static final DeferredItem<BucketItem> NATURAL_GAS_BUCKET =
            registerBucket("natural_gas_bucket", ModFluids.NATURAL_GAS);
    public static final DeferredItem<BucketItem> HYDROGEN_BUCKET =
            registerBucket("hydrogen_bucket", ModFluids.HYDROGEN);
    public static final DeferredItem<BucketItem> HELIUM_BUCKET =
            registerBucket("helium_bucket", ModFluids.HELIUM);
    public static final DeferredItem<BucketItem> NITROGEN_BUCKET =
            registerBucket("nitrogen_bucket", ModFluids.NITROGEN);
    public static final DeferredItem<BucketItem> CARBON_MONOXIDE_BUCKET =
            registerBucket("carbon_monoxide_bucket", ModFluids.CARBON_MONOXIDE);
    public static final DeferredItem<BucketItem> AMMONIA_BUCKET =
            registerBucket("ammonia_bucket", ModFluids.AMMONIA);
    public static final DeferredItem<BucketItem> HYDROGEN_SULFIDE_BUCKET =
            registerBucket("hydrogen_sulfide_bucket", ModFluids.HYDROGEN_SULFIDE);
    public static final DeferredItem<BucketItem> STEAM_BUCKET =
            registerBucket("steam_bucket", ModFluids.STEAM);
    public static final DeferredItem<BucketItem> FLUORINE_BUCKET =
            registerBucket("fluorine_bucket", ModFluids.FLUORINE);
    public static final DeferredItem<BucketItem> CHLORINE_BUCKET =
            registerBucket("chlorine_bucket", ModFluids.CHLORINE);
    public static final DeferredItem<BucketItem> PHOSGENE_BUCKET =
            registerBucket("phosgene_bucket", ModFluids.PHOSGENE);
    public static final DeferredItem<BucketItem> OXYGEN_BUCKET =
            registerBucket("oxygen_bucket", ModFluids.OXYGEN);
    public static final DeferredItem<BucketItem> NEON_BUCKET =
            registerBucket("neon_bucket", ModFluids.NEON);
    public static final DeferredItem<BucketItem> ARGON_BUCKET =
            registerBucket("argon_bucket", ModFluids.ARGON);
    public static final DeferredItem<BucketItem> BROMINE_BUCKET =
            registerBucket("bromine_bucket", ModFluids.BROMINE);
    public static final DeferredItem<BucketItem> KRYPTON_BUCKET =
            registerBucket("krypton_bucket", ModFluids.KRYPTON);
    public static final DeferredItem<BucketItem> XENON_BUCKET =
            registerBucket("xenon_bucket", ModFluids.XENON);
    public static final DeferredItem<BucketItem> MERCURY_BUCKET =
            registerBucket("mercury_bucket", ModFluids.MERCURY);
    public static final DeferredItem<BucketItem> RADON_BUCKET =
            registerBucket("radon_bucket", ModFluids.RADON);

    private static final Map<ModMineralBlocks, DeferredItem<BlockItem>> MINERAL_ITEMS = registerMineralItems();

    public static final DeferredItem<BlockItem> TAR_SAND = mineralItem(ModMineralBlocks.TAR_SAND);
    public static final DeferredItem<BlockItem> SALT_SAND = mineralItem(ModMineralBlocks.SALT_SAND);
    public static final DeferredItem<BlockItem> ALKALI_SALT_SAND = mineralItem(ModMineralBlocks.ALKALI_SALT_SAND);
    public static final DeferredItem<BlockItem> LITHIUM_SALT_SAND = mineralItem(ModMineralBlocks.LITHIUM_SALT_SAND);
    public static final DeferredItem<BlockItem> LIMESTONE = mineralItem(ModMineralBlocks.LIMESTONE);
    public static final DeferredItem<BlockItem> GYPSUM = mineralItem(ModMineralBlocks.GYPSUM);
    public static final DeferredItem<BlockItem> HALITE = mineralItem(ModMineralBlocks.HALITE);
    public static final DeferredItem<BlockItem> CHROMITE_ORE = mineralItem(ModMineralBlocks.CHROMITE_ORE);
    public static final DeferredItem<BlockItem> RUBY_ORE = mineralItem(ModMineralBlocks.RUBY_ORE);
    public static final DeferredItem<BlockItem> SAPPHIRE_ORE = mineralItem(ModMineralBlocks.SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> BAUXITE_ORE = mineralItem(ModMineralBlocks.BAUXITE_ORE);
    public static final DeferredItem<BlockItem> BASTNASITE_ORE = mineralItem(ModMineralBlocks.BASTNASITE_ORE);
    public static final DeferredItem<BlockItem> MONAZITE_ORE = mineralItem(ModMineralBlocks.MONAZITE_ORE);
    public static final DeferredItem<BlockItem> WOLFRAMITE_ORE = mineralItem(ModMineralBlocks.WOLFRAMITE_ORE);
    public static final DeferredItem<BlockItem> GALENA_ORE = mineralItem(ModMineralBlocks.GALENA_ORE);
    public static final DeferredItem<BlockItem> SPHALERITE_ORE = mineralItem(ModMineralBlocks.SPHALERITE_ORE);
    public static final DeferredItem<BlockItem> PITCHBLENDE_ORE = mineralItem(ModMineralBlocks.PITCHBLENDE_ORE);
    public static final DeferredItem<BlockItem> CASSITERITE_ORE = mineralItem(ModMineralBlocks.CASSITERITE_ORE);
    public static final DeferredItem<BlockItem> CHALCOPYRITE_ORE = mineralItem(ModMineralBlocks.CHALCOPYRITE_ORE);
    public static final DeferredItem<BlockItem> RUTILE_ORE = mineralItem(ModMineralBlocks.RUTILE_ORE);
    public static final DeferredItem<BlockItem> ILMENITE_ORE = mineralItem(ModMineralBlocks.ILMENITE_ORE);
    public static final DeferredItem<BlockItem> ACANTHITE_ORE = mineralItem(ModMineralBlocks.ACANTHITE_ORE);
    public static final DeferredItem<BlockItem> ERYTHRITE_ORE = mineralItem(ModMineralBlocks.ERYTHRITE_ORE);
    public static final DeferredItem<BlockItem> PENTLANDITE_ORE = mineralItem(ModMineralBlocks.PENTLANDITE_ORE);
    public static final DeferredItem<BlockItem> APATITE_ORE = mineralItem(ModMineralBlocks.APATITE_ORE);
    public static final DeferredItem<BlockItem> SPODUMENE_ORE = mineralItem(ModMineralBlocks.SPODUMENE_ORE);
    public static final DeferredItem<BlockItem> CRYOLITE_ORE = mineralItem(ModMineralBlocks.CRYOLITE_ORE);
    public static final DeferredItem<BlockItem> FLUORITE_ORE = mineralItem(ModMineralBlocks.FLUORITE_ORE);
    public static final DeferredItem<BlockItem> FIREBRICK = mineralItem(ModMineralBlocks.FIREBRICK);
    public static final DeferredItem<BlockItem> CERAMIC_FIBER = mineralItem(ModMineralBlocks.CERAMIC_FIBER);
    public static final DeferredItem<BlockItem> BLAST_FURNACE_BRICKS = mineralItem(ModMineralBlocks.BLAST_FURNACE_BRICKS);
    public static final DeferredItem<BlockItem> FOUNDRY_BRICKS = mineralItem(ModMineralBlocks.FOUNDRY_BRICKS);
    public static final DeferredItem<BlockItem> BRONZE_CASING = mineralItem(ModMineralBlocks.BRONZE_CASING);
    public static final DeferredItem<BlockItem> SILVER_CASING = mineralItem(ModMineralBlocks.SILVER_CASING);
    public static final DeferredItem<BlockItem> BRONZE_BLOCK = mineralItem(ModMineralBlocks.BRONZE_BLOCK);
    public static final DeferredItem<BlockItem> BRASS_BLOCK = mineralItem(ModMineralBlocks.BRASS_BLOCK);
    public static final DeferredItem<BlockItem> ELECTRUM_BLOCK = mineralItem(ModMineralBlocks.ELECTRUM_BLOCK);
    public static final DeferredItem<BlockItem> CUPRONICKEL_BLOCK = mineralItem(ModMineralBlocks.CUPRONICKEL_BLOCK);
    public static final DeferredItem<BlockItem> INVAR_BLOCK = mineralItem(ModMineralBlocks.INVAR_BLOCK);

    public static final DeferredItem<BlockItem> DEEPSLATE_CHROMITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_CHROMITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_RUBY_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_RUBY_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SAPPHIRE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_BAUXITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_BAUXITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_BASTNASITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_BASTNASITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_MONAZITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_MONAZITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_WOLFRAMITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_WOLFRAMITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_GALENA_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_GALENA_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SPHALERITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_SPHALERITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_PITCHBLENDE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_PITCHBLENDE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CASSITERITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_CASSITERITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CHALCOPYRITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_CHALCOPYRITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_RUTILE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_RUTILE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ILMENITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_ILMENITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ACANTHITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_ACANTHITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_ERYTHRITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_ERYTHRITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_PENTLANDITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_PENTLANDITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_APATITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_APATITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_SPODUMENE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_SPODUMENE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_CRYOLITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_CRYOLITE_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_FLUORITE_ORE = mineralItem(ModMineralBlocks.DEEPSLATE_FLUORITE_ORE);

    public static final DeferredItem<Item> RAW_WOLFRAMITE = registerSimpleItem("raw_wolframite");
    public static final DeferredItem<Item> RAW_BAUXITE = registerSimpleItem("raw_bauxite");
    public static final DeferredItem<Item> RAW_CHROMITE = registerSimpleItem("raw_chromite");
    public static final DeferredItem<Item> RAW_GALENA = registerSimpleItem("raw_galena");
    public static final DeferredItem<Item> RAW_BASTNASITE = registerSimpleItem("raw_bastnasite");
    public static final DeferredItem<Item> RAW_MONAZITE = registerSimpleItem("raw_monazite");
    public static final DeferredItem<Item> RAW_CASSITERITE = registerSimpleItem("raw_cassiterite");
    public static final DeferredItem<Item> RAW_PITCHBLENDE = registerSimpleItem("raw_pitchblende");
    public static final DeferredItem<Item> RAW_SPHALERITE = registerSimpleItem("raw_sphalerite");
    public static final DeferredItem<Item> RAW_CHALCOPYRITE = registerSimpleItem("raw_chalcopyrite");
    public static final DeferredItem<Item> RAW_RUTILE = registerSimpleItem("raw_rutile");
    public static final DeferredItem<Item> RAW_ILMENITE = registerSimpleItem("raw_ilmenite");
    public static final DeferredItem<Item> RAW_ACANTHITE = registerSimpleItem("raw_acanthite");
    public static final DeferredItem<Item> RAW_ERYTHRITE = registerSimpleItem("raw_erythrite");
    public static final DeferredItem<Item> RAW_PENTLANDITE = registerSimpleItem("raw_pentlandite");
    public static final DeferredItem<Item> RAW_APATITE = registerSimpleItem("raw_apatite");
    public static final DeferredItem<Item> RAW_SPODUMENE = registerSimpleItem("raw_spodumene");
    public static final DeferredItem<Item> RAW_CRYOLITE = registerSimpleItem("raw_cryolite");
    public static final DeferredItem<Item> RAW_PLATINUM = registerSimpleItem("raw_platinum");
    public static final DeferredItem<Item> RAW_ARGENTITE = registerSimpleItem("raw_argentite");
    public static final DeferredItem<Item> RAW_STIBNITE = registerSimpleItem("raw_stibnite");
    public static final DeferredItem<Item> RAW_ARSENOPYRITE = registerSimpleItem("raw_arsenopyrite");
    public static final DeferredItem<Item> RAW_BISMUTHINITE = registerSimpleItem("raw_bismuthinite");
    public static final DeferredItem<Item> RAW_GREENOCKITE = registerSimpleItem("raw_greenockite");
    public static final DeferredItem<Item> RAW_COBALTITE = registerSimpleItem("raw_cobaltite");
    public static final DeferredItem<Item> RAW_GERMANITE = registerSimpleItem("raw_germanite");
    public static final DeferredItem<Item> RAW_INDITE = registerSimpleItem("raw_indite");
    public static final DeferredItem<Item> RAW_OSMIRIDIUM = registerSimpleItem("raw_osmiridium");
    public static final DeferredItem<Item> RAW_CINNABAR = registerSimpleItem("raw_cinnabar");
    public static final DeferredItem<Item> RAW_MOLYBDENITE = registerSimpleItem("raw_molybdenite");
    public static final DeferredItem<Item> RAW_BRAGGITE = registerSimpleItem("raw_braggite");
    public static final DeferredItem<Item> RAW_SPERRYLITE = registerSimpleItem("raw_sperrylite");
    public static final DeferredItem<Item> RAW_RHENIITE = registerSimpleItem("raw_rheniite");
    public static final DeferredItem<Item> RAW_BOWIEITE = registerSimpleItem("raw_bowieite");
    public static final DeferredItem<Item> RAW_LAURITE = registerSimpleItem("raw_laurite");
    public static final DeferredItem<Item> RAW_CLAUSTHALITE = registerSimpleItem("raw_clausthalite");
    public static final DeferredItem<Item> RAW_CALAVERITE = registerSimpleItem("raw_calaverite");
    public static final DeferredItem<Item> RAW_LORANDITE = registerSimpleItem("raw_lorandite");
    public static final DeferredItem<Item> RAW_LOPARITE = registerSimpleItem("raw_loparite");
    public static final DeferredItem<Item> RAW_ZIRCON = registerSimpleItem("raw_zircon");
    public static final DeferredItem<Item> RAW_PYROLUSITE = registerSimpleItem("raw_pyrolusite");
    public static final DeferredItem<Item> RAW_COLUMBITE = registerSimpleItem("raw_columbite");
    public static final DeferredItem<Item> RAW_TANTALITE = registerSimpleItem("raw_tantalite");
    public static final DeferredItem<Item> RAW_URANINITE = registerSimpleItem("raw_uraninite");
    public static final DeferredItem<Item> RAW_VANADINITE = registerSimpleItem("raw_vanadinite");
    public static final DeferredItem<Item> RAW_WITHERITE = registerSimpleItem("raw_witherite");
    public static final DeferredItem<Item> RAW_SIDERITE = registerSimpleItem("raw_siderite");
    public static final DeferredItem<Item> RAW_MAGNESITE = registerSimpleItem("raw_magnesite");
    public static final DeferredItem<Item> RAW_SAMARSKITE = registerSimpleItem("raw_samarskite");
    public static final DeferredItem<Item> RAW_XENOTIME = registerSimpleItem("raw_xenotime");
    public static final DeferredItem<Item> RAW_BERYL = registerSimpleItem("raw_beryl");
    public static final DeferredItem<Item> RAW_BERTRANDITE = registerSimpleItem("raw_bertrandite");
    public static final DeferredItem<Item> RAW_POLLUCITE = registerSimpleItem("raw_pollucite");
    public static final DeferredItem<Item> RAW_PETALITE = registerSimpleItem("raw_petalite");
    public static final DeferredItem<Item> RAW_LEPIDOLITE = registerSimpleItem("raw_lepidolite");
    public static final DeferredItem<Item> RAW_BADDELEYITE = registerSimpleItem("raw_baddeleyite");
    public static final DeferredItem<Item> RAW_COLEMANITE = registerSimpleItem("raw_colemanite");
    public static final DeferredItem<Item> RAW_ULEXITE = registerSimpleItem("raw_ulexite");
    public static final DeferredItem<Item> RAW_BARITE = registerSimpleItem("raw_barite");
    public static final DeferredItem<Item> RAW_ANHYDRITE = registerSimpleItem("raw_anhydrite");
    public static final DeferredItem<Item> RAW_CELESTITE = registerSimpleItem("raw_celestite");
    public static final DeferredItem<Item> RAW_CARNALLITE = registerSimpleItem("raw_carnallite");
    public static final DeferredItem<Item> RAW_SYLVITE = registerSimpleItem("raw_sylvite");
    public static final DeferredItem<Item> RAW_LAUTARITE = registerSimpleItem("raw_lautarite");
    public static final DeferredItem<Item> RAW_DIETZEITE = registerSimpleItem("raw_dietzeite");
    public static final DeferredItem<Item> RAW_ZABUYITE = registerSimpleItem("raw_zabuyite");
    public static final DeferredItem<Item> RAW_TRONA = registerSimpleItem("raw_trona");
    public static final DeferredItem<Item> RAW_GADOLINITE = registerSimpleItem("raw_gadolinite");

    public static final DeferredItem<Item> PULVERIZED_BASTNASITE = registerSimpleItem("pulverized_bastnasite");
    public static final DeferredItem<Item> PULVERIZED_BAUXITE = registerSimpleItem("pulverized_bauxite");
    public static final DeferredItem<Item> PULVERIZED_CASSITERITE = registerSimpleItem("pulverized_cassiterite");
    public static final DeferredItem<Item> PULVERIZED_GALENA = registerSimpleItem("pulverized_galena");
    public static final DeferredItem<Item> PULVERIZED_MONAZITE = registerSimpleItem("pulverized_monazite");
    public static final DeferredItem<Item> PULVERIZED_PITCHBLENDE = registerSimpleItem("pulverized_pitchblende");
    public static final DeferredItem<Item> PULVERIZED_SPHALERITE = registerSimpleItem("pulverized_sphalerite");
    public static final DeferredItem<Item> PULVERIZED_WOLFRAMITE = registerSimpleItem("pulverized_wolframite");
    public static final DeferredItem<Item> PULVERIZED_CHALCOPYRITE = registerSimpleItem("pulverized_chalcopyrite");
    public static final DeferredItem<Item> PULVERIZED_RUTILE = registerSimpleItem("pulverized_rutile");
    public static final DeferredItem<Item> PULVERIZED_ILMENITE = registerSimpleItem("pulverized_ilmenite");
    public static final DeferredItem<Item> PULVERIZED_CHROMITE = registerSimpleItem("pulverized_chromite");
    public static final DeferredItem<Item> PULVERIZED_ACANTHITE = registerSimpleItem("pulverized_acanthite");
    public static final DeferredItem<Item> PULVERIZED_ERYTHRITE = registerSimpleItem("pulverized_erythrite");
    public static final DeferredItem<Item> PULVERIZED_PENTLANDITE = registerSimpleItem("pulverized_pentlandite");
    public static final DeferredItem<Item> PULVERIZED_CHALCOCITE = registerSimpleItem("pulverized_chalcocite");
    public static final DeferredItem<Item> PULVERIZED_HEMATITE = registerSimpleItem("pulverized_hematite");
    public static final DeferredItem<Item> PULVERIZED_GOLD = registerSimpleItem("pulverized_gold");
    public static final DeferredItem<Item> PULVERIZED_APATITE = registerSimpleItem("pulverized_apatite");
    public static final DeferredItem<Item> PULVERIZED_SPODUMENE = registerSimpleItem("pulverized_spodumene");
    public static final DeferredItem<Item> PULVERIZED_CRYOLITE = registerSimpleItem("pulverized_cryolite");
    public static final DeferredItem<Item> PULVERIZED_FLUORITE = registerSimpleItem("pulverized_fluorite");
    public static final DeferredItem<Item> PULVERIZED_PLATINUM = registerSimpleItem("pulverized_platinum");
    public static final DeferredItem<Item> PULVERIZED_ARGENTITE = registerSimpleItem("pulverized_argentite");
    public static final DeferredItem<Item> PULVERIZED_STIBNITE = registerSimpleItem("pulverized_stibnite");
    public static final DeferredItem<Item> PULVERIZED_ARSENOPYRITE = registerSimpleItem("pulverized_arsenopyrite");
    public static final DeferredItem<Item> PULVERIZED_BISMUTHINITE = registerSimpleItem("pulverized_bismuthinite");
    public static final DeferredItem<Item> PULVERIZED_GREENOCKITE = registerSimpleItem("pulverized_greenockite");
    public static final DeferredItem<Item> PULVERIZED_COBALTITE = registerSimpleItem("pulverized_cobaltite");
    public static final DeferredItem<Item> PULVERIZED_GERMANITE = registerSimpleItem("pulverized_germanite");
    public static final DeferredItem<Item> PULVERIZED_INDITE = registerSimpleItem("pulverized_indite");
    public static final DeferredItem<Item> PULVERIZED_OSMIRIDIUM = registerSimpleItem("pulverized_osmiridium");
    public static final DeferredItem<Item> PULVERIZED_CINNABAR = registerSimpleItem("pulverized_cinnabar");
    public static final DeferredItem<Item> PULVERIZED_MOLYBDENITE = registerSimpleItem("pulverized_molybdenite");
    public static final DeferredItem<Item> PULVERIZED_BRAGGITE = registerSimpleItem("pulverized_braggite");
    public static final DeferredItem<Item> PULVERIZED_SPERRYLITE = registerSimpleItem("pulverized_sperrylite");
    public static final DeferredItem<Item> PULVERIZED_RHENIITE = registerSimpleItem("pulverized_rheniite");
    public static final DeferredItem<Item> PULVERIZED_BOWIEITE = registerSimpleItem("pulverized_bowieite");
    public static final DeferredItem<Item> PULVERIZED_LAURITE = registerSimpleItem("pulverized_laurite");
    public static final DeferredItem<Item> PULVERIZED_CLAUSTHALITE = registerSimpleItem("pulverized_clausthalite");
    public static final DeferredItem<Item> PULVERIZED_CALAVERITE = registerSimpleItem("pulverized_calaverite");
    public static final DeferredItem<Item> PULVERIZED_LORANDITE = registerSimpleItem("pulverized_lorandite");
    public static final DeferredItem<Item> PULVERIZED_LOPARITE = registerSimpleItem("pulverized_loparite");
    public static final DeferredItem<Item> PULVERIZED_ZIRCON = registerSimpleItem("pulverized_zircon");
    public static final DeferredItem<Item> PULVERIZED_PYROLUSITE = registerSimpleItem("pulverized_pyrolusite");
    public static final DeferredItem<Item> PULVERIZED_COLUMBITE = registerSimpleItem("pulverized_columbite");
    public static final DeferredItem<Item> PULVERIZED_TANTALITE = registerSimpleItem("pulverized_tantalite");
    public static final DeferredItem<Item> PULVERIZED_URANINITE = registerSimpleItem("pulverized_uraninite");
    public static final DeferredItem<Item> PULVERIZED_VANADINITE = registerSimpleItem("pulverized_vanadinite");
    public static final DeferredItem<Item> PULVERIZED_WITHERITE = registerSimpleItem("pulverized_witherite");
    public static final DeferredItem<Item> PULVERIZED_SIDERITE = registerSimpleItem("pulverized_siderite");
    public static final DeferredItem<Item> PULVERIZED_MAGNESITE = registerSimpleItem("pulverized_magnesite");
    public static final DeferredItem<Item> PULVERIZED_SAMARSKITE = registerSimpleItem("pulverized_samarskite");
    public static final DeferredItem<Item> PULVERIZED_XENOTIME = registerSimpleItem("pulverized_xenotime");
    public static final DeferredItem<Item> PULVERIZED_BERYL = registerSimpleItem("pulverized_beryl");
    public static final DeferredItem<Item> PULVERIZED_BERTRANDITE = registerSimpleItem("pulverized_bertrandite");
    public static final DeferredItem<Item> PULVERIZED_POLLUCITE = registerSimpleItem("pulverized_pollucite");
    public static final DeferredItem<Item> PULVERIZED_PETALITE = registerSimpleItem("pulverized_petalite");
    public static final DeferredItem<Item> PULVERIZED_LEPIDOLITE = registerSimpleItem("pulverized_lepidolite");
    public static final DeferredItem<Item> PULVERIZED_BADDELEYITE = registerSimpleItem("pulverized_baddeleyite");
    public static final DeferredItem<Item> PULVERIZED_COLEMANITE = registerSimpleItem("pulverized_colemanite");
    public static final DeferredItem<Item> PULVERIZED_ULEXITE = registerSimpleItem("pulverized_ulexite");
    public static final DeferredItem<Item> PULVERIZED_BARITE = registerSimpleItem("pulverized_barite");
    public static final DeferredItem<Item> PULVERIZED_ANHYDRITE = registerSimpleItem("pulverized_anhydrite");
    public static final DeferredItem<Item> PULVERIZED_CELESTITE = registerSimpleItem("pulverized_celestite");
    public static final DeferredItem<Item> PULVERIZED_CARNALLITE = registerSimpleItem("pulverized_carnallite");
    public static final DeferredItem<Item> PULVERIZED_SYLVITE = registerSimpleItem("pulverized_sylvite");
    public static final DeferredItem<Item> PULVERIZED_LAUTARITE = registerSimpleItem("pulverized_lautarite");
    public static final DeferredItem<Item> PULVERIZED_DIETZEITE = registerSimpleItem("pulverized_dietzeite");
    public static final DeferredItem<Item> PULVERIZED_ZABUYITE = registerSimpleItem("pulverized_zabuyite");
    public static final DeferredItem<Item> PULVERIZED_TRONA = registerSimpleItem("pulverized_trona");
    public static final DeferredItem<Item> PULVERIZED_GADOLINITE = registerSimpleItem("pulverized_gadolinite");

    public static final DeferredItem<Item> SALT_DUST = registerSimpleItem("salt_dust");
    public static final DeferredItem<Item> ALKALI_SALT_SAND_DUST = registerSimpleItem("alkali_salt_sand_dust");
    public static final DeferredItem<Item> POTASSIUM_SALT_DUST = registerSimpleItem("potassium_salt_dust");

    public static final DeferredItem<Item> SAPPHIRE = registerSimpleItem("sapphire");
    public static final DeferredItem<Item> RUBY = registerSimpleItem("ruby");
    public static final DeferredItem<Item> FLUORITE_GEM = registerSimpleItem("fluorite_gem");

    public static final DeferredItem<Item> BRONZE_INGOT = registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> BRASS_INGOT = registerSimpleItem("brass_ingot");
    public static final DeferredItem<Item> ELECTRUM_INGOT = registerSimpleItem("electrum_ingot");
    public static final DeferredItem<Item> CUPRONICKEL_INGOT = registerSimpleItem("cupronickel_ingot");
    public static final DeferredItem<Item> INVAR_INGOT = registerSimpleItem("invar_ingot");

    public static final DeferredItem<Item> BRONZE_NUGGET = registerSimpleItem("bronze_nugget");
    public static final DeferredItem<Item> BRASS_NUGGET = registerSimpleItem("brass_nugget");
    public static final DeferredItem<Item> ELECTRUM_NUGGET = registerSimpleItem("electrum_nugget");
    public static final DeferredItem<Item> CUPRONICKEL_NUGGET = registerSimpleItem("cupronickel_nugget");
    public static final DeferredItem<Item> INVAR_NUGGET = registerSimpleItem("invar_nugget");

    public static final DeferredItem<Item> BRONZE_DUST = registerSimpleItem("bronze_dust");
    public static final DeferredItem<Item> BRASS_DUST = registerSimpleItem("brass_dust");
    public static final DeferredItem<Item> ELECTRUM_DUST = registerSimpleItem("electrum_dust");
    public static final DeferredItem<Item> CUPRONICKEL_DUST = registerSimpleItem("cupronickel_dust");
    public static final DeferredItem<Item> INVAR_DUST = registerSimpleItem("invar_dust");

    public static final DeferredItem<Item> BRASS_TINY_DUST = registerSimpleItem("brass_tiny_dust");
    public static final DeferredItem<Item> BRONZE_TINY_DUST = registerSimpleItem("bronze_tiny_dust");
    public static final DeferredItem<Item> CUPRONICKEL_TINY_DUST = registerSimpleItem("cupronickel_tiny_dust");
    public static final DeferredItem<Item> ELECTRUM_TINY_DUST = registerSimpleItem("electrum_tiny_dust");
    public static final DeferredItem<Item> INVAR_TINY_DUST = registerSimpleItem("invar_tiny_dust");

    public static final List<DeferredItem<Item>> RAW_MATERIALS = List.of(
            RAW_WOLFRAMITE,
            RAW_BAUXITE,
            RAW_CHROMITE,
            RAW_GALENA,
            RAW_BASTNASITE,
            RAW_MONAZITE,
            RAW_CASSITERITE,
            RAW_PITCHBLENDE,
            RAW_SPHALERITE,
            RAW_CHALCOPYRITE,
            RAW_RUTILE,
            RAW_ILMENITE,
            RAW_ACANTHITE,
            RAW_ERYTHRITE,
            RAW_PENTLANDITE,
            RAW_APATITE,
            RAW_SPODUMENE,
            RAW_CRYOLITE,
            RAW_PLATINUM,
            RAW_ARGENTITE,
            RAW_STIBNITE,
            RAW_ARSENOPYRITE,
            RAW_BISMUTHINITE,
            RAW_GREENOCKITE,
            RAW_COBALTITE,
            RAW_GERMANITE,
            RAW_INDITE,
            RAW_OSMIRIDIUM,
            RAW_CINNABAR,
            RAW_MOLYBDENITE,
            RAW_BRAGGITE,
            RAW_SPERRYLITE,
            RAW_RHENIITE,
            RAW_BOWIEITE,
            RAW_LAURITE,
            RAW_CLAUSTHALITE,
            RAW_CALAVERITE,
            RAW_LORANDITE,
            RAW_LOPARITE,
            RAW_ZIRCON,
            RAW_PYROLUSITE,
            RAW_COLUMBITE,
            RAW_TANTALITE,
            RAW_URANINITE,
            RAW_VANADINITE,
            RAW_WITHERITE,
            RAW_SIDERITE,
            RAW_MAGNESITE,
            RAW_SAMARSKITE,
            RAW_XENOTIME,
            RAW_BERYL,
            RAW_BERTRANDITE,
            RAW_POLLUCITE,
            RAW_PETALITE,
            RAW_LEPIDOLITE,
            RAW_BADDELEYITE,
            RAW_COLEMANITE,
            RAW_ULEXITE,
            RAW_BARITE,
            RAW_ANHYDRITE,
            RAW_CELESTITE,
            RAW_CARNALLITE,
            RAW_SYLVITE,
            RAW_LAUTARITE,
            RAW_DIETZEITE,
            RAW_ZABUYITE,
            RAW_TRONA,
            RAW_GADOLINITE
    );

    public static final List<DeferredItem<Item>> GEMSTONES = List.of(
            SAPPHIRE,
            RUBY,
            FLUORITE_GEM
    );

    public static final List<DeferredItem<Item>> DUSTS = List.of(
            BRONZE_DUST,
            BRASS_DUST,
            ELECTRUM_DUST,
            CUPRONICKEL_DUST,
            INVAR_DUST,
            PULVERIZED_BASTNASITE,
            PULVERIZED_BAUXITE,
            PULVERIZED_CASSITERITE,
            PULVERIZED_GALENA,
            PULVERIZED_MONAZITE,
            PULVERIZED_PITCHBLENDE,
            PULVERIZED_SPHALERITE,
            PULVERIZED_WOLFRAMITE,
            PULVERIZED_CHALCOPYRITE,
            PULVERIZED_RUTILE,
            PULVERIZED_ILMENITE,
            PULVERIZED_CHROMITE,
            PULVERIZED_ACANTHITE,
            PULVERIZED_ERYTHRITE,
            PULVERIZED_PENTLANDITE,
            PULVERIZED_CHALCOCITE,
            PULVERIZED_HEMATITE,
            PULVERIZED_GOLD,
            PULVERIZED_APATITE,
            PULVERIZED_SPODUMENE,
            PULVERIZED_CRYOLITE,
            PULVERIZED_FLUORITE,
            PULVERIZED_PLATINUM,
            PULVERIZED_ARGENTITE,
            PULVERIZED_STIBNITE,
            PULVERIZED_ARSENOPYRITE,
            PULVERIZED_BISMUTHINITE,
            PULVERIZED_GREENOCKITE,
            PULVERIZED_COBALTITE,
            PULVERIZED_GERMANITE,
            PULVERIZED_INDITE,
            PULVERIZED_OSMIRIDIUM,
            PULVERIZED_CINNABAR,
            PULVERIZED_MOLYBDENITE,
            PULVERIZED_BRAGGITE,
            PULVERIZED_SPERRYLITE,
            PULVERIZED_RHENIITE,
            PULVERIZED_BOWIEITE,
            PULVERIZED_LAURITE,
            PULVERIZED_CLAUSTHALITE,
            PULVERIZED_CALAVERITE,
            PULVERIZED_LORANDITE,
            PULVERIZED_LOPARITE,
            PULVERIZED_ZIRCON,
            PULVERIZED_PYROLUSITE,
            PULVERIZED_COLUMBITE,
            PULVERIZED_TANTALITE,
            PULVERIZED_URANINITE,
            PULVERIZED_VANADINITE,
            PULVERIZED_WITHERITE,
            PULVERIZED_SIDERITE,
            PULVERIZED_MAGNESITE,
            PULVERIZED_SAMARSKITE,
            PULVERIZED_XENOTIME,
            PULVERIZED_BERYL,
            PULVERIZED_BERTRANDITE,
            PULVERIZED_POLLUCITE,
            PULVERIZED_PETALITE,
            PULVERIZED_LEPIDOLITE,
            PULVERIZED_BADDELEYITE,
            PULVERIZED_COLEMANITE,
            PULVERIZED_ULEXITE,
            PULVERIZED_BARITE,
            PULVERIZED_ANHYDRITE,
            PULVERIZED_CELESTITE,
            PULVERIZED_CARNALLITE,
            PULVERIZED_SYLVITE,
            PULVERIZED_LAUTARITE,
            PULVERIZED_DIETZEITE,
            PULVERIZED_ZABUYITE,
            PULVERIZED_TRONA,
            PULVERIZED_GADOLINITE,
            SALT_DUST,
            ALKALI_SALT_SAND_DUST,
            POTASSIUM_SALT_DUST
    );

    public static final List<DeferredItem<Item>> TINY_DUSTS = List.of(
            BRASS_TINY_DUST,
            BRONZE_TINY_DUST,
            CUPRONICKEL_TINY_DUST,
            ELECTRUM_TINY_DUST,
            INVAR_TINY_DUST
    );

    public static final List<DeferredItem<Item>> INGOTS = List.of(
            BRONZE_INGOT,
            BRASS_INGOT,
            ELECTRUM_INGOT,
            CUPRONICKEL_INGOT,
            INVAR_INGOT
    );

    public static final List<DeferredItem<Item>> NUGGETS = List.of(
            BRONZE_NUGGET,
            BRASS_NUGGET,
            ELECTRUM_NUGGET,
            CUPRONICKEL_NUGGET,
            INVAR_NUGGET
    );

    public static final DeferredItem<BlockItem> RUBBER_LOG =
            ITEMS.registerSimpleBlockItem("rubber_log", ModBlocks.RUBBER_LOG);
    public static final DeferredItem<BlockItem> RUBBER_LEAVES =
            ITEMS.registerSimpleBlockItem("rubber_leaves", ModBlocks.RUBBER_LEAVES);
    public static final DeferredItem<BlockItem> RUBBER_SAPLING =
            ITEMS.registerSimpleBlockItem("rubber_sapling", ModBlocks.RUBBER_SAPLING);

    public static final DeferredItem<BlockItem> FLUID_PUMP =
            ITEMS.registerSimpleBlockItem("fluid_pump", ModBlocks.FLUID_PUMP);
    public static final DeferredItem<BlockItem> QUARRY =
            ITEMS.registerSimpleBlockItem("quarry", ModBlocks.QUARRY);
    public static final DeferredItem<BlockItem> WELL_DRILLER =
            ITEMS.registerSimpleBlockItem("well_driller", ModBlocks.WELL_DRILLER);
    public static final DeferredItem<BlockItem> TUNNEL_BORER =
            ITEMS.registerSimpleBlockItem("tunnel_borer", ModBlocks.TUNNEL_BORER);
    public static final DeferredItem<BlockItem> COKE_OVEN =
            ITEMS.registerSimpleBlockItem("coke_oven", ModBlocks.COKE_OVEN);
    public static final DeferredItem<BlockItem> ALLOY_FOUNDRY =
            ITEMS.registerSimpleBlockItem("alloy_foundry", ModBlocks.ALLOY_FOUNDRY);
    public static final DeferredItem<BlockItem> BLAST_FURNACE =
            ITEMS.registerSimpleBlockItem("blast_furnace", ModBlocks.BLAST_FURNACE);
    public static final DeferredItem<BlockItem> KILN =
            ITEMS.registerSimpleBlockItem("kiln", ModBlocks.KILN);
    public static final DeferredItem<BlockItem> CHARCOAL_FURNACE =
            ITEMS.registerSimpleBlockItem("charcoal_furnace", ModBlocks.CHARCOAL_FURNACE);
    public static final DeferredItem<BlockItem> BOROSILICATE_GLASS =
            ITEMS.registerSimpleBlockItem("borosilicate_glass", ModBlocks.BOROSILICATE_GLASS);
    public static final DeferredItem<BlockItem> BOROSILICATE_TANK =
            ITEMS.registerSimpleBlockItem("borosilicate_tank", ModBlocks.BOROSILICATE_TANK);

    public static final DeferredItem<BlockItem> ITEM_INLET_VALVE =
            ITEMS.registerSimpleBlockItem("item_inlet_valve", ModBlocks.ITEM_INLET_VALVE);
    public static final DeferredItem<BlockItem> ITEM_OUTLET_VALVE =
            ITEMS.registerSimpleBlockItem("item_outlet_valve", ModBlocks.ITEM_OUTLET_VALVE);
    public static final DeferredItem<BlockItem> FLUID_INLET_VALVE =
            ITEMS.registerSimpleBlockItem("fluid_inlet_valve", ModBlocks.FLUID_INLET_VALVE);
    public static final DeferredItem<BlockItem> FLUID_OUTLET_VALVE =
            ITEMS.registerSimpleBlockItem("fluid_outlet_valve", ModBlocks.FLUID_OUTLET_VALVE);
    public static final DeferredItem<BlockItem> ENERGY_INLET_VALVE =
            ITEMS.registerSimpleBlockItem("energy_inlet_valve", ModBlocks.ENERGY_INLET_VALVE);
    public static final DeferredItem<BlockItem> ENERGY_OUTLET_VALVE =
            ITEMS.registerSimpleBlockItem("energy_outlet_valve", ModBlocks.ENERGY_OUTLET_VALVE);

    public static final List<DeferredItem<BlockItem>> VALVES = List.of(
            ITEM_INLET_VALVE,
            ITEM_OUTLET_VALVE,
            FLUID_INLET_VALVE,
            FLUID_OUTLET_VALVE,
            ENERGY_INLET_VALVE,
            ENERGY_OUTLET_VALVE
    );

    public static final DeferredItem<BlockItem> NITROGLYCERIN =
            ITEMS.registerSimpleBlockItem("nitroglycerin", ModBlocks.NITROGLYCERIN);
    public static final DeferredItem<BlockItem> NUCLEAR_WEAPON =
            ITEMS.registerSimpleBlockItem("nuclear_weapon", ModBlocks.NUCLEAR_WEAPON);
    public static final DeferredItem<BlockItem> ADVANCED_NUCLEAR_WEAPON =
            ITEMS.registerSimpleBlockItem("advanced_nuclear_weapon", ModBlocks.ADVANCED_NUCLEAR_WEAPON);
    public static final DeferredItem<BlockItem> THERMONUCLEAR_WEAPON =
            ITEMS.registerSimpleBlockItem("thermonuclear_weapon", ModBlocks.THERMONUCLEAR_WEAPON);
    public static final DeferredItem<BlockItem> DYNAMITE =
            ITEMS.registerSimpleBlockItem("dynamite", ModBlocks.DYNAMITE);
    public static final DeferredItem<BlockItem> MINING_NUKE =
            ITEMS.registerSimpleBlockItem("mining_nuke", ModBlocks.MINING_NUKE);
    public static final DeferredItem<BlockItem> STUNT_EXPLOSIVE =
            ITEMS.registerSimpleBlockItem("stunt_explosive", ModBlocks.STUNT_EXPLOSIVE);

    public static final List<DeferredItem<BlockItem>> EXPLOSIVES = List.of(
            NITROGLYCERIN,
            NUCLEAR_WEAPON,
            ADVANCED_NUCLEAR_WEAPON,
            THERMONUCLEAR_WEAPON,
            DYNAMITE,
            MINING_NUKE,
            STUNT_EXPLOSIVE
    );

    public static final DeferredItem<ExplosiveMinecartItem> NITROGLYCERIN_MINECART =
            registerExplosiveMinecart(ExplosiveType.NITROGLYCERIN);
    public static final DeferredItem<ExplosiveMinecartItem> NUCLEAR_WEAPON_MINECART =
            registerExplosiveMinecart(ExplosiveType.NUCLEAR_WEAPON);
    public static final DeferredItem<ExplosiveMinecartItem> ADVANCED_NUCLEAR_WEAPON_MINECART =
            registerExplosiveMinecart(ExplosiveType.ADVANCED_NUCLEAR_WEAPON);
    public static final DeferredItem<ExplosiveMinecartItem> THERMONUCLEAR_WEAPON_MINECART =
            registerExplosiveMinecart(ExplosiveType.THERMONUCLEAR_WEAPON);
    public static final DeferredItem<ExplosiveMinecartItem> DYNAMITE_MINECART =
            registerExplosiveMinecart(ExplosiveType.DYNAMITE);
    public static final DeferredItem<ExplosiveMinecartItem> MINING_NUKE_MINECART =
            registerExplosiveMinecart(ExplosiveType.MINING_NUKE);
    public static final DeferredItem<ExplosiveMinecartItem> STUNT_EXPLOSIVE_MINECART =
            registerExplosiveMinecart(ExplosiveType.STUNT_EXPLOSIVE);

    public static final List<DeferredItem<ExplosiveMinecartItem>> EXPLOSIVE_MINECARTS = List.of(
            NITROGLYCERIN_MINECART,
            NUCLEAR_WEAPON_MINECART,
            ADVANCED_NUCLEAR_WEAPON_MINECART,
            THERMONUCLEAR_WEAPON_MINECART,
            DYNAMITE_MINECART,
            MINING_NUKE_MINECART,
            STUNT_EXPLOSIVE_MINECART
    );

    public static DeferredItem<ExplosiveMinecartItem> explosiveMinecart(ExplosiveType type) {
        return switch (type) {
            case NITROGLYCERIN -> NITROGLYCERIN_MINECART;
            case NUCLEAR_WEAPON -> NUCLEAR_WEAPON_MINECART;
            case ADVANCED_NUCLEAR_WEAPON -> ADVANCED_NUCLEAR_WEAPON_MINECART;
            case THERMONUCLEAR_WEAPON -> THERMONUCLEAR_WEAPON_MINECART;
            case DYNAMITE -> DYNAMITE_MINECART;
            case MINING_NUKE -> MINING_NUKE_MINECART;
            case STUNT_EXPLOSIVE -> STUNT_EXPLOSIVE_MINECART;
        };
    }

    private static DeferredItem<ExplosiveMinecartItem> registerExplosiveMinecart(ExplosiveType type) {
        return ITEMS.register(
                type.id() + "_minecart",
                () -> new ExplosiveMinecartItem(type, new Item.Properties().stacksTo(1))
        );
    }

    public static final List<DeferredItem<BucketItem>> BUCKETS = List.of(
            LIGHT_CRUDE_OIL_BUCKET,
            HEAVY_CRUDE_OIL_BUCKET,
            SOUR_CRUDE_OIL_BUCKET,
            BRINE_BUCKET,
            ETHANOL_BUCKET,
            NITRIC_ACID_BUCKET,
            SULFURIC_ACID_BUCKET,
            HYDROFLUORIC_ACID_BUCKET,
            HYDROCHLORIC_ACID_BUCKET,
            NATURAL_GAS_BUCKET,
            HYDROGEN_BUCKET,
            HELIUM_BUCKET,
            NITROGEN_BUCKET,
            CARBON_MONOXIDE_BUCKET,
            AMMONIA_BUCKET,
            HYDROGEN_SULFIDE_BUCKET,
            STEAM_BUCKET,
            FLUORINE_BUCKET,
            CHLORINE_BUCKET,
            PHOSGENE_BUCKET,
            OXYGEN_BUCKET,
            NEON_BUCKET,
            ARGON_BUCKET,
            BROMINE_BUCKET,
            KRYPTON_BUCKET,
            XENON_BUCKET,
            MERCURY_BUCKET,
            RADON_BUCKET
    );

    private static DeferredItem<Item> registerSimpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private static DeferredItem<BucketItem> registerBucket(String name, DeferredHolder<Fluid, FlowingFluid> fluid) {
        return ITEMS.register(
                name,
                () -> new BucketItem(
                        fluid.get(),
                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
                )
        );
    }

    public static DeferredItem<BlockItem> mineralItem(ModMineralBlocks def) {
        return MINERAL_ITEMS.get(def);
    }

    private static Map<ModMineralBlocks, DeferredItem<BlockItem>> registerMineralItems() {
        EnumMap<ModMineralBlocks, DeferredItem<BlockItem>> map = new EnumMap<>(ModMineralBlocks.class);
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            map.put(def, ITEMS.registerSimpleBlockItem(def.id(), ModBlocks.mineralBlock(def)));
        }
        return map;
    }

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
