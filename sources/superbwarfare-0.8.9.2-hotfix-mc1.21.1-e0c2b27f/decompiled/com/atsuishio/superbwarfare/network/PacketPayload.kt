package com.atsuishio.superbwarfare.network

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.neoforged.neoforge.network.handling.IPayloadContext

public sealed class PacketPayload protected constructor() : CustomPacketPayload {
   public open fun type(): Type<*> {
      val var10000: Any = payloadTypeMap.get(this.getClass())
      return var10000 as Type<*>
   }

   public abstract fun IPayloadContext.handler() {
   }
}
