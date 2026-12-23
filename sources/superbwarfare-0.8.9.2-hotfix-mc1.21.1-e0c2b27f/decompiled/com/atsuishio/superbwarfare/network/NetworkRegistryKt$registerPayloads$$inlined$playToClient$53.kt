package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.SerializersKt
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamEncoder

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nCodecUtil.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n+ 2 NetworkRegistry.kt\ncom/atsuishio/superbwarfare/network/NetworkRegistryKt\n*L\n1#1,50:1\n21#2,2:51\n*S KotlinDebug\n*F\n+ 1 CodecUtil.kt\ncom/atsuishio/superbwarfare/tools/CodecUtilKt$createStreamCodec$codec$1\n*L\n18#1:51,2\n*E\n"])
internal class `NetworkRegistryKt$registerPayloads$$inlined$playToClient$53`<O, T> : StreamEncoder {
   @JvmStatic
   public NetworkRegistryKt$registerPayloads$$inlined$playToClient$53<O, T> INSTANCE = NetworkRegistryKt$registerPayloads$$inlined$playToClient$53<>();

   fun encode(buf: FriendlyByteBuf, value: T) {
      ByteBufEncoder(buf)
         .encodeSerializableValue(
            SerializersKt.noCompiledSerializer("com.atsuishio.superbwarfare.network.message.receive.OpenTacticalMapScreenMessage") as SerializationStrategy,
            value
         )
      }
}
