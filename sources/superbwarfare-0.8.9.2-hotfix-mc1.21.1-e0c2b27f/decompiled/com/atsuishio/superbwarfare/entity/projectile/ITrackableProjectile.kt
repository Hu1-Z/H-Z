package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public interface ITrackableProjectile {
   public abstract fun getTargetPos(): Vec3? {
   }

   public abstract fun setTargetPos(value: Vec3?) {
   }

   public abstract fun getTargetUUID(): String {
   }

   public abstract fun setTargetUUID(value: String) {
   }

   public abstract fun getGuideType(): Int {
   }

   public abstract fun setGuideType(value: Int) {
   }

   public abstract fun isDistracted(): Boolean {
   }

   public abstract fun setDistracted(value: Boolean) {
   }

   public abstract fun isLost(): Boolean {
   }

   public abstract fun setLost(value: Boolean) {
   }

   public abstract fun isLostTarget(): Boolean {
   }

   public abstract fun setLostTarget(value: Boolean) {
   }

   public open fun turn(vec3: Vec3, turnSpeed: Float) {
   }

   public open fun turnYaw(vec3: Vec3, turnSpeed: Float) {
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun turn(`$this`: ITrackableProjectile, vec3: Vec3, turnSpeed: Float) {
         val var10000: Entity = `$this` as? Entity
         if ((`$this` as? Entity) != null) {
            val v0: Vec3 = var10000.getDeltaMovement().normalize()
            val var13: Vec3 = vec3.add(v0.scale(-0.4))
            val targetAngleY: Float = (float)(-Mth.atan2(var13.x, var13.z) * 180.0F / (float)Math.PI)
            val targetAngleX: Float = (float)(-Mth.atan2(var13.y, var13.horizontalDistance()) * 180.0F / (float)Math.PI)
            val diffY: Float = Mth.wrapDegrees(targetAngleY - var10000.getYRot())
            val diffX: Float = Mth.wrapDegrees(targetAngleX - var10000.getXRot())
            val var10001: Vec3 = var10000.getDeltaMovement()
            val var10002: Double = 1
            var10000.setDeltaMovement(var10001.scale(var10002 - 4.0E-4 * VehicleVecUtils.calculateAngle(var13, v0)))
            var10000.setYRot(var10000.getYRot() + RangesKt.coerceIn(0.95F * diffY, -turnSpeed, turnSpeed))
            var10000.setXRot(var10000.getXRot() + RangesKt.coerceIn(0.95F * diffX, -turnSpeed, turnSpeed))
         }
      }

      @JvmStatic
      fun turnYaw(`$this`: ITrackableProjectile, vec3: Vec3, turnSpeed: Float) {
         val var10000: Entity = `$this` as? Entity
         if ((`$this` as? Entity) != null) {
            val v0: Vec3 = var10000.getDeltaMovement().normalize()
            val var9: Vec3 = vec3.add(v0.scale(-0.4))
            val diffY: Float = Mth.wrapDegrees((float)(-Mth.atan2(var9.x, var9.z) * 180.0F / (float)Math.PI) - var10000.getYRot())
            val var10001: Vec3 = var10000.getDeltaMovement()
            val var10002: Double = 1
            var10000.setDeltaMovement(var10001.scale(var10002 - 4.0E-4 * VehicleVecUtils.calculateAngle(var9, v0)))
            var10000.setYRot(var10000.getYRot() + RangesKt.coerceIn(0.95F * diffY, -turnSpeed, turnSpeed))
         }
      }
   }
}
