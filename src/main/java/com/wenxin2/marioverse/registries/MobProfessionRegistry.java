package com.wenxin2.marioverse.registries;

import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.data.MobProfession;
import com.wenxin2.marioverse.data.TradeSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

public class MobProfessionRegistry {
    public static final ResourceKey<Registry<MobProfession>> MOB_PROFESSION = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "mob_profession"));
    public static final List<VillagerProfession> TOAD_PROFESSIONS = List.of(VillagerProfession.ARMORER, VillagerProfession.BUTCHER,
            VillagerProfession.CARTOGRAPHER, VillagerProfession.CLERIC, VillagerProfession.FARMER, VillagerProfession.FISHERMAN,
            VillagerProfession.FLETCHER, VillagerProfession.LEATHERWORKER, VillagerProfession.LIBRARIAN, VillagerProfession.MASON,
            VillagerProfession.NITWIT, VillagerProfession.SHEPHERD, VillagerProfession.TOOLSMITH, VillagerProfession.WEAPONSMITH);

    public static void registerRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(MOB_PROFESSION, MobProfession.CODEC, MobProfession.CODEC);
    }

    public static void bootstrap(BootstrapContext<MobProfession> context) {
        for (VillagerProfession profession : TOAD_PROFESSIONS) {
            String name = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).getPath();
            ResourceLocation asset = ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "entity/toad/profession/" + name + "_toad");
            Map<String, ResourceKey<TradeSet>> tradeSets = new HashMap<>();

            for (int level = VillagerData.MIN_VILLAGER_LEVEL; level <= VillagerData.MAX_VILLAGER_LEVEL; level++) {
                if (profession != VillagerProfession.NITWIT)
                    tradeSets.put(String.valueOf(level), MobProfessionRegistry.getToadTradeSet(profession, level));
            }

            context.register(ResourceKey.create(MOB_PROFESSION, ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "toad/" + name)),
                    new MobProfession(HolderSet.direct(EntityRegistry.TOAD), profession, Optional.of(asset), Map.of(),
                            profession != VillagerProfession.NITWIT, tradeSets));
        }
    }

    public static Optional<MobProfession> getProfession(RegistryAccess registries, EntityType<?> entityType, VillagerProfession profession) {
        return registries.registry(MOB_PROFESSION).flatMap(registry -> registry.stream()
                .filter(mobProfession -> mobProfession.matches(entityType, profession)).findFirst());
    }

    public static ResourceKey<TradeSet> getToadTradeSet(VillagerProfession profession, int level) {
        return ResourceKey.create(TradeRegistry.TRADE_SET, Marioverse.id("toad/" + profession.name() + "/level_" + level));
    }
}