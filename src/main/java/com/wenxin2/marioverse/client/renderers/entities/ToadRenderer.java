package com.wenxin2.marioverse.client.renderers.entities;

import com.wenxin2.marioverse.client.models.entities.ToadModel;
import com.wenxin2.marioverse.client.renderers.entities.layers.ToadProfessionLayer;
import com.wenxin2.marioverse.entities.ToadEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ToadRenderer extends GeoEntityRenderer<ToadEntity> {
    public ToadRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ToadModel());
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new ToadProfessionLayer(this));
    }
}