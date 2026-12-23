package com.tacz.guns.client.gui.toast;

import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.Toast.Visibility;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class GunLevelUpToast implements Toast {
   private final Component title;
   private final Component subTitle;
   private final ItemStack icon;

   public GunLevelUpToast(ItemStack icon, Component titleComponent, @Nullable Component subtitle) {
      this.icon = icon;
      this.title = titleComponent;
      this.subTitle = subtitle;
   }

   @NotNull
   public Visibility render(@NotNull GuiGraphics gui, ToastComponent toastComponent, long timeSinceLastVisible) {
      return timeSinceLastVisible >= 5000L ? Visibility.HIDE : Visibility.SHOW;
   }
}
