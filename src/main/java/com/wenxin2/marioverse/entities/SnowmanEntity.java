package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.ai.PassengerStackCollision;
import com.wenxin2.marioverse.entities.ai.goals.ArcherAttackGoal;
import com.wenxin2.marioverse.entities.ai.goals.LookAtEntityTagGoal;
import com.wenxin2.marioverse.entities.ai.goals.NearestAttackableTagGoal;
import com.wenxin2.marioverse.entities.ai.goals.ProtectOwnerGoal;
import com.wenxin2.marioverse.entities.ai.navigation.StackedPathNavigation;
import com.wenxin2.marioverse.entities.projectiles.DamagingSnowball;
import com.wenxin2.marioverse.entities.projectiles.LargeSnowballProjectile;
import com.wenxin2.marioverse.entities.spawn_rules.DaytimeSpawnRules;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.CriteriaTriggerRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.ParticleRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.ServerParticleUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SnowmanEntity extends PathfinderMob implements GeoEntity, OwnableEntity, RangedAttackMob, SnowmanDecoratable {
    public static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    public static final RawAnimation WALK_INVERSE = RawAnimation.begin().thenLoop("move.walk_inverse");
    private static final EntityDataAccessor<ItemStack> DATA_LEFT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> DATA_RIGHT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final List<EntityDataAccessor<ItemStack>> DATA_BUTTONS = List.of(
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK));
    private static final EntityDataAccessor<Integer> DATA_EXPRESSION = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.INT);
    private static final List<EntityDataAccessor<ItemStack>> DATA_FACE = List.of(
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK));
    private static final EntityDataAccessor<ItemStack> DATA_NOSE = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final float SNOW_TRAIL_SPREAD = 0.35F;
    private static final int SNOW_PARTICLE_COUNT = 20;
    private static final int STOMP_COOLDOWN_TICKS = 5;

    private static final float CANDY_CANE_NOSE_CHANCE = 0.4F;
    private static final float CHRISTMAS_HAT_CHANCE = 0.4F;
    private static final float HALLOWEEN_PUMPKIN_CHANCE = 0.25F;

    private static final float ARMS_CHANCE = 0.5F;
    private static final float APPLE_NOSE_CHANCE = 0.3F;
    private static final float CARROT_NOSE_CHANCE = 0.3F;
    private static final float ENCHANTED_APPLE_NOSE_CHANCE = 0.01F;
    private static final float GOLDEN_APPLE_NOSE_CHANCE = 0.05F;
    private static final float GOLDEN_CARROT_NOSE_CHANCE = 0.05F;
    private static final float MODDED_NOSE_CHANCE = 0.05F;

    private static final float BLUE_BUCKET_CHANCE = 0.75F;
    private static final float OTHER_BUCKET_CHANCE = 0.08F;

    private static final float OTHER_SCARF_CHANCE = 0.15F;
    private static final float YELLOW_SCARF_CHANCE = 0.75F;

    private static final float ARMOR_TIER_UP_CHANCE = 0.095F;
    private static final float HELMET_CHANCE = 0.15F;
    private static final float TRIM_CHANCE = 0.1F;

    private static final float BOW_CHANCE = 0.5F;
    private static final float HARD_WEAPON_MULTIPLIER = 5.0F;

    private static final float FIRE_DAMAGE_MULTIPLIER = 2.0F;
    private static final float MELT_DAMAGE = 1.0F;
    private static final float SNOWBALL_INACCURACY = 5.0F;
    private static final float SNOWBALL_VELOCITY = 1.6F;

    private static final int DEATH_ICE_STAR_COUNT = 15;
    private static final int DEATH_SNOWFLAKE_COUNT = 35;
    private static final int DEATH_TICKS = 20;

    private static final float HAND_FORWARD_OFFSET = 0.3F;
    private static final float HAND_HEIGHT = 0.75F;
    private static final float HAND_SIDE_OFFSET = 0.6F;
    private static final float TURN_SPEED = 30.0F;

    private static final float DEFAULT_EXPRESSION_CHANCE = 0.7F;
    private static final float GRIN_CHANCE = 0.25F;
    private static final float SAD_HEALTH_FRACTION = 0.25F;
    private static final float SMILE_CHANCE = 0.25F;
    private static final double IDLE_SPEED = 0.001;
    private static final int CALM_EXPRESSION_TICKS = 100;
    private static final int IDLE_NEUTRAL_TICKS = 60;

    private static final List<SnowmanExpression> CALM_EXPRESSIONS = List.of(SnowmanExpression.HAPPY, SnowmanExpression.GRIN,
            SnowmanExpression.SMILE, SnowmanExpression.NEUTRAL);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Nullable private RawAnimation currentAnimation;
    private int lastStompTick = -STOMP_COOLDOWN_TICKS;
    @Nullable private SnowmanExpression calmExpression;
    @Nullable private SnowmanExpression defaultExpression;
    private int calmExpressionTicks;
    private int idleTicks;
    private boolean display;

    public SnowmanEntity(EntityType<? extends SnowmanEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_EXPRESSION, SnowmanExpression.HAPPY.ordinal());
        builder.define(DATA_LEFT_ARM, ItemStack.EMPTY);
        builder.define(DATA_RIGHT_ARM, ItemStack.EMPTY);

        for (EntityDataAccessor<ItemStack> accessor : DATA_BUTTONS)
            builder.define(accessor, ItemStack.EMPTY);
        for (EntityDataAccessor<ItemStack> accessor : DATA_FACE)
            builder.define(accessor, ItemStack.EMPTY);
        builder.define(DATA_NOSE, ItemStack.EMPTY);
        builder.define(DATA_OWNER, Optional.empty());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.hasNose())
            tag.put("Nose", this.getNose().save(this.registryAccess()));
        if (this.hasLeftArm())
            tag.put("LeftArm", this.getLeftArm().save(this.registryAccess()));
        if (this.hasRightArm())
            tag.put("RightArm", this.getRightArm().save(this.registryAccess()));
        if (this.getOwnerUUID() != null)
            tag.putUUID("Owner", this.getOwnerUUID());
        if (this.defaultExpression != null)
            tag.putString("DefaultExpression", this.defaultExpression.getSerializedName());

        ListTag buttonList = new ListTag();

        for (ItemStack button : this.getButtons())
            buttonList.add(button.save(this.registryAccess()));
        tag.put("Buttons", buttonList);

        ListTag faceList = new ListTag();

        for (ItemStack coal : this.getFace())
            faceList.add(coal.save(this.registryAccess()));
        tag.put("Face", faceList);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDefaultExpression(tag.contains("DefaultExpression") ? SnowmanExpression.byName(tag.getString("DefaultExpression")) : null);
        this.setNose(SnowmanNose.load(tag, "Nose", this.registryAccess()));
        this.setLeftArm(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("LeftArm")));
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.setRightArm(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("RightArm")));

        ListTag buttonList = tag.getList("Buttons", Tag.TAG_COMPOUND);
        List<ItemStack> buttons = new ArrayList<>();

        for (int i = 0; i < buttonList.size(); i++)
            buttons.add(ItemStack.parseOptional(this.registryAccess(), buttonList.getCompound(i)));
        this.setButtons(buttons);

        ListTag faceList = tag.getList("Face", Tag.TAG_COMPOUND);
        List<ItemStack> face = new ArrayList<>();

        for (int i = 0; i < faceList.size(); i++)
            face.add(ItemStack.parseOptional(this.registryAccess(), faceList.getCompound(i)));
        this.setFace(face);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true) {
            @Override
            public boolean canUse() {
                return SnowmanEntity.this.hasMeleeWeapon() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return SnowmanEntity.this.hasMeleeWeapon() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(1, new ArcherAttackGoal<>(this, 1.0, 20, 15.0F) {
            @Override
            public boolean canUse() {
                return !SnowmanEntity.this.hasMeleeWeapon() && super.canUse();
            }

            @Override
            protected LivingEntity getArcher() {
                SnowmanEntity body = SnowmanEntity.this.getSegment(SnowmanPart.BODY);
                return body == null ? SnowmanEntity.this : body;
            }

            @Nullable
            @Override
            protected InteractionHand getBowHand() {
                return SnowmanEntity.this.getBowHand();
            }
        });
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 20, 10.0F) {
            @Override
            public boolean canUse() {
                return !SnowmanEntity.this.hasMeleeWeapon() && !SnowmanEntity.this.hasBow() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return SnowmanEntity.this.getTarget() != null && !SnowmanEntity.this.hasMeleeWeapon()
                        && !SnowmanEntity.this.hasBow() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(3, new LookAtEntityTagGoal(this, TagRegistry.SNOWMAN_CAN_ATTACK, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new ProtectOwnerGoal<>(this) {
            @Override
            public boolean canUse() {
                return ConfigRegistry.SNOWMAN_PROTECTS_OWNER.get() && super.canUse();
            }
        });
        this.targetSelector.addGoal(3, new NearestAttackableTagGoal(this, TagRegistry.SNOWMAN_DEFENDS_AGAINST, 10, true, false,
                target -> this.getOwnerUUID() != null) {
            @Override
            protected boolean isPotentialTarget(LivingEntity entity) {
                return entity instanceof Enemy || SnowmanEntity.this.isWildSnowmanAttackingOwner(entity) || super.isPotentialTarget(entity);
            }
        });
        this.targetSelector.addGoal(3, new NearestAttackableTagGoal(this, TagRegistry.SNOWMAN_CAN_ATTACK, 10, true, false,
                target -> this.getOwnerUUID() == null
                        && (!(target instanceof Player) || ConfigRegistry.SNOWMAN_ATTACKS_PLAYERS.get())));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "Walk", 5, this::walkController));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.entityData.set(DATA_OWNER, Optional.ofNullable(ownerUUID));
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);

        for (SnowmanEntity segment : this.getEntireStack())
            if (!Objects.equals(segment.getCustomName(), name))
                segment.setCustomName(name);
    }

    @Override
    public void setPersistenceRequired() {
        super.setPersistenceRequired();

        for (SnowmanEntity segment : this.getEntireStack())
            if (!segment.isPersistenceRequired())
                segment.setPersistenceRequired();
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && this.isPassenger() && this.getHeadSegment() == this && this.getTarget() != null) {
            SnowmanEntity bottom = this.getBottomSegment();
            LivingEntity target = this.getTarget();
            float yaw = (float) (Mth.atan2(target.getZ() - bottom.getZ(), target.getX() - bottom.getX()) * Mth.RAD_TO_DEG) - 90.0F;

            bottom.setYRot(Mth.approachDegrees(bottom.getYRot(), yaw, TURN_SPEED));
            bottom.setYHeadRot(bottom.getYRot());
            bottom.setYBodyRot(bottom.getYRot());
        }

        if (this.isPassenger()) {
            SnowmanEntity bottom = this.getBottomSegment();

            this.setYRot(bottom.getYRot());
            this.yRotO = bottom.yRotO;
            this.yBodyRot = bottom.yBodyRot;
            this.yBodyRotO = bottom.yBodyRotO;
        }
    }

    @Override
    public void aiStep() {
        this.updateSwingTime();
        super.aiStep();

        if (this.level().isClientSide)
            return;

        this.tickSnowEffects();

        if (this.getSnowmanPart() == SnowmanPart.HEAD)
            this.tickExpression();
    }


    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficulty, spawnType, groupData);

        this.populateDefaultEquipmentSlots(levelAccessor.getRandom(), difficulty);
        this.populateDefaultEquipmentEnchantments(levelAccessor, levelAccessor.getRandom(), difficulty);
        return data;
    }

    public static boolean checkSnowmanSpawnRules(EntityType<? extends SnowmanEntity> entityType, ServerLevelAccessor levelAccessor,
                                                 MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return levelAccessor.getDifficulty() != Difficulty.PEACEFUL
                && (MobSpawnType.ignoresLightRequirements(spawnType) || levelAccessor.getBrightness(LightLayer.BLOCK, pos) == 0)
                && DaytimeSpawnRules.passesDaytimeChance(levelAccessor, spawnType, pos, random)
                && Mob.checkMobSpawnRules(entityType, levelAccessor, spawnType, pos, random);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        switch (this.getSnowmanPart()) {
            case HEAD -> {
                this.setFace(Collections.nCopies(SnowmanDecoratable.MAX_FACE_COAL, new ItemStack(Items.COAL)));
                this.setNose(SnowmanEntity.rollNose(random));
                this.setSpawnEquipment(EquipmentSlot.HEAD, SnowmanEntity.rollHeadItem(random, difficulty), random);
            }
            case BODY -> {
                this.setSpawnButtons(random);

                if (random.nextFloat() < ARMS_CHANCE) {
                    this.setLeftArm(new ItemStack(Items.STICK));
                    this.setRightArm(new ItemStack(Items.STICK));

                    if (random.nextFloat() < ConfigRegistry.SNOWMAN_WEAPON_CHANCE.get()
                            * (difficulty.getDifficulty() == Difficulty.HARD ? HARD_WEAPON_MULTIPLIER : 1.0F))
                        this.setSpawnEquipment(EquipmentSlot.MAINHAND, new ItemStack(random.nextFloat() < BOW_CHANCE
                                ? Items.BOW : Items.IRON_SWORD), random);
                }
                this.setSpawnEquipment(EquipmentSlot.CHEST, SnowmanEntity.rollScarf(random), random);
            }
            case LARGE_BODY -> this.setSpawnButtons(random);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        SnowmanEntity head = this.getHeadSegment();

        if (source.is(TagRegistry.IS_STOMP) && head != null && head.isPassenger()) {
            if (head.tickCount - head.lastStompTick < STOMP_COOLDOWN_TICKS)
                return false;

            head.lastStompTick = head.tickCount;

            if (!this.level().isClientSide)
                head.knockOffBottomSegment(source);
            return true;
        }

        if (this.isDeadlyShellHit(source, damage))
            this.invulnerableTime = 0;
        return super.hurt(source, source.is(DamageTypeTags.IS_FIRE) ? damage * FIRE_DAMAGE_MULTIPLIER : damage);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);

        if (this.level().isClientSide)
            return;

        if (source.is(TagRegistry.IS_STOMP))
            LargeSnowballProjectile.spreadSnowPile(this.level(), this.blockPosition(), 1.0F + SnowmanBlock.PILE_SIZE_PER_SEGMENT);
        if (this.getVehicle() instanceof SnowmanEntity vehicle && vehicle.isAlive())
            vehicle.kill();
    }

    @Override
    protected void tickDeath() {
        this.deathTime++;

        if (this.deathTime >= DEATH_TICKS && !this.level().isClientSide() && !this.isRemoved()) {
            this.remove(Entity.RemovalReason.KILLED);

            if (this.level() instanceof ServerLevel serverLevel) {
                ServerParticleUtils.spawnParticlesOnEntityRandomly(ParticleTypes.SNOWFLAKE,
                        serverLevel, this, 0.0, DEATH_SNOWFLAKE_COUNT);
                ServerParticleUtils.spawnParticlesOnEntityRandomly(ParticleRegistry.ICE_STAR.get(),
                        serverLevel, this, 0.0, DEATH_ICE_STAR_COUNT);
            }
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (bottom == this)
            super.knockback(strength, x, z);
        else bottom.knockback(strength, x, z);
    }

    @NotNull
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new StackedPathNavigation(this, level);
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        super.move(type, PassengerStackCollision.limitMovement(this, movement));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);
        return body != null && body != this ? body.doHurtTarget(target) : super.doHurtTarget(target);
    }

    @Override
    public void swing(InteractionHand hand, boolean updateSelf) {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);

        if (body != null && body != this)
            body.swing(hand, updateSelf);
        else super.swing(hand, updateSelf);
    }

    @Override
    public void setLastHurtByMob(@Nullable LivingEntity entity) {
        super.setLastHurtByMob(entity);
        SnowmanEntity head = this.getHeadSegment();

        if (head != null && head != this)
            head.setLastHurtByMob(entity);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);

        if (body != null && this.hasBow()) {
            body.shootArrow(target, velocity);
            return;
        }

        InteractionHand hand = body == null ? null : body.getThrowingHand();
        Vec3 origin = hand == null ? this.getEyePosition().subtract(0.0, 0.1, 0.0) : body.getHandPosition(hand);
        ThrowableProjectile projectile = this.getRandom().nextFloat() < ConfigRegistry.SNOWMAN_LARGE_SNOWBALL_CHANCE.get()
                ? new LargeSnowballProjectile(this.level(), origin.x, origin.y, origin.z)
                : new DamagingSnowball(this.level(), origin.x, origin.y, origin.z,
                        ConfigRegistry.SNOWMAN_SNOWBALL_DAMAGE.get().floatValue());
        Vec3 aim = this.getSnowballAim(target, origin, projectile.getGravity());

        projectile.setOwner(this);
        projectile.shoot(aim.x, aim.y, aim.z, SNOWBALL_VELOCITY, SNOWBALL_INACCURACY);
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.2F);
        this.level().addFreshEntity(projectile);

        if (hand != null)
            body.swing(hand);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        LivingEntity owner = this.getOwner();

        if (owner != null && (entity == owner || owner.isAlliedTo(entity)))
            return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected void dropFromLootTable(DamageSource source, boolean recentlyHit) {
        if (this.getOwnerUUID() == null)
            super.dropFromLootTable(source, recentlyHit);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);

        if (this.getOwnerUUID() != null)
            for (ItemStack stack : this.getDecorationDrops())
                this.spawnAtLocation(stack);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof HoldableEntity holdable && holdable.belongsToPlayer())
            return false;
        if (target.getType().is(TagRegistry.SNOWMAN_NEVER_ATTACKS))
            return false;
        if (target instanceof SnowmanEntity snowman && !this.canFightSnowman(snowman))
            return false;
        return !target.getUUID().equals(this.getOwnerUUID()) && super.canAttack(target);
    }

    @Override
    protected AABB getAttackBoundingBox() {
        AABB box = super.getAttackBoundingBox();
        return box.setMinY(Math.min(box.minY, this.getBottomSegment().getBoundingBox().minY));
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SNOW_GOLEM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SNOW_GOLEM_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SNOW_GOLEM_DEATH;
    }

    @Nullable
    @Override
    public ItemStack getPickedResult(@NotNull HitResult target) {
        return new ItemStack(ItemRegistry.SNOWMAN_SPAWN_EGG.get());
    }

    @Override
    public int getArmorValue() {
        SnowmanEntity head = this.getHeadSegment();
        return head != null && head != this ? head.getArmorValue() : super.getArmorValue();
    }

    @Override
    protected float getDamageAfterArmorAbsorb(DamageSource source, float damage) {
        if (this.isDeadlyShellHit(source, damage))
            return damage;

        SnowmanEntity head = this.getHeadSegment();
        return head != null && head != this ? head.getDamageAfterArmorAbsorb(source, damage) : super.getDamageAfterArmorAbsorb(source, damage);
    }

    @NotNull
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean decoration = SnowmanDecorations.getTargetPart(stack, this.getSnowmanPart()) != null;

        if (!this.canBeEditedBy(player))
            return decoration ? InteractionResult.CONSUME : super.mobInteract(player, hand);

        if (SnowmanDecorations.isShears(stack)) {

            if (!this.canBeSheared())
                return super.mobInteract(player, hand);

            if (!this.level().isClientSide) {
                ItemStack removed = this.shearNext();

                SnowmanDecorations.triggerNoseCriteria(player, removed, CriteriaTriggerRegistry.SNOWMAN_NOSE_STOLEN.get());
                this.spawnAtLocation(removed, this.getBbHeight() * 0.5F);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                SnowmanDecorations.playSound(this.level(), this.position(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS);
                this.gameEvent(GameEvent.SHEAR, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (stack.is(ItemRegistry.LARGE_SNOWBALL)) {
            if (!this.level().isClientSide && this.growWithLargeSnowball()) {
                SnowmanDecorations.playSound(this.level(), this.getBottomSegment().position(), SoundEvents.SNOW_PLACE, SoundSource.NEUTRAL);
                stack.consume(1, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }

        if (SnowmanDecorations.isHandItem(stack)) {
            SnowmanEntity body = this.getSegment(SnowmanPart.BODY);
            InteractionHand bodyHand = body == null ? null : body.getFreeHand();

            if (bodyHand == null)
                return super.mobInteract(player, hand);

            if (!this.level().isClientSide) {
                SnowmanDecorations.playSound(this.level(), body.position(), SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.NEUTRAL);
                body.setItemInHand(bodyHand, stack.copyWithCount(1));
                body.setDropChance(LivingEntity.getSlotForHand(bodyHand), 2.0F);
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        SnowmanEntity target = this.getDecorationTarget(stack);

        if (target == null)
            return decoration ? InteractionResult.CONSUME : super.mobInteract(player, hand);

        if (!this.level().isClientSide) {
            SnowmanDecorations.playDecorateSound(this.level(), target.position(), stack, SoundSource.NEUTRAL);
            SnowmanDecorations.decorate(target, target.getSnowmanPart(), stack, false, this.getClickedSide(player));
            SnowmanDecorations.triggerNoseCriteria(player, stack, CriteriaTriggerRegistry.SNOWMAN_NOSE_ADDED.get());
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public List<ItemStack> getFace() {
        List<ItemStack> face = new ArrayList<>();

        for (EntityDataAccessor<ItemStack> accessor : DATA_FACE)
            if (!this.entityData.get(accessor).isEmpty())
                face.add(this.entityData.get(accessor));
        return face;
    }

    public void setFace(List<ItemStack> face) {
        List<ItemStack> filtered = face.stream().filter(coal -> !coal.isEmpty()).toList();

        for (int i = 0; i < DATA_FACE.size(); i++)
            this.entityData.set(DATA_FACE.get(i), i < filtered.size() ? filtered.get(i).copyWithCount(1) : ItemStack.EMPTY);
    }

    public SnowmanExpression getExpression() {
        return SnowmanExpression.byId(this.entityData.get(DATA_EXPRESSION));
    }

    public void setExpression(SnowmanExpression expression) {
        this.entityData.set(DATA_EXPRESSION, expression.ordinal());
    }

    public ItemStack getLeftArm() {
        return this.entityData.get(DATA_LEFT_ARM);
    }

    public void setLeftArm(ItemStack stack) {
        this.entityData.set(DATA_LEFT_ARM, stack.copyWithCount(1));
    }

    public ItemStack getRightArm() {
        return this.entityData.get(DATA_RIGHT_ARM);
    }

    public void setRightArm(ItemStack stack) {
        this.entityData.set(DATA_RIGHT_ARM, stack.copyWithCount(1));
    }

    public List<ItemStack> getButtons() {
        List<ItemStack> buttons = new ArrayList<>();

        for (EntityDataAccessor<ItemStack> accessor : DATA_BUTTONS)
            if (!this.entityData.get(accessor).isEmpty())
                buttons.add(this.entityData.get(accessor));
        return buttons;
    }

    public void setButtons(List<ItemStack> buttons) {
        List<ItemStack> filtered = buttons.stream().filter(button -> !button.isEmpty()).toList();

        for (int i = 0; i < DATA_BUTTONS.size(); i++)
            this.entityData.set(DATA_BUTTONS.get(i), i < filtered.size() ? filtered.get(i).copyWithCount(1) : ItemStack.EMPTY);
    }

    public ItemStack getNose() {
        return this.entityData.get(DATA_NOSE);
    }

    public void setNose(ItemStack stack) {
        this.entityData.set(DATA_NOSE, stack.copyWithCount(1));
    }

    public ItemStack getHeadItem() {
        return this.getItemBySlot(EquipmentSlot.HEAD);
    }

    public void setHeadItem(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.HEAD, stack.copyWithCount(1));
        this.setDropChance(EquipmentSlot.HEAD, 2.0F);
    }

    public ItemStack getScarf() {
        return this.getItemBySlot(EquipmentSlot.CHEST);
    }

    public void setScarf(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.CHEST, stack.copyWithCount(1));
        this.setDropChance(EquipmentSlot.CHEST, 2.0F);
    }

    @Nullable
    public RawAnimation getCurrentAnimation() {
        return this.currentAnimation;
    }

    public void setCurrentAnimation(@Nullable RawAnimation animation) {
        this.currentAnimation = animation;
    }

    public boolean isDisplay() {
        return this.display;
    }

    public void setDisplay(boolean display) {
        this.display = display;
    }

    @Nullable
    public SnowmanEntity getHeadSegment() {
        SnowmanEntity current = this;

        while (current.getFirstPassenger() instanceof SnowmanEntity passenger)
            current = passenger;
        return current instanceof SnowmanBodyEntity ? null : current;
    }

    public SnowmanEntity getBottomSegment() {
        SnowmanEntity current = this;

        while (current.getVehicle() instanceof SnowmanEntity vehicle)
            current = vehicle;
        return current;
    }

    public List<SnowmanEntity> getEntireStack() {
        List<SnowmanEntity> stack = new ArrayList<>();
        SnowmanEntity segment = this.getBottomSegment();

        while (segment != null) {
            stack.add(segment);
            segment = segment.getFirstPassenger() instanceof SnowmanEntity passenger ? passenger : null;
        }
        return stack;
    }

    protected <E extends GeoAnimatable> PlayState walkController(final AnimationState<E> event) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (bottom.getDeltaMovement().horizontalDistance() <= 0.001) {
            this.setCurrentAnimation(null);
            return PlayState.STOP;
        }

        if (bottom == this) {
            this.setCurrentAnimation(WALK);
            return event.setAndContinue(WALK);
        }

        if (this.getVehicle() instanceof SnowmanEntity vehicle && vehicle.getCurrentAnimation() != null) {
            RawAnimation animation = vehicle.getCurrentAnimation() == WALK ? WALK_INVERSE : WALK;

            this.setCurrentAnimation(animation);
            return event.setAndContinue(animation);
        }

        this.setCurrentAnimation(null);
        return PlayState.STOP;
    }

    public SnowmanPart getSnowmanPart() {
        if (this instanceof SnowmanLargeBodyEntity)
            return SnowmanPart.LARGE_BODY;
        return this instanceof SnowmanBodyEntity ? SnowmanPart.BODY : SnowmanPart.HEAD;
    }

    @Nullable
    public SnowmanEntity getSegment(SnowmanPart part) {
        SnowmanEntity segment = this.getBottomSegment();

        while (segment != null && segment.getSnowmanPart() != part)
            segment = segment.getFirstPassenger() instanceof SnowmanEntity passenger ? passenger : null;
        return segment;
    }

    @Nullable
    public SnowmanEntity getDecorationTarget(ItemStack stack) {
        SnowmanPart part = SnowmanDecorations.getTargetPart(stack, this.getSnowmanPart());
        SnowmanEntity segment = part == null ? null : this.getSegment(part);

        return segment != null && SnowmanDecorations.decorate(segment, part, stack, true, null) ? segment : null;
    }

    @Nullable
    public InteractionHand getFreeHand() {
        for (InteractionHand hand : InteractionHand.values())
            if (this.hasArm(this.getArmForHand(hand)) && this.getItemInHand(hand).isEmpty())
                return hand;
        return null;
    }

    public HumanoidArm getArmForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? this.getMainArm() : this.getMainArm().getOpposite();
    }

    public boolean hasArm(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? this.hasLeftArm() : this.hasRightArm();
    }

    public HumanoidArm getClickedSide(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 hit = this.getBoundingBox().clip(eye, eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange())))
                .orElse(this.position());

        return SnowmanDecorations.getClickedSide(this.position(), this.yBodyRot, hit);
    }

    public boolean canBeSheared() {
        return !this.getMainHandItem().isEmpty() || !this.getOffhandItem().isEmpty()
                || SnowmanDecorations.canShear(this, this.getSnowmanPart());
    }

    public boolean canBeEditedBy(Player player) {
        UUID ownerUUID = this.getOwnerUUID();

        if (ownerUUID == null && player.hasPermissions(2))
            return player.isCreative();
        if (ownerUUID != null && ownerUUID.equals(player.getUUID()))
            return true;

        LivingEntity owner = this.getOwner();
        return owner != null && owner.isAlliedTo(player);
    }

    public ItemStack shearNext() {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = this.getItemInHand(hand);

            if (!held.isEmpty()) {
                this.setItemInHand(hand, ItemStack.EMPTY);
                return held;
            }
        }
        return SnowmanDecorations.shear(this, this.getSnowmanPart());
    }

    public boolean hasMeleeWeapon() {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);
        return body != null && SnowmanDecorations.isMeleeWeapon(body.getMainHandItem());
    }

    @Nullable
    public InteractionHand getBowHand() {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);

        if (body == null || !body.hasLeftArm() || !body.hasRightArm())
            return null;

        for (InteractionHand hand : InteractionHand.values())
            if (SnowmanDecorations.isBow(body.getItemInHand(hand)))
                return hand;
        return null;
    }

    public boolean hasBow() {
        return this.getBowHand() != null;
    }

    public HumanoidArm getBowArm() {
        InteractionHand hand = this.getBowHand();
        return this.getArmForHand(hand == null ? InteractionHand.MAIN_HAND : hand);
    }

    public boolean isAimingBow() {
        return this.isUsingItem() && SnowmanDecorations.isBow(this.getUseItem());
    }

    @Nullable
    public InteractionHand getThrowingHand() {
        InteractionHand free = this.getFreeHand();

        if (free != null)
            return free;

        for (InteractionHand hand : InteractionHand.values())
            if (this.hasArm(this.getArmForHand(hand)))
                return hand;
        return null;
    }

    public Vec3 getHandPosition(InteractionHand hand) {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float side = this.getArmForHand(hand) == HumanoidArm.RIGHT ? HAND_SIDE_OFFSET : -HAND_SIDE_OFFSET;

        return this.position().add(-Mth.cos(yaw) * side - Mth.sin(yaw) * HAND_FORWARD_OFFSET, this.getBbHeight() * HAND_HEIGHT,
                -Mth.sin(yaw) * side + Mth.cos(yaw) * HAND_FORWARD_OFFSET);
    }

    public void shootArrow(LivingEntity target, float velocity) {
        InteractionHand bowHand = this.getBowHand();

        if (bowHand == null)
            return;

        ItemStack weapon = this.getItemInHand(bowHand);
        ItemStack ammo = new ItemStack(Items.ARROW);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, ammo, velocity, weapon);
        Vec3 origin = this.getHandPosition(bowHand);

        if (weapon.getItem() instanceof ProjectileWeaponItem weaponItem)
            arrow = weaponItem.customArrow(arrow, ammo, weapon);

        double dx = target.getX() - origin.x;
        double dy = target.getY(0.3333333333333333) - origin.y;
        double dz = target.getZ() - origin.z;

        arrow.setPos(origin);
        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2F, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.2F);
        this.level().addFreshEntity(arrow);
    }

    private Vec3 getSnowballAim(LivingEntity target, Vec3 origin, double gravity) {
        double distance = Math.sqrt(Mth.square(target.getX() - origin.x) + Mth.square(target.getZ() - origin.z));
        double flightTicks = distance / SNOWBALL_VELOCITY;
        double dx = target.getX() + (target.getX() - target.xo) * flightTicks - origin.x;
        double dy = target.getY(0.5) - origin.y;
        double dz = target.getZ() + (target.getZ() - target.zo) * flightTicks - origin.z;

        return new Vec3(dx, dy + 0.5 * gravity * flightTicks * flightTicks, dz);
    }

    public List<ItemStack> getDecorationDrops() {
        List<ItemStack> drops = new ArrayList<>();

        if (this.hasNose())
            drops.add(this.getNose().copy());

        for (ItemStack stack : List.of(this.getLeftArm(), this.getRightArm()))
            if (!stack.isEmpty())
                drops.add(stack.copy());

        for (ItemStack coal : this.getFace())
            drops.add(coal.copy());

        for (ItemStack button : this.getButtons())
            drops.add(button.copy());
        return drops;
    }

    private void setSpawnButtons(RandomSource random) {
        List<ItemStack> buttons = new ArrayList<>();

        for (int i = random.nextInt(DATA_BUTTONS.size() + 1); i > 0; i--)
            buttons.add(new ItemStack(Items.COAL));
        this.setButtons(buttons);
    }

    private void setSpawnEquipment(EquipmentSlot slot, ItemStack stack, RandomSource random) {
        if (stack.isEmpty() || stack.is(TagRegistry.SNOWMAN_CANNOT_WEAR))
            return;

        if (stack.is(ItemTags.TRIMMABLE_ARMOR) && random.nextFloat() < TRIM_CHANCE)
            this.registryAccess().registryOrThrow(Registries.TRIM_MATERIAL).getRandom(random).ifPresent(material ->
                    this.registryAccess().registryOrThrow(Registries.TRIM_PATTERN).getRandom(random).ifPresent(pattern ->
                            stack.set(DataComponents.TRIM, new ArmorTrim(material, pattern))));

        this.setItemSlot(slot, stack);
        this.setDropChance(slot, Mob.DEFAULT_EQUIPMENT_DROP_CHANCE);
    }

    public boolean growWithLargeSnowball() {
        if (this.getBottomSegment() instanceof SnowmanBodyEntity body)
            return body.growTaller();
        return this.growBody();
    }

    public boolean growBody() {
        if (this.getSnowmanPart() != SnowmanPart.HEAD || this.isPassenger())
            return false;

        SnowmanBodyEntity body = EntityRegistry.SNOWMAN_BODY.get().create(this.level());

        if (body == null)
            return false;

        body.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);

        if (!this.level().noCollision(body, body.getBoundingBox().expandTowards(0.0, this.getBbHeight(), 0.0)))
            return false;

        if (this.isPersistenceRequired())
            body.setPersistenceRequired();

        body.setCustomName(this.getCustomName());
        body.setCustomNameVisible(this.isCustomNameVisible());
        body.setOwnerUUID(this.getOwnerUUID());
        this.level().addFreshEntity(body);
        this.startRiding(body, true);
        return true;
    }

    private boolean canFightSnowman(SnowmanEntity snowman) {
        LivingEntity otherOwner = snowman.getOwner();
        return !Objects.equals(this.getOwnerUUID(), snowman.getOwnerUUID()) && (otherOwner == null || !this.isAlliedTo(otherOwner));
    }

    private boolean isWildSnowmanAttackingOwner(LivingEntity entity) {
        return entity instanceof SnowmanEntity snowman && snowman.getOwnerUUID() == null && snowman.getTarget() != null
                && snowman.getTarget().getUUID().equals(this.getOwnerUUID());
    }

    private boolean isDeadlyShellHit(DamageSource source, float damage) {
        return source.is(TagRegistry.IS_SPINNING_SHELL) && damage >= this.getHealth();
    }

    private void knockOffBottomSegment(DamageSource source) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (!(bottom.getFirstPassenger() instanceof SnowmanEntity next) || !(this.level() instanceof ServerLevel serverLevel))
            return;

        next.stopRiding();
        next.moveTo(bottom.getX(), bottom.getY(), bottom.getZ(), bottom.getYRot(), 0.0F);
        bottom.dropAllDeathLoot(serverLevel, source);
        LargeSnowballProjectile.spreadSnowPile(serverLevel, bottom.blockPosition(), 1.0F + SnowmanBlock.PILE_SIZE_PER_SEGMENT);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()), bottom.getX(),
                bottom.getY(0.5), bottom.getZ(), SNOW_PARTICLE_COUNT, bottom.getBbWidth() * 0.25, bottom.getBbHeight() * 0.25,
                bottom.getBbWidth() * 0.25, 0.05);
        SnowmanDecorations.playSound(serverLevel, bottom.position(), SoundEvents.SNOW_BREAK, SoundSource.NEUTRAL);
        bottom.discard();
    }

    private void tickSnowEffects() {
        if (this.isMelting())
            this.hurt(this.damageSources().onFire(), MELT_DAMAGE);

        if (this.isPassenger() || !ConfigRegistry.SNOWMAN_TRAIL.get() || !EventHooks.canEntityGrief(this.level(), this))
            return;

        BlockState snow = Blocks.SNOW.defaultBlockState();
        float spread = this.getBbWidth() * SNOW_TRAIL_SPREAD;

        for (int i = 0; i < 4; i++) {
            BlockPos pos = BlockPos.containing(this.getX() + (i % 2 * 2 - 1) * spread, this.getY(),
                    this.getZ() + (i / 2 % 2 * 2 - 1) * spread);

            if (this.level().getBlockState(pos).isAir() && snow.canSurvive(this.level(), pos)) {
                this.level().setBlockAndUpdate(pos, snow);
                this.level().gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this, snow));
            }
        }
    }

    public void setDefaultExpression(@Nullable SnowmanExpression expression) {
        this.defaultExpression = expression;
        this.calmExpression = expression;
        this.calmExpressionTicks = CALM_EXPRESSION_TICKS;
    }

    private SnowmanExpression tickCalmExpression(SnowmanExpression defaultExpression) {
        if (this.calmExpression == null || --this.calmExpressionTicks <= 0) {
            this.calmExpression = this.getRandom().nextFloat() < DEFAULT_EXPRESSION_CHANCE ? defaultExpression
                    : Util.getRandom(CALM_EXPRESSIONS.stream().filter(expression -> expression != defaultExpression).toList(), this.getRandom());
            this.calmExpressionTicks = CALM_EXPRESSION_TICKS + this.getRandom().nextInt(CALM_EXPRESSION_TICKS);
        }
        return this.calmExpression;
    }

    private boolean isMelting() {
        return ConfigRegistry.SNOWMAN_MELTS.get() && this.level().getBiome(this.blockPosition()).is(TagRegistry.MELTS_SNOWMAN);
    }

    private void tickExpression() {
        SnowmanEntity bottom = this.getBottomSegment();
        SnowmanEntity segment = bottom;
        boolean hurt = false;
        boolean targeting = false;

        while (segment != null) {
            hurt |= segment.hurtTime > 0;
            targeting |= segment.getTarget() != null;
            segment = segment.getFirstPassenger() instanceof SnowmanEntity passenger ? passenger : null;
        }

        this.idleTicks = bottom != null && bottom.getDeltaMovement().horizontalDistance() > IDLE_SPEED ? 0 : this.idleTicks + 1;

        SnowmanExpression current = this.getExpression();
        SnowmanExpression expression;

        if (this.isOnFire() || this.isMelting())
            expression = SnowmanExpression.SAD;
        else if (hurt)
            expression = SnowmanExpression.SHOCKED;
        else if (targeting)
            expression = SnowmanExpression.ANGRY;
        else if (this.getHealth() < this.getMaxHealth() * SAD_HEALTH_FRACTION)
            expression = SnowmanExpression.SAD;
        else if (this.defaultExpression != null)
            expression = this.tickCalmExpression(this.defaultExpression);
        else if (this.idleTicks >= IDLE_NEUTRAL_TICKS)
            expression = SnowmanExpression.NEUTRAL;
        else expression = current.isCheerful() ? current : SnowmanEntity.rollCheerfulExpression(this.getRandom());

        if (expression != current)
            this.setExpression(expression);
    }

    private static SnowmanExpression rollCheerfulExpression(RandomSource random) {
        float roll = random.nextFloat();

        if (roll < GRIN_CHANCE)
            return SnowmanExpression.GRIN;
        return roll < GRIN_CHANCE + SMILE_CHANCE ? SnowmanExpression.SMILE : SnowmanExpression.HAPPY;
    }

    private static ItemStack rollNose(RandomSource random) {
        if (SnowmanEntity.isChristmas() && random.nextFloat() < CANDY_CANE_NOSE_CHANCE)
            return new ItemStack(BlockRegistry.CANDY_CANE.get());

        float roll = random.nextFloat();

        if ((roll -= CARROT_NOSE_CHANCE) < 0.0F)
            return new ItemStack(Items.CARROT);
        if ((roll -= APPLE_NOSE_CHANCE) < 0.0F)
            return new ItemStack(Items.APPLE);
        if ((roll -= GOLDEN_CARROT_NOSE_CHANCE) < 0.0F)
            return new ItemStack(Items.GOLDEN_CARROT);
        if ((roll -= GOLDEN_APPLE_NOSE_CHANCE) < 0.0F)
            return new ItemStack(Items.GOLDEN_APPLE);
        if ((roll -= ENCHANTED_APPLE_NOSE_CHANCE) < 0.0F)
            return new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        return roll < MODDED_NOSE_CHANCE ? SnowmanEntity.rollModdedNose(random) : ItemStack.EMPTY;
    }

    private static ItemStack rollModdedNose(RandomSource random) {
        List<Item> noses = Stream.of(TagRegistry.SNOWMAN_APPLE_NOSES, TagRegistry.SNOWMAN_CARROT_NOSES)
                .flatMap(tag -> BuiltInRegistries.ITEM.getOrCreateTag(tag).stream())
                .filter(holder -> !holder.is(id -> id.location().getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)
                        || id.location().getPath().contains("candy_cane")))
                .map(Holder::value).distinct().toList();

        return noses.isEmpty() ? ItemStack.EMPTY : new ItemStack(Util.getRandom(noses, random));
    }

    private static ItemStack rollHeadItem(RandomSource random, DifficultyInstance difficulty) {
        if (SnowmanEntity.isChristmas() && random.nextFloat() < CHRISTMAS_HAT_CHANCE)
            return new ItemStack(ItemRegistry.CHRISTMAS_HAT.get());
        if (SnowmanEntity.isHalloween() && random.nextFloat() < HALLOWEEN_PUMPKIN_CHANCE)
            return new ItemStack(Items.CARVED_PUMPKIN);
        if (random.nextFloat() < HELMET_CHANCE * difficulty.getSpecialMultiplier())
            return new ItemStack(Mob.getEquipmentForSlot(EquipmentSlot.HEAD, SnowmanEntity.rollArmorTier(random)));

        float roll = random.nextFloat();

        if (roll < BLUE_BUCKET_CHANCE)
            return SnowmanEntity.dyedStack(ItemRegistry.PLASTIC_BUCKET.get(), DyeColor.BLUE);
        if (roll < BLUE_BUCKET_CHANCE + OTHER_BUCKET_CHANCE)
            return SnowmanEntity.dyedStack(ItemRegistry.PLASTIC_BUCKET.get(), SnowmanEntity.otherColor(DyeColor.BLUE, random));
        return ItemStack.EMPTY;
    }

    private static int rollArmorTier(RandomSource random) {
        int tier = random.nextInt(2);

        for (int i = 0; i < 3; i++)
            if (random.nextFloat() < ARMOR_TIER_UP_CHANCE)
                tier++;
        return tier;
    }

    private static ItemStack rollScarf(RandomSource random) {
        float roll = random.nextFloat();

        if (roll < YELLOW_SCARF_CHANCE)
            return new ItemStack(ItemRegistry.SCARF.get());
        if (roll < YELLOW_SCARF_CHANCE + OTHER_SCARF_CHANCE)
            return SnowmanEntity.dyedStack(ItemRegistry.SCARF.get(), SnowmanEntity.otherColor(DyeColor.YELLOW, random));
        return ItemStack.EMPTY;
    }

    private static ItemStack dyedStack(Item item, DyeColor color) {
        return DyedItemColor.applyDyes(new ItemStack(item), List.of(DyeItem.byColor(color)));
    }

    private static DyeColor otherColor(DyeColor excluded, RandomSource random) {
        int count = DyeColor.values().length;
        return DyeColor.byId((excluded.getId() + 1 + random.nextInt(count - 1)) % count);
    }

    private static boolean isChristmas() {
        LocalDate date = LocalDate.now();

        if (ConfigRegistry.FORCE_CHRISTMAS_HATS.get())
            return true;
        return !ConfigRegistry.DISABLE_CHRISTMAS_HATS.get() && (date.getMonthValue() == 12 && date.getDayOfMonth() >= 24
                || date.getMonthValue() == 1 && date.getDayOfMonth() <= 6);
    }

    private static boolean isHalloween() {
        LocalDate date = LocalDate.now();

        if (ConfigRegistry.FORCE_MOB_MASKS.get())
            return true;
        return !ConfigRegistry.DISABLE_MOB_MASKS.get() && date.getMonthValue() == 10 && date.getDayOfMonth() >= 30;
    }
}