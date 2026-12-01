package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFluids;
import java.util.Map;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    private static final Map<String, String> FLUID_DISPLAY_NAMES = Map.ofEntries(
            Map.entry("light_crude_oil", "Light Crude Oil"),
            Map.entry("heavy_crude_oil", "Heavy Crude Oil"),
            Map.entry("sour_crude_oil", "Sour Crude Oil"),
            Map.entry("brine", "Brine"),
            Map.entry("ethanol", "Ethanol"),
            Map.entry("natural_gas", "Natural Gas"),
            Map.entry("hydrogen", "Hydrogen"),
            Map.entry("helium", "Helium"),
            Map.entry("nitrogen", "Nitrogen"),
            Map.entry("carbon_monoxide", "Carbon Monoxide"),
            Map.entry("ammonia", "Ammonia"),
            Map.entry("hydrogen_sulfide", "Hydrogen Sulfide"),
            Map.entry("steam", "Steam")
    );

    private static final Map<String, String> JEI_DESCRIPTIONS = Map.ofEntries(
            Map.entry("light_crude_oil", "A flammable petroleum fraction that flows thickly and does not replenish itself."),
            Map.entry("heavy_crude_oil", "A dense, high-viscosity flammable crude oil that flows slowly and thickly."),
            Map.entry("sour_crude_oil", "A sulfur-rich flammable crude oil fraction with intermediate viscosity."),
            Map.entry("brine", "A concentrated mineral-rich saline brine found in shallow lakes across salt flats."),
            Map.entry("ethanol", "A clear, flammable liquid biofuel that does not replenish itself."),
            Map.entry("natural_gas", "A lighter-than-air explosive hydrocarbon gas that rises upwards and detonates when ignited."),
            Map.entry("hydrogen", "A very light, explosive buoyant gas that rapidly rises upwards and detonates when ignited."),
            Map.entry("helium", "An inert, lighter-than-air noble gas that rapidly rises upwards."),
            Map.entry("nitrogen", "A common industrial gas that rises slowly upwards."),
            Map.entry("carbon_monoxide", "A heavier-than-air industrial synthesis gas that sinks downward and causes mild nausea."),
            Map.entry("ammonia", "A pungent, lighter-than-air nitrogen-hydrogen gas that rises upwards."),
            Map.entry("hydrogen_sulfide", "A toxic, flammable heavier-than-air gas that sinks downward and inflicts nausea and wither."),
            Map.entry("steam", "A hot, lighter-than-air water vapor gas that rises rapidly upwards.")
    );

    public ModLanguageProvider(PackOutput output) {
        super(output, ExtractiveIndustries.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.extractiveindustries", "Extractive Industries");

        addBlock(ModBlocks.TAR_SAND, "Tar Sand");
        addBlock(ModBlocks.SPODUMENE, "Spodumene");
        addBlock(ModBlocks.PHOSPHORATE, "Phosphorate");
        addBlock(ModBlocks.GYPSUM, "Gypsum");
        addBlock(ModBlocks.SALT, "Salt");
        addBlock(ModBlocks.ALKALI_SALT, "Alkali Salt");
        addBlock(ModBlocks.LIMESTONE, "Limestone");
        addBlock(ModBlocks.QUICKLIME, "Quicklime");
        addBlock(ModBlocks.SLACKED_LIME, "Slacked Lime");
        addBlock(ModBlocks.POTASH, "Potash");
        addBlock(ModBlocks.SODA_ASH, "Soda Ash");
        addBlock(ModBlocks.FLUORITE, "Fluorite");
        addBlock(ModBlocks.LITHIUM_CARBONATE, "Lithium Carbonate");
        addBlock(ModBlocks.POTASSIUM_HYDROXIDE, "Potassium Hydroxide");
        addBlock(ModBlocks.SODIUM_HYDROXIDE, "Sodium Hydroxide");
        addBlock(ModBlocks.LITHIUM_HYDROXIDE, "Lithium Hydroxide");
        add("tooltip.extractiveindustries.chemical.limestone", "Calcium Carbonate");
        add("tooltip.extractiveindustries.chemical.quicklime", "Calcium Oxide");
        add("tooltip.extractiveindustries.chemical.slacked_lime", "Calcium Hydroxide");
        add("tooltip.extractiveindustries.chemical.potash", "Potassium Carbonate");
        add("tooltip.extractiveindustries.chemical.soda_ash", "Sodium Carbonate");
        add("tooltip.extractiveindustries.chemical.fluorite", "Calcium Fluoride");
        add("tooltip.extractiveindustries.chemical.lithium_carbonate", "Li2CO3");
        add("tooltip.extractiveindustries.chemical.potassium_hydroxide", "KOH");
        add("tooltip.extractiveindustries.chemical.sodium_hydroxide", "NaOH");
        add("tooltip.extractiveindustries.chemical.lithium_hydroxide", "LiOH");
        addBlock(ModBlocks.RUBBER_LOG, "Rubber Log");
        addBlock(ModBlocks.RUBBER_LEAVES, "Rubber Leaves");
        addBlock(ModBlocks.RUBBER_SAPLING, "Rubber Sapling");
        add("biome." + ExtractiveIndustries.MODID + ".salt_flat", "Salt Flat");

        addBlock(ModBlocks.FLUID_PUMP, "Fluid Pump");
        addBlock(ModBlocks.PUMP_PIPE, "Pump Intake Pipe");
        add("jei." + ExtractiveIndustries.MODID + ".fluid_pump.info",
                "Uses Modern Industrialization EU (or FE) to slowly burrow down through air and fluids without mining solid blocks, draining fluid sources and outputting through pipes on top.");

        addBlock(ModBlocks.QUARRY, "Quarry");
        addBlock(ModBlocks.QUARRY_FRAME, "Quarry Frame");
        add("jei." + ExtractiveIndustries.MODID + ".quarry.info",
                "Uses Modern Industrialization EU (or FE) to build an industrial gantry frame behind itself and automatically mine blocks layer by layer into adjacent chests or item pipes.");

        addBlock(ModBlocks.WELL_DRILLER, "Well Driller");
        add("jei." + ExtractiveIndustries.MODID + ".well_driller.info",
                "Uses Modern Industrialization EU (or FE) to drill straight down beneath itself, extending drill pipe and exporting mined blocks into adjacent chests or item pipes.");

        addBlock(ModBlocks.TUNNEL_BORER, "Tunnel Borer");
        add("jei." + ExtractiveIndustries.MODID + ".tunnel_borer.info",
                "Uses Modern Industrialization EU (or FE) to build a horizontal gantry collar and bore a configurable square tunnel straight forward into chests or item pipes.");

        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            String name = entry.name();
            String displayName = FLUID_DISPLAY_NAMES.get(name);
            add("fluid." + ExtractiveIndustries.MODID + "." + name, displayName);
            addBlock(entry.block(), displayName);
            addItem(entry.bucket(), displayName + " Bucket");
            add("jei." + ExtractiveIndustries.MODID + "." + name + ".info", JEI_DESCRIPTIONS.get(name));
        }

        add("extractiveindustries.configuration.title", "Extractive Industries Configs");
        add("extractiveindustries.configuration.section.extractiveindustries.common.toml", "Extractive Industries Configs");
        add("extractiveindustries.configuration.section.extractiveindustries.common.toml.title", "Extractive Industries Configs");
        add("extractiveindustries.configuration.fePerEu", "FE per EU Ratio");
        add("extractiveindustries.configuration.quarryMiningSize", "Quarry Interior Mining Size");
        add("extractiveindustries.configuration.quarryFrameTicksPerBlock", "Quarry Frame Ticks Per Block");
        add("extractiveindustries.configuration.quarryMineTicksPerBlock", "Quarry Mine Ticks Per Block");
        add("extractiveindustries.configuration.pumpWorkTicks", "Fluid Pump Ticks Per Action");
        add("extractiveindustries.configuration.wellDrillerWorkTicks", "Well Driller Ticks Per Block");
        add("extractiveindustries.configuration.tunnelBorerMiningSize", "Tunnel Borer Interior Size");
        add("extractiveindustries.configuration.tunnelBorerLength", "Tunnel Borer Bore Length");
        add("extractiveindustries.configuration.tunnelBorerFrameTicksPerBlock", "Tunnel Borer Frame Ticks Per Block");
        add("extractiveindustries.configuration.tunnelBorerMineTicksPerBlock", "Tunnel Borer Mine Ticks Per Block");
        add("tooltip.extractiveindustries.lighter_than_air", "Lighter than air");
        add("tooltip.extractiveindustries.flammable", "Flammable");
        add("tooltip.extractiveindustries.explosive", "Explosive!");

        add("gui.extractiveindustries.eu_short", "EU");
        add("gui.extractiveindustries.tank_short", "Tank");
        add("gui.extractiveindustries.eu_buffer", "EU Buffer: %s / %s EU");
        add("gui.extractiveindustries.eu_rate", "Power Draw: %s EU/t");
        add("gui.extractiveindustries.apply", "Apply");
        add("gui.extractiveindustries.speed", "Speed");
        add("gui.extractiveindustries.diameter", "Diameter");
        add("gui.extractiveindustries.empty", "Empty");
        add("gui.extractiveindustries.fluid", "Fluid: %s");
        add("gui.extractiveindustries.mb", "%s / %s mB");
        add("gui.extractiveindustries.depth", "Pipe Depth: %s");
        add("gui.extractiveindustries.pump_rate", "Rate: %s ticks/op");
        add("gui.extractiveindustries.area", "Mining Area: %sx%s");
        add("gui.extractiveindustries.quarry_rate", "Rate: %st / %st");
        add("gui.extractiveindustries.status.finished", "Status: Finished");
        add("gui.extractiveindustries.status.low_power", "Status: Low Power");
        add("gui.extractiveindustries.status.buffer_full", "Status: Buffer Full");
        add("gui.extractiveindustries.status.building_frame", "Status: Frame %s/%s");
        add("gui.extractiveindustries.status.mining", "Status: Mining Y=%s");
        add("gui.extractiveindustries.status.drilling", "Status: Drilling Y=%s");
        add("gui.extractiveindustries.status.boring", "Status: Boring %s/%s");
    }
}
