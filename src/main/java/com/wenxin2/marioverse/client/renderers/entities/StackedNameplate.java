package com.wenxin2.marioverse.client.renderers.entities;

import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;

public final class StackedNameplate {
    private StackedNameplate() {}

    public static boolean shouldShowName(EntityRenderDispatcher dispatcher, Entity segment, List<? extends Entity> stack,
                                         BooleanSupplier defaultCheck) {
        if (stack.getLast() != segment)
            return false;

        Entity target = dispatcher.crosshairPickEntity;

        if (target == null || !stack.contains(target))
            return defaultCheck.getAsBoolean();

        dispatcher.crosshairPickEntity = segment;

        try {
            return defaultCheck.getAsBoolean();
        } finally {
            dispatcher.crosshairPickEntity = target;
        }
    }
}
