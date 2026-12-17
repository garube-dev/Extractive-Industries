package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.BorosilicateTankBlock;
import com.garube.extractiveindustries.block.CombustibleLiquidBlock;
import com.garube.extractiveindustries.block.CombustibleLiquidBlock.CombustionProperties;
import com.garube.extractiveindustries.block.ExplosiveBlock;
import com.garube.extractiveindustries.block.ExplosiveBlock.ExplosiveType;
import com.garube.extractiveindustries.block.FluidPumpBlock;
import com.garube.extractiveindustries.block.MultiblockMachineBlock;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.block.PumpPipeBlock;
import com.garube.extractiveindustries.block.QuarryBlock;
import com.garube.extractiveindustries.block.QuarryFrameBlock;
import com.garube.extractiveindustries.block.TunnelBorerBlock;
import com.garube.extractiveindustries.block.ValveBlock;
import com.garube.extractiveindustries.block.ValveKind;
import com.garube.extractiveindustries.block.WellDrillerBlock;
import com.garube.extractiveindustries.datagen.ModWorldGenProvider;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(ExtractiveIndustries.MODID);

    public static final DeferredBlock<LiquidBlock> LIGHT_CRUDE_OIL_BLOCK = registerFluidBlock(
            "light_crude_oil", ModFluids.LIGHT_CRUDE_OIL, MapColor.COLOR_BROWN, false,
            new CombustionProperties(100, 60, 0.0F)
    );
    public static final DeferredBlock<LiquidBlock> HEAVY_CRUDE_OIL_BLOCK = registerFluidBlock(
            "heavy_crude_oil", ModFluids.HEAVY_CRUDE_OIL, MapColor.COLOR_BLACK, false,
            new CombustionProperties(60, 30, 0.0F)
    );
    public static final DeferredBlock<LiquidBlock> SOUR_CRUDE_OIL_BLOCK = registerFluidBlock(
            "sour_crude_oil", ModFluids.SOUR_CRUDE_OIL, MapColor.COLOR_BROWN, false,
            new CombustionProperties(80, 45, 0.0F)
    );
    public static final DeferredBlock<LiquidBlock> BRINE_BLOCK = registerFluidBlock(
            "brine", ModFluids.BRINE, MapColor.COLOR_LIGHT_BLUE, false, null
    );
    public static final DeferredBlock<LiquidBlock> CAUSTIC_BRINE_BLOCK = registerFluidBlock(
            "caustic_brine", ModFluids.CAUSTIC_BRINE, MapColor.COLOR_LIGHT_GREEN, false,
            null, List.of(), 2.0F
    );
    public static final DeferredBlock<LiquidBlock> SOLUTION_BLOCK = registerFluidBlock(
            "solution", ModFluids.SOLUTION, MapColor.WATER, false, null
    );
    public static final DeferredBlock<LiquidBlock> ETHANOL_BLOCK = registerFluidBlock(
            "ethanol", ModFluids.ETHANOL, MapColor.NONE, false,
            new CombustionProperties(300, 300, 0.0F)
    );
    public static final DeferredBlock<LiquidBlock> NITRIC_ACID_BLOCK = registerCorrosiveFluidBlock(
            "nitric_acid", ModFluids.NITRIC_ACID, MapColor.COLOR_YELLOW, false
    );
    public static final DeferredBlock<LiquidBlock> SULFURIC_ACID_BLOCK = registerCorrosiveFluidBlock(
            "sulfuric_acid", ModFluids.SULFURIC_ACID, MapColor.COLOR_YELLOW, false
    );
    public static final DeferredBlock<LiquidBlock> HYDROFLUORIC_ACID_BLOCK = registerCorrosiveFluidBlock(
            "hydrofluoric_acid", ModFluids.HYDROFLUORIC_ACID, MapColor.COLOR_LIGHT_BLUE, false
    );
    public static final DeferredBlock<LiquidBlock> HYDROCHLORIC_ACID_BLOCK = registerCorrosiveFluidBlock(
            "hydrochloric_acid", ModFluids.HYDROCHLORIC_ACID, MapColor.COLOR_LIGHT_GREEN, false
    );
    public static final DeferredBlock<LiquidBlock> NATURAL_GAS_BLOCK = registerFluidBlock(
            "natural_gas", ModFluids.NATURAL_GAS, MapColor.NONE, true,
            new CombustionProperties(300, 100, 2.5F)
    );
    public static final DeferredBlock<LiquidBlock> HYDROGEN_BLOCK = registerFluidBlock(
            "hydrogen", ModFluids.HYDROGEN, MapColor.NONE, true,
            new CombustionProperties(300, 120, 3.5F)
    );
    public static final DeferredBlock<LiquidBlock> HELIUM_BLOCK =
            registerFluidBlock("helium", ModFluids.HELIUM, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> NITROGEN_BLOCK =
            registerFluidBlock("nitrogen", ModFluids.NITROGEN, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> CARBON_MONOXIDE_BLOCK = registerFluidBlock(
            "carbon_monoxide", ModFluids.CARBON_MONOXIDE, MapColor.NONE, true,
            new CombustionProperties(0, 0, 0.0F),
            List.of(() -> new MobEffectInstance(MobEffects.CONFUSION, 80, 0, true, false, true))
    );
    public static final DeferredBlock<LiquidBlock> AMMONIA_BLOCK =
            registerFluidBlock("ammonia", ModFluids.AMMONIA, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> HYDROGEN_SULFIDE_BLOCK = registerFluidBlock(
            "hydrogen_sulfide", ModFluids.HYDROGEN_SULFIDE, MapColor.NONE, true,
            new CombustionProperties(120, 80, 0.0F),
            List.of(
                    () -> new MobEffectInstance(MobEffects.CONFUSION, 80, 0, true, false, true),
                    () -> new MobEffectInstance(MobEffects.WITHER, 80, 0, true, false, true)
            )
    );
    public static final DeferredBlock<LiquidBlock> STEAM_BLOCK =
            registerFluidBlock("steam", ModFluids.STEAM, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> FLUORINE_BLOCK = registerCorrosiveFluidBlock(
            "fluorine", ModFluids.FLUORINE, MapColor.NONE, true
    );
    public static final DeferredBlock<LiquidBlock> CHLORINE_BLOCK = registerCorrosiveFluidBlock(
            "chlorine", ModFluids.CHLORINE, MapColor.NONE, true
    );
    public static final DeferredBlock<LiquidBlock> PHOSGENE_BLOCK = registerCorrosiveFluidBlock(
            "phosgene", ModFluids.PHOSGENE, MapColor.NONE, true
    );
    public static final DeferredBlock<LiquidBlock> OXYGEN_BLOCK =
            registerFluidBlock("oxygen", ModFluids.OXYGEN, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> NEON_BLOCK =
            registerFluidBlock("neon", ModFluids.NEON, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> ARGON_BLOCK =
            registerFluidBlock("argon", ModFluids.ARGON, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> BROMINE_BLOCK = registerCorrosiveFluidBlock(
            "bromine", ModFluids.BROMINE, MapColor.COLOR_RED, false
    );
    public static final DeferredBlock<LiquidBlock> KRYPTON_BLOCK =
            registerFluidBlock("krypton", ModFluids.KRYPTON, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> XENON_BLOCK =
            registerFluidBlock("xenon", ModFluids.XENON, MapColor.NONE, true, null);
    public static final DeferredBlock<LiquidBlock> MERCURY_BLOCK =
            registerFluidBlock("mercury", ModFluids.MERCURY, MapColor.METAL, false, null);
    public static final DeferredBlock<LiquidBlock> RADON_BLOCK =
            registerFluidBlock("radon", ModFluids.RADON, MapColor.NONE, true, null);

    private static final Map<ModMineralBlocks, DeferredBlock<Block>> MINERAL_BLOCKS = registerMineralBlocks();

    public static final DeferredBlock<Block> TAR_SAND = mineralBlock(ModMineralBlocks.TAR_SAND);
    public static final DeferredBlock<Block> SALT_SAND = mineralBlock(ModMineralBlocks.SALT_SAND);
    public static final DeferredBlock<Block> ALKALI_SALT_SAND = mineralBlock(ModMineralBlocks.ALKALI_SALT_SAND);
    public static final DeferredBlock<Block> LITHIUM_SALT_SAND = mineralBlock(ModMineralBlocks.LITHIUM_SALT_SAND);
    public static final DeferredBlock<Block> LIMESTONE = mineralBlock(ModMineralBlocks.LIMESTONE);
    public static final DeferredBlock<Block> GYPSUM = mineralBlock(ModMineralBlocks.GYPSUM);
    public static final DeferredBlock<Block> HALITE = mineralBlock(ModMineralBlocks.HALITE);
    public static final DeferredBlock<Block> CHROMITE_ORE = mineralBlock(ModMineralBlocks.CHROMITE_ORE);
    public static final DeferredBlock<Block> RUBY_ORE = mineralBlock(ModMineralBlocks.RUBY_ORE);
    public static final DeferredBlock<Block> SAPPHIRE_ORE = mineralBlock(ModMineralBlocks.SAPPHIRE_ORE);
    public static final DeferredBlock<Block> BAUXITE_ORE = mineralBlock(ModMineralBlocks.BAUXITE_ORE);
    public static final DeferredBlock<Block> BASTNASITE_ORE = mineralBlock(ModMineralBlocks.BASTNASITE_ORE);
    public static final DeferredBlock<Block> MONAZITE_ORE = mineralBlock(ModMineralBlocks.MONAZITE_ORE);
    public static final DeferredBlock<Block> WOLFRAMITE_ORE = mineralBlock(ModMineralBlocks.WOLFRAMITE_ORE);
    public static final DeferredBlock<Block> GALENA_ORE = mineralBlock(ModMineralBlocks.GALENA_ORE);
    public static final DeferredBlock<Block> SPHALERITE_ORE = mineralBlock(ModMineralBlocks.SPHALERITE_ORE);
    public static final DeferredBlock<Block> PITCHBLENDE_ORE = mineralBlock(ModMineralBlocks.PITCHBLENDE_ORE);
    public static final DeferredBlock<Block> CASSITERITE_ORE = mineralBlock(ModMineralBlocks.CASSITERITE_ORE);
    public static final DeferredBlock<Block> CHALCOPYRITE_ORE = mineralBlock(ModMineralBlocks.CHALCOPYRITE_ORE);
    public static final DeferredBlock<Block> RUTILE_ORE = mineralBlock(ModMineralBlocks.RUTILE_ORE);
    public static final DeferredBlock<Block> ILMENITE_ORE = mineralBlock(ModMineralBlocks.ILMENITE_ORE);
    public static final DeferredBlock<Block> ACANTHITE_ORE = mineralBlock(ModMineralBlocks.ACANTHITE_ORE);
    public static final DeferredBlock<Block> ERYTHRITE_ORE = mineralBlock(ModMineralBlocks.ERYTHRITE_ORE);
    public static final DeferredBlock<Block> PENTLANDITE_ORE = mineralBlock(ModMineralBlocks.PENTLANDITE_ORE);
    public static final DeferredBlock<Block> APATITE_ORE = mineralBlock(ModMineralBlocks.APATITE_ORE);
    public static final DeferredBlock<Block> SPODUMENE_ORE = mineralBlock(ModMineralBlocks.SPODUMENE_ORE);
    public static final DeferredBlock<Block> CRYOLITE_ORE = mineralBlock(ModMineralBlocks.CRYOLITE_ORE);
    public static final DeferredBlock<Block> FLUORITE_ORE = mineralBlock(ModMineralBlocks.FLUORITE_ORE);
    public static final DeferredBlock<Block> FIREBRICK = mineralBlock(ModMineralBlocks.FIREBRICK);
    public static final DeferredBlock<Block> CERAMIC_FIBER = mineralBlock(ModMineralBlocks.CERAMIC_FIBER);
    public static final DeferredBlock<Block> BLAST_FURNACE_BRICKS = mineralBlock(ModMineralBlocks.BLAST_FURNACE_BRICKS);
    public static final DeferredBlock<Block> FOUNDRY_BRICKS = mineralBlock(ModMineralBlocks.FOUNDRY_BRICKS);
    public static final DeferredBlock<Block> BRONZE_CASING = mineralBlock(ModMineralBlocks.BRONZE_CASING);
    public static final DeferredBlock<Block> SILVER_CASING = mineralBlock(ModMineralBlocks.SILVER_CASING);
    public static final DeferredBlock<Block> BRONZE_BLOCK = mineralBlock(ModMineralBlocks.BRONZE_BLOCK);
    public static final DeferredBlock<Block> BRASS_BLOCK = mineralBlock(ModMineralBlocks.BRASS_BLOCK);
    public static final DeferredBlock<Block> ELECTRUM_BLOCK = mineralBlock(ModMineralBlocks.ELECTRUM_BLOCK);
    public static final DeferredBlock<Block> CUPRONICKEL_BLOCK = mineralBlock(ModMineralBlocks.CUPRONICKEL_BLOCK);
    public static final DeferredBlock<Block> INVAR_BLOCK = mineralBlock(ModMineralBlocks.INVAR_BLOCK);

    public static final DeferredBlock<Block> DEEPSLATE_CHROMITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_CHROMITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_RUBY_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_SAPPHIRE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_SAPPHIRE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_BAUXITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_BAUXITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_BASTNASITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_BASTNASITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_MONAZITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_MONAZITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_WOLFRAMITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_WOLFRAMITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_GALENA_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_GALENA_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_SPHALERITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_SPHALERITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_PITCHBLENDE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_PITCHBLENDE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_CASSITERITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_CASSITERITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_CHALCOPYRITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_CHALCOPYRITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_RUTILE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_RUTILE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_ILMENITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_ILMENITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_ACANTHITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_ACANTHITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_ERYTHRITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_ERYTHRITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_PENTLANDITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_PENTLANDITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_APATITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_APATITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_SPODUMENE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_SPODUMENE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_CRYOLITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_CRYOLITE_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_FLUORITE_ORE = mineralBlock(ModMineralBlocks.DEEPSLATE_FLUORITE_ORE);

    public static final TreeGrower RUBBER_TREE_GROWER = new TreeGrower(
            "extractiveindustries_rubber",
            Optional.empty(),
            Optional.of(ModWorldGenProvider.RUBBER_TREE_CF),
            Optional.empty()
    );

    public static final DeferredBlock<RotatedPillarBlock> RUBBER_LOG = BLOCKS.register(
            "rubber_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG))
    );

    public static final DeferredBlock<LeavesBlock> RUBBER_LEAVES = BLOCKS.register(
            "rubber_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES))
    );

    public static final DeferredBlock<SaplingBlock> RUBBER_SAPLING = BLOCKS.register(
            "rubber_sapling",
            () -> new SaplingBlock(RUBBER_TREE_GROWER, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING))
    );

    public static final DeferredBlock<FluidPumpBlock> FLUID_PUMP = BLOCKS.register(
            "fluid_pump",
            () -> new FluidPumpBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(4.0F, 6.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()
            )
    );

    public static final DeferredBlock<PumpPipeBlock> PUMP_PIPE = BLOCKS.register(
            "pump_pipe",
            () -> new PumpPipeBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2.0F)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .noLootTable()
            )
    );

    public static final DeferredBlock<QuarryBlock> QUARRY = BLOCKS.register(
            "quarry",
            () -> new QuarryBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(5.0F, 8.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()
            )
    );

    public static final DeferredBlock<QuarryFrameBlock> QUARRY_FRAME = BLOCKS.register(
            "quarry_frame",
            () -> new QuarryFrameBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_ORANGE)
                            .strength(3.0F)
                            .sound(SoundType.METAL)
                            .noOcclusion()
                            .noLootTable()
            )
    );

    public static final DeferredBlock<WellDrillerBlock> WELL_DRILLER = BLOCKS.register(
            "well_driller",
            () -> new WellDrillerBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(4.5F, 7.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()
            )
    );

    public static final DeferredBlock<TunnelBorerBlock> TUNNEL_BORER = BLOCKS.register(
            "tunnel_borer",
            () -> new TunnelBorerBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(5.0F, 8.0F)
                            .sound(SoundType.METAL)
                            .requiresCorrectToolForDrops()
            )
    );

    public static final DeferredBlock<MultiblockMachineBlock> COKE_OVEN = registerMultiblockMachine(
            MultiblockMachineType.COKE_OVEN, MapColor.TERRACOTTA_RED
    );
    public static final DeferredBlock<MultiblockMachineBlock> ALLOY_FOUNDRY = registerMultiblockMachine(
            MultiblockMachineType.ALLOY_FOUNDRY, MapColor.DEEPSLATE
    );
    public static final DeferredBlock<MultiblockMachineBlock> BLAST_FURNACE = registerMultiblockMachine(
            MultiblockMachineType.BLAST_FURNACE, MapColor.TERRACOTTA_RED
    );
    public static final DeferredBlock<MultiblockMachineBlock> KILN = registerMultiblockMachine(
            MultiblockMachineType.KILN, MapColor.TERRACOTTA_ORANGE
    );
    public static final DeferredBlock<MultiblockMachineBlock> CHARCOAL_FURNACE = registerMultiblockMachine(
            MultiblockMachineType.CHARCOAL_FURNACE, MapColor.TERRACOTTA_BROWN
    );

    public static final DeferredBlock<TransparentBlock> BOROSILICATE_GLASS = BLOCKS.register(
            "borosilicate_glass",
            () -> new TransparentBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NONE)
                            .instrument(NoteBlockInstrument.HAT)
                            .strength(0.5F, 3.0F)
                            .sound(SoundType.GLASS)
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entityType) -> false)
                            .isRedstoneConductor((state, level, pos) -> false)
                            .isSuffocating((state, level, pos) -> false)
                            .isViewBlocking((state, level, pos) -> false)
            )
    );

    public static final DeferredBlock<BorosilicateTankBlock> BOROSILICATE_TANK = BLOCKS.register(
            "borosilicate_tank",
            () -> new BorosilicateTankBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NONE)
                            .instrument(NoteBlockInstrument.HAT)
                            .strength(1.5F, 5.0F)
                            .sound(SoundType.GLASS)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .isValidSpawn((state, level, pos, entityType) -> false)
                            .isRedstoneConductor((state, level, pos) -> false)
                            .isSuffocating((state, level, pos) -> false)
                            .isViewBlocking((state, level, pos) -> false)
            )
    );

    public static final DeferredBlock<ValveBlock> ITEM_INLET_VALVE = registerValve(ValveKind.ITEM_INLET);
    public static final DeferredBlock<ValveBlock> ITEM_OUTLET_VALVE = registerValve(ValveKind.ITEM_OUTLET);
    public static final DeferredBlock<ValveBlock> FLUID_INLET_VALVE = registerValve(ValveKind.FLUID_INLET);
    public static final DeferredBlock<ValveBlock> FLUID_OUTLET_VALVE = registerValve(ValveKind.FLUID_OUTLET);
    public static final DeferredBlock<ValveBlock> ENERGY_INLET_VALVE = registerValve(ValveKind.ENERGY_INLET);
    public static final DeferredBlock<ValveBlock> ENERGY_OUTLET_VALVE = registerValve(ValveKind.ENERGY_OUTLET);

    public static final List<DeferredBlock<ValveBlock>> VALVES = List.of(
            ITEM_INLET_VALVE,
            ITEM_OUTLET_VALVE,
            FLUID_INLET_VALVE,
            FLUID_OUTLET_VALVE,
            ENERGY_INLET_VALVE,
            ENERGY_OUTLET_VALVE
    );

    public static DeferredBlock<ValveBlock> valveBlock(ValveKind kind) {
        return switch (kind) {
            case ITEM_INLET -> ITEM_INLET_VALVE;
            case ITEM_OUTLET -> ITEM_OUTLET_VALVE;
            case FLUID_INLET -> FLUID_INLET_VALVE;
            case FLUID_OUTLET -> FLUID_OUTLET_VALVE;
            case ENERGY_INLET -> ENERGY_INLET_VALVE;
            case ENERGY_OUTLET -> ENERGY_OUTLET_VALVE;
        };
    }

    public static final DeferredBlock<ExplosiveBlock> NITROGLYCERIN =
            registerExplosive(ExplosiveType.NITROGLYCERIN);
    public static final DeferredBlock<ExplosiveBlock> NUCLEAR_WEAPON =
            registerExplosive(ExplosiveType.NUCLEAR_WEAPON);
    public static final DeferredBlock<ExplosiveBlock> ADVANCED_NUCLEAR_WEAPON =
            registerExplosive(ExplosiveType.ADVANCED_NUCLEAR_WEAPON);
    public static final DeferredBlock<ExplosiveBlock> THERMONUCLEAR_WEAPON =
            registerExplosive(ExplosiveType.THERMONUCLEAR_WEAPON);
    public static final DeferredBlock<ExplosiveBlock> DYNAMITE =
            registerExplosive(ExplosiveType.DYNAMITE);
    public static final DeferredBlock<ExplosiveBlock> MINING_NUKE =
            registerExplosive(ExplosiveType.MINING_NUKE);
    public static final DeferredBlock<ExplosiveBlock> STUNT_EXPLOSIVE =
            registerExplosive(ExplosiveType.STUNT_EXPLOSIVE);

    public static final List<DeferredBlock<ExplosiveBlock>> EXPLOSIVES = List.of(
            NITROGLYCERIN,
            NUCLEAR_WEAPON,
            ADVANCED_NUCLEAR_WEAPON,
            THERMONUCLEAR_WEAPON,
            DYNAMITE,
            MINING_NUKE,
            STUNT_EXPLOSIVE
    );

    public static DeferredBlock<ExplosiveBlock> explosiveBlock(ExplosiveType type) {
        return switch (type) {
            case NITROGLYCERIN -> NITROGLYCERIN;
            case NUCLEAR_WEAPON -> NUCLEAR_WEAPON;
            case ADVANCED_NUCLEAR_WEAPON -> ADVANCED_NUCLEAR_WEAPON;
            case THERMONUCLEAR_WEAPON -> THERMONUCLEAR_WEAPON;
            case DYNAMITE -> DYNAMITE;
            case MINING_NUKE -> MINING_NUKE;
            case STUNT_EXPLOSIVE -> STUNT_EXPLOSIVE;
        };
    }

    private static DeferredBlock<ExplosiveBlock> registerExplosive(ExplosiveType type) {
        return BLOCKS.register(
                type.id(),
                () -> new ExplosiveBlock(
                        type,
                        BlockBehaviour.Properties.of()
                                .mapColor(type.mapColor())
                                .instabreak()
                                .sound(SoundType.GRASS)
                                .ignitedByLava()
                                .isRedstoneConductor((state, level, pos) -> false)
                )
        );
    }

    private static DeferredBlock<MultiblockMachineBlock> registerMultiblockMachine(
            MultiblockMachineType type,
            MapColor mapColor
    ) {
        return BLOCKS.register(
                type.id(),
                () -> new MultiblockMachineBlock(
                        type,
                        BlockBehaviour.Properties.of()
                                .mapColor(mapColor)
                                .strength(3.5F, 6.0F)
                                .sound(SoundType.STONE)
                                .requiresCorrectToolForDrops()
                )
        );
    }

    private static DeferredBlock<ValveBlock> registerValve(ValveKind kind) {
        return BLOCKS.register(
                kind.id(),
                () -> new ValveBlock(
                        kind,
                        BlockBehaviour.Properties.of()
                                .mapColor(MapColor.METAL)
                                .strength(3.5F, 6.0F)
                                .sound(SoundType.METAL)
                                .requiresCorrectToolForDrops()
                )
        );
    }

    private static DeferredBlock<LiquidBlock> registerCorrosiveFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas
    ) {
        return registerFluidBlock(
                name,
                fluid,
                mapColor,
                gas,
                null,
                List.of(() -> new MobEffectInstance(MobEffects.POISON, 100, 0, true, false, true)),
                2.0F
        );
    }

    private static DeferredBlock<LiquidBlock> registerFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas,
            @Nullable CombustionProperties combustion
    ) {
        return registerFluidBlock(name, fluid, mapColor, gas, combustion, List.of(), 0.0F);
    }

    private static DeferredBlock<LiquidBlock> registerFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas,
            @Nullable CombustionProperties combustion,
            List<Supplier<MobEffectInstance>> insideEffects
    ) {
        return registerFluidBlock(name, fluid, mapColor, gas, combustion, insideEffects, 0.0F);
    }

    private static DeferredBlock<LiquidBlock> registerFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas,
            @Nullable CombustionProperties combustion,
            List<Supplier<MobEffectInstance>> insideEffects,
            float insideDamage
    ) {
        return BLOCKS.register(
                name,
                () -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F, gas ? 0.0F : 100.0F)
                            .pushReaction(PushReaction.DESTROY)
                            .noLootTable()
                            .liquid()
                            .sound(SoundType.EMPTY);
                    if (combustion != null || !insideEffects.isEmpty() || insideDamage > 0.0F) {
                        CombustionProperties effectiveCombustion = combustion != null
                                ? combustion
                                : new CombustionProperties(0, 0, 0.0F);
                        return new CombustibleLiquidBlock(
                                fluid.get(), props, effectiveCombustion, insideEffects, insideDamage
                        );
                    }
                    return new LiquidBlock(fluid.get(), props);
                }
        );
    }

    public static DeferredBlock<Block> mineralBlock(ModMineralBlocks def) {
        return MINERAL_BLOCKS.get(def);
    }

    private static Map<ModMineralBlocks, DeferredBlock<Block>> registerMineralBlocks() {
        EnumMap<ModMineralBlocks, DeferredBlock<Block>> map = new EnumMap<>(ModMineralBlocks.class);
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Integer sandColor = switch (def) {
                case SALT_SAND -> 0xEAE6E7;
                case ALKALI_SALT_SAND -> 0xDCD6CE;
                case LITHIUM_SALT_SAND -> 0xE1E5E8;
                default -> null;
            };
            if (sandColor != null) {
                map.put(def, BLOCKS.register(def.id(), () -> new ColoredFallingBlock(
                        new ColorRGBA(sandColor), def.createProperties()
                )));
            } else {
                map.put(def, BLOCKS.registerSimpleBlock(def.id(), def.createProperties()));
            }
        }
        return map;
    }

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
