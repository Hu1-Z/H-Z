package com.atsuishio.superbwarfare.script

import org.jetbrains.annotations.NotNull
import org.joml.Quaternionf

public object ScriptMath {
   public const val DEG_TO_RAD: Double = Math.PI / 180.0
   public const val RAD_TO_DEG: Double = 180.0 / Math.PI

   @JvmField
   @NotNull
   public final val Axis: com.atsuishio.superbwarfare.script.ScriptMath.AxisHolder = ScriptMath.AxisHolder.INSTANCE

   public fun lerp(delta: Double, start: Double, end: Double): Double {
      return start + (end - start) * delta
   }

   public fun clamp(value: Double, min: Double, max: Double): Double {
      return if (value < min) min else (if (value > max) max else value)
   }

   public object AxisHolder {
      @JvmField
      @NotNull
      public final val XP: com.atsuishio.superbwarfare.script.ScriptMath.AxisRotation = ScriptMath.AxisRotation(1.0F, 0.0F, 0.0F)

      @JvmField
      @NotNull
      public final val YP: com.atsuishio.superbwarfare.script.ScriptMath.AxisRotation = ScriptMath.AxisRotation(0.0F, 1.0F, 0.0F)

      @JvmField
      @NotNull
      public final val ZP: com.atsuishio.superbwarfare.script.ScriptMath.AxisRotation = ScriptMath.AxisRotation(0.0F, 0.0F, 1.0F)
   }

   public class AxisRotation(axisX: Float, axisY: Float, axisZ: Float) {
      private final val axisX: Float
      private final val axisY: Float
      private final val axisZ: Float

      init {
         this.axisX = axisX
         this.axisY = axisY
         this.axisZ = axisZ
      }

      public fun rotation(angle: Double): Quaternionf {
         val var10000: Quaternionf = Quaternionf().rotateAxis((float)angle, this.axisX, this.axisY, this.axisZ)
         return var10000
      }

      public fun rotationDegrees(angle: Double): Quaternionf {
         return this.rotation(Math.toRadians(angle))
      }
   }
}
