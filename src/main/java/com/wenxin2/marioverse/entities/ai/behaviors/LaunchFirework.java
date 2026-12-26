package com.wenxin2.marioverse.entities.ai.behaviors;

import com.google.common.collect.ImmutableMap;
import com.wenxin2.marioverse.entities.ToadEmotion;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.utils.HolidayUtils;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.MoveToSkySeeingSpot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class LaunchFirework extends Behavior<Villager> {
    private static final int DURATION = 120;
    private static final int PLACE_TICK = 50;
    private static final int LAUNCH_TICK = 60;
    private static final int CHEER_TICK = 70;
    private static final int SEARCH_COOLDOWN = 60;
    private static final int SEARCH_TRIES = 10;
    private static final int MIN_COOLDOWN = 100;
    private static final int MAX_COOLDOWN = 400;
    private static final double PLACE_DISTANCE = 0.6;
    private static final float SPEED = 0.5F;
    private long startTime;
    private long nextStartTime;

    public LaunchFirework() {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel world, Villager villager) {
        if (!(villager instanceof ToadEntity toad) || world.getGameTime() < this.nextStartTime)
            return false;

        this.nextStartTime = world.getGameTime() + SEARCH_COOLDOWN;
        if (!HolidayUtils.isNewYear() || !world.isNight() || toad.isBaby() || !toad.getOffhandItem().isEmpty()
                || !toad.onGround() || !LaunchFirework.canCelebrate(toad))
            return false;
        if (MoveToSkySeeingSpot.hasNoBlocksAbove(world, toad, toad.blockPosition()))
            return true;

        LaunchFirework.walkOutside(world, toad);
        return false;
    }

    @Override
    protected void start(ServerLevel world, Villager villager, long gameTime) {
        this.startTime = gameTime;

        if (villager instanceof ToadEntity toad) {
            toad.holdProp(LaunchFirework.createFirework(toad.getRandom()));
            toad.showEmotion(ToadEmotion.HAPPY, LAUNCH_TICK);
        }
    }

    @Override
    protected boolean canStillUse(ServerLevel world, Villager villager, long gameTime) {
        return villager instanceof ToadEntity toad && LaunchFirework.canCelebrate(toad);
    }

    @Override
    protected void tick(ServerLevel world, Villager villager, long gameTime) {
        long ticks = gameTime - this.startTime;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();

        if (!(villager instanceof ToadEntity toad))
            return;
        if (ticks == PLACE_TICK)
            toad.triggerAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.PLACE);
        else if (ticks == LAUNCH_TICK)
            LaunchFirework.launch(world, toad);
        else if (ticks == CHEER_TICK) {
            toad.triggerAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.CHEER);
            toad.showEmotion(ToadEmotion.GRIN, DURATION - CHEER_TICK);
            toad.playCelebrateSound();
        }
    }

    @Override
    protected void stop(ServerLevel world, Villager villager, long gameTime) {
        this.nextStartTime = gameTime + villager.getRandom().nextIntBetweenInclusive(MIN_COOLDOWN, MAX_COOLDOWN);

        if (villager instanceof ToadEntity toad) {
            toad.clearProp();
            toad.stopTriggeredAnim(ToadEntity.REACTION_CONTROLLER, ToadEntity.CHEER);
        }
    }

    private static boolean canCelebrate(ToadEntity toad) {
        Brain<Villager> brain = toad.getBrain();

        return (brain.isActive(Activity.IDLE) || brain.isActive(Activity.MEET)) && !toad.isPassenger() && !toad.isSleeping()
                && !toad.isTrading() && !toad.isUsingShell() && !toad.isGrieving()
                && !brain.hasMemoryValue(MemoryModuleType.HURT_BY) && !brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
    }

    private static void launch(ServerLevel world, ToadEntity toad) {
        ItemStack firework = toad.getOffhandItem();
        if (!firework.is(Items.FIREWORK_ROCKET))
            return;

        Vec3 pos = toad.position().add(Vec3.directionFromRotation(0.0F, toad.yBodyRot).scale(PLACE_DISTANCE));
        BlockPos blockPos = BlockPos.containing(pos);
        if (!world.getBlockState(blockPos).getCollisionShape(world, blockPos).isEmpty() || !world.canSeeSky(blockPos))
            pos = toad.position();

        world.addFreshEntity(new FireworkRocketEntity(world, toad, pos.x, pos.y + 0.1, pos.z, firework));
        toad.clearProp();
    }

    private static void walkOutside(ServerLevel world, ToadEntity toad) {
        RandomSource random = toad.getRandom();

        for (int i = 0; i < SEARCH_TRIES; i++) {
            BlockPos pos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    toad.blockPosition().offset(random.nextIntBetweenInclusive(-16, 16), 0, random.nextIntBetweenInclusive(-16, 16)));
            if (Math.abs(pos.getY() - toad.getBlockY()) <= 4 && world.canSeeSky(pos) && world.getFluidState(pos.below()).isEmpty()) {
                toad.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(pos, SPEED, 1));
                return;
            }
        }
    }

    private static ItemStack createFirework(RandomSource random) {
        List<FireworkExplosion> explosions = new ArrayList<>();
        int count = random.nextIntBetweenInclusive(1, 3);

        for (int i = 0; i < count; i++)
            explosions.add(new FireworkExplosion(Util.getRandom(FireworkExplosion.Shape.values(), random),
                    LaunchFirework.getColors(random, random.nextIntBetweenInclusive(1, 3)),
                    LaunchFirework.getColors(random, random.nextInt(3)), random.nextBoolean(), random.nextBoolean()));

        ItemStack firework = new ItemStack(Items.FIREWORK_ROCKET);
        firework.set(DataComponents.FIREWORKS, new Fireworks(random.nextIntBetweenInclusive(1, 3), explosions));
        return firework;
    }

    private static IntList getColors(RandomSource random, int count) {
        IntList colors = new IntArrayList();

        for (int i = 0; i < count; i++)
            colors.add(Util.getRandom(DyeColor.values(), random).getFireworkColor());
        return colors;
    }
}