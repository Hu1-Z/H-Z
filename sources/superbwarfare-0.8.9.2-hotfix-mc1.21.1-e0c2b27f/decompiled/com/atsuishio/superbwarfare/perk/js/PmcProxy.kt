package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.Prop
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import java.lang.reflect.Type
import kotlin.jvm.internal.SourceDebugExtension

@SourceDebugExtension(["SMAP\nPmcProxy.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PmcProxy.kt\ncom/atsuishio/superbwarfare/perk/js/PmcProxy\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,77:1\n295#2,2:78\n*S KotlinDebug\n*F\n+ 1 PmcProxy.kt\ncom/atsuishio/superbwarfare/perk/js/PmcProxy\n*L\n11#1:78,2\n*E\n"])
public class PmcProxy(pmc: PMC<GunData, DefaultGunData>) {
   private final val pmc: PMC<GunData, DefaultGunData>

   init {
      this.pmc = pmc
   }

   private fun findGunProp(key: String): Prop<*, *, *, *, *> {
      val var4: java.util.Iterator = GunProp.Companion.entries.iterator()

      var var10000: Any
      while (true) {
         if (var4.hasNext()) {
            val `element$iv`: Any = var4.next()
            if (!((`element$iv` as GunProp).getSerializationName() == key)) {
               continue
            }

            var10000 = `element$iv`
            break
         }

         var10000 = null
         break
      }

      val var8: GunProp = var10000 as GunProp
      if (var10000 as GunProp == null) {
         throw IllegalArgumentException("Unknown GunProp serializationName: '$key'")
      } else {
         return var8
      }
   }

   private fun coerceValue(prop: Prop<*, *, *, *, *>, value: Any?): Any? {
      if (value !is java.lang.Number) {
         return value
      } else {
         val var3: Type = prop.type
         return if (prop.type == Int::class.javaPrimitiveType || var3 == Integer::class.javaObjectType || var3 == Integer::class.javaObjectType)
            (value as java.lang.Number).intValue()
            else
            (
               if (var3 == java.lang.Long::class.javaPrimitiveType || var3 == java.lang.Long::class.javaObjectType)
                  (value as java.lang.Number).longValue()
                  else
                  (
                     if (var3 == java.lang.Float::class.javaPrimitiveType || var3 == java.lang.Float::class.javaObjectType)
                        (value as java.lang.Number).floatValue()
                        else
                        (
                           if (var3 == java.lang.Double::class.javaPrimitiveType || var3 == java.lang.Double::class.javaObjectType)
                              (value as java.lang.Number).doubleValue()
                              else
                              (
                                 if (!(var3 == java.lang.Short::class.javaPrimitiveType) && !(var3 == java.lang.Short::class.javaObjectType))
                                    (
                                       if (!(var3 == java.lang.Byte::class.javaPrimitiveType) && !(var3 == java.lang.Byte::class.javaObjectType))
                                          (value as java.lang.Number).doubleValue()
                                          else
                                          (value as java.lang.Number).byteValue()
                                    )
                                    else
                                    (value as java.lang.Number).shortValue()
                              )
                        )
                  )
            )
         }
   }

   public fun get(key: String): Any? {
      return this.pmc.getUnchecked(this.findGunProp(key))
   }

   public fun set(key: String, value: Any?) {
      val prop: Prop = this.findGunProp(key)
      this.pmc.setUnchecked(prop, this.coerceValue(prop, value))
   }

   public fun add(key: String, amount: Number): Number {
      val prop: Prop = this.findGunProp(key)
      val var10000: Any = this.pmc.getUnchecked(prop)
      val coerced: Any = this.coerceValue(prop, (var10000 as java.lang.Number).doubleValue() + amount.doubleValue())
      this.pmc.setUnchecked(prop, coerced)
      return coerced as java.lang.Number
   }

   public fun mul(key: String, factor: Number): Number {
      val prop: Prop = this.findGunProp(key)
      val var10000: Any = this.pmc.getUnchecked(prop)
      val coerced: Any = this.coerceValue(prop, (var10000 as java.lang.Number).doubleValue() * factor.doubleValue())
      this.pmc.setUnchecked(prop, coerced)
      return coerced as java.lang.Number
   }

   public fun clampMin(key: String, min: Number): Number {
      val prop: Prop = this.findGunProp(key)
      val var10000: Any = this.pmc.getUnchecked(prop)
      val coerced: Any = this.coerceValue(prop, Math.max((var10000 as java.lang.Number).doubleValue(), min.doubleValue()))
      this.pmc.setUnchecked(prop, coerced)
      return coerced as java.lang.Number
   }

   public fun clampMax(key: String, max: Number): Number {
      val prop: Prop = this.findGunProp(key)
      val var10000: Any = this.pmc.getUnchecked(prop)
      val coerced: Any = this.coerceValue(prop, Math.min((var10000 as java.lang.Number).doubleValue(), max.doubleValue()))
      this.pmc.setUnchecked(prop, coerced)
      return coerced as java.lang.Number
   }

   public fun isShotgun(): Boolean {
      return this.pmc.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1
   }
}
