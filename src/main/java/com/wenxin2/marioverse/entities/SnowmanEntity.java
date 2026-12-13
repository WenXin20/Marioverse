package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.blocks.states.SnowmanNose;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.ai.goals.ProtectOwnerGoal;
import com.wenxin2.marioverse.registries.ItemRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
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

public class SnowmanEntity extends PathfinderMob implements GeoEntity, OwnableEntity, RangedAttackMob, SnowmanDecoratable {
    public static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    public static final RawAnimation WALK_INVERSE = RawAnimation.begin().thenLoop("move.walk_inverse");
    private static final EntityDataAccessor<ItemStack> DATA_FACE = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> DATA_LEFT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> DATA_RIGHT_ARM = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final List<EntityDataAccessor<ItemStack>> DATA_BUTTONS = List.of(
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK),
            SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.ITEM_STACK));
    private static final EntityDataAccessor<Integer> DATA_NOSE = SynchedEntityData.defineId(SnowmanEntity.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Nullable private RawAnimation currentAnimation;
    @Nullable private UUID ownerUUID;
    private boolean display;

    public SnowmanEntity(EntityType<? extends SnowmanEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FACE, ItemStack.EMPTY);
        builder.define(DATA_LEFT_ARM, ItemStack.EMPTY);
        builder.define(DATA_RIGHT_ARM, ItemStack.EMPTY);

        for (EntityDataAccessor<ItemStack> accessor : DATA_BUTTONS)
            builder.define(accessor, ItemStack.EMPTY);
        builder.define(DATA_NOSE, SnowmanNose.NONE.ordinal());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Nose", this.getNose().getSerializedName());

        if (this.hasFace())
            tag.put("Face", this.getFace().save(this.registryAccess()));
        if (this.hasLeftArm())
            tag.put("LeftArm", this.getLeftArm().save(this.registryAccess()));
        if (this.hasRightArm())
            tag.put("RightArm", this.getRightArm().save(this.registryAccess()));
        if (this.getOwnerUUID() != null)
            tag.putUUID("Owner", this.getOwnerUUID());

        ListTag buttonList = new ListTag();

        for (ItemStack button : this.getButtons())
            buttonList.add(button.save(this.registryAccess()));
        tag.put("Buttons", buttonList);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setNose(SnowmanNose.byName(tag.getString("Nose")));
        this.setFace(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("Face")));
        this.setLeftArm(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("LeftArm")));
        this.setOwnerUUID(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        this.setRightArm(ItemStack.parseOptional(this.registryAccess(), tag.getCompound("RightArm")));

        ListTag buttonList = tag.getList("Buttons", Tag.TAG_COMPOUND);
        List<ItemStack> buttons = new ArrayList<>();

        for (int i = 0; i < buttonList.size(); i++)
            buttons.add(ItemStack.parseOptional(this.registryAccess(), buttonList.getCompound(i)));
        this.setButtons(buttons);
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
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 20, 40, 15.0F) {
            @Override
            public boolean canUse() {
                return SnowmanEntity.this.hasBow() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return SnowmanEntity.this.hasBow() && super.canContinueToUse();
            }

            @Override
            public void start() {
                super.start();
                SnowmanEntity.this.setAggressive(true);
            }

            @Override
            public void stop() {
                super.stop();
                SnowmanEntity.this.setAggressive(false);
            }
        });
        this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 20, 10.0F) {
            @Override
            public boolean canUse() {
                return !SnowmanEntity.this.hasMeleeWeapon() && !SnowmanEntity.this.hasBow() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !SnowmanEntity.this.hasMeleeWeapon() && !SnowmanEntity.this.hasBow() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new ProtectOwnerGoal<>(this));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                target -> this.getOwnerUUID() != null && target instanceof Enemy));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                target -> this.getOwnerUUID() == null));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, 10, true, false,
                target -> this.getOwnerUUID() == null));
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
        return this.ownerUUID;
    }

    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isPassenger()) {
            SnowmanEntity bottom = this.getBottomSegment();

            this.setYRot(bottom.getYRot());
            this.yRotO = bottom.yRotO;
            this.yBodyRot = bottom.yBodyRot;
            this.yBodyRotO = bottom.yBodyRotO;
        }
    }

    @Override
    public void knockback(double strength, double x, double z) {
        SnowmanEntity bottom = this.getBottomSegment();

        if (bottom == this)
            super.knockback(strength, x, z);
        else bottom.knockback(strength, x, z);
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

        Snowball snowball = new Snowball(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - 1.1F - snowball.getY();
        double dz = target.getZ() - this.getZ();
        InteractionHand hand = body == null ? null : body.getThrowingHand();

        snowball.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2F, dz, 1.6F, 12.0F);
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.2F);
        this.level().addFreshEntity(snowball);

        if (hand != null)
            body.swing(hand);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !(target instanceof SnowmanEntity) && !target.getUUID().equals(this.getOwnerUUID()) && super.canAttack(target);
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
        SnowmanEntity head = this.getHeadSegment();
        return head != null && head != this ? head.getDamageAfterArmorAbsorb(source, damage) : super.getDamageAfterArmorAbsorb(source, damage);
    }

    @NotNull
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (SnowmanDecorations.isShears(stack)) {
            if (!this.canBeSheared())
                return super.mobInteract(player, hand);

            if (!this.level().isClientSide) {
                this.spawnAtLocation(this.shearNext(), this.getBbHeight() * 0.5F);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                SnowmanDecorations.playSound(this.level(), this.position(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.PLAYERS);
                this.gameEvent(GameEvent.SHEAR, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (stack.is(ItemRegistry.LARGE_SNOWBALL) && this.getBottomSegment() instanceof SnowmanBodyEntity body
                && !(body instanceof SnowmanLargeBodyEntity)) {
            if (!this.level().isClientSide && body.growTaller()) {
                SnowmanDecorations.playSound(this.level(), body.position(), SoundEvents.SNOW_PLACE, SoundSource.NEUTRAL);
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        if (SnowmanDecorations.isHandItem(stack)) {
            SnowmanEntity body = this.getSegment(SnowmanPart.BODY);
            InteractionHand bodyHand = body == null ? null : body.getFreeHand(this.getClickedSide(player));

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
            return super.mobInteract(player, hand);

        if (!this.level().isClientSide) {
            SnowmanDecorations.playDecorateSound(this.level(), target.position(), stack, SoundSource.NEUTRAL);
            SnowmanDecorations.decorate(target, target.getSnowmanPart(), stack, false, this.getClickedSide(player));
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    public ItemStack getFace() {
        return this.entityData.get(DATA_FACE);
    }

    public void setFace(ItemStack stack) {
        this.entityData.set(DATA_FACE, stack.copyWithCount(1));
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

    public SnowmanNose getNose() {
        return SnowmanNose.values()[Mth.clamp(this.entityData.get(DATA_NOSE), 0, SnowmanNose.values().length - 1)];
    }

    public void setNose(SnowmanNose nose) {
        this.entityData.set(DATA_NOSE, nose.ordinal());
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
    public InteractionHand getFreeHand(HumanoidArm side) {
        for (HumanoidArm arm : new HumanoidArm[] {side, side.getOpposite()}) {
            InteractionHand hand = arm == this.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;

            if ((arm == HumanoidArm.LEFT ? this.hasLeftArm() : this.hasRightArm()) && this.getItemInHand(hand).isEmpty())
                return hand;
        }
        return null;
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

    public boolean hasBow() {
        SnowmanEntity body = this.getSegment(SnowmanPart.BODY);
        return body != null && body.hasLeftArm() && body.hasRightArm() && SnowmanDecorations.isBow(body.getMainHandItem());
    }

    public boolean isAimingBow() {
        SnowmanEntity head = this.getHeadSegment();
        return head != null && head.isAggressive() && this.hasBow();
    }

    @Nullable
    public InteractionHand getThrowingHand() {
        HumanoidArm mainArm = this.getMainArm();

        if (mainArm == HumanoidArm.RIGHT ? this.hasRightArm() : this.hasLeftArm())
            return InteractionHand.MAIN_HAND;
        if (mainArm == HumanoidArm.RIGHT ? this.hasLeftArm() : this.hasRightArm())
            return InteractionHand.OFF_HAND;
        return null;
    }

    public void shootArrow(LivingEntity target, float velocity) {
        ItemStack weapon = this.getMainHandItem();
        ItemStack ammo = new ItemStack(Items.ARROW);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, ammo, velocity, weapon);

        if (weapon.getItem() instanceof ProjectileWeaponItem weaponItem)
            arrow = weaponItem.customArrow(arrow, ammo, weapon);

        double dx = target.getX() - this.getX();
        double dy = target.getY(0.3333333333333333) - arrow.getY();
        double dz = target.getZ() - this.getZ();

        arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2F, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.2F);
        this.level().addFreshEntity(arrow);
    }
}