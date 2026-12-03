package com.wenxin2.marioverse.blocks.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wenxin2.marioverse.Marioverse;
import com.wenxin2.marioverse.blocks.entities.WarpPipeBlockEntity;
import com.wenxin2.marioverse.client.BubblesSlider;
import com.wenxin2.marioverse.client.StateImageButton;
import com.wenxin2.marioverse.client.TabButton;
import com.wenxin2.marioverse.client.TexturedSlider;
import com.wenxin2.marioverse.client.WaterSpoutSlider;
import com.wenxin2.marioverse.network.server_bound.data.ConnectedPipesCheckboxPayload;
import com.wenxin2.marioverse.network.server_bound.data.MenuTypePayload;
import com.wenxin2.marioverse.network.server_bound.data.PaymentsPayload;
import com.wenxin2.marioverse.network.server_bound.data.PipePricePayload;
import com.wenxin2.marioverse.network.server_bound.data.TransferOwnerPayload;
import com.wenxin2.marioverse.network.server_bound.data.WaterSourceCheckboxPayload;
import com.wenxin2.marioverse.registries.ConfigRegistry;
import com.wenxin2.marioverse.inventory.WarpPipeMenu;
import com.wenxin2.marioverse.network.PacketHandler;
import com.wenxin2.marioverse.network.server_bound.data.ClosePipeButtonPayload;
import com.wenxin2.marioverse.network.server_bound.data.PipeBubblesSliderPayload;
import com.wenxin2.marioverse.network.server_bound.data.PipeBubblesButtonPayload;
import com.wenxin2.marioverse.network.server_bound.data.RenamePipePayload;
import com.wenxin2.marioverse.network.server_bound.data.WaterSpoutSliderPayload;
import com.wenxin2.marioverse.network.server_bound.data.WaterSpoutButtonPayload;
import com.wenxin2.marioverse.utils.WarpPrice;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

public class WarpPipeScreen extends AbstractContainerScreen<WarpPipeMenu> {
    public static ResourceLocation WARP_PIPE_GUI = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "textures/gui/warp_pipe.png");
    private static final ResourceLocation GENERIC_SLOT = ResourceLocation.withDefaultNamespace("container/slot");
    private static final ResourceLocation TEXT_FIELD = ResourceLocation.withDefaultNamespace("widget/text_field");
    private static final ResourceLocation PAYMENTS_ICON = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/lifetime_payments");
    private static final ResourceLocation XP_BAR_BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation XP_BAR_PROGRESS = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
    private static final ResourceLocation XP_PRICE_ICON = ResourceLocation
            .fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/xp_orb");

    private static final WidgetSprites RENAME_SPRITES = sprites("rename");
    private static final WidgetSprites PIPE_OPEN_SPRITES = sprites("pipe_open");
    private static final WidgetSprites PIPE_CLOSED_SPRITES = sprites("pipe_closed");
    private static final WidgetSprites WATER_SPOUT_OFF_SPRITES = sprites("water_spout_off");
    private static final WidgetSprites WATER_SPOUT_ON_SPRITES = sprites("water_spout_on");
    private static final WidgetSprites BUBBLES_OFF_SPRITES = sprites("bubbles_off");
    private static final WidgetSprites BUBBLES_ON_SPRITES = sprites("bubbles_on");
    private static final WidgetSprites CHECKBOX_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox_selected"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox_highlighted"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox_selected_highlighted"));
    private static final WidgetSprites CHECKBOX_FORCED_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox_selected_forced"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "checkbox_selected_forced"));
    private static final WidgetSprites COLLECT_XP_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/collect_xp"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/collect_xp_empty"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/collect_xp_highlighted"));
    private static final WidgetSprites COLLECT_XP_FULL_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/collect_xp_full"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/collect_xp_full"));
    private static final WidgetSprites TRANSFER_OWNER_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/transfer_owner"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/transfer_owner"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/transfer_owner_highlighted"));
    private static final WidgetSprites ADD_OWNER_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/transfer_owner"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/add_owner_highlighted"));
    private static final WidgetSprites REMOVE_OWNER_SPRITES = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/transfer_owner"),
            ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/remove_owner_highlighted"));

    private static final int GUI_TEXTURE_SIZE = 208;
    private static final int LIFETIME_PANEL_BACKGROUND = 0xF0100010;
    private static final int LIFETIME_PANEL_BORDER_BOTTOM = 0x50287F00;
    private static final int LIFETIME_PANEL_BORDER_TOP = 0x8090F65A;
    private static final int LIFETIME_PANEL_HEIGHT = 21;
    private static final int LIFETIME_PANEL_WIDTH = 106;
    private static final int LIFETIME_PANEL_X = 38;
    private static final int LIFETIME_PANEL_Y = 46;
    private static final int LOCKED_TEXT_COLOR = 0xFF5555;
    private static final int NEARLY_FULL_LEVELS = 5;
    private static final int OWNER_CYCLE_MILLIS = 2000;
    private static final int OWNER_HEAD_SIZE = 12;
    private static final int SLIDER_SYNC_DELAY = 10;
    private static final int TAB_SPACING = 27;
    private static final int TAB_X_OFFSET = -30;
    private static final int TAB_Y_OFFSET = 3;
    private static final int TRANSFER_BOX_WIDTH = 126;
    private static final int VANILLA_XP_BAR_WIDTH = 182;
    private static final int XP_BAR_END_WIDTH = 2;
    private static final int XP_BAR_FULL_COLOR = 0xFF5555;
    private static final int XP_BAR_HEIGHT = 5;
    private static final int XP_BAR_LEVEL_COLOR = 0x80FF20;
    private static final int XP_BAR_NEARLY_FULL_COLOR = 0xFFFF55;
    private static final int XP_BAR_WIDTH = 114;
    private static final int XP_BAR_X = 34;
    private static final int XP_BAR_Y = 28;
    private static final int XP_PRICE_SLIDER_MAX = 30;

    Button allowAutomationCheckbox;
    Button bubblesButton;
    Button closeButton;
    Button collectXpButton;
    Button connectionCheckbox;
    Button renameButton;
    Button transferButton;
    Button voidPaymentsCheckbox;
    Button waterSourceCheckbox;
    Button waterSpoutButton;
    EditBox renameBox;
    EditBox transferBox;
    EditBox xpPriceBox;
    Inventory inventory;
    SkullModelBase ownerHeadModel;
    TabButton paymentsTab;
    TabButton warpPipeTab;
    TabButton waterworksTab;
    TexturedSlider itemPriceSlider;
    TexturedSlider xpPriceSlider;

    public ExtendedSlider waterSpoutSlider;
    public ExtendedSlider bubblesSlider;
    private String pipeName = "";
    private boolean confirmLifetimeReset;
    private boolean confirmOwnerHeadReset;
    private boolean isDraggingOwnerHead;
    private double ownerHeadDragX;
    private double ownerHeadDragY;
    private int lastBubblesDistance;
    private int lastPriceItemCount;
    private int lastMenuType = -1;
    private int lastSpoutHeight;
    private int lastXpPrice;
    private int ownerAction;
    private int ownerHeadX;
    private int ownerHeadY;
    private int sliderSyncDelay;

    public WarpPipeScreen(WarpPipeMenu container, Inventory inventory, Component name) {
        super(container, inventory, name);
        this.inventory = inventory;
    }

    @Override
    public void renderLabels(GuiGraphics graphics, int x, int y) {
        Component title = switch (this.menu.getMenuType()) {
            case WarpPipeMenu.WATERWORKS_TAB -> Component.translatable("menu.marioverse.warp_pipe.waterworks");
            case WarpPipeMenu.PAYMENTS_TAB -> Component.translatable("menu.marioverse.warp_pipe.payments");
            // Warp Pipe "Name"
            default -> this.pipeName.isEmpty() ? this.title : Component.literal(this.pipeName);
        };

        if (!this.renameBox.visible && !this.transferBox.visible)
            graphics.drawString(this.font, title, this.titleLabelX, this.titleLabelY, 4210752, false);
        // Inventory
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, WARP_PIPE_GUI);

        // Blit format: Texture location, gui x pos, gui y position, texture x pos, texture y pos, texture width, texture height
        final int x = (this.width - this.imageWidth) / 2;
        final int y = (this.height - this.imageHeight) / 2;
        graphics.blit(WARP_PIPE_GUI, x, y, 0, 0, this.imageWidth, this.imageHeight, GUI_TEXTURE_SIZE, GUI_TEXTURE_SIZE);

        if (this.menu.getMenuType() == WarpPipeMenu.WARP_PIPE_TAB && !this.menu.isClassicLayout()) {
            graphics.blitSprite(GENERIC_SLOT, x + WarpPipeMenu.PRICE_SLOT_X - 1, y + WarpPipeMenu.PRICE_SLOT_Y - 1, 18, 18);
            graphics.blitSprite(TEXT_FIELD, x + 37, y + 51, 18, 12);
            graphics.blitSprite(XP_PRICE_ICON, x + 156, y + 51, 12, 12);
        }

        if (this.menu.getMenuType() == WarpPipeMenu.PAYMENTS_TAB) {
            for (int slot = 0; slot < WarpPipeBlockEntity.DEPOSIT_SLOTS; slot++)
                graphics.blitSprite(GENERIC_SLOT, x + WarpPipeMenu.DEPOSIT_SLOT_X - 1,
                        y + WarpPipeMenu.DEPOSIT_SLOT_Y + slot * WarpPipeMenu.DEPOSIT_SLOT_SPACING - 1, 18, 18);
            this.renderOwnerHead(graphics, mouseX, mouseY);
            this.renderStashedXpBar(graphics, x, y);
            this.renderLifetimePanel(graphics, x, y);
        }

        if (this.renameBox.visible && !this.isWaxLocked(ConfigRegistry.WAX_DISABLES_RENAMING.get()))
            graphics.blit(WARP_PIPE_GUI, x + 7, y + 4, 0, 167, 162, 12, GUI_TEXTURE_SIZE, GUI_TEXTURE_SIZE);

        if (this.xpPriceBox.visible)
            graphics.blit(WARP_PIPE_GUI, x + 33, y + 51, 0, 180, 26, 12, GUI_TEXTURE_SIZE, GUI_TEXTURE_SIZE);

        if (this.transferBox.visible) {
            graphics.blit(WARP_PIPE_GUI, x + 7, y + 4, 0, 167, TRANSFER_BOX_WIDTH, 12, GUI_TEXTURE_SIZE, GUI_TEXTURE_SIZE);
            graphics.blit(WARP_PIPE_GUI, x + 7 + TRANSFER_BOX_WIDTH, y + 4, 160, 167, 2, 12, GUI_TEXTURE_SIZE, GUI_TEXTURE_SIZE);
        }
    }

    @Override
    public void init() {
        super.init();
        final int x = (this.width - this.imageWidth) / 2;
        final int y = (this.height - this.imageHeight) / 2;

        this.ownerHeadModel = new SkullModel(this.minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER_HEAD));

        this.ownerHeadX = ConfigRegistry.WARP_PIPE_OWNER_HEAD_X.get();
        this.ownerHeadY = ConfigRegistry.WARP_PIPE_OWNER_HEAD_Y.get();

        this.renameBox = new EditBox(this.font, x + 8, y + 6, 160, 12,
                Component.translatable("menu.marioverse.warp_pipe.rename_box.narrate"));
        this.renameBox.setTooltip(Tooltip.create(Component.translatable("menu.marioverse.warp_pipe.rename_box.tooltip")));
        this.renameBox.setValue(this.renameBox.getValue());
        this.renameBox.setBordered(false);
        this.renameBox.setVisible(false);
        this.renameBox.setMaxLength(27);
        this.addRenderableWidget(this.renameBox);

        this.renameButton = this.addRenderableWidget(new StateImageButton(x + 7, y + 18, 24, 24,
                RENAME_SPRITES, () -> !this.isWaxLocked(ConfigRegistry.WAX_DISABLES_RENAMING.get()),
                button -> this.renameButtonOnPress(), Component.translatable("menu.marioverse.warp_pipe.rename_button.narrate")));

        this.closeButton = this.addRenderableWidget(new StateImageButton(x + 7, y + 45, 24, 24,
                () -> this.menu.isClosed() ? PIPE_CLOSED_SPRITES : PIPE_OPEN_SPRITES,
                () -> !this.isLocked(ConfigRegistry.CREATIVE_CLOSE_PIPES.get(), ConfigRegistry.WAX_DISABLES_CLOSING.get()),
                button -> this.closeButtonOnPress(), Component.translatable("menu.marioverse.warp_pipe.close_button.narrate")));

        final boolean isClassicLayout = this.menu.isClassicLayout();
        final int waterworksButtonX = isClassicLayout ? 34 : 7;
        final int waterworksSliderX = isClassicLayout ? 61 : 37;
        final int waterworksSliderWidth = isClassicLayout ? 90 : 114;

        this.waterSpoutButton = this.addRenderableWidget(new StateImageButton(x + waterworksButtonX, y + 18, 24, 24,
                () -> this.menu.hasWaterSpout() ? WATER_SPOUT_ON_SPRITES : WATER_SPOUT_OFF_SPRITES,
                () -> !this.isLocked(ConfigRegistry.CREATIVE_WATER_SPOUT.get(), ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()),
                button -> this.waterSpoutButtonOnPress(), Component.translatable("menu.marioverse.warp_pipe.water_spout_button.narrate")));

        this.lastSpoutHeight = this.menu.getSpoutHeight();
        final Component height = Component.translatable("menu.marioverse.warp_pipe.water_spout_slider.height");
        this.waterSpoutSlider = this.addRenderableWidget(new WaterSpoutSlider(x + waterworksSliderX, y + 21, waterworksSliderWidth, 18,
                height, Component.literal(""), 0D, 16D, this.lastSpoutHeight, 1D, 0, true, this.menu::isWaxed));

        this.bubblesButton = this.addRenderableWidget(new StateImageButton(x + waterworksButtonX, y + 45, 24, 24,
                () -> this.menu.hasBubbles() ? BUBBLES_ON_SPRITES : BUBBLES_OFF_SPRITES,
                () -> !this.isLocked(ConfigRegistry.CREATIVE_BUBBLES.get(), ConfigRegistry.WAX_DISABLES_BUBBLES.get()),
                button -> this.bubblesButtonOnPress(), Component.translatable("menu.marioverse.warp_pipe.bubbles_button.narrate")));

        this.lastBubblesDistance = this.menu.getBubblesDistance();
        final Component distance = Component.translatable("menu.marioverse.warp_pipe.bubbles_slider.distance");
        this.bubblesSlider = this.addRenderableWidget(new BubblesSlider(x + waterworksSliderX, y + 48, waterworksSliderWidth, 18,
                distance, Component.literal(""), 0D, 16D, this.lastBubblesDistance, 1D, 0, true, this.menu::isWaxed));

        this.waterSourceCheckbox = this.addRenderableWidget(new StateImageButton(x + 157, y + 26, 10, 8,
                () -> this.menu.isWaxed() || ConfigRegistry.WATER_SPOUTS_REQUIRE_WATER.get() ? CHECKBOX_FORCED_SPRITES : CHECKBOX_SPRITES,
                () -> !this.menu.requiresWaterSource() && !this.isWaterSourceForced(),
                button -> this.waterSourceCheckboxOnPress(), Component.translatable("menu.marioverse.warp_pipe.water_source_checkbox.tooltip")));
        this.waterSourceCheckbox.active = !this.isWaterSourceForced();

        this.connectionCheckbox = this.addRenderableWidget(new StateImageButton(x + 157, y + (isClassicLayout ? 53 : 26), 10, 8,
                () -> this.menu.isWaxed() || this.isConnectionForced() ? CHECKBOX_FORCED_SPRITES : CHECKBOX_SPRITES,
                () -> !this.menu.requiresConnection() && !this.isConnectionForced(),
                button -> this.connectionCheckboxOnPress(), Component.translatable("menu.marioverse.warp_pipe.connection_checkbox.tooltip")));
        this.connectionCheckbox.active = !this.isConnectionForced();

        this.lastPriceItemCount = this.getPriceItemCount();
        this.itemPriceSlider = this.addRenderableWidget(new TexturedSlider(x + 61, y + 21, 90, 18,
                Component.translatable("menu.marioverse.warp_pipe.item_price_slider"), Component.empty(),
                0D, WarpPipeBlockEntity.MAX_PRICE_ITEM_COUNT, this.lastPriceItemCount, 1D, 0, true) {
            @Override
            public boolean isLocked() {
                return !WarpPipeScreen.this.menu.canEditPrice();
            }

            @NotNull
            @Override
            public String getValueString() {
                return WarpPipeScreen.this.menu.hasConfigPrice() ? String.valueOf(WarpPipeScreen.this.getPriceItemCount()) : super.getValueString();
            }
        });

        this.lastXpPrice = this.getXpPrice();
        this.xpPriceBox = new EditBox(this.font, x + 34, y + 53, 24, 12,
                Component.translatable("menu.marioverse.warp_pipe.xp_price_box.narrate"));
        this.xpPriceBox.setBordered(false);
        this.xpPriceBox.setVisible(false);
        this.xpPriceBox.setMaxLength(6);
        this.xpPriceBox.setTextColorUneditable(LOCKED_TEXT_COLOR);
        this.xpPriceBox.setFilter(value -> value.chars().allMatch(Character::isDigit));
        this.xpPriceBox.setValue(String.valueOf(this.lastXpPrice));
        this.xpPriceBox.setResponder(this::xpPriceBoxOnChange);
        this.addRenderableWidget(this.xpPriceBox);

        this.xpPriceSlider = this.addRenderableWidget(new TexturedSlider(x + 61, y + 48, 90, 18,
                Component.translatable("menu.marioverse.warp_pipe.xp_price_slider"), Component.empty(), 0D,
                XP_PRICE_SLIDER_MAX, Math.min(WarpPrice.getLevelForExperience(this.lastXpPrice), XP_PRICE_SLIDER_MAX),
                1D, 0, true) {
            @Override
            public boolean isLocked() {
                return !WarpPipeScreen.this.menu.canEditPrice();
            }

            @NotNull
            @Override
            public String getValueString() {
                String xpPrice = WarpPipeScreen.this.xpPriceBox.getValue();
                return String.valueOf(xpPrice.isEmpty() ? 0 : WarpPrice.getLevelForExperience(Integer.parseInt(xpPrice)));
            }

            @Override
            protected void applyValue() {
                if (!WarpPipeScreen.this.xpPriceBox.isFocused())
                    WarpPipeScreen.this.xpPriceBox.setValue(String.valueOf(WarpPrice.getExperienceForLevel(this.getValueInt())));
            }
        });

        this.voidPaymentsCheckbox = this.addRenderableWidget(new StateImageButton(x + 137, y + 7, 10, 8, CHECKBOX_SPRITES,
                () -> !this.isVoidPayments(), button -> this.sendPayments(PaymentsPayload.TOGGLE_VOID),
                Component.translatable("menu.marioverse.warp_pipe.void_payments_checkbox.narrate")));
        this.voidPaymentsCheckbox.setTooltip(Tooltip.create(Component.translatable("menu.marioverse.warp_pipe.void_payments_checkbox.tooltip")));

        this.allowAutomationCheckbox = this.addRenderableWidget(new StateImageButton(x + 137, y + 17, 10, 8, CHECKBOX_SPRITES,
                () -> !this.isAllowAutomation(), button -> this.sendPayments(PaymentsPayload.TOGGLE_AUTOMATION),
                Component.translatable("menu.marioverse.warp_pipe.allow_automation_checkbox.narrate")));
        this.allowAutomationCheckbox.setTooltip(Tooltip.create(Component.translatable("menu.marioverse.warp_pipe.allow_automation_checkbox.tooltip")));

        this.collectXpButton = this.addRenderableWidget(new StateImageButton(x + 7, y + 18, 24, 24,
                () -> this.isStashedXpFull() ? COLLECT_XP_FULL_SPRITES : COLLECT_XP_SPRITES,
                () -> this.getStashedXp() > 0, button -> this.sendPayments(!Screen.hasShiftDown()
                    ? PaymentsPayload.COLLECT_XP : Screen.hasControlDown()
                    ? PaymentsPayload.COLLECT_XP_LEVEL : PaymentsPayload.COLLECT_XP_TEN_LEVELS),
                Component.translatable("menu.marioverse.warp_pipe.collect_xp_button.narrate")));

        this.transferBox = new EditBox(this.font, x + 8, y + 6, TRANSFER_BOX_WIDTH, 12,
                Component.translatable("menu.marioverse.warp_pipe.transfer_box.narrate"));
        this.transferBox.setHint(Component.translatable("menu.marioverse.warp_pipe.transfer_box.hint").withStyle(ChatFormatting.GRAY));
        this.transferBox.setBordered(false);
        this.transferBox.setVisible(false);
        this.transferBox.setMaxLength(16);
        this.addRenderableWidget(this.transferBox);

        this.transferButton = this.addRenderableWidget(new StateImageButton(x + 7, y + 45, 24, 24,
                this::getOwnerActionSprites, () -> true, button -> this.transferButtonOnPress(),
                Component.translatable("menu.marioverse.warp_pipe.transfer_button.narrate")));

        this.warpPipeTab = this.addTab(WarpPipeMenu.WARP_PIPE_TAB, "warp_pipe");
        this.waterworksTab = this.addTab(WarpPipeMenu.WATERWORKS_TAB, "waterworks");
        this.paymentsTab = this.addTab(WarpPipeMenu.PAYMENTS_TAB, "payments");

        this.lastMenuType = -1;
        this.containerTick();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.sliderSyncDelay > 0)
            this.sliderSyncDelay--;

        if (this.menu.getSpoutHeight() != this.lastSpoutHeight) {
            this.lastSpoutHeight = this.menu.getSpoutHeight();
            if (this.sliderSyncDelay == 0)
                this.waterSpoutSlider.setValue(this.lastSpoutHeight);
        }

        if (this.menu.getBubblesDistance() != this.lastBubblesDistance) {
            this.lastBubblesDistance = this.menu.getBubblesDistance();
            if (this.sliderSyncDelay == 0)
                this.bubblesSlider.setValue(this.lastBubblesDistance);
        }

        int priceItemCount = this.getPriceItemCount();
        if (priceItemCount != this.lastPriceItemCount) {
            this.lastPriceItemCount = priceItemCount;
            if (this.sliderSyncDelay == 0)
                this.itemPriceSlider.setValue(priceItemCount);
        }

        int xpPrice = this.getXpPrice();
        if (xpPrice != this.lastXpPrice) {
            this.lastXpPrice = xpPrice;
            if (this.sliderSyncDelay == 0 && !this.xpPriceBox.isFocused()) {
                this.xpPriceSlider.setValue(Math.min(WarpPrice.getLevelForExperience(xpPrice), XP_PRICE_SLIDER_MAX));
                this.xpPriceBox.setValue(String.valueOf(xpPrice));
            }
        }
        this.xpPriceBox.setEditable(this.menu.canEditPrice());
        this.collectXpButton.active = this.getStashedXp() > 0;
        this.collectXpButton.setTooltip(Tooltip.create(Component.translatable(this.isStashedXpFull()
                ? "menu.marioverse.warp_pipe.collect_xp_button_full.tooltip"
                : "menu.marioverse.warp_pipe.collect_xp_button.tooltip")));
        this.itemPriceSlider.setTooltip(this.getPriceTooltip("menu.marioverse.warp_pipe.item_price_slider"));
        this.xpPriceBox.setTooltip(this.getPriceTooltip("menu.marioverse.warp_pipe.xp_price_box"));
        this.xpPriceSlider.setTooltip(this.getPriceTooltip("menu.marioverse.warp_pipe.xp_price_slider"));

        this.transferBox.setTooltip(Tooltip.create(Component.translatable(
                this.getOwnerActionKey("menu.marioverse.warp_pipe.transfer_box") + ".tooltip")));
        this.transferButton.setMessage(Component.translatable(
                this.getOwnerActionKey("menu.marioverse.warp_pipe.transfer_button") + ".narrate"));
        this.transferButton.setTooltip(Tooltip.create(Component.translatable(
                this.getOwnerActionKey("menu.marioverse.warp_pipe.transfer_button") + ".tooltip")));
    }

    @Override
    public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTicks) {
        this.updateTabWidgets();
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderSlot(GuiGraphics graphics, Slot slot) {
        if (slot != this.menu.getPriceSlot() || this.getPriceItemCount() > 0 || !slot.hasItem()) {
            super.renderSlot(graphics, slot);
            return;
        }

        ItemStack stack = slot.getItem();
        graphics.renderItem(stack, slot.x, slot.y);
        graphics.renderItemDecorations(this.font, stack, slot.x, slot.y, "0");
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Component tooltip;
        Player player = this.inventory.player;

        if (this.menu.isDepositSlot(this.hoveredSlot) && this.menu.getCarried().isEmpty())
            this.renderDepositSlotTooltip(graphics, this.hoveredSlot.getItem(), mouseX, mouseY);
        else super.renderTooltip(graphics, mouseX, mouseY);

        if (this.menu.getMenuType() == WarpPipeMenu.PAYMENTS_TAB
                && this.isHovering(XP_BAR_X, XP_BAR_Y - 2, XP_BAR_WIDTH, 13, mouseX, mouseY))
            this.renderStashedXpTooltip(graphics, mouseX, mouseY);

        if (this.isHoveringLifetimePanel(mouseX, mouseY))
            this.renderLifetimeTooltip(graphics, mouseX, mouseY);
        else this.confirmLifetimeReset = false;

        if (this.isDraggingOwnerHead || !this.isHoveringOwnerHead(mouseX, mouseY) || !this.canResetOwnerHead())
            this.confirmOwnerHeadReset = false;
        if (!this.isDraggingOwnerHead && this.menu.getCarried().isEmpty() && this.isHoveringOwnerHead(mouseX, mouseY))
            this.renderOwnerHeadTooltip(graphics, mouseX, mouseY);

        if (this.hoveredSlot == this.menu.getPriceSlot() && this.hoveredSlot != null && !this.hoveredSlot.hasItem())
            graphics.renderTooltip(this.font, this.font.split(Component
                    .translatable(this.menu.arePricesDisabled() ? "menu.marioverse.warp_pipe.item_price_slot_disabled.tooltip"
                            : "menu.marioverse.warp_pipe.item_price_slot.tooltip"), 200), mouseX, mouseY);

        if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_RENAMING.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.rename_button_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.rename_button.tooltip");
        this.renameButton.setTooltip(Tooltip.create(tooltip));

        if (this.menu.isClosed()) {
            if (!player.isCreative() && ConfigRegistry.CREATIVE_CLOSE_PIPES.get())
                tooltip = Component.translatable("menu.marioverse.warp_pipe.open_button_creative.tooltip");
            else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_CLOSING.get()))
                tooltip = Component.translatable("menu.marioverse.warp_pipe.open_button_waxed.tooltip");
            else tooltip = Component.translatable("menu.marioverse.warp_pipe.open_button.tooltip");
        } else if (!player.isCreative() && ConfigRegistry.CREATIVE_CLOSE_PIPES.get())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.close_button_creative.tooltip");
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_CLOSING.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.close_button_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.close_button.tooltip");
        this.closeButton.setTooltip(Tooltip.create(tooltip));

        if (this.menu.hasWaterSpout()) {
            if (!player.isCreative() && ConfigRegistry.CREATIVE_WATER_SPOUT.get())
                tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_off_button_creative.tooltip");
            else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()))
                tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_off_button_waxed.tooltip");
            else tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_off_button.tooltip");
        } else if (!player.isCreative() && ConfigRegistry.CREATIVE_WATER_SPOUT.get())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_on_button_creative.tooltip");
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_on_button_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_on_button.tooltip");
        this.waterSpoutButton.setTooltip(Tooltip.create(tooltip));

        if (!player.isCreative() && ConfigRegistry.CREATIVE_WATER_SPOUT.get())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_slider_creative.tooltip");
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_slider_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.water_spout_slider.tooltip");
        this.waterSpoutSlider.setTooltip(Tooltip.create(tooltip));

        if (this.menu.hasBubbles()) {
            if (!player.isCreative() && ConfigRegistry.CREATIVE_BUBBLES.get())
                tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_off_button_creative.tooltip");
            else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_BUBBLES.get()))
                tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_off_button_waxed.tooltip");
            else tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_off_button.tooltip");
        } else if (!player.isCreative() && ConfigRegistry.CREATIVE_BUBBLES.get())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_on_button_creative.tooltip");
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_BUBBLES.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_on_button_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_on_button.tooltip");
        this.bubblesButton.setTooltip(Tooltip.create(tooltip));

        if (!player.isCreative() && ConfigRegistry.CREATIVE_BUBBLES.get())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_slider_creative.tooltip");
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_BUBBLES.get()))
            tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_slider_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.bubbles_slider.tooltip");
        this.bubblesSlider.setTooltip(Tooltip.create(tooltip));

        if (this.menu.isClearPipe())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_source_checkbox_clear.tooltip");
        else if (this.isWaterSourceForced())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_source_checkbox_config.tooltip");
        else if (this.menu.isWaxed())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.water_source_checkbox_waxed.tooltip");
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.water_source_checkbox.tooltip");
        this.waterSourceCheckbox.setTooltip(Tooltip.create(tooltip));

        if (this.isConnectionForced())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.connection_checkbox_config.tooltip",
                    this.getDestinationText());
        else if (this.menu.isWaxed())
            tooltip = Component.translatable("menu.marioverse.warp_pipe.connection_checkbox_waxed.tooltip",
                    this.getDestinationText());
        else tooltip = Component.translatable("menu.marioverse.warp_pipe.connection_checkbox.tooltip",
                    this.getDestinationText());
        this.connectionCheckbox.setTooltip(Tooltip.create(tooltip));
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.isDraggingOwnerHead && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.isDraggingOwnerHead = false;
            this.saveOwnerHeadPosition();
            return true;
        }
        if (waterSpoutSlider.isFocused())
            this.waterSpoutSliderOnPress();
        if (bubblesSlider.isFocused())
            this.bubblesSliderOnPress();
        if (this.itemPriceSlider.isFocused() && !this.itemPriceSlider.isLocked())
            this.sendPipePrice(PipePricePayload.ITEM_COUNT, this.itemPriceSlider.getValueInt());
        if (this.xpPriceSlider.isFocused() && !this.xpPriceSlider.isLocked())
            this.sendPipePrice(PipePricePayload.XP_PRICE, WarpPrice.getExperienceForLevel(this.xpPriceSlider.getValueInt()));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.isDraggingOwnerHead && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            this.dragOwnerHead(mouseX, mouseY);
            return true;
        }

        if (this.isDragging() && button == GLFW.GLFW_MOUSE_BUTTON_LEFT && this.getFocused() instanceof ExtendedSlider slider) {
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;
            return slider.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0 && this.menu.isDepositSlot(this.hoveredSlot) && this.hoveredSlot.hasItem()) {
            this.sendPayments(PaymentsPayload.TAKE_ONE + this.hoveredSlot.getContainerSlot());
            return true;
        }

        if (this.waterSpoutSlider.isMouseOver(mouseX, mouseY)
                && this.waterSpoutSlider.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;
            this.waterSpoutSliderOnPress();
            return true;
        }

        if (this.bubblesSlider.isMouseOver(mouseX, mouseY)
                && this.bubblesSlider.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;
            this.bubblesSliderOnPress();
            return true;
        }

        if (this.itemPriceSlider.isMouseOver(mouseX, mouseY)
                && this.itemPriceSlider.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;
            this.sendPipePrice(PipePricePayload.ITEM_COUNT, this.itemPriceSlider.getValueInt());
            return true;
        }

        if (this.xpPriceSlider.isMouseOver(mouseX, mouseY)
                && this.xpPriceSlider.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;
            this.sendPipePrice(PipePricePayload.XP_PRICE, WarpPrice.getExperienceForLevel(this.xpPriceSlider.getValueInt()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.menu.getCarried().isEmpty() && this.isHoveringOwnerHead(mouseX, mouseY)) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                this.startOwnerHeadDrag(mouseX, mouseY);
                return true;
            }

            if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && Screen.hasShiftDown() && this.canResetOwnerHead()) {
                if (this.confirmOwnerHeadReset)
                    this.resetOwnerHead();
                this.confirmOwnerHeadReset = !this.confirmOwnerHeadReset;
                this.playClickSound();
                return true;
            }
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && Screen.hasShiftDown()
                && this.isHoveringLifetimePanel(mouseX, mouseY) && this.canResetLifetime()) {
            if (this.confirmLifetimeReset)
                this.sendPayments(PaymentsPayload.RESET_LIFETIME);
            this.confirmLifetimeReset = !this.confirmLifetimeReset;
            this.playClickSound();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(final int keyCode, final int b, final int c) {
        if ((keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT)
                && this.getFocused() instanceof TexturedSlider slider && slider.visible) {
            if (slider.isLocked())
                return true;

            slider.keyPressed(keyCode, b, c);
            this.sliderSyncDelay = SLIDER_SYNC_DELAY;

            if (slider == this.itemPriceSlider)
                this.sendPipePrice(PipePricePayload.ITEM_COUNT, slider.getValueInt());
            else if (slider == this.xpPriceSlider)
                this.sendPipePrice(PipePricePayload.XP_PRICE, WarpPrice.getExperienceForLevel(slider.getValueInt()));
            else if (slider == this.waterSpoutSlider)
                this.waterSpoutSliderOnPress();
            else if (slider == this.bubblesSlider)
                this.bubblesSliderOnPress();
            return true;
        }

        if (waterSpoutSlider.isFocused() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            waterSpoutSliderOnPress();
            return false;
        }

        if (bubblesSlider.isFocused() && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            bubblesSliderOnPress();
            return false;
        }

        if (this.renameBox.isFocused() && (keyCode == GLFW.GLFW_KEY_ESCAPE
                || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                final String pipeRename = this.renameBox.getValue();
                if (!pipeRename.equals(this.pipeName) && this.renameBox.isVisible() && !this.renameBox.getValue().equals("")) {
                    PacketHandler.sendToServer(new RenamePipePayload(this.menu.containerId, this.renameBox.getValue()));
                    this.pipeName = pipeRename;
                }

                if (this.renameBox.visible) {
                    this.renameBox.setVisible(false);
                }
            }
            this.renameBox.setFocused(false);
            return false;
        }

        if (this.transferBox.isFocused() && (keyCode == GLFW.GLFW_KEY_ESCAPE
                || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)) {
            if (keyCode != GLFW.GLFW_KEY_ESCAPE)
                this.transferButtonOnPress();
            this.transferBox.setFocused(false);
            return false;
        }

        if (this.xpPriceBox.canConsumeInput()) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
                this.setFocused(null);
            else this.xpPriceBox.keyPressed(keyCode, b, c);
            return true;
        }

        if (this.renameBox.canConsumeInput()) {
            this.renameBox.keyPressed(keyCode, b, c);
            return true;
        }

        if (this.transferBox.canConsumeInput()) {
            this.transferBox.keyPressed(keyCode, b, c);
            return true;
        }

        return super.keyPressed(keyCode, b, c);
    }

    public void renameButtonOnPress() {
        Player player = this.inventory.player;
        final String pipeRename = this.renameBox.getValue();
        boolean waxLocked = this.isWaxLocked(ConfigRegistry.WAX_DISABLES_RENAMING.get());

        if (waxLocked)
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else if (!pipeRename.equals(this.pipeName) && this.renameBox.visible && this.renameBox.isFocused()) {
            PacketHandler.sendToServer(new RenamePipePayload(this.menu.containerId, this.renameBox.getValue()));
            this.pipeName = pipeRename;
        }

        if (!waxLocked)
            this.renameBox.setVisible(!this.renameBox.visible);
    }

    public void transferButtonOnPress() {
        this.ownerAction = this.getOwnerAction();
        String playerName = this.transferBox.getValue().trim();
        if (this.transferBox.visible && !playerName.isEmpty())
            PacketHandler.sendToServer(new TransferOwnerPayload(this.menu.containerId, this.ownerAction, playerName));

        this.transferBox.setValue("");
        this.transferBox.setVisible(!this.transferBox.visible);
    }

    public void closeButtonOnPress() {
        Player player = this.inventory.player;

        if (!player.isCreative() && ConfigRegistry.CREATIVE_CLOSE_PIPES.get())
            player.displayClientMessage(Component.translatable("display.marioverse.close_pipes.requires_creative").withStyle(ChatFormatting.RED), true);
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_CLOSING.get()))
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else PacketHandler.sendToServer(new ClosePipeButtonPayload(this.menu.containerId, Boolean.TRUE));
    }

    public void bubblesButtonOnPress() {
        Player player = this.inventory.player;

        if (!player.isCreative() && ConfigRegistry.CREATIVE_BUBBLES.get())
            player.displayClientMessage(Component.translatable("display.marioverse.pipe_bubbles.requires_creative").withStyle(ChatFormatting.RED), true);
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_BUBBLES.get()))
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else PacketHandler.sendToServer(new PipeBubblesButtonPayload(this.menu.containerId, Boolean.TRUE));
    }

    public void bubblesSliderOnPress() {
        Player player = this.inventory.player;

        if (!player.isCreative() && ConfigRegistry.CREATIVE_BUBBLES.get())
            player.displayClientMessage(Component.translatable("display.marioverse.pipe_bubbles.requires_creative").withStyle(ChatFormatting.RED), true);
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_BUBBLES.get()))
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else {
            int bubblesDistance = bubblesSlider.getValueInt();
            PacketHandler.sendToServer(new PipeBubblesSliderPayload(this.menu.containerId, bubblesDistance));
        }
    }

    public void waterSpoutButtonOnPress() {
        Player player = this.inventory.player;

        if (!player.isCreative() && ConfigRegistry.CREATIVE_WATER_SPOUT.get())
            player.displayClientMessage(Component.translatable("display.marioverse.water_spouts.requires_creative").withStyle(ChatFormatting.RED), true);
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()))
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else PacketHandler.sendToServer(new WaterSpoutButtonPayload(this.menu.containerId, Boolean.TRUE));

        if (!ConfigRegistry.CREATIVE_WATER_SPOUT.get() || ConfigRegistry.CREATIVE_WATER_SPOUT.get() && !player.isCreative()) {
            if (this.menu.hasWaterSpout() && this.menu.needsWaterlogging())
                player.displayClientMessage(Component.translatable("display.marioverse.water_spouts.requires_waterlogging").withStyle(ChatFormatting.RED), true);
        }
    }

    public void waterSpoutSliderOnPress() {
        Player player = this.inventory.player;

        if (!player.isCreative() && ConfigRegistry.CREATIVE_WATER_SPOUT.get())
            player.displayClientMessage(Component.translatable("display.marioverse.water_spouts.requires_creative").withStyle(ChatFormatting.RED), true);
        else if (this.isWaxLocked(ConfigRegistry.WAX_DISABLES_WATER_SPOUTS.get()))
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else {
            int spoutHeight = waterSpoutSlider.getValueInt();
            PacketHandler.sendToServer(new WaterSpoutSliderPayload(this.menu.containerId, spoutHeight));
        }
    }

    public void waterSourceCheckboxOnPress() {
        Player player = this.inventory.player;

        if (this.menu.isWaxed())
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else PacketHandler.sendToServer(new WaterSourceCheckboxPayload(this.menu.containerId, !this.menu.requiresWaterSource()));
    }

    public void connectionCheckboxOnPress() {
        Player player = this.inventory.player;

        if (this.menu.isWaxed())
            player.displayClientMessage(Component.translatable("display.marioverse.rename_pipes.pipe_waxed").withStyle(ChatFormatting.RED), true);
        else PacketHandler.sendToServer(new ConnectedPipesCheckboxPayload(this.menu.containerId, !this.menu.requiresConnection()));
    }

    private boolean isWaterSourceForced() {
        return this.menu.isClearPipe() || ConfigRegistry.WATER_SPOUTS_REQUIRE_WATER.get();
    }

    private boolean isConnectionForced() {
        return this.menu.isClearPipe() ? ConfigRegistry.REQUIRE_CONNECTED_CLEAR_PIPES.get() : ConfigRegistry.REQUIRE_CONNECTED_PIPES.get();
    }

    private boolean isWaxLocked(boolean waxDisables) {
        return waxDisables && this.menu.isWaxed();
    }

    private boolean isLocked(boolean creativeOnly, boolean waxDisables) {
        return (creativeOnly && !this.inventory.player.isCreative()) || this.isWaxLocked(waxDisables);
    }

    private static WidgetSprites sprites(String name) {
        return new WidgetSprites(
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/" + name),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/" + name + "_disabled"),
                ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/" + name + "_highlighted"));
    }

    private TabButton addTab(int tab, String name) {
        TabButton tabButton = this.addRenderableWidget(
                new TabButton(this.leftPos + TAB_X_OFFSET, this.topPos + TAB_Y_OFFSET + tab * TAB_SPACING,
                        ResourceLocation.fromNamespaceAndPath(Marioverse.MOD_ID, "warp_pipe/" + name),
                () -> this.menu.getMenuType() == tab, () -> this.tabOnPress(tab),
                        Component.translatable("menu.marioverse.warp_pipe." + name + "_tab.narrate")));

        tabButton.setTooltip(Tooltip.create(Component.translatable("menu.marioverse.warp_pipe." + name + "_tab.tooltip")));
        return tabButton;
    }

    private void tabOnPress(int tab) {
        if (this.menu.getMenuType() == tab)
            return;
        this.renameBox.setVisible(false);
        this.transferBox.setVisible(false);
        PacketHandler.sendToServer(new MenuTypePayload(this.menu.containerId, tab));
    }

    private void updateTabWidgets() {
        boolean isClassicLayout = this.menu.isClassicLayout();
        this.warpPipeTab.visible = !isClassicLayout;
        this.waterworksTab.visible = !isClassicLayout;
        this.paymentsTab.visible = this.menu.canAccessPayments();
        int menuType = this.menu.getMenuType();

        this.transferButton.visible = menuType == WarpPipeMenu.PAYMENTS_TAB && this.canManageOwners();
        if (!this.transferButton.visible)
            this.transferBox.setVisible(false);

        if (menuType != this.lastMenuType) {
            this.lastMenuType = menuType;
            boolean isWarpPipeTab = menuType == WarpPipeMenu.WARP_PIPE_TAB;
            boolean isWaterworksShown = isClassicLayout || menuType == WarpPipeMenu.WATERWORKS_TAB;
            boolean isPriceShown = isWarpPipeTab && !isClassicLayout;

            this.renameButton.visible = isWarpPipeTab;
            this.closeButton.visible = isWarpPipeTab;
            this.connectionCheckbox.visible = isWarpPipeTab;
            this.itemPriceSlider.visible = isPriceShown;
            this.xpPriceSlider.visible = isPriceShown;
            this.xpPriceBox.setVisible(isPriceShown);
            if (!isWarpPipeTab)
                this.renameBox.setVisible(false);

            this.bubblesButton.visible = isWaterworksShown;
            this.bubblesSlider.visible = isWaterworksShown;
            this.waterSourceCheckbox.visible = isWaterworksShown;
            this.waterSpoutButton.visible = isWaterworksShown;
            this.waterSpoutSlider.visible = isWaterworksShown;

            this.allowAutomationCheckbox.visible = menuType == WarpPipeMenu.PAYMENTS_TAB;
            this.collectXpButton.visible = menuType == WarpPipeMenu.PAYMENTS_TAB;
            this.voidPaymentsCheckbox.visible = menuType == WarpPipeMenu.PAYMENTS_TAB;
        }
    }

    private ItemStack getPriceItem() {
        return this.menu.getPriceSlot().getItem();
    }

    private int getPriceItemCount() {
        if (this.menu.hasConfigPrice())
            return this.getPriceItem().getCount();

        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE == null ? 0 : pipeBE.getPriceItemCount();
    }

    private void sendPipePrice(int action, int value) {
        PacketHandler.sendToServer(new PipePricePayload(this.menu.containerId, action, value));
    }

    private int getXpPrice() {
        if (this.menu.arePricesDisabled())
            return 0;
        if (this.menu.hasConfigPrice())
            return this.menu.getConfigXpPrice();

        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE == null ? 0 : pipeBE.getXpPrice();
    }

    private Tooltip getPriceTooltip(String key) {
        if (this.menu.arePricesDisabled())
            return Tooltip.create(Component.translatable(key + "_disabled.tooltip"));
        return Tooltip.create(Component.translatable(this.menu.hasConfigPrice() ? key + "_config.tooltip" : key + ".tooltip"));
    }

    private void xpPriceBoxOnChange(String value) {
        if (value.isEmpty() || !this.xpPriceBox.isFocused())
            return;

        int xpPrice = Integer.parseInt(value);
        this.sliderSyncDelay = SLIDER_SYNC_DELAY;
        this.xpPriceSlider.setValue(Math.min(WarpPrice.getLevelForExperience(xpPrice), XP_PRICE_SLIDER_MAX));
        this.sendPipePrice(PipePricePayload.XP_PRICE, xpPrice);
    }

    @Nullable
    private WarpPipeBlockEntity getPipeBlockEntity() {
        if (this.minecraft == null || this.minecraft.level == null)
            return null;
        return this.minecraft.level.getBlockEntity(this.menu.getBlockPos()) instanceof WarpPipeBlockEntity pipeBE ? pipeBE : null;
    }

    private Component getDestinationText() {
        BlockPos destination = this.menu.getDestinationPos();
        if (destination == null)
            return Component.empty();

        Component coordinates = Component.translatable("menu.marioverse.warp_pipe.connection_checkbox.coordinates",
                destination.getX(), destination.getY(), destination.getZ()).withStyle(ChatFormatting.YELLOW);
        return Component.translatable("menu.marioverse.warp_pipe.connection_checkbox.destination", coordinates)
                .withStyle(ChatFormatting.GRAY);
    }

    private boolean isVoidPayments() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE != null && pipeBE.isVoidPayments();
    }

    private boolean isAllowAutomation() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE != null && pipeBE.isAllowAutomation();
    }

    private void sendPayments(int action) {
        PacketHandler.sendToServer(new PaymentsPayload(this.menu.containerId, action));
    }

    private void renderDepositSlotTooltip(GuiGraphics graphics, ItemStack paymentStack, int mouseX, int mouseY) {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        List<FormattedCharSequence> lines = new ArrayList<>();

        lines.add(Component.translatable("menu.marioverse.warp_pipe.deposit_slot.tooltip").getVisualOrderText());
        if (!paymentStack.isEmpty())
            lines.add(Component.translatable("menu.marioverse.warp_pipe.deposit_slot.count",
                    String.format(Locale.ROOT, "%,d", paymentStack.getCount()), paymentStack.getHoverName(),
                    WarpPrice.getItemPlural(paymentStack, paymentStack.getCount()))
                    .withStyle(ChatFormatting.GREEN).getVisualOrderText());
        if (pipeBE != null && pipeBE.isDepositFull())
            lines.add(Component.translatable("menu.marioverse.warp_pipe.deposit_slot.tooltip.full")
                    .withStyle(ChatFormatting.RED).getVisualOrderText());

        lines.addAll(this.font.split(Component.translatable("menu.marioverse.warp_pipe.deposit_slot.tooltip.info"), 200));
        graphics.renderTooltip(this.font, lines, mouseX, mouseY);
    }

    private int getStashedXp() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE == null ? 0 : pipeBE.getStashedXp();
    }

    private boolean isStashedXpFull() {
        int maxLevel = this.menu.getMaxStashedLevel();
        return maxLevel > 0 && this.getStashedXp() >= WarpPrice.getExperienceForLevel(maxLevel);
    }

    private int getStashedLevel() {
        int stashedXp = this.getStashedXp();
        int level = WarpPrice.getLevelForExperience(stashedXp);
        return WarpPrice.getExperienceForLevel(level) > stashedXp ? level - 1 : level;
    }

    private void renderStashedXpTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int stashedXp = this.getStashedXp();
        int level = this.getStashedLevel();
        List<Component> lines = new ArrayList<>();

        lines.add(Component.translatable("menu.marioverse.warp_pipe.stashed_xp.tooltip"));
        if (level > 0)
            lines.add(Component.translatable(level == 1 ? "menu.marioverse.warp_pipe.stashed_xp.level"
                    : "menu.marioverse.warp_pipe.stashed_xp.levels", String.format(Locale.ROOT, "%,d", level))
                    .withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable(stashedXp == 1 ? "menu.marioverse.warp_pipe.stashed_xp.point"
                : "menu.marioverse.warp_pipe.stashed_xp.points", String.format(Locale.ROOT, "%,d", stashedXp))
                .withStyle(ChatFormatting.GREEN));
        if (this.isStashedXpFull())
            lines.add(Component.translatable("menu.marioverse.warp_pipe.stashed_xp.full").withStyle(ChatFormatting.RED));

        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    private void renderStashedXpBar(GuiGraphics graphics, int x, int y) {
        int stashedXp = this.getStashedXp();
        int level = this.getStashedLevel();

        int levelXp = WarpPrice.getExperienceForLevel(level);
        float progress = this.isStashedXpFull() ? 1.0F
                : (stashedXp - levelXp) / (float) (WarpPrice.getExperienceForLevel(level + 1) - levelXp);

        this.renderXpBarPart(graphics, XP_BAR_BACKGROUND, x + XP_BAR_X, y + XP_BAR_Y, XP_BAR_WIDTH);
        this.renderXpBarPart(graphics, XP_BAR_PROGRESS, x + XP_BAR_X, y + XP_BAR_Y, (int) (progress * XP_BAR_WIDTH));

        if (level <= 0)
            return;

        this.renderXpBarText(graphics, Component.literal(String.valueOf(level)), x, y + XP_BAR_Y - 6, XP_BAR_LEVEL_COLOR);
        if (this.isStashedXpFull())
            this.renderXpBarText(graphics, Component.translatable("menu.marioverse.warp_pipe.stashed_xp_bar.full"),
                    x, y + XP_BAR_Y + 4, XP_BAR_FULL_COLOR);
        else if (this.menu.getMaxStashedLevel() > 0 && level >= this.menu.getMaxStashedLevel() - NEARLY_FULL_LEVELS)
            this.renderXpBarText(graphics, Component.translatable("menu.marioverse.warp_pipe.stashed_xp_bar.nearly_full"),
                    x, y + XP_BAR_Y + 4, XP_BAR_NEARLY_FULL_COLOR);
    }

    private void renderXpBarPart(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width) {
        int leftWidth = Math.min(width, XP_BAR_WIDTH - XP_BAR_END_WIDTH);
        if (leftWidth > 0)
            graphics.blitSprite(sprite, VANILLA_XP_BAR_WIDTH, XP_BAR_HEIGHT, 0, 0, x, y, leftWidth, XP_BAR_HEIGHT);

        int endWidth = width - leftWidth;
        if (endWidth > 0)
            graphics.blitSprite(sprite, VANILLA_XP_BAR_WIDTH, XP_BAR_HEIGHT, VANILLA_XP_BAR_WIDTH - XP_BAR_END_WIDTH, 0,
                    x + leftWidth, y, endWidth, XP_BAR_HEIGHT);
    }

    private boolean isHoveringLifetimePanel(double mouseX, double mouseY) {
        return this.menu.getMenuType() == WarpPipeMenu.PAYMENTS_TAB && this.isHovering(LIFETIME_PANEL_X - 4, LIFETIME_PANEL_Y - 4,
                LIFETIME_PANEL_WIDTH + 8, LIFETIME_PANEL_HEIGHT + 8, mouseX, mouseY);
    }

    private void renderLifetimePanel(GuiGraphics graphics, int x, int y) {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        if (pipeBE == null)
            return;

        int panelX = x + LIFETIME_PANEL_X;
        int panelY = y + LIFETIME_PANEL_Y;
        TooltipRenderUtil.renderTooltipBackground(graphics, panelX, panelY, LIFETIME_PANEL_WIDTH, LIFETIME_PANEL_HEIGHT, 0,
                LIFETIME_PANEL_BACKGROUND, LIFETIME_PANEL_BACKGROUND, LIFETIME_PANEL_BORDER_TOP, LIFETIME_PANEL_BORDER_BOTTOM);

        graphics.drawString(this.font, Component.translatable("menu.marioverse.warp_pipe.lifetime_panel.label",
                WarpPipeScreen.formatCompact(pipeBE.getLifetimeWarps())), panelX, panelY, 0xFFFFFF);
        graphics.fill(panelX, panelY + 10, panelX + LIFETIME_PANEL_WIDTH, panelY + 11, LIFETIME_PANEL_BORDER_TOP);

        int lineY = panelY + 13;
        int itemsEndX = this.renderLifetimeEntry(graphics, WarpPipeScreen.getLifetimePanelIcon(),
                pipeBE.getLifetimeItemsEarned(), panelX, lineY);
        this.renderLifetimeEntry(graphics, new ItemStack(Items.EXPERIENCE_BOTTLE),
                pipeBE.getLifetimeXpEarned(), itemsEndX + 6, lineY);
    }

    private int renderLifetimeEntry(GuiGraphics graphics, ItemStack icon, long count, int x, int y) {
        if (icon.isEmpty())
            graphics.blitSprite(PAYMENTS_ICON, x - 2, y - 3, 12, 12);
        else {
            graphics.pose().pushPose();
            graphics.pose().translate(x, y - 1, 0);
            graphics.pose().scale(0.5F, 0.5F, 1.0F);
            graphics.renderFakeItem(icon, 0, 0);
            graphics.pose().popPose();
        }
        return graphics.drawString(this.font, WarpPipeScreen.formatCompact(count), x + 10, y, 0xFFFFFF);
    }

    private void renderLifetimeTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        if (pipeBE == null)
            return;

        int warps = pipeBE.getLifetimeWarps();
        long items = pipeBE.getLifetimeItemsEarned();
        List<Component> lines = new ArrayList<>(List.of(
                Component.translatable("menu.marioverse.warp_pipe.lifetime_panel.tooltip"),
                Component.translatable(warps == 1 ? "menu.marioverse.warp_pipe.lifetime_panel.warp"
                                : "menu.marioverse.warp_pipe.lifetime_panel.warps", String.format(Locale.ROOT, "%,d", warps))
                        .withStyle(ChatFormatting.GREEN),
                Component.translatable(items == 1 ? "menu.marioverse.warp_pipe.lifetime_panel.item"
                                : "menu.marioverse.warp_pipe.lifetime_panel.items", String.format(Locale.ROOT, "%,d", items))
                        .withStyle(ChatFormatting.GREEN),
                Component.translatable("menu.marioverse.warp_pipe.lifetime_panel.xp",
                                String.format(Locale.ROOT, "%,d", pipeBE.getLifetimeXpEarned()))
                        .withStyle(ChatFormatting.GREEN)));

        if (pipeBE.hasLifetimeStats())
            lines.add(Component.translatable(this.confirmLifetimeReset
                    ? "menu.marioverse.warp_pipe.lifetime_panel.tooltip.confirm"
                    : "menu.marioverse.warp_pipe.lifetime_panel.tooltip.info"));
        else this.confirmLifetimeReset = false;

        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    private static ItemStack getLifetimePanelIcon() {
        ResourceLocation id = ResourceLocation.tryParse(ConfigRegistry.LIFETIME_PANEL_ITEM.get());
        return id == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(id));
    }

    private boolean canResetLifetime() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE != null && pipeBE.hasLifetimeStats();
    }

    private void renderOwnerHead(GuiGraphics graphics, int mouseX, int mouseY) {
        ResolvableProfile owner = this.getDisplayedOwner();
        if (owner == null)
            return;

        int headTop = this.getOwnerHeadTop();
        float headX = this.getOwnerHeadLeft() + OWNER_HEAD_SIZE / 2.0F;
        float headY = headTop + OWNER_HEAD_SIZE;
        float yaw = (float) Math.atan((headX - mouseX) / 40.0F) * 40.0F;
        float pitch = -(float) Math.atan((headY - OWNER_HEAD_SIZE / 2.0F - mouseY) / 40.0F) * 20.0F;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(headX, headY, 100.0F);
        pose.scale(OWNER_HEAD_SIZE * 2.0F, OWNER_HEAD_SIZE * 2.0F, -OWNER_HEAD_SIZE * 2.0F);
        Lighting.setupForEntityInInventory();
        this.ownerHeadModel.setupAnim(0.0F, yaw, pitch);
        this.ownerHeadModel.renderToBuffer(pose, graphics.bufferSource().getBuffer(
                SkullBlockRenderer.getRenderType(SkullBlock.Types.PLAYER, owner)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.popPose();

        this.renderOwnerNametag(graphics, owner, headX, headTop);
    }

    private void renderOwnerNametag(GuiGraphics graphics, ResolvableProfile owner, float headX, int headTop) {
        String name = WarpPipeScreen.getOwnerName(owner);
        int nameWidth = this.font.width(name);
        int textX = Math.round(headX - nameWidth / 2.0F);
        int textY = headTop - 11;
        graphics.fill(textX - 1, textY - 1, textX + nameWidth + 1, textY + 9, 0x40000000);
        graphics.drawString(this.font, name, textX, textY, 0xFFFFFF, false);
    }

    private static String formatCompact(long count) {
        if (count < 1000)
            return String.valueOf(count);
        if (count < 10000)
            return String.format(Locale.ROOT, "%.1fk", Math.floor(count / 100.0) / 10.0);
        if (count < 1000000)
            return count / 1000 + "k";
        return String.format(Locale.ROOT, "%.1fm", Math.floor(count / 100000.0) / 10.0);
    }

    public List<Rect2i> getExtraAreas() {
        List<Rect2i> areas = new ArrayList<>();
        for (TabButton tab : List.of(this.warpPipeTab, this.waterworksTab, this.paymentsTab))
            if (tab.visible)
                areas.add(new Rect2i(tab.getX(), tab.getY(), tab.getWidth(), tab.getHeight()));

        if (this.menu.getMenuType() == WarpPipeMenu.PAYMENTS_TAB && !this.getPipeOwners().isEmpty())
            areas.add(this.getOwnerHeadArea());
        return areas;
    }

    private static String getOwnerName(ResolvableProfile owner) {
        return owner.name().orElse(owner.gameProfile().getName());
    }

    private List<ResolvableProfile> getPipeOwners() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE == null ? List.of() : pipeBE.getPipeOwners();
    }

    private boolean canManageOwners() {
        WarpPipeBlockEntity pipeBE = this.getPipeBlockEntity();
        return pipeBE != null && pipeBE.canManageOwners(this.inventory.player);
    }

    private int getOwnerAction() {
        if (this.transferBox.visible)
            return this.ownerAction;
        if (Screen.hasShiftDown())
            return TransferOwnerPayload.ADD;
        return Screen.hasControlDown() ? TransferOwnerPayload.REMOVE : TransferOwnerPayload.TRANSFER;
    }

    private WidgetSprites getOwnerActionSprites() {
        return switch (this.getOwnerAction()) {
            case TransferOwnerPayload.ADD -> ADD_OWNER_SPRITES;
            case TransferOwnerPayload.REMOVE -> REMOVE_OWNER_SPRITES;
            default -> TRANSFER_OWNER_SPRITES;
        };
    }

    private String getOwnerActionKey(String key) {
        return switch (this.getOwnerAction()) {
            case TransferOwnerPayload.ADD -> key + "_add";
            case TransferOwnerPayload.REMOVE -> key + "_remove";
            default -> key;
        };
    }

    @Nullable
    private ResolvableProfile getDisplayedOwner() {
        List<ResolvableProfile> owners = this.getPipeOwners();
        return owners.isEmpty() ? null : owners.get((int) (Util.getMillis() / OWNER_CYCLE_MILLIS % owners.size()));
    }

    private int getOwnerHeadHalfWidth() {
        int nameWidth = 0;
        for (ResolvableProfile owner : this.getPipeOwners())
            nameWidth = Math.max(nameWidth, this.font.width(WarpPipeScreen.getOwnerName(owner)));
        return Math.max(OWNER_HEAD_SIZE / 2 + 2, (nameWidth + 1) / 2 + 1);
    }

    private int getOwnerHeadLeft() {
        int halfWidth = this.getOwnerHeadHalfWidth();
        int centerX = this.leftPos + this.ownerHeadX + OWNER_HEAD_SIZE / 2;
        return Mth.clamp(centerX, halfWidth, this.width - halfWidth) - OWNER_HEAD_SIZE / 2;
    }

    private int getOwnerHeadTop() {
        return Mth.clamp(this.topPos + this.ownerHeadY, 12, this.height - OWNER_HEAD_SIZE - 2);
    }

    private Rect2i getOwnerHeadArea() {
        int halfWidth = this.getOwnerHeadHalfWidth();
        int centerX = this.getOwnerHeadLeft() + OWNER_HEAD_SIZE / 2;
        return new Rect2i(centerX - halfWidth, this.getOwnerHeadTop() - 12, halfWidth * 2, OWNER_HEAD_SIZE + 14);
    }

    private boolean isHoveringOwnerHead(double mouseX, double mouseY) {
        if (this.menu.getMenuType() != WarpPipeMenu.PAYMENTS_TAB || this.getPipeOwners().isEmpty())
            return false;

        int left = this.getOwnerHeadLeft();
        int top = this.getOwnerHeadTop();
        return mouseX >= left - 2 && mouseX < left + OWNER_HEAD_SIZE + 2
                && mouseY >= top - 2 && mouseY < top + OWNER_HEAD_SIZE + 2;
    }

    private boolean canResetOwnerHead() {
        return this.ownerHeadX != ConfigRegistry.WARP_PIPE_OWNER_HEAD_X.getDefault()
                || this.ownerHeadY != ConfigRegistry.WARP_PIPE_OWNER_HEAD_Y.getDefault();
    }

    private void startOwnerHeadDrag(double mouseX, double mouseY) {
        this.isDraggingOwnerHead = true;
        this.ownerHeadDragX = mouseX - this.getOwnerHeadLeft();
        this.ownerHeadDragY = mouseY - this.getOwnerHeadTop();
    }

    private void dragOwnerHead(double mouseX, double mouseY) {
        this.ownerHeadX = (int) Math.round(mouseX - this.ownerHeadDragX) - this.leftPos;
        this.ownerHeadY = (int) Math.round(mouseY - this.ownerHeadDragY) - this.topPos;
        this.ownerHeadX = this.getOwnerHeadLeft() - this.leftPos;
        this.ownerHeadY = this.getOwnerHeadTop() - this.topPos;
    }

    private void resetOwnerHead() {
        this.ownerHeadX = ConfigRegistry.WARP_PIPE_OWNER_HEAD_X.getDefault();
        this.ownerHeadY = ConfigRegistry.WARP_PIPE_OWNER_HEAD_Y.getDefault();
        this.saveOwnerHeadPosition();
    }

    private void saveOwnerHeadPosition() {
        ConfigRegistry.WARP_PIPE_OWNER_HEAD_X.set(this.ownerHeadX);
        ConfigRegistry.WARP_PIPE_OWNER_HEAD_Y.set(this.ownerHeadY);
        ConfigRegistry.WARP_PIPE_OWNER_HEAD_X.save();
    }

    private void renderOwnerHeadTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>(List.of(
                Component.translatable("menu.marioverse.warp_pipe.owner_head.tooltip"),
                Component.translatable("menu.marioverse.warp_pipe.owner_head.tooltip.drag")));

        if (this.canResetOwnerHead())
            lines.add(Component.translatable(this.confirmOwnerHeadReset
                    ? "menu.marioverse.warp_pipe.owner_head.tooltip.confirm"
                    : "menu.marioverse.warp_pipe.owner_head.tooltip.reset"));
        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }

    private void playClickSound() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK,
                0.9F + this.inventory.player.getRandom().nextFloat() * 0.2F));
    }

    private void renderXpBarText(GuiGraphics graphics, Component text, int x, int textY, int color) {
        int textX = x + XP_BAR_X + (XP_BAR_WIDTH - this.font.width(text)) / 2;
        graphics.drawString(this.font, text, textX + 1, textY, 0, false);
        graphics.drawString(this.font, text, textX - 1, textY, 0, false);
        graphics.drawString(this.font, text, textX, textY + 1, 0, false);
        graphics.drawString(this.font, text, textX, textY - 1, 0, false);
        graphics.drawString(this.font, text, textX, textY, color, false);
    }
}