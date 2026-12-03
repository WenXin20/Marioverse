package com.wenxin2.marioverse.utils;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.IceCubeEntity;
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

public class EntityResizing {
    public static void updatePowerUpScale(LivingEntity entity) {
        if (entity instanceof IceCubeEntity)
            return;

        boolean hasMegaMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_MEGA_MUSHROOM);
        boolean hasMiniMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_MINI_MUSHROOM);
        boolean hasSuperMushroom = TickEventHandlers.hasFlag(entity, DataAttachmentRegistry.HAS_SUPER_MUSHROOM);

        if (hasMegaMushroom)
            EntityResizing.setScale(entity, AttributesRegistry.DAMAGED_SCALE,
                    ConfigRegistry.MEGA_MUSHROOM_HEIGHT_SCALE.get(), ConfigRegistry.MEGA_MUSHROOM_WIDTH_SCALE.get());
        else if (hasMiniMushroom) {
            if (!hasSuperMushroom)
                EntityResizing.setScale(entity, AttributesRegistry.DAMAGED_SCALE,
                        ConfigRegistry.MINI_MUSHROOM_HEIGHT_SCALE.get(), ConfigRegistry.MINI_MUSHROOM_WIDTH_SCALE.get());
        } else if (hasSuperMushroom)
            EntityResizing.setScale(entity, AttributesRegistry.DAMAGED_SCALE, 1.0D, 1.0D);
        else if (EntityResizing.shouldShrink(entity)) {
            double height = ConfigRegistry.SHRINK_HEIGHT_SCALE.get();
            double width = ConfigRegistry.SHRINK_WIDTH_SCALE.get();

            if (!EntityResizing.hasScale(entity, AttributesRegistry.DAMAGED_SCALE, height, width)
                    && !EntityResizing.blockedLastDamage(entity))
                EntityResizing.setScale(entity, AttributesRegistry.DAMAGED_SCALE, height, width);
        }
    }

    public static void setScale(LivingEntity entity, ResourceLocation modifierId, double height, double width) {
        EntityResizing.setModifier(entity, AttributesRegistry.EYE_HEIGHT_SCALE, modifierId, height);
        EntityResizing.setModifier(entity, AttributesRegistry.HEIGHT_SCALE, modifierId, height);
        EntityResizing.setModifier(entity, AttributesRegistry.WIDTH_SCALE, modifierId, width);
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

        double thresholdHealth = isPlayer ? ConfigRegistry.SHRINK_PLAYERS_AT_HEALTH.get()
                : entity.getMaxHealth() * ConfigRegistry.SHRINK_MOBS_AT_HEALTH.get();
        return entity.getHealth() <= thresholdHealth;
    }

    private static boolean blockedLastDamage(LivingEntity entity) {
        DamageSource source = entity.getLastDamageSource();
        return source != null && entity.isDamageSourceBlocked(source);
    }

    private static boolean hasScale(LivingEntity entity, ResourceLocation modifierId, double height, double width) {
        return EntityResizing.hasModifier(entity.getAttribute(AttributesRegistry.EYE_HEIGHT_SCALE), modifierId, height)
                && EntityResizing.hasModifier(entity.getAttribute(AttributesRegistry.HEIGHT_SCALE), modifierId, height)
                && EntityResizing.hasModifier(entity.getAttribute(AttributesRegistry.WIDTH_SCALE), modifierId, width);
    }

    private static boolean hasModifier(AttributeInstance attribute, ResourceLocation modifierId, double scale) {
        if (attribute == null)
            return true;

        AttributeModifier modifier = attribute.getModifier(modifierId);
        return modifier == null ? scale == 1.0D : modifier.amount() == scale - 1.0D;
    }

    private static void setModifier(LivingEntity entity, Holder<Attribute> attribute, ResourceLocation modifierId, double scale) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null || EntityResizing.hasModifier(instance, modifierId, scale))
            return;

        if (scale == 1.0D)
            instance.removeModifier(modifierId);
        else instance.addOrReplacePermanentModifier(new AttributeModifier(modifierId, scale - 1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
