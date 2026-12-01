package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.CombustibleLiquidBlock;
import com.garube.extractiveindustries.block.CombustibleLiquidBlock.CombustionProperties;
import com.garube.extractiveindustries.block.FluidPumpBlock;
import com.garube.extractiveindustries.block.PumpPipeBlock;
import com.garube.extractiveindustries.block.QuarryBlock;
import com.garube.extractiveindustries.block.QuarryFrameBlock;
import com.garube.extractiveindustries.block.TunnelBorerBlock;
import com.garube.extractiveindustries.block.WellDrillerBlock;
import com.garube.extractiveindustries.datagen.ModWorldGenProvider;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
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
    public static final DeferredBlock<LiquidBlock> ETHANOL_BLOCK = registerFluidBlock(
            "ethanol", ModFluids.ETHANOL, MapColor.NONE, false,
            new CombustionProperties(150, 90, 0.0F)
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

    public static final DeferredBlock<Block> TAR_SAND = BLOCKS.registerSimpleBlock(
            "tar_sand",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.75F)
                    .sound(SoundType.SAND)
    );

    public static final DeferredBlock<Block> SPODUMENE = BLOCKS.registerSimpleBlock(
            "spodumene",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PINK)
                    .strength(2.5F, 4.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<Block> PHOSPHORATE = BLOCKS.registerSimpleBlock(
            "phosphorate",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(2.0F, 3.5F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<Block> GYPSUM = BLOCKS.registerSimpleBlock(
            "gypsum",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.CALCITE)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<Block> SALT = BLOCKS.registerSimpleBlock(
            "salt",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.8F, 1.5F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> ALKALI_SALT = BLOCKS.registerSimpleBlock(
            "alkali_salt",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(1.0F, 2.0F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> LIMESTONE = BLOCKS.registerSimpleBlock(
            "limestone",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<Block> QUICKLIME = BLOCKS.registerSimpleBlock(
            "quicklime",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.8F, 1.5F)
                    .sound(SoundType.SAND)
    );

    public static final DeferredBlock<Block> SLACKED_LIME = BLOCKS.registerSimpleBlock(
            "slacked_lime",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.7F, 1.5F)
                    .sound(SoundType.SAND)
    );

    public static final DeferredBlock<Block> POTASH = BLOCKS.registerSimpleBlock(
            "potash",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PINK)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> SODA_ASH = BLOCKS.registerSimpleBlock(
            "soda_ash",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(0.8F, 1.5F)
                    .sound(SoundType.SAND)
    );

    public static final DeferredBlock<Block> FLUORITE = BLOCKS.registerSimpleBlock(
            "fluorite",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0F, 4.0F)
                    .sound(SoundType.CALCITE)
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<Block> LITHIUM_CARBONATE = BLOCKS.registerSimpleBlock(
            "lithium_carbonate",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> POTASSIUM_HYDROXIDE = BLOCKS.registerSimpleBlock(
            "potassium_hydroxide",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> SODIUM_HYDROXIDE = BLOCKS.registerSimpleBlock(
            "sodium_hydroxide",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.CALCITE)
    );

    public static final DeferredBlock<Block> LITHIUM_HYDROXIDE = BLOCKS.registerSimpleBlock(
            "lithium_hydroxide",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.CALCITE)
    );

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

    private static DeferredBlock<LiquidBlock> registerFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas,
            @Nullable CombustionProperties combustion
    ) {
        return registerFluidBlock(name, fluid, mapColor, gas, combustion, List.of());
    }

    private static DeferredBlock<LiquidBlock> registerFluidBlock(
            String name,
            DeferredHolder<Fluid, FlowingFluid> fluid,
            MapColor mapColor,
            boolean gas,
            @Nullable CombustionProperties combustion,
            List<Supplier<MobEffectInstance>> insideEffects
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
                    if (combustion != null || !insideEffects.isEmpty()) {
                        CombustionProperties effectiveCombustion = combustion != null
                                ? combustion
                                : new CombustionProperties(0, 0, 0.0F);
                        return new CombustibleLiquidBlock(fluid.get(), props, effectiveCombustion, insideEffects);
                    }
                    return new LiquidBlock(fluid.get(), props);
                }
        );
    }

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
