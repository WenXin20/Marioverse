package com.wenxin2.marioverse.client.models.entities;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class ToadModel extends GeoModel<ToadEntity> {
    private static final float HOLD_ANGLE = 1.2F;
    private static final float SLEEPING_HEAD_ANGLE = -20.0F * Mth.DEG_TO_RAD;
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
        String model = animatable.isSpecialVariant() ? animatable.getToadVariant() : "toad";

        return ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "geo/entity/toad/" + model + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ToadEntity animatable) {
        String variant = animatable.getToadVariant();

        if (variant.equals(ToadVariants.NORMAL))
            variant = ToadVariants.RED;

        String texture = animatable.isSpecialVariant() ? variant : variant + "_toad";
        return ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "textures/entity/toad/" + texture + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(ToadEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "animations/entity/toad/toad.animation.json");
    }

    @Override
    public void setCustomAnimations(ToadEntity animatable, long instanceId, AnimationState<ToadEntity> animationState) {
        EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
        float swing = Mth.cos(animationState.getLimbSwing() * 0.6662F) * animationState.getLimbSwingAmount();
        boolean isHolding = HoldableEntity.getHeldEntity(animatable) != null;

        if (animatable.hasPose(Pose.SLEEPING))
            this.addRotation("head", SLEEPING_HEAD_ANGLE, 0.0F);
        else if (entityData != null)
            this.addRotation("head", entityData.headPitch() * Mth.DEG_TO_RAD, entityData.netHeadYaw() * Mth.DEG_TO_RAD);

        this.addRotation("leftLeg", swing * 0.7F, 0.0F);
        this.addRotation("rightLeg", -swing * 0.7F, 0.0F);
        this.addRotation("leftArm", isHolding ? HOLD_ANGLE : -swing, 0.0F);
        this.addRotation("rightArm", isHolding ? HOLD_ANGLE : swing, 0.0F);

        for (String name : ARMOR_BONES)
            this.getBone(name).ifPresent(bone -> bone.setHidden(true));

        this.getBone("hat").ifPresent(bone -> bone.setHidden(!animatable.getItemBySlot(EquipmentSlot.HEAD).isEmpty()));

        for (ToadEmotion emotion : ToadEmotion.VALUES)
            this.getBone(emotion.getBoneName()).ifPresent(bone -> bone.setHidden(emotion != animatable.getEmotion()));
    }

    private void addRotation(String name, float rotX, float rotY) {
        this.getBone(name).ifPresent(bone -> {
            bone.setRotX(bone.getRotX() + rotX);
            bone.setRotY(bone.getRotY() + rotY);
            bone.resetStateChanges();
        });
    }
}