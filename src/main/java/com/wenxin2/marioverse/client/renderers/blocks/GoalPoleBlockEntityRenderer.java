package com.wenxin2.marioverse.client.renderers.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.blocks.GoalPoleBlock;
import com.wenxin2.marioverse.blocks.entities.GoalPoleBlockEntity;
import com.wenxin2.marioverse.client.models.blocks.GoalPoleBlockModel;
import com.wenxin2.marioverse.client.renderers.flags.FlagWave;
import com.wenxin2.marioverse.client.renderers.flags.WavingFlagRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class GoalPoleBlockEntityRenderer extends GeoBlockRenderer<GoalPoleBlockEntity> {
    private static final float FLAG_POLE_EDGE = -2.0F;

    public GoalPoleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new GoalPoleBlockModel());
    }

    @Override
    public void render(GoalPoleBlockEntity animatable, float partialTicks, PoseStack stack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState state = animatable.getBlockState();

        if (state.getValue(GoalPoleBlock.FLAG) && animatable.getLevel() != null) {
            int light = packedLight;
            if (GoalPoleBlockModel.usesAnimatedFlag(animatable)) {
                int blocksDown = Mth.floor(animatable.getFlagOffset(partialTicks) + 0.5F);
                if (blocksDown > 0)
                    light = LevelRenderer.getLightColor(animatable.getLevel(), animatable.getBlockPos().below(blocksDown));
            }
            super.render(animatable, partialTicks, stack, buffer, light, packedOverlay);
        }
    }

    @Override
    public void renderRecursively(PoseStack poseStack, GoalPoleBlockEntity animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick,
                                  int packedLight, int packedOverlay, int color) {
        FlagWave wave = bone.getName().equals(WavingFlagRenderer.FLAG_BONE) ? FlagWave.get(animatable) : null;

        if (wave == null)
            super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick,
                    packedLight, packedOverlay, color);
        else if (!isReRender)
            WavingFlagRenderer.render(poseStack, bone, wave, FLAG_POLE_EDGE, this.getTextureLocation(animatable), bufferSource,
                    packedLight, packedOverlay, color);
    }

    @Override
    public boolean shouldRenderOffScreen(GoalPoleBlockEntity animatable) {
        return animatable.getBlockState().getValue(GoalPoleBlock.FLAG);
    }

    @NotNull
    @Override
    public AABB getRenderBoundingBox(GoalPoleBlockEntity animatable) {
        BlockState state = animatable.getBlockState();

        if (state.getValue(GoalPoleBlock.FLAG))
            return new AABB(
                    animatable.getBlockPos().getX() - 1.0,
                    animatable.getBlockPos().getY() - 0.8 - animatable.getFlagMaxOffset(),
                    animatable.getBlockPos().getZ() - 1.0,
                    animatable.getBlockPos().getX() + 2.0,
                    animatable.getBlockPos().getY() + 1.0,
                    animatable.getBlockPos().getZ() + 2.0
            );
        else return new AABB(0, 0, 0, 0, 0, 0);
    }
}
