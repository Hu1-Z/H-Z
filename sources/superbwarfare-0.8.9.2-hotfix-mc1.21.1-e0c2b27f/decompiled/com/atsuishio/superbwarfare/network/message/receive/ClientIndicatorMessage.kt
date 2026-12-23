package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ClientIndicatorMessage(type: Int, value: Int) : ClientPacketPayload {
   public final val type: Int
   public final val value: Int

   init {
      this.type = type
      this.value = value
   }

   public override fun IPayloadContext.handler() {
      when (this.type) {
         1 -> CrossHairOverlay.headIndicator = this.value
         2 -> CrossHairOverlay.killIndicator = this.value
         3 -> CrossHairOverlay.vehicleIndicator = this.value
         else -> CrossHairOverlay.hitIndicator = this.value
      }
   }

   public operator fun component1(): Int {
      return this.type
   }

   public operator fun component2(): Int {
      return this.value
   }

   public fun copy(type: Int = this.type, value: Int = this.value): ClientIndicatorMessage {
      return ClientIndicatorMessage(type, value)
   }

   public override fun toString(): String {
      return "ClientIndicatorMessage(type=${this.type}, value=${this.value})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.type) * 31 + Integer.hashCode(this.value)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is ClientIndicatorMessage && this.type == (other as ClientIndicatorMessage).type && this.value == (other as ClientIndicatorMessage).value
      }
   }

   public companion object {
      public fun serializer(): KSerializer<ClientIndicatorMessage> {
         return ClientIndicatorMessage.$serializer.INSTANCE as KSerializer<ClientIndicatorMessage>
      }
   }
}
