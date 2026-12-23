package com.atsuishio.superbwarfare.network.message.receive

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ClientPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
public data class ClientVehicleItemMessage(id: Int, tag: Tag) : ClientPacketPayload {
   public final val id: Int
   public final val tag: Tag

   init {
      this.id = id
      this.tag = tag
   }

   public override fun IPayloadContext.handler() {
      val var10000: ClientLevel = clientLevel
      val var4: Entity = if (var10000 != null) var10000.getEntity(this.id) else null
      val var6: VehicleEntity = var4 as? VehicleEntity
      if ((var4 as? VehicleEntity) != null) {
         val var5: Tag = this.tag
         val var7: CompoundTag = this.tag as? CompoundTag
         if ((this.tag as? CompoundTag) != null) {
            var6.inventory.deserializeNBT(var6.level().registryAccess() as Provider, var7)
         }
      }
   }

   public operator fun component1(): Int {
      return this.id
   }

   public operator fun component2(): Tag {
      return this.tag
   }

   public fun copy(id: Int = this.id, tag: Tag = this.tag): ClientVehicleItemMessage {
      return ClientVehicleItemMessage(id, tag)
   }

   public override fun toString(): String {
      return "ClientVehicleItemMessage(id=${this.id}, tag=${this.tag})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.id) * 31 + this.tag.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is ClientVehicleItemMessage && this.id == (other as ClientVehicleItemMessage).id && this.tag == (other as ClientVehicleItemMessage).tag
      }
   }

   public companion object {
      public fun serializer(): KSerializer<ClientVehicleItemMessage> {
         return ClientVehicleItemMessage.$serializer.INSTANCE as KSerializer<ClientVehicleItemMessage>
      }
   }
}
