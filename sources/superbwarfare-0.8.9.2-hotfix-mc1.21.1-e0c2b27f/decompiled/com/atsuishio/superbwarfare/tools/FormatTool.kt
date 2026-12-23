package com.atsuishio.superbwarfare.tools

import java.text.DecimalFormat
import org.jetbrains.annotations.NotNull

public object FormatTool {
   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_0: DecimalFormat = DecimalFormat("##")

   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_1: DecimalFormat = DecimalFormat("##.#")

   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_2: DecimalFormat = DecimalFormat("##.##")

   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_1Z: DecimalFormat = DecimalFormat("##.0")

   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_1ZZ: DecimalFormat = DecimalFormat("#0.0")

   @JvmField
   @NotNull
   public final val DECIMAL_FORMAT_2ZZZ: DecimalFormat = DecimalFormat("#0.00")

   @JvmOverloads
   @JvmStatic
   public fun format0D(num: Double, str: String = ""): String {
      return "${DECIMAL_FORMAT_0.format(num)}$str"
   }

   @JvmOverloads
   @JvmStatic
   public fun format1D(num: Double, str: String = ""): String {
      return "${DECIMAL_FORMAT_1.format(num)}$str"
   }

   @JvmOverloads
   @JvmStatic
   public fun format2D(num: Double, str: String = ""): String {
      return "${DECIMAL_FORMAT_2.format(num)}$str"
   }

   @JvmOverloads
   @JvmStatic
   public fun format1DZ(num: Double, str: String = ""): String {
      return "${DECIMAL_FORMAT_1Z.format(num)}$str"
   }

   @JvmOverloads
   @JvmStatic
   public fun format1DZZ(num: Double, str: String = ""): String {
      return "${DECIMAL_FORMAT_1ZZ.format(num)}$str"
   }

   public fun camelToSnake(camel: String): String {
      if (camel.length() == 0) {
         return camel
      } else {
         val result: StringBuilder = StringBuilder()
         result.append(Character.toLowerCase(camel.charAt(0)))
         var i: Int = 1

         for (var4 in camel.length()..i) {
            val ch: Char = camel.charAt(i)
            if (Character.isUpperCase(ch)) {
               result.append('_')
               result.append(Character.toLowerCase(ch))
            } else {
               result.append(ch)
            }
         }

         val var10000: java.lang.String = result.toString()
         return var10000
      }
   }

   @JvmOverloads
   @JvmStatic
   fun format0D(num: Double): java.lang.String {
      format0D$default(num, null, 2, null)
   }

   @JvmOverloads
   @JvmStatic
   fun format1D(num: Double): java.lang.String {
      format1D$default(num, null, 2, null)
   }

   @JvmOverloads
   @JvmStatic
   fun format2D(num: Double): java.lang.String {
      format2D$default(num, null, 2, null)
   }

   @JvmOverloads
   @JvmStatic
   fun format1DZ(num: Double): java.lang.String {
      format1DZ$default(num, null, 2, null)
   }

   @JvmOverloads
   @JvmStatic
   fun format1DZZ(num: Double): java.lang.String {
      format1DZZ$default(num, null, 2, null)
   }
}
