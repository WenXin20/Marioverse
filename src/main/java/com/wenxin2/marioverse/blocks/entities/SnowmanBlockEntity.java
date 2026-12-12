package com.wenxin2.marioverse.blocks.entities;

import com.wenxin2.marioverse.blocks.states.SnowmanNose;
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
    private SnowmanNose nose = SnowmanNose.NONE;
    private ItemStack face = ItemStack.EMPTY;
    private ItemStack leftArm = ItemStack.EMPTY;
    private ItemStack rightArm = ItemStack.EMPTY;
    private final List<ItemStack> buttons = new ArrayList<>();

    public SnowmanBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityRegistry.SNOWMAN_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putString("Nose", this.nose.getSerializedName());

        if (!this.headItem.isEmpty())
            tag.put("HeadItem", this.headItem.save(provider));
        if (!this.scarf.isEmpty())
            tag.put("Scarf", this.scarf.save(provider));
        if (!this.face.isEmpty())
            tag.put("Face", this.face.save(provider));
        if (!this.leftArm.isEmpty())
            tag.put("LeftArm", this.leftArm.save(provider));
        if (!this.rightArm.isEmpty())
            tag.put("RightArm", this.rightArm.save(provider));

        ListTag buttonList = new ListTag();

        for (ItemStack button : this.buttons)
            buttonList.add(button.save(provider));
        tag.put("Buttons", buttonList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.nose = SnowmanNose.byName(tag.getString("Nose"));
        this.headItem = ItemStack.parseOptional(provider, tag.getCompound("HeadItem"));
        this.scarf = ItemStack.parseOptional(provider, tag.getCompound("Scarf"));
        this.face = ItemStack.parseOptional(provider, tag.getCompound("Face"));
        this.leftArm = ItemStack.parseOptional(provider, tag.getCompound("LeftArm"));
        this.rightArm = ItemStack.parseOptional(provider, tag.getCompound("RightArm"));

        ListTag buttonList = tag.getList("Buttons", Tag.TAG_COMPOUND);
        List<ItemStack> loaded = new ArrayList<>();

        for (int i = 0; i < buttonList.size(); i++)
            loaded.add(ItemStack.parseOptional(provider, buttonList.getCompound(i)));
        this.setButtons(loaded);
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

    public ItemStack getFace() {
        return this.face;
    }

    public void setFace(ItemStack stack) {
        this.face = stack.copyWithCount(1);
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
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(this.nose.getItem()));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.face);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.leftArm);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.rightArm);

        for (ItemStack button : this.buttons)
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), button);
    }
}