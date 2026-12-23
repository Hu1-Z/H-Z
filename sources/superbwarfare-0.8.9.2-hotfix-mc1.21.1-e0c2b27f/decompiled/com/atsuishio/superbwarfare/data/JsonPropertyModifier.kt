package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.tools.JsonUtil
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension

@SourceDebugExtension(["SMAP\nJsonPropertyModifier.kt\nKotlin\n*S Kotlin\n*F\n+ 1 JsonPropertyModifier.kt\ncom/atsuishio/superbwarfare/data/JsonPropertyModifier\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,63:1\n1208#2,2:64\n1236#2,4:66\n*S KotlinDebug\n*F\n+ 1 JsonPropertyModifier.kt\ncom/atsuishio/superbwarfare/data/JsonPropertyModifier\n*L\n43#1:64,2\n43#1:66,4\n*E\n"])
public class JsonPropertyModifier<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA>(props: List<Prop<Any, Any, *, *, *>>? = null) :
   OldPropertyModifier<DATA, DEFAULT_DATA>,
   PropertyModifier<DATA, DEFAULT_DATA> {
   public final val props: List<Prop<Any, Any, *, *, *>>?
   private final var obj: JsonObject?
   private final var str: String?

   private final val propsMap: Map<String, Prop<Any, Any, *, *, *>>
      private final get() {
         return this.propsMap$delegate.getValue() as MutableMap<java.lang.String, Prop<DATA, DEFAULT_DATA, *, *, *>>
      }


   init {
      this.props = props
      this.propsMap$delegate = LazyKt.lazy(
         { 
            val var10000: java.util.Map
            if (`this$0`.props != null) {
               val `$this$associateBy$iv`: java.lang.Iterable = `this$0`.props
               val `destination$iv$iv`: java.util.Map = LinkedHashMap(
                  RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(`this$0`.props, 10)), 16)
               )

               for (`element$iv$iv` in `$this$associateBy$iv`) {
                  `destination$iv$iv`.put((`element$iv$iv` as Prop).serializationName, `element$iv$iv`)
               }

               var10000 = `destination$iv$iv`
            } else {
               var10000 = MapsKt.emptyMap()
            }

            var10000
         }
      )
   }

   public fun update(`object`: JsonObject?) {
      this.obj = `object`
      this.str = null
   }

   public fun update(string: String?) {
      if (string != null && string.length() != 0 && !(string == this.str)) {
         this.str = string

         try {
            this.update(DataLoader.GSON.fromJson(string, JsonObject.class) as JsonObject)
         } catch (var3: Exception) {
            Mod.LOGGER.error("Failed to parse string prop modifier: {}", string, var3)
         }
      }
   }

   public override fun computeProperties(data: Any, rawData: Any): Any {
      if (this.obj != null) {
         var var10000: JsonObject = this.obj
         if (!var10000.isEmpty()) {
            val dataJson: JsonObject = DataLoader.GSON.toJsonTree(rawData).getAsJsonObject()
            var10000 = this.obj

            for (entry in var10000.entrySet()) {
               dataJson.add(entry.getKey() as java.lang.String, entry.getValue() as JsonElement)
            }

            val var7: Gson = DataLoader.GSON
            val var10001: JsonElement = dataJson as JsonElement
            return (DEFAULT_DATA)var7.fromJson(var10001, rawData.getClass())
         }
      }

      return (DEFAULT_DATA)rawData
   }

   public override fun modifyProperty(modifier: PMC<Any, Any>) {
      val var4: kotlinx.serialization.json.JsonElement = if (this.obj != null) JsonUtil.toKxJson(this.obj as JsonElement) else null
      val var10000: kotlinx.serialization.json.JsonObject = var4 as? kotlinx.serialization.json.JsonObject
      if ((var4 as? kotlinx.serialization.json.JsonObject) != null) {
         for (var12 in (var10000 as java.util.Map).entrySet()) {
            val key: java.lang.String = var12.getKey() as java.lang.String
            val value: kotlinx.serialization.json.JsonElement = var12.getValue() as kotlinx.serialization.json.JsonElement
            val var13: Prop = this.propsMap.get(key)
            if (var13 != null) {
               val prop: Prop = var13

               var var9: Any
               try {
                  val var14: Any = prop.deserialize(value)
                  var9 = var14
               } catch (var11: Exception) {
                  Mod.LOGGER.error("Failed to deserialize prop: {}", value, var11)
               }

               modifier.set(var13, var9)
            }
         }
      }
   }

   fun JsonPropertyModifier() {
      this(null, 1, null)
   }
}
