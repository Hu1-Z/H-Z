package com.atsuishio.superbwarfare.serialization

import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractDecoder
import kotlinx.serialization.modules.SerializersModule
import net.minecraft.network.FriendlyByteBuf

@SourceDebugExtension(["SMAP\nFriendlyByteBufSerializer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FriendlyByteBufSerializer.kt\ncom/atsuishio/superbwarfare/serialization/ByteBufDecoder\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,103:1\n1#2:104\n*E\n"])
public class ByteBufDecoder(buf: FriendlyByteBuf, elementIndex: Int = 0) : AbstractDecoder {
   private final val buf: FriendlyByteBuf

   public final var elementIndex: Int
      internal set

   private final var elementsCount: Int
   public open val serializersModule: SerializersModule

   init {
      this.buf = buf
      this.elementIndex = elementIndex
      this.serializersModule = FriendlyByteBufSerializerKt.access$getModule$p()
   }

   public open fun decodeBoolean(): Boolean {
      return this.buf.readBoolean()
   }

   public open fun decodeByte(): Byte {
      return this.buf.readByte()
   }

   public open fun decodeShort(): Short {
      return this.buf.readShort()
   }

   public open fun decodeInt(): Int {
      return this.buf.readVarInt()
   }

   public open fun decodeLong(): Long {
      return this.buf.readLong()
   }

   public open fun decodeFloat(): Float {
      return this.buf.readFloat()
   }

   public open fun decodeDouble(): Double {
      return this.buf.readDouble()
   }

   public open fun decodeChar(): Char {
      return this.buf.readChar()
   }

   public open fun decodeString(): String {
      val var10000: java.lang.String = this.buf.readUtf()
      return var10000
   }

   public open fun decodeEnum(enumDescriptor: SerialDescriptor): Int {
      return this.decodeInt()
   }

   public open fun decodeNotNullMark(): Boolean {
      return this.decodeBoolean()
   }

   public open fun decodeCollectionSize(descriptor: SerialDescriptor): Int {
      val var2: Int = this.decodeInt()
      this.elementsCount = var2
      return var2
   }

   public open fun beginStructure(descriptor: SerialDescriptor): ByteBufDecoder {
      return ByteBufDecoder(this.buf, descriptor.getElementsCount())
   }

   public open fun decodeElementIndex(descriptor: SerialDescriptor): Int {
      return if (this.elementIndex == this.elementsCount) -1 else this.elementIndex++
   }

   public open fun decodeSequentially(): Boolean {
      return true
   }
}
