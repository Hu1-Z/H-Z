package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.screens.VehicleSkinScreen
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class OpenVehicleSkinScreenMessage(entityId: Int) : ClientPacketPayload {
   public final val entityId: Int

   init {
      this.entityId = entityId
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      if (var10000 != null) {
         val var3: Entity = var10000.getEntity(this.entityId)
         if (var3 != null) {
            mc.setScreen(VehicleSkinScreen(var3))
            return
         }
      }
   }

   public operator fun component1(): Int {
      return this.entityId
   }

   public fun copy(entityId: Int = this.entityId): OpenVehicleSkinScreenMessage {
      return OpenVehicleSkinScreenMessage(entityId)
   }

   public override fun toString(): String {
      return "OpenVehicleSkinScreenMessage(entityId=${this.entityId})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.entityId)
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is OpenVehicleSkinScreenMessage && this.entityId == (other as OpenVehicleSkinScreenMessage).entityId
      }
   }

   public companion object {
      public fun serializer(): KSerializer<OpenVehicleSkinScreenMessage> {
         return OpenVehicleSkinScreenMessage.$serializer.INSTANCE as KSerializer<OpenVehicleSkinScreenMessage>
      }
   }
}
