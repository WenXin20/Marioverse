package com.wenxin2.marioverse.entities;

import com.mojang.authlib.GameProfile;
import com.wenxin2.marioverse.entities.ai.goals.LookAtEntityTagGoal;
import com.wenxin2.marioverse.entities.spawn_rules.DaytimeSpawnRules;
import com.wenxin2.marioverse.integration.CompatRegistry;
import com.wenxin2.marioverse.items.KoopaShoesItem;
import com.wenxin2.marioverse.registries.AttributesRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.PowerUpTypeRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.DyedItemUtils;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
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
import software.bernie.geckolib.util.GeckoLibUtil;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class KoopaTroopaEntity extends Monster implements CrackableEntity, GeoEntity {
    private static final EntityDataAccessor<Byte> DATA_ID_HIDE_FLAGS = SynchedEntityData.defineId(KoopaTroopaEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_BOUNCE_COUNT = SynchedEntityData.defineId(KoopaTroopaEntity.class, EntityDataSerializers.INT);
    public static final RawAnimation HIDE = RawAnimation.begin().thenPlayAndHold("move.hide");
    public static final RawAnimation IDLE = RawAnimation.begin().thenLoop("misc.idle");
    public static final RawAnimation SIT = RawAnimation.begin().thenLoop("misc.sit");
    public static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    private static final int CONTACT_ATTACK_COOLDOWN = 20;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private boolean isHiding;
    public int hideTicks = -1;
    public int hideAnimationTicks = 0;
    private int contactAttackCooldown;
    private boolean droppedShellItem;
    @Nullable private UUID stomperUUID;

    public KoopaTroopaEntity(EntityType<? extends KoopaTroopaEntity> type, Level world) {
        super(type, world);
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
        this.setPathfindingMalus(PathType.DOOR_OPEN, 1.0F);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
        this.xpReward = 5;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundRegistry.KOOPA_TROOPA_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundRegistry.KOOPA_TROOPA_DEATH.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundRegistry.KOOPA_TROOPA_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BOUNCE_COUNT, 0);
        builder.define(DATA_ID_HIDE_FLAGS, (byte)0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.4D));
        this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.6D, false));
        this.goalSelector.addGoal(3, new LookAtEntityTagGoal(this, this.getCanAttackTag(), 8.0F, 1.0F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
    }

    public TagKey<EntityType<?>> getCanAttackTag() {
        return TagRegistry.GREEN_KOOPA_TROOPA_CAN_ATTACK;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "walk", 5, this::walkAnimation));
        controllers.add(new AnimationController<>(this, "hide_controller", 5, state -> PlayState.STOP)
                .triggerableAnim("hide", HIDE));
    }

    protected <E extends GeoAnimatable> PlayState walkAnimation(final AnimationState<E> event) {
        if ((this.isPassenger() && !(this.getVehicle() instanceof LivingEntity))) {
            event.setAndContinue(SIT);
            return PlayState.CONTINUE;
        }

        if (!this.isHiding()) {
            if (event.isMoving() || this.getDeltaMovement().horizontalDistance() >= 0.01) {
                event.setAndContinue(WALK);
                return PlayState.CONTINUE;
            } else {
                event.setAndContinue(IDLE);
                return PlayState.CONTINUE;
            }
        } else return PlayState.CONTINUE;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("HideFlags", this.entityData.get(DATA_ID_HIDE_FLAGS));
        tag.putInt("BounceCount", this.entityData.get(DATA_BOUNCE_COUNT));
        tag.putInt("HideTicks", this.hideTicks);
        tag.putBoolean("IsHiding", this.isHiding());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_BOUNCE_COUNT, tag.getInt("BounceCount"));
        this.entityData.set(DATA_ID_HIDE_FLAGS, tag.getByte("HideFlags"));
        this.hideTicks = tag.getInt("HideTicks");
        this.hide(tag.getBoolean("IsHiding"));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.contactAttackCooldown > 0)
            this.contactAttackCooldown--;

        if (this.hideTicks > 0 && this.getDeltaMovement().horizontalDistance() == 0)
            this.hideTicks--;

        if (!this.level().isClientSide && this.hideAnimationTicks > 0) {
            this.hideAnimationTicks--;
            this.spawnKoopaShell(this.getHealth(), this.getHideDuration(), 0, true, true);
        }
    }

    @Override
    public void aiStep() {
        if (!this.isHiding())
            super.aiStep();
    }

    @Override
    protected void doPush(Entity entity) {
        this.attackOnContact(entity);
        super.doPush(entity);
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (source.is(TagRegistry.HIDES_KOOPA_TROOPA)) {
            this.hide(true);
            this.getNavigation().stop();
            this.setXxa(0.0F);
            this.setSpeed(0.0F);
            this.ejectPassengers();
            this.hideTicks = this.getHideDuration();
            this.hideAnimationTicks = 15;
            this.stomperUUID = source.getEntity() instanceof LivingEntity stomper ? stomper.getUUID() : null;
            this.triggerAnim("hide_controller", "hide");
            this.level().playSound(null, this.blockPosition(), SoundRegistry.KOOPA_TROOPA_STOMP.get(),
                    SoundSource.HOSTILE, 1.0F, pitch);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void dropFromLootTable(DamageSource source, boolean hitByPlayer) {
        super.dropFromLootTable(source, hitByPlayer);
        Collection<ItemEntity> drops = this.captureDrops();

        if (drops == null || !(this.getKoopaShellItem() instanceof SpawnEggItem shellItem))
            return;

        for (ItemEntity drop : drops) {
            if (drop.getItem().is(shellItem)) {
                this.droppedShellItem = true;
                drop.setItem(ShellEntity.createShellItem(shellItem, this.getBounceCount()));
            }
        }
    }

    @Override
    protected void triggerOnDeathMobEffects(RemovalReason reason) {
        if (this.level() instanceof ServerLevel && !this.droppedShellItem && this.getRandom().nextFloat() < 0.25f
                && reason == RemovalReason.KILLED)
            this.spawnKoopaShell(this.getMaxHealth(), -1, -1, false, false);

        super.triggerOnDeathMobEffects(reason);
    }

    @Override
    public int getCurrentSwingDuration() {
        if (MobEffectUtil.hasDigSpeed(this))
            return 10 - (1 + MobEffectUtil.getDigSpeedAmplification(this));
        else return this.hasEffect(MobEffects.DIG_SLOWDOWN) ? 10 + (1 + this.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) * 2 : 10;
    }

    @NotNull
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float height) {
        if (entity instanceof KoopaTroopaEntity || entity instanceof DryBonesEntity)
            return new Vec3(0.0D, this.getBbHeight() - 0.5D, 0.0D);
        return super.getPassengerAttachmentPoint(entity, dimensions, height);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);

        if (random.nextFloat() < (this.level().getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
            int i = random.nextInt(3);
            if (i == 0)
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            else this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
        }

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
        if (this.canTakeItem(player.getItemInHand(hand)) && player.isCreative()) {
            this.equipItemIfPossible(player.getItemInHand(hand));
            return InteractionResult.SUCCESS;
        } else return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData groupData) {
        RandomSource random = levelAccessor.getRandom();
        this.populateDefaultEquipmentSlots(random, difficulty);
        this.populateDefaultEquipmentEnchantments(levelAccessor, random, difficulty);

        if (groupData instanceof KoopaGroupData koopaGroupData) {
            if (koopaGroupData.canSpawnJockey) {
                if (random.nextDouble() < 0.05) {
                    List<Mob> nearbyEntities = levelAccessor.getEntitiesOfClass(
                            Mob.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0),
                            entity -> entity.getType().is(TagRegistry.KOOPA_CAN_RIDE) && !entity.isVehicle()
                    );

                    if (!nearbyEntities.isEmpty()) {
                        Mob mob = nearbyEntities.getFirst();
                        this.startRiding(mob);
                    }
                } else if (random.nextDouble() < 0.05) {
                    Optional<? extends Holder<EntityType<?>>> randomEntityHolder = levelAccessor.registryAccess()
                            .registryOrThrow(Registries.ENTITY_TYPE)
                            .getTag(TagRegistry.KOOPA_CAN_RIDE)
                            .flatMap(tag -> tag.getRandomElement(random));

                    if (randomEntityHolder.isPresent()) {
                        EntityType<?> entityType = randomEntityHolder.get().value();
                        Mob mob = (Mob) entityType.create(this.level());
                        if (mob != null) {
                            mob.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                            mob.finalizeSpawn(levelAccessor, difficulty, MobSpawnType.JOCKEY, null);
                            this.startRiding(mob);
                            levelAccessor.addFreshEntity(mob);
                        }
                    }
                }
            }
        }

        if (random.nextFloat() < 0.01F && this.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TURTLE_HELMET));
        if (random.nextFloat() < 0.25F && this.getItemBySlot(EquipmentSlot.FEET).isEmpty())
            this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
        else if (random.nextFloat() < 0.85F && this.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            ItemStack koopaShoes = new ItemStack(this.getKoopaShoes());

            if (random.nextFloat() < 0.15F)
                KoopaShoesItem.applyRandomTrim(levelAccessor, random, koopaShoes);
            this.setItemSlot(EquipmentSlot.FEET, koopaShoes);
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
            List<ServerPlayer> players = levelAccessor.getLevel().players();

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
                    levelAccessor.registryAccess().registryOrThrow(Registries.ITEM)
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
                    levelAccessor.registryAccess().registryOrThrow(Registries.BLOCK)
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
        return super.finalizeSpawn(levelAccessor, difficulty, spawnType, groupData);
    }

    public static boolean checkKoopaSpawnRules(EntityType<? extends Monster> entityType, ServerLevelAccessor serverWorld,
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

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    public Crackiness.Level getCrackiness() {
        return Crackiness.WOLF_ARMOR.byFraction(1.0F - ((float) this.getBounceCount() / ConfigRegistry.MAX_KOOPA_SHELL_DAMAGE_POINTS.getAsInt()));
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (!KoopaTroopaEntity.this.isHiding()) {
                    super.clientTick();
                }
            }
        };
    }

    public static class KoopaGroupData implements SpawnGroupData {
        public final boolean canSpawnJockey;

        public KoopaGroupData(boolean canSpawnJockey) {
            this.canSpawnJockey = canSpawnJockey;
        }
    }

    public boolean isHiding() {
        return this.isHiding;
    }

    public void hide(boolean isHiding) {
        this.setHideFlag(8, isHiding);
        this.isHiding = isHiding;
    }

    private boolean getHideFlag(int i) {
        return (this.entityData.get(DATA_ID_HIDE_FLAGS) & i) != 0;
    }

    private void setHideFlag(int i, boolean b) {
        byte b0 = this.entityData.get(DATA_ID_HIDE_FLAGS);
        if (b) {
            this.entityData.set(DATA_ID_HIDE_FLAGS, (byte)(b0 | i));
        } else {
            this.entityData.set(DATA_ID_HIDE_FLAGS, (byte)(b0 & ~i));
        }
    }

    @NotNull
    public KoopaShellEntity getKoopaShellEntity() {
        return new KoopaShellEntity(EntityRegistry.GREEN_KOOPA_SHELL.get(), this.level());
    }

    @NotNull
    public Item getKoopaShellItem() {
        return ItemRegistry.GREEN_KOOPA_SHELL.get();
    }

    @NotNull
    public Item getKoopaShoes() {
        return ItemRegistry.GREEN_KOOPA_SHOES.get();
    }

    @NotNull
    public Integer getHideDuration() {
        return ConfigRegistry.GREEN_KOOPA_TROOPA_HIDE_DURATION.get();
    }

    public void setBounceCount(int bounceCount) {
        this.entityData.set(DATA_BOUNCE_COUNT, bounceCount);
    }

    public int getBounceCount() {
        return this.entityData.get(DATA_BOUNCE_COUNT);
    }

    public void spawnKoopaShell(float shellHealth, int hideTicks, int emergeAnimationTicks, boolean saveArmor, boolean savePowerUp) {
        if (hideAnimationTicks == 0) {
            KoopaShellEntity shell = this.getKoopaShellEntity();

            shell.setBounceCount(this.getBounceCount());
            shell.setHideTicks(hideTicks);
            shell.setAngerTarget(this.stomperUUID);
            shell.setPos(this.getX(), this.getY(), this.getZ());
            shell.setYRot(this.getYRot());
            shell.setXRot(this.getXRot());
            shell.yBodyRot = this.yBodyRot;
            shell.setYHeadRot(this.getYHeadRot());
            shell.emergeAnimationTicks = emergeAnimationTicks;
            shell.setNoAi(this.isNoAi());

            this.copyAttributeWithModifiers(shell, Attributes.MAX_HEALTH);
            this.copyAttributeWithModifiers(shell, Attributes.SAFE_FALL_DISTANCE);
            this.copyAttributeWithModifiers(shell, Attributes.SCALE);
            this.copyAttributeWithModifiers(shell, AttributesRegistry.EYE_HEIGHT_SCALE);
            this.copyAttributeWithModifiers(shell, AttributesRegistry.HEIGHT_SCALE);
            this.copyAttributeWithModifiers(shell, AttributesRegistry.WIDTH_SCALE);
            this.copyAttributeWithModifiers(shell, Attributes.STEP_HEIGHT);
            shell.setHealth(shellHealth);

            if (saveArmor) {
                for (EquipmentSlot slot : EquipmentSlot.values())
                    shell.setItemSlot(slot, this.getItemBySlot(slot).copy());
            }

            if (savePowerUp) {
                shell.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM));
                shell.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, this.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER));
                shell.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, this.getData(DataAttachmentRegistry.HAS_ICE_FLOWER));
                shell.setData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM));
                shell.setData(DataAttachmentRegistry.HAS_MINI_MUSHROOM, this.getData(DataAttachmentRegistry.HAS_MINI_MUSHROOM));
                shell.setData(DataAttachmentRegistry.HAS_SUPER_STAR, this.getData(DataAttachmentRegistry.HAS_SUPER_STAR));
                shell.setData(DataAttachmentRegistry.SUPER_STAR_DURATION, this.getData(DataAttachmentRegistry.SUPER_STAR_DURATION));
                if (this.hasData(DataAttachmentRegistry.FIRE_FLOWER_DURATION))
                    shell.setData(DataAttachmentRegistry.FIRE_FLOWER_DURATION, this.getData(DataAttachmentRegistry.FIRE_FLOWER_DURATION));
                if (this.hasData(DataAttachmentRegistry.ICE_FLOWER_DURATION))
                    shell.setData(DataAttachmentRegistry.ICE_FLOWER_DURATION, this.getData(DataAttachmentRegistry.ICE_FLOWER_DURATION));
                if (this.hasData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION))
                    shell.setData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION, this.getData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION));
                shell.setData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME, this.getData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME));

                Optional<ICuriosItemHandler> curiosInventory = CuriosApi.getCuriosInventory(this);
                Optional<ICuriosItemHandler> curiosInventoryShell = CuriosApi.getCuriosInventory(shell);
                if (curiosInventory.isPresent() && curiosInventoryShell.isPresent() && ConfigRegistry.EQUIP_COSTUMES_MOBS.get()
                        && this.getType().is(TagRegistry.CANNOT_LOSE_POWER_UP)) {
                    Map<String, ICurioStacksHandler> curios = curiosInventory.get().getCurios();
                    Map<String, ICurioStacksHandler> curiosShell = curiosInventoryShell.get().getCurios();

                    String[] slotTypes = {"costume_hat", "costume_shirt", "costume_pants", "costume_shoes"};
                    for (String slotType : slotTypes) {
                        ICurioStacksHandler slotHandler = curios.get(slotType);
                        ICurioStacksHandler slotHandlerShell = curiosShell.get(slotType);
                        if (slotHandler != null) {
                            ItemStack stack = slotHandler.getStacks().getStackInSlot(0);
                            if (slotHandlerShell != null)
                                slotHandlerShell.getStacks().setStackInSlot(0, stack.copy());
                        }
                    }
                }
            }

            this.level().addFreshEntity(shell);
            this.remove(RemovalReason.DISCARDED);
        }
    }

    public void copyAttributeWithModifiers(LivingEntity entity, Holder<Attribute> attribute) {
        AttributeInstance originalAttribute = this.getAttribute(attribute);
        AttributeInstance newAttribute = entity.getAttribute(attribute);

        if (originalAttribute != null && newAttribute != null) {
            newAttribute.setBaseValue(originalAttribute.getBaseValue());
            for (AttributeModifier modifier : originalAttribute.getModifiers())
                newAttribute.addPermanentModifier(modifier);
        }
    }

    protected boolean canAttackOnContact(LivingEntity target) {
        return target == this.getTarget() || target.getType().is(this.getCanAttackTag());
    }

    private void attackOnContact(Entity entity) {
        if (this.level().isClientSide() || this.contactAttackCooldown > 0 || !this.isAlive() || this.isHiding()
                || this.level().getDifficulty() == Difficulty.PEACEFUL)
            return;

        if (!(entity instanceof LivingEntity target) || this.isAlliedTo(target) || !this.canAttack(target)
                || !this.canAttackOnContact(target))
            return;

        if (target.getBoundingBox().minY > this.getY() + this.getBbHeight() * 0.5D)
            return;

        this.swing(InteractionHand.MAIN_HAND);
        this.doHurtTarget(target);
        this.contactAttackCooldown = CONTACT_ATTACK_COOLDOWN;
    }
}
