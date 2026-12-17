package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.chemistry.SaltItemData;
import com.garube.extractiveindustries.fluid.SolutionData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ExtractiveIndustries.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SolutionData>> SOLUTION =
            DATA_COMPONENTS.registerComponentType(
                    "solution",
                    builder -> builder
                            .persistent(SolutionData.CODEC)
                            .networkSynchronized(SolutionData.STREAM_CODEC)
                            .cacheEncoding()
            );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SaltItemData>> CHEMICAL_SALT =
            DATA_COMPONENTS.registerComponentType(
                    "chemical_salt",
                    builder -> builder
                            .persistent(SaltItemData.CODEC)
                            .networkSynchronized(SaltItemData.STREAM_CODEC)
                            .cacheEncoding()
            );

    private ModDataComponents() {
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
