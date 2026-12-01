package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.worldgen.BrineLakeFeature;
import com.garube.extractiveindustries.worldgen.CarbonMonoxideCaveFeature;
import com.garube.extractiveindustries.worldgen.CarbonMonoxideMineshaftFeature;
import com.garube.extractiveindustries.worldgen.FluidPocketConfiguration;
import com.garube.extractiveindustries.worldgen.FluidPocketFeature;
import com.garube.extractiveindustries.worldgen.GasCraterFeature;
import com.garube.extractiveindustries.worldgen.OilSpringFeature;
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

    public static final DeferredHolder<Feature<?>, OilSpringFeature> OIL_SPRING = FEATURES.register(
            "oil_spring",
            () -> new OilSpringFeature(FluidPocketConfiguration.CODEC)
    );

    public static final DeferredHolder<Feature<?>, GasCraterFeature> GAS_CRATER = FEATURES.register(
            "gas_crater",
            () -> new GasCraterFeature(FluidPocketConfiguration.CODEC)
    );

    private ModFeatures() {
    }

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
