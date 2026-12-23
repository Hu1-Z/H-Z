package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.builtins.BuiltinSerializersKt
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.StringSerializer
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonPrimitive
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nStringOrVec3.kt\nKotlin\n*S Kotlin\n*F\n+ 1 StringOrVec3.kt\ncom/atsuishio/superbwarfare/data/StringOrVec3Serializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,113:1\n1#2:114\n347#3,8:115\n347#3,8:123\n*S KotlinDebug\n*F\n+ 1 StringOrVec3.kt\ncom/atsuishio/superbwarfare/data/StringOrVec3Serializer\n*L\n89#1:115,8\n90#1:123,8\n*E\n"])
public object StringOrVec3Serializer : KSerializer<StringOrVec3> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor(
         "StringOrVec3",
         arrayOfNulls(0),
         { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
            `$this$buildClassSerialDescriptor`.element(
               "string", BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE).getDescriptor(), CollectionsKt.emptyList(), false
            )
            `$this$buildClassSerialDescriptor`.element(
               "vec3", BuiltinSerializersKt.getNullable(Vec3Serializer.INSTANCE).getDescriptor(), CollectionsKt.emptyList(), false
            )
            Unit.INSTANCE
         }
      )

   public open fun serialize(encoder: Encoder, value: StringOrVec3) {
      if (value.string != null) {
         encoder.encodeString(value.string)
      } else {
         val var10001: SerializationStrategy = Vec3Serializer.INSTANCE as SerializationStrategy
         val var10002: Vec3 = value.vec3
         encoder.encodeSerializableValue(var10001, var10002)
      }
   }

   public open fun deserialize(decoder: Decoder): StringOrVec3 {
      if (decoder !is JsonDecoder) {
         throw IllegalArgumentException("only JsonDecoder is supported!".toString())
      } else {
         val element: JsonElement = (decoder as JsonDecoder).decodeJsonElement()
         return if (element is JsonPrimitive)
            StringOrVec3(JsonElementKt.getJsonPrimitive(element).getContent())
            else
            StringOrVec3(decoder.decodeSerializableValue(Vec3Serializer.INSTANCE as DeserializationStrategy) as Vec3)
         }
   }
}
