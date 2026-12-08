package com.garube.extractiveindustries.gametest;

import aztech.modern_industrialization.api.energy.CableTier;
import aztech.modern_industrialization.api.energy.EnergyApi;
import aztech.modern_industrialization.api.energy.MIEnergyStorage;
import com.garube.extractiveindustries.Config;
import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.QuarryBlock;
import com.garube.extractiveindustries.block.QuarryBlockEntity;
import com.garube.extractiveindustries.block.TunnelBorerBlock;
import com.garube.extractiveindustries.block.TunnelBorerBlockEntity;
import com.garube.extractiveindustries.block.WellDrillerBlockEntity;
import com.garube.extractiveindustries.menu.QuarryMenu;
import com.garube.extractiveindustries.menu.TunnelBorerMenu;
import com.garube.extractiveindustries.menu.WellDrillerMenu;
import com.garube.extractiveindustries.network.UpdateMachineConfigPayload;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModMenus;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;

@GameTestHolder(ExtractiveIndustries.MODID)
@PrefixGameTestTemplate(false)
public final class QuarryGameTests {
    private QuarryGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(QuarryGameTests.class);
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 40)
    public static void quarryRequiresPower(GameTestHelper helper) {
        BlockPos quarryPos = new BlockPos(6, 2, 1);
        helper.setBlock(quarryPos, ModBlocks.QUARRY.get().defaultBlockState().setValue(QuarryBlock.FACING, Direction.NORTH));
        helper.setBlock(new BlockPos(6, 1, 2), Blocks.STONE);

        helper.runAfterDelay(20, () -> {
            QuarryBlockEntity quarry = helper.getBlockEntity(quarryPos);
            helper.assertTrue(quarry.getFrameIndex() == 0 && !quarry.isFrameComplete(), "Expected unpowered quarry not to build frame");
            helper.assertTrue(helper.getBlockState(new BlockPos(6, 1, 2)).is(Blocks.STONE), "Expected unpowered quarry not to mine");
            helper.succeed();
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 450)
    public static void quarryBuildsFrameMinesAndOutputsToChest(GameTestHelper helper) {
        BlockPos quarryPos = new BlockPos(6, 2, 1);
        BlockPos chestPos = new BlockPos(6, 2, 0);
        BlockPos orePos = new BlockPos(6, 1, 2);
        BlockPos stonePos = new BlockPos(5, 1, 2);
        BlockPos bedrockPos = new BlockPos(6, 0, 2);

        helper.setBlock(quarryPos, ModBlocks.QUARRY.get().defaultBlockState().setValue(QuarryBlock.FACING, Direction.NORTH));
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(orePos, Blocks.IRON_ORE);
        helper.setBlock(stonePos, Blocks.STONE);
        helper.setBlock(bedrockPos, Blocks.BEDROCK);

        BlockPos absQuarryPos = helper.absolutePos(quarryPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absQuarryPos, Direction.EAST);
        helper.assertTrue(miEnergy != null, "Expected Quarry to expose MI EnergyApi.SIDED");
        helper.assertTrue(miEnergy.canConnect(CableTier.LV), "Expected Quarry to accept LV MI cables");
        helper.onEachTick(() -> miEnergy.receive(QuarryBlockEntity.MAX_ENERGY_RECEIVE_EU, false));

        helper.succeedWhen(() -> {
            QuarryBlockEntity quarry = helper.getBlockEntity(quarryPos);
            helper.assertTrue(quarry.isFrameComplete(), "Expected quarry to finish building frame");
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(1, 6, 1)).is(ModBlocks.QUARRY_FRAME.get())
                            && helper.getBlockState(new BlockPos(11, 6, 11)).is(ModBlocks.QUARRY_FRAME.get()),
                    "Expected top corner quarry frame blocks at (1,6,1) and (11,6,11)"
            );
            helper.assertTrue(
                    helper.getBlockState(orePos).isAir() && helper.getBlockState(stonePos).isAir(),
                    "Expected quarry to mine iron ore and stone at y=1"
            );
            helper.assertTrue(
                    helper.getBlockState(bedrockPos).is(Blocks.BEDROCK),
                    "Expected quarry not to mine bedrock"
            );

            ChestBlockEntity chest = helper.getBlockEntity(chestPos);
            helper.assertTrue(containsItem(chest, Items.RAW_IRON), "Expected raw iron from mined ore in adjacent chest");
            helper.assertTrue(containsItem(chest, Items.COBBLESTONE), "Expected cobblestone from mined stone in adjacent chest");

            helper.setBlock(quarryPos, Blocks.AIR);
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(1, 6, 1)).isAir()
                            && helper.getBlockState(new BlockPos(11, 6, 11)).isAir(),
                    "Expected breaking quarry to remove its frame blocks"
            );
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 140, batch = "configSpeed")
    public static void quarrySpeedCanBeConfigured(GameTestHelper helper) {
        int prevFrameTicks = Config.QUARRY_FRAME_TICKS_PER_BLOCK.getAsInt();
        int prevMineTicks = Config.QUARRY_MINE_TICKS_PER_BLOCK.getAsInt();
        Config.QUARRY_FRAME_TICKS_PER_BLOCK.set(1);
        Config.QUARRY_MINE_TICKS_PER_BLOCK.set(1);

        BlockPos quarryPos = new BlockPos(6, 2, 1);
        BlockPos stonePos = new BlockPos(6, 1, 2);
        helper.setBlock(quarryPos, ModBlocks.QUARRY.get().defaultBlockState().setValue(QuarryBlock.FACING, Direction.NORTH));
        helper.setBlock(stonePos, Blocks.STONE);

        BlockPos absQuarryPos = helper.absolutePos(quarryPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absQuarryPos, Direction.EAST);
        helper.assertTrue(miEnergy != null, "Expected Quarry to expose MI EnergyApi.SIDED");
        helper.onEachTick(() -> miEnergy.receive(QuarryBlockEntity.MAX_ENERGY_RECEIVE_EU, false));

        // 91 frame blocks + mining needs >190 ticks at default speed (2t/frame, 10t/mine); at 1t/action it finishes <=110t
        helper.runAfterDelay(110, () -> {
            try {
                QuarryBlockEntity quarry = helper.getBlockEntity(quarryPos);
                helper.assertTrue(quarry.isFrameComplete(), "Expected faster quarry to complete frame within 110 ticks");
                helper.assertTrue(
                        helper.getBlockState(stonePos).isAir(),
                        "Expected faster quarry to mine stone within 110 ticks"
                );
                helper.succeed();
            } finally {
                Config.QUARRY_FRAME_TICKS_PER_BLOCK.set(prevFrameTicks);
                Config.QUARRY_MINE_TICKS_PER_BLOCK.set(prevMineTicks);
            }
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 160)
    public static void quarryGuiOpensSyncsEuAdjustsSpeedAndDiameter(GameTestHelper helper) {
        BlockPos quarryPos = new BlockPos(6, 2, 1);
        BlockPos innerStonePos = new BlockPos(6, 1, 2);
        BlockPos outerStonePos = new BlockPos(2, 1, 2);
        helper.setBlock(quarryPos, ModBlocks.QUARRY.get().defaultBlockState().setValue(QuarryBlock.FACING, Direction.NORTH));
        helper.setBlock(innerStonePos, Blocks.STONE);
        helper.setBlock(outerStonePos, Blocks.STONE);

        BlockPos absQuarryPos = helper.absolutePos(quarryPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absQuarryPos, Direction.EAST);
        helper.assertTrue(miEnergy != null, "Expected Quarry to expose MI EnergyApi.SIDED");
        long receivedEu = miEnergy.receive(4_096L, false);
        helper.assertTrue(
                receivedEu == QuarryBlockEntity.MAX_ENERGY_RECEIVE_EU,
                "Expected quarry energy insert capped to " + QuarryBlockEntity.MAX_ENERGY_RECEIVE_EU + ", got " + receivedEu
        );

        helper.useBlock(quarryPos, helper.makeMockPlayer(GameType.SURVIVAL));

        QuarryBlockEntity quarry = helper.getBlockEntity(quarryPos);
        ServerPlayer player = new ServerPlayer(
                helper.getLevel().getServer(),
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "quarry-gui-test"),
                ClientInformation.createDefault()
        );
        player.setPos(absQuarryPos.getX() + 0.5, absQuarryPos.getY(), absQuarryPos.getZ() + 0.5);

        QuarryMenu quarryMenu = (QuarryMenu) quarry.createMenu(1, player.getInventory(), player);
        helper.assertTrue(quarryMenu != null && quarryMenu.stillValid(player), "Expected valid QuarryMenu");
        player.containerMenu = quarryMenu;

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE
        );
        try {
            quarry.writeMenuData(buf);
            QuarryMenu clientMenu = ModMenus.QUARRY.get().create(1, player.getInventory(), buf);
            helper.assertTrue(
                    clientMenu.getEuStored() == receivedEu
                            && clientMenu.getMaxEuStored() == QuarryBlockEntity.ENERGY_CAPACITY_EU
                            && clientMenu.getDiameter() == 9
                            && clientMenu.getSpeedPercent() == 100,
                    "Expected initial extra-data sync of EU buffer, speed, and diameter on QuarryMenu, got "
                            + clientMenu.getEuStored() + "/" + clientMenu.getMaxEuStored()
                            + " speed=" + clientMenu.getSpeedPercent() + " diameter=" + clientMenu.getDiameter()
            );
        } finally {
            buf.release();
        }

        helper.assertTrue(
                quarryMenu.getEuStored() == receivedEu && quarryMenu.getMaxEuStored() == QuarryBlockEntity.ENERGY_CAPACITY_EU,
                "Expected QuarryMenu to expose EU buffer, got " + quarryMenu.getEuStored() + "/" + quarryMenu.getMaxEuStored()
        );
        helper.assertTrue(quarryMenu.getDiameter() == 9, "Expected default quarry diameter 9, got " + quarryMenu.getDiameter());

        // Switch quarry to 1000% speed (1t mine / 1t frame) and diameter 5 (5x5 interior)
        helper.assertTrue(
                UpdateMachineConfigPayload.applySettings(player, new UpdateMachineConfigPayload(absQuarryPos, 1000, 5)),
                "Expected server payload handler to apply Quarry speed and diameter"
        );
        helper.assertTrue(
                quarryMenu.getSpeedPercent() == 1000 && quarryMenu.getDiameter() == 5,
                "Expected menu to reflect 1000% speed and diameter 5 (5x5)"
        );

        helper.onEachTick(() -> miEnergy.receive(QuarryBlockEntity.MAX_ENERGY_RECEIVE_EU, false));
        helper.runAfterDelay(110, () -> {
            helper.assertTrue(quarry.isFrameComplete(), "Expected resized faster quarry to complete 5x5 frame");
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(3, 6, 1)).is(ModBlocks.QUARRY_FRAME.get())
                            && helper.getBlockState(new BlockPos(9, 6, 7)).is(ModBlocks.QUARRY_FRAME.get()),
                    "Expected top corner quarry frame blocks for diameter=5 (5x5) at (3,6,1) and (9,6,7)"
            );
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(1, 6, 1)).isAir(),
                    "Expected default diameter=9 frame position (1,6,1) not to have frame blocks"
            );
            helper.assertTrue(
                    helper.getBlockState(innerStonePos).isAir(),
                    "Expected quarry to mine stone inside new diameter=5 area"
            );
            helper.assertTrue(
                    helper.getBlockState(outerStonePos).is(Blocks.STONE),
                    "Expected quarry not to mine stone outside new diameter=5 area"
            );
            quarry.setDiameter(1);
            helper.assertTrue(quarry.getDiameter() == QuarryBlockEntity.MIN_DIAMETER, "Expected min diameter clamp");
            quarry.setDiameter(99);
            helper.assertTrue(quarry.getDiameter() == QuarryBlockEntity.MAX_DIAMETER, "Expected max diameter clamp");
            helper.setBlock(quarryPos, Blocks.AIR);
            helper.succeed();
        });
    }

    @GameTest(template = "empty_5x7x5", timeoutTicks = 120)
    public static void wellDrillerDrillsStraightDownOutputsToChestAndSyncsGui(GameTestHelper helper) {
        BlockPos drillerPos = new BlockPos(2, 5, 2);
        BlockPos chestPos = new BlockPos(2, 5, 1);
        BlockPos stonePos = new BlockPos(2, 4, 2);
        BlockPos orePos = new BlockPos(2, 3, 2);
        BlockPos bedrockPos = new BlockPos(2, 1, 2);
        BlockPos sideStoneA = new BlockPos(1, 4, 2);
        BlockPos sideStoneB = new BlockPos(3, 3, 2);

        helper.setBlock(drillerPos, ModBlocks.WELL_DRILLER.get());
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(stonePos, Blocks.STONE);
        helper.setBlock(orePos, Blocks.IRON_ORE);
        helper.setBlock(bedrockPos, Blocks.BEDROCK);
        helper.setBlock(sideStoneA, Blocks.STONE);
        helper.setBlock(sideStoneB, Blocks.STONE);

        BlockPos absDrillerPos = helper.absolutePos(drillerPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absDrillerPos, Direction.NORTH);
        helper.assertTrue(miEnergy != null, "Expected Well Driller to expose MI EnergyApi.SIDED");
        long receivedEu = miEnergy.receive(1_024L, false);
        helper.assertTrue(
                receivedEu == WellDrillerBlockEntity.MAX_ENERGY_RECEIVE_EU,
                "Expected driller EU insert capped to " + WellDrillerBlockEntity.MAX_ENERGY_RECEIVE_EU + ", got " + receivedEu
        );

        WellDrillerBlockEntity driller = helper.getBlockEntity(drillerPos);
        ServerPlayer player = new ServerPlayer(
                helper.getLevel().getServer(),
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "well-driller-test"),
                ClientInformation.createDefault()
        );
        player.setPos(absDrillerPos.getX() + 0.5, absDrillerPos.getY(), absDrillerPos.getZ() + 0.5);

        WellDrillerMenu menu = (WellDrillerMenu) driller.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu != null && menu.stillValid(player), "Expected valid WellDrillerMenu");
        player.containerMenu = menu;

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE
        );
        try {
            driller.writeMenuData(buf);
            WellDrillerMenu clientMenu = ModMenus.WELL_DRILLER.get().create(1, player.getInventory(), buf);
            helper.assertTrue(
                    clientMenu.getEuStored() == receivedEu
                            && clientMenu.getMaxEuStored() == WellDrillerBlockEntity.ENERGY_CAPACITY_EU
                            && clientMenu.getSpeedPercent() == 100
                            && clientMenu.getDrillDepth() == 0,
                    "Expected initial extra-data sync on WellDrillerMenu"
            );
        } finally {
            buf.release();
        }

        helper.assertTrue(
                UpdateMachineConfigPayload.applySettings(player, new UpdateMachineConfigPayload(absDrillerPos, 1000, -1)),
                "Expected payload handler to update Well Driller speed"
        );
        helper.assertTrue(menu.getSpeedPercent() == 1000 && menu.getEffectiveTicks() == 2,
                "Expected 1000% speed (2t/block) on WellDrillerMenu");

        helper.onEachTick(() -> miEnergy.receive(WellDrillerBlockEntity.MAX_ENERGY_RECEIVE_EU, false));
        helper.succeedWhen(() -> {
            helper.assertTrue(driller.isFinished(), "Expected Well Driller to finish when hitting bedrock");
            helper.assertTrue(driller.getCurrentPipeDepth() == 3,
                    "Expected 3 drill pipes down to bedrock, got " + driller.getCurrentPipeDepth());
            helper.assertTrue(helper.getBlockState(bedrockPos).is(Blocks.BEDROCK), "Expected bedrock untouched");
            helper.assertTrue(
                    helper.getBlockState(sideStoneA).is(Blocks.STONE) && helper.getBlockState(sideStoneB).is(Blocks.STONE),
                    "Expected Well Driller to only dig straight down beneath itself"
            );

            ChestBlockEntity chest = helper.getBlockEntity(chestPos);
            helper.assertTrue(containsItem(chest, Items.COBBLESTONE), "Expected cobblestone in adjacent chest");
            helper.assertTrue(containsItem(chest, Items.RAW_IRON), "Expected raw iron in adjacent chest");

            helper.setBlock(drillerPos, Blocks.AIR);
            helper.assertTrue(
                    helper.getBlockState(stonePos).isAir()
                            && helper.getBlockState(orePos).isAir()
                            && helper.getBlockState(new BlockPos(2, 2, 2)).isAir(),
                    "Expected breaking Well Driller to remove its drill pipes cleanly"
            );
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 240)
    public static void tunnelBorerBuildsCollarMinesHorizontalTunnelAndOutputsToChest(GameTestHelper helper) {
        BlockPos borerPos = new BlockPos(6, 2, 1);
        BlockPos chestPos = new BlockPos(6, 2, 0);
        BlockPos collarOrePos = new BlockPos(6, 6, 3);
        BlockPos tunnelStonePos = new BlockPos(8, 2, 6);
        BlockPos bedrockObstaclePos = new BlockPos(6, 2, 7);
        BlockPos stoneBehindBedrockPos = new BlockPos(6, 2, 8);
        BlockPos outsideStonePos = new BlockPos(3, 2, 6);

        helper.setBlock(borerPos, ModBlocks.TUNNEL_BORER.get().defaultBlockState().setValue(TunnelBorerBlock.FACING, Direction.NORTH));
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(collarOrePos, Blocks.IRON_ORE);
        helper.setBlock(tunnelStonePos, Blocks.STONE);
        helper.setBlock(bedrockObstaclePos, Blocks.BEDROCK);
        helper.setBlock(stoneBehindBedrockPos, Blocks.STONE);
        helper.setBlock(outsideStonePos, Blocks.STONE);

        BlockPos absBorerPos = helper.absolutePos(borerPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absBorerPos, Direction.EAST);
        helper.assertTrue(miEnergy != null, "Expected Tunnel Borer to expose MI EnergyApi.SIDED");
        long receivedEu = miEnergy.receive(4_096L, false);
        helper.assertTrue(
                receivedEu == TunnelBorerBlockEntity.MAX_ENERGY_RECEIVE_EU,
                "Expected Tunnel Borer EU insert capped to " + TunnelBorerBlockEntity.MAX_ENERGY_RECEIVE_EU
        );

        TunnelBorerBlockEntity borer = helper.getBlockEntity(borerPos);
        ServerPlayer player = new ServerPlayer(
                helper.getLevel().getServer(),
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "tunnel-borer-test"),
                ClientInformation.createDefault()
        );
        player.setPos(absBorerPos.getX() + 0.5, absBorerPos.getY(), absBorerPos.getZ() + 0.5);

        TunnelBorerMenu menu = (TunnelBorerMenu) borer.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu != null && menu.stillValid(player), "Expected valid TunnelBorerMenu");
        player.containerMenu = menu;

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(
                Unpooled.buffer(), helper.getLevel().registryAccess(), ConnectionType.NEOFORGE
        );
        try {
            borer.writeMenuData(buf);
            TunnelBorerMenu clientMenu = ModMenus.TUNNEL_BORER.get().create(1, player.getInventory(), buf);
            helper.assertTrue(
                    clientMenu.getEuStored() == receivedEu
                            && clientMenu.getMaxEuStored() == TunnelBorerBlockEntity.ENERGY_CAPACITY_EU
                            && clientMenu.getDiameter() == 5
                            && clientMenu.getSpeedPercent() == 100,
                    "Expected initial extra-data sync on TunnelBorerMenu"
            );
        } finally {
            buf.release();
        }

        helper.assertTrue(
                UpdateMachineConfigPayload.applySettings(player, new UpdateMachineConfigPayload(absBorerPos, 1000, 5)),
                "Expected payload handler to update Tunnel Borer speed"
        );

        helper.onEachTick(() -> miEnergy.receive(TunnelBorerBlockEntity.MAX_ENERGY_RECEIVE_EU, false));
        helper.succeedWhen(() -> {
            helper.assertTrue(borer.isFrameComplete(), "Expected Tunnel Borer to build horizontal collar frame");
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(3, 7, 1)).is(ModBlocks.QUARRY_FRAME.get())
                            && helper.getBlockState(new BlockPos(9, 7, 5)).is(ModBlocks.QUARRY_FRAME.get()),
                    "Expected top corner tunnel collar frame blocks at (3,7,1) and (9,7,5)"
            );
            helper.assertTrue(
                    helper.getBlockState(collarOrePos).isAir()
                            && helper.getBlockState(tunnelStonePos).isAir()
                            && helper.getBlockState(stoneBehindBedrockPos).isAir(),
                    "Expected Tunnel Borer to mine tunnel blocks horizontally forward"
            );
            helper.assertTrue(helper.getBlockState(bedrockObstaclePos).is(Blocks.BEDROCK), "Expected bedrock untouched");
            helper.assertTrue(helper.getBlockState(outsideStonePos).is(Blocks.STONE),
                    "Expected stone outside 5x5 tunnel width untouched");

            ChestBlockEntity chest = helper.getBlockEntity(chestPos);
            helper.assertTrue(containsItem(chest, Items.RAW_IRON), "Expected raw iron in chest");
            helper.assertTrue(containsItem(chest, Items.COBBLESTONE), "Expected cobblestone in chest");

            helper.setBlock(borerPos, Blocks.AIR);
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(3, 7, 1)).isAir()
                            && helper.getBlockState(new BlockPos(9, 7, 5)).isAir(),
                    "Expected breaking Tunnel Borer to remove its frame blocks"
            );
        });
    }

    @GameTest(template = "empty_13x8x13", timeoutTicks = 160)
    public static void tunnelBorerAdjustsDiameterAndClamps(GameTestHelper helper) {
        BlockPos borerPos = new BlockPos(6, 2, 1);
        BlockPos innerStonePos = new BlockPos(5, 4, 6);
        BlockPos outerStonePos = new BlockPos(4, 2, 6);

        helper.setBlock(borerPos, ModBlocks.TUNNEL_BORER.get().defaultBlockState().setValue(TunnelBorerBlock.FACING, Direction.NORTH));
        helper.setBlock(innerStonePos, Blocks.STONE);
        helper.setBlock(outerStonePos, Blocks.STONE);

        BlockPos absBorerPos = helper.absolutePos(borerPos);
        MIEnergyStorage miEnergy = helper.getLevel().getCapability(EnergyApi.SIDED, absBorerPos, Direction.EAST);
        helper.assertTrue(miEnergy != null, "Expected Tunnel Borer to expose MI EnergyApi.SIDED");

        TunnelBorerBlockEntity borer = helper.getBlockEntity(borerPos);
        ServerPlayer player = new ServerPlayer(
                helper.getLevel().getServer(),
                helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "tunnel-borer-diameter-test"),
                ClientInformation.createDefault()
        );
        player.setPos(absBorerPos.getX() + 0.5, absBorerPos.getY(), absBorerPos.getZ() + 0.5);
        player.containerMenu = borer.createMenu(1, player.getInventory(), player);

        helper.assertTrue(
                UpdateMachineConfigPayload.applySettings(player, new UpdateMachineConfigPayload(absBorerPos, 1000, 3)),
                "Expected payload handler to resize Tunnel Borer to 3x3"
        );
        helper.assertTrue(borer.getDiameter() == 3, "Expected resized diameter 3");

        helper.onEachTick(() -> miEnergy.receive(TunnelBorerBlockEntity.MAX_ENERGY_RECEIVE_EU, false));
        helper.runAfterDelay(110, () -> {
            helper.assertTrue(borer.isFrameComplete(), "Expected resized 3x3 Tunnel Borer to complete collar frame");
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(4, 5, 1)).is(ModBlocks.QUARRY_FRAME.get())
                            && helper.getBlockState(new BlockPos(8, 5, 5)).is(ModBlocks.QUARRY_FRAME.get()),
                    "Expected 3x3 collar corners at (4,5,1) and (8,5,5)"
            );
            helper.assertTrue(
                    helper.getBlockState(new BlockPos(3, 7, 1)).isAir(),
                    "Expected default 5x5 frame position (3,7,1) to remain air"
            );
            helper.assertTrue(helper.getBlockState(innerStonePos).isAir(), "Expected 3x3 tunnel stone to be mined");
            helper.assertTrue(helper.getBlockState(outerStonePos).is(Blocks.STONE), "Expected stone outside 3x3 intact");

            borer.setDiameter(1);
            helper.assertTrue(borer.getDiameter() == TunnelBorerBlockEntity.MIN_DIAMETER, "Expected min diameter clamp");
            borer.setDiameter(99);
            helper.assertTrue(borer.getDiameter() == TunnelBorerBlockEntity.MAX_DIAMETER, "Expected max diameter clamp");
            helper.setBlock(borerPos, Blocks.AIR);
            helper.succeed();
        });
    }

    private static boolean containsItem(ChestBlockEntity chest, Item target) {
        for (int i = 0; i < chest.getContainerSize(); i++) {
            ItemStack stack = chest.getItem(i);
            if (!stack.isEmpty() && stack.is(target)) {
                return true;
            }
        }
        return false;
    }
}
