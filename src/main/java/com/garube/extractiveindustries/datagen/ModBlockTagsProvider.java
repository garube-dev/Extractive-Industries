package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModBlocks;
import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModMetals;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Block block = ModBlocks.mineralBlock(def).get();
            for (TagKey<Block> blockTag : def.blockTags()) {
                tag(blockTag).add(block);
            }
            if (def.blockTags().contains(ModTags.Blocks.ORES) && def.id().startsWith("deepslate_")) {
                tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/deepslate"))).add(block);
            }
        }

        for (ModMineralOres ore : ModMineralOres.values()) {
            Block oreBlock = ModBlocks.mineralBlock(ore.oreBlock()).get();
            Block deepslateOreBlock = ModBlocks.mineralBlock(ore.deepslateOreBlock()).get();
            for (String metal : ore.metalTags()) {
                TagKey<Block> metalOreTag = BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/" + metal));
                tag(metalOreTag).add(oreBlock);
                tag(metalOreTag).add(deepslateOreBlock);
            }
        }

        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            for (String resource : compound.resourceTags()) {
                tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)))
                        .add(compound.storageBlock());
            }
        }

        // BLOCKS.csv sand blocks and mineral block element storage tags.
        tag(Tags.Blocks.SANDS).add(
                ModBlocks.SALT_SAND.get(),
                ModBlocks.ALKALI_SALT_SAND.get(),
                ModBlocks.LITHIUM_SALT_SAND.get()
        );
        tag(Tags.Blocks.SANDS_COLORLESS).add(
                ModBlocks.SALT_SAND.get(),
                ModBlocks.ALKALI_SALT_SAND.get(),
                ModBlocks.LITHIUM_SALT_SAND.get()
        );
        addStorageElementBlockTags(ModBlocks.SALT_SAND.get(), "sodium", "chloride");
        addStorageElementBlockTags(ModBlocks.LITHIUM_SALT_SAND.get(), "lithium", "chloride");
        addStorageElementBlockTags(ModBlocks.LIMESTONE.get(), "calcium", "carbonate");
        addStorageElementBlockTags(ModBlocks.GYPSUM.get(), "calcium", "sulfate", "sulfur");
        addStorageElementBlockTags(ModBlocks.HALITE.get(), "sodium", "chloride", "chlorine", "bromine");

        for (ModMetals metal : ModMetals.values()) {
            if (!metal.isVanillaBlock()) {
                tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + metal.id())))
                        .add(metal.block());
            }
        }

        var pickaxeTag = tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(
                        ModBlocks.FLUID_PUMP.get(),
                        ModBlocks.WELL_DRILLER.get(),
                        ModBlocks.PUMP_PIPE.get(),
                        ModBlocks.QUARRY.get(),
                        ModBlocks.TUNNEL_BORER.get(),
                        ModBlocks.QUARRY_FRAME.get(),
                        ModBlocks.COKE_OVEN.get(),
                        ModBlocks.ALLOY_FOUNDRY.get(),
                        ModBlocks.BLAST_FURNACE.get(),
                        ModBlocks.KILN.get(),
                        ModBlocks.CHARCOAL_FURNACE.get(),
                        ModBlocks.BOROSILICATE_GLASS.get(),
                        ModBlocks.BOROSILICATE_TANK.get()
                );

        var machineBlockTag = tag(ModTags.Blocks.MACHINE)
                .add(
                        ModBlocks.FLUID_PUMP.get(),
                        ModBlocks.WELL_DRILLER.get(),
                        ModBlocks.QUARRY.get(),
                        ModBlocks.TUNNEL_BORER.get(),
                        ModBlocks.COKE_OVEN.get(),
                        ModBlocks.ALLOY_FOUNDRY.get(),
                        ModBlocks.BLAST_FURNACE.get(),
                        ModBlocks.KILN.get(),
                        ModBlocks.CHARCOAL_FURNACE.get(),
                        ModBlocks.BOROSILICATE_TANK.get()
                );
        for (var valve : ModBlocks.VALVES) {
            pickaxeTag.add(valve.get());
            machineBlockTag.add(valve.get());
        }

        tag(ModTags.Blocks.BUILDING).add(ModBlocks.BOROSILICATE_GLASS.get());
        tag(Tags.Blocks.GLASS_BLOCKS).add(ModBlocks.BOROSILICATE_GLASS.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.BOROSILICATE_GLASS.get(), ModBlocks.BOROSILICATE_TANK.get());

        tag(ModTags.Blocks.PLANT)
                .add(
                        ModBlocks.RUBBER_LOG.get(),
                        ModBlocks.RUBBER_LEAVES.get(),
                        ModBlocks.RUBBER_SAPLING.get()
                );

        tag(BlockTags.LOGS)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.RUBBER_LOG.get());
        tag(BlockTags.LEAVES)
                .add(ModBlocks.RUBBER_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.RUBBER_LEAVES.get());
        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.RUBBER_SAPLING.get());

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            Block block = entry.block().get();
            for (TagKey<Block> blockTag : entry.blockTags()) {
                tag(blockTag).add(block);
            }
        }
    }

    private void addStorageElementBlockTags(Block block, String... resources) {
        for (String resource : resources) {
            tag(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource))).add(block);
        }
    }
}
