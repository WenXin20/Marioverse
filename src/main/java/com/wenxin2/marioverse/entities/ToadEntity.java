package com.wenxin2.marioverse.entities;

import com.mojang.serialization.Dynamic;
import com.wenxin2.marioverse.entities.ai.ToadGoalPackages;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.MemoryRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ToadEntity extends Villager implements GeoEntity {
    public static final String REACTION_CONTROLLER = "reaction_controller";
    public static final String BOUNCED = "bounced";
    public static final String CHEER = "cheer";
    public static final String WAVE = "wave";
    private static final RawAnimation BOUNCED_ANIM = RawAnimation.begin().thenPlay("misc.bounced");
    private static final RawAnimation CHEER_ANIM = RawAnimation.begin().thenLoop("misc.cheer");
    private static final RawAnimation PANIC_ANIM = RawAnimation.begin().thenLoop("move.panic");
    private static final RawAnimation SPAWN_ANIM = RawAnimation.begin().thenPlayAndHold("misc.spawn");
    private static final RawAnimation WAVE_ANIM = RawAnimation.begin().thenPlay("misc.wave");
    private static final int CHEER_MEMORY_TICKS = 100;
    private static final int SPAWN_TICKS = 10;
    private static final double CHEER_DISTANCE = 16.0;
    private static final double TALK_DISTANCE = 6.0;
    private static final EntityDataAccessor<Integer> EMOTION = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SPAWNING = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private ToadEmotion reaction = ToadEmotion.NEUTRAL;
    private int reactionTicks;

    public ToadEntity(EntityType<? extends Villager> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spawn_controller", 0, this::spawnController));
        controllers.add(new AnimationController<>(this, REACTION_CONTROLLER, 3, this::reactionController)
                .triggerableAnim(BOUNCED, BOUNCED_ANIM)
                .triggerableAnim(CHEER, CHEER_ANIM)
                .triggerableAnim(WAVE, WAVE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected Brain.Provider<Villager> brainProvider() {
        return Brain.provider(ToadGoalPackages.getMemories(), ToadGoalPackages.getSensors());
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
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (this.tickCount > SPAWN_TICKS && this.isSpawning())
            this.entityData.set(SPAWNING, false);
        if (this.reactionTicks > 0)
            this.reactionTicks--;
        this.updateEmotion();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);

        if (wasHurt)
            this.showEmotion(ToadEmotion.SHOCKED, 20);
        return wasHurt;
    }

    @Override
    public void onReputationEventFrom(ReputationEventType type, Entity entity) {
        super.onReputationEventFrom(type, entity);

        if (type == ReputationEventType.TRADE || type == ReputationEventType.ZOMBIE_VILLAGER_CURED)
            this.showEmotion(ToadEmotion.GRIN, 60);
        else if (type == ReputationEventType.VILLAGER_KILLED)
            this.showEmotion(ToadEmotion.SAD, 400);
    }

    @Override
    public boolean canBreed() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EMOTION, ToadEmotion.NEUTRAL.ordinal());
        builder.define(SPAWNING, false);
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
        this.entityData.set(SPAWNING, true);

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

    public ToadEmotion getEmotion() {
        return ToadEmotion.VALUES[this.entityData.get(EMOTION)];
    }

    public void showEmotion(ToadEmotion emotion, int duration) {
        if (this.level().isClientSide)
            return;

        this.reaction = emotion;
        this.reactionTicks = duration;
        this.updateEmotion();
    }

    public boolean isSpawning() {
        return this.entityData.get(SPAWNING);
    }

    public void bounceOnHead(LivingEntity stompingEntity) {
        stompingEntity.resetFallDistance();
        if (this.level().isClientSide || (this.reaction == ToadEmotion.SHOCKED && this.reactionTicks > 20))
            return;

        this.showEmotion(ToadEmotion.SHOCKED, 30);
        this.triggerAnim(REACTION_CONTROLLER, BOUNCED);
        this.playSound(SoundRegistry.BLOCK_BOUNCE.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    public static void cheerNearby(ServerLevel world, LivingEntity target) {
        for (ToadEntity toad : world.getEntitiesOfClass(ToadEntity.class, target.getBoundingBox().inflate(CHEER_DISTANCE))) {
            if (toad != target && toad.hasLineOfSight(target))
                toad.getBrain().setMemoryWithExpiry(MemoryRegistry.CHEER_TARGET.get(), target, CHEER_MEMORY_TICKS);
        }
    }

    private void updateEmotion() {
        ToadEmotion mood = this.getMood();
        boolean showsReaction = this.reactionTicks > 0 && (mood != ToadEmotion.SCARED || this.reaction == ToadEmotion.SHOCKED);

        this.entityData.set(EMOTION, (showsReaction ? this.reaction : mood).ordinal());
    }

    private ToadEmotion getMood() {
        Brain<Villager> brain = this.getBrain();

        if (this.isSleeping())
            return ToadEmotion.NEUTRAL;
        if (brain.isActive(Activity.PANIC) || brain.isActive(Activity.HIDE) || brain.isActive(Activity.PRE_RAID))
            return ToadEmotion.SCARED;
        if (brain.isActive(Activity.RAID)) {
            Raid raid = ((ServerLevel) this.level()).getRaidAt(this.blockPosition());
            return raid != null && raid.isVictory() ? ToadEmotion.GRIN : ToadEmotion.SCARED;
        }
        if (this.isTrading() || brain.isActive(Activity.PLAY))
            return ToadEmotion.HAPPY;

        LivingEntity target = brain.getMemory(MemoryModuleType.INTERACTION_TARGET).orElse(null);
        if (target == null || !this.closerThan(target, TALK_DISTANCE))
            return ToadEmotion.NEUTRAL;
        if (target instanceof Player)
            return ToadEmotion.CURIOUS;
        return target instanceof ToadEntity ? ToadEmotion.HAPPY : ToadEmotion.NEUTRAL;
    }

    private PlayState spawnController(AnimationState<ToadEntity> state) {
        return this.isSpawning() ? state.setAndContinue(SPAWN_ANIM) : PlayState.STOP;
    }

    private PlayState reactionController(AnimationState<ToadEntity> state) {
        return this.getEmotion() == ToadEmotion.SCARED && state.isMoving() ? state.setAndContinue(PANIC_ANIM) : PlayState.STOP;
    }
}