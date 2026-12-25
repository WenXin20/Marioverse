package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.SoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class StompEnemy extends Behavior<Villager> {
    private static final int DURATION = 200;
    private static final int COOLDOWN = 40;
    private static final int LEAP_DELAY = 15;
    private static final double SEARCH_DISTANCE = 10.0;
    private static final double GIVE_UP_DISTANCE = 14.0;
    private static final double LEAP_DISTANCE = 3.5;
    private static final double MAX_AIR_SPEED = 0.5;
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
                .flatMap(entities -> entities
                        .findClosest(entity -> toad.closerThan(entity, SEARCH_DISTANCE)
                        && toad.canStomp(entity) && !toad.canUseWeaponOn(entity)))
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
                && toad.canStomp(this.target) && !toad.canUseWeaponOn(this.target) && toad.closerThan(this.target, GIVE_UP_DISTANCE);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        if (!(villager instanceof ToadEntity toad))
            return;

        BehaviorUtils.lookAtEntity(toad, this.target);

        if (this.isLeaping) {
            this.steerLeap(toad);
            return;
        }

        if (this.leapDelay > 0)
            this.leapDelay--;

        double leapSpeed = toad.getJumpSpeed(this.getLeapHeight(toad));
        Vec3 offset = this.getOffsetToTarget(toad, this.getTicksToTarget(toad, leapSpeed));
        if (this.leapDelay == 0 && toad.onGround() && offset.horizontalDistance() <= LEAP_DISTANCE + this.target.getBbWidth() / 2.0F
                && toad.hasLineOfSight(this.target) && this.canLeap(world, toad))
            this.leap(toad);
        else toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, CHASE_SPEED, 2));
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
        return !toad.isUsingShell() && !toad.hasFlower() && !toad.hasSuperStar() && !toad.isSleeping() && !toad.isTrading() && !toad.isPassenger()
                && !toad.isInWaterOrBubble() && !toad.getBrain().isActive(Activity.PANIC);
    }

    private double getLeapHeight(ToadEntity toad) {
        return Math.max(0.0, this.target.getBoundingBox().maxY - toad.getY()) + ToadEntity.STOMP_CLEARANCE;
    }

    private boolean canLeap(ServerLevel world, ToadEntity toad) {
        double height = this.getLeapHeight(toad);
        AABB jumpSpace = toad.getBoundingBox().expandTowards(0.0, height, 0.0);

        return height <= ToadEntity.MAX_JUMP_HEIGHT && world.noCollision(toad, jumpSpace);
    }

    private void leap(ToadEntity toad) {
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        toad.getNavigation().stop();
        toad.jump(this.getLeapHeight(toad));
        toad.playSound(SoundRegistry.MOB_JUMP.get(), 1.0F, 0.9F + toad.getRandom().nextFloat() * 0.2F);

        this.isLeaping = true;
        this.leapTicks = 0;
    }

    private void steerLeap(ToadEntity toad) {
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        if (++this.leapTicks > 2 && toad.onGround()) {
            this.isLeaping = false;
            this.leapDelay = LEAP_DELAY;
            return;
        }

        double ticks = this.getTicksToTarget(toad, toad.getDeltaMovement().y);
        Vec3 steering = this.getOffsetToTarget(toad, ticks).scale(1.0 / Math.max(2.0, ticks));
        if (steering.length() > MAX_AIR_SPEED)
            steering = steering.normalize().scale(MAX_AIR_SPEED);
        toad.setDeltaMovement(steering.x, toad.getDeltaMovement().y, steering.z);
        toad.hasImpulse = true;
    }

    private double getTicksToTarget(ToadEntity toad, double verticalSpeed) {
        return toad.getAirTicks(verticalSpeed, toad.getY() - this.target.getBoundingBox().maxY);
    }

    private Vec3 getOffsetToTarget(ToadEntity toad, double ticks) {
        double x = this.target.getX() + (this.target.getX() - this.target.xo) * ticks;
        double z = this.target.getZ() + (this.target.getZ() - this.target.zo) * ticks;
        return new Vec3(x - toad.getX(), 0.0, z - toad.getZ());
    }
}