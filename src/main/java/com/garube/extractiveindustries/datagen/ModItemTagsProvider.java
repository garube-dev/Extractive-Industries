package com.garube.extractiveindustries.datagen;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.registry.ModChemicalCompounds;
import com.garube.extractiveindustries.registry.ModFluids;
import com.garube.extractiveindustries.registry.ModItems;
import com.garube.extractiveindustries.registry.ModMetals;
import com.garube.extractiveindustries.registry.ModMineralBlocks;
import com.garube.extractiveindustries.registry.ModMineralOres;
import com.garube.extractiveindustries.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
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
        Item solutionBucket = ModItems.SOLUTION_BUCKET.get();
        tag(Tags.Items.BUCKETS).add(solutionBucket);
        tag(commonBucketTag("solution")).add(solutionBucket);
        tag(ModTags.Items.LIQUID).add(solutionBucket);

        for (ModMineralBlocks def : ModMineralBlocks.values()) {
            Item item = ModItems.mineralItem(def).get();
            if (def.blockTags().contains(ModTags.Blocks.ORES)) {
                tag(ModTags.Items.ORES).add(item);
                if (def.id().startsWith("deepslate_")) {
                    tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores_in_ground/deepslate"))).add(item);
                }
            }
            if (def.blockTags().contains(ModTags.Blocks.CHEMICAL)) {
                tag(ModTags.Items.CHEMICAL).add(item);
            }
            if (def.blockTags().contains(ModTags.Blocks.BUILDING)) {
                tag(ModTags.Items.BUILDING).add(item);
            }
            if (def.blockTags().contains(ModTags.Blocks.STORAGE_BLOCKS)) {
                tag(ModTags.Items.STORAGE_BLOCKS).add(item);
            }
            if (def.blockTags().contains(ModTags.Blocks.NATURAL_BLOCKS)) {
                tag(ModTags.Items.NATURAL_BLOCKS).add(item);
            }
            if (def.blockTags().contains(BlockTags.SAND)) {
                tag(ItemTags.SAND).add(item);
            }
        }

        ModItems.RAW_MATERIALS.forEach(item -> tag(ModTags.Items.RAW_MATERIALS).add(item.get()));
        ModItems.GEMSTONES.forEach(item -> {
            tag(ModTags.Items.GEMS).add(item.get());
            tag(ModTags.Items.GEMSTONES).add(item.get());
        });
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "gems/sapphire"))).add(ModItems.SAPPHIRE.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "gems/ruby"))).add(ModItems.RUBY.get());
        ModItems.INGOTS.forEach(item -> tag(ModTags.Items.INGOTS).add(item.get()));
        ModItems.NUGGETS.forEach(item -> tag(ModTags.Items.NUGGETS).add(item.get()));
        ModItems.DUSTS.forEach(item -> tag(ModTags.Items.DUSTS).add(item.get()));
        ModItems.TINY_DUSTS.forEach(item -> tag(ModTags.Items.TINY_DUSTS).add(item.get()));

        for (ModMineralOres ore : ModMineralOres.values()) {
            Item oreItem = ModItems.mineralItem(ore.oreBlock()).get();
            Item deepslateOreItem = ModItems.mineralItem(ore.deepslateOreBlock()).get();
            for (String metal : ore.metalTags()) {
                TagKey<Item> metalOreTag = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores/" + metal));
                tag(metalOreTag).add(oreItem);
                tag(metalOreTag).add(deepslateOreItem);
                if (ore.rawItem() != null) {
                    tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "raw_materials/" + metal))).add(ore.rawItem());
                }
                if (ore.gemItem() != null) {
                    tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "gems/" + metal))).add(ore.gemItem());
                }
                if (ore.pulverizedItem() != null) {
                    tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/" + metal))).add(ore.pulverizedItem());
                }
            }
        }
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/copper"))).add(ModItems.PULVERIZED_CHALCOCITE.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/iron"))).add(ModItems.PULVERIZED_HEMATITE.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/gold"))).add(ModItems.PULVERIZED_GOLD.get());
        addDustElementTags(ModItems.SALT_DUST.get(), "sodium", "chloride");
        addDustElementTags(ModItems.POTASSIUM_SALT_DUST.get(), "potassium", "chloride");
        tag(ModTags.Items.CHEMICAL).add(ModItems.CHEMICAL_SALT.get(), ModItems.TINY_CHEMICAL_SALT.get());
        tag(ModTags.Items.SALT_ONLY).add(ModItems.CHEMICAL_SALT.get(), ModItems.TINY_CHEMICAL_SALT.get());

        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            if (compound.isChemical()) {
                tag(ModTags.Items.CHEMICAL).add(compound.dust(), compound.tinyDust());
            }
            for (String resource : compound.resourceTags()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/" + resource))).add(compound.dust());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tiny_dusts/" + resource))).add(compound.tinyDust());
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + resource)))
                        .add(compound.storageBlock().asItem());
            }
        }

        for (ModMetals metal : ModMetals.values()) {
            String name = metal.id();
            if (!metal.isVanillaBlock()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + name)))
                        .add(metal.block().asItem());
            }
            if (!metal.isVanillaIngot()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/" + name)))
                        .add(metal.ingot());
            }
            if (!metal.isVanillaNugget()) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "nuggets/" + name)))
                        .add(metal.nugget());
            }
            tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "dusts/" + name)))
                    .add(metal.dust());
            if (metal.tinyDust() != null) {
                tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tiny_dusts/" + name)))
                        .add(metal.tinyDust());
            }
        }

        var machineItemTag = tag(ModTags.Items.MACHINE)
                .add(
                        ModItems.FLUID_PUMP.get(),
                        ModItems.WELL_DRILLER.get(),
                        ModItems.QUARRY.get(),
                        ModItems.TUNNEL_BORER.get(),
                        ModItems.COKE_OVEN.get(),
                        ModItems.ALLOY_FOUNDRY.get(),
                        ModItems.BLAST_FURNACE.get(),
                        ModItems.KILN.get(),
                        ModItems.CHARCOAL_FURNACE.get(),
                        ModItems.BOROSILICATE_TANK.get()
                );
        for (var valve : ModItems.VALVES) {
            machineItemTag.add(valve.get());
        }

        tag(ModTags.Items.BUILDING).add(ModItems.BOROSILICATE_GLASS.get());
        tag(Tags.Items.GLASS_BLOCKS).add(ModItems.BOROSILICATE_GLASS.get());

        var hammerTag = tag(ModTags.Items.HAMMERS);
        var toolTag = tag(Tags.Items.TOOLS);
        for (var hammer : ModItems.HAMMERS) {
            hammerTag.add(hammer.get());
            toolTag.add(hammer.get());
        }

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

        // BLOCKS.csv sand blocks and mineral block element storage tags.
        tag(Tags.Items.SANDS).add(
                ModItems.SALT_SAND.get(),
                ModItems.ALKALI_SALT_SAND.get(),
                ModItems.LITHIUM_SALT_SAND.get()
        );
        tag(Tags.Items.SANDS_COLORLESS).add(
                ModItems.SALT_SAND.get(),
                ModItems.ALKALI_SALT_SAND.get(),
                ModItems.LITHIUM_SALT_SAND.get()
        );
        addStorageElementItemTags(ModItems.SALT_SAND.get(), "sodium", "chloride");
        addStorageElementItemTags(ModItems.LITHIUM_SALT_SAND.get(), "lithium", "chloride");
        addStorageElementItemTags(ModItems.LIMESTONE.get(), "calcium", "carbonate");
        addStorageElementItemTags(ModItems.GYPSUM.get(), "calcium", "sulfate", "sulfur");
        addStorageElementItemTags(ModItems.HALITE.get(), "sodium", "chloride", "chlorine", "bromine");

        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredItems()) {
            Item item = entry.item().get();
            for (TagKey<Item> itemTag : entry.itemTags()) {
                tag(itemTag).add(item);
            }
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredBlocks()) {
            Item item = entry.blockItem().get();
            for (TagKey<Item> itemTag : entry.itemTags()) {
                tag(itemTag).add(item);
            }
        }
        for (var entry : com.garube.extractiveindustries.materials.MaterialRegistry.getRegisteredEquipmentItems()) {
            Item item = entry.item().get();
            for (TagKey<Item> itemTag : entry.itemTags()) {
                tag(itemTag).add(item);
            }
        }
    }

    private void addDustElementTags(Item item, String... resources) {
        addElementItemTags("dusts/", item, resources);
    }

    private void addStorageElementItemTags(Item item, String... resources) {
        addElementItemTags("storage_blocks/", item, resources);
    }

    private void addElementItemTags(String prefix, Item item, String... resources) {
        for (String resource : resources) {
            tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", prefix + resource))).add(item);
        }
    }
}
