package com.wenxin2.marioverse.client.renderers.flags;

import com.wenxin2.marioverse.integration.sable_compat.SableProvider;
import com.wenxin2.marioverse.integration.weather_compat.FlagWind;
import com.wenxin2.marioverse.integration.weather_compat.WeatherWindProvider;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2f;

@OnlyIn(Dist.CLIENT)
public class FlagWave {
    public static final float FLAG_LENGTH = 20.0F;
    public static final float MAX_AMPLITUDE = 8.0F;
    private static final Map<BlockEntity, FlagWave> WAVES = new WeakHashMap<>();
    private static final float MAX_FOLD = 65.0F * Mth.DEG_TO_RAD;
    private static final float INDOOR_STRENGTH = 0.08F;
    private static final float INDOOR_SPEED = 0.06F;
    private static final float MIN_TURN_EXPOSURE = 0.25F;
    private static final float MAX_SWAY = 5.0F * Mth.DEG_TO_RAD;
    private static final float MAX_LEAN = 50.0F * Mth.DEG_TO_RAD;
    private static final float CALM_VARIATION = 0.45F;
    private static final float WINDY_VARIATION = 0.25F;
    private static final float LULL_WEIGHT = 0.65F;
    private static final double LULL_TICKS = 120.0;
    private static final double FLUTTER_TICKS = 35.0;
    private static final long LULL_SEED = 7919L;
    private static final double SAMPLE_TICKS = 10.0;
    private static final double SNAP_TICKS = 40.0;
    private final long gustSeed;
    private final double seed;
    private double lastUpdate = Double.NaN;
    private double lastSample;
    private float targetStrength;
    private float targetSpeed;
    private float targetX;
    private float targetZ;
    private float strength;
    private float speed;
    private float windX;
    private float windZ;
    private float phase;
    private float amplitude;
    private float turn;
    private float windHeading;
    private boolean turnsWithWind;
    private boolean fromWeatherMod;

    private FlagWave(BlockPos pos) {
        this.gustSeed = Mth.getSeed(pos);
        this.seed = Math.floorMod(this.gustSeed, 1024L) / 1024.0 * Mth.TWO_PI;
        this.phase = (float) this.seed;
    }

    @Nullable
    public static FlagWave get(BlockEntity blockEntity) {
        return ConfigRegistry.FLAG_WAVING.get() ? WAVES.get(blockEntity) : null;
    }

    @Nullable
    public static FlagWave update(BlockEntity blockEntity, BlockPos flagPos, float rotation, float partialTick) {
        Level level = blockEntity.getLevel();
        if (level == null || !ConfigRegistry.FLAG_WAVING.get())
            return null;

        FlagWave wave = WAVES.computeIfAbsent(blockEntity, key -> new FlagWave(key.getBlockPos()));
        wave.tick(level, flagPos, rotation, level.getGameTime() + (double) partialTick);
        return wave;
    }

    public float phase() {
        return this.phase;
    }

    public float amplitude() {
        return this.amplitude;
    }

    public float turn() {
        return this.turn;
    }

    public float angle(float distance) {
        float slope = this.offsetAt(distance + 0.5F) - this.offsetAt(distance - 0.5F);
        return MAX_FOLD * (float) Math.tanh(slope / MAX_FOLD);
    }

    public Vector2f bend(float distance) {
        Vector2f bend = new Vector2f();
        for (int column = 0; column < distance; column++) {
            float length = Math.min(distance - column, 1.0F);
            float angle = this.angle(column + 0.5F);
            bend.add(Mth.cos(angle) * length, Mth.sin(angle) * length);
        }
        return bend;
    }

    private void tick(Level level, BlockPos pos, float rotation, double time) {
        int frameRate = ConfigRegistry.FLAG_WAVE_FRAME_RATE.get();
        double frameTime = frameRate == 0 ? time : Math.floor(time * frameRate / 20.0) * 20.0 / frameRate;
        double delta = frameTime - this.lastUpdate;

        if (delta <= 0.0 && delta > -SNAP_TICKS) {
            this.lastUpdate = frameTime;
            return;
        }

        boolean snap = !(delta > 0.0 && delta < SNAP_TICKS);
        if (snap || Math.abs(frameTime - this.lastSample) >= SAMPLE_TICKS) {
            this.sample(level, pos);
            this.lastSample = frameTime;
        }

        float blend = snap ? 1.0F : (float) (1.0 - Math.exp(-delta / 30.0));
        this.strength = Mth.lerp(blend, this.strength, this.targetStrength);
        this.speed = Mth.lerp(blend, this.speed, this.targetSpeed);
        this.windX = Mth.lerp(blend, this.windX, this.targetX);
        this.windZ = Mth.lerp(blend, this.windZ, this.targetZ);

        float gust = this.getGust(frameTime);
        float gusting = Mth.clamp(this.strength * gust, 0.0F, FlagWind.MAX_STRENGTH);
        float configStrength = ConfigRegistry.FLAG_WAVE_STRENGTH.get().floatValue();

        float waveSpeed = this.fromWeatherMod ? this.speed : this.speed * gust;

        if (!snap)
            this.phase = (this.phase + (float) delta * waveSpeed) % Mth.TWO_PI;
        this.amplitude = (0.4F + 2.8F * gusting) * configStrength;

        float targetTurn;
        if (this.turnsWithWind) {
            float sway = MAX_SWAY * gusting * configStrength * (float) Math.sin(frameTime * 0.09 + this.seed);
            targetTurn = this.windHeading - rotation + sway;
        } else {
            float crosswind = Mth.sin(rotation) * this.windZ - Mth.cos(rotation) * this.windX;
            targetTurn = MAX_LEAN * Mth.clamp(crosswind * gusting * configStrength, -1.0F, 1.0F);
        }

        float turnBlend = snap ? 1.0F : (float) (1.0 - Math.exp(-delta * Mth.lerp(gusting, 0.03F, 0.12F)));
        this.turn = FlagWave.wrapRadians(this.turn + FlagWave.wrapRadians(targetTurn - this.turn) * turnBlend);
        this.lastUpdate = frameTime;
    }

    private void sample(Level level, BlockPos pos) {
        BlockPos worldPos = pos;
        boolean onSubLevel = SableProvider.isLoaded() && SableProvider.isPlotPos(level, pos);

        if (onSubLevel) {
            BlockPos subLevelPos = SableProvider.toWorldPos(level, pos);
            if (subLevelPos != null)
                worldPos = subLevelPos;
        }

        FlagWind wind = WeatherWindProvider.getWind(level, worldPos);
        Vec3 direction = new Vec3(wind.directionX(), 0.0, wind.directionZ());
        if (onSubLevel)
            direction = SableProvider.toLocalDirection(level, pos, direction);

        float exposure = level.getBrightness(LightLayer.SKY, worldPos) / (float) level.getMaxLightLevel();
        exposure *= exposure;
        this.targetStrength = Mth.lerp(exposure, Math.min(INDOOR_STRENGTH, wind.strength()), wind.strength());
        this.targetSpeed = Mth.lerp(exposure, Math.min(INDOOR_SPEED, wind.waveSpeed()), wind.waveSpeed());
        this.fromWeatherMod = wind.fromWeatherMod();
        this.targetX = (float) direction.x * exposure;
        this.targetZ = (float) direction.z * exposure;

        boolean canTurn = wind.fromWeatherMod() && exposure >= MIN_TURN_EXPOSURE;
        if (canTurn && direction.horizontalDistanceSqr() > 1.0E-4) {
            this.windHeading = (float) Math.atan2(-direction.x, -direction.z);
            this.turnsWithWind = true;
        } else if (!canTurn)
            this.turnsWithWind = false;
    }

    private float getGust(double time) {
        float variation = Mth.clampedMap(this.strength, WeatherWindProvider.CLEAR_STRENGTH, WeatherWindProvider.RAIN_STRENGTH,
                CALM_VARIATION, WINDY_VARIATION);
        float lull = FlagWave.noise(time / LULL_TICKS, LULL_SEED);
        float flutter = FlagWave.noise(time / FLUTTER_TICKS, this.gustSeed);
        return 1.0F + variation * Mth.lerp(LULL_WEIGHT, flutter, lull);
    }

    private static float noise(double position, long seed) {
        long start = Mth.lfloor(position);
        float progress = (float) Mth.smoothstep(position - start);
        return Mth.lerp(progress, FlagWave.randomValue(start, seed), FlagWave.randomValue(start + 1L, seed));
    }

    private static float randomValue(long index, long seed) {
        long hash = HashCommon.murmurHash3(seed + index * 0x9E3779B97F4A7C15L);
        return (hash >>> 40) / 8388608.0F - 1.0F;
    }

    private static float wrapRadians(float angle) {
        return (float) Math.IEEEremainder(angle, Math.PI * 2.0);
    }

    private float offsetAt(float distance) {
        float progress = Mth.clamp(distance / FLAG_LENGTH, 0.0F, 1.0F);
        float envelope = progress * (2.0F - progress);
        return envelope * this.amplitude * (float) (Math.sin(distance * 0.45F - this.phase)
                + 0.35 * Math.sin(distance * 0.8F - 2.0F * this.phase + 1.3F));
    }
}
