package com.mrh0.createaddition.event;

import com.mrh0.createaddition.item.WireSpool;
import com.mrh0.createaddition.sound.CASoundScapes;
import com.mrh0.createaddition.util.ClientMinecraftWrapper;
import com.mrh0.createaddition.util.Util;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "createaddition", bus = Bus.GAME, value = Dist.CLIENT)
public class ClientEventHandler {
   public static boolean clientRenderHeldWire = false;

   @SubscribeEvent
   public static void playerRendererEvent(Post evt) {
      if (ClientMinecraftWrapper.getPlayer() != null) {
         ItemStack stack = ClientMinecraftWrapper.getPlayer().getInventory().getSelected();
         if (!stack.isEmpty()) {
            if (!WireSpool.isRemover(stack.getItem())) {
               clientRenderHeldWire = Util.getWireNodeOfSpools(stack) != null;
            }
         }
      }
   }

   @SubscribeEvent
   public static void tickSoundscapes(Post event) {
      CASoundScapes.tick();
   }

   @EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
   public static class ModBusEvents {
      @SubscribeEvent
      public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
         event.registerReloadListener(new ResourceReloadListener());
      }
   }
}
