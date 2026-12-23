package com.mrcrayfish.furniture.refurbished.client.gui.toast;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.Toast.Visibility;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ItemToast implements Toast {
   public static final ResourceLocation TOAST_SPRITE = ResourceLocation.withDefaultNamespace("toast/advancement");
   private final Component title;
   private final Component description;
   private final ItemStack icon;

   public ItemToast(Component title, Component description, ItemStack icon) {
      this.title = title;
      this.description = description;
      this.icon = icon;
   }

   public Visibility render(GuiGraphics graphics, ToastComponent component, long time) {
      graphics.blitSprite(TOAST_SPRITE, 0, 0, this.width(), this.height());
      graphics.drawString(component.getMinecraft().font, this.title, 30, 7, -11534256, false);
      graphics.drawString(component.getMinecraft().font, this.description, 30, 18, -16777216, false);
      graphics.renderFakeItem(this.icon, 8, 8);
      return time < 5000L ? Visibility.SHOW : Visibility.HIDE;
   }
}
