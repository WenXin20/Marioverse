package com.wenxin2.marioverse.event_handlers;

import com.wenxin2.marioverse.blocks.ClearWarpPipeBlock;
import com.wenxin2.marioverse.blocks.WarpDoorBlock;
import com.wenxin2.marioverse.blocks.properties.BlockStatePropertyRegistry;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.BloomflowerBlock;
import com.wenxin2.marioverse.blocks.OnOffSwitchBlock;
import com.wenxin2.marioverse.blocks.CheckpointFlagBlock;
import com.wenxin2.marioverse.blocks.DyeColumnBlock;
import com.wenxin2.marioverse.blocks.GoalPoleBlock;
import com.wenxin2.marioverse.blocks.PottedBloomflowerBlock;
import com.wenxin2.marioverse.blocks.PottedPiranhaPlantBlock;
import com.wenxin2.marioverse.blocks.ToggleableBlock;
import com.wenxin2.marioverse.blocks.WarpPipeBlock;
import com.wenxin2.marioverse.blocks.entities.BaseWarpBlockEntity;
import com.wenxin2.marioverse.blocks.entities.CheckpointFlagBlockEntity;
import com.wenxin2.marioverse.blocks.entities.DisguisedBlockEntity;
import com.wenxin2.marioverse.blocks.entities.PottedPiranhaPlantBlockEntity;
import com.wenxin2.marioverse.blocks.entities.QuestionBlockEntity;
import com.wenxin2.marioverse.entities.FireGoombaEntity;
import com.wenxin2.marioverse.entities.HoldableEntity;
import com.wenxin2.marioverse.entities.IceCubeEntity;
import com.wenxin2.marioverse.entities.KoopaTroopaEntity;
import com.wenxin2.marioverse.entities.PorcupufferEntity;
import com.wenxin2.marioverse.entities.ShellEntity;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.SaddledHandler;
import com.wenxin2.marioverse.entities.WarpLinkableEntity;
import com.wenxin2.marioverse.entities.ai.goals.BeePollinatesEntityGoal;
import com.wenxin2.marioverse.entities.ai.goals.ChaseTargetGoal;
import com.wenxin2.marioverse.entities.ai.goals.CollectBlockGoal;
import com.wenxin2.marioverse.entities.ai.goals.PickupAndThrowShellGoal;
import com.wenxin2.marioverse.entities.ai.goals.ShootBouncingFireballGoal;
import com.wenxin2.marioverse.entities.ai.goals.ShootBouncingIceBallGoal;
import com.wenxin2.marioverse.entities.ai.goals.ReturnThroughWarpGoal;
import com.wenxin2.marioverse.entities.ai.goals.UseClearPipeGoal;
import com.wenxin2.marioverse.entities.ai.goals.UseWarpLinkGoal;
import com.wenxin2.marioverse.entities.power_ups.FireFlowerEntity;
import com.wenxin2.marioverse.entities.power_ups.IceFlowerEntity;
import com.wenxin2.marioverse.entities.power_ups.MushroomEntity;
import com.wenxin2.marioverse.entities.power_ups.OneUpMushroomEntity;
import com.wenxin2.marioverse.entities.power_ups.SuperStarEntity;
import com.wenxin2.marioverse.entities.variants.PiranhaPlantVariants;
import com.wenxin2.marioverse.integration.CompatRegistry;
import com.wenxin2.marioverse.integration.SupplementariesCompat;
import com.wenxin2.marioverse.integration.fast_paintings_compat.FastPaintingsCompat;
import com.wenxin2.marioverse.integration.fast_paintings_compat.FastPaintingsProvider;
import com.wenxin2.marioverse.integration.sable_compat.SableProvider;
import com.wenxin2.marioverse.inventory.QuestionBlockMenu;
import com.wenxin2.marioverse.items.MaleCostumeItem;
import com.wenxin2.marioverse.items.LinkerItem;
import com.wenxin2.marioverse.items.PiranhaPlantPodItem;
import com.wenxin2.marioverse.items.WarpDisruptorItem;
import com.wenxin2.marioverse.registries.BlockRegistry;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.registries.DataAttachmentRegistry;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.ParticleRegistry;
import com.wenxin2.marioverse.registries.PowerUpTypeRegistry;
import com.wenxin2.marioverse.registries.SoundRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import com.wenxin2.marioverse.sounds.MarioverseSoundTypes;
import com.wenxin2.marioverse.utils.AbilitiesHandler;
import com.wenxin2.marioverse.utils.BlockWarpEntityHandler;
import com.wenxin2.marioverse.entities.ScaleTargets;
import com.wenxin2.marioverse.utils.EntityWarpEntityHandler;
import com.wenxin2.marioverse.utils.ServerParticleUtils;
import com.wenxin2.marioverse.world.GlobalSwitchSavedData;
import com.wenxin2.marioverse.world.LinkedSwitchSavedData;
import com.wenxin2.marioverse.world.PendingWarpLinkSavedData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

@EventBusSubscriber(modid = Marioverse.MOD_ID)
public class MarioverseEventHandlers {
    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        if (ClearWarpPipeBlock.isShrunkPose(event.getEntity(), event.getPose()))
            event.setNewSize(ClearWarpPipeBlock.getShrunkDimensions(event.getNewSize(), event.getPose()));
    }

    @SubscribeEvent
    public static void onPlayLevelSound(PlayLevelSoundEvent.AtEntity event) {
        if (event.getSound() != null && event.getSound().value() == SoundRegistry.MUD_STEP.get()) {
            float pitch = 0.9F + event.getLevel().getRandom().nextFloat() * 0.2F;
            event.setNewPitch(pitch);
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.is(TagRegistry.SMASHABLE_BLOCK_ITEMS))
            event.getToolTip().add(Component.translatable("block.marioverse.smashable_blocks.tooltip"));
    }

    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level)
            GlobalSwitchSavedData.get(level);
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        ChunkPos chunkPos = event.getChunk().getPos();
        MinecraftServer server = level.getServer();

        server.tell(new TickTask(server.getTickCount(), () -> {
            processChunk(level, chunkPos);
            processLinkedChunk(level, chunkPos);
        }));
    }

    private static void processChunk(ServerLevel level, ChunkPos chunkPos) {
        GlobalSwitchSavedData data = GlobalSwitchSavedData.get(level);
        boolean isActive = data.isActive();

        for (BlockPos pos : List.copyOf(data.getPositions(chunkPos))) {
            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);

            if (!(state.getBlock() instanceof ToggleableBlock)) {
                data.unlink(pos);
                continue;
            }

            if (state.getValue(BlockStatePropertyRegistry.ACTIVE) != isActive)
                level.setBlock(pos, state.setValue(BlockStatePropertyRegistry.ACTIVE, isActive), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void processLinkedChunk(ServerLevel level, ChunkPos chunkPos) {
        LinkedSwitchSavedData data = LinkedSwitchSavedData.get(level);
        Map<BlockPos, Set<BlockPos>> switchMap = data.getChunk(chunkPos);

        if (switchMap.isEmpty())
            return;

        for (var entry : switchMap.entrySet()) {
            BlockPos switchPos = entry.getKey();
            Set<BlockPos> positions = entry.getValue();
            BlockState switchState = level.getBlockState(switchPos);

            if (!(switchState.getBlock() instanceof OnOffSwitchBlock))
                continue;

            boolean isActive = switchState.getValue(OnOffSwitchBlock.ACTIVE);

            for (BlockPos pos : List.copyOf(positions)) {
                if (!level.isLoaded(pos)) continue;
                BlockState state = level.getBlockState(pos);

                if (!(state.getBlock() instanceof ToggleableBlock)) {
                    data.unlink(pos);
                    continue;
                }

                if (state.getValue(BlockStatePropertyRegistry.ACTIVE) != isActive)
                    level.setBlock(pos, state.setValue(BlockStatePropertyRegistry.ACTIVE, isActive), Block.UPDATE_CLIENTS);
            }
        }
    }

    @SubscribeEvent
    public static void onJoinWorld(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();

        if (!event.getLevel().isClientSide() && entity instanceof PathfinderMob pathfinderMob
                && !pathfinderMob.getBrain().checkMemory(MemoryModuleType.PATH, MemoryStatus.REGISTERED)) {
            UseClearPipeGoal.addTo(pathfinderMob);
            UseWarpLinkGoal.addTo(pathfinderMob);
            ReturnThroughWarpGoal.addTo(pathfinderMob);
        }

        if (entity instanceof WarpLinkableEntity warpEntity && event.getLevel().getServer() != null) {
            PendingWarpLinkSavedData.get(event.getLevel().getServer()).applyLink(entity);

            if (SableProvider.isLoaded() && warpEntity.mv$getWarpUUID() != null)
                SableProvider.recordEntityAnchor(entity);
        }

        if (!(entity instanceof LivingEntity)) return;
        CompoundTag tag = entity.getPersistentData();

        // TODO: Remove in 26.1+
        if (tag.contains("marioverse:has_fire_flower")) {
            if (tag.getBoolean("marioverse:has_fire_flower"))
                entity.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, true);
            tag.remove("marioverse:has_fire_flower");
        }

        if (tag.contains("marioverse:has_ice_flower")) {
            if (tag.getBoolean("marioverse:has_ice_flower"))
                entity.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, true);
            tag.remove("marioverse:has_ice_flower");
        }

        if (tag.contains("marioverse:has_super_mushroom")) {
            entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, tag.getBoolean("marioverse:has_super_mushroom"));
            tag.remove("marioverse:has_super_mushroom");
        }

        if (tag.contains("marioverse:has_super_mushroom_override")) {
            entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM_OVERRIDE, tag.getBoolean("marioverse:has_super_mushroom_override"));
            tag.remove("marioverse:has_super_mushroom_override");
        }

        if (tag.contains("marioverse:prevent_warp")) {
            entity.setData(DataAttachmentRegistry.PREVENT_WARP, tag.getBoolean("marioverse:prevent_warp"));
            tag.remove("marioverse:prevent_warp");
        }

        if (tag.contains("marioverse:warp_cooldown")) {
            entity.setData(DataAttachmentRegistry.WARP_COOLDOWN, tag.getInt("marioverse:warp_cooldown"));
            tag.remove("marioverse:warp_cooldown");
        }

        if (tag.contains("marioverse:break_painting")) {
            entity.setData(DataAttachmentRegistry.BREAK, tag.getBoolean("marioverse:break_painting"));
            tag.remove("marioverse:break_painting");
        }

        if (tag.contains("marioverse:is_waxed")) {
            entity.setData(DataAttachmentRegistry.IS_WAXED, tag.getBoolean("marioverse:is_waxed"));
            tag.remove("marioverse:is_waxed");
        }

        if (tag.contains("marioverse:warp_fuel_count")) {
            entity.setData(DataAttachmentRegistry.WARP_FUEL_COUNT, tag.getInt("marioverse:warp_fuel_count"));
            tag.remove("marioverse:warp_fuel_count");
        }

        if (entity.hasData(DataAttachmentRegistry.HAS_HIT_BLOCK.get())) {
            boolean oldValue = entity.getData(DataAttachmentRegistry.HAS_HIT_BLOCK.get());

            if (oldValue)
                entity.setData(DataAttachmentRegistry.HIT_BLOCK_COOLDOWN.get(), 0);
            entity.removeData(DataAttachmentRegistry.HAS_HIT_BLOCK.get());
        }

        if (entity.hasData(DataAttachmentRegistry.SUPER_STAR_COOLDOWN.get())) {
            int oldValue = entity.getData(DataAttachmentRegistry.SUPER_STAR_COOLDOWN.get());

            entity.setData(DataAttachmentRegistry.SUPER_STAR_DURATION.get(), oldValue);
            entity.removeData(DataAttachmentRegistry.SUPER_STAR_COOLDOWN.get());
        }

        if (!entity.getData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM_OVERRIDE)) {
            if (entity.getType().is(TagRegistry.CAN_CONSUME_SUPER_MUSHROOMS)
                    || ConfigRegistry.SUPER_MUSHROOM_POWERS_ALL_MOBS.get()) {
                if (entity instanceof Player player) {
                    if (player.getHealth() > ScaleTargets.getShrinkHealth(player))
                        entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, true);
                } else if (entity instanceof LivingEntity livingEntity) {
                    if (livingEntity.getHealth() > ScaleTargets.getShrinkHealth(livingEntity))
                        entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, true);
                }
            } else entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, true);
        }

        if (entity instanceof Bee bee && !bee.level().isClientSide)
            bee.goalSelector.addGoal(5, new BeePollinatesEntityGoal(bee, 5.0));

        if (entity instanceof Mob mob) {
            if (mob.getType().is(TagRegistry.CAN_SHOOT_SUPPLEMENTARIES_CANNON)
                    && ModList.get().isLoaded("supplementaries"))
                SupplementariesCompat.addGoals(mob);

            if (mob.getType().is(TagRegistry.CAN_PICKUP_AND_THROW_SHELLS) && !(mob instanceof ToadEntity))
                mob.goalSelector.addGoal(0, new PickupAndThrowShellGoal(mob));

            if (mob.getType().is(TagRegistry.CAN_COLLECT_COINS))
                mob.goalSelector.addGoal(5, new CollectBlockGoal(mob, 0.25F, 5, 0.4F,
                        state -> state.is(BlockRegistry.COIN)));

            if (mob.getType().is(TagRegistry.CAN_COLLECT_STAR_COINS))
                mob.goalSelector.addGoal(5, new CollectBlockGoal(mob, 0.15F, 5, 0.4F,
                        state -> state.is(BlockRegistry.STAR_COIN)));

            if (!(mob instanceof ShellEntity) && mob instanceof AbilitiesHandler) {
                if (!(mob instanceof FireGoombaEntity) && !(mob instanceof ToadEntity)) {
                    mob.goalSelector.addGoal(5, new ShootBouncingFireballGoal(mob, ConfigRegistry.MAX_MOB_FIREBALLS.get(),
                            0, true));
                    mob.goalSelector.addGoal(5, new ShootBouncingIceBallGoal(mob, ConfigRegistry.MAX_MOB_ICE_BALLS.get(),
                            0, true));
                }

                if (mob instanceof ToadEntity toad)
                    toad.goalSelector.addGoal(3, new AvoidEntityGoal<>(toad, ShellEntity.class,
                            shell -> shell instanceof ShellEntity movingShell && movingShell.isMovingShell()
                                    && !toad.canStomp(movingShell), 3.0F, 1.0, 1.2, shell -> true));
                else if (mob instanceof PathfinderMob pathfinderMob && !(mob instanceof KoopaTroopaEntity))
                    mob.goalSelector.addGoal(3, new AvoidEntityGoal<>(pathfinderMob, ShellEntity.class, 3.0F, 1.0, 1.2));
            }

            if (!mob.getType().is(TagRegistry.CANNOT_CONSUME_POWER_UPS) && !(mob instanceof ToadEntity)) {
                if (mob.getType().is(TagRegistry.CAN_CONSUME_FIRE_FLOWERS) || ConfigRegistry.FIRE_FLOWER_POWERS_ALL_MOBS.get())
                    mob.goalSelector.addGoal(3, new ChaseTargetGoal<>(mob, 0.6F, FireFlowerEntity.class));

                if (mob.getType().is(TagRegistry.CAN_CONSUME_ICE_FLOWERS) || ConfigRegistry.ICE_FLOWER_POWERS_ALL_MOBS.get())
                    mob.goalSelector.addGoal(3, new ChaseTargetGoal<>(mob, 0.6F, IceFlowerEntity.class));

                if (mob.getType().is(TagRegistry.CAN_CONSUME_ONE_UPS) || ConfigRegistry.ONE_UP_HEALS_ALL_MOBS.get())
                    mob.goalSelector.addGoal(3, new ChaseTargetGoal<>(mob, 0.6F, OneUpMushroomEntity.class));

                if (mob.getType().is(TagRegistry.CAN_CONSUME_SUPER_MUSHROOMS) || ConfigRegistry.SUPER_MUSHROOM_POWERS_ALL_MOBS.get())
                    mob.goalSelector.addGoal(3, new ChaseTargetGoal<>(mob, 0.6F, MushroomEntity.class));

                if (mob.getType().is(TagRegistry.CAN_CONSUME_SUPER_STARS) || ConfigRegistry.SUPER_STAR_POWERS_ALL_MOBS.get())
                    mob.goalSelector.addGoal(3, new ChaseTargetGoal<>(mob, 0.6F, SuperStarEntity.class));
            }
        }
    }

    @SubscribeEvent
    public static void onEntityHeal(LivingHealEvent event) {
        Entity entity = event.getEntity();

        if (!entity.getData(DataAttachmentRegistry.HAS_MINI_MUSHROOM)
                && (entity.getType().is(TagRegistry.CAN_CONSUME_SUPER_MUSHROOMS)
                    || ConfigRegistry.SUPER_MUSHROOM_POWERS_ALL_MOBS.get())) {
            if (entity instanceof Player player) {
                if (player.getHealth() > ScaleTargets.getShrinkHealth(player))
                    entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, true);
            } else if (entity instanceof LivingEntity livingEntity) {
                if (livingEntity.getHealth() > ScaleTargets.getShrinkHealth(livingEntity))
                    entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, true);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityDamaged(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        DamageSource source = event.getSource();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (entity instanceof Player player && !player.isDamageSourceBlocked(event.getSource())) {
            float healthAfterDamage = player.getHealth() - event.getAmount();
            SoundSource soundSource = SoundSource.PLAYERS;

            if (level instanceof ServerLevel serverWorld) {
                if (entity.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER)
                        || entity.getData(DataAttachmentRegistry.HAS_ICE_FLOWER))
                    ServerParticleUtils.spawnPoweredUpParticles(ParticleTypes.CRIT, serverWorld, player, 10);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER) && !source.is(TagRegistry.CANNOT_REMOVE_POWER_UP)) {
                MaleCostumeItem.resetCostumes(entity);
                entity.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, false);
                level.playSound(null, player.blockPosition(), SoundRegistry.DAMAGE_TAKEN.get(),
                        soundSource, 1.0F, pitch);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_ICE_FLOWER) && !source.is(TagRegistry.CANNOT_REMOVE_POWER_UP)) {
                MaleCostumeItem.resetCostumes(entity);
                entity.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, false);
                level.playSound(null, player.blockPosition(), SoundRegistry.DAMAGE_TAKEN.get(),
                        soundSource, 1.0F, pitch);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
                if (!source.is(TagRegistry.BYPASSES_SUPER_STAR) && !source.is(TagRegistry.IS_SUPER_STAR))
                    event.setCanceled(true);
            }

            if (healthAfterDamage <= ScaleTargets.getShrinkHealth(player)) {
                entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, false);
                if (entity.getData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM))
                    level.playSound(null, player.blockPosition(), SoundRegistry.DAMAGE_TAKEN.get(),
                            soundSource, 1.0F, pitch);
            }

            Optional<ICuriosItemHandler> curiosInventory = CuriosApi.getCuriosInventory(player);
            if (curiosInventory.isPresent() && ConfigRegistry.EQUIP_COSTUMES_PLAYERS.get()
                    && entity.getType().is(TagRegistry.DAMAGE_REMOVES_COSTUME)
                    && !player.getType().is(TagRegistry.CANNOT_LOSE_POWER_UP)) {
                Map<String, ICurioStacksHandler> curios = curiosInventory.get().getCurios();
                String[] slotTypes = {"costume_hat", "costume_shirt", "costume_pants", "costume_shoes"};

                for (String slotType : slotTypes) {
                    ICurioStacksHandler slotHandler = curios.get(slotType);
                    if (slotHandler != null) {
                        ItemStack stack = slotHandler.getStacks().getStackInSlot(0);
                        if (stack.is(TagRegistry.POWER_UP_COSTUMES))
                            removeCostume(curiosInventory.get());
                    }
                }
            }
        } else if (!entity.isDamageSourceBlocked(event.getSource())) {
            float healthAfterDamage = entity.getHealth() - event.getAmount();
            float threshold = (float) ScaleTargets.getShrinkHealth(entity);

            if (level instanceof ServerLevel serverWorld) {
                if (entity.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER)
                        || entity.getData(DataAttachmentRegistry.HAS_ICE_FLOWER))
                    ServerParticleUtils.spawnPoweredUpParticles(ParticleTypes.CRIT, serverWorld, entity, 10);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_FIRE_FLOWER)
                    && !entity.getType().is(TagRegistry.CANNOT_LOSE_POWER_UP)) {
                MaleCostumeItem.resetCostumes(entity);
                entity.setData(DataAttachmentRegistry.HAS_FIRE_FLOWER, false);
                level.playSound(null, entity.blockPosition(), SoundRegistry.DAMAGE_TAKEN.get(),
                        SoundSource.HOSTILE, 1.0F, pitch);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_ICE_FLOWER)
                    && !entity.getType().is(TagRegistry.CANNOT_LOSE_POWER_UP)) {
                MaleCostumeItem.resetCostumes(entity);
                entity.setData(DataAttachmentRegistry.HAS_ICE_FLOWER, false);
                level.playSound(null, entity.blockPosition(), SoundRegistry.DAMAGE_TAKEN.get(),
                        SoundSource.HOSTILE, 1.0F, pitch);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR)) {
                if (!source.is(TagRegistry.BYPASSES_SUPER_STAR) && !source.is(TagRegistry.IS_SUPER_STAR))
                    event.setCanceled(true);
            }

            if (entity.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM)) {
                if (!source.is(TagRegistry.BYPASSES_MEGA_MUSHROOM) && !source.is(TagRegistry.IS_MEGA_MUSHROOM_SQUASH))
                    event.setCanceled(true);
            }

            if (healthAfterDamage <= threshold)
                entity.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, false);

            Optional<ICuriosItemHandler> curiosInventory = CuriosApi.getCuriosInventory(entity);
            if (curiosInventory.isPresent() && ConfigRegistry.EQUIP_COSTUMES_MOBS.get()
                    && entity.getType().is(TagRegistry.DAMAGE_REMOVES_COSTUME)
                    && !entity.getType().is(TagRegistry.CANNOT_LOSE_POWER_UP)) {
                Map<String, ICurioStacksHandler> curios = curiosInventory.get().getCurios();
                String[] slotTypes = {"costume_hat", "costume_shirt", "costume_pants", "costume_shoes"};

                for (String slotType : slotTypes) {
                    ICurioStacksHandler slotHandler = curios.get(slotType);
                    if (slotHandler != null) {
                        ItemStack stack = slotHandler.getStacks().getStackInSlot(0);
                        if (stack.is(TagRegistry.POWER_UP_COSTUMES))
                            removeCostume(curiosInventory.get());
                    }
                }
            }
        }

        if (entity.getType().is(TagRegistry.DAMAGE_REMOVES_COSTUME)) {
            ItemStack slotHead = entity.getItemBySlot(EquipmentSlot.HEAD);
            ItemStack slotChest = entity.getItemBySlot(EquipmentSlot.CHEST);
            ItemStack slotLegs = entity.getItemBySlot(EquipmentSlot.LEGS);
            ItemStack slotFeet = entity.getItemBySlot(EquipmentSlot.FEET);

            if (slotHead.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.FIRE_FLOWER
                    || slotHead.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.ICE_FLOWER)
                slotHead.shrink(1);
            if (slotChest.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.FIRE_FLOWER
                    || slotChest.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.ICE_FLOWER)
                slotChest.shrink(1);
            if (slotLegs.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.FIRE_FLOWER
                    || slotLegs.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.ICE_FLOWER)
                slotLegs.shrink(1);
            if (slotFeet.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.FIRE_FLOWER
                    || slotFeet.get(DataComponentRegistry.POWER_UP_TYPE.get()) == PowerUpTypeRegistry.ICE_FLOWER)
                slotFeet.shrink(1);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();

        SaddledHandler.remove(entity);

        if (ConfigRegistry.ENABLE_STOMPABLE_ENEMIES.get()
                && (entity.getType().is(TagRegistry.CAN_STOMP_ENEMIES) || ConfigRegistry.ALL_MOBS_CAN_STOMP.get()
                    || entity.level().getGameRules().getBoolean(Marioverse.ALL_MOBS_CAN_STOMP))
                && entity.getData(DataAttachmentRegistry.ONE_UPS_COOLDOWN) > 0) {
            entity.setData(DataAttachmentRegistry.ONE_UPS_COOLDOWN, 0);
            entity.setData(DataAttachmentRegistry.ONE_UPS_REWARDED, 0);
        }

        if (entity.hasData(DataAttachmentRegistry.FIRE_FLOWER_DURATION)
                && entity.getData(DataAttachmentRegistry.FIRE_FLOWER_DURATION) > 0)
            entity.setData(DataAttachmentRegistry.FIRE_FLOWER_DURATION, 0);

        if (entity.hasData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM)
                && entity.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM))
            entity.setData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM, false);

        if (entity.hasData(DataAttachmentRegistry.ICE_FLOWER_DURATION)
                && entity.getData(DataAttachmentRegistry.ICE_FLOWER_DURATION) > 0)
            entity.setData(DataAttachmentRegistry.ICE_FLOWER_DURATION, 0);

        if (entity.hasData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME)
                && entity.getData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME))
            entity.setData(DataAttachmentRegistry.PLAYED_MEGA_MUSHROOM_THEME, false);

        if (entity.hasData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION)
                && entity.getData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION) > 0)
            entity.setData(DataAttachmentRegistry.MEGA_MUSHROOM_DURATION, 0);

        if (entity.hasData(DataAttachmentRegistry.HAS_SUPER_STAR)
                && entity.getData(DataAttachmentRegistry.HAS_SUPER_STAR))
            entity.setData(DataAttachmentRegistry.HAS_SUPER_STAR, false);

        if (entity.hasData(DataAttachmentRegistry.PLAYED_SUPER_STAR_THEME)
                && entity.getData(DataAttachmentRegistry.PLAYED_SUPER_STAR_THEME))
            entity.setData(DataAttachmentRegistry.PLAYED_SUPER_STAR_THEME, false);

        if (entity.hasData(DataAttachmentRegistry.SUPER_STAR_DURATION)
                && entity.getData(DataAttachmentRegistry.SUPER_STAR_DURATION) > 0)
            entity.setData(DataAttachmentRegistry.SUPER_STAR_DURATION, 0);

        if (entity.hasData(DataAttachmentRegistry.HAS_DOUBLE_JUMP))
            entity.removeData(DataAttachmentRegistry.HAS_DOUBLE_JUMP);
    }

    private static void removeCostume(ICuriosItemHandler capability) {
        Map<String, ICurioStacksHandler> curios = capability.getCurios();
        ICurioStacksHandler slotHat = curios.get("costume_hat");
        ICurioStacksHandler slotShirt = curios.get("costume_shirt");
        ICurioStacksHandler slotPants = curios.get("costume_pants");
        ICurioStacksHandler slotShoes = curios.get("costume_shoes");

        if (slotHat != null) {
            ItemStack stack = slotHat.getStacks().getStackInSlot(0);
            if (stack.is(TagRegistry.COSTUMES))
                slotHat.getStacks().extractItem(0, 1, false);
        }
        if (slotShirt != null) {
            ItemStack stack = slotShirt.getStacks().getStackInSlot(0);
            if (stack.is(TagRegistry.COSTUMES))
                slotShirt.getStacks().extractItem(0, 1, false);
        }
        if (slotPants != null) {
            ItemStack stack = slotPants.getStacks().getStackInSlot(0);
            if (stack.is(TagRegistry.COSTUMES))
                slotPants.getStacks().extractItem(0, 1, false);
        }
        if (slotShoes != null) {
            ItemStack stack = slotShoes.getStacks().getStackInSlot(0);
            if (stack.is(TagRegistry.COSTUMES))
                slotShoes.getStacks().extractItem(0, 1, false);
        }
    }

    @SubscribeEvent
    public static void breakBlockEvent(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        Level level = (Level) event.getLevel();
        ItemStack stack = player.getMainHandItem();
        BlockPos pos = event.getPos();
        Direction face = MarioverseEventHandlers.getBreakFace(level, player);

        if (event.isCanceled()) return;

        if (!level.isClientSide && !player.isSpectator() && !player.isShiftKeyDown()
                && player.getData(DataAttachmentRegistry.HAS_MEGA_MUSHROOM)) {
            if (ConfigRegistry.MEGA_MUSHROOM_MINING_RADIUS.get() > 0 && player.getType().is(TagRegistry.CAN_BREAK_BLOCKS_AS_MEGA))
                MarioverseEventHandlers.breakArea(level, player, pos, face, stack);
        }
    }

    @Nullable
    private static Direction getBreakFace(Level level, Player player) {
        double reach = player.blockInteractionRange();
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(reach));
        ClipContext context = new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player);

        BlockHitResult result = level.clip(context);
        return result.getType() == HitResult.Type.BLOCK ? result.getDirection() : null;
    }

    private static void breakArea(Level level, Player player, BlockPos pos, Direction face, ItemStack stack) {
        int radius = ConfigRegistry.MEGA_MUSHROOM_MINING_RADIUS.get();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {

                BlockPos target = switch (face) {
                    case UP, DOWN -> pos.offset(dx, 0, dy);
                    case NORTH, SOUTH -> pos.offset(dx, dy, 0);
                    case EAST, WEST -> pos.offset(0, dy, dx);
                };

                if (target.equals(pos))
                    continue;
                BlockState state = level.getBlockState(target);

                if (!player.isCreative() && state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state))
                    continue;
                if (state.isAir())
                    continue;
                if (!player.mayBuild())
                    continue;

                if (player.isCreative()) {
                    level.removeBlock(target, true);
                    continue;
                }

                BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(target) : null;
                state.getBlock().playerWillDestroy(level, target, state, player);
                boolean removed = level.removeBlock(target, false);

                if (removed) {
                    stack.mineBlock(level, state, target, player);
                    state.getBlock().destroy(level, target, state);
                    state.getBlock().playerDestroy(level, player, target, state, blockEntity, stack);
                }
                level.gameEvent(GameEvent.BLOCK_DESTROY, target, GameEvent.Context.of(player, state));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickCheckpointFlag(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack heldItem = event.getItemStack();
        Player player = event.getEntity();

        if (heldItem.is(CompatRegistry.SOAP.get()) && CheckpointFlagBlock.canWash(state)) {
            if (!level.isClientSide)
                CheckpointFlagBlock.washFlag(level, pos, state, player, heldItem);

            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
        }
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack heldItem = event.getItemStack();
        Player player = event.getEntity();
        Direction.Axis axis = event.getEntity().getDirection().getAxis();

        if (player.isSpectator() && !level.isClientSide && level.getBlockEntity(pos) instanceof BaseWarpBlockEntity warpBE
                && ((BlockWarpEntityHandler) player).spectatorWarp(player, level, pos, state, warpBE)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (FastPaintingsProvider.isLoaded() && FastPaintingsCompat.onRightClickPainting(level, pos, state, player, heldItem)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
            return;
        }

        if (state.getBlock() instanceof GoalPoleBlock goalPole && goalPole.canResetFlag(state, player, event.getHand())) {
            goalPole.resetFlag(state, level, pos);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
            return;
        }

        if (heldItem.getItem() instanceof PiranhaPlantPodItem plantPodItem
                && state.getBlock() instanceof FlowerPotBlock flowerPot
                && !(state.getBlock() instanceof PottedPiranhaPlantBlock)
                && flowerPot.getPotted() == Blocks.AIR
                && !player.isShiftKeyDown()) {
            BlockState newState = BlockRegistry.POTTED_PIRANHA_PLANT.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_AXIS, axis);
            level.setBlock(pos, newState, 3);
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof PottedPiranhaPlantBlockEntity piranhaPlantBE) {
                piranhaPlantBE.setData(DataAttachmentRegistry.VARIANT, heldItem
                        .getOrDefault(DataComponentRegistry.VARIANT, PiranhaPlantVariants.NORMAL));
                if (plantPodItem.isChomper(heldItem))
                    piranhaPlantBE.setData(DataAttachmentRegistry.VARIANT, PiranhaPlantVariants.CHOMPER);
                piranhaPlantBE.setOwner(player);
                piranhaPlantBE.setChanged();
            }

            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            player.awardStat(Stats.POT_FLOWER);
            player.swing(InteractionHand.MAIN_HAND);
            heldItem.consume(1, player);
        }

        if (heldItem.getItem() == BlockRegistry.SNOWY_HEDGE.asItem()
                && state.getBlock() instanceof FlowerPotBlock snowyHedgePot
                && snowyHedgePot.getPotted() == Blocks.AIR) {
            BlockItemStateProperties savedProperties = heldItem.get(DataComponents.BLOCK_STATE);

            if (savedProperties != null && !savedProperties.isEmpty()) {
                BlockState newHedgeState = savedProperties.apply(BlockRegistry.POTTED_SNOWY_HEDGE.get().defaultBlockState());

                level.setBlock(pos, newHedgeState, 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                player.awardStat(Stats.POT_FLOWER);
                heldItem.consume(1, player);

                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            }
        }

        if (heldItem.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof BloomflowerBlock
                && state.getBlock() instanceof FlowerPotBlock bloomflowerPot
                && bloomflowerPot.getPotted() == Blocks.AIR) {
            Block pottedBlock = bloomflowerPot.getEmptyPot().getFullPotsView()
                    .getOrDefault(BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()), () -> Blocks.AIR).get();

            if (pottedBlock instanceof PottedBloomflowerBlock) {
                BlockState newState = pottedBlock.defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, player.getDirection());

                level.setBlock(pos, newState, 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                player.awardStat(Stats.POT_FLOWER);
                heldItem.consume(1, player);

                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            }
        }

        if (player.isShiftKeyDown() && heldItem.getItem() instanceof DyeItem
                && state.getBlock() instanceof DyeColumnBlock dyeColumnBlock
                && dyeColumnBlock.dyeSingleBlock(level, pos, state, heldItem, player, event.getFace())) {
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            event.setCanceled(true);
        }

        if (heldItem.canPerformAction(ItemAbilities.PICKAXE_DIG)) {
            BlockState floorState = state.getToolModifiedState(new UseOnContext(player, event.getHand(), event.getHitVec()),
                    ItemAbilities.PICKAXE_DIG, true);

            if (floorState != null && floorState != state) {
                if (!level.isClientSide) {
                    level.setBlock(pos, floorState, Block.UPDATE_ALL_IMMEDIATE);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, floorState));
                    level.playSound(null, pos, floorState.getSoundType(level, pos, player).getHitSound(),
                            SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
                    heldItem.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
                }
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            }
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (player.isCreative() && player.isShiftKeyDown() && heldItem.getItem() instanceof BlockItem blockItem
                && !blockItem.getBlock().defaultBlockState().is(TagRegistry.CANNOT_USE_AS_DISGUISE)
                && blockEntity instanceof DisguisedBlockEntity disguiseBE) {
            ItemStack stackCopy = heldItem.copy();
            BlockState placementState = disguiseBE.getPlacementState(player, stackCopy, event.getHitVec());

            if (placementState != null) {
                BlockState currentState = placementState;

                for (Direction direction : Direction.values()) {
                    BlockPos neighborPos = pos.relative(direction);
                    BlockState neighborState = level.getBlockState(neighborPos);

                    if (level.getBlockEntity(neighborPos) instanceof DisguisedBlockEntity neighborBE) {
                        BlockState neighborDisguise = neighborBE.getDisguiseState();
                        if (neighborDisguise != null && !neighborDisguise.isAir())
                            neighborState = neighborDisguise;
                    }
                    currentState = currentState.updateShape(direction, neighborState, level, pos, neighborPos);
                }
                placementState = currentState;

                disguiseBE.setDisguiseState(placementState);
                disguiseBE.setItem(0, stackCopy);
                heldItem.consume(1, player);
                disguiseBE.requestModelDataUpdate();
                level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), Block.UPDATE_ALL);
                level.playSound(null, pos, blockItem.getBlock().defaultBlockState()
                        .getSoundType(level, pos, player).getPlaceSound(), SoundSource.BLOCKS);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }

        if (player.isShiftKeyDown() && heldItem.getItem() == ItemRegistry.CREATIVE_WRENCH.get()) {
            if (blockEntity instanceof QuestionBlockEntity questionBE) {
                player.openMenu(new SimpleMenuProvider((id, playerInventory, playerIn) ->
                        new QuestionBlockMenu(id, playerInventory, questionBE,
                                questionBE.getDataAccess(), ContainerLevelAccess.create(level, pos)),
                        questionBE.getDisplayName()));
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, heldItem);
                    player.awardStat(Stats.ITEM_USED.get(heldItem.getItem()));
                }
                event.setCancellationResult(InteractionResult.SUCCESS);
            }
        }

        if (heldItem.getItem() instanceof SpawnEggItem && state.getBlock() instanceof WarpPipeBlock
                && level.getBlockEntity(pos) instanceof BaseWarpBlockEntity warpBE) {
            if (warpBE.isWaxed() || !ConfigRegistry.WARP_PIPE_SPAWNS_MOBS.get() || !player.isCreative()) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            }
        }

        if (heldItem.getItem() instanceof HoneycombItem && level.getBlockEntity(pos) instanceof BaseWarpBlockEntity warpBE
                && (ConfigRegistry.WAX_DISABLES_BUBBLES.get() || ConfigRegistry.WAX_DISABLES_CLOSING.get()
                || ConfigRegistry.WAX_DISABLES_RENAMING.get() || ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()
                || ConfigRegistry.WAX_DISABLES_WARP_LINKING.get())) {
            if (!warpBE.isWaxed()) {
                warpBE.setWaxed(true);
                warpBE.markUpdated();
                heldItem.consume(1, player);

                if (WarpDoorBlock.isDoor(state))
                    for (BlockPos part : WarpDoorBlock.getParts(state, pos))
                        if (!part.equals(pos))
                            ParticleUtils.spawnParticlesOnBlockFaces(level, part, ParticleTypes.WAX_ON, UniformInt.of(3, 5));

                ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
                level.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);

                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }

        if (heldItem.getItem() instanceof AxeItem && level.getBlockEntity(pos) instanceof BaseWarpBlockEntity warpBE
                && ConfigRegistry.ALLOW_WARP_UNWAXING.get()) {
            if (warpBE.isWaxed()) {
                warpBE.setWaxed(false);
                warpBE.markUpdated();
                heldItem.hurtAndBreak(1, player, Player.getSlotForHand(player.getUsedItemHand()));

                if (WarpDoorBlock.isDoor(state))
                    for (BlockPos part : WarpDoorBlock.getParts(state, pos))
                        if (!part.equals(pos))
                            ParticleUtils.spawnParticlesOnBlockFaces(level, part, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));

                ParticleUtils.spawnParticlesOnBlockFaces(level, pos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
                level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);

                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        Entity target = event.getTarget();

        if (player.isSpectator() && target instanceof WarpLinkableEntity linkable && linkable.mv$getWarpUUID() != null) {
            if (!event.getLevel().isClientSide && !target.getData(DataAttachmentRegistry.PREVENT_WARP)
                    && player.getData(DataAttachmentRegistry.WARP_COOLDOWN) == 0)
                ((EntityWarpEntityHandler) player).warp(player, event.getLevel(), linkable);

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Level level = event.getLevel();
        Entity target = event.getTarget();
        Player player = event.getEntity();
        BlockPos pos = target.blockPosition();
        ItemStack stack = event.getItemStack();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        boolean isPainting = target instanceof Painting
                || target.getType() == CompatRegistry.IMMERSIVE_GLOW_GRAFFITI.get()
                || target.getType() == CompatRegistry.IMMERSIVE_GLOW_PAINTING.get()
                || target.getType() == CompatRegistry.IMMERSIVE_GRAFFITI.get()
                || target.getType() == CompatRegistry.IMMERSIVE_PAINTING.get()
                || target.getType() == CompatRegistry.MAGIC_PAINTING.get();

        if (stack.getItem() instanceof NameTagItem && target instanceof IceCubeEntity) {
            event.setCancellationResult(InteractionResult.PASS);
            event.setCanceled(true);
        }

        if (stack.getItem() instanceof LinkerItem linker) {
            if (isPainting || stack.is(ItemRegistry.CREATIVE_WRENCH))
                linker.linkEntity(level, pos, player, target, stack);
        }

        if (stack.getItem() instanceof WarpDisruptorItem disruptorItem)
            WarpDisruptorItem.disruptEntity(disruptorItem, target, level, player, stack);

        if ((!ConfigRegistry.DISABLE_WARP_PAINTINGS.get() || player.isCreative())
                && isPainting && stack.is(TagRegistry.CRAFTS_WARP_PAINTING)
                && target.getData(DataAttachmentRegistry.WARP_FUEL_COUNT.get()) < ConfigRegistry.WARP_PAINTING_FUEL_AMT.getAsInt()) {
            target.setData(DataAttachmentRegistry.WARP_FUEL_COUNT.get(), target.getData(DataAttachmentRegistry.WARP_FUEL_COUNT.get()) + 1);
            if (target.getData(DataAttachmentRegistry.WARP_FUEL_COUNT.get()) < ConfigRegistry.WARP_PAINTING_FUEL_AMT.getAsInt())
                level.playSound(null, pos, SoundRegistry.WARP_FUEL_FILLS.get(), SoundSource.BLOCKS, 1.0F, pitch);
            else if (target.getData(DataAttachmentRegistry.WARP_FUEL_COUNT.get()) == ConfigRegistry.WARP_PAINTING_FUEL_AMT.getAsInt())
                level.playSound(null, pos, SoundRegistry.WARP_COMPLETED.get(), SoundSource.BLOCKS, 1.0F, pitch);
            if (level instanceof ServerLevel serverWorld)
                ServerParticleUtils.spawnOneLayerBlockParticles(ParticleTypes.PORTAL, serverWorld, target, pos, 16);
            player.swing(player.getUsedItemHand());
            stack.consume(1, player);
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        } else if (stack.getItem() instanceof HoneycombItem) {
            if (!ConfigRegistry.WAX_DISABLES_WARP_LINKING.get()) {
                if (!target.getData(DataAttachmentRegistry.IS_WAXED.get())) {
                    if (level instanceof ServerLevel serverWorld) {
                        level.playSound(player, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                        ServerParticleUtils.spawnParticlesOnEntityRandomly(ParticleTypes.WAX_ON, serverWorld, target, 0.5, 64);
                        stack.consume(1, player);
                    }
                    target.setData(DataAttachmentRegistry.IS_WAXED.get(), true);
                    player.swing(player.getUsedItemHand());
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BlockPos respawnPos = player.getRespawnPosition();

            if (respawnPos != null) {
                Level level = player.level();
                BlockState state = level.getBlockState(respawnPos);

                if (state.getBlock() instanceof CheckpointFlagBlock) {
                    if (ConfigRegistry.CHECKPOINT_FLAG_MODIFY_HEALTH.get()) {
                        player.setHealth(ConfigRegistry.CHECKPOINT_FLAG_RESPAWN_HEALTH.get().floatValue());
                        player.getFoodData().setFoodLevel(ConfigRegistry.CHECKPOINT_FLAG_FOOD_AMT.get());
                        if (player.getHealth() <= ScaleTargets.getShrinkHealth(player))
                            player.setData(DataAttachmentRegistry.HAS_SUPER_MUSHROOM, false);
                    }

                    if (level instanceof ServerLevel serverWorld)
                        serverWorld.sendParticles(ParticleRegistry.GLOWING_STAR.get(),
                                respawnPos.getX() + 0.5, respawnPos.getY() + 0.5, respawnPos.getZ() + 0.5,
                                10, 0.4, 0.5, 0.4, 0.6);
                }

                if (state.getBlock() instanceof CheckpointFlagBlock
                        && level.getBlockEntity(respawnPos) instanceof CheckpointFlagBlockEntity flagBE
                        && ConfigRegistry.CHECKPOINT_FLAG_RESPAWN_USES_ITEMS.get()) {
                    ItemStack storedItem = flagBE.getTheItem();

                    if (!storedItem.isEmpty()) {
                        MarioverseSoundTypes.playSounds(level, respawnPos, storedItem, flagBE);
                        CheckpointFlagBlock.spawnFromContainer(level, respawnPos, storedItem, player,
                                ConfigRegistry.CHECKPOINT_FLAG_SPAWNS_MOBS.get(), ConfigRegistry.CHECKPOINT_FLAG_APPLIES_POWER_UPS.get(),
                                ConfigRegistry.CHECKPOINT_FLAG_BUCKET_TWEAKS.get(), TagRegistry.CHECKPOINT_FLAG_CANNOT_SPAWN);
                        flagBE.splitTheItem(1);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        removeMiniGoombaSpeedModifier(player);
    }

    @SubscribeEvent
    public static void onPlayerTeleport(EntityTeleportEvent event) {
        if (event.getEntity() instanceof LivingEntity entity)
            removeMiniGoombaSpeedModifier(entity);
    }

    @SubscribeEvent
    public static void onDismount(EntityMountEvent event) {
        if (event.getEntityBeingMounted() instanceof IceCubeEntity iceCube && iceCube.isAlive()) {
            if (event.isDismounting()) {
                if (event.getEntityMounting() instanceof Player player && !player.isCreative() && player.isAlive())
                    event.setCanceled(true);
                else if (!(event.getEntityMounting() instanceof Player))
                    event.setCanceled(true);
            }
        }

        if (event.getEntityBeingMounted() instanceof PorcupufferEntity porcupuffer
                && porcupuffer.isAlive() && porcupuffer.isEating()) {
            if (event.isDismounting()) {
                if (event.getEntityMounting() instanceof Player player && !player.isCreative() && player.isAlive()
                        && porcupuffer.isEating())
                    event.setCanceled(true);
                else if (!(event.getEntityMounting() instanceof Player))
                    event.setCanceled(true);
            }
        }

        if (event.isDismounting() && event.getEntityMounting() instanceof ToadEntity toad && event.getEntityBeingMounted()
                .getPassengers().stream().noneMatch(passenger -> passenger != toad && passenger instanceof ToadEntity))
            SaddledHandler.remove(event.getEntityBeingMounted());
    }

    @SubscribeEvent
    public static void onSwapHands(LivingSwapItemsEvent.Hands event) {
        if (HoldableEntity.getHeldEntity(event.getEntity()) != null)
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityJump(LivingEvent.LivingJumpEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        float pitch = 0.9F + level.random.nextFloat() * 0.2F;

        if (!ConfigRegistry.DISABLE_JUMP_SOUND.get() && !entity.isShiftKeyDown() && entity instanceof AbilitiesHandler handler
                && (handler.mv$hasCostume(entity))) {
            entity.level().playSound(null, entity.blockPosition(),
                    entity instanceof Player ? SoundRegistry.PLAYER_JUMP.get() : SoundRegistry.MOB_JUMP.get(),
                    entity instanceof Player ? SoundSource.PLAYERS : SoundSource.NEUTRAL, 1.0F, pitch);
        }
    }

    private static final ResourceLocation SLOWDOWN_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "mini_goomba_slowdown");
    private static void removeMiniGoombaSpeedModifier(LivingEntity player) {
        AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttribute != null && speedAttribute.hasModifier(SLOWDOWN_MODIFIER))
            speedAttribute.removeModifier(SLOWDOWN_MODIFIER);
    }
}