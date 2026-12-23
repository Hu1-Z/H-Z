package com.atsuishio.superbwarfare.serialization.kserializer

import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.IntSerializer
import net.minecraft.core.BlockPos

@SourceDebugExtension(["SMAP\nSerializedBlockPos.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedBlockPos.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/BlockPosSerializer\n+ 2 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,29:1\n347#2,8:30\n347#2,8:38\n347#2,8:46\n*S KotlinDebug\n*F\n+ 1 SerializedBlockPos.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/BlockPosSerializer\n*L\n15#1:30,8\n16#1:38,8\n17#1:46,8\n*E\n"])
public object BlockPosSerializer : KSerializer<BlockPos> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("BlockPos", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("x", IntSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("y", IntSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("z", IntSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: BlockPos) {
      encoder.encodeInt(value.getX())
      encoder.encodeInt(value.getY())
      encoder.encodeInt(value.getZ())
   }

   public open fun deserialize(decoder: Decoder): BlockPos {
      return BlockPos(decoder.decodeInt(), decoder.decodeInt(), decoder.decodeInt())
   }
}
