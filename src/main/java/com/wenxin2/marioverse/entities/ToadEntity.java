package com.wenxin2.marioverse.entities;

import com.mojang.serialization.Dynamic;
import com.wenxin2.marioverse.entities.ai.ToadGoalPackages;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ToadEntity extends Villager implements GeoEntity {
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public ToadEntity(EntityType<? extends Villager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected Brain.Provider<Villager> brainProvider() {
        return Brain.provider(Villager.MEMORY_TYPES, ToadGoalPackages.getSensors());
    }

    @Override
    @SuppressWarnings("unchecked")
    protected Brain<?> makeBrain(Dynamic<?> dynamic) {
        Brain<Villager> brain = (Brain<Villager>) super.makeBrain(dynamic);

        ToadGoalPackages.addGoals(brain, this.isBaby());
        return brain;
    }

    @Override
    public void refreshBrain(ServerLevel world) {
        super.refreshBrain(world);
        ToadGoalPackages.addGoals(this.getBrain(), this.isBaby());
    }

    @Override
    public boolean canBreed() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, ToadVariants.NORMAL);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Variant", this.getToadVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("Variant"))
            this.setToadVariant(tag.getString("Variant"));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        if (this.getToadVariant().equals(ToadVariants.NORMAL))
            this.setToadVariant(Util.getRandom(ToadVariants.COLORS, this.random));

        return super.finalizeSpawn(world, difficulty, spawnType, spawnData);
    }

    @Nullable
    @Override
    public ToadEntity getBreedOffspring(ServerLevel world, AgeableMob otherParent) {
        ToadEntity toad = EntityRegistry.TOAD.get().create(world);

        if (toad != null)
            toad.finalizeSpawn(world, world.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.BREEDING, null);
        return toad;
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack stack = new ItemStack(ItemRegistry.TOAD_SPAWN_EGG.get());

        if (this.isSpecialVariant())
            stack.set(DataComponentRegistry.VARIANT.get(), this.getToadVariant());
        return stack;
    }

    @Override
    protected Component getTypeName() {
        if (this.isSpecialVariant())
            return Component.translatable(this.getType().getDescriptionId() + "." + this.getToadVariant());
        return this.getType().getDescription();
    }

    public String getToadVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setToadVariant(String variant) {
        boolean isValid = ToadVariants.COLORS.contains(variant) || variant.equals(ToadVariants.TOADETTE)
                || variant.equals(ToadVariants.TOADSWORTH);
        this.entityData.set(VARIANT, isValid ? variant : ToadVariants.NORMAL);
    }

    public boolean isSpecialVariant() {
        return this.getToadVariant().equals(ToadVariants.TOADETTE) || this.getToadVariant().equals(ToadVariants.TOADSWORTH);
    }

    public boolean showsProfession() {
        return !this.isBaby() && this.getVillagerData().getProfession() != VillagerProfession.NONE;
    }
}