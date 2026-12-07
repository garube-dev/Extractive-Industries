package com.garube.extractiveindustries.registry;

import com.garube.extractiveindustries.ExtractiveIndustries;
import com.garube.extractiveindustries.entity.ExplosiveMinecartEntity;
import com.garube.extractiveindustries.entity.PrimedExplosiveEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ExtractiveIndustries.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<PrimedExplosiveEntity>> PRIMED_EXPLOSIVE =
            ENTITY_TYPES.register(
                    "primed_explosive",
                    () -> EntityType.Builder.<PrimedExplosiveEntity>of(PrimedExplosiveEntity::new, MobCategory.MISC)
                            .fireImmune()
                            .sized(0.98F, 0.98F)
                            .clientTrackingRange(10)
                            .updateInterval(10)
                            .build("primed_explosive")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveMinecartEntity>> EXPLOSIVE_MINECART =
            ENTITY_TYPES.register(
                    "explosive_minecart",
                    () -> EntityType.Builder.<ExplosiveMinecartEntity>of(ExplosiveMinecartEntity::new, MobCategory.MISC)
                            .sized(0.98F, 0.7F)
                            .clientTrackingRange(8)
                            .build("explosive_minecart")
            );

    private ModEntities() {
    }

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
