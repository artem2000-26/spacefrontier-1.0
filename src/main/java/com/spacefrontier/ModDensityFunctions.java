package com.spacefrontier;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDensityFunctions {
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTIONS =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, SpaceFrontier.MODID);

    public static final DeferredHolder<MapCodec<? extends DensityFunction>, MapCodec<PlanetSphereFunction>> PLANET_SPHERE =
            DENSITY_FUNCTIONS.register("planet_sphere", () -> PlanetSphereFunction.DATA_CODEC);
}
