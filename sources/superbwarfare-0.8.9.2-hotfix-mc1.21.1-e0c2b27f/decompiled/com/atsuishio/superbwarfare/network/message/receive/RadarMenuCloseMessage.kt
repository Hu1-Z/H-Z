package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.screens.FuMO25ScreenHelper
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext

public object RadarMenuCloseMessage : ClientPacketPayload {
   public override fun IPayloadContext.handler() {
      FuMO25ScreenHelper.resetEntities()
      pos = null
   }
}
