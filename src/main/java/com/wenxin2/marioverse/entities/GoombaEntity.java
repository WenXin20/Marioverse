package com.wenxin2.marioverse.entities;

import com.mojang.authlib.GameProfile;
import com.wenxin2.marioverse.entities.ai.controls.AmphibiousMoveControl;
import com.wenxin2.marioverse.entities.ai.goals.GoombaRideGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSitGoal;
import com.wenxin2.marioverse.entities.ai.goals.GoombaSleepGoal;
import com.wenxin2.marioverse.entities.ai.goals.LookAtEntityTagGoal;
import com.wenxin2.marioverse.entities.ai.goals.NearestAttackableTagGoal;
import com.wenxin2.marioverse.entities.spawn_rules.DaytimeSpawnRules;
import com.wenxin2.marioverse.entities.variants.GoombaVariants;
import com.wenxin2.marioverse.integration.CompatRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DamageTypeRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.PowerUpTypeRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.DyedItemUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.EquipableCarvedPumpkinBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GoombaEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Byte> DATA_ID_RIDE_FLAGS = SynchedEntityData
            .defineId(GoombaEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ID_SCARE_FLAGS = SynchedEntityData
            .defineId(GoombaEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ID_SIT_FLAGS = SynchedEntityData
            .defineId(GoombaEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> DATA_ID_SLEEP_FLAGS = SynchedEntityData
            .defineId(GoombaEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData
            .defineId(GoombaEntity.class, EntityDataSerializers.STRING);
    private static final double BUMP_PUSH = 0.35D;
    private static final double BUMP_LIFT = 0.2D;
    private static final double BUMP_HOP = 0.3D;
    private static final double BUMP_RECOIL = 0.08D;
    private static final double WAKE_DISTANCE = 3.0D;
    private static final double SNEAKING_WAKE_DISTANCE = 1.5D;
    private static final int DROWSY_LIGHT_LEVEL = 8;
    private static final int BITE_COOLDOWN = 20;
    public static final RawAnimation DEATH_ANIM = RawAnimation.begin().thenPlayAndHold("goomba.death");
    public static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("goomba.idle");
    public static final RawAnimation IDLE_SWIM_ANIM = RawAnimation.begin().thenLoop("goomba.idle_swim");
    public static final RawAnimation RUN_ANIM = RawAnimation.begin().thenLoop("goomba.run");
    public static final RawAnimation SCARE_ANIM = RawAnimation.begin().thenLoop("goomba.scared");
    public static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("goomba.sit");
    public static final RawAnimation SLEEP_ANIM = RawAnimation.begin().thenLoop("goomba.sleep");
    public static final RawAnimation SQUASH_ANIM = RawAnimation.begin().thenPlayAndHold("goomba.squash");
    public static final RawAnimation SWIM_ANIM = RawAnimation.begin().thenLoop("goomba.swim");
    public static final RawAnimation SWIM_SQUASH_ANIM = RawAnimation.begin().thenPlayAndHold("goomba.swim_squash");
    public static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("goomba.walk");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public boolean wasSleeping;
    private int biteCooldown;

    public GoombaEntity(EntityType<? extends GoombaEntity> type, Level world) {
        super(type, world);
        this.setPathfindingMalus(PathType.DOOR_OPEN, 1.0F);
        this.setPathfindingMalus(PathType.WATER, 1.0F);
        this.moveControl = new AmphibiousMoveControl(this, 85, 10, 0.6F, 1.0F, true);
        this.xpReward = 3;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.GOOMBA_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public void die(DamageSource source) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (source.is(DamageTypeRegistry.STOMP)
                || source.is(DamageTypeRegistry.PLAYER_STOMP))
            this.playSound(getStompSound(), 1.0F, pitch);
        else if (source.is(DamageTypeRegistry.MINI_GOOMBA_DEFEATED)
                || source.is(DamageTypeRegistry.PLAYER_MINI_GOOMBA_DEFEATED))
            this.playSound(SoundRegistry.MINI_GOOMBA_DEFEATED.get(), 1.0F, pitch);
        else this.playSound(SoundRegistry.GOOMBA_DEATH.get(), 1.0F, pitch);
        super.die(source);
    }

    @NotNull
    public SoundEvent getStompSound() {
        return SoundRegistry.GOOMBA_STOMP.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        this.playSound(SoundRegistry.GOOMBA_STEP.get(), 1.0F, pitch);
        super.playStepSound(pos, state);
    }

    protected SoundEvent getBumpSound() {
        return SoundRegistry.GOOMBA_BUMP.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundRegistry.GOOMBA_AMBIENT.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.2F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new MeleeAttackGoal(this, 0.6D, false));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(3, new LookAtEntityTagGoal(this, TagRegistry.GOOMBA_CAN_ATTACK, 8.0F, 1.0F));
        this.goalSelector.addGoal(1, new GoombaSitGoal(this, 0.25F, 1200, 3000, 300));
        this.goalSelector.addGoal(1, new GoombaSleepGoal(this, 0.1F, 2400, 6000));
        this.goalSelector.addGoal(6, new GoombaRideGoal(this, 0.01F));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(1, new NearestAttackableTagGoal(this, TagRegistry.GOOMBA_CAN_ATTACK, true));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "Death", this.getDeathTransitionTicks(), this::squashAnimController));
        controllers.add(new AnimationController<>(this, "Idle", 5, this::walkAnimController));
        controllers.add(new AnimationController<>(this, "Run", 5, this::walkAnimController));
        controllers.add(new AnimationController<>(this, "Scare", 5, this::scareAnimController));
        controllers.add(new AnimationController<>(this, "Squash", this.getDeathTransitionTicks(), this::squashAnimController));
        controllers.add(new AnimationController<>(this, "Swim", 15, this::walkAnimController));
        controllers.add(new AnimationController<>(this, "Walk", 5, this::walkAnimController));
        controllers.add(DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_BITE).transitionLength(1));
        controllers.add(DefaultAnimations.genericWalkController(this));
    }

    protected <E extends GeoAnimatable> PlayState walkAnimController(final AnimationState<E> event) {
        if ((this.isSitting() || (this.isPassenger() && !(this.getVehicle() instanceof LivingEntity))) && !this.isScared()) {
            event.setAndContinue(SIT_ANIM);
            return PlayState.CONTINUE;
        }

        if (this.isSleeping() && !this.isScared()) {
            event.setAndContinue(SLEEP_ANIM);
            return PlayState.CONTINUE;
        }

        if (this.isInWaterOrBubble()) {
            if (!this.isRunning() && !this.isWalking())
                event.setAndContinue(IDLE_SWIM_ANIM);
            else event.setAndContinue(SWIM_ANIM);
            return PlayState.CONTINUE;
        } else if (this.isRunning() && !this.isScared()) {
            event.setAndContinue(RUN_ANIM);
            return PlayState.CONTINUE;
        } else if (event.isMoving() && !this.isScared()) {
            event.setAndContinue(WALK_ANIM);
            return PlayState.CONTINUE;
        } else if (this.isScared()) {
            event.setAndContinue(SCARE_ANIM);
            return PlayState.CONTINUE;
        } else {
            event.setAndContinue(IDLE_ANIM);
            return PlayState.CONTINUE;
        }
    }

    protected <E extends GeoAnimatable> PlayState squashAnimController(final AnimationState<E> event) {
        if (this.dead) {
            if (this.getLastDamageSource() != null
                && (this.getLastDamageSource().is(DamageTypeRegistry.STOMP)
                    || this.getLastDamageSource().is(DamageTypeRegistry.PLAYER_STOMP))) {
                if (this.isInWaterOrBubble()) {
                    if (!this.isRunning() && !this.isWalking())
                        event.setAndContinue(SQUASH_ANIM);
                    else event.setAndContinue(SWIM_SQUASH_ANIM);
                } else event.setAndContinue(SQUASH_ANIM);
                return PlayState.CONTINUE;
            } else {
                event.setAndContinue(DEATH_ANIM);
                return PlayState.CONTINUE;
            }
        }
        return PlayState.STOP;
    }

    protected <E extends GeoAnimatable> PlayState scareAnimController(final AnimationState<E> event) {
        if (this.isScared()) {
            event.setAndContinue(SCARE_ANIM);
            return PlayState.CONTINUE;
        }
        return PlayState.STOP;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("RideFlags", this.entityData.get(DATA_ID_RIDE_FLAGS));
        tag.putByte("ScareFlags", this.entityData.get(DATA_ID_SCARE_FLAGS));
        tag.putByte("SitFlags", this.entityData.get(DATA_ID_SIT_FLAGS));
        tag.putByte("SleepFlags", this.entityData.get(DATA_ID_SLEEP_FLAGS));
        tag.putString("Variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_ID_RIDE_FLAGS, tag.getByte("RideFlags"));
        this.entityData.set(DATA_ID_SCARE_FLAGS, tag.getByte("ScareFlags"));
        this.entityData.set(DATA_ID_SIT_FLAGS, tag.getByte("SitFlags"));
        this.entityData.set(DATA_ID_SLEEP_FLAGS, tag.getByte("SleepFlags"));

        if (tag.contains("Variant"))
            this.setVariant(tag.getString("Variant"));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_RIDE_FLAGS, (byte)0);
        builder.define(DATA_ID_SCARE_FLAGS, (byte)0);
        builder.define(DATA_ID_SIT_FLAGS, (byte)0);
        builder.define(DATA_ID_SLEEP_FLAGS, (byte)0);
        builder.define(VARIANT, GoombaVariants.NORMAL);
    }

    public boolean isSitting() {
        return this.getSitFlag(8);
    }

    public boolean isSleeping() {
        return this.getSleepFlag(12);
    }

    public boolean isScared() {
        return this.getScareFlag(9);
    }

    public boolean isWalking() {
        return (this.getDeltaMovement().horizontalDistance() >= 0.01
                && this.getDeltaMovement().horizontalDistance() < 0.5)
                || this.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof RandomStrollGoal
                || this.walkDist > 0);
    }

    private boolean isRunning() {
        return this.isSprinting() || this.getSpeed() >= 0.5 || this.getDeltaMovement().horizontalDistance() >= 0.5
                || this.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof MeleeAttackGoal)
                || this.targetSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof NearestAttackableTargetGoal<?>);
    }

    private int scareDuration = 0;
    private int scareTime = 0;

    @Override
    public void tick() {
        super.tick();

        if (this.biteCooldown > 0)
            this.biteCooldown--;

        if (this.isScared()) {
            float scaleFactor = this.getBbHeight() * this.getBbWidth();
            int numParticles = (int) (scaleFactor * 5);
            double radius = this.getBbWidth() / 2;

            for (int i = 0; i < numParticles; i++) {
                // Calculate angle for each particle
                double angle = 2 * Math.PI * i / numParticles;
                // Calculate the X and Z offset using sine and cosine to spread in an ellipse
                double offsetX = Math.cos(angle) * radius;
                double offsetY = this.getBbHeight();
                double offsetZ = Math.sin(angle) * radius;

                double x = this.getX() + offsetX;
                double y = this.getY();
                double z = this.getZ() + offsetZ;

                this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), x, y, z, 0, 0, 0);
            }
        }

        if (this.isScared()) {
            if (scareTime == 0)
                scareDuration = 25 + this.random.nextInt(50);

            if (scareTime > scareDuration) {
                this.scare(Boolean.FALSE);
                this.sit(Boolean.FALSE);
                this.sleep(Boolean.FALSE);
                scareTime = 0;
            }
            scareTime++;
        }

//        if (this.isSleeping() || this.isSitting())
//            this.checkForCollisionsAndWakeUp();

        if (this.isInWaterOrBubble())
            this.ejectPassengers();
    }

    @Override
    public void baseTick() {
        int i = this.getAirSupply();

        super.baseTick();
        this.handleAirSupply(i);

        if (this.getTarget() != null)
            this.setSpeed(0.8F);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isSleeping() || this.isSitting()) {
            if (this.onGround())
                this.setDeltaMovement(Vec3.ZERO);
            else super.travel(Vec3.ZERO);
        } else if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        } else super.travel(travelVector);
    }

    @NotNull
    @Override
    protected PathNavigation createNavigation(Level world) {
        return new AmphibiousPathNavigation(this, world);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);

        if (random.nextFloat() < (this.level().getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int randomPowerUpInt = random.nextInt(6);
            int randomCharacterInt = random.nextInt(1);
            ItemStack stack = new ItemStack(ItemRegistry.HAT.get());

            if (randomPowerUpInt == 0) {
                stack.set(DataComponentRegistry.POWER_UP_TYPE, PowerUpTypeRegistry.FIRE_FLOWER);
                this.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, true);

                if (randomCharacterInt == 0)
                    this.setItemSlot(EquipmentSlot.HEAD, stack);
                else {
                    stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFCD00, true));
                    this.setItemSlot(EquipmentSlot.HEAD, stack);
                }
            } else if (randomPowerUpInt == 1) {
                stack.set(DataComponentRegistry.POWER_UP_TYPE, PowerUpTypeRegistry.ICE_FLOWER);
                this.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, true);

                if (randomCharacterInt == 0)
                    this.setItemSlot(EquipmentSlot.HEAD, stack);
                else {
                    stack.set(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFCD00, true));
                    this.setItemSlot(EquipmentSlot.HEAD, stack);
                }
            } else this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        }
    }

    @Override
    public boolean canTakeItem(ItemStack stack) {
        EquipmentSlot equipmentslot = this.getEquipmentSlotForItem(stack);
        return this.getItemBySlot(equipmentslot).isEmpty();
    }

    @NotNull
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && player.isCreative()
                && (player.getItemInHand(hand).getItem() instanceof ArmorItem
                || (player.getItemInHand(hand).getItem() instanceof BlockItem blockItem
                    && (blockItem.getBlock() instanceof SkullBlock
                        || blockItem.getBlock() instanceof EquipableCarvedPumpkinBlock)))) {
            this.equipItemIfPossible(player.getItemInHand(hand));
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverWorld, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        RandomSource random = serverWorld.getRandom();
        float chance = random.nextFloat();
        this.populateDefaultEquipmentSlots(random, difficulty);
        this.populateDefaultEquipmentEnchantments(serverWorld, random, difficulty);

        if (chance < 0.01F)
            this.setVariant(GoombaVariants.GOOMBELLA);
        else this.setVariant(GoombaVariants.NORMAL);

        if (groupData instanceof GoombaGroupData goombaGroupData) {
            if (goombaGroupData.canSpawnJockey) {
                if (random.nextDouble() < 0.05) {
                    List<Mob> nearbyEntities = serverWorld.getEntitiesOfClass(
                            Mob.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0),
                            entity -> entity.getType().is(TagRegistry.GOOMBA_CAN_RIDE) && !entity.isVehicle()
                    );

                    if (!nearbyEntities.isEmpty()) {
                        Mob mob = nearbyEntities.getFirst();
                        this.startRiding(mob);
                    }
                } else if (random.nextDouble() < 0.05) {
                    Optional<? extends Holder<EntityType<?>>> randomEntityHolder = serverWorld.registryAccess()
                            .registryOrThrow(Registries.ENTITY_TYPE)
                            .getTag(TagRegistry.GOOMBA_CAN_RIDE)
                            .flatMap(tag -> tag.getRandomElement(random));

                    if (randomEntityHolder.isPresent()) {
                        EntityType<?> entityType = randomEntityHolder.get().value();
                        Mob mob = (Mob) entityType.create(this.level());
                        if (mob != null) {
                            mob.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                            mob.finalizeSpawn(serverWorld, difficulty, MobSpawnType.JOCKEY, null);
                            this.startRiding(mob);
                            serverWorld.addFreshEntity(mob);
                        }
                    }
                }
            }
        }

        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localDate = LocalDate.now();
            int day = localDate.getDayOfMonth();
            int month = localDate.getMonth().getValue();

            boolean isChristmas = ((month == 12 && day >= 24) || (month == 1 && day <= 6)) && !ConfigRegistry.DISABLE_CHRISTMAS_HATS.get();
            boolean forceHats = ConfigRegistry.FORCE_CHRISTMAS_HATS.get();

            if (isChristmas || forceHats) {
                boolean appliedHat = false;

                if (random.nextFloat() < 0.40F) {
                    ItemStack hat = DyedItemUtils.createRandomlyDyed(ItemRegistry.CHRISTMAS_HAT.get(), DyeColor.RED, DyedItemUtils.DYED_HAT_CHANCE, random);
                    this.setItemSlot(EquipmentSlot.HEAD, hat);
                    appliedHat = true;
                }

                if (appliedHat)
                    this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.25F;
            }
        }

        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localDate = LocalDate.now();
            int day = localDate.getDayOfMonth();
            int month = localDate.getMonth().getValue();
            List<ServerPlayer> players = serverWorld.getLevel().players();

            boolean isHalloween = (month == 10 && day >= 30 && !ConfigRegistry.DISABLE_MOB_MASKS.get());
            boolean forceMasks = ConfigRegistry.FORCE_MOB_MASKS.get();

            Optional<Item> randomMask = BuiltInRegistries.ITEM
                    .getTag(TagRegistry.HALLOWEEN_MASKS)
                    .flatMap(tag -> tag.getRandomElement(random))
                    .map(Holder::value);

            if (isHalloween || forceMasks) {
                boolean appliedMask = false;

                if (random.nextFloat() < 0.25F) {
                    randomMask.ifPresent(item -> this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(item)));
                    appliedMask = this.getItemBySlot(EquipmentSlot.HEAD).is(TagRegistry.HALLOWEEN_MASKS);
                }

                if (random.nextFloat() < 0.15F) {
                    List<ItemStack> skulls = new ArrayList<>();
                    serverWorld.registryAccess().registryOrThrow(Registries.ITEM)
                            .getTagOrEmpty(ItemTags.SKULLS)
                            .forEach(holder -> {
                                Item item = holder.value();
                                skulls.add(new ItemStack(item));
                            });

                    if (!skulls.isEmpty()) {
                        ItemStack randomSkull = skulls.get(random.nextInt(skulls.size()));
                        if (randomSkull.getItem() instanceof PlayerHeadItem && !players.isEmpty()) {
                            ServerPlayer randomPlayer = players.get(random.nextInt(players.size()));
                            GameProfile playerProfile = randomPlayer.getGameProfile();
                            ItemStack playerHead = new ItemStack(Items.PLAYER_HEAD);
                            playerHead.set(DataComponents.PROFILE, new ResolvableProfile(playerProfile));
                            this.setItemSlot(EquipmentSlot.HEAD, playerHead);
                        } else {
                            this.setItemSlot(EquipmentSlot.HEAD, randomSkull);
                        }
                        appliedMask = true;
                    }
                }

                if (random.nextFloat() < 0.1F) {
                    if (!players.isEmpty()) {
                        ServerPlayer randomPlayer = players.get(random.nextInt(players.size()));
                        GameProfile playerProfile = randomPlayer.getGameProfile();
                        SkullBlockEntity.fetchGameProfile(randomPlayer.getUUID());
                        ItemStack playerHeadItem = new ItemStack(Items.PLAYER_HEAD);

                        playerHeadItem.set(DataComponents.PROFILE, new ResolvableProfile(playerProfile));

                        this.setItemSlot(EquipmentSlot.HEAD, playerHeadItem);
                        appliedMask = true;
                    }
                }

                if (random.nextFloat() < 0.05F) {
                    List<ItemStack> skulls = new ArrayList<>();
                    serverWorld.registryAccess().registryOrThrow(Registries.BLOCK)
                            .getTagOrEmpty(CompatRegistry.TF_TROPHIES)
                            .forEach(holder -> skulls.add(new ItemStack(holder.value())));

                    if (!skulls.isEmpty()) {
                        ItemStack randomTrophy = skulls.get(random.nextInt(skulls.size()));
                        this.setItemSlot(EquipmentSlot.HEAD, randomTrophy);
                        appliedMask = true;
                    }
                }

                if (appliedMask)
                    this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
            }
        }
        return super.finalizeSpawn(serverWorld, difficulty, spawnType, groupData);
    }

    public static boolean checkGoombaSpawnRules(EntityType<? extends Monster> entityType, ServerLevelAccessor serverWorld,
                                                MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return serverWorld.getDifficulty() != Difficulty.PEACEFUL
                && (MobSpawnType.ignoresLightRequirements(spawnType) || serverWorld.getBrightness(LightLayer.BLOCK, pos) == 0)
                && DaytimeSpawnRules.passesDaytimeChance(serverWorld, spawnType, pos, random)
                && Monster.checkMobSpawnRules(entityType, serverWorld, spawnType, pos, random);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @NotNull
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float height) {
        return new Vec3(0.0D, this.getBbHeight() - 0.1D, 0.0D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);

        if (wasHurt && (this.isSitting() || this.isSleeping())) {
            this.sit(Boolean.FALSE);
            this.sleep(Boolean.FALSE);
            this.scare(Boolean.TRUE);
        }
        return wasHurt;
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return false;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && this.isSleeping()) {
            if (!this.isCloseEnoughToWake(target))
                return;
            this.tryToScare();
        }
        super.setTarget(target);
    }


    @Override
    public boolean checkSpawnObstruction(LevelReader worldReader) {
        return worldReader.isUnobstructed(this);
    }

    protected void handleAirSupply(int airSupplyAmount) {
        if (this.isAlive() && this.isInWaterOrBubble())
            this.setAirSupply(airSupplyAmount);
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    protected void doPush(Entity entity) {
        this.checkForCollisionsAndWakeUp(entity);
        this.biteOnContact(entity);
        super.doPush(entity);
    }

    public void checkForCollisionsAndWakeUp(Entity entity) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (entity.isSpectator() || !(entity instanceof LivingEntity) || entity instanceof GoombaEntity)
            return;

        if ((!this.isSleeping() && !this.isSitting())
                || entity.getY() >= this.getY() + this.getEyeHeight()
                || !(entity.getDeltaMovement().horizontalDistance() > 0.1))
            return;

        if (entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR))
            return;

        Vec3 awayFromGoomba = new Vec3(entity.getX() - this.getX(), 0.0D, entity.getZ() - this.getZ());
        if (awayFromGoomba.lengthSqr() < 1.0E-4D)
            awayFromGoomba = entity.getDeltaMovement().multiply(-1.0D, 0.0D, -1.0D);
        awayFromGoomba = awayFromGoomba.normalize();
        double sizeRatio = Mth.clamp(this.getBbWidth() / entity.getBbWidth(), 0.5D, 2.0D);

        entity.setDeltaMovement(awayFromGoomba.x * BUMP_PUSH * sizeRatio,
                Math.max(entity.getDeltaMovement().y, BUMP_LIFT),
                awayFromGoomba.z * BUMP_PUSH * sizeRatio);
        entity.hurtMarked = true;

        if (this.onGround()) {
            this.setDeltaMovement(-awayFromGoomba.x * BUMP_RECOIL / sizeRatio, BUMP_HOP,
                    -awayFromGoomba.z * BUMP_RECOIL / sizeRatio);
            this.hurtMarked = true;
        }

        this.playSound(this.getBumpSound(), 1.0F, pitch);
        this.tryToScare();
    }

    public void sit(boolean isSitting) {
        this.setSitFlag(8, isSitting);
    }

    private boolean getSitFlag(int i) {
        return (this.entityData.get(DATA_ID_SIT_FLAGS) & i) != 0;
    }

    public void tryToSit() {
        if (!this.isInWaterOrBubble()) {
            this.sit(Boolean.TRUE);
            this.stopInPlace();
        }
    }

    private void setSitFlag(int i, boolean b) {
        byte b0 = this.entityData.get(DATA_ID_SIT_FLAGS);
        if (b) {
            this.entityData.set(DATA_ID_SIT_FLAGS, (byte)(b0 | i));
        } else {
            this.entityData.set(DATA_ID_SIT_FLAGS, (byte)(b0 & ~i));
        }
    }

    public void sleep(boolean isSleeping) {
        this.setSleepFlag(12, isSleeping);
    }

    private boolean getSleepFlag(int i) {
        return (this.entityData.get(DATA_ID_SLEEP_FLAGS) & i) != 0;
    }

    public void tryToSleep() {
        if (!this.isInWaterOrBubble()) {
            this.sit(Boolean.FALSE);
            this.sleep(Boolean.TRUE);
            this.stopInPlace();
        }
    }

    private void setSleepFlag(int i, boolean b) {
        byte b1 = this.entityData.get(DATA_ID_SLEEP_FLAGS);
        if (b) {
            this.entityData.set(DATA_ID_SLEEP_FLAGS, (byte)(b1 | i));
        } else {
            this.entityData.set(DATA_ID_SLEEP_FLAGS, (byte)(b1 & ~i));
        }
    }

    public boolean wasSleeping() {
        return wasSleeping;
    }

    public void setWasSleeping(boolean wasSleeping) {
        this.wasSleeping = wasSleeping;
    }

    public void scare(boolean isScared) {
        this.setScareFlag(9, isScared);
    }

    private boolean getScareFlag(int i) {
        return (this.entityData.get(DATA_ID_SCARE_FLAGS) & i) != 0;
    }

    public void tryToScare() {
        if (!this.isInWaterOrBubble()) {
            this.sit(Boolean.FALSE);
            this.sleep(Boolean.FALSE);
            this.scare(Boolean.TRUE);
            this.stopInPlace();
        }
    }

    private void setScareFlag(int i, boolean b) {
        byte b1 = this.entityData.get(DATA_ID_SCARE_FLAGS);
        if (b) {
            this.entityData.set(DATA_ID_SCARE_FLAGS, (byte)(b1 | i));
        } else {
            this.entityData.set(DATA_ID_SCARE_FLAGS, (byte)(b1 & ~i));
        }
    }

    public void ride(boolean isRiding) {
        this.setRideFlag(10, isRiding);
    }

    public void tryToRide() {
        if (!this.isInWaterOrBubble() && !this.isPassenger()) {
            this.stopInPlace();
        }
    }

    private void setRideFlag(int i, boolean b) {
        byte b1 = this.entityData.get(DATA_ID_SCARE_FLAGS);
        if (b) {
            this.entityData.set(DATA_ID_SCARE_FLAGS, (byte)(b1 | i));
        } else {
            this.entityData.set(DATA_ID_SCARE_FLAGS, (byte)(b1 & ~i));
        }
    }

    public static class GoombaGroupData implements SpawnGroupData {
        public final boolean canSpawnJockey;

        public GoombaGroupData(boolean canSpawnJockey) {
            this.canSpawnJockey = canSpawnJockey;
        }
    }

    public String getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(String variant) {
        this.entityData.set(VARIANT, variant);
    }

    public boolean isGoombella() {
        return this.getName().getString().toLowerCase(Locale.ROOT).equals("goombella");
    }

    protected int getDeathTransitionTicks() {
        return 5;
    }

    protected TagKey<EntityType<?>> getCanAttackTag() {
        return TagRegistry.GOOMBA_CAN_ATTACK;
    }

    protected boolean canBiteOnContact() {
        return true;
    }

    private void biteOnContact(Entity entity) {
        if (this.level().isClientSide() || !this.canBiteOnContact() || this.biteCooldown > 0 || !this.isAlive()
                || this.isSleeping() || this.isSitting() || this.isScared()
                || this.level().getDifficulty() == Difficulty.PEACEFUL)
            return;

        if (!(entity instanceof LivingEntity target) || this.isAlliedTo(target) || !this.canAttack(target)
                || (target != this.getTarget() && !target.getType().is(this.getCanAttackTag())))
            return;

        if (target.getBoundingBox().minY > this.getY() + this.getBbHeight() * 0.5D)
            return;

        this.swing(InteractionHand.MAIN_HAND);
        this.doHurtTarget(target);
        this.biteCooldown = BITE_COOLDOWN;
    }

    public boolean canRest() {
        return this.onGround() && !this.isInWaterOrBubble() && !this.isScared()
                && !this.isPassenger() && !this.isVehicle() && this.getTarget() == null;
    }

    public boolean isDrowsy() {
        return this.level().getMaxLocalRawBrightness(this.blockPosition()) < DROWSY_LIGHT_LEVEL;
    }

    private boolean isCloseEnoughToWake(LivingEntity target) {
        double wakeDistance = (target.isDiscrete() ? SNEAKING_WAKE_DISTANCE : WAKE_DISTANCE) + this.getBbWidth();
        return this.distanceToSqr(target) < wakeDistance * wakeDistance;
    }
}
