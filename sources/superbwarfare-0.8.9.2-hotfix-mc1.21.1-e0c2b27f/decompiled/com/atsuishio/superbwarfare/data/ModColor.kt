package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.util.Locale
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable(with = ModColorSerializer::class)
public class ModColor {
   public final var color: Int = -1
      internal set


   public constructor(color: Int)  {
      this.color = -16777216 or color
   }

   public fun get(): Int {
      return -16777216 or this.color
   }

   public companion object {
      public fun serializer(): KSerializer<ModColor> {
         return ModColorSerializer.INSTANCE
      }
   }

   @SourceDebugExtension(["SMAP\nModColor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModColor.kt\ncom/atsuishio/superbwarfare/data/ModColor$ModColorAdapter\n+ 2 Strings.kt\nkotlin/text/StringsKt__StringsKt\n*L\n1#1,108:1\n106#2:109\n78#2,22:110\n*S KotlinDebug\n*F\n+ 1 ModColor.kt\ncom/atsuishio/superbwarfare/data/ModColor$ModColorAdapter\n*L\n50#1:109\n50#1:110,22\n*E\n"])
   internal class ModColorAdapter : TypeAdapter<ModColor> {
      @Throws(java/io/IOException::class)
      public open fun write(out: JsonWriter, value: ModColor) {
         out.value((long)value.color)
      }

      @Throws(java/io/IOException::class)
      public open fun read(`in`: JsonReader): ModColor {
         val p: JsonToken = `in`.peek()
         val obj: ModColor = ModColor()
         if (p === JsonToken.STRING) {
            var var10000: java.lang.String = `in`.nextString()
            val `$this$trim$iv$iv`: java.lang.CharSequence = var10000
            var `startIndex$iv$iv`: Int = 0
            var `endIndex$iv$iv`: Int = `$this$trim$iv$iv`.length() - 1
            var `startFound$iv$iv`: Boolean = false

            while (`startIndex$iv$iv` <= `endIndex$iv$iv`) {
               val var17: Boolean = Intrinsics.compare(`$this$trim$iv$iv`.charAt(if (!`startFound$iv$iv`) `startIndex$iv$iv` else `endIndex$iv$iv`), 32) <= 0
               if (!`startFound$iv$iv`) {
                  if (!var17) {
                     `startFound$iv$iv` = true
                  } else {
                     `startIndex$iv$iv`++
                  }
               } else {
                  if (!var17) {
                     break
                  }

                  `endIndex$iv$iv`--
               }
            }

            var10000 = `$this$trim$iv$iv`.subSequence(`startIndex$iv$iv`, `endIndex$iv$iv` + 1).toString().toLowerCase(Locale.ROOT)
            val var15: Matcher = COLOR_PATTERN.matcher(var10000)
            if (var15.matches()) {
               val var16: java.lang.String = var15.group("color")
               val var10002: java.lang.String = var16.substring(var16.length() - 6)
               obj.color = -16777216 or Integer.parseInt(var10002, CharsKt.checkRadix(16))
            } else {
               Mod.LOGGER.warn("invalid color string: {}", var10000)
            }
         } else if (p === JsonToken.NUMBER) {
            obj.color = -16777216 or `in`.nextInt()
         } else {
            if (p != JsonToken.NULL) {
               throw IllegalStateException("invalid color token $p")
            }

            `in`.nextNull()
         }

         return obj
      }

      @JvmStatic
      fun {
         val var10000: Pattern = Pattern.compile("^(#|0x)?(?<color>[A-Fa-f0-9]{6,})$")
         COLOR_PATTERN = var10000
      }

      public companion object {
         public final val COLOR_PATTERN: Pattern
      }
   }
}
