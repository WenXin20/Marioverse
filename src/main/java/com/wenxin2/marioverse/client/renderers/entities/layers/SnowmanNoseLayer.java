package com.wenxin2.marioverse.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.client.renderers.entities.SnowmanRenderer;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class SnowmanNoseLayer extends GeoRenderLayer<SnowmanEntity> {
    private static final Map<Item, Optional<ResourceLocation>> TEXTURES = new HashMap<>();
    private static final float TEXTURE_SIZE = 112.0F;
    private static final float[] APPLE_UV = {40.0F, 2.0F, 8.0F, 4.0F};
    private static final float[] CARROT_UV = {49.0F, 0.0F, 12.0F, 6.0F};

    public SnowmanNoseLayer(SnowmanRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, SnowmanEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource,
                       VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        ItemStack nose = animatable.getNose();
        String bone = SnowmanNoseLayer.getBone(nose);

        if (bone == null)
            return;

        SnowmanRenderer renderer = (SnowmanRenderer) this.getRenderer();
        ResourceLocation texture = SnowmanNose.byItem(nose) == SnowmanNose.NONE ? SnowmanNoseLayer.getTexture(nose) : null;

        renderer.setRenderOnlyBone(bone);

        if (texture != null) {
            RenderType textureType = RenderType.entityCutoutNoCull(texture);

            renderer.reRender(bakedModel, poseStack, bufferSource, animatable, textureType,
                    new NoseUvConsumer(bufferSource.getBuffer(textureType), SnowmanNose.isAppleNose(nose) ? APPLE_UV : CARROT_UV),
                    partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
        }

        if (nose.hasFoil()) {
            RenderType glintType = RenderType.glint();

            renderer.reRender(bakedModel, poseStack, bufferSource, animatable, glintType,
                    bufferSource.getBuffer(glintType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
        renderer.setRenderOnlyBone(null);
    }

    @Nullable
    public static String getBone(ItemStack stack) {
        SnowmanNose nose = SnowmanNose.byItem(stack);

        if (nose != SnowmanNose.NONE)
            return nose.getBone();
        if (stack.isEmpty() || SnowmanNoseLayer.getTexture(stack) == null)
            return null;
        return SnowmanNose.isAppleNose(stack) ? SnowmanNose.APPLE.getBone() : SnowmanNose.CARROT.getBone();
    }

    @Nullable
    public static ResourceLocation getTexture(ItemStack stack) {
        return SnowmanNoseLayer.TEXTURES.computeIfAbsent(stack.getItem(), item -> {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID,
                    "textures/entity/snowman/nose/" + id.getNamespace() + "/" + id.getPath() + ".png");

            return Minecraft.getInstance().getResourceManager().getResource(texture).map(resource -> texture);
        }).orElse(null);
    }

    public static void clearTextures() {
        SnowmanNoseLayer.TEXTURES.clear();
    }

    private record NoseUvConsumer(VertexConsumer delegate, float[] uv) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.delegate.setColor(red, green, blue, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.delegate.setUv((u * TEXTURE_SIZE - this.uv[0]) / this.uv[2], (v * TEXTURE_SIZE - this.uv[1]) / this.uv[3]);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            this.delegate.setNormal(normalX, normalY, normalZ);
            return this;
        }
    }
}
