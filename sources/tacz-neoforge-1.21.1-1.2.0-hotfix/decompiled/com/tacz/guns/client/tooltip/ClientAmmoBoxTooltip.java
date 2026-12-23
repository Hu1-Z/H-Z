package com.tacz.guns.client.tooltip;

import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.inventory.tooltip.AmmoBoxTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class ClientAmmoBoxTooltip implements ClientTooltipComponent {
   private final ItemStack ammo;
   private final Component count;
   private final Component ammoName;

   public ClientAmmoBoxTooltip(AmmoBoxTooltip tooltip) {
      this.ammo = tooltip.getAmmo();
      ItemStack ammoBox = tooltip.getAmmoBox();
      if (ammoBox.getItem() instanceof IAmmoBox box && box.isCreative(ammoBox)) {
         this.count = Component.literal("∞");
      } else {
         this.count = Component.translatable("tooltip.tacz.ammo_box.count", new Object[]{tooltip.getCount()});
      }

      this.ammoName = this.ammo.getHoverName();
   }

   public int getHeight() {
      return 28;
   }

   public int getWidth(Font font) {
      return Math.max(font.width(this.ammoName), font.width(this.count)) + 22;
   }

   public void renderText(Font font, int pX, int pY, Matrix4f matrix4f, BufferSource bufferSource) {
      font.drawInBatch(this.ammoName, pX + 20, pY + 4, 16755200, false, matrix4f, bufferSource, DisplayMode.NORMAL, 0, 15728880);
      font.drawInBatch(this.count, pX + 20, pY + 15, 6710886, false, matrix4f, bufferSource, DisplayMode.NORMAL, 0, 15728880);
   }

   public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
      pGuiGraphics.renderItem(this.ammo, pX, pY + 5);
   }
}
