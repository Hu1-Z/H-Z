package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.command.LoiterCommandKt
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Quaternionf

@Serializable
public data class LoiterConfigMessage(centerX: Float, centerY: Float, centerZ: Float, radius: Float, active: Boolean, skipTerrain: Boolean)
   : ServerPacketPayload {
   public final val centerX: Float
   public final val centerY: Float
   public final val centerZ: Float
   public final val radius: Float
   public final val active: Boolean
   public final val skipTerrain: Boolean

   init {
      this.centerX = centerX
      this.centerY = centerY
      this.centerZ = centerZ
      this.radius = radius
      this.active = active
      this.skipTerrain = skipTerrain
   }

   public override fun IPayloadContext.handler() {
      val finalY: Entity = this.sender(`$this$handler`).getVehicle()
      val var10000: VehicleEntity = finalY as? VehicleEntity
      if ((finalY as? VehicleEntity) != null) {
         if (var10000.computed().engineType === EngineType.AIRCRAFT) {
            var10000.loiterParams = Quaternionf(
               this.centerX,
               if (this.skipTerrain) this.centerY else LoiterCommandKt.resolveSafeY(var10000, (int)this.centerX, (int)this.centerY, (int)this.centerZ),
               this.centerZ,
               Math.min(10000.0F, Math.max(200.0F, this.radius))
            )
            var10000.loiterActive = this.active
         }
      }
   }

   public operator fun component1(): Float {
      return this.centerX
   }

   public operator fun component2(): Float {
      return this.centerY
   }

   public operator fun component3(): Float {
      return this.centerZ
   }

   public operator fun component4(): Float {
      return this.radius
   }

   public operator fun component5(): Boolean {
      return this.active
   }

   public operator fun component6(): Boolean {
      return this.skipTerrain
   }

   public fun copy(
      centerX: Float = this.centerX,
      centerY: Float = this.centerY,
      centerZ: Float = this.centerZ,
      radius: Float = this.radius,
      active: Boolean = this.active,
      skipTerrain: Boolean = this.skipTerrain
   ): LoiterConfigMessage {
      return LoiterConfigMessage(centerX, centerY, centerZ, radius, active, skipTerrain)
   }

   public override fun toString(): String {
      return "LoiterConfigMessage(centerX=${this.centerX}, centerY=${this.centerY}, centerZ=${this.centerZ}, radius=${this.radius}, active=${this.active}, skipTerrain=${this.skipTerrain})"
   }

   public override fun hashCode(): Int {
      return (
               (
                        ((java.lang.Float.hashCode(this.centerX) * 31 + java.lang.Float.hashCode(this.centerY)) * 31 + java.lang.Float.hashCode(this.centerZ))
                              * 31
                           + java.lang.Float.hashCode(this.radius)
                     )
                     * 31
                  + java.lang.Boolean.hashCode(this.active)
            )
            * 31
         + java.lang.Boolean.hashCode(this.skipTerrain)
      }

   public override operator fun equals(other: Any?): Boolean {
      label52@
      if (this === other) {
         return true
      } else {
         return other is LoiterConfigMessage
            && java.lang.Float.compare(this.centerX, (other as LoiterConfigMessage).centerX) == 0
            && java.lang.Float.compare(this.centerY, (other as LoiterConfigMessage).centerY) == 0
            && java.lang.Float.compare(this.centerZ, (other as LoiterConfigMessage).centerZ) == 0
            && java.lang.Float.compare(this.radius, (other as LoiterConfigMessage).radius) == 0
            && this.active == (other as LoiterConfigMessage).active
            && this.skipTerrain == (other as LoiterConfigMessage).skipTerrain
         }
   }

   public companion object {
      public fun serializer(): KSerializer<LoiterConfigMessage> {
         return LoiterConfigMessage.$serializer.INSTANCE as KSerializer<LoiterConfigMessage>
      }
   }
}
