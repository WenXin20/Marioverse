package com.wenxin2.marioverse.blocks.entities;

import com.wenxin2.marioverse.entities.SnowmanDecoratable;
import com.wenxin2.marioverse.registries.BlockEntityRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SnowmanBlockEntity extends BlockEntity implements SnowmanDecoratable {
    public static final int MAX_BUTTONS = 3;
    private ItemStack headItem = ItemStack.EMPTY;
    private ItemStack scarf = ItemStack.EMPTY;
    private ItemStack nose = ItemStack.EMPTY;
    private SnowmanExpression expression = SnowmanExpression.HAPPY;
    private ItemStack leftArm = ItemStack.EMPTY;
    private ItemStack rightArm = ItemStack.EMPTY;
    private final List<ItemStack> buttons = new ArrayList<>();
    private final List<ItemStack> face = new ArrayList<>();

    public SnowmanBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.SNOWMAN_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putString("Expression", this.expression.getSerializedName());

        if (!this.nose.isEmpty())
            tag.put("Nose", this.nose.save(provider));
        if (!this.headItem.isEmpty())
            tag.put("HeadItem", this.headItem.save(provider));
        if (!this.scarf.isEmpty())
            tag.put("Scarf", this.scarf.save(provider));
        if (!this.leftArm.isEmpty())
            tag.put("LeftArm", this.leftArm.save(provider));
        if (!this.rightArm.isEmpty())
            tag.put("RightArm", this.rightArm.save(provider));

        tag.put("Buttons", SnowmanBlockEntity.saveStacks(this.buttons, provider));
        tag.put("Face", SnowmanBlockEntity.saveStacks(this.face, provider));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.nose = SnowmanNose.load(tag, "Nose", provider);
        this.expression = SnowmanExpression.byName(tag.getString("Expression"));
        this.headItem = ItemStack.parseOptional(provider, tag.getCompound("HeadItem"));
        this.scarf = ItemStack.parseOptional(provider, tag.getCompound("Scarf"));
        this.leftArm = ItemStack.parseOptional(provider, tag.getCompound("LeftArm"));
        this.rightArm = ItemStack.parseOptional(provider, tag.getCompound("RightArm"));
        this.setButtons(SnowmanBlockEntity.loadStacks(tag.getList("Buttons", Tag.TAG_COMPOUND), provider));
        this.setFace(SnowmanBlockEntity.loadStacks(tag.getList("Face", Tag.TAG_COMPOUND), provider));
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @NotNull
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    public ItemStack getHeadItem() {
        return this.headItem;
    }

    public void setHeadItem(ItemStack stack) {
        this.headItem = stack.copyWithCount(1);
    }

    public ItemStack getScarf() {
        return this.scarf;
    }

    public void setScarf(ItemStack stack) {
        this.scarf = stack.copyWithCount(1);
    }

    public ItemStack getNose() {
        return this.nose;
    }

    public void setNose(ItemStack stack) {
        this.nose = stack.copyWithCount(1);
    }

    public List<ItemStack> getFace() {
        return List.copyOf(this.face);
    }

    public void setFace(List<ItemStack> face) {
        this.face.clear();

        for (ItemStack coal : face)
            if (!coal.isEmpty() && this.face.size() < MAX_FACE_COAL)
                this.face.add(coal.copyWithCount(1));
    }

    public SnowmanExpression getExpression() {
        return this.expression;
    }

    public void setExpression(SnowmanExpression expression) {
        this.expression = expression;
    }

    public ItemStack getLeftArm() {
        return this.leftArm;
    }

    public void setLeftArm(ItemStack stack) {
        this.leftArm = stack.copyWithCount(1);
    }

    public ItemStack getRightArm() {
        return this.rightArm;
    }

    public void setRightArm(ItemStack stack) {
        this.rightArm = stack.copyWithCount(1);
    }

    public List<ItemStack> getButtons() {
        return List.copyOf(this.buttons);
    }

    public void setButtons(List<ItemStack> buttons) {
        this.buttons.clear();

        for (ItemStack button : buttons)
            if (!button.isEmpty() && this.buttons.size() < MAX_BUTTONS)
                this.buttons.add(button.copyWithCount(1));
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null)
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }

    public void dropContents(Level level, BlockPos pos) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.headItem);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.scarf);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.nose);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.leftArm);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.rightArm);

        for (ItemStack button : this.buttons)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), button);
        for (ItemStack coal : this.face)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), coal);
    }

    private static ListTag saveStacks(List<ItemStack> stacks, HolderLookup.Provider provider) {
        ListTag list = new ListTag();

        for (ItemStack stack : stacks)
            list.add(stack.save(provider));
        return list;
    }

    private static List<ItemStack> loadStacks(ListTag list, HolderLookup.Provider provider) {
        List<ItemStack> stacks = new ArrayList<>();

        for (int i = 0; i < list.size(); i++)
            stacks.add(ItemStack.parseOptional(provider, list.getCompound(i)));
        return stacks;
    }
}