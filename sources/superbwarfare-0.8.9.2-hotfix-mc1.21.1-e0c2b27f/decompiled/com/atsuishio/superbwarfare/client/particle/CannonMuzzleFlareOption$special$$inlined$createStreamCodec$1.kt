package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.SerializationStrategy
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamEncoder

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nCodecUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n+ 2 NetworkRegistry.kt\ncom/atsuishio/superbwarfare/network/NetworkRegistryKt\n*L\n1#1,50:1\n21#2,2:51\n*S KotlinDebug\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n*L\n18#1:51,2\n*E\n"])
internal class `CannonMuzzleFlareOption$special$$inlined$createStreamCodec$1`<O, T> : StreamEncoder {
   @JvmStatic
   public CannonMuzzleFlareOption$special$$inlined$createStreamCodec$1<O, T> INSTANCE = CannonMuzzleFlareOption$special$$inlined$createStreamCodec$1<>();

   fun encode(buf: FriendlyByteBuf, value: T) {
      ByteBufEncoder(buf).encodeSerializableValue(CannonMuzzleFlareOption.Companion.serializer() as SerializationStrategy, value)
   }
}
