package com.tacz.guns.client.event;

import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.client.gui.GunSmithTableScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent.Pre;

@EventBusSubscriber(Dist.CLIENT)
public class PreventsHotbarEvent {
   @SubscribeEvent
   public static void onRenderHotbarEvent(Pre event) {
      Screen screen = Minecraft.getInstance().screen;
      if (screen instanceof GunSmithTableScreen) {
         event.setCanceled(true);
      } else {
         if (screen instanceof GunRefitScreen) {
            event.setCanceled(true);
         }
      }
   }
}
