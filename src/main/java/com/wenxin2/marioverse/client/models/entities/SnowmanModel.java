package com.wenxin2.marioverse.client.models.entities;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.SnowmanBodyEntity;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.entities.SnowmanLargeBodyEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class SnowmanModel extends GeoModel<SnowmanEntity> {
    private static final ResourceLocation HEAD = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "geo/entity/snowman/snowman.geo.json");
    private static final ResourceLocation BODY = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "geo/entity/snowman/snowman_body.geo.json");
    private static final ResourceLocation LARGE_BODY = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "geo/entity/snowman/snowman_large_body.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "textures/entity/snowman/snowman.png");
    private static final ResourceLocation ANIMATION = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "animations/entity/snowman/snowman.animation.json");

    @Override
    public RenderType getRenderType(SnowmanEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getModelResource(SnowmanEntity animatable) {
        if (animatable instanceof SnowmanLargeBodyEntity)
            return LARGE_BODY;
        if (animatable instanceof SnowmanBodyEntity)
            return BODY;
        return HEAD;
    }

    @Override
    public ResourceLocation getTextureResource(SnowmanEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SnowmanEntity animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(SnowmanEntity animatable, long instanceId, AnimationState<SnowmanEntity> animationState) {
        if (animatable instanceof SnowmanBodyEntity) {
            this.swingArms(animatable, animationState.getPartialTick());
            return;
        }

        GeoBone head = this.getAnimationProcessor().getBone("bipedBody");
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

        if (head != null && entityData != null) {
            head.setRotX(entityData.headPitch() * Mth.DEG_TO_RAD);
            head.setRotY(entityData.netHeadYaw() * Mth.DEG_TO_RAD);
        }
    }

    private void swingArms(SnowmanEntity animatable, float partialTick) {
        GeoBone leftArm = this.getAnimationProcessor().getBone("leftArm");
        GeoBone rightArm = this.getAnimationProcessor().getBone("rightArm");

        if (leftArm == null || rightArm == null)
            return;

        SnowmanEntity bottom = animatable.getBottomSegment();
        float walkSwing = Mth.cos(bottom.walkAnimation.position(partialTick) * 0.6662F) * bottom.walkAnimation.speed(partialTick) * 0.7F;
        float attackSwing = Mth.sin(Mth.sqrt(animatable.getAttackAnim(partialTick)) * Mth.PI) * 1.2F;
        HumanoidArm swingingArm = animatable.swingingArm == InteractionHand.OFF_HAND
                ? animatable.getMainArm().getOpposite() : animatable.getMainArm();

        rightArm.setRotY(walkSwing + (swingingArm == HumanoidArm.RIGHT ? attackSwing : 0.0F));
        leftArm.setRotY(walkSwing - (swingingArm == HumanoidArm.LEFT ? attackSwing : 0.0F));
    }
}