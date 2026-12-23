package com.atsuishio.superbwarfare.data

import com.google.gson.Gson
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import org.jetbrains.annotations.NotNull

@Serializable(with = STOSerializer::class)
public class StringToObject<T extends DeserializeFromString>(value: Any) {
   @JvmField
   @NotNull
   public final var value: Any
      private set

   init {
      this.value = (T)value
   }

   internal class AdapterFactory : TypeAdapterFactory {
      public open fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
         if (StringToObject.class.isAssignableFrom(type.getRawType()) && type.getType() is ParameterizedType) {
            val var10002: Type = type.getType()
            return StringToObject.StringOrObjectAdapter<>(var10002, gson)
         } else {
            return null
         }
      }
   }

   public companion object {
      public fun <T> serializer(typeSerial0: KSerializer<T>): KSerializer<StringToObject<T>> {
         return STOSerializer(typeSerial0)
      }
   }

   internal class StringOrObjectAdapter<T extends DeserializeFromString>(type: Type, gson: Gson) : TypeAdapter<StringToObject<T>> {
      private final val gson: Gson
      private final val type: Type

      init {
         this.gson = gson
         this.type = (type as ParameterizedType).getActualTypeArguments()[0]
      }

      @Throws(java/io/IOException::class)
      public open fun write(jsonWriter: JsonWriter, obj: StringToObject<Any>?) {
         if (obj == null) {
            jsonWriter.nullValue()
         } else {
            this.gson.toJson(obj.value, this.type, jsonWriter)
         }
      }

      @Throws(java/io/IOException::class)
      public open fun read(jsonReader: JsonReader): StringToObject<Any> {
         val token: JsonToken = jsonReader.peek()
         if (token === JsonToken.NULL) {
            jsonReader.nextNull()
            val var10000: Any = this.gson.fromJson("{}", this.type)
            return var10000 as StringToObject<T>
         } else if (token != JsonToken.BEGIN_OBJECT && token != JsonToken.BEGIN_ARRAY) {
            val obj: DeserializeFromString = this.gson.fromJson("{}", this.type) as DeserializeFromString
            obj.deserializeFromString(this.gson.fromJson(jsonReader, java.lang.String::class.java) as java.lang.String)
            return StringToObject<>((T)obj)
         } else {
            val var10002: Any = this.gson.fromJson(jsonReader, this.type)
            return StringToObject<>((T)var10002)
         }
      }
   }
}
