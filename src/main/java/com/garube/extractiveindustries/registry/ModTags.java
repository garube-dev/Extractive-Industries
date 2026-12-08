package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;

/**
 * Shared block, fluid, and item tag keys used across datagen, world/machine logic, and creative tab sorting.
 */
public final class ModTags {
    private ModTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> ORES = Tags.Blocks.ORES;
        public static final TagKey<Block> MACHINE = BlockTags.create(ExtractiveIndustries.id("machine"));
        public static final TagKey<Block> CHEMICAL = BlockTags.create(ExtractiveIndustries.id("chemical"));
        public static final TagKey<Block> SALT_ONLY = BlockTags.create(ExtractiveIndustries.id("salt_only"));
        public static final TagKey<Block> PLANT = BlockTags.create(ExtractiveIndustries.id("plant"));
        public static final TagKey<Block> BUILDING = BlockTags.create(ExtractiveIndustries.id("building"));
        public static final TagKey<Block> NATURAL_BLOCKS = BlockTags.create(ExtractiveIndustries.id("natural_blocks"));
        public static final TagKey<Block> STORAGE_BLOCKS = Tags.Blocks.STORAGE_BLOCKS;

        private Blocks() {
        }
    }

    public static final class Fluids {
        public static final TagKey<Fluid> LIQUID = FluidTags.create(ExtractiveIndustries.id("liquid"));
        public static final TagKey<Fluid> GAS = FluidTags.create(ExtractiveIndustries.id("gas"));
        public static final TagKey<Fluid> COMMON_LIQUID = FluidTags.create(ResourceLocation.fromNamespaceAndPath("c", "liquid"));
        public static final TagKey<Fluid> COMMON_GASEOUS = Tags.Fluids.GASEOUS;

        private Fluids() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> ORES = Tags.Items.ORES;
        public static final TagKey<Item> RAW_MATERIALS = Tags.Items.RAW_MATERIALS;
        public static final TagKey<Item> GEMS = Tags.Items.GEMS;
        public static final TagKey<Item> GEMSTONES = ItemTags.create(ExtractiveIndustries.id("gemstones"));
        public static final TagKey<Item> INGOTS = Tags.Items.INGOTS;
        public static final TagKey<Item> NUGGETS = Tags.Items.NUGGETS;
        public static final TagKey<Item> DUSTS = Tags.Items.DUSTS;
        public static final TagKey<Item> TINY_DUSTS = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tiny_dusts"));
        public static final TagKey<Item> STORAGE_BLOCKS = Tags.Items.STORAGE_BLOCKS;
        public static final TagKey<Item> MACHINE = ItemTags.create(ExtractiveIndustries.id("machine"));
        public static final TagKey<Item> LIQUID = ItemTags.create(ExtractiveIndustries.id("liquid"));
        public static final TagKey<Item> GAS = ItemTags.create(ExtractiveIndustries.id("gas"));
        public static final TagKey<Item> CHEMICAL = ItemTags.create(ExtractiveIndustries.id("chemical"));
        public static final TagKey<Item> SALT_ONLY = ItemTags.create(ExtractiveIndustries.id("salt_only"));
        public static final TagKey<Item> PLANT = ItemTags.create(ExtractiveIndustries.id("plant"));
        public static final TagKey<Item> BUILDING = ItemTags.create(ExtractiveIndustries.id("building"));
        public static final TagKey<Item> NATURAL_BLOCKS = ItemTags.create(ExtractiveIndustries.id("natural_blocks"));
        public static final TagKey<Item> FLUIDS = ItemTags.create(ExtractiveIndustries.id("fluids"));
        public static final TagKey<Item> HAMMERS = ItemTags.create(ExtractiveIndustries.id("hammers"));

        private Items() {
        }
    }
}
