package com.atsuishio.superbwarfare.data

import java.util.Locale
import java.util.regex.Matcher
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.IntSerializer
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive

@SourceDebugExtension(["SMAP\nModColor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ModColor.kt\ncom/atsuishio/superbwarfare/data/ModColorSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 Strings.kt\nkotlin/text/StringsKt__StringsKt\n+ 4 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,108:1\n1#2:109\n106#3:110\n78#3,22:111\n347#4,8:133\n*S KotlinDebug\n*F\n+ 1 ModColor.kt\ncom/atsuishio/superbwarfare/data/ModColorSerializer\n*L\n95#1:110\n95#1:111,22\n78#1:133,8\n*E\n"])
public object ModColorSerializer : KSerializer<ModColor> {
   public open val descriptor: SerialDescriptor =
      SerialDescriptorsKt.buildClassSerialDescriptor("ModColor", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
         `$this$buildClassSerialDescriptor`.element("color", IntSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
         Unit.INSTANCE
      })

   public open fun serialize(encoder: Encoder, value: ModColor) {
      encoder.encodeInt(value.get())
   }

   public open fun deserialize(decoder: Decoder): ModColor {
      if (decoder !is JsonDecoder) {
         throw IllegalArgumentException("Only JsonDecoder is supported!".toString())
      } else {
         val element: JsonElement = (decoder as JsonDecoder).decodeJsonElement()
         if (element is JsonNull) {
            return ModColor()
         } else if (element !is JsonPrimitive) {
            throw IllegalArgumentException("JsonPrimitive is required!".toString())
         } else if (!(element as JsonPrimitive).isString()) {
            return ModColor(-16777216 or JsonElementKt.getInt(element as JsonPrimitive))
         } else {
            val `$this$trim$iv$iv`: java.lang.CharSequence = (element as JsonPrimitive).getContent()
            var `startIndex$iv$iv`: Int = 0
            var `endIndex$iv$iv`: Int = `$this$trim$iv$iv`.length() - 1
            var `startFound$iv$iv`: Boolean = false

            while (`startIndex$iv$iv` <= `endIndex$iv$iv`) {
               val var21: Boolean = Intrinsics.compare(`$this$trim$iv$iv`.charAt(if (!`startFound$iv$iv`) `startIndex$iv$iv` else `endIndex$iv$iv`), 32) <= 0
               if (!`startFound$iv$iv`) {
                  if (!var21) {
                     `startFound$iv$iv` = true
                  } else {
                     `startIndex$iv$iv`++
                  }
               } else {
                  if (!var21) {
                     break
                  }

                  `endIndex$iv$iv`--
               }
            }

            val var10000: java.lang.String = `$this$trim$iv$iv`.subSequence(`startIndex$iv$iv`, `endIndex$iv$iv` + 1).toString().toLowerCase(Locale.ROOT)
            val var19: Matcher = ModColor.ModColorAdapter.Companion.COLOR_PATTERN.matcher(var10000)
            if (var19.matches()) {
               val var20: java.lang.String = var19.group("color")
               val var10003: java.lang.String = var20.substring(var20.length() - 6)
               return ModColor(-16777216 or Integer.parseInt(var10003, CharsKt.checkRadix(16)))
            } else {
               throw SerializationException("Invalid color format: $element")
            }
         }
      }
   }
}
