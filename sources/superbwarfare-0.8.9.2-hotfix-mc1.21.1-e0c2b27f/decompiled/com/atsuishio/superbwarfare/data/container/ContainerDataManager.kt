package com.atsuishio.superbwarfare.data.container

import com.atsuishio.superbwarfare.Mod
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import it.unimi.dsi.fastutil.Pair
import java.util.ArrayList
import java.util.HashMap
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.AddReloadListenerEvent

@EventBusSubscriber
@SourceDebugExtension(["SMAP\nContainerDataManager.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContainerDataManager.kt\ncom/atsuishio/superbwarfare/data/container/ContainerDataManager\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,56:1\n216#2,2:57\n*S KotlinDebug\n*F\n+ 1 ContainerDataManager.kt\ncom/atsuishio/superbwarfare/data/container/ContainerDataManager\n*L\n25#1:57,2\n*E\n"])
public object ContainerDataManager : SimpleJsonResourceReloadListener(Gson(), "sbw/containers") {
   private final val containerData: MutableMap<ResourceLocation, MutableList<Pair<String, Int>>> = HashMap() as java.util.Map

   protected open fun apply(pObject: MutableMap<ResourceLocation, JsonElement>, manager: ResourceManager, profiler: ProfilerFiller) {
      containerData.clear()

      for (`element$iv` in pObject.entrySet()) {
         val id: ResourceLocation = `element$iv`.getKey() as ResourceLocation
         val json: JsonElement = `element$iv`.getValue() as JsonElement

         try {
            val var12: JsonObject = json.getAsJsonObject()
            val list: java.util.List = ArrayList()
            val var10000: java.util.Iterator = var12.getAsJsonArray("List").iterator()
            val var15: java.util.Iterator = var10000

            while (var15.hasNext()) {
               val arr: JsonElement = var15.next() as JsonElement
               if (arr.isJsonObject()) {
                  val obj2: JsonObject = arr.getAsJsonObject()
                  val var10001: Pair = Pair.of(obj2.get("Type").getAsString(), obj2.get("Weight").getAsInt())
                  list.add(var10001)
               } else {
                  val var21: Pair = Pair.of(arr.getAsString(), 1)
                  list.add(var21)
               }
            }

            containerData.put(id, list)
         } catch (var20: Exception) {
            Mod.LOGGER.error("Failed to load container data for {}", id)
         }
      }
   }

   public fun getEntityTypes(id: ResourceLocation): MutableList<Pair<String, Int>> {
      var var10000: java.util.List = containerData.get(id)
      if (var10000 == null) {
         var10000 = ArrayList()
      }

      return var10000
   }

   @SubscribeEvent
   public fun onAddReloadListeners(event: AddReloadListenerEvent) {
      event.addListener(this as PreparableReloadListener)
   }
}
