package com.wenxin2.marioverse.entities;

import com.mojang.serialization.Dynamic;
import com.wenxin2.marioverse.entities.ai.ToadGoalPackages;
import com.wenxin2.marioverse.entities.ai.controls.ToadMoveControl;
import com.wenxin2.marioverse.entities.ai.navigation.ToadPathNavigation;
import com.wenxin2.marioverse.entities.ai.sensors.ToadHostilesSensor;
import com.wenxin2.marioverse.entities.variants.ToadVariant;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import com.wenxin2.marioverse.event_handlers.TickEventHandlers;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.MemoryRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.registries.ToadVariantRegistry;
import com.wenxin2.marioverse.utils.HolidayUtils;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;
import top.theillusivec4.curios.api.CuriosApi;

public class ToadEntity extends Villager implements GeoEntity {
    public static final String HOLD_CONTROLLER = "hold_controller";
    public static final String POSE_CONTROLLER = "pose_controller";
    public static final String REACTION_CONTROLLER = "reaction_controller";
    public static final String BOUNCED = "bounced";
    public static final String CHEER = "cheer";
    public static final String PLACE = "place";
    public static final String WAVE = "wave";

    private static final RawAnimation BOUNCED_ANIM = RawAnimation.begin().thenPlay("misc.bounced");
    private static final RawAnimation CHEER_ANIM = RawAnimation.begin().thenLoop("misc.cheer");
    private static final RawAnimation HOLD_ANIM = RawAnimation.begin().thenLoop("misc.hold");
    private static final RawAnimation JUMP_ANIM = RawAnimation.begin().thenPlayAndHold("move.jump");
    private static final RawAnimation PANIC_ANIM = RawAnimation.begin().thenLoop("move.panic");
    private static final RawAnimation PLACE_ANIM = RawAnimation.begin().thenPlay("misc.place");
    private static final RawAnimation SIT_ANIM = RawAnimation.begin().thenLoop("misc.sit");
    private static final RawAnimation SLEEP_ANIM = RawAnimation.begin().thenLoop("misc.sleep");
    private static final RawAnimation SPAWN_ANIM = RawAnimation.begin().thenPlayAndHold("misc.spawn");
    private static final RawAnimation WAVE_ANIM = RawAnimation.begin().thenPlay("misc.wave");

    private static final List<ToadEmotion> GRIEF_EMOTIONS = List.of(ToadEmotion.SAD, ToadEmotion.ANGRY, ToadEmotion.SHOCKED);
    private static final int CHEER_MEMORY_TICKS = 100;
    private static final int MIN_GRIEF_TICKS = 12000;
    private static final int MAX_GRIEF_TICKS = 48000;
    private static final int HAT_CHECK_INTERVAL = 100;
    private static final int HOLIDAY_HAT_CHANCE = 50;
    private static final int MAX_DROP = 8;
    private static final int SPAWN_TICKS = 10;
    private static final float HAT_DROP_CHANCE = 0.25F;
    private static final float MIN_STOMP_HEALTH = 0.5F;
    private static final float SAFE_FALL_BONUS = 7.0F;
    private static final double CHEER_DISTANCE = 16.0;
    private static final double GRIEF_DISTANCE = 16.0;
    private static final double TALK_DISTANCE = 6.0;

    public static final String CHARM_SLOT = "charm";
    public static final String HAT_SLOT = "costume_hat";
    public static final String NECKLACE_SLOT = "necklace";
    public static final String SHIRT_SLOT = "costume_shirt";

    public static final double FALLING_GRAVITY = 1.5;
    public static final double MAX_JUMP_HEIGHT = 5.0;
    public static final double STOMP_CLEARANCE = 0.8;
    private static final EntityDataAccessor<Integer> EMOTION = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SPAWNING = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> VARIANT = SynchedEntityData
            .defineId(ToadEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private ToadEmotion reaction = ToadEmotion.NEUTRAL;
    private int reactionTicks;
    private ToadEmotion grief = ToadEmotion.SAD;
    private long griefEndTime;
    private boolean isHoldingProp;
    private boolean isRunningBrain;
    private boolean isShowingTrade;
    private boolean isUsingShell;
    private boolean isWearingHolidayHat;

    public ToadEntity(EntityType<? extends Villager> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new ToadMoveControl(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, POSE_CONTROLLER, 3, this::poseController));
        controllers.add(new AnimationController<>(this, HOLD_CONTROLLER, 3, this::holdController));
        controllers.add(new AnimationController<>(this, REACTION_CONTROLLER, 3, this::reactionController)
                .triggerableAnim(BOUNCED, BOUNCED_ANIM)
                .triggerableAnim(CHEER, CHEER_ANIM)
                .triggerableAnim(PLACE, PLACE_ANIM)
                .triggerableAnim(WAVE, WAVE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new ToadPathNavigation(this, level);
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
        this.isRunningBrain = true;
        super.customServerAiStep();
        this.isRunningBrain = false;

        if (this.tickCount > SPAWN_TICKS && this.isSpawning())
            this.entityData.set(SPAWNING, false);
        if (this.reactionTicks > 0)
            this.reactionTicks--;
        if (this.tickCount % HAT_CHECK_INTERVAL == 1) {
            this.updateHolidayHat();
            if (!this.isBaby())
                ToadGoalPackages.updateSchedule(this.getBrain());
        }
        this.updateEmotion();
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.MAINHAND) {
            if (this.isRunningBrain && this.isHoldingWeapon())
                return;
            this.isShowingTrade = this.isRunningBrain && !stack.isEmpty();
        }
        super.setItemSlot(slot, stack);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);

        if (wasHurt)
            this.showEmotion(ToadEmotion.SHOCKED, 20);
        return wasHurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);

        if (this.dead && this.level() instanceof ServerLevel world) {
            for (ToadEntity toad : world.getEntitiesOfClass(ToadEntity.class, this.getBoundingBox().inflate(GRIEF_DISTANCE))) {
                if (toad != this && toad.isAlive() && toad.hasLineOfSight(this))
                    toad.grieve();
            }
        }
    }

    @Override
    protected double getDefaultGravity() {
        double gravity = super.getDefaultGravity();
        return this.getDeltaMovement().y > 0.0 ? gravity : gravity * FALLING_GRAVITY;
    }

    @Override
    public int getMaxFallDistance() {
        return MAX_DROP;
    }

    @Override
    protected float getFlyingSpeed() {
        return this.getControllingPassenger() instanceof Player ? super.getFlyingSpeed() : 0.04F;
    }

    @Override
    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        return super.calculateFallDamage(fallDistance - SAFE_FALL_BONUS, damageMultiplier);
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
        tag.putInt("Grief", this.grief.ordinal());
        tag.putLong("GriefEndTime", this.griefEndTime);
        tag.putBoolean("HoldingProp", this.isHoldingProp);
        tag.putBoolean("HolidayHat", this.isWearingHolidayHat);
        tag.putBoolean("ShowingTrade", this.isShowingTrade);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("Variant"))
            this.setToadVariant(tag.getString("Variant"));
        this.grief = ToadEmotion.VALUES[Mth.clamp(tag.getInt("Grief"), 0, ToadEmotion.VALUES.length - 1)];
        this.griefEndTime = tag.getLong("GriefEndTime");
        this.isHoldingProp = tag.getBoolean("HoldingProp");
        this.isWearingHolidayHat = tag.getBoolean("HolidayHat");
        this.isShowingTrade = tag.getBoolean("ShowingTrade");
        this.clearProp();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData) {
        if (ToadVariantRegistry.getVariant(this.registryAccess(), this.getToadVariant()).isEmpty())
            ToadVariantRegistry.getRandomName(world, this.blockPosition(), this.random).ifPresent(this::setToadVariant);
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

        if (this.getVariantData().name().isPresent())
            stack.set(DataComponentRegistry.VARIANT.get(), this.getToadVariant());
        return stack;
    }

    @Override
    protected Component getTypeName() {
        return this.getVariantData().name().orElseGet(() -> this.getType().getDescription());
    }

    public String getToadVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setToadVariant(String variant) {
        ResourceLocation id = ToadVariantRegistry.getId(variant);
        this.entityData.set(VARIANT, id != null ? ToadVariantRegistry.getName(id) : ToadVariants.NORMAL);
    }

    public ToadVariant getVariantData() {
        return ToadVariantRegistry.getVariant(this.registryAccess(), this.getToadVariant()).orElse(ToadVariant.DEFAULT);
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

    public boolean isGrieving() {
        return this.level().getGameTime() < this.griefEndTime;
    }

    public void grieve() {
        this.grief = Util.getRandom(GRIEF_EMOTIONS, this.random);
        this.griefEndTime = this.level().getGameTime() + this.random.nextIntBetweenInclusive(MIN_GRIEF_TICKS, MAX_GRIEF_TICKS);
        this.updateEmotion();
    }

    public void jump(double height) {
        Vec3 motion = this.getDeltaMovement();

        this.setDeltaMovement(motion.x, this.getJumpSpeed(height), motion.z);
        this.hasImpulse = true;
    }

    public double getJumpSpeed(double height) {
        return Math.sqrt(2.0 * super.getDefaultGravity() * Math.min(height, MAX_JUMP_HEIGHT));
    }

    public double getAirTicks(double verticalSpeed, double height) {
        double rising = super.getDefaultGravity();
        double falling = rising * FALLING_GRAVITY;

        if (verticalSpeed > 0.0) {
            double peak = Math.max(0.0, height + verticalSpeed * verticalSpeed / (2.0 * rising));
            return verticalSpeed / rising + Math.sqrt(2.0 * peak / falling);
        }
        return (verticalSpeed + Math.sqrt(verticalSpeed * verticalSpeed + 2.0 * falling * Math.max(0.0, height))) / falling;
    }

    public boolean hasFlower() {
        return TickEventHandlers.hasFlag(this, DataAttachmentRegistry.HAS_FIRE_FLOWER)
                || TickEventHandlers.hasFlag(this, DataAttachmentRegistry.HAS_ICE_FLOWER);
    }

    public boolean hasSuperStar() {
        return TickEventHandlers.hasFlag(this, DataAttachmentRegistry.HAS_SUPER_STAR);
    }

    public boolean isUsingShell() {
        return this.isUsingShell;
    }

    public void setUsingShell(boolean isUsingShell) {
        this.isUsingShell = isUsingShell;
    }

    public boolean isAttackedBy(LivingEntity target) {
        return target instanceof Mob mob && !(target instanceof ShellEntity) && mob.getTarget() == this;
    }

    public boolean isEnemy(LivingEntity target) {
        return ToadHostilesSensor.isThreat(target) || this.isAttackedBy(target);
    }

    public boolean isHoldingWeapon() {
        ItemStack stack = this.getMainHandItem();
        return !this.isShowingTrade && (stack.is(ItemTags.WEAPON_ENCHANTABLE) || stack.is(ItemTags.TRIDENT_ENCHANTABLE));
    }

    public boolean canUseWeaponOn(LivingEntity target) {
        return this.isHoldingWeapon() && !this.isBaby() && this.getHealth() >= this.getMaxHealth() * MIN_STOMP_HEALTH
                && target.isAlive() && this.isAttackedBy(target);
    }

    public boolean canAttack(LivingEntity target) {
        return this.canStomp(target) || this.canUseWeaponOn(target) || this.canUsePowerUpOn(target)
                || (this.isUsingShell && this.canThrowShellAt(target));
    }

    public boolean canThrowShellAt(LivingEntity target) {
        return !this.isBaby() && target.isAlive() && this.isEnemy(target)
                && !target.getType().is(TagRegistry.KOOPA_SHELL_CANNOT_DAMAGE)
                && !TickEventHandlers.hasFlag(target, DataAttachmentRegistry.HAS_SUPER_STAR);
    }

    public boolean canUsePowerUpOn(LivingEntity target) {
        EntityType<?> type = target.getType();

        if (this.isBaby() || !target.isAlive() || !this.isEnemy(target)
                || TickEventHandlers.hasFlag(target, DataAttachmentRegistry.HAS_SUPER_STAR))
            return false;
        if (this.hasSuperStar())
            return !type.is(TagRegistry.SUPER_STAR_IMMUNE);
        if (TickEventHandlers.hasFlag(this, DataAttachmentRegistry.HAS_FIRE_FLOWER))
            return !target.fireImmune() && !type.is(TagRegistry.FIREBALL_IMMUNE);
        return TickEventHandlers.hasFlag(this, DataAttachmentRegistry.HAS_ICE_FLOWER)
                && target.canFreeze() && !type.is(TagRegistry.ICE_BALL_IMMUNE);
    }

    public boolean canStomp(LivingEntity target) {
        boolean isStompable = !target.getType().is(TagRegistry.CANNOT_BE_STOMPED)
                && (target.getType().is(TagRegistry.CAN_BE_STOMPED) || target.getType().is(TagRegistry.CAN_BE_INSTAKILL_STOMPED));
        boolean isEnemy = target instanceof ShellEntity shell ? shell.isMovingShell() && !shell.isThrownBy(this)
                : this.isEnemy(target);

        return isStompable && ConfigRegistry.ENABLE_STOMPABLE_ENEMIES.get() && isEnemy
                && !this.isBaby() && this.getHealth() >= this.getMaxHealth() * MIN_STOMP_HEALTH
                && target.isAlive() && !target.isVehicle() && target.getBbHeight() + STOMP_CLEARANCE <= MAX_JUMP_HEIGHT
                && !TickEventHandlers.hasFlag(target, DataAttachmentRegistry.HAS_SUPER_STAR);
    }

    public boolean hasClearShot(LivingEntity target) {
        Vec3 start = this.getEyePosition();
        Vec3 end = target.getBoundingBox().getCenter();

        return this.level().getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1.0),
                entity -> entity != this && entity != target && !(entity instanceof ShellEntity) && !this.isEnemy(entity)
                        && entity.getBoundingBox().inflate(0.5).clip(start, end).isPresent()).isEmpty();
    }

    public void aimAt(LivingEntity target) {
        Vec3 aim = target.getBoundingBox().getCenter().subtract(this.getEyePosition());
        float yaw = (float) (Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90.0F;

        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.setYBodyRot(yaw);
        this.setXRot((float) -(Mth.atan2(aim.y, aim.horizontalDistance()) * Mth.RAD_TO_DEG));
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

    public static boolean isFriendly(LivingEntity entity) {
        return (entity instanceof Player && !entity.isSpectator())
                || (entity instanceof AbstractVillager && !ToadHostilesSensor.isThreat(entity));
    }

    public static void cheerNearby(ServerLevel world, LivingEntity target) {
        for (ToadEntity toad : world.getEntitiesOfClass(ToadEntity.class, target.getBoundingBox().inflate(CHEER_DISTANCE))) {
            if (toad != target && toad.hasLineOfSight(target))
                toad.getBrain().setMemoryWithExpiry(MemoryRegistry.CHEER_TARGET.get(), target, CHEER_MEMORY_TICKS);
        }
    }

    private void updateHolidayHat() {
        ItemStack costumeHat = this.getCurio(HAT_SLOT);
        ItemStack helmet = this.getItemBySlot(EquipmentSlot.HEAD);
        boolean isChristmas = HolidayUtils.isChristmas();
        boolean isHalloween = !isChristmas && HolidayUtils.isHalloween();
        boolean isChristmasHat = costumeHat.is(ItemRegistry.CHRISTMAS_HAT.get());
        boolean isMask = helmet.is(TagRegistry.HALLOWEEN_MASKS);

        if (this.isWearingHolidayHat) {
            if ((isChristmas && isChristmasHat) || (isHalloween && isMask))
                return;
            if (isChristmasHat)
                this.setCurio(HAT_SLOT, ItemStack.EMPTY);
            if (isMask || helmet.is(ItemRegistry.CHRISTMAS_HAT.get()))
                this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            this.isWearingHolidayHat = false;
        } else if (Math.floorMod(this.getUUID().hashCode(), 100) < HOLIDAY_HAT_CHANCE) {
            if (isChristmas && costumeHat.isEmpty()) {
                this.setCurio(HAT_SLOT, new ItemStack(ItemRegistry.CHRISTMAS_HAT.get()));
                this.isWearingHolidayHat = true;
            } else if (isHalloween && helmet.isEmpty())
                BuiltInRegistries.ITEM.getRandomElementOf(TagRegistry.HALLOWEEN_MASKS, this.random)
                        .ifPresent(mask -> this.wearMask(new ItemStack(mask)));
        }
    }

    private void wearMask(ItemStack mask) {
        this.setItemSlot(EquipmentSlot.HEAD, mask);
        this.setDropChance(EquipmentSlot.HEAD, HAT_DROP_CHANCE);
        this.isWearingHolidayHat = true;
    }

    private void updateEmotion() {
        ToadEmotion mood = this.getMood();
        boolean showsReaction = this.reactionTicks > 0 && (this.reaction == ToadEmotion.SHOCKED
                || (mood != ToadEmotion.SCARED && !this.isGrieving()));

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
            if (raid == null || !raid.isVictory())
                return ToadEmotion.SCARED;
            return this.isGrieving() ? this.grief : ToadEmotion.GRIN;
        }
        if (this.isGrieving())
            return this.grief;
        if (this.isTrading() || brain.isActive(Activity.PLAY))
            return ToadEmotion.HAPPY;

        LivingEntity target = brain.getMemory(MemoryModuleType.INTERACTION_TARGET).orElse(null);
        if (target == null || !this.closerThan(target, TALK_DISTANCE))
            return ToadEmotion.NEUTRAL;
        if (target instanceof Player)
            return ToadEmotion.CURIOUS;
        return target instanceof ToadEntity ? ToadEmotion.HAPPY : ToadEmotion.NEUTRAL;
    }

    public ItemStack getCurio(String slot) {
        return CuriosApi.getCuriosInventory(this).flatMap(inventory -> inventory.getStacksHandler(slot))
                .filter(handler -> handler.getSlots() > 0)
                .map(handler -> handler.getStacks().getStackInSlot(0)).orElse(ItemStack.EMPTY);
    }

    public void setCurio(String slot, ItemStack stack) {
        CuriosApi.getCuriosInventory(this).ifPresent(inventory -> inventory.setEquippedCurio(slot, 0, stack));
    }

    public boolean shouldDropHolidayHat() {
        return !this.isWearingHolidayHat || this.random.nextFloat() < HAT_DROP_CHANCE;
    }

    public boolean isOnMount() {
        return this.getVehicle() != null && this.getVehicle().getType().is(TagRegistry.TOAD_MOUNTS);
    }

    public boolean isRidingMount() {
        return this.getControlledVehicle() instanceof Mob mount && mount.getType().is(TagRegistry.TOAD_MOUNTS);
    }

    public void holdProp(ItemStack stack) {
        if (!this.isHoldingProp && !this.getOffhandItem().isEmpty())
            return;

        this.setItemSlot(EquipmentSlot.OFFHAND, stack);
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        this.isHoldingProp = true;
    }

    public void clearProp() {
        if (!this.isHoldingProp)
            return;

        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        this.setDropChance(EquipmentSlot.OFFHAND, DEFAULT_EQUIPMENT_DROP_CHANCE);
        this.isHoldingProp = false;
    }

    public boolean isSittingDown() {
        return this.getVehicle() != null && this.getVehicle().shouldRiderSit();
    }

    private PlayState poseController(AnimationState<ToadEntity> state) {
        if (this.isSleeping())
            return state.setAndContinue(SLEEP_ANIM);
        return this.isSittingDown() ? state.setAndContinue(SIT_ANIM) : PlayState.STOP;
    }

    private PlayState holdController(AnimationState<ToadEntity> state) {
        return HoldableEntity.getHeldEntity(this) != null ? state.setAndContinue(HOLD_ANIM) : PlayState.STOP;
    }

    private PlayState reactionController(AnimationState<ToadEntity> state) {
        if (this.getEmotion() == ToadEmotion.SCARED && state.isMoving())
            return state.setAndContinue(PANIC_ANIM);

        boolean isAirborne = !this.onGround() && !this.isInWater() && !this.isPassenger();
        if (isAirborne && (this.getDeltaMovement().y > 0.1 || state.isCurrentAnimation(JUMP_ANIM)))
            return state.setAndContinue(JUMP_ANIM);
        return PlayState.STOP;
    }
}