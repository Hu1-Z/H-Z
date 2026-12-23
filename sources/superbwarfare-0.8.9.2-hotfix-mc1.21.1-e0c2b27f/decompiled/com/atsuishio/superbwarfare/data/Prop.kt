package com.atsuishio.superbwarfare.data

import com.google.gson.annotations.SerializedName
import java.lang.reflect.Type
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KMutableProperty1
import kotlin.reflect.KProperty
import kotlin.reflect.TypesJVMKt
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nProp.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Prop.kt\ncom/atsuishio/superbwarfare/data/Prop\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,80:1\n808#2,11:81\n808#2,11:92\n*S KotlinDebug\n*F\n+ 1 Prop.kt\ncom/atsuishio/superbwarfare/data/Prop\n*L\n23#1:81,11\n24#1:92,11\n*E\n"])
public abstract class Prop<DATA extends DefaultDataSupplier<DEFAULT_DATA>, DEFAULT_DATA, FIELD, RESULT, SELF extends Prop<DATA, DEFAULT_DATA, FIELD, RESULT, SELF>> {
   public final val prop: KMutableProperty1<Any, Any>
   public final val transform: (Any) -> Any

   @JvmField
   @NotNull
   public final val type: Type

   public final val serializer: KSerializer<Any>
      public final get() {
         return this.serializer$delegate.getValue() as KSerializer<FIELD>
      }


   public final val serializationName: String

   open fun Prop(prop: KMutableProperty1<DEFAULT_DATA, FIELD>, transform: (FIELD?) -> RESULT) {
      this.prop = prop
      this.transform = transform
      this.type = TypesJVMKt.getJavaType(this.prop.getReturnType())
      this.serializer$delegate = LazyKt.lazy({ 
         StringToObjectKt.serializer(`this$0`.prop as KProperty)
      })
      val `$this$filterIsInstance$iv`: java.lang.Iterable = this.prop.getAnnotations()
      val `$i$f$filterIsInstance`: java.util.Collection = ArrayList()

      for (`$i$f$filterIsInstanceTo` in `$this$filterIsInstance$iv`) {
         if (`$i$f$filterIsInstanceTo` is SerialName) {
            `$i$f$filterIsInstance`.add(`$i$f$filterIsInstanceTo`)
         }
      }

      var var20: java.lang.String
      var var10000: Prop
      run label47@{
         val var10001: java.util.List = `$i$f$filterIsInstance` as java.util.List
         var10000 = this
         val var19: SerialName = CollectionsKt.singleOrNull(var10001) as SerialName
         if (var19 != null) {
            var20 = var19.value()
            if (var20 != null) {
               return@label47
            }
         }

         val var13: java.lang.Iterable = this.prop.getAnnotations()
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (`element$iv$iv` in var13) {
            if (`element$iv$iv` is SerializedName) {
               `destination$iv$ivx`.add(`element$iv$iv`)
            }
         }

         val var21: java.util.List = `destination$iv$ivx` as java.util.List
         var10000 = this
         val var22: SerializedName = CollectionsKt.singleOrNull(var21) as SerializedName
         var20 = if (var22 != null) var22.value() else this.prop.getName()
      }

      var10000.serializationName = var20
      props.add(this)
   }

   public override fun toString(): String {
      return "Prop[${this.serializationName}]"
   }

   public fun getDefault(data: Any): Any {
      return (RESULT)this.transform(this.prop.get(data))
   }

   public fun deserialize(element: JsonElement): Any {
      return (RESULT)this.transform(Json.Default.decodeFromJsonElement(this.serializer as DeserializationStrategy, element))
   }

   public companion object {
      @JvmField
      @NotNull
      public final val props: MutableList<Prop<*, *, *, *, *>>
   }
}
