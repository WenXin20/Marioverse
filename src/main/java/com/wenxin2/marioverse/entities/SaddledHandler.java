package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.registries.DataComponentRegistry;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public class SaddledHandler {
    private static final String SADDLED_BY_TOAD = "marioverse:saddled_by_toad";

    public static void equip(Entity mount) {
        if (mount.level().isClientSide || !(mount instanceof Saddleable saddleable) || saddleable.isSaddled())
            return;

        boolean hasSteering = SaddledHandler.getSteering(mount) != null;
        if (!hasSteering && mount.getSlot(AbstractHorse.EQUIPMENT_SLOT_OFFSET) == SlotAccess.NULL)
            return;

        ItemStack saddle = new ItemStack(Items.SADDLE);
        saddle.set(DataComponentRegistry.SADDLED_BY_TOAD.get(), true);
        saddleable.equipSaddle(saddle, SoundSource.NEUTRAL);

        if (hasSteering)
            mount.getPersistentData().putBoolean(SADDLED_BY_TOAD, true);
    }

    public static void remove(Entity mount) {
        if (mount.level().isClientSide)
            return;

        SlotAccess slot = mount.getSlot(AbstractHorse.EQUIPMENT_SLOT_OFFSET);
        if (SaddledHandler.isSaddle(slot.get()))
            slot.set(ItemStack.EMPTY);

        ItemBasedSteering steering = SaddledHandler.getSteering(mount);
        if (steering != null && mount.getPersistentData().getBoolean(SADDLED_BY_TOAD)) {
            steering.setSaddle(false);
            mount.getPersistentData().remove(SADDLED_BY_TOAD);
        }
    }

    public static boolean isSaddle(ItemStack stack) {
        return stack.getOrDefault(DataComponentRegistry.SADDLED_BY_TOAD.get(), false);
    }

    @Nullable
    private static ItemBasedSteering getSteering(Entity mount) {
        return mount instanceof Steerable holder ? holder.mv$getSteering() : null;
    }
}