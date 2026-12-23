package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability
import com.atsuishio.superbwarfare.init.ModAttachments
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ClientPhosphorusFireMessage(id: Int, flag: Boolean) : ClientPacketPayload {
   public final val id: Int
   public final val flag: Boolean

   init {
      this.id = id
      this.flag = flag
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      val var4: Entity = if (var10000 != null) var10000.getEntity(this.id) else null
      val var5: LivingEntity = var4 as? LivingEntity
      if ((var4 as? LivingEntity) != null) {
         val data: PhosphorusFireCapability = PhosphorusFireCapability.Companion.of(var5)
         data.isOnFire = this.flag
         var5.setData(ModAttachments.PHOSPHORUS_FIRE, data)
      }
   }

   public operator fun component1(): Int {
      return this.id
   }

   public operator fun component2(): Boolean {
      return this.flag
   }

   public fun copy(id: Int = this.id, flag: Boolean = this.flag): ClientPhosphorusFireMessage {
      return ClientPhosphorusFireMessage(id, flag)
   }

   public override fun toString(): String {
      return "ClientPhosphorusFireMessage(id=${this.id}, flag=${this.flag})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.id) * 31 + java.lang.Boolean.hashCode(this.flag)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is ClientPhosphorusFireMessage
            && this.id == (other as ClientPhosphorusFireMessage).id
            && this.flag == (other as ClientPhosphorusFireMessage).flag
         }
   }

   public companion object {
      public fun serializer(): KSerializer<ClientPhosphorusFireMessage> {
         return ClientPhosphorusFireMessage.$serializer.INSTANCE as KSerializer<ClientPhosphorusFireMessage>
      }
   }
}
