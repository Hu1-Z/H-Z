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
import org.joml.Vector3f

@SourceDebugExtension(["SMAP\nSerializedVector3f.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedVector3f.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vector3fSerializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,29:1\n347#2,8:30\n347#2,8:38\n347#2,8:46\n*S KotlinDebug\n*F\n+ 1 SerializedVector3f.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vector3fSerializer\n*L\n16#1:30,8\n17#1:38,8\n18#1:46,8\n*E\n"])
public object Vector3fSerializer : KSerializer<Vector3f> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("Vector3f", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("x", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("y", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("z", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: Vector3f) {
      encoder.encodeSerializableValue(BuiltinSerializersKt.FloatArraySerializer() as SerializationStrategy, floatArrayOf(value.x, value.y, value.z))
   }

   public open fun deserialize(decoder: Decoder): Vector3f {
      val var2: FloatArray = decoder.decodeSerializableValue(BuiltinSerializersKt.FloatArraySerializer() as DeserializationStrategy) as FloatArray
      return Vector3f(var2[0], var2[1], var2[2])
   }
}
