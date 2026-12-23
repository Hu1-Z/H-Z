@file:SourceDebugExtension(["SMAP\nStringToObject.kt\nKotlin\n*S Kotlin\n*F\n+ 1 StringToObject.kt\ncom/atsuishio/superbwarfare/data/StringToObjectKt\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,126:1\n382#2,7:127\n*S KotlinDebug\n*F\n+ 1 StringToObject.kt\ncom/atsuishio/superbwarfare/data/StringToObjectKt\n*L\n81#1:127,7\n*E\n"])

package com.atsuishio.superbwarfare.data

import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KClass
import kotlin.reflect.KProperty
import kotlin.reflect.full.KClasses
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializersKt

private final val cachedInstances: MutableMap<KClass<*>, Any> = LinkedHashMap() as java.util.Map

private fun <T : Any> KClass<T>.getInstance(): T {
   val `$this$getOrPut$iv`: java.util.Map = cachedInstances
   val `value$iv`: Any = cachedInstances.get(`$this$getInstance`)
   var var6: Any
   if (`value$iv` == null) {
      var6 = `$this$getInstance`.getObjectInstance()
      if (var6 == null) {
         var6 = KClasses.createInstance(`$this$getInstance`)
      }

      `$this$getOrPut$iv`.put(`$this$getInstance`, var6)
      var6 = var6
   } else {
      var6 = `value$iv`
   }

   return (T)var6
}

public fun <V> KProperty<V>.serializer(): KSerializer<V> {
   val var10000: KSerializer = SerializersKt.serializer(serializersModule, `$this$serializer`.getReturnType())
   return var10000
}
