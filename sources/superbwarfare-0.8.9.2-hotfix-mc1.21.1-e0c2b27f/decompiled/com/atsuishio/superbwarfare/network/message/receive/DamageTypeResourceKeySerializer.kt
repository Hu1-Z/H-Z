package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageType

private object DamageTypeResourceKeySerializer : KSerializer<ResourceKey<DamageType>> {
   public open val descriptor: SerialDescriptor = ResourceLocationSerializer.INSTANCE.descriptor

   public open fun serialize(encoder: Encoder, value: ResourceKey<DamageType>) {
      encoder.encodeSerializableValue(ResourceLocationSerializer.INSTANCE as SerializationStrategy, value.location())
   }

   public open fun deserialize(decoder: Decoder): ResourceKey<DamageType> {
      val var10000: ResourceKey = ResourceKey.create(
         Registries.DAMAGE_TYPE, decoder.decodeSerializableValue(ResourceLocationSerializer.INSTANCE as DeserializationStrategy) as ResourceLocation
      )
      return var10000
   }
}
