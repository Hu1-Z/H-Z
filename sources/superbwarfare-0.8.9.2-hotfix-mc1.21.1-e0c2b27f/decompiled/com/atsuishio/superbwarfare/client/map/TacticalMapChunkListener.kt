package com.atsuishio.superbwarfare.client.map

import com.atsuishio.superbwarfare.config.server.MapConfig
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.level.ChunkEvent.Load
import net.neoforged.neoforge.event.level.LevelEvent.Unload

@EventBusSubscriber([Dist.CLIENT])
public object TacticalMapChunkListener {
   public fun isEnabled(): Boolean {
      var var1: Boolean
      try {
         val var4: Any = MapConfig.ENABLE_TACTICAL_MAP.get()
         var1 = var4 as java.lang.Boolean
      } catch (var3: Exception) {
         var1 = false
      }

      return var1
   }

   @SubscribeEvent
   public fun onChunkLoad(event: Load) {
      if (this.isEnabled()) {
         if (event.getLevel() is ClientLevel) {
            val chunk: ChunkAccess = event.getChunk()
            if (chunk is LevelChunk) {
               TacticalMapCache.INSTANCE.queueChunkUpdate(chunk as LevelChunk)
            }
         }
      }
   }

   @SubscribeEvent
   public fun onLevelLoad(event: net.neoforged.neoforge.event.level.LevelEvent.Load) {
      if (this.isEnabled()) {
         if (event.getLevel() is ClientLevel) {
            val worldId: java.lang.String = TacticalMapCache.INSTANCE.getWorldIdentifier()
            val var10000: LevelAccessor = event.getLevel()
            val var4: java.lang.String = (var10000 as ClientLevel).dimension().location().toString()
            TacticalMapCache.INSTANCE.initForDimension(var4, worldId)
         }
      }
   }

   @SubscribeEvent
   public fun onLevelUnload(event: Unload) {
      if (event.getLevel() is ClientLevel) {
         TacticalMapCache.INSTANCE.clear()
      }
   }
}
