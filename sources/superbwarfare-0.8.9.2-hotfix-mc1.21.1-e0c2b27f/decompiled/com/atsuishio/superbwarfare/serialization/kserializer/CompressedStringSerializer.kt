package com.atsuishio.superbwarfare.serialization.kserializer

import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.descriptors.PrimitiveKind.STRING
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@SourceDebugExtension(["SMAP\nCompressedString.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CompressedString.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/CompressedStringSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,71:1\n1#2:72\n13812#3,2:73\n*S KotlinDebug\n*F\n+ 1 CompressedString.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/CompressedStringSerializer\n*L\n56#1:73,2\n*E\n"])
public object CompressedStringSerializer : KSerializer<java.lang.String> {
   public open val descriptor: SerialDescriptor = SerialDescriptorsKt.PrimitiveSerialDescriptor("CompressedString", STRING.INSTANCE as PrimitiveKind)

   private final val CACHE: LoadingCache<String, ByteArray> =
      CacheBuilder.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build(object : CacheLoader<String, ByteArray> {
         public open fun load(str: String): ByteArray {
            val var10000: CompressedStringSerializer = CompressedStringSerializer.INSTANCE
            val var10001: ByteArray = str.getBytes(Charsets.UTF_8)
            return var10000.compress(var10001)
         }
      })

   private fun compress(data: ByteArray): ByteArray {
      val outputStream: ByteArrayOutputStream = ByteArrayOutputStream()
      val var3: Closeable = GZIPOutputStream(outputStream)
      var var4: java.lang.Throwable = null

      try {
         val output: GZIPOutputStream = var3 as GZIPOutputStream
         (var3 as GZIPOutputStream).write(data)
         output.finish()
      } catch (var9: java.lang.Throwable) {
         var4 = var9
         throw var9
      } finally {
         CloseableKt.closeFinally(var3, var4)
      }

      val var10000: ByteArray = outputStream.toByteArray()
      return var10000
   }

   private fun decompress(compressedData: ByteArray): ByteArray {
      val outputStream: ByteArrayOutputStream = ByteArrayOutputStream()
      val var3: Closeable = GZIPInputStream(ByteArrayInputStream(compressedData))
      var var4: java.lang.Throwable = null

      try {
         val input: GZIPInputStream = var3 as GZIPInputStream
         val buffer: ByteArray = ByteArray(1024)

         while (true) {
            val var9: Int = input.read(buffer)
            if (var9 == -1) {
               break
            }

            outputStream.write(buffer, 0, var9)
         }
      } catch (var14: java.lang.Throwable) {
         var4 = var14
         throw var14
      } finally {
         CloseableKt.closeFinally(var3, var4)
      }

      val var10000: ByteArray = outputStream.toByteArray()
      return var10000
   }

   public open fun serialize(encoder: Encoder, value: String) {
      val compressed: ByteArray = CACHE.getUnchecked(value) as ByteArray
      encoder.encodeInt(compressed.length)

      for (`element$iv` in compressed) {
         encoder.encodeByte(`element$iv`)
      }
   }

   public open fun deserialize(decoder: Decoder): String {
      val size: Int = decoder.decodeInt()
      val bytes: ByteArray = ByteArray(size)

      repeat(size) { var4 ->
         bytes[var4] = decoder.decodeByte()
      }

      return java.lang.String(this.decompress(bytes), Charsets.UTF_8)
   }
}
