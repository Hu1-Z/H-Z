package com.atsuishio.superbwarfare.world.saveddata

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.message.receive.TDMSyncMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.google.common.collect.Sets
import java.util.HashSet
import kotlin.jvm.internal.TypeIntrinsics
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedData.Factory
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent

public class TDMSavedData : SavedData {
   public final val entities: MutableSet<String>

   public constructor()  {
      val var10001: HashSet = Sets.newHashSet()
      this.entities = var10001
   }

   public constructor(entities: Collection<String>)  {
      val var10001: HashSet = Sets.newHashSet()
      this.entities = var10001
      this.entities.addAll(entities)
   }

   public open fun save(tag: CompoundTag, registries: Provider): CompoundTag {
      tag.put("Entities", this.saveEntities() as Tag)
      return tag
   }

   private fun saveEntities(): ListTag {
      val tags: ListTag = ListTag()

      for (s in this.entities) {
         tags.add(StringTag.valueOf(s))
      }

      return tags
   }

   private fun loadEntities(pTagList: ListTag) {
      var i: Int = 0

      for (var3 in (pTagList as java.util.Collection).size()..i) {
         val var10000: java.util.Set = this.entities
         val var10001: java.lang.String = pTagList.getString(i)
         var10000.add(var10001)
      }
   }

   public fun addEntity(entity: String?): Boolean {
      val var10000: java.util.Set = this.entities
      return var10000.add(entity)
   }

   public fun removeEntity(entity: String?): Boolean {
      return TypeIntrinsics.asMutableCollection(this.entities).remove(entity)
   }

   public fun containsEntity(entity: String?): Boolean {
      return CollectionsKt.contains(this.entities, entity)
   }

   public fun sync() {
      this.setDirty()
      val var10002: HashSet = Sets.newHashSet(this.entities)
      MinecraftUtil.sendPacketToAll(TDMSyncMessage(var10002))
   }

   @EventBusSubscriber
   public companion object {
      public const val FILE_ID: String = "superbwarfare_tdm"

      public fun load(pCompoundTag: CompoundTag): TDMSavedData {
         val tdmSavedData: TDMSavedData = TDMSavedData()
         if (pCompoundTag.contains("Entities", 9)) {
            val var10001: ListTag = pCompoundTag.getList("Entities", 8)
            tdmSavedData.loadEntities(var10001)
         }

         return tdmSavedData
      }

      public fun enabledTDM(entity: Entity): Boolean {
         val level: Level = entity.level()
         return if (level is ServerLevel)
            ((level as ServerLevel).getDataStorage().computeIfAbsent(Factory({ 
               TDMSavedData()
            }, { tag: CompoundTag, var1: Provider ->
               val var10000: TDMSavedData.Companion = TDMSavedData.Companion
               var10000.load(tag)
            }, null), "superbwarfare_tdm") as TDMSavedData).containsEntity(entity.getStringUUID())
            else
            ClientEventHandler.tdmSavedData.containsEntity(entity.getStringUUID())
         }

      @SubscribeEvent
      public fun onPlayerLoggedIn(event: PlayerLoggedInEvent) {
         val data: Player = event.getEntity()
         val var10000: ServerPlayer = data as? ServerPlayer
         if ((data as? ServerPlayer) != null) {
            val level: Level = var10000.level()
            if (level is ServerLevel) {
               val var5: TDMSavedData = (level as ServerLevel).getDataStorage().get(Factory({ 
                  TDMSavedData()
               }, { tag: CompoundTag, var1: Provider ->
                  val var10000: TDMSavedData.Companion = TDMSavedData.Companion
                  var10000.load(tag)
               }, null), "superbwarfare_tdm") as TDMSavedData
               if (var5 != null) {
                  val var6: Player = var10000 as Player
                  val var10003: HashSet = Sets.newHashSet(var5.entities)
                  MinecraftUtil.sendPacketTo(var6, TDMSyncMessage(var10003))
               }
            }
         }
      }
   }
}
