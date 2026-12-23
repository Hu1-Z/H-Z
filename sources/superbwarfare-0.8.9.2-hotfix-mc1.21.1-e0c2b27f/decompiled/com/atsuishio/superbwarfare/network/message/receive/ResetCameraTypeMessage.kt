package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import net.minecraft.client.CameraType
import net.minecraft.client.Options
import net.neoforged.neoforge.network.handling.IPayloadContext

public object ResetCameraTypeMessage : ClientPacketPayload {
   public override fun IPayloadContext.handler() {
      val var10000: Options = options
      var var10001: CameraType = ClientEventHandler.lastCameraType
      if (ClientEventHandler.lastCameraType == null) {
         var10001 = CameraType.FIRST_PERSON
      }

      var10000.setCameraType(var10001)
   }
}
