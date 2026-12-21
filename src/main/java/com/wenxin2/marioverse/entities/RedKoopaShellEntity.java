package com.wenxin2.marioverse.entities;

import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.EntityRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.utils.ClearPipeNetwork;
import java.util.List;
import java.util.UUID;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;

public class RedKoopaShellEntity extends KoopaShellEntity implements CrackableEntity, GeoEntity, TraceableEntity {
    public RedKoopaShellEntity(EntityType<? extends RedKoopaShellEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers(RedKoopaTroopaEntity.class));
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isAlive())
            this.targetEntity();

        int ticksToDie = this.getPersistentData().getInt("marioverse:ticks_to_die");

        if (ticksToDie > 1)
            this.getPersistentData().putInt("marioverse:ticks_to_die", ticksToDie - 1);
        else if (ticksToDie == 1)
            this.kill();
    }

    @Override
    public String getShellTextureName() {
        return "red_koopa_troopa";
    }

    @NotNull
    @Override
    public KoopaTroopaEntity getKoopaTroopaEntity() {
        return new RedKoopaTroopaEntity(EntityRegistry.RED_KOOPA_TROOPA.get(), this.level());
    }

    @Override
    public TagKey<EntityType<?>> getInstaKillEntityTag() {
        return TagRegistry.RED_KOOPA_SHELL_CAN_INSTAKILL;
    }

    @Override
    public int getHideDuration() {
        return ConfigRegistry.RED_KOOPA_TROOPA_HIDE_DURATION.get();
    }

    @Override
    public float getShellDamage() {
        return ConfigRegistry.RED_KOOPA_SHELL_DAMAGE.get().floatValue();
    }

    @NotNull
    public Integer getMobDetectionRadius() {
        return ConfigRegistry.RED_KOOPA_SHELL_MOB_DETECTION_RADIUS.get();
    }

    @NotNull
    public Integer getPlayerDetectionRadius() {
        return ConfigRegistry.RED_KOOPA_SHELL_PLAYER_DETECTION_RADIUS.get();
    }

    public void targetEntity() {
        if (ClearPipeNetwork.isTravelingInPipe(this))
            return;

        Entity target = null;
        double closestDistance = Double.MAX_VALUE;
        double speed = this.getDeltaMovement().horizontalDistance();

        List<Player> players = this.level().getEntitiesOfClass(Player.class, this.getBoundingBox()
                .inflate(this.getPlayerDetectionRadius(), 3, this.getPlayerDetectionRadius()));
        for (Player player : players) {
            if (!player.isSpectator() && player.isAlive() && !player.isInvisible()
                    && !player.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)
                    && (this.getOwner() == null || !this.getOwner().getUUID().equals(player.getUUID()))) {
                double dist = this.distanceToSqr(player);

                if (this.getOwner() != null && this.getOwner().isAlliedTo(player))
                    continue;
                if (this.getOwner() != null && !(this.getOwner() instanceof Monster) && !(this.getOwner() instanceof Player))
                    continue;

                if (dist < closestDistance) {
                    closestDistance = dist;
                    target = player;
                }
            }
        }

        if (target == null) {
            List<PartEntity> entities = this.level().getEntitiesOfClass(PartEntity.class, this.getBoundingBox()
                    .inflate(this.getMobDetectionRadius(), 3, this.getMobDetectionRadius()));
            for (PartEntity<?> entity : entities) {
                if (entity.isAlive() && !entity.is(this) && !entity.isInvisible()
                        && !entity.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)) {
                    double dist = this.distanceToSqr(entity);

                    if (this.belongsToOwner(entity))
                        continue;
                    if (this.getOwner() != null && this.getOwner().isAlliedTo(entity))
                        continue;

                    if (dist < closestDistance) {
                        closestDistance = dist;
                        target = entity;
                    }
                }
            }
        }

        if (target == null && this.getOwner() instanceof Monster) {
            List<Mob> mobs = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox()
                    .inflate(this.getMobDetectionRadius(), 3, this.getMobDetectionRadius()));
            for (Mob mob : mobs) {
                if (mob.isAlive() && !mob.is(this) && !mob.isNoAi() && !mob.isInvisible()
                        && !mob.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)) {
                    double dist = this.distanceToSqr(mob);

                    if (this.belongsToOwner(mob))
                        continue;
                    if (this.getOwner() != null && this.getOwner().isAlliedTo(mob))
                        continue;
                    if (mob instanceof Monster)
                        continue;

                    if (dist < closestDistance) {
                        closestDistance = dist;
                        target = mob;
                    }
                }
            }
        }

        if (target == null) {
            List<Mob> monsters = this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox()
                    .inflate(this.getMobDetectionRadius(), 3, this.getMobDetectionRadius()),
                    mob -> mob instanceof Monster || mob instanceof SnowmanEntity);
            for (Mob monster : monsters) {
                if (monster.isAlive() && !monster.is(this) && !monster.isNoAi() && !monster.isInvisible()
                        && !monster.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)) {
                    double dist = this.distanceToSqr(monster);

                    if (this.belongsToOwner(monster))
                        continue;
                    if (this.getOwner() != null && this.getOwner().isAlliedTo(monster))
                        continue;
                    if (monster instanceof SnowmanEntity snowman && this.getOwner() != null && snowman.isAlliedTo(this.getOwner()))
                        continue;
                    if (monster instanceof PiranhaPlantEntity piranhaPlant && piranhaPlant.isHiding())
                        continue;

                    if (dist < closestDistance) {
                        closestDistance = dist;
                        target = monster;
                    }
                }
            }
        }

        if (target == null) {
            List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox()
                    .inflate(this.getMobDetectionRadius(), 3, this.getMobDetectionRadius()));
            for (LivingEntity entity : entities) {
                if (entity.isAlive() && !entity.is(this) && !entity.isInvisible()
                        && entity.getType().is(TagRegistry.RED_KOOPA_SHELL_ALWAYS_ATTACKS)
                        && !entity.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)) {
                    double dist = this.distanceToSqr(entity);

                    if (this.belongsToOwner(entity))
                        continue;
                    if (this.getOwner() != null && this.getOwner().isAlliedTo(entity))
                        continue;
                    if (entities instanceof PiranhaPlantEntity piranhaPlant && piranhaPlant.isHiding())
                        continue;
                    if (entities instanceof Mob mob && mob.isNoAi())
                        continue;

                    if (dist < closestDistance) {
                        closestDistance = dist;
                        target = entity;
                    }
                }
            }
        }

        if (target == null) {
            List<Shulker> shulkers = this.level().getEntitiesOfClass(Shulker.class, this.getBoundingBox()
                    .inflate(this.getMobDetectionRadius(), 3, this.getMobDetectionRadius()));
            for (Shulker shulker : shulkers) {
                if (shulker.isAlive() && !shulker.isClosed() && !shulker.isInvisible()
                        && !shulker.is(this) && !shulker.isNoAi()
                        && !shulker.getType().is(TagRegistry.RED_KOOPA_SHELL_CANNOT_ATTACK)) {
                    double dist = this.distanceToSqr(shulker);

                    if (this.belongsToOwner(shulker))
                        continue;
                    if (this.getOwner() != null && shulker.getTeam() != null && this.getOwner().getTeam() != null
                            && shulker.getTeam() == this.getOwner().getTeam())
                        continue;

                    if (dist < closestDistance) {
                        closestDistance = dist;
                        target = shulker;
                    }
                }
            }
        }

        if (target != null && speed >= 0.1) {
            Vec3 toTarget = target.position().add(0, target.getBbHeight() / 2, 0)
                    .subtract(this.position().add(0, this.getBbHeight() / 2, 0));

            Vec3 currentVelocity = this.getDeltaMovement();
            double currentSpeed = currentVelocity.length();

            Vec3 desiredDirection = toTarget.normalize();
            Vec3 blendedDirection = currentVelocity.normalize().scale(0.6).add(desiredDirection.scale(0.4)).normalize();

            Vec3 newVelocity = blendedDirection.scale(currentSpeed);

            this.setDeltaMovement(newVelocity.x, currentVelocity.y * 0.98, newVelocity.z);
            this.slidingMovement = new Vec3(newVelocity.x, currentVelocity.y * 0.98, newVelocity.z);
            this.setYRot((float) (Mth.atan2(-newVelocity.x, newVelocity.z) * (180F / Math.PI)));
        }
    }

    private boolean belongsToOwner(Entity target) {
        UUID owner = this.getOwnerUUID();

        if (owner == null)
            return false;
        if (target instanceof PartEntity<?> part)
            return owner.equals(part.getParent().getUUID());
        return owner.equals(target.getUUID()) || (target instanceof DryBonesPartEntity bones && bones.belongsTo(owner))
                || (target instanceof SnowmanEntity snowman && owner.equals(snowman.getOwnerUUID()));
    }
}
