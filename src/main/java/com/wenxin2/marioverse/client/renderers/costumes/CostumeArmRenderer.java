package com.wenxin2.marioverse.client.renderers.costumes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.items.BaseCostumeItem;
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
    private static boolean renderingArm;

    public static boolean renderArm(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                    AbstractClientPlayer player, HumanoidArm side) {
        if (CostumeArmRenderer.renderingArm)
            return false;

        CostumeArmRenderer.renderingArm = true;

        try {
            CostumeArmRenderer.renderArmWithCostume(poseStack, bufferSource, packedLight, player, side);
        } finally {
            CostumeArmRenderer.renderingArm = false;
        }
        return true;
    }

    private static void renderArmWithCostume(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                             AbstractClientPlayer player, HumanoidArm side) {
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();

        if (side == HumanoidArm.RIGHT)
            renderer.renderRightHand(poseStack, bufferSource, packedLight, player);
        else renderer.renderLeftHand(poseStack, bufferSource, packedLight, player);

        List<ItemStack> costumes = CostumeArmRenderer.getChestCostumes(player);

        if (costumes.isEmpty())
            return;

        ModelPart arm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);

        model.setAllVisible(false);
        arm.visible = true;

        for (ItemStack stack : costumes) {
            HumanoidModel<?> armorModel = GeoRenderProvider.of(stack).getGeoArmorRenderer(player, stack, EquipmentSlot.CHEST, model);

            if (!(armorModel instanceof GeoArmorRenderer<?> armorRenderer))
                continue;

            armorRenderer.prepForRender(player, stack, EquipmentSlot.CHEST, model, bufferSource, partialTick, 0.0F, 0.0F, 0.0F, 0.0F);
            armorRenderer.applyBoneVisibilityByPart(EquipmentSlot.CHEST, arm, model);
            armorRenderer.renderToBuffer(poseStack, null, packedLight, OverlayTexture.NO_OVERLAY, Color.WHITE.argbInt());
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
