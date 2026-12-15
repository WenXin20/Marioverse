package com.wenxin2.marioverse.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.client.renderers.ArmorDecalRenderType;
import com.wenxin2.marioverse.client.renderers.entities.SnowmanRenderer;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.items.ScarfItem;
import com.wenxin2.marioverse.registries.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.component.DyedItemColor;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class SnowmanScarfLayer extends GeoRenderLayer<SnowmanEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "textures/entity/snowman/snowman_scarf.png");
    private static final float[] SCARF_U = {56.0F / 112.0F, 70.0F / 112.0F, 84.0F / 112.0F, 98.0F / 112.0F, 1.0F};
    private static final float[] SCARF_V = {25.0F / 112.0F, 39.0F / 112.0F, 53.0F / 112.0F};
    private static final float[] TRIM_U = {31.0F / 64.0F, 17.0F / 64.0F, 31.0F / 64.0F, 17.0F / 64.0F, 31.0F / 64.0F};
    private static final float[] TRIM_V = {6.0F / 32.0F, 20.0F / 32.0F, 34.0F / 32.0F};

    public SnowmanScarfLayer(SnowmanRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, SnowmanEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource,
                       VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        ItemStack scarf = animatable.getItemBySlot(EquipmentSlot.CHEST);

        if (!scarf.is(ItemRegistry.SCARF) || bakedModel.getBone(SnowmanRenderer.SCARF).isEmpty())
            return;

        SnowmanRenderer renderer = (SnowmanRenderer) this.getRenderer();
        RenderType scarfType = RenderType.armorCutoutNoCull(TEXTURE);
        int colour = FastColor.ARGB32.opaque(DyedItemColor.getOrDefault(scarf, ScarfItem.DEFAULT_DYE_COLOR));

        renderer.setRenderOnlyBone(SnowmanRenderer.SCARF);
        renderer.reRender(bakedModel, poseStack, bufferSource, animatable, scarfType,
                bufferSource.getBuffer(scarfType), partialTick, packedLight, packedOverlay, colour);

        ArmorTrim trim = scarf.get(DataComponents.TRIM);

        if (trim != null && scarf.getItem() instanceof ArmorItem armorItem) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager()
                    .getAtlas(Sheets.ARMOR_TRIMS_SHEET).getSprite(trim.outerTexture(armorItem.getMaterial()));
            RenderType trimType = ArmorDecalRenderType.armorDecal(sprite.atlasLocation());

            renderer.reRender(bakedModel, poseStack, bufferSource, animatable, trimType,
                    new TrimUvConsumer(sprite.wrap(bufferSource.getBuffer(trimType))), partialTick, packedLight,
                    OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }

        if (scarf.hasFoil()) {
            RenderType glintType = RenderType.armorEntityGlint();

            renderer.reRender(bakedModel, poseStack, bufferSource, animatable, glintType,
                    bufferSource.getBuffer(glintType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        }
        renderer.setRenderOnlyBone(null);
    }

    private static float remap(float value, float[] from, float[] to) {
        for (int i = 1; i < from.length; i++) {
            if (value <= from[i] || i == from.length - 1)
                return Mth.lerp(Mth.clamp(Mth.inverseLerp(value, from[i - 1], from[i]), 0.0F, 1.0F), to[i - 1], to[i]);
        }
        return value;
    }

    private record TrimUvConsumer(VertexConsumer delegate) implements VertexConsumer {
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
            this.delegate.setUv(SnowmanScarfLayer.remap(u, SCARF_U, TRIM_U), SnowmanScarfLayer.remap(v, SCARF_V, TRIM_V));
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