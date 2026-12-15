package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.event_handlers.TickEventHandlers;
import com.wenxin2.marioverse.registries.AttributesRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;

public class ScaleTargets {
    private static final double PLAYER_SHRINK_HEALTH_RATIO = 0.5D;

    public static void updatePowerUpScale(LivingEntity entity) {
        if (entity instanceof IceCubeEntity)
            return;

        boolean hasMegaMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_MEGA_MUSHROOM);
        boolean hasMiniMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_MINI_MUSHROOM);
        boolean hasSuperMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_SUPER_MUSHROOM);

        if (hasMegaMushroom)
            ScaleTargets.setScale(entity, AttributesRegistry.DAMAGED_SCALE,
                    ConfigRegistry.MEGA_MUSHROOM_HEIGHT_SCALE.get(), ConfigRegistry.MEGA_MUSHROOM_WIDTH_SCALE.get());
        else if (hasMiniMushroom) {
            if (!hasSuperMushroom)
                ScaleTargets.setScale(entity, AttributesRegistry.DAMAGED_SCALE,
                        ConfigRegistry.MINI_MUSHROOM_HEIGHT_SCALE.get(), ConfigRegistry.MINI_MUSHROOM_WIDTH_SCALE.get());
        } else if (hasSuperMushroom)
            ScaleTargets.setScale(entity, AttributesRegistry.DAMAGED_SCALE, 1.0D, 1.0D);
        else if (ScaleTargets.shouldShrink(entity)) {
            double height = ConfigRegistry.SHRINK_HEIGHT_SCALE.get();
            double width = ConfigRegistry.SHRINK_WIDTH_SCALE.get();

            if (!ScaleTargets.hasScale(entity, AttributesRegistry.DAMAGED_SCALE, height, width)
                    && !ScaleTargets.blockedLastDamage(entity))
                ScaleTargets.setScale(entity, AttributesRegistry.DAMAGED_SCALE, height, width);
        }
    }

    public static double getShrinkHealth(LivingEntity entity) {
        if (!(entity instanceof Player))
            return entity.getMaxHealth() * ConfigRegistry.SHRINK_MOBS_AT_HEALTH.get();

        return Math.min(entity.getMaxHealth() * PLAYER_SHRINK_HEALTH_RATIO, ConfigRegistry.SHRINK_PLAYERS_AT_HEALTH.get());
    }

    public static void setScale(LivingEntity entity, ResourceLocation modifierId, double height, double width) {
        ScaleTargets.setModifier(entity, AttributesRegistry.EYE_HEIGHT_SCALE, modifierId, height);
        ScaleTargets.setModifier(entity, AttributesRegistry.HEIGHT_SCALE, modifierId, height);
        ScaleTargets.setModifier(entity, AttributesRegistry.WIDTH_SCALE, modifierId, width);
    }

    private static boolean shouldShrink(LivingEntity entity) {
        if (entity.getType().is(TagRegistry.DAMAGE_CANNOT_SHRINK))
            return false;
        if (TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_SUPER_MUSHROOM_OVERRIDE))
            return true;

        boolean isPlayer = entity instanceof Player;
        GameRules.Key<GameRules.BooleanValue> shrinkRule = isPlayer
                ? Marioverse.DAMAGE_SHRINKS_PLAYERS : Marioverse.DAMAGE_SHRINKS_ALL_MOBS;
        if (!entity.level().getGameRules().getBoolean(shrinkRule))
            return false;

        return entity.getHealth() <= ScaleTargets.getShrinkHealth(entity);
    }

    private static boolean blockedLastDamage(LivingEntity entity) {
        DamageSource source = entity.getLastDamageSource();
        return source != null && entity.isDamageSourceBlocked(source);
    }

    private static boolean hasScale(LivingEntity entity, ResourceLocation modifierId, double height, double width) {
        return ScaleTargets.hasModifier(entity.getAttribute(AttributesRegistry.EYE_HEIGHT_SCALE), modifierId, height)
                && ScaleTargets.hasModifier(entity.getAttribute(AttributesRegistry.HEIGHT_SCALE), modifierId, height)
                && ScaleTargets.hasModifier(entity.getAttribute(AttributesRegistry.WIDTH_SCALE), modifierId, width);
    }

    private static boolean hasModifier(AttributeInstance attribute, ResourceLocation modifierId, double scale) {
        if (attribute == null)
            return true;

        AttributeModifier modifier = attribute.getModifier(modifierId);
        return modifier == null ? scale == 1.0D : modifier.amount() == scale - 1.0D;
    }

    private static void setModifier(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation modifierId, double scale) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null || ScaleTargets.hasModifier(instance, modifierId, scale))
            return;

        if (scale == 1.0D)
            instance.removeModifier(modifierId);
        else instance.addOrReplacePermanentModifier(new AttributeModifier(modifierId, scale - 1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
