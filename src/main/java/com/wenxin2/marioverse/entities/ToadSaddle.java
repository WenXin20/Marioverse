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

public class ToadSaddle {
    private static final String TAG = "marioverse:toad_saddle";

    public static void equip(Entity mount) {
        if (mount.level().isClientSide || !(mount instanceof Saddleable saddleable) || saddleable.isSaddled())
            return;

        boolean hasSteering = ToadSaddle.getSteering(mount) != null;
        if (!hasSteering && mount.getSlot(AbstractHorse.EQUIPMENT_SLOT_OFFSET) == SlotAccess.NULL)
            return;

        ItemStack saddle = new ItemStack(Items.SADDLE);
        saddle.set(DataComponentRegistry.TOAD_SADDLE.get(), true);
        saddleable.equipSaddle(saddle, SoundSource.NEUTRAL);

        if (hasSteering)
            mount.getPersistentData().putBoolean(TAG, true);
    }

    public static void remove(Entity mount) {
        if (mount.level().isClientSide)
            return;

        SlotAccess slot = mount.getSlot(AbstractHorse.EQUIPMENT_SLOT_OFFSET);
        if (ToadSaddle.isToadSaddle(slot.get()))
            slot.set(ItemStack.EMPTY);

        ItemBasedSteering steering = ToadSaddle.getSteering(mount);
        if (steering != null && mount.getPersistentData().getBoolean(TAG)) {
            steering.setSaddle(false);
            mount.getPersistentData().remove(TAG);
        }
    }

    public static boolean isToadSaddle(ItemStack stack) {
        return stack.getOrDefault(DataComponentRegistry.TOAD_SADDLE.get(), false);
    }

    @Nullable
    private static ItemBasedSteering getSteering(Entity mount) {
        return mount instanceof SteeringHolder holder ? holder.mv$getSteering() : null;
    }
}