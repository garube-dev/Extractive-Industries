package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.chemistry.ChemicalSaltItem;
import com.garube.extractiveindustries.item.HammerItem;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the 5 category Creative Mode tabs for Extractive Industries, routing every mod item
 * dynamically and sorting each tab by item kind, then alphabetically.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtractiveIndustries.MODID);

    private static final TagKey<Item> COMMON_MACHINES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "machines"));

    public enum TabCategory {
        BUILDING_BLOCKS("building_blocks", () -> ModItems.GYPSUM.get().getDefaultInstance()),
        FLUIDS("fluids", () -> ModItems.BRINE_BUCKET.get().getDefaultInstance()),
        MACHINES("machines", () -> ModItems.BLAST_FURNACE.get().getDefaultInstance()),
        ORES("ores", () -> ModItems.CHALCOPYRITE_ORE.get().getDefaultInstance()),
        SALTS("salts", () -> com.garube.extractiveindustries.materials.MaterialRegistry.getMaterial("sodium_chloride").getPart(com.garube.extractiveindustries.materials.part.EiParts.DUST).asItem().getDefaultInstance());

        private final String id;
        private final Supplier<ItemStack> iconSupplier;

        TabCategory(String id, Supplier<ItemStack> iconSupplier) {
            this.id = id;
            this.iconSupplier = iconSupplier;
        }

        public String id() {
            return id;
        }

        public ItemStack createIcon() {
            return iconSupplier.get();
        }
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BUILDING_BLOCKS =
            registerTab(TabCategory.BUILDING_BLOCKS);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FLUIDS =
            registerTab(TabCategory.FLUIDS);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MACHINES =
            registerTab(TabCategory.MACHINES);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ORES =
            registerTab(TabCategory.ORES);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SALTS =
            registerTab(TabCategory.SALTS);

    private static DeferredHolder<CreativeModeTab, CreativeModeTab> registerTab(TabCategory category) {
        return CREATIVE_MODE_TABS.register(
                category.id(),
                () -> CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup." + ExtractiveIndustries.MODID + "." + category.id()))
                        .icon(category::createIcon)
                        .displayItems((parameters, output) ->
                                buildDisplayItemsFor(category).forEach(output::accept))
                        .build()
        );
    }

    /**
     * Dynamically scans {@link BuiltInRegistries#ITEM} for all items in the mod namespace,
     * routes each item to its {@link TabCategory}, and sorts by kind then alphabetically.
     */
    public static List<ItemStack> buildDisplayItemsFor(TabCategory category) {
        List<ItemStack> items = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!ExtractiveIndustries.MODID.equals(key.getNamespace())) {
                continue;
            }
            ItemStack stack = item.getDefaultInstance();
            if (classify(stack) == category) {
                items.add(stack);
            }
        }
        items.sort(Comparator
                .comparingInt(ModCreativeTabs::kindOrder)
                .thenComparing(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()));
        return items;
    }

    public static List<ItemStack> buildSortedDisplayItems() {
        List<ItemStack> all = new ArrayList<>();
        for (TabCategory category : TabCategory.values()) {
            all.addAll(buildDisplayItemsFor(category));
        }
        return all;
    }

    public static TabCategory classify(ItemStack stack) {
        if (isOreOrRawOrGem(stack) || isIngotOrNugget(stack) || isAtomicSymbolItem(stack)) {
            return TabCategory.ORES;
        }
        if (isFluidItem(stack)) {
            return TabCategory.FLUIDS;
        }
        if (isDustItem(stack)) {
            return isSaltCompoundItem(stack) ? TabCategory.SALTS : TabCategory.ORES;
        }
        if (isSaltCompoundItem(stack)) {
            return TabCategory.SALTS;
        }
        if (isMachineItem(stack)
                || stack.is(ModItems.GUIDEBOOK.get())
                || stack.getItem() instanceof HammerItem
                || stack.getItem() instanceof TieredItem
                || stack.getItem() instanceof ArmorItem
                || stack.is(Tags.Items.TOOLS)
                || stack.is(Tags.Items.ARMORS)) {
            return TabCategory.MACHINES;
        }
        return TabCategory.BUILDING_BLOCKS;
    }

    private static int kindOrder(ItemStack stack) {
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return switch (classify(stack)) {
            case ORES -> {
                if (stack.is(Tags.Items.ORES) || hasCommonTagPrefix(stack, "ores/")) {
                    yield 0;
                }
                if (stack.is(Tags.Items.RAW_MATERIALS) || hasCommonTagPrefix(stack, "raw_materials/")) {
                    yield 1;
                }
                if (stack.is(Tags.Items.GEMS)) {
                    yield 2;
                }
                if (stack.is(Tags.Items.INGOTS) || hasCommonTagPrefix(stack, "ingots/")) {
                    yield 3;
                }
                if (stack.is(Tags.Items.NUGGETS) || hasCommonTagPrefix(stack, "nuggets/")) {
                    yield 4;
                }
                if (stack.is(ModTags.Items.TINY_DUSTS) || hasCommonTagPrefix(stack, "tiny_dusts/")) {
                    yield 7;
                }
                if (isAtomicSymbolItem(stack)) {
                    yield 8;
                }
                yield path.startsWith("pulverized_") ? 6 : 5;
            }
            case FLUIDS -> {
                if (stack.is(ModTags.Items.LIQUID)) {
                    yield 0;
                }
                if (stack.is(ModTags.Items.GAS)) {
                    if (stack.getItem() instanceof BucketItem bucket
                            && bucket.content.getFluidType().isLighterThanAir()) {
                        yield 2;
                    }
                    yield 1;
                }
                yield 3;
            }
            case SALTS -> {
                if (stack.is(Tags.Items.STORAGE_BLOCKS) || hasCommonTagPrefix(stack, "storage_blocks/")) {
                    yield 0;
                }
                if (stack.is(ModTags.Items.TINY_DUSTS) || hasCommonTagPrefix(stack, "tiny_dusts/")) {
                    yield 2;
                }
                yield 1;
            }
            case MACHINES -> {
                if (stack.getItem() instanceof HammerItem) {
                    yield 2;
                }
                if (stack.getItem() instanceof TieredItem || stack.is(Tags.Items.TOOLS)) {
                    yield 3;
                }
                if (stack.getItem() instanceof ArmorItem || stack.is(Tags.Items.ARMORS)) {
                    yield 4;
                }
                yield stack.is(ModItems.GUIDEBOOK.get()) ? 1 : 0;
            }
            case BUILDING_BLOCKS -> {
                if (stack.is(ModTags.Items.NATURAL_BLOCKS)) {
                    yield 0;
                }
                if (stack.is(Tags.Items.STORAGE_BLOCKS) || hasCommonTagPrefix(stack, "storage_blocks/")) {
                    yield 1;
                }
                if (stack.is(ModTags.Items.BUILDING)) {
                    yield 2;
                }
                if (stack.is(ModTags.Items.PLANT)) {
                    yield 3;
                }
                yield 4;
            }
        };
    }

    private static boolean isOreOrRawOrGem(ItemStack stack) {
        return stack.is(Tags.Items.ORES)
                || hasCommonTagPrefix(stack, "ores/")
                || stack.is(Tags.Items.RAW_MATERIALS)
                || hasCommonTagPrefix(stack, "raw_materials/")
                || stack.is(Tags.Items.GEMS);
    }

    private static boolean isIngotOrNugget(ItemStack stack) {
        return stack.is(Tags.Items.INGOTS)
                || hasCommonTagPrefix(stack, "ingots/")
                || stack.is(Tags.Items.NUGGETS)
                || hasCommonTagPrefix(stack, "nuggets/");
    }

    private static boolean isAtomicSymbolItem(ItemStack stack) {
        var material = com.garube.extractiveindustries.materials.MaterialRegistry.getMaterialForItem(stack.getItem());
        return material != null
                && material.getNullablePart(com.garube.extractiveindustries.materials.part.EiParts.ATOMIC_SYMBOL) != null;
    }

    private static boolean isFluidItem(ItemStack stack) {
        return stack.getItem() instanceof BucketItem
                || stack.is(Tags.Items.BUCKETS)
                || stack.is(ModTags.Items.LIQUID)
                || stack.is(ModTags.Items.GAS)
                || stack.is(ModTags.Items.FLUIDS);
    }

    private static boolean isDustItem(ItemStack stack) {
        return stack.is(Tags.Items.DUSTS) || hasCommonTagPrefix(stack, "dusts/")
                || stack.is(ModTags.Items.TINY_DUSTS) || hasCommonTagPrefix(stack, "tiny_dusts/");
    }

    private static boolean isSaltCompoundItem(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ChemicalSaltItem) {
            return true;
        }
        if (com.garube.extractiveindustries.materials.MaterialRegistry.isSaltItem(item)) {
            return true;
        }
        for (ModChemicalCompounds compound : ModChemicalCompounds.values()) {
            if (item == compound.dust()
                    || item == compound.tinyDust()
                    || item == compound.storageBlock().asItem()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMachineItem(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof EntityBlock) {
            return true;
        }
        return stack.is(ModTags.Items.MACHINE) || stack.is(COMMON_MACHINES);
    }

    private static boolean hasCommonTagPrefix(ItemStack stack, String prefix) {
        return stack.getTags().anyMatch(tag ->
                "c".equals(tag.location().getNamespace()) && tag.location().getPath().startsWith(prefix));
    }

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
