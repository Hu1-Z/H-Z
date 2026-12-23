package net.geforcemods.securitycraft.screen;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.inventory.InventoryScannerMenu;
import net.geforcemods.securitycraft.items.ModuleItem;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ClientUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class InventoryScannerScreen extends AbstractContainerScreen<InventoryScannerMenu> {
   private static final ResourceLocation REGULAR_INVENTORY = SecurityCraft.resLoc("textures/gui/container/inventory_scanner_gui.png");
   private static final ResourceLocation ENHANCED_INVENTORY = SecurityCraft.resLoc("textures/gui/container/inventory_scanner_enhanced_gui.png");
   private static final ResourceLocation LENS_SLOT = SecurityCraft.resLoc("slot/lens");
   public final InventoryScannerBlockEntity be;
   private boolean owns = false;
   private boolean hasRedstoneModule = false;
   private boolean hasStorageModule = false;
   private final Component infoStringRedstone;
   private final Component infoStringStorage;
   private static final Style UNDERLINE = Style.EMPTY.applyFormat(ChatFormatting.UNDERLINE);
   private final Component prohibitedItems = Utils.localize("gui.securitycraft:invScan.prohibitedItems");
   private final Component adminMode = Utils.localize("gui.securitycraft:invScan.mode.admin").setStyle(UNDERLINE);
   private final Component viewMode = Utils.localize("gui.securitycraft:invScan.mode.view").setStyle(UNDERLINE);
   private final Component storage = Utils.localize("gui.securitycraft:invScan.storage");
   private Component redstoneModuleTooltip = null;
   private Component storageModuleTooltip = null;

   public InventoryScannerScreen(InventoryScannerMenu menu, Inventory inv, Component title) {
      super(menu, inv, title);
      this.be = menu.be;
      this.owns = this.be.isOwnedBy(inv.player);
      this.hasRedstoneModule = this.be.isModuleEnabled(ModuleType.REDSTONE);
      this.hasStorageModule = this.be.isModuleEnabled(ModuleType.STORAGE);
      this.infoStringRedstone = Utils.localize(
         "gui.securitycraft:invScan.emit_redstone", Utils.localize("gui.securitycraft:invScan." + (this.hasRedstoneModule ? "yes" : "no"))
      );
      this.infoStringStorage = Utils.localize(
         "gui.securitycraft:invScan.check_inv", Utils.localize("gui.securitycraft:invScan." + (this.hasStorageModule ? "yes" : "no"))
      );
      if (!this.hasRedstoneModule) {
         this.redstoneModuleTooltip = Utils.localize(
            "gui.securitycraft:invScan.notInstalled", Utils.localize(((ModuleItem)SCContent.REDSTONE_MODULE.get()).getDescriptionId())
         );
      }

      if (this.hasStorageModule) {
         this.imageWidth = 246;
      } else {
         this.imageWidth = 190;
         this.storageModuleTooltip = Utils.localize(
            "gui.securitycraft:invScan.notInstalled", Utils.localize(((ModuleItem)SCContent.STORAGE_MODULE.get()).getDescriptionId())
         );
      }

      this.imageHeight = 196;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      super.render(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.drawWordWrap(this.font, this.infoStringRedstone, this.leftPos + 28, this.topPos + 45, 150, 4210752);
      guiGraphics.drawWordWrap(this.font, this.infoStringStorage, this.leftPos + 28, this.topPos + 75, 150, 4210752);
      ClientUtils.renderModuleInfo(
         guiGraphics, this.font, ModuleType.REDSTONE, this.redstoneModuleTooltip, this.hasRedstoneModule, this.leftPos + 8, this.topPos + 45, mouseX, mouseY
      );
      ClientUtils.renderModuleInfo(
         guiGraphics, this.font, ModuleType.STORAGE, this.storageModuleTooltip, this.hasStorageModule, this.leftPos + 8, this.topPos + 75, mouseX, mouseY
      );
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.prohibitedItems, 8, 6, 4210752, false);
      guiGraphics.drawString(this.font, this.be.isOwnedBy(this.minecraft.player) ? this.adminMode : this.viewMode, 112, 6, 4210752, false);
      if (this.hasStorageModule && this.owns) {
         guiGraphics.drawString(this.font, this.storage, 188, 18, 4210752, false);
      }

      guiGraphics.drawString(this.font, Utils.INVENTORY_TEXT, 15, this.imageHeight - 93, 4210752, false);
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
      guiGraphics.blit(
         this.hasStorageModule && this.owns ? ENHANCED_INVENTORY : REGULAR_INVENTORY, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight + 30
      );
      if (this.be.getLensContainer().getItem(0).isEmpty()) {
         guiGraphics.blitSprite(LENS_SLOT, this.leftPos + 159, this.topPos + 89, 16, 16);
      }
   }
}
