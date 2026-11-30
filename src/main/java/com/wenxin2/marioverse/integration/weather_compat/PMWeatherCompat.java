package com.wenxin2.marioverse.integration.weather_compat;

import dev.protomanly.pmweather.event.GameBusClientEvents;
import dev.protomanly.pmweather.weather.WindEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class PMWeatherCompat {
    private static final double STORM_WIND_SPEED = 70.0;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        if (GameBusClientEvents.weatherHandler == null)
            return null;

        Vec3 wind = WindEngine.getWind(pos, level);
        double speed = wind.horizontalDistance() / STORM_WIND_SPEED;
        return FlagWind.of(speed, WeatherWindProvider.getWaveSpeedForWind(speed), wind.x, wind.z, true);
    }
}
