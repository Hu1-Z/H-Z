package com.atsuishio.superbwarfare.serialization.kserializer

import com.atsuishio.superbwarfare.tools.JsonUtil
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonEncoder

public object GsonObjectSerializer : KSerializer<JsonObject> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.SerialDescriptor("GsonObject", kotlinx.serialization.json.JsonObject.Companion.serializer().getDescriptor())

   public open fun serialize(encoder: Encoder, value: JsonObject) {
      if (encoder !is JsonEncoder) {
         throw IllegalArgumentException("Failed requirement.".toString())
      } else {
         (encoder as JsonEncoder).encodeJsonElement(JsonUtil.toKxJson(value as JsonElement))
      }
   }

   public open fun deserialize(decoder: Decoder): JsonObject {
      if (decoder !is JsonDecoder) {
         throw IllegalArgumentException("Failed requirement.".toString())
      } else {
         val var10000: JsonObject = JsonUtil.toGson(
               JsonElementKt.getJsonObject((decoder as JsonDecoder).decodeJsonElement()) as kotlinx.serialization.json.JsonElement
            )
            .getAsJsonObject()
            return var10000
      }
   }
}
