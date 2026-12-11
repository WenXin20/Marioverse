package com.wenxin2.marioverse.client.renderers.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.blocks.CheckpointFlagBlock;
import com.wenxin2.marioverse.blocks.entities.CheckpointFlagBlockEntity;
import com.wenxin2.marioverse.blocks.states.TripleBlockStates;
import com.wenxin2.marioverse.client.models.blocks.CheckpointFlagBlockModel;
import com.wenxin2.marioverse.client.renderers.flags.CheckpointGlowGeoLayer;
import com.wenxin2.marioverse.client.renderers.flags.FlagWave;
import com.wenxin2.marioverse.client.renderers.flags.WavingFlagRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class CheckpointFlagBlockEntityRenderer extends GeoBlockRenderer<CheckpointFlagBlockEntity> {
    private static final float FLAG_POLE_EDGE = -1.0F;

    public CheckpointFlagBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new CheckpointFlagBlockModel());
        addRenderLayer(new AutoGlowingGeoLayer<>(this){
            @Override
            protected @Nullable RenderType getRenderType(CheckpointFlagBlockEntity animatable, @Nullable MultiBufferSource bufferSource) {
                BlockState state = animatable.getBlockState();

                if (state.getValue(CheckpointFlagBlock.TRIPLE_PART) == TripleBlockStates.BOTTOM)
                    return super.getRenderType(animatable, bufferSource);
                else return null;
            }
        });
        addRenderLayer(new CheckpointGlowGeoLayer(this));
    }

    @Override
    public void render(CheckpointFlagBlockEntity animatable, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 center = Vec3.atBottomCenterOf(animatable.getBlockPos());
        Vec3 cameraPos = camera.getPosition();

        if (!camera.isDetached() && Math.abs(cameraPos.x - center.x) < 0.025 && Math.abs(cameraPos.z - center.z) < 0.025
                && cameraPos.y >= center.y && cameraPos.y < center.y + 3)
            return;
        super.render(animatable, partialTick, poseStack, bufferSource, packedLight, packedOverlay);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, CheckpointFlagBlockEntity animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
                                  int packedLight, int packedOverlay, int color) {
        if (bone.getName().equals(CheckpointGlowGeoLayer.GLOW_BONE)) {
            if (isReRender && renderType == CheckpointGlowGeoLayer.getGlowType(this.getTextureLocation(animatable)))
                CheckpointGlowGeoLayer.renderPanels(poseStack, bone, buffer, animatable.getBlockPos(),
                        packedLight, packedOverlay, color);
            return;
        }

        FlagWave wave = bone.getName().equals(WavingFlagRenderer.FLAG_BONE) ? FlagWave.get(animatable) : null;

        if (wave == null)
            super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick,
                    packedLight, packedOverlay, color);
        else if (!isReRender)
            WavingFlagRenderer.render(poseStack, bone, wave, FLAG_POLE_EDGE, this.getTextureLocation(animatable), bufferSource,
                    packedLight, packedOverlay, color);
    }

    @Nullable
    @Override
    public RenderType getRenderType(CheckpointFlagBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        BlockState state = animatable.getBlockState();

        if (state.getValue(CheckpointFlagBlock.TRIPLE_PART) == TripleBlockStates.BOTTOM)
            return super.getRenderType(animatable, texture, bufferSource, partialTick);
        else return null;
    }

    @NotNull
    @Override
    public AABB getRenderBoundingBox(CheckpointFlagBlockEntity animatable) {

        if (animatable.getBlockState().getValue(CheckpointFlagBlock.TRIPLE_PART) == TripleBlockStates.BOTTOM) {
            return new AABB(
                    animatable.getBlockPos().getX() - 1.0,
                    animatable.getBlockPos().getY(),
                    animatable.getBlockPos().getZ() - 1.0,
                    animatable.getBlockPos().getX() + 2.0,
                    animatable.getBlockPos().getY() + 2.5,
                    animatable.getBlockPos().getZ() + 2.0

            );
        } else return new AABB(0, 0, 0, 0, 0, 0);
    }
}
