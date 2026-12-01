package com.wenxin2.marioverse.client.renderers.flags;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.wenxin2.marioverse.client.renderers.PaintingRippleRenderer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Vector2f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.util.RenderUtil;

@OnlyIn(Dist.CLIENT)
public class WavingFlagRenderer {
    public static final String FLAG_BONE = "flag";
    private static final float DISTANCE_PRECISION = 1024.0F;
    private static final float SCALE_PRECISION = 200.0F;
    private static final float MIN_SCALE = 1.0E-3F;

    public static void render(PoseStack poseStack, GeoBone flag, FlagWave wave, float poleEdge, ResourceLocation texture,
                              MultiBufferSource bufferSource, int packedLight, int packedOverlay, int color) {
        if (flag.isHidden())
            return;

        poseStack.pushPose();
        RenderUtil.prepMatrixForBone(poseStack, flag);

        PoseStack.Pose pose = poseStack.last();
        Vector3f waveAxis = pose.pose().transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f flagDirection = pose.pose().transformDirection(new Vector3f(0.0F, 0.0F, -1.0F));
        float scale = waveAxis.length();

        if (scale > MIN_SCALE) {
            boolean useShader = FlagRenderTypes.wavingFlagShader != null && !PaintingRippleRenderer.isShaderPackInUse();
            VertexConsumer consumer = bufferSource.getBuffer(useShader ? FlagRenderTypes.wavingFlag(texture)
                    : RenderType.entityCutoutNoCull(texture));
            int vertexColor = useShader ? WavingFlagRenderer.encodeFlag(flagDirection.div(scale), scale) : color;
            Mesh mesh = new Mesh(pose, waveAxis.div(scale), wave, poleEdge, useShader, consumer,
                    packedLight, packedOverlay, vertexColor);
            WavingFlagRenderer.renderBone(flag, mesh);
        }
        poseStack.popPose();
    }

    private static void renderBone(GeoBone bone, Mesh mesh) {
        if (!bone.isHidden()) {
            for (GeoCube cube : bone.getCubes())
                WavingFlagRenderer.renderCube(cube, mesh);
        }

        if (!bone.isHidingChildren()) {
            for (GeoBone child : bone.getChildBones())
                WavingFlagRenderer.renderBone(child, mesh);
        }
    }

    private static void renderCube(GeoCube cube, Mesh mesh) {
        PoseStack cubeStack = new PoseStack();
        RenderUtil.translateToPivotPoint(cubeStack, cube);
        RenderUtil.rotateMatrixAroundCube(cubeStack, cube);
        RenderUtil.translateAwayFromPivotPoint(cubeStack, cube);

        for (GeoQuad quad : cube.quads()) {
            if (quad == null)
                continue;

            List<Point> points = new ArrayList<>(4);
            float min = Float.MAX_VALUE;
            float max = -Float.MAX_VALUE;

            for (GeoVertex vertex : quad.vertices()) {
                Vector3f position = cubeStack.last().pose().transformPosition(new Vector3f(vertex.position()));
                Point point = new Point(position.x, position.y, mesh.poleEdge() - position.z * 16.0F, vertex.texU(), vertex.texV());
                points.add(point);
                min = Math.min(min, point.distance());
                max = Math.max(max, point.distance());
            }

            int end = Mth.ceil(max - 1.0E-3F);
            for (int column = Mth.floor(min + 1.0E-3F); column < end; column++) {
                List<Point> slice = WavingFlagRenderer.clip(points, column, true);
                mesh.addPolygon(WavingFlagRenderer.clip(slice, column + 1, false));
            }
        }
    }

    private static List<Point> clip(List<Point> points, float edge, boolean keepAbove) {
        List<Point> clipped = new ArrayList<>(points.size() + 1);

        for (int i = 0; i < points.size(); i++) {
            Point current = points.get(i);
            Point next = points.get((i + 1) % points.size());
            boolean currentInside = keepAbove ? current.distance() >= edge : current.distance() <= edge;
            boolean nextInside = keepAbove ? next.distance() >= edge : next.distance() <= edge;

            if (currentInside)
                clipped.add(current);
            if (currentInside != nextInside)
                clipped.add(current.lerp(next, (edge - current.distance()) / (next.distance() - current.distance()), edge));
        }
        return clipped;
    }

    private static int encodeFlag(Vector3f direction, float scale) {
        return FastColor.ARGB32.color(Math.min(Math.round(scale * SCALE_PRECISION), 255), Math.round((direction.x * 0.5F + 0.5F) * 255.0F),
                Math.round((direction.y * 0.5F + 0.5F) * 255.0F), Math.round((direction.z * 0.5F + 0.5F) * 255.0F));
    }

    private record Point(float x, float y, float distance, float u, float v) {
        private Point lerp(Point other, float delta, float edge) {
            return new Point(Mth.lerp(delta, this.x, other.x), Mth.lerp(delta, this.y, other.y), edge,
                    Mth.lerp(delta, this.u, other.u), Mth.lerp(delta, this.v, other.v));
        }
    }

    private record Mesh(PoseStack.Pose pose, Vector3f waveAxis, FlagWave wave, float poleEdge, boolean useShader,
                        VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        private void addPolygon(List<Point> points) {
            if (points.size() < 3)
                return;

            for (int i = 1; i < points.size() - 1; i += 2) {
                this.addVertex(points.get(0));
                this.addVertex(points.get(i));
                this.addVertex(points.get(i + 1));
                this.addVertex(points.get(Math.min(i + 2, points.size() - 1)));
            }
        }

        private void addVertex(Point point) {
            Vector3f normal = this.waveAxis;
            float x = point.x();
            float along = point.distance();

            if (!this.useShader) {
                Vector2f bend = this.wave.bend(point.distance());
                float angle = this.wave.angle(point.distance());
                normal = this.pose.transformNormal(new Vector3f(Mth.cos(angle), 0.0F, Mth.sin(angle)), new Vector3f()).normalize();
                x += bend.y / 16.0F;
                along = bend.x;
            }
            Vector3f position = this.pose.pose().transformPosition(new Vector3f(x, point.y(), (this.poleEdge - along) / 16.0F));

            this.consumer.addVertex(position.x, position.y, position.z).setColor(this.color).setUv(point.u(), point.v());
            if (this.useShader) {
                int phase = Math.round(this.wave.phase() / Mth.TWO_PI * 256.0F) & 255;
                int amplitude = Mth.clamp(Math.round(this.wave.amplitude() / FlagWave.MAX_AMPLITUDE * 255.0F), 0, 255);
                this.consumer.setUv1(Math.round(Math.max(point.distance(), 0.0F) * DISTANCE_PRECISION), phase | (amplitude << 8));
            } else this.consumer.setOverlay(this.packedOverlay);
            this.consumer.setLight(this.packedLight).setNormal(normal.x, normal.y, normal.z);
        }
    }
}
