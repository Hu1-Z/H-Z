package com.tacz.guns.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.inventory.AmmoStorageEntry;
import com.tacz.guns.inventory.AmmoStorageMenu;
import com.tacz.guns.network.message.ClientMessageAmmoStorageClick;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class AmmoStorageScreen extends AbstractContainerScreen<AmmoStorageMenu> {
   private static final ResourceLocation CONTAINER_LOCATION = ResourceLocation.parse("textures/gui/container/generic_54.png");
   private static final int CONTAINER_ROWS = 3;
   private int virtualClickButton = -1;

   public AmmoStorageScreen(AmmoStorageMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
      this.imageWidth = 176;
      this.imageHeight = 194;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      int storageHeight = 97;
      graphics.blit(CONTAINER_LOCATION, this.leftPos, this.topPos, 0, 0, this.imageWidth, 17);
      graphics.blit(CONTAINER_LOCATION, this.leftPos, this.topPos + 17, this.imageWidth, 26, 0.0F, 7.0F, this.imageWidth, 1, 256, 256);
      graphics.blit(CONTAINER_LOCATION, this.leftPos, this.topPos + 17 + 26, 0, 17, this.imageWidth, 54);
      graphics.blit(CONTAINER_LOCATION, this.leftPos, this.topPos + storageHeight, 0, 126, this.imageWidth, 96);
      this.renderCapacity(graphics);
      List<AmmoStorageEntry> entries = ((AmmoStorageMenu)this.menu).getEntries();

      for (int i = 0; i < entries.size(); i++) {
         AmmoStorageEntry entry = entries.get(i);
         int x = this.leftPos + 8 + i % 9 * 18;
         int y = this.topPos + 44 + i / 9 * 18;
         graphics.renderItem(entry.sample(), x, y);
         this.renderSizeLabel(graphics, x, y, this.formatCount(entry.count()));
      }

      int hovered = this.getVirtualCell(mouseX, mouseY);
      if (hovered >= 0) {
         int x = this.leftPos + 8 + hovered % 9 * 18;
         int y = this.topPos + 44 + hovered / 9 * 18;
         renderSlotHighlight(graphics, x, y, 0);
      }
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);
      this.renderTooltip(graphics, mouseX, mouseY);
   }

   protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
      if (this.isHovering(8, 17, 160, 21, mouseX, mouseY)) {
         graphics.renderComponentTooltip(
            this.font,
            List.of(
               Component.translatable(
                  "gui.tacz.ammo_storage.capacity_detail",
                  new Object[]{((AmmoStorageMenu)this.menu).getUsedStacks(), ((AmmoStorageMenu)this.menu).getCapacityStacks()}
               ),
               Component.translatable(
                  "gui.tacz.ammo_storage.free_capacity",
                  new Object[]{Math.max(0L, ((AmmoStorageMenu)this.menu).getCapacityStacks() - ((AmmoStorageMenu)this.menu).getUsedStacks())}
               )
            ),
            mouseX,
            mouseY
         );
      } else {
         int cell = this.getVirtualCell(mouseX, mouseY);
         if (cell >= 0 && cell < ((AmmoStorageMenu)this.menu).getEntries().size() && ((AmmoStorageMenu)this.menu).getCarried().isEmpty()) {
            AmmoStorageEntry entry = ((AmmoStorageMenu)this.menu).getEntries().get(cell);
            ArrayList<Component> tooltip = new ArrayList<>(this.getTooltipFromContainerItem(entry.sample()));
            tooltip.add(Component.translatable("gui.tacz.ammo_storage.count", new Object[]{entry.count()}).withStyle(ChatFormatting.GRAY));
            tooltip.add(
               Component.translatable("gui.tacz.ammo_storage.remaining", new Object[]{entry.remainingCapacity()})
                  .withStyle(entry.remainingCapacity() == 0L ? ChatFormatting.RED : ChatFormatting.GRAY)
            );
            graphics.renderTooltip(this.font, tooltip, entry.sample().getTooltipImage(), entry.sample(), mouseX, mouseY);
         } else {
            super.renderTooltip(graphics, mouseX, mouseY);
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      int cell = this.getVirtualCell(mouseX, mouseY);
      if (cell >= 0 && (button == 0 || button == 1)) {
         int entryId = cell < ((AmmoStorageMenu)this.menu).getEntries().size() ? ((AmmoStorageMenu)this.menu).getEntries().get(cell).id() : -1;
         AmmoStorageMenu.Action action = hasShiftDown()
            ? AmmoStorageMenu.Action.QUICK_MOVE
            : (button == 1 ? AmmoStorageMenu.Action.PICKUP_HALF : AmmoStorageMenu.Action.PICKUP);
         PacketDistributor.sendToServer(
            new ClientMessageAmmoStorageClick(((AmmoStorageMenu)this.menu).containerId, entryId, action), new CustomPacketPayload[0]
         );
         this.virtualClickButton = button;
         return true;
      } else {
         return super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      return this.virtualClickButton >= 0 || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
   }

   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (button == this.virtualClickButton) {
         this.virtualClickButton = -1;
         return true;
      } else {
         return super.mouseReleased(mouseX, mouseY, button);
      }
   }

   private int getVirtualCell(double mouseX, double mouseY) {
      for (int cell = 0; cell < 27; cell++) {
         int x = 8 + cell % 9 * 18;
         int y = 44 + cell / 9 * 18;
         if (this.isHovering(x, y, 16, 16, mouseX, mouseY)) {
            return cell;
         }
      }

      return -1;
   }

   private void renderCapacity(GuiGraphics graphics) {
      Component capacity = Component.translatable(
         "gui.tacz.ammo_storage.capacity", new Object[]{((AmmoStorageMenu)this.menu).getUsedStacks(), ((AmmoStorageMenu)this.menu).getCapacityStacks()}
      );
      Component types = Component.translatable("gui.tacz.ammo_storage.types", new Object[]{((AmmoStorageMenu)this.menu).getEntries().size(), 27});
      graphics.drawString(this.font, capacity, this.leftPos + 8, this.topPos + 18, 4210752, false);
      graphics.drawString(
         this.font,
         types,
         this.leftPos + this.imageWidth - 8 - this.font.width(types),
         this.topPos + 18,
         ((AmmoStorageMenu)this.menu).getEntries().size() == 27 ? 11153456 : 4210752,
         false
      );
      int x = this.leftPos + 8;
      int y = this.topPos + 31;
      double fullness = ((AmmoStorageMenu)this.menu).getCapacityStacks() <= 0
         ? 0.0
         : Math.min(1.0, (double)((AmmoStorageMenu)this.menu).getUsedStacks() / ((AmmoStorageMenu)this.menu).getCapacityStacks());
      int color = fullness >= 1.0 ? -3909048 : (fullness >= 0.75 ? -2644156 : -10114980);
      graphics.fill(x, y, x + 160, y + 6, -13158601);
      graphics.fill(x + 1, y + 1, x + 159, y + 5, -8947849);
      graphics.fill(x + 1, y + 1, x + 1 + (int)Math.round(158.0 * fullness), y + 5, color);
   }

   private String formatCount(long count) {
      if (count >= 1000000000L) {
         return this.formatCompact(count, 1000000000, "b");
      } else if (count >= 1000000L) {
         return this.formatCompact(count, 1000000, "m");
      } else {
         return count >= 1000L ? this.formatCompact(count, 1000, "k") : Long.toString(count);
      }
   }

   private String formatCompact(long count, int unit, String suffix) {
      long whole = count / unit;
      long decimal = count % unit / (unit / 10);
      return decimal != 0L && whole < 10L ? whole + "." + decimal + suffix : whole + suffix;
   }

   private void renderSizeLabel(GuiGraphics graphics, int x, int y, String text) {
      float scale = 0.666F;
      graphics.pose().pushPose();
      graphics.pose().translate(0.0F, 0.0F, 200.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.drawString(this.font, text, (int)((x + 17 - this.font.width(text) * scale) / scale), (int)((y + 12) / scale), -1, true);
      graphics.pose().popPose();
   }
}
