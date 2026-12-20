package com.spacefrontier;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class ModDimensions {
    public static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION, SpaceFrontier.id("moon"));
    public static final ResourceKey<Level> MARS = ResourceKey.create(Registries.DIMENSION, SpaceFrontier.id("mars"));

    public static boolean isSpace(ResourceKey<Level> dim) {
        return MOON.equals(dim) || MARS.equals(dim);
    }
}
