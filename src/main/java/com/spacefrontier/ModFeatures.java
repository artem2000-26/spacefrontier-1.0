package com.spacefrontier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, SpaceFrontier.MODID);

    public static final DeferredHolder<Feature<?>, IssWreckFeature> ISS_WRECK =
            FEATURES.register("iss_wreck", IssWreckFeature::new);
    public static final DeferredHolder<Feature<?>, CraterFeature> CRATER =
            FEATURES.register("crater", CraterFeature::new);
    public static final DeferredHolder<Feature<?>, RocketWreckFeature> ROCKET_WRECK =
            FEATURES.register("rocket_wreck", RocketWreckFeature::new);
    public static final DeferredHolder<Feature<?>, MoonBaseFeature> MOON_BASE =
            FEATURES.register("moon_base", MoonBaseFeature::new);
}
