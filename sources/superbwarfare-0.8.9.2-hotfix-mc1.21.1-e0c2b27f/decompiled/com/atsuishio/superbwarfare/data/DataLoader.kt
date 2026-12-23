package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.network.message.receive.DataSyncMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.SerializersKt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonBuilder
import kotlinx.serialization.json.JsonKt
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.event.AddReloadListenerEvent
import net.neoforged.neoforge.event.OnDatapackSyncEvent
import org.jetbrains.annotations.NotNull

@EventBusSubscriber(modid = "superbwarfare")
@SourceDebugExtension(["SMAP\nDataLoader.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DataLoader.kt\ncom/atsuishio/superbwarfare/data/DataLoader\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n+ 4 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n*L\n1#1,181:1\n1563#2:182\n1634#2,3:183\n536#3:186\n521#3,6:187\n216#4,2:193\n*S KotlinDebug\n*F\n+ 1 DataLoader.kt\ncom/atsuishio/superbwarfare/data/DataLoader\n*L\n131#1:182\n131#1:183,3\n162#1:186\n162#1:187,6\n162#1:193,2\n*E\n"])
public object DataLoader {
   @JvmField
   @NotNull
   public final val GSON: Gson

   public final val JSON: Json = JsonKt.Json$default(null, { $this$Json: JsonBuilder ->
      `$this$Json`.setLenient(true)
      `$this$Json`.setIgnoreUnknownKeys(true)
      `$this$Json`.setSerializersModule(serializersModule)
      `$this$Json`.setAllowTrailingComma(true)
      `$this$Json`.setAllowSpecialFloatingPointValues(true)
      Unit.INSTANCE
   }, 1, null)

   @JvmField
   @NotNull
   public final val JSON_OBJECT_CACHE: LoadingCache<Any, JsonObject>

   public final val LOADED_DATA: MutableMap<String, com.atsuishio.superbwarfare.data.DataLoader.GeneralData<*>> = LinkedHashMap() as java.util.Map
   public final val LOADED_RESOURCE: MutableMap<String, com.atsuishio.superbwarfare.data.DataLoader.GeneralData<*>> = LinkedHashMap() as java.util.Map
   public final val SERVER_LISTENER: ComplexJsonResourceReloadListener = ComplexJsonResourceReloadListener(LOADED_DATA)
   public final val CLIENT_LISTENER: ComplexJsonResourceReloadListener = ComplexJsonResourceReloadListener(LOADED_RESOURCE)

   @SubscribeEvent
   public fun addDataReloadListener(event: AddReloadListenerEvent) {
      event.addListener(SERVER_LISTENER as PreparableReloadListener)
   }

   @JvmOverloads
   public fun <T> createData(
      directory: String,
      clazz: Class<T>,
      synced: Boolean = false,
      isKtData: Boolean = false,
      onReload: Consumer<Map<String, Any>>? = null
   ): DataMap<T> {
      val data: DataLoader.GeneralData = LOADED_DATA.get(directory)
      if (data != null) {
         val var10000: DataMap = data.proxyMap
         return var10000
      } else {
         val proxyMap: DataMap = DataMap(directory, LOADED_DATA)
         LOADED_DATA.put(directory, DataLoader.GeneralData(clazz, proxyMap, HashMap<>(), synced, isKtData, onReload))
         return proxyMap
      }
   }

   @JvmOverloads
   public fun <T> createResource(directory: String, clazz: Class<T>, isKtData: Boolean = false, onReload: Consumer<Map<String, Any>>? = null): DataMap<T> {
      val resource: DataLoader.GeneralData = LOADED_RESOURCE.get(directory)
      if (resource != null) {
         val var10000: DataMap = resource.proxyMap
         return var10000
      } else {
         val proxyMap: DataMap = DataMap(directory, LOADED_RESOURCE)
         LOADED_RESOURCE.put(directory, DataLoader.GeneralData(clazz, proxyMap, HashMap<>(), false, isKtData, onReload))
         return proxyMap
      }
   }

   @JvmStatic
   public fun createCommonBuilder(): GsonBuilder {
      val var10000: GsonBuilder = GsonBuilder()
         .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
         .setLenient()
         .serializeSpecialFloatingPointValues()
         .registerTypeAdapter(Vec2::class.java, Vec2Adapter())
         .registerTypeAdapter(Vec3::class.java, Vec3Adapter())
         .registerTypeAdapter(ResourceLocation::class.java, ResourceLocationAdapter())
         .registerTypeAdapter(SoundEvent::class.java, SoundEventAdapter())
         .registerTypeAdapter(ModColor::class.java, ModColor.ModColorAdapter())
         .registerTypeAdapter(StringOrVec3::class.java, StringOrVec3.StringOrVec3Adapter())
         .registerTypeAdapter(CollisionLevel.Limit::class.java, CollisionLevel.LimitAdapter())
         .registerTypeAdapterFactory(ObjectToList.AdapterFactory())
         .registerTypeAdapterFactory(StringToObject.AdapterFactory())
         return var10000
   }

   @JvmStatic
   public fun processValue(value: Any?): Any? {
      val var10000: Any
      if (value is ObjectToList) {
         val `$this$mapTo$iv$iv`: java.lang.Iterable = (value as ObjectToList).list
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault((value as ObjectToList).list, 10))

         for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
            `destination$iv$iv`.add(processValue(`item$iv$iv`))
         }

         var10000 = `destination$iv$iv` as java.util.List
      } else {
         var10000 = if (value is StringToObject) processValue((value as StringToObject).value) else value
      }

      return var10000
   }

   @SubscribeEvent
   public fun onDataPackSync(event: OnDatapackSyncEvent) {
      val server: MinecraftServer = event.getPlayerList().getServer()
      val `$this$filterTo$iv$iv`: java.util.Map = LOADED_DATA
      val `element$iv`: java.util.Map = LinkedHashMap()

      for (key in `$this$filterTo$iv$iv`.entrySet()) {
         if ((key.getValue() as DataLoader.GeneralData).synced) {
            `element$iv`.put(key.getKey(), key.getValue())
         }
      }

      for (var17 in `element$iv`.entrySet()) {
         val var22: DataSyncMessage = DataSyncMessage(var17.getKey() as java.lang.String, (var17.getValue() as DataLoader.GeneralData).serializeToString())
         val var12: java.util.Iterator = event.getRelevantPlayers().iterator()

         while (var12.hasNext()) {
            val player: ServerPlayer = var12.next() as ServerPlayer
            if (!server.isSingleplayerOwner(player.getGameProfile())) {
               MinecraftUtil.sendPacket(player as Player, var22)
            }
         }
      }
   }

   @JvmOverloads
   fun <T> createData(directory: java.lang.String, clazz: Class<T>, synced: Boolean, isKtData: Boolean): DataMap<T> {
      createData$default(this, directory, clazz, synced, isKtData, null, 16, null)
   }

   @JvmOverloads
   fun <T> createData(directory: java.lang.String, clazz: Class<T>, synced: Boolean): DataMap<T> {
      createData$default(this, directory, clazz, synced, false, null, 24, null)
   }

   @JvmOverloads
   fun <T> createData(directory: java.lang.String, clazz: Class<T>): DataMap<T> {
      createData$default(this, directory, clazz, false, false, null, 28, null)
   }

   @JvmOverloads
   fun <T> createResource(directory: java.lang.String, clazz: Class<T>, isKtData: Boolean): DataMap<T> {
      createResource$default(this, directory, clazz, isKtData, null, 8, null)
   }

   @JvmOverloads
   fun <T> createResource(directory: java.lang.String, clazz: Class<T>): DataMap<T> {
      createResource$default(this, directory, clazz, false, null, 12, null)
   }

   @JvmStatic
   fun {
      val var10000: Gson = createCommonBuilder().create()
      GSON = var10000
      val var0: LoadingCache = CacheBuilder.newBuilder().weakKeys().build(object : CacheLoader<Any, JsonObject> {
         public open fun load(obj: Any): JsonObject {
            val var10000: JsonObject = DataLoader.GSON.toJsonTree(obj).getAsJsonObject()
            var10000
         }
      })
      JSON_OBJECT_CACHE = var0
   }

   @EventBusSubscriber(modid = "superbwarfare")
   internal object ClientReloadListener {
      @SubscribeEvent
      public fun addResourceReloadListener(event: RegisterClientReloadListenersEvent) {
         event.registerReloadListener(DataLoader.INSTANCE.CLIENT_LISTENER as PreparableReloadListener)
      }
   }

   public data class GeneralData<T>(type: Class<*>,
      proxyMap: DataMap<Any>,
      dataMap: HashMap<String, Any>,
      synced: Boolean,
      isKtData: Boolean = false,
      onReload: Consumer<Map<String, Any>>?
   ) {
      public final val type: Class<*>
      public final val proxyMap: DataMap<Any>
      public final val dataMap: HashMap<String, Any>
      public final val synced: Boolean
      public final val isKtData: Boolean
      public final val onReload: Consumer<Map<String, Any>>?

      public final val mapType: TypeToken<*>
         public final get() {
            return this.mapType$delegate.getValue() as TypeToken<*>
         }


      init {
         this.type = type
         this.proxyMap = proxyMap
         this.dataMap = dataMap
         this.synced = synced
         this.isKtData = isKtData
         this.onReload = onReload
         this.mapType$delegate = LazyKt.lazy({ 
            val var2: TypeToken = TypeToken.getParameterized(HashMap::class.java, arrayOf(java.lang.String.class, `this$0`.type))
            var2
         })
      }

      public fun serializeToString(): String {
         val var1: java.lang.String
         if (this.isKtData) {
            val var10000: Json = DataLoader.INSTANCE.JSON
            val var10001: Type = this.mapType.getType()
            var1 = var10000.encodeToString(SerializersKt.serializer(var10001) as SerializationStrategy, this.dataMap)
         } else {
            var1 = DataLoader.GSON.toJson(this.dataMap)
         }

         return var1
      }

      public operator fun component1(): Class<*> {
         return this.type
      }

      public operator fun component2(): DataMap<Any> {
         return this.proxyMap
      }

      public operator fun component3(): HashMap<String, Any> {
         return this.dataMap
      }

      public operator fun component4(): Boolean {
         return this.synced
      }

      public operator fun component5(): Boolean {
         return this.isKtData
      }

      public operator fun component6(): Consumer<Map<String, Any>>? {
         return this.onReload
      }

      public fun copy(
         type: Class<*> = this.type,
         proxyMap: DataMap<Any> = this.proxyMap,
         dataMap: HashMap<String, Any> = this.dataMap,
         synced: Boolean = this.synced,
         isKtData: Boolean = this.isKtData,
         onReload: Consumer<Map<String, Any>>? = this.onReload
      ): com.atsuishio.superbwarfare.data.DataLoader.GeneralData<Any> {
         return DataLoader.GeneralData<>(type, proxyMap, dataMap, synced, isKtData, onReload)
      }

      public override fun toString(): String {
         return "GeneralData(type=${this.type}, proxyMap=${this.proxyMap}, dataMap=${this.dataMap}, synced=${this.synced}, isKtData=${this.isKtData}, onReload=${this.onReload})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.type.hashCode() * 31 + this.proxyMap.hashCode()) * 31 + this.dataMap.hashCode()) * 31 + java.lang.Boolean.hashCode(this.synced)) * 31
                     + java.lang.Boolean.hashCode(this.isKtData)
               )
               * 31
            + (if (this.onReload == null) 0 else this.onReload.hashCode())
         }

      public override operator fun equals(other: Any?): Boolean {
         label52@
         if (this === other) {
            return true
         } else {
            return other is DataLoader.GeneralData
               && this.type == (other as DataLoader.GeneralData).type
               && this.proxyMap == (other as DataLoader.GeneralData).proxyMap
               && this.dataMap == (other as DataLoader.GeneralData).dataMap
               && this.synced == (other as DataLoader.GeneralData).synced
               && this.isKtData == (other as DataLoader.GeneralData).isKtData
               && this.onReload == (other as DataLoader.GeneralData).onReload
            }
      }
   }
}
