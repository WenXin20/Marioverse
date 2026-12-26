package com.wenxin2.marioverse.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.client.models.entities.ToadModel;
import com.wenxin2.marioverse.client.renderers.entities.layers.ToadProfessionLayer;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.integration.create_compat.CreateCompat;
import com.wenxin2.marioverse.integration.create_compat.CreateHatRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractSkullBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

public class ToadRenderer extends GeoEntityRenderer<ToadEntity> {
    private static final String HELMET = "armorHead";
    private static final String RIGHT_ARM = "rightArm";
    private static final String LEFT_ARM = "leftArm";

    public ToadRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ToadModel());
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new ToadProfessionLayer(this));

        this.addRenderLayer(new ItemArmorGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getArmorItemForBone(GeoBone bone, ToadEntity animatable) {
                return bone.getName().equals(HELMET) ? this.helmetStack : null;
            }

            @NotNull
            @Override
            protected EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, ToadEntity animatable) {
                return EquipmentSlot.HEAD;
            }

            @NotNull
            @Override
            protected ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack, ToadEntity animatable, HumanoidModel<?> baseModel) {
                return baseModel.head;
            }
        });

        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, ToadEntity animatable) {
                return switch (bone.getName()) {
                    case HELMET -> {
                        ItemStack hat = animatable.getItemBySlot(EquipmentSlot.HEAD);
                        boolean isArmor = hat.getItem() instanceof ArmorItem
                                || (hat.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock);
                        yield isArmor ? null : hat;
                    }
                    case LEFT_ARM -> animatable.getOffhandItem();
                    case RIGHT_ARM -> animatable.getMainHandItem();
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
                if (!bone.getName().equals(HELMET)) {
                    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                    poseStack.translate(0.0F, 0.125F, -0.35F);
                } else {
                    poseStack.scale(0.95F, 0.85F, 0.95F);
                    poseStack.translate(0.0F, 0.45F, 0.0F);
                }
                super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
            }
        });

        this.addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void renderForBone(PoseStack poseStack, ToadEntity animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource,
                                      VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
                if (bone.getName().equals(HELMET) && CreateCompat.isLoaded())
                    CreateHatRenderer.render(poseStack, bufferSource, packedLight, animatable);
            }
        });
    }
}