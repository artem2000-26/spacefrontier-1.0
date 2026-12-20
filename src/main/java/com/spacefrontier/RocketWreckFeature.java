package com.spacefrontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** A crashed rocket lying on the ground: broken hull, nose cone, fins and a chest in the cargo bay. */
public class RocketWreckFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, SpaceFrontier.id("chests/rocket_wreck"));

    public RocketWreckFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    private static BlockPos.MutableBlockPos at(BlockPos.MutableBlockPos pos, int ox, int cy, int oz,
                                               boolean alongX, int i, int dy, int dz) {
        return alongX ? pos.set(ox + i, cy + dy, oz + dz) : pos.set(ox + dz, cy + dy, oz + i);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockState plating = ModBlocks.ROCKET_PLATING.get().defaultBlockState();
        BlockState scorched = ModBlocks.SCORCHED_HULL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int ox = origin.getX();
        int oz = origin.getZ();
        int cy = origin.getY() + 2; // axis of the rocket, partly buried
        int half = 9;
        boolean alongX = random.nextBoolean();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Body: a hollow cylinder with a tapered nose cone at the +end.
        for (int i = -half; i <= half; i++) {
            double r = 3.4;
            if (i > half - 6) {
                r = 3.4 - (i - (half - 6)) * 0.6;
            }
            if (r < 0.5) {
                continue;
            }
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double d = Math.sqrt(dy * dy + dz * dz);
                    if (d > r) {
                        continue;
                    }
                    at(pos, ox, cy, oz, alongX, i, dy, dz);
                    if (d > r - 1.0 || i == -half) {
                        float roll = random.nextFloat();
                        if (roll < 0.14F) {
                            continue; // hole in the hull
                        }
                        level.setBlock(pos, roll < 0.32F ? scorched : plating, 2);
                    } else {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }

        // Fins at the tail.
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 4; k <= 7; k++) {
                for (int i = -half; i <= -half + (8 - k); i++) {
                    if (random.nextFloat() < 0.2F) {
                        continue;
                    }
                    at(pos, ox, cy, oz, alongX, i, 0, side * k);
                    level.setBlock(pos, random.nextBoolean() ? plating : scorched, 2);
                }
            }
        }

        // Pieces thrown around the crash site.
        int pieces = 10 + random.nextInt(7);
        for (int n = 0; n < pieces; n++) {
            int x = ox + random.nextInt(25) - 12;
            int z = oz + random.nextInt(25) - 12;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            pos.set(x, y, z);
            if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) {
                level.setBlock(pos, random.nextInt(3) == 0 ? scorched : plating, 2);
            }
        }

        // Chest in the cargo bay.
        BlockPos chestPos = at(pos, ox, cy, oz, alongX, -half + 4, -2, 0).immutable();
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        BlockEntity blockEntity = level.getBlockEntity(chestPos);
        if (blockEntity instanceof RandomizableContainer container) {
            container.setLootTable(LOOT, random.nextLong());
        }
        return true;
    }
}
