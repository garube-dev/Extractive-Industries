package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.fluid.CustomFluidType;
import com.garube.extractiveindustries.fluid.SolutionData;
import com.garube.extractiveindustries.fluid.SolutionFluidType;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3f;

public final class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ExtractiveIndustries.MODID);

    private static final ResourceLocation OIL_STILL = ExtractiveIndustries.id("block/fluid/crude_oil_still");
    private static final ResourceLocation OIL_FLOW = ExtractiveIndustries.id("block/fluid/crude_oil_flow");
    private static final ResourceLocation GAS_STILL = ExtractiveIndustries.id("block/fluid/natural_gas_still");
    private static final ResourceLocation GAS_FLOW = ExtractiveIndustries.id("block/fluid/natural_gas_flow");
    private static final ResourceLocation WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation WATER_FLOW = ResourceLocation.withDefaultNamespace("block/water_flow");
    private static final ResourceLocation WATER_OVERLAY = ResourceLocation.withDefaultNamespace("block/water_overlay");

    private static final double LAVA_MOTION_SCALE = 0.0023333333333333335D;

    public static final DeferredHolder<FluidType, CustomFluidType> LIGHT_CRUDE_OIL = registerOil(
            "light_crude_oil", 850, 1800, 0xFF3E2914
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HEAVY_CRUDE_OIL = registerOil(
            "heavy_crude_oil", 960, 4500, 0xFF1A1412
    );
    public static final DeferredHolder<FluidType, CustomFluidType> SOUR_CRUDE_OIL = registerOil(
            "sour_crude_oil", 910, 2600, 0xFF352F14
    );
    public static final DeferredHolder<FluidType, CustomFluidType> BRINE = registerOil(
            "brine", 1200, 2200, 0xFF9AD4CB
    );
    public static final DeferredHolder<FluidType, CustomFluidType> CAUSTIC_BRINE = registerOil(
            "caustic_brine", 1320, 2400, 0xFF84E2B4
    );
    public static final DeferredHolder<FluidType, SolutionFluidType> SOLUTION = FLUID_TYPES.register(
            "solution",
            () -> new SolutionFluidType(
                    FluidType.Properties.create()
                            .descriptionId("fluid." + ExtractiveIndustries.MODID + ".solution")
                            .density(1050)
                            .viscosity(1050)
                            .temperature(300)
                            .fallDistanceModifier(0.0F)
                            .canSwim(true)
                            .canDrown(true)
                            .canExtinguish(true)
                            .canHydrate(false)
                            .canConvertToSource(false)
                            .supportsBoating(true)
                            .pathType(PathType.WATER)
                            .adjacentPathType(PathType.WATER_BORDER)
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
                    WATER_STILL,
                    WATER_FLOW,
                    WATER_OVERLAY,
                    SolutionData.BASE_WATER_TINT,
                    argbToFogColor(SolutionData.BASE_WATER_TINT)
            )
    );
    public static final DeferredHolder<FluidType, CustomFluidType> ETHANOL = registerLiquid(
            "ethanol", 789, 1200, 295, 0xCCE6F4FA,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );
    public static final DeferredHolder<FluidType, CustomFluidType> NITRIC_ACID = registerLiquid(
            "nitric_acid", 1510, 1100, 295, 0xCCE8E29A,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );
    public static final DeferredHolder<FluidType, CustomFluidType> SULFURIC_ACID = registerLiquid(
            "sulfuric_acid", 1840, 2600, 295, 0xCCE6E8B8,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HYDROFLUORIC_ACID = registerLiquid(
            "hydrofluoric_acid", 1150, 1000, 295, 0xCCD8F0EE,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HYDROCHLORIC_ACID = registerLiquid(
            "hydrochloric_acid", 1180, 1050, 295, 0xCCE2F0C8,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );

    public static final DeferredHolder<FluidType, CustomFluidType> NATURAL_GAS = registerGas(
            "natural_gas", -350, 150, 0x99BFE6DC
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HYDROGEN = registerGas(
            "hydrogen", -900, 100, 0x998EB8FF
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HELIUM = registerGas(
            "helium", -800, 120, 0x99FFF0A8
    );
    public static final DeferredHolder<FluidType, CustomFluidType> NITROGEN = registerGas(
            "nitrogen", -50, 180, 0x99C7D8E8
    );
    public static final DeferredHolder<FluidType, CustomFluidType> CARBON_MONOXIDE = registerGas(
            "carbon_monoxide", 50, 180, 0x99B4B8BC
    );
    public static final DeferredHolder<FluidType, CustomFluidType> AMMONIA = registerGas(
            "ammonia", -400, 160, 0x99B8F0A8
    );
    public static final DeferredHolder<FluidType, CustomFluidType> HYDROGEN_SULFIDE = registerGas(
            "hydrogen_sulfide", 120, 180, 0x99CBD168
    );
    public static final DeferredHolder<FluidType, CustomFluidType> STEAM = registerGas(
            "steam", -600, 100, 373, 0x99F0F4F8
    );
    public static final DeferredHolder<FluidType, CustomFluidType> FLUORINE = registerGas(
            "fluorine", 120, 160, 0x99E8EE8A
    );
    public static final DeferredHolder<FluidType, CustomFluidType> CHLORINE = registerGas(
            "chlorine", 220, 170, 0x99A6D668
    );
    public static final DeferredHolder<FluidType, CustomFluidType> PHOSGENE = registerGas(
            "phosgene", 300, 180, 0x99CED6C4
    );
    public static final DeferredHolder<FluidType, CustomFluidType> OXYGEN = registerGas(
            "oxygen", 100, 160, 0x99BEE6FF
    );
    public static final DeferredHolder<FluidType, CustomFluidType> NEON = registerGas(
            "neon", -300, 130, 0x99FFB899
    );
    public static final DeferredHolder<FluidType, CustomFluidType> ARGON = registerGas(
            "argon", 150, 170, 0x99B8D8F0
    );
    public static final DeferredHolder<FluidType, CustomFluidType> KRYPTON = registerGas(
            "krypton", 250, 180, 0x999EC8E8
    );
    public static final DeferredHolder<FluidType, CustomFluidType> XENON = registerGas(
            "xenon", 350, 190, 0x998EAEDB
    );
    public static final DeferredHolder<FluidType, CustomFluidType> RADON = registerGas(
            "radon", 500, 200, 0x998EB89E
    );
    public static final DeferredHolder<FluidType, CustomFluidType> BROMINE = registerLiquid(
            "bromine", 3120, 1500, 295, 0xEE7A1B12,
            WATER_STILL, WATER_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );
    public static final DeferredHolder<FluidType, CustomFluidType> MERCURY = registerLiquid(
            "mercury", 13534, 1550, 295, 0xFFC4C8D4,
            OIL_STILL, OIL_FLOW, SoundEvents.BUCKET_FILL, SoundEvents.BUCKET_EMPTY
    );

    public static final List<DeferredHolder<FluidType, CustomFluidType>> ALL = List.of(
            LIGHT_CRUDE_OIL,
            HEAVY_CRUDE_OIL,
            SOUR_CRUDE_OIL,
            BRINE,
            CAUSTIC_BRINE,
            ETHANOL,
            NITRIC_ACID,
            SULFURIC_ACID,
            HYDROFLUORIC_ACID,
            HYDROCHLORIC_ACID,
            NATURAL_GAS,
            HYDROGEN,
            HELIUM,
            NITROGEN,
            CARBON_MONOXIDE,
            AMMONIA,
            HYDROGEN_SULFIDE,
            STEAM,
            FLUORINE,
            CHLORINE,
            PHOSGENE,
            OXYGEN,
            NEON,
            ARGON,
            BROMINE,
            KRYPTON,
            XENON,
            MERCURY,
            RADON
    );

    private static DeferredHolder<FluidType, CustomFluidType> registerOil(
            String name,
            int density,
            int viscosity,
            int tintColor
    ) {
        return registerLiquid(
                name, density, viscosity, 300, tintColor,
                OIL_STILL, OIL_FLOW, SoundEvents.BUCKET_FILL_LAVA, SoundEvents.BUCKET_EMPTY_LAVA
        );
    }

    private static DeferredHolder<FluidType, CustomFluidType> registerLiquid(
            String name,
            int density,
            int viscosity,
            int temperature,
            int tintColor,
            ResourceLocation stillTexture,
            ResourceLocation flowTexture,
            SoundEvent fillSound,
            SoundEvent emptySound
    ) {
        return FLUID_TYPES.register(
                name,
                () -> new CustomFluidType(
                        FluidType.Properties.create()
                                .descriptionId("fluid." + ExtractiveIndustries.MODID + "." + name)
                                .density(density)
                                .viscosity(viscosity)
                                .temperature(temperature)
                                .motionScale(LAVA_MOTION_SCALE)
                                .fallDistanceModifier(0.5F)
                                .canSwim(false)
                                .canDrown(false)
                                .canExtinguish(false)
                                .canHydrate(false)
                                .canConvertToSource(false)
                                .supportsBoating(false)
                                .pathType(PathType.LAVA)
                                .adjacentPathType(null)
                                .sound(SoundActions.BUCKET_FILL, fillSound)
                                .sound(SoundActions.BUCKET_EMPTY, emptySound),
                        stillTexture,
                        flowTexture,
                        WATER_OVERLAY,
                        tintColor,
                        argbToFogColor(tintColor),
                        false
                )
        );
    }

    private static DeferredHolder<FluidType, CustomFluidType> registerGas(
            String name,
            int density,
            int viscosity,
            int tintColor
    ) {
        return registerGas(name, density, viscosity, 295, tintColor);
    }

    private static DeferredHolder<FluidType, CustomFluidType> registerGas(
            String name,
            int density,
            int viscosity,
            int temperature,
            int tintColor
    ) {
        return FLUID_TYPES.register(
                name,
                () -> new CustomFluidType(
                        FluidType.Properties.create()
                                .descriptionId("fluid." + ExtractiveIndustries.MODID + "." + name)
                                .density(density)
                                .viscosity(viscosity)
                                .temperature(temperature)
                                .motionScale(0.01D)
                                .fallDistanceModifier(1.0F)
                                .canSwim(false)
                                .canDrown(true)
                                .canExtinguish(false)
                                .canHydrate(false)
                                .canConvertToSource(false)
                                .canPushEntity(false)
                                .supportsBoating(false)
                                .pathType(PathType.LAVA)
                                .adjacentPathType(null)
                                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY),
                        GAS_STILL,
                        GAS_FLOW,
                        WATER_OVERLAY,
                        tintColor,
                        argbToFogColor(tintColor),
                        true
                )
        );
    }

    private static Vector3f argbToFogColor(int argb) {
        float r = ((argb >> 16) & 0xFF) / 255.0F;
        float g = ((argb >> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        return new Vector3f(r, g, b);
    }

    private ModFluidTypes() {
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
    }
}
