package com.wenxin2.marioverse.mixin.xaero;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.wenxin2.marioverse.integration.xaero_compat.FrozenIconRenderer;
import com.wenxin2.marioverse.integration.xaero_compat.GeoIconRenderer;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xaero.hud.minimap.radar.icon.creator.RadarIconCreator;
import xaero.hud.minimap.radar.icon.creator.render.form.IRadarIconFormPrerenderer;
import xaero.hud.minimap.radar.icon.creator.render.trace.ModelRenderTrace;

@Mixin(value = RadarIconCreator.class, remap = false)
public class RadarIconCreatorMixin {
    @WrapOperation(method = "create", at = @At(value = "INVOKE", target = "Lxaero/hud/minimap/radar/icon/creator/render/form/IRadarIconFormPrerenderer;requiresEntityModel()Z"), require = 0)
    private boolean mv$skipEntityModel(IRadarIconFormPrerenderer prerenderer, Operation<Boolean> original, GuiGraphics guiGraphics,
                                       EntityRenderer<?> entityRenderer, Entity entity, RenderTarget defaultFramebuffer,
                                       RadarIconCreator.Parameters parameters) {
        return !GeoIconRenderer.canRender(entityRenderer, entity, parameters) && original.call(prerenderer);
    }

    @WrapOperation(method = "create", at = @At(value = "INVOKE", target = "Lxaero/hud/minimap/radar/icon/creator/render/form/IRadarIconFormPrerenderer;prerender(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/renderer/entity/EntityRenderer;Lnet/minecraft/client/model/EntityModel;Lnet/minecraft/world/entity/Entity;Ljava/util/List;Lxaero/hud/minimap/radar/icon/creator/RadarIconCreator$Parameters;)Z"), require = 0)
    private boolean mv$renderIcon(IRadarIconFormPrerenderer prerenderer, GuiGraphics guiGraphics, EntityRenderer<?> entityRenderer,
                              EntityModel<?> entityModel, Entity entity, List<ModelRenderTrace> traceResult,
                              RadarIconCreator.Parameters parameters, Operation<Boolean> original) {
        guiGraphics.pose().pushPose();
        boolean rendered = GeoIconRenderer.canRender(entityRenderer, entity, parameters)
                ? GeoIconRenderer.render(guiGraphics, entityRenderer, entity, parameters)
                : original.call(prerenderer, guiGraphics, entityRenderer, entityModel, entity, traceResult, parameters);
        guiGraphics.pose().popPose();

        if (rendered && FrozenIconRenderer.isFrozen())
            FrozenIconRenderer.renderIce(guiGraphics, parameters.scale);
        return rendered;
    }
}
