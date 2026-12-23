package com.atsuishio.superbwarfare.network

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.neoforged.neoforge.network.handling.IPayloadContext

public abstract class ServerPacketPayload : PacketPayload {
   open fun ServerPacketPayload() {
      super(null)
   }

   public fun IPayloadContext.sender(): ServerPlayer {
      val var10000: Player = `$this$sender`.player()
      return var10000 as ServerPlayer
   }
}
