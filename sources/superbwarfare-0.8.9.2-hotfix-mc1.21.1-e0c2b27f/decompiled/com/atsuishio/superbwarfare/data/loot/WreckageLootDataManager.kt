package com.atsuishio.superbwarfare.data.loot

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.tools.JsonUtil
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.entity.EntityType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.AddReloadListenerEvent

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nWreckageLootDataManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 WreckageLootDataManager.kt\ncom/atsuishio/superbwarfare/data/loot/WreckageLootDataManager\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 Json.kt\nkotlinx/serialization/json/JsonKt\n*L\n1#1,52:1\n216#2:53\n217#2:55\n335#3:54\n*S KotlinDebug\n*F\n+ 1 WreckageLootDataManager.kt\ncom/atsuishio/superbwarfare/data/loot/WreckageLootDataManager\n*L\n29#1:53\n29#1:55\n32#1:54\n*E\n"])
public object WreckageLootDataManager : SimpleJsonResourceReloadListener(Gson(), "sbw/loot") {
   private final val data: MutableMap<ResourceLocation, WreckageLootData> = LinkedHashMap() as java.util.Map

   protected open fun apply(pObject: Map<ResourceLocation, JsonElement>, pResourceManager: ResourceManager, pProfiler: ProfilerFiller) {
      data.clear()

      for (`element$iv` in pObject.entrySet()) {
         val id: ResourceLocation = `element$iv`.getKey() as ResourceLocation
         val json: JsonElement = `element$iv`.getValue() as JsonElement

         try {
            val var12: JsonObject = json.getAsJsonObject()
            val `$this$decodeFromJsonElement$iv`: Json = Json.Default as Json
            val `json$iv`: kotlinx.serialization.json.JsonElement = JsonUtil.toKxJson(var12 as JsonElement)
            `$this$decodeFromJsonElement$iv`.getSerializersModule()
            data.put(
               id,
               `$this$decodeFromJsonElement$iv`.decodeFromJsonElement(WreckageLootData.Companion.serializer() as DeserializationStrategy, `json$iv`) as WreckageLootData
            )
         } catch (var17: Exception) {
            Mod.LOGGER.error("Failed to load wreckage loot data for {}", id)
         }
      }
   }

   public fun getLootData(id: ResourceLocation): WreckageLootData? {
      return data.get(id)
   }

   public fun getLootData(type: EntityType<*>): WreckageLootData? {
      return data.get(BuiltInRegistries.ENTITY_TYPE.getKey(type))
   }

   @SubscribeEvent
   public fun onAddReloadListeners(event: AddReloadListenerEvent) {
      event.addListener(this as PreparableReloadListener)
   }
}
