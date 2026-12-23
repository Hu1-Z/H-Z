package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptorsKt
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.internal.BooleanSerializer
import kotlinx.serialization.internal.FloatSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonElementKt
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonNull

@Serializable
public class CollisionLevel {
   @SerialName("Level")
   public final var level: Int = 2

   @SerialName("PowerLimits")
   public final var powerLimits: MutableList<com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit> = ArrayList() as java.util.List

   @JvmField
   @JvmStatic
   private Lazy<KSerializer<Object>>[] $childSerializers = arrayOf(
      null,
      LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, com/atsuishio/superbwarfare/data/vehicle/subdata/CollisionLevel##Lambda_0_156())
   );

   public companion object {
      public fun serializer(): KSerializer<CollisionLevel> {
         return CollisionLevel.$serializer.INSTANCE as KSerializer<CollisionLevel>
      }
   }

   @Serializable(with = CollisionLevel.LimitSerializer::class)
   @JvmRecord
   public data class Limit(power: Float, motion: Float, equals: Boolean) : Record {
      public final val power: Float
      public final val motion: Float
      public final val equals: Boolean

      init {
         this.power = power
         this.motion = motion
         this.equals = equals
      }

      public override fun toString(): String {
         return "[${this.power}, ${this.motion}, ${this.equals}]"
      }

      public operator fun component1(): Float {
         return this.power
      }

      public operator fun component2(): Float {
         return this.motion
      }

      public operator fun component3(): Boolean {
         return this.equals
      }

      public fun copy(power: Float = this.power, motion: Float = this.motion, equals: Boolean = this.equals): com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit {
         return CollisionLevel.Limit(power, motion, equals)
      }

      public override fun hashCode(): Int {
         return (java.lang.Float.hashCode(this.power) * 31 + java.lang.Float.hashCode(this.motion)) * 31 + java.lang.Boolean.hashCode(this.equals)
      }

      public override operator fun equals(other: Any?): Boolean {
         label34@
         if (this === other) {
            return true
         } else {
            return other is CollisionLevel.Limit
               && java.lang.Float.compare(this.power, (other as CollisionLevel.Limit).power) == 0
               && java.lang.Float.compare(this.motion, (other as CollisionLevel.Limit).motion) == 0
               && this.equals == (other as CollisionLevel.Limit).equals
            }
      }

      public companion object {
         public fun serializer(): KSerializer<com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit> {
            return CollisionLevel.LimitSerializer.INSTANCE
         }
      }
   }

   public class LimitAdapter : TypeAdapter<CollisionLevel.Limit> {
      @Throws(java/io/IOException::class)
      public open fun write(out: JsonWriter, value: com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit?) {
         if (value == null) {
            out.nullValue()
         } else {
            out.beginArray()
            out.value(value.power)
            out.value(value.motion)
            out.value(value.equals)
            out.endArray()
         }
      }

      @Throws(java/io/IOException::class)
      public open fun read(`in`: JsonReader): com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit? {
         if (`in`.peek() === JsonToken.NULL) {
            `in`.nextNull()
            return null
         } else {
            `in`.beginArray()
            val obj: CollisionLevel.Limit = CollisionLevel.Limit((float)`in`.nextDouble(), (float)`in`.nextDouble(), `in`.nextBoolean())
            `in`.endArray()
            return obj
         }
      }
   }

   @SourceDebugExtension(["SMAP\nCollisionLevel.kt\nKotlin\n*S Kotlin\n*F\n+ 1 CollisionLevel.kt\ncom/atsuishio/superbwarfare/data/vehicle/subdata/CollisionLevel$LimitSerializer\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 SerialDescriptors.kt\nkotlinx/serialization/descriptors/SerialDescriptorsKt\n*L\n1#1,118:1\n1#2:119\n347#3,8:120\n347#3,8:128\n347#3,8:136\n*S KotlinDebug\n*F\n+ 1 CollisionLevel.kt\ncom/atsuishio/superbwarfare/data/vehicle/subdata/CollisionLevel$LimitSerializer\n*L\n44#1:120,8\n45#1:128,8\n46#1:136,8\n*E\n"])
   public object LimitSerializer : KSerializer<CollisionLevel.Limit> {
      public open val descriptor: SerialDescriptor =
         SerialDescriptorsKt.buildClassSerialDescriptor(
            "CollisionLevelLimit", arrayOfNulls(0), { $this$buildClassSerialDescriptor: ClassSerialDescriptorBuilder ->
               `$this$buildClassSerialDescriptor`.element("power", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
               `$this$buildClassSerialDescriptor`.element("motion", FloatSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
               `$this$buildClassSerialDescriptor`.element("equals", BooleanSerializer.INSTANCE.getDescriptor(), CollectionsKt.emptyList(), false)
               Unit.INSTANCE
            }
         )

      public open fun serialize(encoder: Encoder, value: com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit) {
         if (encoder !is JsonEncoder) {
            throw IllegalArgumentException("Only JsonEncoder is supported".toString())
         } else {
            (encoder as JsonEncoder)
               .encodeJsonElement(
                  JsonArray(
                     CollectionsKt.listOf(
                        arrayOf(JsonElementKt.JsonPrimitive(value.power), JsonElementKt.JsonPrimitive(value.motion), JsonElementKt.JsonPrimitive(value.equals))
                     )
                  ) as JsonElement
               )
            }
      }

      public open fun deserialize(decoder: Decoder): com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel.Limit {
         if (decoder !is JsonDecoder) {
            throw IllegalArgumentException("Only JsonDecoder is supported".toString())
         } else {
            val element: JsonElement = (decoder as JsonDecoder).decodeJsonElement()
            if (element is JsonNull) {
               throw SerializationException("Unexpected null for Limit")
            } else if (element !is JsonArray || (element as JsonArray).size() < 3) {
               throw IllegalArgumentException(("Expected JSON array with at least 3 elements, got $element").toString())
            } else {
               val power: java.lang.Float = StringsKt.toFloatOrNull(JsonElementKt.getJsonPrimitive((element as JsonArray).get(0)).getContent())
               val motion: java.lang.Float = StringsKt.toFloatOrNull(JsonElementKt.getJsonPrimitive((element as JsonArray).get(1)).getContent())
               val equals: Boolean = JsonElementKt.getBoolean(JsonElementKt.getJsonPrimitive((element as JsonArray).get(2)))
               if (power == null || motion == null) {
                  throw IllegalArgumentException(("Invalid float values in array: $element").toString())
               } else {
                  return CollisionLevel.Limit(power, motion, equals)
               }
            }
         }
      }
   }
}
