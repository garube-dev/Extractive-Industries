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
    public static final DeferredItem<BlockItem> SPODUMENE = mineralItem(ModMineralBlocks.SPODUMENE);
    public static final DeferredItem<BlockItem> PHOSPHORATE = mineralItem(ModMineralBlocks.PHOSPHORATE);
    public static final DeferredItem<BlockItem> GYPSUM = mineralItem(ModMineralBlocks.GYPSUM);
    public static final DeferredItem<BlockItem> SALT = mineralItem(ModMineralBlocks.SALT);
    public static final DeferredItem<BlockItem> ALKALI_SALT = mineralItem(ModMineralBlocks.ALKALI_SALT);
    public static final DeferredItem<BlockItem> LIMESTONE = mineralItem(ModMineralBlocks.LIMESTONE);
    public static final DeferredItem<BlockItem> QUICKLIME = mineralItem(ModMineralBlocks.QUICKLIME);
    public static final DeferredItem<BlockItem> SLACKED_LIME = mineralItem(ModMineralBlocks.SLACKED_LIME);
    public static final DeferredItem<BlockItem> POTASH = mineralItem(ModMineralBlocks.POTASH);
    public static final DeferredItem<BlockItem> SODA_ASH = mineralItem(ModMineralBlocks.SODA_ASH);
    public static final DeferredItem<BlockItem> FLUORITE = mineralItem(ModMineralBlocks.FLUORITE);
    public static final DeferredItem<BlockItem> LITHIUM_CARBONATE = mineralItem(ModMineralBlocks.LITHIUM_CARBONATE);
    public static final DeferredItem<BlockItem> POTASSIUM_HYDROXIDE = mineralItem(ModMineralBlocks.POTASSIUM_HYDROXIDE);
    public static final DeferredItem<BlockItem> SODIUM_HYDROXIDE = mineralItem(ModMineralBlocks.SODIUM_HYDROXIDE);
    public static final DeferredItem<BlockItem> LITHIUM_HYDROXIDE = mineralItem(ModMineralBlocks.LITHIUM_HYDROXIDE);
    public static final DeferredItem<BlockItem> CHROMITE_ORE = mineralItem(ModMineralBlocks.CHROMITE_ORE);
    public static final DeferredItem<BlockItem> CORUNDUM_RUBY_ORE = mineralItem(ModMineralBlocks.CORUNDUM_RUBY_ORE);
    public static final DeferredItem<BlockItem> CORUNDUM_SAPPHIRE_ORE = mineralItem(ModMineralBlocks.CORUNDUM_SAPPHIRE_ORE);
    public static final DeferredItem<BlockItem> BAUXITE_ORE = mineralItem(ModMineralBlocks.BAUXITE_ORE);
    public static final DeferredItem<BlockItem> QUARTZ_ORE = mineralItem(ModMineralBlocks.QUARTZ_ORE);
    public static final DeferredItem<BlockItem> QUARTZITE = mineralItem(ModMineralBlocks.QUARTZITE);
    public static final DeferredItem<BlockItem> BASTNASITE_ORE = mineralItem(ModMineralBlocks.BASTNASITE_ORE);
    public static final DeferredItem<BlockItem> MONAZITE_ORE = mineralItem(ModMineralBlocks.MONAZITE_ORE);
    public static final DeferredItem<BlockItem> WOLFRAMITE_ORE = mineralItem(ModMineralBlocks.WOLFRAMITE_ORE);
    public static final DeferredItem<BlockItem> GALENA_ORE = mineralItem(ModMineralBlocks.GALENA_ORE);
    public static final DeferredItem<BlockItem> SPHALERITE_ORE = mineralItem(ModMineralBlocks.SPHALERITE_ORE);
    public static final DeferredItem<BlockItem> PITCHBLENDE_ORE = mineralItem(ModMineralBlocks.PITCHBLENDE_ORE);
    public static final DeferredItem<BlockItem> KAOLINITE = mineralItem(ModMineralBlocks.KAOLINITE);
    public static final DeferredItem<BlockItem> FIREBRICK = mineralItem(ModMineralBlocks.FIREBRICK);
    public static final DeferredItem<BlockItem> CERAMIC_FIBER = mineralItem(ModMineralBlocks.CERAMIC_FIBER);

    public static final DeferredItem<Item> RAW_WOLFRAMITE = registerSimpleItem("raw_wolframite");
    public static final DeferredItem<Item> RAW_BAUXITE = registerSimpleItem("raw_bauxite");
    public static final DeferredItem<Item> RAW_CHROMITE = registerSimpleItem("raw_chromite");
    public static final DeferredItem<Item> RAW_GALENA = registerSimpleItem("raw_galena");
    public static final DeferredItem<Item> RAW_BASNASITE = registerSimpleItem("raw_basnasite");

    public static final DeferredItem<Item> APATITE = registerSimpleItem("apatite");
    public static final DeferredItem<Item> SPODUMENE_GEM = registerSimpleItem("spodumene_gem");
    public static final DeferredItem<Item> SAPPHIRE = registerSimpleItem("sapphire");
    public static final DeferredItem<Item> RUBY = registerSimpleItem("ruby");
    public static final DeferredItem<Item> FLUORITE_GEM = registerSimpleItem("fluorite_gem");
    public static final DeferredItem<Item> MONAZITE = registerSimpleItem("monazite");

    public static final DeferredItem<Item> LIMESTONE_DUST = registerSimpleItem("limestone_dust");
    public static final DeferredItem<Item> QUICKLIME_DUST = registerSimpleItem("quicklime_dust");
    public static final DeferredItem<Item> SLACKED_LIME_DUST = registerSimpleItem("slacked_lime_dust");
    public static final DeferredItem<Item> POTASH_DUST = registerSimpleItem("potash_dust");
    public static final DeferredItem<Item> SODA_ASH_DUST = registerSimpleItem("soda_ash_dust");
    public static final DeferredItem<Item> SALT_DUST = registerSimpleItem("salt_dust");
    public static final DeferredItem<Item> GYPSUM_DUST = registerSimpleItem("gypsum_dust");
    public static final DeferredItem<Item> ALKALI_SALT_DUST = registerSimpleItem("alkali_salt_dust");
    public static final DeferredItem<Item> LITHIUM_CARBONATE_DUST = registerSimpleItem("lithium_carbonate_dust");
    public static final DeferredItem<Item> LITHIUM_HYDROXIDE_DUST = registerSimpleItem("lithium_hydroxide_dust");
    public static final DeferredItem<Item> POTASSIUM_HYDROXIDE_DUST = registerSimpleItem("potassium_hydroxide_dust");
    public static final DeferredItem<Item> SODIUM_HYDROXIDE_DUST = registerSimpleItem("sodium_hydroxide_dust");
    public static final DeferredItem<Item> KAOLIN_DUST = registerSimpleItem("kaolin_dust");

    public static final List<DeferredItem<Item>> RAW_MATERIALS = List.of(
            RAW_WOLFRAMITE,
            RAW_BAUXITE,
            RAW_CHROMITE,
            RAW_GALENA,
            RAW_BASNASITE
    );

    public static final List<DeferredItem<Item>> GEMSTONES = List.of(
            APATITE,
            SPODUMENE_GEM,
            SAPPHIRE,
            RUBY,
            FLUORITE_GEM,
            MONAZITE
    );

    public static final List<DeferredItem<Item>> DUSTS = List.of(
            LIMESTONE_DUST,
            QUICKLIME_DUST,
            SLACKED_LIME_DUST,
            POTASH_DUST,
            SODA_ASH_DUST,
            SALT_DUST,
            GYPSUM_DUST,
            ALKALI_SALT_DUST,
            LITHIUM_CARBONATE_DUST,
            LITHIUM_HYDROXIDE_DUST,
            POTASSIUM_HYDROXIDE_DUST,
            SODIUM_HYDROXIDE_DUST,
            KAOLIN_DUST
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
