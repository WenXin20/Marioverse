package com.wenxin2.marioverse.entities.variants;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

public interface SpawnCondition {
    Map<ResourceLocation, MapCodec<? extends SpawnCondition>> TYPES = Map.of(
            InBiome.TYPE, InBiome.CODEC,
            InStructure.TYPE, InStructure.CODEC,
            MoonBrightness.TYPE, MoonBrightness.CODEC);
    Codec<SpawnCondition> CODEC = ResourceLocation.CODEC
            .validate(type -> TYPES.containsKey(type) ? DataResult.success(type)
                    : DataResult.error(() -> "Unknown spawn condition: " + type))
            .dispatch("type", SpawnCondition::type, TYPES::get);

    ResourceLocation type();

    boolean matches(ServerLevelAccessor world, BlockPos pos);

    record InBiome(HolderSet<Biome> biomes) implements SpawnCondition {
        public static final ResourceLocation TYPE = ResourceLocation.withDefaultNamespace("biome");
        public static final MapCodec<InBiome> CODEC = RegistryCodecs.homogeneousList(Registries.BIOME)
                .fieldOf("biomes").xmap(InBiome::new, InBiome::biomes);

        @Override
        public ResourceLocation type() {
            return TYPE;
        }

        @Override
        public boolean matches(ServerLevelAccessor world, BlockPos pos) {
            return this.biomes.contains(world.getBiome(pos));
        }
    }

    record InStructure(HolderSet<Structure> structures) implements SpawnCondition {
        public static final ResourceLocation TYPE = ResourceLocation.withDefaultNamespace("structure");
        public static final MapCodec<InStructure> CODEC = RegistryCodecs.homogeneousList(Registries.STRUCTURE)
                .fieldOf("structures").xmap(InStructure::new, InStructure::structures);

        @Override
        public ResourceLocation type() {
            return TYPE;
        }

        @Override
        public boolean matches(ServerLevelAccessor world, BlockPos pos) {
            StructureManager manager = world.getLevel().structureManager();

            if (world instanceof WorldGenRegion region)
                manager = manager.forWorldGenRegion(region);
            return manager.getStructureWithPieceAt(pos, this.structures).isValid();
        }
    }

    record MoonBrightness(MinMaxBounds.Doubles range) implements SpawnCondition {
        public static final ResourceLocation TYPE = ResourceLocation.withDefaultNamespace("moon_brightness");
        public static final MapCodec<MoonBrightness> CODEC = MinMaxBounds.Doubles.CODEC
                .fieldOf("range").xmap(MoonBrightness::new, MoonBrightness::range);

        @Override
        public ResourceLocation type() {
            return TYPE;
        }

        @Override
        public boolean matches(ServerLevelAccessor world, BlockPos pos) {
            return this.range.matches(world.getMoonBrightness());
        }
    }
}