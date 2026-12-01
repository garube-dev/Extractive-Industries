package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtractiveIndustries.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXTRACTIVE_INDUSTRIES_TAB =
            CREATIVE_MODE_TABS.register(
                    "extractive_industries",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.extractiveindustries"))
                            .icon(() -> ModItems.FLUID_PUMP.get().getDefaultInstance())
                            .displayItems((parameters, output) -> buildSortedDisplayItems().forEach(output::accept))
                            .build()
            );

    /**
     * Collects all registered mod items and sorts them into Machines, Ores, Fluids, Chemicals,
     * and Plants according to their item tags while preserving registration order within each group.
     */
    public static List<ItemStack> buildSortedDisplayItems() {
        List<ItemStack> items = new ArrayList<>();
        ModItems.ITEMS.getEntries().forEach(holder -> items.add(holder.get().getDefaultInstance()));
        items.sort(Comparator.comparingInt(ModCreativeTabs::categoryOrder));
        return items;
    }

    private static int categoryOrder(ItemStack stack) {
        if (stack.is(ModTags.Items.MACHINE)) {
            return 0;
        }
        if (stack.is(ModTags.Items.ORES)) {
            return 1;
        }
        if (stack.is(ModTags.Items.RAW_MATERIALS)) {
            return 2;
        }
        if (stack.is(ModTags.Items.GEMS)) {
            return 3;
        }
        if (stack.is(ModTags.Items.DUSTS)) {
            return 4;
        }
        if (stack.is(ModTags.Items.LIQUID)) {
            return 5;
        }
        if (stack.is(ModTags.Items.GAS)) {
            return 6;
        }
        if (stack.is(ModTags.Items.CHEMICAL)) {
            return 7;
        }
        if (stack.is(ModTags.Items.PLANT)) {
            return 8;
        }
        if (stack.is(ModTags.Items.BUILDING)) {
            return 9;
        }
        return 10;
    }

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
