package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundTool
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ZoomMessage(msgType: Int) : ServerPacketPayload {
   public final val msgType: Int

   init {
      this.msgType = msgType
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val vehicle: Entity = player.getVehicle()
      if (vehicle is VehicleEntity) {
         if ((vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(player as Entity))
            && (vehicle as VehicleEntity).banHand(player as LivingEntity)) {
            if (this.msgType == 0) {
               val var10001: Any = ModSounds.CANNON_ZOOM_IN.get()
               SoundTool.playLocalSound(player, var10001 as SoundEvent, 2.0F, 1.0F)
            } else if (this.msgType == 1) {
               val var4: Any = ModSounds.CANNON_ZOOM_OUT.get()
               SoundTool.playLocalSound(player, var4 as SoundEvent, 2.0F, 1.0F)
            }
         }
      }
   }

   public operator fun component1(): Int {
      return this.msgType
   }

   public fun copy(msgType: Int = this.msgType): ZoomMessage {
      return ZoomMessage(msgType)
   }

   public override fun toString(): String {
      return "ZoomMessage(msgType=${this.msgType})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.msgType)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is ZoomMessage && this.msgType == (other as ZoomMessage).msgType
      }
   }

   public companion object {
      public fun serializer(): KSerializer<ZoomMessage> {
         return ZoomMessage.$serializer.INSTANCE as KSerializer<ZoomMessage>
      }
   }
}
