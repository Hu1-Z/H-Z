package com.tacz.guns.client.tooltip;

import com.tacz.guns.inventory.tooltip.AmmoStorageTooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

public class ClientAmmoStorageTooltip implements ClientTooltipComponent {
   private static final int ENTRY_HEIGHT = 28;
   private final AmmoStorageTooltip tooltip;

   public ClientAmmoStorageTooltip(AmmoStorageTooltip tooltip) {
      this.tooltip = tooltip;
   }

   public int getHeight() {
      int height = this.tooltip.getEntries().size() * 28;
      return this.tooltip.getHidden() > 0 ? height + 10 : height;
   }

   public int getWidth(Font font) {
      int width = 0;

      for (AmmoStorageTooltip.Entry entry : this.tooltip.getEntries()) {
         width = Math.max(width, font.width(entry.getAmmoName()));
         width = Math.max(width, font.width(getCount(entry)));
      }

      if (this.tooltip.getHidden() > 0) {
         width = Math.max(width, font.width(this.getHidden()));
      }

      return width + 22;
   }

   public void renderText(Font font, int x, int y, Matrix4f matrix, BufferSource bufferSource) {
      int yOffset = y;

      for (AmmoStorageTooltip.Entry entry : this.tooltip.getEntries()) {
         font.drawInBatch(entry.getAmmoName(), x + 20, yOffset + 4, 16755200, false, matrix, bufferSource, DisplayMode.NORMAL, 0, 15728880);
         font.drawInBatch(getCount(entry), x + 20, yOffset + 15, 6710886, false, matrix, bufferSource, DisplayMode.NORMAL, 0, 15728880);
         yOffset += 28;
      }

      if (this.tooltip.getHidden() > 0) {
         font.drawInBatch(this.getHidden(), x, yOffset, 10395294, false, matrix, bufferSource, DisplayMode.NORMAL, 0, 15728880);
      }
   }

   public void renderImage(Font font, int x, int y, GuiGraphics guiGraphics) {
      int yOffset = y;

      for (AmmoStorageTooltip.Entry entry : this.tooltip.getEntries()) {
         guiGraphics.renderItem(entry.ammo(), x, yOffset + 5);
         yOffset += 28;
      }
   }

   private static Component getCount(AmmoStorageTooltip.Entry entry) {
      return Component.translatable("tooltip.tacz.ammo_box.count", new Object[]{entry.count()});
   }

   private Component getHidden() {
      return Component.translatable("container.shulkerBox.more", new Object[]{this.tooltip.getHidden()}).withStyle(ChatFormatting.ITALIC);
   }
}
