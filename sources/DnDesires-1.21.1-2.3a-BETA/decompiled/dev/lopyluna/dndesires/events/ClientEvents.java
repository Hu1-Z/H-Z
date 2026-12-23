package dev.lopyluna.dndesires.events;

import dev.lopyluna.dndesires.compat.LoadedMods;
import dev.lopyluna.dndesires.compat.sable.FanSailParticles;
import dev.lopyluna.dndesires.content.items.HandheldKeyHandlerClient;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.InputEvent.Key;

@EventBusSubscriber(modid = "dndesires", value = Dist.CLIENT)
public class ClientEvents {
   @SubscribeEvent
   public static void onKeyInput(Key event) {
      if (Minecraft.getInstance().screen == null) {
         int key = event.getKey();
         boolean pressed = event.getAction() != 0;
         HandheldKeyHandlerClient.onKeyInput(key, pressed);
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!mc.isPaused() && mc.level != null && mc.player != null) {
         if (LoadedMods.SABLE) {
            FanSailParticles.tick();
         }
      } else {
         if (LoadedMods.SABLE) {
            FanSailParticles.clear();
         }
      }
   }
}
