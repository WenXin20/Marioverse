package com.wenxin2.marioverse.entities.ai;

import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.registries.SoundRegistry;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class StompHandler {
    private static final double HOP_OFF_DISTANCE = 1.2;
    private static final double LEAP_DISTANCE = 3.5;
    private static final double MAX_AIR_SPEED = 0.5;
    private static final double RIVAL_DISTANCE = 16.0;
    private static final double SPOT_RADIUS = 0.3;
    private static final float BIG_WIDTH = 1.4F;
    private static final float SPOT_WIDTH = 0.7F;
    private static final int LEAP_DELAY = 15;
    private final float chaseSpeed;
    private final int maxBounces;
    @Nullable private LivingEntity target;
    @Nullable private Vec3 exit;
    private boolean isFinished;
    private boolean isLeaping;
    private boolean wasFalling;
    private int bounces;
    private int leapDelay;
    private int leapTicks;
    private int spot;

    public StompHandler(float chaseSpeed, int maxBounces) {
        this.chaseSpeed = chaseSpeed;
        this.maxBounces = maxBounces;
    }

    public static boolean canClaim(ToadEntity toad, LivingEntity target) {
        return StompHandler.getRivals(toad, target).size() < StompHandler.getMaxStompers(target);
    }

    public void start(ToadEntity toad, LivingEntity target) {
        List<Integer> takenSpots = StompHandler.getRivals(toad, target).stream().map(ToadEntity::getStompSpot).toList();

        this.target = target;
        this.exit = null;
        this.isFinished = false;
        this.isLeaping = false;
        this.wasFalling = false;
        this.bounces = 0;
        this.leapDelay = 0;
        this.spot = 0;

        while (takenSpots.contains(this.spot))
            this.spot++;
        toad.setStompTarget(target, this.spot);
    }

    public void stop(ToadEntity toad) {
        toad.setStompTarget(null, 0);
        this.target = null;
        this.isLeaping = false;
    }

    public boolean isFinished() {
        return this.isFinished;
    }

    public void tick(ServerLevel world, ToadEntity toad) {
        if (this.target == null)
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
        else toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, this.chaseSpeed, 2));
    }

    private static List<ToadEntity> getRivals(ToadEntity toad, LivingEntity target) {
        return toad.level().getEntitiesOfClass(ToadEntity.class, target.getBoundingBox().inflate(RIVAL_DISTANCE),
                rival -> rival != toad && rival.isAlive() && rival.getStompTarget() == target);
    }

    private static int getMaxStompers(LivingEntity target) {
        boolean isBig = target.getBbWidth() >= BIG_WIDTH || target.getType().is(Tags.EntityTypes.BOSSES);
        return isBig ? Math.max(2, Mth.floor(target.getBbWidth() / SPOT_WIDTH)) : 1;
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
        this.wasFalling = false;
        this.leapTicks = 0;
    }

    private void steerLeap(ToadEntity toad) {
        double verticalSpeed = toad.getDeltaMovement().y;
        toad.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        if (++this.leapTicks > 2 && toad.onGround()) {
            this.isFinished = this.exit != null;
            this.isLeaping = false;
            this.leapDelay = LEAP_DELAY;
            return;
        }

        if (this.wasFalling && verticalSpeed > 0.0 && ++this.bounces >= this.maxBounces && this.exit == null)
            this.exit = this.findExit(toad);
        this.wasFalling = verticalSpeed < 0.0;

        double ticks = this.exit == null ? this.getTicksToTarget(toad, verticalSpeed)
                : toad.getAirTicks(verticalSpeed, toad.getY() - this.exit.y);
        Vec3 offset = this.exit == null ? this.getOffsetToTarget(toad, ticks)
                : this.exit.subtract(toad.position()).multiply(1.0, 0.0, 1.0);
        Vec3 steering = offset.scale(1.0 / Math.max(2.0, ticks));

        if (steering.length() > MAX_AIR_SPEED)
            steering = steering.normalize().scale(MAX_AIR_SPEED);
        toad.setDeltaMovement(steering.x, verticalSpeed, steering.z);
        toad.hasImpulse = true;
    }

    private Vec3 findExit(ToadEntity toad) {
        double angle = toad.getRandom().nextDouble() * Math.PI * 2.0;
        double distance = this.target.getBbWidth() / 2.0 + HOP_OFF_DISTANCE;

        return this.target.position().add(Math.cos(angle) * distance, 0.0, Math.sin(angle) * distance);
    }

    private double getTicksToTarget(ToadEntity toad, double verticalSpeed) {
        return toad.getAirTicks(verticalSpeed, toad.getY() - this.target.getBoundingBox().maxY);
    }

    private Vec3 getOffsetToTarget(ToadEntity toad, double ticks) {
        Vec3 spotOffset = this.getSpotOffset();
        double x = this.target.getX() + (this.target.getX() - this.target.xo) * ticks + spotOffset.x;
        double z = this.target.getZ() + (this.target.getZ() - this.target.zo) * ticks + spotOffset.z;

        return new Vec3(x - toad.getX(), 0.0, z - toad.getZ());
    }

    private Vec3 getSpotOffset() {
        int maxStompers = StompHandler.getMaxStompers(this.target);
        if (maxStompers == 1)
            return Vec3.ZERO;

        double angle = Math.PI * 2.0 * this.spot / maxStompers;
        double radius = this.target.getBbWidth() * SPOT_RADIUS;
        return new Vec3(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
    }
}
