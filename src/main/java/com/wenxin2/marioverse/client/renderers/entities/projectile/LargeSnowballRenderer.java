package com.wenxin2.marioverse.client.renderers.entities.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.client.models.entities.projectiles.LargeSnowballModel;
import com.wenxin2.marioverse.client.renderers.entities.HeldEntityRendering;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.projectiles.LargeSnowballProjectile;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LargeSnowballRenderer extends GeoEntityRenderer<LargeSnowballProjectile> {
    public LargeSnowballRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new LargeSnowballModel());
    }

    @Override
    public void render(LargeSnowballProjectile entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        LivingEntity holder = entity.getHolder();
        float size = entity.getSize();

        poseStack.pushPose();

        if (holder != null)
            HeldEntityRendering.applyHoldTransform(poseStack, entity, holder, partialTick);

        poseStack.scale(size, size, size);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    @Override
    public void preRender(PoseStack poseStack, LargeSnowballProjectile animatable, BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay, int colour) {
        this.model.getBone("root").ifPresent(root -> {
            LivingEntity holder = animatable.getHolder();
            float yaw = holder != null ? -HoldableEntity.getHolderYaw(holder, partialTick) * Mth.DEG_TO_RAD
                    : Mth.lerp(partialTick, animatable.prevVisualYaw, animatable.visualYaw);

            root.setRotY(yaw);
            root.setRotX(-Mth.lerp(partialTick, animatable.prevRoll, animatable.roll));
            root.setRotZ(0.0F);
        });

        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}
