package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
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
        }

        tag(ItemTags.LOGS).add(ModItems.RUBBER_LOG.get());
        tag(ItemTags.LOGS_THAT_BURN).add(ModItems.RUBBER_LOG.get());
        tag(ItemTags.LEAVES).add(ModItems.RUBBER_LEAVES.get());
        tag(ItemTags.SAPLINGS).add(ModItems.RUBBER_SAPLING.get());
    }
}
