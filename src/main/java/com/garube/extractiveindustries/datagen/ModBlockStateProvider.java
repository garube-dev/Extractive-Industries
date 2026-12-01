package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.block.QuarryFrameBlock;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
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

        simpleBlockWithItem(ModBlocks.TAR_SAND.get(), cubeAll(ModBlocks.TAR_SAND.get()));
        simpleBlockWithItem(ModBlocks.SPODUMENE.get(), cubeAll(ModBlocks.SPODUMENE.get()));
        simpleBlockWithItem(ModBlocks.PHOSPHORATE.get(), cubeAll(ModBlocks.PHOSPHORATE.get()));
        simpleBlockWithItem(ModBlocks.GYPSUM.get(), cubeAll(ModBlocks.GYPSUM.get()));
        simpleBlockWithItem(ModBlocks.SALT.get(), cubeAll(ModBlocks.SALT.get()));
        simpleBlockWithItem(ModBlocks.ALKALI_SALT.get(), cubeAll(ModBlocks.ALKALI_SALT.get()));
        simpleBlockWithItem(ModBlocks.LIMESTONE.get(), cubeAll(ModBlocks.LIMESTONE.get()));
        simpleBlockWithItem(ModBlocks.QUICKLIME.get(), cubeAll(ModBlocks.QUICKLIME.get()));
        simpleBlockWithItem(ModBlocks.SLACKED_LIME.get(), cubeAll(ModBlocks.SLACKED_LIME.get()));
        simpleBlockWithItem(ModBlocks.POTASH.get(), cubeAll(ModBlocks.POTASH.get()));
        simpleBlockWithItem(ModBlocks.SODA_ASH.get(), cubeAll(ModBlocks.SODA_ASH.get()));
        simpleBlockWithItem(ModBlocks.FLUORITE.get(), cubeAll(ModBlocks.FLUORITE.get()));
        simpleBlockWithItem(ModBlocks.LITHIUM_CARBONATE.get(), cubeAll(ModBlocks.LITHIUM_CARBONATE.get()));
        simpleBlockWithItem(ModBlocks.POTASSIUM_HYDROXIDE.get(), cubeAll(ModBlocks.POTASSIUM_HYDROXIDE.get()));
        simpleBlockWithItem(ModBlocks.SODIUM_HYDROXIDE.get(), cubeAll(ModBlocks.SODIUM_HYDROXIDE.get()));
        simpleBlockWithItem(ModBlocks.LITHIUM_HYDROXIDE.get(), cubeAll(ModBlocks.LITHIUM_HYDROXIDE.get()));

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

        registerQuarryFrameMultipart();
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
