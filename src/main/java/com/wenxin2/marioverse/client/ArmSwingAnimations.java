package com.wenxin2.marioverse.client;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;

public class ArmSwingAnimations {
    private static final float ARM_DROOP = 70.0F * Mth.DEG_TO_RAD;
    private static final float BOW_ARM_YAW = 90.0F * Mth.DEG_TO_RAD;
    private static final float DRAW_ARM_YAW = 110.0F * Mth.DEG_TO_RAD;
    private static final float WALK_SWING_SCALE = 8.0F;

    public static HumanoidArm getSwingingArm(LivingEntity entity) {
        return entity.swingingArm == InteractionHand.OFF_HAND ? entity.getMainArm().getOpposite() : entity.getMainArm();
    }

    public static void swingArms(LivingEntity entity, @Nullable GeoBone leftArm, @Nullable GeoBone rightArm, @Nullable GeoBone leftLeg,
                                 @Nullable GeoBone rightLeg, float partialTick) {
        if (leftArm == null || rightArm == null || leftLeg == null || rightLeg == null)
            return;

        float age = entity.tickCount + partialTick;
        float bobX = Mth.sin(age * 0.067F) * 0.05F;
        float bobZ = Mth.cos(age * 0.09F) * 0.05F + 0.05F;

        ArmSwingAnimations.poseArm(rightArm, ArmSwingAnimations.getLegSwing(leftLeg) - bobX, 0.0F, bobZ);
        ArmSwingAnimations.poseArm(leftArm, ArmSwingAnimations.getLegSwing(rightLeg) + bobX, 0.0F, -bobZ);

        float attackTime = entity.getAttackAnim(partialTick);

        if (attackTime <= 0.0F)
            return;

        GeoBone arm = ArmSwingAnimations.getSwingingArm(entity) == HumanoidArm.LEFT ? leftArm : rightArm;
        float eased = 1.0F - attackTime;

        eased = 1.0F - eased * eased * eased * eased;
        arm.setRotX(arm.getRotX() + Mth.sin(eased * Mth.PI) * 1.2F + Mth.sin(attackTime * Mth.PI) * 0.525F);
        arm.setRotZ(arm.getRotZ() - Mth.sin(attackTime * Mth.PI) * 0.4F);
    }

    public static void swingSidewaysArms(LivingEntity entity, @Nullable GeoBone body, @Nullable GeoBone leftArm, @Nullable GeoBone rightArm,
                                         float partialTick) {
        if (leftArm == null || rightArm == null)
            return;

        float walkSwing = body == null ? 0.0F : (body.getRotY() - body.getInitialSnapshot().getRotY()) * WALK_SWING_SCALE;
        float attackSwing = Mth.sin(Mth.sqrt(entity.getAttackAnim(partialTick)) * Mth.PI) * 1.2F;
        float bob = Mth.sin((entity.tickCount + partialTick) * 0.067F) * 0.1F;
        HumanoidArm swingingArm = ArmSwingAnimations.getSwingingArm(entity);

        ArmSwingAnimations.poseArm(rightArm, 0.0F, walkSwing
                + (swingingArm == HumanoidArm.RIGHT ? attackSwing : 0.0F), -ARM_DROOP + bob);
        ArmSwingAnimations.poseArm(leftArm, 0.0F, walkSwing
                - (swingingArm == HumanoidArm.LEFT ? attackSwing : 0.0F), ARM_DROOP - bob);
    }

    public static void aimSidewaysBow(LivingEntity entity, HumanoidArm bowSide, @Nullable GeoBone leftArm, @Nullable GeoBone rightArm,
                                      float partialTick) {
        if (leftArm == null || rightArm == null)
            return;

        float bob = Mth.sin((entity.tickCount + partialTick) * 0.067F) * 0.05F;
        boolean leftBow = bowSide == HumanoidArm.LEFT;
        GeoBone bowArm = leftBow ? leftArm : rightArm;
        GeoBone drawArm = leftBow ? rightArm : leftArm;
        float side = leftBow ? -1.0F : 1.0F;

        ArmSwingAnimations.poseArm(bowArm, 0.0F, side * BOW_ARM_YAW, side * bob);
        ArmSwingAnimations.poseArm(drawArm, 0.0F, -side * DRAW_ARM_YAW, -side * bob);
    }

    public static void restArms(@Nullable GeoBone leftArm, @Nullable GeoBone rightArm) {
        if (leftArm == null || rightArm == null)
            return;

        ArmSwingAnimations.poseArm(leftArm, 0.0F, 0.0F, 0.0F);
        ArmSwingAnimations.poseArm(rightArm, 0.0F, 0.0F, 0.0F);
    }

    private static void poseArm(GeoBone arm, float rotX, float rotY, float rotZ) {
        BoneSnapshot rest = arm.getInitialSnapshot();

        arm.setRotX(rest.getRotX() + rotX);
        arm.setRotY(rest.getRotY() + rotY);
        arm.setRotZ(rest.getRotZ() + rotZ);
    }

    private static float getLegSwing(GeoBone leg) {
        return leg.getRotX() - leg.getInitialSnapshot().getRotX();
    }
}
