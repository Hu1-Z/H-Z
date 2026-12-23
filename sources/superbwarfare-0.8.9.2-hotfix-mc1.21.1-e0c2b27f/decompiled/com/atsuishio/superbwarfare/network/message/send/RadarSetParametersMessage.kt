package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

public object RadarSetParametersMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: FuMO25Menu = player.containerMenu as? FuMO25Menu
      if ((player.containerMenu as? FuMO25Menu) != null) {
         if (var10000.stillValid(player as Player)) {
            var10000.setPosToParameters()
         }
      }
   }
}
