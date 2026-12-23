package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext

public object ShootClientMessage : ClientPacketPayload {
   public override fun IPayloadContext.handler() {
      ClientEventHandler.INSTANCE.handleClientShoot()
   }
}
