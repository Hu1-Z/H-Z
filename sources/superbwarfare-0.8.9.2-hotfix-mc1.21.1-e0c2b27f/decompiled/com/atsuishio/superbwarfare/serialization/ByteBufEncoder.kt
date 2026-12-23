package com.atsuishio.superbwarfare.serialization

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractEncoder
import kotlinx.serialization.encoding.CompositeEncoder
import kotlinx.serialization.modules.SerializersModule
import net.minecraft.network.FriendlyByteBuf

public class ByteBufEncoder(buf: FriendlyByteBuf) : AbstractEncoder {
   private final val buf: FriendlyByteBuf
   public open val serializersModule: SerializersModule

   init {
      this.buf = buf
      this.serializersModule = FriendlyByteBufSerializerKt.access$getModule$p()
   }

   public open fun encodeBoolean(value: Boolean) {
      this.buf.writeBoolean(value)
   }

   public open fun encodeByte(value: Byte) {
      this.buf.writeByte(value)
   }

   public open fun encodeShort(value: Short) {
      this.buf.writeShort(value)
   }

   public open fun encodeInt(value: Int) {
      this.buf.writeVarInt(value)
   }

   public open fun encodeLong(value: Long) {
      this.buf.writeLong(value)
   }

   public open fun encodeFloat(value: Float) {
      this.buf.writeFloat(value)
   }

   public open fun encodeDouble(value: Double) {
      this.buf.writeDouble(value)
   }

   public open fun encodeChar(value: Char) {
      this.buf.writeChar(value)
   }

   public open fun encodeString(value: String) {
      this.buf.writeUtf(value)
   }

   public open fun encodeEnum(enumDescriptor: SerialDescriptor, index: Int) {
      this.buf.writeVarInt(index)
   }

   public open fun encodeNull() {
      this.buf.writeBoolean(false)
   }

   public open fun encodeNotNullMark() {
      this.buf.writeBoolean(true)
   }

   public open fun beginCollection(descriptor: SerialDescriptor, collectionSize: Int): CompositeEncoder {
      this.encodeInt(collectionSize)
      return this as CompositeEncoder
   }
}
