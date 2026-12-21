package com.wenxin2.marioverse.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.entities.HoldableEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class HeldEntityRendering {
    private HeldEntityRendering() {}

    public static <T extends Entity & HoldableEntity> void applyHoldTransform(PoseStack poseStack, T held, LivingEntity holder, float partialTick) {
        Vec3 holdPosition = HeldEntityRendering.isFirstPersonHolder(holder)
                ? HeldEntityRendering.getFirstPersonHoldPosition(held, holder, partialTick)
                : held.getHoldPosition(holder, partialTick);
        Vec3 offset = holdPosition.subtract(held.getPosition(partialTick));
        float holderYaw = HoldableEntity.getHolderYaw(holder, partialTick);

        poseStack.translate(offset.x, offset.y, offset.z);

        if (held.isHeldOverhead() && held instanceof LivingEntity livingHeld)
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, livingHeld.yBodyRotO, livingHeld.yBodyRot) - holderYaw));
    }

    private static boolean isFirstPersonHolder(LivingEntity holder) {
        Minecraft minecraft = Minecraft.getInstance();
        return holder == minecraft.getCameraEntity() && minecraft.options.getCameraType().isFirstPerson();
    }

    private static <T extends Entity & HoldableEntity> Vec3 getFirstPersonHoldPosition(T held, LivingEntity holder, float partialTick) {
        Vec3 cameraPosition = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

        if (held.isHeldOverhead())
            return held.getHoldPosition(holder, partialTick).add(cameraPosition.subtract(holder.getEyePosition(partialTick)));

        float pitch = holder.getViewXRot(partialTick);
        float yaw = HoldableEntity.getHolderYaw(holder, partialTick);
        Vec3 forward = Vec3.directionFromRotation(pitch, yaw);
        Vec3 up = Vec3.directionFromRotation(pitch - 90.0F, yaw);
        double distance = holder.getBbWidth() * 0.5 + held.getBbWidth() * 0.5 + 0.35;

        return cameraPosition.add(forward.scale(distance)).subtract(up.scale(0.45 + held.getBbHeight() * 0.5));
    }
}
