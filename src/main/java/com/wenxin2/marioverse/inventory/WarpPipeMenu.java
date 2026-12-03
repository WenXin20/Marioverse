package com.wenxin2.marioverse.inventory;

import com.mojang.datafixers.util.Pair;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.entities.WarpPipeBlockEntity;
import com.wenxin2.marioverse.inventory.slots.GhostSlot;
import com.wenxin2.marioverse.registries.MenuRegistry;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WarpPipeMenu extends AbstractContainerMenu {
    private static final ResourceLocation EMPTY_COIN_SLOT = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "slot/empty_coin_slot");
    private static final ResourceLocation EMPTY_VOID_SLOT = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "slot/empty_void_slot");
    public static final int PRICE_SLOT_X = 38;
    public static final int PRICE_SLOT_Y = 22;
    public static final int DATA_COUNT = 15;
    public static final int PAYMENTS_TAB = 2;
    public static final int DEPOSIT_SLOT_X = 152;
    public static final int DEPOSIT_SLOT_Y = 8;
    public static final int DEPOSIT_SLOT_SPACING = 18;
    public static final int WARP_PIPE_TAB = 0;
    public static final int WATERWORKS_TAB = 1;
    private final ContainerLevelAccess access;
    private final Slot priceSlot;
    private final List<Slot> depositSlots = new ArrayList<>();
    private final ContainerData data;
    private final BlockPos blockPos;
    @Nullable private final BlockPos destinationPos;
    private final DataSlot canManagePayments = DataSlot.standalone();
    private int configXpPrice;
    private final Player player;

    public WarpPipeMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, new SimpleContainerData(DATA_COUNT), ContainerLevelAccess.NULL,
                buf.readBlockPos(), buf.readOptional(BlockPos.STREAM_CODEC).orElse(null),
                WarpPipeMenu.createDisplayContainer(1),
                WarpPipeMenu.createDisplayContainer(WarpPipeBlockEntity.DEPOSIT_SLOTS), buf.readBoolean());
        this.configXpPrice = buf.readVarInt();

        for (int index = 0; index < DATA_COUNT; index++)
            this.data.set(index, buf.readVarInt());

        this.priceSlot.set(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        for (Slot depositSlot : this.depositSlots)
            depositSlot.set(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
    }

    public WarpPipeMenu(int id, Inventory inventory, ContainerData data, final ContainerLevelAccess levelAccess,
                        BlockPos blockPos, @Nullable BlockPos destinationPos, Container priceContainer,
                        Container depositContainer, boolean canManagePayments) {
        super(MenuRegistry.WARP_PIPE_MENU.get(), id);
        this.access = levelAccess;
        this.blockPos = blockPos;
        this.canManagePayments.set(canManagePayments ? 1 : 0);
        this.data = data;
        this.destinationPos = destinationPos;
        this.player = inventory.player;

        this.addDataSlots(data);
        this.addDataSlot(this.canManagePayments);

        for(int k = 0; k < 3; ++k) {
            for(int i1 = 0; i1 < 9; ++i1) {
                this.addSlot(new Slot(inventory, i1 + k * 9 + 9, 8 + i1 * 18, 84 + k * 18));
            }
        }

        for(int l = 0; l < 9; ++l) {
            this.addSlot(new Slot(inventory, l, 8 + l * 18, 142));
        }

        this.priceSlot = this.addSlot(new GhostSlot(priceContainer, 0, PRICE_SLOT_X, PRICE_SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarpPipeMenu.this.canEditPrice();
            }

            @Override
            public void set(ItemStack stack) {
                this.container.setItem(this.getContainerSlot(), stack);
                this.setChanged();
            }

            @Override
            public boolean isActive() {
                return WarpPipeMenu.this.getMenuType() == WARP_PIPE_TAB && !WarpPipeMenu.this.isClassicLayout();
            }

            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_COIN_SLOT);
            }
        });

        for (int depositSlot = 0; depositSlot < WarpPipeBlockEntity.DEPOSIT_SLOTS; depositSlot++) {
            this.depositSlots.add(this.addSlot(new Slot(depositContainer, depositSlot, DEPOSIT_SLOT_X,
                    DEPOSIT_SLOT_Y + depositSlot * DEPOSIT_SLOT_SPACING) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean isActive() {
                    return WarpPipeMenu.this.getMenuType() == PAYMENTS_TAB;
                }

                @Override
                public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                    return Pair.of(InventoryMenu.BLOCK_ATLAS, WarpPipeMenu.this.isVoidPayments() ? EMPTY_VOID_SLOT : EMPTY_COIN_SLOT);
                }
            }));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        Slot slot = slotId >= 0 ? this.slots.get(slotId) : null;

        if (this.isDepositSlot(slot)) {
            this.clickDepositSlot(slot, clickType, player);
            return;
        }

        if (slot != this.priceSlot) {
            super.clicked(slotId, button, clickType, player);
            return;
        }

        if (!this.canEditPrice() || (clickType != ClickType.PICKUP && clickType != ClickType.QUICK_MOVE))
            return;

        if (!this.access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof WarpPipeBlockEntity pipeBE
                && pipeBE.canManagePayments(player), true))
            return;

        ItemStack stack = button == 1 || clickType == ClickType.QUICK_MOVE ? ItemStack.EMPTY
                : new ItemStack(this.getCarried().getItem(), this.getCarried().getCount());
        this.access.execute((level, pos) -> {
            if (level.getBlockEntity(pos) instanceof WarpPipeBlockEntity pipeBE && !pipeBE.canChangePriceItem(stack))
                player.displayClientMessage(Component.translatable("display.marioverse.warp_price.collect_deposit_first")
                        .withStyle(ChatFormatting.RED), true);
        });
        this.priceSlot.set(stack);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot != this.priceSlot && !this.isDepositSlot(slot) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return slot != this.priceSlot && !this.isDepositSlot(slot) && super.canDragTo(slot);
    }

    public ContainerLevelAccess getAccess() {
        return this.access;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    @Nullable
    public BlockPos getDestinationPos() {
        return this.destinationPos;
    }

    public int getConfigXpPrice() {
        return this.configXpPrice;
    }

    public boolean isClosed() {
        return this.data.get(0) == 1;
    }

    public boolean hasWaterSpout() {
        return this.data.get(1) == 1;
    }

    public boolean hasBubbles() {
        return this.data.get(2) == 1;
    }

    public boolean isWaxed() {
        return this.data.get(3) == 1;
    }

    public int getSpoutHeight() {
        return this.data.get(4);
    }

    public int getBubblesDistance() {
        return this.data.get(5);
    }

    public boolean needsWaterlogging() {
        return this.data.get(6) == 1;
    }

    public boolean requiresWaterSource() {
        return this.data.get(7) == 1;
    }

    public boolean requiresConnection() {
        return this.data.get(8) == 1;
    }

    public boolean isClearPipe() {
        return this.data.get(9) == 1;
    }

    public int getMenuType() {
        int menuType = this.data.get(10);
        if (this.isClassicLayout())
            return WARP_PIPE_TAB;
        return menuType == PAYMENTS_TAB && !this.canAccessPayments() ? WARP_PIPE_TAB : menuType;
    }

    public boolean canManagePayments() {
        return this.canManagePayments.get() == 1;
    }

    public boolean canEditPrice() {
        return this.canManagePayments() && !this.hasConfigPrice();
    }

    public boolean canAccessPayments() {
        return this.canManagePayments() && this.data.get(11) == 0;
    }

    public boolean hasConfigPrice() {
        return this.data.get(12) == 1;
    }

    public boolean arePricesDisabled() {
        return this.data.get(13) == 1;
    }

    public boolean isClassicLayout() {
        return this.data.get(11) == 1 && this.arePricesDisabled();
    }

    public int getMaxStashedLevel() {
        return this.data.get(14);
    }

    public Slot getPriceSlot() {
        return this.priceSlot;
    }

    public boolean isDepositSlot(@Nullable Slot slot) {
        return slot != null && this.depositSlots.contains(slot);
    }

    private void clickDepositSlot(Slot slot, ClickType clickType, Player player) {
        if (clickType != ClickType.PICKUP && clickType != ClickType.QUICK_MOVE)
            return;

        this.access.execute((level, pos) -> {
            if (!(level.getBlockEntity(pos) instanceof WarpPipeBlockEntity pipeBE) || !pipeBE.canAccessPayments(player))
                return;

            int depositSlot = slot.getContainerSlot();
            if (clickType == ClickType.QUICK_MOVE)
                pipeBE.collectDeposits(player);
            else {
                ItemStack carried = this.getCarried();
                if (carried.isEmpty())
                    this.setCarried(pipeBE.takeDeposit(depositSlot, Integer.MAX_VALUE));
                else if (ItemStack.isSameItemSameComponents(carried, pipeBE.getDeposit(depositSlot)))
                    carried.grow(pipeBE.takeDeposit(depositSlot, carried.getMaxStackSize() - carried.getCount()).getCount());
            }
        });
    }

    public boolean isVoidPayments() {
        return this.player.level().getBlockEntity(this.blockPos) instanceof WarpPipeBlockEntity pipeBE && pipeBE.isVoidPayments();
    }

    private static Container createDisplayContainer(int size) {
        return new SimpleContainer(size) {
            @Override
            public int getMaxStackSize(ItemStack stack) {
                return Integer.MAX_VALUE;
            }
        };
    }
}