package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.registries.AttributesRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

public abstract class SplittingGoombaEntity extends GoombaEntity {
    private static final int SPLIT_DELAY = 6;
    private static final double MIN_LAUNCH_SPEED = 0.12D;
    private static final double MAX_LAUNCH_SPEED = 0.18D;
    private static final double MIN_LAUNCH_HEIGHT = 0.25D;
    private static final double MAX_LAUNCH_HEIGHT = 0.35D;

    public SplittingGoombaEntity(EntityType<? extends SplittingGoombaEntity> type, Level world) {
        super(type, world);
    }

    protected abstract EntityType<? extends GoombaEntity> getSplitType();

    protected abstract int getBaseSplitCount();

    protected abstract int getRandomSplitCount();

    @Override
    protected int getDeathTransitionTicks() {
        return 0;
    }

    @Override
    protected void tickDeath() {
        if (!this.canSplit()) {
            super.tickDeath();
            return;
        }

        this.deathTime++;
        if (this.deathTime >= SPLIT_DELAY && !this.level().isClientSide() && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void remove(Entity.RemovalReason removalReason) {
        if (!this.level().isClientSide() && !this.isRemoved() && removalReason == Entity.RemovalReason.KILLED
                && this.isDeadOrDying() && this.canSplit())
            this.split();
        super.remove(removalReason);
    }

    private boolean canSplit() {
        return this.getLastDamageSource() != null && !this.getLastDamageSource().is(DamageTypeTags.IS_FIRE);
    }

    private void split() {
        int count = this.getBaseSplitCount() + this.random.nextInt(this.getRandomSplitCount() + 1);
        double startAngle = this.random.nextDouble() * Math.PI * 2.0D;
        List<Mob> spawnedGoombas = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            GoombaEntity goomba = this.getSplitType().create(this.level());
            if (goomba == null)
                continue;

            this.copyStateTo(goomba);
            this.launch(goomba, startAngle + Math.PI * 2.0D * i / count);
            spawnedGoombas.add(goomba);
        }

        if (!EventHooks.onMobSplit(this, spawnedGoombas).isCanceled())
            spawnedGoombas.forEach(this.level()::addFreshEntity);
    }

    private void launch(GoombaEntity goomba, double angle) {
        double xDirection = Math.cos(angle);
        double zDirection = Math.sin(angle);
        double radius = Math.max(0.0D, (this.getBbWidth() - goomba.getBbWidth()) / 2.0D);
        double speed = Mth.lerp(this.random.nextDouble(), MIN_LAUNCH_SPEED, MAX_LAUNCH_SPEED);
        double height = Mth.lerp(this.random.nextDouble(), MIN_LAUNCH_HEIGHT, MAX_LAUNCH_HEIGHT);
        float yaw = (float) Math.toDegrees(angle) - 90.0F;

        goomba.moveTo(this.getX() + xDirection * radius, this.getY(), this.getZ() + zDirection * radius, yaw, 0.0F);
        goomba.setYBodyRot(yaw);
        goomba.setYHeadRot(yaw);
        goomba.setDeltaMovement(xDirection * speed, height, zDirection * speed);
    }

    private void copyStateTo(GoombaEntity goomba) {
        if (this.isPersistenceRequired())
            goomba.setPersistenceRequired();

        goomba.setCustomName(this.getCustomName());
        goomba.setNoAi(this.isNoAi());
        goomba.setInvulnerable(this.isInvulnerable());

        goomba.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM));
        goomba.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, this.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER));
        goomba.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, this.getData(DataAttachmentRegistry.HAS_ICE_FLOWER));
        goomba.setData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM));
        goomba.setData(DataAttachmentRegistry.HAS_MINI_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_MINI_MUSHROOM));
        goomba.setData(DataAttachmentRegistry.HAS_SUPER_STAR, this.getData(DataAttachmentRegistry.HAS_SUPER_STAR));
        goomba.setData(DataAttachmentRegistry.SUPER_STAR_DURATION, this.getData(DataAttachmentRegistry.SUPER_STAR_DURATION));

        this.copyAttributeWithModifiers(goomba, Attributes.MAX_HEALTH);
        this.copyAttributeWithModifiers(goomba, Attributes.SAFE_FALL_DISTANCE);
        this.copyAttributeWithModifiers(goomba, Attributes.SCALE);
        this.copyAttributeWithModifiers(goomba, AttributesRegistry.EYE_HEIGHT_SCALE);
        this.copyAttributeWithModifiers(goomba, AttributesRegistry.HEIGHT_SCALE);
        this.copyAttributeWithModifiers(goomba, AttributesRegistry.WIDTH_SCALE);
        goomba.refreshDimensions();
    }

    public void copyAttributeWithModifiers(LivingEntity entity, Holder<Attribute> attribute) {
        AttributeInstance originalAttribute = this.getAttribute(attribute);
        AttributeInstance newAttribute = entity.getAttribute(attribute);

        if (originalAttribute != null && newAttribute != null) {
            newAttribute.setBaseValue(originalAttribute.getBaseValue());
            for (AttributeModifier modifier : originalAttribute.getModifiers())
                newAttribute.addPermanentModifier(modifier);
        }
    }
}
