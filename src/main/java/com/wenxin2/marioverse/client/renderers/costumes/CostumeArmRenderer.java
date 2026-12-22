package com.wenxin2.marioverse.client.renderers.costumes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.client.renderers.EntityEffectBufferSource;
import com.wenxin2.marioverse.client.renderers.SuperStarGlowRenderer;
import com.wenxin2.marioverse.items.BaseCostumeItem;
import com.wenxin2.marioverse.utils.ResizeState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.Color;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class CostumeArmRenderer {
    private static final float ARM_X = 5.0F / 16.0F;
    private static final float HAND_Y = 12.0F / 16.0F;
    private static final float SCALE_DAMPING = 0.4F;
    private static boolean renderingArm;

    public static boolean renderArm(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                    AbstractClientPlayer player, HumanoidArm side) {
        return CostumeArmRenderer.renderArm(poseStack, bufferSource, packedLight, player, side, Float.MAX_VALUE);
    }

    public static boolean renderArm(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                    AbstractClientPlayer player, HumanoidArm side, float maxScale) {
        if (CostumeArmRenderer.renderingArm)
            return false;

        CostumeArmRenderer.renderingArm = true;

        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
        MultiBufferSource effectSource = EntityEffectBufferSource.wrap(player, bufferSource, partialTick);

        boolean capturingGlow = EntityEffectBufferSource.hasSuperStarEffect(player) && SuperStarGlowRenderer.beginHandCapture();

        float armX = side == HumanoidArm.RIGHT ? -ARM_X : ARM_X;
        float widthScale = Math.min(maxScale, (float) Math.pow(ResizeState.getWidth(player, partialTick), SCALE_DAMPING));
        float heightScale = Math.min(maxScale, (float) Math.pow(ResizeState.getHeight(player, partialTick), SCALE_DAMPING));

        poseStack.pushPose();
        poseStack.translate(armX, HAND_Y, 0.0F);
        poseStack.scale(widthScale, heightScale, widthScale);
        poseStack.translate(-armX, -HAND_Y, 0.0F);

        try {
            CostumeArmRenderer.renderArmWithCostume(poseStack, effectSource, packedLight, player, side, partialTick);
        } finally {
            poseStack.popPose();
            CostumeArmRenderer.renderingArm = false;

            if (effectSource instanceof EntityEffectBufferSource effectBuffer)
                effectBuffer.flush(player, poseStack);
            if (capturingGlow)
                SuperStarGlowRenderer.endHandCapture(partialTick);
        }
        return true;
    }

    private static void renderArmWithCostume(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                             AbstractClientPlayer player, HumanoidArm side, float partialTick) {
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();

        if (side == HumanoidArm.RIGHT)
            renderer.renderRightHand(poseStack, bufferSource, packedLight, player);
        else renderer.renderLeftHand(poseStack, bufferSource, packedLight, player);
        model.young = player.isBaby();

        List<ItemStack> costumes = CostumeArmRenderer.getChestCostumes(player);

        if (costumes.isEmpty())
            return;

        ModelPart arm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;

        model.setAllVisible(false);
        arm.visible = true;

        for (ItemStack stack : costumes) {
            HumanoidModel<?> armorModel = GeoRenderProvider.of(stack).getGeoArmorRenderer(player, stack, EquipmentSlot.CHEST, model);

            if (!(armorModel instanceof GeoArmorRenderer<?> armorRenderer))
                continue;

            List<ModelPart> rendererParts = List.of(armorModel.head, armorModel.hat, armorModel.body, armorModel.rightArm,
                    armorModel.leftArm, armorModel.rightLeg, armorModel.leftLeg);
            boolean[] rendererVisibility = new boolean[rendererParts.size()];

            for (int i = 0; i < rendererParts.size(); i++)
                rendererVisibility[i] = rendererParts.get(i).visible;

            armorRenderer.prepForRender(player, stack, EquipmentSlot.CHEST, model, bufferSource, partialTick, 0.0F, 0.0F, 0.0F, 0.0F);
            armorRenderer.applyBoneVisibilityByPart(EquipmentSlot.CHEST, arm, model);
            (side == HumanoidArm.RIGHT ? armorModel.rightArm : armorModel.leftArm).visible = true;
            armorRenderer.renderToBuffer(poseStack, null, packedLight, OverlayTexture.NO_OVERLAY, Color.WHITE.argbInt());

            for (int i = 0; i < rendererParts.size(); i++)
                rendererParts.get(i).visible = rendererVisibility[i];
        }

        model.setAllVisible(true);
    }

    private static List<ItemStack> getChestCostumes(AbstractClientPlayer player) {
        List<ItemStack> costumes = new ArrayList<>();
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);

        if (CostumeArmRenderer.isChestCostume(chest))
            costumes.add(chest);

        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            for (ICurioStacksHandler handler : inventory.getCurios().values()) {
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack stack = handler.getCosmeticStacks().getStackInSlot(i);

                    if (stack.isEmpty() && handler.getRenders().get(i))
                        stack = handler.getStacks().getStackInSlot(i);
                    if (CostumeArmRenderer.isChestCostume(stack))
                        costumes.add(stack);
                }
            }
        });
        return costumes;
    }

    private static boolean isChestCostume(ItemStack stack) {
        return stack.getItem() instanceof BaseCostumeItem costume && costume instanceof GeoItem
                && costume.getType() == ArmorItem.Type.CHESTPLATE && GeoRenderProvider.of(stack) != null;
    }
}
