package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import java.util.List;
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

    public static final DeferredItem<BlockItem> TAR_SAND =
            ITEMS.registerSimpleBlockItem("tar_sand", ModBlocks.TAR_SAND);
    public static final DeferredItem<BlockItem> SPODUMENE =
            ITEMS.registerSimpleBlockItem("spodumene", ModBlocks.SPODUMENE);
    public static final DeferredItem<BlockItem> PHOSPHORATE =
            ITEMS.registerSimpleBlockItem("phosphorate", ModBlocks.PHOSPHORATE);
    public static final DeferredItem<BlockItem> GYPSUM =
            ITEMS.registerSimpleBlockItem("gypsum", ModBlocks.GYPSUM);
    public static final DeferredItem<BlockItem> SALT =
            ITEMS.registerSimpleBlockItem("salt", ModBlocks.SALT);
    public static final DeferredItem<BlockItem> ALKALI_SALT =
            ITEMS.registerSimpleBlockItem("alkali_salt", ModBlocks.ALKALI_SALT);

    public static final DeferredItem<BlockItem> LIMESTONE =
            ITEMS.registerSimpleBlockItem("limestone", ModBlocks.LIMESTONE);
    public static final DeferredItem<BlockItem> QUICKLIME =
            ITEMS.registerSimpleBlockItem("quicklime", ModBlocks.QUICKLIME);
    public static final DeferredItem<BlockItem> SLACKED_LIME =
            ITEMS.registerSimpleBlockItem("slacked_lime", ModBlocks.SLACKED_LIME);
    public static final DeferredItem<BlockItem> POTASH =
            ITEMS.registerSimpleBlockItem("potash", ModBlocks.POTASH);
    public static final DeferredItem<BlockItem> SODA_ASH =
            ITEMS.registerSimpleBlockItem("soda_ash", ModBlocks.SODA_ASH);
    public static final DeferredItem<BlockItem> FLUORITE =
            ITEMS.registerSimpleBlockItem("fluorite", ModBlocks.FLUORITE);
    public static final DeferredItem<BlockItem> LITHIUM_CARBONATE =
            ITEMS.registerSimpleBlockItem("lithium_carbonate", ModBlocks.LITHIUM_CARBONATE);
    public static final DeferredItem<BlockItem> POTASSIUM_HYDROXIDE =
            ITEMS.registerSimpleBlockItem("potassium_hydroxide", ModBlocks.POTASSIUM_HYDROXIDE);
    public static final DeferredItem<BlockItem> SODIUM_HYDROXIDE =
            ITEMS.registerSimpleBlockItem("sodium_hydroxide", ModBlocks.SODIUM_HYDROXIDE);
    public static final DeferredItem<BlockItem> LITHIUM_HYDROXIDE =
            ITEMS.registerSimpleBlockItem("lithium_hydroxide", ModBlocks.LITHIUM_HYDROXIDE);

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
            NATURAL_GAS_BUCKET,
            HYDROGEN_BUCKET,
            HELIUM_BUCKET,
            NITROGEN_BUCKET,
            CARBON_MONOXIDE_BUCKET,
            AMMONIA_BUCKET,
            HYDROGEN_SULFIDE_BUCKET,
            STEAM_BUCKET
    );

    private static DeferredItem<BucketItem> registerBucket(String name, DeferredHolder<Fluid, FlowingFluid> fluid) {
        return ITEMS.register(
                name,
                () -> new BucketItem(
                        fluid.get(),
                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)
                )
        );
    }

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
