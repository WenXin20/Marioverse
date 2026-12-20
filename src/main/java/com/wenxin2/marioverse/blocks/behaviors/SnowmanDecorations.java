package com.wenxin2.marioverse.blocks.behaviors;

import com.wenxin2.marioverse.blocks.SnowmanBlock;
import com.wenxin2.marioverse.blocks.entities.SnowmanBlockEntity;
import com.wenxin2.marioverse.blocks.entities.SnowmanExpression;
import com.wenxin2.marioverse.blocks.entities.SnowmanNose;
import com.wenxin2.marioverse.blocks.states.SnowmanPart;
import com.wenxin2.marioverse.entities.SnowmanDecoratable;
import com.wenxin2.marioverse.entities.SnowmanEntity;
import com.wenxin2.marioverse.registries.ItemRegistry;
import com.wenxin2.marioverse.registries.TagRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.advancements.critereon.ConsumeItemTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

public class SnowmanDecorations {
    @Nullable
    public static SnowmanPart getTargetPart(ItemStack stack, SnowmanPart clicked) {
        if (stack.is(TagRegistry.SNOWMAN_BUTTONS))
            return clicked;
        if (stack.getItem() instanceof DyeItem)
            return clicked == SnowmanPart.HEAD ? SnowmanPart.HEAD : SnowmanPart.BODY;
        if (SnowmanNose.isNose(stack) || SnowmanDecorations.isHeadItem(stack))
            return SnowmanPart.HEAD;
        if (stack.is(TagRegistry.SNOWMAN_ARMS) || stack.is(ItemRegistry.SCARF))
            return SnowmanPart.BODY;
        return null;
    }

    public static boolean decorate(SnowmanDecoratable snowman, SnowmanPart part, ItemStack stack, boolean simulate,
                                   @Nullable HumanoidArm side) {
        if (stack.is(TagRegistry.SNOWMAN_BUTTONS)) {
            if (part == SnowmanPart.HEAD) {
                if (snowman.hasFullFace())
                    return false;

                if (!simulate) {
                    List<ItemStack> face = new ArrayList<>(snowman.getFace());

                    face.add(stack);
                    snowman.setFace(face);

                    if (snowman.hasFullFace())
                        snowman.setExpression(SnowmanExpression.HAPPY);
                }
                return true;
            }

            if (snowman.getButtonCount() >= SnowmanBlockEntity.MAX_BUTTONS)
                return false;

            if (!simulate) {
                List<ItemStack> buttons = new ArrayList<>(snowman.getButtons());

                buttons.add(stack);
                snowman.setButtons(buttons);
            }
            return true;
        }

        if (part == SnowmanPart.HEAD) {
            if (SnowmanNose.isNose(stack)) {
                if (snowman.hasNose())
                    return false;
                if (!simulate)
                    snowman.setNose(stack);
                return true;
            }

            if (stack.getItem() instanceof DyeItem dye)
                return SnowmanDecorations.dye(snowman.getHeadItem(), dye, simulate, snowman::setHeadItem);
            if (!SnowmanDecorations.isHeadItem(stack) || !snowman.getHeadItem().isEmpty())
                return false;
            if (!simulate)
                snowman.setHeadItem(stack);
            return true;
        }

        if (part != SnowmanPart.BODY)
            return false;

        if (stack.is(TagRegistry.SNOWMAN_ARMS)) {
            if (snowman.hasLeftArm() && snowman.hasRightArm())
                return false;

            if (!simulate) {
                if (side == HumanoidArm.LEFT ? !snowman.hasLeftArm() : snowman.hasRightArm())
                    snowman.setLeftArm(stack);
                else snowman.setRightArm(stack);
            }
            return true;
        }

        if (stack.is(ItemRegistry.SCARF)) {
            if (!snowman.getScarf().isEmpty())
                return false;
            if (!simulate)
                snowman.setScarf(stack);
            return true;
        }

        if (stack.getItem() instanceof DyeItem dye)
            return SnowmanDecorations.dye(snowman.getScarf(), dye, simulate, snowman::setScarf);
        return false;
    }

    public static boolean hasDecorations(SnowmanDecoratable snowman) {
        return !snowman.getHeadItem().isEmpty() || !snowman.getScarf().isEmpty() || snowman.hasNose()
                || snowman.hasFace() || snowman.hasLeftArm() || snowman.hasRightArm() || snowman.getButtonCount() > 0;
    }

    public static boolean canShear(SnowmanDecoratable snowman, SnowmanPart part) {
        return switch (part) {
            case HEAD -> !snowman.getHeadItem().isEmpty() || snowman.hasNose() || snowman.hasFace();
            case BODY -> !snowman.getScarf().isEmpty() || snowman.hasRightArm() || snowman.hasLeftArm() || snowman.getButtonCount() > 0;
            case LARGE_BODY -> snowman.getButtonCount() > 0;
        };
    }

    public static ItemStack shear(SnowmanDecoratable snowman, SnowmanPart part) {
        if (part == SnowmanPart.HEAD) {
            if (!snowman.getHeadItem().isEmpty()) {
                ItemStack headItem = snowman.getHeadItem().copy();

                snowman.setHeadItem(ItemStack.EMPTY);
                return headItem;
            }

            if (snowman.hasNose()) {
                ItemStack nose = snowman.getNose().copy();

                snowman.setNose(ItemStack.EMPTY);
                return nose;
            }

            if (snowman.hasFace()) {
                List<ItemStack> face = new ArrayList<>(snowman.getFace());
                ItemStack coal = face.removeLast().copy();

                snowman.setFace(face);
                return coal;
            }
            return ItemStack.EMPTY;
        }

        if (part == SnowmanPart.BODY) {
            if (!snowman.getScarf().isEmpty()) {
                ItemStack scarf = snowman.getScarf().copy();

                snowman.setScarf(ItemStack.EMPTY);
                return scarf;
            }

            if (snowman.hasRightArm()) {
                ItemStack arm = snowman.getRightArm().copy();

                snowman.setRightArm(ItemStack.EMPTY);
                return arm;
            }

            if (snowman.hasLeftArm()) {
                ItemStack arm = snowman.getLeftArm().copy();

                snowman.setLeftArm(ItemStack.EMPTY);
                return arm;
            }
        }

        if (snowman.getButtonCount() > 0) {
            List<ItemStack> buttons = new ArrayList<>(snowman.getButtons());
            ItemStack button = buttons.removeLast().copy();

            snowman.setButtons(buttons);
            return button;
        }
        return ItemStack.EMPTY;
    }

    public static boolean dispense(ServerLevel level, BlockPos pos, ItemStack stack) {
        BlockState state = level.getBlockState(pos);
        boolean shears = SnowmanDecorations.isShears(stack);

        if (state.getBlock() instanceof SnowmanBlock) {
            if (SnowmanDecorations.isAnimatingItem(stack)) {
                if (!SnowmanBlock.animateSnowman(level, pos, state, null))
                    return false;
                stack.shrink(1);
                return true;
            }

            if (shears) {
                ItemStack removed = SnowmanBlock.shearSnowman(level, pos, state);

                if (removed.isEmpty())
                    return false;
                Block.popResource(level, pos, removed);
                stack.hurtAndBreak(1, level, null, item -> {});
                SnowmanDecorations.playSound(level, pos.getCenter(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.BLOCKS);
                return true;
            }

            if (!SnowmanBlock.decorateSnowman(level, pos, state, stack, true, null))
                return false;

            SnowmanDecorations.playDecorateSound(level, pos.getCenter(), stack, SoundSource.BLOCKS);
            SnowmanBlock.decorateSnowman(level, pos, state, stack, false, null);
            stack.shrink(1);
            return true;
        }

        for (SnowmanEntity snowman : level.getEntitiesOfClass(SnowmanEntity.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
            if (shears) {
                if (!snowman.canBeSheared())
                    continue;
                snowman.spawnAtLocation(snowman.shearNext(), snowman.getBbHeight() * 0.5F);
                stack.hurtAndBreak(1, level, null, item -> {});
                SnowmanDecorations.playSound(level, snowman.position(), SoundEvents.SNOW_GOLEM_SHEAR, SoundSource.BLOCKS);
                return true;
            }

            SnowmanEntity target = snowman.getDecorationTarget(stack);

            if (target == null)
                continue;
            SnowmanDecorations.playDecorateSound(level, target.position(), stack, SoundSource.BLOCKS);
            SnowmanDecorations.decorate(target, target.getSnowmanPart(), stack, false, null);
            stack.shrink(1);
            return true;
        }
        return false;
    }

    public static void copy(SnowmanDecoratable fromBlock, SnowmanDecoratable toEntity) {
        toEntity.setButtons(fromBlock.getButtons());
        toEntity.setExpression(fromBlock.getExpression());
        toEntity.setFace(fromBlock.getFace());
        toEntity.setHeadItem(fromBlock.getHeadItem());
        toEntity.setLeftArm(fromBlock.getLeftArm());
        toEntity.setNose(fromBlock.getNose());
        toEntity.setRightArm(fromBlock.getRightArm());
        toEntity.setScarf(fromBlock.getScarf());
    }


    public static HumanoidArm getClickedSide(Vec3 center, float yaw, Vec3 hit) {
        float radians = yaw * Mth.DEG_TO_RAD;
        double offset = (center.x() - hit.x()) * Mth.cos(radians) + (center.z() - hit.z()) * Mth.sin(radians);

        return offset >= 0.0 ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
    }

    public static boolean isHeadItem(ItemStack stack) {
        if (stack.is(TagRegistry.SNOWMAN_CANNOT_WEAR))
            return false;
        return stack.is(ItemRegistry.PLASTIC_BUCKET)
                || (Equipable.get(stack) instanceof Equipable equipable && equipable.getEquipmentSlot() == EquipmentSlot.HEAD);
    }

    public static boolean isHandItem(ItemStack stack) {
        if (stack.is(TagRegistry.SNOWMAN_CANNOT_WEAR))
            return false;
        return SnowmanDecorations.isMeleeWeapon(stack) || SnowmanDecorations.isBow(stack) || SnowmanDecorations.isDefensiveItem(stack)
                || stack.is(TagRegistry.SNOWMAN_EQUIPMENT);
    }

    public static boolean isMeleeWeapon(ItemStack stack) {
        Item item = stack.getItem();

        return item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem || item instanceof MaceItem
                || stack.is(Tags.Items.MELEE_WEAPON_TOOLS) || (stack.is(TagRegistry.SNOWMAN_EQUIPMENT)
                && !(item instanceof ProjectileWeaponItem) && !SnowmanDecorations.isBow(stack) && !SnowmanDecorations.isDefensiveItem(stack));
    }

    public static boolean isDefensiveItem(ItemStack stack) {
        return stack.getItem() instanceof ShieldItem || stack.is(Tags.Items.TOOLS_SHIELD) || stack.is(Items.TOTEM_OF_UNDYING);
    }

    public static boolean isBow(ItemStack stack) {
        return stack.getItem() instanceof BowItem || stack.is(Tags.Items.TOOLS_BOW);
    }

    public static boolean isShears(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(Tags.Items.TOOLS_SHEAR);
    }

    public static boolean isAnimatingItem(ItemStack stack) {
        return stack.is(TagRegistry.ANIMATES_SNOWMAN)
                || (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof CarvedPumpkinBlock);
    }

    public static void playDecorateSound(Level level, Vec3 pos, ItemStack stack, SoundSource source) {
        SnowmanDecorations.playSound(level, pos, SnowmanDecorations.getDecorateSound(stack), source);
    }

    public static void playSound(Level level, Vec3 pos, SoundEvent sound, SoundSource source) {
        level.playSound(null, pos.x(), pos.y(), pos.z(), sound, source, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
    }

    public static void triggerNoseCriteria(Player player, ItemStack stack, ConsumeItemTrigger trigger) {
        if (player instanceof ServerPlayer serverPlayer && SnowmanNose.isNose(stack))
            trigger.trigger(serverPlayer, stack);
    }

    private static SoundEvent getDecorateSound(ItemStack stack) {
        if (stack.getItem() instanceof DyeItem)
            return SoundEvents.DYE_USE;
        if (stack.is(ItemRegistry.SCARF))
            return SoundEvents.ARMOR_EQUIP_LEATHER.value();
        if (SnowmanDecorations.isHeadItem(stack))
            return SoundEvents.ARMOR_EQUIP_GENERIC.value();
        return SoundEvents.SNOW_PLACE;
    }

    private static boolean dye(ItemStack target, DyeItem dye, boolean simulate, Consumer<ItemStack> setter) {
        if (target.isEmpty())
            return false;

        ItemStack dyed = DyedItemColor.applyDyes(target, List.of(dye));

        if (ItemStack.isSameItemSameComponents(dyed, target))
            return false;
        if (!simulate)
            setter.accept(dyed);
        return true;
    }
}