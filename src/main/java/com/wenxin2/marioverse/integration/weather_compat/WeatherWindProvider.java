package com.wenxin2.marioverse.integration.weather_compat;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

public class WeatherWindProvider {
    public static final float CLEAR_STRENGTH = 0.2F;
    public static final float RAIN_STRENGTH = 0.5F;
    private static final float STORM_STRENGTH = 0.9F;
    private static final float CLEAR_WAVE_SPEED = 0.11F;
    private static final float RAIN_WAVE_SPEED = 0.3F;
    private static final float STORM_WAVE_SPEED = 0.52F;
    private static final List<Source> SOURCES = List.of(
            new Source("pmweather", (level, pos) -> PMWeatherCompat.getWind(level, pos)),
            new Source("weather2", (level, pos) -> Weather2Compat.getWind(level, pos)),
            new Source("livingwind", (level, pos) -> LivingWindCompat.getWind(level, pos)),
            new Source("create_tailwind", (level, pos) -> CreateTailwindCompat.getWind(level, pos)),
            new Source("simpleclouds", (level, pos) -> SimpleCloudsCompat.getWind(level, pos)),
            new Source("confluence", (level, pos) -> ConfluenceCompat.getWind(level, pos)),
            new Source("windy", (level, pos) -> WindyCompat.getWind(level, pos)));

    public static FlagWind getWind(Level level, BlockPos pos) {
        if (!ConfigRegistry.FLAG_WEATHER_REACTIONS.get())
            return WeatherWindProvider.getVanillaWind(level, CLEAR_STRENGTH);

        if (ConfigRegistry.FLAG_WEATHER_MOD_COMPAT.get()) {
            for (Source source : SOURCES) {
                FlagWind wind = source.getWind(level, pos);
                if (wind != null)
                    return wind;
            }
        }

        return WeatherWindProvider.getVanillaWind(level, WeatherWindProvider.getVanillaStrength(level));
    }

    public static FlagWind getVanillaWind(Level level, float strength) {
        double angle = level.getGameTime() * 0.0005 + Math.sin(level.getGameTime() * 0.0021) * 0.6;
        return FlagWind.of(strength, WeatherWindProvider.getWaveSpeed(strength), Math.cos(angle), Math.sin(angle), false);
    }

    public static float getVanillaStrength(Level level) {
        return WeatherWindProvider.getStrength(level.getRainLevel(1.0F), level.getThunderLevel(1.0F));
    }

    public static float getStrength(float rain, float thunder) {
        float strength = Mth.lerp(Mth.clamp(rain, 0.0F, 1.0F), CLEAR_STRENGTH, RAIN_STRENGTH);
        return Mth.lerp(Mth.clamp(thunder, 0.0F, 1.0F), strength, STORM_STRENGTH);
    }

    public static float getWaveSpeed(float weatherStrength) {
        if (weatherStrength < RAIN_STRENGTH)
            return Mth.map(weatherStrength, CLEAR_STRENGTH, RAIN_STRENGTH, CLEAR_WAVE_SPEED, RAIN_WAVE_SPEED);
        return Mth.map(weatherStrength, RAIN_STRENGTH, STORM_STRENGTH, RAIN_WAVE_SPEED, STORM_WAVE_SPEED);
    }

    public static double getWaveSpeedForWind(double windSpeed) {
        return Mth.lerp(windSpeed, FlagWind.MIN_WAVE_SPEED, STORM_WAVE_SPEED);
    }

    @FunctionalInterface
    private interface WindGetter {
        @Nullable
        FlagWind getWind(Level level, BlockPos pos);
    }

    private static class Source {
        private final String modId;
        private final WindGetter getter;
        private boolean enabled;
        private boolean logged;

        private Source(String modId, WindGetter getter) {
            this.modId = modId;
            this.getter = getter;
            this.enabled = ModList.get().isLoaded(modId);
        }

        @Nullable
        private FlagWind getWind(Level level, BlockPos pos) {
            if (!this.enabled)
                return null;

            try {
                return this.getter.getWind(level, pos);
            } catch (LinkageError error) {
                this.enabled = false;
                Marioverse.LOGGER.error("Disabled flag wind compat for {}, its wind code has changed", this.modId, error);
            } catch (RuntimeException exception) {
                if (!this.logged)
                    Marioverse.LOGGER.error("Failed to get flag wind from {}", this.modId, exception);
                this.logged = true;
            }
            return null;
        }
    }
}
