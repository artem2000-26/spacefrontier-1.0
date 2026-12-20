package com.spacefrontier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Server side rocket launch sequences: countdown, ascent, then teleport to the destination planet. */
public final class Launches {
    private static final int COUNTDOWN = 60; // 3 seconds
    private static final int ASCENT = 40;    // 2 seconds

    private static final String EARTH_X = "sf_earth_x";
    private static final String EARTH_Z = "sf_earth_z";

    private static final Map<UUID, Launch> ACTIVE = new HashMap<>();

    private static final class Launch {
        final ResourceKey<Level> destination;
        final int refund;
        int ticks;

        Launch(ResourceKey<Level> destination, int refund) {
            this.destination = destination;
            this.refund = refund;
        }
    }

    private Launches() {}

    public static boolean isLaunching(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    public static void start(ServerPlayer player, ResourceKey<Level> destination, int refund) {
        ACTIVE.put(player.getUUID(), new Launch(destination, refund));
    }

    private static void abort(ServerPlayer player, Launch launch) {
        ACTIVE.remove(player.getUUID());
        player.removeEffect(MobEffects.LEVITATION);
        if (launch.ticks > COUNTDOWN) {
            player.fallDistance = 0;
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
        }
        if (launch.refund > 0) {
            ItemStack back = new ItemStack(ModItems.ROCKET_FUEL.get(), launch.refund);
            if (!player.getInventory().add(back)) {
                player.drop(back, false);
            }
        }
        player.displayClientMessage(Component.translatable("message.spacefrontier.launch_aborted"), true);
    }

    public static void cancel(UUID id) {
        ACTIVE.remove(id);
    }

    /** True if the player stands on (or next to the edge of) a full 3x3 platform of launch pad blocks. */
    public static boolean hasPlatform(Level level, ServerPlayer player) {
        BlockPos below = BlockPos.containing(player.getX(), player.getY() - 0.5, player.getZ());
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                boolean full = true;
                for (int dx = -1; dx <= 1 && full; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos check = below.offset(cx + dx, 0, cz + dz);
                        if (!level.getBlockState(check).is(ModBlocks.LAUNCH_PAD.get())) {
                            full = false;
                            break;
                        }
                    }
                }
                if (full) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int countFuel(ServerPlayer player) {
        int total = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModItems.ROCKET_FUEL.get())) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static void consumeFuel(ServerPlayer player, int amount) {
        int remaining = amount;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModItems.ROCKET_FUEL.get())) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        inv.setChanged();
    }

    public static void tick(ServerPlayer player) {
        Launch launch = ACTIVE.get(player.getUUID());
        if (launch == null) {
            return;
        }
        if (!player.isAlive()) {
            ACTIVE.remove(player.getUUID());
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        launch.ticks++;

        if (Config.SUIT_REQUIRED_FOR_LAUNCH.get() && ModDimensions.isSpace(launch.destination)
                && !SpaceSuit.hasFullSuit(player)) {
            abort(player, launch);
            return;
        }
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        if (launch.ticks <= COUNTDOWN) {
            level.sendParticles(ParticleTypes.CLOUD, x, y + 0.1, z, 6, 0.5, 0.05, 0.5, 0.02);
            level.sendParticles(ParticleTypes.FLAME, x, y + 0.1, z, 3, 0.25, 0.0, 0.25, 0.03);
            if ((launch.ticks - 1) % 20 == 0) {
                int seconds = (COUNTDOWN - launch.ticks) / 20 + 1;
                player.displayClientMessage(Component.translatable("message.spacefrontier.countdown", seconds), true);
            }
        } else if (launch.ticks <= COUNTDOWN + ASCENT) {
            if (launch.ticks == COUNTDOWN + 1) {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, ASCENT, 14, false, false));
            }
            player.fallDistance = 0;
            level.sendParticles(ParticleTypes.FLAME, x, y - 0.2, z, 12, 0.25, 0.1, 0.25, 0.08);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y - 0.3, z, 6, 0.3, 0.1, 0.3, 0.04);
        } else {
            finish(player, launch.destination);
        }
    }

    private static void finish(ServerPlayer player, ResourceKey<Level> destinationKey) {
        ACTIVE.remove(player.getUUID());
        player.removeEffect(MobEffects.LEVITATION);

        MinecraftServer server = player.getServer();
        ServerLevel destination = server == null ? null : server.getLevel(destinationKey);
        if (destination == null) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        if (Level.OVERWORLD.equals(player.level().dimension())) {
            data.putInt(EARTH_X, player.getBlockX());
            data.putInt(EARTH_Z, player.getBlockZ());
        }
        int x;
        int z;
        if (ModDimensions.isSpace(destinationKey)) {
            // the planets are round balls: land close to the top of the planet
            x = player.getRandom().nextInt(31) - 15;
            z = player.getRandom().nextInt(31) - 15;
        } else if (data.contains(EARTH_X)) {
            x = data.getInt(EARTH_X);
            z = data.getInt(EARTH_Z);
        } else {
            x = destination.getSharedSpawnPos().getX();
            z = destination.getSharedSpawnPos().getZ();
        }
        destination.getChunk(x >> 4, z >> 4); // make sure the landing area is generated
        int ground = destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        double y = Math.min(destination.getMaxBuildHeight() - 2, ground + 40);

        player.teleportTo(destination, x + 0.5, y, z + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 40, 0, false, false));

        String name = Level.OVERWORLD.equals(destinationKey) ? "earth" : destinationKey.location().getPath();
        player.displayClientMessage(Component.translatable("message.spacefrontier.arrived." + name), true);
    }
}
