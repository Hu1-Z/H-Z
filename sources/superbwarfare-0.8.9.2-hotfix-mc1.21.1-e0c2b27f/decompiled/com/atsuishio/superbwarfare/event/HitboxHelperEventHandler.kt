package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.tools.HitboxHelper
import net.minecraft.world.entity.player.Player
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent
import net.neoforged.neoforge.event.tick.PlayerTickEvent.Post

@EventBusSubscriber
public object HitboxHelperEventHandler {
   @SubscribeEvent(receiveCanceled = true)
   public fun onPlayerTick(event: Post) {
      if (FMLEnvironment.dist === Dist.DEDICATED_SERVER) {
         val var10000: HitboxHelper = HitboxHelper.INSTANCE
         val var10001: Player = event.getEntity()
         var10000.onPlayerTick(var10001)
      }
   }

   @SubscribeEvent(receiveCanceled = true)
   public fun onPlayerLoggedOut(event: PlayerLoggedOutEvent) {
      val var10000: HitboxHelper = HitboxHelper.INSTANCE
      val var10001: Player = event.getEntity()
      var10000.onPlayerLoggedOut(var10001)
   }
}
