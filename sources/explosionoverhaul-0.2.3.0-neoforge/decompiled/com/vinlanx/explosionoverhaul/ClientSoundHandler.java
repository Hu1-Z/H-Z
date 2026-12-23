package com.vinlanx.explosionoverhaul;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

public class ClientSoundHandler {
   private static boolean suppressVanillaExplosionSound = false;
   private static int suppressionTicksRemaining = 0;

   public static void setSuppressVanillaExplosionSound(boolean suppress, int durationTicks) {
      suppressVanillaExplosionSound = suppress;
      suppressionTicksRemaining = durationTicks;
   }

   @SubscribeEvent
   public void onClientTick(Post event) {
      if (suppressionTicksRemaining > 0) {
         suppressionTicksRemaining--;
      } else if (suppressionTicksRemaining == 0 && suppressVanillaExplosionSound) {
         suppressVanillaExplosionSound = false;
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onExplosionSound(PlaySoundEvent event) {
      if (event.getSound() != null && event.getSound().getLocation().getPath().equals("entity.generic.explode") && suppressVanillaExplosionSound) {
         event.setSound(null);
      }
   }
}
