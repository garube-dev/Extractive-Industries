package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.fluid.CustomFluidType;
import com.garube.extractiveindustries.fluid.FiniteLavaFlowingFluid;
import com.garube.extractiveindustries.fluid.GasFlowingFluid;
import com.garube.extractiveindustries.fluid.NonReplenishingWaterFluid;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, ExtractiveIndustries.MODID);

    public static final DeferredHolder<Fluid, FlowingFluid> LIGHT_CRUDE_OIL =
            registerLiquidSource("light_crude_oil", ModFluids::lightCrudeOilProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_LIGHT_CRUDE_OIL =
            registerLiquidFlowing("flowing_light_crude_oil", ModFluids::lightCrudeOilProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HEAVY_CRUDE_OIL =
            registerLiquidSource("heavy_crude_oil", ModFluids::heavyCrudeOilProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HEAVY_CRUDE_OIL =
            registerLiquidFlowing("flowing_heavy_crude_oil", ModFluids::heavyCrudeOilProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> SOUR_CRUDE_OIL =
            registerLiquidSource("sour_crude_oil", ModFluids::sourCrudeOilProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SOUR_CRUDE_OIL =
            registerLiquidFlowing("flowing_sour_crude_oil", ModFluids::sourCrudeOilProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> BRINE =
            registerLiquidSource("brine", ModFluids::brineProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_BRINE =
            registerLiquidFlowing("flowing_brine", ModFluids::brineProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> CAUSTIC_BRINE =
            registerLiquidSource("caustic_brine", ModFluids::causticBrineProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CAUSTIC_BRINE =
            registerLiquidFlowing("flowing_caustic_brine", ModFluids::causticBrineProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> SOLUTION =
            FLUIDS.register("solution", () -> new NonReplenishingWaterFluid.Source(solutionProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SOLUTION =
            FLUIDS.register("flowing_solution", () -> new NonReplenishingWaterFluid.Flowing(solutionProperties()));

    public static final DeferredHolder<Fluid, FlowingFluid> ETHANOL =
            registerLiquidSource("ethanol", ModFluids::ethanolProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ETHANOL =
            registerLiquidFlowing("flowing_ethanol", ModFluids::ethanolProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> NITRIC_ACID =
            registerLiquidSource("nitric_acid", ModFluids::nitricAcidProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NITRIC_ACID =
            registerLiquidFlowing("flowing_nitric_acid", ModFluids::nitricAcidProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> SULFURIC_ACID =
            registerLiquidSource("sulfuric_acid", ModFluids::sulfuricAcidProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SULFURIC_ACID =
            registerLiquidFlowing("flowing_sulfuric_acid", ModFluids::sulfuricAcidProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HYDROFLUORIC_ACID =
            registerLiquidSource("hydrofluoric_acid", ModFluids::hydrofluoricAcidProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HYDROFLUORIC_ACID =
            registerLiquidFlowing("flowing_hydrofluoric_acid", ModFluids::hydrofluoricAcidProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HYDROCHLORIC_ACID =
            registerLiquidSource("hydrochloric_acid", ModFluids::hydrochloricAcidProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HYDROCHLORIC_ACID =
            registerLiquidFlowing("flowing_hydrochloric_acid", ModFluids::hydrochloricAcidProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> NATURAL_GAS =
            registerGasSource("natural_gas", ModFluids::naturalGasProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NATURAL_GAS =
            registerGasFlowing("flowing_natural_gas", ModFluids::naturalGasProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HYDROGEN =
            registerGasSource("hydrogen", ModFluids::hydrogenProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HYDROGEN =
            registerGasFlowing("flowing_hydrogen", ModFluids::hydrogenProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HELIUM =
            registerGasSource("helium", ModFluids::heliumProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HELIUM =
            registerGasFlowing("flowing_helium", ModFluids::heliumProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> NITROGEN =
            registerGasSource("nitrogen", ModFluids::nitrogenProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NITROGEN =
            registerGasFlowing("flowing_nitrogen", ModFluids::nitrogenProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> CARBON_MONOXIDE =
            registerLiquidSource("carbon_monoxide", ModFluids::carbonMonoxideProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CARBON_MONOXIDE =
            registerLiquidFlowing("flowing_carbon_monoxide", ModFluids::carbonMonoxideProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> AMMONIA =
            registerGasSource("ammonia", ModFluids::ammoniaProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_AMMONIA =
            registerGasFlowing("flowing_ammonia", ModFluids::ammoniaProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> HYDROGEN_SULFIDE =
            registerLiquidSource("hydrogen_sulfide", ModFluids::hydrogenSulfideProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HYDROGEN_SULFIDE =
            registerLiquidFlowing("flowing_hydrogen_sulfide", ModFluids::hydrogenSulfideProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> STEAM =
            registerGasSource("steam", ModFluids::steamProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_STEAM =
            registerGasFlowing("flowing_steam", ModFluids::steamProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> FLUORINE =
            registerGasSource("fluorine", ModFluids::fluorineProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_FLUORINE =
            registerGasFlowing("flowing_fluorine", ModFluids::fluorineProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> CHLORINE =
            registerGasSource("chlorine", ModFluids::chlorineProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CHLORINE =
            registerGasFlowing("flowing_chlorine", ModFluids::chlorineProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> PHOSGENE =
            registerGasSource("phosgene", ModFluids::phosgeneProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_PHOSGENE =
            registerGasFlowing("flowing_phosgene", ModFluids::phosgeneProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> OXYGEN =
            registerLiquidSource("oxygen", ModFluids::oxygenProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_OXYGEN =
            registerLiquidFlowing("flowing_oxygen", ModFluids::oxygenProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> NEON =
            registerGasSource("neon", ModFluids::neonProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NEON =
            registerGasFlowing("flowing_neon", ModFluids::neonProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> ARGON =
            registerLiquidSource("argon", ModFluids::argonProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ARGON =
            registerLiquidFlowing("flowing_argon", ModFluids::argonProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> BROMINE =
            registerLiquidSource("bromine", ModFluids::bromineProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_BROMINE =
            registerLiquidFlowing("flowing_bromine", ModFluids::bromineProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> KRYPTON =
            registerLiquidSource("krypton", ModFluids::kryptonProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_KRYPTON =
            registerLiquidFlowing("flowing_krypton", ModFluids::kryptonProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> XENON =
            registerLiquidSource("xenon", ModFluids::xenonProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_XENON =
            registerLiquidFlowing("flowing_xenon", ModFluids::xenonProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> MERCURY =
            registerLiquidSource("mercury", ModFluids::mercuryProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_MERCURY =
            registerLiquidFlowing("flowing_mercury", ModFluids::mercuryProperties);

    public static final DeferredHolder<Fluid, FlowingFluid> RADON =
            registerLiquidSource("radon", ModFluids::radonProperties);
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_RADON =
            registerLiquidFlowing("flowing_radon", ModFluids::radonProperties);

    public record FluidEntry(
            String name,
            DeferredHolder<Fluid, FlowingFluid> source,
            DeferredHolder<Fluid, FlowingFluid> flowing,
            Supplier<CustomFluidType> fluidType,
            Supplier<LiquidBlock> block,
            Supplier<BucketItem> bucket,
            boolean gas
    ) {
    }

    public static List<FluidEntry> entries() {
        return List.of(
                new FluidEntry("light_crude_oil", LIGHT_CRUDE_OIL, FLOWING_LIGHT_CRUDE_OIL,
                        ModFluidTypes.LIGHT_CRUDE_OIL, ModBlocks.LIGHT_CRUDE_OIL_BLOCK, ModItems.LIGHT_CRUDE_OIL_BUCKET, false),
                new FluidEntry("heavy_crude_oil", HEAVY_CRUDE_OIL, FLOWING_HEAVY_CRUDE_OIL,
                        ModFluidTypes.HEAVY_CRUDE_OIL, ModBlocks.HEAVY_CRUDE_OIL_BLOCK, ModItems.HEAVY_CRUDE_OIL_BUCKET, false),
                new FluidEntry("sour_crude_oil", SOUR_CRUDE_OIL, FLOWING_SOUR_CRUDE_OIL,
                        ModFluidTypes.SOUR_CRUDE_OIL, ModBlocks.SOUR_CRUDE_OIL_BLOCK, ModItems.SOUR_CRUDE_OIL_BUCKET, false),
                new FluidEntry("brine", BRINE, FLOWING_BRINE,
                        ModFluidTypes.BRINE, ModBlocks.BRINE_BLOCK, ModItems.BRINE_BUCKET, false),
                new FluidEntry("ethanol", ETHANOL, FLOWING_ETHANOL,
                        ModFluidTypes.ETHANOL, ModBlocks.ETHANOL_BLOCK, ModItems.ETHANOL_BUCKET, false),
                new FluidEntry("nitric_acid", NITRIC_ACID, FLOWING_NITRIC_ACID,
                        ModFluidTypes.NITRIC_ACID, ModBlocks.NITRIC_ACID_BLOCK, ModItems.NITRIC_ACID_BUCKET, false),
                new FluidEntry("sulfuric_acid", SULFURIC_ACID, FLOWING_SULFURIC_ACID,
                        ModFluidTypes.SULFURIC_ACID, ModBlocks.SULFURIC_ACID_BLOCK, ModItems.SULFURIC_ACID_BUCKET, false),
                new FluidEntry("hydrofluoric_acid", HYDROFLUORIC_ACID, FLOWING_HYDROFLUORIC_ACID,
                        ModFluidTypes.HYDROFLUORIC_ACID, ModBlocks.HYDROFLUORIC_ACID_BLOCK, ModItems.HYDROFLUORIC_ACID_BUCKET, false),
                new FluidEntry("hydrochloric_acid", HYDROCHLORIC_ACID, FLOWING_HYDROCHLORIC_ACID,
                        ModFluidTypes.HYDROCHLORIC_ACID, ModBlocks.HYDROCHLORIC_ACID_BLOCK, ModItems.HYDROCHLORIC_ACID_BUCKET, false),
                new FluidEntry("natural_gas", NATURAL_GAS, FLOWING_NATURAL_GAS,
                        ModFluidTypes.NATURAL_GAS, ModBlocks.NATURAL_GAS_BLOCK, ModItems.NATURAL_GAS_BUCKET, true),
                new FluidEntry("hydrogen", HYDROGEN, FLOWING_HYDROGEN,
                        ModFluidTypes.HYDROGEN, ModBlocks.HYDROGEN_BLOCK, ModItems.HYDROGEN_BUCKET, true),
                new FluidEntry("helium", HELIUM, FLOWING_HELIUM,
                        ModFluidTypes.HELIUM, ModBlocks.HELIUM_BLOCK, ModItems.HELIUM_BUCKET, true),
                new FluidEntry("nitrogen", NITROGEN, FLOWING_NITROGEN,
                        ModFluidTypes.NITROGEN, ModBlocks.NITROGEN_BLOCK, ModItems.NITROGEN_BUCKET, true),
                new FluidEntry("carbon_monoxide", CARBON_MONOXIDE, FLOWING_CARBON_MONOXIDE,
                        ModFluidTypes.CARBON_MONOXIDE, ModBlocks.CARBON_MONOXIDE_BLOCK, ModItems.CARBON_MONOXIDE_BUCKET, true),
                new FluidEntry("ammonia", AMMONIA, FLOWING_AMMONIA,
                        ModFluidTypes.AMMONIA, ModBlocks.AMMONIA_BLOCK, ModItems.AMMONIA_BUCKET, true),
                new FluidEntry("hydrogen_sulfide", HYDROGEN_SULFIDE, FLOWING_HYDROGEN_SULFIDE,
                        ModFluidTypes.HYDROGEN_SULFIDE, ModBlocks.HYDROGEN_SULFIDE_BLOCK, ModItems.HYDROGEN_SULFIDE_BUCKET, true),
                new FluidEntry("steam", STEAM, FLOWING_STEAM,
                        ModFluidTypes.STEAM, ModBlocks.STEAM_BLOCK, ModItems.STEAM_BUCKET, true),
                new FluidEntry("fluorine", FLUORINE, FLOWING_FLUORINE,
                        ModFluidTypes.FLUORINE, ModBlocks.FLUORINE_BLOCK, ModItems.FLUORINE_BUCKET, true),
                new FluidEntry("chlorine", CHLORINE, FLOWING_CHLORINE,
                        ModFluidTypes.CHLORINE, ModBlocks.CHLORINE_BLOCK, ModItems.CHLORINE_BUCKET, true),
                new FluidEntry("phosgene", PHOSGENE, FLOWING_PHOSGENE,
                        ModFluidTypes.PHOSGENE, ModBlocks.PHOSGENE_BLOCK, ModItems.PHOSGENE_BUCKET, true),
                new FluidEntry("oxygen", OXYGEN, FLOWING_OXYGEN,
                        ModFluidTypes.OXYGEN, ModBlocks.OXYGEN_BLOCK, ModItems.OXYGEN_BUCKET, true),
                new FluidEntry("neon", NEON, FLOWING_NEON,
                        ModFluidTypes.NEON, ModBlocks.NEON_BLOCK, ModItems.NEON_BUCKET, true),
                new FluidEntry("argon", ARGON, FLOWING_ARGON,
                        ModFluidTypes.ARGON, ModBlocks.ARGON_BLOCK, ModItems.ARGON_BUCKET, true),
                new FluidEntry("bromine", BROMINE, FLOWING_BROMINE,
                        ModFluidTypes.BROMINE, ModBlocks.BROMINE_BLOCK, ModItems.BROMINE_BUCKET, false),
                new FluidEntry("krypton", KRYPTON, FLOWING_KRYPTON,
                        ModFluidTypes.KRYPTON, ModBlocks.KRYPTON_BLOCK, ModItems.KRYPTON_BUCKET, true),
                new FluidEntry("xenon", XENON, FLOWING_XENON,
                        ModFluidTypes.XENON, ModBlocks.XENON_BLOCK, ModItems.XENON_BUCKET, true),
                new FluidEntry("mercury", MERCURY, FLOWING_MERCURY,
                        ModFluidTypes.MERCURY, ModBlocks.MERCURY_BLOCK, ModItems.MERCURY_BUCKET, false),
                new FluidEntry("radon", RADON, FLOWING_RADON,
                        ModFluidTypes.RADON, ModBlocks.RADON_BLOCK, ModItems.RADON_BUCKET, true)
        );
    }

    private static DeferredHolder<Fluid, FlowingFluid> registerLiquidSource(
            String name, Supplier<BaseFlowingFluid.Properties> props
    ) {
        return FLUIDS.register(name, () -> new FiniteLavaFlowingFluid.Source(props.get()));
    }

    private static DeferredHolder<Fluid, FlowingFluid> registerLiquidFlowing(
            String name, Supplier<BaseFlowingFluid.Properties> props
    ) {
        return FLUIDS.register(name, () -> new FiniteLavaFlowingFluid.Flowing(props.get()));
    }

    private static DeferredHolder<Fluid, FlowingFluid> registerGasSource(
            String name, Supplier<BaseFlowingFluid.Properties> props
    ) {
        return FLUIDS.register(name, () -> new GasFlowingFluid.Source(props.get()));
    }

    private static DeferredHolder<Fluid, FlowingFluid> registerGasFlowing(
            String name, Supplier<BaseFlowingFluid.Properties> props
    ) {
        return FLUIDS.register(name, () -> new GasFlowingFluid.Flowing(props.get()));
    }

    private static BaseFlowingFluid.Properties fluidProperties(
            Supplier<? extends net.neoforged.neoforge.fluids.FluidType> fluidType,
            Supplier<? extends Fluid> source,
            Supplier<? extends Fluid> flowing,
            Supplier<? extends LiquidBlock> block,
            Supplier<? extends BucketItem> bucket,
            int slopeFindDistance,
            int levelDecreasePerBlock,
            int tickRate,
            float explosionResistance
    ) {
        return new BaseFlowingFluid.Properties(fluidType, source, flowing)
                .slopeFindDistance(slopeFindDistance)
                .levelDecreasePerBlock(levelDecreasePerBlock)
                .tickRate(tickRate)
                .explosionResistance(explosionResistance)
                .block(block)
                .bucket(bucket);
    }

    private static BaseFlowingFluid.Properties lightCrudeOilProperties() {
        return fluidProperties(ModFluidTypes.LIGHT_CRUDE_OIL, LIGHT_CRUDE_OIL, FLOWING_LIGHT_CRUDE_OIL,
                ModBlocks.LIGHT_CRUDE_OIL_BLOCK, ModItems.LIGHT_CRUDE_OIL_BUCKET, 2, 2, 20, 100.0F);
    }

    private static BaseFlowingFluid.Properties heavyCrudeOilProperties() {
        return fluidProperties(ModFluidTypes.HEAVY_CRUDE_OIL, HEAVY_CRUDE_OIL, FLOWING_HEAVY_CRUDE_OIL,
                ModBlocks.HEAVY_CRUDE_OIL_BLOCK, ModItems.HEAVY_CRUDE_OIL_BUCKET, 2, 2, 30, 100.0F);
    }

    private static BaseFlowingFluid.Properties sourCrudeOilProperties() {
        return fluidProperties(ModFluidTypes.SOUR_CRUDE_OIL, SOUR_CRUDE_OIL, FLOWING_SOUR_CRUDE_OIL,
                ModBlocks.SOUR_CRUDE_OIL_BLOCK, ModItems.SOUR_CRUDE_OIL_BUCKET, 2, 2, 25, 100.0F);
    }

    private static BaseFlowingFluid.Properties brineProperties() {
        return fluidProperties(ModFluidTypes.BRINE, BRINE, FLOWING_BRINE,
                ModBlocks.BRINE_BLOCK, ModItems.BRINE_BUCKET, 2, 2, 20, 100.0F);
    }

    private static BaseFlowingFluid.Properties causticBrineProperties() {
        return fluidProperties(ModFluidTypes.CAUSTIC_BRINE, CAUSTIC_BRINE, FLOWING_CAUSTIC_BRINE,
                ModBlocks.CAUSTIC_BRINE_BLOCK, ModItems.BRINE_BUCKET, 2, 2, 20, 100.0F);
    }

    private static BaseFlowingFluid.Properties solutionProperties() {
        return fluidProperties(ModFluidTypes.SOLUTION, SOLUTION, FLOWING_SOLUTION,
                ModBlocks.SOLUTION_BLOCK, ModItems.SOLUTION_BUCKET, 4, 1, 5, 100.0F);
    }

    private static BaseFlowingFluid.Properties naturalGasProperties() {
        return fluidProperties(ModFluidTypes.NATURAL_GAS, NATURAL_GAS, FLOWING_NATURAL_GAS,
                ModBlocks.NATURAL_GAS_BLOCK, ModItems.NATURAL_GAS_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties hydrogenProperties() {
        return fluidProperties(ModFluidTypes.HYDROGEN, HYDROGEN, FLOWING_HYDROGEN,
                ModBlocks.HYDROGEN_BLOCK, ModItems.HYDROGEN_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties heliumProperties() {
        return fluidProperties(ModFluidTypes.HELIUM, HELIUM, FLOWING_HELIUM,
                ModBlocks.HELIUM_BLOCK, ModItems.HELIUM_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties nitrogenProperties() {
        return fluidProperties(ModFluidTypes.NITROGEN, NITROGEN, FLOWING_NITROGEN,
                ModBlocks.NITROGEN_BLOCK, ModItems.NITROGEN_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties carbonMonoxideProperties() {
        return fluidProperties(ModFluidTypes.CARBON_MONOXIDE, CARBON_MONOXIDE, FLOWING_CARBON_MONOXIDE,
                ModBlocks.CARBON_MONOXIDE_BLOCK, ModItems.CARBON_MONOXIDE_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties ammoniaProperties() {
        return fluidProperties(ModFluidTypes.AMMONIA, AMMONIA, FLOWING_AMMONIA,
                ModBlocks.AMMONIA_BLOCK, ModItems.AMMONIA_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties hydrogenSulfideProperties() {
        return fluidProperties(ModFluidTypes.HYDROGEN_SULFIDE, HYDROGEN_SULFIDE, FLOWING_HYDROGEN_SULFIDE,
                ModBlocks.HYDROGEN_SULFIDE_BLOCK, ModItems.HYDROGEN_SULFIDE_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties ethanolProperties() {
        return fluidProperties(ModFluidTypes.ETHANOL, ETHANOL, FLOWING_ETHANOL,
                ModBlocks.ETHANOL_BLOCK, ModItems.ETHANOL_BUCKET, 3, 2, 12, 100.0F);
    }

    private static BaseFlowingFluid.Properties steamProperties() {
        return fluidProperties(ModFluidTypes.STEAM, STEAM, FLOWING_STEAM,
                ModBlocks.STEAM_BLOCK, ModItems.STEAM_BUCKET, 2, 2, 8, 0.0F);
    }

    private static BaseFlowingFluid.Properties nitricAcidProperties() {
        return fluidProperties(ModFluidTypes.NITRIC_ACID, NITRIC_ACID, FLOWING_NITRIC_ACID,
                ModBlocks.NITRIC_ACID_BLOCK, ModItems.NITRIC_ACID_BUCKET, 3, 2, 12, 100.0F);
    }

    private static BaseFlowingFluid.Properties sulfuricAcidProperties() {
        return fluidProperties(ModFluidTypes.SULFURIC_ACID, SULFURIC_ACID, FLOWING_SULFURIC_ACID,
                ModBlocks.SULFURIC_ACID_BLOCK, ModItems.SULFURIC_ACID_BUCKET, 2, 2, 20, 100.0F);
    }

    private static BaseFlowingFluid.Properties hydrofluoricAcidProperties() {
        return fluidProperties(ModFluidTypes.HYDROFLUORIC_ACID, HYDROFLUORIC_ACID, FLOWING_HYDROFLUORIC_ACID,
                ModBlocks.HYDROFLUORIC_ACID_BLOCK, ModItems.HYDROFLUORIC_ACID_BUCKET, 3, 2, 10, 100.0F);
    }

    private static BaseFlowingFluid.Properties hydrochloricAcidProperties() {
        return fluidProperties(ModFluidTypes.HYDROCHLORIC_ACID, HYDROCHLORIC_ACID, FLOWING_HYDROCHLORIC_ACID,
                ModBlocks.HYDROCHLORIC_ACID_BLOCK, ModItems.HYDROCHLORIC_ACID_BUCKET, 3, 2, 12, 100.0F);
    }

    private static BaseFlowingFluid.Properties fluorineProperties() {
        return fluidProperties(ModFluidTypes.FLUORINE, FLUORINE, FLOWING_FLUORINE,
                ModBlocks.FLUORINE_BLOCK, ModItems.FLUORINE_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties chlorineProperties() {
        return fluidProperties(ModFluidTypes.CHLORINE, CHLORINE, FLOWING_CHLORINE,
                ModBlocks.CHLORINE_BLOCK, ModItems.CHLORINE_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties phosgeneProperties() {
        return fluidProperties(ModFluidTypes.PHOSGENE, PHOSGENE, FLOWING_PHOSGENE,
                ModBlocks.PHOSGENE_BLOCK, ModItems.PHOSGENE_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties oxygenProperties() {
        return fluidProperties(ModFluidTypes.OXYGEN, OXYGEN, FLOWING_OXYGEN,
                ModBlocks.OXYGEN_BLOCK, ModItems.OXYGEN_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties neonProperties() {
        return fluidProperties(ModFluidTypes.NEON, NEON, FLOWING_NEON,
                ModBlocks.NEON_BLOCK, ModItems.NEON_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties argonProperties() {
        return fluidProperties(ModFluidTypes.ARGON, ARGON, FLOWING_ARGON,
                ModBlocks.ARGON_BLOCK, ModItems.ARGON_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties bromineProperties() {
        return fluidProperties(ModFluidTypes.BROMINE, BROMINE, FLOWING_BROMINE,
                ModBlocks.BROMINE_BLOCK, ModItems.BROMINE_BUCKET, 3, 2, 12, 100.0F);
    }

    private static BaseFlowingFluid.Properties kryptonProperties() {
        return fluidProperties(ModFluidTypes.KRYPTON, KRYPTON, FLOWING_KRYPTON,
                ModBlocks.KRYPTON_BLOCK, ModItems.KRYPTON_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties xenonProperties() {
        return fluidProperties(ModFluidTypes.XENON, XENON, FLOWING_XENON,
                ModBlocks.XENON_BLOCK, ModItems.XENON_BUCKET, 2, 2, 10, 0.0F);
    }

    private static BaseFlowingFluid.Properties mercuryProperties() {
        return fluidProperties(ModFluidTypes.MERCURY, MERCURY, FLOWING_MERCURY,
                ModBlocks.MERCURY_BLOCK, ModItems.MERCURY_BUCKET, 2, 2, 15, 100.0F);
    }

    private static BaseFlowingFluid.Properties radonProperties() {
        return fluidProperties(ModFluidTypes.RADON, RADON, FLOWING_RADON,
                ModBlocks.RADON_BLOCK, ModItems.RADON_BUCKET, 2, 2, 10, 0.0F);
    }

    private ModFluids() {
    }

    public static void register(IEventBus modEventBus) {
        FLUIDS.register(modEventBus);
    }
}
