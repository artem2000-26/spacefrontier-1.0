package com.spacefrontier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SpaceFrontier.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SpaceDebrisEntity>> SPACE_DEBRIS =
            ENTITIES.register("space_debris", () -> EntityType.Builder
                    .<SpaceDebrisEntity>of(SpaceDebrisEntity::new, MobCategory.MISC)
                    .sized(1.2F, 1.2F)
                    .clientTrackingRange(12)
                    .updateInterval(1)
                    .fireImmune()
                    .noSave()
                    .build("space_debris"));
}
