package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.Config;
import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "explosionoverhaul", bus = Bus.GAME, value = Dist.CLIENT)
public class FirstTimeSetupHandler {
   private static boolean hasChecked = false;
   private static boolean pendingShowIntro = false;

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!hasChecked && mc.screen instanceof TitleScreen) {
         hasChecked = true;
         ExplosionOverhaul.LOGGER.info("Detected TitleScreen on client, hasChecked=true");
         if (Config.isFirstLaunch()) {
            pendingShowIntro = true;
         }
      }

      if (pendingShowIntro) {
         if (mc.screen instanceof TitleScreen) {
            pendingShowIntro = false;
            ExplosionOverhaul.LOGGER.info("Showing IntroSplashScreen (first launch)");
            mc.setScreen(new IntroSplashScreen());
         }
      }
   }

   static {
      ExplosionOverhaul.LOGGER.info("FirstTimeSetupHandler class loaded (waiting for TitleScreen)");
   }
}
