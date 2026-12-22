package com.wenxin2.marioverse.entities;

import com.google.common.base.MoreObjects;
import com.wenxin2.marioverse.entities.projectiles.BouncingIceBallProjectile;
import com.wenxin2.marioverse.registries.AttributesRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DamageSourceRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ParticleRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.ResizableEntity;
import com.wenxin2.marioverse.utils.ResizeState;
import com.wenxin2.marioverse.utils.ServerParticleUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class IceCubeEntity extends Mob implements GeoEntity, HoldableEntity, TraceableEntity {
    private static final EntityDataAccessor<CompoundTag> FROZEN_DATA =
            SynchedEntityData.defineId(IceCubeEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> DATA_HELD_SLOT = SynchedEntityData.defineId(IceCubeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HOLDER_ID = SynchedEntityData.defineId(IceCubeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CRACKS = SynchedEntityData.defineId(IceCubeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ENCASED_ID = SynchedEntityData.defineId(IceCubeEntity.class, EntityDataSerializers.INT);
    private static final int THAW_WARNING_TICKS = 40;
    private static final int ENCASED_TICKS = 5;
    private static final int MAX_ENCASED_SHATTER_PARTICLES = 400;
    private static final float MAX_MINI_CARRY_SIZE = 1.25F;
    private static final float MIN_CRACK_STAGE = 3.0F;
    private static final int MAX_PICKAXE_HITS = 10;
    private static final float PICKAXE_HITS_PER_AREA = 1.0F;
    private static final int MIN_PICKAXE_HITS = 2;
    private static final float CUBE_PADDING = 1.55F;
    private static final double HOLD_GAP = 0.05;
    private static final double THROW_SPEED = 0.8;
    private static final float PLAYER_WIDTH_PADDING = 2.55F;
    private static final float TALL_HEIGHT_RATIO = 3.0F;
    private static final float TALL_WIDTH_MULTIPLIER = 2.0F;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    public Vec3 slidingMovement = new Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
    @Nullable private Entity cachedOwner;
    @Nullable private UUID ownerUUID;
    private CompoundTag frozenEntityData;
    private Entity displayEntity;
    @Nullable private Vec2 appliedSize;
    private boolean leftOwner;
    private int holdTicks;
    private boolean shatterOnLanding;
    private boolean thrown;
    private float previousFallDistance = 0;

    public IceCubeEntity(EntityType<? extends IceCubeEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public void setSliding(boolean isSliding) {
        this.setData(DataAttachmentRegistry.IS_SLIDING.get(), isSliding);
    }

    public boolean isSliding() {
        return this.getData(DataAttachmentRegistry.IS_SLIDING.get());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROZEN_DATA, new CompoundTag());
        builder.define(DATA_HELD_SLOT, -1);
        builder.define(DATA_HOLDER_ID, -1);
        builder.define(DATA_CRACKS, 0);
        builder.define(DATA_ENCASED_ID, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (FROZEN_DATA.equals(accessor) && level().isClientSide) {
            CompoundTag tag = this.entityData.get(FROZEN_DATA);
            if (!tag.isEmpty()) {
                this.frozenEntityData = tag.copy();
                this.updateSize();
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        tag.put("FrozenData", this.entityData.get(FROZEN_DATA).copy());

        if (this.getFrozenEntityData() != null)
            tag.put("FrozenEntityData", this.getFrozenEntityData());
        if (this.ownerUUID != null)
            tag.putUUID("OwnerUUID", this.ownerUUID);
        if (this.leftOwner)
            tag.putBoolean("LeftOwner", true);
        tag.putInt("Cracks", this.getCracks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        this.leftOwner = tag.getBoolean("LeftOwner");
        this.setCracks(tag.getInt("Cracks"));

        if (tag.contains("FrozenData", Tag.TAG_COMPOUND))
            this.entityData.set(FROZEN_DATA, tag.getCompound("FrozenData"));
        if (tag.contains("FrozenEntityData", Tag.TAG_COMPOUND))
            this.setFrozenEntityData(tag);

        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
            this.cachedOwner = null;
        }
        this.updateSize();
        this.reapplyPosition();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        Entity entity = this.getOwner();
        return new ClientboundAddEntityPacket(this, serverEntity, entity == null ? 0 : entity.getId());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        Entity entity = this.level().getEntity(packet.getData());
        if (entity != null)
            this.setOwner(entity);
    }

    @Override
    public void tick() {
        if (this.isEncasing()) {
            this.tickEncasing();
            return;
        }

        if (!this.level().isClientSide && this.tickCount >= ENCASED_TICKS && this.containsInstantShatterEntity()) {
            if (this.isHeld())
                this.releaseHold();
            this.shatterIceCube(this, false, false, false);
            return;
        }

        if (this.isHeld()) {
            super.tick();
            this.tickHolding();
            return;
        }

        List<Entity> entitiesOnTop = this.getEntitiesOnTop();
        Vec3 previousPosition = this.position();
        Vec3 previousVelocity = this.getDeltaMovement();
        super.tick();
        Vec3 movement = this.position().subtract(previousPosition);
        this.carryEntitiesOnTop(entitiesOnTop, movement);
        Level world = this.level();

        if (!this.leftOwner)
            this.leftOwner = this.checkLeftOwner();

        if (this.onGround() && this.getDeltaMovement().horizontalDistance() <= 0.005) {
            if (this.getEntityFrozenDuration() > 0)
                this.setEntityFrozenDuration(this.getEntityFrozenDuration() - 1);
        }

        if (this.getEntityFrozenDuration() == 0 || (this.shatterOnLanding && this.onGround()))
            this.shatterIceCube(this, false, false, false);

        if (world.isClientSide)
            this.spawnThawDrips();

        if (this.getTicksInAir() > 0) {
            if (this.isInWaterOrBubble())
                this.setTicksInAir(0);
            else if (!this.onGround())
                this.setTicksInAir(this.getTicksInAir() - 1);
        }

        if (this.getDeltaMovement().horizontalDistance() > 0.1 || movement.horizontalDistance() > 0.1)
            this.spawnSnowParticles();

        this.updateSize();

        if (this.thrown) {
            this.resetFallDistance();
            this.previousFallDistance = 0;

            if (this.onGround() && this.getDeltaMovement().horizontalDistance() <= 0.005)
                this.thrown = false;
        }

        if (!this.isOnSolidGround() && this.fallDistance > this.previousFallDistance)
            this.previousFallDistance = this.fallDistance;
        if (this.isOnSolidGround() && this.previousFallDistance > 3) {
            this.shatterIceCube(this, true, false, false);
            this.previousFallDistance = 0;
        }

        if (this.isSliding() && this.isAlive() && !this.isNoAi()) {
            BlockPos posBelow = this.blockPosition().below();
            BlockState stateBelow = level().getBlockState(posBelow);
            float friction = stateBelow.getFriction(level(), posBelow, this);
            double slideFriction = /*(friction > 0.8) ? 0.4 + friction / 1.5 :*/ 1.0;
            Vec3 slideMotion = this.slidingMovement.scale(slideFriction);

            if ((this.onGround()) && this.getDeltaMovement().horizontalDistance() > 0.0001) {
                this.setDeltaMovement(slideMotion.x, this.getDeltaMovement().y, slideMotion.z);
                this.slidingMovement = new Vec3(slideMotion.x, this.getDeltaMovement().y, slideMotion.z);
                this.hasImpulse = true;
            }
        }

        this.collideWithFire(world);
        this.collideWithEntity();

        if (this.horizontalCollision && previousVelocity.horizontalDistance() > 0.1)
            this.shatterIceCube(this, false, true, false);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (itemstack.is(Items.NAME_TAG))
            return InteractionResult.PASS;

        if (hand == InteractionHand.MAIN_HAND && this.canBePickedUpBy(player)) {
            if (!this.level().isClientSide)
                this.startHolding(player);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Nullable
    @Override
    public ItemStack getPickedResult(@NotNull HitResult target) {
        if (displayEntity != null) {
            Entity entityInstance = this.displayEntity.getType().create(level());
            Item spawnEggItem = SpawnEggItem.byId(this.displayEntity.getType());
            if (spawnEggItem != null) {
                return new ItemStack(spawnEggItem);
            } else if (entityInstance != null) {
                ItemStack pickedResult = entityInstance.getPickedResult(target);
                if (pickedResult != null && !pickedResult.isEmpty())
                    return pickedResult;
            }
        }
        return super.getPickedResult(target);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.DROWN)
                || super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        Level world = this.level();
        BlockPos posBelow = this.blockPosition().below();
        BlockState stateBelow = world.getBlockState(posBelow);

        if (this.level().isClientSide || this.isRemoved()) {
            return true;
        } else if (this.isEncasing() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        } else if (this.isInvulnerableTo(source) || (this.isHeld() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
            return false;
        } else if (source.getDirectEntity() instanceof BouncingIceBallProjectile && this.getType().is(TagRegistry.ICE_BALL_IMMUNE)) {
            return false;
        } else if (source.getEntity() instanceof LivingEntity entity && entity.getMainHandItem().is(ItemTags.PICKAXES)) {
            this.hitWithPickaxe();
            return true;
        } else if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.shatterIceCube(null, false, false, false);
            return true;
        } else {
            float friction = stateBelow.getFriction(world, posBelow, this);
            double slideSpeed;

            if (friction > 0.6)
                slideSpeed = 0.4 + friction / 1.5;
            else slideSpeed = 1.0;

            Vec3 slideDirection = new Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);

            if (source.getEntity() != null) {
                Vec3 attackerPos = source.getEntity().position();
                Vec3 hitPos = this.position();
                Vec3 slideDirRaw = hitPos.subtract(attackerPos).normalize();
                slideDirection = new Vec3(slideDirRaw.x, this.getDeltaMovement().y, slideDirRaw.z).normalize();
            } else if (source.getDirectEntity() != null)
                slideDirection = source.getDirectEntity().getDeltaMovement().normalize();

            Vec3 movement = slideDirection.scale(slideSpeed);

            if (!isNoAi() || !(this.displayEntity instanceof Mob)) {
                this.setDeltaMovement(movement.x, this.getDeltaMovement().y, movement.z);
                this.slidingMovement = new Vec3(movement.x, this.getDeltaMovement().y, movement.z);
                this.hasImpulse = true;
                this.setOwner(source.getEntity());
                this.setSliding(true);
                this.leftOwner = false;
            }
            return true;
        }
    }

    @Override
    protected boolean wouldNotSuffocateAtTargetPose(Pose pose) {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return super.canCollideWith(entity);
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isHeld() && !this.isEncasing();
    }

    @Override
    public boolean isPushable() {
        return !this.isHeld() && !this.isEncasing();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (!this.isHeld())
            super.travel(travelVector);
    }

    @Override
    protected void doPush(Entity entity) {
        if (!this.isEntityAbove(entity))
            super.doPush(entity);
    }

    @Override
    public void push(Entity entity) {
        if (!(entity instanceof IceCubeEntity) && !this.isEntityAbove(entity)) {
            if (!entity.noPhysics && !this.noPhysics) {
                double d0 = entity.getX() - this.getX();
                double d1 = entity.getZ() - this.getZ();
                double d2 = Mth.absMax(d0, d1);
                if (d2 >= 0.01F) {
                    d2 = Math.sqrt(d2);
                    d0 /= d2;
                    d1 /= d2;
                    double d3 = 1.0 / d2;
                    if (d3 > 1.0)
                        d3 = 1.0;

                    d0 *= d3;
                    d1 *= d3;
                    d0 *= 0.05F;
                    d1 *= 0.05F;

                    if (!this.isVehicle() && this.isPushable())
                        this.push(-d0, 0.0, -d1);
                    if (!entity.isVehicle() && entity.isPushable())
                        entity.push(d0, 0.0, d1);
                }
            }
        }
    }

    @Override
    public float maxUpStep() {
        return 0.6F;
    }

    @Override
    public void move(MoverType type, Vec3 movement) {
        int steps = Mth.ceil(movement.horizontalDistance() / 0.25);
        if (type != MoverType.SELF || steps <= 1) {
            super.move(type, movement);
            return;
        }

        Vec3 velocity = this.getDeltaMovement();
        Vec3 stepMovement = movement.scale(1.0 / steps);

        for (int i = 0; i < steps; i++) {
            this.setDeltaMovement(velocity);
            super.move(type, stepMovement);
            if (this.horizontalCollision || this.isRemoved())
                break;
        }
    }

    @Override
    protected double getDefaultGravity() {
        return 0.06;
    }

    @Override
    public boolean isNoGravity() {
        if (this.getTicksInAir() > 0 && !this.onGround()
                && this.getDeltaMovement().horizontalDistance() == 0)
            return true;
        else if (this.isNoAi())
            return true;
        else return super.isNoGravity();
    }

    @Override
    protected void applyGravity() {
        if (this.getTicksInAir() == 0 && !this.isNoAi())
            super.applyGravity();
    }

    @Override
    public boolean canBeRiddenUnderFluidType(FluidType type, Entity riderEntity) {
        return true;
    }

    @Override
    protected boolean canRide(Entity riderEntity) {
        return true;
    }

    @Override
    protected void positionRider(Entity riderEntity, MoveFunction moveFunction) {
        if (this.isAlive())
            moveFunction.accept(riderEntity, this.getX(), this.getY() + riderEntity.getBbHeight() / 4, this.getZ());
        else super.positionRider(riderEntity, moveFunction);

        if (riderEntity instanceof Player player) {
            player.setYRot(this.getYRot());
            player.yRotO = this.getYRot();
        }
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean canControlVehicle() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !this.isHeld() && !this.isEncasing();
    }

    @Override
    public boolean shouldBeSaved() {
        return !this.isEncasing() && super.shouldBeSaved();
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        if (!this.getPassengers().isEmpty())
            return false;
        return this.getFrozenEntityData() == null;
    }

    @Override
    public void turn(double yaw, double pitch) {
    }

    @Override
    public void setYRot(float yaw) {
    }

    @Override
    public void setYHeadRot(float yaw) {
    }

    @Override
    public void setYya(float yaw) {
    }

    @Override
    public void setRot(float yaw, float pitch) {
    }

    @NotNull
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        Vec2 size = this.getCubeSize(1.0F);
        return EntityDimensions.scalable(size.x, size.y);
    }

    public void setOwner(@Nullable Entity entity) {
        if (entity != null) {
            this.ownerUUID = entity.getUUID();
            this.cachedOwner = entity;
        }
    }

    @Nullable
    @Override
    public Entity getOwner() {
        if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
            return this.cachedOwner;
        } else if (this.ownerUUID != null && this.level() instanceof ServerLevel serverWorld) {
            this.cachedOwner = serverWorld.getEntity(this.ownerUUID);
            return this.cachedOwner;
        } else return null;
    }

    @Override
    public void restoreFrom(Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof IceCubeEntity iceCube)
            this.cachedOwner = iceCube.cachedOwner;
    }

    protected boolean ownedBy(Entity entity) {
        return entity.getUUID().equals(this.ownerUUID);
    }

    public Entity getEffectSource() {
        return MoreObjects.firstNonNull(this.getOwner(), this);
    }

    private boolean checkLeftOwner() {
        Entity entity = this.getOwner();
        if (entity != null) {
            for (Entity entity1 : this.level().getEntities(this,
                    this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0),
                    mob -> !mob.isSpectator() && mob.isPickable())) {
                if (entity1.getRootVehicle() == entity.getRootVehicle())
                    return false;
            }
        }
        return true;
    }

    public boolean deflect(@Nullable Entity entity, @Nullable Entity ownerEntity, boolean deflect) {
        if (!this.level().isClientSide) {
            this.setOwner(ownerEntity);
            this.onDeflection(entity, deflect);
        }
        return true;
    }

    protected void onDeflection(@Nullable Entity entity, boolean deflect) {
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(new Vec3(-motion.x, motion.y, -motion.z));
    }

    public void setFrozenEntity(Entity entity, int ticksFrozen) {
        if (entity != null) {
            float eyeHeightScale = 1.0F;
            float heightScale = 1.0F;
            float widthScale = 1.0F;
            AABB frozenBox = entity.getBoundingBox();
            Vec3 frozenBoxCenter = frozenBox.getCenter();
            float frozenWidth = (float) Math.max(frozenBox.getXsize(), frozenBox.getZsize());
            float frozenHeight = (float) frozenBox.getYsize();
            this.frozenEntityData = new CompoundTag();
            entity.saveWithoutId(this.frozenEntityData);
            this.frozenEntityData.putUUID("UUID", entity.getUUID());

            if (entity instanceof LivingEntity livingEntity) {
                eyeHeightScale = ResizeState.getEyeHeight(livingEntity, 1.0F);
                heightScale = ResizeState.getHeight(livingEntity, 1.0F);
                widthScale = ResizeState.getWidth(livingEntity, 1.0F);

                this.copyAllAttributes(livingEntity);
                this.setYBodyRot(livingEntity.yBodyRot);
                this.getFrozenEntityData().putFloat("YBodyRot", livingEntity.yBodyRot);
            }

            if (entity instanceof Mob mob)
                this.setNoAi(mob.isNoAi());

            if (!level().isClientSide) {
                this.setBodyRotation(entity.getYRot());
                this.setHeadRotation(entity.getYHeadRot());
                this.setPitch(entity.getXRot());
                this.getFrozenEntityData().putString("id", EntityType.getKey(entity.getType()).toString());
                this.getFrozenEntityData().putFloat("BodyRotation", entity.getYRot());
                this.getFrozenEntityData().putFloat("HeadRotation", entity.getYHeadRot());
                this.getFrozenEntityData().putFloat("Pitch", entity.getXRot());
                this.getFrozenEntityData().putFloat("EyeHeight", entity.getEyeHeight());
                this.getFrozenEntityData().putFloat("Height", frozenHeight);
                this.getFrozenEntityData().putFloat("Width", frozenWidth);
                this.getFrozenEntityData().putDouble("OffsetX", entity.getX() - frozenBoxCenter.x);
                this.getFrozenEntityData().putDouble("OffsetY", entity.getY() - frozenBox.minY);
                this.getFrozenEntityData().putDouble("OffsetZ", entity.getZ() - frozenBoxCenter.z);
                this.getFrozenEntityData().putFloat("EyeHeightScale", eyeHeightScale);
                this.getFrozenEntityData().putFloat("HeightScale", heightScale);
                this.getFrozenEntityData().putFloat("WidthScale", widthScale);
                this.entityData.set(FROZEN_DATA, frozenEntityData);
            }

            if (entity instanceof KoopaTroopaEntity koopa)
                koopa.hide(koopa.isHiding());

            if (!(entity instanceof Player))
                entity.discard();

            this.updateSize();
            this.setEntityFrozenDuration(ticksFrozen);
        }
    }

    @Nullable
    public Entity getOrCreateDisplayEntity(Level world) {
        CompoundTag tag = this.getFrozenEntityData();
        if (tag != null && tag.isEmpty())
            return null;
        if (tag != null && this.displayEntity == null) {
            if (!tag.contains("id", 8))
                return null;

            this.displayEntity = EntityType.loadEntityRecursive(tag, world, Function.identity());
            if (this.displayEntity != null) {
                if (this.displayEntity instanceof LivingEntity entity) {
                    entity.hurtDuration = 0;
                    entity.hurtTime = 0;
                    entity.yBodyRot = this.getYBodyRot();

                    if (tag.contains("EyeHeightScale") && tag.contains("HeightScale") && tag.contains("WidthScale")) {
                        ((ResizableEntity) entity).mv$getResizeState().hold(tag.getFloat("EyeHeightScale"),
                                tag.getFloat("HeightScale"), tag.getFloat("WidthScale"));
                        entity.refreshDimensions();
                    }
                }
            }
        }
        return this.displayEntity;
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (this.displayEntity == null)
            this.displayEntity = this.getOrCreateDisplayEntity(this.level());
    }

    public void shatterIceCube(@Nullable Entity attackingEntity, boolean applyFallDamage, boolean applyCollisionDamage,
                               boolean useWaterParticles) {
        if (this.level().isClientSide)
            return;

        if (this.isEncasing()) {
            this.breakEncasement();
            return;
        }

        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (this.getFrozenEntityData() != null && this.level() instanceof ServerLevel serverWorld) {
            Vec3 frozenOffset = this.getFrozenOffset();
            Entity entity = EntityType.loadEntityRecursive(this.getFrozenEntityData(), serverWorld, (e) -> {
                e.moveTo(this.getX() + frozenOffset.x, this.getY() + frozenOffset.y, this.getZ() + frozenOffset.z,
                        this.getYRot(), this.getXRot());
                return e;
            });

            if (entity != null) {
                if (entity instanceof PiranhaPlantEntity piranhaPlant)
                    piranhaPlant.refreshAttachment();
                if (attackingEntity != null)
                    serverWorld.addFreshEntity(entity);
                if (entity instanceof LivingEntity livingEntity) {
                    if (applyFallDamage) {
                        float damageAmount = Math.max(0, this.fallDistance - livingEntity.getMaxFallDistance());
                        livingEntity.hurt(this.level().damageSources().fall(), damageAmount);
                        livingEntity.hurtDuration = 10;
                        livingEntity.hurtTime = 10;
                        livingEntity.hurtMarked = true;
                    }
                    if (applyCollisionDamage && !livingEntity.getType().is(TagRegistry.ICE_CUBE_SHATTER_CANNOT_DAMAGE)) {
                        float damageAmount = livingEntity.getType().is(TagRegistry.ICE_CUBE_SHATTER_CAN_INSTAKILL)
                                ? Float.MAX_VALUE : ConfigRegistry.ICE_CUBE_DAMAGE.get().floatValue();
                        if (this.getOwner() != null)
                            livingEntity.hurt(DamageSourceRegistry.iceCubeCrushed(livingEntity, this.getOwner()), damageAmount);
                        else if (attackingEntity != null) livingEntity.hurt(DamageSourceRegistry.iceCubeCrushed(livingEntity, attackingEntity), damageAmount);
                        livingEntity.hurtDuration = 10;
                        livingEntity.hurtTime = 10;
                        livingEntity.hurtMarked = true;
                    }
                    livingEntity.yBodyRot = this.getYBodyRot();
                }
                entity.setYRot(this.getBodyRotation());
                entity.setYHeadRot(this.getHeadRotation());
                entity.setXRot(this.getPitch());
                entity.setIsInPowderSnow(true);
                this.discard();
                Entity owner = this.getOwner();
                if (entity.canFreeze() && entity != owner && (owner == null || !entity.isAlliedTo(owner)))
                    entity.setTicksFrozen(ConfigRegistry.ICE_CUBE_FREEZE_DURATION.get());

                this.level().playSound(this, this.blockPosition(), SoundEvents.GLASS_BREAK,
                        SoundSource.AMBIENT, 1.0F, pitch);
                if (useWaterParticles)
                    this.spawnShatterParticles(serverWorld, entity, ParticleTypes.SPLASH);
                else this.spawnShatterParticles(serverWorld, entity, ParticleRegistry.ICE_CUBE_SHATTER.get());
            }
        }

        if (this.getControllingPassenger() != null)
            this.getControllingPassenger().setData(DataAttachmentRegistry.FREEZE_IMMUNITY_DURATION, 20);
        this.ejectPassengers();

        if (this.previousFallDistance > 3 || attackingEntity != null || this.getEntityFrozenDuration() == 0) {
            this.discard();
            this.level().playSound(this, this.blockPosition(), SoundEvents.GLASS_BREAK,
                    SoundSource.AMBIENT, 1.0F, pitch);

            if (this.level() instanceof ServerLevel serverWorld) {
                if (useWaterParticles)
                    this.spawnShatterParticles(serverWorld, this, ParticleTypes.SPLASH);
                else this.spawnShatterParticles(serverWorld, this, ParticleRegistry.ICE_CUBE_SHATTER.get());
            }
        }
    }

    private void collideWithFire(Level level) {
        AABB box = this.getBoundingBox().inflate(0.05);
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        for (BlockPos hitPos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = level.getBlockState(hitPos);

            if (state.is(TagRegistry.ICE_CUBE_EXTINGUISHES) || state.getFluidState().is(FluidTags.LAVA)) {
                if (state.is(BlockTags.FIRE)) {
                    if (this.level() instanceof ServerLevel serverWorld)
                        ServerParticleUtils.spawnParticleRingOnBlock(ParticleTypes.SMOKE, serverWorld, hitPos, 0.25D, 10);
                    level.setBlock(hitPos, Blocks.AIR.defaultBlockState(), 3);
                    level.playSound(null, hitPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, pitch);
                }

                if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT)) {
                    if (this.level() instanceof ServerLevel serverWorld)
                        ServerParticleUtils.spawnParticleRingOnBlock(ParticleTypes.SMOKE, serverWorld, hitPos, 0.25D, 10);
                    level.setBlock(hitPos, state.setValue(BlockStateProperties.LIT, false), 3);
                    level.playSound(null, hitPos, state.getBlock() instanceof CandleBlock || state.getBlock() instanceof CandleCakeBlock
                            ? SoundEvents.CANDLE_EXTINGUISH : SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, pitch);
                }
            }

            if (this.isOnFire() || state.getFluidState().is(FluidTags.LAVA)) {
                this.shatterIceCube(this, false, false, true);
                break;
            }

            if (state.is(TagRegistry.MELTS_ICE_CUBE) && state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT)) {
                this.shatterIceCube(this, false, false, true);
                break;
            } else if (state.is(TagRegistry.MELTS_ICE_CUBE) && !state.hasProperty(BlockStateProperties.LIT)) {
                this.shatterIceCube(this, false, false, true);
                break;
            }
        }
    }

    private void collideWithEntity() {
        AABB collisionBox = this.getBoundingBox().inflate(0.01, 0, 0.01);
        AABB collisionBoxNoInflation = this.getBoundingBox();
        List<Entity> collidingEntities = this.level().getEntities(this, collisionBox);
        List<Entity> collidingEntitiesNoInflation = this.level().getEntities(this, collisionBoxNoInflation);
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        for (Entity entity : collidingEntities) {
            if (this.getDeltaMovement().horizontalDistance() > 0) {
                if (entity instanceof IceCubeEntity otherIceCube
                        && (this.getDeltaMovement().horizontalDistance() >= 0.2
                        || this.getDeltaMovement().horizontalDistance() <= -0.2)) {
                    this.shatterIceCube(this, false, true, false);
                    otherIceCube.shatterIceCube(this, false, true, false);
                } else if (entity instanceof LivingEntity livingEntity && (entity != this.getOwner() || this.leftOwner)
                        && (this.getDeltaMovement().horizontalDistance() >= 0.5
                        || this.getDeltaMovement().horizontalDistance() <= -0.5)
                    && !livingEntity.getType().is(TagRegistry.ICE_CUBE_COLLISION_CANNOT_DAMAGE)) {
                    ItemStack shield = livingEntity.getUseItem();
                    Vec3 toIceCube = this.position().subtract(livingEntity.position()).normalize();
                    Vec3 look = livingEntity.getLookAngle().normalize();
                    double dot = toIceCube.dot(look);

                    if (livingEntity.isBlocking() && dot > 0.25) {
                        this.deflect(entity, livingEntity, true);
                        shield.hurtAndBreak(1, livingEntity, LivingEntity.getSlotForHand(livingEntity.getUsedItemHand()));
                        this.level().playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK,
                                SoundSource.NEUTRAL, 1.0F, pitch);
                        continue;
                    }

                    if (this.getOwner() != null)
                        livingEntity.hurt(DamageSourceRegistry.iceCubeCrushed(livingEntity, this.getOwner()), ConfigRegistry.ICE_CUBE_DAMAGE.get().floatValue());
                    else livingEntity.hurt(DamageSourceRegistry.iceCubeCrushed(livingEntity, this), ConfigRegistry.ICE_CUBE_DAMAGE.get().floatValue());
                }
            }

            if (entity instanceof AbstractArrow arrow) {
                this.shatterIceCube(this, false, false, false);
                if (arrow.isOnFire())
                    arrow.extinguishFire();
                if (arrow instanceof SpectralArrow)
                    this.setGlowingTag(true);
            }
        }

        for (Entity entity : collidingEntitiesNoInflation) {
            entity.extinguishFire();
            if (entity instanceof Player player && !player.isCreative()) {
                entity.setIsInPowderSnow(true);
                Entity owner = this.getOwner();

                if (player.canFreeze() && player != owner && (owner == null || !player.isAlliedTo(owner)))
                    entity.setTicksFrozen(ConfigRegistry.ICE_CUBE_FREEZE_DURATION.get());
            }
        }
    }

    private List<Entity> getEntitiesOnTop() {
        AABB box = this.getBoundingBox();
        AABB topBox = new AABB(box.minX, box.maxY - 0.1, box.minZ, box.maxX, box.maxY + 0.1, box.maxZ);
        return this.level().getEntities(this, topBox, this::isEntityOnTop);
    }

    private void carryEntitiesOnTop(List<Entity> entities, Vec3 movement) {
        Set<Entity> carried = new HashSet<>();
        carried.add(this);
        this.carryEntitiesOnTop(entities, movement, carried);
    }

    private void carryEntitiesOnTop(List<Entity> entities, Vec3 movement, Set<Entity> carried) {
        if (movement.lengthSqr() < 1.0E-7)
            return;

        for (Entity entity : entities) {
            boolean controlledLocally = entity instanceof Player player ? player.isLocalPlayer() : !this.level().isClientSide;
            if (controlledLocally && !entity.isRemoved() && carried.add(entity)) {
                List<Entity> stacked = entity instanceof IceCubeEntity iceCube ? iceCube.getEntitiesOnTop() : List.of();
                Vec3 previousPosition = entity.position();
                boolean wasOnGround = entity.onGround();
                entity.move(MoverType.SHULKER, movement);
                entity.setOnGround(wasOnGround || entity.onGround());

                if (entity instanceof IceCubeEntity iceCube)
                    iceCube.carryEntitiesOnTop(stacked, entity.position().subtract(previousPosition), carried);
            }
        }
    }

    public boolean isEntityOnTop(Entity entity) {
        AABB box = entity.getBoundingBox();
        AABB iceCubeBox = this.getBoundingBox();
        double overlapTolerance = 0.1 + Math.abs(this.getY() - this.yo);
        return entity != this && !entity.isPassenger() && !entity.noPhysics && !entity.isSpectator()
                && box.minY >= iceCubeBox.maxY - overlapTolerance && box.minY <= iceCubeBox.maxY + 0.1
                && box.maxX > iceCubeBox.minX && box.minX < iceCubeBox.maxX
                && box.maxZ > iceCubeBox.minZ && box.minZ < iceCubeBox.maxZ;
    }

    public boolean isEntityAbove(Entity entity) {
        return entity.getBoundingBox().minY >= this.getBoundingBox().getCenter().y;
    }

    public boolean isStill() {
        return Mth.lengthSquared(this.getX() - this.xo, this.getZ() - this.zo) < 1.0E-6;
    }

    public static boolean isStandingOnStillIceCube(Entity entity) {
        if (!entity.onGround())
            return false;

        AABB box = entity.getBoundingBox();
        AABB feetBox = new AABB(box.minX, box.minY - 0.1, box.minZ, box.maxX, box.minY + 0.1, box.maxZ);
        return !entity.level().getEntitiesOfClass(IceCubeEntity.class, feetBox,
                iceCube -> iceCube.isEntityOnTop(entity) && iceCube.isStill()).isEmpty();
    }

    private boolean isOnSolidGround() {
        BlockPos posBelow = this.blockPosition().below();
        return this.level().getBlockState(posBelow).isSolidRender(this.level(), posBelow);
    }

    protected void spawnSnowParticles() {
        BlockPos posLegacy = this.getOnPosLegacy();
        BlockState state = this.level().getBlockState(posLegacy);
        if (!state.addRunningEffects(this.level(), posLegacy, this)) {
            if (state.getRenderShape() != RenderShape.INVISIBLE) {
                Vec3 vec3 = this.getDeltaMovement();
                BlockPos pos = this.blockPosition();
                double x = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
                double z = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
                if (pos.getX() != posLegacy.getX())
                    x = Mth.clamp(x, posLegacy.getX(), posLegacy.getX() + 1.0);

                if (pos.getZ() != posLegacy.getZ())
                    z = Mth.clamp(z, posLegacy.getZ(), posLegacy.getZ() + 1.0);

                if (!this.isInWaterOrBubble()) {
                    this.level().addParticle(ParticleTypes.SNOWFLAKE, x, this.getY() + 0.1, z, vec3.x * -2.0, 0, vec3.z * -2.0);
                    this.level().addParticle(ParticleRegistry.ICE_CUBE_SHATTER.get(), x, this.getY() + 0.1, z, vec3.x * -2.0, 0, vec3.z * -2.0);
                }
                this.level().addParticle(ParticleRegistry.ICE_STAR.get(), x, this.getY() + 0.1, z, vec3.x * -4.0, 1.5, vec3.z * -4.0);
            }
        }
    }

    private void spawnShatterParticles(ServerLevel serverWorld, Entity entity, ParticleOptions particle) {
        float height = this.getBbHeight() * CUBE_PADDING;
        float width = this.getBbWidth() * CUBE_PADDING;
        float scaleFactor = height * width * 1.2F;
        int numParticles = (int) (scaleFactor * 10);

        for(int i = 0; i < numParticles; ++i) {
            ServerParticleUtils.spawnEntityBreakParticles(particle, serverWorld, entity, height, width);
        }
    }

    public CompoundTag getFrozenEntityData() {
        return this.frozenEntityData;
    }

    public void setFrozenEntityData(CompoundTag tag) {
        this.frozenEntityData = tag.getCompound("FrozenEntityData");
    }

    public void setSize(Vec2 size) {
        this.setWidth(size.x);
        this.setHeight(size.y);
        this.updateSize();
    }

    public float getHeight() {
        return this.getData(DataAttachmentRegistry.HEIGHT);
    }

    public void setHeight(float height) {
        this.setData(DataAttachmentRegistry.HEIGHT, height);
    }

    public float getWidth() {
        return this.getData(DataAttachmentRegistry.WIDTH);
    }

    public void setWidth(float width) {
        this.setData(DataAttachmentRegistry.WIDTH, width);
    }

    public int getEntityFrozenDuration() {
        return this.getData(DataAttachmentRegistry.ENTITY_FROZEN_DURATION);
    }

    public void setEntityFrozenDuration(int frozenCooldown) {
        this.setData(DataAttachmentRegistry.ENTITY_FROZEN_DURATION, frozenCooldown);
    }

    public int getTicksInAir() {
        return this.getData(DataAttachmentRegistry.TICKS_IN_AIR);
    }

    public void setTicksInAir(int ticksInAir) {
        this.setData(DataAttachmentRegistry.TICKS_IN_AIR, ticksInAir);
    }

    public float getBodyRotation() {
        return this.getData(DataAttachmentRegistry.BODY_ROTATION);
    }

    public void setBodyRotation(float bodyRotation) {
        this.setData(DataAttachmentRegistry.BODY_ROTATION, bodyRotation);
    }

    public float getHeadRotation() {
        return this.getData(DataAttachmentRegistry.HEAD_ROTATION);
    }

    public void setHeadRotation(float headRotation) {
        this.setData(DataAttachmentRegistry.HEAD_ROTATION, headRotation);
    }

    public float getPitch() {
        return this.getData(DataAttachmentRegistry.PITCH);
    }

    public void setPitch(float pitch) {
        this.setData(DataAttachmentRegistry.PITCH, pitch);
    }

    public float getYBodyRot() {
        return this.getData(DataAttachmentRegistry.Y_BODY_ROT);
    }

    public void setYBodyRot(float yBodyRot) {
        this.setData(DataAttachmentRegistry.Y_BODY_ROT, yBodyRot);
    }

    private void copyAllAttributes(LivingEntity entity) {
        for (Holder<Attribute> attribute : BuiltInRegistries.ATTRIBUTE.holders().toList()) {
            if (!IceCubeEntity.isScaleAttribute(attribute.value()))
                this.copyAttributeWithModifiers(entity, attribute);
        }
    }

    private static boolean isScaleAttribute(Attribute attribute) {
        return attribute == Attributes.SCALE.value() || attribute == AttributesRegistry.EYE_HEIGHT_SCALE.value()
                || attribute == AttributesRegistry.HEIGHT_SCALE.value() || attribute == AttributesRegistry.WIDTH_SCALE.value();
    }

    private void copyAttributeWithModifiers(LivingEntity entity, Holder<Attribute> attribute) {
        AttributeInstance fromAttr = entity.getAttribute(attribute);
        AttributeInstance toAttr = this.getAttribute(attribute);

        if (fromAttr != null && toAttr != null) {
            toAttr.setBaseValue(fromAttr.getBaseValue());
            for (AttributeModifier modifier : fromAttr.getModifiers())
                toAttr.addPermanentModifier(modifier);
        }
    }

    @Override
    public int getHolderId() {
        return this.entityData.get(DATA_HOLDER_ID);
    }

    @Override
    public int getHeldSlot() {
        return this.entityData.get(DATA_HELD_SLOT);
    }

    @Override
    public int getHoldTicks() {
        return this.holdTicks;
    }

    @Override
    public boolean canEnterClearPipes() {
        return false;
    }

    @Override
    public boolean canBeHeldWhileMini() {
        return this.getBbWidth() <= MAX_MINI_CARRY_SIZE && this.getBbHeight() <= MAX_MINI_CARRY_SIZE;
    }

    @Override
    public boolean isHeldOverhead() {
        return true;
    }

    @Override
    public Vec3 getHoldPosition(Entity holder, float partialTick) {
        return holder.getPosition(partialTick).add(0.0, holder.getBbHeight() + HOLD_GAP, 0.0);
    }

    @Override
    public void startHolding(LivingEntity holder) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;
        Vec3 holdPos = this.getHoldPosition(holder, 1.0F);

        this.setDeltaMovement(Vec3.ZERO);
        this.slidingMovement = Vec3.ZERO;
        this.setSliding(false);
        this.holdTicks = 0;
        this.entityData.set(DATA_HOLDER_ID, holder.getId());
        this.entityData.set(DATA_HELD_SLOT, holder instanceof Player player ? player.getInventory().selected : -1);
        this.setPos(holdPos.x, holdPos.y, holdPos.z);
        this.level().playSound(null, holder.blockPosition(), SoundEvents.ITEM_PICKUP, holder.getSoundSource(), 1.0F, pitch);
    }

    @Override
    public void releaseHold() {
        LivingEntity holder = this.getHolder();

        this.entityData.set(DATA_HOLDER_ID, -1);
        this.entityData.set(DATA_HELD_SLOT, -1);
        this.holdTicks = 0;
        this.setDeltaMovement(Vec3.ZERO);
        this.slidingMovement = Vec3.ZERO;
        this.setTicksInAir(0);
        this.resetFallDistance();
        this.previousFallDistance = 0;

        if (holder != null) {
            Vec3 holdPos = this.getHoldPosition(holder, 1.0F);
            this.setPos(holdPos.x, holdPos.y, holdPos.z);
        }
    }

    @Override
    public void throwFrom(LivingEntity thrower) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (this.isHeld())
            this.releaseHold();

        Vec3 direction = Vec3.directionFromRotation(0.0F, HoldableEntity.getHolderYaw(thrower, 1.0F)).scale(THROW_SPEED);

        this.setDeltaMovement(direction.x, 0.2, direction.z);
        this.slidingMovement = new Vec3(direction.x, 0.0, direction.z);
        this.setSliding(true);
        this.thrown = true;
        this.setOwner(thrower);
        this.leftOwner = false;
        this.hasImpulse = true;
        this.level().playSound(null, thrower.blockPosition(), SoundRegistry.KOOPA_SHELL_THROWN.get(), SoundSource.PLAYERS, 1.0F, pitch);
    }

    @Override
    public boolean placeAt(LivingEntity placer, BlockPos pos) {
        Vec3 placePos = HoldableEntity.getPlacePosition(this, placer, pos);

        if (placePos == null)
            return false;

        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        this.releaseHold();
        this.setSliding(false);
        this.setPos(placePos.x, placePos.y, placePos.z);
        this.level().playSound(null, this.blockPosition(), SoundEvents.GLASS_PLACE, SoundSource.PLAYERS, 1.0F, pitch);
        return true;
    }

    public void moveToFrozenEntity(Entity entity) {
        AABB frozenBox = entity.getBoundingBox();
        Vec3 frozenBoxCenter = frozenBox.getCenter();
        this.moveTo(frozenBoxCenter.x, frozenBox.minY, frozenBoxCenter.z, entity.getYRot(), entity.getXRot());
    }

    public Vec3 getFrozenOffset() {
        CompoundTag tag = this.getFrozenEntityData();
        if (tag == null)
            return Vec3.ZERO;
        return new Vec3(tag.getDouble("OffsetX"), tag.getDouble("OffsetY"), tag.getDouble("OffsetZ"));
    }

    public float getFrozenHeight(Entity frozenEntity) {
        CompoundTag tag = this.getFrozenEntityData();
        return tag != null && tag.contains("Height") ? tag.getFloat("Height") : frozenEntity.getBbHeight();
    }

    public Vec2 getCubeSize(float partialTick) {
        CompoundTag tag = this.getFrozenEntityData();
        if (tag != null && tag.contains("Width") && tag.contains("Height"))
            return IceCubeEntity.getMobCubeSize(tag.getFloat("Width"), tag.getFloat("Height"));
        if (this.getFirstPassenger() instanceof Player player)
            return IceCubeEntity.getPlayerCubeSize(player, partialTick);

        return new Vec2(this.hasData(DataAttachmentRegistry.WIDTH) ? this.getWidth() : 1.0F,
                this.hasData(DataAttachmentRegistry.HEIGHT) ? this.getHeight() : 1.0F);
    }

    public static Vec2 getPlayerCubeSize(Player player, float partialTick) {
        EntityDimensions dimensions = player.getDimensions(Pose.STANDING);
        float height = dimensions.height() * ResizeState.getHeight(player, partialTick) / ResizeState.getHeight(player, 1.0F);
        float width = dimensions.width() * ResizeState.getWidth(player, partialTick) / ResizeState.getWidth(player, 1.0F);
        return new Vec2(width * PLAYER_WIDTH_PADDING, height * CUBE_PADDING);
    }

    private static Vec2 getMobCubeSize(float frozenWidth, float frozenHeight) {
        float width = frozenWidth * CUBE_PADDING;
        if (frozenHeight >= frozenWidth * TALL_HEIGHT_RATIO)
            width *= TALL_WIDTH_MULTIPLIER;
        return new Vec2(width, frozenHeight * CUBE_PADDING);
    }

    private void updateSize() {
        Vec2 size = this.getCubeSize(1.0F);

        if (!this.level().isClientSide && (this.getWidth() != size.x || this.getHeight() != size.y)) {
            this.setWidth(size.x);
            this.setHeight(size.y);
        }

        if (this.appliedSize == null || !this.appliedSize.equals(size)) {
            this.appliedSize = size;
            this.refreshDimensions();
        }
    }

    public void applyFrozenRotation(Entity frozenEntity) {
        CompoundTag tag = this.getFrozenEntityData();
        if (tag == null)
            return;

        float yRot = tag.getFloat("BodyRotation");
        float xRot = tag.getFloat("Pitch");
        float bodyRot = tag.contains("YBodyRot") ? tag.getFloat("YBodyRot") : yRot;
        float headRot = tag.contains("HeadRotation") ? tag.getFloat("HeadRotation") : bodyRot;

        frozenEntity.setYRot(yRot);
        frozenEntity.yRotO = yRot;
        frozenEntity.setXRot(xRot);
        frozenEntity.xRotO = xRot;

        if (frozenEntity instanceof LivingEntity livingEntity) {
            livingEntity.yBodyRot = bodyRot;
            livingEntity.yBodyRotO = bodyRot;
            livingEntity.yHeadRot = headRot;
            livingEntity.yHeadRotO = headRot;
        }
    }

    private boolean canBePickedUpBy(Player player) {
        return player.getMainHandItem().isEmpty() && !this.isHeld() && !this.hasPassenger(player)
                && !this.isSliding() && this.isStill() && this.getBbWidth() <= ConfigRegistry.ICE_CUBE_MAX_CARRY_WIDTH.get()
                && this.isFrozenEntityCarryable() && this.canBeHeldBy(player)
                && player.getType().is(TagRegistry.CAN_PICKUP_AND_THROW_SHELLS) && HoldableEntity.getHeldEntity(player) == null;
    }

    private void tickHolding() {
        LivingEntity holder = this.getHolder();

        if (holder == null || holder.isRemoved()) {
            if (!this.level().isClientSide)
                this.releaseHold();
            return;
        }

        Vec3 holdPos = this.getHoldPosition(holder, 1.0F);

        if (!this.level().isClientSide && !this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(holdPos))) {
            this.dropFromHold();
            return;
        }

        this.holdTicks++;
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(holdPos.x, holdPos.y, holdPos.z);
        this.resetFallDistance();

        if (!this.level().isClientSide && this.shouldReleaseHold(holder))
            this.releaseHold();
    }

    private void dropFromHold() {
        Vec3 dropPos = this.position();

        this.releaseHold();
        this.setPos(dropPos.x, dropPos.y, dropPos.z);
        this.shatterOnLanding = true;
    }

    private boolean isFrozenEntityCarryable() {
        CompoundTag tag = this.getFrozenEntityData();

        if (tag == null || !tag.contains("id"))
            return true;
        return EntityType.byString(tag.getString("id")).map(type -> !type.is(TagRegistry.ICE_CUBE_CANNOT_BE_CARRIED)).orElse(true);
    }

    public int getCracks() {
        return this.entityData.get(DATA_CRACKS);
    }

    public void setCracks(int cracks) {
        this.entityData.set(DATA_CRACKS, cracks);
    }

    public int getRequiredPickaxeHits() {
        Vec2 size = this.getCubeSize(1.0F);
        return Mth.clamp(MIN_PICKAXE_HITS + Math.round(size.x * size.y * PICKAXE_HITS_PER_AREA), MIN_PICKAXE_HITS, MAX_PICKAXE_HITS);
    }

    public int getCrackStage() {
        int cracks = this.getCracks();

        if (cracks <= 0)
            return -1;
        float progress = Math.min(1.0F, (float) cracks / Math.max(1, this.getRequiredPickaxeHits() - 1));
        return Math.round(Mth.lerp(progress, MIN_CRACK_STAGE, 9.0F));
    }

    public float getThawShake(float partialTick) {
        int duration = this.getEntityFrozenDuration();

        if (duration <= 0 || duration > THAW_WARNING_TICKS || this.isHeld())
            return 0.0F;

        float progress = Mth.clamp(1.0F - (duration - partialTick) / THAW_WARNING_TICKS, 0.0F, 1.0F);
        float time = this.tickCount + partialTick;
        return Mth.sin(time * (1.2F + progress * 1.8F)) * (0.02F + progress * 0.05F);
    }

    public void playFreezeEffects() {
        if (!(this.level() instanceof ServerLevel serverLevel))
            return;

        Vec2 size = this.getCubeSize(1.0F);
        float pitch = 0.9F + this.random.nextFloat() * 0.2F;
        double radius = size.x * 0.5;
        double middleY = this.getY() + size.y * 0.5;
        int starCount = Mth.clamp((int) (size.x * 8), 8, 32);
        int puffCount = Mth.clamp((int) (size.x * size.y * 6), 6, 40);
        int chipCount = Mth.clamp((int) (size.x * size.x * 4), 4, 24);

        for (int i = 0; i < starCount; i++) {
            double angle = Mth.TWO_PI * i / starCount;
            double directionX = Math.cos(angle);
            double directionZ = Math.sin(angle);

            serverLevel.sendParticles(ParticleRegistry.ICE_STAR.get(), this.getX() + directionX * radius, middleY,
                    this.getZ() + directionZ * radius, 0, directionX, 0.15, directionZ, 0.35);
        }

        for (int i = 0; i < puffCount; i++) {
            double x = this.getX() + (this.random.nextDouble() - 0.5) * size.x;
            double y = this.getY() + this.random.nextDouble() * size.y;
            double z = this.getZ() + (this.random.nextDouble() - 0.5) * size.x;

            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 0, 0.0, 1.0, 0.0, 0.05 + this.random.nextDouble() * 0.05);
        }

        for (int i = 0; i < chipCount; i++) {
            double offsetX = this.random.nextDouble() - 0.5;
            double offsetZ = this.random.nextDouble() - 0.5;

            serverLevel.sendParticles(ParticleRegistry.ICE_CUBE_SHATTER.get(), this.getX() + offsetX * size.x,
                    this.getY() + size.y, this.getZ() + offsetZ * size.x, 0, offsetX, 0.6, offsetZ, 0.25);
        }

        this.level().playSound(null, this.blockPosition(), SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.NEUTRAL, 1.0F, pitch);
    }

    private void hitWithPickaxe() {
        int cracks = this.getCracks() + 1;

        if (cracks >= this.getRequiredPickaxeHits()) {
            this.shatterIceCube(this, false, false, false);
            return;
        }

        float pitch = 0.9F + this.random.nextFloat() * 0.2F;

        this.setCracks(cracks);
        this.level().playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.6F, pitch);

        if (this.level() instanceof ServerLevel serverLevel)
            ServerParticleUtils.spawnParticlesOnEntityRandomly(ParticleRegistry.ICE_CUBE_SHATTER.get(), serverLevel, this, 0.1, 6);
    }

    private void spawnThawDrips() {
        int duration = this.getEntityFrozenDuration();

        if (duration <= 0 || duration > THAW_WARNING_TICKS || this.isHeld())
            return;

        float progress = 1.0F - (float) duration / THAW_WARNING_TICKS;

        if (this.random.nextFloat() > 0.15F + progress * 0.6F)
            return;

        AABB box = this.getBoundingBox();
        boolean onXSide = this.random.nextBoolean();
        boolean minSide = this.random.nextBoolean();
        double x = onXSide ? (minSide ? box.minX : box.maxX) : Mth.lerp(this.random.nextDouble(), box.minX, box.maxX);
        double z = onXSide ? Mth.lerp(this.random.nextDouble(), box.minZ, box.maxZ) : (minSide ? box.minZ : box.maxZ);
        double y = Mth.lerp(this.random.nextDouble(), box.minY, box.maxY);

        this.level().addParticle(ParticleTypes.DRIPPING_WATER, x, y, z, 0.0, 0.0, 0.0);
    }

    public static boolean shattersInstantly(EntityType<?> type) {
        return type.is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) || type.is(TagRegistry.ICE_CUBE_SHATTERS_INSTANTLY);
    }

    private boolean containsInstantShatterEntity() {
        CompoundTag tag = this.getFrozenEntityData();

        if (tag == null || !tag.contains("id"))
            return false;
        return EntityType.byString(tag.getString("id")).map(IceCubeEntity::shattersInstantly).orElse(false);
    }

    public static void encase(LivingEntity entity, @Nullable Entity owner) {
        if (!entity.isAlive() || entity.getData(DataAttachmentRegistry.FROZEN_DURATION) > 0)
            return;

        IceCubeEntity iceCube = new IceCubeEntity(EntityRegistry.ICE_CUBE.get(), entity.level());
        iceCube.entityData.set(DATA_ENCASED_ID, entity.getId());
        iceCube.setSize(IceCubeEntity.getMobCubeSize(entity.getBbWidth(), entity.getBbHeight()));
        iceCube.setEntityFrozenDuration(ENCASED_TICKS);
        iceCube.setOwner(owner);
        iceCube.moveToFrozenEntity(entity);
        entity.setData(DataAttachmentRegistry.FROZEN_DURATION, ENCASED_TICKS);
        entity.level().addFreshEntity(iceCube);
        iceCube.playFreezeEffects();
    }

    public boolean isEncasing() {
        return this.entityData.get(DATA_ENCASED_ID) != -1;
    }

    private void tickEncasing() {
        int duration = this.getEntityFrozenDuration();

        this.updateSize();

        if (duration > 0)
            this.setEntityFrozenDuration(duration - 1);

        if (this.level().isClientSide)
            this.spawnThawDrips();
        else if (duration <= 1)
            this.breakEncasement();
    }

    private void breakEncasement() {
        if (this.isRemoved() || !(this.level() instanceof ServerLevel serverLevel))
            return;

        Entity entity = serverLevel.getEntity(this.entityData.get(DATA_ENCASED_ID));
        Entity owner = this.getOwner();
        float width = this.getBbWidth() * CUBE_PADDING;
        float height = this.getBbHeight() * CUBE_PADDING;
        float pitch = 0.9F + this.random.nextFloat() * 0.2F;
        int particleCount = Mth.clamp((int) (width * height * 12.0F), 10, MAX_ENCASED_SHATTER_PARTICLES);

        for (int i = 0; i < particleCount; i++) {
            ServerParticleUtils.spawnEntityBreakParticles(ParticleRegistry.ICE_CUBE_SHATTER.get(), serverLevel, this, height, width);
        }

        if (entity != null) {
            entity.setData(DataAttachmentRegistry.FROZEN_DURATION, 0);

            if (entity.canFreeze() && entity != owner && (owner == null || !entity.isAlliedTo(owner)))
                entity.setTicksFrozen(ConfigRegistry.ICE_CUBE_FREEZE_DURATION.get());
        }

        serverLevel.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.AMBIENT, 1.0F, pitch);
        this.discard();
    }
}
