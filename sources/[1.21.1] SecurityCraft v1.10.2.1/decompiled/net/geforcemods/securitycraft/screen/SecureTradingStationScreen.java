package net.geforcemods.securitycraft.screen;

import java.util.ArrayList;
import java.util.List;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.SecureTradingStationBlockEntity;
import net.geforcemods.securitycraft.blocks.SecureTradingStationBlock;
import net.geforcemods.securitycraft.inventory.SecureTradingStationMenu;
import net.geforcemods.securitycraft.network.server.RequestSecureTradingStationTransactions;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class SecureTradingStationScreen extends AbstractContainerScreen<SecureTradingStationMenu> {
   private static final ResourceLocation GUI_TEXTURE = SecurityCraft.resLoc("textures/gui/container/secure_trading_station.png");
   private static final ResourceLocation GUI_TEXTURE_OWNER = SecurityCraft.resLoc("textures/gui/container/secure_trading_station_owner.png");
   private static final ResourceLocation GUI_TEXTURE_STORAGE = SecurityCraft.resLoc("textures/gui/container/secure_trading_station_storage.png");
   private static final ResourceLocation GUI_TEXTURE_OWNER_STORAGE = SecurityCraft.resLoc("textures/gui/container/secure_trading_station_owner_storage.png");
   private static final ResourceLocation WARNING_HIGHLIGHTED_SPRITE = SecurityCraft.mcResLoc("world_list/warning_highlighted");
   private final Component paymentText = Utils.localize("gui.securitycraft:secure_trading_station.payment");
   private final Component rewardText = Utils.localize("gui.securitycraft:secure_trading_station.reward");
   private final Component rewardActivateText = Utils.localize("gui.securitycraft:secure_trading_station.reward_activate_redstone");
   private final Component rewardToggleText = Utils.localize("gui.securitycraft:secure_trading_station.reward_toggle_redstone");
   private final Component storedItemsText = Utils.localize("gui.securitycraft:secure_trading_station.reward_items");
   private final Component payButtonText = Utils.localize("gui.securitycraft:secure_trading_station.pay_button");
   private final Component transactionAmountBoxTooltip = Utils.localize("gui.securitycraft:secure_trading_station.transaction_amount_tooltip");
   private final Component noRewardText = Utils.localize("gui.securitycraft:secure_trading_station.no_reward");
   private final Component confirmText = Utils.localize("gui.securitycraft:secure_trading_station.confirm");
   private final Component allowedText = Utils.localize("gui.securitycraft:secure_trading_station.allowed");
   private final SecureTradingStationBlockEntity be;
   private final boolean isOwner;
   private final boolean skipPaymentCheck;
   private final boolean storageVisible;
   private Button payButton;
   private EditBox transactionAmountBox;
   private int requestedTransactions;

   public SecureTradingStationScreen(SecureTradingStationMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.be = menu.be;
      this.isOwner = this.be.isOwnedBy(playerInventory.player);
      this.skipPaymentCheck = this.isOwner || this.be.isAllowed(playerInventory.player);
      this.storageVisible = this.be.hasRewardReferenceStacks() || menu.withStorageAccess;
      this.imageHeight = this.storageVisible ? (menu.withStorageAccess ? 249 : 208) : 184;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   protected void init() {
      super.init();
      this.payButton = (Button)this.addRenderableWidget(
         new Button(this.leftPos + 112, this.topPos + 42, 50, 16, this.payButtonText, this::sendTransactionRequest, Button.DEFAULT_NARRATION)
      );
      if (this.be.hasPaymentReferenceStacks() && !this.skipPaymentCheck
         || this.be.getSignalLength() != 0 && (Boolean)this.be.getBlockState().getValue(SecureTradingStationBlock.POWERED)) {
         this.payButton.active = false;
      }

      if (this.storageVisible) {
         this.transactionAmountBox = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.leftPos + 118, this.topPos + 20, 26, 16, Component.empty()));
         this.transactionAmountBox.setFilter(s -> s.matches("\\d*"));
         this.transactionAmountBox.setMaxLength(3);
         this.transactionAmountBox.setHint(Component.literal("1").withStyle(ChatFormatting.GRAY));
         this.transactionAmountBox.setTooltip(Tooltip.create(this.transactionAmountBoxTooltip));
         this.transactionAmountBox.setResponder(s -> this.requestedTransactions = s.isEmpty() ? 1 : Integer.parseInt(s));
         this.requestedTransactions = 1;
      }
   }

   protected void containerTick() {
      super.containerTick();
      if (this.be.getSignalLength() != 0 && (Boolean)this.be.getBlockState().getValue(SecureTradingStationBlock.POWERED)) {
         this.payButton.active = false;
      } else {
         this.payButton.active = this.getTransactionsOnConfirmation() > 0;
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      if (this.be.hasRewardReferenceStacks() && this.getTransactionsOnConfirmation() > this.be.rewardLimitedTransactions) {
         guiGraphics.blitSprite(WARNING_HIGHLIGHTED_SPRITE, this.leftPos + 148, this.topPos + 16, 24, 24);
         if (mouseX >= this.leftPos + 148 && mouseX <= this.leftPos + 160 && mouseY >= this.topPos + 16 && mouseY <= this.topPos + 40) {
            Component warning;
            if (this.be.rewardLimitedTransactions == 0) {
               warning = this.noRewardText;
            } else {
               warning = Utils.localize("gui.securitycraft:secure_trading_station.not_enough_reward", this.be.rewardLimitedTransactions);
            }

            guiGraphics.renderComponentTooltip(this.font, List.of(warning), mouseX, mouseY);
         }
      }

      if (this.payButton.active && mouseX >= this.leftPos + 112 && mouseX <= this.leftPos + 161 && mouseY >= this.topPos + 43 && mouseY <= this.topPos + 58) {
         List<Component> buttonTooltip = new ArrayList<>();
         int transactions = this.getTransactionsOnConfirmation();
         if (transactions == 1) {
            buttonTooltip.add(this.confirmText);
         } else {
            buttonTooltip.add(Utils.localize("gui.securitycraft:secure_trading_station.confirm_multiple", transactions));
         }

         if (this.skipPaymentCheck) {
            buttonTooltip.add(this.allowedText);
         }

         guiGraphics.renderComponentTooltip(this.font, buttonTooltip, mouseX, mouseY);
      }

      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      super.renderLabels(guiGraphics, mouseX, mouseY);
      guiGraphics.drawString(this.font, this.paymentText, 12, 24, -12566464, false);
      guiGraphics.drawString(this.font, this.rewardText, 12, 64, -12566464, false);
      guiGraphics.drawString(this.font, this.be.getSignalLength() == 0 ? this.rewardToggleText : this.rewardActivateText, 12, 76, -12566464, false);
      if (this.storageVisible) {
         guiGraphics.drawString(this.font, this.storedItemsText, 12, 96, -12566464, false);
      }
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      ResourceLocation backgroundTexture;
      if (this.isOwner) {
         backgroundTexture = this.storageVisible ? GUI_TEXTURE_OWNER_STORAGE : GUI_TEXTURE_OWNER;
      } else {
         backgroundTexture = this.storageVisible ? GUI_TEXTURE_STORAGE : GUI_TEXTURE;
      }

      guiGraphics.blit(backgroundTexture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
   }

   private void sendTransactionRequest(Button button) {
      PacketDistributor.sendToServer(
         new RequestSecureTradingStationTransactions(this.be.getBlockPos(), this.getTransactionsOnConfirmation()), new CustomPacketPayload[0]
      );
      if (this.transactionAmountBox != null) {
         this.transactionAmountBox.setValue("");
      }
   }

   private int getTransactionsOnConfirmation() {
      int requestedTransactions = Math.max(1, this.requestedTransactions);
      return this.skipPaymentCheck ? requestedTransactions : Math.min(((SecureTradingStationMenu)this.menu).paymentLimitedTransactions, requestedTransactions);
   }
}
