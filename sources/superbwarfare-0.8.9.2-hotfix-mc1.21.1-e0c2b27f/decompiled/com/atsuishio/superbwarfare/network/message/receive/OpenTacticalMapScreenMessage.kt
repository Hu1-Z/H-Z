package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.screens.TacticalMapScreen
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext

public object OpenTacticalMapScreenMessage : ClientPacketPayload {
   public override fun IPayloadContext.handler() {
      mc.setScreen(TacticalMapScreen())
   }
}
