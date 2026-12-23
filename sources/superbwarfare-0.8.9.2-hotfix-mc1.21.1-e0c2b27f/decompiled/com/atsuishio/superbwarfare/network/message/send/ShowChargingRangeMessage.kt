package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.ChargingStationMenu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ShowChargingRangeMessage(operation: Boolean) : ServerPacketPayload {
   public final val operation: Boolean

   init {
      this.operation = operation
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: ChargingStationMenu = player.containerMenu as? ChargingStationMenu
      if ((player.containerMenu as? ChargingStationMenu) != null) {
         if (var10000.stillValid(player as Player)) {
            var10000.setShowRange(this.operation)
         }
      }
   }

   public operator fun component1(): Boolean {
      return this.operation
   }

   public fun copy(operation: Boolean = this.operation): ShowChargingRangeMessage {
      return ShowChargingRangeMessage(operation)
   }

   public override fun toString(): String {
      return "ShowChargingRangeMessage(operation=${this.operation})"
   }

   public override fun hashCode(): Int {
      return java.lang.Boolean.hashCode(this.operation)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is ShowChargingRangeMessage && this.operation == (other as ShowChargingRangeMessage).operation
      }
   }

   public companion object {
      public fun serializer(): KSerializer<ShowChargingRangeMessage> {
         return ShowChargingRangeMessage.$serializer.INSTANCE as KSerializer<ShowChargingRangeMessage>
      }
   }
}
