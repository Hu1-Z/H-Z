package com.atsuishio.superbwarfare.serialization.kserializer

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
import kotlinx.serialization.internal.FloatSerializer
import net.minecraft.world.phys.Vec2

@SourceDebugExtension(["SMAP\nSerializedVec2.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedVec2.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vec2Serializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,28:1\n347#2,8:29\n347#2,8:37\n*S KotlinDebug\n*F\n+ 1 SerializedVec2.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vec2Serializer\n*L\n16#1:29,8\n17#1:37,8\n*E\n"])
public object Vec2Serializer : KSerializer<Vec2> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("Vec2", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("x", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("y", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: Vec2) {
      encoder.encodeSerializableValue(BuiltinSerializersKt.FloatArraySerializer() as SerializationStrategy, floatArrayOf(value.x, value.y))
   }

   public open fun deserialize(decoder: Decoder): Vec2 {
      val var2: FloatArray = decoder.decodeSerializableValue(BuiltinSerializersKt.FloatArraySerializer() as DeserializationStrategy) as FloatArray
      return Vec2(var2[0], var2[1])
   }
}
