package com.wenxin2.marioverse.client.renderers.entities;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.client.models.entities.SnowmanModel;
import com.wenxin2.marioverse.client.renderers.entities.layers.SnowmanNoseLayer;
import com.wenxin2.marioverse.client.renderers.entities.layers.SnowmanScarfLayer;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.neoforged.neoforge.client.ClientHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.ItemArmorGeoLayer;

public class SnowmanRenderer extends GeoEntityRenderer<SnowmanEntity> {
    public static final String SCARF = "scarf";
    private static final String HEAD = "head";
    private static final String HELMET = "armorBipedHead";
    private static final String LEFT_HAND = "leftHand";
    private static final String NOSE = "carrot_nose";
    private static final String RIGHT_HAND = "rightHand";
    private static final float BLOCK_OFFSET = 0.4F;
    private static final float BLOCK_SCALE = 0.9375F;
    private static final float APPLE_ITEM_OFFSET = 1.0F / 16.0F;
    private static final float APPLE_ITEM_SCALE = 0.375F;
    private static final float CARROT_ITEM_OFFSET = 2.0F / 16.0F;
    private static final float CARROT_ITEM_SCALE = 0.3125F;
    private boolean hideHead;
    @Nullable private String renderOnlyBone;

    public SnowmanRenderer(EntityRendererProvider.Context context) {
        super(context, new SnowmanModel());
        this.shadowRadius = 0.5F;

        this.addRenderLayer(new ItemArmorGeoLayer<>(this) {
            @Nullable private ModelPart hat;

            @Nullable
            @Override
            protected ItemStack getArmorItemForBone(GeoBone bone, SnowmanEntity animatable) {
                return switch (bone.getName()) {
                    case HELMET -> animatable.getItemBySlot(EquipmentSlot.HEAD);
                    default -> null;
                };
            }

            @NotNull
            @Override
            protected EquipmentSlot getEquipmentSlotForBone(GeoBone bone, ItemStack stack, SnowmanEntity animatable) {
                return switch (bone.getName()) {
                    case HELMET -> EquipmentSlot.HEAD;
                    default -> super.getEquipmentSlotForBone(bone, stack, animatable);
                };
            }

            @NotNull
            @Override
            protected ModelPart getModelPartForBone(GeoBone bone, EquipmentSlot slot, ItemStack stack, SnowmanEntity animatable, HumanoidModel<?> baseModel) {
                return switch (bone.getName()) {
                    case HELMET -> {
                        this.hat = baseModel.hat;
                        yield baseModel.head;
                    }
                    default -> super.getModelPartForBone(bone, slot, stack, animatable, baseModel);
                };
            }

            @Override
            protected <I extends Item & GeoItem> void renderVanillaArmorPiece(PoseStack poseStack, SnowmanEntity animatable, GeoBone bone,
                                                                             EquipmentSlot slot, ItemStack armorStack, ModelPart modelPart,
                                                                             MultiBufferSource bufferSource, float partialTick, int packedLight,
                                                                             int packedOverlay) {
                super.renderVanillaArmorPiece(poseStack, animatable, bone, slot, armorStack, modelPart, bufferSource, partialTick, packedLight,
                        packedOverlay);

                if (!bone.getName().equals(HELMET) || this.hat == null)
                    return;

                this.hat.copyFrom(modelPart);
                this.hat.visible = true;
                super.renderVanillaArmorPiece(poseStack, animatable, bone, slot, armorStack, this.hat, bufferSource, partialTick, packedLight,
                        packedOverlay);
            }

            @Override
            protected void renderSkullAsArmor(PoseStack poseStack, GeoBone bone, ItemStack stack, AbstractSkullBlock skullBlock,
                                              MultiBufferSource bufferSource, int packedLight) {
                poseStack.scale(1.35F, 1.35F, 1.35F);
                super.renderSkullAsArmor(poseStack, bone, stack, skullBlock, bufferSource, packedLight);
            }

            @Override
            protected VertexConsumer getVanillaArmorBuffer(MultiBufferSource bufferSource, SnowmanEntity animatable, ItemStack stack,
                                                           EquipmentSlot slot, GeoBone bone, @Nullable ArmorMaterial.Layer layer,
                                                           int packedLight, int packedOverlay, boolean forGlint) {
                if (forGlint || layer == null)
                    return super.getVanillaArmorBuffer(bufferSource, animatable, stack, slot, bone, layer, packedLight, packedOverlay, forGlint);
                return bufferSource.getBuffer(RenderType.armorCutoutNoCull(ClientHooks.getArmorTexture(animatable, stack, layer,
                        slot == EquipmentSlot.LEGS, slot)));
            }
        });

        this.addRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Nullable
            @Override
            protected ItemStack getStackForBone(GeoBone bone, SnowmanEntity animatable) {
                return switch (bone.getName()) {
                    case HELMET -> {
                        ItemStack headItem = animatable.getItemBySlot(EquipmentSlot.HEAD);

                        if (!(headItem.getItem() instanceof ArmorItem)
                                && !(headItem.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof SkullBlock))
                            yield headItem;
                        yield ItemStack.EMPTY;
                    }
                    case LEFT_HAND -> animatable.isLeftHanded() ? animatable.getMainHandItem() : animatable.getOffhandItem();
                    case NOSE -> animatable.hasNose() && SnowmanNoseLayer.getBone(animatable.getNose()) == null ? animatable.getNose() : null;
                    case RIGHT_HAND -> animatable.isLeftHanded() ? animatable.getOffhandItem() : animatable.getMainHandItem();
                    default -> null;
                };
            }

            @Override
            protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, SnowmanEntity animatable) {
                return switch (bone.getName()) {
                    case HELMET -> ItemDisplayContext.HEAD;
                    case LEFT_HAND -> ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                    case RIGHT_HAND -> ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                    default -> ItemDisplayContext.NONE;
                };
            }

            @Override
            protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, SnowmanEntity animatable,
                                              MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
                if (bone.getName().equals(HELMET)) {
                    if (stack.getItem() instanceof BlockItem) {
                        poseStack.scale(BLOCK_SCALE, BLOCK_SCALE, BLOCK_SCALE);
                        poseStack.translate(0.0F, BLOCK_OFFSET, 0.0F);
                    } else poseStack.translate(0.0F, 0.2F, 0.0F);
                    super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
                    return;
                }

                if (bone.getName().equals(NOSE)) {
                    SnowmanRenderer.transformItemNose(poseStack, SnowmanNose.isAppleNose(stack));
                    Minecraft.getInstance().getItemRenderer().renderStatic(animatable, stack, ItemDisplayContext.NONE, false, poseStack,
                            bufferSource, animatable.level(), packedLight, packedOverlay, animatable.getId());
                    return;
                }

                boolean leftHand = bone.getName().equals(LEFT_HAND);

                poseStack.mulPose(Axis.ZP.rotationDegrees(leftHand ? -90.0F : 90.0F));

                if (stack.getItem() instanceof ShieldItem)
                    poseStack.translate(0.0F, -5.0F / 16.0F, 0.0F);
                poseStack.mulPose(Axis.XP.rotationDegrees(stack.getItem() instanceof ShieldItem ? -90.0F : -72.0F));
                poseStack.translate((leftHand ? -1.0F : 1.0F) / 16.0F, 0.125F, 0.0F);
                Minecraft.getInstance().getItemRenderer().renderStatic(animatable, stack, this.getTransformTypeForStack(bone, stack, animatable),
                        leftHand, poseStack, bufferSource, animatable.level(), packedLight, packedOverlay, animatable.getId());
            }
        });

        this.addRenderLayer(new SnowmanScarfLayer(this));
        this.addRenderLayer(new SnowmanNoseLayer(this));
    }

    @Override
    public void preRender(PoseStack poseStack, SnowmanEntity animatable, BakedGeoModel model, @Nullable MultiBufferSource bufferSource,
                          @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        int faceCount = animatable.getFaceCount();
        String noseBone = SnowmanNoseLayer.getBone(animatable.getNose());
        boolean modelledNose = SnowmanNose.byItem(animatable.getNose()) != SnowmanNose.NONE;

        this.hideHead = animatable.getItemBySlot(EquipmentSlot.HEAD).is(TagRegistry.SNOWMAN_HIDES_HEAD);
        SnowmanRenderer.setBoneVisible(model, "face", !this.hideHead);
        SnowmanRenderer.setBoneVisible(model, "noses", !this.hideHead);
        SnowmanRenderer.setBoneVisible(model, "no_eyes", faceCount == 0);
        SnowmanRenderer.setBoneVisible(model, "eye_1", faceCount == 1);
        SnowmanRenderer.setBoneVisible(model, "eye_2", faceCount == 2);
        SnowmanRenderer.setBoneVisible(model, "expressions", animatable.hasFullFace());

        for (SnowmanExpression expression : SnowmanExpression.values())
            SnowmanRenderer.setBoneVisible(model, expression.getSerializedName(), expression == animatable.getExpression());

        for (SnowmanNose type : SnowmanNose.values())
            SnowmanRenderer.setBoneVisible(model, type.getBone(), false);
        if (noseBone != null)
            SnowmanRenderer.setBoneVisible(model, noseBone, modelledNose || noseBone.equals(this.renderOnlyBone));
        SnowmanRenderer.setBoneVisible(model, "leftArm", animatable.hasLeftArm());
        SnowmanRenderer.setBoneVisible(model, "rightArm", animatable.hasRightArm());
        SnowmanRenderer.setBoneVisible(model, SCARF, SCARF.equals(this.renderOnlyBone));

        for (int i = 1; i <= SnowmanBlockEntity.MAX_BUTTONS; i++)
            SnowmanRenderer.setBoneVisible(model, "buttons_" + i, animatable.getButtonCount() == i);
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }

    @Override
    public void renderCubesOfBone(PoseStack poseStack, GeoBone bone, VertexConsumer buffer, int packedLight, int packedOverlay, int colour) {
        if (this.renderOnlyBone != null && !bone.getName().equals(this.renderOnlyBone) || this.hideHead && bone.getName().equals(HEAD))
            return;
        super.renderCubesOfBone(poseStack, bone, buffer, packedLight, packedOverlay, colour);
    }

    @Override
    public boolean shouldShowName(SnowmanEntity animatable) {
        return StackedNameplate.shouldShowName(this.entityRenderDispatcher, animatable, animatable.getEntireStack(),
                () -> super.shouldShowName(animatable));
    }

    @Override
    protected float getDeathMaxRotation(SnowmanEntity animatable) {
        return 0.0F;
    }

    public void setRenderOnlyBone(@Nullable String renderOnlyBone) {
        this.renderOnlyBone = renderOnlyBone;
    }

    private static void setBoneVisible(BakedGeoModel model, String name, boolean visible) {
        model.getBone(name).ifPresent(bone -> bone.setHidden(!visible));
    }

    private static void transformItemNose(PoseStack poseStack, boolean apple) {
        if (apple) {
            poseStack.translate(0.0F, 0.0F, -APPLE_ITEM_OFFSET);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
            poseStack.scale(APPLE_ITEM_SCALE, APPLE_ITEM_SCALE, APPLE_ITEM_SCALE);
            return;
        }

        poseStack.translate(0.0F, 0.0F, -CARROT_ITEM_OFFSET);
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.scale(CARROT_ITEM_SCALE, CARROT_ITEM_SCALE, CARROT_ITEM_SCALE);
    }
}