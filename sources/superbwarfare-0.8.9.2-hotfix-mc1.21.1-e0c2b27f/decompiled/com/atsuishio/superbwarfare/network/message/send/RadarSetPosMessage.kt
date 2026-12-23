package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class RadarSetPosMessage(pos: BlockPos) : ServerPacketPayload {
   public final val pos: BlockPos

   init {
      this.pos = pos
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: FuMO25Menu = player.containerMenu as? FuMO25Menu
      if ((player.containerMenu as? FuMO25Menu) != null) {
         if (var10000.stillValid(player as Player)) {
            var10000.setPos(this.pos.getX(), this.pos.getY(), this.pos.getZ())
         }
      }
   }

   public operator fun component1(): BlockPos {
      return this.pos
   }

   public fun copy(pos: BlockPos = this.pos): RadarSetPosMessage {
      return RadarSetPosMessage(pos)
   }

   public override fun toString(): String {
      return "RadarSetPosMessage(pos=${this.pos})"
   }

   public override fun hashCode(): Int {
      return this.pos.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is RadarSetPosMessage && this.pos == (other as RadarSetPosMessage).pos
      }
   }

   public companion object {
      public fun serializer(): KSerializer<RadarSetPosMessage> {
         return RadarSetPosMessage.$serializer.INSTANCE as KSerializer<RadarSetPosMessage>
      }
   }
}
