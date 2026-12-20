package com.spacefrontier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * Density function of a ball: positive inside the sphere, zero on its surface, negative outside.
 * The ball is centred above the world origin (x = 0, z = 0) at height center_y.
 */
public record PlanetSphereFunction(double radius, double centerY, double scale)
        implements DensityFunction.SimpleFunction {

    public static final MapCodec<PlanetSphereFunction> DATA_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.doubleRange(1.0, 100000.0).fieldOf("radius").forGetter(PlanetSphereFunction::radius),
            Codec.DOUBLE.fieldOf("center_y").forGetter(PlanetSphereFunction::centerY),
            Codec.doubleRange(0.01, 1000.0).fieldOf("scale").forGetter(PlanetSphereFunction::scale)
    ).apply(instance, PlanetSphereFunction::new));

    public static final KeyDispatchDataCodec<PlanetSphereFunction> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);

    @Override
    public double compute(DensityFunction.FunctionContext context) {
        double dx = context.blockX();
        double dy = context.blockY() - this.centerY;
        double dz = context.blockZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return (this.radius - distance) / this.scale;
    }

    @Override
    public double minValue() {
        return -1000000.0;
    }

    @Override
    public double maxValue() {
        return this.radius / this.scale;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
