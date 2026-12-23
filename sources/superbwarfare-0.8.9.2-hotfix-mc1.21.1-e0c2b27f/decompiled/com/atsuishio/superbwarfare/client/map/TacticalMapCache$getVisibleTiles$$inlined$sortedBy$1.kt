package com.atsuishio.superbwarfare.client.map

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 TacticalMapCache.kt\ncom/atsuishio/superbwarfare/client/map/TacticalMapCache\n*L\n1#1,328:1\n1002#2,5:329\n*E\n"])
internal class `TacticalMapCache$getVisibleTiles$$inlined$sortedBy$1`<T> : Comparator {
   fun `TacticalMapCache$getVisibleTiles$$inlined$sortedBy$1`(var1: Int, var2: Int) {
      this.$centerBlockX$inlined = var1
      this.$centerBlockZ$inlined = var2
   }

   override final fun compare(a: T, b: T): Int {
      var tileCenterX: Int = (a as TacticalMapCache.RegionPos).rx * 256 + 128
      var tileCenterZ: Int = (a as TacticalMapCache.RegionPos).rz * 256 + 128
      val var10000: java.lang.Comparable = (long)(tileCenterX - this.$centerBlockX$inlined) * (long)(tileCenterX - this.$centerBlockX$inlined)
         + (long)(tileCenterZ - this.$centerBlockZ$inlined) * (long)(tileCenterZ - this.$centerBlockZ$inlined)
         tileCenterX = (b as TacticalMapCache.RegionPos).rx * 256 + 128
      tileCenterZ = (b as TacticalMapCache.RegionPos).rz * 256 + 128
      ComparisonsKt.compareValues(
         var10000,
         (long)(tileCenterX - this.$centerBlockX$inlined) * (long)(tileCenterX - this.$centerBlockX$inlined)
            + (long)(tileCenterZ - this.$centerBlockZ$inlined) * (long)(tileCenterZ - this.$centerBlockZ$inlined)
      )
   }
}
