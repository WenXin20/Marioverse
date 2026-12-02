package com.wenxin2.marioverse.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.entities.HoldableEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class HeldEntityRendering {
    private HeldEntityRendering() {}

    public static <T extends Entity & HoldableEntity> void applyHoldTransform(PoseStack poseStack, T held, LivingEntity holder, float partialTick) {
        Vec3 offset = held.getHoldPosition(holder, partialTick).subtract(held.getPosition(partialTick));
        float holderYaw = HoldableEntity.getHolderYaw(holder, partialTick);

        poseStack.translate(offset.x, offset.y, offset.z);

        if (held.isHeldOverhead()) {
            if (held instanceof LivingEntity livingHeld)
                poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, livingHeld.yBodyRotO, livingHeld.yBodyRot) - holderYaw));
            return;
        }

        double centerY = held.getBbHeight() * 0.5;

        poseStack.translate(0.0, centerY, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(-holderYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(holder.getViewXRot(partialTick)));
        poseStack.mulPose(Axis.YP.rotationDegrees(holderYaw));
        poseStack.translate(0.0, -centerY, 0.0);
    }
}
