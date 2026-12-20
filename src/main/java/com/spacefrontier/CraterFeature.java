package com.spacefrontier;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A round crater: a perfectly round bowl cut into the ground by a sphere, with a dust covered floor. */
public class CraterFeature extends Feature<NoneFeatureConfiguration> {
    public CraterFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int radius = 5 + random.nextInt(10); // 5..14, generation is limited to the neighbouring chunks
        int centerY = origin.getY() + (int) Math.round(radius * 0.35);
        int minY = level.getMinBuildHeight() + 2;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState floor = level.getBlockState(origin.below());
        if (floor.isAir()) {
            return false;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;
        long limit = (long) radius * radius;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                long horizontal = (long) dx * dx + (long) dz * dz;
                if (horizontal > limit) {
                    continue;
                }
                int half = (int) Math.floor(Math.sqrt(limit - horizontal));
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int bottom = Math.max(minY, centerY - half);
                int top = centerY + half;

                for (int y = bottom; y <= top; y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                        changed = true;
                    }
                }
                // cover the new floor of the bowl with the surface material (dust)
                pos.set(x, bottom - 1, z);
                if (!level.getBlockState(pos).isAir()) {
                    level.setBlock(pos, floor, 2);
                }
            }
        }
        return changed;
    }
}
