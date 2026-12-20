package com.spacefrontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Something falling from the sky: a meteorite, a fragment of the ISS or a piece of a rocket. */
public class SpaceDebrisEntity extends Entity {
    public static final int ISS = 0;
    public static final int METEORITE = 1;
    public static final int ROCKET = 2;

    private static final EntityDataAccessor<Integer> VARIANT =
            SynchedEntityData.defineId(SpaceDebrisEntity.class, EntityDataSerializers.INT);

    private int life;

    public SpaceDebrisEntity(EntityType<? extends SpaceDebrisEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noCulling = true;
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, variant);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VARIANT, ISS);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = this.getDeltaMovement();

        if (this.level().isClientSide()) {
            this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(ParticleTypes.FLAME,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.8,
                        this.getY() + 0.6 + (this.random.nextDouble() - 0.5) * 0.8,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.8,
                        -motion.x * 0.1, -motion.y * 0.1, -motion.z * 0.1);
            }
            this.level().addParticle(ParticleTypes.LARGE_SMOKE,
                    this.getX(), this.getY() + 0.6, this.getZ(),
                    -motion.x * 0.05, -motion.y * 0.05, -motion.z * 0.05);
            return;
        }

        this.move(MoverType.SELF, motion);
        this.life++;

        if (this.horizontalCollision || this.verticalCollision || this.life > 600) {
            this.impact();
        }
    }

    private void impact() {
        if (this.level() instanceof ServerLevel serverLevel) {
            int variant = this.getVariant();
            float factor = variant == METEORITE ? 1.5F : (variant == ROCKET ? 0.8F : 1.0F);

            Level.ExplosionInteraction mode = Config.BREAK_BLOCKS.get()
                    ? Level.ExplosionInteraction.TNT
                    : Level.ExplosionInteraction.NONE;
            serverLevel.explode(this, this.getX(), this.getY(), this.getZ(),
                    Config.EXPLOSION_POWER.get().floatValue() * factor, false, mode);

            if (variant == METEORITE) {
                this.drop(serverLevel, new ItemStack(ModItems.RAW_TITANIUM.get(), 2 + this.random.nextInt(3)));
                if (this.random.nextInt(5) < 2) {
                    this.drop(serverLevel, new ItemStack(ModItems.FUEL_CRYSTAL.get(), 1 + this.random.nextInt(2)));
                }
                this.scatter(serverLevel, ModBlocks.METEORITE.get(), 2 + this.random.nextInt(3));
            } else if (variant == ROCKET) {
                this.drop(serverLevel, new ItemStack(ModItems.ROCKET_SCRAP.get(), 1 + this.random.nextInt(3)));
                if (this.random.nextBoolean()) {
                    this.drop(serverLevel, new ItemStack(ModItems.ROCKET_FUEL.get(), 1));
                }
                this.scatter(serverLevel, ModBlocks.ROCKET_PLATING.get(), 1 + this.random.nextInt(2));
            } else {
                this.drop(serverLevel, new ItemStack(ModItems.ISS_FRAGMENT.get(), 1 + this.random.nextInt(3)));
                if (this.random.nextBoolean()) {
                    this.drop(serverLevel, new ItemStack(ModItems.RAW_TITANIUM.get(), 1 + this.random.nextInt(2)));
                }
            }
        }
        this.discard();
    }

    private void drop(ServerLevel level, ItemStack stack) {
        level.addFreshEntity(new ItemEntity(level, this.getX(), this.getY() + 0.5, this.getZ(), stack));
    }

    /** Leaves a few wreckage blocks lying around the impact point. */
    private void scatter(ServerLevel level, Block block, int count) {
        BlockPos base = this.blockPosition();
        for (int i = 0; i < count; i++) {
            int x = base.getX() + this.random.nextInt(7) - 3;
            int z = base.getZ() + this.random.nextInt(7) - 3;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).isAir()) {
                level.setBlockAndUpdate(pos, block.defaultBlockState());
            }
        }
    }
}
