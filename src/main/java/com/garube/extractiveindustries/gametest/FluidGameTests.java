package com.garube.extractiveindustries.gametest;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.api.energy.EnergyApi;
import aztech.modern_industrialization.api.energy.MIEnergyStorage;
import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.BorosilicateTankBlock;
import com.garube.extractiveindustries.block.BorosilicateTankBlockEntity;
import com.garube.extractiveindustries.block.BorosilicateTankCtm;
import com.garube.extractiveindustries.block.ChemicalTooltips;
import com.garube.extractiveindustries.block.CombustibleLiquidBlock;
import com.garube.extractiveindustries.chemistry.ChemicalElement;
import com.garube.extractiveindustries.chemistry.ChemicalIons;
import com.garube.extractiveindustries.chemistry.PotentialSalt;
import com.garube.extractiveindustries.chemistry.SaltCatalog;
import com.garube.extractiveindustries.block.FluidPumpBlockEntity;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.fluid.GasTooltips;
import com.garube.extractiveindustries.fluid.SolutionData;
import com.garube.extractiveindustries.fluid.SolutionHelper;
import com.garube.extractiveindustries.materials.MaterialRegistry;
import com.garube.extractiveindustries.materials.part.EiParts;
import com.garube.extractiveindustries.menu.FluidPumpMenu;
import com.garube.extractiveindustries.network.UpdateMachineConfigPayload;
import com.garube.extractiveindustries.recipe.MultiblockRecipes;
import com.garube.extractiveindustries.recipe.SolutionMixingRecipe;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModCreativeTabs;
import com.garube.extractiveindustries.registry.ModFluidTypes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMenus;
import com.garube.extractiveindustries.registry.ModTags;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ExtractiveIndustries.MODID)
@PrefixGameTestTemplate(false)
public final class FluidGameTests {
    private FluidGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(FluidGameTests.class);
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 160)
    public static void risingGasesFlowUpwards(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
            }
        }

        BlockPos[] positions = {
                new BlockPos(0, 2, 0),
                new BlockPos(2, 2, 0),
                new BlockPos(4, 2, 0),
                new BlockPos(0, 2, 4),
                new BlockPos(4, 2, 4)
        };
        LiquidBlock[] gasBlocks = {
                ModBlocks.NATURAL_GAS_BLOCK.get(),
                ModBlocks.HYDROGEN_BLOCK.get(),
                ModBlocks.HELIUM_BLOCK.get(),
                ModBlocks.NITROGEN_BLOCK.get(),
                ModBlocks.AMMONIA_BLOCK.get()
        };

        for (int i = 0; i < gasBlocks.length; i++) {
            helper.assertTrue(
                    gasBlocks[i].fluid.getFluidType().isLighterThanAir(),
                    "Expected rising gas " + gasBlocks[i] + " to be lighter than air"
            );
            helper.setBlock(positions[i], gasBlocks[i]);
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < gasBlocks.length; i++) {
                BlockPos above = positions[i].above(2);
                BlockPos below = positions[i].below();
                helper.assertTrue(
                        helper.getBlockState(above).is(gasBlocks[i]),
                        "Expected " + gasBlocks[i] + " to rise upwards to " + above
                );
                helper.assertTrue(
                        helper.getBlockState(below).isAir(),
                        "Expected " + gasBlocks[i] + " not to flow downwards into " + below
                );
            }
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 160)
    public static void sinkingGasesFlowDownwards(GameTestHelper helper) {
        BlockPos[] positions = {
                new BlockPos(2, 4, 2)
        };
        LiquidBlock[] gasBlocks = {
                ModBlocks.CARBON_MONOXIDE_BLOCK.get()
        };

        for (int i = 0; i < gasBlocks.length; i++) {
            helper.assertTrue(
                    !gasBlocks[i].fluid.getFluidType().isLighterThanAir(),
                    "Expected sinking gas " + gasBlocks[i] + " to be heavier than air"
            );
            helper.setBlock(positions[i], gasBlocks[i]);
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < gasBlocks.length; i++) {
                BlockPos below = positions[i].below(2);
                BlockPos above = positions[i].above();
                helper.assertTrue(
                        helper.getBlockState(below).is(gasBlocks[i]),
                        "Expected " + gasBlocks[i] + " to sink downwards to " + below
                );
                helper.assertTrue(
                        helper.getBlockState(above).isAir(),
                        "Expected " + gasBlocks[i] + " not to rise upwards into " + above
                );
            }
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 200)
    public static void crudeOilsFlowDownwards(GameTestHelper helper) {
        BlockPos[] positions = {
                new BlockPos(0, 4, 2),
                new BlockPos(2, 4, 2),
                new BlockPos(4, 4, 2)
        };
        LiquidBlock[] oilBlocks = {
                ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get(),
                ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get(),
                ModBlocks.SOUR_CRUDE_OIL_BLOCK.get()
        };

        for (int i = 0; i < oilBlocks.length; i++) {
            helper.setBlock(positions[i], oilBlocks[i]);
        }

        helper.succeedWhen(() -> {
            for (int i = 0; i < oilBlocks.length; i++) {
                BlockPos below = positions[i].below(2);
                BlockPos above = positions[i].above();
                helper.assertTrue(
                        helper.getBlockState(below).is(oilBlocks[i]),
                        "Expected " + oilBlocks[i] + " to flow downwards to " + below
                );
                helper.assertTrue(
                        helper.getBlockState(above).isAir(),
                        "Expected " + oilBlocks[i] + " not to flow upwards into " + above
                );
            }
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 60)
    public static void entitiesCannotSwimUpGases(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
            }
        }
        for (int y = 2; y <= 4; y++) {
            helper.setBlock(new BlockPos(2, y, 2), ModBlocks.HYDROGEN_BLOCK.get());
        }

        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, 2.5F, 3.5F, 2.5F);
        double spawnY = pig.getY();
        helper.onEachTick(() -> {
            pig.getJumpControl().jump();
            helper.assertTrue(
                    pig.getY() <= spawnY + 0.05D,
                    "Entity should not swim upward in gas (spawnY=" + spawnY + ", y=" + pig.getY() + ")"
            );
        });

        helper.succeedWhen(() -> helper.assertTrue(
                pig.onGround() && pig.getY() < spawnY - 1.0D,
                "Expected entity to fall to the floor inside gas instead of swimming up, y=" + pig.getY()
        ));
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void carbonMonoxideAppliesMildNausea(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(2, 2, 2), ModBlocks.CARBON_MONOXIDE_BLOCK.get());
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, 2.5F, 2.0F, 2.5F);

        helper.succeedWhen(() -> {
            MobEffectInstance nausea = pig.getEffect(MobEffects.CONFUSION);
            helper.assertTrue(nausea != null, "Expected entity inside carbon monoxide to receive nausea");
            helper.assertTrue(nausea.getAmplifier() == 0, "Expected mild nausea (amplifier 0), got " + nausea.getAmplifier());
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 120)
    public static void hydrogenSulfideSinksBurnsAndAppliesNauseaAndWither(GameTestHelper helper) {
        LiquidBlock h2sBlock = ModBlocks.HYDROGEN_SULFIDE_BLOCK.get();
        helper.assertTrue(
                !h2sBlock.fluid.getFluidType().isLighterThanAir(),
                "Expected hydrogen sulfide to be heavier than air"
        );

        // Floor for toxic effects + burn test
        for (int x = 0; x <= 3; x++) {
            for (int z = 0; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(2, 2, 2), h2sBlock);
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, 2.5F, 2.0F, 2.5F);

        // Flammability check with lava adjacent
        BlockPos burnPos = new BlockPos(0, 2, 0);
        helper.setBlock(burnPos, h2sBlock);
        helper.setBlock(burnPos.east(), Blocks.LAVA);
        boolean[] sawFire = {false};
        helper.onEachTick(() -> {
            if (helper.getBlockState(burnPos.above()).is(BlockTags.FIRE)) {
                sawFire[0] = true;
            }
        });

        // Sinking check
        BlockPos sinkOrigin = new BlockPos(4, 4, 4);
        helper.setBlock(sinkOrigin, h2sBlock);

        helper.succeedWhen(() -> {
            helper.assertTrue(pig.getEffect(MobEffects.CONFUSION) != null, "Expected hydrogen sulfide to inflict nausea");
            helper.assertTrue(pig.getEffect(MobEffects.WITHER) != null, "Expected hydrogen sulfide to inflict wither");
            helper.assertTrue(sawFire[0], "Expected hydrogen sulfide to catch fire when ignited");
            helper.assertTrue(
                    helper.getBlockState(burnPos).isAir(),
                    "Expected ignited hydrogen sulfide block to burn up quickly"
            );
            helper.assertTrue(
                    helper.getBlockState(sinkOrigin.below(2)).is(h2sBlock) && helper.getBlockState(sinkOrigin.above()).isAir(),
                    "Expected hydrogen sulfide to sink downwards"
            );
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 60)
    public static void hydrogenSulfideCloudBurnsUpQuickly(GameTestHelper helper) {
        CombustibleLiquidBlock h2sBlock = (CombustibleLiquidBlock) ModBlocks.HYDROGEN_SULFIDE_BLOCK.get();
        // Enclosed stone basin so sinking gas stays contained while burning across layers
        for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                if (x == 0 || x == 4 || z == 0 || z == 4) {
                    helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
                    helper.setBlock(new BlockPos(x, 3, z), Blocks.STONE);
                }
            }
        }
        for (int x = 1; x <= 3; x++) {
            for (int y = 2; y <= 3; y++) {
                for (int z = 1; z <= 3; z++) {
                    helper.setBlock(new BlockPos(x, y, z), h2sBlock);
                }
            }
        }

        BlockPos ignitionPos = new BlockPos(1, 3, 1);
        helper.assertTrue(
                h2sBlock.ignite(helper.getLevel(), helper.absolutePos(ignitionPos), null, true),
                "Expected hydrogen sulfide cloud corner to ignite"
        );
        boolean[] sawFire = {false};
        helper.onEachTick(() -> {
            for (int x = 1; x <= 3 && !sawFire[0]; x++) {
                for (int z = 1; z <= 3 && !sawFire[0]; z++) {
                    if (helper.getBlockState(new BlockPos(x, 4, z)).is(BlockTags.FIRE)) {
                        sawFire[0] = true;
                    }
                }
            }
        });

        helper.runAfterDelay(40, () -> {
            helper.assertTrue(sawFire[0], "Expected spreading fire above burning hydrogen sulfide cloud");
            for (int x = 1; x <= 3; x++) {
                for (int y = 2; y <= 4; y++) {
                    for (int z = 1; z <= 3; z++) {
                        BlockState state = helper.getBlockState(new BlockPos(x, y, z));
                        helper.assertTrue(
                                !state.is(h2sBlock) && !state.is(BlockTags.FIRE),
                                "Expected hydrogen sulfide cloud and fire to burn up cleanly at " + x + "," + y + "," + z
                                        + ", found " + state
                        );
                    }
                }
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void oilsBurnWhenIgnited(GameTestHelper helper) {
        BlockPos[] oilPositions = {
                new BlockPos(0, 2, 2),
                new BlockPos(2, 2, 2),
                new BlockPos(4, 2, 2)
        };
        LiquidBlock[] oilBlocks = {
                ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get(),
                ModBlocks.HEAVY_CRUDE_OIL_BLOCK.get(),
                ModBlocks.SOUR_CRUDE_OIL_BLOCK.get()
        };

        for (int i = 0; i < oilBlocks.length; i++) {
            BlockPos pos = oilPositions[i];
            helper.setBlock(pos.below(), Blocks.STONE);
            helper.setBlock(pos, oilBlocks[i]);
            BlockState oilState = helper.getBlockState(pos);
            helper.assertTrue(
                    oilState.isFlammable(helper.getLevel(), helper.absolutePos(pos), Direction.UP),
                    "Expected oil block to be flammable: " + oilBlocks[i]
            );
            // Place lava next to each oil block to trigger ignition on top of the oil
            helper.setBlock(pos.north(), Blocks.STONE);
            helper.setBlock(pos.south(), Blocks.LAVA);
        }

        helper.succeedWhen(() -> {
            for (BlockPos pos : oilPositions) {
                helper.assertTrue(
                        helper.getBlockState(pos.above()).is(BlockTags.FIRE),
                        "Expected fire above burning oil at " + pos.above()
                );
            }
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void naturalGasExplodesWhenIgnited(GameTestHelper helper) {
        assertGasExplodes(helper, ModBlocks.NATURAL_GAS_BLOCK.get());
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void hydrogenExplodesWhenIgnited(GameTestHelper helper) {
        assertGasExplodes(helper, ModBlocks.HYDROGEN_BLOCK.get());
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void inertGasDoesNotExplode(GameTestHelper helper) {
        BlockPos gasPos = new BlockPos(2, 3, 2);
        BlockPos glassPos = new BlockPos(3, 3, 2);
        helper.setBlock(new BlockPos(2, 4, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.STONE);
        helper.setBlock(glassPos, Blocks.GLASS);
        helper.setBlock(gasPos, ModBlocks.HELIUM_BLOCK.get());
        helper.setBlock(new BlockPos(1, 3, 2), Blocks.FIRE);

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(
                    helper.getBlockState(glassPos).is(Blocks.GLASS),
                    "Expected inert helium gas not to explode nearby glass"
            );
            helper.succeed();
        });
    }

    private static void assertGasExplodes(GameTestHelper helper, LiquidBlock gasBlock) {
        BlockPos[] cloudPositions = {
                new BlockPos(2, 2, 2),
                new BlockPos(2, 3, 2),
                new BlockPos(2, 4, 2),
                new BlockPos(3, 4, 2),
                new BlockPos(4, 4, 2)
        };
        BlockPos glassPos = new BlockPos(3, 3, 2);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.STONE);
        helper.setBlock(glassPos, Blocks.GLASS);
        for (BlockPos pos : cloudPositions) {
            helper.setBlock(pos, gasBlock);
        }
        helper.setBlock(new BlockPos(1, 3, 2), Blocks.FIRE);

        helper.runAfterDelay(5, () -> {
            for (BlockPos pos : cloudPositions) {
                helper.assertTrue(
                        !helper.getBlockState(pos).is(gasBlock),
                        "Expected explosive gas " + gasBlock + " at " + pos + " to disappear on detonation"
                );
            }
            helper.assertTrue(
                    !helper.getBlockState(glassPos).is(Blocks.GLASS),
                    "Expected explosion from " + gasBlock + " to break adjacent glass"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void fluidPumpRequiresPower(GameTestHelper helper) {
        BlockPos pumpPos = new BlockPos(2, 4, 2);
        BlockPos oilPos = new BlockPos(2, 3, 2);
        helper.setBlock(new BlockPos(2, 2, 2), Blocks.STONE);
        helper.setBlock(oilPos, ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        helper.setBlock(pumpPos, ModBlocks.FLUID_PUMP.get());

        helper.runAfterDelay(25, () -> {
            helper.assertTrue(
                    helper.getBlockState(oilPos).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get()),
                    "Expected unpowered pump not to drain oil"
            );
            FluidPumpBlockEntity pump = helper.getBlockEntity(pumpPos);
            helper.assertTrue(pump.getCurrentPipeDepth() == 0, "Expected unpowered pump not to burrow");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 180)
    public static void fluidPumpBurrowsDrainsAndStopsAtSolid(GameTestHelper helper) {
        // Build a sealed 1-block-wide / 2-block-top basin over a solid stone floor at y=1
        for (int x = 1; x <= 4; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        // Walls around basin so oil doesn't escape sideways
        for (int y = 2; y <= 3; y++) {
            helper.setBlock(new BlockPos(1, y, 2), Blocks.STONE);
            helper.setBlock(new BlockPos(4, y, 2), Blocks.STONE);
            helper.setBlock(new BlockPos(2, y, 1), Blocks.STONE);
            helper.setBlock(new BlockPos(2, y, 3), Blocks.STONE);
            helper.setBlock(new BlockPos(3, y, 1), Blocks.STONE);
            helper.setBlock(new BlockPos(3, y, 3), Blocks.STONE);
        }

        // Oil at y=3 (2 sources) and y=2 (1 source), air gap at y=4, pump at y=5
        helper.setBlock(new BlockPos(2, 3, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        helper.setBlock(new BlockPos(3, 3, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        helper.setBlock(new BlockPos(3, 2, 2), Blocks.STONE);

        BlockPos pumpPos = new BlockPos(2, 5, 2);
        helper.setBlock(pumpPos, ModBlocks.FLUID_PUMP.get());

        // Power via Modern Industrialization's EnergyApi.SIDED capability (continuous cable feed)
        BlockPos absPumpPos = helper.absolutePos(pumpPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absPumpPos, Direction.NORTH);
        helper.assertTrue(miEnergy != null, "Expected Fluid Pump to expose MI EnergyApi.SIDED");
        helper.assertTrue(miEnergy.canConnect(CableTier.LV), "Expected Fluid Pump to accept LV MI cables");
        long accepted = miEnergy.receive(3_200L, false);
        helper.assertTrue(accepted == FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU, "Expected max receive rate of 128 EU");
        helper.onEachTick(() -> miEnergy.receive(FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU, false));

        helper.succeedWhen(() -> {
            // Pump should have extended pipe down to y=2 (depth=3: y=4, y=3, y=2) and stopped above stone at y=1
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(2, 4, 2)).is(ModBlocks.PUMP_PIPE.get())
                            && helper.getBlockState(new BlockPos(2, 3, 2)).is(ModBlocks.PUMP_PIPE.get())
                            && helper.getBlockState(new BlockPos(2, 2, 2)).is(ModBlocks.PUMP_PIPE.get()),
                    "Expected pump pipe to burrow down through air and drained oil to y=2"
            );
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(2, 1, 2)).is(Blocks.STONE),
                    "Expected pump not to mine through solid stone at y=1"
            );

            IFluidHandler topHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absPumpPos, Direction.UP);
            helper.assertTrue(topHandler != null, "Expected top face to expose FluidHandler capability");
            FluidStack stored = topHandler.getFluidInTank(0);
            helper.assertTrue(
                    stored.getFluid().isSame(ModFluids.LIGHT_CRUDE_OIL.get()) && stored.getAmount() == 3_000,
                    "Expected 3000mB of light crude oil in pump tank, got " + stored
            );

            // Top face should allow pipes to extract fluid and block filling from top
            helper.assertTrue(
                    topHandler.fill(new FluidStack(ModFluids.LIGHT_CRUDE_OIL.get(), 1000), IFluidHandler.FluidAction.SIMULATE) == 0,
                    "Expected top face not to accept incoming fluid"
            );
            FluidStack extracted = topHandler.drain(1_000, IFluidHandler.FluidAction.EXECUTE);
            helper.assertTrue(extracted.getAmount() == 1_000, "Expected pipe extraction of 1000mB from top face");

            // Breaking pump should clean up the pipe column underneath
            helper.setBlock(pumpPos, Blocks.AIR);
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(2, 4, 2)).isAir()
                            && helper.getBlockState(new BlockPos(2, 3, 2)).isAir()
                            && helper.getBlockState(new BlockPos(2, 2, 2)).isAir(),
                    "Expected breaking pump to remove its pump pipe column"
            );
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void bucketsExposeFluidCapability(GameTestHelper helper) {
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            assertBucketContains(helper, entry.bucket().get(), entry.source().get());
        }
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 100)
    public static void fluidsDoNotReplenishAndMatchLavaProperties(GameTestHelper helper) {
        BlockPos probePos = helper.absolutePos(new BlockPos(2, 2, 2));
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            FluidType fluidType = entry.fluidType().get();
            FluidState sourceState = entry.source().get().defaultFluidState();
            helper.assertTrue(
                    !fluidType.canConvertToSource(sourceState, helper.getLevel(), probePos)
                            && !sourceState.canConvertToSource(helper.getLevel(), probePos),
                    "Expected fluid not to convert to source: " + entry.name()
            );
            helper.assertTrue(
                    !fluidType.canSwim(null),
                    "Expected fluid not to allow water swimming: " + entry.name()
            );
            helper.assertTrue(
                    fluidType.getBlockPathType(sourceState, helper.getLevel(), probePos, null, false) == PathType.LAVA,
                    "Expected lava PathType for fluid: " + entry.name()
            );
        }

        // Verify two adjacent sources with a 1-block gap never create a new middle source block
        for (int x = 0; x < 5; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 1, 3), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 3, 3), Blocks.STONE);
        }
        // Light crude oil sources at (1,2,1) and (3,2,1)
        helper.setBlock(new BlockPos(1, 2, 1), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        helper.setBlock(new BlockPos(3, 2, 1), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        // Hydrogen rising gas sources trapped under ceiling at (1,2,3) and (3,2,3)
        helper.setBlock(new BlockPos(1, 2, 3), ModBlocks.HYDROGEN_BLOCK.get());
        helper.setBlock(new BlockPos(3, 2, 3), ModBlocks.HYDROGEN_BLOCK.get());

        helper.runAfterDelay(50, () -> {
            FluidState oilMid = helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(2, 2, 1)));
            FluidState gasMid = helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(2, 2, 3)));
            helper.assertTrue(!oilMid.isSource(), "Expected light crude oil gap not to become a source block");
            helper.assertTrue(!gasMid.isSource(), "Expected hydrogen gap not to become a source block");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 140)
    public static void oilsSpreadShortDistanceLikeLava(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        for (int x = 0; x < 5; x++) {
            helper.setBlock(new BlockPos(x, 2, 1), Blocks.STONE);
            helper.setBlock(new BlockPos(x, 2, 3), Blocks.STONE);
        }
        helper.setBlock(new BlockPos(0, 2, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());

        helper.runAfterDelay(90, () -> {
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(3, 2, 2)).is(ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get()),
                    "Expected light crude oil to reach 3 blocks like lava"
            );
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(4, 2, 2)).isAir(),
                    "Expected light crude oil not to spread 4+ blocks like water"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40, batch = "configSpeed")
    public static void pumpSpeedCanBeConfigured(GameTestHelper helper) {
        int previousTicks = Config.PUMP_WORK_TICKS.getAsInt();
        Config.PUMP_WORK_TICKS.set(2);

        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(2, 2, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        BlockPos pumpPos = new BlockPos(2, 4, 2);
        helper.setBlock(pumpPos, ModBlocks.FLUID_PUMP.get());

        BlockPos absPumpPos = helper.absolutePos(pumpPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absPumpPos, Direction.NORTH);
        helper.assertTrue(miEnergy != null, "Expected Fluid Pump to expose MI EnergyApi.SIDED");
        helper.onEachTick(() -> miEnergy.receive(FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU, false));

        // With 2 ticks per action, extending to y=3 (2t), extending to y=2 (2t), and draining (2t) finishes within 10 ticks
        helper.runAfterDelay(12, () -> {
            try {
                IFluidHandler topHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absPumpPos, Direction.UP);
                helper.assertTrue(topHandler != null, "Expected FluidHandler on top of pump");
                helper.assertTrue(
                        topHandler.getFluidInTank(0).getAmount() == FluidType.BUCKET_VOLUME,
                        "Expected configured faster pump (2 ticks/action) to drain 1000mB within 12 ticks, got "
                                + topHandler.getFluidInTank(0)
                );
                helper.succeed();
            } finally {
                Config.PUMP_WORK_TICKS.set(previousTicks);
            }
        });
    }

    @GameTest(template = "empty_25x28x25", timeoutTicks = 240)
    public static void allGasesDoNotReplenishAndDrainLikeLava(GameTestHelper helper) {
        // Test 2x2 infinite-source prevention across every gas (both sinking and ceiling-trapped rising gases)
        var gases = ModFluids.entries().stream().filter(ModFluids.FluidEntry::gas).toList();
        BlockPos[] gapCheckPositions = new BlockPos[gases.size()];
        for (int i = 0; i < gases.size(); i++) {
            ModFluids.FluidEntry entry = gases.get(i);
            int baseX = (i % 5) * 4 + 1;
            int baseZ = (i / 5) * 4 + 1;
            int y = 2;
            boolean lighter = entry.fluidType().get().isLighterThanAir();
            for (int dx = 0; dx < 2; dx++) {
                for (int dz = 0; dz < 2; dz++) {
                    helper.setBlock(new BlockPos(baseX + dx, y - 1, baseZ + dz), Blocks.STONE);
                    if (lighter) {
                        helper.setBlock(new BlockPos(baseX + dx, y + 1, baseZ + dz), Blocks.STONE);
                    }
                }
            }
            // Border walls so gas stays inside its 2x2 chamber
            for (int dx = -1; dx <= 2; dx++) {
                for (int dz = -1; dz <= 2; dz++) {
                    if (dx == -1 || dx == 2 || dz == -1 || dz == 2) {
                        BlockPos wallPos = new BlockPos(baseX + dx, y, baseZ + dz);
                        helper.setBlock(wallPos, Blocks.STONE);
                    }
                }
            }

            Block gasBlock = entry.block().get();
            helper.setBlock(new BlockPos(baseX, y, baseZ), gasBlock);
            helper.setBlock(new BlockPos(baseX + 1, y, baseZ), gasBlock);
            helper.setBlock(new BlockPos(baseX, y, baseZ + 1), gasBlock);
            gapCheckPositions[i] = new BlockPos(baseX + 1, y, baseZ + 1);
        }

        // Also place a 2x2 source column of rising natural gas in an enclosed chamber (x=18..22, z=18..22)
        for (int x = 18; x <= 22; x++) {
            for (int z = 18; z <= 22; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 6, z), Blocks.STONE);
                if (x == 18 || x == 22 || z == 18 || z == 22) {
                    for (int y = 2; y <= 5; y++) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                    }
                }
            }
        }
        BlockPos[] plumeSources = {
                new BlockPos(20, 2, 20),
                new BlockPos(21, 2, 20),
                new BlockPos(20, 2, 21),
                new BlockPos(21, 2, 21)
        };
        for (BlockPos pos : plumeSources) {
            helper.setBlock(pos, ModBlocks.NATURAL_GAS_BLOCK.get());
        }

        // Phase 1: verify 2x2 corners never convert to sources and plume reached y=5; then remove plume sources
        helper.runAfterDelay(50, () -> {
            for (int i = 0; i < gases.size(); i++) {
                FluidState gapState = helper.getLevel().getFluidState(helper.absolutePos(gapCheckPositions[i]));
                helper.assertTrue(
                        !gapState.isSource(),
                        "Expected 2x2 gas pool not to replenish source for " + gases.get(i).name()
                );
            }
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(20, 5, 20)).is(ModBlocks.NATURAL_GAS_BLOCK.get())
                            && !helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(20, 5, 20))).isSource(),
                    "Expected rising natural gas plume at y=5 to be flowing gas, not a replenished source"
            );
            for (BlockPos pos : plumeSources) {
                helper.setBlock(pos, Blocks.AIR);
            }
        });

        // Phase 2: after removing all source blocks, confirm flowing plume drains away without self-sustaining
        helper.runAfterDelay(200, () -> {
            for (int x = 19; x <= 21; x++) {
                for (int y = 2; y <= 5; y++) {
                    for (int z = 19; z <= 21; z++) {
                        helper.assertTrue(
                                helper.getBlockState(new BlockPos(x, y, z)).isAir(),
                                "Expected rising gas plume to drain completely at " + x + "," + y + "," + z
                                        + ", found " + helper.getBlockState(new BlockPos(x, y, z))
                        );
                    }
                }
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void pumpGuiOpensSyncsEuAndAdjustsSpeed(GameTestHelper helper) {
        for (int x = 1; x <= 3; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(2, 2, 2), ModBlocks.LIGHT_CRUDE_OIL_BLOCK.get());
        BlockPos pumpPos = new BlockPos(2, 4, 2);
        helper.setBlock(pumpPos, ModBlocks.FLUID_PUMP.get());

        BlockPos absPumpPos = helper.absolutePos(pumpPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absPumpPos, Direction.NORTH);
        helper.assertTrue(miEnergy != null, "Expected Fluid Pump to expose MI EnergyApi.SIDED");
        long receivedEu = miEnergy.receive(1_024L, false);
        helper.assertTrue(
                receivedEu == FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU,
                "Expected pump energy insert capped to " + FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU + ", got " + receivedEu
        );

        helper.useBlock(pumpPos, helper.makeMockPlayer(GameType.SURVIVAL));

        FluidPumpBlockEntity pump = helper.getBlockEntity(pumpPos);
        ServerPlayer player = new ServerPlayer(
                helper.getLevel().getServer(),
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "pump-gui-test"),
                ClientInformation.createDefault()
        );
        player.setPos(absPumpPos.getX() + 0.5, absPumpPos.getY(), absPumpPos.getZ() + 0.5);

        FluidPumpMenu pumpMenu = (FluidPumpMenu) pump.createMenu(1, player.getInventory(), player);
        helper.assertTrue(pumpMenu != null && pumpMenu.stillValid(player), "Expected valid FluidPumpMenu");
        player.containerMenu = pumpMenu;

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE
        );
        try {
            pump.writeMenuData(buf);
            FluidPumpMenu clientMenu = ModMenus.FLUID_PUMP.get().create(1, player.getInventory(), buf);
            helper.assertTrue(
                    clientMenu.getEuStored() == receivedEu
                            && clientMenu.getMaxEuStored() == FluidPumpBlockEntity.ENERGY_CAPACITY_EU
                            && clientMenu.getSpeedPercent() == 100,
                    "Expected initial extra-data sync of EU buffer and speed on FluidPumpMenu, got "
                            + clientMenu.getEuStored() + "/" + clientMenu.getMaxEuStored()
                            + " speed=" + clientMenu.getSpeedPercent()
            );
        } finally {
            buf.release();
        }

        helper.assertTrue(
                pumpMenu.getEuStored() == receivedEu && pumpMenu.getMaxEuStored() == FluidPumpBlockEntity.ENERGY_CAPACITY_EU,
                "Expected FluidPumpMenu to expose EU buffer values, got " + pumpMenu.getEuStored() + "/" + pumpMenu.getMaxEuStored()
        );
        helper.assertTrue(
                UpdateMachineConfigPayload.applySettings(player, new UpdateMachineConfigPayload(absPumpPos, 1000, -1)),
                "Expected server payload handler to apply Fluid Pump speed update"
        );
        helper.assertTrue(
                pumpMenu.getSpeedPercent() == 1000 && pumpMenu.getEffectiveTicks() == 2,
                "Expected pump speed update to set 1000% (2t/op), got "
                        + pumpMenu.getSpeedPercent() + "% (" + pumpMenu.getEffectiveTicks() + "t)"
        );

        helper.onEachTick(() -> miEnergy.receive(FluidPumpBlockEntity.MAX_ENERGY_RECEIVE_EU, false));
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(
                    pumpMenu.getFluidAmount() == FluidType.BUCKET_VOLUME
                            && pumpMenu.getStoredFluid() != null
                            && pumpMenu.getStoredFluid().isSame(ModFluids.LIGHT_CRUDE_OIL.get()),
                    "Expected 1000%-speed pump to drain 1000mB Light Crude Oil within 12 ticks, got "
                            + pumpMenu.getFluidAmount() + "mB " + pumpMenu.getStoredFluid()
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 400)
    public static void allGasesCauseDrowningLikeLiquids(GameTestHelper helper) {
        // Enclosed chamber for lighter-than-air Natural Gas
        buildSealedFluidBox(helper, 0, 5, 0, 5, ModBlocks.NATURAL_GAS_BLOCK.get());
        // Enclosed chamber for heavier-than-air Carbon Monoxide
        buildSealedFluidBox(helper, 7, 12, 7, 12, ModBlocks.CARBON_MONOXIDE_BLOCK.get());

        Pig risingGasPig = helper.spawnWithNoFreeWill(EntityType.PIG, 2.5F, 2.0F, 2.5F);
        Pig sinkingGasPig = helper.spawnWithNoFreeWill(EntityType.PIG, 9.5F, 2.0F, 9.5F);

        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            if (entry.gas()) {
                helper.assertTrue(
                        entry.fluidType().get().canDrownIn(risingGasPig),
                        "Expected gas fluid type " + entry.name() + " to allow drowning"
                );
            }
        }

        boolean[] sawRisingAirDrop = {false};
        boolean[] sawSinkingAirDrop = {false};
        helper.onEachTick(() -> {
            if (risingGasPig.getAirSupply() < 285) {
                sawRisingAirDrop[0] = true;
            }
            if (sinkingGasPig.getAirSupply() < 285) {
                sawSinkingAirDrop[0] = true;
            }
        });

        helper.succeedWhen(() -> {
            helper.assertTrue(sawRisingAirDrop[0], "Expected air supply to drop in rising gas (natural_gas)");
            helper.assertTrue(sawSinkingAirDrop[0], "Expected air supply to drop in sinking gas (carbon_monoxide)");
            helper.assertTrue(
                    risingGasPig.getHealth() < risingGasPig.getMaxHealth()
                            && risingGasPig.getLastDamageSource() != null
                            && risingGasPig.getLastDamageSource().is(DamageTypes.DROWN),
                    "Expected entity submerged in gas to take drowning damage (health="
                            + risingGasPig.getHealth() + "/" + risingGasPig.getMaxHealth() + ")"
            );
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void gasTooltipsIncludeFlammableAndExplosiveTags(GameTestHelper helper) {
        Language lang = Language.getInstance();
        helper.assertTrue(
                "Lightweight".equals(lang.getOrDefault("tooltip.extractiveindustries.lighter_than_air")),
                "Expected lightweight tooltip translation"
        );
        helper.assertTrue(
                "Flammable".equals(lang.getOrDefault("tooltip.extractiveindustries.flammable")),
                "Expected flammable tooltip translation"
        );
        helper.assertTrue(
                "Explosive!".equals(lang.getOrDefault("tooltip.extractiveindustries.explosive")),
                "Expected explosive tooltip translation"
        );

        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            List<Component> lines = new ArrayList<>();
            GasTooltips.appendGasTooltips(new FluidStack(entry.source().get(), FluidType.BUCKET_VOLUME), lines);

            if (!entry.gas()) {
                helper.assertTrue(lines.isEmpty(), "Expected no gas tooltips for liquid " + entry.name());
                continue;
            }

            Block block = entry.block().get();
            boolean explosive = block instanceof CombustibleLiquidBlock comb && comb.getCombustion().isExplosive();
            boolean flammableOnly = block instanceof CombustibleLiquidBlock comb
                    && comb.getCombustion().isFlammable() && !explosive;

            Component flammableLine = findTooltipKey(lines, "tooltip.extractiveindustries.flammable");
            Component explosiveLine = findTooltipKey(lines, "tooltip.extractiveindustries.explosive");

            if (explosive) {
                helper.assertTrue(
                        explosiveLine != null
                                && explosiveLine.getStyle().isBold()
                                && explosiveLine.getStyle().isItalic()
                                && ChatFormatting.RED.getColor().equals(explosiveLine.getStyle().getColor() != null
                                        ? explosiveLine.getStyle().getColor().getValue() : null),
                        "Expected bold italic red Explosive! tooltip on " + entry.name()
                );
                helper.assertTrue(flammableLine == null, "Expected Explosive! rather than Flammable on " + entry.name());
            } else if (flammableOnly) {
                helper.assertTrue(
                        flammableLine != null
                                && flammableLine.getStyle().isBold()
                                && flammableLine.getStyle().isItalic()
                                && flammableLine.getStyle().getColor() != null
                                && flammableLine.getStyle().getColor().getValue() == GasTooltips.FLAMMABLE_ORANGE_RGB,
                        "Expected bold italic orange Flammable tooltip on " + entry.name()
                );
                helper.assertTrue(explosiveLine == null, "Unexpected Explosive! tooltip on non-explosive " + entry.name());
            } else {
                helper.assertTrue(
                        flammableLine == null && explosiveLine == null,
                        "Expected no combustion tooltip on non-combustible gas " + entry.name()
                );
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 120)
    public static void ethanolAndSteamBehaveAndTagCorrectly(GameTestHelper helper) {
        assertBucketContains(helper, com.garube.extractiveindustries.registry.ModItems.ETHANOL_BUCKET.get(), ModFluids.ETHANOL.get());
        assertBucketContains(helper, com.garube.extractiveindustries.registry.ModItems.STEAM_BUCKET.get(), ModFluids.STEAM.get());

        helper.assertTrue(
                !ModFluids.ETHANOL.get().getFluidType().isLighterThanAir()
                        && !ModFluids.ETHANOL.get().defaultFluidState().is(net.neoforged.neoforge.common.Tags.Fluids.GASEOUS),
                "Expected ethanol to be a non-gaseous liquid"
        );
        helper.assertTrue(
                ModFluids.STEAM.get().getFluidType().isLighterThanAir()
                        && ModFluids.STEAM.get().defaultFluidState().is(net.neoforged.neoforge.common.Tags.Fluids.GASEOUS),
                "Expected steam to be a lighter-than-air gas"
        );

        // Ethanol is flammable and non-replenishing
        helper.setBlock(new BlockPos(0, 1, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 1, 0), Blocks.STONE);
        helper.setBlock(new BlockPos(0, 2, 0), ModBlocks.ETHANOL_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 0), ModBlocks.ETHANOL_BLOCK.get());
        helper.assertTrue(
                helper.getBlockState(new BlockPos(0, 2, 0)).isFlammable(
                        helper.getLevel(), helper.absolutePos(new BlockPos(0, 2, 0)), Direction.UP
                ) && helper.getBlockState(new BlockPos(0, 2, 0)).getFlammability(
                        helper.getLevel(), helper.absolutePos(new BlockPos(0, 2, 0)), Direction.UP
                ) >= 300,
                "Expected ethanol to be very flammable (flammability >= 300)"
        );

        // Steam rises upwards inside open air
        BlockPos steamOrigin = new BlockPos(2, 2, 3);
        helper.setBlock(steamOrigin, ModBlocks.STEAM_BLOCK.get());

        helper.runAfterDelay(50, () -> {
            FluidState ethanolGap = helper.getLevel().getFluidState(helper.absolutePos(new BlockPos(1, 2, 0)));
            helper.assertTrue(!ethanolGap.isSource(), "Expected ethanol not to self-replenish");
            helper.assertTrue(
                    helper.getBlockState(steamOrigin.above(2)).is(ModBlocks.STEAM_BLOCK.get())
                            && helper.getBlockState(steamOrigin.below()).isAir(),
                    "Expected steam gas to rise upwards"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 100)
    public static void corrosiveFluidsDamageAndPoisonAndEthanolDoesNot(GameTestHelper helper) {
        List<Block> corrosiveBlocks = List.of(
                ModBlocks.NITRIC_ACID_BLOCK.get(),
                ModBlocks.SULFURIC_ACID_BLOCK.get(),
                ModBlocks.HYDROFLUORIC_ACID_BLOCK.get(),
                ModBlocks.HYDROCHLORIC_ACID_BLOCK.get(),
                ModBlocks.FLUORINE_BLOCK.get(),
                ModBlocks.CHLORINE_BLOCK.get(),
                ModBlocks.PHOSGENE_BLOCK.get()
        );

        List<net.minecraft.world.entity.animal.Pig> corrosivePigs = new ArrayList<>();
        for (int i = 0; i < corrosiveBlocks.size(); i++) {
            int x = 1 + (i % 4) * 3;
            int z = 1 + (i / 4) * 3;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    helper.setBlock(new BlockPos(x + dx, 1, z + dz), Blocks.STONE);
                    boolean wall = dx != 0 || dz != 0;
                    helper.setBlock(new BlockPos(x + dx, 2, z + dz), wall ? Blocks.STONE : corrosiveBlocks.get(i));
                    helper.setBlock(new BlockPos(x + dx, 3, z + dz), wall ? Blocks.STONE : corrosiveBlocks.get(i));
                }
            }
            helper.setBlock(new BlockPos(x, 4, z), Blocks.STONE);
            net.minecraft.world.entity.animal.Pig pig =
                    helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.PIG, x + 0.5F, 2.0F, z + 0.5F);
            corrosivePigs.add(pig);
        }

        // Ethanol pool at (10, 2, 10) must not poison or damage the entity inside (before ignition),
        // and must spread fire across adjacent ethanol when ignited.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                helper.setBlock(new BlockPos(10 + dx, 1, 10 + dz), Blocks.STONE);
                boolean wall = dx != 0 || dz != 0;
                helper.setBlock(new BlockPos(10 + dx, 2, 10 + dz), wall ? Blocks.STONE : ModBlocks.ETHANOL_BLOCK.get());
            }
        }
        net.minecraft.world.entity.animal.Pig ethanolPig =
                helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.PIG, 10.5F, 2.0F, 10.5F);

        helper.setBlock(new BlockPos(1, 1, 10), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 10), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 2, 10), ModBlocks.ETHANOL_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 10), ModBlocks.ETHANOL_BLOCK.get());
        ((CombustibleLiquidBlock) ModBlocks.ETHANOL_BLOCK.get())
                .ignite(helper.getLevel(), helper.absolutePos(new BlockPos(1, 2, 10)), null, true);
        helper.assertTrue(
                helper.getBlockState(new BlockPos(1, 3, 10)).is(net.minecraft.tags.BlockTags.FIRE)
                        && helper.getBlockState(new BlockPos(2, 3, 10)).is(net.minecraft.tags.BlockTags.FIRE),
                "Expected ethanol to ignite quickly across adjacent ethanol"
        );

        helper.runAfterDelay(25, () -> {
            for (int i = 0; i < corrosivePigs.size(); i++) {
                net.minecraft.world.entity.animal.Pig pig = corrosivePigs.get(i);
                helper.assertTrue(
                        pig.getHealth() < pig.getMaxHealth(),
                        "Expected corrosive fluid " + corrosiveBlocks.get(i) + " to damage entity"
                );
                helper.assertTrue(
                        pig.hasEffect(net.minecraft.world.effect.MobEffects.POISON),
                        "Expected corrosive fluid " + corrosiveBlocks.get(i) + " to poison entity"
                );
            }
            helper.assertTrue(
                    ethanolPig.getHealth() == ethanolPig.getMaxHealth()
                            && !ethanolPig.hasEffect(net.minecraft.world.effect.MobEffects.POISON),
                    "Expected unignited ethanol not to damage or poison entity"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void causticBrineDamagesAndBucketYieldsNormalBrine(GameTestHelper helper) {
        buildSealedFluidBox(helper, 1, 3, 1, 3, ModBlocks.CAUSTIC_BRINE_BLOCK.get());
        BlockPos probe = new BlockPos(2, 2, 2);
        BlockPos absProbe = helper.absolutePos(probe);
        ItemStack picked = ModBlocks.CAUSTIC_BRINE_BLOCK.get().pickupBlock(
                null, helper.getLevel(), absProbe, helper.getBlockState(probe)
        );
        helper.assertTrue(
                picked.is(ModItems.BRINE_BUCKET.get()),
                "Expected bucketing caustic brine to yield normal Brine Bucket, got " + picked
        );

        helper.setBlock(probe, ModBlocks.CAUSTIC_BRINE_BLOCK.get());
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, 2.5F, 2.0F, 2.5F);
        helper.runAtTickTime(20, () -> {
            helper.assertTrue(
                    pig.getHealth() < pig.getMaxHealth(),
                    "Expected entity inside caustic brine to take damage"
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void solutionCraftingAndRemainingItems(GameTestHelper helper) {
        Item naclDust = MaterialRegistry.getMaterial("sodium_chloride").getPart(EiParts.DUST).asItem();
        Item naclTiny = MaterialRegistry.getMaterial("sodium_chloride").getPart(EiParts.TINY_DUST).asItem();
        Item kclDust = MaterialRegistry.getMaterial("potassium_chloride").getPart(EiParts.DUST).asItem();
        Item kclTiny = MaterialRegistry.getMaterial("potassium_chloride").getPart(EiParts.TINY_DUST).asItem();
        Item cuso4Dust = MaterialRegistry.getMaterial("copper_sulfate").getPart(EiParts.DUST).asItem();
        Item ironDust = MaterialRegistry.getMaterial("iron").getPart(EiParts.DUST).asItem();

        var level = helper.getLevel();
        var recipes = level.getRecipeManager();

        // 1. Water bucket + 1 tiny dust = 100 mM
        CraftingInput tinyInput = CraftingInput.of(2, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(naclTiny)
        ));
        var tinyRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, tinyInput, level)
                .orElseThrow(() -> new AssertionError("Expected water bucket + tiny dust to match solution recipe"));
        helper.assertTrue(
                tinyRecipe.value() instanceof SolutionMixingRecipe,
                "Expected SolutionMixingRecipe match, got " + tinyRecipe.id()
        );
        ItemStack tinyBucket = tinyRecipe.value().assemble(tinyInput, level.registryAccess());
        helper.assertTrue(tinyBucket.is(ModItems.SOLUTION_BUCKET.get()), "Expected solution bucket output");
        helper.assertTrue(
                SolutionHelper.getSolution(tinyBucket).millimolar("sodium_chloride") == SolutionData.TINY_DUST_MILLIMOLAR,
                "Expected 100 mM sodium_chloride, got " + SolutionHelper.getSolution(tinyBucket)
        );
        List<Component> tinyTooltip = new ArrayList<>();
        SolutionHelper.getSolution(tinyBucket).appendTooltips(
                FluidUtil.getFluidContained(tinyBucket).orElse(FluidStack.EMPTY),
                tinyTooltip
        );
        helper.assertTrue(
                tinyTooltip.size() == 1 && "Sodium Chloride (NaCl): 100 mM".equals(tinyTooltip.get(0).getString()),
                "Expected 'Sodium Chloride (NaCl): 100 mM' tooltip, got " + tinyTooltip
        );
        List<Component> halfBucketTooltip = new ArrayList<>();
        SolutionHelper.getSolution(tinyBucket).appendTooltips(
                SolutionHelper.createSolutionFluid(SolutionHelper.getSolution(tinyBucket), 500),
                halfBucketTooltip
        );
        helper.assertTrue(
                halfBucketTooltip.size() == 1 && "Sodium Chloride (NaCl): 50 mmol (100 mM)".equals(halfBucketTooltip.get(0).getString()),
                "Expected 'Sodium Chloride (NaCl): 50 mmol (100 mM)' tooltip, got " + halfBucketTooltip
        );
        for (ItemStack rem : tinyRecipe.value().getRemainingItems(tinyInput)) {
            helper.assertTrue(rem.isEmpty(), "Expected no duplicate remaining bucket item, got " + rem);
        }

        // 2. Water bucket + 1 dust = 900 mM
        CraftingInput dustInput = CraftingInput.of(2, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(naclDust)
        ));
        var dustRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, dustInput, level)
                .orElseThrow(() -> new AssertionError("Expected water bucket + dust to match solution recipe"));
        ItemStack dustBucket = dustRecipe.value().assemble(dustInput, level.registryAccess());
        helper.assertTrue(
                SolutionHelper.getSolution(dustBucket).millimolar("sodium_chloride") == SolutionData.DUST_MILLIMOLAR,
                "Expected 900 mM sodium_chloride, got " + SolutionHelper.getSolution(dustBucket)
        );

        // 3. Incremental addition to existing solution bucket + second salt
        CraftingInput incrementalInput = CraftingInput.of(3, 1, List.of(
                dustBucket.copy(),
                new ItemStack(naclDust),
                new ItemStack(kclTiny)
        ));
        var incRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, incrementalInput, level)
                .orElseThrow(() -> new AssertionError("Expected incremental solution mixing to match"));
        ItemStack incBucket = incRecipe.value().assemble(incrementalInput, level.registryAccess());
        SolutionData incData = SolutionHelper.getSolution(incBucket);
        helper.assertTrue(
                incData.millimolar("sodium_chloride") == 1_800 && incData.millimolar("potassium_chloride") == 100,
                "Expected 1800 mM NaCl and 100 mM KCl, got " + incData
        );

        // 4. Multi-dust + multi-tiny-dust in one grid (2*900 + 3*100 = 2100 mM)
        CraftingInput multiInput = CraftingInput.of(3, 2, List.of(
                new ItemStack(Items.WATER_BUCKET), new ItemStack(naclDust), new ItemStack(naclDust),
                new ItemStack(naclTiny), new ItemStack(naclTiny), new ItemStack(naclTiny)
        ));
        ItemStack multiBucket = recipes.getRecipeFor(RecipeType.CRAFTING, multiInput, level)
                .orElseThrow()
                .value()
                .assemble(multiInput, level.registryAccess());
        helper.assertTrue(
                SolutionHelper.getSolution(multiBucket).millimolar("sodium_chloride") == 2_100,
                "Expected 2100 mM NaCl, got " + SolutionHelper.getSolution(multiBucket)
        );

        // 5. Metal salts from EiMaterials also dissolve
        CraftingInput copperSaltInput = CraftingInput.of(2, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(cuso4Dust)
        ));
        ItemStack copperSaltBucket = recipes.getRecipeFor(RecipeType.CRAFTING, copperSaltInput, level)
                .orElseThrow()
                .value()
                .assemble(copperSaltInput, level.registryAccess());
        helper.assertTrue(
                SolutionHelper.getSolution(copperSaltBucket).millimolar("copper_sulfate") == 900,
                "Expected 900 mM copper_sulfate, got " + SolutionHelper.getSolution(copperSaltBucket)
        );

        // 6. Order-independent canonical equality
        CraftingInput orderA = CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(naclDust),
                new ItemStack(kclDust)
        ));
        CraftingInput orderB = CraftingInput.of(3, 1, List.of(
                new ItemStack(kclDust),
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(naclDust)
        ));
        ItemStack bucketA = recipes.getRecipeFor(RecipeType.CRAFTING, orderA, level).orElseThrow()
                .value().assemble(orderA, level.registryAccess());
        ItemStack bucketB = recipes.getRecipeFor(RecipeType.CRAFTING, orderB, level).orElseThrow()
                .value().assemble(orderB, level.registryAccess());
        FluidStack fluidA = FluidUtil.getFluidContained(bucketA).orElse(FluidStack.EMPTY);
        FluidStack fluidB = FluidUtil.getFluidContained(bucketB).orElse(FluidStack.EMPTY);
        helper.assertTrue(
                FluidStack.isSameFluidSameComponents(fluidA, fluidB),
                "Expected order-independent solution fluids to match: " + fluidA + " vs " + fluidB
        );

        // 7. Non-salt dust must not mix into solution
        CraftingInput invalidInput = CraftingInput.of(2, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                new ItemStack(ironDust)
        ));
        helper.assertTrue(
                recipes.getRecipeFor(RecipeType.CRAFTING, invalidInput, level)
                        .map(r -> !(r.value() instanceof SolutionMixingRecipe))
                        .orElse(true),
                "Expected non-salt iron dust not to match SolutionMixingRecipe"
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void solutionTanksPipesBucketsAndPersistence(GameTestHelper helper) {
        SolutionData expected = SolutionData.of(Map.of(
                "sodium_chloride", 1_800,
                "copper_sulfate", 900
        ));
        ItemStack bucket = SolutionHelper.createSolutionBucket(expected);

        IFluidHandlerItem bucketCap = bucket.getCapability(Capabilities.FluidHandler.ITEM);
        helper.assertTrue(bucketCap != null, "Expected FluidHandler capability on SOLUTION_BUCKET");
        FluidStack inBucket = bucketCap.getFluidInTank(0);
        helper.assertTrue(
                inBucket.is(ModFluids.SOLUTION.get())
                        && inBucket.getAmount() == FluidType.BUCKET_VOLUME
                        && SolutionHelper.getSolution(inBucket).equals(expected),
                "Expected 1000 mB solution with components in bucket, got " + inBucket
        );

        // Empty into a standard NeoForge FluidTank
        FluidTank sourceTank = new FluidTank(4_000);
        FluidActionResult emptied = FluidUtil.tryEmptyContainer(bucket, sourceTank, FluidType.BUCKET_VOLUME, null, true);
        helper.assertTrue(
                emptied.isSuccess() && emptied.getResult().is(Items.BUCKET),
                "Expected emptying solution bucket into FluidTank to yield empty bucket, got " + emptied.getResult()
        );
        helper.assertTrue(
                sourceTank.getFluidAmount() == 1_000 && SolutionHelper.getSolution(sourceTank.getFluid()).equals(expected),
                "Expected 1000 mB stored in sourceTank with preserved SolutionData, got " + sourceTank.getFluid()
        );

        // Emptying a second matching bucket merges cleanly to 2000 mB
        FluidActionResult emptiedSecond = FluidUtil.tryEmptyContainer(
                SolutionHelper.createSolutionBucket(expected), sourceTank, FluidType.BUCKET_VOLUME, null, true
        );
        helper.assertTrue(
                emptiedSecond.isSuccess() && sourceTank.getFluidAmount() == 2_000,
                "Expected matching solution bucket to merge to 2000 mB, got " + sourceTank.getFluidAmount()
        );

        // Standard NeoForge pipe transfer (partial mB packets)
        FluidTank pipeDestTank = new FluidTank(4_000);
        FluidStack transferred1 = FluidUtil.tryFluidTransfer(pipeDestTank, sourceTank, 250, true);
        FluidStack transferred2 = FluidUtil.tryFluidTransfer(pipeDestTank, sourceTank, 750, true);
        helper.assertTrue(
                transferred1.getAmount() == 250
                        && transferred2.getAmount() == 750
                        && pipeDestTank.getFluidAmount() == 1_000
                        && sourceTank.getFluidAmount() == 1_000
                        && SolutionHelper.getSolution(pipeDestTank.getFluid()).equals(expected),
                "Expected partial NeoForge pipe transfers to preserve SolutionData"
        );

        // Mismatched solution composition stays isolated (cannot mix into tank holding different solute)
        FluidTank mismatchTank = new FluidTank(4_000);
        mismatchTank.fill(
                SolutionHelper.createSolutionFluid(SolutionData.of(Map.of("sodium_chloride", 900)), 1_000),
                IFluidHandler.FluidAction.EXECUTE
        );
        FluidStack rejectedTransfer = FluidUtil.tryFluidTransfer(mismatchTank, sourceTank, 500, true);
        helper.assertTrue(
                rejectedTransfer.isEmpty() && mismatchTank.getFluidAmount() == 1_000,
                "Expected pipe transfer of different concentration solution not to mix, got " + rejectedTransfer
        );

        // Fill empty vanilla bucket back from tank via FluidUtil
        FluidActionResult refilled = FluidUtil.tryFillContainer(
                new ItemStack(Items.BUCKET), pipeDestTank, FluidType.BUCKET_VOLUME, null, true
        );
        helper.assertTrue(
                refilled.isSuccess()
                        && refilled.getResult().is(ModItems.SOLUTION_BUCKET.get())
                        && SolutionHelper.getSolution(refilled.getResult()).equals(expected)
                        && pipeDestTank.getFluidAmount() == 0,
                "Expected filling empty bucket from tank to restore SOLUTION_BUCKET with SolutionData, got "
                        + refilled.getResult()
        );

        // NBT / Codec persistence round-trip on FluidTank
        CompoundTag savedTag = sourceTank.writeToNBT(helper.getLevel().registryAccess(), new CompoundTag());
        FluidTank reloadedTank = new FluidTank(4_000);
        reloadedTank.readFromNBT(helper.getLevel().registryAccess(), savedTag);
        helper.assertTrue(
                FluidStack.isSameFluidSameComponents(sourceTank.getFluid(), reloadedTank.getFluid())
                        && reloadedTank.getFluidAmount() == sourceTank.getFluidAmount(),
                "Expected FluidTank NBT round-trip to preserve solution components"
        );

        // In-world water-like physics without infinite replenishment
        FluidType solutionType = ModFluidTypes.SOLUTION.get();
        FluidState solutionState = ModFluids.SOLUTION.get().defaultFluidState();
        BlockPos probePos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.assertTrue(
                solutionType.canSwim(null)
                        && solutionType.getBlockPathType(solutionState, helper.getLevel(), probePos, null, false) == PathType.WATER
                        && !solutionType.canConvertToSource(solutionState, helper.getLevel(), probePos)
                        && !solutionState.canConvertToSource(helper.getLevel(), probePos),
                "Expected solution fluid to behave like non-replenishing water"
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void borosilicateGlassAndTankTagsTabsAndRecipes(GameTestHelper helper) {
        Block glassBlock = ModBlocks.BOROSILICATE_GLASS.get();
        Block tankBlock = ModBlocks.BOROSILICATE_TANK.get();
        helper.assertTrue(glassBlock instanceof TransparentBlock, "Expected Borosilicate Glass to be TransparentBlock");
        helper.assertTrue(tankBlock instanceof BorosilicateTankBlock, "Expected Borosilicate Tank block instance");

        BlockState glassState = glassBlock.defaultBlockState();
        BlockState tankState = tankBlock.defaultBlockState();
        helper.assertTrue(glassState.is(Tags.Blocks.GLASS_BLOCKS), "Expected Borosilicate Glass to have c:glass_blocks");
        helper.assertTrue(glassState.is(ModTags.Blocks.BUILDING), "Expected Borosilicate Glass to have building tag");
        helper.assertTrue(glassState.is(BlockTags.IMPERMEABLE), "Expected Borosilicate Glass to have impermeable tag");
        helper.assertTrue(tankState.is(ModTags.Blocks.MACHINE), "Expected Borosilicate Tank to have machine tag");
        helper.assertTrue(tankState.is(BlockTags.IMPERMEABLE), "Expected Borosilicate Tank to have impermeable tag");

        ItemStack glassItem = new ItemStack(ModItems.BOROSILICATE_GLASS.get());
        ItemStack tankItem = new ItemStack(ModItems.BOROSILICATE_TANK.get());
        helper.assertTrue(glassItem.is(Tags.Items.GLASS_BLOCKS), "Expected Borosilicate Glass item to have c:glass_blocks");
        helper.assertTrue(
                ModCreativeTabs.classify(glassItem) == ModCreativeTabs.TabCategory.BUILDING_BLOCKS,
                "Expected Borosilicate Glass to route to BUILDING_BLOCKS tab"
        );
        helper.assertTrue(
                ModCreativeTabs.classify(tankItem) == ModCreativeTabs.TabCategory.MACHINES,
                "Expected Borosilicate Tank to route to MACHINES tab"
        );

        var level = helper.getLevel();
        var recipes = level.getRecipeManager();

        CraftingInput glassCraft = CraftingInput.of(3, 3, List.of(
                new ItemStack(Items.GLASS), new ItemStack(Items.QUARTZ), new ItemStack(Items.GLASS),
                new ItemStack(Items.QUARTZ), new ItemStack(ModItems.LIMESTONE.get()), new ItemStack(Items.QUARTZ),
                new ItemStack(Items.GLASS), new ItemStack(Items.QUARTZ), new ItemStack(Items.GLASS)
        ));
        var glassRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, glassCraft, level)
                .orElseThrow(() -> new AssertionError("Expected crafting recipe for Borosilicate Glass"));
        ItemStack glassResult = glassRecipe.value().assemble(glassCraft, level.registryAccess());
        helper.assertTrue(
                glassResult.is(ModItems.BOROSILICATE_GLASS.get()) && glassResult.getCount() == 4,
                "Expected 4x Borosilicate Glass from crafting recipe, got " + glassResult
        );

        CraftingInput tankCraft = CraftingInput.of(3, 3, List.of(
                glassItem.copy(), new ItemStack(Items.IRON_INGOT), glassItem.copy(),
                new ItemStack(Items.IRON_INGOT), ItemStack.EMPTY, new ItemStack(Items.IRON_INGOT),
                glassItem.copy(), new ItemStack(Items.IRON_INGOT), glassItem.copy()
        ));
        var tankRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, tankCraft, level)
                .orElseThrow(() -> new AssertionError("Expected crafting recipe for Borosilicate Tank"));
        ItemStack tankResult = tankRecipe.value().assemble(tankCraft, level.registryAccess());
        helper.assertTrue(
                tankResult.is(ModItems.BOROSILICATE_TANK.get()) && tankResult.getCount() == 2,
                "Expected 2x Borosilicate Tank from crafting recipe, got " + tankResult
        );

        boolean hasKilnGlassRecipe = MultiblockRecipes.getRecipes(MultiblockMachineType.KILN).stream()
                .anyMatch(r -> r.outputA().is(ModItems.BOROSILICATE_GLASS.get()));
        helper.assertTrue(hasKilnGlassRecipe, "Expected Kiln recipe for Borosilicate Glass");

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void borosilicateTankMultiblockMergingAndTransfer(GameTestHelper helper) {
        BlockPos cornerA = new BlockPos(1, 2, 1);
        helper.setBlock(cornerA, ModBlocks.BOROSILICATE_TANK.get());

        BlockPos absCornerA = helper.absolutePos(cornerA);
        IFluidHandler singleHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absCornerA, Direction.NORTH);
        helper.assertTrue(singleHandler != null, "Expected FluidHandler capability on Borosilicate Tank");
        helper.assertTrue(
                singleHandler.getTankCapacity(0) == 10_000,
                "Expected single Borosilicate Tank block to hold 10 buckets (10,000 mB), got "
                        + singleHandler.getTankCapacity(0)
        );

        int filledSingle = singleHandler.fill(new FluidStack(Fluids.WATER, 12_000), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(filledSingle == 10_000, "Expected single block fill capped at 10,000 mB, got " + filledSingle);
        helper.assertTrue(
                helper.getBlockState(cornerA).getAnalogOutputSignal(helper.getLevel(), absCornerA) == 15,
                "Expected comparator signal 15 on full tank"
        );

        // Expand into a 2x2x2 multiblock (8 blocks -> 80,000 mB) while retaining existing 10,000 mB Water
        for (int x = 1; x <= 2; x++) {
            for (int y = 2; y <= 3; y++) {
                for (int z = 1; z <= 2; z++) {
                    if (x == 1 && y == 2 && z == 1) {
                        continue;
                    }
                    helper.setBlock(new BlockPos(x, y, z), ModBlocks.BOROSILICATE_TANK.get());
                }
            }
        }

        BlockPos topFar = new BlockPos(2, 3, 2);
        BlockPos topNear = new BlockPos(1, 3, 2);
        BlockPos absTopFar = helper.absolutePos(topFar);
        BlockPos absTopNear = helper.absolutePos(topNear);

        IFluidHandler topFarHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absTopFar, Direction.UP);
        IFluidHandler topNearHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absTopNear, Direction.WEST);
        helper.assertTrue(topFarHandler != null && topNearHandler != null, "Expected FluidHandler on all multiblock faces");
        helper.assertTrue(
                topFarHandler.getTankCapacity(0) == 80_000
                        && topFarHandler.getFluidInTank(0).getAmount() == 10_000
                        && topFarHandler.getFluidInTank(0).getFluid().isSame(Fluids.WATER),
                "Expected 2x2x2 multiblock capacity 80,000 mB retaining 10,000 mB Water, got "
                        + topFarHandler.getFluidInTank(0) + " cap=" + topFarHandler.getTankCapacity(0)
        );

        int filledMore = topFarHandler.fill(new FluidStack(Fluids.WATER, 50_000), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(filledMore == 50_000, "Expected filling 50,000 mB through top-far corner, got " + filledMore);

        BorosilicateTankBlockEntity master = ((BorosilicateTankBlockEntity) helper.getBlockEntity(topFar)).resolveMaster();
        helper.assertTrue(master != null && master.getClusterSize() == 8, "Expected 8-block cluster");
        helper.assertTrue(
                Math.abs(master.getLayerFillFraction(absCornerA.getY()) - 1.0F) < 0.001F
                        && Math.abs(master.getLayerFillFraction(absTopFar.getY()) - 0.5F) < 0.001F,
                "Expected bottom layer 1.0 full and top layer 0.5 full for 60,000 / 80,000 mB"
        );

        FluidStack drained = topNearHandler.drain(25_000, IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(
                drained.getAmount() == 25_000 && singleHandler.getFluidInTank(0).getAmount() == 35_000,
                "Expected draining 25,000 mB from another block to leave 35,000 mB shared, got "
                        + singleHandler.getFluidInTank(0).getAmount()
        );

        // Verify Lava light emission
        BlockPos lavaTankPos = new BlockPos(4, 2, 1);
        helper.setBlock(lavaTankPos, ModBlocks.BOROSILICATE_TANK.get());
        BlockPos absLavaPos = helper.absolutePos(lavaTankPos);
        IFluidHandler lavaHandler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absLavaPos, Direction.NORTH);
        helper.assertTrue(lavaHandler != null, "Expected FluidHandler on lava tank");
        lavaHandler.fill(new FluidStack(Fluids.LAVA, 1_000), IFluidHandler.FluidAction.EXECUTE);
        helper.assertTrue(
                helper.getBlockState(lavaTankPos).getLightEmission(helper.getLevel(), absLavaPos) == 15,
                "Expected Lava inside Borosilicate Tank to emit light level 15"
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void borosilicateTankConflictIsolationAndSplitting(GameTestHelper helper) {
        BlockPos waterPosA = new BlockPos(0, 2, 1);
        BlockPos bridgePos = new BlockPos(1, 2, 1);
        BlockPos waterPosB = new BlockPos(2, 2, 1);
        BlockPos lavaPos = new BlockPos(1, 2, 2);

        helper.setBlock(waterPosA, ModBlocks.BOROSILICATE_TANK.get());
        helper.setBlock(waterPosB, ModBlocks.BOROSILICATE_TANK.get());
        helper.setBlock(lavaPos, ModBlocks.BOROSILICATE_TANK.get());

        IFluidHandler handlerA = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(waterPosA), Direction.UP);
        IFluidHandler handlerB = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(waterPosB), Direction.UP);
        IFluidHandler handlerLava = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(lavaPos), Direction.UP);
        helper.assertTrue(handlerA != null && handlerB != null && handlerLava != null, "Expected tank handlers");

        handlerA.fill(new FluidStack(Fluids.WATER, 8_000), IFluidHandler.FluidAction.EXECUTE);
        handlerB.fill(new FluidStack(Fluids.WATER, 6_000), IFluidHandler.FluidAction.EXECUTE);
        handlerLava.fill(new FluidStack(Fluids.LAVA, 2_000), IFluidHandler.FluidAction.EXECUTE);

        // Place empty bridge between A (Water), B (Water), and lavaPos (Lava): must merge Water A+B+bridge to 14,000 mB and keep Lava isolated
        helper.setBlock(bridgePos, ModBlocks.BOROSILICATE_TANK.get());
        helper.assertTrue(
                handlerA.getTankCapacity(0) == 30_000
                        && handlerA.getFluidInTank(0).getFluid().isSame(Fluids.WATER)
                        && handlerA.getFluidInTank(0).getAmount() == 14_000,
                "Expected Water A+Bridge+B to merge into 30,000 mB / 14,000 mB Water, got "
                        + handlerA.getFluidInTank(0) + " cap=" + handlerA.getTankCapacity(0)
        );
        helper.assertTrue(
                handlerLava.getTankCapacity(0) == 10_000
                        && handlerLava.getFluidInTank(0).getFluid().isSame(Fluids.LAVA)
                        && handlerLava.getFluidInTank(0).getAmount() == 2_000,
                "Expected adjacent Lava tank to stay isolated from Water bridge, got "
                        + handlerLava.getFluidInTank(0) + " cap=" + handlerLava.getTankCapacity(0)
        );

        // Break the bridge block: 14,000 mB Water must split without fluid loss (10,000 mB + 4,000 mB)
        helper.setBlock(bridgePos, Blocks.AIR);
        helper.assertTrue(
                handlerA.getTankCapacity(0) == 10_000
                        && handlerB.getTankCapacity(0) == 10_000
                        && (handlerA.getFluidInTank(0).getAmount() + handlerB.getFluidInTank(0).getAmount()) == 14_000,
                "Expected breaking bridge to preserve all 14,000 mB across A (" + handlerA.getFluidInTank(0).getAmount()
                        + ") and B (" + handlerB.getFluidInTank(0).getAmount() + ")"
        );

        // Adjacent empty tank merges with Lava tank when a Water tank next to it is completely drained
        BlockPos waterHelperPos = new BlockPos(2, 2, 3);
        BlockPos waterAdjacentToLava = new BlockPos(1, 2, 3);
        helper.setBlock(waterHelperPos, ModBlocks.BOROSILICATE_TANK.get());
        IFluidHandler helperHandler = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, helper.absolutePos(waterHelperPos), Direction.UP
        );
        helper.assertTrue(helperHandler != null, "Expected FluidHandler on waterHelperPos");
        helperHandler.fill(new FluidStack(Fluids.WATER, 3_000), IFluidHandler.FluidAction.EXECUTE);
        helper.setBlock(waterAdjacentToLava, ModBlocks.BOROSILICATE_TANK.get());
        helper.setBlock(waterHelperPos, Blocks.AIR);

        IFluidHandler adjacentHandler = helper.getLevel().getCapability(
                Capabilities.FluidHandler.BLOCK, helper.absolutePos(waterAdjacentToLava), Direction.UP
        );
        helper.assertTrue(adjacentHandler != null, "Expected FluidHandler on waterAdjacentToLava");
        helper.assertTrue(
                adjacentHandler.getTankCapacity(0) == 10_000
                        && adjacentHandler.getFluidInTank(0).getFluid().isSame(Fluids.WATER)
                        && adjacentHandler.getFluidInTank(0).getAmount() == 3_000
                        && handlerLava.getTankCapacity(0) == 10_000,
                "Expected Water and Lava tanks adjacent to stay unmerged"
        );
        adjacentHandler.drain(3_000, IFluidHandler.FluidAction.EXECUTE);

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(
                    handlerLava.getTankCapacity(0) == 20_000
                            && handlerLava.getFluidInTank(0).getFluid().isSame(Fluids.LAVA)
                            && handlerLava.getFluidInTank(0).getAmount() == 2_000
                            && adjacentHandler.getTankCapacity(0) == 20_000,
                    "Expected drained adjacent tank to merge with neighboring Lava tank, got cap="
                            + handlerLava.getTankCapacity(0)
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void borosilicateTankConnectedTextures(GameTestHelper helper) {
        helper.assertTrue(
                BorosilicateTankCtm.TILE_COUNT == 47
                        && BorosilicateTankCtm.canonicalMaskForTile(0) == 0
                        && BorosilicateTankCtm.canonicalMaskForTile(46) == 0xFF,
                "Expected 47 canonical CTM states spanning 0..255"
        );

        var level = helper.getLevel();
        BlockPos isolatedPos = new BlockPos(0, 2, 3);
        helper.setBlock(isolatedPos, ModBlocks.BOROSILICATE_TANK.get());
        BlockPos absIsolated = helper.absolutePos(isolatedPos);
        BlockState isolatedState = level.getBlockState(absIsolated);
        for (Direction face : Direction.values()) {
            helper.assertTrue(
                    BorosilicateTankCtm.computeTileIndex(level, absIsolated, isolatedState, face) == 0,
                    "Expected isolated tank face " + face + " to use tile 0"
            );
        }

        // Build a 3x3 vertical wall of connected tanks at z = 1 (x = 1..3, y = 2..4)
        for (int x = 1; x <= 3; x++) {
            for (int y = 2; y <= 4; y++) {
                helper.setBlock(new BlockPos(x, y, 1), ModBlocks.BOROSILICATE_TANK.get());
            }
        }

        BlockPos wallCenter = helper.absolutePos(new BlockPos(2, 3, 1));
        BlockState centerState = level.getBlockState(wallCenter);
        helper.assertTrue(
                BorosilicateTankCtm.computeFaceMask(level, wallCenter, centerState, Direction.SOUTH) == 0xFF
                        && BorosilicateTankCtm.computeTileIndex(level, wallCenter, centerState, Direction.SOUTH) == 46
                        && BorosilicateTankCtm.computeFaceMask(level, wallCenter, centerState, Direction.NORTH) == 0xFF
                        && BorosilicateTankCtm.computeTileIndex(level, wallCenter, centerState, Direction.NORTH) == 46,
                "Expected 3x3 wall center to have full borderless CTM state (tile 46)"
        );

        BlockPos wallTopWest = helper.absolutePos(new BlockPos(1, 4, 1));
        BlockState topWestState = level.getBlockState(wallTopWest);
        int southTopWestMask = BorosilicateTankCtm.computeFaceMask(level, wallTopWest, topWestState, Direction.SOUTH);
        int northTopWestMask = BorosilicateTankCtm.computeFaceMask(level, wallTopWest, topWestState, Direction.NORTH);
        helper.assertTrue(
                southTopWestMask == (BorosilicateTankCtm.RIGHT | BorosilicateTankCtm.DOWN | BorosilicateTankCtm.DOWN_RIGHT),
                "Expected SOUTH top-west corner mask RIGHT|DOWN|DOWN_RIGHT, got " + southTopWestMask
        );
        helper.assertTrue(
                northTopWestMask == (BorosilicateTankCtm.LEFT | BorosilicateTankCtm.DOWN | BorosilicateTankCtm.DOWN_LEFT),
                "Expected NORTH top-west corner mask LEFT|DOWN|DOWN_LEFT, got " + northTopWestMask
        );

        // Put Water in the wall, then carve out (3, 4, 1) to create an L-shape concave corner at (2, 3, 1)
        IFluidHandler wallHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, wallCenter, Direction.SOUTH);
        helper.assertTrue(wallHandler != null, "Expected FluidHandler on wall center");
        wallHandler.fill(new FluidStack(Fluids.WATER, 5_000), IFluidHandler.FluidAction.EXECUTE);

        BlockPos topEastCorner = new BlockPos(3, 4, 1);
        helper.setBlock(topEastCorner, Blocks.AIR);

        int lShapeCenterMask = BorosilicateTankCtm.computeFaceMask(level, wallCenter, centerState, Direction.SOUTH);
        int expectedWithoutTopRight = 0xFF & ~BorosilicateTankCtm.UP_RIGHT;
        helper.assertTrue(
                lShapeCenterMask == expectedWithoutTopRight,
                "Expected L-shape concave corner at wallCenter to clear UP_RIGHT, got " + lShapeCenterMask
        );

        // Place an incompatible Lava tank at (4, 4, 1) while (3, 4, 1) is still empty, then restore (3, 4, 1)
        BlockPos adjacentLavaPos = new BlockPos(4, 4, 1);
        BlockPos absLavaPos = helper.absolutePos(adjacentLavaPos);
        helper.setBlock(adjacentLavaPos, ModBlocks.BOROSILICATE_TANK.get());
        IFluidHandler lavaHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, absLavaPos, Direction.UP);
        helper.assertTrue(lavaHandler != null, "Expected FluidHandler on lava tank");
        lavaHandler.fill(new FluidStack(Fluids.LAVA, 2_000), IFluidHandler.FluidAction.EXECUTE);
        // Restoring (3, 4, 1) touches both the Water wall (more blocks/fluid) and Lava tank, so it joins Water
        helper.setBlock(topEastCorner, ModBlocks.BOROSILICATE_TANK.get());

        BlockPos absTopEast = helper.absolutePos(topEastCorner);
        BlockState topEastState = level.getBlockState(absTopEast);
        int topEastSouthMask = BorosilicateTankCtm.computeFaceMask(level, absTopEast, topEastState, Direction.SOUTH);
        helper.assertTrue(
                (topEastSouthMask & BorosilicateTankCtm.RIGHT) == 0
                        && (topEastSouthMask & BorosilicateTankCtm.LEFT) != 0
                        && (topEastSouthMask & BorosilicateTankCtm.DOWN) != 0,
                "Expected Water wall corner to connect LEFT and DOWN within Water cluster, but NOT RIGHT to Lava cluster; got "
                        + topEastSouthMask
        );

        BlockState lavaState = level.getBlockState(absLavaPos);
        helper.assertTrue(
                BorosilicateTankCtm.computeTileIndex(level, absLavaPos, lavaState, Direction.SOUTH) == 0,
                "Expected incompatible Lava tank next to Water wall to remain disconnected (tile 0)"
        );

        helper.succeed();
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 40)
    public static void electronConfigPotentialSaltsAndGenericSaltItems(GameTestHelper helper) {
        // 1. Every element's parsed electron configuration matches its atomic number
        for (ChemicalElement element : ChemicalElement.values()) {
            helper.assertTrue(
                    element.electronConfiguration().totalElectrons() == element.atomicNumber(),
                    "Electron count mismatch for " + element.symbol()
            );
        }
        helper.assertTrue(
                ChemicalElement.ARGON.candidateCationCharges().isEmpty()
                        && ChemicalElement.ARGON.monatomicAnionCharge() == null,
                "Expected noble gas Argon to yield no ions"
        );
        helper.assertTrue(
                Integer.valueOf(-1).equals(ChemicalElement.CHLORINE.monatomicAnionCharge())
                        && Integer.valueOf(-2).equals(ChemicalElement.SULFUR.monatomicAnionCharge()),
                "Expected halogen/chalcogen anion charges from electron configurations"
        );

        // 2. Oxoanions & polyatomic ions derived/validated from electron configurations
        var sulfate = ChemicalIons.getAnion("sulfate");
        var carbonate = ChemicalIons.getAnion("carbonate");
        var permanganate = ChemicalIons.getAnion("permanganate");
        var ammonium = ChemicalIons.getCation("ammonium");
        helper.assertTrue(
                sulfate != null && sulfate.charge() == -2 && "SO₄".equals(sulfate.formula())
                        && carbonate != null && carbonate.charge() == -2 && "CO₃".equals(carbonate.formula())
                        && permanganate != null && permanganate.charge() == -1 && "MnO₄".equals(permanganate.formula())
                        && ammonium != null && ammonium.charge() == 1 && "NH₄".equals(ammonium.formula()),
                "Expected derived oxoanions and polyatomic ammonium ion"
        );

        // 3. SaltCatalog resolves both curated registered salts and generated un-registered salts
        PotentialSalt potash = SaltCatalog.resolve("potassium_carbonate");
        PotentialSalt kMnO4 = SaltCatalog.resolve("potassium_permanganate");
        PotentialSalt fe2Sulfate = SaltCatalog.resolve("iron_ii_sulfate");
        helper.assertTrue(
                potash != null && "Potash".equals(potash.englishName()) && "K₂CO₃".equals(potash.formula())
                        && kMnO4 != null && "Potassium Permanganate".equals(kMnO4.englishName()) && "KMnO₄".equals(kMnO4.formula())
                        && fe2Sulfate != null && "Iron(II) Sulfate".equals(fe2Sulfate.englishName()) && "FeSO₄".equals(fe2Sulfate.formula()),
                "Expected SaltCatalog to resolve curated and generated salts: potash=" + potash
                        + ", kMnO4=" + kMnO4 + ", fe2Sulfate=" + fe2Sulfate
        );

        // 4. Two-tier physical stack creation: registered item for common salts, DataComponent item for generated salts
        ItemStack naclStack = SolutionHelper.createSaltStack("sodium_chloride", false, 1);
        helper.assertTrue(
                naclStack.is(MaterialRegistry.getMaterial("sodium_chloride").getPart(EiParts.DUST).asItem()),
                "Expected registered dust item for sodium_chloride"
        );

        ItemStack kmno4Stack = SolutionHelper.createSaltStack("potassium_permanganate", false, 1);
        ItemStack tinyFeSo4Stack = SolutionHelper.createSaltStack("iron_ii_sulfate", true, 1);
        helper.assertTrue(
                kmno4Stack.is(ModItems.CHEMICAL_SALT.get()) && tinyFeSo4Stack.is(ModItems.TINY_CHEMICAL_SALT.get()),
                "Expected generic DataComponent salt items for non-registered generated salts"
        );
        helper.assertTrue(
                "Potassium Permanganate Dust".equals(kmno4Stack.getHoverName().getString())
                        && "Tiny Iron(II) Sulfate Dust".equals(tinyFeSo4Stack.getHoverName().getString()),
                "Expected dynamic hover names on generic salt items, got "
                        + kmno4Stack.getHoverName().getString() + " / " + tinyFeSo4Stack.getHoverName().getString()
        );

        List<Component> shiftTooltip = new ArrayList<>();
        ChemicalTooltips.appendChemicalTooltips(kmno4Stack, shiftTooltip, true);
        helper.assertTrue(
                shiftTooltip.size() == 3
                        && "Potassium Permanganate".equals(shiftTooltip.get(0).getString())
                        && shiftTooltip.get(1).getString().contains("KMnO₄"),
                "Expected ChemicalTooltips to render name, formula, and molar mass for generic salt, got " + shiftTooltip
        );

        // 5. Generic DataComponent salts dissolve into SolutionBuckets via SolutionMixingRecipe
        var recipes = helper.getLevel().getRecipeManager();
        CraftingInput mixInput = CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WATER_BUCKET),
                kmno4Stack.copy(),
                tinyFeSo4Stack.copy()
        ));
        var mixRecipe = recipes.getRecipeFor(RecipeType.CRAFTING, mixInput, helper.getLevel())
                .orElseThrow(() -> new AssertionError("Expected generic DataComponent salts to match SolutionMixingRecipe"));
        ItemStack solutionBucket = mixRecipe.value().assemble(mixInput, helper.getLevel().registryAccess());
        SolutionData solution = SolutionHelper.getSolution(solutionBucket);
        helper.assertTrue(
                solution.millimolar("potassium_permanganate") == SolutionData.DUST_MILLIMOLAR
                        && solution.millimolar("iron_ii_sulfate") == SolutionData.TINY_DUST_MILLIMOLAR,
                "Expected dissolved concentrations from generic salt items, got " + solution
        );

        List<Component> solutionTooltip = new ArrayList<>();
        solution.appendTooltips(FluidUtil.getFluidContained(solutionBucket).orElse(FluidStack.EMPTY), solutionTooltip);
        helper.assertTrue(
                solutionTooltip.stream().anyMatch(c -> "Potassium Permanganate (KMnO₄): 900 mM".equals(c.getString()))
                        && solutionTooltip.stream().anyMatch(c -> "Iron(II) Sulfate (FeSO₄): 100 mM".equals(c.getString())),
                "Expected SolutionData tooltips to format generated salts from SaltCatalog, got " + solutionTooltip
        );

        helper.succeed();
    }

    private static void buildSealedFluidBox(
            GameTestHelper helper,
            int minX,
            int maxX,
            int minZ,
            int maxZ,
            Block fluidBlock
    ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
                boolean wall = x == minX || x == maxX || z == minZ || z == maxZ;
                for (int y = 2; y <= 4; y++) {
                    helper.setBlock(new BlockPos(x, y, z), wall ? Blocks.STONE : fluidBlock);
                }
            }
        }
    }

    private static Component findTooltipKey(List<Component> lines, String key) {
        for (Component line : lines) {
            if (line.getContents() instanceof TranslatableContents tc && key.equals(tc.getKey())) {
                return line;
            }
        }
        return null;
    }

    private static void assertBucketContains(GameTestHelper helper, Item bucket, Fluid expectedFluid) {
        ItemStack stack = new ItemStack(bucket);
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        helper.assertTrue(handler != null, "Missing FluidHandler capability on " + bucket);
        FluidStack fluidInTank = handler.getFluidInTank(0);
        helper.assertTrue(
                fluidInTank.getFluid().isSame(expectedFluid) && fluidInTank.getAmount() == FluidType.BUCKET_VOLUME,
                "Expected 1000mB of " + expectedFluid + " in " + bucket + ", got " + fluidInTank
        );
    }
}
