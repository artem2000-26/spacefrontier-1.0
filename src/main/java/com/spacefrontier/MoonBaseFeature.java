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
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/** An abandoned outpost: a small 9x9 building with a door, supplies and a 3x3 launch pad outside. */
public class MoonBaseFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, SpaceFrontier.id("chests/outpost"));

    public MoonBaseFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockState hull = ModBlocks.ISS_HULL.get().defaultBlockState();
        BlockState pad = ModBlocks.LAUNCH_PAD.get().defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();
        BlockState floor = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        int ox = origin.getX();
        int oz = origin.getZ();
        int gy = origin.getY(); // first free block above the ground
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Building: 9x9, walls 4 high, flat roof.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                int x = ox + dx;
                int z = oz + dz;
                boolean wall = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                boolean doorway = dx == 0 && dz == 4;

                for (int y = gy - 4; y <= gy - 2; y++) {
                    level.setBlock(pos.set(x, y, z), hull, 2);
                }
                level.setBlock(pos.set(x, gy - 1, z), wall ? hull : floor, 2);

                for (int y = gy; y <= gy + 3; y++) {
                    pos.set(x, y, z);
                    if (!wall) {
                        level.setBlock(pos, air, 2);
                    } else if (doorway && y <= gy + 1) {
                        level.setBlock(pos, air, 2); // the door is placed below
                    } else if (y == gy + 2 && (dx + dz) % 2 == 0 && !doorway) {
                        level.setBlock(pos, glass, 2);
                    } else {
                        level.setBlock(pos, hull, 2);
                    }
                }
                level.setBlock(pos.set(x, gy + 4, z), hull, 2);
                for (int y = gy + 5; y <= gy + 7; y++) {
                    level.setBlock(pos.set(x, y, z), air, 2);
                }
            }
        }

        // Door in the south wall.
        BlockState door = ModBlocks.SPACE_DOOR.get().defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
        level.setBlock(pos.set(ox, gy, oz + 4), door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 2);
        level.setBlock(pos.set(ox, gy + 1, oz + 4), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);

        // Path and launch pad in front of the door.
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = 5; dz <= 9; dz++) {
                int x = ox + dx;
                int z = oz + dz;
                for (int y = gy - 4; y <= gy - 2; y++) {
                    level.setBlock(pos.set(x, y, z), hull, 2);
                }
                level.setBlock(pos.set(x, gy - 1, z), dz <= 6 ? floor : pad, 2);
                for (int y = gy; y <= gy + 3; y++) {
                    level.setBlock(pos.set(x, y, z), air, 2);
                }
            }
        }

        // Interior.
        level.setBlock(pos.set(ox - 3, gy + 3, oz - 3), lantern, 2);
        level.setBlock(pos.set(ox + 3, gy + 3, oz - 3), lantern, 2);
        level.setBlock(pos.set(ox - 3, gy + 3, oz + 3), lantern, 2);
        level.setBlock(pos.set(ox + 3, gy + 3, oz + 3), lantern, 2);
        level.setBlock(pos.set(ox + 3, gy, oz - 3), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        level.setBlock(pos.set(ox + 3, gy, oz - 2), Blocks.FURNACE.defaultBlockState(), 2);

        BlockPos chestPos = new BlockPos(ox - 3, gy, oz - 3);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
        BlockEntity blockEntity = level.getBlockEntity(chestPos);
        if (blockEntity instanceof RandomizableContainer container) {
            container.setLootTable(LOOT, random.nextLong());
        }
        return true;
    }
}
