package com.wenxin2.marioverse.entities;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class ShellSpin {
    private static final float SPIN_PER_BLOCK = 1.1F;
    private static final float MAX_SPIN_SPEED = 0.9F;
    private static final float MIN_SPIN_SPEED = 0.35F;
    private static final float SPIN_UP = 0.12F;
    private static final float STOP_DISTANCE = 9.0F;
    private static final float SETTLE_SPEED = 0.12F;
    private float prevSpin;
    private float spin;
    private float spinSpeed;
    private float settleTarget;
    private boolean settling;

    public void tick(Entity entity, boolean spinning) {
        this.prevSpin = this.spin;

        if (spinning) {
            float travelled = (float) Mth.length(entity.getX() - entity.xo, entity.getZ() - entity.zo);
            float target = Mth.clamp(travelled * SPIN_PER_BLOCK, MIN_SPIN_SPEED, MAX_SPIN_SPEED);

            this.settling = false;
            this.spinSpeed = Mth.approach(this.spinSpeed, target, SPIN_UP);
            this.spin += this.spinSpeed;

            if (this.spin > Mth.TWO_PI) {
                this.spin -= Mth.TWO_PI;
                this.prevSpin -= Mth.TWO_PI;
            }
            return;
        }

        if (!this.settling && this.spinSpeed > 0.0F) {
            this.settleTarget = Math.round((this.spin + this.spinSpeed * STOP_DISTANCE) / Mth.TWO_PI) * Mth.TWO_PI;
            this.settling = true;
            this.spinSpeed = 0.0F;
        }

        if (!this.settling)
            return;

        this.spin += (this.settleTarget - this.spin) * SETTLE_SPEED;

        if (Math.abs(this.settleTarget - this.spin) < 0.001F) {
            this.prevSpin -= this.settleTarget;
            this.spin = 0.0F;
            this.settling = false;
        }
    }

    public float getSpin(float partialTick) {
        return Mth.lerp(partialTick, this.prevSpin, this.spin);
    }
}
