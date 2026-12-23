package com.atsuishio.superbwarfare.data

import java.util.LinkedHashMap
import kotlin.jvm.internal.SourceDebugExtension

@SourceDebugExtension(["SMAP\nProp.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Prop.kt\ncom/atsuishio/superbwarfare/data/PMC\n+ 2 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,80:1\n382#2,7:81\n*S KotlinDebug\n*F\n+ 1 Prop.kt\ncom/atsuishio/superbwarfare/data/PMC\n*L\n52#1:81,7\n*E\n"])
public class PMC<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA>(data: Any) {
   public final val data: Any
   private final val currentProps: MutableMap<Prop<Any, *, *, *, *>, Any?>

   init {
      this.data = (DATA)data
      this.currentProps = LinkedHashMap<>()
   }

   public operator fun <T : Prop<Any, Any, *, RESULT, *>, RESULT> get(prop: T): RESULT {
      val `$this$getOrPut$iv`: java.util.Map = this.currentProps
      val `value$iv`: Any = this.currentProps.get(prop)
      val var10000: Any
      if (`value$iv` == null) {
         val `answer$iv`: Any = prop.getDefault(this.data.getDefault())
         `$this$getOrPut$iv`.put(prop, `answer$iv`)
         var10000 = `answer$iv`
      } else {
         var10000 = `value$iv`
      }

      return (RESULT)var10000
   }

   public operator fun <T : Prop<Any, Any, *, RESULT, *>, RESULT> set(prop: T, value: RESULT) {
      this.currentProps.put(prop, value)
   }

   public fun reset() {
      this.currentProps.clear()
   }

   public fun <T : Prop<Any, Any, *, RESULT, *>, RESULT : Any> modify(prop: T, modifier: (RESULT) -> RESULT) {
      this.set(prop, modifier(this.get(prop)))
   }

   public fun getUnchecked(prop: Prop<*, *, *, *, *>): Any? {
      return this.get(prop)
   }

   public fun setUnchecked(prop: Prop<*, *, *, *, *>, value: Any?) {
      this.set(prop, value)
   }
}
