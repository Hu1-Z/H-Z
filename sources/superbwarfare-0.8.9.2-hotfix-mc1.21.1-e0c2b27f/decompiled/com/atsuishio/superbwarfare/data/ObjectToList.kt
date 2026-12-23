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
import java.util.Arrays
import java.util.Comparator
import java.util.function.UnaryOperator
import kotlin.jvm.internal.CollectionToArray
import kotlin.jvm.internal.markers.KMappedMarker
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import org.jetbrains.annotations.NotNull

@Serializable(with = OTLSerializer::class)
public data class ObjectToList<T>(list: MutableList<Any>) : java.util.List<T>, KMappedMarker {
   @JvmField
   @NotNull
   public final var list: MutableList<Any>
      private set

   init {
      this.$$delegate_0 = list
      this.list = list
   }

   @SafeVarargs
   public constructor(vararg objects: Any) : this(CollectionsKt.mutableListOf(Arrays.copyOf(objects, objects.length)))
   public operator fun component1(): MutableList<Any> {
      return this.list
   }

   public fun copy(list: MutableList<Any> = this.list): ObjectToList<Any> {
      return ObjectToList<>(list)
   }

   public override fun toString(): String {
      return "ObjectToList(list=${this.list})"
   }

   public override fun hashCode(): Int {
      return this.list.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      label22@
      if (this === other) {
         return true
      } else {
         return other is ObjectToList && this.list == (other as ObjectToList).list
      }
   }

   public override fun isEmpty(): Boolean {
      return this.$$delegate_0.isEmpty()
   }

   public override operator fun contains(element: Any): Boolean {
      return this.$$delegate_0.contains(element)
   }

   public override operator fun iterator(): Iterator<Any> {
      return this.$$delegate_0.iterator()
   }

   public override fun containsAll(elements: Collection<Any>): Boolean {
      return this.$$delegate_0.containsAll(elements)
   }

   public override operator fun get(index: Int): Any {
      return this.$$delegate_0.get(index)
   }

   public override fun indexOf(element: Any): Int {
      return this.$$delegate_0.indexOf(element)
   }

   public override fun lastIndexOf(element: Any): Int {
      return this.$$delegate_0.lastIndexOf(element)
   }

   public override fun listIterator(): ListIterator<Any> {
      return this.$$delegate_0.listIterator()
   }

   public override fun listIterator(index: Int): ListIterator<Any> {
      return this.$$delegate_0.listIterator(index)
   }

   public override fun subList(fromIndex: Int, toIndex: Int): List<Any> {
      return this.$$delegate_0.subList(fromIndex, toIndex)
   }

   public open val size: Int

   override fun add(element: T): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun add(index: Int, element: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(element: Any): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addAll(index: Int, elements: MutableCollection<T>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun retainAll(elements: MutableCollection<*>): Boolean {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun clear() {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun set(index: Int, element: T): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun remove(index: Int): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun replaceAll(p0: UnaryOperator<T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun sort(p0: Comparator<in T>) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addFirst(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun addLast(p0: T) {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeFirst(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun removeLast(): T {
      throw UnsupportedOperationException("Operation is not supported for read-only collection")
   }

   override fun <T> toArray(array: Array<T>): Array<T> {
      CollectionToArray.toArray(this, array)
   }

   override fun toArray(): Array<Any> {
      CollectionToArray.toArray(this)
   }

   internal class AdapterFactory : TypeAdapterFactory {
      public open fun <T> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
         if (ObjectToList.class.isAssignableFrom(type.getRawType())) {
            val var10002: Type = type.getType()
            return ObjectToList.ListOrObjectAdapter<>(var10002, gson)
         } else {
            return null
         }
      }
   }

   public companion object {
      public fun <T> serializer(typeSerial0: KSerializer<T>): KSerializer<ObjectToList<T>> {
         return OTLSerializer<>(typeSerial0)
      }
   }

   internal class ListOrObjectAdapter<T>(type: Type, gson: Gson) : TypeAdapter<ObjectToList<T>> {
      private final val gson: Gson
      private final val type: Type

      init {
         this.gson = gson
         this.type = (type as ParameterizedType).getActualTypeArguments()[0]
      }

      @Throws(java/io/IOException::class)
      public open fun write(jsonWriter: JsonWriter, objectToList: ObjectToList<Any>?) {
         val list: java.util.List = if (objectToList != null) objectToList.list else null
         if (objectToList != null && (if (objectToList != null) objectToList.list else null) != null) {
            if (objectToList.list.size() == 1) {
               this.gson.toJson(list.get(0), this.type, jsonWriter)
            } else {
               this.gson.toJson(objectToList.list, TypeToken.getParameterized(java.util.List::class.java, arrayOf(this.type)).getType(), jsonWriter)
            }
         } else {
            jsonWriter.beginArray().endArray()
         }
      }

      @Throws(java/io/IOException::class)
      public open fun read(jsonReader: JsonReader): ObjectToList<Any> {
         val token: JsonToken = jsonReader.peek()
         if (token != JsonToken.BEGIN_ARRAY) {
            if (token === JsonToken.NULL) {
               jsonReader.nextNull()
               return ObjectToList<>((T[])arrayOfNulls(0))
            } else {
               return ObjectToList<>((T[])arrayOf(this.gson.fromJson(jsonReader, this.type)))
            }
         } else {
            val var10002: Any = this.gson.fromJson(jsonReader, TypeToken.getParameterized(java.util.List::class.java, arrayOf(this.type)).getType())
            return ObjectToList<>(var10002 as MutableList<T>)
         }
      }
   }
}
