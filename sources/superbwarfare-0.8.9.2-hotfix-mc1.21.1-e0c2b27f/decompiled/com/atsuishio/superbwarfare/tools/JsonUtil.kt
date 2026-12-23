@file:JvmName(name = "JsonUtil")
@file:SourceDebugExtension(["SMAP\nJsonUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 JsonUtil.kt\ncom/atsuishio/superbwarfare/tools/JsonUtil\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 JsonElementBuilders.kt\nkotlinx/serialization/json/JsonElementBuildersKt\n*L\n1#1,109:1\n216#2,2:110\n1869#3,2:112\n29#4,3:114\n52#4,3:117\n*S KotlinDebug\n*F\n+ 1 JsonUtil.kt\ncom/atsuishio/superbwarfare/tools/JsonUtil\n*L\n28#1:110,2\n33#1:112,2\n76#1:114,3\n79#1:117,3\n*E\n"])

package com.atsuishio.superbwarfare.tools

import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonArrayBuilder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.JsonPrimitive

public fun convertKxJsonToGson(kxJson: JsonElement): com.google.gson.JsonElement {
   val var18: com.google.gson.JsonElement
   if (kxJson is JsonNull) {
      val var10000: com.google.gson.JsonNull = com.google.gson.JsonNull.INSTANCE
      var18 = var10000 as com.google.gson.JsonElement
   } else if (kxJson is JsonObject) {
      val arr: com.google.gson.JsonObject = com.google.gson.JsonObject()

      for (`element$iv` in (kxJson as java.util.Map).entrySet()) {
         arr.add(`element$iv`.getKey() as java.lang.String, convertKxJsonToGson(`element$iv`.getValue() as JsonElement))
      }

      var18 = arr as com.google.gson.JsonElement
   } else if (kxJson is JsonArray) {
      val var11: com.google.gson.JsonArray = com.google.gson.JsonArray()

      for (var15 in kxJson as java.lang.Iterable) {
         var11.add(convertKxJsonToGson(var15 as JsonElement))
      }

      var18 = var11 as com.google.gson.JsonElement
   } else {
      if (kxJson !is JsonPrimitive) {
         throw NoWhenBranchMatchedException()
      }

      var18 = (
         if ((kxJson as JsonPrimitive).isString())
            com.google.gson.JsonPrimitive((kxJson as JsonPrimitive).getContent())
            else
            (
               if (JsonElementKt.getBooleanOrNull(kxJson as JsonPrimitive) != null)
                  com.google.gson.JsonPrimitive(JsonElementKt.getBoolean(kxJson as JsonPrimitive))
                  else
                  (
                     if (JsonElementKt.getIntOrNull(kxJson as JsonPrimitive) != null)
                        com.google.gson.JsonPrimitive(JsonElementKt.getInt(kxJson as JsonPrimitive))
                        else
                        (
                           if (JsonElementKt.getLongOrNull(kxJson as JsonPrimitive) != null)
                              com.google.gson.JsonPrimitive(JsonElementKt.getLong(kxJson as JsonPrimitive))
                              else
                              (
                                 if (JsonElementKt.getDoubleOrNull(kxJson as JsonPrimitive) != null)
                                    com.google.gson.JsonPrimitive(JsonElementKt.getDouble(kxJson as JsonPrimitive))
                                    else
                                    (
                                       if (JsonElementKt.getFloatOrNull(kxJson as JsonPrimitive) != null)
                                          com.google.gson.JsonPrimitive(JsonElementKt.getFloat(kxJson as JsonPrimitive))
                                          else
                                          com.google.gson.JsonPrimitive((kxJson as JsonPrimitive).getContent())
                                    )
                              )
                        )
                  )
            )
      ) as com.google.gson.JsonElement
   }

   return var18
}

public fun JsonElement.toGson(): com.google.gson.JsonElement {
   return convertKxJsonToGson(`$this$toGson`)
}

public fun convertGsonToKxJson(gson: com.google.gson.JsonElement): JsonElement {
   val var10000: JsonElement
   if (gson is com.google.gson.JsonNull) {
      var10000 = JsonNull.INSTANCE as JsonElement
   } else if (gson is com.google.gson.JsonObject) {
      val `builder$iv`: JsonObjectBuilder = JsonObjectBuilder()
      val asDouble: JsonObjectBuilder = `builder$iv`

      for (element in (gson as com.google.gson.JsonObject).entrySet()) {
         val key: java.lang.String = element.getKey() as java.lang.String
         val value: com.google.gson.JsonElement = element.getValue() as com.google.gson.JsonElement
         asDouble.put(key, convertGsonToKxJson(value))
      }

      var10000 = `builder$iv`.build() as JsonElement
   } else if (gson is com.google.gson.JsonArray) {
      val var12: JsonArrayBuilder = JsonArrayBuilder()
      val var13: JsonArrayBuilder = var12
      val var18: java.util.Iterator = (gson as com.google.gson.JsonArray).iterator()
      val var16: java.util.Iterator = var18

      while (var16.hasNext()) {
         val var17: com.google.gson.JsonElement = var16.next() as com.google.gson.JsonElement
         var13.add(convertGsonToKxJson(var17))
      }

      var10000 = var12.build() as JsonElement
   } else if (gson is com.google.gson.JsonPrimitive) {
      val var19: JsonPrimitive
      if ((gson as com.google.gson.JsonPrimitive).isBoolean()) {
         var19 = JsonElementKt.JsonPrimitive((gson as com.google.gson.JsonPrimitive).getAsBoolean())
      } else if ((gson as com.google.gson.JsonPrimitive).isNumber()) {
         val var11: Long = (gson as com.google.gson.JsonPrimitive).getAsNumber().longValue()
         val var14: Double = (gson as com.google.gson.JsonPrimitive).getAsNumber().doubleValue()
         var19 = if (var14 == var11 && -2147483648L <= var11 && var11 <= 2147483647L)
            JsonElementKt.JsonPrimitive((int)var11)
            else
            (if (var14 == var11) JsonElementKt.JsonPrimitive(var11) else JsonElementKt.JsonPrimitive(var14))
         } else {
         var19 = JsonElementKt.JsonPrimitive((gson as com.google.gson.JsonPrimitive).getAsString())
      }

      var10000 = var19 as JsonElement
   } else {
      var10000 = JsonNull.INSTANCE as JsonElement
   }

   return var10000
}

public fun com.google.gson.JsonElement.toKxJson(): JsonElement {
   return convertGsonToKxJson(`$this$toKxJson`)
}
