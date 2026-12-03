package com.wenxin2.marioverse.client.renderers.flags;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class FlagRenderTypes extends RenderType {
    public static ShaderInstance wavingFlagShader;
    public static ShaderInstance checkpointGlowShader;
    private static final TransparencyStateShard GLOW_TRANSPARENCY = new TransparencyStateShard("marioverse_checkpoint_glow_transparency", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    private static final Function<ResourceLocation, RenderType> WAVING_FLAG = Util.memoize(texture ->
            RenderType.create("marioverse_waving_flag", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                    1536, false, false, RenderType.CompositeState.builder()
                            .setShaderState(new ShaderStateShard(() -> wavingFlagShader))
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setTransparencyState(NO_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setLightmapState(LIGHTMAP)
                            .createCompositeState(false)));

    private static final Function<ResourceLocation, RenderType> CHECKPOINT_GLOW = Util.memoize(texture ->
            RenderType.create("marioverse_checkpoint_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                    1536, false, false, RenderType.CompositeState.builder()
                            .setShaderState(new ShaderStateShard(() -> checkpointGlowShader))
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setTransparencyState(GLOW_TRANSPARENCY)
                            .setCullState(NO_CULL)
                            .setWriteMaskState(COLOR_WRITE)
                            .createCompositeState(false)));

    private FlagRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling,
                            boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static RenderType wavingFlag(ResourceLocation texture) {
        return WAVING_FLAG.apply(texture);
    }

    public static RenderType checkpointGlow(ResourceLocation texture) {
        return CHECKPOINT_GLOW.apply(texture);
    }
}
