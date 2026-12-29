package com.wenxin2.marioverse.client.renderers.entities.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.client.renderers.entities.ToadRenderer;
import com.wenxin2.marioverse.data.MobProfession;
import com.wenxin2.marioverse.entities.ToadEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerProfession;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ToadProfessionLayer extends GeoRenderLayer<ToadEntity> {
    private static final String[] LEVELS = {"stone", "iron", "gold", "emerald", "diamond"};
    private final Map<VillagerProfession, Optional<ResourceLocation>> professionTextures = new HashMap<>();

    public ToadProfessionLayer(ToadRenderer renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, ToadEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource,
                       VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (animatable.isInvisible() || !animatable.showsProfession())
            return;

        boolean showsLevel = animatable.getProfessionData().map(MobProfession::showsLevel)
                .orElse(animatable.getVillagerData().getProfession() != VillagerProfession.NITWIT);

        this.getProfessionTexture(animatable).ifPresent(texture -> this.renderTexture(texture, poseStack, animatable,
                bakedModel, bufferSource, partialTick, packedLight, packedOverlay));

        if (showsLevel) {
            int level = Mth.clamp(animatable.getVillagerData().getLevel(), 1, LEVELS.length);
            ResourceLocation badge = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID,
                    "textures/entity/toad/profession_level/" + LEVELS[level - 1] + ".png");

            this.renderTexture(badge, poseStack, animatable, bakedModel, bufferSource, partialTick, packedLight, packedOverlay);
        }
    }

    public Optional<ResourceLocation> getProfessionTexture(ToadEntity toad) {
        Optional<ResourceLocation> asset = toad.getProfessionData().flatMap(MobProfession::assetId);
        if (asset.isPresent())
            return asset.map(id -> id.withPath(path -> "textures/" + path + ".png"));

        return this.professionTextures.computeIfAbsent(toad.getVillagerData().getProfession(), key -> {
            ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(key);
            String namespace = id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE) ? Marioverse.MOD_ID : id.getNamespace();
            ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(namespace,
                    "textures/entity/toad/profession/" + id.getPath() + "_toad.png");

            return Minecraft.getInstance().getResourceManager().getResource(texture).map(resource -> texture);
        });
    }

    private void renderTexture(ResourceLocation texture, PoseStack poseStack, ToadEntity animatable, BakedGeoModel bakedModel,
                               MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        RenderType layerType = RenderType.entityCutoutNoCull(texture);

        this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, layerType,
                bufferSource.getBuffer(layerType), partialTick, packedLight, packedOverlay, 0xFFFFFFFF);
    }
}