package com.wenxin2.marioverse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.utils.ResizeState;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class EntityScaleTransforms {
    public static void apply(LivingEntity entity, PoseStack poseStack, float partialTick,
                             Predicate<PoseStack> pipeRotations, Consumer<PoseStack> entityRotations) {
        float height = ResizeState.getHeight(entity, partialTick);
        float width = ResizeState.getWidth(entity, partialTick);

        if (height == 1.0F && width == 1.0F) {
            if (!pipeRotations.test(poseStack))
                entityRotations.accept(poseStack);
            return;
        }

        PoseStack rotationStack = new PoseStack();
        boolean inPipe = pipeRotations.test(rotationStack);
        if (!inPipe)
            entityRotations.accept(rotationStack);

        Matrix4f transform = new Matrix4f(rotationStack.last().pose());
        if (!inPipe && !EntityScaleTransforms.hasScaledOffset(entity)) {
            Vector3f offset = transform.getTranslation(new Vector3f());
            transform.setTranslation(offset.x * width, offset.y * height, offset.z * width);
        }

        poseStack.mulPose(transform);
        poseStack.scale(width, height, width);
    }

    private static boolean hasScaledOffset(LivingEntity entity) {
        return entity instanceof Player || entity instanceof Drowned || LivingEntityRenderer.isEntityUpsideDown(entity);
    }
}
