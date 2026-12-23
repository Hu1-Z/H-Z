package com.tacz.guns.client.renderer.item;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public final class ScreenItemVboContext {
   private static int depth;

   private ScreenItemVboContext() {
   }

   public static boolean isActive() {
      return depth > 0;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
   public static void beforeScreen(Pre event) {
      depth++;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void afterScreen(Post event) {
      if (depth > 0) {
         depth--;
      }
   }
}
