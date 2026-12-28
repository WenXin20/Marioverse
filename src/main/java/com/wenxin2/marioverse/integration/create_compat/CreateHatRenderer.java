package com.wenxin2.marioverse.integration.create_compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.equipment.hats.CreateHatArmorLayer;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Vector3f;

public class CreateHatRenderer {
    private static final float CAP_HEIGHT = 12.0F;
    private static final float CAP_OVERLAP = 0.6F;
    private static final float CAP_WIDTH = 14.0F;
    private static final CreateHatArmorLayer<ToadEntity, CapModel> HAT_LAYER = new CreateHatArmorLayer<>(new CapParent());

    public static void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, ToadEntity toad,
                              float capPivotY, Vector3f capSize) {
        poseStack.pushPose();
        poseStack.translate(0.0F, (capPivotY - CAP_OVERLAP) / 16.0F, 0.0F);
        poseStack.scale(-capSize.x() / CAP_WIDTH, -capSize.y() / CAP_HEIGHT, capSize.z() / CAP_WIDTH);
        HAT_LAYER.render(poseStack, bufferSource, packedLight, toad, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        poseStack.popPose();
    }

    private static class CapParent implements RenderLayerParent<ToadEntity, CapModel> {
        private final CapModel model = new CapModel();

        @Override
        public CapModel getModel() {
            return this.model;
        }

        @Override
        public ResourceLocation getTextureLocation(ToadEntity toad) {
            return InventoryMenu.BLOCK_ATLAS;
        }
    }

    private static class CapModel extends HierarchicalModel<ToadEntity> {
        private final ModelPart root;

        private CapModel() {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create()
                    .addBox(-7.0F, -12.0F, -7.0F, 14.0F, 12.0F, 14.0F), PartPose.ZERO);
            this.root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        }

        @Override
        public ModelPart root() {
            return this.root;
        }

        @Override
        public void setupAnim(ToadEntity toad, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch) {}
    }
}