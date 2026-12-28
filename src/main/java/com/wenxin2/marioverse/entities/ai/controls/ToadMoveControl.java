package com.wenxin2.marioverse.entities.ai.controls;

import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.ai.navigation.ToadNodeEvaluator;
import com.wenxin2.marioverse.registries.SoundRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ToadMoveControl extends MoveControl {
    private static final float ACCELERATION = 0.03F;
    private static final float DECELERATION = 0.08F;
    private static final float SHARP_TURN = 60.0F;
    private static final float TURN_SLOWDOWN = 0.5F;
    private static final float MAX_RUN_BOOST = 0.3F;
    private static final double RUN_SPEED = 0.6;
    private static final double JUMP_CLEARANCE = 1.25;
    private static final double MAX_AIR_SPEED = 0.5;
    private static final int RUN_BUILD_UP = 40;
    private static final int MAX_JUMP_TICKS = 60;
    private final ToadEntity toad;
    @Nullable private Vec3 landing;
    private float currentSpeed;
    private int jumpTicks;
    private int runTicks;

    public ToadMoveControl(ToadEntity toad) {
        super(toad);
        this.toad = toad;
    }

    @Override
    public void tick() {
        if (this.isJumping()) {
            this.tickJump();
            return;
        }

        float oldYaw = this.mob.getYRot();
        super.tick();

        if (this.mob.zza <= 0.0F) {
            this.currentSpeed = Math.max(0.0F, this.currentSpeed - DECELERATION);
            this.runTicks = 0;
            return;
        }

        if (Math.abs(Mth.wrapDegrees(this.mob.getYRot() - oldYaw)) > SHARP_TURN) {
            this.currentSpeed *= TURN_SLOWDOWN;
            this.runTicks = 0;
        }

        this.runTicks = this.speedModifier >= RUN_SPEED ? Math.min(this.runTicks + 1, RUN_BUILD_UP) : 0;
        float runBoost = 1.0F + MAX_RUN_BOOST * this.runTicks / RUN_BUILD_UP;
        float targetSpeed = (float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)) * runBoost;

        this.currentSpeed = Mth.approach(this.currentSpeed, targetSpeed, ACCELERATION);
        this.mob.setSpeed(this.currentSpeed);
    }

    public boolean isJumping() {
        return this.landing != null;
    }

    public boolean jumpTo(Vec3 takeoff, Vec3 landing) {
        double height = this.getCrossingHeight(takeoff, landing);
        if (height < 0.0)
            return false;

        this.landing = landing;
        this.jumpTicks = 0;
        this.toad.jump(height + JUMP_CLEARANCE);
        this.toad.playSound(SoundRegistry.MOB_JUMP.get(), 0.5F, 0.9F + this.toad.getRandom().nextFloat() * 0.2F);
        return true;
    }

    private double getCrossingHeight(Vec3 takeoff, Vec3 landing) {
        AABB crossing = this.mob.getDimensions(this.mob.getPose()).makeBoundingBox(takeoff.x, this.mob.getY(), takeoff.z)
                .expandTowards(landing.x - takeoff.x, 0.5, landing.z - takeoff.z);

        for (double height = Math.max(0.0, landing.y - this.mob.getY()); height <= ToadNodeEvaluator.MAX_CLIMB + 0.5; height += 0.5) {
            if (this.mob.level().noCollision(this.mob, crossing.move(0.0, height + 0.01, 0.0)))
                return height;
        }
        return -1.0;
    }

    private void tickJump() {
        this.jumpTicks++;
        this.operation = Operation.WAIT;
        this.mob.setSpeed(0.0F);

        if ((this.jumpTicks > 2 && this.mob.onGround()) || this.jumpTicks > MAX_JUMP_TICKS
                || this.mob.isInWaterOrBubble() || this.mob.isPassenger() || this.mob.isSleeping()) {
            this.landing = null;
            return;
        }

        Vec3 motion = this.mob.getDeltaMovement();
        Vec3 offset = this.landing.subtract(this.mob.position()).multiply(1.0, 0.0, 1.0);
        double speed = Math.min(offset.length() / Math.max(1.0, this.toad.getAirTicks(motion.y, this.mob.getY() - this.landing.y) * 0.8), MAX_AIR_SPEED);
        Vec3 steering = offset.normalize().scale(speed);

        if (offset.length() > 0.1)
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), (float) (Mth.atan2(offset.z, offset.x) * Mth.RAD_TO_DEG) - 90.0F, 30.0F));
        this.mob.setDeltaMovement(steering.x, motion.y, steering.z);
        this.mob.hasImpulse = true;
    }
}