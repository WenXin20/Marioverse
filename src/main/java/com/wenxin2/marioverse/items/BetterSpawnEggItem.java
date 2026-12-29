package com.wenxin2.marioverse.items;

import com.wenxin2.marioverse.entities.CheepCheepEntity;
import com.wenxin2.marioverse.entities.PiranhaPlantEntity;
import com.wenxin2.marioverse.entities.PorcupufferEntity;
import com.wenxin2.marioverse.entities.ToadEntity;
import com.wenxin2.marioverse.entities.variants.ToadVariants;
import com.wenxin2.marioverse.registries.DataComponentRegistry;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BetterSpawnEggItem extends DeferredSpawnEggItem {
    int tooltipLineAmt = 0;

    public BetterSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> entityType,
                              int primaryColor, int secondaryColor, Properties properties) {
        super(entityType, primaryColor, secondaryColor, properties);
    }

    public BetterSpawnEggItem(int tooltipLineAmt, Supplier<? extends EntityType<? extends Mob>> entityType,
                          int primaryColor, int secondaryColor, Properties properties) {
        super(entityType, primaryColor, secondaryColor, properties);
        this.tooltipLineAmt = tooltipLineAmt;
    }

    @NotNull
    @Override
    public Component getName(ItemStack stack) {
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant != null)
            return Component.translatable(this.getDescriptionId(stack) + "." + variant);

        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltip) {
        if (Screen.hasShiftDown() && this.tooltipLineAmt > 0) {
            list.add(Component.literal(""));
            for (int lineAmt = 1; lineAmt <= tooltipLineAmt; lineAmt++)
                list.add(Component.translatable(this.getDescriptionId() + ".tooltip.line" + lineAmt));
            list.add(Component.literal(""));
        } else if (this.tooltipLineAmt > 0)
            list.add(Component.translatable(this.getDescriptionId() + ".tooltip"));
    }

    @NotNull
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (!(world instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        } else {
            ItemStack stack = context.getItemInHand();
            BlockPos pos = context.getClickedPos();
            Direction direction = context.getClickedFace();
            BlockState state = world.getBlockState(pos);

            if (world.getBlockEntity(pos) instanceof Spawner spawner
                    && (context.getPlayer() != null && !context.getPlayer().isShiftKeyDown())) {
                EntityType<?> entityType1 = this.getType(stack);
                spawner.setEntityId(entityType1, world.getRandom());
                BetterSpawnEggItem.applySpawnerVariant(stack, world, pos);
                world.sendBlockUpdated(pos, state, state, 3);
                world.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
                stack.shrink(1);
                return InteractionResult.CONSUME;
            } else if (world.getBlockEntity(pos) instanceof Spawner spawner
                    && context.getPlayer() == null) {
                EntityType<?> entityType = this.getType(stack);
                spawner.setEntityId(entityType, world.getRandom());
                BetterSpawnEggItem.applySpawnerVariant(stack, world, pos);
                world.sendBlockUpdated(pos, state, state, 3);
                world.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, pos);
                stack.shrink(1);
                return InteractionResult.CONSUME;
            } else {

                EntityType<?> entityType = this.getType(stack);
                BlockPos spawnPos = pos.relative(context.getClickedFace());

                Entity entity = BetterSpawnEggItem.spawnWithVariant(entityType, (ServerLevel) world, stack, context.getPlayer(),
                        spawnPos, MobSpawnType.SPAWN_EGG, true, direction == Direction.UP);

                if (entity != null) {
                    if (entity instanceof PiranhaPlantEntity piranhaPlant)
                        piranhaPlant.attachToClickedFace(pos, direction);

                    stack.shrink(1);
                    world.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, pos);
                }

                return InteractionResult.CONSUME;
            }
        }
    }

    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = Item.getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);

        if (hitResult.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(stack);
        if (!(world instanceof ServerLevel serverLevel))
            return InteractionResultHolder.success(stack);

        BlockPos pos = hitResult.getBlockPos();
        if (!(world.getBlockState(pos).getBlock() instanceof LiquidBlock))
            return InteractionResultHolder.pass(stack);
        if (!world.mayInteract(player, pos) || !player.mayUseItemAt(pos, hitResult.getDirection(), stack))
            return InteractionResultHolder.fail(stack);

        Entity entity = BetterSpawnEggItem.spawnWithVariant(this.getType(stack), serverLevel, stack, player, pos,
                MobSpawnType.SPAWN_EGG, false, false);
        if (entity == null)
            return InteractionResultHolder.pass(stack);

        stack.consume(1, player);
        player.awardStat(Stats.ITEM_USED.get(this));
        world.gameEvent(player, GameEvent.ENTITY_PLACE, entity.position());
        return InteractionResultHolder.consume(stack);
    }

    @Override
    protected DispenseItemBehavior createDispenseBehavior() {
        return (source, stack) -> {
            Direction face = source.state().getValue(DispenserBlock.FACING);

            try {
                BetterSpawnEggItem.spawnWithVariant(this.getType(stack), source.level(), stack, null, source.pos().relative(face),
                        MobSpawnType.DISPENSER, face != Direction.UP, false);
            } catch (Exception exception) {
                DispenseItemBehavior.LOGGER.error("Error while dispensing spawn egg from dispenser at {}", source.pos(), exception);
                return ItemStack.EMPTY;
            }

            stack.shrink(1);
            source.level().gameEvent(GameEvent.ENTITY_PLACE, source.pos(), GameEvent.Context.of(source.state()));
            return stack;
        };
    }

    public static void applyVariant(ItemStack stack, Entity entity) {
        String variant = stack.get(DataComponentRegistry.VARIANT.get());

        if (variant == null)
            return;

        if (entity instanceof CheepCheepEntity cheepCheep)
            cheepCheep.setVariant(variant);
        else if (entity instanceof PiranhaPlantEntity piranhaPlant)
            piranhaPlant.setVariant(variant);
        else if (entity instanceof PorcupufferEntity porcupuffer)
            porcupuffer.setVariant(variant);
        else if (entity instanceof ToadEntity toad && entity.level() instanceof ServerLevel world && !variant.equals(ToadVariants.NORMAL))
            toad.setVariantFromEgg(world, variant);
    }

    public static void applySpawnerVariant(ItemStack stack, Level world, BlockPos pos) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        String spawnDataKey;

        if (blockEntity instanceof SpawnerBlockEntity)
            spawnDataKey = "SpawnData";
        else if (blockEntity instanceof TrialSpawnerBlockEntity)
            spawnDataKey = "spawn_data";
        else return;

        String variant = stack.get(DataComponentRegistry.VARIANT.get());
        String defaultVariant = stack.getPrototype().get(DataComponentRegistry.VARIANT.get());
        CompoundTag tag = blockEntity.saveWithoutMetadata(world.registryAccess());
        CompoundTag entityTag = tag.getCompound(spawnDataKey).getCompound("entity");

        if (variant != null && !variant.equals(defaultVariant))
            entityTag.putString("Variant", variant);
        else if (entityTag.contains("Variant"))
            entityTag.remove("Variant");
        else return;

        blockEntity.loadWithComponents(tag, world.registryAccess());
        blockEntity.setChanged();
    }

    @Nullable
    private static <T extends Entity> T spawnWithVariant(EntityType<T> entityType, ServerLevel world, ItemStack stack,
                                                         @Nullable Player player, BlockPos pos, MobSpawnType spawnType,
                                                         boolean offsetY, boolean offsetExtra) {
        Consumer<T> stackConfig = EntityType.createDefaultStackConfig(world, stack, player);

        return entityType.spawn(world, stackConfig.andThen(entity -> BetterSpawnEggItem.applyVariant(stack, entity)), pos,
                spawnType, offsetY, offsetExtra);
    }
}
