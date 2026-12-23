package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ChangeVehicleSeatMessage(index: Int) : ServerPacketPayload {
   public final val index: Int

   init {
      this.index = index
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: Entity = player.getVehicle()
      val var10000: VehicleEntity = var4 as? VehicleEntity
      if ((var4 as? VehicleEntity) != null) {
         var10000.changeSeat(player as Entity, this.index)
      }
   }

   public operator fun component1(): Int {
      return this.index
   }

   public fun copy(index: Int = this.index): ChangeVehicleSeatMessage {
      return ChangeVehicleSeatMessage(index)
   }

   public override fun toString(): String {
      return "ChangeVehicleSeatMessage(index=${this.index})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.index)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is ChangeVehicleSeatMessage && this.index == (other as ChangeVehicleSeatMessage).index
      }
   }

   public companion object {
      public fun serializer(): KSerializer<ChangeVehicleSeatMessage> {
         return ChangeVehicleSeatMessage.$serializer.INSTANCE as KSerializer<ChangeVehicleSeatMessage>
      }
   }
}
