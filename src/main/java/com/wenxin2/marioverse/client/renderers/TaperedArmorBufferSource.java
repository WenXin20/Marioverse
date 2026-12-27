package com.wenxin2.marioverse.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class TaperedArmorBufferSource implements MultiBufferSource, AutoCloseable {
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float TORSO_HALF_WIDTH = 4.0F * PIXEL;
    private static final float UPPER_SCALE = 6.0F / 8.0F;
    private static final float DEPTH_PADDING_SCALE = 0.5F;
    private static final float NECK = 10.0F * PIXEL;
    private static final float ARMOR_BOTTOM = 2.0F * PIXEL;
    private static final float TORSO_BOTTOM = 3.0F * PIXEL;
    private static final float TORSO_TOP = 7.25F * PIXEL;
    private static final float HIDDEN_EDGE_OFFSET = 0.05F * PIXEL;
    private static final int WIDTH_PIXELS = 8;
    private static final int DEPTH_PIXELS = 4;
    private static final int HEIGHT_PIXELS = 12;
    private static final int WAIST_PIXEL = 8;
    private static final int UPPER_ROWS = 3;
    private static final int LOWER_ROWS = 5;
    private static final List<Band> UPPER_WIDTH = List.of(new Band(1, 7, 1));
    private static final List<Band> LOWER_WIDTH = List.of(new Band(0, 8, 0));
    private static final List<Band> HIDDEN_EDGES = List.of(new Band(0, 1, 1), new Band(7, 8, 6));
    private static final List<Band> UPPER_DEPTH = List.of(new Band(0, 3, 1), new Band(1, 4, 4));
    private static final List<Band> LOWER_DEPTH = List.of(new Band(0, 3, 0), new Band(1, 3, 3), new Band(1, 4, 5));
    private static final List<Band> UPPER_HEIGHT = List.of(new Band(8, 9, 0), new Band(10, 12, 1));
    private static final List<Band> LOWER_HEIGHT = List.of(new Band(2, 4, 0), new Band(5, 8, 2));
    private static final float EPSILON = 0.0001F;
    @Nullable
    private static TaperedArmorBufferSource active;
    private final MultiBufferSource delegate;
    private final Matrix4f pose;
    private final Matrix4f inversePose;
    private final Vector3f up;

    public TaperedArmorBufferSource(MultiBufferSource delegate, PoseStack.Pose pose) {
        this.delegate = delegate;
        this.pose = new Matrix4f(pose.pose());
        this.inversePose = new Matrix4f(pose.pose()).invert();
        this.up = pose.transformNormal(0.0F, 1.0F, 0.0F, new Vector3f());
        active = this;
    }

    private TaperedArmorBufferSource(MultiBufferSource delegate, TaperedArmorBufferSource shape) {
        this.delegate = delegate;
        this.pose = shape.pose;
        this.inversePose = shape.inversePose;
        this.up = shape.up;
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return new TaperedVertexConsumer(this.delegate.getBuffer(renderType));
    }

    @Override
    public void close() {
        active = null;
    }

    public static MultiBufferSource wrapActive(MultiBufferSource bufferSource) {
        return active != null ? new TaperedArmorBufferSource(bufferSource, active) : bufferSource;
    }

    private record Band(int from, int to, int start) {
    }

    private record Vertex(Vector3f position, int color, float u, float v, int overlay, int light, Vector3f normal) {
        private float get(Direction.Axis axis) {
            return this.position.get(axis.ordinal());
        }

        private Vertex with(Direction.Axis axis, float value) {
            return new Vertex(new Vector3f(this.position).setComponent(axis.ordinal(), value),
                    this.color, this.u, this.v, this.overlay, this.light, this.normal);
        }

        private Vertex withNormal(Vector3f newNormal) {
            return new Vertex(this.position, this.color, this.u, this.v, this.overlay, this.light, newNormal);
        }

        private Vertex cut(Vertex other, Direction.Axis axis, float limit) {
            float progress = (limit - this.get(axis)) / (other.get(axis) - this.get(axis));
            return new Vertex(this.position.lerp(other.position, progress, new Vector3f()), this.color,
                    Mth.lerp(progress, this.u, other.u), Mth.lerp(progress, this.v, other.v),
                    this.overlay, this.light, this.normal).with(axis, limit);
        }
    }

    private class TaperedVertexConsumer implements VertexConsumer {
        private final VertexConsumer buffer;
        private final List<Vertex> quad = new ArrayList<>(4);
        private Vector3f position = new Vector3f();
        private int color = -1;
        private int light;
        private int overlay;
        private float u;
        private float v;

        private TaperedVertexConsumer(VertexConsumer buffer) {
            this.buffer = buffer;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.position = TaperedArmorBufferSource.this.inversePose.transformPosition(x, y, z, new Vector3f());
            float depth = Math.abs(this.position.z);

            if (depth > TORSO_HALF_WIDTH)
                this.position.z = Math.copySign(TORSO_HALF_WIDTH + (depth - TORSO_HALF_WIDTH) * DEPTH_PADDING_SCALE, this.position.z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.color = FastColor.ARGB32.color(alpha, red, green, blue);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            this.overlay = u | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            this.light = u | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.quad.add(new Vertex(this.position, this.color, this.u, this.v, this.overlay, this.light, new Vector3f(x, y, z)));
            if (this.quad.size() == 4) {
                this.drawTaperedQuad(List.copyOf(this.quad));
                this.quad.clear();
            }
            return this;
        }

        private void drawTaperedQuad(List<Vertex> face) {
            float halfWidth = Math.max(TORSO_HALF_WIDTH, this.getReach(face, Direction.Axis.X));
            float halfDepth = Math.max(TORSO_HALF_WIDTH, this.getReach(face, Direction.Axis.Z));
            float padding = halfWidth - TORSO_HALF_WIDTH;
            float armorBottom = ARMOR_BOTTOM - padding * 2.0F / 3.0F;
            float armorRow = (NECK + padding * 2.0F / 3.0F - armorBottom) / HEIGHT_PIXELS;
            float armorWaist = armorBottom + armorRow * WAIST_PIXEL;
            float waist = TORSO_TOP + padding / 3.0F;
            float top = NECK + padding * 0.6F;
            float bottom = TORSO_BOTTOM - padding * 0.6F;

            if (this.getSpan(face, Direction.Axis.Y) < EPSILON) {
                boolean isTop = face.getFirst().position.y >= armorWaist;
                List<Vertex> flat = this.moveTo(face, Direction.Axis.Y, isTop ? top : bottom);

                if (isTop)
                    this.fitSides(this.moveTo(flat, Direction.Axis.Y, top - HIDDEN_EDGE_OFFSET),
                            HIDDEN_EDGES, true, halfWidth, halfDepth).forEach(this::draw);
                this.fitSides(flat, isTop ? UPPER_WIDTH : LOWER_WIDTH, isTop, halfWidth, halfDepth).forEach(this::draw);
                return;
            }

            for (List<Vertex> side : this.fitSides(face, UPPER_WIDTH, true, halfWidth, halfDepth))
                this.fit(side, Direction.Axis.Y, UPPER_HEIGHT, armorBottom, armorRow, waist, (top - waist) / UPPER_ROWS).forEach(this::draw);
            for (List<Vertex> side : this.fitSides(face, LOWER_WIDTH, false, halfWidth, halfDepth)) {
                this.fit(side, Direction.Axis.Y, LOWER_HEIGHT, armorBottom, armorRow, bottom, (waist - bottom) / LOWER_ROWS).forEach(this::draw);
                this.drawLedge(side, armorWaist - armorRow * 0.5F, waist, halfWidth, halfDepth);
            }
        }

        private void drawLedge(List<Vertex> side, float row, float height, float halfWidth, float halfDepth) {
            boolean isSide = this.getSpan(side, Direction.Axis.X) < EPSILON;
            Direction.Axis outward = isSide ? Direction.Axis.X : Direction.Axis.Z;
            float halfSize = isSide ? halfDepth * UPPER_SCALE : halfWidth;
            Direction.Axis along = isSide ? Direction.Axis.Z : Direction.Axis.X;
            List<Vertex> strip = this.clip(this.clip(side, along, halfSize, false), along, -halfSize, true);
            List<Vertex> edge = this.clip(strip, Direction.Axis.Y, row, false).stream()
                    .filter(vertex -> Math.abs(vertex.position.y - row) < EPSILON)
                    .map(vertex -> vertex.with(Direction.Axis.Y, height).withNormal(TaperedArmorBufferSource.this.up)).toList();

            if (edge.size() != 2 || this.getSpan(edge, outward) > EPSILON)
                return;

            Vertex start = edge.get(0);
            Vertex end = edge.get(1);
            this.draw(List.of(start, end, end.with(outward, end.get(outward) * UPPER_SCALE),
                    start.with(outward, start.get(outward) * UPPER_SCALE)));
        }

        private List<List<Vertex>> fitSides(List<Vertex> face, List<Band> widthBands, boolean isUpper, float halfWidth, float halfDepth) {
            boolean isFullDepth = this.getSpan(face, Direction.Axis.Z) > TORSO_HALF_WIDTH * 2.0F - EPSILON;
            List<Band> fullDepthBands = isUpper ? UPPER_DEPTH : LOWER_DEPTH;
            List<Band> partDepthBands = isUpper ? UPPER_WIDTH : LOWER_WIDTH;
            float width = halfWidth * 2.0F / WIDTH_PIXELS;
            float depth = halfDepth * 2.0F / WIDTH_PIXELS;
            float armorDepth = isFullDepth ? halfDepth * 2.0F / DEPTH_PIXELS : depth;
            List<List<Vertex>> fitted = new ArrayList<>();

            for (List<Vertex> piece : this.fitSide(face, Direction.Axis.X, widthBands, isUpper, halfWidth, width, width))
                fitted.addAll(this.fitSide(piece, Direction.Axis.Z, isFullDepth ? fullDepthBands : partDepthBands,
                        isUpper, halfDepth, armorDepth, depth));
            return fitted;
        }

        private List<List<Vertex>> fitSide(List<Vertex> face, Direction.Axis axis, List<Band> bands, boolean isUpper,
                                           float halfSize, float armorPixel, float pixel) {
            if (this.getSpan(face, axis) < EPSILON)
                return List.of(this.moveTo(face, axis, face.getFirst().get(axis) * (isUpper ? UPPER_SCALE : 1.0F)));
            return this.fit(face, axis, bands, -halfSize, armorPixel, -halfSize, pixel);
        }

        private List<List<Vertex>> fit(List<Vertex> face, Direction.Axis axis, List<Band> bands,
                                       float armorStart, float armorPixel, float start, float pixel) {
            List<List<Vertex>> fitted = new ArrayList<>();

            for (Band band : bands) {
                float from = armorStart + band.from * armorPixel;
                float to = armorStart + band.to * armorPixel;
                List<Vertex> piece = this.clip(this.clip(face, axis, from, true), axis, to, false);

                if (piece.size() > 2)
                    fitted.add(piece.stream().map(vertex -> vertex.with(axis,
                            start + (band.start + (vertex.get(axis) - from) / armorPixel) * pixel)).toList());
            }
            return fitted;
        }

        private List<Vertex> moveTo(List<Vertex> face, Direction.Axis axis, float value) {
            return face.stream().map(vertex -> vertex.with(axis, value)).toList();
        }

        private List<Vertex> clip(List<Vertex> face, Direction.Axis axis, float limit, boolean keepAbove) {
            List<Vertex> clipped = new ArrayList<>();

            for (int i = 0; i < face.size(); i++) {
                Vertex vertex = face.get(i);
                Vertex next = face.get((i + 1) % face.size());
                boolean isKept = vertex.get(axis) >= limit == keepAbove;

                if (isKept)
                    clipped.add(vertex);
                if (isKept != (next.get(axis) >= limit == keepAbove))
                    clipped.add(vertex.cut(next, axis, limit));
            }
            return clipped;
        }

        private float getReach(List<Vertex> face, Direction.Axis axis) {
            return (float) face.stream().mapToDouble(vertex -> Math.abs(vertex.get(axis))).max().orElse(0.0D);
        }

        private float getSpan(List<Vertex> face, Direction.Axis axis) {
            return (float) (face.stream().mapToDouble(vertex -> vertex.get(axis)).max().orElse(0.0D)
                    - face.stream().mapToDouble(vertex -> vertex.get(axis)).min().orElse(0.0D));
        }

        private void draw(List<Vertex> face) {
            for (int i = 1; i + 1 < face.size(); i += 2) {
                this.draw(face.getFirst());
                this.draw(face.get(i));
                this.draw(face.get(i + 1));
                this.draw(face.get(Math.min(i + 2, face.size() - 1)));
            }
        }

        private void draw(Vertex vertex) {
            Vector3f drawn = TaperedArmorBufferSource.this.pose.transformPosition(vertex.position, new Vector3f());
            this.buffer.addVertex(drawn.x, drawn.y, drawn.z, vertex.color, vertex.u, vertex.v,
                    vertex.overlay, vertex.light, vertex.normal.x, vertex.normal.y, vertex.normal.z);
        }
    }
}
