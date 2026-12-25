package com.wenxin2.marioverse.entities.ai.controls;

import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

public class ToadMoveControl extends MoveControl {
    private static final float ACCELERATION = 0.03F;
    private static final float DECELERATION = 0.08F;
    private static final float SHARP_TURN = 60.0F;
    private static final float TURN_SLOWDOWN = 0.5F;
    private static final float MAX_RUN_BOOST = 0.3F;
    private static final double RUN_SPEED = 0.6;
    private static final int RUN_BUILD_UP = 40;
    private float currentSpeed;
    private int runTicks;

    public ToadMoveControl(ToadEntity toad) {
        super(toad);
    }

    @Override
    public void tick() {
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
}