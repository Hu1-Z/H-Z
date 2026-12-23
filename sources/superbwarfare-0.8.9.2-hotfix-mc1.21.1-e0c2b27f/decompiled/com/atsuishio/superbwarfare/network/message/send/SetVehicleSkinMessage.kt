package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.data.vehicle_skin.SkinInfo
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.neoforged.neoforge.network.handling.IPayloadContext

@Serializable
@SourceDebugExtension(["SMAP\nSetVehicleSkinMessage.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SetVehicleSkinMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/SetVehicleSkinMessage\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,19:1\n1761#2,3:20\n*S KotlinDebug\n*F\n+ 1 SetVehicleSkinMessage.kt\ncom/atsuishio/superbwarfare/network/message/send/SetVehicleSkinMessage\n*L\n14#1:20,3\n*E\n"])
public data class SetVehicleSkinMessage(entityId: Int, skinId: String) : ServerPacketPayload {
   public final val entityId: Int
   public final val skinId: String

   init {
      this.entityId = entityId
      this.skinId = skinId
   }

   public override fun IPayloadContext.handler() {
      val `$i$f$any`: Entity = this.sender(`$this$handler`).level().getEntity(this.entityId)
      val var10000: VehicleEntity = `$i$f$any` as? VehicleEntity
      if ((`$i$f$any` as? VehicleEntity) != null) {
         if (!StringsKt.isBlank(this.skinId)) {
            val var10: VehicleSkin.Companion = VehicleSkin.Companion
            val var10001: EntityType = var10000.getType()
            val `$this$any$iv`: java.lang.Iterable = var10.getSkins(var10001).skins
            var var11: Boolean
            if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
               var11 = false
            } else {
               val var5: java.util.Iterator = `$this$any$iv`.iterator()

               while (true) {
                  if (!var5.hasNext()) {
                     var11 = false
                     break
                  }

                  if ((var5.next() as SkinInfo).id == this.skinId) {
                     var11 = true
                     break
                  }
               }
            }

            if (!var11) {
               return
            }
         }

         var10000.skinId = this.skinId
      }
   }

   public operator fun component1(): Int {
      return this.entityId
   }

   public operator fun component2(): String {
      return this.skinId
   }

   public fun copy(entityId: Int = this.entityId, skinId: String = this.skinId): SetVehicleSkinMessage {
      return SetVehicleSkinMessage(entityId, skinId)
   }

   public override fun toString(): String {
      return "SetVehicleSkinMessage(entityId=${this.entityId}, skinId=${this.skinId})"
   }

   public override fun hashCode(): Int {
      return Integer.hashCode(this.entityId) * 31 + this.skinId.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is SetVehicleSkinMessage
            && this.entityId == (other as SetVehicleSkinMessage).entityId
            && this.skinId == (other as SetVehicleSkinMessage).skinId
         }
   }

   public companion object {
      public fun serializer(): KSerializer<SetVehicleSkinMessage> {
         return SetVehicleSkinMessage.$serializer.INSTANCE as KSerializer<SetVehicleSkinMessage>
      }
   }
}
