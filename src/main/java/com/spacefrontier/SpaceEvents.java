package com.spacefrontier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = SpaceFrontier.MODID)
public class SpaceEvents {
    private static final ResourceLocation GRAVITY_ID = SpaceFrontier.id("low_gravity");
    private static final ResourceLocation FALL_ID = SpaceFrontier.id("low_gravity_fall");
    private static final int OXYGEN_GRACE_TICKS = 200; // 10 seconds without a helmet before damage starts

    private static final Map<UUID, Integer> NO_OXYGEN = new HashMap<>();

    // ---- Debris falling ----

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!Config.DEBRIS_ENABLED.get()) {
            return;
        }

        ResourceKey<Level> dim = level.dimension();
        int seconds;
        if (Level.OVERWORLD.equals(dim)) {
            seconds = Config.EARTH_INTERVAL.get();
        } else if (ModDimensions.MOON.equals(dim)) {
            seconds = Config.MOON_INTERVAL.get();
        } else if (ModDimensions.MARS.equals(dim)) {
            seconds = Config.MARS_INTERVAL.get();
        } else {
            return;
        }

        int bound = Math.max(1, seconds * 20);
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) {
                continue;
            }
            if (level.random.nextInt(bound) == 0) {
                spawnDebris(level, player);
            }
        }
    }

    private static void spawnDebris(ServerLevel level, ServerPlayer player) {
        RandomSource random = level.random;

        double angle = random.nextDouble() * Math.PI * 2.0;
        double distance = 8.0 + random.nextDouble() * 24.0;
        double targetX = player.getX() + Math.cos(angle) * distance;
        double targetZ = player.getZ() + Math.sin(angle) * distance;
        double targetY = player.getY() - 2.0;

        double startY = Math.min(level.getMaxBuildHeight() - 5, player.getY() + 100.0);
        double startX = targetX + (random.nextDouble() - 0.5) * 60.0;
        double startZ = targetZ + (random.nextDouble() - 0.5) * 60.0;

        SpaceDebrisEntity debris = new SpaceDebrisEntity(ModEntities.SPACE_DEBRIS.get(), level);
        int variant = pickVariant(level, random);
        debris.setVariant(variant);
        debris.setPos(startX, startY, startZ);
        Vec3 direction = new Vec3(targetX - startX, targetY - startY, targetZ - startZ).normalize();
        debris.setDeltaMovement(direction.scale(1.1));
        level.addFreshEntity(debris);

        player.displayClientMessage(Component.translatable("message.spacefrontier.warning." + variant), true);
    }

    private static int pickVariant(ServerLevel level, RandomSource random) {
        int roll = random.nextInt(100);
        if (Level.OVERWORLD.equals(level.dimension())) {
            return roll < 55 ? SpaceDebrisEntity.METEORITE : (roll < 80 ? SpaceDebrisEntity.ISS : SpaceDebrisEntity.ROCKET);
        }
        return roll < 45 ? SpaceDebrisEntity.METEORITE : (roll < 70 ? SpaceDebrisEntity.ISS : SpaceDebrisEntity.ROCKET);
    }

    // ---- Gravity, oxygen and rocket launches ----

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ResourceKey<Level> dim = player.level().dimension();
        boolean moon = ModDimensions.MOON.equals(dim);
        boolean mars = ModDimensions.MARS.equals(dim);
        boolean space = moon || mars;

        // Low gravity: the Moon is about 1/6 g, Mars about 0.38 g.
        setModifier(player, Attributes.GRAVITY, GRAVITY_ID,
                moon ? -0.65 : -0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, space);
        setModifier(player, Attributes.SAFE_FALL_DISTANCE, FALL_ID,
                moon ? 6.0 : 3.0, AttributeModifier.Operation.ADD_VALUE, space);

        // No air: a space helmet is required.
        if (space && Config.OXYGEN_REQUIRED.get() && !player.isCreative() && !player.isSpectator()) {
            boolean helmet = SpaceSuit.hasFullSuit(player);
            if (helmet) {
                NO_OXYGEN.remove(player.getUUID());
            } else {
                int ticks = NO_OXYGEN.merge(player.getUUID(), 1, Integer::sum);
                if (ticks % 20 == 0) {
                    player.displayClientMessage(Component.translatable("message.spacefrontier.no_oxygen"), true);
                    if (ticks >= Config.OXYGEN_GRACE_SECONDS.get() * 20) {
                        player.hurt(player.damageSources().drown(), 2.0F);
                    }
                }
            }
        } else {
            NO_OXYGEN.remove(player.getUUID());
        }

        Launches.tick(player);
    }

    private static void setModifier(ServerPlayer player, Holder<Attribute> attribute, ResourceLocation id,
                                    double amount, AttributeModifier.Operation operation, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(id);
        if (!active) {
            if (existing != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (existing == null || existing.amount() != amount) {
            instance.removeModifier(id);
            instance.addTransientModifier(new AttributeModifier(id, amount, operation));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        NO_OXYGEN.remove(id);
        Launches.cancel(id);
    }
}
