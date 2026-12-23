package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class FinishAssemblingVehicleMessage(containerId: Int) : ClientPacketPayload {
   public final val containerId: Int

   init {
      this.containerId = containerId
   }

   public override fun IPayloadContext.handler() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (var10000.containerMenu.containerId == this.containerId) {
            val screen: Screen = mc.screen
            if (screen is VehicleAssemblingScreen) {
               (screen as VehicleAssemblingScreen).finishAssembling()
            }
         }
      }
   }

   public operator fun component1(): Int {
      return this.containerId
   }

   public fun copy(containerId: Int = this.containerId): FinishAssemblingVehicleMessage {
      return FinishAssemblingVehicleMessage(containerId)
   }

   public override fun toString(): String {
      return "FinishAssemblingVehicleMessage(containerId=${this.containerId})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.containerId)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is FinishAssemblingVehicleMessage && this.containerId == (other as FinishAssemblingVehicleMessage).containerId
      }
   }

   public companion object {
      public fun serializer(): KSerializer<FinishAssemblingVehicleMessage> {
         return FinishAssemblingVehicleMessage.$serializer.INSTANCE as KSerializer<FinishAssemblingVehicleMessage>
      }
   }
}
