package com.atsuishio.superbwarfare.tools

import java.util.Arrays

public object MathTool {
   @JvmStatic
   public fun decayingOscillation(a: Float, t: Float, c: Float, elapsedTime: Float): Float {
      return if (elapsedTime >= t)
         0.0F
         else
         a * (float)Math.exp((double)(-3.0F * elapsedTime / t)) * (float)Math.sin((Math.PI * 2) * (double)c * (double)elapsedTime)
      }

   public fun decayingOscillation(a: Float, t: Float, c: Float, ticks: Int): Float {
      return decayingOscillation(a, t, c, (float)ticks / 20.0F)
   }

   @JvmStatic
   public fun getGradientColor(startColor: Int, endColor: Int, progress: Int, mode: Int): Int {
      val ratio: Float = Math.max(0, Math.min(100, progress)) / 100.0F
      return (int)((if (mode == 2) INSTANCE.hsvGradient(startColor, endColor, ratio) else INSTANCE.hslGradient(startColor, endColor, ratio)) or 4278190080L)
   }

   private fun hsvGradient(startColor: Int, endColor: Int, ratio: Float): Int {
      val startHSV: FloatArray = this.rgbToHsv(startColor)
      val endHSV: FloatArray = this.rgbToHsv(endColor)
      return this.hsvToRgb(
         this.interpolateHue(startHSV[0], endHSV[0], ratio), startHSV[1] + (endHSV[1] - startHSV[1]) * ratio, startHSV[2] + (endHSV[2] - startHSV[2]) * ratio
      )
   }

   private fun hslGradient(startColor: Int, endColor: Int, ratio: Float): Int {
      val startHSL: FloatArray = this.rgbToHsl(startColor)
      val endHSL: FloatArray = this.rgbToHsl(endColor)
      return this.hslToRgb(
         this.interpolateHue(startHSL[0], endHSL[0], ratio), startHSL[1] + (endHSL[1] - startHSL[1]) * ratio, startHSL[2] + (endHSL[2] - startHSL[2]) * ratio
      )
   }

   private fun interpolateHue(startH: Float, endH: Float, ratio: Float): Float {
      var var7: Float = startH % 1.0F
      var var8: Float = endH % 1.0F
      val diff: Float = endH % 1.0F - var7
      if (Math.abs(endH % 1.0F - var7) > 0.5F) {
         if (diff > 0.0F) {
            var7++
         } else {
            var8++
         }
      }

      return (var7 + (var8 - var7) * ratio) % 1.0F
   }

   private fun rgbToHsv(rgb: Int): FloatArray {
      val r: Int = rgb shr 16 and 255
      val g: Int = rgb shr 8 and 255
      val b: Int = rgb and 255
      val rNorm: Float = r / 255.0F
      val gNorm: Float = g / 255.0F
      val bNorm: Float = b / 255.0F
      val max: Float = Math.max(rNorm, Math.max(gNorm, (float)b / 255.0F))
      val delta: Float = max - Math.min(rNorm, Math.min(gNorm, (float)b / 255.0F))
      var h: Float = 0.0F
      if (delta != 0.0F) {
         h = (if (max == rNorm) (gNorm - bNorm) / delta % 6 else (if (max == gNorm) (bNorm - rNorm) / delta + 2 else (rNorm - gNorm) / delta + 4)) / 6.0F
         if ((if (max == rNorm) (gNorm - bNorm) / delta % 6 else (if (max == gNorm) (bNorm - rNorm) / delta + 2 else (rNorm - gNorm) / delta + 4)) / 6.0F
            < 0.0F) {
            h++
         }
      }

      return floatArrayOf(h, if (max == 0.0F) 0.0F else delta / max, max)
   }

   private fun hsvToRgb(h: Float, s: Float, v: Float): Int {
      var hx: Float = h % 1.0F
      if (h % 1.0F < 0.0F) {
         hx++
      }

      val hi: Int = (int)(hx * 6)
val f: Float = hx * 6 - (int)(hx * 6)
val p: Float = v * (1 - s)
val q: Float = v * (1 - f * s)
val t: Float = v * (1 - (1 - f) * s)
var r: Float = 0.0F
var g: Float = 0.0F
var b: Float = 0.0F
      when (hi) {
         0 -> {
            r = v
            g = t
            b = p
         }
         1 -> {
            r = q
            g = v
            b = p
         }
         2 -> {
            r = p
            g = v
            b = t
         }
         3 -> {
            r = p
            g = q
            b = v
         }
         4 -> {
            r = t
            g = p
            b = v
         }
         else -> {
            r = v
            g = p
            b = q
         }
      }

      return (int)(r * 255) shl 16 or (int)(g * 255) shl 8 or (int)(b * 255)
   }

   private fun rgbToHsl(rgb: Int): FloatArray {
      val r: Int = rgb shr 16 and 255
      val g: Int = rgb shr 8 and 255
      val b: Int = rgb and 255
      val rNorm: Float = r / 255.0F
      val gNorm: Float = g / 255.0F
      val bNorm: Float = b / 255.0F
      val max: Float = Math.max(rNorm, Math.max(gNorm, (float)b / 255.0F))
      val min: Float = Math.min(rNorm, Math.min(gNorm, (float)b / 255.0F))
      val delta: Float = max - min
      var h: Float = 0.0F
      if (delta != 0.0F) {
         h = (if (max == rNorm) (gNorm - bNorm) / delta % 6 else (if (max == gNorm) (bNorm - rNorm) / delta + 2 else (rNorm - gNorm) / delta + 4)) / 6.0F
         if ((if (max == rNorm) (gNorm - bNorm) / delta % 6 else (if (max == gNorm) (bNorm - rNorm) / delta + 2 else (rNorm - gNorm) / delta + 4)) / 6.0F
            < 0.0F) {
            h++
         }
      }

      return floatArrayOf(h, if (delta == 0.0F) 0.0F else delta / (1 - Math.abs((float)2 * ((max + min) / (float)2) - (float)1)), (max + min) / 2)
   }

   private fun hslToRgb(h: Float, s: Float, l: Float): Int {
      var hx: Float = h % 1.0F
      if (h % 1.0F < 0.0F) {
         hx++
      }

      val c: Float = (1 - Math.abs((float)2 * l - (float)1)) * s
      val x: Float = c * (1 - Math.abs(hx * (float)6 % (float)2 - (float)1))
      val m: Float = l - c / 2
      var r: Float = 0.0F
      var g: Float = 0.0F
      var b: Float = 0.0F
      if (hx < 0.16666666666666666) {
         r = c
         g = x
         b = 0.0F
      } else if (hx < 0.3333333333333333) {
         r = x
         g = c
         b = 0.0F
      } else if (hx < 0.5) {
         r = 0.0F
         g = c
         b = x
      } else if (hx < 0.6666666666666666) {
         r = 0.0F
         g = x
         b = c
      } else if (hx < 0.8333333333333334) {
         r = x
         g = 0.0F
         b = c
      } else {
         r = c
         g = 0.0F
         b = x
      }

      return (int)((r + m) * 255) shl 16 or (int)((g + m) * 255) shl 8 or (int)((b + m) * 255)
   }

   public fun getGradientColor(startColor: Int, endColor: Int, progress: Int): Int {
      return getGradientColor(startColor, endColor, progress, 1)
   }

   public fun toHexString(color: Int): String {
      val var4: Array<Any> = arrayOf(16777215 and color)
      val var10000: java.lang.String = java.lang.String.format("#%06X", Arrays.copyOf(var4, var4.length))
      return var10000
   }
}
