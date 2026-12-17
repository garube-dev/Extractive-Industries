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
            Map.entry("phosgene", "Phosgene"),
            Map.entry("oxygen", "Oxygen"),
            Map.entry("neon", "Neon"),
            Map.entry("argon", "Argon"),
            Map.entry("bromine", "Bromine"),
            Map.entry("krypton", "Krypton"),
            Map.entry("xenon", "Xenon"),
            Map.entry("mercury", "Mercury"),
            Map.entry("radon", "Radon")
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
            Map.entry("phosgene", "A heavy, highly toxic industrial gas that sinks downward, damaging and poisoning entities."),
            Map.entry("oxygen", "A dense, pale-blue oxidizing gas essential for combustion and respiration."),
            Map.entry("neon", "An inert, lighter-than-air noble gas that rises upwards."),
            Map.entry("argon", "An inert, heavier-than-air noble gas that sinks downward."),
            Map.entry("bromine", "A dense, dark reddish-brown corrosive liquid halogen at standard conditions."),
            Map.entry("krypton", "A dense, inert noble gas that sinks downward."),
            Map.entry("xenon", "A heavy, inert noble gas that sinks downward."),
            Map.entry("mercury", "A heavy, silvery liquid transition metal at standard temperature and pressure."),
            Map.entry("radon", "A very dense, radioactive noble gas that sinks downward.")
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
        addItem(ModItems.RAW_MONAZITE, "Raw Monazite");
        addItem(ModItems.RAW_CASSITERITE, "Raw Cassiterite");
        addItem(ModItems.RAW_PITCHBLENDE, "Raw Pitchblende");
        addItem(ModItems.RAW_SPHALERITE, "Raw Sphalerite");
        addItem(ModItems.RAW_CHALCOPYRITE, "Raw Chalcopyrite");
        addItem(ModItems.RAW_RUTILE, "Raw Rutile");
        addItem(ModItems.RAW_ILMENITE, "Raw Ilmenite");
        addItem(ModItems.RAW_ACANTHITE, "Raw Acanthite");
        addItem(ModItems.RAW_ERYTHRITE, "Raw Erythrite");
        addItem(ModItems.RAW_PENTLANDITE, "Raw Pentlandite");
        addItem(ModItems.RAW_APATITE, "Raw Apatite");
        addItem(ModItems.RAW_SPODUMENE, "Raw Spodumene");
        addItem(ModItems.RAW_CRYOLITE, "Raw Cryolite");
        addItem(ModItems.RAW_PLATINUM, "Raw Platinum");
        addItem(ModItems.RAW_ARGENTITE, "Raw Argentite");
        addItem(ModItems.RAW_STIBNITE, "Raw Stibnite");
        addItem(ModItems.RAW_ARSENOPYRITE, "Raw Arsenopyrite");
        addItem(ModItems.RAW_BISMUTHINITE, "Raw Bismuthinite");
        addItem(ModItems.RAW_GREENOCKITE, "Raw Greenockite");
        addItem(ModItems.RAW_COBALTITE, "Raw Cobaltite");
        addItem(ModItems.RAW_GERMANITE, "Raw Germanite");
        addItem(ModItems.RAW_INDITE, "Raw Indite");
        addItem(ModItems.RAW_OSMIRIDIUM, "Raw Osmiridium");
        addItem(ModItems.RAW_CINNABAR, "Raw Cinnabar");
        addItem(ModItems.RAW_MOLYBDENITE, "Raw Molybdenite");
        addItem(ModItems.RAW_BRAGGITE, "Raw Braggite");
        addItem(ModItems.RAW_SPERRYLITE, "Raw Sperrylite");
        addItem(ModItems.RAW_RHENIITE, "Raw Rheniite");
        addItem(ModItems.RAW_BOWIEITE, "Raw Bowieite");
        addItem(ModItems.RAW_LAURITE, "Raw Laurite");
        addItem(ModItems.RAW_CLAUSTHALITE, "Raw Clausthalite");
        addItem(ModItems.RAW_CALAVERITE, "Raw Calaverite");
        addItem(ModItems.RAW_LORANDITE, "Raw Lorandite");
        addItem(ModItems.RAW_LOPARITE, "Raw Loparite");
        addItem(ModItems.RAW_ZIRCON, "Raw Zircon");
        addItem(ModItems.RAW_PYROLUSITE, "Raw Pyrolusite");
        addItem(ModItems.RAW_COLUMBITE, "Raw Columbite");
        addItem(ModItems.RAW_TANTALITE, "Raw Tantalite");
        addItem(ModItems.RAW_URANINITE, "Raw Uraninite");
        addItem(ModItems.RAW_VANADINITE, "Raw Vanadinite");
        addItem(ModItems.RAW_WITHERITE, "Raw Witherite");
        addItem(ModItems.RAW_SIDERITE, "Raw Siderite");
        addItem(ModItems.RAW_MAGNESITE, "Raw Magnesite");
        addItem(ModItems.RAW_SAMARSKITE, "Raw Samarskite");
        addItem(ModItems.RAW_XENOTIME, "Raw Xenotime");
        addItem(ModItems.RAW_BERYL, "Raw Beryl");
        addItem(ModItems.RAW_BERTRANDITE, "Raw Bertrandite");
        addItem(ModItems.RAW_POLLUCITE, "Raw Pollucite");
        addItem(ModItems.RAW_PETALITE, "Raw Petalite");
        addItem(ModItems.RAW_LEPIDOLITE, "Raw Lepidolite");
        addItem(ModItems.RAW_BADDELEYITE, "Raw Baddeleyite");
        addItem(ModItems.RAW_COLEMANITE, "Raw Colemanite");
        addItem(ModItems.RAW_ULEXITE, "Raw Ulexite");
        addItem(ModItems.RAW_BARITE, "Raw Barite");
        addItem(ModItems.RAW_ANHYDRITE, "Raw Anhydrite");
        addItem(ModItems.RAW_CELESTITE, "Raw Celestite");
        addItem(ModItems.RAW_CARNALLITE, "Raw Carnallite");
        addItem(ModItems.RAW_SYLVITE, "Raw Sylvite");
        addItem(ModItems.RAW_LAUTARITE, "Raw Lautarite");
        addItem(ModItems.RAW_DIETZEITE, "Raw Dietzeite");
        addItem(ModItems.RAW_ZABUYITE, "Raw Zabuyite");
        addItem(ModItems.RAW_TRONA, "Raw Trona");
        addItem(ModItems.RAW_GADOLINITE, "Raw Gadolinite");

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
        addItem(ModItems.PULVERIZED_FLUORITE, "Pulverized Fluorite");
        addItem(ModItems.PULVERIZED_PLATINUM, "Pulverized Platinum");
        addItem(ModItems.PULVERIZED_ARGENTITE, "Pulverized Argentite");
        addItem(ModItems.PULVERIZED_STIBNITE, "Pulverized Stibnite");
        addItem(ModItems.PULVERIZED_ARSENOPYRITE, "Pulverized Arsenopyrite");
        addItem(ModItems.PULVERIZED_BISMUTHINITE, "Pulverized Bismuthinite");
        addItem(ModItems.PULVERIZED_GREENOCKITE, "Pulverized Greenockite");
        addItem(ModItems.PULVERIZED_COBALTITE, "Pulverized Cobaltite");
        addItem(ModItems.PULVERIZED_GERMANITE, "Pulverized Germanite");
        addItem(ModItems.PULVERIZED_INDITE, "Pulverized Indite");
        addItem(ModItems.PULVERIZED_OSMIRIDIUM, "Pulverized Osmiridium");
        addItem(ModItems.PULVERIZED_CINNABAR, "Pulverized Cinnabar");
        addItem(ModItems.PULVERIZED_MOLYBDENITE, "Pulverized Molybdenite");
        addItem(ModItems.PULVERIZED_BRAGGITE, "Pulverized Braggite");
        addItem(ModItems.PULVERIZED_SPERRYLITE, "Pulverized Sperrylite");
        addItem(ModItems.PULVERIZED_RHENIITE, "Pulverized Rheniite");
        addItem(ModItems.PULVERIZED_BOWIEITE, "Pulverized Bowieite");
        addItem(ModItems.PULVERIZED_LAURITE, "Pulverized Laurite");
        addItem(ModItems.PULVERIZED_CLAUSTHALITE, "Pulverized Clausthalite");
        addItem(ModItems.PULVERIZED_CALAVERITE, "Pulverized Calaverite");
        addItem(ModItems.PULVERIZED_LORANDITE, "Pulverized Lorandite");
        addItem(ModItems.PULVERIZED_LOPARITE, "Pulverized Loparite");
        addItem(ModItems.PULVERIZED_ZIRCON, "Pulverized Zircon");
        addItem(ModItems.PULVERIZED_PYROLUSITE, "Pulverized Pyrolusite");
        addItem(ModItems.PULVERIZED_COLUMBITE, "Pulverized Columbite");
        addItem(ModItems.PULVERIZED_TANTALITE, "Pulverized Tantalite");
        addItem(ModItems.PULVERIZED_URANINITE, "Pulverized Uraninite");
        addItem(ModItems.PULVERIZED_VANADINITE, "Pulverized Vanadinite");
        addItem(ModItems.PULVERIZED_WITHERITE, "Pulverized Witherite");
        addItem(ModItems.PULVERIZED_SIDERITE, "Pulverized Siderite");
        addItem(ModItems.PULVERIZED_MAGNESITE, "Pulverized Magnesite");
        addItem(ModItems.PULVERIZED_SAMARSKITE, "Pulverized Samarskite");
        addItem(ModItems.PULVERIZED_XENOTIME, "Pulverized Xenotime");
        addItem(ModItems.PULVERIZED_BERYL, "Pulverized Beryl");
        addItem(ModItems.PULVERIZED_BERTRANDITE, "Pulverized Bertrandite");
        addItem(ModItems.PULVERIZED_POLLUCITE, "Pulverized Pollucite");
        addItem(ModItems.PULVERIZED_PETALITE, "Pulverized Petalite");
        addItem(ModItems.PULVERIZED_LEPIDOLITE, "Pulverized Lepidolite");
        addItem(ModItems.PULVERIZED_BADDELEYITE, "Pulverized Baddeleyite");
        addItem(ModItems.PULVERIZED_COLEMANITE, "Pulverized Colemanite");
        addItem(ModItems.PULVERIZED_ULEXITE, "Pulverized Ulexite");
        addItem(ModItems.PULVERIZED_BARITE, "Pulverized Barite");
        addItem(ModItems.PULVERIZED_ANHYDRITE, "Pulverized Anhydrite");
        addItem(ModItems.PULVERIZED_CELESTITE, "Pulverized Celestite");
        addItem(ModItems.PULVERIZED_CARNALLITE, "Pulverized Carnallite");
        addItem(ModItems.PULVERIZED_SYLVITE, "Pulverized Sylvite");
        addItem(ModItems.PULVERIZED_LAUTARITE, "Pulverized Lautarite");
        addItem(ModItems.PULVERIZED_DIETZEITE, "Pulverized Dietzeite");
        addItem(ModItems.PULVERIZED_ZABUYITE, "Pulverized Zabuyite");
        addItem(ModItems.PULVERIZED_TRONA, "Pulverized Trona");
        addItem(ModItems.PULVERIZED_GADOLINITE, "Pulverized Gadolinite");
        addItem(ModItems.SALT_DUST, "Salt Dust");
        addItem(ModItems.ALKALI_SALT_SAND_DUST, "Alkali Salt Sand Dust");
        addItem(ModItems.POTASSIUM_SALT_DUST, "Potassium Salt Dust");
        add("tooltip.extractiveindustries.chemical.silicon_dioxide", "Silicon Dioxide");
        add("tooltip.extractiveindustries.chemical.chalcocite", "Copper Sulfide");
        add("tooltip.extractiveindustries.chemical.hematite", "Iron Oxide");
        add("tooltip.extractiveindustries.chemical.gold", "Gold");

        addItem(ModItems.SAPPHIRE, "Sapphire");
        addItem(ModItems.RUBY, "Ruby");
        addItem(ModItems.FLUORITE_GEM, "Fluorite");

        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            add(compound.tooltipTranslationKey(), compound.description());
            addItem(compound::dust, compound.description() + " Dust");
            addItem(compound::tinyDust, compound.description() + " Tiny Dust");
        }

        addItem(ModItems.BRONZE_INGOT, "Bronze Ingot");
        addItem(ModItems.BRASS_INGOT, "Brass Ingot");
        addItem(ModItems.ELECTRUM_INGOT, "Electrum Ingot");
        addItem(ModItems.CUPRONICKEL_INGOT, "Cupronickel Ingot");
        addItem(ModItems.INVAR_INGOT, "Invar Ingot");

        addItem(ModItems.BRONZE_NUGGET, "Bronze Nugget");
        addItem(ModItems.BRASS_NUGGET, "Brass Nugget");
        addItem(ModItems.ELECTRUM_NUGGET, "Electrum Nugget");
        addItem(ModItems.CUPRONICKEL_NUGGET, "Cupronickel Nugget");
        addItem(ModItems.INVAR_NUGGET, "Invar Nugget");

        addItem(ModItems.BRONZE_DUST, "Bronze Dust");
        addItem(ModItems.BRASS_DUST, "Brass Dust");
        addItem(ModItems.ELECTRUM_DUST, "Electrum Dust");
        addItem(ModItems.CUPRONICKEL_DUST, "Cupronickel Dust");
        addItem(ModItems.INVAR_DUST, "Invar Dust");

        addItem(ModItems.BRASS_TINY_DUST, "Brass Tiny Dust");
        addItem(ModItems.BRONZE_TINY_DUST, "Bronze Tiny Dust");
        addItem(ModItems.CUPRONICKEL_TINY_DUST, "Cupronickel Tiny Dust");
        addItem(ModItems.ELECTRUM_TINY_DUST, "Electrum Tiny Dust");
        addItem(ModItems.INVAR_TINY_DUST, "Invar Tiny Dust");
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
        addBlock(ModBlocks.KILN, "Kiln");
        addBlock(ModBlocks.CHARCOAL_FURNACE, "Charcoal Furnace");
        addBlock(ModBlocks.BOROSILICATE_GLASS, "Borosilicate Glass");
        addBlock(ModBlocks.BOROSILICATE_TANK, "Borosilicate Tank");
        add("jei." + ExtractiveIndustries.MODID + ".borosilicate_glass.info",
                "Heat- and chemical-resistant borosilicate glass used to craft Borosilicate Tanks and build clear industrial observation walls.");
        add("jei." + ExtractiveIndustries.MODID + ".borosilicate_tank.info",
                "A multiblock fluid tank storing 10 buckets (10,000 mB) per block. Place adjacent Borosilicate Tank blocks to merge them into a larger shared tank accessible from any face.");
        add("message.extractiveindustries.borosilicate_tank.empty",
                "Borosilicate Tank: Empty (0 / %s mB, %s blocks)");
        add("message.extractiveindustries.borosilicate_tank.status",
                "Borosilicate Tank: %s (%s / %s mB, %s blocks)");
        for (var valve : ModBlocks.VALVES) {
            addBlock(valve, valve.get().getValveKind().englishName());
        }
        add("jei." + ExtractiveIndustries.MODID + ".valve.info",
                "Place in place of any casing block in a multiblock shell to automate item, fluid, or energy transfer on its port face. Shift-right-click or use the GUI button to rotate the port, or craft an Inlet/Outlet solo to swap it.");
        add("jei." + ExtractiveIndustries.MODID + ".recipe_ticks", "%s s (%s t)");
        add("jei." + ExtractiveIndustries.MODID + ".show_recipes", "Show Recipes");
        for (var explosive : ModBlocks.EXPLOSIVES) {
            addBlock(explosive, explosive.get().getExplosiveType().englishName());
        }
        for (var minecart : ModItems.EXPLOSIVE_MINECARTS) {
            addItem(minecart, "Minecart with " + minecart.get().getExplosiveType().englishName());
        }
        addEntityType(com.garube.extractiveindustries.registry.ModEntities.PRIMED_EXPLOSIVE, "Primed Explosive");
        addEntityType(com.garube.extractiveindustries.registry.ModEntities.EXPLOSIVE_MINECART, "Explosive Minecart");
        addItem(ModItems.GUIDEBOOK, "Resource Extraction and You");
        add("tooltip.extractiveindustries.guidebook", "An illustrated field manual for ores, machinery, fluids, salts, and explosives.");
        add("message.extractiveindustries.guidebook_requires_guideme", "Install GuideME to read \"Resource Extraction and You\".");
        addItem(ModItems.STONE_HAMMER, "Stone Hammer");
        addItem(ModItems.BRONZE_HAMMER, "Bronze Hammer");
        addItem(ModItems.IRON_HAMMER, "Iron Hammer");
        addItem(ModItems.STEEL_HAMMER, "Steel Hammer");
        add("tooltip.extractiveindustries.hammer", "Pulverizes ores and raw materials in a crafting grid.");
        add("jei." + ExtractiveIndustries.MODID + ".hammer.info",
                "Craft with any ore or raw material to create its pulverized dust. Loses 1 durability per craft (Stone: 64, Bronze: 128, Iron: 256, Steel: 512).");
        add("gui.extractiveindustries.multiblock_formed", "Structure: Formed (%s)");
        add("gui.extractiveindustries.multiblock_incomplete", "Needs %s %s");
        add("gui.extractiveindustries.multiblock_progress", "Progress: %s / %s t");
        add("gui.extractiveindustries.valve_pull_on", "Pull: ON");
        add("gui.extractiveindustries.valve_pull_off", "Pull: OFF");
        add("gui.extractiveindustries.valve_push_on", "Push: ON");
        add("gui.extractiveindustries.valve_push_off", "Push: OFF");
        add("gui.extractiveindustries.valve_port", "Port: %s");
        add("gui.extractiveindustries.valve_linked", "Linked to Multiblock");
        add("gui.extractiveindustries.valve_standalone", "Not Linked");
        add("gui.extractiveindustries.valve_fe_buffer", "FE Buffer: %s / %s FE");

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
        add("fluid." + ExtractiveIndustries.MODID + ".solution", "Salt Solution");
        add("fluid." + ExtractiveIndustries.MODID + ".mixed_solution", "Mixed Salt Solution");
        addBlock(ModBlocks.SOLUTION_BLOCK, "Salt Solution");
        addItem(ModItems.SOLUTION_BUCKET, "Salt Solution Bucket");
        add("item." + ExtractiveIndustries.MODID + ".mixed_solution_bucket", "Mixed Salt Solution Bucket");
        addItem(ModItems.CHEMICAL_SALT, "Chemical Salt");
        addItem(ModItems.TINY_CHEMICAL_SALT, "Tiny Chemical Salt");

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
        add("tooltip.extractiveindustries.lighter_than_air", "Lightweight");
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

        add("extractiveindustries.configuration.section.extractiveindustries.startup.toml", "Extractive Industries Startup");
        add("extractiveindustries.configuration.section.extractiveindustries.startup.toml.title", "Extractive Industries Startup");
        add("extractiveindustries.configuration.datagenOnStartup", "Runtime Datagen On Startup");
        add("extractiveindustries.configuration.loadRuntimeGeneratedResources", "Load Runtime Generated Resources");

        add("tooltip.extractiveindustries.chemical_formula", "Formula: %s");
        add("tooltip.extractiveindustries.molar_mass", "Molar Mass: %s g/mol");
        add("tooltip.extractiveindustries.formal_charge", "Formal Charge: %s");

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredItems()) {
            addItem(entry.item(), entry.englishName());
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredEquipmentItems()) {
            addItem(entry.item(), entry.englishName());
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            addBlock(entry.block(), entry.englishName());
        }
        for (var material : com.garube.extractiveindustries.materials.MaterialRegistry.getMaterials().values()) {
            String chemicalName = material.get(com.garube.extractiveindustries.materials.property.MaterialProperty.CHEMICAL_NAME);
            if (chemicalName != null) {
                add(com.garube.extractiveindustries.materials.MaterialRegistry.materialTooltipKey(material.name), chemicalName);
            }
        }
    }
}
