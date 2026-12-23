package com.atsuishio.superbwarfare.serialization.kserializer

import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.LongSerializer

@SourceDebugExtension(["SMAP\nSerializedUUID.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedUUID.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/UUIDSerializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,27:1\n347#2,8:28\n347#2,8:36\n*S KotlinDebug\n*F\n+ 1 SerializedUUID.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/UUIDSerializer\n*L\n15#1:28,8\n16#1:36,8\n*E\n"])
public object UUIDSerializer : KSerializer<UUID> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("UUID", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("mostSignificantBits", LongSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("leastSignificantBits", LongSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: UUID) {
      encoder.encodeLong(value.getMostSignificantBits())
      encoder.encodeLong(value.getLeastSignificantBits())
   }

   public open fun deserialize(decoder: Decoder): UUID {
      return UUID(decoder.decodeLong(), decoder.decodeLong())
   }
}
