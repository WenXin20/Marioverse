package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.registries.EntityRegistry;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class SnowmanBodyEntity extends SnowmanEntity {
    private int deathCountdown = 20;

    public SnowmanBodyEntity(EntityType<? extends SnowmanBodyEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && !this.isNoAi()) {
            if (this.getHeadSegment() != null)
                this.deathCountdown = 20;
            else if (--this.deathCountdown <= 0)
                this.kill();
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData groupData) {
        if (!this.isPassenger() && this.getPassengers().isEmpty())
            this.spawnSnowmanStack(levelAccessor, difficulty, spawnType);
        return super.finalizeSpawn(levelAccessor, difficulty, spawnType, groupData);
    }

    public boolean growTaller() {
        SnowmanEntity head = this.getHeadSegment();

        if (this instanceof SnowmanLargeBodyEntity || this.isPassenger() || head == null)
            return false;

        SnowmanLargeBodyEntity largeBody = EntityRegistry.SNOWMAN_LARGE_BODY.get().create(this.level());

        if (largeBody == null)
            return false;

        largeBody.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);

        if (!this.level().noCollision(largeBody, largeBody.getBoundingBox()
                .expandTowards(0.0, this.getBbHeight() + head.getBbHeight(), 0.0)))
            return false;

        if (this.isPersistenceRequired())
            largeBody.setPersistenceRequired();

        largeBody.setCustomName(this.getCustomName());
        largeBody.setCustomNameVisible(this.isCustomNameVisible());
        largeBody.setOwnerUUID(this.getOwnerUUID());
        this.level().addFreshEntity(largeBody);
        this.startRiding(largeBody, true);
        return true;
    }

    private void spawnSnowmanStack(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType spawnType) {
        SnowmanEntity top = this;

        if (this instanceof SnowmanLargeBodyEntity) {
            SnowmanBodyEntity body = EntityRegistry.SNOWMAN_BODY.get().create(levelAccessor.getLevel());

            if (body == null)
                return;

            body.moveTo(this.getX(), this.getY() + this.getBbHeight(), this.getZ(), this.getYRot(), 0.0F);
            body.startRiding(this, true);
            body.finalizeSpawn(levelAccessor, difficulty, spawnType, null);
            top = body;
        }

        SnowmanEntity head = EntityRegistry.SNOWMAN.get().create(levelAccessor.getLevel());

        if (head != null) {
            head.moveTo(top.getX(), top.getY() + top.getBbHeight(), top.getZ(), this.getYRot(), 0.0F);
            head.startRiding(top, true);
            head.finalizeSpawn(levelAccessor, difficulty, spawnType, null);
        }
    }
}