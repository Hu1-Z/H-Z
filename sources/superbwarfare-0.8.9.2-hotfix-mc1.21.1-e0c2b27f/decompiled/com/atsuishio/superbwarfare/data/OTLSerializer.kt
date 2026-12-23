package com.atsuishio.superbwarfare.data

import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.builtins.BuiltinSerializersKt
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement

@SourceDebugExtension(["SMAP\nObjectToList.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ObjectToList.kt\ncom/atsuishio/superbwarfare/data/OTLSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,107:1\n1#2:108\n1563#3:109\n1634#3,3:110\n*S KotlinDebug\n*F\n+ 1 ObjectToList.kt\ncom/atsuishio/superbwarfare/data/OTLSerializer\n*L\n100#1:109\n100#1:110,3\n*E\n"])
public class OTLSerializer<T>(elementSerializer: KSerializer<Any>) : KSerializer<ObjectToList<T>> {
   public final val elementSerializer: KSerializer<Any>
   public open val descriptor: SerialDescriptor

   init {
      this.elementSerializer = elementSerializer
      this.descriptor = this.elementSerializer.getDescriptor()
   }

   public open fun serialize(encoder: Encoder, value: ObjectToList<Any>) {
      encoder.encodeSerializableValue(BuiltinSerializersKt.ListSerializer(this.elementSerializer) as SerializationStrategy, value.list)
   }

   public open fun deserialize(decoder: Decoder): ObjectToList<Any> {
      if (decoder !is JsonDecoder) {
         throw IllegalArgumentException("only JsonDecoder is supported!".toString())
      } else {
         val element: JsonElement = (decoder as JsonDecoder).decodeJsonElement()
         val var10000: ObjectToList
         if (element is JsonArray) {
            val `$this$mapTo$iv$iv`: java.lang.Iterable = element as java.lang.Iterable
            val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(element as java.lang.Iterable, 10))

            for (`item$iv$iv` in `$this$mapTo$iv$iv`) {
               `destination$iv$iv`.add(
                  (decoder as JsonDecoder).getJson().decodeFromJsonElement(this.elementSerializer as DeserializationStrategy, `item$iv$iv` as JsonElement)
               )
            }

            var10000 = ObjectToList(CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List))
         } else {
            var10000 = ObjectToList(
               CollectionsKt.toMutableList(
                  CollectionsKt.listOf((decoder as JsonDecoder).getJson().decodeFromJsonElement(this.elementSerializer as DeserializationStrategy, element))
               )
            )
         }

         return var10000
      }
   }
}
