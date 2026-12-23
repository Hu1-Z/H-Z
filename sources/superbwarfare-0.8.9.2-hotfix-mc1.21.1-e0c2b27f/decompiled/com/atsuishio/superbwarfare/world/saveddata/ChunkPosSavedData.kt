package com.atsuishio.superbwarfare.world.saveddata

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.ArrayList
import java.util.LinkedHashSet
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.TicketType
import net.minecraft.util.Unit
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedData.Factory
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.server.ServerStartedEvent
import net.neoforged.neoforge.event.server.ServerStoppingEvent

public class ChunkPosSavedData : SavedData {
   public final val chunkPositions: MutableSet<ChunkPos> = LinkedHashSet() as java.util.Set

   public open fun save(tag: CompoundTag, registries: Provider): CompoundTag {
      tag.put("Pos", this.savePos() as Tag)
      return tag
   }

   public fun savePos(): ListTag {
      val tag: ListTag = ListTag()

      for (pos in this.chunkPositions) {
         val var4: CompoundTag = CompoundTag()
         var4.putInt("X", pos.x)
         var4.putInt("Z", pos.z)
         tag.add(var4)
      }

      return tag
   }

   public fun loadPos(tag: ListTag) {
      val list: java.util.List = ArrayList()
      var t: Int = 0

      for (var4 in (tag as java.util.Collection).size()..t) {
         val var6: Tag = tag.get(t)
         val var10000: CompoundTag = var6 as? CompoundTag
         if ((var6 as? CompoundTag) != null) {
            list.add(ChunkPos(var10000.getInt("X"), var10000.getInt("Z")))
         }
      }

      this.chunkPositions.addAll(list)
   }

   public fun clearPos() {
      this.chunkPositions.clear()
   }

   @EventBusSubscriber
   public companion object {
      public const val FILE_ID: String = "superbwarfare_chunk_pos"

      public fun load(tag: CompoundTag): ChunkPosSavedData {
         val savedData: ChunkPosSavedData = ChunkPosSavedData()
         if (tag.contains("Pos", 9)) {
            val var10001: ListTag = tag.getList("Pos", 10)
            savedData.loadPos(var10001)
         }

         return savedData
      }

      @SubscribeEvent
      public fun posSavedDataOnServerStarted(event: ServerStartedEvent) {
         val server: MinecraftServer = event.getServer()
         if (VehicleConfig.VEHICLE_CHUNK_LOADING.get() as java.lang.Boolean) {
            for (level in server.getAllLevels()) {
               val var10000: ChunkPosSavedData = level.getDataStorage().get(Factory({ 
                  ChunkPosSavedData()
               }, { tag: CompoundTag, var1: Provider ->
                  val var10000: ChunkPosSavedData.Companion = ChunkPosSavedData.Companion
                  var10000.load(tag)
               }, null), "superbwarfare_chunk_pos") as ChunkPosSavedData
               if (var10000 != null) {
                  val posSet: java.util.Set = var10000.chunkPositions
                  if (!posSet.isEmpty()) {
                     for (pos in posSet) {
                        level.getChunkSource().addRegionTicket(TicketType.START, pos, 3, Unit.INSTANCE)
                     }

                     var10000.clearPos()
                     var10000.setDirty()
                  }
               }
            }
         }
      }

      @SubscribeEvent
      public fun posSavedDataOnServerStopping(event: ServerStoppingEvent) {
         val server: MinecraftServer = event.getServer()
         if (VehicleConfig.VEHICLE_CHUNK_LOADING.get() as java.lang.Boolean) {
            for (level in server.getAllLevels()) {
               val var10000: ChunkPosSavedData = level.getDataStorage().computeIfAbsent(Factory({ 
                  ChunkPosSavedData()
               }, { tag: CompoundTag, var1: Provider ->
                  val var10000: ChunkPosSavedData.Companion = ChunkPosSavedData.Companion
                  var10000.load(tag)
               }, null), "superbwarfare_chunk_pos") as ChunkPosSavedData
               if (var10000 != null) {
                  val var7: java.lang.Iterable = level.getAllEntities()
                  val list: java.util.List = SequencesKt.toList(SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(var7), { it: Entity ->
                     it is VehicleEntity && (it as VehicleEntity).computed().keepChunkLoaded
                  }), { it: Entity ->
                     it.chunkPosition()
                  }))
                  if (!list.isEmpty()) {
                     var10000.chunkPositions.addAll(list)
                     var10000.setDirty()
                  }
               }
            }
         }
      }
   }
}
