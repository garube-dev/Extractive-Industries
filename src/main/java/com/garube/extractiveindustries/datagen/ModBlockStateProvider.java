package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.BorosilicateTankCtm;
import com.garube.extractiveindustries.block.QuarryFrameBlock;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFluidTypes;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            simpleBlock(
                    entry.block().get(),
                    models().getBuilder(entry.name())
                            .texture("particle", entry.fluidType().get().getStillTexture())
            );
        }
        simpleBlock(
                ModBlocks.CAUSTIC_BRINE_BLOCK.get(),
                models().getBuilder("caustic_brine")
                        .texture("particle", ModFluidTypes.CAUSTIC_BRINE.get().getStillTexture())
        );
        simpleBlock(
                ModBlocks.SOLUTION_BLOCK.get(),
                models().getBuilder("solution")
                        .texture("particle", ModFluidTypes.SOLUTION.get().getStillTexture())
        );

        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Block block = ModBlocks.mineralBlock(def).get();
            simpleBlockWithItem(block, cubeAll(block));
        }

        logBlock(ModBlocks.RUBBER_LOG.get());
        simpleBlockItem(
                ModBlocks.RUBBER_LOG.get(),
                models().cubeColumn("rubber_log", modLoc("block/rubber_log"), modLoc("block/rubber_log_top"))
        );
        ModelFile rubberLeavesModel = models()
                .cubeAll("rubber_leaves", modLoc("block/rubber_leaves"))
                .renderType("cutout_mipped");
        simpleBlockWithItem(ModBlocks.RUBBER_LEAVES.get(), rubberLeavesModel);
        simpleBlock(
                ModBlocks.RUBBER_SAPLING.get(),
                models().cross("rubber_sapling", modLoc("block/rubber_sapling")).renderType("cutout")
        );

        ModelFile pumpModel = models().cubeBottomTop(
                "fluid_pump",
                modLoc("block/fluid_pump_side"),
                modLoc("block/fluid_pump_bottom"),
                modLoc("block/fluid_pump_top")
        );
        simpleBlockWithItem(ModBlocks.FLUID_PUMP.get(), pumpModel);

        ModelFile wellDrillerModel = models().cubeBottomTop(
                "well_driller",
                modLoc("block/well_driller_side"),
                modLoc("block/well_driller_bottom"),
                modLoc("block/well_driller_top")
        );
        simpleBlockWithItem(ModBlocks.WELL_DRILLER.get(), wellDrillerModel);

        ModelFile pipeModel = models().getBuilder("pump_pipe")
                .texture("pipe", modLoc("block/pump_pipe"))
                .texture("particle", modLoc("block/pump_pipe"))
                .element()
                .from(5.0F, 0.0F, 5.0F)
                .to(11.0F, 16.0F, 11.0F)
                .allFaces((dir, builder) -> builder.texture("#pipe"))
                .end();
        simpleBlock(ModBlocks.PUMP_PIPE.get(), pipeModel);

        ModelFile quarryModel = models().orientableWithBottom(
                "quarry",
                modLoc("block/quarry_side"),
                modLoc("block/quarry_front"),
                modLoc("block/quarry_bottom"),
                modLoc("block/quarry_top")
        );
        horizontalBlock(ModBlocks.QUARRY.get(), quarryModel);
        simpleBlockItem(ModBlocks.QUARRY.get(), quarryModel);

        ModelFile tunnelBorerModel = models().orientableWithBottom(
                "tunnel_borer",
                modLoc("block/tunnel_borer_side"),
                modLoc("block/tunnel_borer_front"),
                modLoc("block/tunnel_borer_bottom"),
                modLoc("block/tunnel_borer_top")
        );
        horizontalBlock(ModBlocks.TUNNEL_BORER.get(), tunnelBorerModel);
        simpleBlockItem(ModBlocks.TUNNEL_BORER.get(), tunnelBorerModel);

        registerMultiblockController(ModBlocks.COKE_OVEN.get(), "coke_oven");
        registerMultiblockController(ModBlocks.ALLOY_FOUNDRY.get(), "alloy_foundry");
        registerMultiblockController(ModBlocks.BLAST_FURNACE.get(), "blast_furnace");
        registerMultiblockController(ModBlocks.KILN.get(), "kiln");
        registerMultiblockController(ModBlocks.CHARCOAL_FURNACE.get(), "charcoal_furnace");

        simpleBlockWithItem(
                ModBlocks.BOROSILICATE_GLASS.get(),
                models().cubeAll("borosilicate_glass", modLoc("block/borosilicate_glass")).renderType("cutout")
        );
        simpleBlockWithItem(
                ModBlocks.BOROSILICATE_TANK.get(),
                models()
                        .withExistingParent("borosilicate_tank", mcLoc("block/block"))
                        .texture("particle", modLoc("block/borosilicate_tank"))
                        .renderType("cutout")
                        .customLoader((parent, efh) -> new CustomLoaderBuilder<BlockModelBuilder>(
                                modLoc(BorosilicateTankCtm.LOADER_NAME), parent, efh, false
                        ) {})
                        .end()
        );

        for (var valveHolder : ModBlocks.VALVES) {
            var valve = valveHolder.get();
            String id = valve.getValveKind().id();
            ModelFile valveModel = models().orientable(
                    id,
                    modLoc("block/valve_side"),
                    modLoc("block/" + id + "_front"),
                    modLoc("block/valve_side")
            );
            directionalBlock(valve, valveModel);
            simpleBlockItem(valve, valveModel);
        }

        for (var explosiveHolder : ModBlocks.EXPLOSIVES) {
            var explosive = explosiveHolder.get();
            String id = explosive.getExplosiveType().id();
            ModelFile explosiveModel = models().cubeBottomTop(
                    id,
                    modLoc("block/" + id + "_side"),
                    modLoc("block/" + id + "_bottom"),
                    modLoc("block/" + id + "_top")
            );
            simpleBlockWithItem(explosive, explosiveModel);
        }

        registerQuarryFrameMultipart();

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            Block block = entry.block().get();
            if (entry.isColumnBlock()) {
                ModelFile model = models().cubeColumn(
                        entry.path(),
                        modLoc("block/" + entry.path() + "_side"),
                        modLoc("block/" + entry.path() + "_top")
                );
                simpleBlockWithItem(block, model);
            } else {
                simpleBlockWithItem(block, cubeAll(block));
            }
        }
    }

    private void registerMultiblockController(Block block, String name) {
        ModelFile model = models().orientableWithBottom(
                name,
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_front"),
                modLoc("block/" + name + "_top"),
                modLoc("block/" + name + "_top")
        );
        horizontalBlock(block, model);
        simpleBlockItem(block, model);
    }

    private void registerQuarryFrameMultipart() {
        ModelFile core = framePart("quarry_frame_core", 5.0F, 5.0F, 5.0F, 11.0F, 11.0F, 11.0F);
        ModelFile north = framePart("quarry_frame_north", 5.0F, 5.0F, 0.0F, 11.0F, 11.0F, 5.0F);
        ModelFile south = framePart("quarry_frame_south", 5.0F, 5.0F, 11.0F, 11.0F, 11.0F, 16.0F);
        ModelFile west = framePart("quarry_frame_west", 0.0F, 5.0F, 5.0F, 5.0F, 11.0F, 11.0F);
        ModelFile east = framePart("quarry_frame_east", 11.0F, 5.0F, 5.0F, 16.0F, 11.0F, 11.0F);
        ModelFile down = framePart("quarry_frame_down", 5.0F, 0.0F, 5.0F, 11.0F, 5.0F, 11.0F);
        ModelFile up = framePart("quarry_frame_up", 5.0F, 11.0F, 5.0F, 11.0F, 16.0F, 11.0F);

        MultiPartBlockStateBuilder builder = getMultipartBuilder(ModBlocks.QUARRY_FRAME.get());
        builder.part().modelFile(core).addModel().end();
        builder.part().modelFile(north).addModel().condition(QuarryFrameBlock.NORTH, true).end();
        builder.part().modelFile(south).addModel().condition(QuarryFrameBlock.SOUTH, true).end();
        builder.part().modelFile(west).addModel().condition(QuarryFrameBlock.WEST, true).end();
        builder.part().modelFile(east).addModel().condition(QuarryFrameBlock.EAST, true).end();
        builder.part().modelFile(down).addModel().condition(QuarryFrameBlock.DOWN, true).end();
        builder.part().modelFile(up).addModel().condition(QuarryFrameBlock.UP, true).end();
    }

    private ModelFile framePart(String name, float x0, float y0, float z0, float x1, float y1, float z1) {
        return models().getBuilder(name)
                .texture("frame", modLoc("block/quarry_frame"))
                .texture("particle", modLoc("block/quarry_frame"))
                .element()
                .from(x0, y0, z0)
                .to(x1, y1, z1)
                .allFaces((dir, builder) -> builder.texture("#frame"))
                .end();
    }
}
