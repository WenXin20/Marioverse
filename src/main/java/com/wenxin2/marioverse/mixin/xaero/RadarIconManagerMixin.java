package com.wenxin2.marioverse.mixin.xaero;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.wenxin2.marioverse.entities.IceCubeEntity;
import com.wenxin2.marioverse.integration.xaero_compat.FrozenIconRenderer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.icon.XaeroIcon;
import xaero.hud.minimap.radar.icon.RadarIconManager;
import xaero.hud.minimap.radar.icon.cache.RadarIconCache;
import xaero.hud.minimap.radar.icon.cache.RadarIconEntityCache;

@Mixin(value = RadarIconManager.class, remap = false)
public abstract class RadarIconManagerMixin {
    @Unique
    private final Map<EntityType<?>, RadarIconEntityCache> mv$frozenIcons = new HashMap<>();

    @Shadow
    public abstract <T extends Entity> XaeroIcon get(T entity, float scale, boolean debug, boolean debugEntityVariantIds,
                                                     GuiGraphics guiGraphics, RenderTarget defaultFramebuffer);

    @Inject(method = "get", at = @At("HEAD"), cancellable = true, require = 0)
    private void mv$getFrozenIcon(Entity entity, float scale, boolean debug, boolean debugEntityVariantIds, GuiGraphics guiGraphics,
                                  RenderTarget defaultFramebuffer, CallbackInfoReturnable<XaeroIcon> cir) {
        if (FrozenIconRenderer.isFrozen() || !(entity instanceof IceCubeEntity iceCube))
            return;

        Entity frozenEntity = iceCube.getOrCreateDisplayEntity(iceCube.level());
        if (frozenEntity == null)
            return;

        XaeroIcon icon = FrozenIconRenderer.renderFrozen(() -> this.get(frozenEntity, scale, debug, debugEntityVariantIds,
                guiGraphics, defaultFramebuffer));
        if (icon != RadarIconManager.FAILED && icon != RadarIconManager.DOT)
            cir.setReturnValue(icon);
    }

    @WrapOperation(method = "get", at = @At(value = "INVOKE", target = "Lxaero/hud/minimap/radar/icon/cache/RadarIconCache;getEntityCache(Lnet/minecraft/world/entity/EntityType;)Lxaero/hud/minimap/radar/icon/cache/RadarIconEntityCache;"), require = 0)
    private RadarIconEntityCache mv$useFrozenCache(RadarIconCache cache, EntityType<?> type, Operation<RadarIconEntityCache> original) {
        if (FrozenIconRenderer.isFrozen())
            return this.mv$frozenIcons.computeIfAbsent(type, RadarIconEntityCache::new);
        return original.call(cache, type);
    }

    @Inject(method = "reset", at = @At("TAIL"), require = 0)
    private void mv$clearFrozenIcons(CallbackInfo ci) {
        this.mv$frozenIcons.clear();
    }
}
