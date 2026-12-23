package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.MagicApiIntrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.SerializersKt
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamEncoder

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nCodecUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n+ 2 NetworkRegistry.kt\ncom/atsuishio/superbwarfare/network/NetworkRegistryKt\n*L\n1#1,50:1\n21#2,2:51\n*S KotlinDebug\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n*L\n18#1:51,2\n*E\n"])
internal class `NetworkRegistryKt$playTo$$inlined$createStreamCodec$1`<O, T> : StreamEncoder {
   @JvmStatic
   public NetworkRegistryKt$playTo$$inlined$createStreamCodec$1<O, T> INSTANCE = NetworkRegistryKt$playTo$$inlined$createStreamCodec$1<>();

   fun encode(buf: FriendlyByteBuf, value: T) {
      val var10000: ByteBufEncoder = ByteBufEncoder(buf)
      Intrinsics.reifiedOperationMarker(6, "T")
      MagicApiIntrinsics.voidMagicApiCall("kotlinx.serialization.serializer.simple")
      var10000.encodeSerializableValue(SerializersKt.serializer(null) as SerializationStrategy, value)
   }
}
