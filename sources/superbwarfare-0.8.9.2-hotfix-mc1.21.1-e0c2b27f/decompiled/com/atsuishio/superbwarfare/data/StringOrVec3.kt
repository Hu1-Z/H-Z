package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import net.minecraft.world.phys.Vec3

@Serializable(with = StringOrVec3Serializer::class)
public class StringOrVec3 {
   public final val string: String?
   public final val vec3: Vec3?

   public constructor(string: String?)  {
      this.string = string
      this.vec3 = null
   }

   @JvmOverloads
   public constructor(vec3: Vec3? = Vec3.ZERO)  {
      this.vec3 = vec3
      this.string = null
   }

   public final val isString: Boolean
      public final get() {
         return this.string != null
      }


   public final val isVec3: Boolean
      public final get() {
         return this.vec3 != null
      }


   @JvmOverloads
   fun StringOrVec3() {
      this(null, 1, null)
   }

   public companion object {
      public fun serializer(): KSerializer<StringOrVec3> {
         return StringOrVec3Serializer.INSTANCE
      }
   }

   internal class StringOrVec3Adapter : TypeAdapter<StringOrVec3> {
      @Throws(java/io/IOException::class)
      public open fun write(out: JsonWriter, value: StringOrVec3?) {
         if (value == null) {
            out.nullValue()
         } else {
            if (value.string != null) {
               out.value(value.string)
            } else {
               out.beginArray()
               if (value.vec3 == null) {
                  throw IllegalStateException("Required value was null.".toString())
               }

               out.value(value.vec3.x)
               out.value(value.vec3.y)
               out.value(value.vec3.z)
               out.endArray()
            }
         }
      }

      @Throws(java/io/IOException::class)
      public open fun read(`in`: JsonReader): StringOrVec3 {
         if (`in`.peek() === JsonToken.NULL) {
            Mod.LOGGER.warn("null StringOrVec3 value!")
            `in`.nextNull()
            return StringOrVec3(null, 1, null)
         } else if (`in`.peek() === JsonToken.STRING) {
            return StringOrVec3(`in`.nextString())
         } else if (`in`.peek() === JsonToken.BEGIN_ARRAY) {
            `in`.beginArray()
            val x: Double = `in`.nextDouble()
            val y: Double = `in`.nextDouble()
            val z: Double = `in`.nextDouble()
            `in`.endArray()
            return StringOrVec3(Vec3(x, y, z))
         } else {
            throw IllegalStateException("invalid StringOrVec3 value!")
         }
      }
   }
}
