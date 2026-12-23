package com.atsuishio.superbwarfare.client.map

import java.util.Comparator
import kotlin.jvm.internal.SourceDebugExtension

// $VF: Class flags could not be determined
@SourceDebugExtension(["SMAP\nComparisons.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Comparisons.kt\nkotlin/comparisons/ComparisonsKt__ComparisonsKt$compareBy$2\n+ 2 TacticalMapCache.kt\ncom/atsuishio/superbwarfare/client/map/TacticalMapCache\n*L\n1#1,328:1\n909#2,3:329\n*E\n"])
internal class `TacticalMapCache$getVisibleLodTiles$$inlined$sortedBy$1`<T> : Comparator {
   fun `TacticalMapCache$getVisibleLodTiles$$inlined$sortedBy$1`(var1: Int, var2: Int, var3: Int, var4: Int) {
      this.$lodSize$inlined = var1
      this.$halfSize$inlined = var2
      this.$centerBlockX$inlined = var3
      this.$centerBlockZ$inlined = var4
   }

   override final fun compare(a: T, b: T): Int {
      var tcX: Long = (long)(a as TacticalMapCache.LodTileKey).rx * this.$lodSize$inlined + this.$halfSize$inlined - this.$centerBlockX$inlined
      var tcZ: Long = (long)(a as TacticalMapCache.LodTileKey).rz * this.$lodSize$inlined + this.$halfSize$inlined - this.$centerBlockZ$inlined
      val var10000: java.lang.Comparable = tcX * tcX + tcZ * tcZ
      tcX = (long)(b as TacticalMapCache.LodTileKey).rx * this.$lodSize$inlined + this.$halfSize$inlined - this.$centerBlockX$inlined
      tcZ = (long)(b as TacticalMapCache.LodTileKey).rz * this.$lodSize$inlined + this.$halfSize$inlined - this.$centerBlockZ$inlined
      ComparisonsKt.compareValues(var10000, tcX * tcX + tcZ * tcZ)
   }
}
