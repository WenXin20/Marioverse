package com.wenxin2.marioverse.integration.xaero_compat;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.client.renderers.entities.layers.ToadProfessionLayer;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtil;
import xaero.hud.minimap.radar.icon.creator.RadarIconCreator;
import xaero.hud.minimap.radar.icon.definition.form.model.RadarIconModelForm;
import xaero.hud.minimap.radar.icon.definition.form.model.config.RadarIconModelConfig;

public class GeoIconRenderer {
    private static final float BABY_SCALE = 0.7F;
    private static final float BLOCK_SIZE = 32.0F;
    private static final float ICON_CENTER = 32.0F;
    private static final float ICON_DEPTH = -250.0F;
    private static final String ARMOR_PREFIX = "armor";
    private static final String EXCLUDE_PREFIX = "!";
    private static final String GLOWMASK_SUFFIX = "_glowmask.png";
    private static final String PACIFIER = "pacifier";

    public static boolean canRender(EntityRenderer<?> renderer, Entity entity, RadarIconCreator.Parameters parameters) {
        return renderer instanceof GeoEntityRenderer<?> && parameters.form instanceof RadarIconModelForm
                && BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals(Marioverse.MOD_ID);
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity & GeoAnimatable> boolean render(GuiGraphics guiGraphics, EntityRenderer<?> entityRenderer, Entity entity,
                                                                    RadarIconCreator.Parameters parameters) {
        GeoEntityRenderer<T> renderer = (GeoEntityRenderer<T>) entityRenderer;
        T animatable = (T) entity;
        RadarIconModelConfig formConfig = ((RadarIconModelForm) parameters.form).getConfig();
        RadarIconModelConfig config = formConfig != null ? formConfig : parameters.defaultModelConfig;
        IconParts icon = new IconParts(config, entity);
        boolean allParts = icon.names.stream().allMatch(part -> part.startsWith(EXCLUDE_PREFIX));

        GeoModel<T> geoModel = renderer.getGeoModel();
        BakedGeoModel model = geoModel.getBakedModel(geoModel.getModelResource(animatable, renderer));
        PoseStack modelPose = new PoseStack();

        modelPose.mulPose(Axis.YP.rotationDegrees(config.rotationY));
        modelPose.mulPose(Axis.XP.rotationDegrees(config.rotationX));
        modelPose.mulPose(Axis.ZP.rotationDegrees(config.rotationZ));
        for (GeoBone bone : model.topLevelBones())
            GeoIconRenderer.collectBone(modelPose, bone, icon, allParts);

        if (icon.backFaces.isEmpty() && icon.frontFaces.isEmpty())
            return false;

        float babyScale = entity instanceof ToadEntity toad && toad.usesSmallModel() ? BABY_SCALE : 1.0F;
        float scale = BLOCK_SIZE * config.baseScale * Math.min(parameters.scale, 1.0F) * babyScale;
        ResourceLocation texture = renderer.getTextureLocation(animatable);
        ResourceLocation glowTexture = GeoIconRenderer.hasGlowTexture(renderer, texture) ? AutoGlowingTexture.getEmissiveResource(texture) : null;
        GeoIconRenderer.drawIcon(guiGraphics, icon, scale, config.offsetX, config.offsetY, texture);
        if (glowTexture != null)
            GeoIconRenderer.drawIcon(guiGraphics, icon, scale, config.offsetX, config.offsetY, glowTexture);

        if (animatable instanceof ToadEntity toad && toad.showsProfession()) {
            for (GeoRenderLayer<T> layer : renderer.getRenderLayers()) {
                if ((Object) layer instanceof ToadProfessionLayer professionLayer)
                    professionLayer.getProfessionTexture(toad.getVillagerData().getProfession()).ifPresent(professionTexture ->
                            GeoIconRenderer.drawIcon(guiGraphics, icon, scale, config.offsetX, config.offsetY, professionTexture));
            }
        }
        return true;
    }

    private static boolean hasGlowTexture(GeoEntityRenderer<?> renderer, ResourceLocation texture) {
        return renderer.getRenderLayers().stream().anyMatch(layer -> layer instanceof AutoGlowingGeoLayer<?>)
                && Minecraft.getInstance().getResourceManager()
                        .getResource(texture.withPath(path -> path.replace(".png", GLOWMASK_SUFFIX))).isPresent();
    }

    private static void collectBone(PoseStack poseStack, GeoBone bone, IconParts icon, boolean visible) {
        if (bone.getName().startsWith(ARMOR_PREFIX) || icon.hiddenBones.contains(bone.getName())
                || icon.names.contains(EXCLUDE_PREFIX + bone.getName()))
            return;

        boolean boneVisible = visible || icon.names.contains(bone.getName());
        BoneSnapshot rest = bone.getInitialSnapshot();
        float rotX = rest != null ? rest.getRotX() : bone.getRotX();
        float rotY = rest != null ? rest.getRotY() : bone.getRotY();
        float rotZ = rest != null ? rest.getRotZ() : bone.getRotZ();

        poseStack.pushPose();
        if (rotX != 0.0F || rotY != 0.0F || rotZ != 0.0F) {
            RenderUtil.translateToPivotPoint(poseStack, bone);
            poseStack.mulPose(Axis.ZP.rotation(rotZ));
            poseStack.mulPose(Axis.YP.rotation(rotY));
            poseStack.mulPose(Axis.XP.rotation(rotX));
            RenderUtil.translateAwayFromPivotPoint(poseStack, bone);
        }

        if (boneVisible) {
            for (GeoCube cube : bone.getCubes())
                GeoIconRenderer.collectCube(poseStack, cube, icon, icon.mainNames.contains(bone.getName()));
        }
        for (GeoBone child : bone.getChildBones())
            GeoIconRenderer.collectBone(poseStack, child, icon, boneVisible);
        poseStack.popPose();
    }

    private static void collectCube(PoseStack poseStack, GeoCube cube, IconParts icon, boolean mainPart) {
        poseStack.pushPose();
        if (cube.rotation().lengthSqr() > 0.0) {
            RenderUtil.translateToPivotPoint(poseStack, cube);
            RenderUtil.rotateMatrixAroundCube(poseStack, cube);
            RenderUtil.translateAwayFromPivotPoint(poseStack, cube);
        }

        Matrix4f pose = poseStack.last().pose();
        for (GeoQuad quad : cube.quads()) {
            if (quad == null)
                continue;
            boolean frontFace = pose.transformDirection(quad.normal(), new Vector3f()).z < 0.0F;
            for (GeoVertex vertex : quad.vertices()) {
                GeoVertex transformed = new GeoVertex(pose.transformPosition(vertex.position(), new Vector3f()), vertex.texU(), vertex.texV());
                (frontFace ? icon.frontFaces : icon.backFaces).add(transformed);
                if (mainPart)
                    icon.mainVertices.add(transformed);
            }
        }
        poseStack.popPose();
    }

    private static void drawIcon(GuiGraphics guiGraphics, IconParts icon, float scale, float offsetX, float offsetY,
                                 ResourceLocation texture) {
        List<GeoVertex> vertices = new ArrayList<>(icon.backFaces);
        vertices.addAll(icon.frontFaces);

        Vector3f min = new Vector3f(Float.MAX_VALUE);
        Vector3f max = new Vector3f(-Float.MAX_VALUE);
        for (GeoVertex vertex : icon.mainVertices.isEmpty() ? vertices : icon.mainVertices) {
            min.min(vertex.position());
            max.max(vertex.position());
        }

        float centerX = Math.round(ICON_CENTER + (min.x + max.x) / 2.0F * scale) + offsetX;
        float centerY = Math.round(ICON_CENTER + (min.y + max.y) / 2.0F * scale) + offsetY;
        Matrix4f pose = guiGraphics.pose().last().pose();

        guiGraphics.flush();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();

        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (GeoVertex vertex : vertices) {
            Vector3f position = vertex.position();
            buffer.addVertex(pose, centerX - position.x * scale, centerY - position.y * scale, ICON_DEPTH - position.z * scale)
                    .setUv(vertex.texU(), vertex.texV());
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.defaultBlendFunc();
    }

    private static class IconParts {
        private final List<String> names;
        private final List<String> mainNames;
        private final Set<String> hiddenBones = new HashSet<>();
        private final List<GeoVertex> backFaces = new ArrayList<>();
        private final List<GeoVertex> frontFaces = new ArrayList<>();
        private final List<GeoVertex> mainVertices = new ArrayList<>();

        private IconParts(RadarIconModelConfig config, Entity entity) {
            this.names = config.modelPartsFields != null ? config.modelPartsFields : List.of();
            this.mainNames = config.modelMainPartFieldAliases != null ? config.modelMainPartFieldAliases : List.of();

            if (entity instanceof ToadEntity toad) {
                for (ToadEmotion emotion : ToadEmotion.VALUES) {
                    if (emotion != toad.getEmotion())
                        this.hiddenBones.add(emotion.getBoneName());
                }
                if (!toad.showsPacifier())
                    this.hiddenBones.add(PACIFIER);
            }
        }
    }
}
