package com.tacz.guns.event;

import com.tacz.guns.config.common.OtherConfig;
import com.tacz.guns.util.HitboxHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post;

@EventBusSubscriber
public class HitboxHelperEvent {
   @SubscribeEvent(receiveCanceled = true)
   public static void onPlayerTick(Post event) {
      if ((Boolean)OtherConfig.SERVER_HITBOX_LATENCY_FIX.get()) {
         if (event.getEntity() instanceof ServerPlayer player) {
            HitboxHelper.onPlayerTick(player);
         }
      }
   }

   @SubscribeEvent(receiveCanceled = true)
   public static void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      HitboxHelper.onPlayerLoggedOut(event.getEntity());
   }
}
