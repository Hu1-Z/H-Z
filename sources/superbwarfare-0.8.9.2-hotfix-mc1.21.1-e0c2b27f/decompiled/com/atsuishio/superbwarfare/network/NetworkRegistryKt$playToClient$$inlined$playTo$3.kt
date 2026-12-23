package com.atsuishio.superbwarfare.network

import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext
import net.neoforged.neoforge.network.handling.IPayloadHandler

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nNetworkRegistry.kt\nKotlin\n*S Kotlin\n*F\n+ 1 NetworkRegistry.kt\ncom/atsuishio/superbwarfare/network/NetworkRegistryKt$playTo$1\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,147:1\n1#2:148\n*E\n"])
internal class `NetworkRegistryKt$playToClient$$inlined$playTo$3`<T extends CustomPacketPayload> : IPayloadHandler {
   @JvmStatic
   public NetworkRegistryKt$playToClient$$inlined$playTo$3<T> INSTANCE = NetworkRegistryKt$playToClient$$inlined$playTo$3<>();

   fun handle(msg: T, context: IPayloadContext) {
      msg.handler(context)
   }
}
