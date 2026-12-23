package com.atsuishio.superbwarfare.data

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonPrimitive

@SourceDebugExtension(["SMAP\nStringToObject.kt\nKotlin\n*S Kotlin\n*F\n+ 1 StringToObject.kt\ncom/atsuishio/superbwarfare/data/STOSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,126:1\n1#2:127\n808#3,11:128\n*S KotlinDebug\n*F\n+ 1 StringToObject.kt\ncom/atsuishio/superbwarfare/data/STOSerializer\n*L\n103#1:128,11\n*E\n"])
public class STOSerializer<T extends DeserializeFromString>(serializer: KSerializer<Any>) : KSerializer<StringToObject<T>> {
   private final val serializer: KSerializer<Any>
   public open val descriptor: SerialDescriptor

   init {
      this.serializer = serializer
      this.descriptor = this.serializer.getDescriptor()
   }

   public open fun serialize(encoder: Encoder, value: StringToObject<Any>) {
      encoder.encodeSerializableValue(this.serializer as SerializationStrategy, value.value)
   }

   public open fun deserialize(decoder: Decoder): StringToObject<Any> {
      if (decoder !is JsonDecoder) {
         throw IllegalArgumentException("only JsonDecoder is supported!".toString())
      } else {
         val element: JsonElement = (decoder as JsonDecoder).decodeJsonElement()
         if (element is JsonPrimitive && JsonElementKt.getJsonPrimitive(element).isString()) {
            val `$this$filterIsInstanceTo$iv$iv`: java.lang.Iterable = this.serializer.getDescriptor().getAnnotations()
            val `destination$iv$iv`: java.util.Collection = ArrayList()

            for (`element$iv$iv` in `$this$filterIsInstanceTo$iv$iv`) {
               if (`element$iv$iv` is STOFactory) {
                  `destination$iv$iv`.add(`element$iv$iv`)
               }
            }

            val var4: STOFactory = CollectionsKt.singleOrNull(`destination$iv$iv` as java.util.List) as STOFactory
            val fac: KClass = if (var4 != null) var4.factory::class else null
            if (fac == null) {
               throw IllegalArgumentException(
                  ("No factory found for ${this.serializer.getDescriptor().getSerialName()}! Add a @STOFactory annotation to your target class!").toString()
               )
            } else {
               return StringToObject<>(
                  (T)(StringToObjectKt.access$getInstance(fac) as StringInstanceBuilder).fromString(JsonElementKt.getJsonPrimitive(element).getContent())
               )
            }
         } else {
            return StringToObject<>((T)(decoder as JsonDecoder).getJson().decodeFromJsonElement(this.serializer as DeserializationStrategy, element))
         }
      }
   }
}
