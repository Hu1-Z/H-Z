package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.network.ServerPacketPayload
import java.util.Optional
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.network.handling.IPayloadContext
import top.theillusivec4.curios.api.CuriosApi

public object ParachuteMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      CuriosApi.getCuriosInventory(player as LivingEntity).flatMap({ p0: Any ->
         `$tmp0`(p0) as Optional
      }).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
   }
}
