package com.wenxin2.marioverse.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

public class ShellArmPose {
    public static final EnumProxy<HumanoidModel.ArmPose> SHELL_HOLD = new EnumProxy<>(HumanoidModel.ArmPose.class,
            true, (IArmPoseTransformer) ShellArmPose::applyTransform);

    public static final EnumProxy<HumanoidModel.ArmPose> OVERHEAD_HOLD = new EnumProxy<>(HumanoidModel.ArmPose.class,
            true, (IArmPoseTransformer) ShellArmPose::applyOverheadTransform);

    public static HumanoidModel.ArmPose getShellHoldPose() {
        return SHELL_HOLD.getValue();
    }

    public static HumanoidModel.ArmPose getOverheadHoldPose() {
        return OVERHEAD_HOLD.getValue();
    }

    private static void applyTransform(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float armPitch = (float) -(Math.PI / 2) + 0.15F;
        float armSpread = 0.25F;

        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = armPitch;
            model.rightArm.yRot = model.head.yRot + armSpread;
            model.rightArm.zRot = 0.0F;
        } else {
            model.leftArm.xRot = armPitch;
            model.leftArm.yRot = model.head.yRot - armSpread;
            model.leftArm.zRot = 0.0F;
        }
    }

    private static void applyOverheadTransform(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        float armPitch = (float) -Math.PI + 0.1F;

        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = armPitch;
            model.rightArm.yRot = 0.0F;
            model.rightArm.zRot = -0.3F;
        } else {
            model.leftArm.xRot = armPitch;
            model.leftArm.yRot = 0.0F;
            model.leftArm.zRot = 0.3F;
        }
    }
}
