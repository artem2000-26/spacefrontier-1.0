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

/**
 * Generates a crashed, broken ISS module: a half buried hull cylinder, a broken solar array,
 * scattered scorched debris and a chest with salvage inside.
 */
public class IssWreckFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, SpaceFrontier.id("chests/iss_wreck"));

    public IssWreckFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockState hull = ModBlocks.ISS_HULL.get().defaultBlockState();
        BlockState scorched = ModBlocks.SCORCHED_HULL.get().defaultBlockState();
        BlockState panel = ModBlocks.ISS_PANEL.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int ox = origin.getX();
        int oz = origin.getZ();
        int cy = origin.getY() + 1; // axis of the module, half buried in the ground
        int half = 5 + random.nextInt(3);

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Main module: a hollow cylinder along the X axis.
        for (int dx = -half; dx <= half; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    double d = Math.sqrt(dy * dy + dz * dz);
                    if (d > 3.3) {
                        continue;
                    }
                    pos.set(ox + dx, cy + dy, oz + dz);
                    if (d < 2.3) {
                        if (dx == half) {
                            level.setBlock(pos, hull, 2); // intact end cap, the other end is torn open
                        } else {
                            level.setBlock(pos, air, 2);
                        }
                    } else {
                        float roll = random.nextFloat();
                        if (roll < 0.18F) {
                            continue; // hole in the hull
                        }
                        level.setBlock(pos, roll < 0.42F ? scorched : hull, 2);
                    }
                }
            }
        }

        // Broken solar arrays on both sides of the module.
        for (int side = -1; side <= 1; side += 2) {
            int length = 5 + random.nextInt(5);
            double tilt = random.nextInt(3) * 0.25;
            if (side == 1 && random.nextInt(3) == 0) {
                length = 3; // one array is mostly torn off
            }
            for (int i = 4; i < 4 + length; i++) {
                int py = cy + (int) Math.round(i * tilt);
                pos.set(ox, py, oz + side * i);
                level.setBlock(pos, scorched, 2); // central mast
                for (int dx = -3; dx <= 3; dx++) {
                    if (dx == 0) {
                        continue;
                    }
                    if (random.nextFloat() < 0.82F) {
                        pos.set(ox + dx, py, oz + side * i);
                        level.setBlock(pos, panel, 2);
                    }
                }
            }
        }

        // Debris scattered around the crash site.
        int pieces = 10 + random.nextInt(8);
        for (int i = 0; i < pieces; i++) {
            int dx = random.nextInt(25) - 12;
            int dz = random.nextInt(25) - 12;
            int x = ox + dx;
            int z = oz + dz;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            pos.set(x, y, z);
            if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) {
                level.setBlock(pos, random.nextInt(3) == 0 ? hull : scorched, 2);
            }
        }

        // A chest with salvage on the floor inside the module.
        BlockPos chestPos = new BlockPos(ox + random.nextInt(5) - 2, cy - 2, oz);
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        BlockEntity blockEntity = level.getBlockEntity(chestPos);
        if (blockEntity instanceof RandomizableContainer container) {
            container.setLootTable(LOOT, random.nextLong());
        }

        return true;
    }
}
