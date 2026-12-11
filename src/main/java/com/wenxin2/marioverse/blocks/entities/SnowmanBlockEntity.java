package com.wenxin2.marioverse.blocks.entities;

import com.wenxin2.marioverse.blocks.states.SnowmanNose;
import com.wenxin2.marioverse.registries.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class SnowmanBlockEntity extends BlockEntity {
    public static final int MAX_BUTTONS = 3;
    private ItemStack headItem = ItemStack.EMPTY;
    private ItemStack scarf = ItemStack.EMPTY;
    private SnowmanNose nose = SnowmanNose.NONE;
    private boolean hasFace;
    private boolean hasLeftArm;
    private boolean hasRightArm;
    private int buttons;

    public SnowmanBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.SNOWMAN_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putBoolean("Face", this.hasFace);
        tag.putBoolean("LeftArm", this.hasLeftArm);
        tag.putBoolean("RightArm", this.hasRightArm);
        tag.putInt("Buttons", this.buttons);
        tag.putString("Nose", this.nose.getSerializedName());

        if (!this.headItem.isEmpty())
            tag.put("HeadItem", this.headItem.save(provider));
        if (!this.scarf.isEmpty())
            tag.put("Scarf", this.scarf.save(provider));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.hasFace = tag.getBoolean("Face");
        this.hasLeftArm = tag.getBoolean("LeftArm");
        this.hasRightArm = tag.getBoolean("RightArm");
        this.buttons = Mth.clamp(tag.getInt("Buttons"), 0, MAX_BUTTONS);
        this.nose = SnowmanNose.byName(tag.getString("Nose"));
        this.headItem = ItemStack.parseOptional(provider, tag.getCompound("HeadItem"));
        this.scarf = ItemStack.parseOptional(provider, tag.getCompound("Scarf"));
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

    public SnowmanNose getNose() {
        return this.nose;
    }

    public void setNose(SnowmanNose nose) {
        this.nose = nose;
    }

    public boolean hasFace() {
        return this.hasFace;
    }

    public void setFace(boolean hasFace) {
        this.hasFace = hasFace;
    }

    public boolean hasLeftArm() {
        return this.hasLeftArm;
    }

    public void setLeftArm(boolean hasLeftArm) {
        this.hasLeftArm = hasLeftArm;
    }

    public boolean hasRightArm() {
        return this.hasRightArm;
    }

    public void setRightArm(boolean hasRightArm) {
        this.hasRightArm = hasRightArm;
    }

    public int getButtons() {
        return this.buttons;
    }

    public void setButtons(int buttons) {
        this.buttons = Mth.clamp(buttons, 0, MAX_BUTTONS);
    }

    public void markUpdated() {
        this.setChanged();
        if (this.level != null)
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
    }

    public void copyFrom(SnowmanBlockEntity other, HolderLookup.Provider provider) {
        this.loadCustomOnly(other.saveCustomOnly(provider), provider);
    }

    public void dropContents(Level level, BlockPos pos) {
        int coal = this.buttons + (this.hasFace ? 1 : 0);
        int sticks = (this.hasLeftArm ? 1 : 0) + (this.hasRightArm ? 1 : 0);

        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.headItem);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.scarf);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this.nose.getItem()));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(Items.COAL, coal));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(Items.STICK, sticks));
    }
}