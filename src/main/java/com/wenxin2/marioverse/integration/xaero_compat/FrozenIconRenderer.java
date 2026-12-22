package com.wenxin2.marioverse.integration.xaero_compat;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.Marioverse;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class FrozenIconRenderer {
    private static final ResourceLocation ICE = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "textures/entity/ice_cube.png");
    private static final float ICE_ALPHA = 0.55F;
    private static final float ICON_CENTER = 32.0F;
    private static final int ICE_SIZE = 24;
    private static final int TILE_SIZE = 16;
    private static final int TEXTURE_WIDTH = 80;
    private static final int TEXTURE_HEIGHT = 16;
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
        PoseStack poseStack = guiGraphics.pose();
        float iconScale = Math.min(scale, 1.0F);

        guiGraphics.flush();
        poseStack.pushPose();
        poseStack.translate(ICON_CENTER, ICON_CENTER, 0.0F);
        poseStack.scale(iconScale, iconScale, 1.0F);

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, ICE_ALPHA);
        guiGraphics.blit(ICE, -ICE_SIZE / 2, -ICE_SIZE / 2, ICE_SIZE, ICE_SIZE, 0.0F, 0.0F, TILE_SIZE, TILE_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }
}
