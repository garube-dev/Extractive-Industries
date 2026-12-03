package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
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
            Map.entry("nitric_acid", "Nitric Acid"),
            Map.entry("sulfuric_acid", "Sulfuric Acid"),
            Map.entry("hydrofluoric_acid", "Hydrofluoric Acid"),
            Map.entry("hydrochloric_acid", "Hydrochloric Acid"),
            Map.entry("natural_gas", "Natural Gas"),
            Map.entry("hydrogen", "Hydrogen"),
            Map.entry("helium", "Helium"),
            Map.entry("nitrogen", "Nitrogen"),
            Map.entry("carbon_monoxide", "Carbon Monoxide"),
            Map.entry("ammonia", "Ammonia"),
            Map.entry("hydrogen_sulfide", "Hydrogen Sulfide"),
            Map.entry("steam", "Steam"),
            Map.entry("fluorine", "Fluorine"),
            Map.entry("chlorine", "Chlorine"),
            Map.entry("phosgene", "Phosgene")
    );

    private static final Map<String, String> JEI_DESCRIPTIONS = Map.ofEntries(
            Map.entry("light_crude_oil", "A flammable petroleum fraction that flows thickly and does not replenish itself."),
            Map.entry("heavy_crude_oil", "A dense, high-viscosity flammable crude oil that flows slowly and thickly."),
            Map.entry("sour_crude_oil", "A sulfur-rich flammable crude oil fraction with intermediate viscosity."),
            Map.entry("brine", "A concentrated mineral-rich saline brine found in shallow lakes across salt flats."),
            Map.entry("ethanol", "A clear, very flammable liquid biofuel that does not replenish itself."),
            Map.entry("nitric_acid", "A corrosive oxidizing mineral acid that damages and poisons entities on contact."),
            Map.entry("sulfuric_acid", "A dense, strongly corrosive acid that damages and poisons entities on contact."),
            Map.entry("hydrofluoric_acid", "A penetrating corrosive acid that damages and poisons entities on contact."),
            Map.entry("hydrochloric_acid", "A strong mineral acid that damages and poisons entities on contact."),
            Map.entry("natural_gas", "A lighter-than-air explosive hydrocarbon gas that rises upwards and detonates when ignited."),
            Map.entry("hydrogen", "A very light, explosive buoyant gas that rapidly rises upwards and detonates when ignited."),
            Map.entry("helium", "An inert, lighter-than-air noble gas that rapidly rises upwards."),
            Map.entry("nitrogen", "A common industrial gas that rises slowly upwards."),
            Map.entry("carbon_monoxide", "A heavier-than-air industrial synthesis gas that sinks downward and causes mild nausea."),
            Map.entry("ammonia", "A pungent, lighter-than-air nitrogen-hydrogen gas that rises upwards."),
            Map.entry("hydrogen_sulfide", "A toxic, flammable heavier-than-air gas that sinks downward and inflicts nausea and wither."),
            Map.entry("steam", "A hot, lighter-than-air water vapor gas that rises rapidly upwards."),
            Map.entry("fluorine", "A reactive, heavier-than-air halogen gas that sinks downward, damaging and poisoning entities."),
            Map.entry("chlorine", "A dense, yellow-green toxic gas that sinks downward, damaging and poisoning entities."),
            Map.entry("phosgene", "A heavy, highly toxic industrial gas that sinks downward, damaging and poisoning entities.")
    );

    public ModLanguageProvider(PackOutput output) {
        super(output, ExtractiveIndustries.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.extractiveindustries.building_blocks", "Extractive Industries: Building Blocks");
        add("itemGroup.extractiveindustries.fluids", "Extractive Industries: Fluids");
        add("itemGroup.extractiveindustries.machines", "Extractive Industries: Machines");
        add("itemGroup.extractiveindustries.ores", "Extractive Industries: Ores");
        add("itemGroup.extractiveindustries.salts", "Extractive Industries: Salts");

        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            addBlock(ModBlocks.mineralBlock(def), def.displayName());
            String tooltipKey = def.tooltipTranslationKey();
            if (tooltipKey != null && def.tagline() != null) {
                add(tooltipKey, def.tagline());
            }
        }
        addBlock(ModBlocks.RUBBER_LOG, "Rubber Log");
        addBlock(ModBlocks.RUBBER_LEAVES, "Rubber Leaves");
        addBlock(ModBlocks.RUBBER_SAPLING, "Rubber Sapling");
        addItem(ModItems.RAW_WOLFRAMITE, "Raw Wolframite");
        addItem(ModItems.RAW_BAUXITE, "Raw Bauxite");
        addItem(ModItems.RAW_CHROMITE, "Raw Chromite");
        addItem(ModItems.RAW_GALENA, "Raw Galena");
        addItem(ModItems.RAW_BASTNASITE, "Raw Bastnäsite");
        addItem(ModItems.RAW_CASSITERITE, "Raw Cassiterite");
        addItem(ModItems.RAW_PITCHBLENDE, "Raw Pitchblende");
        addItem(ModItems.RAW_SPHALERITE, "Raw Sphalerite");
        addItem(ModItems.RAW_CHALCOPYRITE, "Raw Chalcopyrite");
        addItem(ModItems.RAW_RUTILE, "Raw Rutile");
        addItem(ModItems.RAW_ILMENITE, "Raw Ilmenite");
        addItem(ModItems.RAW_ACANTHITE, "Raw Acanthite");
        addItem(ModItems.RAW_ERYTHRITE, "Raw Erythrite");
        addItem(ModItems.RAW_PENTLANDITE, "Raw Pentlandite");

        addItem(ModItems.PULVERIZED_BASTNASITE, "Pulverized Bastnäsite");
        addItem(ModItems.PULVERIZED_BAUXITE, "Pulverized Bauxite");
        addItem(ModItems.PULVERIZED_CASSITERITE, "Pulverized Cassiterite");
        addItem(ModItems.PULVERIZED_GALENA, "Pulverized Galena");
        addItem(ModItems.PULVERIZED_MONAZITE, "Pulverized Monazite");
        addItem(ModItems.PULVERIZED_PITCHBLENDE, "Pulverized Pitchblende");
        addItem(ModItems.PULVERIZED_SPHALERITE, "Pulverized Sphalerite");
        addItem(ModItems.PULVERIZED_WOLFRAMITE, "Pulverized Wolframite");
        addItem(ModItems.PULVERIZED_CHALCOPYRITE, "Pulverized Chalcopyrite");
        addItem(ModItems.PULVERIZED_RUTILE, "Pulverized Rutile");
        addItem(ModItems.PULVERIZED_ILMENITE, "Pulverized Ilmenite");
        addItem(ModItems.PULVERIZED_CHROMITE, "Pulverized Chromite");
        addItem(ModItems.PULVERIZED_ACANTHITE, "Pulverized Acanthite");
        addItem(ModItems.PULVERIZED_ERYTHRITE, "Pulverized Erythrite");
        addItem(ModItems.PULVERIZED_PENTLANDITE, "Pulverized Pentlandite");
        addItem(ModItems.PULVERIZED_CHALCOCITE, "Pulverized Chalcocite");
        addItem(ModItems.PULVERIZED_HEMATITE, "Pulverized Hematite");
        addItem(ModItems.PULVERIZED_GOLD, "Pulverized Gold");
        addItem(ModItems.PULVERIZED_APATITE, "Pulverized Apatite");
        addItem(ModItems.PULVERIZED_SPODUMENE, "Pulverized Spodumene");
        addItem(ModItems.PULVERIZED_CRYOLITE, "Pulverized Cryolite");
        addItem(ModItems.PULVERIZED_GYPSUM, "Pulverized Gypsum");
        add("tooltip.extractiveindustries.chemical.chalcocite", "Copper Sulfide");
        add("tooltip.extractiveindustries.chemical.hematite", "Iron Oxide");
        add("tooltip.extractiveindustries.chemical.gold", "Gold");

        addItem(ModItems.SLAKED_LIME_DUST, "Slaked Lime Dust");
        addItem(ModItems.CALCIUM_PHOSPHATE_DUST, "Calcium Phosphate Dust");
        addItem(ModItems.CALCIUM_NITRATE_DUST, "Calcium Nitrate Dust");
        addItem(ModItems.FLUORITE_DUST, "Fluorite Dust");
        addItem(ModItems.CALCIUM_CHLORIDE_DUST, "Calcium Chloride Dust");
        addItem(ModItems.SODIUM_SULFATE_DUST, "Sodium Sulfate Dust");
        addItem(ModItems.SODIUM_PHOSPHATE_DUST, "Sodium Phosphate Dust");
        addItem(ModItems.SODIUM_FLUORIDE_DUST, "Sodium Fluoride Dust");
        addItem(ModItems.HALITE_DUST, "Halite Dust");
        addItem(ModItems.POTASSIUM_SULFATE_DUST, "Potassium Sulfate Dust");
        addItem(ModItems.POTASSIUM_PHOSPHATE_DUST, "Potassium Phosphate Dust");
        addItem(ModItems.POTASSIUM_NITRATE_DUST, "Potassium Nitrate Dust");
        addItem(ModItems.POTASSIUM_FLUORIDE_DUST, "Potassium Fluoride Dust");
        addItem(ModItems.SYLVITE_DUST, "Sylvite Dust");
        addItem(ModItems.LITHIUM_SULFATE_DUST, "Lithium Sulfate Dust");
        addItem(ModItems.LITHIUM_PHOSPHATE_DUST, "Lithium Phosphate Dust");
        addItem(ModItems.LITHIUM_NITRATE_DUST, "Lithium Nitrate Dust");
        addItem(ModItems.LITHIUM_FLUORIDE_DUST, "Lithium Fluoride Dust");
        addItem(ModItems.LITHIUM_SALT_DUST, "Lithium Salt Dust");

        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            add(compound.tooltipTranslationKey(), compound.description());
        }
        addItem(ModItems.APATITE, "Apatite");
        addItem(ModItems.SPODUMENE_GEM, "Spodumene");
        addItem(ModItems.SAPPHIRE, "Sapphire");
        addItem(ModItems.RUBY, "Ruby");
        addItem(ModItems.FLUORITE_GEM, "Fluorite");
        addItem(ModItems.MONAZITE, "Monazite");
        addItem(ModItems.CRYOLITE, "Cryolite");
        addItem(ModItems.GYPSUM_GEM, "Gypsum");
        addItem(ModItems.LIMESTONE_DUST, "Limestone Dust");
        addItem(ModItems.QUICKLIME_DUST, "Quicklime Dust");
        addItem(ModItems.POTASH_DUST, "Potash Dust");
        addItem(ModItems.SODA_ASH_DUST, "Soda Ash Dust");
        addItem(ModItems.SALT_DUST, "Salt Dust");
        addItem(ModItems.GYPSUM_DUST, "Gypsum Dust");
        addItem(ModItems.ALKALI_SALT_DUST, "Alkali Salt Dust");
        addItem(ModItems.LITHIUM_CARBONATE_DUST, "Lithium Carbonate Dust");
        addItem(ModItems.LITHIUM_HYDROXIDE_DUST, "Lithium Hydroxide Dust");
        addItem(ModItems.POTASSIUM_HYDROXIDE_DUST, "Potassium Hydroxide Dust");
        addItem(ModItems.SODIUM_HYDROXIDE_DUST, "Sodium Hydroxide Dust");
        addItem(ModItems.KAOLIN_DUST, "Kaolin Dust");
        addItem(ModItems.SODIUM_NITRATE_DUST, "Sodium Nitrate Dust");

        addItem(ModItems.LIMESTONE_TINY_DUST, "Limestone Tiny Dust");
        addItem(ModItems.QUICKLIME_TINY_DUST, "Quicklime Tiny Dust");
        addItem(ModItems.SLAKED_LIME_TINY_DUST, "Slaked Lime Tiny Dust");
        addItem(ModItems.GYPSUM_TINY_DUST, "Gypsum Tiny Dust");
        addItem(ModItems.CALCIUM_PHOSPHATE_TINY_DUST, "Calcium Phosphate Tiny Dust");
        addItem(ModItems.CALCIUM_NITRATE_TINY_DUST, "Calcium Nitrate Tiny Dust");
        addItem(ModItems.FLUORITE_TINY_DUST, "Fluorite Tiny Dust");
        addItem(ModItems.CALCIUM_CHLORIDE_TINY_DUST, "Calcium Chloride Tiny Dust");
        addItem(ModItems.SODA_ASH_TINY_DUST, "Soda Ash Tiny Dust");
        addItem(ModItems.SODIUM_HYDROXIDE_TINY_DUST, "Sodium Hydroxide Tiny Dust");
        addItem(ModItems.SODIUM_SULFATE_TINY_DUST, "Sodium Sulfate Tiny Dust");
        addItem(ModItems.SODIUM_PHOSPHATE_TINY_DUST, "Sodium Phosphate Tiny Dust");
        addItem(ModItems.SODIUM_NITRATE_TINY_DUST, "Sodium Nitrate Tiny Dust");
        addItem(ModItems.SODIUM_FLUORIDE_TINY_DUST, "Sodium Fluoride Tiny Dust");
        addItem(ModItems.HALITE_TINY_DUST, "Halite Tiny Dust");
        addItem(ModItems.POTASH_TINY_DUST, "Potash Tiny Dust");
        addItem(ModItems.POTASSIUM_HYDROXIDE_TINY_DUST, "Potassium Hydroxide Tiny Dust");
        addItem(ModItems.POTASSIUM_SULFATE_TINY_DUST, "Potassium Sulfate Tiny Dust");
        addItem(ModItems.POTASSIUM_PHOSPHATE_TINY_DUST, "Potassium Phosphate Tiny Dust");
        addItem(ModItems.POTASSIUM_NITRATE_TINY_DUST, "Potassium Nitrate Tiny Dust");
        addItem(ModItems.POTASSIUM_FLUORIDE_TINY_DUST, "Potassium Fluoride Tiny Dust");
        addItem(ModItems.SYLVITE_TINY_DUST, "Sylvite Tiny Dust");
        addItem(ModItems.LITHIUM_CARBONATE_TINY_DUST, "Lithium Carbonate Tiny Dust");
        addItem(ModItems.LITHIUM_HYDROXIDE_TINY_DUST, "Lithium Hydroxide Tiny Dust");
        addItem(ModItems.LITHIUM_SULFATE_TINY_DUST, "Lithium Sulfate Tiny Dust");
        addItem(ModItems.LITHIUM_PHOSPHATE_TINY_DUST, "Lithium Phosphate Tiny Dust");
        addItem(ModItems.LITHIUM_NITRATE_TINY_DUST, "Lithium Nitrate Tiny Dust");
        addItem(ModItems.LITHIUM_FLUORIDE_TINY_DUST, "Lithium Fluoride Tiny Dust");
        addItem(ModItems.LITHIUM_SALT_TINY_DUST, "Lithium Salt Tiny Dust");

        addItem(ModItems.TIN_INGOT, "Tin Ingot");
        addItem(ModItems.BRONZE_INGOT, "Bronze Ingot");
        addItem(ModItems.BRASS_INGOT, "Brass Ingot");
        addItem(ModItems.ZINC_INGOT, "Zinc Ingot");
        addItem(ModItems.LEAD_INGOT, "Lead Ingot");
        addItem(ModItems.ALUMINUM_INGOT, "Aluminum Ingot");
        addItem(ModItems.NEODYNIUM_INGOT, "Neodynium Ingot");
        addItem(ModItems.SILVER_INGOT, "Silver Ingot");
        addItem(ModItems.ARSENIC_INGOT, "Arsenic Ingot");
        addItem(ModItems.CHROMIUM_INGOT, "Chromium Ingot");
        addItem(ModItems.COBALT_INGOT, "Cobalt Ingot");
        addItem(ModItems.LANTHANUM_INGOT, "Lanthanum Ingot");
        addItem(ModItems.NICKEL_INGOT, "Nickel Ingot");
        addItem(ModItems.TITANIUM_INGOT, "Titanium Ingot");
        addItem(ModItems.TUNGSTEN_INGOT, "Tungsten Ingot");
        addItem(ModItems.URANIUM_INGOT, "Uranium Ingot");

        addItem(ModItems.TIN_NUGGET, "Tin Nugget");
        addItem(ModItems.BRONZE_NUGGET, "Bronze Nugget");
        addItem(ModItems.BRASS_NUGGET, "Brass Nugget");
        addItem(ModItems.COPPER_NUGGET, "Copper Nugget");
        addItem(ModItems.ZINC_NUGGET, "Zinc Nugget");
        addItem(ModItems.LEAD_NUGGET, "Lead Nugget");
        addItem(ModItems.ALUMINUM_NUGGET, "Aluminum Nugget");
        addItem(ModItems.NEODYNIUM_NUGGET, "Neodynium Nugget");
        addItem(ModItems.SILVER_NUGGET, "Silver Nugget");
        addItem(ModItems.ARSENIC_NUGGET, "Arsenic Nugget");
        addItem(ModItems.CHROMIUM_NUGGET, "Chromium Nugget");
        addItem(ModItems.COBALT_NUGGET, "Cobalt Nugget");
        addItem(ModItems.LANTHANUM_NUGGET, "Lanthanum Nugget");
        addItem(ModItems.NICKEL_NUGGET, "Nickel Nugget");
        addItem(ModItems.TITANIUM_NUGGET, "Titanium Nugget");
        addItem(ModItems.TUNGSTEN_NUGGET, "Tungsten Nugget");
        addItem(ModItems.URANIUM_NUGGET, "Uranium Nugget");

        addItem(ModItems.TIN_DUST, "Tin Dust");
        addItem(ModItems.BRONZE_DUST, "Bronze Dust");
        addItem(ModItems.BRASS_DUST, "Brass Dust");
        addItem(ModItems.COPPER_DUST, "Copper Dust");
        addItem(ModItems.ZINC_DUST, "Zinc Dust");
        addItem(ModItems.LEAD_DUST, "Lead Dust");
        addItem(ModItems.ALUMINUM_DUST, "Aluminum Dust");
        addItem(ModItems.NEODYNIUM_DUST, "Neodynium Dust");
        addItem(ModItems.SILVER_DUST, "Silver Dust");
        addItem(ModItems.ARSENIC_DUST, "Arsenic Dust");
        addItem(ModItems.CHROMIUM_DUST, "Chromium Dust");
        addItem(ModItems.COBALT_DUST, "Cobalt Dust");
        addItem(ModItems.GOLD_DUST, "Gold Dust");
        addItem(ModItems.IRON_DUST, "Iron Dust");
        addItem(ModItems.LANTHANUM_DUST, "Lanthanum Dust");
        addItem(ModItems.NICKEL_DUST, "Nickel Dust");
        addItem(ModItems.TITANIUM_DUST, "Titanium Dust");
        addItem(ModItems.TUNGSTEN_DUST, "Tungsten Dust");
        addItem(ModItems.URANIUM_DUST, "Uranium Dust");

        addItem(ModItems.ALUMINUM_TINY_DUST, "Aluminum Tiny Dust");
        addItem(ModItems.ARSENIC_TINY_DUST, "Arsenic Tiny Dust");
        addItem(ModItems.CHROMIUM_TINY_DUST, "Chromium Tiny Dust");
        addItem(ModItems.COBALT_TINY_DUST, "Cobalt Tiny Dust");
        addItem(ModItems.COPPER_TINY_DUST, "Copper Tiny Dust");
        addItem(ModItems.GOLD_TINY_DUST, "Gold Tiny Dust");
        addItem(ModItems.IRON_TINY_DUST, "Iron Tiny Dust");
        addItem(ModItems.LANTHANUM_TINY_DUST, "Lanthanum Tiny Dust");
        addItem(ModItems.LEAD_TINY_DUST, "Lead Tiny Dust");
        addItem(ModItems.NEODYNIUM_TINY_DUST, "Neodynium Tiny Dust");
        addItem(ModItems.NICKEL_TINY_DUST, "Nickel Tiny Dust");
        addItem(ModItems.SILVER_TINY_DUST, "Silver Tiny Dust");
        addItem(ModItems.TIN_TINY_DUST, "Tin Tiny Dust");
        addItem(ModItems.TITANIUM_TINY_DUST, "Titanium Tiny Dust");
        addItem(ModItems.TUNGSTEN_TINY_DUST, "Tungsten Tiny Dust");
        addItem(ModItems.URANIUM_TINY_DUST, "Uranium Tiny Dust");
        addItem(ModItems.ZINC_TINY_DUST, "Zinc Tiny Dust");
        add("biome." + ExtractiveIndustries.MODID + ".salt_flat", "Salt Flat");
        add("biome." + ExtractiveIndustries.MODID + ".nether_salt_flat", "Nether Salt Flat");
        add("biome." + ExtractiveIndustries.MODID + ".oil_sands", "Oil Sands");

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

        addBlock(ModBlocks.COKE_OVEN, "Coke Oven");
        addBlock(ModBlocks.ALLOY_FOUNDRY, "Alloy Foundry");
        addBlock(ModBlocks.BLAST_FURNACE, "Blast Furnace");
        add("gui.extractiveindustries.multiblock_formed", "Structure: Formed (3x3x3)");
        add("gui.extractiveindustries.multiblock_incomplete", "Needs 3x3x3 %s");

        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            String name = entry.name();
            String displayName = FLUID_DISPLAY_NAMES.get(name);
            add("fluid." + ExtractiveIndustries.MODID + "." + name, displayName);
            addBlock(entry.block(), displayName);
            addItem(entry.bucket(), displayName + " Bucket");
            add("jei." + ExtractiveIndustries.MODID + "." + name + ".info", JEI_DESCRIPTIONS.get(name));
        }
        add("fluid." + ExtractiveIndustries.MODID + ".caustic_brine", "Caustic Brine");
        addBlock(ModBlocks.CAUSTIC_BRINE_BLOCK, "Caustic Brine");
        add("jei." + ExtractiveIndustries.MODID + ".caustic_brine.info",
                "A scalding caustic mineral brine pooling across Nether Salt Flats that damages living entities on contact; collecting it with a bucket yields normal Brine.");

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
