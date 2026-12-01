package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModItemTagsProvider extends ItemTagsProvider {
    private static TagKey<Item> commonBucketTag(String fluidName) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "buckets/" + fluidName));
    }

    public ModItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags,
            @Nullable ExistingFileHelper existingFileHelper
    ) {
        super(output, lookupProvider, blockTags, ExtractiveIndustries.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ModFluids.FluidEntry entry : ModFluids.entries()) {
            Item bucket = entry.bucket().get();
            tag(Tags.Items.BUCKETS).add(bucket);
            tag(commonBucketTag(entry.name())).add(bucket);
            tag(entry.gas() ? ModTags.Items.GAS : ModTags.Items.LIQUID).add(bucket);
        }

        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Item item = ModItems.mineralItem(def).get();
            if (def.blockTags().contains(ModTags.Blocks.ORES)) {
                tag(ModTags.Items.ORES).add(item);
            }
            if (def.blockTags().contains(ModTags.Blocks.CHEMICAL)) {
                tag(ModTags.Items.CHEMICAL).add(item);
            }
            if (def.blockTags().contains(ModTags.Blocks.BUILDING)) {
                tag(ModTags.Items.BUILDING).add(item);
            }
        }

        ModItems.RAW_MATERIALS.forEach(item -> tag(ModTags.Items.RAW_MATERIALS).add(item.get()));
        ModItems.GEMSTONES.forEach(item -> {
            tag(ModTags.Items.GEMS).add(item.get());
            tag(ModTags.Items.GEMSTONES).add(item.get());
        });
        ModItems.DUSTS.forEach(item -> tag(ModTags.Items.DUSTS).add(item.get()));

        tag(ModTags.Items.MACHINE)
                .add(
                        ModItems.FLUID_PUMP.get(),
                        ModItems.WELL_DRILLER.get(),
                        ModItems.QUARRY.get(),
                        ModItems.TUNNEL_BORER.get()
                );

        tag(ModTags.Items.PLANT)
                .add(
                        ModItems.RUBBER_LOG.get(),
                        ModItems.RUBBER_LEAVES.get(),
                        ModItems.RUBBER_SAPLING.get()
                );

        tag(ItemTags.LOGS).add(ModItems.RUBBER_LOG.get());
        tag(ItemTags.LOGS_THAT_BURN).add(ModItems.RUBBER_LOG.get());
        tag(ItemTags.LEAVES).add(ModItems.RUBBER_LEAVES.get());
        tag(ItemTags.SAPLINGS).add(ModItems.RUBBER_SAPLING.get());
    }
}
