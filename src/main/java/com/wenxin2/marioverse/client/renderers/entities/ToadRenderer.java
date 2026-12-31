package com.wenxin2.marioverse.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.client.models.entities.ToadModel;
import com.wenxin2.marioverse.client.renderers.TaperedArmorBufferSource;
import com.wenxin2.marioverse.client.renderers.entities.layers.ToadProfessionLayer;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.integration.create_compat.CreateCompat;
import com.wenxin2.marioverse.integration.create_compat.CreateHatRenderer;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

public class ToadRenderer extends GeoEntityRenderer<ToadEntity> {
    private static final String ARMOR_BODY = "armorBody";
    private static final String ARMOR_LEFT_ARM = "armorLeftArm";
    private static final String ARMOR_RIGHT_ARM = "armorRightArm";
    private static final String FACE = "face";
    private static final String HELMET = "armorHead";
    private static final String LEFT_ARM = "leftArm";
    private static final String LEFT_BOOT = "leftArmorBoot";
    private static final String RIGHT_ARM = "rightArm";
    private static final String RIGHT_BOOT = "rightArmorBoot";
    private static final String TORSO = "torso";
    private static final float BOOTS_OUTER_EDGE = 4.0F;
    private static final float BOOTS_SIZE = 5.8F;
    private static final float GECKOLIB_BOOTS_SIZE = 4.5F;
    private static final float HELD_ITEM_SCALE = 0.65F;
    private static final float LEG_LENGTH = 12.0F;

    public ToadRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ToadModel());
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new ToadProfessionLayer(this));
        this.addArmorLayer(EquipmentSlot.HEAD, toad -> toad.getItemBySlot(EquipmentSlot.HEAD));
        this.addArmorLayer(EquipmentSlot.HEAD, toad -> toad.getCurio(ToadEntity.HAT_SLOT));
        this.addArmorLayer(EquipmentSlot.CHEST, toad -> toad.getItemBySlot(EquipmentSlot.CHEST));
        this.addArmorLayer(EquipmentSlot.CHEST, toad -> toad.getCurio(ToadEntity.SHIRT_SLOT));
        this.addArmorLayer(EquipmentSlot.CHEST, toad -> toad.getCurio(ToadEntity.NECKLACE_SLOT));
        this.addArmorLayer(EquipmentSlot.FEET, toad -> toad.getItemBySlot(EquipmentSlot.FEET));

        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, ToadEntity animatable) {
                return switch (bone.getName()) {
                    case FACE, HELMET -> {
                        ItemStack hat = animatable.getItemBySlot(EquipmentSlot.HEAD);
                        boolean isArmor = hat.getItem() instanceof ArmorItem || ToadRenderer.isMobHead(hat);
                        yield isArmor || !bone.getName().equals(ToadRenderer.getHatBone(hat)) ? null : hat;
                    }
                    case LEFT_ARM -> ToadRenderer.this.getHandItem(animatable, true);
                    case RIGHT_ARM -> ToadRenderer.this.getHandItem(animatable, false);
                    default -> null;
                };
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, ToadEntity animatable) {
                return switch (bone.getName()) {
                    case LEFT_ARM -> ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                    case RIGHT_ARM -> ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                    default -> ItemDisplayContext.HEAD;
                };
            }

            @Override
            protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, ToadEntity animatable,
                                              MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
                if (bone.getName().equals(FACE)) {
                    ToadRenderer.scaleToBone(poseStack, bone, 8.0F, 6.0F);
                    poseStack.translate(0.0F, 0.166F, 0.0F);
                    poseStack.scale(0.578F, 0.481F, 0.578F);
                    super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
                    return;
                }

                if (bone.getName().equals(HELMET)) {
                    ToadRenderer.scaleToBone(poseStack, bone, 14.0F, 12.0F);
                    poseStack.scale(0.95F, 0.85F, 0.95F);
                    poseStack.translate(0.0F, 0.45F, 0.0F);
                    super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
                    return;
                }

                poseStack.mulPose(new Quaternionf().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX()).invert());
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                poseStack.translate(0.0F, 0.0625F, -ToadRenderer.getCubeSize(bone).y() / 16.0F);
                poseStack.scale(HELD_ITEM_SCALE, HELD_ITEM_SCALE, HELD_ITEM_SCALE);
                Minecraft.getInstance().getItemRenderer().renderStatic(animatable, stack,
                        this.getTransformTypeForStack(bone, stack, animatable), bone.getName().equals(LEFT_ARM),
                        poseStack, bufferSource, animatable.level(), packedLight, packedOverlay, animatable.getId());
            }
        });

        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void renderForBone(PoseStack poseStack, ToadEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource,
                                      VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                if (bone.getName().equals(HELMET) && CreateCompat.isLoaded())
                    CreateHatRenderer.render(poseStack, bufferSource, packedLight, animatable, bone.getPivotY(), ToadRenderer.getCubeSize(bone));
                if (!bone.getName().equals(TORSO) || !ConfigRegistry.RENDER_ONE_UP_CHARM.get())
                    return;

                ItemStack charm = animatable.getCurio(ToadEntity.CHARM_SLOT);
                if (!charm.is(ItemRegistry.ONE_UP_MUSHROOM.get()))
                    return;

                boolean isCovered = !animatable.getCurio(ToadEntity.SHIRT_SLOT).isEmpty()
                        || !animatable.getCurio(ToadEntity.NECKLACE_SLOT).isEmpty()
                        || !animatable.getItemBySlot(EquipmentSlot.CHEST).isEmpty();

                poseStack.pushPose();
                poseStack.translate(-0.13F, 0.32F, isCovered ? -0.33F : -0.28F);
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
                poseStack.scale(0.25F, 0.25F, 0.45F);
                Minecraft.getInstance().getItemRenderer().renderStatic(charm, ItemDisplayContext.NONE, packedLight,
                        OverlayTexture.NO_OVERLAY, poseStack, bufferSource, animatable.level(), animatable.getId());
                poseStack.popPose();
            }
        });
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, ToadEntity animatable, BakedGeoModel model,
                                    boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        float scale = animatable.usesSmallModel() ? animatable.getAgeScale() : 1.0F;
        super.scaleModelForRender(widthScale * scale, heightScale * scale, poseStack, animatable, model, isReRender, partialTick,
                packedLight, packedOverlay);
    }

    @Override
    protected float getShadowRadius(ToadEntity animatable) {
        return super.getShadowRadius(animatable) * animatable.getAgeScale();
    }

    private void addArmorLayer(EquipmentSlot armorSlot, Function<ToadEntity, ItemStack> armor) {
        this.addRenderLayer(new ItemArmorGeoLayer<>(this) {
            @Override
            public void renderForBone(PoseStack poseStack, ToadEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource,
                                      VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                if (!bone.getName().equals(ARMOR_BODY)) {
                    super.renderForBone(poseStack, animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
                    return;
                }

                try (TaperedArmorBufferSource armorBuffer = new TaperedArmorBufferSource(bufferSource, poseStack.last())) {
                    super.renderForBone(poseStack, animatable, bone, renderType, armorBuffer, buffer, partialTick, packedLight, packedOverlay);
                }
            }

            @Nullable
            @Override
            protected ItemStack getArmorItemForBone(GeoBone bone, ToadEntity animatable) {
                EquipmentSlot boneSlot = switch (bone.getName()) {
                    case FACE, HELMET -> EquipmentSlot.HEAD;
                    case ARMOR_BODY, ARMOR_LEFT_ARM, ARMOR_RIGHT_ARM -> EquipmentSlot.CHEST;
                    case LEFT_BOOT, RIGHT_BOOT -> EquipmentSlot.FEET;
                    default -> null;
                };

                if (boneSlot != armorSlot)
                    return null;

                ItemStack stack = armor.apply(animatable);
                boolean isWrongBone = boneSlot == EquipmentSlot.HEAD && !bone.getName().equals(ToadRenderer.getHatBone(stack));
                return isWrongBone ? null : stack;
            }

            @NotNull
            @Override
            protected EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, ToadEntity animatable) {
                return armorSlot;
            }

            @NotNull
            @Override
            protected ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack, ToadEntity animatable, HumanoidModel<?> baseModel) {
                return switch (bone.getName()) {
                    case ARMOR_BODY -> baseModel.body;
                    case ARMOR_LEFT_ARM -> baseModel.leftArm;
                    case ARMOR_RIGHT_ARM -> baseModel.rightArm;
                    case LEFT_BOOT -> baseModel.leftLeg;
                    case RIGHT_BOOT -> baseModel.rightLeg;
                    default -> baseModel.head;
                };
            }

            @Override
            protected void prepModelPartForRender(PoseStack poseStack, GeoBone bone, ModelPart sourcePart) {
                if (armorSlot == EquipmentSlot.FEET) {
                    ToadRenderer.fitBoots(poseStack, bone, sourcePart, this.bootsStack.getItem() instanceof GeoItem);
                    return;
                }

                if (bone.getName().equals(ARMOR_LEFT_ARM) || bone.getName().equals(ARMOR_RIGHT_ARM))
                    poseStack.translate(Math.signum(bone.getPivotX()) * 0.03125F, 0.0625F, 0.0F);
                super.prepModelPartForRender(poseStack, bone, sourcePart);
            }

            @Override
            protected void renderSkullAsArmor(PoseStack poseStack, GeoBone bone, ItemStack stack, AbstractSkullBlock skullBlock,
                                              MultiBufferSource bufferSource, int packedLight) {
                poseStack.pushPose();
                ToadRenderer.scaleToBone(poseStack, bone, 8.0F, 6.0F);
                poseStack.translate(0.0F, 0.049F, 0.0F);
                poseStack.scale(0.974F, 0.811F, 0.974F);
                super.renderSkullAsArmor(poseStack, bone, stack, skullBlock, bufferSource, packedLight);
                poseStack.popPose();
            }
        });
    }

    private ItemStack getHandItem(ToadEntity toad, boolean isLeftArm) {
        ItemStack mainHand = toad.getMainHandItem();
        ItemStack offhand = toad.getOffhandItem();

        if (!(this.getGeoModel() instanceof ToadModel model) || !model.hasStaff(toad))
            return isLeftArm ? offhand : mainHand;
        if (model.isStaffInLeftHand(toad) == isLeftArm)
            return ItemStack.EMPTY;
        return mainHand.isEmpty() ? offhand : mainHand;
    }

    private static boolean isMobHead(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock;
    }

    private static String getHatBone(ItemStack stack) {
        return stack.is(TagRegistry.HALLOWEEN_MASKS) || ToadRenderer.isMobHead(stack) ? FACE : HELMET;
    }

    private static void fitBoots(PoseStack poseStack, GeoBone bone, ModelPart leg, boolean isGeoItem) {
        Vector3f size = ToadRenderer.getInflatedCubeSize(bone);
        float bootsSize = isGeoItem ? GECKOLIB_BOOTS_SIZE : BOOTS_SIZE;
        float width = size.x() / bootsSize;
        float depth = size.z() / bootsSize;
        float height = isGeoItem ? 0.75F : 0.6F;
        float centerX = Math.signum(bone.getPivotX()) * (BOOTS_OUTER_EDGE - ToadRenderer.getCubeSize(bone).x() / 2.0F);

        leg.setPos(-centerX / width, -LEG_LENGTH, bone.getPivotZ() / depth);
        leg.setRotation(0.0F, 0.0F, 0.0F);
        poseStack.scale(width, height, depth);
    }

    private static Vector3f getCubeSize(GeoBone bone) {
        return bone.getCubes().isEmpty() ? new Vector3f(6.0F) : bone.getCubes().getFirst().size().toVector3f();
    }

    private static Vector3f getInflatedCubeSize(GeoBone bone) {
        float inflate = bone.getCubes().isEmpty() ? 0.0F : (float) bone.getCubes().getFirst().inflate() * 16.0F;
        return ToadRenderer.getCubeSize(bone).add(inflate * 2.0F, inflate * 2.0F, inflate * 2.0F);
    }

    private static void scaleToBone(PoseStack poseStack, GeoBone bone, float width, float height) {
        Vector3f size = ToadRenderer.getCubeSize(bone);
        poseStack.scale(size.x() / width, size.y() / height, size.z() / width);
    }
}