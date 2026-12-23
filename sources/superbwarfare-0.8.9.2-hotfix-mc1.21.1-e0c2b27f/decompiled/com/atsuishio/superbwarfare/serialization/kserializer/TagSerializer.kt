package com.atsuishio.superbwarfare.serialization.kserializer

import com.google.common.io.ByteArrayDataOutput
import com.google.common.io.ByteStreams
import java.io.DataInput
import java.io.DataOutput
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
import kotlinx.serialization.internal.ByteArraySerializer
import kotlinx.serialization.internal.ByteSerializer
import net.minecraft.nbt.NbtAccounter
import net.minecraft.nbt.Tag
import net.minecraft.nbt.TagTypes

@SourceDebugExtension(["SMAP\nSerializedTag.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedTag.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/TagSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,40:1\n1#2:41\n347#3,8:42\n347#3,8:50\n*S KotlinDebug\n*F\n+ 1 SerializedTag.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/TagSerializer\n*L\n19#1:42,8\n20#1:50,8\n*E\n"])
public object TagSerializer : KSerializer<Tag> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("Tag", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("type", ByteSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         `$this$buildClassSerialDescriptor`.element("data", ByteArraySerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   private final val byteArraySerializer: KSerializer<ByteArray> = BuiltinSerializersKt.ByteArraySerializer()

   public open fun serialize(encoder: Encoder, value: Tag) {
      val var4: ByteArrayDataOutput = ByteStreams.newDataOutput()
      value.write(var4 as DataOutput)
      val byteArray: ByteArray = var4.toByteArray()
      encoder.encodeByte(value.getId())
      encoder.encodeSerializableValue(byteArraySerializer as SerializationStrategy, byteArray)
   }

   public open fun deserialize(decoder: Decoder): Tag {
      val var10000: Tag = TagTypes.getType(decoder.decodeByte())
         .load(
            ByteStreams.newDataInput(decoder.decodeSerializableValue(byteArraySerializer as DeserializationStrategy) as ByteArray) as DataInput,
            NbtAccounter.unlimitedHeap()
         )
         return var10000
   }
}
