package com.atsuishio.superbwarfare.serialization.kserializer

import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.descriptors.PrimitiveKind.STRING
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent

@SourceDebugExtension(["SMAP\nSerializedSoundEvent.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SerializedSoundEvent.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/SoundEventSerializer\n+ 2 Strings.kt\nkotlin/text/StringsKt__StringsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,50:1\n106#2:51\n78#2,22:52\n1#3:74\n*S KotlinDebug\n*F\n+ 1 SerializedSoundEvent.kt\ncom/atsuishio/superbwarfare/serialization/kserializer/SoundEventSerializer\n*L\n27#1:51\n27#1:52,22\n*E\n"])
public object SoundEventSerializer : KSerializer<SoundEvent> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.PrimitiveSerialDescriptor("net.minecraft.sounds.SoundEvent", STRING.INSTANCE as PrimitiveKind)
      public final val PATTERN: Pattern

   public open fun serialize(encoder: Encoder, value: SoundEvent) {
      val var10001: java.lang.String = value.getLocation().toString()
      encoder.encodeString(var10001)
   }

   public open fun deserialize(decoder: Decoder): SoundEvent {
      val location: java.lang.CharSequence = decoder.decodeString()
      var range: Int = 0
      var var8: Int = location.length() - 1
      var `startFound$iv$iv`: Boolean = false

      while (range <= var8) {
         val var25: Boolean = Intrinsics.compare(location.charAt(if (!`startFound$iv$iv`) range else var8), 32) <= 0
         if (!`startFound$iv$iv`) {
            if (!var25) {
               `startFound$iv$iv` = true
            } else {
               range++
            }
         } else {
            if (!var25) {
               break
            }

            var8--
         }
      }

      val str: java.lang.String = location.subSequence(range, var8 + 1).toString()
      val var13: Matcher = PATTERN.matcher(str)
      if (!var13.matches()) {
         throw IllegalArgumentException(("invalid SoundEvent $str!").toString())
      } else {
         var var14: java.lang.String = var13.group("location")
         if (!StringsKt.contains$default(var14, ":", false, 2, null)) {
            var14 = "minecraft:$var14"
         }

         val var16: ResourceLocation = ResourceLocation.tryParse(var14)
         if (var16 == null) {
            throw IllegalArgumentException(("invalid resource location for SoundEvent $str!").toString())
         } else {
            val var19: java.lang.String = var13.group("range")
            if (var19 != null) {
               val var22: java.lang.Float = StringsKt.toFloatOrNull(var19)
               if (var22 == null) {
                  throw IllegalArgumentException(("invalid range for SoundEvent $str!").toString())
               } else {
                  val var26: SoundEvent = SoundEvent.createFixedRangeEvent(var16, var22)
                  return var26
               }
            } else {
               val var10000: SoundEvent = SoundEvent.createVariableRangeEvent(var16)
               return var10000
            }
         }
      }
   }

   @JvmStatic
   fun {
      val var10000: Pattern = Pattern.compile("^(?<location>\\S+)( (?<range>-?\\d*(\\.(?=\\d))?\\d*))?$", 2)
      PATTERN = var10000
   }
}
