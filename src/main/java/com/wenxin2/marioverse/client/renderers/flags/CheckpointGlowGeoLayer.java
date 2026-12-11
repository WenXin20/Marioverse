package com.wenxin2.marioverse.client.renderers.flags;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.blocks.CheckpointFlagBlock;
import com.wenxin2.marioverse.blocks.entities.CheckpointFlagBlockEntity;
import com.wenxin2.marioverse.blocks.states.TripleBlockStates;
import com.wenxin2.marioverse.client.renderers.PaintingRippleRenderer;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtil;

@OnlyIn(Dist.CLIENT)
public class CheckpointGlowGeoLayer extends GeoRenderLayer<CheckpointFlagBlockEntity> {
    public static final String GLOW_BONE = "glow";
    private static final float TILT = 15.0F * Mth.DEG_TO_RAD;
    private static final float SHADER_HEIGHT = 12.0F;
    private static final float TEXTURE_HEIGHT = 7.0F;
    private static final float BOTTOM_EDGE = 4.0F;
    private static final float POSITION_PRECISION = 4096.0F;
    private static final int HEIGHT_PRECISION = 1024;
    private static final float COLOR_U = 4.5F / 48.0F;
    private static final float COLOR_V = 47.5F / 48.0F;
    private static final float MIN_U = 1.5F / 48.0F;
    private static final float MAX_U = 8.5F / 48.0F;
    private static final float MIN_V = 41.01F / 48.0F;
    private static final float MAX_V = 47.99F / 48.0F;
    private static final int[][] CORNERS = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

    public CheckpointGlowGeoLayer(GeoRenderer<CheckpointFlagBlockEntity> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, CheckpointFlagBlockEntity animatable, BakedGeoModel bakedModel, @Nullable RenderType renderType,
                       MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (animatable.getBlockState().getValue(CheckpointFlagBlock.TRIPLE_PART) != TripleBlockStates.BOTTOM)
            return;

        RenderType glowType = CheckpointGlowGeoLayer.getGlowType(this.getTextureResource(animatable));
        int alpha = CheckpointGlowGeoLayer.usesShader()
                ? Math.round(ConfigRegistry.CHECKPOINT_FLAG_GLOW_STRENGTH.get().floatValue() * 127.5F) : 255;
        this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowType, bufferSource.getBuffer(glowType),
                partialTick, LightTexture.FULL_BRIGHT, packedOverlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
    }

    public static RenderType getGlowType(ResourceLocation texture) {
        ResourceLocation glowTexture = AutoGlowingTexture.getEmissiveResource(texture);
        return CheckpointGlowGeoLayer.usesShader() ? FlagRenderTypes.checkpointGlow(glowTexture)
                : RenderType.entityTranslucentEmissive(glowTexture, false);
    }

    public static void renderPanels(PoseStack poseStack, GeoBone glow, VertexConsumer buffer, BlockPos pos,
                                    int packedLight, int packedOverlay, int color) {
        boolean useShader = CheckpointGlowGeoLayer.usesShader();
        float height = useShader ? SHADER_HEIGHT : TEXTURE_HEIGHT;
        float topEdge = (BOTTOM_EDGE + height * Mth.sin(TILT)) / 16.0F;
        float topY = height * Mth.cos(TILT) / 16.0F;
        int seed = (int) Math.floorMod(Mth.getSeed(pos), 1024L);

        poseStack.pushPose();
        RenderUtil.prepMatrixForBone(poseStack, glow);
        PoseStack.Pose pose = poseStack.last();

        for (int side = 0; side < CORNERS.length; side++) {
            int[] start = CORNERS[side];
            int[] end = CORNERS[(side + 1) % CORNERS.length];

            for (int vertex = 0; vertex < 4; vertex++) {
                int[] corner = vertex == 0 || vertex == 3 ? start : end;
                boolean top = vertex >= 2;
                float edge = top ? topEdge : BOTTOM_EDGE / 16.0F;
                float x = corner[0] * edge;
                float z = corner[1] * edge;

                buffer.addVertex(pose, x, top ? topY : 0.0F, z).setColor(color);
                if (useShader)
                    buffer.setUv(COLOR_U, COLOR_V).setUv1(Math.round(x * POSITION_PRECISION), Math.round(z * POSITION_PRECISION))
                            .setUv2(top ? HEIGHT_PRECISION : 0, seed);
                else buffer.setUv(corner == start ? MIN_U : MAX_U, top ? MIN_V : MAX_V).setOverlay(packedOverlay).setLight(packedLight);
                buffer.setNormal(pose, 0.0F, 1.0F, 0.0F);
            }
        }
        poseStack.popPose();
    }

    private static boolean usesShader() {
        return ConfigRegistry.CHECKPOINT_FLAG_GLOW.get() && FlagRenderTypes.checkpointGlowShader != null
                && !PaintingRippleRenderer.isShaderPackInUse();
    }
}
