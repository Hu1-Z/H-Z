package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.annotation.ExcludeBvrSync
import java.lang.reflect.Field
import java.util.LinkedHashSet
import java.util.concurrent.ConcurrentHashMap
import kotlin.jvm.internal.ArrayIteratorKt
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.world.entity.Entity

@SourceDebugExtension(["SMAP\nBvrSyncExclusion.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BvrSyncExclusion.kt\ncom/atsuishio/superbwarfare/tools/BvrSyncExclusion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 Maps.kt\nkotlin/collections/MapsKt__MapsKt\n*L\n1#1,113:1\n1#2:114\n382#3,7:115\n382#3,7:122\n*S KotlinDebug\n*F\n+ 1 BvrSyncExclusion.kt\ncom/atsuishio/superbwarfare/tools/BvrSyncExclusion\n*L\n54#1:115,7\n65#1:122,7\n*E\n"])
public object BvrSyncExclusion {
   private final val exclusions: MutableMap<Class<out Entity>, MutableSet<String>> = ConcurrentHashMap() as java.util.Map

   public fun getExcludedKeys(entityClass: Class<out Entity>): Set<String> {
      var current: Class = entityClass
      val allKeys: java.util.Set = LinkedHashSet()

      while (Entity::class.java.isAssignableFrom(current)) {
         val var10000: java.util.Set = exclusions.get(current)
         if (var10000 != null) {
            allKeys.addAll(var10000)
         }

         val var6: Class = current.getSuperclass()
         current = var6
      }

      return allKeys
   }

   public fun scanClass(entityClass: Class<out Entity>) {
      val keys: java.util.Set = LinkedHashSet()
      val `$this$getOrPut$iv`: java.util.Iterator = ArrayIteratorKt.iterator(entityClass.getDeclaredFields())

      while (`$this$getOrPut$iv`.hasNext()) {
         val `$i$f$getOrPut`: Field = `$this$getOrPut$iv`.next() as Field
         if (EntityDataAccessor.class.isAssignableFrom(`$i$f$getOrPut`.getType())) {
            val var10000: ExcludeBvrSync = `$i$f$getOrPut`.getAnnotation(ExcludeBvrSync.class)
            if (var10000 != null && var10000.nbtKey.length() > 0) {
               keys.add(var10000.nbtKey)
            }
         }
      }

      if (!keys.isEmpty()) {
         val var7: java.util.Map = exclusions
         val var9: Any = exclusions.get(entityClass)
         var var12: Any
         if (var9 == null) {
            var12 = ConcurrentHashMap.newKeySet()
            val var10: Any = var12
            var7.put(entityClass, var12)
            var12 = (java.util.Set)var10
         } else {
            var12 = (java.util.Set)var9
         }

         var12.addAll(keys)
      }
   }

   public fun registerDirectKeys(entityClass: Class<out Entity>, vararg keys: String) {
      val `$this$getOrPut$iv`: java.util.Map = exclusions
      val `value$iv`: Any = exclusions.get(entityClass)
      var var8: Any
      if (`value$iv` == null) {
         var8 = ConcurrentHashMap.newKeySet()
         val var7: Any = var8
         `$this$getOrPut$iv`.put(entityClass, var8)
         var8 = (java.util.Set)var7
      } else {
         var8 = (java.util.Set)`value$iv`
      }

      CollectionsKt.addAll(var8, keys)
   }

   public fun stripExcludedKeys(tag: CompoundTag, entityClass: Class<out Entity>): CompoundTag {
      for (key in this.getExcludedKeys(entityClass)) {
         tag.remove(key)
      }

      return tag
   }
}
