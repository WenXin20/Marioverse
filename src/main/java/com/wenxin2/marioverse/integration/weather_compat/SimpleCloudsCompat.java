package com.wenxin2.marioverse.integration.weather_compat;

import dev.nonamecrackers2.simpleclouds.api.SimpleCloudsAPI;
import dev.nonamecrackers2.simpleclouds.api.common.cloud.ScAPICloudType;
import dev.nonamecrackers2.simpleclouds.api.common.world.ScAPICloudManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

public class SimpleCloudsCompat {
    private static final float CLOUD_SCALE = 8.0F;
    private static final float STORM_EDGE = 0.8F;
    private static final float STORM_FADE = 0.2F;

    @Nullable
    public static FlagWind getWind(Level level, BlockPos pos) {
        ScAPICloudManager clouds = SimpleCloudsAPI.getApi().getCloudManager(level);
        Vector2f direction = clouds.calculateWindDirection();
        float x = pos.getX() + 0.5F;
        float z = pos.getZ() + 0.5F;

        if (clouds.shouldUseVanillaWeather())
            return SimpleCloudsCompat.getWind(clouds, direction, WeatherWindProvider.getVanillaStrength(level));

        float rain = clouds.getRainLevel(x, pos.getY() + 0.5F, z);
        Pair<? extends ScAPICloudType, Float> cloud = clouds.getCloudTypeAtPosition(x / CLOUD_SCALE, z / CLOUD_SCALE);
        float thunder = cloud.getLeft().weatherType().includesThunder()
                ? Mth.clamp((STORM_EDGE - cloud.getRight()) / STORM_FADE, 0.0F, 1.0F) : 0.0F;
        return SimpleCloudsCompat.getWind(clouds, direction, WeatherWindProvider.getStrength(rain, thunder));
    }

    private static FlagWind getWind(ScAPICloudManager clouds, Vector2f direction, float weatherStrength) {
        float cloudSpeed = clouds.getCloudSpeed();
        float breeze = 0.05F * Mth.clamp(cloudSpeed - 1.0F, -1.0F, 4.0F);
        return FlagWind.of(weatherStrength + breeze, WeatherWindProvider.getWaveSpeed(weatherStrength) * cloudSpeed,
                direction.x, direction.y, true);
    }
}
