package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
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
                            .displayItems((parameters, output) -> {
                                output.accept(ModItems.FLUID_PUMP.get());
                                output.accept(ModItems.WELL_DRILLER.get());
                                output.accept(ModItems.QUARRY.get());
                                output.accept(ModItems.TUNNEL_BORER.get());
                                output.accept(ModItems.TAR_SAND.get());
                                output.accept(ModItems.SPODUMENE.get());
                                output.accept(ModItems.PHOSPHORATE.get());
                                output.accept(ModItems.GYPSUM.get());
                                output.accept(ModItems.SALT.get());
                                output.accept(ModItems.ALKALI_SALT.get());
                                output.accept(ModItems.LIMESTONE.get());
                                output.accept(ModItems.QUICKLIME.get());
                                output.accept(ModItems.SLACKED_LIME.get());
                                output.accept(ModItems.POTASH.get());
                                output.accept(ModItems.SODA_ASH.get());
                                output.accept(ModItems.FLUORITE.get());
                                output.accept(ModItems.LITHIUM_CARBONATE.get());
                                output.accept(ModItems.POTASSIUM_HYDROXIDE.get());
                                output.accept(ModItems.SODIUM_HYDROXIDE.get());
                                output.accept(ModItems.LITHIUM_HYDROXIDE.get());
                                output.accept(ModItems.RUBBER_LOG.get());
                                output.accept(ModItems.RUBBER_LEAVES.get());
                                output.accept(ModItems.RUBBER_SAPLING.get());
                                ModItems.BUCKETS.forEach(bucket -> output.accept(bucket.get()));
                            })
                            .build()
            );

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
