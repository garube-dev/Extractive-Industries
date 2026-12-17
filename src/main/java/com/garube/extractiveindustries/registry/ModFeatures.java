package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.worldgen.BrineLakeFeature;
import com.garube.extractiveindustries.worldgen.CarbonMonoxideCaveFeature;
import com.garube.extractiveindustries.worldgen.CarbonMonoxideMineshaftFeature;
import com.garube.extractiveindustries.worldgen.ChlorineFloatingIslandFeature;
import com.garube.extractiveindustries.worldgen.ChlorineVentFeature;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
import com.garube.extractiveindustries.worldgen.FluidPocketFeature;
import com.garube.extractiveindustries.worldgen.GasCraterFeature;
import com.garube.extractiveindustries.worldgen.GeologicalVeinConfiguration;
import com.garube.extractiveindustries.worldgen.GeologicalVeinFeature;
import com.garube.extractiveindustries.worldgen.NetherBrinePoolFeature;
import com.garube.extractiveindustries.worldgen.OilSpringFeature;
import com.garube.extractiveindustries.worldgen.PairedOreVeinConfiguration;
import com.garube.extractiveindustries.worldgen.PairedOreVeinFeature;
import com.garube.extractiveindustries.worldgen.ProximityOreVeinConfiguration;
import com.garube.extractiveindustries.worldgen.ProximityOreVeinFeature;
import com.garube.extractiveindustries.worldgen.SaltPatchConfiguration;
import com.garube.extractiveindustries.worldgen.SaltPatchFeature;
import com.garube.extractiveindustries.worldgen.SaltStalagmiteFeature;
import com.garube.extractiveindustries.worldgen.SylvitePillarFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, ExtractiveIndustries.MODID);

    public static final DeferredHolder<Feature<?>, FluidPocketFeature> FLUID_POCKET = FEATURES.register(
            "fluid_pocket",
            () -> new FluidPocketFeature(FluidPocketConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, CarbonMonoxideCaveFeature> CARBON_MONOXIDE_CAVE = FEATURES.register(
            "carbon_monoxide_cave",
            () -> new CarbonMonoxideCaveFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, CarbonMonoxideMineshaftFeature> CARBON_MONOXIDE_MINESHAFT = FEATURES.register(
            "carbon_monoxide_mineshaft",
            () -> new CarbonMonoxideMineshaftFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, BrineLakeFeature> BRINE_LAKE = FEATURES.register(
            "brine_lake",
            () -> new BrineLakeFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, SaltPatchFeature> SALT_PATCH = FEATURES.register(
            "salt_patch",
            () -> new SaltPatchFeature(SaltPatchConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, OilSpringFeature> OIL_SPRING = FEATURES.register(
            "oil_spring",
            () -> new OilSpringFeature(FluidPocketConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, GasCraterFeature> GAS_CRATER = FEATURES.register(
            "gas_crater",
            () -> new GasCraterFeature(FluidPocketConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, NetherBrinePoolFeature> NETHER_BRINE_POOL = FEATURES.register(
            "nether_brine_pool",
            () -> new NetherBrinePoolFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, SaltStalagmiteFeature> SALT_STALAGMITE = FEATURES.register(
            "salt_stalagmite",
            () -> new SaltStalagmiteFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, SylvitePillarFeature> SYLVITE_PILLAR = FEATURES.register(
            "sylvite_pillar",
            () -> new SylvitePillarFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, ChlorineVentFeature> CHLORINE_VENT = FEATURES.register(
            "chlorine_vent",
            () -> new ChlorineVentFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, ChlorineFloatingIslandFeature> CHLORINE_FLOATING_ISLAND = FEATURES.register(
            "chlorine_floating_island",
            () -> new ChlorineFloatingIslandFeature(NoneFeatureConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, PairedOreVeinFeature> PAIRED_ORE_VEIN = FEATURES.register(
            "paired_ore_vein",
            () -> new PairedOreVeinFeature(PairedOreVeinConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, ProximityOreVeinFeature> PROXIMITY_ORE_VEIN = FEATURES.register(
            "proximity_ore_vein",
            () -> new ProximityOreVeinFeature(ProximityOreVeinConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, GeologicalVeinFeature> GEOLOGICAL_VEIN = FEATURES.register(
            "geological_vein",
            () -> new GeologicalVeinFeature(GeologicalVeinConfiguration.CODEC)
    );

    private ModFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
