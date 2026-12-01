package com.garube.extractiveindustries;

import com.garube.extractiveindustries.block.CombustibleEvents;
import com.garube.extractiveindustries.datagen.DataGenerators;
import com.garube.extractiveindustries.gametest.FluidGameTests;
import com.garube.extractiveindustries.gametest.QuarryGameTests;
import com.garube.extractiveindustries.gametest.WorldGenGameTests;
import com.garube.extractiveindustries.network.ModNetworking;
import com.garube.extractiveindustries.registry.ModBlockEntities;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModCapabilities;
import com.garube.extractiveindustries.registry.ModCreativeTabs;
import com.garube.extractiveindustries.registry.ModFeatures;
import com.garube.extractiveindustries.registry.ModFluidTypes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMenus;
import com.garube.extractiveindustries.worldgen.SaltFlatWorldGen;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(ExtractiveIndustries.MODID)
public class ExtractiveIndustries {
    public static final String MODID = "extractiveindustries";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ExtractiveIndustries(IEventBus modEventBus, ModContainer modContainer) {
        ModFluidTypes.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModCapabilities.register(modEventBus);
        modEventBus.addListener(DataGenerators::gatherData);
        modEventBus.addListener(ModNetworking::registerPayloads);
        modEventBus.addListener(FluidGameTests::registerGameTests);
        modEventBus.addListener(QuarryGameTests::registerGameTests);
        modEventBus.addListener(WorldGenGameTests::registerGameTests);
        NeoForge.EVENT_BUS.addListener(CombustibleEvents::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(SaltFlatWorldGen::onServerAboutToStart);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
