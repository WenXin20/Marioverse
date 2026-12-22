package com.wenxin2.marioverse.integration.xaero_compat;

import com.wenxin2.marioverse.entities.SnowmanEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class XaeroIconVariants {
    public static final String TAMED = "tamed";
    public static final String WILD = "wild";

    public static Object getSnowmanVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        return entity instanceof SnowmanEntity snowman && snowman.getOwnerUUID() == null ? WILD : TAMED;
    }
}
