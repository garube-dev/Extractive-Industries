package com.garube.extractiveindustries.gametest;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.MultiblockMachineBlock;
import com.garube.extractiveindustries.block.MultiblockMachineBlockEntity;
import com.garube.extractiveindustries.block.MultiblockMachineType;
import com.garube.extractiveindustries.block.ValveBlock;
import com.garube.extractiveindustries.block.ValveBlockEntity;
import com.garube.extractiveindustries.block.ValveKind;
import com.garube.extractiveindustries.compat.mi.MIEnergyCompat;
import com.garube.extractiveindustries.menu.ValveMenu;
import com.garube.extractiveindustries.recipe.MultiblockRecipes;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModCreativeTabs;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModTags;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ExtractiveIndustries.MODID)
@PrefixGameTestTemplate(false)
public final class ValveGameTests {
    private ValveGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(ValveGameTests.class);
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 20)
    public static void valvesRegisteredTaggedInCreativeTabAndRecipesWork(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (var valveHolder : ModBlocks.VALVES) {
            ValveBlock block = valveHolder.get();
            helper.assertTrue(
                    block.defaultBlockState().is(ModTags.Blocks.MACHINE),
                    "Valve block missing machine block tag: " + block.getValveKind().id()
            );
            helper.assertTrue(
                    block.asItem().getDefaultInstance().is(ModTags.Items.MACHINE),
                    "Valve item missing machine item tag: " + block.getValveKind().id()
            );
            helper.assertTrue(
                    ModCreativeTabs.classify(block.asItem().getDefaultInstance()) == ModCreativeTabs.TabCategory.MACHINES,
                    "Expected valve in MACHINES creative tab: " + block.getValveKind().id()
            );
        }

        // Verify Inlet <-> Outlet shapeless swap recipes
        assertSwapCraft(helper, level, ModBlocks.ITEM_INLET_VALVE.get(), ModBlocks.ITEM_OUTLET_VALVE.get());
        assertSwapCraft(helper, level, ModBlocks.ITEM_OUTLET_VALVE.get(), ModBlocks.ITEM_INLET_VALVE.get());
        assertSwapCraft(helper, level, ModBlocks.FLUID_INLET_VALVE.get(), ModBlocks.FLUID_OUTLET_VALVE.get());
        assertSwapCraft(helper, level, ModBlocks.FLUID_OUTLET_VALVE.get(), ModBlocks.FLUID_INLET_VALVE.get());
        assertSwapCraft(helper, level, ModBlocks.ENERGY_INLET_VALVE.get(), ModBlocks.ENERGY_OUTLET_VALVE.get());
        assertSwapCraft(helper, level, ModBlocks.ENERGY_OUTLET_VALVE.get(), ModBlocks.ENERGY_INLET_VALVE.get());

        // Verify all 5 multiblock machine types have JEI/runtime recipe lists
        for (MultiblockMachineType type : MultiblockMachineType.values()) {
            helper.assertTrue(
                    !MultiblockRecipes.getRecipes(type).isEmpty(),
                    "Expected non-empty MultiblockRecipes list for " + type.id()
            );
        }
        helper.succeed();
    }

    private static void assertSwapCraft(
            GameTestHelper helper,
            ServerLevel level,
            ValveBlock input,
            ValveBlock expectedOutput
    ) {
        CraftingInput crafting = CraftingInput.of(1, 1, List.of(new ItemStack(input)));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, crafting, level);
        helper.assertTrue(
                recipe.isPresent() && recipe.get().value().assemble(crafting, level.registryAccess()).is(expectedOutput.asItem()),
                "Expected shapeless swap recipe " + input.getValveKind().id() + " -> " + expectedOutput.getValveKind().id()
        );
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void valveCapabilitiesDirectionAndAutoTransfer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // 1. Item Inlet auto-pulls from chest on its facing side (WEST) & external extract is blocked
        BlockPos itemChestPos = new BlockPos(1, 1, 2);
        BlockPos itemInletPos = new BlockPos(2, 1, 2);
        helper.setBlock(itemChestPos, Blocks.CHEST);
        ChestBlockEntity itemChest = (ChestBlockEntity) helper.getBlockEntity(itemChestPos);
        itemChest.setItem(0, new ItemStack(Items.IRON_INGOT, 8));
        helper.setBlock(itemInletPos, ModBlocks.ITEM_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.WEST));

        BlockPos absItemInlet = helper.absolutePos(itemInletPos);
        IItemHandler inletCap = level.getCapability(Capabilities.ItemHandler.BLOCK, absItemInlet, Direction.UP);
        helper.assertTrue(inletCap != null, "Expected ItemHandler capability on Item Inlet Valve");
        ItemStack rejectedExtract = inletCap.extractItem(0, 1, false);
        helper.assertTrue(rejectedExtract.isEmpty(), "Item Inlet Valve must block external item extraction");

        // 2. Item Outlet auto-pushes into chest on its facing side (EAST) & external insert is blocked
        BlockPos itemOutletPos = new BlockPos(2, 1, 4);
        BlockPos itemOutChestPos = new BlockPos(3, 1, 4);
        helper.setBlock(itemOutletPos, ModBlocks.ITEM_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.EAST));
        helper.setBlock(itemOutChestPos, Blocks.CHEST);
        ValveBlockEntity itemOutletBe = (ValveBlockEntity) helper.getBlockEntity(itemOutletPos);
        itemOutletBe.getItemInventory().setStackInSlot(0, new ItemStack(Items.GOLD_INGOT, 4));
        IItemHandler outletCap = level.getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(itemOutletPos), Direction.UP);
        helper.assertTrue(outletCap != null, "Expected ItemHandler capability on Item Outlet Valve");
        ItemStack rejectedInsert = outletCap.insertItem(0, new ItemStack(Items.COAL, 1), false);
        helper.assertTrue(rejectedInsert.getCount() == 1, "Item Outlet Valve must block external item insertion");

        // 3. Fluid Outlet (with water) pushing into Fluid Inlet facing WEST
        BlockPos fluidOutPos = new BlockPos(5, 1, 2);
        BlockPos fluidInPos = new BlockPos(6, 1, 2);
        helper.setBlock(fluidOutPos, ModBlocks.FLUID_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.EAST));
        helper.setBlock(fluidInPos, ModBlocks.FLUID_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.WEST));
        ValveBlockEntity fluidOutBe = (ValveBlockEntity) helper.getBlockEntity(fluidOutPos);
        fluidOutBe.getFluidTank().fill(new FluidStack(Fluids.WATER, 2000), IFluidHandler.FluidAction.EXECUTE);
        IFluidHandler fluidOutCap = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(fluidOutPos), Direction.UP);
        helper.assertTrue(fluidOutCap != null, "Expected FluidHandler on Fluid Outlet Valve");
        helper.assertTrue(fluidOutCap.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE) == 0,
                "Fluid Outlet Valve must reject external fill");
        IFluidHandler fluidInCap = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(fluidInPos), Direction.UP);
        helper.assertTrue(fluidInCap != null, "Expected FluidHandler on Fluid Inlet Valve");
        helper.assertTrue(fluidInCap.drain(500, IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                "Fluid Inlet Valve must reject external drain");

        // 4. Energy Outlet only exposes capability on FACING (SOUTH) & auto-pushes to Energy Inlet
        BlockPos energyOutPos = new BlockPos(8, 1, 2);
        BlockPos energyInPos = new BlockPos(8, 1, 3);
        helper.setBlock(energyOutPos, ModBlocks.ENERGY_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.SOUTH));
        helper.setBlock(energyInPos, ModBlocks.ENERGY_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.NORTH));
        ValveBlockEntity energyOutBe = (ValveBlockEntity) helper.getBlockEntity(energyOutPos);
        ValveBlockEntity energyInBe = (ValveBlockEntity) helper.getBlockEntity(energyInPos);
        energyOutBe.receiveInternalEu(100L);
        BlockPos absEnergyOut = helper.absolutePos(energyOutPos);
        helper.assertTrue(level.getCapability(Capabilities.EnergyStorage.BLOCK, absEnergyOut, Direction.NORTH) == null,
                "Energy Outlet Valve must not expose EnergyStorage on non-port side NORTH");
        IEnergyStorage southEnergy = level.getCapability(Capabilities.EnergyStorage.BLOCK, absEnergyOut, Direction.SOUTH);
        helper.assertTrue(southEnergy != null && southEnergy.canExtract() && !southEnergy.canReceive(),
                "Energy Outlet Valve must expose extract-only EnergyStorage on port side SOUTH");

        if (net.neoforged.fml.ModList.get().isLoaded("modern_industrialization")) {
            helper.assertTrue(
                    MIEnergyCompat.canReceive(level, helper.absolutePos(energyInPos), Direction.NORTH),
                    "Energy Inlet Valve should expose MI EU receiver capability"
            );
        }

        // 5. Menu button toggles autoTransfer & cycles FACING
        ServerPlayer player = new ServerPlayer(
                level.getServer(), level, new GameProfile(UUID.randomUUID(), "valve-menu-test"), ClientInformation.createDefault()
        );
        player.setPos(absItemInlet.getX() + 0.5, absItemInlet.getY(), absItemInlet.getZ() + 0.5);
        ValveBlockEntity itemInletBe = (ValveBlockEntity) helper.getBlockEntity(itemInletPos);
        ValveMenu menu = new ValveMenu(1, player.getInventory(), itemInletBe);
        player.containerMenu = menu;
        helper.assertTrue(itemInletBe.isAutoTransfer(), "AutoTransfer should default to true");
        helper.assertTrue(menu.clickMenuButton(player, ValveMenu.BUTTON_TOGGLE_AUTO), "Toggle auto button should succeed");
        helper.assertFalse(itemInletBe.isAutoTransfer(), "AutoTransfer should toggle to false");
        helper.assertTrue(menu.clickMenuButton(player, ValveMenu.BUTTON_TOGGLE_AUTO), "Toggle auto button back on");
        Direction oldFacing = energyOutBe.getFacing();
        player.setPos(absEnergyOut.getX() + 0.5, absEnergyOut.getY(), absEnergyOut.getZ() + 0.5);
        ValveMenu energyMenu = new ValveMenu(2, player.getInventory(), energyOutBe);
        player.containerMenu = energyMenu;
        helper.assertTrue(energyMenu.clickMenuButton(player, ValveMenu.BUTTON_CYCLE_FACING), "Cycle facing button should succeed");
        helper.assertTrue(energyOutBe.getFacing() != oldFacing, "Expected Cycle Facing button to rotate port");
        // Restore SOUTH facing for auto-push tick test
        level.setBlock(absEnergyOut, ModBlocks.ENERGY_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.SOUTH), 3);

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(
                    itemInletBe.getItemInventory().getStackInSlot(0).is(Items.IRON_INGOT)
                            && itemInletBe.getItemInventory().getStackInSlot(0).getCount() == 8,
                    "Expected Item Inlet Valve to auto-pull iron ingots from chest"
            );
            ChestBlockEntity outChest = (ChestBlockEntity) helper.getBlockEntity(itemOutChestPos);
            helper.assertTrue(
                    outChest.getItem(0).is(Items.GOLD_INGOT) && outChest.getItem(0).getCount() == 4,
                    "Expected Item Outlet Valve to auto-push gold ingots to chest"
            );
            ValveBlockEntity fluidInBe = (ValveBlockEntity) helper.getBlockEntity(fluidInPos);
            helper.assertTrue(
                    fluidInBe.getFluidTank().getFluidAmount() == 2000,
                    "Expected Fluid Outlet -> Fluid Inlet transfer of 2000 mB, got " + fluidInBe.getFluidTank().getFluidAmount()
            );
            helper.assertTrue(
                    energyInBe.getEnergyStorage().getEuStored() == 100L,
                    "Expected Energy Outlet -> Energy Inlet push of 100 EU, got " + energyInBe.getEnergyStorage().getEuStored()
            );
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 260)
    public static void multiblockFormsWithValvesTransfersItemsPowersElectricallyAndUnlinks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos controllerPos = new BlockPos(6, 2, 3);
        Direction facing = Direction.NORTH;
        Direction back = facing.getOpposite(); // SOUTH
        Direction right = facing.getClockWise(); // EAST
        Direction left = facing.getCounterClockWise(); // WEST

        // Build 3x3x4 Terracotta Kiln with hollow center
        int minHeight = MultiblockMachineType.KILN.minHeight();
        int maxHeight = MultiblockMachineType.KILN.maxHeight();
        for (int depth = 0; depth <= 2; depth++) {
            for (int width = -1; width <= 1; width++) {
                for (int height = minHeight; height <= maxHeight; height++) {
                    BlockPos pos = controllerPos.relative(back, depth).relative(right, width).relative(Direction.UP, height);
                    if (depth == 0 && width == 0 && height == 0) {
                        helper.setBlock(
                                pos,
                                ModBlocks.KILN.get().defaultBlockState().setValue(MultiblockMachineBlock.FACING, facing)
                        );
                    } else if (depth == 1 && width == 0 && height > minHeight && height < maxHeight) {
                        helper.setBlock(pos, Blocks.AIR);
                    } else {
                        helper.setBlock(pos, Blocks.TERRACOTTA);
                    }
                }
            }
        }

        // Replace shell positions with Item Inlet, Item Outlet, Energy Inlet, Fluid Inlet/Outlet valves
        BlockPos itemInletPos = controllerPos.relative(back, 1).relative(left, 1);
        BlockPos itemOutletPos = controllerPos.relative(back, 1).relative(right, 1);
        BlockPos energyInletPos = controllerPos.relative(back, 2).relative(Direction.UP, 1);
        BlockPos fluidInletPos = controllerPos.relative(back, 2).relative(left, 1);
        BlockPos fluidOutletPos = controllerPos.relative(back, 2).relative(right, 1);

        helper.setBlock(itemInletPos, ModBlocks.ITEM_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.WEST));
        helper.setBlock(itemOutletPos, ModBlocks.ITEM_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.EAST));
        helper.setBlock(energyInletPos, ModBlocks.ENERGY_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.UP));
        helper.setBlock(fluidInletPos, ModBlocks.FLUID_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.SOUTH));
        helper.setBlock(fluidOutletPos, ModBlocks.FLUID_OUTLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.SOUTH));

        // Adjacent input chest with Bricks + Clay and empty output chest
        BlockPos inChestPos = itemInletPos.west();
        BlockPos outChestPos = itemOutletPos.east();
        helper.setBlock(inChestPos, Blocks.CHEST);
        helper.setBlock(outChestPos, Blocks.CHEST);
        ChestBlockEntity inChest = (ChestBlockEntity) helper.getBlockEntity(inChestPos);
        inChest.setItem(0, new ItemStack(Items.BRICKS, 1));
        inChest.setItem(1, new ItemStack(Items.CLAY_BALL, 1));

        // Charge Energy Inlet Valve via FE capability (512 EU max per transfer call -> 4 pulses = 2,048 EU)
        IEnergyStorage energyCap = level.getCapability(
                Capabilities.EnergyStorage.BLOCK,
                helper.absolutePos(energyInletPos),
                Direction.UP
        );
        helper.assertTrue(energyCap != null, "Expected EnergyStorage capability on linked Energy Inlet Valve");
        for (int pulse = 0; pulse < 4; pulse++) {
            energyCap.receiveEnergy(Integer.MAX_VALUE, false);
        }

        MultiblockMachineBlockEntity kiln = (MultiblockMachineBlockEntity) helper.getBlockEntity(controllerPos);
        ValveBlockEntity itemInletBe = (ValveBlockEntity) helper.getBlockEntity(itemInletPos);
        ValveBlockEntity itemOutletBe = (ValveBlockEntity) helper.getBlockEntity(itemOutletPos);
        ValveBlockEntity energyInletBe = (ValveBlockEntity) helper.getBlockEntity(energyInletPos);
        long initialEu = energyInletBe.getEnergyStorage().getEuStored();
        helper.assertTrue(initialEu >= 2_000L, "Expected Energy Inlet Valve to buffer >= 2,000 EU, got " + initialEu);

        helper.runAfterDelay(10, () -> {
            helper.assertTrue(kiln.isFormed(), "Kiln must form with Item, Fluid, and Energy valves in shell");
            helper.assertTrue(itemInletBe.isLinked() && itemOutletBe.isLinked() && energyInletBe.isLinked(),
                    "All valves in formed multiblock shell must link to controller");
        });

        helper.runAfterDelay(230, () -> {
            ChestBlockEntity outChest = (ChestBlockEntity) helper.getBlockEntity(outChestPos);
            ItemStack produced = outChest.getItem(0);
            helper.assertTrue(
                    produced.is(ModItems.FIREBRICK.get()) && produced.getCount() == 2,
                    "Expected electrically powered Kiln with valves to export 2 Firebrick Block into chest, got " + produced
            );
            helper.assertTrue(
                    energyInletBe.getEnergyStorage().getEuStored() <= initialEu - 800L,
                    "Expected Energy Inlet Valve EU buffer to decrease by at least 800 EU after powering 200t Kiln recipe"
            );

            // Breaking controller must unlink valves on subsequent tick
            level.destroyBlock(helper.absolutePos(controllerPos), false);
        });

        helper.runAfterDelay(235, () -> {
            helper.assertFalse(itemInletBe.isLinked(), "Item Inlet Valve must unlink when controller is broken");
            helper.assertFalse(itemOutletBe.isLinked(), "Item Outlet Valve must unlink when controller is broken");
            helper.assertFalse(energyInletBe.isLinked(), "Energy Inlet Valve must unlink when controller is broken");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 200)
    public static void multiblockFluidFuelValvePowersProcessing(GameTestHelper helper) {
        BlockPos controllerPos = new BlockPos(6, 2, 3);
        Direction facing = Direction.NORTH;
        Direction back = facing.getOpposite();
        Direction right = facing.getClockWise();

        for (int depth = 0; depth <= 2; depth++) {
            for (int width = -1; width <= 1; width++) {
                for (int height = -1; height <= 1; height++) {
                    BlockPos pos = controllerPos.relative(back, depth).relative(right, width).relative(Direction.UP, height);
                    if (depth == 0 && width == 0 && height == 0) {
                        helper.setBlock(
                                pos,
                                ModBlocks.COKE_OVEN.get().defaultBlockState().setValue(MultiblockMachineBlock.FACING, facing)
                        );
                    } else if (depth == 1 && width == 0 && height == 0) {
                        helper.setBlock(pos, Blocks.AIR);
                    } else {
                        helper.setBlock(pos, ModBlocks.FIREBRICK.get());
                    }
                }
            }
        }

        BlockPos fluidInletPos = controllerPos.relative(back, 2);
        helper.setBlock(fluidInletPos, ModBlocks.FLUID_INLET_VALVE.get().defaultBlockState().setValue(ValveBlock.FACING, Direction.SOUTH));
        ValveBlockEntity fluidValve = (ValveBlockEntity) helper.getBlockEntity(fluidInletPos);
        fluidValve.getFluidTank().fill(new FluidStack(ModFluids.ETHANOL.get(), 1000), IFluidHandler.FluidAction.EXECUTE);

        MultiblockMachineBlockEntity cokeOven = (MultiblockMachineBlockEntity) helper.getBlockEntity(controllerPos);
        cokeOven.getInventory().setStackInSlot(MultiblockMachineBlockEntity.SLOT_INPUT_A, new ItemStack(Items.OAK_LOG, 1));

        helper.runAfterDelay(180, () -> {
            helper.assertTrue(cokeOven.isFormed(), "Coke Oven with Fluid Inlet Valve must be formed");
            ItemStack out = cokeOven.getInventory().getStackInSlot(MultiblockMachineBlockEntity.SLOT_OUTPUT_A);
            helper.assertTrue(
                    out.is(Items.CHARCOAL) && out.getCount() == 2,
                    "Expected Ethanol in Fluid Inlet Valve to power Coke Oven to produce 2 Charcoal, got " + out
            );
            helper.assertTrue(
                    fluidValve.getFluidTank().getFluidAmount() < 1000,
                    "Expected Ethanol to be consumed from Fluid Inlet Valve"
            );
            helper.succeed();
        });
    }
}
