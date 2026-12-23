package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3f

@Serializable
public data class VehicleFireMessage(uuid: UUID?, targetPos: Vector3f?, weaponName: String? = null, shooterVehicleId: Int? = null) : ServerPacketPayload {
   public final val uuid: UUID?
   public final val targetPos: Vector3f?
   public final val weaponName: String?
   public final val shooterVehicleId: Int?

   init {
      this.uuid = uuid
      this.targetPos = targetPos
      this.weaponName = weaponName
      this.shooterVehicleId = shooterVehicleId
   }

   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val var10000: VehicleEntity
      if (this.shooterVehicleId != null) {
         val var4: Entity = player.level().getEntity(this.shooterVehicleId)
         var10000 = var4 as? VehicleEntity
      } else {
         val var5: Entity = player.getVehicle()
         var10000 = var5 as? VehicleEntity
      }

      if (var10000 != null) {
         if (this.targetPos != null) {
            if (this.weaponName != null) {
               var10000.vehicleShoot(player as LivingEntity, this.weaponName, this.uuid, Vec3(this.targetPos))
            } else {
               var10000.vehicleShoot(player as LivingEntity, this.uuid, Vec3(this.targetPos))
            }
         } else {
            var10000.vehicleShoot(player as LivingEntity, this.uuid, null)
         }
      }
   }

   public operator fun component1(): UUID? {
      return this.uuid
   }

   public operator fun component2(): Vector3f? {
      return this.targetPos
   }

   public operator fun component3(): String? {
      return this.weaponName
   }

   public operator fun component4(): Int? {
      return this.shooterVehicleId
   }

   public fun copy(
      uuid: UUID? = this.uuid,
      targetPos: Vector3f? = this.targetPos,
      weaponName: String? = this.weaponName,
      shooterVehicleId: Int? = this.shooterVehicleId
   ): VehicleFireMessage {
      return VehicleFireMessage(uuid, targetPos, weaponName, shooterVehicleId)
   }

   public override fun toString(): String {
      return "VehicleFireMessage(uuid=${this.uuid}, targetPos=${this.targetPos}, weaponName=${this.weaponName}, shooterVehicleId=${this.shooterVehicleId})"
   }

   public override fun hashCode(): Int {
      return (
               ((if (this.uuid == null) 0 else this.uuid.hashCode()) * 31 + (if (this.targetPos == null) 0 else this.targetPos.hashCode())) * 31
                  + (if (this.weaponName == null) 0 else this.weaponName.hashCode())
            )
            * 31
         + (if (this.shooterVehicleId == null) 0 else this.shooterVehicleId.hashCode())
      }

   public override operator fun equals(other: Any?): Boolean {
      label40@
      if (this === other) {
         return true
      } else {
         return other is VehicleFireMessage
            && this.uuid == (other as VehicleFireMessage).uuid
            && this.targetPos == (other as VehicleFireMessage).targetPos
            && this.weaponName == (other as VehicleFireMessage).weaponName
            && this.shooterVehicleId == (other as VehicleFireMessage).shooterVehicleId
         }
   }

   public companion object {
      public fun serializer(): KSerializer<VehicleFireMessage> {
         return VehicleFireMessage.$serializer.INSTANCE as KSerializer<VehicleFireMessage>
      }
   }
}
