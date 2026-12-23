package com.vinlanx.explosionoverhaul.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "explosionoverhaul", bus = Bus.GAME, value = Dist.CLIENT)
public class IntroMusicTickHandler {
   private static long lastTickTime = System.currentTimeMillis();

   @SubscribeEvent
   public static void onClientTick(Post event) {
      IntroMusicManager musicManager = IntroMusicManager.getInstance();
      if (musicManager.isPlaying() || musicManager.isFadingOut()) {
         long currentTime = System.currentTimeMillis();
         float deltaTime = (float)(currentTime - lastTickTime) / 1000.0F;
         lastTickTime = currentTime;
         musicManager.tick(deltaTime);
      }
   }
}
