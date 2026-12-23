package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.LoadingDataEvent
import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent
import com.atsuishio.superbwarfare.data.DataLoader.GeneralData
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.io.BufferedReader
import java.io.Closeable
import java.util.HashMap
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializersKt
import net.minecraft.resources.FileToIdConverter
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.profiling.ProfilerFiller

@SourceDebugExtension(["SMAP\nComplexJsonResourceReloadListener.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ComplexJsonResourceReloadListener.kt\ncom/atsuishio/superbwarfare/data/ComplexJsonResourceReloadListener\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,85:1\n216#2,2:86\n*S KotlinDebug\n*F\n+ 1 ComplexJsonResourceReloadListener.kt\ncom/atsuishio/superbwarfare/data/ComplexJsonResourceReloadListener\n*L\n19#1:86,2\n*E\n"])
public class ComplexJsonResourceReloadListener(data: MutableMap<String, GeneralData<*>>) : SimplePreparableReloadListener<Object> {
   private final val data: MutableMap<String, GeneralData<*>>

   init {
      this.data = data
   }

   protected open fun prepare(resourceManager: ResourceManager, profiler: ProfilerFiller): Any {
      for (`element$iv` in this.data.entrySet()) {
         val name: java.lang.String = `element$iv`.getKey() as java.lang.String
         val value: DataLoader.GeneralData = `element$iv`.getValue() as DataLoader.GeneralData
         val map: HashMap = value.dataMap
         map.clear()
         val converter: FileToIdConverter = FileToIdConverter.json(name)

         for (entry in converter.listMatchingResources(resourceManager).entrySet()) {
            val location: ResourceLocation = entry.getKey() as ResourceLocation
            val pathLocation: ResourceLocation = converter.fileToId(location)

            try {
               val var32: Closeable = (entry.getValue() as Resource).openAsReader()
               var exception: java.lang.Throwable = null

               try {
                  val reader: BufferedReader = var32 as BufferedReader
                  val var10000: java.lang.String = pathLocation.toString()
                  var jsonStr: java.lang.String = SequencesKt.joinToString$default(
                     TextStreamsKt.lineSequence(reader), "\n", null, null, 0, null, null, 62, null
                  )
                  val jsonEvent: LoadingJsonEvent = LoadingJsonEvent(var10000, jsonStr)
                  MinecraftUtil.postEvent(jsonEvent)
                  if (!jsonEvent.isCanceled()) {
                     jsonStr = jsonEvent.jsonStr
                  }

                  var data: Any = if (value.isKtData)
                     DataLoader.INSTANCE.JSON.decodeFromString(SerializersKt.serializer(value.type) as DeserializationStrategy, jsonStr)
                     else
                     DataLoader.GSON.fromJson(jsonStr, value.type)
                     if (data is IDBasedData) {
                     (data as IDBasedData).setId(var10000)
                  }

                  if (data is DefaultGunData) {
                     val event: LoadingDataEvent.Gun = LoadingDataEvent.Gun(var10000, data as DefaultGunData)
                     MinecraftUtil.postEvent(event)
                     if (!event.isCanceled()) {
                        data = event.getData()
                     }
                  }

                  if (data is DefaultVehicleData) {
                     val var34: LoadingDataEvent.Vehicle = LoadingDataEvent.Vehicle(var10000, data as DefaultVehicleData)
                     MinecraftUtil.postEvent(var34)
                     if (!var34.isCanceled()) {
                        data = var34.getData()
                     }
                  }

                  val var33: Any = map.put(var10000, data)
               } catch (var29: java.lang.Throwable) {
                  exception = var29
                  throw var29
               } finally {
                  CloseableKt.closeFinally(var32, exception)
               }
            } catch (var31: Exception) {
               Mod.LOGGER.error("Couldn't parse data file {} from {}", pathLocation, location, var31)
            }
         }

         val var35: Consumer = value.onReload
         if (var35 != null) {
            var35.accept(map)
         }
      }

      return NULL
   }

   protected open fun apply(obj: Any, resourceManager: ResourceManager, profiler: ProfilerFiller) {
   }

   public companion object {
      private final val NULL: Any
   }
}
