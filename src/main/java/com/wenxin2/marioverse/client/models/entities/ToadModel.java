package com.wenxin2.marioverse.client.models.entities;

import com.wenxin2.marioverse.Marioverse;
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
import software.bernie.geckolib.loading.math.MolangQueries;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ToadModel extends GeoModel<ToadEntity> {
    private static final ResourceLocation ANIMATIONS = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "animations/entity/toad/toad.animation.json");
    private static final ResourceLocation BABY_ANIMATIONS = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "animations/entity/toad/baby_toad.animation.json");
    private static final String PACIFIER = "pacifier";
    private static final String[] ARMOR_BONES = {"armorHead", "armorBody", "armorLeftArm", "armorRightArm"};

    public ToadModel() {
        super();
        MolangQueries.<ToadEntity>setActorVariable("query.limb_swing",
                actor -> actor.animationState().getLimbSwing());
        MolangQueries.<ToadEntity>setActorVariable("query.limb_swing_amount",
                actor -> actor.animationState().getLimbSwingAmount());
    }

    @Override
    public RenderType getRenderType(ToadEntity animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getModelResource(ToadEntity animatable) {
        ResourceLocation model = this.getModelPath(animatable.getVariantData().getModel(animatable.isBaby()));
        return GeckoLibCache.getBakedModels().containsKey(model) ? model : this.getModelPath(ToadVariant.DEFAULT_MODEL);
    }

    @Override
    public ResourceLocation getTextureResource(ToadEntity animatable) {
        return animatable.getVariantData().getAssetId(animatable.isBaby()).withPath(path -> "textures/" + path + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(ToadEntity animatable) {
        boolean usesBabyModel = animatable.isBaby() && !animatable.usesSmallModel();
        return usesBabyModel ? BABY_ANIMATIONS : ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(ToadEntity animatable, long instanceId, AnimationState<ToadEntity> animationState) {
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        String face = animatable.getEmotion().getBoneName();
        String shownFace = this.getBone(face).isPresent() ? face : ToadEmotion.NEUTRAL.getBoneName();

        if (entityData != null && !animatable.hasPose(Pose.SLEEPING) && !animatable.isHeldByParent())
            this.addRotation("head", entityData.headPitch() * Mth.DEG_TO_RAD, entityData.netHeadYaw() * Mth.DEG_TO_RAD);

        for (String name : ARMOR_BONES)
            this.getBone(name).ifPresent(bone -> bone.setHidden(true));

        for (ToadEmotion emotion : ToadEmotion.VALUES)
            this.getBone(emotion.getBoneName()).ifPresent(bone -> bone.setHidden(!emotion.getBoneName().equals(shownFace)));

        this.getBone(PACIFIER).ifPresent(bone -> bone.setHidden(!animatable.showsPacifier()));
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