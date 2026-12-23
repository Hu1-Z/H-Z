package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class SwitchVehicleWeaponMessage(index: Int, value: Double, isScroll: Boolean) : ServerPacketPayload {
   public final val index: Int
   public final val value: Double
   public final val isScroll: Boolean

   init {
      this.index = index
      this.value = value
      this.isScroll = isScroll
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var5: Entity = player.getVehicle()
      val var10000: VehicleEntity = var5 as? VehicleEntity
      if ((var5 as? VehicleEntity) != null) {
         if (var10000.hasWeapon(var10000.getSeatIndex(player as Entity))) {
            var10000.changeWeapon(
               this.index,
               (int)(if (this.isScroll) (double)RangesKt.coerceIn(if (this.value > 0.0) Mth.ceil(this.value) else Mth.floor(this.value), -1, 1) else this.value),
               this.isScroll
            )
         }
      }
   }

   public operator fun component1(): Int {
      return this.index
   }

   public operator fun component2(): Double {
      return this.value
   }

   public operator fun component3(): Boolean {
      return this.isScroll
   }

   public fun copy(index: Int = this.index, value: Double = this.value, isScroll: Boolean = this.isScroll): SwitchVehicleWeaponMessage {
      return SwitchVehicleWeaponMessage(index, value, isScroll)
   }

   public override fun toString(): String {
      return "SwitchVehicleWeaponMessage(index=${this.index}, value=${this.value}, isScroll=${this.isScroll})"
   }

   public override fun hashCode(): Int {
      return (Integer.hashCode(this.index) * 31 + java.lang.Double.hashCode(this.value)) * 31 + java.lang.Boolean.hashCode(this.isScroll)
   }

   public override operator fun equals(other: Any?): Boolean {
      label34@
      if (this === other) {
         return true
      } else {
         return other is SwitchVehicleWeaponMessage
            && this.index == (other as SwitchVehicleWeaponMessage).index
            && java.lang.Double.compare(this.value, (other as SwitchVehicleWeaponMessage).value) == 0
            && this.isScroll == (other as SwitchVehicleWeaponMessage).isScroll
         }
   }

   public companion object {
      public fun serializer(): KSerializer<SwitchVehicleWeaponMessage> {
         return SwitchVehicleWeaponMessage.$serializer.INSTANCE as KSerializer<SwitchVehicleWeaponMessage>
      }
   }
}
