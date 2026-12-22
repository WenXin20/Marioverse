package com.wenxin2.marioverse.entities.ai;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class PassengerStackCollision {
    private PassengerStackCollision() {
    }

    @Nullable
    public static AABB getStackAbove(Entity bottom) {
        Entity segment = bottom.getFirstPassenger();

        if (segment == null)
            return null;

        AABB box = bottom.getBoundingBox();
        double halfWidth = 0.0;
        double top = box.maxY;

        while (segment != null) {
            halfWidth = Math.max(halfWidth, segment.getBbWidth() / 2.0);
            top = Math.max(top, segment.getBoundingBox().maxY);
            segment = segment.getFirstPassenger();
        }

        if (top <= box.maxY)
            return null;
        return new AABB(bottom.getX() - halfWidth, box.maxY, bottom.getZ() - halfWidth,
                bottom.getX() + halfWidth, top, bottom.getZ() + halfWidth);
    }

    public static float getStackHeight(Entity bottom) {
        AABB stack = PassengerStackCollision.getStackAbove(bottom);
        double top = stack == null ? bottom.getBoundingBox().maxY : stack.maxY;

        return (float) (top - bottom.getY());
    }

    public static Vec3 limitMovement(Entity bottom, Vec3 movement) {
        AABB stack = PassengerStackCollision.getStackAbove(bottom);

        if (stack == null || bottom.noPhysics)
            return movement;

        Vec3 rising = new Vec3(movement.x, Math.max(movement.y, 0.0), movement.z);
        Vec3 allowed = Entity.collideBoundingBox(bottom, rising, stack, bottom.level(), List.of());

        return new Vec3(allowed.x, movement.y > 0.0 ? allowed.y : movement.y, allowed.z);
    }
}