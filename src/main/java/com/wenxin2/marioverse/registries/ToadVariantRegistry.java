package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.entities.variants.ToadVariant;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import org.jetbrains.annotations.Nullable;

public class ToadVariantRegistry {
    public static final ResourceKey<Registry<ToadVariant>> TOAD_VARIANT = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "toad_variant"));

    public static void registerRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(TOAD_VARIANT, ToadVariant.CODEC, ToadVariant.NETWORK_CODEC);
    }

    public static void bootstrap(BootstrapContext<ToadVariant> context) {
        for (String color : ToadVariants.COLORS)
            ToadVariantRegistry.register(context, color, new ToadVariant(ToadVariantRegistry.getAsset(color + "_toad"),
                    ToadVariant.DEFAULT_MODEL, Optional.empty(), List.of(new ToadVariant.SpawnRule(Optional.empty(), 0))));

        for (String special : List.of(ToadVariants.TOADETTE, ToadVariants.TOADSWORTH))
            ToadVariantRegistry.register(context, special, new ToadVariant(ToadVariantRegistry.getAsset(special),
                    ToadVariantRegistry.getAsset(special), Optional.of(Component.translatable("entity.marioverse.toad." + special)), List.of()));
    }

    public static Optional<ToadVariant> getVariant(RegistryAccess registries, String name) {
        return registries.registry(TOAD_VARIANT).flatMap(registry -> registry.getOptional(ToadVariantRegistry.getId(name)));
    }

    public static Optional<String> getRandomName(ServerLevelAccessor world, BlockPos pos, RandomSource random) {
        List<String> names = new ArrayList<>();
        int highest = Integer.MIN_VALUE;

        for (Holder.Reference<ToadVariant> variant : world.registryAccess().registryOrThrow(TOAD_VARIANT).holders().toList()) {
            OptionalInt priority = variant.value().getSpawnPriority(world, pos);

            if (priority.isEmpty() || priority.getAsInt() < highest)
                continue;
            if (priority.getAsInt() > highest)
                names.clear();
            highest = priority.getAsInt();
            names.add(ToadVariantRegistry.getName(variant.key().location()));
        }
        return Util.getRandomSafe(names, random);
    }

    @Nullable
    public static ResourceLocation getId(String name) {
        return name.contains(":") ? ResourceLocation.tryParse(name) : ResourceLocation.tryBuild(Marioverse.MOD_ID, name);
    }

    public static String getName(ResourceLocation id) {
        return id.getNamespace().equals(Marioverse.MOD_ID) ? id.getPath() : id.toString();
    }

    private static ResourceLocation getAsset(String name) {
        return ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/" + name);
    }

    private static void register(BootstrapContext<ToadVariant> context, String name, ToadVariant variant) {
        context.register(ResourceKey.create(TOAD_VARIANT, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, name)), variant);
    }
}