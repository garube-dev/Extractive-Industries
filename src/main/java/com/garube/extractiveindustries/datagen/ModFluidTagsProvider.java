package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModFluidTagsProvider extends FluidTagsProvider {
    public static final TagKey<Fluid> CRUDE_OIL = commonFluidTag("crude_oil");
    public static final TagKey<Fluid> LIGHT_CRUDE_OIL = commonFluidTag("light_crude_oil");
    public static final TagKey<Fluid> HEAVY_CRUDE_OIL = commonFluidTag("heavy_crude_oil");
    public static final TagKey<Fluid> SOUR_CRUDE_OIL = commonFluidTag("sour_crude_oil");
    public static final TagKey<Fluid> BRINE = commonFluidTag("brine");
    public static final TagKey<Fluid> CAUSTIC_BRINE = commonFluidTag("caustic_brine");
    public static final TagKey<Fluid> SOLUTION = commonFluidTag("solution");
    public static final TagKey<Fluid> ETHANOL = commonFluidTag("ethanol");
    public static final TagKey<Fluid> NITRIC_ACID = commonFluidTag("nitric_acid");
    public static final TagKey<Fluid> SULFURIC_ACID = commonFluidTag("sulfuric_acid");
    public static final TagKey<Fluid> HYDROFLUORIC_ACID = commonFluidTag("hydrofluoric_acid");
    public static final TagKey<Fluid> HYDROCHLORIC_ACID = commonFluidTag("hydrochloric_acid");
    public static final TagKey<Fluid> NATURAL_GAS = commonFluidTag("natural_gas");
    public static final TagKey<Fluid> HYDROGEN = commonFluidTag("hydrogen");
    public static final TagKey<Fluid> HELIUM = commonFluidTag("helium");
    public static final TagKey<Fluid> NITROGEN = commonFluidTag("nitrogen");
    public static final TagKey<Fluid> CARBON_MONOXIDE = commonFluidTag("carbon_monoxide");
    public static final TagKey<Fluid> AMMONIA = commonFluidTag("ammonia");
    public static final TagKey<Fluid> HYDROGEN_SULFIDE = commonFluidTag("hydrogen_sulfide");
    public static final TagKey<Fluid> STEAM = commonFluidTag("steam");
    public static final TagKey<Fluid> FLUORINE = commonFluidTag("fluorine");
    public static final TagKey<Fluid> CHLORINE = commonFluidTag("chlorine");
    public static final TagKey<Fluid> PHOSGENE = commonFluidTag("phosgene");

    private static TagKey<Fluid> commonFluidTag(String path) {
        return FluidTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public ModFluidTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            tag(commonFluidTag(entry.name()))
                    .add(entry.source().get(), entry.flowing().get());
            if (entry.gas()) {
                tag(ModTags.Fluids.COMMON_GASEOUS)
                        .add(entry.source().get(), entry.flowing().get());
                tag(ModTags.Fluids.GAS)
                        .add(entry.source().get(), entry.flowing().get());
            } else {
                tag(ModTags.Fluids.LIQUID)
                        .add(entry.source().get(), entry.flowing().get());
                tag(ModTags.Fluids.COMMON_LIQUID)
                        .add(entry.source().get(), entry.flowing().get());
            }
        }

        tag(CAUSTIC_BRINE)
                .add(ModFluids.CAUSTIC_BRINE.get(), ModFluids.FLOWING_CAUSTIC_BRINE.get());
        tag(ModTags.Fluids.LIQUID)
                .add(ModFluids.CAUSTIC_BRINE.get(), ModFluids.FLOWING_CAUSTIC_BRINE.get());
        tag(ModTags.Fluids.COMMON_LIQUID)
                .add(ModFluids.CAUSTIC_BRINE.get(), ModFluids.FLOWING_CAUSTIC_BRINE.get());

        tag(SOLUTION)
                .add(ModFluids.SOLUTION.get(), ModFluids.FLOWING_SOLUTION.get());
        tag(ModTags.Fluids.LIQUID)
                .add(ModFluids.SOLUTION.get(), ModFluids.FLOWING_SOLUTION.get());
        tag(ModTags.Fluids.COMMON_LIQUID)
                .add(ModFluids.SOLUTION.get(), ModFluids.FLOWING_SOLUTION.get());

        tag(CRUDE_OIL)
                .addTag(LIGHT_CRUDE_OIL)
                .addTag(HEAVY_CRUDE_OIL)
                .addTag(SOUR_CRUDE_OIL);
    }
}
