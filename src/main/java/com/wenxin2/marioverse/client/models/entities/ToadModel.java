package com.wenxin2.marioverse.client.models.entities;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.variants.ToadVariant;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ToadModel extends GeoModel<ToadEntity> {
    private static final String[] ARMOR_BONES = {"armorHead", "armorBody", "armorLeftArm", "armorRightArm"};

    public ToadModel() {
        super();
    }

    @Override
    public RenderType getRenderType(ToadEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getModelResource(ToadEntity animatable) {
        ResourceLocation model = this.getModelPath(animatable.getVariantData().model());
        return GeckoLibCache.getBakedModels().containsKey(model) ? model : this.getModelPath(ToadVariant.DEFAULT_MODEL);
    }

    @Override
    public ResourceLocation getTextureResource(ToadEntity animatable) {
        return animatable.getVariantData().assetId().withPath(path -> "textures/" + path + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(ToadEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "animations/entity/toad/toad.animation.json");
    }

    @Override
    public void setCustomAnimations(ToadEntity animatable, long instanceId, AnimationState<ToadEntity> animationState) {
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        float swing = Mth.cos(animationState.getLimbSwing() * 0.6662F) * animationState.getLimbSwingAmount();

        if (entityData != null && !animatable.hasPose(Pose.SLEEPING))
            this.addRotation("head", entityData.headPitch() * Mth.DEG_TO_RAD, entityData.netHeadYaw() * Mth.DEG_TO_RAD);

        if (!animatable.isSittingDown()) {
            this.addRotation("leftFoot", swing * 0.7F, 0.0F);
            this.addRotation("rightFoot", -swing * 0.7F, 0.0F);
        }

        if (HoldableEntity.getHeldEntity(animatable) == null) {
            this.addRotation("leftArm", -swing, 0.0F);
            this.addRotation("rightArm", swing, 0.0F);
        }

        for (String name : ARMOR_BONES)
            this.getBone(name).ifPresent(bone -> bone.setHidden(true));

        for (ToadEmotion emotion : ToadEmotion.VALUES)
            this.getBone(emotion.getBoneName()).ifPresent(bone -> bone.setHidden(emotion != animatable.getEmotion()));
    }

    private ResourceLocation getModelPath(ResourceLocation model) {
        return model.withPath(path -> "geo/" + path + ".geo.json");
    }

    private void addRotation(String name, float rotX, float rotY) {
        this.getBone(name).ifPresent(bone -> {
            bone.setRotX(bone.getRotX() + rotX);
            bone.setRotY(bone.getRotY() + rotY);
            bone.resetStateChanges();
        });
    }
}