package net.conczin.immersive_furniture.mixin.client;

import net.conczin.immersive_furniture.Client;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Screen.class)
public class ScreenMixin {
   @Inject(method = "handleComponentClicked", at = @At("HEAD"), cancellable = true)
   private void immersiveFurniture$handleComponentClicked(Style style, CallbackInfoReturnable<Boolean> cir) {
      if (style != null) {
         ClickEvent click = style.getClickEvent();
         if (click != null && click.getAction() == Action.RUN_COMMAND && "/immersive_furniture_refresh_atlas".equals(click.getValue())) {
            Client.refreshAtlas();
            cir.setReturnValue(true);
         } else if (click != null && click.getAction() == Action.RUN_COMMAND && "/immersive_furniture_increase_atlas".equals(click.getValue())) {
            Client.increaseAtlasSize();
            cir.setReturnValue(true);
         }
      }
   }
}
