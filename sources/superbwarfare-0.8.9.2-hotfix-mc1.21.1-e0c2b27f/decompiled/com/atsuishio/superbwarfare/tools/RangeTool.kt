package com.atsuishio.superbwarfare.tools

import net.minecraft.world.phys.Vec3

public object RangeTool {
   private const val TOLERANCE: Double = 0.001
   private const val MAX_ITERATIONS: Int = 50

   @JvmStatic
   public fun getRange(thetaDegrees: Double, v: Double, g: Double): Double {
      return v * Math.sin(thetaDegrees * (double)(float) (Math.PI / 180.0)) / g * 2 * v * Math.cos(thetaDegrees * (double)(float) (Math.PI / 180.0))
   }

   @JvmStatic
   public fun calculateFiringSolution(launchPos: Vec3, targetPos: Vec3, targetVel: Vec3, muzzleVelocity: Double, gravity: Double): Vec3 {
      val d0: Vec3 = targetPos.subtract(launchPos)
      val dSqr: Double = d0.lengthSqr()
      val dot: Double = d0.dot(targetVel)
      val absSqr: Double = targetVel.lengthSqr()
      val a: Double = 0.25 * gravity * gravity
      val b: Double = gravity * targetVel.y
      val c: Double = absSqr + gravity * d0.y - muzzleVelocity * muzzleVelocity
      val d: Double = 2 * dot
      val var10000: RangeTool = INSTANCE
      var t: Double = var10000.estimateInitialTime(d0, muzzleVelocity)
      var prevT: Double = t

      repeat(49) { fallbackT ->
         val t2: Double = t * t
         val toPredicted: Double = t * t * t
         val horizontalSpeed: Double = a * (t * t * t * t) + b * (t * t * t) + c * (t * t) + d * t + dSqr
         if (Math.abs(a * (t * t * t * t) + b * toPredicted + c * t2 + d * t + dSqr) < 0.001) {
            break
         }

         val df: Double = 4 * a * toPredicted + 3 * b * t2 + 2 * c * t + d
         if (Math.abs((double)4 * a * toPredicted + (double)3 * b * t2 + (double)2 * c * t + d) < 1.0E-10) {
            t = prevT + 0.1
         } else {
            prevT = t
            t -= horizontalSpeed / df
            if (t < 0.0) {
               t = 0.1
            }
         }
      }

      if (t > 0.0) {
         return Vec3(d0.x * (1 / t) + targetVel.x, d0.y * (1 / t) + targetVel.y + 0.5 * gravity * t, d0.z * (1 / t) + targetVel.z)
      } else {
         val var37: Double = Math.sqrt(dSqr) / muzzleVelocity
         val var40: Vec3 = targetPos.add(targetVel.scale(var37)).subtract(launchPos)
         val vy: Double = (var40.y + 0.5 * gravity * var37 * var37) / var37
         val horizontal: Vec3 = Vec3(var40.x, 0.0, var40.z).normalize()
         val var43: Double = Math.sqrt(muzzleVelocity * muzzleVelocity - vy * vy)
         return Vec3(horizontal.x * var43, vy, horizontal.z * var43)
      }
   }

   private fun estimateInitialTime(d0: Vec3, velocity: Double): Double {
      return d0.length() / velocity
   }
}
