package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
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

    private static final Map<ModMineralBlocks, DeferredItem<BlockItem>> MINERAL_ITEMS = registerMineralItems();

    public static final DeferredItem<BlockItem> TAR_SAND = mineralItem(ModMineralBlocks.TAR_SAND);
    public static final DeferredItem<BlockItem> SALT_SAND = mineralItem(ModMineralBlocks.SALT_SAND);
    public static final DeferredItem<BlockItem> ALKALI_SALT_SAND = mineralItem(ModMineralBlocks.ALKALI_SALT_SAND);
    public static final DeferredItem<BlockItem> LITHIUM_SALT_SAND = mineralItem(ModMineralBlocks.LITHIUM_SALT_SAND);
    public static final DeferredItem<BlockItem> LIMESTONE = mineralItem(ModMineralBlocks.LIMESTONE);
    public static final DeferredItem<BlockItem> GYPSUM = mineralItem(ModMineralBlocks.GYPSUM);
    public static final DeferredItem<BlockItem> SODA_ASH = mineralItem(ModMineralBlocks.SODA_ASH);
    public static final DeferredItem<BlockItem> HALITE = mineralItem(ModMineralBlocks.HALITE);
    public static final DeferredItem<BlockItem> POTASH = mineralItem(ModMineralBlocks.POTASH);
    public static final DeferredItem<BlockItem> SYLVITE = mineralItem(ModMineralBlocks.SYLVITE);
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
    public static final DeferredItem<BlockItem> TIN_BLOCK = mineralItem(ModMineralBlocks.TIN_BLOCK);
    public static final DeferredItem<BlockItem> BRONZE_BLOCK = mineralItem(ModMineralBlocks.BRONZE_BLOCK);
    public static final DeferredItem<BlockItem> BRASS_BLOCK = mineralItem(ModMineralBlocks.BRASS_BLOCK);
    public static final DeferredItem<BlockItem> ZINC_BLOCK = mineralItem(ModMineralBlocks.ZINC_BLOCK);
    public static final DeferredItem<BlockItem> LEAD_BLOCK = mineralItem(ModMineralBlocks.LEAD_BLOCK);
    public static final DeferredItem<BlockItem> ALUMINUM_BLOCK = mineralItem(ModMineralBlocks.ALUMINUM_BLOCK);
    public static final DeferredItem<BlockItem> NEODYNIUM_BLOCK = mineralItem(ModMineralBlocks.NEODYNIUM_BLOCK);
    public static final DeferredItem<BlockItem> SILVER_BLOCK = mineralItem(ModMineralBlocks.SILVER_BLOCK);
    public static final DeferredItem<BlockItem> ARSENIC_BLOCK = mineralItem(ModMineralBlocks.ARSENIC_BLOCK);
    public static final DeferredItem<BlockItem> CHROMIUM_BLOCK = mineralItem(ModMineralBlocks.CHROMIUM_BLOCK);
    public static final DeferredItem<BlockItem> COBALT_BLOCK = mineralItem(ModMineralBlocks.COBALT_BLOCK);
    public static final DeferredItem<BlockItem> LANTHANUM_BLOCK = mineralItem(ModMineralBlocks.LANTHANUM_BLOCK);
    public static final DeferredItem<BlockItem> NICKEL_BLOCK = mineralItem(ModMineralBlocks.NICKEL_BLOCK);
    public static final DeferredItem<BlockItem> TITANIUM_BLOCK = mineralItem(ModMineralBlocks.TITANIUM_BLOCK);
    public static final DeferredItem<BlockItem> TUNGSTEN_BLOCK = mineralItem(ModMineralBlocks.TUNGSTEN_BLOCK);
    public static final DeferredItem<BlockItem> URANIUM_BLOCK = mineralItem(ModMineralBlocks.URANIUM_BLOCK);
    public static final DeferredItem<BlockItem> ELECTRUM_BLOCK = mineralItem(ModMineralBlocks.ELECTRUM_BLOCK);
    public static final DeferredItem<BlockItem> CUPRONICKEL_BLOCK = mineralItem(ModMineralBlocks.CUPRONICKEL_BLOCK);
    public static final DeferredItem<BlockItem> INVAR_BLOCK = mineralItem(ModMineralBlocks.INVAR_BLOCK);

    public static final DeferredItem<BlockItem> CALCIUM_CARBONATE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_CARBONATE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_OXIDE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_OXIDE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_HYDROXIDE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_HYDROXIDE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_SULFATE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_SULFATE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_PHOSPHATE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_PHOSPHATE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_NITRATE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_NITRATE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_FLUORIDE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_FLUORIDE_BLOCK);
    public static final DeferredItem<BlockItem> CALCIUM_CHLORIDE_BLOCK = mineralItem(ModMineralBlocks.CALCIUM_CHLORIDE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_CARBONATE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_CARBONATE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_HYDROXIDE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_HYDROXIDE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_SULFATE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_SULFATE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_PHOSPHATE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_PHOSPHATE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_NITRATE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_NITRATE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_FLUORIDE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_FLUORIDE_BLOCK);
    public static final DeferredItem<BlockItem> SODIUM_CHLORIDE_BLOCK = mineralItem(ModMineralBlocks.SODIUM_CHLORIDE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_CARBONATE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_CARBONATE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_HYDROXIDE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_HYDROXIDE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_SULFATE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_SULFATE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_PHOSPHATE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_PHOSPHATE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_NITRATE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_NITRATE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_FLUORIDE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_FLUORIDE_BLOCK);
    public static final DeferredItem<BlockItem> POTASSIUM_CHLORIDE_BLOCK = mineralItem(ModMineralBlocks.POTASSIUM_CHLORIDE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_CARBONATE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_CARBONATE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_HYDROXIDE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_HYDROXIDE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_SULFATE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_SULFATE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_PHOSPHATE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_PHOSPHATE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_NITRATE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_NITRATE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_FLUORIDE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_FLUORIDE_BLOCK);
    public static final DeferredItem<BlockItem> LITHIUM_CHLORIDE_BLOCK = mineralItem(ModMineralBlocks.LITHIUM_CHLORIDE_BLOCK);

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
    public static final DeferredItem<Item> PULVERIZED_HALITE = registerSimpleItem("pulverized_halite");
    public static final DeferredItem<Item> PULVERIZED_SYLVITE = registerSimpleItem("pulverized_sylvite");

    public static final DeferredItem<Item> SALT_DUST = registerSimpleItem("salt_dust");
    public static final DeferredItem<Item> ALKALI_SALT_SAND_DUST = registerSimpleItem("alkali_salt_sand_dust");
    public static final DeferredItem<Item> POTASSIUM_SALT_DUST = registerSimpleItem("potassium_salt_dust");
    public static final DeferredItem<Item> SODA_ASH_DUST = registerSimpleItem("soda_ash_dust");
    public static final DeferredItem<Item> POTASH_DUST = registerSimpleItem("potash_dust");

    public static final DeferredItem<Item> CALCIUM_CARBONATE_DUST = registerSimpleItem("calcium_carbonate_dust");
    public static final DeferredItem<Item> CALCIUM_OXIDE_DUST = registerSimpleItem("calcium_oxide_dust");
    public static final DeferredItem<Item> CALCIUM_HYDROXIDE_DUST = registerSimpleItem("calcium_hydroxide_dust");
    public static final DeferredItem<Item> CALCIUM_SULFATE_DUST = registerSimpleItem("calcium_sulfate_dust");
    public static final DeferredItem<Item> CALCIUM_PHOSPHATE_DUST = registerSimpleItem("calcium_phosphate_dust");
    public static final DeferredItem<Item> CALCIUM_NITRATE_DUST = registerSimpleItem("calcium_nitrate_dust");
    public static final DeferredItem<Item> CALCIUM_FLUORIDE_DUST = registerSimpleItem("calcium_fluoride_dust");
    public static final DeferredItem<Item> CALCIUM_CHLORIDE_DUST = registerSimpleItem("calcium_chloride_dust");
    public static final DeferredItem<Item> SODIUM_CARBONATE_DUST = registerSimpleItem("sodium_carbonate_dust");
    public static final DeferredItem<Item> SODIUM_HYDROXIDE_DUST = registerSimpleItem("sodium_hydroxide_dust");
    public static final DeferredItem<Item> SODIUM_SULFATE_DUST = registerSimpleItem("sodium_sulfate_dust");
    public static final DeferredItem<Item> SODIUM_PHOSPHATE_DUST = registerSimpleItem("sodium_phosphate_dust");
    public static final DeferredItem<Item> SODIUM_NITRATE_DUST = registerSimpleItem("sodium_nitrate_dust");
    public static final DeferredItem<Item> SODIUM_FLUORIDE_DUST = registerSimpleItem("sodium_fluoride_dust");
    public static final DeferredItem<Item> SODIUM_CHLORIDE_DUST = registerSimpleItem("sodium_chloride_dust");
    public static final DeferredItem<Item> POTASSIUM_CARBONATE_DUST = registerSimpleItem("potassium_carbonate_dust");
    public static final DeferredItem<Item> POTASSIUM_HYDROXIDE_DUST = registerSimpleItem("potassium_hydroxide_dust");
    public static final DeferredItem<Item> POTASSIUM_SULFATE_DUST = registerSimpleItem("potassium_sulfate_dust");
    public static final DeferredItem<Item> POTASSIUM_PHOSPHATE_DUST = registerSimpleItem("potassium_phosphate_dust");
    public static final DeferredItem<Item> POTASSIUM_NITRATE_DUST = registerSimpleItem("potassium_nitrate_dust");
    public static final DeferredItem<Item> POTASSIUM_FLUORIDE_DUST = registerSimpleItem("potassium_fluoride_dust");
    public static final DeferredItem<Item> POTASSIUM_CHLORIDE_DUST = registerSimpleItem("potassium_chloride_dust");
    public static final DeferredItem<Item> LITHIUM_CARBONATE_DUST = registerSimpleItem("lithium_carbonate_dust");
    public static final DeferredItem<Item> LITHIUM_HYDROXIDE_DUST = registerSimpleItem("lithium_hydroxide_dust");
    public static final DeferredItem<Item> LITHIUM_SULFATE_DUST = registerSimpleItem("lithium_sulfate_dust");
    public static final DeferredItem<Item> LITHIUM_PHOSPHATE_DUST = registerSimpleItem("lithium_phosphate_dust");
    public static final DeferredItem<Item> LITHIUM_NITRATE_DUST = registerSimpleItem("lithium_nitrate_dust");
    public static final DeferredItem<Item> LITHIUM_FLUORIDE_DUST = registerSimpleItem("lithium_fluoride_dust");
    public static final DeferredItem<Item> LITHIUM_CHLORIDE_DUST = registerSimpleItem("lithium_chloride_dust");

    public static final DeferredItem<Item> SAPPHIRE = registerSimpleItem("sapphire");
    public static final DeferredItem<Item> RUBY = registerSimpleItem("ruby");
    public static final DeferredItem<Item> FLUORITE_GEM = registerSimpleItem("fluorite_gem");

    public static final DeferredItem<Item> CALCIUM_CARBONATE_TINY_DUST = registerSimpleItem("calcium_carbonate_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_OXIDE_TINY_DUST = registerSimpleItem("calcium_oxide_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_HYDROXIDE_TINY_DUST = registerSimpleItem("calcium_hydroxide_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_SULFATE_TINY_DUST = registerSimpleItem("calcium_sulfate_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_PHOSPHATE_TINY_DUST = registerSimpleItem("calcium_phosphate_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_NITRATE_TINY_DUST = registerSimpleItem("calcium_nitrate_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_FLUORIDE_TINY_DUST = registerSimpleItem("calcium_fluoride_tiny_dust");
    public static final DeferredItem<Item> CALCIUM_CHLORIDE_TINY_DUST = registerSimpleItem("calcium_chloride_tiny_dust");
    public static final DeferredItem<Item> SODIUM_CARBONATE_TINY_DUST = registerSimpleItem("sodium_carbonate_tiny_dust");
    public static final DeferredItem<Item> SODIUM_HYDROXIDE_TINY_DUST = registerSimpleItem("sodium_hydroxide_tiny_dust");
    public static final DeferredItem<Item> SODIUM_SULFATE_TINY_DUST = registerSimpleItem("sodium_sulfate_tiny_dust");
    public static final DeferredItem<Item> SODIUM_PHOSPHATE_TINY_DUST = registerSimpleItem("sodium_phosphate_tiny_dust");
    public static final DeferredItem<Item> SODIUM_NITRATE_TINY_DUST = registerSimpleItem("sodium_nitrate_tiny_dust");
    public static final DeferredItem<Item> SODIUM_FLUORIDE_TINY_DUST = registerSimpleItem("sodium_fluoride_tiny_dust");
    public static final DeferredItem<Item> SODIUM_CHLORIDE_TINY_DUST = registerSimpleItem("sodium_chloride_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_CARBONATE_TINY_DUST = registerSimpleItem("potassium_carbonate_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_HYDROXIDE_TINY_DUST = registerSimpleItem("potassium_hydroxide_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_SULFATE_TINY_DUST = registerSimpleItem("potassium_sulfate_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_PHOSPHATE_TINY_DUST = registerSimpleItem("potassium_phosphate_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_NITRATE_TINY_DUST = registerSimpleItem("potassium_nitrate_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_FLUORIDE_TINY_DUST = registerSimpleItem("potassium_fluoride_tiny_dust");
    public static final DeferredItem<Item> POTASSIUM_CHLORIDE_TINY_DUST = registerSimpleItem("potassium_chloride_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_CARBONATE_TINY_DUST = registerSimpleItem("lithium_carbonate_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_HYDROXIDE_TINY_DUST = registerSimpleItem("lithium_hydroxide_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_SULFATE_TINY_DUST = registerSimpleItem("lithium_sulfate_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_PHOSPHATE_TINY_DUST = registerSimpleItem("lithium_phosphate_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_NITRATE_TINY_DUST = registerSimpleItem("lithium_nitrate_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_FLUORIDE_TINY_DUST = registerSimpleItem("lithium_fluoride_tiny_dust");
    public static final DeferredItem<Item> LITHIUM_CHLORIDE_TINY_DUST = registerSimpleItem("lithium_chloride_tiny_dust");

    public static final DeferredItem<Item> TIN_INGOT = registerSimpleItem("tin_ingot");
    public static final DeferredItem<Item> BRONZE_INGOT = registerSimpleItem("bronze_ingot");
    public static final DeferredItem<Item> BRASS_INGOT = registerSimpleItem("brass_ingot");
    public static final DeferredItem<Item> ELECTRUM_INGOT = registerSimpleItem("electrum_ingot");
    public static final DeferredItem<Item> CUPRONICKEL_INGOT = registerSimpleItem("cupronickel_ingot");
    public static final DeferredItem<Item> INVAR_INGOT = registerSimpleItem("invar_ingot");
    public static final DeferredItem<Item> ZINC_INGOT = registerSimpleItem("zinc_ingot");
    public static final DeferredItem<Item> LEAD_INGOT = registerSimpleItem("lead_ingot");
    public static final DeferredItem<Item> ALUMINUM_INGOT = registerSimpleItem("aluminum_ingot");
    public static final DeferredItem<Item> NEODYNIUM_INGOT = registerSimpleItem("neodynium_ingot");
    public static final DeferredItem<Item> SILVER_INGOT = registerSimpleItem("silver_ingot");
    public static final DeferredItem<Item> ARSENIC_INGOT = registerSimpleItem("arsenic_ingot");
    public static final DeferredItem<Item> CHROMIUM_INGOT = registerSimpleItem("chromium_ingot");
    public static final DeferredItem<Item> COBALT_INGOT = registerSimpleItem("cobalt_ingot");
    public static final DeferredItem<Item> LANTHANUM_INGOT = registerSimpleItem("lanthanum_ingot");
    public static final DeferredItem<Item> NICKEL_INGOT = registerSimpleItem("nickel_ingot");
    public static final DeferredItem<Item> TITANIUM_INGOT = registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> TUNGSTEN_INGOT = registerSimpleItem("tungsten_ingot");
    public static final DeferredItem<Item> URANIUM_INGOT = registerSimpleItem("uranium_ingot");

    public static final DeferredItem<Item> TIN_NUGGET = registerSimpleItem("tin_nugget");
    public static final DeferredItem<Item> BRONZE_NUGGET = registerSimpleItem("bronze_nugget");
    public static final DeferredItem<Item> BRASS_NUGGET = registerSimpleItem("brass_nugget");
    public static final DeferredItem<Item> ELECTRUM_NUGGET = registerSimpleItem("electrum_nugget");
    public static final DeferredItem<Item> CUPRONICKEL_NUGGET = registerSimpleItem("cupronickel_nugget");
    public static final DeferredItem<Item> INVAR_NUGGET = registerSimpleItem("invar_nugget");
    public static final DeferredItem<Item> COPPER_NUGGET = registerSimpleItem("copper_nugget");
    public static final DeferredItem<Item> ZINC_NUGGET = registerSimpleItem("zinc_nugget");
    public static final DeferredItem<Item> LEAD_NUGGET = registerSimpleItem("lead_nugget");
    public static final DeferredItem<Item> ALUMINUM_NUGGET = registerSimpleItem("aluminum_nugget");
    public static final DeferredItem<Item> NEODYNIUM_NUGGET = registerSimpleItem("neodynium_nugget");
    public static final DeferredItem<Item> SILVER_NUGGET = registerSimpleItem("silver_nugget");
    public static final DeferredItem<Item> ARSENIC_NUGGET = registerSimpleItem("arsenic_nugget");
    public static final DeferredItem<Item> CHROMIUM_NUGGET = registerSimpleItem("chromium_nugget");
    public static final DeferredItem<Item> COBALT_NUGGET = registerSimpleItem("cobalt_nugget");
    public static final DeferredItem<Item> LANTHANUM_NUGGET = registerSimpleItem("lanthanum_nugget");
    public static final DeferredItem<Item> NICKEL_NUGGET = registerSimpleItem("nickel_nugget");
    public static final DeferredItem<Item> TITANIUM_NUGGET = registerSimpleItem("titanium_nugget");
    public static final DeferredItem<Item> TUNGSTEN_NUGGET = registerSimpleItem("tungsten_nugget");
    public static final DeferredItem<Item> URANIUM_NUGGET = registerSimpleItem("uranium_nugget");

    public static final DeferredItem<Item> TIN_DUST = registerSimpleItem("tin_dust");
    public static final DeferredItem<Item> BRONZE_DUST = registerSimpleItem("bronze_dust");
    public static final DeferredItem<Item> BRASS_DUST = registerSimpleItem("brass_dust");
    public static final DeferredItem<Item> ELECTRUM_DUST = registerSimpleItem("electrum_dust");
    public static final DeferredItem<Item> CUPRONICKEL_DUST = registerSimpleItem("cupronickel_dust");
    public static final DeferredItem<Item> INVAR_DUST = registerSimpleItem("invar_dust");
    public static final DeferredItem<Item> COPPER_DUST = registerSimpleItem("copper_dust");
    public static final DeferredItem<Item> ZINC_DUST = registerSimpleItem("zinc_dust");
    public static final DeferredItem<Item> LEAD_DUST = registerSimpleItem("lead_dust");
    public static final DeferredItem<Item> ALUMINUM_DUST = registerSimpleItem("aluminum_dust");
    public static final DeferredItem<Item> NEODYNIUM_DUST = registerSimpleItem("neodynium_dust");
    public static final DeferredItem<Item> SILVER_DUST = registerSimpleItem("silver_dust");
    public static final DeferredItem<Item> ARSENIC_DUST = registerSimpleItem("arsenic_dust");
    public static final DeferredItem<Item> CHROMIUM_DUST = registerSimpleItem("chromium_dust");
    public static final DeferredItem<Item> COBALT_DUST = registerSimpleItem("cobalt_dust");
    public static final DeferredItem<Item> GOLD_DUST = registerSimpleItem("gold_dust");
    public static final DeferredItem<Item> IRON_DUST = registerSimpleItem("iron_dust");
    public static final DeferredItem<Item> LANTHANUM_DUST = registerSimpleItem("lanthanum_dust");
    public static final DeferredItem<Item> NICKEL_DUST = registerSimpleItem("nickel_dust");
    public static final DeferredItem<Item> TITANIUM_DUST = registerSimpleItem("titanium_dust");
    public static final DeferredItem<Item> TUNGSTEN_DUST = registerSimpleItem("tungsten_dust");
    public static final DeferredItem<Item> URANIUM_DUST = registerSimpleItem("uranium_dust");

    public static final DeferredItem<Item> ALUMINUM_TINY_DUST = registerSimpleItem("aluminum_tiny_dust");
    public static final DeferredItem<Item> ARSENIC_TINY_DUST = registerSimpleItem("arsenic_tiny_dust");
    public static final DeferredItem<Item> BRASS_TINY_DUST = registerSimpleItem("brass_tiny_dust");
    public static final DeferredItem<Item> BRONZE_TINY_DUST = registerSimpleItem("bronze_tiny_dust");
    public static final DeferredItem<Item> CHROMIUM_TINY_DUST = registerSimpleItem("chromium_tiny_dust");
    public static final DeferredItem<Item> COBALT_TINY_DUST = registerSimpleItem("cobalt_tiny_dust");
    public static final DeferredItem<Item> COPPER_TINY_DUST = registerSimpleItem("copper_tiny_dust");
    public static final DeferredItem<Item> CUPRONICKEL_TINY_DUST = registerSimpleItem("cupronickel_tiny_dust");
    public static final DeferredItem<Item> ELECTRUM_TINY_DUST = registerSimpleItem("electrum_tiny_dust");
    public static final DeferredItem<Item> GOLD_TINY_DUST = registerSimpleItem("gold_tiny_dust");
    public static final DeferredItem<Item> INVAR_TINY_DUST = registerSimpleItem("invar_tiny_dust");
    public static final DeferredItem<Item> IRON_TINY_DUST = registerSimpleItem("iron_tiny_dust");
    public static final DeferredItem<Item> LANTHANUM_TINY_DUST = registerSimpleItem("lanthanum_tiny_dust");
    public static final DeferredItem<Item> LEAD_TINY_DUST = registerSimpleItem("lead_tiny_dust");
    public static final DeferredItem<Item> NEODYNIUM_TINY_DUST = registerSimpleItem("neodynium_tiny_dust");
    public static final DeferredItem<Item> NICKEL_TINY_DUST = registerSimpleItem("nickel_tiny_dust");
    public static final DeferredItem<Item> SILVER_TINY_DUST = registerSimpleItem("silver_tiny_dust");
    public static final DeferredItem<Item> TIN_TINY_DUST = registerSimpleItem("tin_tiny_dust");
    public static final DeferredItem<Item> TITANIUM_TINY_DUST = registerSimpleItem("titanium_tiny_dust");
    public static final DeferredItem<Item> TUNGSTEN_TINY_DUST = registerSimpleItem("tungsten_tiny_dust");
    public static final DeferredItem<Item> URANIUM_TINY_DUST = registerSimpleItem("uranium_tiny_dust");
    public static final DeferredItem<Item> ZINC_TINY_DUST = registerSimpleItem("zinc_tiny_dust");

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
            RAW_CRYOLITE
    );

    public static final List<DeferredItem<Item>> GEMSTONES = List.of(
            SAPPHIRE,
            RUBY,
            FLUORITE_GEM
    );

    public static final List<DeferredItem<Item>> DUSTS = List.of(
            TIN_DUST,
            BRONZE_DUST,
            BRASS_DUST,
            ELECTRUM_DUST,
            CUPRONICKEL_DUST,
            INVAR_DUST,
            COPPER_DUST,
            ZINC_DUST,
            LEAD_DUST,
            ALUMINUM_DUST,
            NEODYNIUM_DUST,
            SILVER_DUST,
            ARSENIC_DUST,
            CHROMIUM_DUST,
            COBALT_DUST,
            GOLD_DUST,
            IRON_DUST,
            LANTHANUM_DUST,
            NICKEL_DUST,
            TITANIUM_DUST,
            TUNGSTEN_DUST,
            URANIUM_DUST,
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
            PULVERIZED_HALITE,
            PULVERIZED_SYLVITE,
            SALT_DUST,
            ALKALI_SALT_SAND_DUST,
            POTASSIUM_SALT_DUST,
            SODA_ASH_DUST,
            POTASH_DUST,
            CALCIUM_CARBONATE_DUST,
            CALCIUM_OXIDE_DUST,
            CALCIUM_HYDROXIDE_DUST,
            CALCIUM_SULFATE_DUST,
            CALCIUM_PHOSPHATE_DUST,
            CALCIUM_NITRATE_DUST,
            CALCIUM_FLUORIDE_DUST,
            CALCIUM_CHLORIDE_DUST,
            SODIUM_CARBONATE_DUST,
            SODIUM_HYDROXIDE_DUST,
            SODIUM_SULFATE_DUST,
            SODIUM_PHOSPHATE_DUST,
            SODIUM_NITRATE_DUST,
            SODIUM_FLUORIDE_DUST,
            SODIUM_CHLORIDE_DUST,
            POTASSIUM_CARBONATE_DUST,
            POTASSIUM_HYDROXIDE_DUST,
            POTASSIUM_SULFATE_DUST,
            POTASSIUM_PHOSPHATE_DUST,
            POTASSIUM_NITRATE_DUST,
            POTASSIUM_FLUORIDE_DUST,
            POTASSIUM_CHLORIDE_DUST,
            LITHIUM_CARBONATE_DUST,
            LITHIUM_HYDROXIDE_DUST,
            LITHIUM_SULFATE_DUST,
            LITHIUM_PHOSPHATE_DUST,
            LITHIUM_NITRATE_DUST,
            LITHIUM_FLUORIDE_DUST,
            LITHIUM_CHLORIDE_DUST
    );

    public static final List<DeferredItem<Item>> TINY_DUSTS = List.of(
            CALCIUM_CARBONATE_TINY_DUST,
            CALCIUM_OXIDE_TINY_DUST,
            CALCIUM_HYDROXIDE_TINY_DUST,
            CALCIUM_SULFATE_TINY_DUST,
            CALCIUM_PHOSPHATE_TINY_DUST,
            CALCIUM_NITRATE_TINY_DUST,
            CALCIUM_FLUORIDE_TINY_DUST,
            CALCIUM_CHLORIDE_TINY_DUST,
            SODIUM_CARBONATE_TINY_DUST,
            SODIUM_HYDROXIDE_TINY_DUST,
            SODIUM_SULFATE_TINY_DUST,
            SODIUM_PHOSPHATE_TINY_DUST,
            SODIUM_NITRATE_TINY_DUST,
            SODIUM_FLUORIDE_TINY_DUST,
            SODIUM_CHLORIDE_TINY_DUST,
            POTASSIUM_CARBONATE_TINY_DUST,
            POTASSIUM_HYDROXIDE_TINY_DUST,
            POTASSIUM_SULFATE_TINY_DUST,
            POTASSIUM_PHOSPHATE_TINY_DUST,
            POTASSIUM_NITRATE_TINY_DUST,
            POTASSIUM_FLUORIDE_TINY_DUST,
            POTASSIUM_CHLORIDE_TINY_DUST,
            LITHIUM_CARBONATE_TINY_DUST,
            LITHIUM_HYDROXIDE_TINY_DUST,
            LITHIUM_SULFATE_TINY_DUST,
            LITHIUM_PHOSPHATE_TINY_DUST,
            LITHIUM_NITRATE_TINY_DUST,
            LITHIUM_FLUORIDE_TINY_DUST,
            LITHIUM_CHLORIDE_TINY_DUST,
            ALUMINUM_TINY_DUST,
            ARSENIC_TINY_DUST,
            BRASS_TINY_DUST,
            BRONZE_TINY_DUST,
            CHROMIUM_TINY_DUST,
            COBALT_TINY_DUST,
            COPPER_TINY_DUST,
            CUPRONICKEL_TINY_DUST,
            ELECTRUM_TINY_DUST,
            GOLD_TINY_DUST,
            INVAR_TINY_DUST,
            IRON_TINY_DUST,
            LANTHANUM_TINY_DUST,
            LEAD_TINY_DUST,
            NEODYNIUM_TINY_DUST,
            NICKEL_TINY_DUST,
            SILVER_TINY_DUST,
            TIN_TINY_DUST,
            TITANIUM_TINY_DUST,
            TUNGSTEN_TINY_DUST,
            URANIUM_TINY_DUST,
            ZINC_TINY_DUST
    );

    public static final List<DeferredItem<Item>> INGOTS = List.of(
            TIN_INGOT,
            BRONZE_INGOT,
            BRASS_INGOT,
            ELECTRUM_INGOT,
            CUPRONICKEL_INGOT,
            INVAR_INGOT,
            ZINC_INGOT,
            LEAD_INGOT,
            ALUMINUM_INGOT,
            NEODYNIUM_INGOT,
            SILVER_INGOT,
            ARSENIC_INGOT,
            CHROMIUM_INGOT,
            COBALT_INGOT,
            LANTHANUM_INGOT,
            NICKEL_INGOT,
            TITANIUM_INGOT,
            TUNGSTEN_INGOT,
            URANIUM_INGOT
    );

    public static final List<DeferredItem<Item>> NUGGETS = List.of(
            TIN_NUGGET,
            BRONZE_NUGGET,
            BRASS_NUGGET,
            ELECTRUM_NUGGET,
            CUPRONICKEL_NUGGET,
            INVAR_NUGGET,
            COPPER_NUGGET,
            ZINC_NUGGET,
            LEAD_NUGGET,
            ALUMINUM_NUGGET,
            NEODYNIUM_NUGGET,
            SILVER_NUGGET,
            ARSENIC_NUGGET,
            CHROMIUM_NUGGET,
            COBALT_NUGGET,
            LANTHANUM_NUGGET,
            NICKEL_NUGGET,
            TITANIUM_NUGGET,
            TUNGSTEN_NUGGET,
            URANIUM_NUGGET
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
            PHOSGENE_BUCKET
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
