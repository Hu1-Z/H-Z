package com.atsuishio.superbwarfare.tools

import java.util.ArrayList
import net.minecraft.world.phys.Vec3

public object TrajectoryCalculator {
   public fun calculateShootVectors(start: Vec3, target: Vec3, v: Double, g: Double): MutableList<Vec3> {
      val directions: ArrayList = ArrayList()
      val dx: Double = target.x - start.x
      val dy: Double = target.y - start.y
      val dz: Double = target.z - start.z
      val dh2: Double = dx * dx + (target.z - start.z) * (target.z - start.z)
      val pA: Double = g * g
      val pB: Double = 4.0 * (dy * g - v * v)
      val discriminant: Double = 4.0 * (dy * g - v * v) * (4.0 * (dy * g - v * v)) - 4.0 * pA * (4.0 * (dh2 + dy * dy))
      if (pB * pB - 4.0 * pA * (4.0 * (dh2 + dy * dy)) < 0.0) {
         return directions
      } else {
         val sqrtDisc: Double = Math.sqrt(discriminant)
         val u1: Double = (-pB + sqrtDisc) / (2.0 * pA)
         val u2: Double = (-pB - sqrtDisc) / (2.0 * pA)
         val validSolutions: ArrayList = ArrayList()
         if (u1 > 1.0E-9) {
            validSolutions.add(u1)
         }

         if (u2 > 1.0E-9 && Math.abs(u2 - u1) > 1.0E-9) {
            validSolutions.add(u2)
         }

         CollectionsKt.sortDescending(validSolutions)
         var var10000: java.lang.Number = validSolutions.iterator()
         val var31: java.util.Iterator = var10000

         while (var31.hasNext()) {
            var10000 = (java.lang.Number)var31.next()
            val u: Double = var10000.doubleValue()
            val t: Double = Math.sqrt(u)
            directions.add(Vec3(dx / (v * t), (dy + 0.5 * g * u) / (v * t), dz / (v * t)).normalize())
         }

         return directions
      }
   }

   public fun getFlatTrajectory(start: Vec3, target: Vec3, v: Double, g: Double): Vec3? {
      val trajectories: java.util.List = this.calculateShootVectors(start, target, v, g)
      return if (trajectories.isEmpty()) null else trajectories.get(0) as Vec3
   }

   public fun getHighTrajectory(start: Vec3, target: Vec3, v: Double, g: Double): Vec3? {
      val trajectories: java.util.List = this.calculateShootVectors(start, target, v, g)
      return if (trajectories.size() >= 2) trajectories.get(1) as Vec3 else (if (trajectories.size() == 1) trajectories.get(0) as Vec3 else null)
   }

   @JvmStatic
   public fun calculateLaunchVector(start: Vec3, target: Vec3, v: Double, g: Double, isDepressed: Boolean): Vec3? {
      return if (isDepressed) INSTANCE.getFlatTrajectory(start, target, v, g) else INSTANCE.getHighTrajectory(start, target, v, g)
   }
}
