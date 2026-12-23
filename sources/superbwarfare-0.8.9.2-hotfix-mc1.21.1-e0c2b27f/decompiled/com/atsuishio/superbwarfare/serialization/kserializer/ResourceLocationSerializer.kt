package com.atsuishio.superbwarfare.serialization.kserializer

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.descriptors.PrimitiveKind.STRING
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.minecraft.resources.ResourceLocation

public object ResourceLocationSerializer : KSerializer<ResourceLocation> {
   public open val descriptor: SerialDescriptor = SerialDescriptorsKt.PrimitiveSerialDescriptor("ResourceLocation", STRING.INSTANCE as PrimitiveKind)

   public open fun serialize(encoder: Encoder, value: ResourceLocation) {
      val var10001: java.lang.String = value.toString()
      encoder.encodeString(var10001)
   }

   public open fun deserialize(decoder: Decoder): ResourceLocation {
      val var10000: ResourceLocation = ResourceLocation.parse(decoder.decodeString())
      return var10000
   }
}
