package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.SpArtilleryEntity
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import org.joml.Vector3f

public open class Plz05Entity(type: EntityType<Plz05Entity>, world: Level) : SpArtilleryEntity(type, world) {
   private final var wasLockTurret: Boolean

   public override fun baseTick() {
      super.baseTick()
      if (this.getNthEntity(this.getTurretControllerIndex()) == null) {
         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007) {
            val var10001: Vector3f = this.getViewVec(this, 1.0F).toVector3f()
            this.setShootVec(var10001)
            if (VectorToolKt.angleTo(VectorToolKt.toVec3(this.getShootVec()), this.getShootVec("Main", 1.0F)) < 0.1) {
               this.setLockTurret(true)
            }
         }
      } else {
         this.setLockTurret(false)
      }

      if (this.level().isClientSide) {
         val var10000: VehicleAnimationInstance = this.getAnim()
         if (var10000 == null) {
            return
         }

         val var2: VehicleAnimationContext = var10000.context
         if (var2 == null) {
            return
         }

         if (this.getLockTurret() && !this.wasLockTurret) {
            var2.playAnimation("animation.plz_05.lock_turret", AnimationPlayType.LOOP, 40)
         } else if (!this.getLockTurret() && this.wasLockTurret) {
            var2.stopAnimation("animation.plz_05.lock_turret", 80)
         }

         this.wasLockTurret = this.getLockTurret()
      }
   }
}
