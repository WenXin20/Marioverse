package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.SoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class StompEnemy extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int COOLDOWN = 40;
    private static final int LEAP_DELAY = 15;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final double GIVE_UP_DISTANCE = 14.0;
    private static final double LEAP_DISTANCE = 3.5;
    private static final double LEAP_CLEARANCE = 0.8;
    private static final double AIR_STEERING = 0.3;
    private static final double MAX_AIR_SPEED = 0.4;
    private static final float CHASE_SPEED = 0.7F;
    @Nullable private LivingEntity target;
    private long nextStartTime;
    private int leapDelay;
    private int leapTicks;
    private boolean isLeaping;

    public StompEnemy() {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime || !StompEnemy.canFight(toad))
            return false;

        this.target = toad.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(entities -> entities.findClosest(entity -> toad.closerThan(entity, SEARCH_DISTANCE) && toad.canStomp(entity)))
                .orElse(null);
        return this.target != null;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.isLeaping = false;
        this.leapDelay = 0;

        if (villager instanceof ToadEntity toad)
            toad.showEmotion(ToadEmotion.ANGRY, DURATION);
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && this.target != null && StompEnemy.canFight(toad)
                && toad.canStomp(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        BehaviorUtils.lookAtEntity(villager, this.target);

        if (this.isLeaping) {
            this.steerLeap(villager);
            return;
        }

        if (this.leapDelay > 0)
            this.leapDelay--;

        Vec3 offset = this.target.position().subtract(villager.position());
        if (this.leapDelay == 0 && villager.onGround() && offset.horizontalDistance() <= LEAP_DISTANCE
                && villager.hasLineOfSight(this.target))
            this.leap(villager);
        else villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, CHASE_SPEED, 2));
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        if (villager instanceof ToadEntity toad) {
            boolean hasWon = this.target != null && !this.target.isAlive();
            toad.showEmotion(hasWon ? ToadEmotion.GRIN : ToadEmotion.NEUTRAL, hasWon ? 60 : 0);
        }

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.target = null;
        this.isLeaping = false;
        this.nextStartTime = gameTime + COOLDOWN;
    }

    private static boolean canFight(ToadEntity toad) {
        return !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger() && !toad.isInWaterOrBubble()
                && !toad.getBrain().isActive(Activity.PANIC);
    }

    private void leap(Villager villager) {
        double height = Math.max(0.0, this.target.getBoundingBox().maxY - villager.getY()) + LEAP_CLEARANCE;
        double gravity = villager.getAttributeValue(Attributes.GRAVITY) * ToadEntity.RISING_GRAVITY;
        Vec3 motion = villager.getDeltaMovement();

        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();
        villager.setDeltaMovement(motion.x, Math.sqrt(2.0 * gravity * height), motion.z);
        villager.hasImpulse = true;
        villager.playSound(SoundRegistry.MOB_JUMP.get(), 1.0F, 0.9F + villager.getRandom().nextFloat() * 0.2F);

        this.isLeaping = true;
        this.leapTicks = 0;
    }

    private void steerLeap(Villager villager) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        if (++this.leapTicks > 2 && villager.onGround()) {
            this.isLeaping = false;
            this.leapDelay = LEAP_DELAY;
            return;
        }

        Vec3 steering = this.target.position().subtract(villager.position()).multiply(AIR_STEERING, 0.0, AIR_STEERING);
        if (steering.length() > MAX_AIR_SPEED)
            steering = steering.normalize().scale(MAX_AIR_SPEED);
        villager.setDeltaMovement(steering.x, villager.getDeltaMovement().y, steering.z);
        villager.hasImpulse = true;
    }
}