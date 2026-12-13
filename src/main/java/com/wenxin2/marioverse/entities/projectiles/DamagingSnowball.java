package com.wenxin2.marioverse.entities.projectiles;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class DamagingSnowball extends Snowball {
    private static final float BLAZE_BONUS_DAMAGE = 3.0F;
    private final float damage;

    public DamagingSnowball(Level level, LivingEntity shooter, float damage) {
        super(level, shooter);
        this.damage = damage;
    }

    public DamagingSnowball(Level level, double x, double y, double z, float damage) {
        super(level, x, y, z);
        this.damage = damage;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity entity = result.getEntity();

        if (this.getOwner() != null && this.getOwner().isAlliedTo(entity))
            return;
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), entity instanceof Blaze ? this.damage + BLAZE_BONUS_DAMAGE : this.damage);
    }
}