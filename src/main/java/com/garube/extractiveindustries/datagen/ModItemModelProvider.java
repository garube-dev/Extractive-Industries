package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    private static final ModelFile BUCKET_PARENT = new ModelFile.UncheckedModelFile("neoforge:item/bucket_drip");

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            withExistingParent(entry.name() + "_bucket", BUCKET_PARENT.getLocation())
                    .customLoader(DynamicFluidContainerModelBuilder::begin)
                    .fluid(entry.source().get())
                    .coverIsMask(true)
                    .flipGas(entry.gas())
                    .applyTint(true);
        }
        withExistingParent("solution_bucket", BUCKET_PARENT.getLocation())
                .customLoader(DynamicFluidContainerModelBuilder::begin)
                .fluid(ModFluids.SOLUTION.get())
                .coverIsMask(true)
                .flipGas(false)
                .applyTint(true);

        ModItems.RAW_MATERIALS.forEach(item -> basicItem(item.get()));
        ModItems.GEMSTONES.forEach(item -> basicItem(item.get()));
        ModItems.INGOTS.forEach(item -> basicItem(item.get()));
        ModItems.NUGGETS.forEach(item -> basicItem(item.get()));
        ModItems.DUSTS.forEach(item -> basicItem(item.get()));
        ModItems.TINY_DUSTS.forEach(item -> basicItem(item.get()));
        ModItems.EXPLOSIVE_MINECARTS.forEach(item -> basicItem(item.get()));
        basicItem(ModItems.GUIDEBOOK.get());
        ModItems.HAMMERS.forEach(item -> handheldItem(item.get()));

        withExistingParent("rubber_sapling", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/rubber_sapling"));

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredItems()) {
            if (!entry.isBlockItem()) {
                basicItem(entry.item().get());
            }
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredEquipmentItems()) {
            if (entry.piece().isTool()) {
                handheldItem(entry.item().get());
            } else {
                basicItem(entry.item().get());
            }
        }
    }
}
