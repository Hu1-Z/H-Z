package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.inventory.AbstractContainerMenu
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class AssembleVehicleMessage(id: ResourceLocation, containerId: Int) : ServerPacketPayload {
   public final val id: ResourceLocation
   public final val containerId: Int

   init {
      this.id = id
      this.containerId = containerId
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var4: AbstractContainerMenu = player.containerMenu
      val var10000: VehicleAssemblingMenu = player.containerMenu as? VehicleAssemblingMenu
      if ((player.containerMenu as? VehicleAssemblingMenu) != null) {
         if (var10000.containerId == this.containerId) {
            var10000.assembleVehicle(this.id, player)
         }
      }
   }

   public operator fun component1(): ResourceLocation {
      return this.id
   }

   public operator fun component2(): Int {
      return this.containerId
   }

   public fun copy(id: ResourceLocation = this.id, containerId: Int = this.containerId): AssembleVehicleMessage {
      return AssembleVehicleMessage(id, containerId)
   }

   public override fun toString(): String {
      return "AssembleVehicleMessage(id=${this.id}, containerId=${this.containerId})"
   }

   public override fun hashCode(): Int {
      return this.id.hashCode() * 31 + Integer.hashCode(this.containerId)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is AssembleVehicleMessage
            && this.id == (other as AssembleVehicleMessage).id
            && this.containerId == (other as AssembleVehicleMessage).containerId
         }
   }

   public companion object {
      public fun serializer(): KSerializer<AssembleVehicleMessage> {
         return AssembleVehicleMessage.$serializer.INSTANCE as KSerializer<AssembleVehicleMessage>
      }
   }
}
