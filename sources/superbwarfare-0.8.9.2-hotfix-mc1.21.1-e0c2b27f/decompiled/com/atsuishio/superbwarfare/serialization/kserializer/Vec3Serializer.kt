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
import kotlinx.serialization.internal.DoubleSerializer
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nSerializedVec3.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedVec3.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vec3Serializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,29:1\n347#2,8:30\n347#2,8:38\n347#2,8:46\n*S KotlinDebug\n*F\n+ 1 SerializedVec3.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/Vec3Serializer\n*L\n16#1:30,8\n17#1:38,8\n18#1:46,8\n*E\n"])
public object Vec3Serializer : KSerializer<Vec3> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("Vec3", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("x", DoubleSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("y", DoubleSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("z", DoubleSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: Vec3) {
      encoder.encodeSerializableValue(BuiltinSerializersKt.DoubleArraySerializer() as SerializationStrategy, doubleArrayOf(value.x, value.y, value.z))
   }

   public open fun deserialize(decoder: Decoder): Vec3 {
      val var2: DoubleArray = decoder.decodeSerializableValue(BuiltinSerializersKt.DoubleArraySerializer() as DeserializationStrategy) as DoubleArray
      return Vec3(var2[0], var2[1], var2[2])
   }
}
