package com.wenxin2.marioverse.client.renderers;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;

public class ResizeGlowRenderType extends RenderType {
    public static ShaderInstance RESIZE_GLOW_SHADER;
    private static final BiFunction<ResourceLocation, LayeringStateShard, RenderType> RESIZE_GLOW;

    public ResizeGlowRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize,
                                boolean affectsCrumbling, boolean sortOnUpload, Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    public static RenderType resizeGlow(ResourceLocation texture, LayeringStateShard layering) {
        return RESIZE_GLOW.apply(texture, layering);
    }

    static {
        RESIZE_GLOW = Util.memoize((texture, layering) -> {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setOutputState(MAIN_TARGET)
                    .setLayeringState(layering)
                    .setShaderState(new ShaderStateShard(() -> RESIZE_GLOW_SHADER))
                    .setTextureState(new TextureStateShard(texture, false, false))
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(RenderType.OutlineProperty.NONE);
            return RenderType.create("resize_glow_layer", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, false, false, state);
        });
    }
}
