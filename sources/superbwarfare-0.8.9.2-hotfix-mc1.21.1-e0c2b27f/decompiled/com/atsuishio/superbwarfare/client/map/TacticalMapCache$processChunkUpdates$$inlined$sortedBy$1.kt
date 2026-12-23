package com.atsuishio.superbwarfare.client.map

import java.util.Comparator
import java.util.Map.Entry
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 TacticalMapCache.kt\ncom/atsuishio/superbwarfare/client/map/TacticalMapCache\n*L\n1#1,328:1\n253#2,3:329\n*E\n"])
internal class `TacticalMapCache$processChunkUpdates$$inlined$sortedBy$1`<T> : Comparator {
   fun `TacticalMapCache$processChunkUpdates$$inlined$sortedBy$1`(var1: Int, var2: Int) {
      this.$pcx$inlined = var1
      this.$pcz$inlined = var2
   }

   override final fun compare(a: T, b: T): Int {
      var var3: Entry = a as Entry
      val var10000: Any = var3.getKey()
      val var14: java.lang.Comparable = Math.max(
         Math.abs((int)(var10000 as java.lang.Long shr 32) - this.$pcx$inlined), Math.abs((int)(var10000 as java.lang.Long).longValue() - this.$pcz$inlined)
      )
      var3 = b as Entry
      val var15: Any = var3.getKey()
      ComparisonsKt.compareValues(
         var14,
         Math.max(Math.abs((int)(var15 as java.lang.Long shr 32) - this.$pcx$inlined), Math.abs((int)(var15 as java.lang.Long).longValue() - this.$pcz$inlined))
      )
   }
}
