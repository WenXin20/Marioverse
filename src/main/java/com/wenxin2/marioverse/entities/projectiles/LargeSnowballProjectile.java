package com.wenxin2.marioverse.entities.projectiles;

import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.behaviors.SnowmanDecorations;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.entities.part_entities.PiranhaPlantPart;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DamageSourceRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.ServerParticleUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LargeSnowballProjectile extends ThrowableProjectile implements GeoEntity, HoldableEntity, TraceableEntity {
    private static final EntityDataAccessor<Integer> DATA_HELD_SLOT = SynchedEntityData.defineId(LargeSnowballProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HOLDER_ID = SynchedEntityData.defineId(LargeSnowballProjectile.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_SIZE = SynchedEntityData.defineId(LargeSnowballProjectile.class, EntityDataSerializers.FLOAT);
    private static final float AIR_ROLL_DRAG = 0.995F;
    private static final float AIR_SPIN = 0.6F;
    private static final float DAMAGE_PER_SIZE = 0.5F;
    private static final float GROWTH_PER_SPEED = 0.02F;
    private static final float HIT_SPEED = 0.1F;
    private static final float MAX_ROLL_SPEED = 0.6F;
    private static final float RAM_SPEED = 0.2F;
    private static final float ROLL_SLOWDOWN = 0.8F;
    private static final float ROLL_SMOOTHING = 0.35F;
    private static final float SETTLE_SPEED = 0.2F;
    private static final float SNOW_LAYERS_PER_SIZE = 4.0F;
    private static final float SNOW_RADIUS_PER_SIZE = 2.0F;
    private static final float TURN_SPEED = 0.35F;
    private static final int SNOW_SEARCH_HEIGHT = 2;
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private static final int SNOWMAN_DISCARD_DELAY = 3;
    private int holdTicks;
    private int snowmanDiscardTicks = -1;
    public float prevVisualYaw;
    public float prevRoll;
    public float roll;
    public float rollVelocity;
    public float visualYaw;

    public LargeSnowballProjectile(EntityType<? extends LargeSnowballProjectile> entityType, Level world) {
        super(entityType, world);
    }

    public LargeSnowballProjectile(Level world, LivingEntity entity) {
        super(EntityRegistry.LARGE_SNOWBALL.get(), entity, world);
    }

    public LargeSnowballProjectile(Level world, double x, double y, double z) {
        super(EntityRegistry.LARGE_SNOWBALL.get(), x, y, z, world);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    public void setSliding(boolean isSliding) {
        this.setData(DataAttachmentRegistry.IS_SLIDING.get(), isSliding);
    }

    public boolean isSliding() {
        return this.getData(DataAttachmentRegistry.IS_SLIDING.get());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_HELD_SLOT, -1);
        builder.define(DATA_HOLDER_ID, -1);
        builder.define(DATA_SIZE, 1.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);

        if (DATA_SIZE.equals(key))
            this.refreshDimensions();
    }

    @Override
    protected double getDefaultGravity() {
        if (this.isSupported())
            return 0.0;
        return super.getDefaultGravity();
    }

    @NotNull
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(this.getSize());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("VisualYaw", this.visualYaw);
        tag.putFloat("Size", this.getSize());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.visualYaw = tag.getFloat("VisualYaw");
        this.prevVisualYaw = this.visualYaw;

        if (tag.contains("Size"))
            this.setSize(tag.getFloat("Size"));
    }

    @Nullable
    @Override
    public ItemStack getPickedResult(@NotNull HitResult target) {
        return new ItemStack(ItemRegistry.LARGE_SNOWBALL.get());
    }

    @Override
    public boolean isPushable() {
        return !this.isHeld();
    }

    @Override
    public boolean isPickable() {
        return !this.isHeld() && this.snowmanDiscardTicks < 0;
    }

    @Override
    public float getPickRadius() {
        return 0.01F;
    }

    @Override
    public float maxUpStep() {
        return 0.6F;
    }

    @Override
    public void tick() {
        this.prevVisualYaw = this.visualYaw;
        this.prevRoll = this.roll;

        if (this.snowmanDiscardTicks >= 0) {
            if (!this.level().isClientSide && this.snowmanDiscardTicks-- == 0)
                this.discard();
            return;
        }

        if (this.isHeld()) {
            this.tickHolding();
            return;
        }

        super.tick();
        Level world = this.level();
        Vec3 motion = this.getDeltaMovement();
        BlockPos pos = this.blockPosition();
        BlockPos posBelow = this.blockPosition().below();
        BlockState state = world.getBlockState(pos);
        BlockState stateBelow = world.getBlockState(posBelow);
        float horizontalSpeed = (float) motion.horizontalDistance();

        this.stompSnowball();
        this.collideWithEntity();
        this.onHitFluid(world, this.blockPosition());
        this.updateVisualYaw(motion);

        if (this.getDeltaMovement().horizontalDistance() > 0.01) {
            for (int i = 0; i < 1; i++) {
                double x = this.getX();
                double y = this.getY() + this.getBbHeight() / 2;
                double z = this.getZ();
                world.addParticle(ParticleTypes.SNOWFLAKE, x, y, z, 0, 0, 0);
            }
        }

        if (motion.lengthSqr() > 0.0001) {
            this.setYRot((float) Math.toDegrees(Math.atan2(-motion.x, motion.z)));
            this.setXRot((float) Math.toDegrees(Math.atan2(-motion.y, Math.sqrt(motion.x * motion.x + motion.z * motion.z))));
        }

        if (this.isSliding()) {
            float friction = stateBelow.getFriction(world, posBelow, this);
            float reduceFriction = 1.0F;
            if (LargeSnowballProjectile.isOnSnow(state, stateBelow))
                reduceFriction *= 1.02F;
            double slideFriction = Math.max(0.98F, 0.6 + friction / 2.5);

            if (this.getDeltaMovement().horizontalDistance() > 0.0001) {
                this.setDeltaMovement(motion.x * slideFriction * reduceFriction,
                        motion.y, motion.z * slideFriction * reduceFriction);
                this.hasImpulse = true;
            }
        }

        if (this.isSliding() && !world.isClientSide)
            this.growOnSnow(state, stateBelow, horizontalSpeed);

        if (this.isSliding() && !world.isClientSide && horizontalSpeed > HIT_SPEED) {
            for (Entity entity : world.getEntities(this, this.getBoundingBox().inflate(0.1D, 0.0D, 0.1D))) {
                if (this.canHitEntity(entity)) {
                    this.onHitEntity(new EntityHitResult(entity));
                    break;
                }
            }
        }

        this.updateRoll();
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        if (this.level().isClientSide || this.isRemoved()) {
            return true;
        } else if (this.isInvulnerableTo(source) || this.isHeld() || this.snowmanDiscardTicks >= 0) {
            return false;
        } else {
            Vec3 movement = new Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);

            if (source.getEntity() != null) {
                Vec3 attackerPos = source.getEntity().position();
                Vec3 hitPos = this.position();
                Vec3 slideDirRaw = hitPos.subtract(attackerPos).normalize();
                movement = new Vec3(slideDirRaw.x * 0.35D, this.getDeltaMovement().y, slideDirRaw.z * 0.35D).normalize();
            } else if (source.getDirectEntity() instanceof Projectile) {
                Vec3 direct = source.getDirectEntity().getDeltaMovement();
                double speed = direct.length();
                double strength = Mth.clamp(speed * 0.6D, 0.05D, 0.8D);

                movement = new Vec3(direct.x * strength, this.getDeltaMovement().y, direct.z * strength);
            } else if (source.getDirectEntity() != null) {
                Vec3 direct = source.getDirectEntity().getDeltaMovement();

                movement = new Vec3(direct.x * 0.35D, this.getDeltaMovement().y, direct.z * 0.35D);
            }

            this.setDeltaMovement(movement.x, this.getDeltaMovement().y, movement.z);
            this.hasImpulse = true;
            this.setOwner(source.getEntity());
            this.setSliding(true);

            return true;
        }
    }

    public void discardEffects(Level level) {
        BlockPos pos = this.blockPosition();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (this.level() instanceof ServerLevel serverWorld)
            ServerParticleUtils.spawnParticleRingOnEntity(ParticleTypes.SNOWFLAKE, serverWorld, this, this.getBbWidth() / 2, 0.0, 10);
        level.playSound(null, pos, SoundEvents.SNOW_BREAK, SoundSource.AMBIENT, 1.0F, pitch);
        level.gameEvent(this.getOwner(), GameEvent.PROJECTILE_LAND, pos);
        this.remove(RemovalReason.DISCARDED);
    }

    public void discardEffectsOnSideHit(Level level, BlockPos hitPos, @Nullable Direction direction) {
        BlockPos posRelative = hitPos;
        if (direction != null)
            posRelative = hitPos.relative(direction);
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;
        float size = this.getSize();

        if (level instanceof ServerLevel serverLevel)
            ServerParticleUtils.spawnParticleRingOnEntity(ParticleTypes.SNOWFLAKE, serverLevel, this, this.getBbWidth() / 2, 0.0,
                    Math.round(15 * size));
        level.playSound(null, this.blockPosition(), SoundEvents.SNOW_BREAK, SoundSource.AMBIENT, 1.0F, pitch);
        level.gameEvent(this.getOwner(), GameEvent.PROJECTILE_LAND, hitPos);

        if (!level.isClientSide)
            LargeSnowballProjectile.spreadSnowPile(level, posRelative, size);

        this.remove(RemovalReason.DISCARDED); // Despawn on side hit
    }

    protected void onHitFluid(Level world, BlockPos pos) {
        FluidState fluidStateBelow = world.getFluidState(pos.below());

        if (fluidStateBelow.getType().is(FluidTags.LAVA))
            this.discardEffects(world);
    }

    @Override
    public void onHitBlock(BlockHitResult hit) {
        Level level = this.level();
        BlockPos hitPos = hit.getBlockPos();
        BlockState state = level.getBlockState(hitPos);
        BlockState stateAbove = level.getBlockState(hitPos.above());
        Vec3 horizontal = this.getDeltaMovement().multiply(1.0, 0.0, 1.0);
        VoxelShape shape = state.getCollisionShape(level, hitPos);
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        double entityBottomY = this.getBoundingBox().minY;
        double posTop = hitPos.getY() + shape.max(Direction.Axis.Y);
        double stepHeight = posTop - entityBottomY;

        if (state.getBlock() instanceof SnowmanBlock && hit.getDirection().getAxis().isHorizontal()) {
            if (horizontal.length() <= RAM_SPEED)
                this.discardEffectsOnSideHit(level, hitPos, hit.getDirection());
            else if (!level.isClientSide) {
                SnowmanBlock.ramSnowman(level, hitPos, state);
                this.discardEffects(level);
            }
            return;
        }

        if (hit.getDirection().getAxis().isHorizontal() && !shape.isEmpty() && stepHeight < this.maxUpStep()) {
            this.setPos(this.getX(), posTop + 0.2F, this.getZ());
            super.onHitBlock(hit);
        } else if (hit.getDirection().getAxis().isHorizontal() && state.isSolid()) {
            this.discardEffectsOnSideHit(level, hitPos, hit.getDirection());
            super.onHitBlock(hit);
        } else if (hit.getDirection() == Direction.DOWN)
            this.discardEffects(level);
        else if (hit.getDirection() == Direction.UP) {
            this.setPos(this.getX(), hit.getLocation().y(), this.getZ());
            this.setDeltaMovement(horizontal.x, 0.0, horizontal.z);
            this.setSliding(true);
            this.hasImpulse = true;
        }

        if ((state.is(TagRegistry.SNOWBALL_EXTINGUISHES) || state.is(TagRegistry.MELTS_SNOWBALL)) && state.hasProperty(BlockStateProperties.LIT)
                && state.getValue(BlockStateProperties.LIT)) {
            if (this.level() instanceof ServerLevel serverWorld)
                ServerParticleUtils.spawnParticleRingOnBlock(ParticleTypes.SMOKE, serverWorld, hitPos, 0.25D, 15);
            level.setBlock(hitPos, state.setValue(BlockStateProperties.LIT, Boolean.FALSE), 3);
            level.playSound(null, hitPos, state.getBlock() instanceof CandleBlock || state.getBlock() instanceof CandleCakeBlock
                    ? SoundEvents.CANDLE_EXTINGUISH : SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.BLOCKS, 1.0F, pitch);
            this.discardEffects(level);
        } else if (state.is(TagRegistry.SNOWBALL_EXTINGUISHES) && state.getBlock() instanceof FireBlock) {
            if (this.level() instanceof ServerLevel serverWorld)
                ServerParticleUtils.spawnParticleRingOnBlock(ParticleTypes.SMOKE, serverWorld, hitPos, 0.25D, 15);
            level.removeBlock(hitPos, true);
            level.playSound(null, hitPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, pitch);
            this.discardEffects(level);
        } else if (stateAbove.is(TagRegistry.SNOWBALL_EXTINGUISHES) && stateAbove.getBlock() instanceof FireBlock) {
            if (this.level() instanceof ServerLevel serverWorld)
                ServerParticleUtils.spawnParticleRingOnBlock(ParticleTypes.SMOKE, serverWorld, hitPos.above(), 0.25D, 15);
            level.removeBlock(hitPos.above(), true);
            level.playSound(null, hitPos.above(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, pitch);
            this.discardEffects(level);
        } else if (state.is(TagRegistry.MELTS_SNOWBALL) && !state.hasProperty(BlockStateProperties.LIT)) {
            level.playSound(null, hitPos.above(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, pitch);
            this.discardEffects(level);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        Level level = this.level();
        Entity entity = hit.getEntity();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (entity instanceof LivingEntity livingEntity
                && this.canHitEntity(livingEntity) && !livingEntity.getType().is(TagRegistry.SNOWBALL_IMMUNE)
                && !entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
            ItemStack shield = livingEntity.getUseItem();
            if ((livingEntity instanceof TamableAnimal tamableAnimal
                    && tamableAnimal.getOwner() == this.getOwner())
                    || (this.getOwner() != null && livingEntity.getTeam() != null && this.getOwner().getTeam() != null
                    && livingEntity.getTeam() == this.getOwner().getTeam()))
                return;

            if (this.getOwner() != null && livingEntity.isDamageSourceBlocked(DamageSourceRegistry.largeSnowball(entity, this.getOwner())))
                this.deflectProjectile(level, livingEntity, entity, shield);
            else if (this.getOwner() != null) {
                if (livingEntity.getType().is(TagRegistry.SNOWBALL_CAN_INSTAKILL))
                    livingEntity.hurt(DamageSourceRegistry.largeSnowball(entity, this.getOwner()), livingEntity.getHealth() * 1.25F);
                else livingEntity.hurt(DamageSourceRegistry.largeSnowball(entity, this.getOwner()), this.getDamage());
                if (entity.canFreeze())
                    entity.setTicksFrozen(ConfigRegistry.LARGE_SNOWBALL_FREEZE_DURATION.get());
                entity.setIsInPowderSnow(true);
                livingEntity.extinguishFire();
            }
            level.playSound(null, this.blockPosition(), SoundEvents.SNOW_BREAK, SoundSource.AMBIENT, 1.0F, pitch);
            level.gameEvent(entity, GameEvent.PROJECTILE_LAND, entity.position());
            this.remove(RemovalReason.DISCARDED);
        } else if (entity instanceof PiranhaPlantPart partEntity
                && this.canHitEntity(partEntity) && !partEntity.getType().is(TagRegistry.SNOWBALL_IMMUNE)
                && !entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
            ItemStack shield = partEntity.getParent().getUseItem();

            if (this.getOwner() != null && partEntity.getParent().isDamageSourceBlocked(DamageSourceRegistry.largeSnowball(entity, this.getOwner())))
                this.deflectProjectile(level, partEntity.getParent(), entity, shield);
            else if (this.getOwner() != null) {
                if (partEntity.getType().is(TagRegistry.SNOWBALL_CAN_INSTAKILL))
                    partEntity.hurt(DamageSourceRegistry.largeSnowball(entity, this.getOwner()), partEntity.getParent().getHealth() * 1.25F);
                else partEntity.hurt(DamageSourceRegistry.largeSnowball(entity, this.getOwner()), this.getDamage());
                if (entity.canFreeze())
                    entity.setTicksFrozen(ConfigRegistry.LARGE_SNOWBALL_FREEZE_DURATION.get());
                entity.setIsInPowderSnow(true);
                partEntity.extinguishFire();
            }
            level.playSound(null, this.blockPosition(), SoundEvents.SNOW_BREAK, SoundSource.AMBIENT, 1.0F, pitch);
            level.gameEvent(entity, GameEvent.PROJECTILE_LAND, entity.position());
            this.remove(RemovalReason.DISCARDED);
        } else if (entity instanceof BouncingFireballProjectile fireball) {
            fireball.kill();
            level.gameEvent(entity, GameEvent.PROJECTILE_LAND, entity.position());
            level.playSound(null, this.blockPosition(), SoundEvents.SNOW_HIT, SoundSource.AMBIENT, 1.0F, pitch);
            this.remove(RemovalReason.DISCARDED);
        } else if (!(entity instanceof LargeSnowballProjectile)) {
            level.gameEvent(entity, GameEvent.PROJECTILE_LAND, entity.position());
            level.playSound(null, this.blockPosition(), SoundEvents.SNOW_HIT, SoundSource.AMBIENT, 1.0F, pitch);
            this.remove(RemovalReason.DISCARDED);
        }

        if (level instanceof ServerLevel serverWorld) {
            if (entity instanceof Player player && !player.isSpectator() && player.canFreeze() && this.canHitEntity(player)
                    && !player.getType().is(TagRegistry.SNOWBALL_CAN_INSTAKILL)
                    && !entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
                ServerParticleUtils.spawnParticleRingOnEntity(ParticleTypes.SNOWFLAKE, serverWorld, this, this.getBbWidth() / 2, 0.0, 10);
            } else if (entity instanceof LivingEntity livingEntity && livingEntity.canFreeze() && this.canHitEntity(livingEntity)
                    && !livingEntity.getType().is(TagRegistry.SNOWBALL_IMMUNE)
                    && !entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
                ServerParticleUtils.spawnParticleRingOnEntity(ParticleTypes.SNOWFLAKE, serverWorld, this, this.getBbWidth() / 2, 0.0, 10);
            }
        }
    }

    @NotNull
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.snowmanDiscardTicks >= 0)
            return InteractionResult.PASS;
        if (this.isHeld())
            return super.interact(player, hand);

        ItemStack heldStack = player.getItemInHand(hand);

        if (player.isShiftKeyDown() && heldStack.is(ItemRegistry.LARGE_SNOWBALL.get())
                && this.getDeltaMovement().horizontalDistance() < 0.1) {
            BlockPos buildPos = SnowmanBlock.getBuildPos(player.level(), this.blockPosition());

            if (!SnowmanBlock.canBuildSnowman(player.level(), buildPos, 2))
                return InteractionResult.CONSUME;
            if (!player.level().isClientSide && SnowmanBlock.buildSnowman(player.level(), buildPos,
                    player.getDirection().getOpposite())) {
                heldStack.consume(1, player);
                this.discardAfterSnowmanBuilt();
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }

        if (hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty()
                && this.getDeltaMovement().horizontalDistance() < 0.1 && HoldableEntity.getHeldEntity(player) == null) {
            if (!player.level().isClientSide)
                this.startHolding(player);
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }

        if (this.getDeltaMovement().horizontalDistance() < 0.1 && this.getSize() <= 1.0F) {
            ItemStack stack = new ItemStack(ItemRegistry.LARGE_SNOWBALL.get());
            float pitch = 0.9F + player.level().random.nextFloat() * 0.2F;

            if (player.getItemInHand(hand).isEmpty())
                player.setItemInHand(hand, stack);
            else if (player.getItemInHand(hand).equals(stack)
                    && player.getItemInHand(hand).getCount() < player.getItemInHand(hand).getMaxStackSize())
                stack.grow(1);
            else {
                boolean itemAdded = player.addItem(stack.copyWithCount(1));
                if (!itemAdded)
                    player.drop(stack.copyWithCount(1), false);
            }

            player.level().playSound(player, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, pitch);
            this.discard();
            return InteractionResult.SUCCESS;
        } else return super.interact(player, hand);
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
    public boolean canBeHeldWhileMini() {
        return true;
    }

    @Override
    public boolean canEnterClearPipes() {
        return false;
    }

    @Override
    public void startHolding(LivingEntity holder) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;
        Vec3 holdPos = this.getHoldPosition(holder, 1.0F);

        this.setDeltaMovement(Vec3.ZERO);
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

        if (holder != null) {
            Vec3 holdPos = this.getHoldPosition(holder, 1.0F);

            if (this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(holdPos)))
                this.setPos(holdPos.x, holdPos.y, holdPos.z);
            else this.setPos(holder.getX(), holder.getY(), holder.getZ());
        }
    }

    @Override
    public void throwFrom(LivingEntity thrower) {
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        if (this.isHeld())
            this.releaseHold();

        this.setOwner(thrower);
        this.setSliding(false);
        this.shootFromRotation(thrower, thrower.getXRot(), thrower.getYRot(), 0.0F, 0.5F, 1.0F);
        this.level().playSound(null, thrower.getX(), thrower.getY(), thrower.getZ(),
                SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, pitch);
    }

    @Override
    public boolean placeAt(LivingEntity placer, BlockPos pos) {
        Vec3 placePos = HoldableEntity.getPlacePosition(this, placer, pos);

        if (placePos == null)
            return false;

        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        this.releaseHold();
        this.setPos(placePos.x, placePos.y, placePos.z);
        this.level().playSound(null, this.blockPosition(), SoundEvents.SNOW_PLACE, SoundSource.PLAYERS, 1.0F, pitch);
        return true;
    }

    @Override
    public boolean stackOntoEntity(LivingEntity placer, Entity target) {
        if (target instanceof SnowmanEntity snowman) {
            if (!snowman.growWithLargeSnowball())
                return false;

            SnowmanDecorations.playSound(this.level(), snowman.getBottomSegment().position(), SoundEvents.SNOW_PLACE, SoundSource.PLAYERS);
            this.discard();
            return true;
        }

        if (!(target instanceof LargeSnowballProjectile snowball) || snowball.isHeld()
                || snowball.getDeltaMovement().horizontalDistance() >= 0.1
                || !SnowmanBlock.buildSnowman(this.level(), SnowmanBlock.getBuildPos(this.level(), snowball.blockPosition()),
                        placer.getDirection().getOpposite()))
            return false;

        snowball.discardAfterSnowmanBuilt();
        this.discard();
        return true;
    }

    @Override
    public boolean stackOntoBlock(LivingEntity placer, BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);

        if (!(state.getBlock() instanceof SnowmanBlock) || !SnowmanBlock.growSnowman(this.level(), pos, state))
            return false;

        this.discard();
        return true;
    }

    public float getSize() {
        return this.entityData.get(DATA_SIZE);
    }

    public void setSize(float size) {
        this.entityData.set(DATA_SIZE, Math.max(1.0F, size));
    }

    public float getDamage() {
        return ConfigRegistry.LARGE_SNOWBALL_DAMAGE.get().floatValue() * (1.0F + (this.getSize() - 1.0F) * DAMAGE_PER_SIZE);
    }

    private void tickHolding() {
        LivingEntity holder = this.getHolder();

        if (holder == null || holder.isRemoved()) {
            if (!this.level().isClientSide)
                this.releaseHold();
            return;
        }

        Vec3 holdPos = this.getHoldPosition(holder, 1.0F);

        this.holdTicks++;
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(holdPos.x, holdPos.y, holdPos.z);
        this.visualYaw = -HoldableEntity.getHolderYaw(holder, 1.0F) * Mth.DEG_TO_RAD;
        this.prevVisualYaw = this.visualYaw;

        if (!this.level().isClientSide && this.shouldReleaseHold(holder))
            this.releaseHold();
    }

    private void growOnSnow(BlockState state, BlockState stateBelow, float horizontalSpeed) {
        float maxSize = ConfigRegistry.LARGE_SNOWBALL_MAX_SIZE.get().floatValue();

        if (horizontalSpeed < 0.05F || this.getSize() >= maxSize || !LargeSnowballProjectile.isOnSnow(state, stateBelow))
            return;

        this.setSize(Math.min(maxSize, this.getSize() + horizontalSpeed * GROWTH_PER_SPEED));
    }

    private static boolean isOnSnow(BlockState state, BlockState stateBelow) {
        return stateBelow.is(Blocks.SNOW_BLOCK) || state.getBlock() instanceof SnowLayerBlock
                || stateBelow.getBlock() instanceof SnowLayerBlock || stateBelow.getBlock() instanceof PowderSnowBlock;
    }

    private void deflectProjectile(Level level, LivingEntity livingEntity, Entity entity, ItemStack shield) {
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (shield.getItem() instanceof ShieldItem) {
            this.deflect(ProjectileDeflection.REVERSE, entity, this.getOwner(), true);
            this.setDeltaMovement(this.getDeltaMovement().reverse());
            shield.hurtAndBreak(1, livingEntity, LivingEntity.getSlotForHand(livingEntity.getUsedItemHand()));
            level.playSound(null, this.blockPosition(), SoundEvents.SHIELD_BLOCK,
                    SoundSource.NEUTRAL, 1.0F, pitch);
        }
    }

    @Override
    public boolean deflect(@NotNull ProjectileDeflection deflection, @Nullable Entity entity, @Nullable Entity owner, boolean shouldDeflect) {
        Level level = this.level();

        if (entity instanceof LivingEntity) {
            if (!level.isClientSide) {
                deflection.deflect(this, entity, this.random);
                this.setOwner(entity);
                this.onDeflection(entity, shouldDeflect);
                return true;
            }
        }
        return false;
    }

    public void collideWithEntity() {
        AABB collisionBox = this.getBoundingBox().inflate(0.01, 0, 0.01);
        List<Entity> collidingEntities = this.level().getEntities(this, collisionBox);
        float pitch = 0.9F + this.level().random.nextFloat() * 0.2F;

        for (Entity entity : collidingEntities) {
            if (entity instanceof Breeze) {
                this.deflect(ProjectileDeflection.REVERSE, entity, this.getOwner(), true);
                this.level().playSound(null, entity.blockPosition(), SoundEvents.BREEZE_DEFLECT,
                        entity.getSoundSource(), 1.0F, pitch);
                return;
            }
        }
    }

    public void stompSnowball() {
        Level world = this.level();
        BlockPos pos = this.blockPosition();

        List<Entity> nearbyEntities = world.getEntities(this, this.getBoundingBox()
                .inflate(0.5, 1.25, 0.5));

        if (nearbyEntities.isEmpty())
            return;

        for (Entity entity : nearbyEntities) {
            if (!(entity instanceof LivingEntity stompingEntity))
                continue;
            if (stompingEntity instanceof Player)
                continue;
            if (stompingEntity.isSpectator())
                continue;
            if (!(stompingEntity.fallDistance > 0 || stompingEntity.isInWaterOrBubble()))
                continue;
            if (stompingEntity.getY() < this.getY() + this.getBbHeight())
                continue;
            if (stompingEntity.getData(DataAttachmentRegistry.HAS_SUPER_STAR))
                return;

            double bounceBlockHeight = ConfigRegistry.STOMP_BOUNCE_HEIGHT.getAsDouble();
            double gravity = 0.08;
            double bounceVelocity = Math.sqrt(2 * gravity * bounceBlockHeight);

            stompingEntity.setDeltaMovement(stompingEntity.getDeltaMovement().x, bounceVelocity, stompingEntity.getDeltaMovement().z);
            stompingEntity.hasImpulse = true;

            if (stompingEntity instanceof ServerPlayer serverPlayer)
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(stompingEntity));

            double radius = this.getBbWidth() / 2;
            int numParticles = Math.max(5, (int) (this.getBbWidth() * 20));

            if (world instanceof ServerLevel serverWorld)
                ServerParticleUtils.spawnParticleRingAboveEntity(ParticleTypes.CRIT, serverWorld, this, radius, 0, numParticles);

            this.discardEffectsOnSideHit(world, pos, null);
            break;
        }
    }

    private void updateVisualYaw(Vec3 motion) {
        if (motion.horizontalDistanceSqr() < 0.0025)
            return;

        float targetYaw = (float) Math.atan2(motion.x, motion.z);

        if (this.tickCount <= 1) {
            this.visualYaw = targetYaw;
            this.prevVisualYaw = targetYaw;
            return;
        }

        float difference = Mth.wrapDegrees((targetYaw - this.visualYaw) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        this.visualYaw += difference * TURN_SPEED;
    }

    private void updateRoll() {
        Vec3 travelled = this.position().subtract(this.xo, this.yo, this.zo);
        float distance = (float) travelled.horizontalDistance();
        float rollingSpeed = Math.min(distance * Mth.HALF_PI / this.getBbHeight(), MAX_ROLL_SPEED);

        if (!this.isSupported())
            this.rollVelocity = Math.max(this.rollVelocity * AIR_ROLL_DRAG, rollingSpeed * AIR_SPIN);
        else if (distance > 0.005F)
            this.rollVelocity = Mth.lerp(ROLL_SMOOTHING, this.rollVelocity, rollingSpeed);
        else if (this.rollVelocity > 0.02F)
            this.rollVelocity *= ROLL_SLOWDOWN;
        else {
            float target = Math.round(this.roll / Mth.HALF_PI) * Mth.HALF_PI;
            this.rollVelocity = 0.0F;
            this.roll += (target - this.roll) * SETTLE_SPEED;
            return;
        }
        this.roll += this.rollVelocity;
    }

    private static void addSnowLayers(Level level, BlockPos column, int layers) {
        BlockPos pos = LargeSnowballProjectile.findSnowSurface(level, column);

        while (pos != null && layers > 0) {
            BlockState state = level.getBlockState(pos);
            int existing = state.getBlock() instanceof SnowLayerBlock ? state.getValue(SnowLayerBlock.LAYERS) : 0;
            int total = Math.min(SnowLayerBlock.MAX_HEIGHT, existing + layers);

            level.setBlock(pos, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, total), 3);
            layers -= total - existing;
            pos = pos.above();

            if (layers > 0 && !level.getBlockState(pos).canBeReplaced())
                return;
        }
    }

    public static void spreadSnowPile(Level level, BlockPos center, float size) {
        int radius = Math.round((size - 1.0F) * SNOW_RADIUS_PER_SIZE);
        int centerLayers = 1 + Math.round((size - 1.0F) * SNOW_LAYERS_PER_SIZE);

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);

                if (distance > radius + 0.5)
                    continue;

                int layers = Math.max(1, Math.round(centerLayers * (1.0F - (float) distance / (radius + 1.0F))));
                LargeSnowballProjectile.addSnowLayers(level, center.offset(x, 0, z), layers);
            }
        }
    }

    @Nullable
    private static BlockPos findSnowSurface(Level level, BlockPos column) {
        for (int offset = SNOW_SEARCH_HEIGHT; offset >= -SNOW_SEARCH_HEIGHT; offset--) {
            BlockPos pos = column.above(offset);
            BlockState state = level.getBlockState(pos);

            if (state.getBlock() instanceof SnowLayerBlock && state.getValue(SnowLayerBlock.LAYERS) < SnowLayerBlock.MAX_HEIGHT)
                return pos;
            if (state.getBlock() instanceof SnowLayerBlock)
                continue;
            if (state.canBeReplaced() && state.getFluidState().isEmpty() && Blocks.SNOW.defaultBlockState().canSurvive(level, pos))
                return pos;
        }
        return null;
    }

    public void discardAfterSnowmanBuilt() {
        this.snowmanDiscardTicks = SNOWMAN_DISCARD_DELAY;
        this.setDeltaMovement(Vec3.ZERO);
    }

    private boolean isSupported() {
        return this.getDeltaMovement().y() <= 0.0
                && !this.level().noCollision(this, this.getBoundingBox().move(0.0, -0.01, 0.0));
    }
}