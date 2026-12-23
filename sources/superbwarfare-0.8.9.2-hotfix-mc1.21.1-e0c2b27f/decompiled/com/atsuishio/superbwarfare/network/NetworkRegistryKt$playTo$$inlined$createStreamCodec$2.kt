package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.serialization.ByteBufDecoder
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.MagicApiIntrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializersKt
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamDecoder

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nCodecUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$2\n+ 2 NetworkRegistry.kt\ncom/atsuishio/superbwarfare/network/NetworkRegistryKt\n*L\n1#1,50:1\n25#2:51\n*S KotlinDebug\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$2\n*L\n19#1:51\n*E\n"])
internal class `NetworkRegistryKt$playTo$$inlined$createStreamCodec$2`<I, T> : StreamDecoder {
   @JvmStatic
   public NetworkRegistryKt$playTo$$inlined$createStreamCodec$2<I, T> INSTANCE = NetworkRegistryKt$playTo$$inlined$createStreamCodec$2<>();

   fun decode(buf: FriendlyByteBuf): T {
      val var10000: ByteBufDecoder = ByteBufDecoder(buf, 0, 2, null)
      Intrinsics.reifiedOperationMarker(6, "T")
      MagicApiIntrinsics.voidMagicApiCall("kotlinx.serialization.serializer.simple")
      var10000.decodeSerializableValue(SerializersKt.serializer(null) as DeserializationStrategy)
   }
}
