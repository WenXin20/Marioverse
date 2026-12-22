package com.wenxin2.marioverse.integration.xaero_compat;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.wenxin2.marioverse.Marioverse;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

public class FrozenIconRenderer {
    private static final ResourceLocation ICE = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "textures/entity/ice_cube.png");
    private static final float ICE_ALPHA = 0.55F;
    private static final float SOLID_ICE_ALPHA = 255.0F / 200.0F;
    private static final int BYTES_PER_PIXEL = 4;
    private static final int CANVAS_SIZE = 64;
    private static final int ICE_PADDING = 2;
    private static final int MIN_VISIBLE_ALPHA = 25;
    private static final int OUTLINE_SIZE = 1;
    private static final int PIECE_SIZE = 12;
    private static final int SECTIONS = 5;
    private static boolean frozen;

    public static boolean isFrozen() {
        return frozen;
    }

    public static <T> T renderFrozen(Supplier<T> icon) {
        frozen = true;
        try {
            return icon.get();
        } finally {
            frozen = false;
        }
    }

    public static void renderIce(GuiGraphics guiGraphics, float scale) {
        guiGraphics.flush();
        int pieceSize = Math.max(Math.round(PIECE_SIZE * Math.min(scale, 1.0F)), 1);
        Rect2i ice = FrozenIconRenderer.findIceArea(pieceSize * 2);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_ALPHA, GlStateManager.DestFactor.DST_ALPHA,
                GlStateManager.SourceFactor.ONE_MINUS_DST_ALPHA, GlStateManager.DestFactor.ONE);
        FrozenIconRenderer.drawIce(guiGraphics, ice, pieceSize, SOLID_ICE_ALPHA);

        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        FrozenIconRenderer.drawIce(guiGraphics, ice, pieceSize, ICE_ALPHA);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private static void drawIce(GuiGraphics guiGraphics, Rect2i ice, int pieceSize, float alpha) {
        int sectionSize = pieceSize * 2;
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);

        for (IcePiece row : FrozenIconRenderer.splitAxis(ice.getHeight(), pieceSize)) {
            for (IcePiece column : FrozenIconRenderer.splitAxis(ice.getWidth(), pieceSize)) {
                float u = FrozenIconRenderer.getSection(column.border(), row.border()) * sectionSize + column.quadrant() * pieceSize;
                float v = row.quadrant() * pieceSize;
                guiGraphics.blit(ICE, ice.getX() + column.start(), ice.getY() + row.start(), u, v, column.size(), row.size(),
                        sectionSize * SECTIONS, sectionSize);
            }
        }
    }

    private static int getSection(boolean borderU, boolean borderV) {
        if (borderU)
            return borderV ? 0 : 2;
        return borderV ? 3 : 1;
    }

    private static List<IcePiece> splitAxis(int length, int pieceSize) {
        List<IcePiece> pieces = new ArrayList<>();
        int end = length - pieceSize;
        int quadrant = 1;

        pieces.add(new IcePiece(0, pieceSize, 0, true));
        for (int start = pieceSize; start < end; start += pieceSize) {
            pieces.add(new IcePiece(start, Math.min(pieceSize, end - start), quadrant, false));
            quadrant = 1 - quadrant;
        }
        pieces.add(new IcePiece(end, pieceSize, 1, true));
        return pieces;
    }

    private static Rect2i findIceArea(int minSize) {
        int[] viewport = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
        ByteBuffer pixels = MemoryUtil.memAlloc(viewport[2] * viewport[3] * BYTES_PER_PIXEL);

        try {
            RenderSystem.readPixels(viewport[0], viewport[1], viewport[2], viewport[3], GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
            return FrozenIconRenderer.fitIce(pixels, viewport[2], viewport[3], minSize);
        } finally {
            MemoryUtil.memFree(pixels);
        }
    }

    private static Rect2i fitIce(ByteBuffer pixels, int width, int height, int minSize) {
        int minX = width;
        int minY = height;
        int maxX = 0;
        int maxY = 0;

        for (int row = 0; row < height; row++) {
            for (int x = 0; x < width; x++) {
                int alpha = pixels.get((row * width + x) * BYTES_PER_PIXEL + 3) & 0xFF;
                if (alpha < MIN_VISIBLE_ALPHA)
                    continue;

                int y = height - 1 - row;
                minX = Math.min(minX, x);
                minY = Math.min(minY, y);
                maxX = Math.max(maxX, x + 1);
                maxY = Math.max(maxY, y + 1);
            }
        }

        if (minX >= maxX) {
            minX = maxX = width / 2;
            minY = maxY = height / 2;
        }

        int[] horizontal = FrozenIconRenderer.fitAxis(minX, maxX, (float) CANVAS_SIZE / width, minSize);
        int[] vertical = FrozenIconRenderer.fitAxis(minY, maxY, (float) CANVAS_SIZE / height, minSize);
        return new Rect2i(horizontal[0], vertical[0], horizontal[1], vertical[1]);
    }

    private static int[] fitAxis(int min, int max, float pixelSize, int minSize) {
        int start = Mth.floor(min * pixelSize);
        int end = Mth.ceil(max * pixelSize);
        int size = Math.min(Math.max(end - start + ICE_PADDING * 2, minSize), CANVAS_SIZE - OUTLINE_SIZE * 2);
        int centered = Math.floorDiv(start + end - size, 2);
        int iceStart = Math.min(Mth.clamp(centered, OUTLINE_SIZE, CANVAS_SIZE - OUTLINE_SIZE - size), start);
        int iceEnd = Math.max(iceStart + size, end);
        return new int[]{iceStart, iceEnd - iceStart};
    }

    private record IcePiece(int start, int size, int quadrant, boolean border) {}
}
