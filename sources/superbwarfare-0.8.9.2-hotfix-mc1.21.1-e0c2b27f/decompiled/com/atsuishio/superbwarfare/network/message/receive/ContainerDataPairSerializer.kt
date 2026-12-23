package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage.Pair
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.IntSerializer
import kotlinx.serialization.internal.LongSerializer

@SourceDebugExtension(["SMAP\nContainerDataMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ContainerDataMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ContainerDataPairSerializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,50:1\n347#2,8:51\n347#2,8:59\n*S KotlinDebug\n*F\n+ 1 ContainerDataMessage.kt\ncom/atsuishio/superbwarfare/network/message/receive/ContainerDataPairSerializer\n*L\n37#1:51,8\n38#1:59,8\n*E\n"])
private object ContainerDataPairSerializer : KSerializer<ContainerDataMessage.Pair> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("ContainerDataPair", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("id", IntSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("data", LongSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: Pair) {
      encoder.encodeInt(value.id)
      encoder.encodeLong(value.data)
   }

   public open fun deserialize(decoder: Decoder): Pair {
      return ContainerDataMessage.Pair(decoder.decodeInt(), decoder.decodeLong())
   }
}
