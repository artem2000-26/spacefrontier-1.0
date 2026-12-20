package com.spacefrontier;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DEBRIS_ENABLED = BUILDER
            .comment("Falling space debris (ISS fragments) on or off")
            .define("debrisEnabled", true);

    public static final ModConfigSpec.IntValue EARTH_INTERVAL = BUILDER
            .comment("Average seconds between debris falls near a player on Earth")
            .defineInRange("earthDebrisIntervalSeconds", 600, 5, 86400);

    public static final ModConfigSpec.IntValue MOON_INTERVAL = BUILDER
            .comment("Average seconds between debris falls near a player on the Moon")
            .defineInRange("moonDebrisIntervalSeconds", 45, 5, 86400);

    public static final ModConfigSpec.IntValue MARS_INTERVAL = BUILDER
            .comment("Average seconds between debris falls near a player on Mars")
            .defineInRange("marsDebrisIntervalSeconds", 120, 5, 86400);

    public static final ModConfigSpec.DoubleValue EXPLOSION_POWER = BUILDER
            .comment("Explosion power of a debris impact (TNT is 4.0)")
            .defineInRange("debrisExplosionPower", 2.5, 0.0, 10.0);

    public static final ModConfigSpec.BooleanValue BREAK_BLOCKS = BUILDER
            .comment("Debris impacts destroy blocks")
            .define("debrisBreaksBlocks", true);

    public static final ModConfigSpec.BooleanValue OXYGEN_REQUIRED = BUILDER
            .comment("A space helmet is required on the Moon and Mars")
            .define("oxygenRequired", true);

    public static final ModConfigSpec.BooleanValue LAUNCH_PAD_REQUIRED = BUILDER
            .comment("A 3x3 platform of launch pad blocks is required to launch a rocket")
            .define("launchPadRequired", true);

    public static final ModConfigSpec.BooleanValue SUIT_REQUIRED_FOR_LAUNCH = BUILDER
            .comment("The full space suit (helmet, chestplate, leggings, boots) is required to fly to space")
            .define("suitRequiredForLaunch", true);

    public static final ModConfigSpec.IntValue OXYGEN_GRACE_SECONDS = BUILDER
            .comment("Seconds in space without the full suit before damage starts")
            .defineInRange("oxygenGraceSeconds", 5, 0, 60);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
