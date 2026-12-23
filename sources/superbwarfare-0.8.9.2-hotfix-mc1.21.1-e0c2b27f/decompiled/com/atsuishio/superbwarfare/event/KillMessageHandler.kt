package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.tools.LivingKillRecord
import java.util.ArrayDeque
import java.util.Queue
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post

@EventBusSubscriber([Dist.CLIENT])
public object KillMessageHandler {
   public final val QUEUE: Queue<LivingKillRecord> = ArrayDeque() as Queue

   @SubscribeEvent
   public fun onClientTick(event: Post) {
      for (record in QUEUE) {
         if (!record.freeze || record.tick < 3) {
            record.tick = record.tick + 1
            if (record.fastRemove && record.tick >= 82 || record.tick >= 100) {
               QUEUE.poll()
            }
         }
      }
   }
}
