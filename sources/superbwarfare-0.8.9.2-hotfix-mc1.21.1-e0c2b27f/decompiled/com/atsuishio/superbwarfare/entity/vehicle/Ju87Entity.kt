package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import org.joml.Math

public open class Ju87Entity(type: EntityType<Ju87Entity>, world: Level) : VehicleEntity(type, world) {
   public open var turretYRot: Float = 180.0F
      internal final set

   public open var turretYRotO: Float = 180.0F
      internal final set

   public final var smallPropellerO: Float
      internal set

   public final var smallPropeller: Float = 180.0F
      internal set

   public override fun baseTick() {
      this.smallPropellerO = this.smallPropeller
      super.baseTick()
      if (this.level().isClientSide) {
         this.smallPropeller = this.smallPropeller + (float)this.getDeltaMovement().dot(this.getLookAngle())

         // $VF: Unable to resugar Kotlin loop from Java for loop
         delta = Math.abs(this.smallPropeller - this.smallPropellerO)
         while (true) {
            if (this.smallPropeller > 180.0F) break
            this.smallPropeller -= 360.0F

            this.smallPropellerO = this.smallPropeller - delta
         }

         while (this.smallPropeller <= -180.0F) {
            this.smallPropeller += 360.0F
            this.smallPropellerO = delta + this.smallPropeller
         }
      }
   }
}
