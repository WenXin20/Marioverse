package com.wenxin2.marioverse.integration.weather_compat;

import com.mak74ik.tailwind.wind.WindField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CreateTailwindCompat {
    private static final double STORM_WIND_SPEED = 15.0;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        if (WindField.get(level) == null)
            return null;

        Vec3 wind = WindField.sample(level, Vec3.atCenterOf(pos));
        double speed = wind.horizontalDistance() / STORM_WIND_SPEED;
        return FlagWind.of(speed, WeatherWindProvider.getWaveSpeedForWind(speed), wind.x, wind.z, true);
    }
}
