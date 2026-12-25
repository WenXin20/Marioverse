package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.ai.sensors.ToadBabiesSensor;
import com.wenxin2.marioverse.entities.ai.sensors.ToadHostilesSensor;
import com.wenxin2.marioverse.entities.ai.sensors.ToadHurtBySensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.neoforged.neoforge.registries.DeferredHolder;

public class SensorRegistry {
    public static final DeferredHolder<SensorType<?>, SensorType<ToadBabiesSensor>> TOAD_BABIES;
    public static final DeferredHolder<SensorType<?>, SensorType<ToadHostilesSensor>> TOAD_HOSTILES;
    public static final DeferredHolder<SensorType<?>, SensorType<ToadHurtBySensor>> TOAD_HURT_BY;

    static {
        TOAD_BABIES = Marioverse.SENSORS.register("toad_babies", () -> new SensorType<>(ToadBabiesSensor::new));
        TOAD_HOSTILES = Marioverse.SENSORS.register("toad_hostiles", () -> new SensorType<>(ToadHostilesSensor::new));
        TOAD_HURT_BY = Marioverse.SENSORS.register("toad_hurt_by", () -> new SensorType<>(ToadHurtBySensor::new));
    }

    public static void init() {}
}